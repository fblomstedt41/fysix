package net.force2dev.fysix2.sim.internal;

import net.force2dev.fysix2.sim.api.SimConstants;

/**
 * Moves one circle through one step without letting it pass through a wall or a body.
 *
 * <p>The movement is tested along its whole length (a swept test), so thin walls and high speeds
 * cannot be tunnelled through (FX_R04.18). At a contact the circle is placed exactly at the surface
 * and its velocity is then reflected, measured against the surface's own motion; it is never left
 * inside (FX_R04.19). A last pass pushes the circle out of anything it still overlaps.
 */
final class Mover {

  /** Called once per contact. */
  interface ContactListener {
    void contact(boolean body, int surfaceIndex, double x, double y, double impactSpeed);
  }

  private static final int MAX_CONTACTS_PER_STEP = 6;
  private static final double OVERLAP_TOLERANCE = 1e-9;

  /** Impacts slower than this are resting contact and are not reported. */
  static final double REPORT_SPEED = 1.0;

  private final Walls walls;
  private final Bodies bodies;
  private final Tuning tuning;
  private final int[] nearby;

  // The state of the circle being moved.
  double x;
  double y;
  double vx;
  double vy;

  // The earliest contact found by the current search.
  private double hitTime;
  private double hitNormalX;
  private double hitNormalY;
  private boolean hitIsBody;
  private int hitIndex;

  Mover(Walls walls, Bodies bodies, Tuning tuning) {
    this.walls = walls;
    this.bodies = bodies;
    this.tuning = tuning;
    this.nearby = new int[walls.edgeCount];
  }

  /** Moves the circle for one step, starting from and leaving the result in the fields. */
  void move(double radius, ContactListener listener) {
    double remaining = SimConstants.TICK_SECONDS;
    double elapsed = 0;
    for (int contact = 0; contact <= MAX_CONTACTS_PER_STEP && remaining > 0; contact++) {
      findEarliestContact(radius, remaining, elapsed);
      if (hitTime >= remaining) {
        x += vx * remaining;
        y += vy * remaining;
        break;
      }
      x += vx * hitTime;
      y += vy * hitTime;
      elapsed += hitTime;
      remaining -= hitTime;
      bounce(listener);
      if (contact == MAX_CONTACTS_PER_STEP) {
        break; // Wedged between surfaces: stay at the last contact for the rest of the step.
      }
    }
    pushOutOfOverlaps(radius);
  }

  private void findEarliestContact(double radius, double remaining, double elapsed) {
    hitTime = Double.POSITIVE_INFINITY;
    double endX = x + vx * remaining;
    double endY = y + vy * remaining;
    int n =
        walls.query(
            StrictMath.min(x, endX) - radius,
            StrictMath.min(y, endY) - radius,
            StrictMath.max(x, endX) + radius,
            StrictMath.max(y, endY) + radius,
            nearby);
    for (int i = 0; i < n; i++) {
      sweepAgainstEdge(nearby[i], radius);
    }
    for (int b = 0; b < bodies.count; b++) {
      double cx = bodies.x[b] + bodies.vx[b] * elapsed;
      double cy = bodies.y[b] + bodies.vy[b] * elapsed;
      double t =
          sweepAgainstCircle(
              x - cx,
              y - cy,
              vx - bodies.vx[b],
              vy - bodies.vy[b],
              radius + bodies.defs[b].radius());
      if (t < hitTime) {
        hitTime = t;
        double nx = x + vx * t - (cx + bodies.vx[b] * t);
        double ny = y + vy * t - (cy + bodies.vy[b] * t);
        double length = StrictMath.sqrt(nx * nx + ny * ny);
        hitNormalX = nx / length;
        hitNormalY = ny / length;
        hitIsBody = true;
        hitIndex = b;
      }
    }
  }

  /** Tests the circle's path against one wall edge: its two faces and its two end points. */
  private void sweepAgainstEdge(int edge, double radius) {
    double ax = walls.ax[edge];
    double ay = walls.ay[edge];
    double ex = walls.bx[edge] - ax;
    double ey = walls.by[edge] - ay;
    double lengthSquared = ex * ex + ey * ey;
    if (lengthSquared == 0) {
      return;
    }
    double length = StrictMath.sqrt(lengthSquared);
    double nx = -ey / length;
    double ny = ex / length;
    double side = (x - ax) * nx + (y - ay) * ny;
    double approach = vx * nx + vy * ny;
    if (side >= 0 ? approach < 0 : approach > 0) {
      double distance = StrictMath.abs(side);
      double speed = StrictMath.abs(approach);
      double t = distance > radius ? (distance - radius) / speed : 0;
      double u = ((x + vx * t - ax) * ex + (y + vy * t - ay) * ey) / lengthSquared;
      if (u >= 0 && u <= 1 && t < hitTime) {
        hitTime = t;
        hitNormalX = side >= 0 ? nx : -nx;
        hitNormalY = side >= 0 ? ny : -ny;
        hitIsBody = false;
        hitIndex = edge;
      }
    }
    sweepAgainstCorner(edge, ax, ay, radius);
    sweepAgainstCorner(edge, walls.bx[edge], walls.by[edge], radius);
  }

