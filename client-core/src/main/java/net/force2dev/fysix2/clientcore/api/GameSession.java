package net.force2dev.fysix2.clientcore.api;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.force2dev.fysix2.clientcore.internal.EditorModel;
import net.force2dev.fysix2.clientcore.internal.GameData;
import net.force2dev.fysix2.clientcore.internal.GameFlow;
import net.force2dev.fysix2.clientcore.internal.Texts;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.session.api.Replay;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The game as the program runs it: the menus, the duel, the pause, the results and the settings, as
 * states (FX_R16.04). The window program reports keys to {@link #input()}, carries the game forward
 * by the time of each frame and draws what it returns; everything the game decides is decided here,
 * where it can be tested without a window.
 */
public final class GameSession {

  /**
   * What the game needs from the program around it.
   *
   * @param logger where errors are logged
   * @param audio where sounds are played
   * @param build the program's version, which every recording carries (FX_R18.23)
   * @param recordings is given the recording of every duel that ends, played out or left
   *     (FX_R18.09)
   * @param home the player's own files: settings, best times, profiles and own levels (FX_R19.09)
   */
  public record Environment(
      System.Logger logger,
      AudioPort audio,
      String build,
      Consumer<Replay> recordings,
      HomeFiles home) {}

  private final GameFlow flow;

  /** The editor's session, made once per visit to the editor. */
  private EditorSession editor;

  private GameSession(GameFlow flow) {
    this.flow = flow;
  }

  /**
   * Opens the game at its main menu, with the player's settings from the player's own files, or the
   * shipped ones when there are none. Never throws for a missing or broken file: a broken game file
   * is named, and the game can only be left (FX_R07.10); a broken file of the player's is set aside
   * and the main menu says so (FX_R19.10).
   *
   * @param assets reads the game's files
   * @param environment what the game needs from the program around it
   * @return the game
   */
  public static GameSession open(LabSession.Assets assets, Environment environment) {
    Map<String, Texts> languages = null;
    GameData data = null;
    String failure = "";
    try {
      // The texts first, so that a broken game file is named in the player's language.
      languages = Texts.read(assets::read);
      data = GameData.read(assets::read);
    } catch (FormatException | IllegalArgumentException e) {
      environment.logger().log(System.Logger.Level.ERROR, "Spelet kan inte startas", e);
      failure = e.getMessage();
    }
    return new GameSession(new GameFlow(data, languages, failure, environment));
  }

  /**
   * Where keys and gamepads are reported. It is replaced when the controls are changed in the
   * settings, so ask for it each frame.
   *
   * @return the input mapper of the settings in force
   */
  public InputMapper input() {
    return flow.input();
  }

  /**
   * Carries the game forward by the time of one frame: acts on the keys pressed and runs the match
   * when one is being played and not paused. An error in the frame does not end the program: it is
   * logged once, and the game goes on at the main menu, which says what happened (FX_R19.06). The
   * same error is logged again once a frame has gone through without one.
   *
   * @param seconds the time since the previous frame
   */
  public void frame(double seconds) {
    try {
      flow.frame(seconds);
    } catch (RuntimeException e) {
      flow.fail(e);
      return;
    }
    flow.wentThrough();
  }

  /**
   * The menu to show, on its own or over the paused match, as a window of the size the game opens
   * with shows it ({@link ScreenLayout#REFERENCE_WIDTH} by {@link ScreenLayout#REFERENCE_HEIGHT}).
   *
   * @return the menu, or null while a match is being played
   */
  public MenuScreen menu() {
    return flow.menu();
  }

  /**
   * The menu to show in a window of a given size, at the player's text size. Its lists are fitted
   * to the window ({@link ScreenLayout.Menu}, docs/adr/0070): the campaign beside the setup's rows
   * shows the missions round the one chosen, with a line for how many more lie above and below; a
   * line too wide for its place is cut; and lines under the rows that there is no room for above
   * the key help are left out, with a last line that says how many.
   *
   * @param width the window's width in pixels
   * @param height the window's height in pixels
   * @return the menu, or null while a match is being played
   */
  public MenuScreen menu(int width, int height) {
    return flow.menu(width, height);
  }

  /**
   * What is drawn behind the menu, under its text: behind the main menu line art, a planet with its
   * rim and the edge of its pull, a moon and a ship (docs/adr/0100); behind a menu shown over a
   * match, the pause or the results, a backdrop of the ground's colour round its text, so that it
   * reads over the world (FX_R16.20, docs/adr/0103); behind any other menu nothing.
   *
   * @param width the window's width in pixels
   * @param height the window's height in pixels
   * @return the shapes, in the window's pixels, origin lower left
   */
  public DrawList menuArt(int width, int height) {
    return flow.menuArt(width, height);
  }

  /**
   * The menu shown now as it is to be drawn, in the cockpit look (docs/adr/0125): its title, its
   * rows in panels with the selected one lit, the text under and beside them and the key help, each
   * text placed in its face; where the rows stand in groups and the window has room, a panel for
   * each group side by side. The painters draw it as it is.
   *
   * @param width the window's width in pixels
   * @param height the window's height in pixels
   * @return the drawing, or null while a match is being played
   */
  public InterfaceDrawing menuDrawing(int width, int height) {
    return flow.menuDrawing(width, height);
  }

  /**
   * The frame the interface is drawn in over the whole window: the menus, their art and backdrops,
   * drawn through the glow as the world is (FX_R16.16, docs/adr/0103), in the colours for the
   * player's colour vision; no fronts and no light, which fall on the world only.
   *
   * @param width the window's width in pixels
   * @param height the window's height in pixels
   * @return the frame
   */
  public FrameContext menuFrame(int width, int height) {
    return new FrameContext(width, height, List.of(), List.of(), flow.glow(), colours());
  }

  /**
   * The colours to draw in, for the player's colour vision (FX_R16.10): the menus, the displays,
   * the radar and the editor's canvas take them, as the panes' frames do.
   *
   * @return the choice in the settings
   */
  public ColourVision colours() {
    return ColourVision.of(flow.settings().colourVision());
  }

  /**
   * Tells whether a match is to be drawn: while it is played, paused, or ending.
   *
   * @return true when there is a match on the screen
   */
  public boolean matchVisible() {
    return flow.match() != null;
  }

  /**
   * The world of the match on the screen.
   *
   * @return the view
   * @throws IllegalStateException when there is no match
   */
  public WorldView view() {
    if (flow.match() == null) {
      throw new IllegalStateException("no match is being played");
    }
    return flow.matchView();
  }

  /**
   * The panes of the screen while a match is on it: one, or one per player when the screen is split
   * (FX_R08.12).
   *
   * @param width width of the screen in pixels
   * @param height height of the screen in pixels
   * @return the panes; empty when there is no match. While a menu is shown over the match the panes
   *     have no heads-up display and no radar, so that they and the menu do not cover each other.
   *     An error while the panes are made is handled as one in {@link #frame}: none are returned
   */
  public List<GamePane> panes(int width, int height) {
    if (flow.match() == null) {
      return List.of();
    }
    List<GamePane> panes;
    try {
      panes = flow.match().panes(width, height);
    } catch (RuntimeException e) {
      flow.fail(e);
      return List.of();
    }
    if (flow.menu() == null) {
      return panes;
    }
    // A menu over the match, the pause or the results, takes the place of the displays.
    List<GamePane> plain = new java.util.ArrayList<>();
    for (GamePane pane : panes) {
      plain.add(
          new GamePane(
              pane.x(),
              pane.y(),
              pane.width(),
              pane.height(),
              pane.scene(),
              pane.rings(),
              pane.lights(),
              pane.glow(),
              pane.colours(),
              new DrawList(),
              List.of(),
              new InterfaceDrawing(List.of(), List.of())));
    }
    return plain;
  }

  /**
   * The panes of the duel of bots played behind the main menu (FX_R16.13, docs/adr/0133): the world
   * only, without displays and radar, to be drawn under the menu, which {@link #menuArt} dims. The
   * duel starts once the main menu has been drawn, and stops when an item is chosen.
   *
   * @param width width of the screen in pixels
   * @param height height of the screen in pixels
   * @return the panes; empty when none is played, as on every screen but the main menu, and with
   *     fewer flashes. An error while the panes are made is handled as one in {@link #frame}: none
   *     are returned, and the duel is not played again (docs/adr/0135)
   */
  public List<GamePane> demoPanes(int width, int height) {
    try {
      return flow.demoPanes(width, height);
    } catch (RuntimeException e) {
      flow.fail(e);
      return List.of();
    }
  }

  /**
   * The settings in force.
   *
   * @return the settings
   */
  public SettingsDef settings() {
    return flow.settings();
  }

  /**
   * Tells whether the player chose to leave the game.
   *
   * @return true from the moment "Avsluta" was chosen
   */
  public boolean quitRequested() {
    return flow.quitRequested();
  }

  /**
   * The level editor, while the player is in it (FX_R11.01). The window then draws the editor and
   * gives it the mouse and the keys, instead of the menus.
   *
   * @return the editor, or null when the player is elsewhere in the game
   */
  public EditorSession editor() {
    EditorModel model = flow.editor();
    if (model == null) {
      // Let go of the last level and its history once the editor is left.
      editor = null;
      return null;
    }
    if (editor == null || editor.model != model) {
      editor = new EditorSession(model, flow.settings().textScale());
    }
    return editor;
  }

  /**
   * Tells whether the player chose the flight lab from the main menu; asking clears it.
   *
   * @return true once per choice
   */
  public boolean takeLabRequest() {
    return flow.takeLabRequest();
  }
}
