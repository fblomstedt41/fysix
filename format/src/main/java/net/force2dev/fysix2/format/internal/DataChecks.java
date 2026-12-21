package net.force2dev.fysix2.format.internal;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.force2dev.fysix2.format.api.BeamDef;
import net.force2dev.fysix2.format.api.BlockDef;
import net.force2dev.fysix2.format.api.BotsDef;
import net.force2dev.fysix2.format.api.CampaignDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.HomingDef;
import net.force2dev.fysix2.format.api.LaidMineDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.LooksDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.MotherDef;
import net.force2dev.fysix2.format.api.MusicDef;
import net.force2dev.fysix2.format.api.PartDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ProfilesDef;
import net.force2dev.fysix2.format.api.ProgressDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SideThrustersDef;
import net.force2dev.fysix2.format.api.SoundDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.SpreadDef;
import net.force2dev.fysix2.format.api.TextsDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;

/** Rejects ship classes, weapons and rule sets whose values the game has no meaning for. */
public final class DataChecks {

  private DataChecks() {}

  private static void require(boolean ok, String source, String problem) {
    if (!ok) {
      throw new FormatException(source, problem);
    }
  }

  private static boolean positive(double value) {
    return value > 0 && Double.isFinite(value);
  }

  private static boolean notNegative(double value) {
    return value >= 0 && Double.isFinite(value);
  }

  /**
   * Checks a ship class.
   *
   * @param ship the class
   * @param source name used in the error message
   * @return the same class
   * @throws FormatException naming the first value that is wrong
   */
  public static ShipDef ship(ShipDef ship, String source) {
    require(ship.shape().size() >= 3, source, "shape: a ship outline needs at least three points");
    require(positive(ship.radius()), source, "radius: must be positive");
    require(positive(ship.mass()), source, "mass: must be positive");
    require(notNegative(ship.engineForce()), source, "engineForce: must not be negative");
    require(notNegative(ship.turnRate()), source, "turnRate: must not be negative");
    require(positive(ship.hull()), source, "hull: must be positive");
    require(notNegative(ship.shield()), source, "shield: must not be negative");
    require(notNegative(ship.shieldDelay()), source, "shieldDelay: must not be negative");
    require(notNegative(ship.shieldRate()), source, "shieldRate: must not be negative");
    require(notNegative(ship.energy()), source, "energy: must not be negative");
    require(notNegative(ship.energyRate()), source, "energyRate: must not be negative");
    require(notNegative(ship.fuel()), source, "fuel: must not be negative");
    require(notNegative(ship.fuelMass()), source, "fuelMass: must not be negative");
    bounds(ship, source);
    for (String weapon : ship.weapons()) {
      require(weapon != null && !weapon.isBlank(), source, "weapons: an empty name");
    }
    for (Map.Entry<String, Double> item : ship.equipment().entrySet()) {
      require(
          ShipDef.EQUIPMENT.contains(item.getKey()),
          source,
          "equipment: '" + item.getKey() + "' is not one of " + ShipDef.EQUIPMENT);
      require(
          item.getValue() != null && notNegative(item.getValue()),
          source,
          "equipment." + item.getKey() + ": the mass must not be negative");
      atMost(item.getValue(), ShipDef.MOST_EQUIPMENT_MASS, source, "equipment." + item.getKey());
    }
    for (Map.Entry<String, Integer> magazine : ship.magazines().entrySet()) {
      require(
          ship.weapons().contains(magazine.getKey()),
          source,
          "magazines: '" + magazine.getKey() + "' is not one of the ship's weapons");
      require(
          magazine.getValue() != null && magazine.getValue() >= 1 && magazine.getValue() <= 1000,
          source,
          "magazines." + magazine.getKey() + ": 1 to 1000 rounds");
    }
    if (ship.mother() != null) {
      mother(ship, source);
    }
    if (ship.sideThrusters() != null) {
      sideThrusters(ship, source);
    }
    shape(ship, source);
    return ship;
  }

  /**
   * Checks a class's values against their bounds on {@link ShipDef} (docs/adr/0118, addendum of the
   * W9b gate), each by name, so that no class, an own one above all, is far outside the game's: its
   * engine's jet, whose length and push follow the engine's force, reaches no farther and pushes no
   * harder than the bound lets it.
   */
  private static void bounds(ShipDef ship, String source) {
    require(
        ship.radius() >= ShipDef.LEAST_RADIUS,
        source,
        "radius: at least " + ShipDef.LEAST_RADIUS + " e, not " + ship.radius());
    atMost(ship.radius(), ShipDef.MOST_RADIUS, source, "radius");
    require(
        ship.mass() >= ShipDef.LEAST_MASS,
        source,
        "mass: at least " + ShipDef.LEAST_MASS + ", not " + ship.mass());
    atMost(ship.mass(), ShipDef.MOST_MASS, source, "mass");
    atMost(ship.engineForce(), ShipDef.MOST_ENGINE_FORCE, source, "engineForce");
    require(
        ship.engineForce() / ship.mass() <= ShipDef.MOST_ACCELERATION,
        source,
        "engineForce: at most "
            + ShipDef.MOST_ACCELERATION
            + " e/s² over the mass "
            + ship.mass()
            + ", not "
            + round(ship.engineForce() / ship.mass()));
    atMost(ship.turnRate(), ShipDef.MOST_TURN_RATE, source, "turnRate");
    atMost(ship.hull(), ShipDef.MOST_HULL, source, "hull");
    atMost(ship.shield(), ShipDef.MOST_SHIELD, source, "shield");
    atMost(ship.shieldDelay(), ShipDef.MOST_SHIELD_DELAY, source, "shieldDelay");
    atMost(ship.shieldRate(), ShipDef.MOST_SHIELD_RATE, source, "shieldRate");
    atMost(ship.energy(), ShipDef.MOST_ENERGY, source, "energy");
    atMost(ship.energyRate(), ShipDef.MOST_ENERGY_RATE, source, "energyRate");
    atMost(ship.fuel(), ShipDef.MOST_FUEL, source, "fuel");
    atMost(ship.fuelMass(), ShipDef.MOST_FUEL_MASS, source, "fuelMass");
  }

  /** Refuses a value above its bound, by its name. */
  private static void atMost(double value, double most, String source, String name) {
    require(value <= most, source, name + ": at most " + most + ", not " + value);
  }

  /** The most corners a ship's outline may have (FX_R11.20, docs/adr/0118). */
  private static final int MOST_CORNERS = ShipDef.MOST_CORNERS;

