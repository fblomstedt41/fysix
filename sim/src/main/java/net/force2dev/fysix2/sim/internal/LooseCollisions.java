package net.force2dev.fysix2.sim.internal;

import java.util.Arrays;
import java.util.List;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * Loose objects running into ships and into each other (FX_R01.03, FX_R05.13): they bounce apart by
 * momentum and mass, as ships do with each other (FX_R04.20), and a ship or an asteroid is hurt by
 * the kinetic energy of the impact above the same threshold as between ships (FX_R05.12). Ships
 * with each other are {@link ShipCollisions}.
 *
 * <p>The ships and the loose objects share one numbering here: a ship by its slot, a loose object
 * by the number of ships plus its index.
 */
final class LooseCollisions {

  private static final double DT = SimConstants.TICK_SECONDS;

  /** Rounds of pushing apart what still overlaps after the impacts. */
  private static final int SEPARATION_PASSES = 4;

  /**
   * The time over which a loose object's drift is smoothed, in seconds: long beside the jitter of a
   * heap's contacts, which turns about from one step to the next, and short enough that a stone set
   * rolling turns within a few steps (docs/adr/0104, addendum "a heap at rest stops turning").
   */
  private static final double DRIFT_TIME = 0.5;

  private final Ships ships;
  private final FreeBodies free;
  private final Walls walls;
  private final Bodies bodies;
  private final Combat combat;
  private final Gravity pull;
  private final Tuning tuning;
  private final int[] nearby;
  private final double[] gravity = new double[2];

  /** Where each loose object was before it moved in the step. */
  private final double[] startX = new double[SimConstants.MAX_FREE_BODIES];

  private final double[] startY = new double[SimConstants.MAX_FREE_BODIES];

  /** How far each loose object had turned before it moved in the step. */
  private final double[] startAngle = new double[SimConstants.MAX_FREE_BODIES];

  /** Whether each loose object touched a wall, a body, a ship or another object in the step. */
  private final boolean[] touching = new boolean[SimConstants.MAX_FREE_BODIES];

  /**
   * What each loose object was found to lie on in the step: a body by its index, {@code
   * FreeBodies.LEVEL} for a wall, or {@link #UNFOUND}; then, from the objects it met, what they lie
   * on.
   */
  private final int[] found = new int[SimConstants.MAX_FREE_BODIES];

  /** Nothing found yet for an object in the step. */
  private static final int UNFOUND = -2;

  /** The pairs of loose objects that met in the step, by their indices; grown as needed. */
  private int[] metA = new int[64];

  private int[] metB = new int[64];

  private int met;

  /** The damage each loose object takes in the step, given once all impacts are known. */
  private final double[] objectDamage = new double[SimConstants.MAX_FREE_BODIES];

  /** The slot of the ship that hurt each loose object most recently in the step, or -1. */
  private final int[] objectDamageBy = new int[SimConstants.MAX_FREE_BODIES];

  /**
   * The damage each cargo takes in the step from knocks against walls and bodies as it moved, given
   * with the damage of the impacts (FX_R07.03.12).
   */
  private final double[] knocks = new double[SimConstants.MAX_FREE_BODIES];

  LooseCollisions(
      Ships ships,
      FreeBodies free,
      Walls walls,
      Bodies bodies,
      Combat combat,
      Gravity pull,
      Tuning tuning) {
    this.ships = ships;
    this.free = free;
    this.walls = walls;
    this.bodies = bodies;
    this.combat = combat;
    this.pull = pull;
    this.tuning = tuning;
    this.nearby = new int[walls.edgeCount];
  }

  /**
   * Notes where a loose object is now as where it began the step: it went through a wormhole, and
   * did not move there (docs/adr/0115).
   */
  void restart(int f) {
    startX[f] = free.x[f];
    startY[f] = free.y[f];
  }

  /** Notes where the loose objects are before they move. */
  void rememberStart() {
    for (int f = 0; f < free.count; f++) {
      startX[f] = free.x[f];
      startY[f] = free.y[f];
      startAngle[f] = free.angle[f];
      touching[f] = false;
      found[f] = UNFOUND;
      knocks[f] = 0;
    }
    met = 0;
  }

