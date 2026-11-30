package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.FrameContext;
import net.force2dev.fysix2.clientcore.api.Ring;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * The visible fronts of explosions: each travels outward and is gone when it has reached as far as
 * the explosion did (FX_R09.13).
 */
public final class Blasts {

  /** The thickness of a front and how far it bends the image, in reference pixels. */
  private static final double FRONT_WIDTH = 24.0;

  private static final double FRONT_STRENGTH = 14.0;

  private static final class Blast {
    final double x;
    final double y;
    final double radius;
    double age;

    Blast(double x, double y, double radius) {
      this.x = x;
      this.y = y;
      this.radius = radius;
    }
  }

  private final List<Blast> blasts = new ArrayList<>();

  /** Creates an empty set of fronts. */
  public Blasts() {}

  /**
   * Starts a front for an explosion that went off.
   *
   * @param exploded the explosion
   */
  public void add(SimEvent.Exploded exploded) {
    blasts.add(new Blast(exploded.x(), exploded.y(), exploded.radius()));
  }

  /**
   * Starts a front at a point.
   *
   * @param x x of the point
   * @param y y of the point
   * @param radius how far the front travels
   */
  public void add(double x, double y, double radius) {
    blasts.add(new Blast(x, y, radius));
  }

  /** Forgets every front. */
  public void clear() {
    blasts.clear();
  }

  /**
   * Moves every front on.
   *
   * @param seconds the time since the previous frame
   * @param frontSpeed how fast fronts travel, in e/s
   */
  public void age(double seconds, double frontSpeed) {
    for (Blast blast : blasts) {
      blast.age += seconds;
    }
    blasts.removeIf(blast -> blast.age * frontSpeed > blast.radius);
  }

  /**
   * The fronts still spreading, the newest first, never more than the image chain can show.
   *
   * @param camera where the camera looks
   * @param screenWidth width of the screen in pixels
   * @param screenHeight height of the screen in pixels
   * @param frontSpeed how fast fronts travel, in e/s
   * @return the fronts, in screen pixels
   */
  public List<Ring> rings(
      CameraState camera, int screenWidth, int screenHeight, double frontSpeed) {
    double scale = Camera.screenScale(screenHeight);
    List<Ring> rings = new ArrayList<>();
    for (int i = blasts.size() - 1; i >= 0 && rings.size() < FrameContext.MAX_RINGS; i--) {
      Blast blast = blasts.get(i);
      double front = blast.age * frontSpeed;
      // The front weakens as it travels and is gone where the explosion's reach ends.
      double left = 1 - front / blast.radius;
      rings.add(
          new Ring(
              camera.screenX(blast.x, screenWidth),
              camera.screenY(blast.y, screenHeight),
              (float) (front * camera.zoom()),
              (float) (FRONT_WIDTH * scale),
              (float) (FRONT_STRENGTH * left * scale)));
    }
    return rings;
  }

  /**
   * Tells whether there are fronts to draw.
   *
   * @return true when none
   */
  public boolean isEmpty() {
    return blasts.isEmpty();
  }
}