  /** How far a corner of the outline may lie from the centre, in radii of the ship (0118). */
  private static final double MOST_REACH = ShipDef.MOST_REACH;

  /**
   * What a class's name may hold: letters, digits, '-' and '_', so that a recording's setup line,
   * which names the class in a word split at spaces and ':', carries it whole (docs/adr/0118).
   */
  private static final Pattern CLASS_NAME = Pattern.compile("[\\p{L}\\p{N}_-]+");

  /**
   * Checks a class's outline (FX_R11.20, docs/adr/0118), which the ship editor draws and the game
   * draws the ship by: a name of letters, digits, '-' and '_', at most {@link #MOST_CORNERS}
   * corners, no corner where the one before it is, no two sides that cross or touch, the centre of
   * mass (0, 0) inside it, and no corner further from the centre than {@link #MOST_REACH} times the
   * radius the ship collides with.
   */
  private static void shape(ShipDef ship, String source) {
    require(ship.id() != null && !ship.id().isBlank(), source, "id: must not be empty");
    // A recording's setup line names the class in a word split at spaces and ':' (docs/adr/0080).
    require(
        CLASS_NAME.matcher(ship.id()).matches(),
        source,
        "id: letters, digits, '-' and '_' only, not '" + ship.id() + "'");
    List<Point> shape = ship.shape();
    int n = shape.size();
    require(n <= MOST_CORNERS, source, "shape: at most " + MOST_CORNERS + " corners, not " + n);
    for (int i = 0; i < n; i++) {
      Point p = shape.get(i);
      require(
          Double.isFinite(p.x()) && Double.isFinite(p.y()),
          source,
          "shape[" + i + "]: a corner must be a number");
      double reach = StrictMath.hypot(p.x(), p.y());
      require(
          reach <= MOST_REACH * ship.radius(),
          source,
          "shape["
              + i
              + "]: "
              + round(reach)
              + " e from the centre, more than "
              + MOST_REACH
              + " times the radius "
              + ship.radius()
              + " e");
      Point before = shape.get((i + n - 1) % n);
      require(
          p.x() != before.x() || p.y() != before.y(),
          source,
          "shape[" + i + "]: the same point as the corner before");
    }
    for (int i = 0; i < n; i++) {
      for (int j = i + 1; j < n; j++) {
        if (j == i + 1 || (i == 0 && j == n - 1)) {
          continue;
        }
        require(
            !cross(shape.get(i), shape.get((i + 1) % n), shape.get(j), shape.get((j + 1) % n)),
            source,
            "shape: sides " + i + " and " + j + " cross");
      }
    }
    require(
        inside(shape, 0, 0),
        source,
        "shape: the centre of mass (0, 0) must lie inside the outline");
  }

  private static String round(double value) {
    return Double.toString(StrictMath.round(value * 100) / 100.0);
  }

  /** Whether two sides meet: cross or touch. */
  private static boolean cross(Point a, Point b, Point c, Point d) {
    double d1 = side(c, d, a);
    double d2 = side(c, d, b);
    double d3 = side(a, b, c);
    double d4 = side(a, b, d);
    if (((d1 > 0 && d2 < 0) || (d1 < 0 && d2 > 0)) && ((d3 > 0 && d4 < 0) || (d3 < 0 && d4 > 0))) {
      return true;
    }
    return (d1 == 0 && on(c, d, a))
        || (d2 == 0 && on(c, d, b))
        || (d3 == 0 && on(a, b, c))
        || (d4 == 0 && on(a, b, d));
  }

  /** Which side of the line from a to b the point p lies on: the cross product's sign. */
  private static double side(Point a, Point b, Point p) {
    return (b.x() - a.x()) * (p.y() - a.y()) - (b.y() - a.y()) * (p.x() - a.x());
  }

  /** Whether a point on the line through a and b lies between them. */
  private static boolean on(Point a, Point b, Point p) {
    return p.x() >= StrictMath.min(a.x(), b.x())
        && p.x() <= StrictMath.max(a.x(), b.x())
        && p.y() >= StrictMath.min(a.y(), b.y())
        && p.y() <= StrictMath.max(a.y(), b.y());
  }

  /** Whether a point lies strictly inside an outline, by the crossings of a ray along x. */
  private static boolean inside(List<Point> shape, double x, double y) {
    int n = shape.size();
    boolean in = false;
    for (int i = 0, j = n - 1; i < n; j = i++) {
      Point a = shape.get(i);
      Point b = shape.get(j);
      if (side(b, a, new Point(x, y)) == 0 && on(b, a, new Point(x, y))) {
        return false;
      }
      if ((a.y() > y) != (b.y() > y)
          && x < (b.x() - a.x()) * (y - a.y()) / (b.y() - a.y()) + a.x()) {
        in = !in;
      }
    }
    return in;
  }

  /**
   * Checks a class's side thrusters (FX_R03.14, docs/adr/0112): a force that pushes, at most {@link
   * ShipDef#MOST_SIDE_FORCE} and over the mass at most {@link ShipDef#MOST_ACCELERATION}, as the
   * engine's; a point of action inside the ship's circle; and a stabiliser that stops the turn in a
   * time, at most {@link ShipDef#MOST_SETTLE} (docs/adr/0118, addendum of the W9b gate). A mother
   * ship has none: it is no ship a player flies.
   */
  private static void sideThrusters(ShipDef ship, String source) {
    SideThrustersDef side = ship.sideThrusters();
    require(ship.mother() == null, source, "sideThrusters: a mother ship has none");
    require(positive(side.force()), source, "sideThrusters.force: must be positive");
    atMost(side.force(), ShipDef.MOST_SIDE_FORCE, source, "sideThrusters.force");
    require(
        side.force() / ship.mass() <= ShipDef.MOST_ACCELERATION,
        source,
        "sideThrusters.force: at most "
            + ShipDef.MOST_ACCELERATION
            + " e/s² over the mass "
            + ship.mass()
            + ", not "
            + round(side.force() / ship.mass()));
    require(
        Double.isFinite(side.offset()) && StrictMath.abs(side.offset()) <= ship.radius(),
        source,
        "sideThrusters.offset: within the ship's radius, " + ship.radius() + " e, of its centre");
    require(positive(side.settle()), source, "sideThrusters.settle: must be positive");
    atMost(side.settle(), ShipDef.MOST_SETTLE, source, "sideThrusters.settle");
  }

