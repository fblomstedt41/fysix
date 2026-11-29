package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.EventSink;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WorldView;

/** The simulated world: ships, loose objects, bodies on their paths, and walls. */
public final class World implements Simulation {

  private static final double DT = SimConstants.TICK_SECONDS;
  private static final int NOT_LANDED = -1;
  private static final int ON_WALL = -2;

  private final LevelDef level;
  private final Tuning tuning;
  private final Bodies bodies;
  private final Walls walls;
  private final Mover mover;
  private final double[] gravity = new double[2];

  private final int ships;
  private final double[] shipX;
  private final double[] shipY;
  private final double[] shipVx;
  private final double[] shipVy;
  private final double[] shipHeading;
  private final double[] shipTurnRate;
  private final double[] shipThrust;

  /** What each ship sits landed on: NOT_LANDED, ON_WALL, or the index of a body. */
  private final int[] shipLandedOn;

  /** A landed ship's place relative to the body it sits on, or its fixed place on a wall. */
  private final double[] shipRestX;

  private final double[] shipRestY;
  private final boolean[] shipCrushed;

  // A ship's passage through the near zone of each body that gives a slingshot bonus: whether it
  // is inside, how fast it came in, how far around it has gone, and whether it touched the body.
  private final boolean[][] passInside;
  private final double[][] passEntrySpeed;
  private final double[][] passSwept;
  private final double[][] passAngle;
  private final boolean[][] passSpoiled;
  private final boolean[] freeCrushed;
  private int freeCount;
  private long spawned;

  private final FreeBodyDef[] freeDefs;
  private final double[] freeX;
  private final double[] freeY;
  private final double[] freeVx;
  private final double[] freeVy;

  private final long seed;
  private final WorldView view = new View();
  private final List<SimEvent> happened = new ArrayList<>();
  private boolean busy;
  private long tick;

  /**
   * Creates the world at tick 0. The level must already have passed {@link LevelRules}.
   *
   * @param level the level
   * @param tuningSet the tuning values
   * @param players the number of player slots
   * @param seed the seed of everything random in the match
   */
  public World(LevelDef level, TuningSet tuningSet, int players, long seed) {
    this.level = level;
    this.seed = seed;
    this.tuning = new Tuning(tuningSet);
    this.bodies = new Bodies(level.bodies());
    this.walls = new Walls(level.walls(), level.width(), level.height());
    this.mover = new Mover(walls, bodies, tuning);
    this.ships = players;
    shipX = new double[players];
    shipY = new double[players];
    shipVx = new double[players];
    shipVy = new double[players];
    shipHeading = new double[players];
    shipTurnRate = new double[players];
    shipThrust = new double[players];
    shipLandedOn = new int[players];
    shipRestX = new double[players];
    shipRestY = new double[players];
    shipCrushed = new boolean[players];
    passInside = new boolean[players][level.bodies().size()];
    passEntrySpeed = new double[players][level.bodies().size()];
    passSwept = new double[players][level.bodies().size()];
    passAngle = new double[players][level.bodies().size()];
    passSpoiled = new boolean[players][level.bodies().size()];
    for (int i = 0; i < players; i++) {
      shipLandedOn[i] = NOT_LANDED;
      SpawnDef spawn = level.spawns().get(i);
      shipX[i] = spawn.x();
      shipY[i] = spawn.y();
      shipHeading[i] = StrictMath.toRadians(spawn.headingDegrees());
    }
    List<FreeBodyDef> free = level.freeBodies();
    freeDefs = new FreeBodyDef[SimConstants.MAX_FREE_BODIES];
    freeX = new double[freeDefs.length];
    freeY = new double[freeDefs.length];
    freeVx = new double[freeDefs.length];
    freeVy = new double[freeDefs.length];
    freeCrushed = new boolean[freeDefs.length];
    for (FreeBodyDef def : free) {
      add(def);
    }
    bodies.update(0);
  }

