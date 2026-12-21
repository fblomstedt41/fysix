package net.force2dev.fysix2.sim;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.BallDef;
import net.force2dev.fysix2.format.api.BaseDef;
import net.force2dev.fysix2.format.api.BeamDef;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.format.api.ContainerDef;
import net.force2dev.fysix2.format.api.CrystalDef;
import net.force2dev.fysix2.format.api.DoorDef;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.FlagDef;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.GravityPointDef;
import net.force2dev.fysix2.format.api.HoldZoneDef;
import net.force2dev.fysix2.format.api.HomingDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MineDef;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.PathDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.SpreadDef;
import net.force2dev.fysix2.format.api.StarDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.TurretDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.WaveDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.format.api.WormholeDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.EventSink;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.TickInput;

/** Builds small levels and drives simulations in tests. */
public final class TestWorlds {

  private TestWorlds() {}

  /** The start values of chapter 21, as far as the simulation uses them. */
  public static TuningSet tuning() {
    Map<String, Double> values = new LinkedHashMap<>();
    values.put("ship.radius", 6.0);
    values.put("ship.thrustAccel", 200.0);
    values.put("ship.turnRate", 300.0);
    values.put("ship.turnRamp", 0.1);
    values.put("ship.turnStop", 0.05);
    values.put("gravity.shipFactor", 1.0);
    values.put("gravity.freeBodyFactor", 1.0);
    values.put("wall.restitution", 0.5);
    values.put("wall.friction", 0.1);
    values.put("body.restitution", 0.3);
    values.put("body.friction", 0.2);
    values.put("speed.hardCap", 1500.0);
    values.put("speed.softCap", 450.0);
    values.put("speed.softCapTime", 3.0);
    values.put("landing.maxSpeed", 60.0);
    values.put("landing.maxTilt", 20.0);
    values.put("landing.maxSlide", 20.0);
    values.put("weapon.selfHitDelay", 0.5);
    // The shipped threshold is 60 since release 1.0, where landing and wall damage meet
    // (FX_R02.11). The test world keeps the old 80 on purpose: the pinned sums of
    // DeterminismTest and CrewedMotherShipTest and the numbers of DamageTest and CargoTest were
    // made with it, and five tests would change meaning. The meeting point is tested with the
    // shipped values (LandingTest) and in the lab's scene krafter-w4.
    values.put("damage.wallThreshold", 80.0);
    values.put("damage.wallFactor", 0.5);
    values.put("damage.shipThreshold", 20.0);
    values.put("damage.shipFactor", 0.3);
    values.put("ship.restitution", 0.5);
    values.put("respawn.delay", 2.0);
    values.put("respawn.invulnerable", 2.0);
    values.put("afterburner.factor", 2.0);
    values.put("afterburner.time", 0.5);
    values.put("afterburner.fuelRate", 20.0);
    values.put("fuel.engineRate", 1.0);
    values.put("fuel.scarceShare", 0.3);
    values.put("edge.softPush", 2.0);
    values.put("pad.fuelRate", 25.0);
    values.put("pad.repairRate", 20.0);
    values.put("race.respawnPenalty", 5.0);
    values.put("race.lostTime", 12.0);
    values.put("wave.frontSpeed", 800.0);
    values.put("wave.frontWidth", 60.0);
    values.put("wave.smallRadius", 300.0);
    values.put("wave.mediumRadius", 1000.0);
    values.put("wave.largeRadius", 4000.0);
    values.put("wave.smallImpulse", 600.0);
    values.put("wave.mediumImpulse", 2000.0);
    values.put("wave.largeImpulse", 8000.0);
    values.put("wave.damageReach", 0.25);
    values.put("wave.damagePerImpulse", 0.02);
    values.put("wave.mediumMass", 50.0);
    values.put("wave.largeMass", 500.0);
    values.put("shrapnel.perMass", 1.0);
    values.put("wave.leastMass", 50.0);
    values.put("jet.range", 60.0);
    values.put("jet.halfAngle", 15.0);
    values.put("jet.referenceForce", 2200.0);
    values.put("mine.radius", 5.0);
    values.put("mine.mass", 2.0);
    values.put("mine.hull", 1.0);
    values.put("explosive.reachPerImpulse", 0.5);
    values.put("explosive.waveTrigger", 300.0);
    values.put("turret.radius", 8.0);
    values.put("turret.mass", 20.0);
    values.put("turret.aimTolerance", 2.0);
    values.put("pickup.radius", 10.0);
    values.put("pickup.changeTime", 10.0);
    values.put("tether.length", 80.0);
    values.put("tether.stiffness", 800.0);
    values.put("tether.damping", 0.3);
    values.put("tether.breakForce", 8000.0);
    values.put("cargo.hull", 100.0);
    values.put("feat.nearPass", 0.25);
    values.put("feat.curveDegrees", 30.0);
    values.put("jump.distance", 120.0);
    values.put("jump.charge", 6.0);
    values.put("shieldPulse.impulsePerShield", 15.0);
    values.put("shieldPulse.reach", 160.0);
    values.put("shieldPulse.damagePerImpulse", 0.012);
    values.put("mode.reach", 4.0);
    values.put("collect.carry", 3.0);
    values.put("mode.dryTime", 10.0);
    values.put("wave.shadowShare", 0.4);
    values.put("spin.inertia", 0.5);
    values.put("object.friction", 0.2);
    values.put("wave.shadowGrace", 1.0);
    values.put("spin.most", 25.0);
    return new TuningSet(1, values);
  }

