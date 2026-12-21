package net.force2dev.fysix2.format.api;

import java.util.ArrayList;
import java.util.List;

/**
 * The fields of a mission's goals, triggers, conditions and actions, type by type (docs/adr/0067,
 * 0071): which fields a type uses, the words a field of fixed choices takes, and what a field that
 * names something names. It is the one table that the format's check ({@link MissionChecks}) and
 * the editor's forms read, so that a form offers exactly what the format takes (FX_R11.11,
 * FX_R10.14), and a name that the editor renames is found where the format looks it up (FX_R10.12).
 *
 * <p>A part is one of {@link MissionDef.Goal}, {@link MissionDef.Trigger}, {@link
 * MissionDef.Condition} and {@link MissionDef.Action}, each with a {@code type}. A field the type
 * does not use must be empty, zero or false.
 */
public final class MissionFields {

  /**
   * What a field that names something chooses among: objects of the level, of one or more kinds;
   * the groups of its computer ships; the mission's own counters, flags, timers, texts and goals;
   * or the game's sounds.
   */
  public enum Among {
    /** The level's zones. */
    ZONES(true),
    /** The level's gates. */
    GATES(true),
    /** The level's landing pads. */
    PADS(true),
    /** The level's walls. */
    WALLS(true),
    /** The level's bodies. */
    BODIES(true),
    /** The level's bodies that go round in an orbit. */
    ORBITING(true),
    /** The level's gravity points. */
    GRAVITY_POINTS(true),
    /** The level's pickups. */
    PICKUPS(true),
    /** The level's cargo. */
    CARGO(true),
    /** The level's doors. */
    DOORS(true),
    /** The level's turrets. */
    TURRETS(true),
    /** The level's computer ships. */
    SHIPS(true),
    /** What an event may move: the level's loose objects, containers, mines and cargo. */
    LOOSE(true),
    /**
     * What moves and can be in a zone: the computer ships, {@link #LOOSE} and the mother ships, and
     * their parts ({@link MissionFields#isPart}).
     */
    MOVERS(true),
    /** Every ship and object of the level: {@link #MOVERS} and the turrets. */
    THINGS(true),
    /**
     * What can be destroyed: the computer ships, the loose objects with a hull, the containers, the
     * mines, the turrets with a hull, the cargo, and the mother ships and their parts ({@link
     * MissionFields#isPart}).
     */
    DESTRUCTIBLE(true),
    /** The groups of the level's computer ships, by the names their ships carry. */
    GROUPS(false),
    /** The mission's counters. */
    COUNTERS(false),
    /** The mission's flags. */
    FLAGS(false),
    /** The mission's timers. */
    TIMERS(false),
    /** The mission's texts. */
    TEXTS(false),
    /** The mission's goals. */
    GOALS(false),
    /** The game's sounds, which the game knows and the format does not: {@link #names} is empty. */
    SOUNDS(false);

    private final boolean objects;

    Among(boolean objects) {
      this.objects = objects;
    }

    /**
     * Tells whether these are objects of the level, each with a name of its own in it, rather than
     * groups, names of the mission's own or sounds.
     *
     * @return true for objects of the level
     */
    public boolean objects() {
      return objects;
    }