  /**
   * Notes that a loose object touched a wall or a body as it moved: a body by its index, or {@code
   * Mover.NONE} for a wall.
   */
  void touched(int f, int body) {
    touching[f] = true;
    found[f] = body != Mover.NONE ? body : FreeBodies.LEVEL;
  }

  /** Notes the damage a loose object took knocking against a wall or a body as it moved. */
  void knock(int f, double damage) {
    knocks[f] += damage;
  }

  /**
   * Resolves the first contact of every pair of a ship and a loose object, and of two loose
   * objects, whose paths in the step brought them together; then pushes apart what still overlaps,
   * the light one farther; then hurts the asteroids, which may explode.
   */
  void resolve(long now, List<SimEvent> out) {
    if (free.count == 0) {
      return;
    }
    boolean knocked = false;
    for (int f = 0; f < free.count; f++) {
      knocked |= knocks[f] > 0;
    }
    int n = ships.count + free.count;
    for (int f = 0; f < free.count; f++) {
      objectDamage[f] = 0;
      objectDamageBy[f] = -1;
    }
    for (int a = 0; a < n; a++) {
      for (int b = StrictMath.max(a + 1, ships.count); b < n; b++) {
        if (present(a) && present(b)) {
          collide(a, b, now, out);
        }
      }
    }
    for (int pass = 0; pass < SEPARATION_PASSES; pass++) {
      boolean moved = false;
      for (int a = 0; a < n; a++) {
        for (int b = StrictMath.max(a + 1, ships.count); b < n; b++) {
          if (present(a) && present(b)) {
            moved |= separate(a, b);
          }
        }
      }
      if (!moved) {
        break;
      }
    }
    settle();
    if (knocked) {
      // A cargo's knocks against walls and bodies are hurt with its impacts, in one pass, so that
      // an object that breaks and is replaced by the last one takes no other's damage
      // (architecture review W7, objects, finding 1).
      for (int f = 0; f < free.count; f++) {
        objectDamage[f] += knocks[f];
      }
    }
    // From the last index down, so that an asteroid that explodes and is replaced by the last one
    // has its place taken by one already dealt with.
    for (int f = free.count - 1; f >= 0; f--) {
      if (objectDamage[f] > 0) {
        combat.hurtObject(f, objectDamageBy[f], objectDamage[f], now, out);
      }
    }
  }

  private boolean present(int k) {
    return k >= ships.count || !ships.destroyed[k];
  }

  private boolean ship(int k) {
    return k < ships.count;
  }

  private double x(int k) {
    return ship(k) ? ships.x[k] : free.x[k - ships.count];
  }

  private double y(int k) {
    return ship(k) ? ships.y[k] : free.y[k - ships.count];
  }

  private double vx(int k) {
    return ship(k) ? ships.vx[k] : free.vx[k - ships.count];
  }

  private double vy(int k) {
    return ship(k) ? ships.vy[k] : free.vy[k - ships.count];
  }

  private double x0(int k) {
    return ship(k) ? combat.startX[k] : startX[k - ships.count];
  }

  private double y0(int k) {
    return ship(k) ? combat.startY[k] : startY[k - ships.count];
  }

  private double radius(int k) {
    return ship(k) ? ships.radius(k, tuning) : free.defs[k - ships.count].radius();
  }

  private double mass(int k) {
    return ship(k) ? ships.mass(k, tuning) : free.defs[k - ships.count].mass();
  }

  /** Tells whether one stays where it is: an anchored loose object, which nothing moves. */
  private boolean anchored(int k) {
    return !ship(k) && free.anchored[k - ships.count];
  }

  private void velocity(int k, double vx, double vy) {
    if (anchored(k)) {
      return;
    }
    if (ship(k)) {
      ships.vx[k] = vx;
      ships.vy[k] = vy;
      ships.landedOn[k] = Ships.NOT_LANDED;
    } else {
      free.vx[k - ships.count] = vx;
      free.vy[k - ships.count] = vy;
    }
  }

