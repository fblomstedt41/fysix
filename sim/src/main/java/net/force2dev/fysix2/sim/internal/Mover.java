package net.force2dev.fysix2.sim.internal;

import net.force2dev.fysix2.format.api.WallDef;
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

  /**
   * Called once per contact, with the circle's centre as it touched and the surface's normal there,
   * pointing toward the circle.
   */
  interface ContactListener {
    void contact(
        boolean body,
        int surfaceIndex,
        double x,
        double y,
        double normalX,
        double normalY,
        double impactSpeed);
  }

  private static final int MAX_CONTACTS_PER_STEP = 6;

  /** How far an object may lie inside what it touches and still count as only touching it. */
  static final double OVERLAP_TOLERANCE = 1e-9;

  /** Impacts slower than this are never reported. */
  static final double REPORT_SPEED = 1.0;

  /**
   * An impact no faster than this many times the speed the object gained from forces during the
   * step is the object lying against the surface, not hitting it: it does not bounce and is not
   * reported.
   */
  static final double RESTING_FACTOR = 2.0;

  private static final int PUSH_OUT_PASSES = 4;

  /** Left this deep inside a body after every push, an object had no room: it is crushed. */
  private static final double CRUSH_DEPTH = 0.5;

  /**
   * Closing on a surface more slowly than this, in e/s, is not closing on it. Without the limit an
   * object lying against a surface, whose speed toward it is zero but for rounding, would be found
   * to hit it again and again and use up the step's contacts without moving.
   */
  private static final double APPROACH_LIMIT = 1e-9;

  private final Walls walls;
  private final Bodies bodies;
  private final Tuning tuning;
  private final int[] nearby;

  // The state of the circle being moved.
  double x;
  double y;
  double vx;
  double vy;

  /**
   * How fast the circle turns, in radians per second counter clockwise, and its moment of inertia
   * as a share of its mass times its radius squared; 0 for a circle that does not turn, a ship. A
   * circle that turns is turned by the friction where it touches (FX_R04.25, docs/adr/0104).
   */
  double spin;

  double inertia;

  /** The radius of the circle being moved. */
  private double radius;

  // The earliest contact found by the current search.
  /** The speed the object gained from gravity and thrust in this step. */
  private double forceSpeed;

  // The last surface touched during the step just moved, for landing. NONE when nothing was.
  static final int NONE = -1;

  /** Index of the body last touched, or NONE. */
  int touchedBody;

  /** True when the last surface touched was a wall. */
  boolean touchedWall;

  /** Index of the wall last touched; meaningful when {@code touchedWall}. */
  int touchedWallIndex;

  /**
   * The wall edge of the contact being reported, or NONE for a body: what a wall that wears is worn
   * at (FX_R07.07). Read while the contact is reported.
   */
  int contactEdge = NONE;

  /** The surface normal at the last contact, pointing from the surface to the object. */
  double touchNormalX;

  double touchNormalY;

  /** The fastest the object met a surface during the step, measured across the surface. */
  double touchSpeed;

  /** How fast the object slid along the last surface touched, after friction had its share. */
  double touchSlide;

  /** Where the object was at the last contact. */
  double touchX;

  double touchY;

  /**
   * Index of a body the object is still inside after the step, with no room to get out; or NONE.
   */
  int crushedBy;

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

  /**
   * Moves the circle for one step, starting from and leaving the result in the fields.
   *
   * @param radius the radius of the circle
   * @param forceSpeed the speed gravity and thrust added to the velocity in this step
   * @param listener is told of every real impact
   */
  void move(double radius, double forceSpeed, ContactListener listener) {
    this.forceSpeed = forceSpeed;
    this.radius = radius;
    touchedBody = NONE;
    touchedWall = false;
    touchSpeed = 0;
    touchSlide = 0;
    crushedBy = NONE;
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
    if (side >= 0 ? approach < -APPROACH_LIMIT : approach > APPROACH_LIMIT) {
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
    // The speed toward the origin is closing divided by the distance from it.
    double closing = px * pvx + py * pvy;
    if (closing >= -APPROACH_LIMIT * StrictMath.sqrt(px * px + py * py)) {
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
    double restitution;
    double friction;
    if (hitIsBody) {
      restitution = tuning.bodyRestitution;
      friction = tuning.bodyFriction;
    } else {
      // The wall's material scales the standard wall's values (FX_R07.06); nothing bounces back
      // faster than it came, and no wall takes more than all of the speed along it.
      WallDef.Material material = walls.walls.get(walls.wallOf[hitIndex]).material();
      restitution = StrictMath.min(1, tuning.wallRestitution * material.bounce());
      friction = StrictMath.min(1, tuning.wallFriction * material.friction());
    }
    double rvx = vx - surfaceVx;
    double rvy = vy - surfaceVy;
    double normalSpeed = rvx * hitNormalX + rvy * hitNormalY;
    if (normalSpeed >= 0) {
      return;
    }
    double impact = -normalSpeed;
    touchedBody = hitIsBody ? hitIndex : NONE;
    touchedWall = !hitIsBody;
    touchedWallIndex = hitIsBody ? touchedWallIndex : walls.wallOf[hitIndex];
    touchNormalX = hitNormalX;
    touchNormalY = hitNormalY;
    touchSpeed = StrictMath.max(touchSpeed, impact);
    touchX = x;
    touchY = y;
    boolean resting = impact <= RESTING_FACTOR * forceSpeed;
    double bounceSpeed = resting ? 0 : restitution * impact;
    // Friction takes from the speed along the surface in proportion to how hard the object is
    // pressed against it: the change of its speed across the surface. A glancing blow or an object
    // lying still loses little; it can never be turned around.
    double tangentX = rvx - normalSpeed * hitNormalX;
    double tangentY = rvy - normalSpeed * hitNormalY;
    double along = tangentX * -hitNormalY + tangentY * hitNormalX;
    boolean still = resting && StrictMath.abs(along) < REPORT_SPEED;
    if (inertia > 0 && radius > 0 && still) {
      // Lying on the surface and all but still: at rest, as before W9, and not turned by the
      // jitter of its contacts (docs/adr/0104, the flight-lab review's D1).
      spin = 0;
    }
    if (inertia > 0 && radius > 0 && !still) {
      slideAndTurn(rvx, rvy, friction * (impact + bounceSpeed));
      vx = surfaceVx + touchSlide * -hitNormalY + bounceSpeed * hitNormalX;
      vy = surfaceVy + touchSlide * hitNormalX + bounceSpeed * hitNormalY;
      touchSlide = StrictMath.abs(touchSlide);
    } else {
      double tangentSpeed = StrictMath.sqrt(tangentX * tangentX + tangentY * tangentY);
      double loss = StrictMath.min(tangentSpeed, friction * (impact + bounceSpeed));
      double keep = tangentSpeed > 0 ? (tangentSpeed - loss) / tangentSpeed : 0;
      touchSlide = tangentSpeed - loss;
      vx = surfaceVx + tangentX * keep + bounceSpeed * hitNormalX;
      vy = surfaceVy + tangentY * keep + bounceSpeed * hitNormalY;
    }
    if (!resting && impact >= REPORT_SPEED) {
      contactEdge = hitIsBody ? NONE : hitIndex;
      listener.contact(
          hitIsBody,
          hitIsBody ? hitIndex : walls.wallOf[hitIndex],
          x,
          y,
          hitNormalX,
          hitNormalY,
          impact);
    }
  }

  /**
   * Friction on a circle that turns (FX_R04.25, docs/adr/0104). It first acts against the slip of
   * the point that touches, which is the speed along the surface less the spin times the radius: it
   * takes from the speed along the surface and gives to the spin, never more than stops the slip. A
   * disc that strikes a surface at a slant leaves it turning. What the friction has left once the
   * point no longer slips slows the rolling, as it slowed a sliding object before W9: a stone lying
   * on a planet comes to rest, rolling as it stops, and the speed along the surface is what it was
   * without the turn but where a spin drives it. Leaves the speed along the surface, signed along
   * the tangent (-ny, nx), in {@link #touchSlide}.
   *
   * @param rvx the velocity against the surface, before the contact
   * @param most the most the friction may take from the speed along the surface
   */
  private void slideAndTurn(double rvx, double rvy, double most) {
    double along = rvx * -hitNormalY + rvy * hitNormalX;
    double slip = along - spin * radius;
    // A push along the surface changes the slip by itself and by the turn it gives: 1 + 1/k.
    double change = StrictMath.min(StrictMath.abs(slip) / (1 + 1 / inertia), most);
    double push = slip > 0 ? -change : change;
    along += push;
    spin -= push / (inertia * radius);
    double left = most - change;
    if (left > 0) {
      // It rolls: what is left of the friction slows it, and it goes on rolling.
      along = along > 0 ? StrictMath.max(0, along - left) : StrictMath.min(0, along + left);
      spin = along / radius;
    }
    touchSlide = along;
  }

  /**
   * Moves the circle out of anything it still overlaps at the end of the step, bodies being where
   * they are at the next tick, and removes any velocity into the surface.
   *
   * <p>A body pushes an object only as far as the first wall in the way, and walls are handled
   * after bodies in every pass: an object caught between a moving body and a wall is not pushed
   * into or through the wall. If it cannot slide out of the way it is left inside the body until
   * the body has passed. What being crushed means for the object is decided by FX_R04.28 in wave
   * W2.
   */
  private void pushOutOfOverlaps(double radius) {
    for (int pass = 0; pass < PUSH_OUT_PASSES; pass++) {
      boolean moved = false;
      for (int b = 0; b < bodies.count; b++) {
        moved |= pushOutOfBody(b, radius);
      }
      int n = walls.query(x - radius, y - radius, x + radius, y + radius, nearby);
      if (leaveWall(n, radius)) {
        // Out of the wall: the next pass asks for the edges round the new place.
        moved = true;
        continue;
      }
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
      if (!moved) {
        break;
      }
    }
    for (int b = 0; b < bodies.count; b++) {
      double dx = x - bodies.nextX[b];
      double dy = y - bodies.nextY[b];
      double depth = radius + bodies.defs[b].radius() - StrictMath.sqrt(dx * dx + dy * dy);
      if (depth > CRUSH_DEPTH) {
        crushedBy = b;
      }
    }
  }

  /**
   * Moves the circle out of a body it overlaps, straight away from the body's centre, but no
   * farther than to the first wall in the way: the push is itself a movement, and no movement goes
   * through a wall.
   */
  private boolean pushOutOfBody(int b, double radius) {
    double cx = bodies.nextX[b];
    double cy = bodies.nextY[b];
    double distance = radius + bodies.defs[b].radius();
    double dx = x - cx;
    double dy = y - cy;
    double current = StrictMath.sqrt(dx * dx + dy * dy);
    if (current >= distance - OVERLAP_TOLERANCE || current == 0) {
      return false;
    }
    double nx = dx / current;
    double ny = dy / current;
    // Sweep the push against the walls, as a movement of one time unit.
    double keepVx = vx;
    double keepVy = vy;
    vx = nx * (distance - current);
    vy = ny * (distance - current);
    hitTime = Double.POSITIVE_INFINITY;
    int n =
        walls.query(
            StrictMath.min(x, x + vx) - radius,
            StrictMath.min(y, y + vy) - radius,
            StrictMath.max(x, x + vx) + radius,
            StrictMath.max(y, y + vy) + radius,
            nearby);
    for (int i = 0; i < n; i++) {
      sweepAgainstEdge(nearby[i], radius);
    }
    double share = StrictMath.min(1.0, hitTime);
    x += vx * share;
    y += vy * share;
    if (share < 1.0) {
      // A wall is in the way. The object goes along the wall instead, to the nearest place where
      // it touches both the wall and the body: toward where there is room (FX_R04.28).
      double tangentX = -hitNormalY;
      double tangentY = hitNormalX;
      double fromX = x - cx;
      double fromY = y - cy;
      double along = fromX * tangentX + fromY * tangentY;
      double inside = distance * distance - (fromX * fromX + fromY * fromY);
      if (inside > 0) {
        // Ahead of the body's centre it goes ahead, behind it behind; dead level it goes the way
        // the body is moving.
        double side = along != 0 ? along : bodies.vx[b] * tangentX + bodies.vy[b] * tangentY;
        double root = StrictMath.sqrt(along * along + inside);
        double slide = side >= 0 ? -along + root : -along - root;
        vx = tangentX * slide;
        vy = tangentY * slide;
        hitTime = Double.POSITIVE_INFINITY;
        int m =
            walls.query(
                StrictMath.min(x, x + vx) - radius,
                StrictMath.min(y, y + vy) - radius,
                StrictMath.max(x, x + vx) + radius,
                StrictMath.max(y, y + vy) + radius,
                nearby);
        for (int i = 0; i < m; i++) {
          sweepAgainstEdge(nearby[i], radius);
        }
        double part = StrictMath.min(1.0, hitTime);
        x += vx * part;
        y += vy * part;
        share += part;
      }
    }
    vx = keepVx;
    vy = keepVy;
    double inward = (vx - bodies.vx[b]) * nx + (vy - bodies.vy[b]) * ny;
    if (inward < 0) {
      vx -= inward * nx;
      vy -= inward * ny;
    }
    return share > 0;
  }

  /**
   * Leads a circle whose middle lies inside a wall out of it: across the nearest edge of that wall
   * to a radius outside, taking away its velocity into the wall. Pushed away from the nearest point
   * of the edge, as a circle outside is, it would go deeper in, to a radius deep, and stay there as
   * if only touching the wall (flight lab W5 round 2 and W6, N4). Only the walls of the given edges
   * that come within the radius are asked whether they hold the middle, so the cost falls on a
   * circle that touches a wall, and a middle deeper in than the radius is not found. A door holds
   * only what lies in it as far as it is out: what it closes towards is not led out of it.
   *
   * @param n how many of {@link #nearby} are the edges round the circle
   * @return whether the circle was moved
   */
  private boolean leaveWall(int n, double radius) {
    double best = Double.POSITIVE_INFINITY;
    double outX = 0;
    double outY = 0;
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
      double cx = walls.ax[edge] + ex * u;
      double cy = walls.ay[edge] + ey * u;
      double distance = StrictMath.sqrt((x - cx) * (x - cx) + (y - cy) * (y - cy));
      if (distance < best
          && distance < radius + OVERLAP_TOLERANCE
          && walls.inWall(walls.wallOf[edge], x, y)) {
        best = distance;
        outX = cx;
        outY = cy;
      }
    }
    if (best == Double.POSITIVE_INFINITY || best == 0) {
      return false;
    }
    // From the middle toward the nearest point of the edge is out of the wall.
    double nx = (outX - x) / best;
    double ny = (outY - y) / best;
    x = outX + nx * radius;
    y = outY + ny * radius;
    double inward = vx * nx + vy * ny;
    if (inward < 0) {
      vx -= inward * nx;
      vy -= inward * ny;
    }
    return true;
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
