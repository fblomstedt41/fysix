package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.FrameContext;
import net.force2dev.fysix2.clientcore.api.Glow;
import net.force2dev.fysix2.clientcore.api.Light;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Which sources light up the world, and how much (FX_R14.12; docs/adr/0100). Three kinds shine: an
 * engine under thrust, at its nozzle, as strong as its thrust; an explosion, as bright as its flash
 * and fading with it, yellow and then red; and a sun, steadily. Planets, walls, shots and the stars
 * of the background give no light. A light falls on everything drawn in the world near it, the more
 * the nearer ({@link Light#falloff(double)}); the interface, drawn after the world, is never lit.
 * The light stage only draws what this says.
 */
public final class Lights {

  /** The nozzle lies this many ship radii behind the ship's middle. */
  private static final double NOZZLE = 1.2;

  /** A light smaller than this many pixels across lights nothing worth drawing. */
  private static final double SMALLEST_REACH = 1.0;

  /** An explosion's light is yellow for this share of its flash's life, then red. */
  private static final double YELLOW_SHARE = 0.4;

  private Lights() {}

  /**
   * The glow the tuning values give.
   *
   * @param tuning the client's values
   * @return the glow in two steps
   */
  public static Glow glow(ClientTuning tuning) {
    return new Glow(
        (float) tuning.glowTight(),
        (float) tuning.glowWide(),
        // A threshold above the brightest white leaves nothing to glow.
        (float) Math.min(1.0, tuning.glowThreshold()),
        (float) tuning.lightHaze());
  }

  /**
   * The lights of a pane with no explosions: engines and suns. The flight lab's.
   *
   * @param view the world
   * @param alpha how far real time has come into the next step
   * @param camera where the camera looks
   * @param width width of the pane in pixels
   * @param height height of the pane in pixels
   * @param tuning the client's values
   * @param afterburner how many times full thrust an afterburner gives
   * @return the lights that reach into the pane, strongest first, at most {@link
   *     FrameContext#MAX_LIGHTS}
   */
  public static List<Light> of(
      WorldView view,
      double alpha,
      CameraState camera,
      int width,
      int height,
      ClientTuning tuning,
      double afterburner) {
    return of(view, alpha, camera, width, height, tuning, afterburner, new Flashes());
  }

  /**
   * The lights of a pane: engines, explosions and suns.
   *
   * @param view the world
   * @param alpha how far real time has come into the next step
   * @param camera where the camera looks
   * @param width width of the pane in pixels
   * @param height height of the pane in pixels
   * @param tuning the client's values
   * @param afterburner how many times full thrust an afterburner gives
   * @param flashes the flashes of explosions, whose light follows them
   * @return the lights that reach into the pane, strongest first, at most {@link
   *     FrameContext#MAX_LIGHTS}
   */
  static List<Light> of(
      WorldView view,
      double alpha,
      CameraState camera,
      int width,
      int height,
      ClientTuning tuning,
      double afterburner,
      Flashes flashes) {
    List<Light> lights = new ArrayList<>();
    double ahead = alpha * SimConstants.TICK_SECONDS;
    double zoom = camera.zoom();
    for (int slot = 0; slot < view.shipCount(); slot++) {
      ShipStatus status = view.status(slot);
      ShipState ship = view.ship(slot);
      double thrust = status.afterburner() ? afterburner : ship.thrust();
      if (status.destroyed() || thrust <= 0) {
        continue;
      }
      double heading = ship.heading() + ship.turnRate() * ahead;
      double x = ship.x() + ship.velocityX() * ahead - Math.cos(heading) * ship.radius() * NOZZLE;
      double y = ship.y() + ship.velocityY() * ahead - Math.sin(heading) * ship.radius() * NOZZLE;
      add(
          lights,
          camera.screenX(x, width),
          camera.screenY(y, height),
          tuning.lightEngineReach() * zoom,
          Palette.YELLOW,
          tuning.lightEngine() * thrust,
          width,
          height);
    }
    for (int i = 0; i < flashes.count(); i++) {
      add(
          lights,
          camera.screenX(flashes.x(i), width),
          camera.screenY(flashes.y(i), height),
          flashes.radius(i) * tuning.lightExplosionReach() * zoom,
          flashes.ageShare(i) < YELLOW_SHARE ? Palette.YELLOW : Palette.RED,
          tuning.lightExplosion() * flashes.strength(i),
          width,
          height);
    }
    for (int i = 0; i < view.bodyCount(); i++) {
      BodyState body = view.body(i);
      if (!body.star()) {
        continue;
      }
      add(
          lights,
          camera.screenX(body.x() + body.velocityX() * ahead, width),
          camera.screenY(body.y() + body.velocityY() * ahead, height),
          body.radius() * tuning.lightStarReach() * zoom,
          Palette.YELLOW,
          tuning.lightStar(),
          width,
          height);
    }
    // The strongest first; of equal ones, the first found. The stage has room for so many.
    lights.sort(Comparator.comparingDouble(light -> -light.strength()));
    return lights.size() > FrameContext.MAX_LIGHTS
        ? List.copyOf(lights.subList(0, FrameContext.MAX_LIGHTS))
        : lights;
  }

  /** Adds a light if it shines at all and reaches into the pane. */
  private static void add(
      List<Light> lights,
      float x,
      float y,
      double reach,
      Palette colour,
      double strength,
      int width,
      int height) {
    if (strength <= 0 || reach < SMALLEST_REACH) {
      return;
    }
    if (x + reach < 0 || x - reach > width || y + reach < 0 || y - reach > height) {
      return;
    }
    lights.add(new Light(x, y, (float) reach, colour, (float) strength));
  }
}