  private void sweepAgainstCorner(int edge, double cx, double cy, double radius) {
    double t = sweepAgainstCircle(x - cx, y - cy, vx, vy, radius);
    if (t < hitTime) {
      double nx = x + vx * t - cx;
      double ny = y + vy * t - cy;
      double length = StrictMath.sqrt(nx * nx + ny * ny);
      if (length > 0) {
        hitTime = t;
        hitNormalX = nx / length;
        hitNormalY = ny / length;
        hitIsBody = false;
        hitIndex = edge;
      }
    }
  }

  /**
   * When does a point at {@code (px, py)} moving with {@code (pvx, pvy)} come within {@code
   * distance} of the origin? Returns infinity when it does not, or is moving away; 0 when it is
   * already inside and moving inward.
   */
  private static double sweepAgainstCircle(
      double px, double py, double pvx, double pvy, double distance) {
    double closing = px * pvx + py * pvy;
    if (closing >= 0) {
      return Double.POSITIVE_INFINITY;
    }
    double gap = px * px + py * py - distance * distance;
    if (gap <= 0) {
      return 0;
    }
    double speedSquared = pvx * pvx + pvy * pvy;
    double discriminant = closing * closing - speedSquared * gap;
    if (discriminant < 0) {
      return Double.POSITIVE_INFINITY;
    }
    return (-closing - StrictMath.sqrt(discriminant)) / speedSquared;
  }

  /** Reflects the velocity at the contact found, measured against the surface's own motion. */
  private void bounce(ContactListener listener) {
    double surfaceVx = hitIsBody ? bodies.vx[hitIndex] : 0;
    double surfaceVy = hitIsBody ? bodies.vy[hitIndex] : 0;
    double restitution = hitIsBody ? tuning.bodyRestitution : tuning.wallRestitution;
    double friction = hitIsBody ? tuning.bodyFriction : tuning.wallFriction;
    double rvx = vx - surfaceVx;
    double rvy = vy - surfaceVy;
    double normalSpeed = rvx * hitNormalX + rvy * hitNormalY;
    if (normalSpeed >= 0) {
      return;
    }
    double tangentX = rvx - normalSpeed * hitNormalX;
    double tangentY = rvy - normalSpeed * hitNormalY;
    double keep = 1.0 - friction;
    vx = surfaceVx + tangentX * keep - restitution * normalSpeed * hitNormalX;
    vy = surfaceVy + tangentY * keep - restitution * normalSpeed * hitNormalY;
    if (-normalSpeed >= REPORT_SPEED) {
      listener.contact(
          hitIsBody, hitIsBody ? hitIndex : walls.wallOf[hitIndex], x, y, -normalSpeed);
    }
  }

  /**
   * Moves the circle out of anything it still overlaps at the end of the step, bodies being where
   * they are at the next tick, and removes any velocity into the surface.
   */
  private void pushOutOfOverlaps(double radius) {
    for (int pass = 0; pass < 3; pass++) {
      boolean moved = false;
      int n = walls.query(x - radius, y - radius, x + radius, y + radius, nearby);
      for (int i = 0; i < n; i++) {
        int edge = nearby[i];
        double ex = walls.bx[edge] - walls.ax[edge];
        double ey = walls.by[edge] - walls.ay[edge];
        double lengthSquared = ex * ex + ey * ey;
        if (lengthSquared == 0) {
          continue;
        }
        double u = ((x - walls.ax[edge]) * ex + (y - walls.ay[edge]) * ey) / lengthSquared;
        u = StrictMath.max(0, StrictMath.min(1, u));
        moved |= pushAwayFrom(walls.ax[edge] + ex * u, walls.ay[edge] + ey * u, radius, 0, 0);
      }
      for (int b = 0; b < bodies.count; b++) {
        moved |=
            pushAwayFrom(
                bodies.nextX[b],
                bodies.nextY[b],
                radius + bodies.defs[b].radius(),
                bodies.vx[b],
                bodies.vy[b]);
      }
      if (!moved) {
        return;
      }
    }
  }

  private boolean pushAwayFrom(
      double cx, double cy, double distance, double surfaceVx, double surfaceVy) {
    double dx = x - cx;
    double dy = y - cy;
    double current = StrictMath.sqrt(dx * dx + dy * dy);
    if (current >= distance - OVERLAP_TOLERANCE || current == 0) {
      return false;
    }
    double nx = dx / current;
    double ny = dy / current;
    x = cx + nx * distance;
    y = cy + ny * distance;
    double inward = (vx - surfaceVx) * nx + (vy - surfaceVy) * ny;
    if (inward < 0) {
      vx -= inward * nx;
      vy -= inward * ny;
    }
    return true;
  }
}
