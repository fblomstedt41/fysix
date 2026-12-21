package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.Disposable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.ColourVision;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.GameSession;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.Palette;

/**
 * Draws a whole frame of the game: each pane of a match through its own chain with its display and
 * radar laid over it through the glow, the lines between the panes, and the menu with its art and
 * backdrop through the glow over the whole window (FX_R16.16, docs/adr/0103). The program and the
 * render probe draw through this one painter, so that the probe's pictures are the game's.
 */
public final class ScreenPainter implements Disposable {

  /** The colour of empty space, which the window is cleared to. */
  private static final Palette GROUND = Palette.BACKGROUND;

  private final DrawListPainter painter = new DrawListPainter();
  private final TextPainter text = new TextPainter();
  private final OverlayPainter overlay = new OverlayPainter();
  private final PaneDividers dividers = new PaneDividers();
  private final Map<String, RenderPipeline> pipelines = new LinkedHashMap<>();
  private InterfaceLayer menuLayer;

  /** Makes the painter and its parts; the caller disposes it. */
  public ScreenPainter() {}

  /**
   * Draws the game as it is now.
   *
   * @param game the game
   * @param width the window's width in pixels
   * @param height the window's height in pixels
   * @param target binds the target the frame is drawn on: the window, or a picture in memory. It is
   *     bound again after each layer, which is drawn on targets of its own
   */
  public void paint(GameSession game, int width, int height, Runnable target) {
    // The colours for the player's colour vision, for everything drawn this frame (FX_R16.10).
    ColourVision colours = game.colours();
    text.colours(colours);
    target.run();
    Gdx.gl.glViewport(0, 0, width, height);
    Gdx.gl.glClearColor(GROUND.red(), GROUND.green(), GROUND.blue(), 1f);
    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    if (game.matchVisible()) {
      paintMatch(game.panes(width, height), width, height, target);
    } else {
      // The duel of bots behind the main menu, under the menu (FX_R16.13, docs/adr/0133).
      List<GamePane> behind = game.demoPanes(width, height);
      if (!behind.isEmpty()) {
        paintMatch(behind, width, height, target);
      }
    }
    InterfaceDrawing drawing = game.menuDrawing(width, height);
    if (drawing != null) {
      if (menuLayer == null || !menuLayer.fits(width, height)) {
        if (menuLayer != null) {
          menuLayer.dispose();
        }
        menuLayer = new InterfaceLayer(width, height);
      }
      DrawList art = game.menuArt(width, height);
      text.colours(colours);
      menuLayer.draw(
          game.menuFrame(width, height),
          (w, h) -> {
            overlay.paint(art, w, h, colours);
            paint(drawing, w, h, colours);
          });
      target.run();
      menuLayer.present(0, 0, width, height);
    }
  }

  /**
   * Draws a part of the interface as the logic composed it: its shapes in order, then its texts
   * (docs/adr/0125).
   */
  private void paint(InterfaceDrawing drawing, int width, int height, ColourVision colours) {
    for (DrawList shapes : drawing.shapes()) {
      overlay.paint(shapes, width, height, colours);
    }
    text.begin(width, height, 1f);
    for (InterfaceDrawing.Text line : drawing.texts()) {
      text.text(line);
    }
    text.end();
  }

  /**
   * Draws the panes of a match, each through its own chain with its display, and the lines between
   * them.
   *
   * @param panes the panes, laid out in the window
   * @param width the window's width in pixels
   * @param height the window's height in pixels
   * @param target binds the target the frame is drawn on
   */
  public void paintMatch(List<GamePane> panes, int width, int height, Runnable target) {
    for (GamePane pane : panes) {
      RenderPipeline pipeline = pipeline(pane.width(), pane.height());
      painter.show(pane.scene());
      text.colours(pane.colours());
      // The pane's whole frame: its fronts, its lights, the glow and the colours for the player's
      // colour vision (FX_R14.12, FX_R16.10, docs/adr/0100), and its interface through the glow.
      pipeline.render(
          pane.frame(),
          (w, h) -> {
            // The displays' grounds and dials, then the radar and the arrows over them, then the
            // displays' texts (docs/adr/0126).
            for (DrawList shapes : pane.display().shapes()) {
              overlay.paint(shapes, w, h, pane.colours());
            }
            overlay.paint(pane.overlay(), w, h, pane.colours());
            text.begin(w, h, 1f);
            for (InterfaceDrawing.Text line : pane.display().texts()) {
              text.text(line);
            }
            text.end();
          });
      target.run();
      pipeline.present(pane.x(), pane.y(), pane.width(), pane.height());
    }
    target.run();
    dividers.paint(width, height, panes);
  }

  /** One pipeline per pane size, made once and kept until {@link #resized}. */
  private RenderPipeline pipeline(int paneWidth, int paneHeight) {
    return pipelines.computeIfAbsent(
        paneWidth + "x" + paneHeight,
        key -> RenderPipeline.standard(paneWidth, paneHeight, painter));
  }

  /**
   * Frees the targets made for the old window's sizes, so that resizing does not leave them on the
   * graphics card.
   */
  public void resized() {
    for (RenderPipeline pipeline : pipelines.values()) {
      pipeline.dispose();
    }
    pipelines.clear();
    if (menuLayer != null) {
      menuLayer.dispose();
      menuLayer = null;
    }
  }

  @Override
  public void dispose() {
    resized();
    dividers.dispose();
    overlay.dispose();
    text.dispose();
  }
}
