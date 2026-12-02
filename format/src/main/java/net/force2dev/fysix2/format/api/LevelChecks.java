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
   * The walls the game puts round a field whose edge is a wall are named with this prefix, which a
   * level's own walls may not use (FX_R07.05).
   */
  public static final String EDGE_WALL_PREFIX = "kant-";

  private LevelChecks() {}

  /**
   * Rejects a malformed level.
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
    require(
        LevelDef.EDGES.contains(level.edge()), source, "edge: must be one of " + LevelDef.EDGES);
    require(
        LevelDef.FUELS.contains(level.fuel()), source, "fuel: must be one of " + LevelDef.FUELS);
    require(
        LevelDef.ROLES.contains(level.gravityRole()),
        source,
        "gravityRole: must be one of " + LevelDef.ROLES);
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
    require(!level.spawns().isEmpty(), source, "spawns: a level needs at least one start point");
    // Last, so that a field's own check names it first where it has one.
    finite(level, "", source);
    return level;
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