  /** A level under construction. */
  public static final class Builder {
    private final double width;
    private final double height;
    private final List<WallDef> walls = new ArrayList<>();
    private final List<BodyDef> bodies = new ArrayList<>();
    private final List<FreeBodyDef> free = new ArrayList<>();
    private final List<SpawnDef> spawns = new ArrayList<>();
    private Point uniformGravity = new Point(0, 0);
    private boolean deadlyWalls;

    /**
     * A test level's fuel never runs out unless the test says so, so that the engine's force over
     * the mass stays what the test expects; tests of fuel set it (FX_R03.15).
     */
    private String fuel = LevelDef.FUEL_UNLIMITED;

    private String edge = LevelDef.EDGE_WALL;
    private final List<GravityPointDef> points = new ArrayList<>();
    private final List<PadDef> pads = new ArrayList<>();
    private final List<ZoneDef> zones = new ArrayList<>();
    private final List<GateDef> gates = new ArrayList<>();
    private final List<TurretDef> turrets = new ArrayList<>();
    private final List<PickupDef> pickups = new ArrayList<>();
    private final List<ContainerDef> containers = new ArrayList<>();
    private final List<MineDef> mines = new ArrayList<>();
    private final List<EnemyDef> enemies = new ArrayList<>();
    private final List<PathDef> paths = new ArrayList<>();
    private final List<WaveDef> waves = new ArrayList<>();
    private final List<DoorDef> doors = new ArrayList<>();
    private final List<CargoDef> cargo = new ArrayList<>();
    private final List<FlagDef> flags = new ArrayList<>();
    private final List<BallDef> balls = new ArrayList<>();
    private final List<CrystalDef> crystals = new ArrayList<>();
    private final List<BaseDef> bases = new ArrayList<>();
    private final List<HoldZoneDef> holdZones = new ArrayList<>();
    private final List<MotherShipDef> motherShips = new ArrayList<>();
    private final List<WormholeDef> wormholes = new ArrayList<>();
    private List<String> modes = List.of("duel");
    private double drag;

    Builder(double width, double height) {
      this.width = width;
      this.height = height;
    }

    /** Adds an axis-aligned rectangular wall. */
    public Builder box(String id, double x0, double y0, double x1, double y1) {
      return wall(id, x0, y0, x1, y0, x1, y1, x0, y1);
    }

