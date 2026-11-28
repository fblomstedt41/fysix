package net.force2dev.fysix2.lab;

import java.util.ArrayList;
import java.util.List;

/** The path of a probe past a body: one sample per step, and how the pass ended. */
final class Track {

  /**
   * Where the probe and the body were at one step.
   *
   * @param x probe x
   * @param y probe y
   * @param speed the probe's speed in the world
   * @param bodyX body x
   * @param bodyY body y
   */
  record Sample(double x, double y, double speed, double bodyX, double bodyY) {

    double distance() {
      return Math.hypot(x - bodyX, y - bodyY);
    }
  }

  final List<Sample> samples = new ArrayList<>();
  boolean collided;
  boolean completed;
  double exitSpeed = Double.NaN;
  double exitDirectionDegrees = Double.NaN;
  double entryDirectionDegrees = Double.NaN;

  /** For a pass of the moon: how far behind its centre the probe was aimed. */
  double offset = Double.NaN;

  /** A pass counts when the probe went in, came out again and touched nothing. */
  boolean clean() {
    return completed && !collided;
  }
}