  private void moveTo(int k, double x, double y) {
    if (anchored(k)) {
      return;
    }
    if (ship(k)) {
      ships.x[k] = x;
      ships.y[k] = y;
      ships.landedOn[k] = Ships.NOT_LANDED;
    } else {
      free.x[k - ships.count] = x;
      free.y[k - ships.count] = y;
    }
  }

  private void collide(int a, int b, long now, List<SimEvent> out) {
    double ax0 = x0(a);
    double ay0 = y0(a);
    double bx0 = x0(b);
    double by0 = y0(b);
    double adx = x(a) - ax0;
    double ady = y(a) - ay0;
    double bdx = x(b) - bx0;
    double bdy = y(b) - by0;
    double ra = radius(a);
    double rb = radius(b);
    double t = Geometry.pathReachesCircle(ax0 - bx0, ay0 - by0, adx - bdx, ady - bdy, ra + rb);
    if (t > 1) {
      return;
    }
    double ax = ax0 + adx * t;
    double ay = ay0 + ady * t;
    double bx = bx0 + bdx * t;
    double by = by0 + bdy * t;
    double nx = ax - bx;
    double ny = ay - by;
    double distance = StrictMath.sqrt(nx * nx + ny * ny);
    if (distance == 0) {
      nx = 1;
      ny = 0;
    } else {
      nx /= distance;
      ny /= distance;
    }
    double closing = (vx(a) - vx(b)) * nx + (vy(a) - vy(b)) * ny;
    if (closing >= 0) {
      return;
    }
    double ma = mass(a);
    double mb = mass(b);
    boolean fixedA = anchored(a);
    boolean fixedB = anchored(b);
    if (fixedA && fixedB) {
      return;
    }
    // An anchored object gives way to nothing: it is as heavy as can be, and the other bounces
    // off it alone.
    double impulse =
        fixedA || fixedB
            ? -(1 + tuning.shipRestitution) * closing * (fixedA ? mb : ma)
            : -(1 + tuning.shipRestitution) * closing / (1 / ma + 1 / mb);
    velocity(a, vx(a) + impulse / ma * nx, vy(a) + impulse / ma * ny);
    velocity(b, vx(b) - impulse / mb * nx, vy(b) - impulse / mb * ny);
    if (!ship(a)) {
      touching[a - ships.count] = true;
      meet(a - ships.count, b - ships.count);
    }
    touching[b - ships.count] = true;
    if (-closing > Mover.RESTING_FACTOR * DT * StrictMath.max(pullOn(a), pullOn(b))) {
      // Things that lie on each other, pressed together by no more than gravity in a step, keep
      // the impact without friction, as before W9: a heap comes to rest (docs/adr/0104, the
      // flight-lab review's D1).
      rub(a, b, nx, ny, ra, rb, impulse);
    } else {
      rest(a, b, nx, ny);
    }
    if (t > 0) {
      // They met during the step: from where they touched, each finishes the step with its new
      // velocity, unless that would take it into or through a wall, or into a body.
      double rest = (1 - t) * DT;
      place(a, ax + vx(a) * rest, ay + vy(a) * rest, ax, ay, ra);
      place(b, bx + vx(b) * rest, by + vy(b) * rest, bx, by, rb);
    }
    double cx = (ax * rb + bx * ra) / (ra + rb);
    double cy = (ay * rb + by * ra) / (ra + rb);
    double impact = -closing;
    String other = free.defs[b - ships.count].id();
    out.add(
        new SimEvent.Collided(
            now,
            ship(a) ? SimEvent.Mover.SHIP : SimEvent.Mover.FREE_BODY,
            ship(a) ? a : a - ships.count,
            SimEvent.Surface.OBJECT,
            other,
            ax,
            ay,
            impact));
    // In thousands, as between ships.
    double energy =
        fixedA || fixedB
            ? 0.5 * (fixedA ? mb : ma) * impact * impact / 1000
            : 0.5 * ma * mb / (ma + mb) * impact * impact / 1000;
    double over = energy - tuning.shipDamageThreshold;
    if (over > 0) {
      double damage = over * tuning.shipDamageFactor;
      // Each takes it on the side that faced the other as they met (docs/adr/0114).
      hurt(a, b, damage, cx, cy, -nx, -ny, now, out);
      hurt(b, a, damage, cx, cy, nx, ny, now, out);
    }
  }