  @Override
  public void step(TickInput input, EventSink out) {
    if (input.tick() != tick) {
      throw new IllegalArgumentException(
          "input is for tick " + input.tick() + " but the world is at tick " + tick);
    }
    if (input.players().size() != ships) {
      throw new IllegalArgumentException(
          "expected input for " + ships + " player slots, got " + input.players().size());
    }
    if (busy) {
      throw new IllegalStateException(
          "step was called while a step was in progress or its events were being delivered");
    }
    // Everything is checked before anything is changed: a refused step leaves the world as it was.
    int spawns = 0;
    for (Command command : input.commands()) {
      String problem = problem(command, spawns);
      if (!problem.isEmpty()) {
        throw new IllegalArgumentException(problem);
      }
      spawns += command instanceof Command.SpawnFreeBody ? 1 : 0;
    }
    busy = true;
    try {
      advance(input);
      // The step is complete before anyone is told what happened in it (FX_R18.19).
      for (SimEvent event : happened) {
        out.accept(event);
      }
    } finally {
      happened.clear();
      busy = false;
    }
  }

  private void advance(TickInput input) {
    final long now = tick;
    for (Command command : input.commands()) {
      switch (command) {
        case Command.SetTuning set -> tuning.set(set.name(), set.value());
        case Command.SpawnFreeBody spawn -> {
          spawned++;
          add(
              new FreeBodyDef(
                  "nr-" + spawned,
                  spawn.x(),
                  spawn.y(),
                  spawn.velocityX(),
                  spawn.velocityY(),
                  spawn.radius(),
                  spawn.mass()));
        }
        case Command.Explode blast -> explode(blast, now);
      }
    }
    for (int i = 0; i < ships; i++) {
      final int slot = i;
      steer(i, input.players().get(i));
      if (shipLandedOn[i] != NOT_LANDED) {
        if (shipThrust[i] > 0) {
          // The engine lets go of the surface; the ship leaves with the surface's own velocity.
          shipLandedOn[i] = NOT_LANDED;
        } else if (landingPlaceIsTaken(i)) {
          // A wall or another body has reached the place where the ship sits. It lets go and is
          // moved like anything else in this step, so that it is pushed aside or crushed and not
          // passed through.
          rideVelocity(i);
          shipLandedOn[i] = NOT_LANDED;
        } else {
          rideAlong(i);
          followPassages(i, now, shipLandedOn[i]);
          continue;
        }
      }
      bodies.gravityAt(shipX[i], shipY[i], gravity);
      double gx = gravity[0] * tuning.gravityShipFactor;
      double gy = gravity[1] * tuning.gravityShipFactor;
      double thrust = shipThrust[i] * tuning.shipThrustAccel;
      double tx = StrictMath.cos(shipHeading[i]) * thrust;
      double ty = StrictMath.sin(shipHeading[i]) * thrust;
      // Velocity first, then position with the new velocity (FX_R04.02). Thrust and gravity are
      // added to the velocity; nothing ever overwrites it (FX_R02.02).
      mover.vx = shipVx[i] + gx * DT;
      mover.vy = shipVy[i] + gy * DT;
      mover.x = shipX[i];
      mover.y = shipY[i];
      addThrustUpToTheSoftCap(tx * DT, ty * DT);
      fallBackTowardTheSoftCap();
      capSpeed();
      double ax = gx + tx;
      double ay = gy + ty;
      mover.move(
          tuning.shipRadius,
          StrictMath.sqrt(ax * ax + ay * ay) * DT,
          (body, index, x, y, speed) ->
              happened.add(collided(now, SimEvent.Mover.SHIP, slot, body, index, x, y, speed)));
      shipX[i] = mover.x;
      shipY[i] = mover.y;
      shipVx[i] = mover.vx;
      shipVy[i] = mover.vy;
      landIfTouchingDownSoftly(i, now);
      if (mover.crushedBy != Mover.NONE && !shipCrushed[i]) {
        happened.add(
            new SimEvent.Crushed(now, SimEvent.Mover.SHIP, i, bodies.defs[mover.crushedBy].id()));
      }
      shipCrushed[i] = mover.crushedBy != Mover.NONE;
      followPassages(i, now, mover.touchedBody);
    }
    for (int i = 0; i < freeCount; i++) {
      final int index = i;
      bodies.gravityAt(freeX[i], freeY[i], gravity);
      double ax = gravity[0] * tuning.gravityFreeBodyFactor;
      double ay = gravity[1] * tuning.gravityFreeBodyFactor;
      mover.vx = freeVx[i] + ax * DT;
      mover.vy = freeVy[i] + ay * DT;
      mover.x = freeX[i];
      mover.y = freeY[i];
      fallBackTowardTheSoftCap();
      capSpeed();
      mover.move(
          freeDefs[i].radius(),
          StrictMath.sqrt(ax * ax + ay * ay) * DT,
          (body, surface, x, y, speed) ->
              happened.add(
                  collided(now, SimEvent.Mover.FREE_BODY, index, body, surface, x, y, speed)));
      freeX[i] = mover.x;
      freeY[i] = mover.y;
      freeVx[i] = mover.vx;
      freeVy[i] = mover.vy;
      if (mover.crushedBy != Mover.NONE && !freeCrushed[i]) {
        happened.add(
            new SimEvent.Crushed(
                now, SimEvent.Mover.FREE_BODY, i, bodies.defs[mover.crushedBy].id()));
      }
      freeCrushed[i] = mover.crushedBy != Mover.NONE;
    }
    tick++;
    bodies.update(tick);
  }

