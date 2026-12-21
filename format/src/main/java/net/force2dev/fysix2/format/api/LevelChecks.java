package net.force2dev.fysix2.format.api;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;

/**
 * Checks that a level is well formed: the things that are wrong whatever the game rules are.
 * Whether a level is playable (a start point inside a wall, gravity too strong to lift from) is
 * decided by the simulation, which knows the rules.
 */
public final class LevelChecks {

  /**
   * The widest and highest a field may be, in e: twice the largest shipped level. The simulation
   * keeps a grid over the field, and a larger one would not fit in memory.
   */
  private static final double MAX_SIZE = 200_000;

  /**
   * The largest number, either way, that a level may hold: ten times the largest shipped number.
   * Beyond it the simulation's squares and sums lose their meaning long before a double overflows
   * (a corner at 1e155 squares to infinity).
   */
  private static final double MAX_NUMBER = 1_000_000;

  /**
   * The smallest number, either way, other than zero, that a level may hold: a twenty-thousandth of
   * the smallest shipped number. A period or a mass of 5e-324 is a number, but dividing by it is
   * not (architecture review W5, round 3, D6). A tool that computes a level's numbers, such as the
   * editor's, rounds what lies closer to zero than this to zero.
   */
  public static final double SMALLEST_NUMBER = 1e-6;

  /** No body pulls farther than this; a larger number in a file is a mistake. */
  private static final double MAX_RANGE = 100_000;

  /** No level pulls harder than this in a fixed direction; a larger number is a mistake. */
  private static final double MAX_UNIFORM_GRAVITY = 1000;

  /** The simulation names the objects it makes itself with this prefix. */
  private static final String RESERVED_PREFIX = "nr-";

  /** The strongest drag a zone may have: nine tenths of the speed gone in a quarter second. */
  private static final double MAX_ZONE_DRAG = 10;

  /** The strongest pull or push a gravity point may have, in e/s², as the strongest bodies. */
  private static final double MAX_POINT_STRENGTH = 1000;

  /**
   * The strongest blast a container or a mine may have, in mass units times e/s: well above the
   * largest ship's explosion, which is 8,000 with the shipped tuning values.
   */
  private static final double MAX_BLAST = 20_000;

  /** The farthest a mine may sense a ship, in e. */
  private static final double MAX_TRIGGER = 1000;

  /** A pickup changes a ship's mass by at most four times either way (FX_R03.10). */
  private static final double MIN_MASS_CHANGE = 0.25;

  private static final double MAX_MASS_CHANGE = 4;

  /** A pickup changes a ship's size by at most twice either way (FX_R03.10). */
  private static final double MIN_SIZE_CHANGE = 0.5;

  private static final double MAX_SIZE_CHANGE = 2;

  /**
   * The walls the game puts round a field whose edge is a wall are named with this prefix, which a
   * level's own walls may not use (FX_R07.05).
   */
  public static final String EDGE_WALL_PREFIX = "kant-";

  private LevelChecks() {}