  /** The most fighters a mother ship may have in play at once: they take slots (docs/adr/0084). */
  public static final int MOST_LAUNCHED = 16;

  /**
   * Checks what makes a class a mother ship (FX_R03.12, docs/adr/0084): its parts, each a circle
   * with a hull within the class's radius, exactly one the core, a turret with a weapon of the
   * class and a view, and no field used that its kind does not use; its motion; its fighters, which
   * need a hangar; and its pull. A mother ship carries no equipment and no magazines.
   */
  private static void mother(ShipDef ship, String source) {
    MotherDef mother = ship.mother();
    require(
        mother.parts() != null && !mother.parts().isEmpty(), source, "mother.parts: at least one");
    require(ship.equipment().isEmpty(), source, "equipment: a mother ship carries none");
    require(ship.magazines().isEmpty(), source, "magazines: a mother ship has none");
    List<String> ids = new ArrayList<>();
    int cores = 0;
    boolean hangar = false;
    for (PartDef part : mother.parts()) {
      require(
          part != null && part.id() != null && !part.id().isBlank(),
          source,
          "mother.parts: every part needs an id");
      String where = "mother.parts[" + part.id() + "].";
      require(!ids.contains(part.id()), source, where + "id: used more than once");
      ids.add(part.id());
      require(
          PartDef.KINDS.contains(part.kind()),
          source,
          where + "kind: must be one of " + PartDef.KINDS);
      require(
          Double.isFinite(part.x()) && Double.isFinite(part.y()),
          source,
          where + "x, y: must be numbers");
      require(positive(part.radius()), source, where + "radius: must be positive");
      require(positive(part.hull()), source, where + "hull: must be positive");
      require(
          StrictMath.hypot(part.x(), part.y()) + part.radius() <= ship.radius() + 1e-9,
          source,
          where + "x, y, radius: the part must lie within the class's radius");
      require(part.weapon() != null, source, where + "weapon: must be given, maybe empty");
      require(
          Double.isFinite(part.directionDegrees()),
          source,
          where + "directionDegrees: must be a number");
      cores += PartDef.CORE.equals(part.kind()) ? 1 : 0;
      hangar |= PartDef.HANGAR.equals(part.kind());
      if (PartDef.TURRET.equals(part.kind())) {
        require(
            ship.weapons().contains(part.weapon()),
            source,
            where + "weapon: must be one of the class's weapons");
        require(
            part.fieldOfViewDegrees() > 0 && part.fieldOfViewDegrees() <= 360,
            source,
            where + "fieldOfViewDegrees: above 0 and at most 360");
        require(positive(part.turnRate()), source, where + "turnRate: must be positive");
      } else {
        require(part.weapon().isEmpty(), source, where + "weapon: only a turret has one; empty");
        require(
            part.fieldOfViewDegrees() == 0 && part.turnRate() == 0,
            source,
            where + "fieldOfViewDegrees, turnRate: only a turret has them; 0");
        require(
            part.directionDegrees() == 0 || PartDef.HANGAR.equals(part.kind()),
            source,
            where + "directionDegrees: only a turret and a hangar have one; 0");
      }
    }
    require(cores == 1, source, "mother.parts: exactly one core");
    require(positive(mother.maxSpeed()), source, "mother.maxSpeed: must be positive");
    require(positive(mother.sight()), source, "mother.sight: must be positive");
    require(notNegative(mother.standoff()), source, "mother.standoff: must not be negative");
    require(mother.launchShip() != null, source, "mother.launchShip: must be given, maybe empty");
    if (mother.launchShip().isEmpty()) {
      require(
          mother.launchEvery() == 0 && mother.launchMost() == 0 && mother.launchTotal() == 0,
          source,
          "mother.launchEvery, launchMost, launchTotal: 0 for a ship that launches nothing");
    } else {
      require(hangar, source, "mother.launchShip: a ship that launches fighters needs a hangar");
      require(positive(mother.launchEvery()), source, "mother.launchEvery: must be positive");
      require(
          mother.launchMost() >= 1 && mother.launchMost() <= MOST_LAUNCHED,
          source,
          "mother.launchMost: 1 to " + MOST_LAUNCHED);
      require(
          mother.launchTotal() >= 1 && mother.launchTotal() <= 1000,
          source,
          "mother.launchTotal: 1 to 1000");
    }
    require(notNegative(mother.pull()), source, "mother.pull: must not be negative");
    require(notNegative(mother.pullRange()), source, "mother.pullRange: must not be negative");
    require(
        mother.pull() == 0 ? mother.pullRange() == 0 : mother.pullRange() > ship.radius(),
        source,
        "mother.pullRange: beyond the class's radius for a pull; 0 for none");
  }

  /**
   * Checks a weapon.
   *
   * @param weapon the weapon
   * @param source name used in the error message
   * @return the same weapon
   * @throws FormatException naming the first value that is wrong
   */
  public static WeaponDef weapon(WeaponDef weapon, String source) {
    // Ships, turrets and pickups name it; without a name nothing could (architecture review W6,
    // N5).
    require(weapon.id() != null && !weapon.id().isBlank(), source, "id: must not be empty");
    require(notNegative(weapon.muzzleSpeed()), source, "muzzleSpeed: must not be negative");
    require(positive(weapon.fireRate()), source, "fireRate: must be positive");
    require(positive(weapon.shotMass()), source, "shotMass: must be positive");
    require(positive(weapon.shotRadius()), source, "shotRadius: must be positive");
    require(notNegative(weapon.damage()), source, "damage: must not be negative");
    require(notNegative(weapon.impactDamage()), source, "impactDamage: must not be negative");
    require(positive(weapon.life()), source, "life: must be positive");
    require(
        weapon.gravityFactor() >= 0 && weapon.gravityFactor() <= 2,
        source,
        "gravityFactor: must be 0 to 2");
    require(notNegative(weapon.energyCost()), source, "energyCost: must not be negative");
    require(
        notNegative(weapon.ammoCost()) && weapon.ammoCost() == StrictMath.rint(weapon.ammoCost()),
        source,
        "ammoCost: whole rounds, 0 for a weapon without ammunition");
    require(weapon.maxLive() >= 1, source, "maxLive: at least one shot");
    require(notNegative(weapon.blastImpulse()), source, "blastImpulse: must not be negative");
    require(
        weapon.blastImpulse() == 0 || positive(weapon.blastReach()),
        source,
        "blastReach: a weapon that explodes must reach somewhere");
    require(notNegative(weapon.blastReach()), source, "blastReach: must not be negative");
    require(
        notNegative(weapon.blastDamagePerImpulse()),
        source,
        "blastDamagePerImpulse: must not be negative");
    LaidMineDef mine = weapon.mine();
    if (mine != null) {
      // A mine hurts by its blast alone (FX_R06.04.06).
      require(positive(weapon.blastImpulse()), source, "blastImpulse: a mine must explode");
      require(
          weapon.damage() == 0 && weapon.impactDamage() == 0,
          source,
          "damage, impactDamage: a mine hurts by its blast alone; 0");
      require(
          positive(mine.trigger()) && mine.trigger() <= MAX_MINE_TRIGGER,
          source,
          "mine.trigger: above 0 and at most " + (long) MAX_MINE_TRIGGER + " e");
      require(
          notNegative(mine.arming()) && mine.arming() <= LONGEST_ARMING,
          source,
          "mine.arming: 0 to " + (long) LONGEST_ARMING + " s");
    }
    kind(weapon, source);
    return weapon;
  }

