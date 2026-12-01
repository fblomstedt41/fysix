package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.FrameContext;
import net.force2dev.fysix2.clientcore.api.Ring;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.WaveState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The fronts of the shockwaves under way, as rings that bend the picture of the world (FX_R14.03,
 * FX_R14.04): the very waves that push things in the simulation (FX_R14.01), drawn further along
 * between steps (FX_R04.01). The newest are drawn first, as many as the image chain can show.
 */
public final class WaveRings {

  /** The thickness of a front and how far it bends the image, in reference pixels. */
  private static final double FRONT_WIDTH = 24.0;

  private static final double FRONT_STRENGTH = 14.0;

  private WaveRings() {}

  /**
   * The rings of the waves under way.
   *
   * @param view the world
   * @param alpha how far real time has come into the next step
   * @param camera where the camera looks
   * @param screenWidth width of the pane in pixels
   * @param screenHeight height of the pane in pixels
   * @param strength how much they bend the picture, 0 to 1 (FX_R14.16)
   * @return the rings, newest first
   */
  public static List<Ring> rings(
      WorldView view,
      double alpha,
      CameraState camera,
      int screenWidth,
      int screenHeight,
      double strength) {
    List<Ring> rings = new ArrayList<>();
    if (strength <= 0) {
      return rings;
    }
    double scale = Camera.screenScale(screenHeight);
    for (int i = view.waveCount() - 1; i >= 0 && rings.size() < FrameContext.MAX_RINGS; i--) {
      WaveState wave = view.wave(i);
      double front = wave.radius() + wave.frontSpeed() * alpha * SimConstants.TICK_SECONDS;
      // The front weakens as it travels and is gone where the wave's reach ends.
      double left = 1 - front / wave.reach();
      if (left <= 0) {
        continue;
      }
      rings.add(
          new Ring(
              camera.screenX(wave.x(), screenWidth),
              camera.screenY(wave.y(), screenHeight),
              (float) (front * camera.zoom()),
              (float) (FRONT_WIDTH * scale),
              (float) (FRONT_STRENGTH * left * scale * strength)));
    }
    return rings;
  }
}