  /**
   * The friction of an impact (FX_R04.25, docs/adr/0104): where the two touch, a push along the
   * contact against the slip of the two surfaces there, at most the tuning's share of the impact's
   * own push and never more than stops the slip. It acts on the point of contact, so it turns a
   * loose object as well as moving it; a ship's heading is its pilot's, and it takes only the push.
   * Momentum is kept, and between two loose objects the angular momentum too. An impact in which
   * nothing can turn, a ship's against an anchored object, has no friction, as before W9: a ship
   * that leans on a laid mine slides off it.
   *
   * @param nx the contact's normal, from b to a
   * @param impulse the impact's push along the normal, on a
   */
  private void rub(int a, int b, double nx, double ny, double ra, double rb, double impulse) {
    if (tuning.objectFriction <= 0 || (inverseInertia(a) == 0 && inverseInertia(b) == 0)) {
      return;
    }
    double tx = -ny;
    double ty = nx;
    // The point of contact moves with its object and with the object's turn: a point at -ra·n
    // from a's middle moves by -spin·ra along the tangent, one at +rb·n from b's by +spin·rb.
    double slip = (vx(a) - vx(b)) * tx + (vy(a) - vy(b)) * ty - spin(a) * ra - spin(b) * rb;
    double give =
        inverseMass(a) + inverseMass(b) + inverseInertia(a) * ra * ra + inverseInertia(b) * rb * rb;
    if (slip == 0 || give == 0) {
      return;
    }
    double most = tuning.objectFriction * StrictMath.abs(impulse);
    double push = StrictMath.min(StrictMath.abs(slip) / give, most) * (slip > 0 ? -1 : 1);
    velocity(a, vx(a) + push * inverseMass(a) * tx, vy(a) + push * inverseMass(a) * ty);
    velocity(b, vx(b) - push * inverseMass(b) * tx, vy(b) - push * inverseMass(b) * ty);
    turn(a, -ra * push * inverseInertia(a));
    turn(b, -rb * push * inverseInertia(b));
  }

  /**
   * Two things that lie on each other, pressed together by no more than gravity in a step, and that
   * all but do not slide along each other, are at rest there: whatever can turn of the two stops
   * turning, as an object lying still on a wall or a body does (Mover's "still" rule). Without it a
   * stone that came to rest touching only other stones kept the spin it had when it stopped, for
   * ever (docs/adr/0104, addendum 2026-12-11; the W9 gate's flight-lab review, D1).
   *
   * @param nx the contact's normal, from b to a
   */
  private void rest(int a, int b, double nx, double ny) {
    double along = (vx(a) - vx(b)) * -ny + (vy(a) - vy(b)) * nx;
    if (StrictMath.abs(along) >= Mover.REPORT_SPEED) {
      return;
    }
    stop(a);
    stop(b);
  }

  /** Notes two loose objects that met in the step. */
  private void meet(int a, int b) {
    if (met == metA.length) {
      metA = Arrays.copyOf(metA, 2 * met);
      metB = Arrays.copyOf(metB, 2 * met);
    }
    metA[met] = a;
    metB[met] = b;
    met++;
  }

