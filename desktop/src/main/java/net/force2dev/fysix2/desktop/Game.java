package net.force2dev.fysix2.desktop;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import java.lang.System.Logger;
import java.util.List;
import java.util.function.Consumer;
import net.force2dev.fysix2.client.gdx.audio.GdxAudio;
import net.force2dev.fysix2.client.gdx.editor.EditorScreen;
import net.force2dev.fysix2.client.gdx.editor.EditorSkin;
import net.force2dev.fysix2.client.gdx.input.GdxGamepads;
import net.force2dev.fysix2.client.gdx.render.ScreenPainter;
import net.force2dev.fysix2.client.gdx.render.TextPainter;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.GameSession;
import net.force2dev.fysix2.clientcore.api.LabSession;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.session.api.Replay;

/**
 * The game's window. Only wiring lives here: keys and gamepads go to the game, the game is carried
 * forward by the time of each frame, and its menus and panes are drawn. Everything the game decides
 * is in {@link GameSession}.
 */
final class Game extends ApplicationAdapter {

  private static final Logger LOG = System.getLogger(Game.class.getName());

  /** The colour of empty space, which the window is cleared to. */
  private static final Palette GROUND = Palette.BACKGROUND;

  private final Consumer<LabSession.Flight> flights;
  private final Consumer<Replay> recordings;

  /** Draws the game's frames: the panes, the menus and their text (docs/adr/0103). */
  private ScreenPainter screen;

  /** The flight lab's text. */
  private TextPainter text;

  private GdxAudio audio;
  private GameSession game;
  private LabMode lab;

  /** The editor's window, while the player is in the editor (docs/adr/0058). */
  private EditorScreen editor;

  /** Where keys go while the menus or a match are shown. */
  private InputProcessor gameInput;

  private SettingsDef applied;
  private int width;
  private int height;

  Game(Consumer<LabSession.Flight> flights, Consumer<Replay> recordings) {
    this.flights = flights;
    this.recordings = recordings;
  }

  @Override
  public void create() {
    screen = new ScreenPainter();
    text = new TextPainter();
    audio = new GdxAudio();
    game =
        GameSession.open(
            LabMode::read,
            new GameSession.Environment(
                LOG, audio, Version.current(), recordings, HomeDirectory.ofUser()));
    gameInput =
        new InputAdapter() {
          @Override
          public boolean keyDown(int keycode) {
            game.input().keyDown(Input.Keys.toString(keycode));
            return true;
          }

          @Override
          public boolean keyUp(int keycode) {
            game.input().keyUp(Input.Keys.toString(keycode));
            return true;
          }
        };
    Gdx.input.setInputProcessor(gameInput);
    apply(game.settings());
  }

  /** Makes the picture settings take effect (FX_R16.06). */
  private void apply(SettingsDef settings) {
    if (applied == null
        || applied.fullscreen() != settings.fullscreen()
        || applied.vsync() != settings.vsync()) {
      Window.setFullscreen(settings.fullscreen());
      Gdx.graphics.setVSync(settings.vsync());
    }
    if (applied == null || !applied.windowSize().equals(settings.windowSize())) {
      // The window's size the player chose, at the start and when it changes (docs/adr/0133).
      Graphics.DisplayMode screen = Gdx.graphics.getDisplayMode();
      int[] size = ScreenLayout.windowSize(settings.windowSize(), screen.width, screen.height);
      Window.setWindowSize(size[0], size[1]);
    }
    applied = settings;
  }

  @Override
  public void resize(int newWidth, int newHeight) {
    width = newWidth;
    height = newHeight;
    // The targets are made for the sizes of the old window; free them, so that resizing does not
    // leave framebuffers behind on the graphics card.
    screen.resized();
    if (lab != null) {
      lab.resize(width, height);
    }
    if (editor != null) {
      editor.resize(width, height);
    }
  }

  @Override
  public void render() {
    if (lab != null) {
      if (!lab.render()) {
        lab.dispose();
        lab = null;
        // The keys pressed in the lab, Escape among them, are not menu choices.
        game.input().clearPresses();
      }
      return;
    }
    GdxGamepads.read(game.input());
    game.frame(Gdx.graphics.getDeltaTime());
    if (quitIfAsked(game::quitRequested, Gdx.app)) {
      return;
    }
    EditorSession editing = game.editor();
    if (editing != null) {
      if (editor == null) {
        // The panel's text at the settings' size (FX_R16.15).
        EditorSkin.load(editing.textScale());
        editor = new EditorScreen(editing, Gdx.input::isKeyPressed);
        editor.colours(game.colours());
        editor.resize(width, height);
        Gdx.input.setInputProcessor(editor.input());
      }
      Gdx.gl.glViewport(0, 0, width, height);
      Gdx.gl.glClearColor(GROUND.red(), GROUND.green(), GROUND.blue(), 1f);
      Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
      editor.render(Gdx.graphics.getDeltaTime());
      return;
    }
    if (editor != null) {
      // Back from the editor: the menus take the keys again.
      editor.dispose();
      editor = null;
      Gdx.input.setInputProcessor(gameInput);
      game.input().clearPresses();
    }
    if (game.takeLabRequest()) {
      // The lab speaks the language of the game's settings (FX_R16.09).
      text.colours(game.colours());
      lab =
          new LabMode(
              text,
              flights,
              game.settings().language(),
              game.settings().textScale(),
              game.colours());
      lab.resize(width, height);
      return;
    }
    if (!game.settings().equals(applied)) {
      apply(game.settings());
    }
    if (width <= 0 || height <= 0) {
      return;
    }
    screen.paint(game, width, height, FrameBuffer::unbind);
  }

  /**
   * Draws the panes of a match, each through its own pipeline with its display, and the lines
   * between them. The frame-time measurement draws its stress level through here too, so that it
   * draws as the game does (docs/adr/0102).
   *
   * @param panes the panes, laid out in the window
   */
  void drawMatch(List<GamePane> panes) {
    screen.paintMatch(panes, width, height, FrameBuffer::unbind);
  }

  /** The game, for the smoke test that drives the real window. */
  GameSession session() {
    return game;
  }

  /** The sound system, for the smoke test. */
  GdxAudio audio() {
    return audio;
  }

  @Override
  public void dispose() {
    if (lab != null) {
      lab.dispose();
    }
    if (editor != null) {
      editor.dispose();
    }
    EditorSkin.dispose();
    audio.dispose();
    screen.dispose();
    text.dispose();
  }

  /** Ends the program when the game asks to, as "Avsluta" in the main menu does (FX_R16.05). */
  static boolean quitIfAsked(
      java.util.function.BooleanSupplier asked, com.badlogic.gdx.Application app) {
    if (asked.getAsBoolean()) {
      app.exit();
      return true;
    }
    return false;
  }
}