    /** Adds a polygon wall from x,y pairs. */
    public Builder wall(String id, double... xy) {
      List<Point> points = new ArrayList<>();
      for (int i = 0; i < xy.length; i += 2) {
        points.add(new Point(xy[i], xy[i + 1]));
      }
      walls.add(new WallDef(id, points));
      return this;
    }

    /** Adds a wall of a material, given as x, y pairs. */
    public Builder wall(String id, WallDef.Material material, double... xy) {
      wall(id, xy);
      walls.set(walls.size() - 1, new WallDef(id, walls.get(walls.size() - 1).points(), material));
      return this;
    }

    /** Adds a body that stands still, with Newtonian falloff. */
    public Builder body(
        String id, double x, double y, double radius, double gravity, double range) {
      bodies.add(new BodyDef(id, x, y, radius, gravity, 2.0, range, null, 0));
      return this;
    }

    /** Adds a body that stands still and gives a slingshot bonus. */
    public Builder body(
        String id, double x, double y, double radius, double gravity, double range, double bonus) {
      bodies.add(new BodyDef(id, x, y, radius, gravity, 2.0, range, null, bonus));
      return this;
    }

    /** Adds a body with any definition. */
    public Builder body(BodyDef body) {
      bodies.add(body);
      return this;
    }

    /** Adds a body circling a fixed point. */
    public Builder orbiting(
        String id,
        double radius,
        double gravity,
        double range,
        double centreX,
        double centreY,
        double orbitRadius,
        double period,
        double phaseDegrees) {
      bodies.add(
          new BodyDef(
              id,
              0,
              0,
              radius,
              gravity,
              2.0,
              range,
              new OrbitDef(null, centreX, centreY, orbitRadius, period, phaseDegrees),
              0));
      return this;
    }

    /** Adds a loose object. */
    public Builder free(String id, double x, double y, double vx, double vy, double radius) {
      free.add(new FreeBodyDef(id, x, y, vx, vy, radius, 100.0));
      return this;
    }

    /** Adds any loose object, such as an asteroid. */
    public Builder free(FreeBodyDef def) {
      free.add(def);
      return this;
    }

    /** Adds a loose object of a given mass. */
    public Builder free(
        String id, double x, double y, double vx, double vy, double radius, double mass) {
      free.add(new FreeBodyDef(id, x, y, vx, vy, radius, mass));
      return this;
    }

    /** Adds a start point. */
    public Builder spawn(double x, double y, double headingDegrees) {
      spawns.add(new SpawnDef(x, y, headingDegrees));
      return this;
    }

    /** Adds a start point of a team (FX_R07.03.16). */
    public Builder spawn(double x, double y, double headingDegrees, int team) {
      spawns.add(new SpawnDef(x, y, headingDegrees, team));
      return this;
    }

    /** Adds a team's flag at its home (FX_R07.03.13). */
    public Builder flag(String id, double x, double y, double radius, double mass, int team) {
      flags.add(new FlagDef(id, x, y, radius, mass, team));
      return this;
    }

    /** Adds the ball at its home (FX_R07.03.13). */
    public Builder ball(String id, double x, double y, double radius, double mass) {
      balls.add(new BallDef(id, x, y, radius, mass));
      return this;
    }

    /** Adds a crystal at its home (FX_R07.03.13). */
    public Builder crystal(String id, double x, double y, double radius, double mass) {
      crystals.add(new CrystalDef(id, x, y, radius, mass));
      return this;
    }

    /** Adds a team's base, or every team's with -1 (FX_R07.03.13). */
    public Builder base(String id, double x, double y, double radius, int team) {
      bases.add(new BaseDef(id, x, y, radius, team));
      return this;
    }