    /**
     * The names there are to choose among, in the order of the level's or the mission's lists.
     *
     * @param mission the mission, for its own names
     * @param level its level, for its objects and groups
     * @return the names; empty for {@link #SOUNDS}
     */
    public List<String> names(MissionDef mission, LevelDef level) {
      List<String> names = new ArrayList<>();
      switch (this) {
        case ZONES -> level.zones().forEach(z -> names.add(z.id()));
        case GATES -> level.gates().forEach(g -> names.add(g.id()));
        case PADS -> level.pads().forEach(p -> names.add(p.id()));
        case WALLS -> level.walls().forEach(w -> names.add(w.id()));
        case BODIES -> level.bodies().forEach(b -> names.add(b.id()));
        case ORBITING ->
            level.bodies().stream().filter(b -> b.orbit() != null).forEach(b -> names.add(b.id()));
        case GRAVITY_POINTS -> level.gravityPoints().forEach(p -> names.add(p.id()));
        case PICKUPS -> level.pickups().forEach(p -> names.add(p.id()));
        case CARGO -> level.cargo().forEach(c -> names.add(c.id()));
        case DOORS -> level.doors().forEach(d -> names.add(d.id()));
        case TURRETS -> level.turrets().forEach(t -> names.add(t.id()));
        case SHIPS -> level.enemies().forEach(e -> names.add(e.id()));
        case LOOSE -> {
          level.freeBodies().forEach(f -> names.add(f.id()));
          level.containers().forEach(c -> names.add(c.id()));
          level.mines().forEach(m -> names.add(m.id()));
          level.cargo().forEach(c -> names.add(c.id()));
        }
        case MOVERS -> {
          names.addAll(SHIPS.names(mission, level));
          names.addAll(LOOSE.names(mission, level));
          level.motherShips().forEach(m -> names.add(m.id()));
        }
        case THINGS -> {
          names.addAll(MOVERS.names(mission, level));
          names.addAll(TURRETS.names(mission, level));
        }
        case DESTRUCTIBLE -> {
          names.addAll(SHIPS.names(mission, level));
          level.freeBodies().stream().filter(f -> f.hull() > 0).forEach(f -> names.add(f.id()));
          level.containers().forEach(c -> names.add(c.id()));
          level.mines().forEach(m -> names.add(m.id()));
          level.turrets().stream().filter(t -> t.hull() > 0).forEach(t -> names.add(t.id()));
          // A cargo breaks when its hull, the tuning values', is used up.
          level.cargo().forEach(c -> names.add(c.id()));
          // A mother ship is destroyed with its core (docs/adr/0084).
          level.motherShips().forEach(m -> names.add(m.id()));
        }
        case GROUPS -> {
          for (EnemyDef enemy : level.enemies()) {
            if (!enemy.group().isEmpty() && !names.contains(enemy.group())) {
              names.add(enemy.group());
            }
          }
        }
        case COUNTERS -> names.addAll(mission.counters());
        case FLAGS -> names.addAll(mission.flags());
        case TIMERS -> names.addAll(mission.timers());
        case TEXTS -> mission.texts().forEach(t -> names.add(t.id()));
        case GOALS -> mission.goals().forEach(g -> names.add(g.id()));
        case SOUNDS -> {
          // The game's own; the format does not know them.
        }
      }
      return names;
    }
  }

  /**
   * What a field names.
   *
   * @param what what it names, in words for the format's messages, such as {@code "zone, gate or
   *     pad"}
   * @param among the lists it chooses among, one or more
   */
  public record Naming(String what, List<Among> among) {

    /** Copies the list. */
    public Naming {
      among = List.copyOf(among);
    }

    /**
     * The names there are to choose among, from each list in order, each once.
     *
     * @param mission the mission
     * @param level its level
     * @return the names
     */
    public List<String> names(MissionDef mission, LevelDef level) {
      List<String> names = new ArrayList<>();
      for (Among list : among) {
        for (String name : list.names(mission, level)) {
          if (!names.contains(name)) {
            names.add(name);
          }
        }
      }
      return names;
    }

    /**
     * Tells whether it names objects of the level, by their own names in it.
     *
     * @return true when every list it chooses among is of the level's objects
     */
    public boolean objects() {
      return among.stream().allMatch(Among::objects);
    }
  }

  /**
   * Tells whether a name is that of a part of one of a level's mother ships, in a field that names
   * what moves, what exists or what can be destroyed: the mother ship's name, a full stop and a
   * part's own name ({@link MotherShipDef#partName}). The format cannot list a mother ship's parts,
   * which its ship class holds, so it takes any such name here; the simulation's check refuses a
   * part the class lacks (docs/adr/0084).
   *
   * @param naming what the field names
   * @param level the level
   * @param name the name
   * @return true when the field may name a part and the name is of a part's form
   */
  public static boolean isPart(Naming naming, LevelDef level, String name) {
    if (naming == null
        || !(naming.among().contains(Among.MOVERS)
            || naming.among().contains(Among.THINGS)
            || naming.among().contains(Among.DESTRUCTIBLE))) {
      return false;
    }
    for (MotherShipDef mother : level.motherShips()) {
      String prefix = MotherShipDef.partName(mother.id(), "");
      if (name.startsWith(prefix) && name.length() > prefix.length()) {
        return true;
      }
    }
    return false;
  }

  /** The parts of a mission that have a type and fields by it. */
  private static final List<Class<? extends Record>> PARTS =
      List.of(
          MissionDef.Goal.class,
          MissionDef.Trigger.class,
          MissionDef.Condition.class,
          MissionDef.Action.class);