  private void add(FreeBodyDef def) {
    freeDefs[freeCount] = def;
    freeX[freeCount] = def.x();
    freeY[freeCount] = def.y();
    freeVx[freeCount] = def.velocityX();
    freeVy[freeCount] = def.velocityY();
    freeCrushed[freeCount] = false;
    freeCount++;
  }

  /** Says why a loose object cannot be put at a point, or an empty text when it can. */
  private String placementProblem(double x, double y, double radius) {
    if (freeCount >= SimConstants.MAX_FREE_BODIES) {
      return "the world already holds " + freeCount + " loose objects";
    }
    if (!Double.isFinite(x) || !Double.isFinite(y) || !(radius > 0)) {
      return "a loose object needs a place and a radius greater than zero";
    }
    if (x < 0 || y < 0 || x > level.width() || y > level.height()) {
      return "outside the playing field";
    }
    if (walls.contains(x, y) || walls.distanceToNearestEdge(x, y) < radius) {
      return "in or touching a wall";
    }
    for (int b = 0; b < bodies.count; b++) {
      double dx = bodies.x[b] - x;
      double dy = bodies.y[b] - y;
      double reach = bodies.defs[b].radius() + radius;
      if (dx * dx + dy * dy < reach * reach) {
        return "inside the body '" + bodies.defs[b].id() + "'";
      }
    }
    return "";
  }

  /** Says what is wrong with a command, or an empty text when it can be carried out. */
  private String problem(Command command, int spawnsBefore) {
    return switch (command) {
      case Command.SetTuning set -> {
        String problem = Tuning.problem(set.name(), set.value());
        yield problem == null ? "" : problem;
      }
      case Command.SpawnFreeBody spawn -> spawnProblem(spawn, spawnsBefore);
      case Command.Explode blast -> {
        boolean sound =
            Double.isFinite(blast.x())
                && Double.isFinite(blast.y())
                && Double.isFinite(blast.push())
                && blast.push() >= 0
                && Double.isFinite(blast.radius())
                && blast.radius() > 0;
        yield sound ? "" : "an explosion needs a place, a push that is not negative and a reach";
      }
    };
  }

  private String spawnProblem(Command.SpawnFreeBody spawn, int spawnsBefore) {
    if (freeCount + spawnsBefore >= SimConstants.MAX_FREE_BODIES) {
      return "the world already holds " + SimConstants.MAX_FREE_BODIES + " loose objects";
    }
    if (!Double.isFinite(spawn.velocityX())
        || !Double.isFinite(spawn.velocityY())
        || !(spawn.mass() > 0)
        || !Double.isFinite(spawn.mass())) {
      return "a loose object needs a finite velocity and a mass greater than zero";
    }
    String place = placementProblem(spawn.x(), spawn.y(), spawn.radius());
    return place.isEmpty() ? "" : "cannot put an object there: " + place;
  }

