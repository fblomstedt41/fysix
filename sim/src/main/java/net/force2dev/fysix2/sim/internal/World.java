package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.BaseDef;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.format.api.ContainerDef;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MineDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.DoorState;
import net.force2dev.fysix2.sim.api.EventSink;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.MatchStatus;
import net.force2dev.fysix2.sim.api.MissionStatus;
import net.force2dev.fysix2.sim.api.MotherShipState;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.RaceStatus;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.TeamStatus;
import net.force2dev.fysix2.sim.api.TetherState;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.TurretState;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WaveState;
import net.force2dev.fysix2.sim.api.WavesStatus;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.sim.api.WornWall;

/**
 * The simulated world: ships, loose objects, bodies on their paths, and walls. It runs one step:
 * checks the input, carries out the commands, moves the ships and the loose objects, and hands over
 * what happened. The rules themselves live in the parts it holds.
 */
public final class World implements Simulation {

  private static final double DT = SimConstants.TICK_SECONDS;

  private final LevelDef level;
  private final long seed;
  private final Tuning tuning;
  private final Bodies bodies;
  private final Walls walls;

  /** Room for the wall edges the grid finds near a place. */
  private final int[] nearEdges;

  /** Where a wrapped object comes in, and its velocity there. */
  private final double[] place = new double[4];

  private final Mover mover;
  private final Ships ships;
  private final FreeBodies free;
  private final Landing landing;
  private final SlingPassages passages;

  /** The aerobatics the ships fly (FX_R13.05). */
  private final Feats feats;

  private final Sandbox sandbox;
  private final Prediction prediction;
  private final Rules rules;
  private final Gravity pull;
  private final Shots shots = new Shots();
  private final Combat combat;
  private final ShipCollisions collisions;
  private final LooseCollisions looseCollisions;
  private final Respawns respawns;
  private final Duel duel;
  private final Abilities abilities;
  private final Waves waves;
  private final Jets jets;
  private final Mines mines;
  private final Turrets turrets;
  private final Pickups pickups;
  private final double[] push = new double[2];

  private final double[] gravity = new double[2];
  private final double[] velocity = new double[2];

  /** What is left of a speed after a step of the level's drag (FX_R04.16). */
  private final double keep;

  /**
   * The level's walls, its pads, the walls round the field when its edge is a wall, and last its
   * doors' slabs, closed.
   */
  private final List<WallDef> allWalls;

  /** The walls without the doors: what does not move (FX_R07.03.06). */
  private final List<WallDef> fixedWalls;

  /** The level's doors (FX_R07.03.06). */
  private final Doors doors;

  /** The walls that wear, and the hull of each of their pieces (FX_R07.07). */
  private final Terrain terrain;

  /** The walls that wear as the view last gave them, and how many pieces had gone then. */
  private List<WornWall> worn;

  private int wornAt;

  /** The walls that wear as they stand now: their pieces left, and their edges in play. */
  private List<WornWall> wornNow() {
    List<WornWall> all = new ArrayList<>();
    for (int w = 0; w < fixedWalls.size(); w++) {
      int[] span = walls.piecesOf(w);
      if (span[0] == span[1]) {
        continue;
      }
      WallDef wall = fixedWalls.get(w);
      List<WallDef> pieces = new ArrayList<>();
      List<Point> edges = new ArrayList<>();
      for (int p = span[0]; p < span[1]; p++) {
        if (walls.gone(p)) {
          continue;
        }
        int[] own = walls.edgesOf(p);
        for (int e = own[0]; e < own[1]; e++) {
          if (walls.inPlay(e)) {
            edges.add(new Point(walls.ax[e], walls.ay[e]));
            edges.add(new Point(walls.bx[e], walls.by[e]));
          }
        }
        pieces.add(new WallDef(wall.id(), walls.outlineOf(p), wall.material()));
      }
      all.add(new WornWall(w, pieces, edges));
    }
    return List.copyOf(all);
  }

  /** The objects put back where they started when they are lost (FX_R07.13). */
  private final Resets resets;

  /** The ships' tethers (FX_R04.24, FX_R06.04.08). */
  private final Tethers tethers;

  private final Wormholes wormholes;

  private final Pads pads;

  /** The race, when the match is one (FX_R09.01.02). */
  private final Race race;

  /** The slots of the ships the computer flies (FX_R12.06). */
  private final Computers computers;

  /** The mode Waves, when the match is of it (FX_R09.01.04). */
  private final EnemyWaves enemyWaves;

  private final Zones zones;

  private final GravityPoints points;

  /** The mission, when the match is one (FX_R09.01.03, FX_R10.13). */
  private final Mission mission;

  /** The team modes of W8, when the match is of one (docs/adr/0081). */
  private final TeamPlay teamPlay;

  /** The level's mother ships, in a match (docs/adr/0084); none in the flight lab. */
  private final MotherShips motherShips;

  /** Whether the level has a star, whose heat is looked for each step. */
  private final boolean stars;

  private final WorldView view = new View();
  private final List<SimEvent> happened = new ArrayList<>();
  private boolean busy;
  private long tick;

  /**
   * Creates the flight lab's world at tick 0: ships made of the tuning values, the level's own
   * rules. The level must already have passed {@link LevelRules}.
   *
   * @param level the level
   * @param tuningSet the tuning values
   * @param players the number of player slots
   * @param seed the seed of everything random in the match
   */
  public World(LevelDef level, TuningSet tuningSet, int players, long seed) {
    this(
        level,
        tuningSet,
        players,
        List.of(),
        List.of(),
        Rules.lab(level),
        seed,
        false,
        false,
        false,
        List.of(),
        null,
        "",
        null);
  }