  private static final Naming ZONE = naming("zone", Among.ZONES);
  private static final Naming DESTRUCTIBLE =
      naming("object that can be destroyed", Among.DESTRUCTIBLE);
  private static final Naming THING = naming("ship or object", Among.THINGS);
  private static final Naming BODY = naming("body", Among.BODIES);
  private static final Naming GROUP = naming("group", Among.GROUPS);
  private static final Naming COUNTER = naming("counter", Among.COUNTERS);
  private static final Naming FLAG = naming("flag", Among.FLAGS);
  private static final Naming TIMER = naming("timer", Among.TIMERS);
  private static final Naming GOAL = naming("goal", Among.GOALS);
  private static final Naming PICKUP = naming("pickup", Among.PICKUPS);
  private static final Naming CARGO = naming("cargo", Among.CARGO);

  private MissionFields() {}

  private static Naming naming(String what, Among... among) {
    return new Naming(what, List.of(among));
  }

  /**
   * The parts of a mission that have a type and fields by it.
   *
   * @return the goal, trigger, condition and action records
   */
  public static List<Class<? extends Record>> parts() {
    return PARTS;
  }

  /**
   * The types a part may have.
   *
   * @param part one of {@link #parts()}
   * @return its {@code TYPES}
   */
  public static List<String> types(Class<? extends Record> part) {
    if (part == MissionDef.Goal.class) {
      return MissionDef.Goal.TYPES;
    } else if (part == MissionDef.Trigger.class) {
      return MissionDef.Trigger.TYPES;
    } else if (part == MissionDef.Condition.class) {
      return MissionDef.Condition.TYPES;
    } else if (part == MissionDef.Action.class) {
      return MissionDef.Action.TYPES;
    }
    throw new IllegalArgumentException("not a part of a mission with a type: " + part);
  }

  /**
   * The fields every type of a part uses: a goal's name, type and text, and the type of the others.
   *
   * @param part one of {@link #parts()}
   * @return the fields, in the record's order
   */
  public static List<String> always(Class<? extends Record> part) {
    types(part);
    return part == MissionDef.Goal.class ? List.of("id", "type", "text") : List.of("type");
  }

  /**
   * The fields a type of a part uses besides {@link #always}: for a goal also the settings every
   * goal has, whether it is required or hidden, and its time and fuel limits (FX_R10.02).
   *
   * @param part one of {@link #parts()}
   * @param type one of the part's types
   * @return the fields, in the record's order; empty for a type that uses none, and for a type the
   *     part does not have
   */
  public static List<String> used(Class<? extends Record> part, String type) {
    types(part);
    if (part == MissionDef.Goal.class) {
      List<String> own = goalFields(type);
      if (!MissionDef.Goal.TYPES.contains(type)) {
        return List.of();
      }
      List<String> all = new ArrayList<>(List.of("required", "hidden", "timeLimit", "fuelLimit"));
      all.addAll(own);
      return List.copyOf(all);
    } else if (part == MissionDef.Trigger.class) {
      return triggerFields(type);
    } else if (part == MissionDef.Condition.class) {
      return conditionFields(type);
    }
    return actionFields(type);
  }

  /**
   * The words a field of fixed choices takes: a part's type, a trigger's or an action's option, a
   * condition's comparison, and the level of difficulty a condition asks for.
   *
   * @param part one of {@link #parts()}
   * @param type one of the part's types
   * @param field the field's name
   * @return the words, in order; empty when the field is not one of fixed choices for the type
   */
  public static List<String> choices(Class<? extends Record> part, String type, String field) {
    List<String> types = types(part);
    if (field.equals("type")) {
      return types;
    }
    if (!used(part, type).contains(field)) {
      return List.of();
    }
    if (part == MissionDef.Trigger.class && field.equals("option")) {
      return switch (type) {
        case MissionDef.Trigger.ZONE -> List.of("enter", "leave");
        case MissionDef.Trigger.GOAL -> List.of("done", "failed");
        default -> List.of();
      };
    }
    if (part == MissionDef.Condition.class) {
      if (field.equals("compare")) {
        return MissionDef.Condition.COMPARES;
      }
      if (field.equals("name") && type.equals(MissionDef.Condition.DIFFICULTY)) {
        return MissionDef.DIFFICULTIES;
      }
    }
    if (part == MissionDef.Action.class && field.equals("option")) {
      return switch (type) {
        case MissionDef.Action.SHOW_GOAL -> List.of("show", "hide");
        case MissionDef.Action.SET_GOAL -> List.of("done", "failed");
        case MissionDef.Action.ORBIT -> List.of("start", "stop");
        case MissionDef.Action.EXPLODE ->
            List.of("explosion", "wave", MissionDef.Action.WORLD_WAVE);
        case MissionDef.Action.PICKUP -> List.of("give", "take");
        case MissionDef.Action.COUNTER -> List.of("set", "add");
        case MissionDef.Action.FLAG -> List.of("set", "clear", "toggle");
        case MissionDef.Action.SOUND -> List.of("sound", "music");
        case MissionDef.Action.END -> List.of("won", "lost");
        case MissionDef.Action.DOOR -> List.of("open", "close");
        default -> List.of();
      };
    }
    return List.of();
  }

