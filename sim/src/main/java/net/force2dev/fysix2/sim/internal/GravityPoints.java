package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.GravityPointDef;

/**
 * The level's gravity points: pull, or push when the strength is negative, without a body
 * (FX_R07.03.03). They stand still. The pull is the strength within the core, falls off with the
 * square of the distance beyond it, and fades to zero over the last fifth of the range, as a body's
 * does (FX_R04.08).
 */
final class GravityPoints {

  private final GravityPointDef[] points;

  /**
   * What each point's strength is multiplied by: 1 as the level has it, 0 for none; a mission's
   * events change it (FX_R10.04.25).
   */
  final double[] strength;

  GravityPoints(List<GravityPointDef> defs) {
    points = defs.toArray(new GravityPointDef[0]);
    strength = new double[points.length];
    java.util.Arrays.fill(strength, 1);
  }

  /** Tells whether any gravity point pulls or pushes at a place. */
  boolean inAnyRange(double px, double py) {
    for (int p = 0; p < points.length; p++) {
      GravityPointDef point = points[p];
      double dx = point.x() - px;
      double dy = point.y() - py;
      if (strength[p] != 0 && dx * dx + dy * dy < point.range() * point.range()) {
        return true;
      }
    }
    return false;
  }

  /** Adds the points' pull at a place to a pull, in e/s². */
  void addAt(double px, double py, double[] out) {
    for (int p = 0; p < points.length; p++) {
      GravityPointDef point = points[p];
      double dx = point.x() - px;
      double dy = point.y() - py;
      double distance = StrictMath.sqrt(dx * dx + dy * dy);
      if (distance == 0 || distance >= point.range() || strength[p] == 0) {
        continue;
      }
      double r = StrictMath.max(distance, point.coreRadius());
      double pull = point.strength() * (point.coreRadius() / r) * (point.coreRadius() / r);
      double fadeStart = point.range() * 0.8;
      if (r > fadeStart) {
        double s = (point.range() - r) / (point.range() - fadeStart);
        pull *= s * s * (3.0 - 2.0 * s);
      }
      pull *= strength[p];
      out[0] += dx / distance * pull;
      out[1] += dy / distance * pull;
    }
  }

  /** Adds the points' strengths to a state sum. */
  long hash(long hash) {
    long h = hash;
    for (double factor : strength) {
      h = StateHash.mix(h, Double.doubleToLongBits(factor));
    }
    return h;
  }
}
