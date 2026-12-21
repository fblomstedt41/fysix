package net.force2dev.fysix2.editorcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.OrbitDef;

/**
 * The ground each body covers over all time, as rings round a fixed point (FX_R11.27). A body that
 * stands still covers its disc. A body circling a fixed point or a still body covers a ring as wide
 * as itself. A moon circling a moving body may come anywhere its circle can reach as its body goes
 * round, so it covers a wider ring round the point its body circles.
 */
public final class Paths {

  /**
   * Where a body can be.
   *
   * @param cx x of the fixed point the ring is round
   * @param cy y of the fixed point
   * @param near the least distance of the body's centre from the point
   * @param far the greatest distance of the body's centre from the point
   * @param radius the body's radius
   */
  public record Ring(double cx, double cy, double near, double far, double radius) {

    /**
     * The inner edge of the ground covered.
     *
     * @return the least distance of any part of the body from the point
     */
    public double inner() {
      return StrictMath.max(0, near - radius);
    }

    /**
     * The outer edge of the ground covered.
     *
     * @return the greatest distance of any part of the body from the point
     */
    public double outer() {
      return far + radius;
    }

    /**
     * Whether the ground this covers meets the ground another covers.
     *
     * @param other the other ring
     * @return true when some point is in both
     */
    public boolean meets(Ring other) {
      double d = StrictMath.hypot(other.cx - cx, other.cy - cy);
      // The distances from this centre of the other's points run from nearest to farthest.
      double nearest;
      if (d <= other.inner()) {
        nearest = other.inner() - d;
      } else if (d <= other.outer()) {
        nearest = 0;
      } else {
        nearest = d - other.outer();
      }
      double farthest = d + other.outer();
      return nearest < outer() && farthest > inner();
    }
  }

  private final List<BodyDef> bodies;

  /**
   * The paths of a level's bodies.
   *
   * @param bodies the bodies
   */
  public Paths(List<BodyDef> bodies) {
    this.bodies = List.copyOf(bodies);
  }

  /**
   * Where a body can be.
   *
   * @param index the body's place in the level's list
   * @return its ring, or null when its orbit circles a body that is missing, or the bodies circle
   *     each other
   */
  public Ring ring(int index) {
    List<BodyDef> chain = new ArrayList<>();
    BodyDef at = bodies.get(index);
    while (at.orbit() != null && at.orbit().around() != null) {
      if (chain.contains(at) || chain.size() > bodies.size()) {
        return null;
      }
      chain.add(at);
      at = byName(at.orbit().around());
      if (at == null) {
        return null;
      }
    }
    // `at` stands still or circles a fixed point; the chain circles it, outermost last.
    double cx;
    double cy;
    double near;
    double far;
    OrbitDef root = at.orbit();
    if (root == null) {
      cx = at.x();
      cy = at.y();
      near = 0;
      far = 0;
    } else {
      cx = root.centerX();
      cy = root.centerY();
      near = root.radius();
      far = root.radius();
    }
    for (int i = chain.size() - 1; i >= 0; i--) {
      double r = chain.get(i).orbit().radius();
      double nearer = StrictMath.max(0, StrictMath.max(near - r, r - far));
      far = far + r;
      near = nearer;
    }
    return new Ring(cx, cy, near, far, bodies.get(index).radius());
  }

  /**
   * Whether a body stands still.
   *
   * @param index the body's place in the level's list
   * @return true when it has no orbit
   */
  public boolean still(int index) {
    return bodies.get(index).orbit() == null;
  }

  /**
   * The index of the body a body circles directly.
   *
   * @param index the body's place
   * @return the index of the body it circles, or -1 when it circles none
   */
  public int parent(int index) {
    OrbitDef orbit = bodies.get(index).orbit();
    if (orbit == null || orbit.around() == null) {
      return -1;
    }
    for (int i = 0; i < bodies.size(); i++) {
      if (bodies.get(i).id().equals(orbit.around())) {
        return i;
      }
    }
    return -1;
  }

  /**
   * Whether two bodies go round the same centre in the same time, so that they keep their places
   * relative to each other.
   *
   * @param a one body's place
   * @param b the other's
   * @return true when they turn together
   */
  public boolean turnTogether(int a, int b) {
    OrbitDef first = bodies.get(a).orbit();
    OrbitDef second = bodies.get(b).orbit();
    if (first == null || second == null || first.periodSeconds() != second.periodSeconds()) {
      return false;
    }
    if (first.around() != null || second.around() != null) {
      return first.around() != null && first.around().equals(second.around());
    }
    return first.centerX() == second.centerX() && first.centerY() == second.centerY();
  }

  /**
   * The distance between the centres of two bodies that turn together, which never changes.
   *
   * @param a one body's place
   * @param b the other's
   * @return the distance
   */
  public double apartWhenTurningTogether(int a, int b) {
    OrbitDef first = bodies.get(a).orbit();
    OrbitDef second = bodies.get(b).orbit();
    double p = StrictMath.toRadians(first.phaseDegrees());
    double q = StrictMath.toRadians(second.phaseDegrees());
    return StrictMath.hypot(
        first.radius() * StrictMath.cos(p) - second.radius() * StrictMath.cos(q),
        first.radius() * StrictMath.sin(p) - second.radius() * StrictMath.sin(q));
  }

  private BodyDef byName(String name) {
    for (BodyDef body : bodies) {
      if (body.id().equals(name)) {
        return body;
      }
    }
    return null;
  }
}