  /**
   * Rejects a malformed level. A level made in memory, unlike one read from a file, can hold null
   * in a field; every field but those that may be null ({@link Formats}) is then named, as {@code
   * name: must be given}, and none makes the check throw.
   *
   * @param level the level to check
   * @param source name used in the error message
   * @return the same level
   * @throws FormatException naming the first problem found
   */
  public static LevelDef structure(LevelDef level, String source) {
    if (!(level.width() > 0) || !(level.height() > 0)) {
      throw new FormatException(source, "width, height: the playing field must have a size");
    }
    require(
        level.width() <= MAX_SIZE && level.height() <= MAX_SIZE,
        source,
        "width, height: at most " + (long) MAX_SIZE + " e each");
    Point pull = level.uniformGravity();
    require(
        Double.isFinite(pull.x())
            && Double.isFinite(pull.y())
            && StrictMath.hypot(pull.x(), pull.y()) <= MAX_UNIFORM_GRAVITY,
        source,
        "uniformGravity: must not exceed " + (long) MAX_UNIFORM_GRAVITY + " e/s²");
    // A level made in memory may hold null where a file may not; the value lists take no null
    // (architecture review W6, round 2, D3).
    require(level.name() != null, source, "name: must be given");
    require(oneOf(level.edge(), LevelDef.EDGES), source, "edge: must be one of " + LevelDef.EDGES);
    require(oneOf(level.fuel(), LevelDef.FUELS), source, "fuel: must be one of " + LevelDef.FUELS);
    require(
        oneOf(level.gravityRole(), LevelDef.ROLES),
        source,
        "gravityRole: must be one of " + LevelDef.ROLES);
    require(
        oneOf(level.music(), LevelDef.MUSIC), source, "music: must be one of " + LevelDef.MUSIC);
    require(
        Double.isFinite(level.dust()) && level.dust() >= 0 && level.dust() <= LevelDef.MOST_DUST,
        source,
        "dust: must be 0 to " + (long) LevelDef.MOST_DUST + " grains per square of 1000 e");
    require(
        Double.isFinite(level.drag()) && level.drag() >= 0 && level.drag() < 1,
        source,
        "drag: must be at least 0 and below 1 per second");
    require(!level.modes().isEmpty(), source, "modes: at least one");
    for (String mode : level.modes()) {
      require(
          LevelDef.MODES.contains(mode),
          source,
          "modes: '" + mode + "' is not one of " + LevelDef.MODES);
    }
    require(
        level.minView() > 0 && level.minView() <= level.maxView(),
        source,
        "minView, maxView: the closest view must be positive and no farther than the farthest");
    require(level.description() != null, source, "description: must be given");
    require(level.builder() != null, source, "builder: must be given");
    List<String> ids = new ArrayList<>();
    for (WallDef wall : level.walls()) {
      unique(ids, wall.id(), "walls", source);
      require(
          !wall.id().startsWith(EDGE_WALL_PREFIX),
          source,
          "walls["
              + wall.id()
              + "].id: names beginning with '"
              + EDGE_WALL_PREFIX
              + "' are kept for the walls round the field");
      if (wall.points().size() < 3) {
        throw new FormatException(source, "walls[" + wall.id() + "].points: at least three");
      }
      WallDef.Material material = wall.material();
      String where = "walls[" + wall.id() + "].material.";
      require(finite(material.bounce()), source, where + "bounce: must not be negative");
      require(finite(material.friction()), source, where + "friction: must not be negative");
      require(finite(material.damage()), source, where + "damage: must not be negative");
      require(finite(material.toughness()), source, where + "toughness: must not be negative");
    }
    for (GravityPointDef point : level.gravityPoints()) {
      unique(ids, point.id(), "gravityPoints", source);
      String where = "gravityPoints[" + point.id() + "].";
      require(point.coreRadius() > 0, source, where + "coreRadius: must be positive");
      require(
          Double.isFinite(point.strength())
              && StrictMath.abs(point.strength()) <= MAX_POINT_STRENGTH,
          source,
          where + "strength: must be within " + (long) MAX_POINT_STRENGTH + " e/s² either way");
      require(
          point.range() > point.coreRadius() && point.range() <= MAX_RANGE,
          source,
          where + "range: must be beyond the core and not exceed " + (long) MAX_RANGE);
    }
    for (PadDef pad : level.pads()) {
      unique(ids, pad.id(), "pads", source);
      String where = "pads[" + pad.id() + "].";
      require(pad.width() > 0, source, where + "width: must be positive");
      require(pad.team() >= -1, source, where + "team: a team, or -1 for every team");
      for (String service : pad.services()) {
        require(
            PadDef.SERVICES.contains(service),
            source,
            where + "services: '" + service + "' is not one of " + PadDef.SERVICES);
      }
    }
    for (ZoneDef zone : level.zones()) {
      unique(ids, zone.id(), "zones", source);
      String where = "zones[" + zone.id() + "].";
      require(zone.points().size() >= 3, source, where + "points: at least three");
      require(zone.gravity() != null, source, where + "gravity: must be given; (0, 0) for none");
      require(zone.current() != null, source, where + "current: must be given; (0, 0) for none");
      require(
          Double.isFinite(zone.gravity().x())
              && Double.isFinite(zone.gravity().y())
              && StrictMath.hypot(zone.gravity().x(), zone.gravity().y()) <= MAX_UNIFORM_GRAVITY,
          source,
          where + "gravity: must not exceed " + (long) MAX_UNIFORM_GRAVITY + " e/s²");
      require(
          Double.isFinite(zone.drag()) && zone.drag() >= 0 && zone.drag() <= MAX_ZONE_DRAG,
          source,
          where + "drag: must be 0 to " + (long) MAX_ZONE_DRAG + " per second");
      boolean flows = zone.current().x() != 0 || zone.current().y() != 0;
      require(
          !flows || zone.drag() > 0,
          source,
          where + "current: a current carries things through the zone's drag, which is 0");
      require(
          Double.isFinite(zone.damage()) && zone.damage() >= 0,
          source,
          where + "damage: must not be negative");
    }
    List<Integer> numbers = new ArrayList<>();
    for (GateDef gate : level.gates()) {
      unique(ids, gate.id(), "gates", source);
      String where = "gates[" + gate.id() + "].";
      require(gate.number() >= 1, source, where + "number: from 1");
      require(!numbers.contains(gate.number()), source, where + "number: used twice");
      numbers.add(gate.number());
      require(gate.width() > 0, source, where + "width: must be positive");
    }
    require(
        !level.modes().contains("race") || !level.gates().isEmpty(),
        source,
        "gates: a level for races needs at least one");
    List<String> bodyIds = new ArrayList<>();
    for (BodyDef body : level.bodies()) {
      unique(ids, body.id(), "bodies", source);
      bodyIds.add(body.id());
      String where = "bodies[" + body.id() + "].";
      require(body.radius() > 0, source, where + "radius: must be positive");
      require(body.surfaceGravity() >= 0, source, where + "surfaceGravity: must not be negative");
      require(
          body.falloff() >= 0 && body.falloff() <= 3, source, where + "falloff: must be 0 to 3");
      require(body.range() > body.radius(), source, where + "range: must be beyond the surface");
      require(
          body.range() <= MAX_RANGE, source, where + "range: must not exceed " + (long) MAX_RANGE);
      require(
          body.slingBonus() >= 0 && body.slingBonus() <= 0.5,
          source,
          where + "slingBonus: must be 0 to 0.5");
      StarDef star = body.star();
      if (star != null) {
        require(
            Double.isFinite(star.heat()) && star.heat() > 0,
            source,
            where + "star.heat: must be positive");
        require(
            star.reach() > body.radius() && star.reach() <= MAX_RANGE,
            source,
            where + "star.reach: must be beyond the surface and not exceed " + (long) MAX_RANGE);
      }
      AtmosphereDef air = body.atmosphere();
      if (air != null) {
        require(
            Double.isFinite(air.height())
                && air.height() > 0
                && body.radius() + air.height() <= MAX_RANGE,
            source,
            where
                + "atmosphere.height: must be positive, and the shell's top not beyond "
                + (long) MAX_RANGE);
        require(
            Double.isFinite(air.drag()) && air.drag() > 0 && air.drag() <= MAX_ZONE_DRAG,
            source,
            where + "atmosphere.drag: must be above 0 and at most " + (long) MAX_ZONE_DRAG);
      }
    }
    for (BodyDef body : level.bodies()) {
      OrbitDef orbit = body.orbit();
      if (orbit == null) {
        continue;
      }
      String where = "bodies[" + body.id() + "].orbit.";
      require(orbit.radius() > 0, source, where + "radius: must be positive");
      require(orbit.periodSeconds() != 0, source, where + "periodSeconds: must not be zero");
      if (orbit.around() != null) {
        require(
            bodyIds.contains(orbit.around()),
            source,
            where + "around: no body named '" + orbit.around() + "'");
        requireNoCycle(level, body, source);
      }
    }
    for (FreeBodyDef free : level.freeBodies()) {
      unique(ids, free.id(), "freeBodies", source);
      require(
          !free.id().startsWith(RESERVED_PREFIX),
          source,
          "freeBodies["
              + free.id()
              + "].id: names beginning with '"
              + RESERVED_PREFIX
              + "' are kept for objects made while the game runs");
      String where = "freeBodies[" + free.id() + "].";
      require(free.radius() > 0, source, where + "radius: must be positive");
      require(free.mass() > 0, source, where + "mass: must be positive");
      require(
          Double.isFinite(free.hull()) && free.hull() >= 0,
          source,
          where + "hull: must not be negative; 0 for an object that cannot be destroyed");
      require(
          free.shape().isEmpty() || free.shape().size() >= 3,
          source,
          where + "shape: empty for a round object, or at least three points");
    }
    objects(level, ids, source);
    computerShips(level, ids, source);
    motherShips(level, ids, source);
    doors(level, ids, source);
    for (CargoDef cargo : level.cargo()) {
      unique(ids, cargo.id(), "cargo", source);
      notReserved(cargo.id(), "cargo", source);
      String where = "cargo[" + cargo.id() + "].";
      require(cargo.radius() > 0, source, where + "radius: must be positive");
      require(cargo.mass() > 0, source, where + "mass: must be positive");
      require(
          Double.isFinite(cargo.fragility()) && cargo.fragility() >= 0,
          source,
          where + "fragility: must not be negative; 0 for a cargo that cannot be hurt");
    }
    decor(level, ids, source);
    wormholes(level, ids, source);
    require(!level.spawns().isEmpty(), source, "spawns: a level needs at least one start point");
    // Last, so that a field's own check names it first where it has one.
    finite(level, "", source);
    // After the numbers: whether a flag stands in its base asks where both are.
    teamObjects(level, ids, source);
    return level;
  }

