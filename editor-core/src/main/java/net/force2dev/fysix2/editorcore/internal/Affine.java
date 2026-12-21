package net.force2dev.fysix2.editorcore.internal;

import net.force2dev.fysix2.editorcore.api.Snapping;
import net.force2dev.fysix2.format.api.Point;

/**
 * A move, turn, uniform scale or mirroring of the plane, or several of them after each other: the
 * point (x, y) goes to (a·x + b·y + tx, c·x + d·y + ty). The linear part is always a turn or a
 * mirroring times a scale, so that shapes keep their form.
 *
 * @param a how much x goes into the new x
 * @param b how much y goes into the new x
 * @param c how much x goes into the new y
 * @param d how much y goes into the new y
 * @param tx added to the new x
 * @param ty added to the new y
 */
public record Affine(double a, double b, double c, double d, double tx, double ty) {

  /** Leaves everything where it is. */
  public static final Affine IDENTITY = new Affine(1, 0, 0, 1, 0, 0);

  /**
   * A move.
   *
   * @param dx distance to the right
   * @param dy distance upward
   * @return the move
   */
  public static Affine translation(double dx, double dy) {
    return new Affine(1, 0, 0, 1, dx, dy);
  }

  /**
   * A turn about a point.
   *
   * @param cx x of the point
   * @param cy y of the point
   * @param radians the angle, counter-clockwise
   * @return the turn
   */
  public static Affine rotation(double cx, double cy, double radians) {
    double cos = StrictMath.cos(radians);
    double sin = StrictMath.sin(radians);
    return new Affine(cos, -sin, sin, cos, cx - cos * cx + sin * cy, cy - sin * cx - cos * cy);
  }

  /**
   * A uniform scale about a point.
   *
   * @param cx x of the point
   * @param cy y of the point
   * @param factor the scale
   * @return the scale
   */
  public static Affine scaling(double cx, double cy, double factor) {
    return new Affine(factor, 0, 0, factor, cx - factor * cx, cy - factor * cy);
  }

  /**
   * A mirroring in an upright line: left becomes right.
   *
   * @param x x of the line
   * @return the mirroring
   */
  public static Affine mirrorX(double x) {
    return new Affine(-1, 0, 0, 1, 2 * x, 0);
  }

  /**
   * A mirroring in a level line: up becomes down.
   *
   * @param y y of the line
   * @return the mirroring
   */
  public static Affine mirrorY(double y) {
    return new Affine(1, 0, 0, -1, 0, 2 * y);
  }

  /**
   * This, and then another.
   *
   * @param next what is done after this
   * @return the two in one
   */
  public Affine then(Affine next) {
    return new Affine(
        next.a * a + next.b * c,
        next.a * b + next.b * d,
        next.c * a + next.d * c,
        next.c * b + next.d * d,
        next.a * tx + next.b * ty + next.tx,
        next.c * tx + next.d * ty + next.ty);
  }

  /**
   * What undoes this.
   *
   * @return the transform that takes every point back
   */
  public Affine inverse() {
    double det = a * d - b * c;
    double ia = d / det;
    double ib = -b / det;
    double ic = -c / det;
    double id = a / det;
    return new Affine(ia, ib, ic, id, -(ia * tx + ib * ty), -(ic * tx + id * ty));
  }

  /**
   * Whether this and another move every point to nearly the same place.
   *
   * @param other the other transform
   * @return true when they differ by no more than rounding
   */
  public boolean near(Affine other) {
    double[] mine = {a, b, c, d, tx, ty};
    double[] theirs = {other.a, other.b, other.c, other.d, other.tx, other.ty};
    for (int i = 0; i < mine.length; i++) {
      if (StrictMath.abs(mine[i] - theirs[i]) > 1e-9 * (1 + StrictMath.abs(mine[i]))) {
        return false;
      }
    }
    return true;
  }

  /**
   * Where a point goes.
   *
   * @param p the point
   * @return its new place
   */
  public Point apply(Point p) {
    return new Point(x(p.x(), p.y()), y(p.x(), p.y()));
  }

  /**
   * The new x of a point.
   *
   * @param x x of the point
   * @param y y of the point
   * @return its new x
   */
  public double x(double x, double y) {
    return Snapping.tidy(a * x + b * y + tx);
  }

  /**
   * The new y of a point.
   *
   * @param x x of the point
   * @param y y of the point
   * @return its new y
   */
  public double y(double x, double y) {
    return Snapping.tidy(c * x + d * y + ty);
  }

  /**
   * How a direction with a size, such as a velocity, is turned or mirrored, keeping its size.
   *
   * @param v the vector
   * @return the turned or mirrored vector
   */
  public Point direction(Point v) {
    if (straight()) {
      return v;
    }
    double s = scale();
    return new Point(
        Snapping.tidy((a * v.x() + b * v.y()) / s), Snapping.tidy((c * v.x() + d * v.y()) / s));
  }

  /**
   * How a shape around its own centre is turned, mirrored and scaled, without the move.
   *
   * @param v a point relative to the centre
   * @return where it goes, relative to the centre
   */
  public Point shape(Point v) {
    return new Point(Snapping.tidy(a * v.x() + b * v.y()), Snapping.tidy(c * v.x() + d * v.y()));
  }

  /**
   * How a direction given as an angle is turned or mirrored.
   *
   * @param degrees the angle, counter-clockwise from the x axis
   * @return the new angle; the same when nothing is turned or mirrored
   */
  public double angle(double degrees) {
    if (straight()) {
      return degrees;
    }
    double turn = StrictMath.toDegrees(StrictMath.atan2(c, a));
    return Snapping.tidy(flips() ? turn - degrees : degrees + turn);
  }

  /**
   * How much sizes grow.
   *
   * @return the factor lengths are multiplied by
   */
  public double scale() {
    return StrictMath.sqrt(StrictMath.abs(a * d - b * c));
  }

  /**
   * Whether this mirrors: a turn counter-clockwise becomes one clockwise.
   *
   * @return true for a mirroring
   */
  public boolean flips() {
    return a * d - b * c < 0;
  }

  /** Whether the linear part is the identity: nothing is turned, mirrored or scaled. */
  private boolean straight() {
    return a == 1 && b == 0 && c == 0 && d == 1;
  }
}
