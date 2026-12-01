package net.force2dev.fysix2.clientcore.api;

import java.util.List;
import net.force2dev.fysix2.clientcore.internal.EditorModel;
import net.force2dev.fysix2.format.api.LevelDef;

/**
 * The level editor as the window shows it (FX_R11.01, docs/adr/0058): the level being edited, the
 * models of its panels, and what its buttons and keys do. The window draws what this returns and
 * reports what the player does; every decision is made here, where it can be tested without a
 * window, and every change goes through the level document, so that it can be undone (FX_R11.05).
 *
 * <p>The game gives the editor through {@link GameSession#editor()} while the player is in it.
 */
public final class EditorSession {

  /** How a row of the property panel is edited. */
  public enum Kind {
    /** A number, typed. */
    NUMBER,
    /** A text, typed. */
    TEXT,
    /** Yes or no: choice 0 is no, choice 1 yes. */
    FLAG,
    /** One of a list of choices. */
    CHOICE,
    /** Any of a list of choices, each on or off. */
    CHOICES,
    /** Shown, not edited here. */
    INFO
  }

  /**
   * One row of the property panel (FX_R11.06).
   *
   * @param path the field's path in the level format, which the panel gives back when it is edited
   * @param label the field's name
   * @param help what the field does
   * @param kind how it is edited
   * @param value its value as text
   * @param unit the unit after the value, or an empty text
   * @param choices for a choice, the words of the choices
   * @param chosen for a choice, which of them are chosen
   */
  public record PropertyRow(
      String path,
      String label,
      String help,
      Kind kind,
      String value,
      String unit,
      List<String> choices,
      List<Boolean> chosen) {

    /** Copies the lists. */
    public PropertyRow {
      choices = List.copyOf(choices);
      chosen = List.copyOf(chosen);
    }
  }

  /** What a button of the editor does. */
  public enum Command {
    /** Undoes the latest change. */
    UNDO,
    /** Does the latest undone change again. */
    REDO,
    /** Leaves the editor for the main menu. */
    LEAVE
  }

  /**
   * A button of the editor.
   *
   * @param command what it does
   * @param label its word
   * @param enabled false when it would do nothing now
   */
  public record Button(Command command, String label, boolean enabled) {}

  private final EditorModel model;

  EditorSession(EditorModel model) {
    this.model = model;
  }

  /**
   * The editor's title: the level's file and whether it has changes not saved.
   *
   * @return the title
   */
  public String title() {
    return model.title();
  }

  /**
   * The heading of the property panel.
   *
   * @return what the panel shows the properties of
   */
  public String propertiesTitle() {
    return model.propertiesTitle();
  }

  /**
   * The rows of the property panel, made from the level format's schema.
   *
   * @return the rows
   */
  public List<PropertyRow> properties() {
    return model.properties();
  }

  /**
   * Sets a number or a text typed in the panel. A number that cannot be read is not set, and the
   * status says why.
   *
   * @param path the row's path
   * @param text what was typed
   */
  public void enter(String path, String text) {
    model.enter(path, text);
  }

  /**
   * Chooses in the panel: one of a list, yes or no (1 is yes), or one of several turned on or off.
   *
   * @param path the row's path
   * @param index the choice, from 0
   */
  public void choose(String path, int index) {
    model.choose(path, index);
  }

  /**
   * The editor's buttons.
   *
   * @return the buttons, in the order they are shown
   */
  public List<Button> buttons() {
    return List.of(
        new Button(Command.UNDO, model.word("editor.undo"), model.canUndo()),
        new Button(Command.REDO, model.word("editor.redo"), model.canRedo()),
        new Button(Command.LEAVE, model.word("editor.leave"), true));
  }

  /**
   * Does what a button does.
   *
   * @param command the button's command
   */
  public void command(Command command) {
    switch (command) {
      case UNDO -> model.undo();
      case REDO -> model.redo();
      case LEAVE -> model.leave();
    }
  }

  /**
   * A key pressed while the editor has the keyboard, for its shortcuts: Ctrl+Z undoes, Ctrl+Y and
   * Ctrl+Shift+Z redo, Escape leaves.
   *
   * @param key the key's name, as libGDX names it, such as {@code "Z"} or {@code "Escape"}
   * @param control whether Ctrl or Cmd is held
   * @param shift whether Shift is held
   * @return whether the key did something
   */
  public boolean key(String key, boolean control, boolean shift) {
    if (control && key.equals("Z")) {
      command(shift ? Command.REDO : Command.UNDO);
      return true;
    }
    if (control && key.equals("Y")) {
      command(Command.REDO);
      return true;
    }
    if (!control && key.equals("Escape")) {
      command(Command.LEAVE);
      return true;
    }
    return false;
  }

  /**
   * What the editor last has to say: why a change was refused, or what was done.
   *
   * @return the line, empty when there is nothing to say
   */
  public String status() {
    return model.status();
  }

  /**
   * The level as it is now.
   *
   * @return the level
   */
  public LevelDef level() {
    return model.level();
  }
}
