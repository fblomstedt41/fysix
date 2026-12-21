package net.force2dev.fysix2.editorcore.internal;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.editorcore.api.Unit;
import net.force2dev.fysix2.format.api.DecorDef;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MotherShipDef;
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

  private static final Map<String, Text> TEXTS;

  private static final Map<String, List<String>> CHOICES;

  static {
    Map<String, Text> texts = new LinkedHashMap<>();
    level(texts);
    objects(texts);
    TEXTS = Collections.unmodifiableMap(texts);
    Map<String, List<String>> choices = new LinkedHashMap<>();
    choices.put("LevelDef.edge", LevelDef.EDGES);
    choices.put("LevelDef.fuel", LevelDef.FUELS);
    choices.put("LevelDef.modes", LevelDef.MODES);
    choices.put("LevelDef.gravityRole", LevelDef.ROLES);
    choices.put("LevelDef.music", LevelDef.MUSIC);
    choices.put("DecorDef.layer", DecorDef.LAYERS);
    choices.put("DecorDef.colour", DecorDef.COLOURS);
    choices.put("PadDef.services", PadDef.SERVICES);
    choices.put("EnemyDef.behaviour", EnemyDef.BEHAVIOURS);
    choices.put("MotherShipDef.behaviour", MotherShipDef.BEHAVIOURS);
    CHOICES = Collections.unmodifiableMap(choices);
  }

  private FieldTexts() {}

  /** Adds one field's text. */
  @FunctionalInterface
  private interface Put {
    void put(String key, Unit unit, String description);
  }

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

  private static void level(Map<String, Text> texts) {
    Put put = (key, unit, description) -> texts.put(key, new Text(unit, description));
    put.put(
        "LevelDef.formatVersion",
        Unit.NONE,
        "The version of the level format the file is in. The editor always writes the newest.");
    put.put("LevelDef.name", Unit.NONE, "The level's name, as the player sees it.");
    put.put(
        "LevelDef.width", Unit.E, "The width of the playing field, which spans x from 0 to this.");
    put.put(
        "LevelDef.height",
        Unit.E,
        "The height of the playing field, which spans y from 0 to this.");
    put.put("LevelDef.walls", Unit.NONE, "The solid walls.");
    put.put("LevelDef.bodies", Unit.NONE, "The planets and moons.");
    put.put("LevelDef.freeBodies", Unit.NONE, "The loose objects, such as stones and asteroids.");
    put.put("LevelDef.spawns", Unit.NONE, "The start points, where ships start and come back.");
    put.put(
        "LevelDef.uniformGravity",
        Unit.E_PER_SECOND_SQUARED,
        "A pull in a fixed direction over the whole field, added to the pull of the bodies, as in"
            + " a cave. Zero for none.");
    put.put("LevelDef.deadlyWalls", Unit.NONE, "Whether any touch of a wall destroys a ship.");
    put.put(
        "LevelDef.description",
        Unit.NONE,
        "What the level is about, as the player reads it. It should say what gravity is for here.");
    put.put("LevelDef.builder", Unit.NONE, "Who built the level.");
    put.put(
        "LevelDef.edge",
        Unit.NONE,
        "What the edge of the field does: a wall nothing passes, a wrap to the other side, or a soft"
            + " edge where a growing force pushes back.");
    put.put(
        "LevelDef.drag",
        Unit.PER_SECOND,
        "The share of its speed an object loses each second, below 1. Zero for none.");
    put.put(
        "LevelDef.fuel",
        Unit.NONE,
        "How much fuel the ships have: unlimited, a full tank, or a scarce share of one.");
    put.put("LevelDef.modes", Unit.NONE, "The modes the level can be played in; at least one.");
    put.put(
        "LevelDef.gravityRole",
        Unit.NONE,
        "What gravity is for in the level: a sling, a shelter, an obstacle, a resource, or nothing.");
    put.put(
        "LevelDef.music",
        Unit.NONE,
        "The music the level is played to, in three layers that follow the play: calm, tension and"
            + " battle. None for silence.");
    put.put(
        "LevelDef.dust",
        Unit.NONE,
        "How thick the star dust lies: grains per square of 1000 e by 1000 e, 0 for none. The dust"
            + " is drawn toward the bodies and swirls round them; it is only seen.");
    put.put(
        "LevelDef.minView",
        Unit.E,
        "The closest the camera comes: the distance from the middle of the picture to its top.");
    put.put(
        "LevelDef.maxView",
        Unit.E,
        "The farthest the camera goes by itself, in the same measure as the closest.");
    put.put("LevelDef.gravityPoints", Unit.NONE, "Sources of gravity without a body.");
    put.put("LevelDef.pads", Unit.NONE, "Landing pads and stations.");
    put.put("LevelDef.zones", Unit.NONE, "Areas with rules of their own.");
    put.put("LevelDef.gates", Unit.NONE, "The gates of a race.");
    put.put("LevelDef.turrets", Unit.NONE, "Cannon turrets, which aim and fire by themselves.");
    put.put("LevelDef.pickups", Unit.NONE, "Pickups, taken by the first ship that touches them.");
    put.put("LevelDef.containers", Unit.NONE, "Explosive containers.");
    put.put("LevelDef.mines", Unit.NONE, "Mines, which go off when a ship comes near.");
    put.put(
        "LevelDef.enemies",
        Unit.NONE,
        "Ships the computer flies, each with a behaviour: in play from the start, or coming in with"
            + " its group.");
    put.put("LevelDef.paths", Unit.NONE, "Paths that ships the computer flies can follow.");
    put.put(
        "LevelDef.waves",
        Unit.NONE,
        "The attacks of the mode Waves, in order: the groups each sends in. None for a level not"
            + " made for that mode.");
    put.put(
        "LevelDef.doors", Unit.NONE, "Doors and locks, which a mission's events open and close.");
    put.put("LevelDef.cargo", Unit.NONE, "Cargo, which a ship carries on its tether.");
    put.put("LevelDef.flags", Unit.NONE, "The teams' flags of the mode flag, one for each team.");
    put.put(
        "LevelDef.balls",
        Unit.NONE,
        "The ball of the mode ball, which a ship pulls on its tether.");
    put.put(
        "LevelDef.crystals",
        Unit.NONE,
        "The crystals of the mode collect, brought home for points.");
    put.put(
        "LevelDef.bases",
        Unit.NONE,
        "The teams' bases: where a flag stands and is brought, crystals are brought, and the goals"
            + " of the mode ball.");
    put.put(
        "LevelDef.holdZones",
        Unit.NONE,
        "The zones of the mode hold, round a place or round a body they go round with.");
    put.put(
        "LevelDef.motherShips",
        Unit.NONE,
        "Mother ships: large ships in parts, with turrets and a hangar, that move by themselves.");
    put.put(
        "LevelDef.decor",
        Unit.NONE,
        "Decor: lines behind and in front of the play field, without physics, each moving at a"
            + " speed of its own against the camera.");
    put.put(
        "LevelDef.wormholes",
        Unit.NONE,
        "Wormholes: mouths in pairs; what comes in at one comes out at the other, as fast as it"
            + " came.");
    put.put("Point.x", Unit.NONE, "The part to the right, in the unit of the field that holds it.");
    put.put("Point.y", Unit.NONE, "The part upward, in the unit of the field that holds it.");
  }

  private static void objects(Map<String, Text> texts) {
    Put put = (key, unit, description) -> texts.put(key, new Text(unit, description));
    put.put("WallDef.id", Unit.NONE, "The wall's name, which no other object in the level has.");
    put.put(
        "WallDef.points",
        Unit.E,
        "The corners in order, at least three. The last connects back to the first.");
    put.put("WallDef.material", Unit.NONE, "How the wall bounces, rubs, hurts and wears.");
    put.put(
        "Material.bounce",
        Unit.FACTOR,
        "Times the tuning value wall.restitution: how much of the speed toward the wall comes"
            + " back. 1 is the standard wall.");
    put.put(
        "Material.friction",
        Unit.FACTOR,
        "Times the tuning value wall.friction: how much the wall takes of the speed along it.");
    put.put(
        "Material.damage",
        Unit.FACTOR,
        "Times the tuning value damage.wallFactor: how much a hard touch hurts.");
    put.put(
        "Material.toughness",
        Unit.POINTS,
        "What each piece of the wall, 16 e square, takes from shots, blasts and hard touches before"
            + " it breaks off. Zero for a wall that does not wear.");

    put.put("BodyDef.id", Unit.NONE, "The body's name, which no other object in the level has.");
    put.put("BodyDef.x", Unit.E, "x of the centre at time zero. An orbit decides over it.");
    put.put("BodyDef.y", Unit.E, "y of the centre at time zero. An orbit decides over it.");
    put.put("BodyDef.radius", Unit.E, "Where the solid surface is.");
    put.put("BodyDef.surfaceGravity", Unit.E_PER_SECOND_SQUARED, "The pull at the surface.");
    put.put(
        "BodyDef.falloff",
        Unit.NONE,
        "How fast the pull weakens with distance, 0 to 3. At 2 it weakens as Newton has it.");
    put.put(
        "BodyDef.range",
        Unit.E,
        "The distance from the centre beyond which the body pulls nothing. The pull fades to zero"
            + " over the last fifth.");
    put.put(
        "BodyDef.orbit",
        Unit.NONE,
        "The circle the body follows, or none for a body that stands still.");
    put.put(
        "BodyDef.slingBonus",
        Unit.SHARE,
        "The share of its speed a ship gains when it has swung half way round the body and leaves"
            + " it, 0 to 0.5. Zero for none.");
    put.put(
        "BodyDef.star",
        Unit.NONE,
        "What makes the body a star: its surface destroys a ship that touches it, and its heat"
            + " hurts a ship near it. None for a planet or moon.");
    put.put(
        "StarDef.heat",
        Unit.POINTS_PER_SECOND,
        "The hull and shield a ship at the surface loses each second. It falls evenly to nothing"
            + " at the reach.");
    put.put(
        "StarDef.reach",
        Unit.E,
        "The distance from the centre beyond which the heat hurts nothing; beyond the surface.");
    put.put(
        "BodyDef.atmosphere",
        Unit.NONE,
        "The body's shell of air, which slows what moves through it against the body. None for a"
            + " body without air.");
    put.put("AtmosphereDef.height", Unit.E, "How far the shell of air reaches above the surface.");
    put.put(
        "AtmosphereDef.drag",
        Unit.PER_SECOND,
        "How hard the air slows what moves through it against the body: the share of the speed"
            + " lost in a second is 1 - e^(-drag). Above 0, at most 10.");
    put.put("OrbitDef.around", Unit.NONE, "The body this one circles, or none for a fixed point.");
    put.put(
        "OrbitDef.centerX", Unit.E, "x of the fixed point circled. Not used when circling a body.");
    put.put(
        "OrbitDef.centerY", Unit.E, "y of the fixed point circled. Not used when circling a body.");
    put.put(
        "OrbitDef.radius", Unit.E, "The distance from the centre circled to the body's centre.");
    put.put(
        "OrbitDef.periodSeconds",
        Unit.SECONDS,
        "The time for one lap. Negative for one clockwise.");
    put.put(
        "OrbitDef.phaseDegrees",
        Unit.DEGREES,
        "Where on the circle the body is at time zero, counter-clockwise from the x axis.");

    put.put(
        "FreeBodyDef.id", Unit.NONE, "The object's name, which no other object in the level has.");
    put.put("FreeBodyDef.x", Unit.E, "x of the centre at time zero.");
    put.put("FreeBodyDef.y", Unit.E, "y of the centre at time zero.");
    put.put("FreeBodyDef.velocityX", Unit.E_PER_SECOND, "The velocity to the right at time zero.");
    put.put("FreeBodyDef.velocityY", Unit.E_PER_SECOND, "The velocity upward at time zero.");
    put.put("FreeBodyDef.radius", Unit.E, "The radius of the circle it collides with.");
    put.put(
        "FreeBodyDef.mass", Unit.MASS, "Its mass, which decides how hard it pushes and is pushed.");
    put.put(
        "FreeBodyDef.hull",
        Unit.POINTS,
        "What it takes to destroy it, as an asteroid. Zero for an object that cannot be destroyed.");
    put.put(
        "FreeBodyDef.shape",
        Unit.E,
        "Its outline around its centre, as drawn. None for a round object.");
    put.put(
        "FreeBodyDef.anchored",
        Unit.NONE,
        "Whether it stays where it is: nothing pushes or pulls it. It starts at rest.");
    put.put(
        "FreeBodyDef.resets",
        Unit.NONE,
        "Whether it is put back where it started, at rest and whole, once it is destroyed, caught"
            + " inside a body or gone beyond a soft edge.");

    put.put("SpawnDef.x", Unit.E, "x of the ship's centre.");
    put.put("SpawnDef.y", Unit.E, "y of the ship's centre.");
    put.put(
        "SpawnDef.headingDegrees",
        Unit.DEGREES,
        "The way the nose points, counter-clockwise from the x axis.");
    put.put(
        "SpawnDef.team",
        Unit.NONE,
        "In a match of two teams, the team whose ships start and come back here; -1 for every"
            + " team.");

    put.put("GravityPointDef.id", Unit.NONE, "The point's name, which no other object has.");
    put.put("GravityPointDef.x", Unit.E, "x of the point.");
    put.put("GravityPointDef.y", Unit.E, "y of the point.");
    put.put(
        "GravityPointDef.coreRadius",
        Unit.E,
        "Within this distance the pull is at full strength. Beyond it, it falls off with the"
            + " square of the distance.");
    put.put(
        "GravityPointDef.strength",
        Unit.E_PER_SECOND_SQUARED,
        "The pull at the core's edge, toward the point. Negative pushes away.");
    put.put(
        "GravityPointDef.range",
        Unit.E,
        "Beyond this distance the point pulls nothing. The pull fades to zero over the last fifth.");

    put.put("PadDef.id", Unit.NONE, "The pad's name, which no other object in the level has.");
    put.put("PadDef.x", Unit.E, "x of the middle of the pad's top.");
    put.put("PadDef.y", Unit.E, "y of the pad's top, which a ship lands on.");
    put.put("PadDef.width", Unit.E, "The width of the top.");
    put.put("PadDef.team", Unit.NONE, "The team the pad serves, or -1 for every team.");
    put.put(
        "PadDef.services",
        Unit.NONE,
        "What the pad does: fills the tank, mends the hull, changes equipment, or is where a ship"
            + " comes back.");

    put.put("ZoneDef.id", Unit.NONE, "The zone's name, which no other object in the level has.");
    put.put(
        "ZoneDef.points",
        Unit.E,
        "The corners in order, at least three. What lies inside feels the zone.");
    put.put(
        "ZoneDef.gravity",
        Unit.E_PER_SECOND_SQUARED,
        "A pull in a fixed direction inside the zone, added to the rest.");
    put.put(
        "ZoneDef.drag",
        Unit.PER_SECOND,
        "The share of its speed an object inside loses each second, added to the level's.");
    put.put(
        "ZoneDef.current",
        Unit.E_PER_SECOND,
        "A flow inside the zone, which objects are drawn to move with. It needs drag.");
    put.put(
        "ZoneDef.damage",
        Unit.POINTS_PER_SECOND,
        "The hull and shield a ship inside loses each second.");
    put.put("ZoneDef.noFire", Unit.NONE, "Whether no weapon may be fired inside.");

    put.put("GateDef.id", Unit.NONE, "The gate's name, which no other object in the level has.");
    put.put("GateDef.number", Unit.NONE, "Its place in the order of the race, from 1.");
    put.put("GateDef.x", Unit.E, "x of the middle of the line.");
    put.put("GateDef.y", Unit.E, "y of the middle of the line.");
    put.put(
        "GateDef.directionDegrees",
        Unit.DEGREES,
        "The way a ship must pass, counter-clockwise from the x axis. The line lies across it.");
    put.put("GateDef.width", Unit.E, "The length of the line.");

    put.put("TurretDef.id", Unit.NONE, "The turret's name, which no other object has.");
    put.put("TurretDef.x", Unit.E, "x of the turret's centre.");
    put.put("TurretDef.y", Unit.E, "y of the turret's centre.");
    put.put(
        "TurretDef.team",
        Unit.NONE,
        "The team it belongs to, whose ships it never aims at; -1 to aim at every ship.");
    put.put(
        "TurretDef.weapon",
        Unit.NONE,
        "The weapon it fires, by name. Its shot's speed and life decide how far it reaches.");
    put.put(
        "TurretDef.directionDegrees",
        Unit.DEGREES,
        "The middle of its field of view, counter-clockwise from the x axis.");
    put.put(
        "TurretDef.fieldOfViewDegrees",
        Unit.DEGREES,
        "How wide its field of view is, centred on its direction; 360 to see all round.");
    put.put("TurretDef.turnRate", Unit.DEGREES_PER_SECOND, "How fast the barrel turns.");
    put.put(
        "TurretDef.hull",
        Unit.POINTS,
        "What it takes to destroy it. Zero for a turret that cannot be destroyed.");

    put.put("PickupDef.id", Unit.NONE, "The pickup's name, which no other object has.");
    put.put("PickupDef.x", Unit.E, "x of its centre.");
    put.put("PickupDef.y", Unit.E, "y of its centre.");
    put.put("PickupDef.fuel", Unit.NONE, "The fuel it gives, up to a full tank. Zero for none.");
    put.put(
        "PickupDef.energy",
        Unit.POINTS,
        "The energy it gives, up to the ship's most. Zero for none.");
    put.put(
        "PickupDef.weapon",
        Unit.NONE,
        "The weapon whose rounds it gives, by name. Empty when it gives no rounds.");
    put.put(
        "PickupDef.rounds",
        Unit.NONE,
        "The rounds of that weapon it gives, to a ship that carries it, up to its magazine.");
    put.put(
        "PickupDef.mass",
        Unit.FACTOR,
        "What the ship's mass is multiplied by for a while: below 1 lighter, above 1 heavier.");
    put.put(
        "PickupDef.size",
        Unit.FACTOR,
        "What the ship's size is multiplied by for a while: below 1 smaller, above 1 larger.");

    put.put("ContainerDef.id", Unit.NONE, "The container's name, which no other object has.");
    put.put("ContainerDef.x", Unit.E, "x of its centre at the start.");
    put.put("ContainerDef.y", Unit.E, "y of its centre at the start.");
    put.put("ContainerDef.radius", Unit.E, "The radius of the circle it collides with.");
    put.put(
        "ContainerDef.mass",
        Unit.MASS,
        "Its mass, which decides how hard it pushes and is pushed.");
    put.put("ContainerDef.hull", Unit.POINTS, "The damage it takes before it blows up.");
    put.put(
        "ContainerDef.strength",
        Unit.IMPULSE,
        "The push of its blast's shockwave. The stronger, the farther it reaches.");
    put.put(
        "ContainerDef.anchored",
        Unit.NONE,
        "Whether it stays where it is: nothing pushes or pulls it.");
    put.put(
        "ContainerDef.resets",
        Unit.NONE,
        "Whether it is put back where it started, whole, once it has blown up, been caught inside a"
            + " body or gone beyond a soft edge.");

    put.put("MineDef.id", Unit.NONE, "The mine's name, which no other object has.");
    put.put("MineDef.x", Unit.E, "x of its centre at the start.");
    put.put("MineDef.y", Unit.E, "y of its centre at the start.");
    put.put(
        "MineDef.anchored",
        Unit.NONE,
        "Whether it stays where it is laid; otherwise it falls in gravity and can be pushed.");
    put.put(
        "MineDef.team",
        Unit.NONE,
        "The team whose ships it lets pass; -1 to go off for every ship.");
    put.put("MineDef.trigger", Unit.E, "How near a ship must come to set it off.");
    put.put(
        "MineDef.strength",
        Unit.IMPULSE,
        "The push of its blast's shockwave. The stronger, the farther it reaches.");

    put.put(
        "EnemyDef.id",
        Unit.NONE,
        "The ship's name, which no other object has. Another ship escorts it by this name.");
    put.put("EnemyDef.ship", Unit.NONE, "The ship class it flies, by name, such as enemy-drone.");
    put.put("EnemyDef.x", Unit.E, "x of its centre where it starts or comes in.");
    put.put("EnemyDef.y", Unit.E, "y of its centre where it starts or comes in.");
    put.put(
        "EnemyDef.headingDegrees",
        Unit.DEGREES,
        "The way its nose points there, counter-clockwise from the x axis.");
    put.put(
        "EnemyDef.team",
        Unit.NONE,
        "Its team: it fights the ships of every other team. The players of Waves are team 0.");
    put.put(
        "EnemyDef.behaviour",
        Unit.NONE,
        "Its task: follow a path, guard a zone, escort another ship, hunt, or flee.");
    put.put(
        "EnemyDef.path",
        Unit.NONE,
        "The path it follows, by name, when its behaviour is to follow one. Empty otherwise.");
    put.put(
        "EnemyDef.zone",
        Unit.NONE,
        "The zone it guards, by name, when its behaviour is to guard. Empty otherwise.");
    put.put(
        "EnemyDef.escort",
        Unit.NONE,
        "The ship it escorts, by name, when its behaviour is to escort. Empty otherwise.");
    put.put(
        "EnemyDef.group",
        Unit.NONE,
        "The group it comes in with when a wave sends the group in. Empty for a ship in play from"
            + " the start.");

    put.put("DecorDef.id", Unit.NONE, "The decor's name, which no other object has.");
    put.put(
        "DecorDef.layer",
        Unit.NONE,
        "Behind the play field, under everything of it, or in front of it, over everything.");
    put.put(
        "DecorDef.parallax",
        Unit.NONE,
        "How much slower behind, or faster in front, than the field it moves against the camera:"
            + " 0 with the field, 0.5 at half or one and a half its speed. Less than 1.");
    put.put("DecorDef.points", Unit.E, "The line's points in order, at least two.");
    put.put(
        "DecorDef.closed",
        Unit.NONE,
        "Whether the line goes on from the last point to the first; an outline is never filled.");
    put.put(
        "DecorDef.colour",
        Unit.NONE,
        "White, as the stars, or the blue of what is solid; never a player's or a warning's.");
    put.put(
        "DecorDef.strength",
        Unit.NONE,
        "How strongly it is drawn: above 0 and at most "
            + DecorDef.MOST_STRENGTH
            + ", so that it is never taken for a wall.");
    put.put("WormholeDef.id", Unit.NONE, "The mouth's name, which no other object has.");
    put.put("WormholeDef.x", Unit.E, "x of the mouth's centre.");
    put.put("WormholeDef.y", Unit.E, "y of the mouth's centre.");
    put.put(
        "WormholeDef.radius",
        Unit.E,
        "How far from the centre something is taken in; it comes out at the same share of the"
            + " pair's.");
    put.put(
        "WormholeDef.pair",
        Unit.NONE,
        "The mouth it leads to, by name, which names this one back.");
    put.put("PathDef.id", Unit.NONE, "The path's name, which no other object has.");
    put.put("PathDef.points", Unit.E, "The points in order, at least two.");
    put.put(
        "PathDef.loop",
        Unit.NONE,
        "Whether a ship flies on from the last point to the first; otherwise it turns at each end.");

    put.put(
        "WaveDef.groups",
        Unit.NONE,
        "The groups the wave sends in, by name. A group named twice comes in twice.");
    put.put(
        "WaveDef.pause",
        Unit.SECONDS,
        "The time between the wave before being beaten, or the start, and this one.");

    put.put("DoorDef.id", Unit.NONE, "The door's name, which no other object has.");
    put.put("DoorDef.x", Unit.E, "x of its frame end, where it draws back to as it opens.");
    put.put("DoorDef.y", Unit.E, "y of its frame end.");
    put.put("DoorDef.toX", Unit.E, "x of its far end, which it reaches when closed.");
    put.put("DoorDef.toY", Unit.E, "y of its far end.");
    put.put("DoorDef.width", Unit.E, "How thick the door is, across its length.");
    put.put(
        "DoorDef.open",
        Unit.NONE,
        "Whether it is open at the start; otherwise closed. A mission's events open and close it.");
    put.put(
        "DoorDef.speed",
        Unit.E_PER_SECOND,
        "How fast its end moves as it opens or closes. Closing, it waits for what is in its way.");

    put.put("CargoDef.id", Unit.NONE, "The cargo's name, which no other object has.");
    put.put("CargoDef.x", Unit.E, "x of its centre at the start, where it lies at rest.");
    put.put("CargoDef.y", Unit.E, "y of its centre at the start.");
    put.put("CargoDef.radius", Unit.E, "The radius of the circle it collides with.");
    put.put("CargoDef.mass", Unit.MASS, "Its mass, which the tether drags the ship with.");
    put.put(
        "CargoDef.fragility",
        Unit.FACTOR,
        "What the damage of a knock, a shot or a wave is multiplied by: 0 for a cargo that cannot"
            + " be hurt, 1 for one hurt as a ship's hull is.");

    put.put("FlagDef.id", Unit.NONE, "The flag's name, which no other object has.");
    put.put("FlagDef.x", Unit.E, "x of its home, in a base of its team, where it stands.");
    put.put("FlagDef.y", Unit.E, "y of its home.");
    put.put("FlagDef.radius", Unit.E, "The radius of the circle it collides with and is taken by.");
    put.put("FlagDef.mass", Unit.MASS, "Its mass, which makes the ship that carries it heavier.");
    put.put("FlagDef.team", Unit.NONE, "The team it belongs to: 0 or 1.");

    put.put("BallDef.id", Unit.NONE, "The ball's name, which no other object has.");
    put.put("BallDef.x", Unit.E, "x of its home, where it lies at the start and after a goal.");
    put.put("BallDef.y", Unit.E, "y of its home.");
    put.put("BallDef.radius", Unit.E, "The radius of the circle it collides with.");
    put.put("BallDef.mass", Unit.MASS, "Its mass, which the tether drags the ship with.");

    put.put("CrystalDef.id", Unit.NONE, "The crystal's name, which no other object has.");
    put.put("CrystalDef.x", Unit.E, "x of its home, where it stands until a ship takes it.");
    put.put("CrystalDef.y", Unit.E, "y of its home.");
    put.put(
        "CrystalDef.radius", Unit.E, "The radius of the circle it collides with and is taken by.");
    put.put(
        "CrystalDef.mass", Unit.MASS, "Its mass, which makes the ship that carries it heavier.");

    put.put("BaseDef.id", Unit.NONE, "The base's name, which no other object has.");
    put.put("BaseDef.x", Unit.E, "x of its middle.");
    put.put("BaseDef.y", Unit.E, "y of its middle.");
    put.put(
        "BaseDef.radius",
        Unit.E,
        "How far from its middle a ship's or a ball's centre counts as inside it.");
    put.put(
        "BaseDef.team",
        Unit.NONE,
        "The team it belongs to; -1 for a base of every team, where anyone brings crystals.");

    put.put("HoldZoneDef.id", Unit.NONE, "The zone's name, which no other object has.");
    put.put("HoldZoneDef.x", Unit.E, "x of the ring's middle when it goes round no body.");
    put.put("HoldZoneDef.y", Unit.E, "y of the ring's middle when it goes round no body.");
    put.put(
        "HoldZoneDef.body",
        Unit.NONE,
        "The body whose middle is the ring's, which it goes round with; empty for the place.");
    put.put("HoldZoneDef.inner", Unit.E, "The ring's inner radius; 0 for a disc.");
    put.put("HoldZoneDef.outer", Unit.E, "The ring's outer radius, beyond the inner.");

    put.put(
        "MotherShipDef.id",
        Unit.NONE,
        "The mother ship's name, which no other object has. Its parts are named after it.");
    put.put(
        "MotherShipDef.ship",
        Unit.NONE,
        "Its ship class, by name, one with parts, such as enemy-carrier.");
    put.put("MotherShipDef.x", Unit.E, "x of its centre where it starts.");
    put.put("MotherShipDef.y", Unit.E, "y of its centre where it starts.");
    put.put(
        "MotherShipDef.headingDegrees",
        Unit.DEGREES,
        "The way its nose points there, counter-clockwise from the x axis.");
    put.put(
        "MotherShipDef.team",
        Unit.NONE,
        "Its team: its turrets and fighters spare that team's ships. A mission's player is team 0.");
    put.put(
        "MotherShipDef.behaviour",
        Unit.NONE,
        "How it moves: guard where it is, follow a path, or hunt the nearest ship it sees.");
    put.put(
        "MotherShipDef.path",
        Unit.NONE,
        "The path it follows, by name, when its behaviour is to follow one. Empty otherwise.");
  }
}