  /**
   * What a field of a type names (FX_R10.12): the objects of the level, the groups of its computer
   * ships, the mission's own names, or the game's sounds, that its name, or each name of its list,
   * must be one of. An empty name names nothing.
   *
   * @param part one of {@link #parts()}
   * @param type one of the part's types
   * @param field the field's name
   * @return what it names, or null for a field that names nothing
   */
  public static Naming naming(Class<? extends Record> part, String type, String field) {
    types(part);
    if (!used(part, type).contains(field)) {
      return null;
    }
    if (part == MissionDef.Goal.class) {
      return goalNaming(type, field);
    } else if (part == MissionDef.Trigger.class) {
      return triggerNaming(type, field);
    } else if (part == MissionDef.Condition.class) {
      return conditionNaming(type, field);
    }
    return actionNaming(type, field);
  }

  private static Naming goalNaming(String type, String field) {
    return switch (field) {
      case "place" ->
          switch (type) {
            case MissionDef.Goal.REACH ->
                naming("zone, gate or pad", Among.ZONES, Among.GATES, Among.PADS);
            case MissionDef.Goal.COLLECT -> naming("zone or pad", Among.ZONES, Among.PADS);
            default -> ZONE;
          };
      case "objects" ->
          switch (type) {
            case MissionDef.Goal.DESTROY -> DESTRUCTIBLE;
            case MissionDef.Goal.PROTECT -> THING;
            case MissionDef.Goal.UNSEEN -> naming("computer ship", Among.SHIPS);
            default -> CARGO;
          };
      case "group" -> GROUP;
      case "body", "sling" -> BODY;
      default -> null;
    };
  }

  private static Naming triggerNaming(String type, String field) {
    return switch (field) {
      case "zone" -> ZONE;
      case "name" ->
          switch (type) {
            case MissionDef.Trigger.TIME -> TIMER;
            case MissionDef.Trigger.COUNTER -> COUNTER;
            default -> GOAL;
          };
      case "object" ->
          switch (type) {
            case MissionDef.Trigger.ZONE -> naming("ship or loose object", Among.MOVERS);
            case MissionDef.Trigger.DESTROYED -> DESTRUCTIBLE;
            case MissionDef.Trigger.HULL -> naming("object with a hull", Among.DESTRUCTIBLE);
            case MissionDef.Trigger.PICKUP -> PICKUP;
            case MissionDef.Trigger.LANDED ->
                naming("pad, wall or body", Among.PADS, Among.WALLS, Among.BODIES);
            case MissionDef.Trigger.DELIVERED -> CARGO;
            default -> THING;
          };
      default -> null;
    };
  }

  private static Naming conditionNaming(String type, String field) {
    return switch (field) {
      case "name" ->
          switch (type) {
            case MissionDef.Condition.COUNTER -> COUNTER;
            case MissionDef.Condition.FLAG -> FLAG;
            default -> null;
          };
      case "object" ->
          type.equals(MissionDef.Condition.EXISTS)
              ? naming("ship, object or pickup", Among.THINGS, Among.PICKUPS)
              : naming("pickup or cargo", Among.PICKUPS, Among.CARGO);
      default -> null;
    };
  }