  /** The most teams a match has: sixteen players each alone (FX_R09.01.05). */
  public static final int MAX_TEAMS = 16;

  /**
   * Checks the team modes' objects of level format 8 (FX_R07.03.13, FX_R09.01.05–.09,
   * docs/adr/0081) and the teams of the start points. Each object is for its mode, and a level for
   * a mode holds what the mode needs: in Erövra flaggan a flag of team 0 and one of team 1, each
   * standing in a base of its team; in Boll one ball and a goal of each team; in Samlarkamp a
   * crystal and a base; in Håll zonen a zone to hold. A level that holds an object its modes do not
   * use is refused, so that every field has an effect (FX_R07.04).
   */
  private static void teamObjects(LevelDef level, List<String> ids, String source) {
    boolean teamMode = false;
    for (String mode : level.modes()) {
      teamMode |= LevelDef.TEAM_MODES.contains(mode);
    }
    for (int i = 0; i < level.spawns().size(); i++) {
      int team = level.spawns().get(i).team();
      require(
          team >= SpawnDef.ANY_TEAM && team < MAX_TEAMS,
          source,
          "spawns[" + i + "].team: -1 for every team, or a team from 0 to " + (MAX_TEAMS - 1));
      require(
          team == SpawnDef.ANY_TEAM || teamMode,
          source,
          "spawns[" + i + "].team: a start point has a team only on a level for a team mode");
    }
    for (FlagDef flag : level.flags()) {
      unique(ids, flag.id(), "flags", source);
      notReserved(flag.id(), "flags", source);
      String where = "flags[" + flag.id() + "].";
      require(flag.radius() > 0, source, where + "radius: must be positive");
      require(flag.mass() > 0, source, where + "mass: must be positive");
      require(flag.team() == 0 || flag.team() == 1, source, where + "team: 0 or 1");
    }
    for (BallDef ball : level.balls()) {
      unique(ids, ball.id(), "balls", source);
      notReserved(ball.id(), "balls", source);
      String where = "balls[" + ball.id() + "].";
      require(ball.radius() > 0, source, where + "radius: must be positive");
      require(ball.mass() > 0, source, where + "mass: must be positive");
    }
    for (CrystalDef crystal : level.crystals()) {
      unique(ids, crystal.id(), "crystals", source);
      notReserved(crystal.id(), "crystals", source);
      String where = "crystals[" + crystal.id() + "].";
      require(crystal.radius() > 0, source, where + "radius: must be positive");
      require(crystal.mass() > 0, source, where + "mass: must be positive");
    }
    for (BaseDef base : level.bases()) {
      unique(ids, base.id(), "bases", source);
      String where = "bases[" + base.id() + "].";
      require(base.radius() > 0, source, where + "radius: must be positive");
      require(
          base.team() >= BaseDef.ANY_TEAM && base.team() < MAX_TEAMS,
          source,
          where + "team: -1 for every team, or a team from 0 to " + (MAX_TEAMS - 1));
    }
    List<String> bodyIds = new ArrayList<>();
    for (BodyDef body : level.bodies()) {
      bodyIds.add(body.id());
    }
    for (HoldZoneDef zone : level.holdZones()) {
      unique(ids, zone.id(), "holdZones", source);
      String where = "holdZones[" + zone.id() + "].";
      require(
          zone.body() != null && (zone.body().isEmpty() || bodyIds.contains(zone.body())),
          source,
          where + "body: empty, or a body of the level");
      require(zone.inner() >= 0, source, where + "inner: must not be negative");
      require(zone.outer() > zone.inner(), source, where + "outer: must be beyond inner");
    }
    boolean flag = level.modes().contains(LevelDef.MODE_FLAG);
    boolean ball = level.modes().contains(LevelDef.MODE_BALL);
    boolean collect = level.modes().contains(LevelDef.MODE_COLLECT);
    boolean hold = level.modes().contains(LevelDef.MODE_HOLD);
    require(flag || level.flags().isEmpty(), source, "flags: the level is not for the mode 'flag'");
    require(ball || level.balls().isEmpty(), source, "balls: the level is not for the mode 'ball'");
    require(
        collect || level.crystals().isEmpty(),
        source,
        "crystals: the level is not for the mode 'collect'");
    require(
        hold || level.holdZones().isEmpty(),
        source,
        "holdZones: the level is not for the mode 'hold'");
    require(
        flag || ball || collect || level.bases().isEmpty(),
        source,
        "bases: the level is for none of the modes 'flag', 'collect' and 'ball'");
    if (flag || ball) {
      for (int team = 0; team < 2; team++) {
        require(
            hasBase(level, team),
            source,
            "bases: a level for the modes 'flag' and 'ball' needs a base of team " + team);
      }
    }
    if (flag) {
      for (int team = 0; team < 2; team++) {
        int flags = 0;
        for (FlagDef f : level.flags()) {
          if (f.team() == team) {
            flags++;
            require(
                inBase(level, f.x(), f.y(), team),
                source,
                "flags[" + f.id() + "]: must stand in a base of its team");
          }
        }
        require(
            flags == 1,
            source,
            "flags: a level for the mode 'flag' needs one flag of team " + team + ", not " + flags);
      }
    }
    if (ball) {
      require(
          level.balls().size() == 1,
          source,
          "balls: a level for the mode 'ball' needs one ball, not " + level.balls().size());
    }
    if (collect) {
      require(
          !level.crystals().isEmpty(),
          source,
          "crystals: a level for the mode 'collect' needs at least one");
      require(!level.bases().isEmpty(), source, "bases: a level for the mode 'collect' needs one");
    }
    if (hold) {
      require(
          !level.holdZones().isEmpty(),
          source,
          "holdZones: a level for the mode 'hold' needs at least one");
    }
  }

