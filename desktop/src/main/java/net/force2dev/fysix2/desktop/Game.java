package net.force2dev.fysix2.desktop;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.GL20;
import java.lang.System.Logger;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.force2dev.fysix2.client.gdx.audio.GdxAudio;
import net.force2dev.fysix2.client.gdx.editor.EditorScreen;
import net.force2dev.fysix2.client.gdx.editor.EditorSkin;
import net.force2dev.fysix2.client.gdx.input.GdxGamepads;
import net.force2dev.fysix2.client.gdx.render.DrawListPainter;
import net.force2dev.fysix2.client.gdx.render.HudPainter;
import net.force2dev.fysix2.client.gdx.render.MenuPainter;
import net.force2dev.fysix2.client.gdx.render.OverlayPainter;
import net.force2dev.fysix2.client.gdx.render.PaneDividers;
import net.force2dev.fysix2.client.gdx.render.RenderPipeline;
import net.force2dev.fysix2.client.gdx.render.TextPainter;
import net.force2dev.fysix2.clientcore.api.ColourVision;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.GameSession;
import net.force2dev.fysix2.clientcore.api.LabSession;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.api.Palette;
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
  private final DrawListPainter painter = new DrawListPainter();
  private final Map<String, RenderPipeline> pipelines = new HashMap<>();
  private TextPainter text;
  private PaneDividers dividers;
  private OverlayPainter overlay;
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
    text = new TextPainter();
    dividers = new PaneDividers();
    overlay = new OverlayPainter();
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
    applied = settings;
  }

  @Override
  public void resize(int newWidth, int newHeight) {
    width = newWidth;
    height = newHeight;
    // The pipelines are made for the pane sizes of the old window; free them, so that resizing
    // does not leave framebuffers behind on the graphics card.
    for (RenderPipeline pipeline : pipelines.values()) {
      pipeline.dispose();
    }
    pipelines.clear();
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
        EditorSkin.load();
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
      lab = new LabMode(text, flights, game.settings().language(), game.colours());
      lab.resize(width, height);
      return;
    }
    if (!game.settings().equals(applied)) {
      apply(game.settings());
    }
    if (width <= 0 || height <= 0) {
      return;
    }
    Gdx.gl.glViewport(0, 0, width, height);
    Gdx.gl.glClearColor(GROUND.red(), GROUND.green(), GROUND.blue(), 1f);
    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    double textScale = game.settings().textScale();
    // The colours for the player's colour vision, for everything drawn this frame (FX_R16.10).
    ColourVision colours = game.colours();
    text.colours(colours);
    if (game.matchVisible()) {
      drawMatch(game.panes(width, height), textScale);
    }
    MenuScreen menu = game.menu(width, height);
    if (menu != null) {
      overlay.paint(game.menuArt(width, height), width, height, colours);
      MenuPainter.paint(text, width, height, menu, textScale);
    }
  }

  /**
   * Draws the panes of a match, each through its own pipeline with its display, and the lines
   * between them. The frame-time measurement draws its stress level through here too, so that it
   * draws as the game does (docs/adr/0102).
   *
   * @param panes the panes, laid out in the window
   * @param textScale the player's text size
   */
  void drawMatch(List<GamePane> panes, double textScale) {
    for (GamePane pane : panes) {
      RenderPipeline pipeline = pipeline(pane.width(), pane.height());
      painter.show(pane.scene());
      // The pane's whole frame: its fronts, its lights, the glow and the colours for the player's
      // colour vision (FX_R14.12, FX_R16.10, docs/adr/0100).
      pipeline.render(pane.frame());
      text.colours(pane.colours());
      pipeline.present(
          pane.x(),
          pane.y(),
          pane.width(),
          pane.height(),
          (w, h) -> {
            overlay.paint(pane.overlay(), w, h, pane.colours());
            HudPainter.paint(text, w, h, pane.hud(), textScale);
          });
    }
    dividers.paint(width, height, panes);
  }

  /** One pipeline per pane size, made once and kept until the window changes size. */
  private RenderPipeline pipeline(int paneWidth, int paneHeight) {
    return pipelines.computeIfAbsent(
        paneWidth + "x" + paneHeight,
        key -> RenderPipeline.standard(paneWidth, paneHeight, painter));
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
    for (RenderPipeline pipeline : pipelines.values()) {
      pipeline.dispose();
    }
    audio.dispose();
    dividers.dispose();
    overlay.dispose();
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
