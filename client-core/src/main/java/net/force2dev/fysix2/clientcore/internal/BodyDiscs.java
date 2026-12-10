package net.force2dev.fysix2.clientcore.internal;

import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The world's bodies as discs, read once a frame, so that many points can ask whether they lie in
 * one without asking the world for each body each time (docs/adr/0105, addendum).
 */
final class BodyDiscs {

  private double[] discs = new double[0];
  private int count;

  /**
   * Reads where the bodies are now.
   *
   * @param view the world
   */
  void read(WorldView view) {
    count = view.bodyCount();
    if (discs.length < count * 3) {
      discs = new double[count * 3];
    }
    for (int b = 0; b < count; b++) {
      BodyState body = view.body(b);
      discs[b * 3] = body.x();
      discs[b * 3 + 1] = body.y();
      discs[b * 3 + 2] = body.radius() * body.radius();
    }
  }

  /**
   * Whether a point lies inside one of the bodies as they were read.
   *
   * @param px x of the point
   * @param py y of the point
   * @return true inside any
   */
  boolean inside(double px, double py) {
    for (int b = 0; b < count * 3; b += 3) {
      double dx = px - discs[b];
      double dy = py - discs[b + 1];
      if (dx * dx + dy * dy < discs[b + 2]) {
        return true;
      }
    }
    return false;
  }
}
