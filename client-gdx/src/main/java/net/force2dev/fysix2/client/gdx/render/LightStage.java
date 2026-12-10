package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.FrameContext;
import net.force2dev.fysix2.clientcore.api.Light;

/**
 * Lights up what is drawn near each source of light (FX_R14.12). Which sources there are and how
 * strong is the client logic's; the shader only adds each light where it falls, by the same falloff
 * as {@link Light#falloff(double)}. With no lights the image passes through unchanged.
 */
public final class LightStage extends FullscreenStage {

  /** Each light's place, reach and strength, as the shader reads them. */
  private final float[] lights = new float[FrameContext.MAX_LIGHTS * 4];

  private final float[] colours = new float[FrameContext.MAX_LIGHTS * 3];

  /** How much of each light shows on the empty ground. */
  private final float[] hazes = new float[FrameContext.MAX_LIGHTS];

  /** Compiles the light shader. */
  public LightStage() {
    super("light");
  }

  @Override
  void setUniforms(ShaderProgram shader, FrameContext context) {
    List<Light> active = context.lights();
    for (int i = 0; i < FrameContext.MAX_LIGHTS; i++) {
      boolean used = i < active.size();
      Light light = used ? active.get(i) : null;
      lights[i * 4] = used ? light.x() : 0f;
      lights[i * 4 + 1] = used ? light.y() : 0f;
      lights[i * 4 + 2] = used ? light.reach() : 1f;
      lights[i * 4 + 3] = used ? light.strength() : 0f;
      // A light has the colour of its source, for the player's colour vision (FX_R16.10).
      colours[i * 3] = used ? context.colours().red(light.colour()) : 0f;
      colours[i * 3 + 1] = used ? context.colours().green(light.colour()) : 0f;
      colours[i * 3 + 2] = used ? context.colours().blue(light.colour()) : 0f;
      hazes[i] = used ? light.haze() : 0f;
    }
    shader.setUniformf("u_resolution", context.width(), context.height());
    shader.setUniformi("u_lightCount", active.size());
    shader.setUniform4fv("u_lights", lights, 0, lights.length);
    shader.setUniform3fv("u_colours", colours, 0, colours.length);
    shader.setUniform1fv("u_hazes", hazes, 0, hazes.length);
  }
}