  /** Tells whether a level has a base of a team, not counting a base of every team. */
  private static boolean hasBase(LevelDef level, int team) {
    for (BaseDef base : level.bases()) {
      if (base.team() == team) {
        return true;
      }
    }
    return false;
  }

  /** Tells whether a place lies in a base of a team, not counting a base of every team. */
  private static boolean inBase(LevelDef level, double x, double y, int team) {
    for (BaseDef base : level.bases()) {
      if (base.team() == team && StrictMath.hypot(x - base.x(), y - base.y()) <= base.radius()) {
        return true;
      }
    }
    return false;
  }

  /** Checks the turrets, pickups, containers and mines of W6 (FX_R07.03, FX_R06.04.06). */
  private static void objects(LevelDef level, List<String> ids, String source) {
    for (TurretDef turret : level.turrets()) {
      unique(ids, turret.id(), "turrets", source);
      notReserved(turret.id(), "turrets", source);
      String where = "turrets[" + turret.id() + "].";
      require(turret.team() >= -1, source, where + "team: a team, or -1 to aim at every ship");
      require(
          turret.weapon() != null && !turret.weapon().isBlank(),
          source,
          where + "weapon: must name the weapon it fires");
      require(
          Double.isFinite(turret.directionDegrees()),
          source,
          where + "directionDegrees: must be a number");
      require(
          turret.fieldOfViewDegrees() > 0 && turret.fieldOfViewDegrees() <= 360,
          source,
          where + "fieldOfViewDegrees: must be above 0 and at most 360");
      require(
          Double.isFinite(turret.turnRate()) && turret.turnRate() > 0,
          source,
          where + "turnRate: must be positive");
      require(
          Double.isFinite(turret.hull()) && turret.hull() >= 0,
          source,
          where + "hull: must not be negative; 0 for a turret that cannot be destroyed");
    }
    for (PickupDef pickup : level.pickups()) {
      unique(ids, pickup.id(), "pickups", source);
      String where = "pickups[" + pickup.id() + "].";
      require(finite(pickup.fuel()), source, where + "fuel: must not be negative");
      require(finite(pickup.energy()), source, where + "energy: must not be negative");
      require(pickup.rounds() >= 0, source, where + "rounds: must not be negative");
      require(pickup.weapon() != null, source, where + "weapon: must be given, maybe empty");
      require(
          (pickup.rounds() > 0) != pickup.weapon().isBlank(),
          source,
          where
              + (pickup.rounds() > 0
                  ? "weapon: must name the weapon whose rounds it gives"
                  : "weapon: names a weapon, but the pickup gives no rounds of it"));
      require(
          pickup.mass() >= MIN_MASS_CHANGE && pickup.mass() <= MAX_MASS_CHANGE,
          source,
          where + "mass: must be " + MIN_MASS_CHANGE + " to " + MAX_MASS_CHANGE + "; 1 for none");
      require(
          pickup.size() >= MIN_SIZE_CHANGE && pickup.size() <= MAX_SIZE_CHANGE,
          source,
          where + "size: must be " + MIN_SIZE_CHANGE + " to " + MAX_SIZE_CHANGE + "; 1 for none");
      require(
          pickup.fuel() > 0
              || pickup.energy() > 0
              || pickup.rounds() > 0
              || pickup.mass() != 1
              || pickup.size() != 1,
          source,
          where
              + "a pickup must give something: fuel, energy, rounds, or a change of mass or size");
    }
    for (ContainerDef container : level.containers()) {
      unique(ids, container.id(), "containers", source);
      notReserved(container.id(), "containers", source);
      String where = "containers[" + container.id() + "].";
      require(container.radius() > 0, source, where + "radius: must be positive");
      require(container.mass() > 0, source, where + "mass: must be positive");
      require(
          Double.isFinite(container.hull()) && container.hull() > 0,
          source,
          where + "hull: must be positive");
      blast(container.strength(), where, source);
    }
    for (MineDef mine : level.mines()) {
      unique(ids, mine.id(), "mines", source);
      notReserved(mine.id(), "mines", source);
      String where = "mines[" + mine.id() + "].";
      require(mine.team() >= -1, source, where + "team: a team, or -1 to go off for every ship");
      require(
          mine.trigger() > 0 && mine.trigger() <= MAX_TRIGGER,
          source,
          where + "trigger: must be above 0 and at most " + (long) MAX_TRIGGER);
      blast(mine.strength(), where, source);
    }
  }