  /**
   * Checks what kind of weapon it is (docs/adr/0080): a mine, a fan of shots or a beam, at most one
   * of them; a shot that seeks may not be a mine or a beam; and a beam does not explode.
   */
  private static void kind(WeaponDef weapon, String source) {
    int kinds =
        (weapon.mine() != null ? 1 : 0)
            + (weapon.spread() != null ? 1 : 0)
            + (weapon.beam() != null ? 1 : 0);
    require(kinds <= 1, source, "mine, spread, beam: a weapon is at most one of them");
    SpreadDef spread = weapon.spread();
    if (spread != null) {
      require(
          spread.count() >= 2 && spread.count() <= MOST_IN_A_FAN,
          source,
          "spread.count: 2 to " + MOST_IN_A_FAN + " shots");
      require(
          positive(spread.angle()) && spread.angle() <= 180,
          source,
          "spread.angle: above 0 and at most 180 degrees");
    }
    HomingDef homing = weapon.homing();
    if (homing != null) {
      require(
          weapon.mine() == null && weapon.beam() == null,
          source,
          "homing: a mine or a beam does not seek");
      require(
          positive(homing.turnRate()) && homing.turnRate() <= FASTEST_TURN,
          source,
          "homing.turnRate: above 0 and at most " + (long) FASTEST_TURN + " degrees per second");
      require(
          positive(homing.seek()) && homing.seek() <= FARTHEST,
          source,
          "homing.seek: above 0 and at most " + (long) FARTHEST + " e");
      require(
          positive(homing.cone()) && homing.cone() <= 180,
          source,
          "homing.cone: above 0 and at most 180 degrees");
    }
    BeamDef beam = weapon.beam();
    if (beam != null) {
      require(
          positive(beam.range()) && beam.range() <= FARTHEST,
          source,
          "beam.range: above 0 and at most " + (long) FARTHEST + " e");
      require(weapon.blastImpulse() == 0, source, "blastImpulse: a beam does not explode; 0");
    }
  }

  /** The most shots one volley of a fan may fire. */
  private static final int MOST_IN_A_FAN = 16;

  /** The fastest a seeking shot may turn, in degrees per second. */
  private static final double FASTEST_TURN = 1080;

  /** The farthest a seeking shot may see or a beam reach, in e. */
  private static final double FARTHEST = 5000;

  /** The farthest a laid mine may sense a ship, in e, as a level's mine. */
  private static final double MAX_MINE_TRIGGER = 1000;

  /** The longest a laid mine may take to arm, in seconds. */
  private static final double LONGEST_ARMING = 60;

  /**
   * Checks a rule set.
   *
   * @param rules the rule set
   * @param source name used in the error message
   * @return the same rule set
   * @throws FormatException naming the first value that is wrong
   */
  public static RuleSet rules(RuleSet rules, String source) {
    require(!rules.name().isBlank(), source, "name: must not be empty");
    require(rules.lives() >= 1 && rules.lives() <= 99, source, "lives: must be 1 to 99");
    require(notNegative(rules.timeLimit()), source, "timeLimit: must not be negative");
    require(
        rules.damageFactor() >= 0 && rules.damageFactor() <= 10,
        source,
        "damageFactor: must be 0 to 10");
    require(
        rules.gravityFactor() >= 0 && rules.gravityFactor() <= 2,
        source,
        "gravityFactor: must be 0 to 2");
    require(
        rules.gameSpeed() >= 0.5 && rules.gameSpeed() <= 1.5,
        source,
        "gameSpeed: must be 0.5 to 1.5");
    require(
        rules.onlyWeapon() == null || !rules.onlyWeapon().isBlank(),
        source,
        "onlyWeapon: must name a weapon, or be null");
    return rules;
  }

  private static boolean share(double value) {
    return value >= 0 && value <= 1;
  }

  /** The fewest difficulty levels the bots' file may hold (FX_R12.04). */
  private static final int LEAST_LEVELS = 3;

  /** The simulation's step, in seconds: no bot can think more often. */
  private static final double ONE_STEP = 1.0 / 120;

  /** The slowest reaction a level may have, in seconds. */
  private static final double SLOWEST_REACTION = 2;

  /** The largest aim error a level may have, in radians: about 29°, beyond which it never hits. */
  private static final double LARGEST_AIM_ERROR = 0.5;

  /**
   * The farthest a bot may look ahead along its path, in seconds: each look works out the path step
   * by step, so a very long one would hold up the game.
   */
  private static final double LONGEST_LOOK = 10;

  /**
   * The most headings a curved aim's search may try first, and the most times it may narrow: each
   * follows a shot's path through the field, so many would hold up the game (FX_R12.05).
   */
  private static final int MOST_CURVE_HEADINGS = 64;

  private static final int MOST_CURVE_NARROWINGS = 16;

  /** A sling's pass lies in a body's near zone, which reaches three of its radii (FX_R04.14). */
  private static final double NEAR_ZONE_RADII = 3;