    /** Adds a zone to hold round a place, or round a body when one is named (FX_R09.01.09). */
    public Builder holdZone(
        String id, double x, double y, String body, double inner, double outer) {
      holdZones.add(new HoldZoneDef(id, x, y, body, inner, outer));
      return this;
    }

    /** Gives the level a pull in a fixed direction, in e/s². */
    public Builder uniformGravity(double x, double y) {
      uniformGravity = new Point(x, y);
      return this;
    }

    /** Makes every wall destroy a ship that touches it. */
    public Builder deadlyWalls() {
      deadlyWalls = true;
      return this;
    }

    /** Adds a gravity point: a pull without a body, or a push when the strength is negative. */
    public Builder point(
        String id, double x, double y, double core, double strength, double range) {
      points.add(new GravityPointDef(id, x, y, core, strength, range));
      return this;
    }

    /** Adds a pad of a team, or of every team with -1, offering services. */
    public Builder pad(String id, double x, double y, double width, int team, String... services) {
      pads.add(new PadDef(id, x, y, width, team, List.of(services)));
      return this;
    }

    /** Adds a square zone from (x0, y0) to (x1, y1). */
    public Builder zone(
        String id,
        double x0,
        double y0,
        double x1,
        double y1,
        Point gravity,
        double drag,
        Point current,
        double damage,
        boolean noFire) {
      zones.add(
          new ZoneDef(
              id,
              List.of(new Point(x0, y0), new Point(x1, y0), new Point(x1, y1), new Point(x0, y1)),
              gravity,
              drag,
              current,
              damage,
              noFire));
      return this;
    }

    /** Adds a gate of a race, passed the way it points, in degrees. */
    public Builder gate(String id, int number, double x, double y, double degrees, double width) {
      gates.add(new GateDef(id, number, x, y, degrees, width));
      return this;
    }

    /** Adds a star that stands still, with Newtonian falloff (FX_R07.03.02). */
    public Builder star(
        String id,
        double x,
        double y,
        double radius,
        double gravity,
        double range,
        double heat,
        double reach) {
      bodies.add(
          new BodyDef(id, x, y, radius, gravity, 2.0, range, null, 0, new StarDef(heat, reach)));
      return this;
    }

    /** Adds a cannon turret (FX_R07.03.07). */
    public Builder turret(TurretDef turret) {
      turrets.add(turret);
      return this;
    }

    /** Adds a pickup (FX_R07.03.11). */
    public Builder pickup(PickupDef pickup) {
      pickups.add(pickup);
      return this;
    }

    /** Adds an explosive container (FX_R07.03.14). */
    public Builder container(
        String id, double x, double y, double radius, double mass, double hull, double strength) {
      containers.add(new ContainerDef(id, x, y, radius, mass, hull, strength));
      return this;
    }

    /** Adds any container, such as one anchored or put back (FX_R07.15). */
    public Builder container(ContainerDef container) {
      containers.add(container);
      return this;
    }

    /** Adds a mine (FX_R06.04.06). */
    public Builder mine(
        String id,
        double x,
        double y,
        boolean anchored,
        int team,
        double trigger,
        double strength) {
      mines.add(new MineDef(id, x, y, anchored, team, trigger, strength));
      return this;
    }

    /** Adds a ship the computer flies (FX_R12.06). */
    public Builder enemy(EnemyDef enemy) {
      enemies.add(enemy);
      return this;
    }

    /** Adds a path computer ships can follow (FX_R12.07). */
    public Builder path(PathDef path) {
      paths.add(path);
      return this;
    }

    /** Adds a wave of the mode Waves (FX_R09.01.04). */
    public Builder wave(double pause, String... groups) {
      waves.add(new WaveDef(List.of(groups), pause));
      return this;
    }

    /** Sets the modes the level is for. */
    public Builder modes(String... names) {
      modes = List.of(names);
      return this;
    }

    /** Sets the level's fuel: unlimited, plenty or scarce. */
    public Builder fuel(String setting) {
      fuel = setting;
      return this;
    }