  /**
   * Creates a match at tick 0. The setup must already have passed {@link LevelRules}.
   *
   * @param setup the match
   */
  public World(MatchSetup setup) {
    this(
        setup.level(),
        setup.tuning(),
        setup.pilots().size(),
        // Under rules that name one weapon, each player's class carries that alone (0113).
        setup.pilots().stream().map(pilot -> pilot.armedBy(setup.rules())).toList(),
        setup.weapons(),
        Rules.of(setup.rules(), setup.level()),
        setup.seed(),
        setup.race(),
        MatchSetup.RACE_FIRST.equals(setup.mode()),
        setup.waves(),
        setup.ships(),
        setup.isMission() ? setup.mission() : null,
        setup.difficulty(),
        setup);
  }

  private World(
      LevelDef level,
      TuningSet tuningSet,
      int players,
      List<Pilot> pilots,
      List<WeaponDef> weapons,
      Rules rules,
      long seed,
      boolean race,
      boolean firstPast,
      boolean wavesMode,
      List<ShipDef> classes,
      MissionDef missionDef,
      String difficulty,
      MatchSetup setup) {
    this.level = level;
    this.seed = seed;
    this.rules = rules;
    this.tuning = new Tuning(tuningSet);
    this.bodies = new Bodies(level.bodies());
    this.zones = new Zones(level.zones());
    this.points = new GravityPoints(level.gravityPoints());
    this.pull = new Gravity(bodies, points, zones, rules);
    this.pads = new Pads(level.pads());
    // Every wall of play, the doors last (Edges.inPlay); the doors move, the rest stand.
    this.allWalls = Edges.inPlay(level);
    this.fixedWalls = allWalls.subList(0, allWalls.size() - level.doors().size());
    // A wall that wears is cut into pieces that can break off (FX_R07.07, docs/adr/0116).
    this.walls = new Walls(allWalls, level.doors().size(), level.width(), level.height(), true);
    this.doors = new Doors(level.doors(), walls);
    this.nearEdges = new int[walls.edgeCount];
    this.mover = new Mover(walls, bodies, tuning);
    // Only a match has computer ships: the flight lab's level holds none (FX_R12.06).
    List<String> groups = Computers.groupsOf(missionDef);
    int computerSlots = pilots.isEmpty() ? 0 : Computers.slots(level, wavesMode, groups, classes);
    this.ships =
        new Ships(
            level.spawns(), players, pilots, weapons, computerSlots, rules.shieldsInDirections);
    int[] starts =
        setup != null && setup.teamMode() ? TeamPlay.starts(level.spawns(), pilots) : null;
    if (starts != null) {
      // In two teams each ship starts at a start point of its team (FX_R07.03.16).
      for (int i = 0; i < players; i++) {
        SpawnDef spawn = level.spawns().get(starts[i]);
        ships.x[i] = spawn.x();
        ships.y[i] = spawn.y();
        ships.heading[i] = StrictMath.toRadians(spawn.headingDegrees());
      }
    }
    this.free = new FreeBodies(level.freeBodies(), players + computerSlots);
    for (ContainerDef container : level.containers()) {
      free.addContainer(container);
    }
    for (MineDef mine : level.mines()) {
      free.addMine(mine, tuning);
    }
    for (int t = 0; t < level.turrets().size(); t++) {
      free.addTurret(level.turrets().get(t), t, tuning);
    }
    for (CargoDef cargo : level.cargo()) {
      free.addCargo(cargo, tuning);
    }
    // Their parts after the level's loose objects; as computer ships, none in the flight lab.
    this.motherShips =
        new MotherShips(
            level,
            pilots.isEmpty() ? List.of() : level.motherShips(),
            classes,
            level.turrets().size(),
            ships,
            free,
            walls,
            bodies,
            rules,
            tuning);
    pull.pullOf(motherShips);
    this.resets = new Resets(level, free, ships, bodies, tuning);
    this.tethers = new Tethers(ships, free, tuning, walls, level);
    this.landing = new Landing(ships, bodies, walls, allWalls, tuning);
    this.passages = new SlingPassages(ships.count, level.bodies().size(), rules.slingBonus);
    this.feats = new Feats(ships.count, level.bodies().size());
    this.sandbox = new Sandbox(level, walls, bodies, free);
    this.prediction = new Prediction(bodies, tuning, pull, rules, ships, level, zones);
    this.combat = new Combat(ships, shots, walls, bodies, free, pull, rules, tuning, weapons);
    this.waves = new Waves(ships, free, shots, combat, walls, bodies, tuning);
    this.wormholes =
        new Wormholes(
            level.wormholes(),
            ships,
            free,
            shots,
            tethers,
            tuning,
            new Wormholes.Room() {
              @Override
              public boolean fits(double x, double y, double radius) {
                return World.this.fits(x, y, radius);
              }

              @Override
              public boolean clear(double fromX, double fromY, double toX, double toY) {
                return !walls.edgeCrosses(fromX, fromY, toX, toY, nearEdges);
              }
            },
            new Wormholes.Moved() {
              @Override
              public void ship(int i) {
                wentThrough(i);
              }
            });
    combat.explodeWith(new Explosions(ships, free, shots, waves, tuning, weapons));
    this.terrain = new Terrain(walls, tuning);
    combat.wearWith(terrain);
    waves.wearWith(terrain);
    this.teamPlay = new TeamPlay(setup, level, ships, free, bodies, walls, waves, tuning, rules);
    combat.forbidFireIn(zones);
    this.turrets =
        new Turrets(
            level.turrets(),
            motherShips.turrets(),
            weapons,
            ships,
            free,
            shots,
            walls,
            bodies,
            rules,
            tuning,
            level.drag());
    combat.aimWith(turrets);
    motherShips.mountWith(turrets);
    combat.carryWith(motherShips);
    this.jets = new Jets(ships, free, shots, tuning);
    this.collisions = new ShipCollisions(ships, walls, bodies, combat, tuning);
    this.looseCollisions = new LooseCollisions(ships, free, walls, bodies, combat, pull, tuning);
    this.respawns = new Respawns(ships, level.spawns(), walls, bodies, free, tuning);
    if (teamPlay.byTeam) {
      respawns.serveBy(teamPlay);
    }
    respawns.avoid(motherShips);
    // The players aboard a mother ship leave their own ships (FX_R03.13, docs/adr/0117).
    motherShips.crew(setup == null ? List.of() : setup.crews());
    this.mines = new Mines(ships, free, combat);
    this.pickups =
        new Pickups(level.pickups(), ships, tuning, missionDef != null ? players : ships.count);
    this.duel = new Duel(ships, rules, players);
    this.race =
        new Race(
            level.gates(),
            ships,
            combat,
            rules,
            tuning,
            race,
            firstPast,
            level.width(),
            level.height(),
            LevelDef.EDGE_WRAP.equals(level.edge()),
            players);
    this.computers =
        new Computers(
            level,
            ships,
            respawns,
            players,
            wavesMode,
            groups,
            classes,
            weapons,
            !pilots.isEmpty());
    motherShips.launchWith(computers, waves);
    this.enemyWaves =
        new EnemyWaves(wavesMode, level.waves(), computers, ships, rules, players, tuning);
    this.mission =
        new Mission(
            missionDef,
            difficulty,
            players,
            level,
            ships,
            free,
            bodies,
            points,
            turrets,
            pickups,
            computers,
            zones,
            pads,
            walls,
            doors,
            tethers,
            waves,
            combat,
            rules,
            tuning);
    mission.seeMotherShips(motherShips);
    combat.judgeWith(mission);
    this.abilities =
        new Abilities(ships, rules, tuning, LevelDef.FUEL_UNLIMITED.equals(level.fuel()));
    abilities.reachWith(walls, bodies, free, waves, combat);
    if (LevelDef.FUEL_SCARCE.equals(level.fuel())) {
      ships.fillTanks(tuning.fuelScarceShare);
    }
    this.keep = StrictMath.exp(-level.drag() * DT);
    boolean anyStar = false;
    for (BodyDef body : level.bodies()) {
      anyStar |= body.star() != null;
    }
    this.stars = anyStar;
    bodies.update(0);
    if (computerSlots > 0) {
      computers.start();
    }
    mission.start();
  }

