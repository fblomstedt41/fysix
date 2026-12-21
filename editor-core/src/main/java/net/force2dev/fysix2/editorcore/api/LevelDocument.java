package net.force2dev.fysix2.editorcore.api;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.force2dev.fysix2.editorcore.internal.Editor;
import net.force2dev.fysix2.editorcore.internal.MirrorGroup;
import net.force2dev.fysix2.editorcore.internal.State;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelChecks;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionChecks;
import net.force2dev.fysix2.format.api.MissionDef;

/**
 * A level being edited (FX_R11.02). Every change is an {@link Edit}, and the last {@link
 * #UNDO_STEPS} of them can be undone and done again (FX_R11.05). The document reads and writes the
 * level file as bytes; where the file lies is the program's business. A level is one file that
 * holds everything it needs, so the bytes can be given to someone else and opened there
 * (FX_R11.15).
 *
 * <p>A level may be edited with a mission, which lies in a file of its own and names the level
 * (docs/adr/0067, 0071): the mission is part of the document's history, so that an edit of the
 * level that renames what the mission names, and its undoing, change both as one step.
 *
 * <p>A document is used from one thread.
 */
public final class LevelDocument {

  /**
   * How many edits can be undone: the oldest is forgotten when one more is made. FX_R11.05 asks for
   * at least 100.
   */
  public static final int UNDO_STEPS = 500;

  private final Editor editor;
  private final Deque<State> undo = new ArrayDeque<>();
  private final Deque<State> redo = new ArrayDeque<>();
  private State state;
  private State saved;
  private String fileName;
  private String missionName;

  private LevelDocument(
      EditorDefaults defaults,
      LevelDef level,
      String fileName,
      MissionDef mission,
      String missionName) {
    this.editor = new Editor(defaults);
    this.state = editor.open(level).withMission(mission);
    this.saved = state;
    this.fileName = fileName;
    this.missionName = missionName;
  }

  /**
   * A new level, as the editor's defaults have it, not yet saved.
   *
   * @param defaults what new levels and objects start as
   * @return the document
   */
  public static LevelDocument create(EditorDefaults defaults) {
    return new LevelDocument(defaults, defaults.newLevel(), null, null, null);
  }

  /**
   * Opens a level file. A file of an older version is brought up to date as it is read.
   *
   * @param file the bytes of the file
   * @param fileName the file's name, used when saving and in error messages
   * @param defaults what placed objects start as
   * @return the document
   * @throws FormatException naming the file and the field when the file cannot be read
   */
  public static LevelDocument open(byte[] file, String fileName, EditorDefaults defaults) {
    LevelDef level = Formats.readLevel(new ByteArrayInputStream(file), fileName);
    return new LevelDocument(defaults, level, fileName, null, null);
  }

  /**
   * Opens a mission file with the file of its level (docs/adr/0071). Each is read by its format's
   * reader, so that a file of an older version is brought up to date and a malformed one refused.
   *
   * @param mission the bytes of the mission's file
   * @param missionName the mission file's name, used when saving and in error messages
   * @param level the bytes of the level's file, the one the mission names
   * @param levelName the level file's name
   * @param defaults what placed objects and the mission's new parts start as
   * @return the document
   * @throws FormatException naming the file and the field when a file cannot be read
   */
  public static LevelDocument open(
      byte[] mission, String missionName, byte[] level, String levelName, EditorDefaults defaults) {
    MissionDef read = Formats.readMission(new ByteArrayInputStream(mission), missionName);
    LevelDef map = Formats.readLevel(new ByteArrayInputStream(level), levelName);
    return new LevelDocument(defaults, map, levelName, read, missionName);
  }

  /**
   * The mission edited with the level, as it is now.
   *
   * @return the mission, or null when the level is edited without one
   */
  public MissionDef mission() {
    return state.mission();
  }