  /** Pushes every ship and loose object within reach straight away from the centre. */
  private void explode(Command.Explode blast, long now) {
    for (int i = 0; i < ships; i++) {
      double dx = shipX[i] - blast.x();
      double dy = shipY[i] - blast.y();
      double distance = StrictMath.sqrt(dx * dx + dy * dy);
      if (distance < blast.radius() && distance > 0) {
        double push = blast.push() * (1 - distance / blast.radius());
        // A landed ship is blown off what it sat on, keeping that surface's velocity.
        shipLandedOn[i] = NOT_LANDED;
        shipVx[i] += dx / distance * push;
        shipVy[i] += dy / distance * push;
      }
    }
    for (int i = 0; i < freeCount; i++) {
      double dx = freeX[i] - blast.x();
      double dy = freeY[i] - blast.y();
      double distance = StrictMath.sqrt(dx * dx + dy * dy);
      if (distance < blast.radius() && distance > 0) {
        double push = blast.push() * (1 - distance / blast.radius());
        freeVx[i] += dx / distance * push;
        freeVy[i] += dy / distance * push;
      }
    }
    happened.add(new SimEvent.Exploded(now, blast.x(), blast.y(), blast.radius(), blast.push()));
  }

  /** The near zone of a body reaches two surface radii out from its surface (FX_R04.14). */
  private static final double NEAR_ZONE_RADII = 3.0;

  /**
   * Follows a ship's passages past the bodies that give a slingshot bonus, and gives the bonus when
   * the ship leaves a body's near zone: a share of its speed, in its direction of travel, in
   * proportion to how far around the body it went, at most half way. Once per passage; only for a
   * ship that came in at half the body's escape speed or more, and that did not touch the body.
   *
   * @param touched the index of a body the ship touched or sits on in this step, or a negative
   *     number
   */
  private void followPassages(int i, long now, int touched) {
    for (int b = 0; b < bodies.count; b++) {
      double bonus = bodies.defs[b].slingBonus();
      if (bonus <= 0) {
        continue;
      }
      double dx = shipX[i] - bodies.nextX[b];
      double dy = shipY[i] - bodies.nextY[b];
      boolean inside =
          dx * dx + dy * dy
              < NEAR_ZONE_RADII
                  * NEAR_ZONE_RADII
                  * bodies.defs[b].radius()
                  * bodies.defs[b].radius();
      double angle = StrictMath.atan2(dy, dx);
      if (inside && !passInside[i][b]) {
        double rvx = shipVx[i] - bodies.vx[b];
        double rvy = shipVy[i] - bodies.vy[b];
        passEntrySpeed[i][b] = StrictMath.sqrt(rvx * rvx + rvy * rvy);
        passSwept[i][b] = 0;
        passSpoiled[i][b] = false;
      } else if (inside) {
        passSwept[i][b] += StrictMath.IEEEremainder(angle - passAngle[i][b], 2.0 * StrictMath.PI);
      } else if (passInside[i][b]) {
        boolean fastEnough = passEntrySpeed[i][b] >= bodies.escapeSpeedFromSurface(b) / 2;
        double swept = StrictMath.min(StrictMath.abs(passSwept[i][b]), StrictMath.PI);
        double speed = StrictMath.sqrt(shipVx[i] * shipVx[i] + shipVy[i] * shipVy[i]);
        if (fastEnough && !passSpoiled[i][b] && swept > 0 && speed > 0) {
          double gain = bonus * speed * swept / StrictMath.PI;
          shipVx[i] += shipVx[i] / speed * gain;
          shipVy[i] += shipVy[i] / speed * gain;
          happened.add(
              new SimEvent.SlingBonus(
                  now, i, bodies.defs[b].id(), gain, StrictMath.toDegrees(swept)));
        }
      }
      if (inside && touched == b) {
        passSpoiled[i][b] = true;
      }
      passInside[i][b] = inside;
      passAngle[i][b] = angle;
    }
  }

  /** Gives a landed ship the velocity of what it sits on. */
  private void rideVelocity(int i) {
    int on = shipLandedOn[i];
    shipVx[i] = on == ON_WALL ? 0 : bodies.vx[on];
    shipVy[i] = on == ON_WALL ? 0 : bodies.vy[on];
  }

  /**
   * Tells whether the place a landed ship will be carried to in this step is inside a wall or
   * another body than the one it sits on.
   */
  private boolean landingPlaceIsTaken(int i) {
    int on = shipLandedOn[i];
    double x = on == ON_WALL ? shipRestX[i] : bodies.nextX[on] + shipRestX[i];
    double y = on == ON_WALL ? shipRestY[i] : bodies.nextY[on] + shipRestY[i];
    return placeIsTaken(on, x, y);
  }