  /**
   * A heap at rest stops turning (FX_R04.25; docs/adr/0104, addenda "a heap at rest stops turning"
   * and "a heap near a moving moon"). In a heap two or more deep the weight of the stones above
   * makes every contact jitter: speeds of several e/s, which turn about from step to step, though
   * nothing goes anywhere. The still rules of a contact read the speeds of one step ({@link #rest},
   * and Mover's for walls and bodies), so they seldom hold there, and the friction of the jitter
   * turns the stones for ever. Here an object is judged by where it has gone instead: its drift,
   * how far it moved in each step against what it lies on, smoothed over {@link #DRIFT_TIME}. Over
   * a few steps the jitter cancels, so the drift of an object that goes nowhere is small. An object
   * that touched something in the step and whose drift is under {@code Mover.REPORT_SPEED}, the
   * still rules' speed, is at rest: it stops turning, and does not turn in the step. Like the other
   * still rules it only takes spin away.
   *
   * <p>What an object lies on ({@code FreeBodies.restsOn}) is found by its contacts: the body it
   * touched, or a wall, which stands still; an object that touched only other objects lies on what
   * they lie on, down through the heap. One that touched nothing, or nothing that was found, keeps
   * what it lay on before. So a heap on a moon in orbit drifts against the moon, and a heap on
   * walls against the level, though a moon whose pull reaches it goes by.
   */
  private void settle() {
    boolean spread = true;
    while (spread) {
      spread = false;
      for (int i = 0; i < met; i++) {
        int a = metA[i];
        int b = metB[i];
        if (found[a] == UNFOUND && found[b] != UNFOUND) {
          found[a] = found[b];
          spread = true;
        } else if (found[b] == UNFOUND && found[a] != UNFOUND) {
          found[b] = found[a];
          spread = true;
        }
      }
    }
    double share = DT / DRIFT_TIME;
    for (int f = 0; f < free.count; f++) {
      if (free.anchored[f]) {
        continue;
      }
      if (found[f] != UNFOUND) {
        free.restsOn[f] = found[f];
      }
      double sx = free.x[f] - startX[f];
      double sy = free.y[f] - startY[f];
      int on = free.restsOn[f];
      if (on != FreeBodies.LEVEL) {
        sx -= bodies.vx[on] * DT;
        sy -= bodies.vy[on] * DT;
      }
      free.driftX[f] += (sx / DT - free.driftX[f]) * share;
      free.driftY[f] += (sy / DT - free.driftY[f]) * share;
      double drift =
          StrictMath.sqrt(free.driftX[f] * free.driftX[f] + free.driftY[f] * free.driftY[f]);
      if (touching[f] && drift < Mover.REPORT_SPEED && inverseInertia(f + ships.count) > 0) {
        free.spin[f] = 0;
        free.angle[f] = startAngle[f];
      }
    }
  }

  /** Stops one turning, when it is a loose object that can turn. */
  private void stop(int k) {
    if (inverseInertia(k) > 0) {
      free.spin[k - ships.count] = 0;
    }
  }

  /** How hard gravity pulls at one, as much of it as it feels, in e/s². */
  private double pullOn(int k) {
    pull.at(x(k), y(k), gravity);
    double factor = ship(k) ? tuning.gravityShipFactor : tuning.gravityFreeBodyFactor;
    return StrictMath.sqrt(gravity[0] * gravity[0] + gravity[1] * gravity[1]) * factor;
  }

  private double spin(int k) {
    return ship(k) ? 0 : free.spin[k - ships.count];
  }

  private double inverseMass(int k) {
    return anchored(k) ? 0 : 1 / mass(k);
  }

  /** One over the moment of inertia; 0 for what does not turn: a ship, or an anchored object. */
  private double inverseInertia(int k) {
    if (ship(k)) {
      return 0;
    }
    int f = k - ships.count;
    double share = free.inertiaShare(f, tuning);
    double r = free.defs[f].radius();
    return share > 0 && r > 0 ? 1 / (share * free.defs[f].mass() * r * r) : 0;
  }

  private void turn(int k, double change) {
    if (!ship(k) && change != 0) {
      int f = k - ships.count;
      free.spin[f] = FreeBodies.capped(free.spin[f] + change, tuning);
    }
  }

