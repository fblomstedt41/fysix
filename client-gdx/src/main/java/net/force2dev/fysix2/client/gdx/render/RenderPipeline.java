package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.utils.Disposable;
import java.util.List;

/**
 * Runs the stages in order, each drawing into an off-screen target and reading the previous one.
 *
 * <p>Two targets are used in turn, so a pipeline of any length needs only two images.
 */
public final class RenderPipeline implements Disposable {

  private final int width;
  private final int height;
  private final List<RenderStage> stages;
  private final FrameBuffer first;
  private final FrameBuffer second;
  private final SpriteBatch screenBatch;
  private FrameBuffer last;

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
      target.begin();
      Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
      Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
      stage.render(context, input);
      target.end();
      input = target.getColorBufferTexture();
    }
    last = target;
    return input;
  }

  /**
   * Copies the finished image to the screen, stretched to the given size. Draw the interface after
   * this call.
   *
   * @param screenWidth width of the back buffer in pixels
   * @param screenHeight height of the back buffer in pixels
   */
  public void present(int screenWidth, int screenHeight) {
    Gdx.gl.glViewport(0, 0, screenWidth, screenHeight);
    screenBatch.getProjectionMatrix().setToOrtho2D(0, 0, screenWidth, screenHeight);
    screenBatch.disableBlending();
    screenBatch.begin();
    Texture image = last.getColorBufferTexture();
    screenBatch.draw(image, 0, 0, screenWidth, screenHeight, 0, 0, width, height, false, true);
    screenBatch.end();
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
    for (RenderStage stage : stages) {
      stage.dispose();
    }
    first.dispose();
    second.dispose();
    screenBatch.dispose();
  }
}