  /**
   * Tells whether a ship sitting on {@code on} at the given place, at the next tick, would overlap
   * a wall or a body other than the one it sits on.
   */
  private boolean placeIsTaken(int on, double x, double y) {
    double radius = tuning.shipRadius;
    for (int b = 0; b < bodies.count; b++) {
      if (b == on) {
        continue;
      }
      double dx = x - bodies.nextX[b];
      double dy = y - bodies.nextY[b];
      double reach = bodies.defs[b].radius() + radius;
      if (dx * dx + dy * dy < reach * reach) {
        return true;
      }
    }
    // A ship on a wall touches that wall; only a ship riding on a body can be carried into one.
    return on != ON_WALL
        && (walls.contains(x, y) || walls.distanceToNearestEdge(x, y) < radius - 1e-9);
  }

  /** A landed ship sits where it landed and has the velocity of what it sits on (FX_R04.27). */
  private void rideAlong(int i) {
    int on = shipLandedOn[i];
    if (on == ON_WALL) {
      shipX[i] = shipRestX[i];
      shipY[i] = shipRestY[i];
      shipVx[i] = 0;
      shipVy[i] = 0;
    } else {
      shipX[i] = bodies.nextX[on] + shipRestX[i];
      shipY[i] = bodies.nextY[on] + shipRestY[i];
      shipVx[i] = bodies.vx[on];
      shipVy[i] = bodies.vy[on];
    }
  }

  /**
   * Lands the ship if, in the step just moved, it met a surface slowly enough, was not sliding
   * along it faster than the limit, stood upright enough on it and did not use its engine
   * (FX_R02.11). The speed and the tilt are measured against the surface: its own velocity and its
   * normal where the ship touched (FX_R04.26).
   */
  private void landIfTouchingDownSoftly(int i, long now) {
    boolean touched = mover.touchedWall || mover.touchedBody != Mover.NONE;
    if (!touched
        || shipThrust[i] > 0
        || mover.touchSpeed > tuning.landingSpeed
        || mover.touchSlide > tuning.landingSlide) {
      // Too hard, or sliding along the surface too fast: friction has to slow it down first.
      return;
    }
    double upright =
        StrictMath.cos(shipHeading[i]) * mover.touchNormalX
            + StrictMath.sin(shipHeading[i]) * mover.touchNormalY;
    if (upright < StrictMath.cos(tuning.landingTilt)) {
      return;
    }
    // Where the ship would sit: on a wall where it touched it, on a body at the surface along the
    // contact normal. If that place is already taken by a wall or another body, the ship is caught
    // between them and does not land; it stays a moving object that is pushed aside (FX_R04.28).
    int on = mover.touchedWall ? ON_WALL : mover.touchedBody;
    double reach = on == ON_WALL ? 0 : bodies.defs[on].radius() + tuning.shipRadius;
    double restX = on == ON_WALL ? mover.touchX : mover.touchNormalX * reach;
    double restY = on == ON_WALL ? mover.touchY : mover.touchNormalY * reach;
    double placeX = on == ON_WALL ? restX : bodies.nextX[on] + restX;
    double placeY = on == ON_WALL ? restY : bodies.nextY[on] + restY;
    if (placeIsTaken(on, placeX, placeY)) {
      return;
    }
    if (mover.touchedWall) {
      shipLandedOn[i] = ON_WALL;
      shipRestX[i] = mover.touchX;
      shipRestY[i] = mover.touchY;
      happened.add(
          new SimEvent.Landed(
              now,
              i,
              SimEvent.Surface.WALL,
              level.walls().get(mover.touchedWallIndex).id(),
              mover.touchSpeed));
    } else {
      shipLandedOn[i] = on;
      shipRestX[i] = restX;
      shipRestY[i] = restY;
      happened.add(
          new SimEvent.Landed(
              now, i, SimEvent.Surface.BODY, bodies.defs[on].id(), mover.touchSpeed));
    }
    rideAlong(i);
  }

