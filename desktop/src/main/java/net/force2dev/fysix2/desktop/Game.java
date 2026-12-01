package net.force2dev.fysix2.desktop;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.GL20;
import java.lang.System.Logger;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.force2dev.fysix2.client.gdx.audio.GdxAudio;
import net.force2dev.fysix2.client.gdx.input.GdxGamepads;
import net.force2dev.fysix2.client.gdx.render.DrawListPainter;
import net.force2dev.fysix2.client.gdx.render.HudPainter;
import net.force2dev.fysix2.client.gdx.render.MenuPainter;
import net.force2dev.fysix2.client.gdx.render.OverlayPainter;
import net.force2dev.fysix2.client.gdx.render.PaneDividers;
import net.force2dev.fysix2.client.gdx.render.RenderPipeline;
import net.force2dev.fysix2.client.gdx.render.TextPainter;
import net.force2dev.fysix2.clientcore.api.FrameContext;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.GameSession;
import net.force2dev.fysix2.clientcore.api.LabSession;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.session.api.Replay;

/**
 * The game's window. Only wiring lives here: keys and gamepads go to the game, the game is carried
 * forward by the time of each frame, and its menus and panes are drawn. Everything the game decides
 * is in {@link GameSession}.
 */
final class Game extends ApplicationAdapter {

  private static final Logger LOG = System.getLogger(Game.class.getName());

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
                LOG,
                SettingsFile::write,
                audio,
                Version.current(),
                recordings,
                HomeDirectory.ofUser()),
            SettingsFile.read());
    Gdx.input.setInputProcessor(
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
        });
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
    if (game.takeLabRequest()) {
      lab = new LabMode(text, flights);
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
    Gdx.gl.glClearColor(0f, 0f, 0.02f, 1f);
    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    double textScale = game.settings().textScale();
    if (game.matchVisible()) {
      List<GamePane> panes = game.panes(width, height);
      for (GamePane pane : panes) {
        RenderPipeline pipeline = pipeline(pane.width(), pane.height());
        painter.show(pane.scene());
        pipeline.render(new FrameContext(pane.width(), pane.height(), pane.rings()));
        pipeline.present(
            pane.x(),
            pane.y(),
            pane.width(),
            pane.height(),
            (w, h) -> {
              overlay.paint(pane.overlay(), w, h);
              HudPainter.paint(text, w, h, pane.hud(), textScale);
            });
      }
      dividers.paint(width, height, panes);
    }
    MenuScreen menu = game.menu();
    if (menu != null) {
      MenuPainter.paint(text, width, height, menu, textScale);
    }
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