  /**
   * Hurts a ship at once, or notes the damage of an asteroid for the end of the pass. A laid mine
   * that is not yet armed takes no harm from what runs into it: until then it is a solid thing and
   * nothing more, so that its layer and the ships near it are safe from it (flight lab W6, B1).
   */
  private void hurt(
      int k,
      int by,
      double damage,
      double x,
      double y,
      double towardX,
      double towardY,
      long now,
      List<SimEvent> out) {
    int slot = ship(by) ? by : -1;
    if (ship(k)) {
      combat.hurtFrom(
          k, slot, SimEvent.DamageCause.OBJECT, damage, x, y, towardX, towardY, now, out);
    } else if (free.arming[k - ships.count] > 0) {
      return;
    } else {
      objectDamage[k - ships.count] += damage;
      if (slot >= 0) {
        objectDamageBy[k - ships.count] = slot;
      }
    }
  }

  /** Pushes two apart until they no longer overlap, the light one farther. */
  private boolean separate(int a, int b) {
    double nx = x(a) - x(b);
    double ny = y(a) - y(b);
    double distance = StrictMath.sqrt(nx * nx + ny * ny);
    double overlap = radius(a) + radius(b) - distance;
    if (overlap <= Mover.OVERLAP_TOLERANCE) {
      return false;
    }
    if (distance == 0) {
      nx = 1;
      ny = 0;
    } else {
      nx /= distance;
      ny /= distance;
    }
    if (anchored(a) && anchored(b)) {
      return false;
    }
    double ma = mass(a);
    double mb = mass(b);
    double shareA = anchored(a) ? 0 : anchored(b) ? 1 : mb / (ma + mb);
    boolean movedA = push(a, nx, ny, overlap * shareA);
    boolean movedB = push(b, -nx, -ny, overlap * (movedA ? 1 - shareA : 1));
    if (!movedB && movedA && shareA < 1) {
      push(a, nx, ny, overlap * (1 - shareA));
    }
    return movedA || movedB;
  }

  private boolean push(int k, double nx, double ny, double distance) {
    if (anchored(k)) {
      return false;
    }
    double x = x(k) + nx * distance;
    double y = y(k) + ny * distance;
    if (!fits(k, x, y, radius(k))) {
      return false;
    }
    moveTo(k, x, y);
    return true;
  }

  /** Moves one to a place, or to a second place when the first does not fit. */
  private void place(int k, double x, double y, double x2, double y2, double radius) {
    if (fits(k, x, y, radius)) {
      moveTo(k, x, y);
    } else if (fits(k, x2, y2, radius)) {
      moveTo(k, x2, y2);
    }
  }

  /**
   * Tells whether one can be moved straight from where it is to a place: no wall or body there, and
   * no wall crossed on the way (FX_R04.18). As for ships, a place no deeper into a wall or a body
   * than where it already is will do.
   */
  private boolean fits(int k, double x, double y, double radius) {
    double clear = radius - 2 * Mover.OVERLAP_TOLERANCE;
    if (walls.contains(x, y)) {
      return false;
    }
    double px = x(k);
    double py = y(k);
    double wall = walls.distanceToNearestEdge(x, y);
    if (wall < clear && wall < walls.distanceToNearestEdge(px, py) - Mover.OVERLAP_TOLERANCE) {
      return false;
    }
    for (int i = 0; i < bodies.count; i++) {
      double there = distance(x, y, bodies.nextX[i], bodies.nextY[i]) - bodies.defs[i].radius();
      if (there < clear) {
        double now = distance(px, py, bodies.nextX[i], bodies.nextY[i]);
        if (there < now - bodies.defs[i].radius() - Mover.OVERLAP_TOLERANCE) {
          return false;
        }
      }
    }
    int n =
        walls.query(
            StrictMath.min(px, x),
            StrictMath.min(py, y),
            StrictMath.max(px, x),
            StrictMath.max(py, y),
            nearby);
    for (int i = 0; i < n; i++) {
      int e = nearby[i];
      double crossing =
          Geometry.pathCrossesSegment(
              px, py, x - px, y - py, walls.ax[e], walls.ay[e], walls.bx[e], walls.by[e]);
      if (crossing <= 1) {
        return false;
      }
    }
    return true;
  }

  private static double distance(double ax, double ay, double bx, double by) {
    double dx = ax - bx;
    double dy = ay - by;
    return StrictMath.sqrt(dx * dx + dy * dy);
  }
}
