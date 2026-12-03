package net.force2dev.fysix2.editorcore.api;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import net.force2dev.fysix2.editorcore.internal.CampaignEdits;
import net.force2dev.fysix2.format.api.CampaignChecks;
import net.force2dev.fysix2.format.api.CampaignDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;

/**
 * A campaign being put together in the editor (FX_R11.19, docs/adr/0074): its name and its
 * description, its missions in order, and for each the missions that open it. Every change is a
 * step that can be undone and done again, as many as a level's ({@link #UNDO_STEPS}); a change that
 * leaves the campaign as it was is no step, and one that is refused changes nothing. The document
 * reads and writes the campaign's file as bytes, through the format; where the file lies, and which
 * mission files there are, is the program's business.
 *
 * <p>A campaign names its missions by the paths of their files and is a file of its own
 * (docs/adr/0070), so it is edited by itself, beside the level and not in its history.
 *
 * <p>A document is used from one thread.
 */
public final class CampaignDocument {

  /** How many changes can be undone: as many as of a level. */
  public static final int UNDO_STEPS = LevelDocument.UNDO_STEPS;

  private final Deque<CampaignDef> undo = new ArrayDeque<>();
  private final Deque<CampaignDef> redo = new ArrayDeque<>();
  private CampaignDef state;
  private CampaignDef saved;
  private String fileName;

  private CampaignDocument(CampaignDef campaign, String fileName) {
    this.state = campaign;
    this.saved = campaign;
    this.fileName = fileName;
  }

  /**
   * A new campaign, not yet saved: a name, no description and no mission. The format takes it once
   * it has a mission.
   *
   * @param name the name it starts with, which the builder changes
   * @return the document
   * @throws IllegalArgumentException when the name is null
   */
  public static CampaignDocument create(String name) {
    return new CampaignDocument(
        CampaignEdits.named(new CampaignDef(FormatVersion.CAMPAIGN, "", "", List.of()), name),
        null);
  }

  /**
   * Opens a campaign file, read by the format's reader.
   *
   * @param file the bytes of the file
   * @param fileName the file's name, used in error messages
   * @return the document
   * @throws FormatException naming the file and the field when the file cannot be read
   */
  public static CampaignDocument open(byte[] file, String fileName) {
    return new CampaignDocument(
        Formats.readCampaign(new ByteArrayInputStream(file), fileName), fileName);
  }

  /**
   * The campaign as it is now.
   *
   * @return the campaign, which may be unfinished
   */
  public CampaignDef campaign() {
    return state;
  }

  /**
   * Gives the campaign a name, which the player is shown.
   *
   * @param name the name; an empty one is for the check to list
   * @throws IllegalArgumentException when it is null
   */
  public void setName(String name) {
    step(CampaignEdits.named(state, name));
  }

  /**
   * Gives the campaign its description, what the player is told of it.
   *
   * @param description the text, maybe empty
   * @throws IllegalArgumentException when it is null
   */
  public void setDescription(String description) {
    step(CampaignEdits.described(state, description));
  }

  /**
   * Adds a mission last in the campaign, open from the start.
   *
   * @param mission the path of the mission's file, such as {@code missions/prov.json}
   * @throws IllegalArgumentException when the path is empty or the mission is in the campaign
   *     already; the campaign is then unchanged
   */
  public void add(String mission) {
    step(CampaignEdits.added(state, mission));
  }

  /**
   * Takes a mission out of the campaign. A mission it opened goes on naming it, as it was chosen,
   * for the check to list ({@link CampaignCheck}) and the builder to choose anew.
   *
   * @param index the mission's place in the campaign, from 0
   * @throws IllegalArgumentException when the campaign has no such mission
   */
  public void remove(int index) {
    step(CampaignEdits.removed(state, index));
  }

  /**
   * Moves a mission in the campaign's order. What opens each mission stays as it was chosen; a
   * mission moved above one that opens it is for the check to list.
   *
   * @param index the mission's place in the campaign, from 0
   * @param places how many places down; negative for up
   * @throws IllegalArgumentException when the campaign has no such mission, or no such place to
   *     move it to; the campaign is then unchanged
   */
  public void move(int index, int places) {
    step(CampaignEdits.moved(state, index, places));
  }

  /**
   * Chooses whether a mission is opened by another: the mission is locked until every mission that
   * opens it is won (docs/adr/0070).
   *
   * @param index the mission's place in the campaign, from 0
   * @param by the path of the other mission
   * @param opens true to have the other open it, false to have it no longer do so
   * @throws IllegalArgumentException when the campaign has no such mission, or the other is to open
   *     it and is the mission itself or no mission of the campaign; the campaign is then unchanged
   */
  public void setOpenedBy(int index, String by, boolean opens) {
    step(CampaignEdits.opened(state, index, by, opens));
  }

  /** Makes a change a step to undo; a change that leaves the campaign as it was makes none. */
  private void step(CampaignDef next) {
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
   * Whether there is a change to undo.
   *
   * @return true when {@link #undo()} would change something
   */
  public boolean canUndo() {
    return !undo.isEmpty();
  }

  /**
   * Whether there is an undone change to do again.
   *
   * @return true when {@link #redo()} would change something
   */
  public boolean canRedo() {
    return !redo.isEmpty();
  }

  /**
   * Undoes the latest change that is not undone.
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
   * Does the latest undone change again.
   *
   * @throws IllegalStateException when there is none, or a change has been made since the undo
   */
  public void redo() {
    if (redo.isEmpty()) {
      throw new IllegalStateException("nothing to do again");
    }
    undo.push(state);
    state = redo.pop();
  }

  /**
   * The name of the file the campaign was opened from or last saved as.
   *
   * @return the name, or null for a new campaign not yet saved
   */
  public String fileName() {
    return fileName;
  }

  /**
   * Whether the campaign differs from what was made, opened or last saved.
   *
   * @return true when there is something to save
   */
  public boolean modified() {
    return !state.equals(saved);
  }

  /**
   * The campaign as a file, the first half of saving it: written by the format's writer, after the
   * format's check ({@code CampaignChecks.structure}), so that the file reads back equal. The
   * program writes the bytes and calls {@link #saved} once they are written. Whether the missions
   * it names are there is the check's to list ({@link CampaignCheck}), and does not stop the
   * saving.
   *
   * @param name the file's name, for the error message
   * @return the bytes of the file
   * @throws FormatException naming the field when the format refuses the campaign: no name, no
   *     mission, a mission listed twice, or a mission opened by one that is not listed before it
   *     (one outside the campaign, itself, or one listed after it) or that it names twice
   */
  public byte[] file(String name) {
    CampaignDef campaign = CampaignChecks.structure(state, name);
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeCampaign(campaign, out);
    return out.toByteArray();
  }

  /**
   * Marks the campaign as it is now saved under a name, which it keeps: the second half of saving
   * it, once the bytes from {@link #file} are written.
   *
   * @param name the file's name
   */
  public void saved(String name) {
    fileName = name;
    saved = state;
  }
}
