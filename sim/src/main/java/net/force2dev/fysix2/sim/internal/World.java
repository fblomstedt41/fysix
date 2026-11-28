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
    for (int i = 0; i < players; i++) {
      SpawnDef spawn = level.spawns().get(i);
      shipX[i] = spawn.x();
      shipY[i] = spawn.y();
      shipHeading[i] = StrictMath.toRadians(spawn.headingDegrees());
    }
    List<FreeBodyDef> free = level.freeBodies();
    freeDefs = free.toArray(new FreeBodyDef[0]);
    freeX = new double[freeDefs.length];
    freeY = new double[freeDefs.length];
    freeVx = new double[freeDefs.length];
    freeVy = new double[freeDefs.length];
    for (int i = 0; i < freeDefs.length; i++) {
      freeX[i] = freeDefs[i].x();
      freeY[i] = freeDefs[i].y();
      freeVx[i] = freeDefs[i].velocityX();
      freeVy[i] = freeDefs[i].velocityY();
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
    for (Command command : input.commands()) {
      switch (command) {
        case Command.SetTuning set -> {
          String problem = Tuning.problem(set.name(), set.value());
          if (problem != null) {
            throw new IllegalArgumentException(problem);
          }
        }
      }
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
    for (Command command : input.commands()) {
      switch (command) {
        case Command.SetTuning set -> tuning.set(set.name(), set.value());
      }
    }
    final long now = tick;
    for (int i = 0; i < ships; i++) {
      final int slot = i;
      steer(i, input.players().get(i));
      bodies.gravityAt(shipX[i], shipY[i], gravity);
      double thrust = shipThrust[i] * tuning.shipThrustAccel;
      double ax = StrictMath.cos(shipHeading[i]) * thrust + gravity[0] * tuning.gravityShipFactor;
      double ay = StrictMath.sin(shipHeading[i]) * thrust + gravity[1] * tuning.gravityShipFactor;
      // Velocity first, then position with the new velocity (FX_R04.02). Thrust and gravity are
      // added to the velocity; nothing ever overwrites it (FX_R02.02).
      mover.vx = shipVx[i] + ax * DT;
      mover.vy = shipVy[i] + ay * DT;
      mover.x = shipX[i];
      mover.y = shipY[i];
      capSpeed();
      mover.move(
          tuning.shipRadius,
          StrictMath.sqrt(ax * ax + ay * ay) * DT,
          (body, index, x, y, speed) ->
              happened.add(collided(now, SimEvent.Mover.SHIP, slot, body, index, x, y, speed)));
      shipX[i] = mover.x;
      shipY[i] = mover.y;
      shipVx[i] = mover.vx;
      shipVy[i] = mover.vy;
    }
    for (int i = 0; i < freeDefs.length; i++) {
      final int index = i;
      bodies.gravityAt(freeX[i], freeY[i], gravity);
      double ax = gravity[0] * tuning.gravityFreeBodyFactor;
      double ay = gravity[1] * tuning.gravityFreeBodyFactor;
      mover.vx = freeVx[i] + ax * DT;
      mover.vy = freeVy[i] + ay * DT;
      mover.x = freeX[i];
      mover.y = freeY[i];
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
    }
    tick++;
    bodies.update(tick);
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
    }
    for (int i = 0; i < freeDefs.length; i++) {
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
        tuning.shipRadius);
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
    return freeDefs.length;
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
  }
}
