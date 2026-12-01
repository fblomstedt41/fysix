package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.Schema;
import net.force2dev.fysix2.format.api.LevelDef;

/**
 * The editor's window as logic (docs/adr/0058): the level being edited, what the panels show, and
 * what the buttons and keys do. Every change goes through the document's edits, so every change can
 * be undone (FX_R11.05).
 */
public final class EditorModel {

  private final Texts texts;
  private final Schema schema;
  private LevelDocument document;
  private String status = "";
  private boolean leave;
  private boolean warnedOfLeaving;

  /**
   * Opens the editor on a new level.
   *
   * @param data the game's files
   * @param texts the interface's words in the language in force
   */
  public EditorModel(GameData data, Texts texts) {
    this.texts = texts;
    this.schema = Schema.of(data.editorDefaults);
    this.document = LevelDocument.create(data.editorDefaults);
  }

  /**
   * The editor's title: the level's name, and whether it has changes not saved.
   *
   * @return the title
   */
  public String title() {
    String name = document.fileName() == null ? texts.get("editor.newLevel") : document.fileName();
    return texts.format(document.modified() ? "editor.titleModified" : "editor.title", name);
  }

  /**
   * The heading of the property panel.
   *
   * @return what the panel shows the properties of
   */
  public String propertiesTitle() {
    return texts.format("editor.propertiesOf", texts.get("editor.theLevel"));
  }

  /**
   * The rows of the property panel.
   *
   * @return the level's fields
   */
  public List<EditorSession.PropertyRow> properties() {
    List<EditorSession.PropertyRow> shown = new ArrayList<>();
    for (PropertyRows.Row row : rows()) {
      shown.add(row.shown());
    }
    return shown;
  }

  private List<PropertyRows.Row> rows() {
    LevelDef level = document.level();
    List<String> bodies = new ArrayList<>();
    level.bodies().forEach(body -> bodies.add(body.id()));
    return new PropertyRows(schema, texts, bodies).of(level);
  }

  private PropertyRows.Row row(String path) {
    for (PropertyRows.Row row : rows()) {
      if (row.shown().path().equals(path)) {
        return row;
      }
    }
    throw new IllegalArgumentException("the panel has no row " + path);
  }

  /**
   * Sets a number or a text typed in the panel.
   *
   * @param path the row's path
   * @param text what was typed
   */
  public void enter(String path, String text) {
    PropertyRows.Row row = row(path);
    if (row.shown().kind() == EditorSession.Kind.NUMBER) {
      Double number = PropertyRows.parse(text);
      if (number == null) {
        status = texts.format("editor.notANumber", row.shown().label(), text);
        return;
      }
      set(path, number);
    } else if (row.shown().kind() == EditorSession.Kind.TEXT) {
      set(path, text);
    } else {
      throw new IllegalArgumentException("the row " + path + " is chosen, not typed");
    }
  }

  /**
   * Chooses in the panel: a choice of a list, yes or no, or one of several that are on or off.
   *
   * @param path the row's path
   * @param index the choice, from 0; for yes or no, 1 is yes
   */
  public void choose(String path, int index) {
    PropertyRows.Row row = row(path);
    Object value = row.values().get(index);
    if (row.shown().kind() == EditorSession.Kind.CHOICES) {
      List<Object> chosen = new ArrayList<>();
      for (int i = 0; i < row.values().size(); i++) {
        boolean on = row.shown().chosen().get(i);
        if (i == index ? !on : on) {
          chosen.add(row.values().get(i));
        }
      }
      value = chosen;
    }
    set(path, value);
  }

  private void set(String path, Object value) {
    apply(new Edit.SetLevelField(path, value));
  }

  private void apply(Edit edit) {
    try {
      document.apply(edit);
      status = "";
      warnedOfLeaving = false;
    } catch (IllegalArgumentException e) {
      failed(e);
    }
  }

  /** Passes a refused edit's reason on to the status line, where the player reads it. */
  private void failed(IllegalArgumentException e) {
    status = texts.format("editor.refused", e.getMessage());
  }

  /** Undoes the latest change. */
  public void undo() {
    if (document.canUndo()) {
      document.undo();
      status = "";
    } else {
      status = texts.get("editor.nothingToUndo");
    }
  }

  /** Does the latest undone change again. */
  public void redo() {
    if (document.canRedo()) {
      document.redo();
      status = "";
    } else {
      status = texts.get("editor.nothingToRedo");
    }
  }

  /**
   * Whether there is something to undo.
   *
   * @return true when undo would change the level
   */
  public boolean canUndo() {
    return document.canUndo();
  }

  /**
   * Whether there is something to do again.
   *
   * @return true when redo would change the level
   */
  public boolean canRedo() {
    return document.canRedo();
  }

  /** Leaves the editor. With changes not saved, the first time only warns. */
  public void leave() {
    if (document.modified() && !warnedOfLeaving) {
      warnedOfLeaving = true;
      status = texts.get("editor.unsavedLeave");
      return;
    }
    leave = true;
  }

  /**
   * Whether the editor is to be left; asking clears it.
   *
   * @return true once per leaving
   */
  public boolean takeLeave() {
    boolean asked = leave;
    leave = false;
    return asked;
  }

  /**
   * What the editor last has to say: why a change was refused, or what was done.
   *
   * @return the line, empty when there is nothing to say
   */
  public String status() {
    return status;
  }

  /**
   * The word for a button.
   *
   * @param key the key of its text
   * @return the word
   */
  public String word(String key) {
    return texts.get(key);
  }

  /**
   * The level as it is now.
   *
   * @return the level
   */
  public LevelDef level() {
    return document.level();
  }
}
