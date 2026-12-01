package net.force2dev.fysix2.editorcore.internal;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.editorcore.api.Unit;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PadDef;

/**
 * What each field of the level format means and the unit it is given in, keyed by record and field,
 * such as {@code "BodyDef.radius"}. A field the format gains must be added here; the schema's test
 * fails until it is (FX_R11.06).
 */
public final class FieldTexts {

  /**
   * One field's text and unit.
   *
   * @param unit the unit
   * @param description what the field does
   */
  public record Text(Unit unit, String description) {}

  private static final Map<String, Text> TEXTS = new LinkedHashMap<>();

  private static final Map<String, List<String>> CHOICES = new LinkedHashMap<>();

  static {
    level();
    objects();
    CHOICES.put("LevelDef.edge", LevelDef.EDGES);
    CHOICES.put("LevelDef.fuel", LevelDef.FUELS);
    CHOICES.put("LevelDef.modes", LevelDef.MODES);
    CHOICES.put("LevelDef.gravityRole", LevelDef.ROLES);
    CHOICES.put("PadDef.services", PadDef.SERVICES);
  }

  private FieldTexts() {}

  /**
   * The text of a field.
   *
   * @param key the record's simple name, a dot and the field's name
   * @return its text, or null when the field has none
   */
  public static Text of(String key) {
    return TEXTS.get(key);
  }

  /**
   * The values a text field, or the elements of a list of texts, can take.
   *
   * @param key the record's simple name, a dot and the field's name
   * @return the values, or an empty list when any text will do
   */
  public static List<String> choices(String key) {
    return CHOICES.getOrDefault(key, List.of());
  }

  private static void put(String key, Unit unit, String description) {
    TEXTS.put(key, new Text(unit, description));
  }

  private static void level() {
    put(
        "LevelDef.formatVersion",
        Unit.NONE,
        "The version of the level format the file is in. The editor always writes the newest.");
    put("LevelDef.name", Unit.NONE, "The level's name, as the player sees it.");
    put("LevelDef.width", Unit.E, "The width of the playing field, which spans x from 0 to this.");
    put(
        "LevelDef.height",
        Unit.E,
        "The height of the playing field, which spans y from 0 to this.");
    put("LevelDef.walls", Unit.NONE, "The solid walls.");
    put("LevelDef.bodies", Unit.NONE, "The planets and moons.");
    put("LevelDef.freeBodies", Unit.NONE, "The loose objects, such as stones and asteroids.");
    put("LevelDef.spawns", Unit.NONE, "The start points, where ships start and come back.");
    put(
        "LevelDef.uniformGravity",
        Unit.E_PER_SECOND_SQUARED,
        "A pull in a fixed direction over the whole field, added to the pull of the bodies, as in"
            + " a cave. Zero for none.");
    put("LevelDef.deadlyWalls", Unit.NONE, "Whether any touch of a wall destroys a ship.");
    put(
        "LevelDef.description",
        Unit.NONE,
        "What the level is about, as the player reads it. It should say what gravity is for here.");
    put("LevelDef.builder", Unit.NONE, "Who built the level.");
    put(
        "LevelDef.edge",
        Unit.NONE,
        "What the edge of the field does: a wall nothing passes, a wrap to the other side, or a soft"
            + " edge where a growing force pushes back.");
    put(
        "LevelDef.drag",
        Unit.PER_SECOND,
        "The share of its speed an object loses each second, below 1. Zero for none.");
    put(
        "LevelDef.fuel",
        Unit.NONE,
        "How much fuel the ships have: unlimited, a full tank, or a scarce share of one.");
    put("LevelDef.modes", Unit.NONE, "The modes the level can be played in; at least one.");
    put(
        "LevelDef.gravityRole",
        Unit.NONE,
        "What gravity is for in the level: a sling, a shelter, an obstacle, a resource, or nothing.");
    put(
        "LevelDef.minView",
        Unit.E,
        "The closest the camera comes: the distance from the middle of the picture to its top.");
    put(
        "LevelDef.maxView",
        Unit.E,
        "The farthest the camera goes by itself, in the same measure as the closest.");
    put("LevelDef.gravityPoints", Unit.NONE, "Sources of gravity without a body.");
    put("LevelDef.pads", Unit.NONE, "Landing pads and stations.");
    put("LevelDef.zones", Unit.NONE, "Areas with rules of their own.");
    put("LevelDef.gates", Unit.NONE, "The gates of a race.");
    put("Point.x", Unit.NONE, "The part to the right, in the unit of the field that holds it.");
    put("Point.y", Unit.NONE, "The part upward, in the unit of the field that holds it.");
  }