  @Override
  public void step(TickInput input, EventSink out) {
    if (input.tick() != tick) {
      throw new IllegalArgumentException(
          "input is for tick " + input.tick() + " but the world is at tick " + tick);
    }
    if (input.players().size() != ships.count) {
      throw new IllegalArgumentException(
          "expected input for " + ships.count + " player slots, got " + input.players().size());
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

  /** Says what is wrong with a command, or an empty text when it can be carried out. */
  private String problem(Command command, int spawnsBefore) {
    return switch (command) {
      case Command.SetTuning set -> {
        String problem = Tuning.problem(set.name(), set.value());
        yield problem == null ? "" : problem;
      }
      case Command.SpawnFreeBody spawn -> sandbox.spawnProblem(spawn, spawnsBefore);
      case Command.Explode blast -> Sandbox.explodeProblem(blast);
      case Command.SetOffEvent set -> mission.byHandProblem(set.event());
    };
  }

  private void advance(TickInput input) {
    final long now = tick;
    for (Command command : input.commands()) {
      switch (command) {
        case Command.SetTuning set -> tuning.set(set.name(), set.value());
        case Command.SpawnFreeBody spawn -> sandbox.spawn(spawn);
        case Command.Explode blast ->
            waves.start(blast.x(), blast.y(), blast.push(), blast.radius(), -1, now, happened);
        case Command.SetOffEvent set -> mission.byHand(set.event());
      }
    }
    // First, so that everything moves against the doors as they stand in this step.
    doors.step(ships, free, tuning);
    respawns.step(now, duel.over || enemyWaves.over || mission.over() || teamPlay.over, happened);
    combat.rememberStart();
    // The tethers' pull, before anything moves (FX_R04.24).
    tethers.step(input.players(), now, happened);
    for (int i = 0; i < ships.count; i++) {
      if (ships.destroyed[i]) {
        // A ship destroyed in a near zone has not passed through it (telemetri B1).
        passages.forget(i);
        continue;
      }
      ships.steer(i, input.players().get(i), tuning);
      changeEquipment(i, input.players().get(i), now);
      abilities.use(i, input.players().get(i), now, happened);
      jets.use(i, abilities.thrustShare(i));
      if (ships.landed(i)) {
        if (ships.thrust[i] > 0 || ships.burst[i] > 0) {
          // The engine lets go of the surface; the ship leaves with the surface's own velocity.
          ships.landedOn[i] = Ships.NOT_LANDED;
        } else if (landing.placeIsTaken(i)) {
          // A wall or another body has reached the place where the ship sits. It lets go and is
          // moved like anything else in this step, so that it is pushed aside or crushed and not
          // passed through.
          landing.rideVelocity(i);
          ships.landedOn[i] = Ships.NOT_LANDED;
        } else if (landing.groundIsGone(i)) {
          // The piece of a wall it sat on has broken off: it falls, from rest.
          ships.landedOn[i] = Ships.NOT_LANDED;
        } else if (ships.landedOn[i] != Ships.ON_WALL && bodies.burning(ships.landedOn[i])) {
          // The star it sat on, turned off, is lit again by a mission: it lets go and is moved
          // like anything else, so that the burning surface it touches destroys it (0035, 0132).
          landing.rideVelocity(i);
          ships.landedOn[i] = Ships.NOT_LANDED;
        } else {
          // A landed ship's side thrusters do nothing: it lifts off by its engine (0112).
          ships.side[i] = 0;
          ships.sideSpin[i] = 0;
          landing.rideAlong(i);
          passages.follow(i, now, ships.landedOn[i], ships, bodies, happened);
          abilities.afterStep(i);
          continue;
        }
      }
      moveShip(i, now);
      abilities.afterStep(i);
    }
    collisions.resolve(now, happened);
    for (int i = 0; i < ships.count; i++) {
      ships.wearOff(i);
    }
    pickups.step(now, happened);
    for (int i = 0; i < ships.count; i++) {
      if (!ships.destroyed[i]) {
        final int slot = i;
        ships.resize(i, r -> fits(ships.x[slot], ships.y[slot], r));
      }
    }
    race.step(now, happened);
    for (int i = 0; i < ships.count; i++) {
      // Dry counts only while landed: a racer gliding or falling on an empty tank flies on, to
      // its gate or a pad, and the lost rule takes it if it comes no nearer (flyglabb.md, B3). In
      // the Waves a stranded player comes back too (level review W6, H1). In the team modes a ship
      // comes back landed dry, or flying dry for longer, and leaves what it carries where it was
      // (flight-lab judge W8, H1; docs/adr/0090).
      if (!ships.destroyed[i]) {
        boolean dry = abilities.dry(i) && ships.landed(i);
        if (race.stillDry(i, dry)
            || enemyWaves.stillDry(i, dry)
            || teamPlay.stillDry(i, abilities.dry(i), now, happened)) {
          bringBackDry(i, now);
        }
      }
    }
    servePads();
    hurtInZones(now);
    hurtByStars(now);
    jets.push();
    dragAndSoftEdge();
    looseCollisions.rememberStart();
    // The mother ships move their parts before the loose objects move (docs/adr/0084).
    motherShips.steer(input.players());
    motherShips.move();
    for (int i = 0; i < free.count; i++) {
      moveFreeBody(i, now);
    }
    looseCollisions.resolve(now, happened);
    mines.step(now, happened);
    combat.moveShots(now, happened);
    combat.fire(input.players(), now, happened);
    turrets.step(now, happened);
    combat.recharge();
    waves.step(now, happened);
    // After every shot and wave: a ship whose core was lost breaks up; shields and hangars.
    motherShips.step(now, happened);
    // After everything has moved, and before the edge: what reached a mouth comes out at its pair.
    wormholes.step(now, happened);
    if (LevelDef.EDGE_WRAP.equals(level.edge())) {
      wrap();
    }
    // After everything has moved and fired: the aerobatics of the step (FX_R13.05).
    feats.step(now, ships, bodies, tuning, happened);
    enemyWaves.step(now, happened);
    // The team modes, after everything has moved and before what is lost is put back.
    teamPlay.step(now, happened);
    // Before the mission, which sees what was lost in the step before it comes back.
    resets.step(now, happened);
    // A loose object caught with no room to be moved to is destroyed (FX_R04.28), after the team
    // modes and the resets have taken out what they put back home.
    for (int f = free.count - 1; f >= 0; f--) {
      if (free.crushed[f]) {
        combat.setOff(f, -1, now, happened);
      }
    }
    // Last, so that the mission sees everything the step did (FX_R10.13).
    mission.step(now, happened);
    tick++;
    bodies.update(tick);
    if (race.on) {
      race.check(now, tick, happened);
    } else if (enemyWaves.on) {
      enemyWaves.check(now, tick, happened);
    } else if (mission.on) {
      mission.check(now, happened);
    } else if (teamPlay.on) {
      teamPlay.check(now, tick, happened);
    } else {
      duel.check(now, tick, happened);
    }
  }

  /**
   * Brings back a ship stranded on an empty tank, in the middle of the step. It is put at its start
   * point and did not fly there: the loose objects and shots of the step meet it where it is put,
   * and nothing on the way, as after a jump; and its tethers let go (flight-lab judge W8, round 2,
   * B2; docs/adr/0090). As a destroyed ship, it has passed no body and made no aerobatics on the
   * way (flight-lab judge W8, round 3, N12). A destroyed ship comes back before the step's start is
   * recorded, and its tethers let go and its passages are forgotten when it was destroyed.
   */
  private void bringBackDry(int i, long now) {
    respawns.comeBack(i, now, happened);
    combat.startX[i] = ships.x[i];
    combat.startY[i] = ships.y[i];
    tethers.letGo(i);
    passages.forget(i);
    feats.forget(i);
  }

  /**
   * A ship went through a wormhole: it did not fly the way, so it has passed no body, flown no
   * aerobatics and no mission's lap on it, and the step's start is where it came out, as after a
   * jump (docs/adr/0115).
   */
  private void wentThrough(int i) {
    combat.startX[i] = ships.x[i];
    combat.startY[i] = ships.y[i];
    passages.forget(i);
    feats.forget(i);
    mission.forget(i);
  }

  /** Tells whether a circle fits at a place: in no wall, and touching no wall or body. */
  private boolean fits(double x, double y, double radius) {
    if (walls.contains(x, y) || walls.distanceToNearestEdge(x, y) < radius) {
      return false;
    }
    for (int b = 0; b < bodies.count; b++) {
      double dx = x - bodies.x[b];
      double dy = y - bodies.y[b];
      double reach = bodies.defs[b].radius() + radius;
      if (dx * dx + dy * dy < reach * reach) {
        return false;
      }
    }
    return true;
  }

  /** A ship inside a damaging zone is hurt a little each step (FX_R07.03.09). */
  private void hurtInZones(long now) {
    if (!zones.any()) {
      return;
    }
    for (int i = 0; i < ships.count; i++) {
      if (ships.destroyed[i]) {
        continue;
      }
      double damage = zones.damageAt(ships.x[i], ships.y[i]);
      if (damage > 0) {
        combat.hurt(
            i, -1, SimEvent.DamageCause.ZONE, damage * DT, ships.x[i], ships.y[i], now, happened);
      }
    }
  }

  /** A ship near a star is hurt by its heat a little each step (FX_R07.03.02). */
  private void hurtByStars(long now) {
    if (!stars) {
      return;
    }
    for (int i = 0; i < ships.count; i++) {
      if (ships.destroyed[i]) {
        continue;
      }
      double heat = bodies.heatAt(ships.x[i], ships.y[i]);
      if (heat > 0) {
        combat.hurt(
            i, -1, SimEvent.DamageCause.STAR, heat * DT, ships.x[i], ships.y[i], now, happened);
      }
    }
  }

  /**
   * Tells whether the latest move touched a wall that kills: any wall but a pad's slab, which is
   * there to land on (FX_R07.03.08).
   */
  private boolean touchedDeadlyWall() {
    int first = level.walls().size();
    int index = mover.touchedWallIndex;
    return mover.touchedWall && !(index >= first && index < first + pads.defs.length);
  }

  /**
   * A ship of a class that stands landed on a pad that serves its team is filled up and mended a
   * little each step, and a checkpoint pad becomes where it comes back (FX_R02.12, FX_R07.08).
   */
  private void servePads() {
    for (int i = 0; i < ships.count; i++) {
      if (ships.classes[i] == null || ships.destroyed[i] || ships.landedOn[i] != Ships.ON_WALL) {
        continue;
      }
      int p = pads.under(ships.x[i], ships.y[i], ships.radius(i, tuning));
      if (p < 0 || !pads.serves(p, ships.team[i])) {
        continue;
      }
      if (pads.offers(p, PadDef.FUEL)) {
        ships.fuel[i] = StrictMath.min(ships.tank(i), ships.fuel[i] + tuning.padFuelRate * DT);
      }
      if (pads.offers(p, PadDef.REPAIR)) {
        ships.hull[i] =
            StrictMath.min(ships.classes[i].hull(), ships.hull[i] + tuning.padRepairRate * DT);
      }
      if (pads.offers(p, PadDef.EQUIPMENT)) {
        // The rounds the pilot chose to carry are filled up again (FX_R03.07).
        for (int w = 0; w < ships.rounds[i].length; w++) {
          ships.rounds[i][w] = StrictMath.max(ships.rounds[i][w], ships.load[i][w]);
        }
      }
      if (pads.offers(p, PadDef.CHECKPOINT)) {
        PadDef pad = pads.defs[p];
        ships.placeAt(i, pad.x(), pad.y() + ships.radius(i, tuning) + 0.5, StrictMath.PI / 2);
      }
    }
  }

  /** The rounds a ship has left, one number per weapon mount. */
  private List<Integer> rounds(int slot) {
    List<Integer> left = new ArrayList<>();
    for (int r : ships.rounds[slot]) {
      left.add(r);
    }
    return left;
  }

  /**
   * A ship landed on a pad that changes equipment swaps its piece of equipment with a new press of
   * the ability button, to the next the class can carry, then none, and round again (FX_R03.07,
   * FX_R02.12). The press is spent on the change: it does not also fire the ability.
   */
  private void changeEquipment(int i, PlayerInput input, long now) {
    if (ships.classes[i] == null
        || ships.landedOn[i] != Ships.ON_WALL
        || !input.isHeld(PlayerInput.BUTTON_ABILITY)
        || ships.abilityHeld[i]) {
      return;
    }
    int p = pads.under(ships.x[i], ships.y[i], ships.radius(i, tuning));
    if (p < 0 || !pads.serves(p, ships.team[i]) || !pads.offers(p, PadDef.EQUIPMENT)) {
      return;
    }
    List<Ability> carried = new ArrayList<>();
    for (Ability ability : Ability.values()) {
      if (ability != Ability.NONE && ships.classes[i].equipment().containsKey(ability.item())) {
        carried.add(ability);
      }
    }
    carried.add(Ability.NONE);
    int at = carried.indexOf(ships.ability[i]);
    ships.ability[i] = carried.get((at + 1) % carried.size());
    ships.abilityHeld[i] = true;
    happened.add(new SimEvent.EquipmentChanged(now, i, ships.ability[i]));
  }

  /**
   * The level's drag slows everything in flight a little each step (FX_R04.16), and beyond a soft
   * edge a pull grows with the distance and brings ships and loose objects back (FX_R07.05); a
   * zone's drag pulls toward its current, and a body's air slows what flies through its shell
   * against the body (FX_R04.30). The ships have moved this step already and feel it in the next;
   * the loose objects and the shots move after it.
   */
  private void dragAndSoftEdge() {
    boolean soft = LevelDef.EDGE_SOFT.equals(level.edge());
    if (keep == 1 && !soft && !zones.any() && !bodies.anyAir) {
      // Nothing to do; and a velocity of -0 stays -0, as the state sum has always had it.
      return;
    }
    for (int i = 0; i < ships.count; i++) {
      if (ships.destroyed[i] || ships.landed(i)) {
        continue;
      }
      ships.vx[i] = ships.vx[i] * keep + (soft ? back(ships.x[i], level.width()) : 0);
      ships.vy[i] = ships.vy[i] * keep + (soft ? back(ships.y[i], level.height()) : 0);
      if (zones.any() || bodies.anyAir) {
        velocity[0] = ships.vx[i];
        velocity[1] = ships.vy[i];
        zones.drag(ships.x[i], ships.y[i], velocity, DT);
        bodies.airDrag(ships.x[i], ships.y[i], velocity);
        ships.vx[i] = velocity[0];
        ships.vy[i] = velocity[1];
      }
    }
    for (int f = 0; f < free.count; f++) {
      if (free.anchored[f]) {
        continue;
      }
      free.vx[f] = free.vx[f] * keep + (soft ? back(free.x[f], level.width()) : 0);
      free.vy[f] = free.vy[f] * keep + (soft ? back(free.y[f], level.height()) : 0);
      if (zones.any() || bodies.anyAir) {
        velocity[0] = free.vx[f];
        velocity[1] = free.vy[f];
        zones.drag(free.x[f], free.y[f], velocity, DT);
        bodies.airDrag(free.x[f], free.y[f], velocity);
        free.vx[f] = velocity[0];
        free.vy[f] = velocity[1];
      }
    }
    if (keep != 1 || zones.any() || bodies.anyAir) {
      for (int s = 0; s < shots.count; s++) {
        velocity[0] = shots.vx[s] * keep;
        velocity[1] = shots.vy[s] * keep;
        zones.drag(shots.x[s], shots.y[s], velocity, DT);
        bodies.airDrag(shots.x[s], shots.y[s], velocity);
        shots.vx[s] = velocity[0];
        shots.vy[s] = velocity[1];
      }
    }
  }

  /** The change of speed in a step that a soft edge gives at a place along one axis. */
  private double back(double at, double size) {
    return Edges.back(at, size, tuning.edgeSoftPush, DT);
  }

  /** What leaves the field on one side comes in on the other (FX_R07.05). */
  private void wrap() {
    for (int i = 0; i < ships.count; i++) {
      if (across(
          ships.x[i], ships.y[i], ships.vx[i], ships.vy[i], ships.radius(i, tuning), place)) {
        ships.x[i] = place[0];
        ships.y[i] = place[1];
        ships.vx[i] = place[2];
        ships.vy[i] = place[3];
      }
    }
    for (int f = 0; f < free.count; f++) {
      if (across(free.x[f], free.y[f], free.vx[f], free.vy[f], free.defs[f].radius(), place)) {
        free.x[f] = place[0];
        free.y[f] = place[1];
        free.vx[f] = place[2];
        free.vy[f] = place[3];
      }
    }
    for (int s = 0; s < shots.count; s++) {
      shots.x[s] = around(shots.x[s], level.width());
      shots.y[s] = around(shots.y[s], level.height());
    }
  }

  private static double around(double at, double size) {
    return Edges.around(at, size);
  }

  /**
   * Where an object that has left the field comes in on the other side. If it would come in inside
   * or touching a wall, which it could not leave (FX_R04.19), the edge holds it back there instead:
   * it stays at the edge on its own side and turns back across it. The level's check refuses most
   * such places (LevelRules); this catches what that check cannot see (flight lab W5, round 2, D1).
   *
   * @param place receives x, y and the velocity's x and y
   * @return whether the object had left the field
   */
  private boolean across(double x, double y, double vx, double vy, double radius, double[] place) {
    double inX = around(x, level.width());
    double inY = around(y, level.height());
    if (inX == x && inY == y) {
      return false;
    }
    if (walls.edgeWithin(inX, inY, radius, nearEdges) || walls.contains(inX, inY)) {
      boolean leftSide = inX != x;
      boolean leftTop = inY != y;
      place[0] = leftSide ? held(x, level.width()) : x;
      place[1] = leftTop ? held(y, level.height()) : y;
      place[2] = leftSide ? -vx : vx;
      place[3] = leftTop ? -vy : vy;
    } else {
      place[0] = inX;
      place[1] = inY;
      place[2] = vx;
      place[3] = vy;
    }
    return true;
  }

  /** The last place inside the field at an edge an object has crossed. */
  private static double held(double at, double size) {
    return at < 0 ? 0 : StrictMath.nextDown(size);
  }

  private void moveShip(int i, long now) {
    pull.at(ships.x[i], ships.y[i], gravity);
    double gx = gravity[0] * tuning.gravityShipFactor;
    double gy = gravity[1] * tuning.gravityShipFactor;
    ships.turnBySideThrusters(i, tuning);
    double thrust = abilities.thrustShare(i) * ships.acceleration(i, tuning);
    double side = ships.sidePush(i, tuning);
    double tx = StrictMath.cos(ships.heading[i]) * thrust - StrictMath.sin(ships.heading[i]) * side;
    double ty = StrictMath.sin(ships.heading[i]) * thrust + StrictMath.cos(ships.heading[i]) * side;
    // Velocity first, then position with the new velocity (FX_R04.02). Thrust and gravity are
    // added to the velocity; nothing ever overwrites it (FX_R02.02).
    velocity[0] = ships.vx[i] + gx * DT;
    velocity[1] = ships.vy[i] + gy * DT;
    push[0] = tx * DT;
    push[1] = ty * DT;
    abilities.brake(i, velocity, push);
    double pushX = push[0];
    double pushY = push[1];
    double escape = pushX == 0 && pushY == 0 ? 0 : bodies.escapeSpeedAt(ships.x[i], ships.y[i]);
    SpeedLimits.addThrust(velocity, pushX, pushY, escape, tuning, rules);
    SpeedLimits.fallBack(velocity, pull.moves(ships.x[i], ships.y[i]), tuning, rules);
    SpeedLimits.cap(velocity, tuning);
    mover.x = ships.x[i];
    mover.y = ships.y[i];
    mover.vx = velocity[0];
    mover.vy = velocity[1];
    // A ship's heading is its pilot's: no contact turns it.
    mover.spin = 0;
    mover.inertia = 0;
    double ax = gx + tx;
    double ay = gy + ty;
    final int slot = i;
    mover.move(
        ships.radius(i, tuning),
        StrictMath.sqrt(ax * ax + ay * ay) * DT,
        (body, index, x, y, nx, ny, speed) -> {
          happened.add(collided(now, SimEvent.Mover.SHIP, slot, body, index, x, y, speed));
          double material = body ? 1 : allWalls.get(index).material().damage();
          combat.impact(slot, body, material, speed, x, y, nx, ny, now, happened);
          if (!body) {
            // A ship that hits a wall that wears hard wears it (FX_R07.07).
            terrain.hit(mover.contactEdge, speed, now, happened);
          }
        });
    ships.x[i] = mover.x;
    ships.y[i] = mover.y;
    ships.vx[i] = mover.vx;
    ships.vy[i] = mover.vy;
    if (rules.deadlyWalls && touchedDeadlyWall()) {
      combat.destroy(i, -1, SimEvent.DamageCause.WALL, now, happened);
    }
    boolean touchedStar = mover.touchedBody != Mover.NONE && bodies.burning(mover.touchedBody);
    if (touchedStar) {
      // A star's surface destroys what touches it (FX_R07.03.02).
      combat.destroy(i, -1, SimEvent.DamageCause.STAR, now, happened);
    }
    if (mover.crushedBy != Mover.NONE) {
      if (!ships.crushed[i]) {
        happened.add(
            new SimEvent.Crushed(now, SimEvent.Mover.SHIP, i, bodies.defs[mover.crushedBy].id()));
      }
      // Caught with no room to be moved to: it is destroyed, by the body, and comes back as after
      // any loss (FX_R04.28). A ship protected after coming back is destroyed once it is not.
      combat.destroy(i, -1, SimEvent.DamageCause.BODY, now, happened);
    }
    ships.crushed[i] = mover.crushedBy != Mover.NONE;
    // Nothing lands on a deadly wall or a star, not even a ship protected after coming back: it
    // would sit there for good (docs/adr/0035).
    if (!ships.destroyed[i] && !(rules.deadlyWalls && touchedDeadlyWall()) && !touchedStar) {
      landing.landIfTouchingDownSoftly(i, mover, now, happened);
    }
    passages.follow(i, now, mover.touchedBody, ships, bodies, happened);
  }

  private void moveFreeBody(int i, long now) {
    if (free.anchored[i]) {
      // An anchored mine stays where it is laid (FX_R06.04.06).
      return;
    }
    pull.at(free.x[i], free.y[i], gravity);
    double ax = gravity[0] * tuning.gravityFreeBodyFactor;
    double ay = gravity[1] * tuning.gravityFreeBodyFactor;
    velocity[0] = free.vx[i] + ax * DT;
    velocity[1] = free.vy[i] + ay * DT;
    SpeedLimits.fallBack(velocity, pull.moves(free.x[i], free.y[i]), tuning, rules);
    SpeedLimits.cap(velocity, tuning);
    mover.x = free.x[i];
    mover.y = free.y[i];
    mover.vx = velocity[0];
    mover.vy = velocity[1];
    mover.spin = free.spin[i];
    mover.inertia = free.inertiaShare(i, tuning);
    final int index = i;
    mover.move(
        free.defs[i].radius(),
        StrictMath.sqrt(ax * ax + ay * ay) * DT,
        (body, surface, x, y, nx, ny, speed) -> {
          happened.add(collided(now, SimEvent.Mover.FREE_BODY, index, body, surface, x, y, speed));
          if (!body) {
            // So does a loose object, as hard (FX_R07.07).
            terrain.hit(mover.contactEdge, speed, now, happened);
          }
          if (free.kind[index] == FreeBodyState.Kind.CARGO) {
            // A cargo is knocked as a ship is, by its fragility (FX_R07.03.12).
            double over = speed - tuning.wallDamageThreshold;
            double material = body ? 1 : allWalls.get(surface).material().damage();
            if (over > 0) {
              looseCollisions.knock(index, over * tuning.wallDamageFactor * material);
            }
          }
        });
    if (mover.touchedWall || mover.touchedBody != Mover.NONE) {
      looseCollisions.touched(i, mover.touchedBody);
    }
    free.x[i] = mover.x;
    free.y[i] = mover.y;
    free.vx[i] = mover.vx;
    free.vy[i] = mover.vy;
    // It turns at the spin its contacts left it (FX_R04.25).
    free.spin[i] = FreeBodies.capped(mover.spin, tuning);
    free.angle[i] += free.spin[i] * DT;
    if (mover.crushedBy != Mover.NONE && !free.crushed[i]) {
      happened.add(
          new SimEvent.Crushed(
              now, SimEvent.Mover.FREE_BODY, i, bodies.defs[mover.crushedBy].id()));
    }
    free.crushed[i] = mover.crushedBy != Mover.NONE;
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
        body ? bodies.defs[surfaceIndex].id() : allWalls.get(surfaceIndex).id(),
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
    long hash = StateHash.START;
    hash = StateHash.mix(hash, tick);
    hash = StateHash.mix(hash, seed);
    // The tuning values decide what happens next, so they are part of the state.
    for (String name : Tuning.NAMES) {
      if (teamPlay.on || !Tuning.TEAM_NAMES.contains(name)) {
        // The team modes' values only in a match of a team mode: every other sums as before W8.
        hash = StateHash.mix(hash, Double.doubleToLongBits(tuning.get(name)));
      }
    }
    for (int i = 0; i < ships.count; i++) {
      hash = ships.hash(hash, i);
      hash = passages.hash(hash, i, bodies.count);
    }
    hash = feats.hash(hash);
    hash =
        pickups.hash(turrets.hash(race.hash(waves.hash(duel.hash(shots.hash(free.hash(hash)))))));
    // Nothing is added for a match without computer ships or waves: its sum is what it was.
    hash = enemyWaves.hash(computers.hash(hash));
    // Nor for a match that is no mission, nor a level without doors.
    hash = tethers.hash(resets.hash(doors.hash(mission.hash(hash))));
    // Nor for a match of no team mode (docs/adr/0081).
    hash = teamPlay.hash(hash);
    // Nor for a level without mother ships (docs/adr/0084).
    hash = motherShips.hash(hash);
    // Nor for a level without a wall that wears (docs/adr/0116).
    hash = terrain.hash(hash);
    hash = landing.hash(hash);
    // The rules decide what happens next, so in a match they are part of the state; the flight
    // lab's sum is what it was before matches came.
    return rules.lastStanding ? rules.hash(hash) : hash;
  }

  /** The read-only view. A separate object, so that it cannot be turned back into the world. */
  private final class View implements WorldView {

    @Override
    public long tick() {
      return tick;
    }

    @Override
    public double width() {
      return level.width();
    }

    @Override
    public double height() {
      return level.height();
    }

    @Override
    public int shipCount() {
      return ships.count;
    }

    @Override
    public ShipState ship(int slot) {
      return ships.state(slot, ships.radius(slot, tuning));
    }

    @Override
    public ShipStatus status(int slot) {
      return new ShipStatus(
          ships.hull[slot],
          ships.shield[slot],
          ships.energy[slot],
          ships.fuel[slot],
          ships.destroyed[slot],
          ships.team[slot],
          ships.lives[slot],
          ships.respawnIn[slot] * DT,
          ships.invulnerable[slot] * DT,
          ships.burst[slot] > 0,
          ships.braking[slot],
          ships.ability[slot],
          rounds(slot),
          ships.classes[slot] == null ? 0 : ships.mass(slot, tuning),
          ships.classes[slot] == null ? 0 : ships.acceleration(slot, tuning),
          ships.massFactor[slot],
          ships.sizeFactor[slot],
          ships.changeLeft[slot] * DT,
          ships.charge[slot] * DT,
          sectors(slot));
    }

    /** The parts of a ship's shield in directions, or none for a shield that is one whole. */
    private List<Double> sectors(int slot) {
      if (!ships.directional(slot)) {
        return List.of();
      }
      List<Double> parts = new ArrayList<>();
      for (double part : ships.sectors[slot]) {
        parts.add(part);
      }
      return parts;
    }

    @Override
    public MatchStatus match() {
      double left =
          rules.timeLimitSteps > 0 ? StrictMath.max(0, rules.timeLimitSteps - tick) * DT : -1;
      if (race.on) {
        return new MatchStatus(race.over, race.winner, left);
      }
      if (mission.on) {
        long limit = mission.limitSteps();
        return new MatchStatus(
            mission.over(),
            mission.winner(),
            limit > 0 ? StrictMath.max(0, limit - tick) * DT : -1);
      }
      if (teamPlay.on) {
        return new MatchStatus(teamPlay.over, teamPlay.winner, left);
      }
      return enemyWaves.on
          ? new MatchStatus(enemyWaves.over, enemyWaves.winner, left)
          : new MatchStatus(duel.over, duel.winner, left);
    }

    @Override
    public TeamStatus teams() {
      return teamPlay.status();
    }

    @Override
    public List<BaseDef> bases() {
      return teamPlay.bases();
    }

    @Override
    public MissionStatus mission() {
      return mission.status();
    }

    @Override
    public EnemyDef enemy(int slot) {
      if (slot < 0 || slot >= ships.count) {
        throw new IndexOutOfBoundsException("no slot " + slot + " of " + ships.count);
      }
      return computers.flying(slot);
    }

    @Override
    public WavesStatus waves() {
      return enemyWaves.status();
    }

    @Override
    public RaceStatus race(int slot) {
      return World.this.race.status(slot, tick);
    }

    @Override
    public List<GateDef> gates() {
      return level.gates();
    }

    @Override
    public List<PadDef> pads() {
      return level.pads();
    }

    @Override
    public int shotCount() {
      return shots.count;
    }

    @Override
    public ShotState shot(int index) {
      if (index < 0 || index >= shots.count) {
        throw new IndexOutOfBoundsException("no shot " + index + " of " + shots.count);
      }
      return shots.state(index);
    }

    @Override
    public int bodyCount() {
      return bodies.count;
    }

    @Override
    public BodyState body(int index) {
      BodyDef def = bodies.defs[index];
      return new BodyState(
          def.id(),
          bodies.x[index],
          bodies.y[index],
          bodies.vx[index],
          bodies.vy[index],
          def.radius(),
          def.surfaceGravity(),
          def.range(),
          bodies.heat(index),
          def.star() == null ? 0 : def.star().reach(),
          def.atmosphere() == null ? 0 : def.radius() + def.atmosphere().height(),
          def.atmosphere() == null ? 0 : def.atmosphere().drag());
    }

    @Override
    public int freeBodyCount() {
      return free.count;
    }

    @Override
    public FreeBodyState freeBody(int index) {
      return free.state(index);
    }

    @Override
    public List<PickupDef> pickups() {
      return World.this.pickups.left();
    }

    @Override
    public int turretCount() {
      return turrets.count();
    }

    @Override
    public TurretState turret(int index) {
      if (index < 0 || index >= turrets.count()) {
        throw new IndexOutOfBoundsException("no turret " + index + " of " + turrets.count());
      }
      return turrets.state(index);
    }

    @Override
    public List<MotherShipState> motherShips() {
      return motherShips.states();
    }

    @Override
    public List<TetherState> tethers() {
      return tethers.states();
    }

    @Override
    public int doorCount() {
      return doors.count;
    }

    @Override
    public DoorState door(int index) {
      if (index < 0 || index >= doors.count) {
        throw new IndexOutOfBoundsException("no door " + index + " of " + doors.count);
      }
      return doors.state(index);
    }

    @Override
    public int waveCount() {
      return waves.count();
    }

    @Override
    public WaveState wave(int index) {
      return waves.state(index);
    }

    @Override
    public List<WallDef> walls() {
      return fixedWalls;
    }

    @Override
    public List<WornWall> wornWalls() {
      if (worn == null || wornAt != walls.goneCount()) {
        worn = wornNow();
        wornAt = walls.goneCount();
      }
      return worn;
    }

    @Override
    public Vec2 gravityAt(double x, double y) {
      double[] at = new double[2];
      pull.at(x, y, at);
      return new Vec2(at[0], at[1]);
    }

    @Override
    public String placementProblem(double x, double y, double radius) {
      return sandbox.placementProblem(x, y, radius);
    }

    @Override
    public double pullFrom(int body, double x, double y) {
      double dx = bodies.x[body] - x;
      double dy = bodies.y[body] - y;
      return bodies.pullOf(body, StrictMath.sqrt(dx * dx + dy * dy));
    }

    @Override
    public double escapeSpeedAt(double x, double y) {
      return bodies.escapeSpeedAt(x, y);
    }

    @Override
    public PredictedPath predictPath(
        double x, double y, double velocityX, double velocityY, double seconds, int points) {
      return prediction.path(tick, x, y, velocityX, velocityY, seconds, points);
    }
  }
}
