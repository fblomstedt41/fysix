package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.utils.Disposable;
import net.force2dev.fysix2.clientcore.api.FrameContext;

/**
 * The interface drawn through the glow (FX_R16.16, docs/adr/0103): its text and shapes are drawn
 * into a clear layer, the glow's two halos are made of the layer's bright parts, and the layer with
 * its halos is laid over the picture. The world's own glow is not made twice, and the interface is
 * neither lit nor bent (FX_R14.03).
 */
public final class InterfaceLayer implements Disposable {

  private final int width;
  private final int height;
  private final FrameBuffer layer;
  private final GlowStage glow;
  private FrameContext drawn;

  /**
   * Makes a layer of a size.
   *
   * @param width width in pixels
   * @param height height in pixels
   */
  public InterfaceLayer(int width, int height) {
    this.width = width;
    this.height = height;
    this.layer = new FrameBuffer(Pixmap.Format.RGBA8888, width, height, false);
    this.glow = new GlowStage(width, height);
  }

  /**
   * Draws the interface into the layer and makes its halos. Leaves the window's own target bound;
   * the caller binds its target again before {@link #present}.
   *
   * @param context the frame: its glow and colours
   * @param ui draws the interface, in the layer's pixels
   */
  public void draw(FrameContext context, RenderPipeline.InterfacePainter ui) {
    layer.begin();
    Gdx.gl.glClearColor(0f, 0f, 0f, 0f);
    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    ui.paint(width, height);
    layer.end();
    glow.prepare(context, layer.getColorBufferTexture());
    drawn = context;
  }

  /**
   * Lays the layer last drawn, with its halos, over a part of the bound target.
   *
   * @param x left edge of the part, in pixels
   * @param y lower edge of the part, in pixels
   * @param targetWidth width of the part in pixels
   * @param targetHeight height of the part in pixels
   */
  public void present(int x, int y, int targetWidth, int targetHeight) {
    if (drawn == null) {
      return;
    }
    Gdx.gl.glViewport(x, y, targetWidth, targetHeight);
    glow.over(drawn, layer.getColorBufferTexture(), targetWidth, targetHeight);
  }

  /**
   * Whether the layer has the size given, so that it can be used again.
   *
   * @param otherWidth a width in pixels
   * @param otherHeight a height in pixels
   * @return true when both match
   */
  public boolean fits(int otherWidth, int otherHeight) {
    return width == otherWidth && height == otherHeight;
  }

  @Override
  public void dispose() {
    layer.dispose();
    glow.dispose();
  }
}
