package net.force2dev.fysix2.desktop;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import java.util.List;
import net.force2dev.fysix2.client.gdx.render.DistortionStage;
import net.force2dev.fysix2.client.gdx.render.FrameContext;
import net.force2dev.fysix2.client.gdx.render.GlowStage;
import net.force2dev.fysix2.client.gdx.render.ProbeScene;
import net.force2dev.fysix2.client.gdx.render.RenderPipeline;
import net.force2dev.fysix2.client.gdx.render.Ring;
import net.force2dev.fysix2.client.gdx.render.WorldStage;

/**
 * What the window shows in wave W0: the probe scene with a shockwave front that keeps expanding
 * from the centre. Replaced by the flight lab in wave W1. Escape closes the window.
 */
final class PipelineDemo extends ApplicationAdapter {

  private static final float WAVE_SECONDS = 2.5f;

  private RenderPipeline pipeline;
  private int width;
  private int height;
  private float waveAge;

  @Override
  public void resize(int newWidth, int newHeight) {
    if (newWidth <= 0 || newHeight <= 0) {
      return;
    }
    if (pipeline != null) {
      pipeline.dispose();
    }
    width = newWidth;
    height = newHeight;
    pipeline =
        new RenderPipeline(
            width,
            height,
            List.of(new WorldStage(new ProbeScene()), new DistortionStage(), new GlowStage(0.6f)));
  }

  @Override
  public void render() {
    if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
      Gdx.app.exit();
      return;
    }
    if (pipeline == null) {
      return;
    }
    waveAge = (waveAge + Gdx.graphics.getDeltaTime()) % WAVE_SECONDS;
    float progress = waveAge / WAVE_SECONDS;
    Ring ring =
        new Ring(
            width / 2f,
            height / 2f,
            progress * height * 0.9f,
            height / 18f,
            (1f - progress) * height / 22f);
    pipeline.render(new FrameContext(width, height, List.of(ring)));
    pipeline.present(width, height);
  }

  @Override
  public void dispose() {
    if (pipeline != null) {
      pipeline.dispose();
    }
  }
}