  /**
   * The level as it is now.
   *
   * @return the level, as it would be saved
   */
  public LevelDef level() {
    return state.level();
  }

  /**
   * Objects of the level as a building block, to be saved and put in other levels (FX_R11.13,
   * docs/adr/0106): moved together so that the box round them begins at (0, 0), in a level of the
   * current format whose field is that box. The level itself does not change.
   *
   * @param ids the objects
   * @param name the block's name
   * @return the block
   * @throws IllegalArgumentException when no object is given, or one the level lacks
   */
  public net.force2dev.fysix2.format.api.BlockDef block(List<ObjectId> ids, String name) {
    return editor.block(state, ids, name);
  }

  /**
   * The level's objects, in the order of the file: kind by kind, and each kind in its own order.
   *
   * @return the objects with their ids
   */
  public List<LevelObject> objects() {
    return state.objects();
  }

  /**
   * One object.
   *
   * @param id the object's id
   * @return the object as it is now
   * @throws IllegalArgumentException when the level has no such object, for example after it was
   *     removed
   */
  public LevelObject object(ObjectId id) {
    int at = state.find(id);
    if (at < 0) {
      throw new IllegalArgumentException("the level has no object " + id);
    }
    return state.objects().get(at);
  }

  /**
   * The id of the object at a place in one of the level's lists, such as {@code spawns[2]}.
   *
   * @param kind the list
   * @param index the place in it, from 0
   * @return the id
   * @throws IllegalArgumentException when the list is not that long
   */
  public ObjectId idOf(ObjectKind kind, int index) {
    int seen = 0;
    for (LevelObject object : state.objects()) {
      if (object.kind() == kind && seen++ == index) {
        return object.id();
      }
    }
    throw new IllegalArgumentException(kind.listName() + " has no entry " + index);
  }

  /**
   * The mirror (FX_R11.10). An object placed or drawn while it is on gets its mirror images, and is
   * linked to them: when one of them is changed by any edit, the others are made its images again,
   * and when one is removed, they all go. Each image keeps its own name, and a gate its own number.
   * The setting is the tool's, not part of the level: it is not saved and not undone, but the links
   * are part of the level's history and are undone with it. A copy is not linked.
   *
   * @param symmetry the symmetry for objects placed from now on; {@link Symmetry#NONE} for none
   */
  public void setSymmetry(Symmetry symmetry) {
    if (symmetry == null) {
      throw new IllegalArgumentException("a symmetry is needed; NONE for none");
    }
    editor.symmetry(symmetry);
  }

  /**
   * The mirror on, which the editor's window shows (FX_R11.10).
   *
   * @return the symmetry objects are placed with
   */
  public Symmetry symmetry() {
    return editor.symmetry();
  }

  /**
   * The objects linked to an object as its mirror images.
   *
   * @param id the object
   * @return the others of its mirror group, in the order they were made; empty when it has none
   */
  public List<ObjectId> images(ObjectId id) {
    for (MirrorGroup group : state.mirrors()) {
      if (group.members().contains(id)) {
        List<ObjectId> others = new ArrayList<>(group.members());
        others.remove(id);
        return List.copyOf(others);
      }
    }
    return List.of();
  }

  /**
   * Carries out an edit, as one step to undo.
   *
   * @param edit the edit
   * @throws IllegalArgumentException when it cannot be carried out; the level is then unchanged
   */
  public void apply(Edit edit) {
    apply(List.of(edit));
  }

  /**
   * Carries out several edits as one step to undo, such as a move and a turn made in one drag.
   * Either all are carried out or, when one cannot be, none. Edits that leave the level as it was
   * make no step. A step made after an undo forgets what was undone.
   *
   * @param edits the edits, in order
   * @throws IllegalArgumentException when one cannot be carried out; the level is then unchanged
   */
  public void apply(List<Edit> edits) {
    State next = state;
    for (Edit edit : edits) {
      next = editor.apply(next, edit);
    }
    if (next.equals(state)) {
      return;
    }
    undo.push(state);
    if (undo.size() > UNDO_STEPS) {
      undo.removeLast();
    }
    redo.clear();
    state = next;
  }