  /**
   * Checks the bots' data: every value has a meaning, and there are at least three difficulty
   * levels with names of their own.
   *
   * @param bots the bots' data
   * @param source name used in the error message
   * @return the same data
   * @throws FormatException naming the first value that is wrong
   */
  public static BotsDef bots(BotsDef bots, String source) {
    BotsDef.Behaviour b = bots.behaviour();
    require(b != null, source, "behaviour: the field is missing");
    String[] names = {
      "lookAhead",
      "pathStep",
      "margin",
      "contactGap",
      "dodgeTime",
      "dodgeMargin",
      "serviceGiveUp",
      "padApproach",
      "descentSpeed",
      "landingTilt",
      "cruiseSpeed",
      "steerGain",
      "placeGain",
      "aligned",
      "approachSpeed",
      "standoff",
      "firingRange",
      "aimed",
      "orbitPull",
      "notice",
      "waypoint",
      "escortDistance",
      "mineSpacing",
      "bombMiss"
    };
    double[] values = {
      b.lookAhead(),
      b.pathStep(),
      b.margin(),
      b.contactGap(),
      b.dodgeTime(),
      b.dodgeMargin(),
      b.serviceGiveUp(),
      b.padApproach(),
      b.descentSpeed(),
      b.landingTilt(),
      b.cruiseSpeed(),
      b.steerGain(),
      b.placeGain(),
      b.aligned(),
      b.approachSpeed(),
      b.standoff(),
      b.firingRange(),
      b.aimed(),
      b.orbitPull(),
      b.notice(),
      b.waypoint(),
      b.escortDistance(),
      b.mineSpacing(),
      b.bombMiss()
    };
    for (int i = 0; i < names.length; i++) {
      require(positive(values[i]), source, "behaviour." + names[i] + ": must be positive");
    }
    require(b.pathStep() <= b.lookAhead(), source, "behaviour.pathStep: at most lookAhead");
    require(
        b.lookAhead() <= LONGEST_LOOK,
        source,
        "behaviour.lookAhead: at most " + LONGEST_LOOK + " s");
    require(
        b.aligned() < StrictMath.PI && b.aimed() < StrictMath.PI && b.landingTilt() < StrictMath.PI,
        source,
        "behaviour.aligned, behaviour.aimed, behaviour.landingTilt: less than half a turn");
    String[] shareNames = {"dodgeBelow", "refuelBelow", "repairBelow", "serviceUntil", "closeIn"};
    double[] shares = {
      b.dodgeBelow(), b.refuelBelow(), b.repairBelow(), b.serviceUntil(), b.closeIn()
    };
    for (int i = 0; i < shares.length; i++) {
      require(share(shares[i]), source, "behaviour." + shareNames[i] + ": must be 0 to 1");
    }
    require(
        b.serviceUntil() > b.refuelBelow() && b.serviceUntil() > b.repairBelow(),
        source,
        "behaviour.serviceUntil: must be above refuelBelow and repairBelow");
    require(
        positive(b.defendEvery())
            && b.defendEvery() >= 2
            && b.defendEvery() == StrictMath.rint(b.defendEvery()),
        source,
        "behaviour.defendEvery: a whole number of ships, 2 or more");
    String[] positiveShares = {"ballWait", "ballGuard", "hookReach", "burstAbove"};
    double[] positiveValues = {b.ballWait(), b.ballGuard(), b.hookReach(), b.burstAbove()};
    for (int i = 0; i < positiveShares.length; i++) {
      require(
          positive(positiveValues[i]) && positiveValues[i] <= 1,
          source,
          "behaviour." + positiveShares[i] + ": must be above 0 and at most 1");
    }
    tricks(b, source);
    for (Double offset : b.detourOffsets()) {
      require(
          offset != null && positive(offset), source, "behaviour.detourOffsets: positive lengths");
    }
    for (Double step : b.detourSteps()) {
      require(step != null && positive(step), source, "behaviour.detourSteps: positive lengths");
    }
    require(
        bots.levels().size() >= LEAST_LEVELS,
        source,
        "levels: at least " + LEAST_LEVELS + " difficulty levels");
    java.util.List<String> ids = new java.util.ArrayList<>();
    for (int i = 0; i < bots.levels().size(); i++) {
      BotsDef.Level level = bots.levels().get(i);
      String where = "levels[" + i + "].";
      require(level != null, source, "levels[" + i + "]: an empty entry");
      require(
          level.id() != null && level.id().matches("[a-z]+"),
          source,
          where + "id: lower-case letters");
      require(!ids.contains(level.id()), source, where + "id: '" + level.id() + "' is given twice");
      ids.add(level.id());
      require(
          level.reactionTime() >= ONE_STEP && level.reactionTime() <= SLOWEST_REACTION,
          source,
          where + "reactionTime: one step to " + SLOWEST_REACTION + " s");
      require(
          level.aimError() >= 0 && level.aimError() <= LARGEST_AIM_ERROR,
          source,
          where + "aimError: 0 to " + LARGEST_AIM_ERROR + " radians");
      require(
          level.eagerness() > 0 && level.eagerness() <= 1,
          source,
          where + "eagerness: above 0, at most 1");
      require(
          level.aim() != null && BotsDef.AIMS.contains(level.aim()),
          source,
          where + "aim: one of " + BotsDef.AIMS);
    }
    return bots;
  }

  /** Checks the values by which a duel bot slings and aims curved (FX_R12.05, docs/adr/0119). */
  private static void tricks(BotsDef.Behaviour b, String source) {
    String[] names = {
      "slingEntry", "slingLook", "slingGiveUp", "slingRest", "curveSpan", "curveMiss", "curveAimed"
    };
    double[] values = {
      b.slingEntry(),
      b.slingLook(),
      b.slingGiveUp(),
      b.slingRest(),
      b.curveSpan(),
      b.curveMiss(),
      b.curveAimed()
    };
    for (int i = 0; i < names.length; i++) {
      require(positive(values[i]), source, "behaviour." + names[i] + ": must be positive");
    }
    require(
        b.slingPass() > 1 && b.slingPass() < NEAR_ZONE_RADII,
        source,
        "behaviour.slingPass: more than 1 and less than " + NEAR_ZONE_RADII + " radii");
    require(
        b.slingLook() <= LONGEST_LOOK,
        source,
        "behaviour.slingLook: at most " + LONGEST_LOOK + " s");
    require(
        b.curveSpan() < StrictMath.PI && b.curveAimed() < StrictMath.PI,
        source,
        "behaviour.curveSpan, behaviour.curveAimed: less than half a turn");
    require(
        b.curveHeadings() >= 2
            && b.curveHeadings() <= MOST_CURVE_HEADINGS
            && b.curveHeadings() == StrictMath.rint(b.curveHeadings()),
        source,
        "behaviour.curveHeadings: a whole number, 2 to " + MOST_CURVE_HEADINGS);
    require(
        b.curveNarrow() >= 0
            && b.curveNarrow() <= MOST_CURVE_NARROWINGS
            && b.curveNarrow() == StrictMath.rint(b.curveNarrow()),
        source,
        "behaviour.curveNarrow: a whole number, 0 to " + MOST_CURVE_NARROWINGS);
  }