    /** Sets the level's edge: wall, wrap or soft. */
    public Builder edge(String setting) {
      edge = setting;
      return this;
    }

    /** Sets the share of its speed an object loses per second. */
    public Builder drag(double perSecond) {
      drag = perSecond;
      return this;
    }

    /** Adds a door from its frame end to its far end, closed or open (FX_R07.03.06). */
    public Builder door(
        String id,
        double x,
        double y,
        double toX,
        double toY,
        double width,
        boolean open,
        double speed) {
      doors.add(new DoorDef(id, x, y, toX, toY, width, open, speed));
      return this;
    }

    /** Adds a cargo at rest (FX_R07.03.12). */
    public Builder cargo(
        String id, double x, double y, double radius, double mass, double fragility) {
      cargo.add(new CargoDef(id, x, y, radius, mass, fragility));
      return this;
    }

    /** Adds a mother ship (docs/adr/0084). */
    public Builder motherShip(MotherShipDef mother) {
      motherShips.add(mother);
      return this;
    }

    /** Adds a wormhole's mouth, naming its pair (FX_R07.03.15). */
    public Builder wormhole(String id, double x, double y, double radius, String pair) {
      wormholes.add(new WormholeDef(id, x, y, radius, pair));
      return this;
    }

    /** Finishes the level. */
    public LevelDef build() {
      return withWormholes(plain(), wormholes);
    }

    private LevelDef plain() {
      return new LevelDef(
          FormatVersion.LEVEL,
          "test",
          width,
          height,
          walls,
          bodies,
          free,
          spawns,
          uniformGravity,
          deadlyWalls,
          "",
          "",
          edge,
          drag,
          fuel,
          modes,
          "none",
          LevelDef.DEFAULT_MIN_VIEW,
          LevelDef.DEFAULT_MAX_VIEW,
          points,
          pads,
          zones,
          gates,
          turrets,
          pickups,
          containers,
          mines,
          enemies,
          paths,
          waves,
          doors,
          cargo,
          flags,
          balls,
          crystals,
          bases,
          holdZones,
          motherShips);
    }
  }

  /** A level as it is, with the given wormholes. */
  public static LevelDef withWormholes(LevelDef level, List<WormholeDef> wormholes) {
    return new LevelDef(
        level.formatVersion(),
        level.name(),
        level.width(),
        level.height(),
        level.walls(),
        level.bodies(),
        level.freeBodies(),
        level.spawns(),
        level.uniformGravity(),
        level.deadlyWalls(),
        level.description(),
        level.builder(),
        level.edge(),
        level.drag(),
        level.fuel(),
        level.modes(),
        level.gravityRole(),
        level.minView(),
        level.maxView(),
        level.gravityPoints(),
        level.pads(),
        level.zones(),
        level.gates(),
        level.turrets(),
        level.pickups(),
        level.containers(),
        level.mines(),
        level.enemies(),
        level.paths(),
        level.waves(),
        level.doors(),
        level.cargo(),
        level.flags(),
        level.balls(),
        level.crystals(),
        level.bases(),
        level.holdZones(),
        level.motherShips(),
        level.music(),
        level.decor(),
        level.dust(),
        wormholes);
  }

  /** Starts a level of the given size. */
  public static Builder level(double width, double height) {
    return new Builder(width, height);
  }

  /** Steps a one-ship simulation with the same input a number of times, collecting events. */
  public static List<SimEvent> run(Simulation sim, int ticks, PlayerInput input) {
    List<SimEvent> events = new ArrayList<>();
    EventSink sink = events::add;
    for (int i = 0; i < ticks; i++) {
      sim.step(new TickInput(sim.tick(), List.of(input), List.of()), sink);
    }
    return events;
  }

  private static final List<PlayerInput> IDLE = List.of(PlayerInput.NONE);
  private static final EventSink IGNORE = event -> {};