  /**
   * Adds the engine's push for this step, but lets it raise the speed no higher than the soft cap
   * plus the escape speed where the ship is (FX_R04.15). Above that the engine can still turn the
   * velocity; only gravity can make the ship faster.
   */
  private void addThrustUpToTheSoftCap(double pushX, double pushY) {
    if (pushX == 0 && pushY == 0) {
      return;
    }
    double before = StrictMath.sqrt(mover.vx * mover.vx + mover.vy * mover.vy);
    double vx = mover.vx + pushX;
    double vy = mover.vy + pushY;
    double after = StrictMath.sqrt(vx * vx + vy * vy);
    double limit = tuning.softSpeedCap + bodies.escapeSpeedAt(mover.x, mover.y);
    double allowed = StrictMath.max(before, limit);
    if (after > allowed) {
      vx *= allowed / after;
      vy *= allowed / after;
    }
    mover.vx = vx;
    mover.vy = vy;
  }

  /**
   * In open space, where no body pulls, speed above the soft cap falls back toward it with the time
   * constant of the tuning values. Inside a body's range nothing is taken, so a passage is never
   * braked (FX_R04.15).
   */
  private void fallBackTowardTheSoftCap() {
    double speed = StrictMath.sqrt(mover.vx * mover.vx + mover.vy * mover.vy);
    if (speed <= tuning.softSpeedCap || bodies.inAnyRange(mover.x, mover.y)) {
      return;
    }
    double keep = tuning.softCapSeconds > 0 ? StrictMath.exp(-DT / tuning.softCapSeconds) : 0;
    double eased = tuning.softSpeedCap + (speed - tuning.softSpeedCap) * keep;
    mover.vx *= eased / speed;
    mover.vy *= eased / speed;
  }

  /** Turns the ship: the turn rate ramps quickly to its maximum and stops quickly (FX_R02.01). */
  private void steer(int i, PlayerInput input) {
    double target;
    double seconds;
    if (input.hasAim()) {
      // "Point there": turn the short way, as fast as allowed, but never faster than the ship
      // can brake before it reaches the aim, so that it settles without swinging past.
      double difference =
          StrictMath.IEEEremainder(input.aimAngle() - shipHeading[i], 2.0 * StrictMath.PI);
      double distance = StrictMath.abs(difference);
      double braking =
          tuning.shipTurnRamp > 0 ? tuning.shipTurnRate / tuning.shipTurnRamp : Double.MAX_VALUE;
      double wanted =
          StrictMath.min(
              tuning.shipTurnRate,
              StrictMath.min(StrictMath.sqrt(2.0 * braking * distance) * 0.9, distance / DT));
      target = StrictMath.signum(difference) * wanted;
      seconds = tuning.shipTurnRamp;
    } else {
      // A positive command turns right, which is clockwise: a decreasing angle.
      target = -input.turn() * tuning.shipTurnRate;
      seconds = input.turn() != 0 ? tuning.shipTurnRamp : tuning.shipTurnStop;
    }
    double maxChange = seconds > 0 ? tuning.shipTurnRate / seconds * DT : Double.MAX_VALUE;
    double change = target - shipTurnRate[i];
    shipTurnRate[i] += StrictMath.max(-maxChange, StrictMath.min(maxChange, change));
    shipHeading[i] =
        StrictMath.IEEEremainder(shipHeading[i] + shipTurnRate[i] * DT, 2.0 * StrictMath.PI);
    shipThrust[i] = input.thrust();
  }

  private void capSpeed() {
    double speed = StrictMath.sqrt(mover.vx * mover.vx + mover.vy * mover.vy);
    if (speed > tuning.hardSpeedCap) {
      mover.vx *= tuning.hardSpeedCap / speed;
      mover.vy *= tuning.hardSpeedCap / speed;
    }
  }

  private SimEvent collided(
      long at,
      SimEvent.Mover moverKind,
      int moverIndex,
      boolean body,
      int surfaceIndex,
      double x,
      double y,
      double speed) {
    return new SimEvent.Collided(
        at,
        moverKind,
        moverIndex,
        body ? SimEvent.Surface.BODY : SimEvent.Surface.WALL,
        body ? bodies.defs[surfaceIndex].id() : level.walls().get(surfaceIndex).id(),
        x,
        y,
        speed);
  }

  @Override
  public WorldView view() {
    return view;
  }

  @Override
  public long tick() {
    return tick;
  }