  private static Naming actionNaming(String type, String field) {
    return switch (field) {
      case "name" ->
          switch (type) {
            case MissionDef.Action.TEXT -> naming("text", Among.TEXTS);
            case MissionDef.Action.SHOW_GOAL, MissionDef.Action.SET_GOAL -> GOAL;
            case MissionDef.Action.SEND -> GROUP;
            case MissionDef.Action.PICKUP -> PICKUP;
            case MissionDef.Action.COUNTER -> COUNTER;
            case MissionDef.Action.FLAG -> FLAG;
            case MissionDef.Action.TIMER -> TIMER;
            default -> naming("sound", Among.SOUNDS);
          };
      case "object" ->
          switch (type) {
            case MissionDef.Action.GRAVITY ->
                naming("body or gravity point", Among.BODIES, Among.GRAVITY_POINTS);
            case MissionDef.Action.ORBIT -> naming("body in orbit", Among.ORBITING);
            case MissionDef.Action.MOVE -> naming("loose object, container or mine", Among.LOOSE);
            case MissionDef.Action.TURRET -> naming("turret", Among.TURRETS);
            default -> naming("door", Among.DOORS);
          };
      default -> null;
    };
  }

  private static List<String> goalFields(String type) {
    return switch (type) {
      case MissionDef.Goal.REACH -> List.of("place", "minSpeed", "maxSpeed", "land");
      case MissionDef.Goal.DESTROY -> List.of("objects", "group", "count");
      case MissionDef.Goal.PROTECT -> List.of("objects", "minHull");
      case MissionDef.Goal.COLLECT -> List.of("place", "count");
      case MissionDef.Goal.SURVIVE -> List.of("seconds");
      case MissionDef.Goal.HOLD -> List.of("place", "seconds");
      case MissionDef.Goal.AEROBATICS -> List.of("minSpeed", "count", "body", "sling");
      case MissionDef.Goal.UNSEEN -> List.of("objects", "sight", "engineSight");
      case MissionDef.Goal.DELIVER -> List.of("objects", "place", "maxDamage");
      default -> List.of();
    };
  }

  private static List<String> triggerFields(String type) {
    return switch (type) {
      case MissionDef.Trigger.TIME -> List.of("name", "value");
      case MissionDef.Trigger.ZONE -> List.of("object", "zone", "option");
      case MissionDef.Trigger.DESTROYED,
          MissionDef.Trigger.PICKUP,
          MissionDef.Trigger.LANDED,
          MissionDef.Trigger.LOST ->
          List.of("object");
      case MissionDef.Trigger.HULL -> List.of("object", "value");
      case MissionDef.Trigger.DELIVERED -> List.of("object", "zone");
      case MissionDef.Trigger.COUNTER -> List.of("name", "value");
      case MissionDef.Trigger.GOAL -> List.of("name", "option");
      case MissionDef.Trigger.SPEED -> List.of("zone", "value");
      case MissionDef.Trigger.SHOCKWAVE -> List.of("zone");
      default -> List.of();
    };
  }

  private static List<String> conditionFields(String type) {
    return switch (type) {
      case MissionDef.Condition.COUNTER -> List.of("name", "compare", "value");
      case MissionDef.Condition.FLAG -> List.of("name", "value");
      case MissionDef.Condition.EXISTS, MissionDef.Condition.HAS -> List.of("object");
      case MissionDef.Condition.TIME -> List.of("compare", "value");
      case MissionDef.Condition.DIFFICULTY -> List.of("name");
      default -> List.of();
    };
  }

  private static List<String> actionFields(String type) {
    return switch (type) {
      case MissionDef.Action.TEXT, MissionDef.Action.SEND -> List.of("name");
      case MissionDef.Action.SHOW_GOAL,
          MissionDef.Action.SET_GOAL,
          MissionDef.Action.PICKUP,
          MissionDef.Action.FLAG,
          MissionDef.Action.SOUND ->
          List.of("name", "option");
      case MissionDef.Action.GRAVITY, MissionDef.Action.TURRET -> List.of("object", "value");
      case MissionDef.Action.ORBIT, MissionDef.Action.DOOR -> List.of("object", "option");
      case MissionDef.Action.EXPLODE -> List.of("option", "x", "y", "value", "reach");
      case MissionDef.Action.COUNTER -> List.of("name", "option", "value");
      case MissionDef.Action.TIMER -> List.of("name", "value");
      case MissionDef.Action.CAMERA, MissionDef.Action.CHECKPOINT -> List.of("x", "y", "value");
      case MissionDef.Action.MOVE -> List.of("object", "x", "y");
      case MissionDef.Action.END -> List.of("option");
      default -> List.of();
    };
  }
}