  /** One step of a one-ship simulation with no controls touched and events dropped. */
  public static void step(Simulation sim) {
    sim.step(new TickInput(sim.tick(), IDLE, List.of()), IGNORE);
  }

  /** Coasts: steps with no controls touched. */
  public static List<SimEvent> coast(Simulation sim, int ticks) {
    return run(sim, ticks, PlayerInput.NONE);
  }

  /** Full throttle, no turn. */
  public static PlayerInput thrust() {
    return new PlayerInput(0f, 1f, 0, Float.NaN);
  }

  /** A turn command without throttle. */
  public static PlayerInput turn(float turn) {
    return new PlayerInput(turn, 0f, 0, Float.NaN);
  }

  /** Steps a simulation with one input per slot, the same every step, collecting events. */
  public static List<SimEvent> runAll(Simulation sim, int ticks, List<PlayerInput> inputs) {
    List<SimEvent> events = new ArrayList<>();
    EventSink sink = events::add;
    for (int i = 0; i < ticks; i++) {
      sim.step(new TickInput(sim.tick(), inputs, List.of()), sink);
    }
    return events;
  }

  /**
   * The fighter as it ships: radius 6, mass 10 with 100 units of fuel at 0.01, engine 2200, so 200
   * e/s² with a full tank; 300 degrees per second; the cannon.
   */
  public static ShipDef fighter() {
    return shipClass("fighter", 6, 10, 2200, 300);
  }

  /** A ship class with the fighter's resources and the given size, mass, engine and turn rate. */
  public static ShipDef shipClass(
      String id, double radius, double mass, double engineForce, double turnRate) {
    return new ShipDef(
        FormatVersion.SHIP,
        id,
        List.of(new Point(7, 0), new Point(-5, 4.5), new Point(-3, 0), new Point(-5, -4.5)),
        radius,
        mass,
        engineForce,
        turnRate,
        100,
        50,
        3,
        10,
        100,
        20,
        100,
        0.01,
        List.of("cannon"));
  }

  /** The cannon as it ships. */
  public static WeaponDef cannon() {
    return new WeaponDef(
        FormatVersion.WEAPON, "cannon", 600, 6, 0.05, 1.5, 10, 0.0005, 3, 1, 4, 0, 12);
  }

  /**
   * The bomb as it ships, but taking no rounds (the shipped one takes one a throw): lobbed at 150
   * e/s, it explodes after 2 s or where it hits.
   */
  public static WeaponDef bomb() {
    return new WeaponDef(
        FormatVersion.WEAPON, "bomb", 150, 1, 0.5, 3, 0, 0, 2, 1, 30, 0, 2, 2500, 250, 0.012);
  }

  /** The spreader as it ships: five shots over 40 degrees that live a second (0080). */
  public static WeaponDef spreader() {
    return new WeaponDef(
        FormatVersion.WEAPON,
        "spreader",
        450,
        2.5,
        0.04,
        1.5,
        12,
        0.0005,
        1.0,
        1,
        10,
        0,
        15,
        0,
        0,
        0,
        null,
        new SpreadDef(5, 40),
        null,
        null);
  }

  /** The rocket as it ships: heavy and unguided, it explodes with a small wave (0080). */
  public static WeaponDef rocket() {
    return new WeaponDef(
        FormatVersion.WEAPON,
        "rocket",
        350,
        1.5,
        0.5,
        3,
        27,
        0.0005,
        3,
        1,
        15,
        0,
        3,
        800,
        120,
        0.02);
  }

  /** The homing missile as it ships: it turns 120 degrees a second toward what it sees (0080). */
  public static WeaponDef missile() {
    return new WeaponDef(
        FormatVersion.WEAPON,
        "missile",
        300,
        0.75,
        0.4,
        2.5,
        40,
        0,
        5,
        1,
        0,
        1,
        2,
        0,
        0,
        0,
        null,
        null,
        new HomingDef(120, 800, 90),
        null);
  }