  @Override
  public long stateHash() {
    long hash = 0xcbf29ce484222325L;
    hash = mix(hash, tick);
    hash = mix(hash, seed);
    // The tuning values decide what happens next, so they are part of the state.
    for (String name : Tuning.NAMES) {
      hash = mix(hash, Double.doubleToLongBits(tuning.get(name)));
    }
    for (int i = 0; i < ships; i++) {
      hash = mix(hash, Double.doubleToLongBits(shipX[i]));
      hash = mix(hash, Double.doubleToLongBits(shipY[i]));
      hash = mix(hash, Double.doubleToLongBits(shipVx[i]));
      hash = mix(hash, Double.doubleToLongBits(shipVy[i]));
      hash = mix(hash, Double.doubleToLongBits(shipHeading[i]));
      hash = mix(hash, Double.doubleToLongBits(shipTurnRate[i]));
      hash = mix(hash, shipLandedOn[i]);
      hash = mix(hash, Double.doubleToLongBits(shipRestX[i]));
      hash = mix(hash, Double.doubleToLongBits(shipRestY[i]));
      hash = mix(hash, shipCrushed[i] ? 1 : 0);
      for (int b = 0; b < bodies.count; b++) {
        hash = mix(hash, passInside[i][b] ? 1 : 0);
        hash = mix(hash, passSpoiled[i][b] ? 1 : 0);
        hash = mix(hash, Double.doubleToLongBits(passEntrySpeed[i][b]));
        hash = mix(hash, Double.doubleToLongBits(passSwept[i][b]));
        hash = mix(hash, Double.doubleToLongBits(passAngle[i][b]));
      }
    }
    hash = mix(hash, freeCount);
    hash = mix(hash, spawned);
    for (int i = 0; i < freeCount; i++) {
      hash = mix(hash, freeCrushed[i] ? 1 : 0);
      hash = mix(hash, Double.doubleToLongBits(freeDefs[i].radius()));
      hash = mix(hash, Double.doubleToLongBits(freeDefs[i].mass()));
      hash = mix(hash, Double.doubleToLongBits(freeX[i]));
      hash = mix(hash, Double.doubleToLongBits(freeY[i]));
      hash = mix(hash, Double.doubleToLongBits(freeVx[i]));
      hash = mix(hash, Double.doubleToLongBits(freeVy[i]));
    }
    return hash;
  }

  private static long mix(long hash, long value) {
    long h = hash;
    for (int shift = 0; shift < 64; shift += 8) {
      h ^= (value >>> shift) & 0xFF;
      h *= 0x100000001b3L;
    }
    return h;
  }

  private double width() {
    return level.width();
  }

  private double height() {
    return level.height();
  }

  private int shipCount() {
    return ships;
  }

  private ShipState ship(int slot) {
    return new ShipState(
        shipX[slot],
        shipY[slot],
        shipVx[slot],
        shipVy[slot],
        shipHeading[slot],
        shipTurnRate[slot],
        shipThrust[slot],
        tuning.shipRadius,
        shipLandedOn[slot] != NOT_LANDED);
  }

  private int bodyCount() {
    return bodies.count;
  }

  private BodyState body(int index) {
    BodyDef def = bodies.defs[index];
    return new BodyState(
        def.id(),
        bodies.x[index],
        bodies.y[index],
        bodies.vx[index],
        bodies.vy[index],
        def.radius(),
        def.surfaceGravity(),
        def.range());
  }

  private int freeBodyCount() {
    return freeCount;
  }

  private FreeBodyState freeBody(int index) {
    FreeBodyDef def = freeDefs[index];
    return new FreeBodyState(
        def.id(),
        freeX[index],
        freeY[index],
        freeVx[index],
        freeVy[index],
        def.radius(),
        def.mass());
  }

  private List<WallDef> walls() {
    return level.walls();
  }

  private double pullFrom(int body, double x, double y) {
    double dx = bodies.x[body] - x;
    double dy = bodies.y[body] - y;
    return Bodies.pull(bodies.defs[body], StrictMath.sqrt(dx * dx + dy * dy));
  }

  private double escapeSpeedAt(double x, double y) {
    return bodies.escapeSpeedAt(x, y);
  }