  /**
   * Whether there is an edit to undo.
   *
   * @return true when {@link #undo()} would change something
   */
  public boolean canUndo() {
    return !undo.isEmpty();
  }

  /**
   * Whether there is an undone edit to do again.
   *
   * @return true when {@link #redo()} would change something
   */
  public boolean canRedo() {
    return !redo.isEmpty();
  }

  /**
   * Undoes the latest step that is not undone.
   *
   * @throws IllegalStateException when there is none
   */
  public void undo() {
    if (undo.isEmpty()) {
      throw new IllegalStateException("nothing to undo");
    }
    redo.push(state);
    state = undo.pop();
  }

  /**
   * Does the latest undone step again.
   *
   * @throws IllegalStateException when there is none, or an edit has been made since the undo
   */
  public void redo() {
    if (redo.isEmpty()) {
      throw new IllegalStateException("nothing to do again");
    }
    undo.push(state);
    state = redo.pop();
  }

  /**
   * The name of the file the level was opened from or last saved as.
   *
   * @return the name, or null for a new level not yet saved
   */
  public String fileName() {
    return fileName;
  }

  /**
   * Whether the level differs from what was opened or last saved. Undoing back to that point, or
   * changing a field back, makes it unchanged again.
   *
   * @return true when there is something to save
   */
  public boolean modified() {
    return !state.equals(saved);
  }

  /**
   * The level as a file, the first half of saving it (FX_R11.02): the program writes the bytes, and
   * calls {@link #saved} once the file is written, so that a file not written leaves the level
   * unsaved. Saving a shipped level as one's own is the same under a new name (FX_R11.26).
   *
   * @param name the file's name, for the error message
   * @return the bytes of the file
   * @throws FormatException when the level is malformed in a way that would make the file
   *     unreadable, such as a wall with two corners; what the check lists as errors of play, such
   *     as a start point in a wall, does not stop the saving
   */
  public byte[] file(String name) {
    LevelDef level = LevelChecks.structure(state.level(), name);
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeLevel(level, out);
    return out.toByteArray();
  }

  /**
   * Marks the level as it is now saved under a name, which it keeps: the second half of saving it,
   * once the bytes from {@link #file} are written.
   *
   * @param name the file's name
   */
  public void saved(String name) {
    fileName = name;
    // The mission, which lies in a file of its own, is as it was last saved.
    saved = state.withMission(saved.mission());
  }

  /**
   * The name of the file the mission was opened from or last saved as.
   *
   * @return the name, or null for a mission not yet saved, or none
   */
  public String missionFileName() {
    return missionName;
  }

  /**
   * The mission as a file, the first half of saving it (docs/adr/0071): written by the format's
   * writer, after the format's check of the mission by itself, so that the file reads back equal.
   * What it names in the level is the check's to list ({@link LevelCheck}), and does not stop the
   * saving.
   *
   * @param name the file's name, for the error message
   * @return the bytes of the file
   * @throws IllegalStateException when the level has no mission
   * @throws FormatException naming the field when the mission is malformed: a field of no meaning,
   *     a name of its own that is missing, or a mission that can never be won
   */
  public byte[] missionFile(String name) {
    if (state.mission() == null) {
      throw new IllegalStateException("the level has no mission");
    }
    MissionDef mission = MissionChecks.structure(state.mission(), name);
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeMission(mission, out);
    return out.toByteArray();
  }

  /**
   * Marks the level and its mission as they are now saved under their names: the second half of
   * saving both, once the bytes from {@link #file} and {@link #missionFile} are written.
   *
   * @param name the level file's name
   * @param mission the mission file's name
   */
  public void saved(String name, String mission) {
    fileName = name;
    missionName = mission;
    saved = state;
  }
}
