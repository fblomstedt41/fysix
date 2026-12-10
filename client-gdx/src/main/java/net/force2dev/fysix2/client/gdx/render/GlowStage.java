package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import net.force2dev.fysix2.clientcore.api.FrameContext;
import net.force2dev.fysix2.clientcore.api.Glow;

/**
 * The glow in two steps (FX_R14.12). What is brighter than the threshold is copied at half size and
 * blurred a little: the tight halo. That is copied again at a quarter size and blurred twice as
 * wide, twice over: the wide halo. Both are added to the picture, each as much as the frame's
 * {@link Glow} says. Blurring small copies keeps the cost low at any size of screen.
 */
public final class GlowStage implements RenderStage {

  /** How far apart the blur's samples lie, in pixels of its copy: the tight and the wide step. */
  private static final float TIGHT_SPREAD = 1.0f;

  private static final float WIDE_SPREAD = 1.6f;

  private final ShaderProgram bright;
  private final ShaderProgram blur;
  private final ShaderProgram combine;
  private final ShaderProgram over;
  private final SpriteBatch batch;
  private final FrameBuffer half;
  private final FrameBuffer halfSpare;
  private final FrameBuffer quarter;
  private final FrameBuffer quarterSpare;

  /**
   * Compiles the shaders and makes the copies for a picture of a size.
   *
   * @param width width of the picture in pixels
   * @param height height of the picture in pixels
   */
  public GlowStage(int width, int height) {
    bright = Shaders.fullscreenPass("glow-bright");
    blur = Shaders.fullscreenPass("glow-blur");
    combine = Shaders.fullscreenPass("glow");
    over = Shaders.fullscreenPass("glow-over");
    batch = new SpriteBatch(1);
    half = target(width / 2, height / 2);
    halfSpare = target(width / 2, height / 2);
    quarter = target(width / 4, height / 4);
    quarterSpare = target(width / 4, height / 4);
  }

  private static FrameBuffer target(int width, int height) {
    FrameBuffer buffer =
        new FrameBuffer(Pixmap.Format.RGBA8888, Math.max(1, width), Math.max(1, height), false);
    buffer
        .getColorBufferTexture()
        .setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
    return buffer;
  }

  @Override
  public void prepare(FrameContext context, Texture input) {
    if (input == null) {
      throw new IllegalStateException("GlowStage cannot be the first stage");
    }
    Glow glow = context.glow();
    if (glow.tight() <= 0 && glow.wide() <= 0) {
      return;
    }
    // The tight step: the bright parts at half size, blurred across and then up and down.
    bright.bind();
    bright.setUniformf("u_texel", 1f / input.getWidth(), 1f / input.getHeight());
    bright.setUniformf("u_threshold", glow.threshold());
    pass(bright, input, half);
    blurred(half, halfSpare, TIGHT_SPREAD);
    // The wide step: the tight halo at a quarter size, blurred wider, twice.
    pass(null, half.getColorBufferTexture(), quarter);
    blurred(quarter, quarterSpare, WIDE_SPREAD);
    blurred(quarter, quarterSpare, WIDE_SPREAD);
  }

  /** Blurs an image across into the spare, and from the spare up and down back into it. */
  private void blurred(FrameBuffer image, FrameBuffer spare, float spread) {
    Texture texture = image.getColorBufferTexture();
    blur.bind();
    blur.setUniformf("u_step", spread / texture.getWidth(), 0f);
    pass(blur, texture, spare);
    blur.bind();
    blur.setUniformf("u_step", 0f, spread / texture.getHeight());
    pass(blur, spare.getColorBufferTexture(), image);
  }

  /** Draws an image through a shader, or plainly, over the whole of a target. */
  private void pass(ShaderProgram shader, Texture source, FrameBuffer target) {
    int width = target.getWidth();
    int height = target.getHeight();
    target.begin();
    batch.setShader(shader);
    batch.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
    batch.disableBlending();
    batch.begin();
    // Off-screen images are stored bottom row first; flipping keeps every copy upright.
    batch.draw(
        source, 0, 0, width, height, 0, 0, source.getWidth(), source.getHeight(), false, true);
    batch.end();
    target.end();
  }

  @Override
  public void render(FrameContext context, Texture input) {
    Glow glow = context.glow();
    boolean glows = glow.tight() > 0 || glow.wide() > 0;
    int width = context.width();
    int height = context.height();
    half.getColorBufferTexture().bind(1);
    quarter.getColorBufferTexture().bind(2);
    Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0);
    batch.setShader(combine);
    batch.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
    batch.disableBlending();
    batch.begin();
    combine.setUniformi("u_tight", 1);
    combine.setUniformi("u_wide", 2);
    combine.setUniformf("u_amountTight", glows ? glow.tight() : 0f);
    combine.setUniformf("u_amountWide", glows ? glow.wide() : 0f);
    batch.draw(input, 0, 0, width, height, 0, 0, input.getWidth(), input.getHeight(), false, true);
    batch.end();
  }

  /**
   * Lays a clear layer over the bound target with the halos {@link #prepare} made of it: the layer
   * of the interface (FX_R16.16, docs/adr/0103). The layer's colours are taken as already times its
   * cover; where it is clear the target shows, and the halos add to it.
   *
   * @param context the frame, for how much of each halo is added
   * @param layer the layer, prepared
   * @param width width of the bound target in pixels
   * @param height height of the bound target in pixels
   */
  public void over(FrameContext context, Texture layer, int width, int height) {
    Glow glow = context.glow();
    boolean glows = glow.tight() > 0 || glow.wide() > 0;
    half.getColorBufferTexture().bind(1);
    quarter.getColorBufferTexture().bind(2);
    Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0);
    batch.setShader(over);
    batch.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
    batch.enableBlending();
    batch.setBlendFunction(GL20.GL_ONE, GL20.GL_ONE_MINUS_SRC_ALPHA);
    batch.begin();
    over.setUniformi("u_tight", 1);
    over.setUniformi("u_wide", 2);
    over.setUniformf("u_amountTight", glows ? glow.tight() : 0f);
    over.setUniformf("u_amountWide", glows ? glow.wide() : 0f);
    batch.draw(layer, 0, 0, width, height, 0, 0, layer.getWidth(), layer.getHeight(), false, true);
    batch.end();
    batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
    batch.disableBlending();
  }

  @Override
  public void dispose() {
    over.dispose();
    batch.dispose();
    bright.dispose();
    blur.dispose();
    combine.dispose();
    half.dispose();
    halfSpare.dispose();
    quarter.dispose();
    quarterSpare.dispose();
  }
}