  /**
   * Checks the form of the ships the computer flies, the paths they follow and the waves that send
   * them in (FX_R12.06, FX_R12.07, FX_R09.01.04). Whether what a ship or a wave names is there, and
   * fits its behaviour, is the simulation's check, so that the editor can hold a level whose ships
   * are not yet given all they name.
   */
  private static void computerShips(LevelDef level, List<String> ids, String source) {
    for (PathDef path : level.paths()) {
      unique(ids, path.id(), "paths", source);
      require(path.points().size() >= 2, source, "paths[" + path.id() + "].points: at least two");
    }
    for (EnemyDef enemy : level.enemies()) {
      unique(ids, enemy.id(), "enemies", source);
      String where = "enemies[" + enemy.id() + "].";
      require(
          enemy.ship() != null && !enemy.ship().isBlank(),
          source,
          where + "ship: must name the ship class it flies");
      require(enemy.team() >= 0, source, where + "team: a team, 0 or more");
      require(
          enemy.behaviour() != null && EnemyDef.BEHAVIOURS.contains(enemy.behaviour()),
          source,
          where + "behaviour: must be one of " + EnemyDef.BEHAVIOURS);
      require(
          enemy.path() != null
              && enemy.zone() != null
              && enemy.escort() != null
              && enemy.group() != null,
          source,
          where + "path, zone, escort, group: must be given, maybe empty");
    }
    boolean forWaves = level.modes().contains(LevelDef.MODE_WAVES);
    require(
        !forWaves || !level.waves().isEmpty(),
        source,
        "waves: a level for the mode waves needs at least one");
    require(
        forWaves || level.waves().isEmpty(),
        source,
        "waves: only a level for the mode waves sends waves");
    for (int w = 0; w < level.waves().size(); w++) {
      WaveDef wave = level.waves().get(w);
      String where = "waves[" + w + "].";
      require(!wave.groups().isEmpty(), source, where + "groups: at least one");
      require(
          wave.pause() >= 0 && wave.pause() <= MAX_PAUSE,
          source,
          where + "pause: 0 to " + (long) MAX_PAUSE + " s");
    }
  }