  private static void objects() {
    put("WallDef.id", Unit.NONE, "The wall's name, which no other object in the level has.");
    put(
        "WallDef.points",
        Unit.E,
        "The corners in order, at least three. The last connects back to the first.");
    put("WallDef.material", Unit.NONE, "How the wall bounces, rubs and hurts.");
    put(
        "Material.bounce",
        Unit.FACTOR,
        "Times the tuning value wall.restitution: how much of the speed toward the wall comes"
            + " back. 1 is the standard wall.");
    put(
        "Material.friction",
        Unit.FACTOR,
        "Times the tuning value wall.friction: how much the wall takes of the speed along it.");
    put(
        "Material.damage",
        Unit.FACTOR,
        "Times the tuning value damage.wallFactor: how much a hard touch hurts.");

    put("BodyDef.id", Unit.NONE, "The body's name, which no other object in the level has.");
    put("BodyDef.x", Unit.E, "x of the centre at time zero. An orbit decides over it.");
    put("BodyDef.y", Unit.E, "y of the centre at time zero. An orbit decides over it.");
    put("BodyDef.radius", Unit.E, "Where the solid surface is.");
    put("BodyDef.surfaceGravity", Unit.E_PER_SECOND_SQUARED, "The pull at the surface.");
    put(
        "BodyDef.falloff",
        Unit.NONE,
        "How fast the pull weakens with distance, 0 to 3. At 2 it weakens as Newton has it.");
    put(
        "BodyDef.range",
        Unit.E,
        "The distance from the centre beyond which the body pulls nothing. The pull fades to zero"
            + " over the last fifth.");
    put(
        "BodyDef.orbit",
        Unit.NONE,
        "The circle the body follows, or none for a body that stands still.");
    put(
        "BodyDef.slingBonus",
        Unit.SHARE,
        "The share of its speed a ship gains when it has swung half way round the body and leaves"
            + " it, 0 to 0.5. Zero for none.");
    put("OrbitDef.around", Unit.NONE, "The body this one circles, or none for a fixed point.");
    put("OrbitDef.centerX", Unit.E, "x of the fixed point circled. Not used when circling a body.");
    put("OrbitDef.centerY", Unit.E, "y of the fixed point circled. Not used when circling a body.");
    put("OrbitDef.radius", Unit.E, "The distance from the centre circled to the body's centre.");
    put(
        "OrbitDef.periodSeconds",
        Unit.SECONDS,
        "The time for one lap. Negative for one clockwise.");
    put(
        "OrbitDef.phaseDegrees",
        Unit.DEGREES,
        "Where on the circle the body is at time zero, counter-clockwise from the x axis.");

    put("FreeBodyDef.id", Unit.NONE, "The object's name, which no other object in the level has.");
    put("FreeBodyDef.x", Unit.E, "x of the centre at time zero.");
    put("FreeBodyDef.y", Unit.E, "y of the centre at time zero.");
    put("FreeBodyDef.velocityX", Unit.E_PER_SECOND, "The velocity to the right at time zero.");
    put("FreeBodyDef.velocityY", Unit.E_PER_SECOND, "The velocity upward at time zero.");
    put("FreeBodyDef.radius", Unit.E, "The radius of the circle it collides with.");
    put("FreeBodyDef.mass", Unit.MASS, "Its mass, which decides how hard it pushes and is pushed.");
    put(
        "FreeBodyDef.hull",
        Unit.POINTS,
        "What it takes to destroy it, as an asteroid. Zero for an object that cannot be destroyed.");
    put(
        "FreeBodyDef.shape",
        Unit.E,
        "Its outline around its centre, as drawn. None for a round object.");

    put("SpawnDef.x", Unit.E, "x of the ship's centre.");
    put("SpawnDef.y", Unit.E, "y of the ship's centre.");
    put(
        "SpawnDef.headingDegrees",
        Unit.DEGREES,
        "The way the nose points, counter-clockwise from the x axis.");

    put("GravityPointDef.id", Unit.NONE, "The point's name, which no other object has.");
    put("GravityPointDef.x", Unit.E, "x of the point.");
    put("GravityPointDef.y", Unit.E, "y of the point.");
    put(
        "GravityPointDef.coreRadius",
        Unit.E,
        "Within this distance the pull is at full strength. Beyond it, it falls off with the"
            + " square of the distance.");
    put(
        "GravityPointDef.strength",
        Unit.E_PER_SECOND_SQUARED,
        "The pull at the core's edge, toward the point. Negative pushes away.");
    put(
        "GravityPointDef.range",
        Unit.E,
        "Beyond this distance the point pulls nothing. The pull fades to zero over the last fifth.");

    put("PadDef.id", Unit.NONE, "The pad's name, which no other object in the level has.");
    put("PadDef.x", Unit.E, "x of the middle of the pad's top.");
    put("PadDef.y", Unit.E, "y of the pad's top, which a ship lands on.");
    put("PadDef.width", Unit.E, "The width of the top.");
    put("PadDef.team", Unit.NONE, "The team the pad serves, or -1 for every team.");
    put(
        "PadDef.services",
        Unit.NONE,
        "What the pad does: fills the tank, mends the hull, changes equipment, or is where a ship"
            + " comes back.");

    put("ZoneDef.id", Unit.NONE, "The zone's name, which no other object in the level has.");
    put(
        "ZoneDef.points",
        Unit.E,
        "The corners in order, at least three. What lies inside feels the zone.");
    put(
        "ZoneDef.gravity",
        Unit.E_PER_SECOND_SQUARED,
        "A pull in a fixed direction inside the zone, added to the rest.");
    put(
        "ZoneDef.drag",
        Unit.PER_SECOND,
        "The share of its speed an object inside loses each second, added to the level's.");
    put(
        "ZoneDef.current",
        Unit.E_PER_SECOND,
        "A flow inside the zone, which objects are drawn to move with. It needs drag.");
    put(
        "ZoneDef.damage",
        Unit.POINTS_PER_SECOND,
        "The hull and shield a ship inside loses each second.");
    put("ZoneDef.noFire", Unit.NONE, "Whether no weapon may be fired inside.");

    put("GateDef.id", Unit.NONE, "The gate's name, which no other object in the level has.");
    put("GateDef.number", Unit.NONE, "Its place in the order of the race, from 1.");
    put("GateDef.x", Unit.E, "x of the middle of the line.");
    put("GateDef.y", Unit.E, "y of the middle of the line.");
    put(
        "GateDef.directionDegrees",
        Unit.DEGREES,
        "The way a ship must pass, counter-clockwise from the x axis. The line lies across it.");
    put("GateDef.width", Unit.E, "The length of the line.");
  }
}
