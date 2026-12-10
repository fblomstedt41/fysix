package net.force2dev.fysix2.clientcore.internal;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.LevelObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.format.api.BlockDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.Point;

/**
 * The building block tool (FX_R11.13, docs/adr/0106): the chosen objects saved as a block among the
 * player's own files, in the folder {@link #FOLDER}, and a block chosen among those there put in
 * the level with a click. Its rows of the property panel: the name to save under, the button that
 * saves, and the blocks there are.
 */
final class BlockRows {

  /**
   * The folder of the player's blocks among the player's own files; no folder of the game's has its
   * name (docs/adr/0078).
   */
  static final String FOLDER = "byggblock";

  /** The row of the name the chosen objects are saved under. */
  static final String NAME = "blockName";

  /** The row of the button that saves the chosen objects as a block. */
  static final String SAVE = "blockSave";

  /** The row that chooses the block in hand among those saved. */
  static final String BLOCK = "block";

  private BlockRows() {}

  /**
   * The blocks among the player's files that can be read, each with its file, in the order of the
   * folder. One that cannot be read is left out, and the status says so.
   */
  private static List<BlockDef> saved(EditorModel m, List<String> paths) {
    List<BlockDef> blocks = new ArrayList<>();
    for (String file : m.home.list(FOLDER)) {
      String path = FOLDER + "/" + file;
      byte[] bytes = m.home.read(path);
      if (bytes == null) {
        // Gone since the folder was listed.
        continue;
      }
      try {
        blocks.add(Formats.readBlock(new ByteArrayInputStream(bytes), path));
        paths.add(path);
      } catch (FormatException | IllegalArgumentException e) {
        // The player's work: left where it is, named in the status and the log.
        m.logger.log(System.Logger.Level.WARNING, "ett byggblock gick inte att läsa: " + path, e);
        m.status = m.texts.format("editor.blockUnreadable", path);
      }
    }
    return blocks;
  }

  /**
   * The rows of the tool.
   *
   * @param m the editor
   * @return the rows
   */
  static List<PropertyRows.Row> of(EditorModel m) {
    Texts texts = m.texts;
    List<PropertyRows.Row> rows = new ArrayList<>();
    rows.add(
        MissionRows.row(
            NAME,
            texts.get("editor.blockName"),
            texts.get("editor.blockNameHelp"),
            EditorSession.Kind.TEXT,
            m.blockName,
            texts.format("editor.preset", texts.get("editor.blockBase")),
            List.of(),
            List.of(),
            List.of()));
    rows.add(MissionRows.button(SAVE, texts, "editor.blockSave", "editor.blockSaveHelp", ""));
    List<String> paths = new ArrayList<>();
    List<BlockDef> blocks = saved(m, paths);
    List<String> words = new ArrayList<>();
    List<Boolean> chosen = new ArrayList<>();
    List<Object> values = new ArrayList<>();
    for (int i = 0; i < blocks.size(); i++) {
      words.add(blocks.get(i).name());
      chosen.add(paths.get(i).equals(m.blockInHand));
      values.add(paths.get(i));
    }
    rows.add(
        MissionRows.row(
            BLOCK,
            texts.get("editor.blockChoose"),
            texts.get("editor.blockChooseHelp"),
            blocks.isEmpty() ? EditorSession.Kind.INFO : EditorSession.Kind.CHOICE,
            blocks.isEmpty() ? texts.get("editor.blockNone") : nameOf(blocks, paths, m.blockInHand),
            texts.format("editor.preset", texts.get("editor.none")),
            words,
            chosen,
            values));
    return rows;
  }

  private static String nameOf(List<BlockDef> blocks, List<String> paths, String path) {
    int at = paths.indexOf(path);
    return at < 0 ? "" : blocks.get(at).name();
  }

  /**
   * A name typed in the tool's panel: the name the chosen objects are saved under.
   *
   * @param m the editor
   * @param path the row
   * @param text what was typed
   */
  static void enter(EditorModel m, String path, String text) {
    if (!path.equals(NAME)) {
      throw new IllegalArgumentException("the row " + path + " is chosen, not typed");
    }
    m.blockName = text.strip();
  }

  /**
   * A choice in the tool's panel: the button that saves the chosen objects, or a block to put in
   * the level.
   *
   * @param m the editor
   * @param path the row
   * @param value what the choice stands for
   */
  static void choose(EditorModel m, String path, Object value) {
    if (path.equals(SAVE)) {
      save(m);
      return;
    }
    m.blockInHand = (String) value;
    m.status = m.texts.get("editor.blockInHand");
  }

  /** Saves the chosen objects as a block, under the name typed, in the player's files. */
  private static void save(EditorModel m) {
    if (m.selection.isEmpty()) {
      m.status = m.texts.get("editor.blockNeedsChoice");
      return;
    }
    String file = EditorModel.ownFile(m.blockName);
    if (file == null || m.blockName.length() > BlockDef.LONGEST_NAME) {
      m.status = m.texts.format("editor.blockBadName", BlockDef.LONGEST_NAME);
      return;
    }
    String path = FOLDER + "/" + file + ".json";
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeBlock(m.document.block(List.copyOf(m.selection), m.blockName), out);
    if (!m.home.write(path, out.toByteArray())) {
      m.status = m.texts.format("editor.cannotWrite", path);
      return;
    }
    m.blockInHand = path;
    m.status = m.texts.format("editor.blockSaved", m.blockName, path);
  }

  /**
   * A click of the tool on the canvas: the block in hand is put there, its middle at the place, and
   * its objects are chosen.
   *
   * @param m the editor
   * @param at the place, fastened to the grid when snapping is on
   */
  static void click(EditorModel m, Point at) {
    if (m.blockInHand == null) {
      m.status = m.texts.get("editor.blockNoneInHand");
      return;
    }
    BlockDef block;
    byte[] bytes = m.home.read(m.blockInHand);
    if (bytes == null) {
      m.status = m.texts.format("editor.blockUnreadable", m.blockInHand);
      return;
    }
    try {
      block = Formats.readBlock(new ByteArrayInputStream(bytes), m.blockInHand);
    } catch (FormatException | IllegalArgumentException e) {
      m.logger.log(
          System.Logger.Level.WARNING, "ett byggblock gick inte att läsa: " + m.blockInHand, e);
      m.status = m.texts.format("editor.blockUnreadable", m.blockInHand);
      return;
    }
    List<ObjectId> before = new ArrayList<>();
    for (LevelObject object : m.document.objects()) {
      before.add(object.id());
    }
    if (m.apply(new Edit.PlaceBlock(block, at.x(), at.y()))) {
      m.selection.clear();
      for (LevelObject object : m.document.objects()) {
        if (!before.contains(object.id())) {
          m.selection.add(object.id());
        }
      }
      m.status = m.texts.format("editor.blockPlaced", block.name());
    }
  }
}