  /**
   * Checks the mother ships (FX_R07.03.17, docs/adr/0084): a name, a class named, a team, and one
   * of the behaviours, with a path given, maybe empty. Whether the class is one with parts, the
   * path is there, and the ship fits where it starts is the simulation's check, as for a computer
   * ship, so that the editor can hold a level whose mother ship has no path yet.
   */
  private static void motherShips(LevelDef level, List<String> ids, String source) {
    for (MotherShipDef mother : level.motherShips()) {
      unique(ids, mother.id(), "motherShips", source);
      notReserved(mother.id(), "motherShips", source);
      String where = "motherShips[" + mother.id() + "].";
      require(
          mother.ship() != null && !mother.ship().isBlank(),
          source,
          where + "ship: must name the ship class it is");
      require(mother.team() >= 0, source, where + "team: a team, 0 or more");
      require(
          mother.behaviour() != null && MotherShipDef.BEHAVIOURS.contains(mother.behaviour()),
          source,
          where + "behaviour: must be one of " + MotherShipDef.BEHAVIOURS);
      require(mother.path() != null, source, where + "path: must be given, maybe empty");
    }
  }

  /**
   * Checks the level's decor (FX_R07.03.18, FX_R07.11, docs/adr/0106): a layer and a colour the
   * format names, a parallax of at least 0 and less than 1, a strength above 0 and at most {@link
   * DecorDef#MOST_STRENGTH}, and two points or more. Its name is unique among the level's objects.
   */
  private static void decor(LevelDef level, List<String> ids, String source) {
    for (DecorDef decor : level.decor()) {
      unique(ids, decor.id(), "decor", source);
      String where = "decor[" + decor.id() + "].";
      require(
          oneOf(decor.layer(), DecorDef.LAYERS),
          source,
          where + "layer: must be one of " + DecorDef.LAYERS);
      require(
          Double.isFinite(decor.parallax()) && decor.parallax() >= 0 && decor.parallax() < 1,
          source,
          where + "parallax: at least 0 and less than 1");
      require(
          oneOf(decor.colour(), DecorDef.COLOURS),
          source,
          where + "colour: must be one of " + DecorDef.COLOURS);
      require(
          Double.isFinite(decor.strength())
              && decor.strength() > 0
              && decor.strength() <= DecorDef.MOST_STRENGTH,
          source,
          where + "strength: above 0 and at most " + DecorDef.MOST_STRENGTH);
      require(decor.points().size() >= 2, source, where + "points: at least two");
    }
  }

