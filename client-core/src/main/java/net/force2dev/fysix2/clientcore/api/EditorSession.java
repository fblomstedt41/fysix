package net.force2dev.fysix2.clientcore.api;

import java.util.List;
import net.force2dev.fysix2.clientcore.internal.EditorModel;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;

/**
 * The level editor as the window shows it (FX_R11.01, docs/adr/0058): the level being edited, the
 * models of its panels, the picture of its canvas, and what its buttons, keys and mouse do. The
 * window draws what this returns and reports what the player does; every decision is made here,
 * where it can be tested without a window, and every change of the level goes through the level
 * document, so that it can be undone (FX_R11.05).
 *
 * <p>A campaign is put together beside the level, in a document of its own (FX_R11.19,
 * docs/adr/0074). While the campaign tool is in hand ({@link Tool#CAMPAIGN}), five things are the
 * campaign's and not the level's: {@link Command#UNDO} and {@link Command#REDO} and whether their
 * buttons are lit ({@link #buttons()}), the rows of the property panel ({@link #properties()}), the
 * first lines of {@link #problems()}, and the {@link #title()}. Everything else stays the level's
 * with any tool: {@link Command#NEW}, {@link Command#SAVE} and {@link #saveAsOwn}. The campaign is
 * made new and saved by buttons of its own page.
 *
 * <p>A ship class is built the same way, in a document of its own (FX_R11.20, docs/adr/0118): while
 * the ship tool is in hand ({@link Tool#SHIP}), the same five things are the class's, the canvas
 * shows the class and not the level, and a test play flies the class on the level.
 *
 * <p>The canvas is in pixels with the origin in its lower left corner, as a {@link DrawList} is;
 * the window gives the mouse in the same pixels. The game gives the editor through {@link
 * GameSession#editor()} while the player is in it.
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
    INFO,
    /** A button, which does what its row says: choice 0 presses it (docs/adr/0071). */
    BUTTON
  }

  /**
   * One row of the property panel (FX_R11.06).
   *
   * @param path the row's key, which the panel gives back when it is edited: the field's path in
   *     the level format, such as {@code "radius"} or {@code "waves.1.pause"}; {@code "waves"} for
   *     how many waves there are; names of their own for the group tool's rows and the mission
   *     tool's; and for the campaign tool's page {@code "name"}, {@code "description"}, {@code
   *     "missions.1.after"} and names of its own for its buttons
   * @param label the field's name
   * @param help what the field does
   * @param kind how it is edited
   * @param value its value as text
   * @param unit the unit after the value, or an empty text
   * @param preset the field's default, as a new object or level has it, in words such as {@code
   *     "Förval: 200"}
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
      String preset,
      List<String> choices,
      List<Boolean> chosen) {

    /** Copies the lists. */
    public PropertyRow {
      choices = List.copyOf(choices);
      chosen = List.copyOf(chosen);
    }
  }

  /** What a tool of the canvas does with the mouse (FX_R11.03, FX_R11.04). */
  public enum Tool {
    /**
     * Chooses objects, moves them, and moves, adds and removes a wall's corners or a path's points.
     */
    SELECT,
    /** Turns the chosen objects about their middle. */
    ROTATE,
    /** Scales the chosen objects about their middle. */
    SCALE,
    /** Draws a wall, corner by corner. */
    WALL,
    /** Draws a zone, corner by corner. */
    ZONE,
    /**
     * Draws a path for computer ships, point by point: Enter ends it open, a click on its first
     * point ends it as a loop (FX_R11.23).
     */
    PATH,
    /** Places a planet. */
    BODY,
    /** Places a loose object. */
    FREE_BODY,
    /** Places a start point. */
    SPAWN,
    /** Places a gravity point. */
    GRAVITY_POINT,
    /** Places a landing pad. */
    PAD,
    /** Places a gate. */
    GATE,
    /** Places a cannon turret (FX_R07.03.07). */
    TURRET,
    /** Places a pickup (FX_R07.03.11). */
    PICKUP,
    /** Places an explosive container (FX_R07.03.14). */
    CONTAINER,
    /** Places a mine (FX_R06.04.06). */
    MINE,
    /** Places a ship the computer flies, with a behaviour (FX_R12.06, FX_R12.07). */
    ENEMY,
    /** Places a door, which a mission's events open and close (FX_R07.03.06). */
    DOOR,
    /** Places a cargo, which a ship carries on its tether (FX_R07.03.12). */
    CARGO,
    /** Places a team's flag of Erövra flaggan (FX_R07.03.13, FX_R09.07). */
    FLAG,
    /** Places the ball of Boll (FX_R07.03.13, FX_R09.01.08). */
    BALL,
    /** Places a crystal of Samlarkamp (FX_R07.03.13, FX_R09.01.07). */
    CRYSTAL,
    /** Places a team's base, or a goal of Boll (FX_R07.03.13). */
    BASE,
    /** Places a zone of Håll zonen (FX_R09.01.09). */
    HOLD_ZONE,
    /** Places a mother ship: a large ship in parts that moves by itself (FX_R07.03.17). */
    MOTHER_SHIP,
    /**
     * Draws decor behind the play field, point by point: Enter ends it open, a click on its first
     * point closes it (FX_R11.18, docs/adr/0106).
     */
    DECOR_BACK,
    /** Draws decor in front of the play field, as {@link #DECOR_BACK} does behind it. */
    DECOR_FRONT,
    /**
     * Places a wormhole's mouth, paired with the level's mouth that has no pair (FX_R07.03.15,
     * docs/adr/0115).
     */
    WORMHOLE,
    /**
     * Saves the chosen objects as a building block among the player's own files, and puts the block
     * chosen in the property panel where it is clicked (FX_R11.13, docs/adr/0106).
     */
    BLOCK,
    /**
     * Composes a group of computer ships that a wave sends in: a click on a ship puts it in the
     * group in hand, or takes it out; the property panel shows the group, its ships by class and
     * count, and the waves that send it (FX_R11.22).
     */
    GROUP,
    /**
     * Builds the level's mission in forms (FX_R11.11, docs/adr/0071): the property panel shows the
     * mission's parts, each field chosen among what the format takes, and a click on an object of
     * the level chooses it for the field in hand, or a place for a place.
     */
    MISSION,
    /**
     * Puts a campaign together (FX_R11.19, docs/adr/0074): the property panel shows the campaign's
     * page, its name and description, its missions in order, each with the other missions that open
     * it and buttons that move it up and down and remove it, a list that adds a mission from those
     * there are, and buttons that save the campaign and start a new one. The campaign is a file of
     * its own beside the level: while the tool is in hand, {@link Command#UNDO} and {@link
     * Command#REDO} are the campaign's, and the check's list begins with the campaign's problems.
     */
    CAMPAIGN,
    /** Lets go a probe body: press where, drag its velocity (FX_R11.09). */
    PROBE,
    /** Test plays the level from where it is clicked (FX_R11.01). */
    TEST,
    /**
     * Builds a ship class (FX_R11.20, docs/adr/0118): the property panel shows the class's page,
     * the class it starts from among the game's player classes and the player's own, its name, the
     * values it flies by, each corner of its outline with buttons that add a corner after it and
     * remove it, and buttons that save the class among the player's own files and start a new one;
     * the canvas shows the ship large, with its radius, the reach its corners may have, its centre
     * and its nose. The class is a file of its own beside the level: while the tool is in hand,
     * {@link Command#UNDO} and {@link Command#REDO} are the class's, the check's list begins with
     * what the format refuses in it, and {@link Command#TEST_PLAY} flies it on the level.
     */
    SHIP
  }

  /** What a button of the editor does. */
  public enum Command {
    /** Starts a new level. */
    NEW,
    /**
     * Saves the player's own level under its name, with any tool in hand; a campaign is saved by
     * the button of its page.
     */
    SAVE,
    /**
     * Undoes the latest change: of the level, of the campaign while the campaign tool is in hand,
     * or of the ship class while the ship tool is.
     */
    UNDO,
    /**
     * Does the latest undone change again: of the level, of the campaign while the campaign tool is
     * in hand, or of the ship class while the ship tool is.
     */
    REDO,
    /** Copies the chosen objects. */
    COPY,
    /** Removes the chosen objects. */
    DELETE,
    /** Turns fastening to the grid and to angles on or off. */
    SNAP,
    /** Steps to the next mirror (FX_R11.10). */
    MIRROR,
    /** Shows or hides the gravity field (FX_R11.07). */
    FIELD,
    /** Shows the whole level. */
    FIT,
    /**
     * Test plays the level from its first start point (FX_R11.01), in the ship class being built
     * while the ship tool is in hand (FX_R11.20).
     */
    TEST_PLAY,
    /** Leaves the editor for the main menu. */
    LEAVE
  }

  /**
   * A button of the editor: a command or a tool.
   *
   * @param label its word
   * @param shortcut the key that does the same, or an empty text
   * @param active for a tool, whether it is the tool in use; for a setting, whether it is on
   * @param enabled false when it would do nothing now
   */
  public record Button(String label, String shortcut, boolean active, boolean enabled) {}

  /**
   * A line of a list: the levels to open, the objects, the problems.
   *
   * @param text what the line says
   * @param selected whether it is chosen
   */
  public record ListRow(String text, boolean selected) {}

  /** The headings and field names of the panels. */
  public enum Heading {
    /** Over the levels to open. */
    OPEN,
    /** Over the name to save as. */
    SAVE_AS_OWN,
    /** Over the list of objects. */
    OBJECTS,
    /** Before the search field. */
    SEARCH,
    /** Over the check's problems. */
    PROBLEMS,
    /** Over the readings at the cursor. */
    READING,
    /** Before the speed of a pass. */
    PASS_SPEED,
    /** Before the time slider. */
    TIME
  }

  /** The editor's logic; the game compares it to know a new visit from the same. */
  final EditorModel model;

  /** The player's text size, from the settings, when the editor was opened. */
  private final double textScale;

  EditorSession(EditorModel model, double textScale) {
    this.model = model;
    this.textScale = textScale;
  }

  /**
   * How large the editor's panel draws its text (FX_R16.15): the player's text size, up to {@link
   * ScreenLayout#EDITOR_MOST_SCALE}, so that the canvas keeps room. The panel grows with it, so its
   * rows fit as at the standard size ({@link ScreenLayout#editorPanelWidth}).
   *
   * @return the size, 1 for the standard size
   */
  public double textScale() {
    return ScreenLayout.editorScale(textScale);
  }

  /**
   * The editor's title: the level's file, its mission's when it has one, and whether they have
   * changes not saved. With the campaign tool in hand and a campaign in it, the title is the
   * campaign's instead: its name, its file or that it has none yet, and whether it has changes not
   * saved (docs/adr/0074, addendum 2026-12-03).
   *
   * @return the title
   */
  public String title() {
    return model.title();
  }

  /**
   * The file last asked to be opened, as {@link #levels()} names it, so that the window's list of
   * files can show it whoever asked (docs/adr/0074, addendum 2026-12-03).
   *
   * @return the file's line of {@link #levels()}; empty before any is asked for
   */
  public String opened() {
    return model.askedFor();
  }

  /**
   * What the editor last has to say: what was done, or why it could not be.
   *
   * @return the line, empty when there is nothing to say
   */
  public String status() {
    return model.status();
  }

  /**
   * The keys of the editor, for a line of help (FX_R11.17).
   *
   * @return the help line
   */
  public String help() {
    return model.help();
  }

  /**
   * A heading of a panel.
   *
   * @param heading which
   * @return its words
   */
  public String heading(Heading heading) {
    return model.heading(heading);
  }

  /**
   * The command buttons, in the order of {@link Command}. Undo and Redo are enabled by the level's
   * steps, or by the campaign's while the campaign tool is in hand.
   *
   * @return the buttons
   */
  public List<Button> buttons() {
    return model.buttons();
  }

  /**
   * The tool buttons, in the order of {@link Tool}.
   *
   * @return the buttons; the tool in use is active
   */
  public List<Button> tools() {
    return model.tools();
  }

  /**
   * Does what a button does.
   *
   * @param command the button's command
   */
  public void command(Command command) {
    model.command(command);
  }

  /**
   * Takes a tool in hand.
   *
   * @param tool the tool
   */
  public void tool(Tool tool) {
    model.tool(tool);
  }

  /**
   * A key pressed while the editor has the keyboard, for its shortcuts (FX_R11.17): see {@link
   * #help()}.
   *
   * @param key the key's name, as libGDX names it, such as {@code "Z"} or {@code "Escape"}
   * @param control whether Ctrl or Cmd is held
   * @param shift whether Shift is held
   * @return whether the key did something
   */
  public boolean key(String key, boolean control, boolean shift) {
    return model.key(key, control, shift);
  }

  /**
   * A mouse button pressed on the canvas.
   *
   * @param x pixels from the canvas's left edge
   * @param y pixels from its lower edge
   * @param button 0 the main button, 1 the other, 2 the middle
   * @param shift whether Shift is held, which adds to the chosen objects
   */
  public void pointerDown(float x, float y, int button, boolean shift) {
    model.pointerDown(x, y, button, shift);
  }

  /**
   * The mouse moved on the canvas with a button held. Without a {@link #pointerDown} first, such as
   * after a press on the overview map, it moves nothing.
   *
   * @param x pixels from the canvas's left edge
   * @param y pixels from its lower edge
   */
  public void pointerDragged(float x, float y) {
    model.pointerDragged(x, y);
  }

  /**
   * A mouse button let go on the canvas: the end of a drag, or a click of the tool. Without a
   * {@link #pointerDown} first it does nothing, so a press elsewhere that is let go on the canvas
   * is no click.
   *
   * @param x pixels from the canvas's left edge
   * @param y pixels from its lower edge
   * @param button the button
   */
  public void pointerUp(float x, float y, int button) {
    model.pointerUp(x, y, button);
  }

  /**
   * The mouse moved on the canvas with no button held: where the readings are taken.
   *
   * @param x pixels from the canvas's left edge
   * @param y pixels from its lower edge
   */
  public void pointerMoved(float x, float y) {
    model.pointerMoved(x, y);
  }

  /**
   * The mouse wheel turned over the canvas: zooms about the mouse.
   *
   * @param amount clicks of the wheel; positive away from the player, which zooms out
   */
  public void scrolled(float amount) {
    model.scrolled(amount);
  }

  /**
   * The canvas as it is to be drawn: the level, the chosen objects, what the tool is doing, the
   * mirror lines, and the aids that are shown. The size given is the size the mouse is read against
   * until the next call, and the first call shows the whole level.
   *
   * @param width the canvas's width in pixels
   * @param height its height
   * @return what to draw
   */
  public DrawList canvas(int width, int height) {
    return model.canvas(width, height);
  }

  /**
   * The overview map: the whole level and the part the canvas shows (FX_R11.17).
   *
   * @param width the map's width in pixels
   * @param height its height
   * @return what to draw
   */
  public DrawList overview(int width, int height) {
    return model.overview(width, height);
  }

  /**
   * The overview map clicked: the canvas is moved to show the point of the level drawn there.
   *
   * @param x pixels from the map's left edge
   * @param y pixels from its lower edge
   * @param width the map's width in pixels, as given to {@link #overview}
   * @param height its height
   */
  public void overviewClicked(float x, float y, int width, int height) {
    model.overviewClicked(x, y, width, height);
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
   * The rows of the property panel, made from the level format's schema: the chosen object's, or
   * the level's own when nothing is chosen, with its waves when it is made for the mode Waves; with
   * the group tool in hand, the group's; with the mission tool, the mission's forms; with the
   * campaign tool, the campaign's page. A field that names an object, as a computer ship's path,
   * zone or ship to escort, is chosen among the level's objects of that kind (FX_R12.07).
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
   * The files that can be opened: the shipped levels, then the player's own (FX_R11.26); the
   * missions, shipped and own, each opened with its level (docs/adr/0071); and the campaigns,
   * shipped and own, each opened in the campaign tool (docs/adr/0074).
   *
   * @return their names
   */
  public List<String> levels() {
    return model.levels();
  }

  /**
   * Opens a level, a mission with its level, or a campaign. With changes not saved, the first time
   * only warns. A campaign opened leaves the level as it is, and a level opened the campaign.
   *
   * @param index its place in {@link #levels()}
   */
  public void open(int index) {
    model.open(index);
  }

  /**
   * Saves the level as one of the player's own, under a name, so that the game offers it at once
   * (FX_R11.02).
   *
   * @param name the name typed; letters, digits and dashes make the file's name
   */
  public void saveAsOwn(String name) {
    model.saveAsOwn(name);
  }

  /**
   * Finds objects by name, for the object list (FX_R11.24).
   *
   * @param query any part of a name; empty for all
   */
  public void search(String query) {
    model.search(query);
  }

  /**
   * The object list: the level's objects whose names hold what is searched for.
   *
   * @return the lines; the chosen objects are selected
   */
  public List<ListRow> objects() {
    return model.objects();
  }

  /**
   * Chooses an object of the list and moves the canvas to show it (FX_R11.24).
   *
   * @param row its line in {@link #objects()}
   */
  public void goTo(int row) {
    model.goTo(row);
  }

  /**
   * The check's errors and warnings (FX_R11.12, FX_R11.27); with the campaign tool in hand, the
   * campaign's problems first (FX_R11.19).
   *
   * @return the lines
   */
  public List<ListRow> problems() {
    return model.problems();
  }

  /**
   * Chooses the object a problem is about and moves the canvas to it; a problem of the mission's
   * takes the mission tool with its goal or event in hand. A problem of the campaign's, listed
   * while its tool is in hand, is about what its page already shows, and choosing it does nothing.
   *
   * @param row its line in {@link #problems()}
   */
  public void showProblem(int row) {
    model.showProblem(row);
  }

  /**
   * The readings at the mouse (FX_R11.25): the escape speed, the speed of a circular orbit, and how
   * far a pass at the given speed turns.
   *
   * @return the lines; empty when the mouse is not on the canvas
   */
  public List<String> reading() {
    return model.reading();
  }

  /**
   * The speed of the pass the readings measure.
   *
   * @return the speed in e/s, as text
   */
  public String passSpeed() {
    return model.passSpeed();
  }

  /**
   * Sets the speed of the pass the readings measure.
   *
   * @param text the speed in e/s, typed
   */
  public void passSpeed(String text) {
    model.passSpeed(text);
  }

  /**
   * The game time the canvas shows the bodies at (FX_R11.08).
   *
   * @return seconds from the start of a match
   */
  public double time() {
    return model.time();
  }

  /**
   * How far the time slider goes: the longest lap of a body, or a minute.
   *
   * @return seconds
   */
  public double timeSpan() {
    return model.timeSpan();
  }

  /**
   * Moves the time slider.
   *
   * @param seconds the game time to show the bodies at
   */
  public void time(double seconds) {
    model.time(seconds);
  }

  /**
   * The level as it is now.
   *
   * @return the level
   */
  public LevelDef level() {
    return model.level();
  }

  /**
   * The mission edited with the level, as it is now (FX_R11.11, docs/adr/0071).
   *
   * @return the mission, or null when the level is edited without one
   */
  public MissionDef mission() {
    return model.mission();
  }
}
