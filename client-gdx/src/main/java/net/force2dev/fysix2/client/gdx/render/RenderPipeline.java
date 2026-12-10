package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.utils.Disposable;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.FrameContext;
import net.force2dev.fysix2.clientcore.api.Palette;

/**
 * Runs the stages in order, each drawing into an off-screen target and reading the previous one.
 *
 * <p>Two targets are used in turn, so a pipeline of any length needs only two images.
 */
public final class RenderPipeline implements Disposable {

  /** The colour of empty space, which each target is cleared to. */
  private static final Palette GROUND = Palette.BACKGROUND;

  private final int width;
  private final int height;
  private final List<RenderStage> stages;
  private final FrameBuffer first;
  private final FrameBuffer second;
  private final SpriteBatch screenBatch;
  private FrameBuffer last;

  /** The interface of the pane, drawn through the glow; made at its first use. */
  private InterfaceLayer layer;

  /** Whether the layer was drawn for the frame last rendered. */
  private boolean layered;

  /**
   * Creates a pipeline.
   *
   * @param width width of the off-screen targets in pixels
   * @param height height of the off-screen targets in pixels
   * @param stages the stages in the order they run; at least one. The pipeline takes ownership and
   *     disposes them
   */
  public RenderPipeline(int width, int height, List<RenderStage> stages) {
    if (stages.isEmpty()) {
      throw new IllegalArgumentException("a pipeline needs at least one stage");
    }
    this.width = width;
    this.height = height;
    this.stages = List.copyOf(stages);
    this.first = new FrameBuffer(Pixmap.Format.RGBA8888, width, height, false);
    this.second = new FrameBuffer(Pixmap.Format.RGBA8888, width, height, false);
    this.screenBatch = new SpriteBatch(1);
    this.last = first;
  }

  /**
   * Draws one frame through every stage.
   *
   * @param context the frame to draw; its size must equal the pipeline's
   * @return the finished image; valid until the next call
   */
  public Texture render(FrameContext context) {
    if (context.width() != width || context.height() != height) {
      throw new IllegalArgumentException("frame context size does not match the pipeline");
    }
    Texture input = null;
    FrameBuffer target = first;
    boolean useFirst = true;
    for (RenderStage stage : stages) {
      target = useFirst ? first : second;
      useFirst = !useFirst;
      stage.prepare(context, input);
      target.begin();
      Gdx.gl.glClearColor(GROUND.red(), GROUND.green(), GROUND.blue(), 1f);
      Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
      stage.render(context, input);
      target.end();
      input = target.getColorBufferTexture();
    }
    last = target;
    layered = false;
    return input;
  }

  /**
   * Draws one frame through every stage, and the frame's interface into a layer of its own, which
   * {@link #present(int, int, int, int)} lays over the world with the glow (FX_R16.16,
   * docs/adr/0103). The interface is drawn after every world stage and is never lit or distorted
   * (FX_R14.03).
   *
   * @param context the frame to draw; its size must equal the pipeline's
   * @param ui draws the interface, in the pipeline's pixels
   * @return the finished world image; valid until the next call
   */
  public Texture render(FrameContext context, InterfacePainter ui) {
    Texture world = render(context);
    if (layer == null) {
      layer = new InterfaceLayer(width, height);
    }
    layer.draw(context, ui);
    layered = true;
    return world;
  }

  /** Draws the interface on top of the finished world image. */
  @FunctionalInterface
  public interface InterfacePainter {

    /**
     * Draws the interface into the bound target.
     *
     * @param width width of the target in pixels
     * @param height height of the target in pixels
     */
    void paint(int width, int height);
  }

  /**
   * Last two steps of the chain: copies the finished world image to the bound target, stretched to
   * the given size, and then lets the interface draw on top. The interface is drawn after every
   * world stage and is therefore never distorted (FX_R14.03).
   *
   * @param targetWidth width of the bound target (normally the back buffer) in pixels
   * @param targetHeight height of the bound target in pixels
   * @param ui draws the interface
   */
  public void present(int targetWidth, int targetHeight, InterfacePainter ui) {
    present(0, 0, targetWidth, targetHeight, ui);
  }

  /**
   * Copies the finished world image to a part of the bound target, stretched to its size, and lays
   * the interface drawn with {@link #render(FrameContext, InterfacePainter)} over it, through the
   * glow.
   *
   * @param x left edge of the part, in pixels
   * @param y lower edge of the part, in pixels
   * @param targetWidth width of the part in pixels
   * @param targetHeight height of the part in pixels
   */
  public void present(int x, int y, int targetWidth, int targetHeight) {
    present(x, y, targetWidth, targetHeight, (w, h) -> {});
    if (layered) {
      layer.present(x, y, targetWidth, targetHeight);
    }
  }

  /**
   * Like {@link #present(int, int, InterfacePainter)}, but into a part of the bound target: one
   * pane of a split screen.
   *
   * @param x left edge of the part, in pixels
   * @param y lower edge of the part, in pixels
   * @param targetWidth width of the part in pixels
   * @param targetHeight height of the part in pixels
   * @param ui draws the interface of the part, in the part's own pixels
   */
  public void present(int x, int y, int targetWidth, int targetHeight, InterfacePainter ui) {
    Gdx.gl.glViewport(x, y, targetWidth, targetHeight);
    screenBatch.getProjectionMatrix().setToOrtho2D(0, 0, targetWidth, targetHeight);
    screenBatch.disableBlending();
    screenBatch.begin();
    Texture image = last.getColorBufferTexture();
    screenBatch.draw(image, 0, 0, targetWidth, targetHeight, 0, 0, width, height, false, true);
    screenBatch.end();
    ui.paint(targetWidth, targetHeight);
  }

  /**
   * The chain the program uses: world, light, distortion, glow (FX_R14.12, FX_R14.03). The light
   * falls on the world before the shockwaves bend it, so that what is lit is bent with it, and the
   * glow comes last, so that lit lines glow the more. How much each does comes with each frame
   * ({@link FrameContext}). Tests render through this same chain.
   *
   * @param width width of the off-screen targets in pixels
   * @param height height of the off-screen targets in pixels
   * @param world draws the world
   * @return the pipeline; the caller disposes it
   */
  public static RenderPipeline standard(int width, int height, WorldStage.Painter world) {
    return new RenderPipeline(
        width,
        height,
        List.of(
            new WorldStage(world),
            new LightStage(),
            new DistortionStage(),
            new GlowStage(width, height)));
  }

  /**
   * Reads the finished image back from the graphics card, for tests and screenshots.
   *
   * @return the pixels of the last rendered frame, first row at the bottom; the caller disposes it
   */
  public Pixmap readPixels() {
    last.begin();
    Pixmap pixels = Pixmap.createFromFrameBuffer(0, 0, width, height);
    last.end();
    return pixels;
  }

  @Override
  public void dispose() {
    if (layer != null) {
      layer.dispose();
    }
    for (RenderStage stage : stages) {
      stage.dispose();
    }
    first.dispose();
    second.dispose();
    screenBatch.dispose();
  }
}