  /**
   * Checks the wormholes (FX_R07.03.15, docs/adr/0115): each mouth a circle with a name of its own
   * and a pair, which may be empty while the level is built. Whether the pair is another mouth that
   * names it back, and whether a mouth lies clear of the walls, is the simulation's check.
   */
  private static void wormholes(LevelDef level, List<String> ids, String source) {
    for (WormholeDef mouth : level.wormholes()) {
      unique(ids, mouth.id(), "wormholes", source);
      String where = "wormholes[" + mouth.id() + "].";
      require(mouth.radius() > 0, source, where + "radius: must be positive");
      // Whether its pair is a mouth that names it back is the simulation's check, as for every
      // name of another object: a level being built may hold a mouth not yet paired.
      require(mouth.pair() != null, source, where + "pair: must be given");
    }
  }

  /**
   * Checks the doors (FX_R07.03.06): a slab of some length and width, that opens and closes at a
   * speed. Whether it lies in the field is the simulation's check, as for every object.
   */
  private static void doors(LevelDef level, List<String> ids, String source) {
    for (DoorDef door : level.doors()) {
      unique(ids, door.id(), "doors", source);
      notReserved(door.id(), "doors", source);
      String where = "doors[" + door.id() + "].";
      require(
          door.x() != door.toX() || door.y() != door.toY(),
          source,
          where + "toX, toY: the far end must be away from the frame end");
      require(
          Double.isFinite(door.width()) && door.width() > 0 && door.width() <= MAX_DOOR_WIDTH,
          source,
          where + "width: must be above 0 and at most " + (long) MAX_DOOR_WIDTH + " e");
      require(
          Double.isFinite(door.speed()) && door.speed() > 0,
          source,
          where + "speed: must be positive");
    }
  }