  /**
   * Checks the player's settings.
   *
   * @param settings the settings
   * @param source name used in the error message
   * @return the same settings
   * @throws FormatException naming the first value that is wrong
   */
  public static SettingsDef settings(SettingsDef settings, String source) {
    require(settings.players().size() == 4, source, "players: one entry for each of four players");
    for (int i = 0; i < settings.players().size(); i++) {
      SettingsDef.PlayerControlsDef player = settings.players().get(i);
      String where = "players[" + i + "].";
      require(
          player.device().equals("keyboard") || player.device().matches("gamepad[1-4]"),
          source,
          where + "device: keyboard or gamepad1 to gamepad4");
      require(
          player.steering().equals("turn") || player.steering().equals("point"),
          source,
          where + "steering: turn or point");
    }
    require(share(settings.volumeAll()), source, "volumeAll: must be 0 to 1");
    require(share(settings.volumeEffects()), source, "volumeEffects: must be 0 to 1");
    require(share(settings.volumeMusic()), source, "volumeMusic: must be 0 to 1");
    require(share(settings.volumeInterface()), source, "volumeInterface: must be 0 to 1");
    require(share(settings.distortion()), source, "distortion: must be 0 to 1");
    require(share(settings.shake()), source, "shake: must be 0 to 1");
    require(share(settings.flashes()), source, "flashes: must be 0 to 1");
    require(share(settings.particles()), source, "particles: must be 0 to 1");
    require(settings.zoom() >= 0.25 && settings.zoom() <= 8, source, "zoom: must be 0.25 to 8");
    require(
        settings.textScale() >= 0.75 && settings.textScale() <= 2,
        source,
        "textScale: must be 0.75 to 2");
    require(!settings.language().isBlank(), source, "language: must not be empty");
    require(
        SettingsDef.COLOUR_VISIONS.contains(settings.colourVision()),
        source,
        "colourVision: one of " + SettingsDef.COLOUR_VISIONS);
    require(
        SettingsDef.WINDOW_SIZES.contains(settings.windowSize()),
        source,
        "windowSize: one of " + SettingsDef.WINDOW_SIZES);
    require(
        settings.padButtons().size() == SettingsDef.PLAYERS,
        source,
        "padButtons: one entry for each of four players");
    for (int i = 0; i < settings.padButtons().size(); i++) {
      for (Map.Entry<String, String> button : settings.padButtons().get(i).entrySet()) {
        require(
            !button.getValue().isBlank(),
            source,
            "padButtons[" + i + "]." + button.getKey() + ": a button's name");
      }
    }
    return settings;
  }

  /**
   * Rejects a campaign that names no mission, names one twice, or opens a mission by one that is
   * not listed before it, which would wait for ever (FX_R10.11).
   *
   * @param campaign the campaign as read
   * @param source the file's name, for the message
   * @return the same campaign
   * @throws FormatException naming the file and the first field that is wrong
   */
  public static CampaignDef campaign(CampaignDef campaign, String source) {
    require(campaign.name() != null && !campaign.name().isBlank(), source, "name: must be given");
    require(campaign.description() != null, source, "description: must be given, maybe empty");
    require(
        whole(campaign.missions()) && !campaign.missions().isEmpty(),
        source,
        "missions: a list of at least one mission");
    java.util.List<String> listed = new java.util.ArrayList<>();
    for (int m = 0; m < campaign.missions().size(); m++) {
      CampaignDef.Entry entry = campaign.missions().get(m);
      String where = "missions[" + m + "]";
      require(
          entry.mission() != null && !entry.mission().isBlank(),
          source,
          where + ".mission: the mission's file");
      require(
          !listed.contains(entry.mission()),
          source,
          where + ".mission: '" + entry.mission() + "' is listed more than once");
      require(whole(entry.after()), source, where + ".after: a list, empty for none");
      java.util.List<String> named = new java.util.ArrayList<>();
      for (String before : entry.after()) {
        require(
            listed.contains(before),
            source,
            where
                + ".after: '"
                + before
                + "' is not a mission listed before it, so it could never be opened");
        require(
            !named.contains(before),
            source,
            where + ".after: '" + before + "' is named more than once");
        named.add(before);
      }
      listed.add(entry.mission());
    }
    return campaign;
  }

  /**
   * Rejects progress of no meaning: a mission without a name, stars outside 0 to 3, or one player's
   * win of a mission given twice, whatever the case of the name (FX_R10.11).
   *
   * @param progress the progress as read
   * @param source the file's name, for the message
   * @return the same progress
   * @throws FormatException naming the file and the first field that is wrong
   */
  public static ProgressDef progress(ProgressDef progress, String source) {
    require(whole(progress.won()), source, "won: a list, empty when nothing is won");
    java.util.List<String> seen = new java.util.ArrayList<>();
    for (int i = 0; i < progress.won().size(); i++) {
      ProgressDef.Entry entry = progress.won().get(i);
      String where = "won[" + i + "]";
      require(entry.player() != null, source, where + ".player: a profile's name, or empty");
      require(
          entry.mission() != null && !entry.mission().isBlank(),
          source,
          where + ".mission: the mission's file");
      require(
          entry.stars() >= 0 && entry.stars() <= MissionDef.MOST_STARS,
          source,
          where + ".stars: 0 to " + MissionDef.MOST_STARS);
      String key = entry.player().toLowerCase(java.util.Locale.ROOT) + "\n" + entry.mission();
      require(
          !seen.contains(key),
          source,
          where + ": '" + entry.player() + "' has won '" + entry.mission() + "' once already");
      seen.add(key);
    }
    return progress;
  }

  /** A list that is there and holds no gap. */
  private static boolean whole(java.util.List<?> list) {
    if (list == null) {
      return false;
    }
    for (Object item : list) {
      if (item == null) {
        return false;
      }
    }
    return true;
  }