  private PredictedPath predictPath(
      double x, double y, double velocityX, double velocityY, double seconds, int points) {
    if (points < 1 || !(seconds > 0)) {
      throw new IllegalArgumentException("a path needs at least one point and some time");
    }
    int steps = (int) StrictMath.ceil(seconds / DT);
    int every = StrictMath.max(1, steps / points);
    List<Vec2> path = new ArrayList<>();
    double px = x;
    double py = y;
    double vx = velocityX;
    double vy = velocityY;
    String endsOn = "";
    for (int step = 1; step <= steps && endsOn.isEmpty(); step++) {
      long at = tick + step - 1;
      double ax = 0;
      double ay = 0;
      boolean inRange = false;
      for (int b = 0; b < bodies.count; b++) {
        double dx = bodies.positionX(b, at) - px;
        double dy = bodies.positionY(b, at) - py;
        double distance = StrictMath.sqrt(dx * dx + dy * dy);
        double pull = Bodies.pull(bodies.defs[b], distance);
        if (pull > 0 && distance > 0) {
          ax += dx / distance * pull;
          ay += dy / distance * pull;
        }
        inRange |= distance < bodies.defs[b].range();
      }
      vx += ax * tuning.gravityShipFactor * DT;
      vy += ay * tuning.gravityShipFactor * DT;
      double speed = StrictMath.sqrt(vx * vx + vy * vy);
      if (!inRange && speed > tuning.softSpeedCap && tuning.softCapSeconds > 0) {
        double eased =
            tuning.softSpeedCap
                + (speed - tuning.softSpeedCap) * StrictMath.exp(-DT / tuning.softCapSeconds);
        vx *= eased / speed;
        vy *= eased / speed;
        speed = eased;
      }
      if (speed > tuning.hardSpeedCap) {
        vx *= tuning.hardSpeedCap / speed;
        vy *= tuning.hardSpeedCap / speed;
      }
      px += vx * DT;
      py += vy * DT;
      for (int b = 0; b < bodies.count; b++) {
        double dx = bodies.positionX(b, at + 1) - px;
        double dy = bodies.positionY(b, at + 1) - py;
        double reach = bodies.defs[b].radius() + tuning.shipRadius;
        if (dx * dx + dy * dy < reach * reach) {
          endsOn = bodies.defs[b].id();
        }
      }
      if (step % every == 0 || !endsOn.isEmpty()) {
        path.add(new Vec2(px, py));
      }
    }
    return new PredictedPath(path, every * DT, endsOn);
  }

  private Vec2 gravityAt(double x, double y) {
    double[] pull = new double[2];
    bodies.gravityAt(x, y, pull);
    return new Vec2(pull[0], pull[1]);
  }

  /** The read-only view. A separate object, so that it cannot be turned back into the world. */
  private final class View implements WorldView {

    @Override
    public long tick() {
      return tick;
    }

    @Override
    public double width() {
      return World.this.width();
    }

    @Override
    public double height() {
      return World.this.height();
    }

    @Override
    public int shipCount() {
      return World.this.shipCount();
    }

    @Override
    public ShipState ship(int slot) {
      return World.this.ship(slot);
    }

    @Override
    public int bodyCount() {
      return World.this.bodyCount();
    }

    @Override
    public BodyState body(int index) {
      return World.this.body(index);
    }

    @Override
    public int freeBodyCount() {
      return World.this.freeBodyCount();
    }

    @Override
    public FreeBodyState freeBody(int index) {
      return World.this.freeBody(index);
    }

    @Override
    public List<WallDef> walls() {
      return World.this.walls();
    }

    @Override
    public Vec2 gravityAt(double x, double y) {
      return World.this.gravityAt(x, y);
    }

    @Override
    public String placementProblem(double x, double y, double radius) {
      return World.this.placementProblem(x, y, radius);
    }

    @Override
    public double pullFrom(int body, double x, double y) {
      return World.this.pullFrom(body, x, y);
    }

    @Override
    public double escapeSpeedAt(double x, double y) {
      return World.this.escapeSpeedAt(x, y);
    }

    @Override
    public PredictedPath predictPath(
        double x, double y, double velocityX, double velocityY, double seconds, int points) {
      return World.this.predictPath(x, y, velocityX, velocityY, seconds, points);
    }
  }
}