  /**
   * The thickest a door may be, in e: a slab, not a field. The simulation lists a door in every
   * cell of its grid it covers, so a door as thick as the field would fill it.
   */
  private static final double MAX_DOOR_WIDTH = 1000;

  /** The longest pause before a wave, in seconds. */
  private static final double MAX_PAUSE = 600;

  private static void blast(double strength, String where, String source) {
    require(
        strength > 0 && strength <= MAX_BLAST,
        source,
        where + "strength: must be above 0 and at most " + (long) MAX_BLAST);
  }

  /** The simulation makes loose objects of turrets, containers and mines, and names its own. */
  private static void notReserved(String id, String list, String source) {
    require(
        !id.startsWith(RESERVED_PREFIX),
        source,
        list
            + "["
            + id
            + "].id: names beginning with '"
            + RESERVED_PREFIX
            + "' are kept for objects made while the game runs");
  }

  private static void requireNoCycle(LevelDef level, BodyDef start, String source) {
    BodyDef current = start;
    for (int steps = 0; steps <= level.bodies().size(); steps++) {
      if (current.orbit() == null || current.orbit().around() == null) {
        return;
      }
      String parent = current.orbit().around();
      current =
          level.bodies().stream().filter(b -> b.id().equals(parent)).findFirst().orElseThrow();
    }
    throw new FormatException(
        source, "bodies[" + start.id() + "].orbit.around: the bodies circle each other");
  }

  /** Whether a text is one of a list's values; a null is none of them. */
  private static boolean oneOf(String value, List<String> values) {
    return value != null && values.contains(value);
  }

  private static void unique(List<String> seen, String id, String list, String source) {
    require(id != null && !id.isBlank(), source, list + ": every entry needs an id");
    require(!seen.contains(id), source, list + "[" + id + "].id: used more than once");
    seen.add(id);
  }

  private static void require(boolean ok, String source, String problem) {
    if (!ok) {
      throw new FormatException(source, problem);
    }
  }

  /**
   * Every number of the level must be a number, no larger than {@link #MAX_NUMBER} either way, and
   * zero or no smaller than {@link #SMALLEST_NUMBER} either way. A file cannot hold a number that
   * is no number (its reader refuses it), but a level made in memory, by the editor or a test, can.
   */
  private static void finite(Object value, String where, String source) {
    if (value instanceof Double number) {
      require(Double.isFinite(number), source, where + ": must be a number, not " + number);
      require(
          StrictMath.abs(number) <= MAX_NUMBER,
          source,
          where + ": must be within " + (long) MAX_NUMBER + " either way");
      require(
          number == 0 || StrictMath.abs(number) >= SMALLEST_NUMBER,
          source,
          where + ": must be 0, or at least 0.000001 either way");
    } else if (value instanceof Integer whole) {
      require(
          StrictMath.abs((long) whole) <= MAX_NUMBER,
          source,
          where + ": must be within " + (long) MAX_NUMBER + " either way");
    } else if (value instanceof Record record) {
      for (RecordComponent component : record.getClass().getRecordComponents()) {
        Object inner;
        try {
          inner = component.getAccessor().invoke(record);
        } catch (ReflectiveOperationException e) {
          throw new IllegalStateException("a field of the level cannot be read", e);
        }
        finite(
            inner,
            where.isEmpty() ? component.getName() : where + "." + component.getName(),
            source);
      }
    } else if (value instanceof List<?> list) {
      for (int i = 0; i < list.size(); i++) {
        Object item = list.get(i);
        String id = item instanceof Record record ? idOf(record) : null;
        finite(item, where + "[" + (id != null ? id : String.valueOf(i)) + "]", source);
      }
    }
  }

  /** A record's id, by which the checks name an entry of a list; null for one without. */
  private static String idOf(Record record) {
    for (RecordComponent component : record.getClass().getRecordComponents()) {
      if (component.getName().equals("id") && component.getType() == String.class) {
        try {
          return (String) component.getAccessor().invoke(record);
        } catch (ReflectiveOperationException e) {
          throw new IllegalStateException("a level's id cannot be read", e);
        }
      }
    }
    return null;
  }

  /** A factor that is a number and not negative. */
  private static boolean finite(double factor) {
    return Double.isFinite(factor) && factor >= 0;
  }
}
