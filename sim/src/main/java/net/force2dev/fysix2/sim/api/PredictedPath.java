package net.force2dev.fysix2.sim.api;

import java.util.List;

/**
 * Where an object is expected to go if nothing but gravity acts on it (FX_R04.21).
 *
 * @param points the expected positions, evenly spaced in time, the first one a moment ahead
 * @param secondsBetween the time between two points
 * @param endsOn the id of the body the path runs into, or an empty text when it runs its full
 *     length
 */
public record PredictedPath(List<Vec2> points, double secondsBetween, String endsOn) {

  /** Copies the list. */
  public PredictedPath {
    points = List.copyOf(points);
  }
}