  /**
   * Checks the players' profiles.
   *
   * @param profiles the profiles
   * @param source name used in the error message
   * @return the same profiles
   * @throws FormatException naming the first value that is wrong
   */
  public static ProfilesDef profiles(ProfilesDef profiles, String source) {
    java.util.List<String> names = new java.util.ArrayList<>();
    for (int i = 0; i < profiles.profiles().size(); i++) {
      ProfilesDef.Profile p = profiles.profiles().get(i);
      String where = "profiles[" + i + "].";
      require(p != null, source, where + ": a profile");
      require(
          p.name() != null && !p.name().isBlank() && p.name().length() <= 16,
          source,
          where + "name: 1 to 16 characters");
      require(
          !names.contains(p.name().toLowerCase(java.util.Locale.ROOT)),
          source,
          where + "name: '" + p.name() + "' is taken by another profile");
      names.add(p.name().toLowerCase(java.util.Locale.ROOT));
      require(
          ProfilesDef.COLOURS.contains(p.colour()),
          source,
          where + "colour: one of " + ProfilesDef.COLOURS);
      require(p.controls() != null && p.stats() != null, source, where + ": controls and stats");
      require(
          p.controls().device().equals("keyboard") || p.controls().device().matches("gamepad[1-4]"),
          source,
          where + "controls.device: keyboard or gamepad1 to gamepad4");
      require(
          p.controls().steering().equals("turn") || p.controls().steering().equals("point"),
          source,
          where + "controls.steering: turn or point");
      ProfilesDef.Stats s = p.stats();
      require(
          s.matches() >= 0
              && s.wins() >= 0
              && s.wins() <= s.matches()
              && s.shotsFired() >= 0
              && s.hits() >= 0
              && s.kills() >= 0
              && s.losses() >= 0
              && s.ownCrashes() >= 0
              && notNegative(s.flightSeconds())
              && s.stuntPoints() >= 0,
          source,
          where + "stats: counts not negative, and no more wins than matches");
      ProfilesDef.Look look = p.look();
      require(look != null, source, where + "look: the profile's looks");
      require(
          ProfilesDef.SHAPES.contains(look.shape()),
          source,
          where + "look.shape: one of " + ProfilesDef.SHAPES);
      require(
          ProfilesDef.FLAMES.contains(look.flame()),
          source,
          where + "look.flame: one of " + ProfilesDef.FLAMES);
      require(
          ProfilesDef.EXPLOSIONS.contains(look.explosion()),
          source,
          where + "look.explosion: one of " + ProfilesDef.EXPLOSIONS);
    }
    return profiles;
  }

  /**
   * Checks a building block (FX_R11.13, docs/adr/0106): its name, its objects of the current level
   * format, at least one, each named but the start points, and no two of one name.
   *
   * @param block the block read
   * @param source the file's name, for the message
   * @return the same block
   * @throws FormatException naming the first field that is wrong
   */
  public static BlockDef block(BlockDef block, String source) {
    String name = block.name();
    if (name == null || name.isBlank() || name.length() > BlockDef.LONGEST_NAME) {
      throw new FormatException(
          source, "name: 1 to " + BlockDef.LONGEST_NAME + " characters, not only spaces");
    }
    LevelDef parts = block.parts();
    if (parts.formatVersion() != FormatVersion.LEVEL) {
      throw new FormatException(
          source,
          "parts.formatVersion: a block's objects are of level format "
              + FormatVersion.LEVEL
              + ", not "
              + parts.formatVersion());
    }
    if (!(parts.width() >= 0) || !(parts.height() >= 0)) {
      throw new FormatException(source, "parts.width, parts.height: the box round the objects");
    }
    List<String> names = new ArrayList<>();
    int objects = parts.spawns().size();
    for (RecordComponent component : LevelDef.class.getRecordComponents()) {
      if (component.getType() != List.class || component.getName().equals("modes")) {
        continue;
      }
      List<?> list;
      try {
        list = (List<?>) component.getAccessor().invoke(parts);
      } catch (ReflectiveOperationException e) {
        throw new IllegalStateException("a block's objects cannot be read", e);
      }
      for (Object object : list) {
        if (!(object instanceof Record record) || object instanceof SpawnDef) {
          continue;
        }
        for (RecordComponent field : record.getClass().getRecordComponents()) {
          if (field.getName().equals("id") && field.getType() == String.class) {
            String id;
            try {
              id = (String) field.getAccessor().invoke(record);
            } catch (ReflectiveOperationException e) {
              throw new IllegalStateException("a block's objects cannot be read", e);
            }
            if (id == null || id.isBlank() || names.contains(id)) {
              throw new FormatException(
                  source,
                  "parts."
                      + component.getName()
                      + "["
                      + id
                      + "].id: every object of a block has a name no other of its objects has");
            }
            names.add(id);
            objects++;
          }
        }
      }
    }
    if (objects == 0) {
      throw new FormatException(source, "parts: at least one object");
    }
    return block;
  }

  /**
   * Checks what unlocks the looks (FX_R13.12, docs/adr/0106): every look of the game named once, of
   * a kind the game has, the standard ones open from the start and every number not negative.
   *
   * @param looks the file's looks
   * @param source the file's name, for the message
   * @return the same looks
   * @throws FormatException naming the first look that is wrong
   */
  public static LooksDef looks(LooksDef looks, String source) {
    require(looks.looks() != null, source, "looks: a list of every look");
    java.util.List<String> seen = new java.util.ArrayList<>();
    for (int i = 0; i < looks.looks().size(); i++) {
      LooksDef.Look look = looks.looks().get(i);
      String where = "looks[" + i + "].";
      require(look != null, source, where + ": a look");
      require(
          LooksDef.KINDS.contains(look.kind()),
          source,
          where + "kind: '" + look.kind() + "', one of " + LooksDef.KINDS);
      require(
          LooksDef.ids(look.kind()).contains(look.id()),
          source,
          where + "id: '" + look.id() + "', one of " + LooksDef.ids(look.kind()));
      require(
          !seen.contains(look.kind() + "." + look.id()),
          source,
          where + "id: '" + look.id() + "' is named twice");
      seen.add(look.kind() + "." + look.id());
      require(look.stars() >= 0, source, where + "stars: not negative");
      require(look.stunts() >= 0, source, where + "stunts: not negative");
      require(
          !look.id().equals(ProfilesDef.STANDARD) || (look.stars() == 0 && look.stunts() == 0),
          source,
          where + "the standard look is open from the start: 0 stars and 0 stunts");
    }
    for (String kind : LooksDef.KINDS) {
      for (String id : LooksDef.ids(kind)) {
        require(
            seen.contains(kind + "." + id),
            source,
            "looks: the " + kind + " '" + id + "' is missing");
      }
    }
    return looks;
  }