  /** The laser as it ships: a beam of 1 200 e that hits at once, every two seconds (0080). */
  public static WeaponDef laser() {
    return new WeaponDef(
        FormatVersion.WEAPON,
        "laser",
        0,
        0.5,
        0.01,
        1,
        40,
        0,
        1,
        0,
        50,
        0,
        1,
        0,
        0,
        0,
        null,
        null,
        null,
        new BeamDef(1200));
  }

  /** The rule set Modern as it ships. */
  public static RuleSet modern() {
    return new RuleSet(
        FormatVersion.RULES,
        "modern",
        "Modern",
        List.of("duel"),
        3,
        0,
        true,
        1,
        1,
        true,
        false,
        true,
        true,
        true,
        true,
        1,
        true,
        false);
  }

  /** The rule set Klassisk as it ships. */
  public static RuleSet classic() {
    return new RuleSet(
        FormatVersion.RULES,
        "klassisk",
        "Klassisk",
        List.of(),
        3,
        0,
        true,
        1,
        1,
        true,
        true,
        false,
        false,
        false,
        false,
        1,
        true,
        false);
  }

  /** A rule set like Modern with another gravity factor. */
  public static RuleSet modernWithGravity(double factor) {
    RuleSet m = modern();
    return new RuleSet(
        m.formatVersion(),
        "gravity",
        "Gravity",
        List.of(),
        m.lives(),
        m.timeLimit(),
        m.weapons(),
        m.damageFactor(),
        factor,
        m.fuel(),
        m.deadlyWalls(),
        m.slingBonus(),
        m.softCap(),
        m.predictedPath(),
        m.autoZoom(),
        m.gameSpeed(),
        m.selfHit(),
        m.friendlyFire());
  }

  /** The rule set Modern with a time limit, in seconds, as a team mode needs (FX_R09.03). */
  public static RuleSet modernFor(double seconds) {
    RuleSet m = modern();
    return new RuleSet(
        m.formatVersion(),
        "lag",
        "Lag",
        List.of(),
        m.lives(),
        seconds,
        m.weapons(),
        m.damageFactor(),
        m.gravityFactor(),
        m.fuel(),
        m.deadlyWalls(),
        m.slingBonus(),
        m.softCap(),
        m.predictedPath(),
        m.autoZoom(),
        m.gameSpeed(),
        m.selfHit(),
        m.friendlyFire());
  }

  /**
   * A match of a team mode with the test tuning and the cannon: one fighter for each team given, in
   * slot order, and a limit of points, 0 for none (docs/adr/0081).
   */
  public static MatchSetup teamMatch(
      LevelDef level, String mode, RuleSet rules, TuningSet tuning, int scoreLimit, int... teams) {
    List<Pilot> pilots = new ArrayList<>();
    for (int team : teams) {
      pilots.add(new Pilot(fighter(), team, rules.lives()));
    }
    return new MatchSetup(
        level,
        tuning,
        rules,
        List.of(cannon()),
        pilots,
        0L,
        mode,
        List.of(),
        null,
        net.force2dev.fysix2.format.api.MissionDef.MEDIUM,
        scoreLimit);
  }

  /** The test tuning with some values changed. */
  public static TuningSet tuningWith(Map<String, Double> changes) {
    Map<String, Double> values = new LinkedHashMap<>(tuning().values());
    values.putAll(changes);
    return new TuningSet(1, values);
  }

  /** A match on a level, with the test tuning, the cannon, and one pilot per ship class. */
  public static MatchSetup match(LevelDef level, RuleSet rules, ShipDef... ships) {
    List<Pilot> pilots = new ArrayList<>();
    for (int i = 0; i < ships.length; i++) {
      pilots.add(new Pilot(ships[i], i, rules.lives()));
    }
    return new MatchSetup(level, tuning(), rules, List.of(cannon()), pilots, 0L);
  }
}