  /**
   * Checks the parameters of a sound.
   *
   * @param sound the parameters
   * @param source name used in the error message
   * @return the same parameters
   * @throws FormatException naming the first value that is wrong
   */
  public static SoundDef sound(SoundDef sound, String source) {
    require(
        java.util.List.of("effect", "interface", "music").contains(sound.category()),
        source,
        "category: effect, interface or music");
    require(sound.priority() >= 1 && sound.priority() <= 10, source, "priority: 1 to 10");
    require(
        java.util.List.of("sine", "square", "saw", "noise").contains(sound.wave()),
        source,
        "wave: sine, square, saw or noise");
    require(
        sound.frequency() > 0 && sound.frequency() <= 20_000, source, "frequency: 0 to 20000 Hz");
    require(
        sound.frequencyEnd() > 0 && sound.frequencyEnd() <= 20_000,
        source,
        "frequencyEnd: 0 to 20000 Hz");
    require(share(sound.noise()), source, "noise: must be 0 to 1");
    require(notNegative(sound.attack()), source, "attack: must not be negative");
    require(notNegative(sound.decay()), source, "decay: must not be negative");
    require(share(sound.sustain()), source, "sustain: must be 0 to 1");
    require(notNegative(sound.release()), source, "release: must not be negative");
    require(
        sound.duration() > 0 && sound.duration() <= 10,
        source,
        "duration: more than 0, at most 10 s");
    require(
        sound.attack() + sound.decay() + sound.release() <= sound.duration() + 1e-9,
        source,
        "attack, decay and release must fit in the duration");
    require(share(sound.volume()), source, "volume: must be 0 to 1");
    return sound;
  }

  /** A key of the texts: dotted names, each starting with a small letter, such as menu.quit. */
  private static final Pattern TEXT_KEY =
      Pattern.compile("[a-z][A-Za-z0-9]*(\\.[a-z][A-Za-z0-9]*)*");

  /**
   * Checks the interface's texts in one language (FX_R16.09).
   *
   * @param texts the texts
   * @param source name used in the error message
   * @return the same texts
   * @throws FormatException naming the first key that is wrong
   */
  public static TextsDef texts(TextsDef texts, String source) {
    for (Map.Entry<String, String> entry : texts.texts().entrySet()) {
      String key = entry.getKey();
      require(
          TEXT_KEY.matcher(key).matches(),
          source,
          "texts." + key + ": a key is a dotted name, such as menu.quit");
      require(entry.getValue() != null, source, "texts." + key + ": the text is missing");
      try {
        TextsDef.placeholders(entry.getValue());
      } catch (IllegalArgumentException e) {
        throw new FormatException(source, "texts." + key + ": " + e.getMessage());
      }
    }
    return texts;
  }

  /** The longest loop of music, in seconds: every layer is held in memory as a sound. */
  private static final double LONGEST_MUSIC = 30;

  /** A token of a note pattern: a whole number of semitones, a hold or a rest. */
  private static final Pattern NOTE = Pattern.compile("-?\\d{1,2}|-|\\.");

  /**
   * Checks the parameters of a piece of music (docs/adr/0101).
   *
   * @param music the parameters
   * @param source name used in the error message
   * @return the same parameters
   * @throws FormatException naming the first value that is wrong
   */
  public static MusicDef music(MusicDef music, String source) {
    require(music.tempo() >= 30 && music.tempo() <= 300, source, "tempo: 30 to 300 beats a minute");
    require(music.beats() >= 1 && music.beats() <= 128, source, "beats: 1 to 128");
    require(music.steps() >= 1 && music.steps() <= 8, source, "steps: 1 to 8 a beat");
    require(
        music.seconds() <= LONGEST_MUSIC,
        source,
        "beats, tempo: the loop must be at most " + (long) LONGEST_MUSIC + " s");
    require(music.root() >= 20 && music.root() <= 2000, source, "root: 20 to 2000 Hz");
    require(share(music.volume()), source, "volume: must be 0 to 1");
    List<String> names = new ArrayList<>();
    for (MusicDef.Layer layer : music.layers()) {
      names.add(layer.name());
    }
    require(
        names.equals(MusicDef.LAYERS),
        source,
        "layers: one of each of " + MusicDef.LAYERS + ", in that order");
    int total = music.beats() * music.steps();
    for (MusicDef.Layer layer : music.layers()) {
      require(!layer.voices().isEmpty(), source, "layers." + layer.name() + ": at least one voice");
      for (int v = 0; v < layer.voices().size(); v++) {
        MusicDef.Voice voice = layer.voices().get(v);
        String where = "layers." + layer.name() + ".voices[" + v + "].";
        require(
            MusicDef.WAVES.contains(voice.wave()),
            source,
            where + "wave: one of " + MusicDef.WAVES);
        List<String> tokens = voice.tokens();
        for (String token : tokens) {
          require(
              NOTE.matcher(token).matches(),
              source,
              where + "notes: '" + token + "' is no note, hold (-) or rest (.)");
        }
        require(
            !tokens.get(0).equals("-"),
            source,
            where + "notes: a pattern must not start with a hold");
        require(
            total % tokens.size() == 0,
            source,
            where + "notes: " + tokens.size() + " steps do not divide the loop's " + total);
        require(voice.octave() >= -3 && voice.octave() <= 3, source, where + "octave: -3 to 3");
        require(share(voice.volume()), source, where + "volume: must be 0 to 1");
        require(
            voice.attack() >= 0.002 && voice.attack() <= 2,
            source,
            where + "attack: 0.002 to 2 s, so that no note starts with a click");
        require(
            voice.release() >= 0.002 && voice.release() <= music.seconds() / 2,
            source,
            where + "release: 0.002 s to half the loop, so that no note ends with a click");
        require(voice.sweep() >= -24 && voice.sweep() <= 24, source, where + "sweep: -24 to 24");
        require(share(voice.noise()), source, where + "noise: must be 0 to 1");
      }
    }
    return music;
  }

  /**
   * Checks the values that decide how the sound behaves (docs/adr/0101): every one a number.
   *
   * @param values the values
   * @param source name used in the error message
   * @return the same values
   * @throws FormatException naming the first value that is wrong
   */
  public static TuningSet audio(TuningSet values, String source) {
    require(!values.values().isEmpty(), source, "values: at least one");
    for (Map.Entry<String, Double> entry : values.values().entrySet()) {
      require(
          entry.getValue() != null && Double.isFinite(entry.getValue()),
          source,
          "values." + entry.getKey() + ": must be a number");
    }
    return values;
  }
}
