package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * A mission, format version 1 (FX_R10.01, docs/adr/0067): a level, the goals to fulfil, the events
 * that happen on the way, the equipment the player starts with and the mission's texts. It lies in
 * a file of its own, {@code missions/<name>.json} among the game's files and {@code
 * uppdrag/<name>.json} among the player's own (docs/adr/0078), and names its level by the level's
 * path. Everything in it is filled in, not programmed (FX_R10.14); every reference to the level is
 * by the name an object has in the level (FX_R10.12).
 *
 * <p>Goals, triggers, conditions and actions are flat records: each has a {@code type} and the
 * fields every type may use. A field a type does not use is empty, zero or false; the format
 * refuses it otherwise, so that every field written has an effect.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param name the mission's name, shown to the player
 * @param level the path of its level among the game's files, such as {@code levels/prov.json}; the
 *     level must name the mode {@code mission}
 * @param briefing what the player is told before the mission starts
 * @param start what the player starts with
 * @param timeLimit seconds the mission lasts; 0 for no limit. When it is up the mission is won if
 *     no required goal is still to be reached, and lost otherwise
 * @param counters the names of the mission's counters, which start at 0 (FX_R10.05)
 * @param flags the names of the mission's flags, which start cleared (FX_R10.05)
 * @param timers the names of the mission's timers, which start stopped (FX_R10.05)
 * @param texts the texts the action {@link Action#TEXT} shows, by name
 * @param goals the goals, in the order they are listed to the player (FX_R10.02)
 * @param events the events, each of the form when, if, do, in the order they are judged (FX_R10.04)
 * @param stars the limits for one to three stars, the first star first (FX_R10.10); empty for a
 *     mission that gives none
 * @param summaryWon what the player is told after the mission when it was won (FX_R10.07); may be
 *     empty
 * @param summaryLost what the player is told after the mission when it was lost; may be empty
 */
public record MissionDef(
    int formatVersion,
    String name,
    String level,
    String briefing,
    Start start,
    double timeLimit,
    List<String> counters,
    List<String> flags,
    List<String> timers,
    List<Text> texts,
    List<Goal> goals,
    List<Event> events,
    List<Star> stars,
    String summaryWon,
    String summaryLost) {

  /** The easiest level of difficulty. */
  public static final String EASY = "easy";

  /** The middle level of difficulty. */
  public static final String MEDIUM = "medium";

  /** The hardest level of difficulty. */
  public static final String HARD = "hard";

  /** The levels of difficulty a mission is played at, which a condition can ask for. */
  public static final List<String> DIFFICULTIES = List.of(EASY, MEDIUM, HARD);

  /** The most stars a mission gives (FX_R10.10). */
  public static final int MOST_STARS = 3;

  /** Copies the lists; a list that is not given is left for the format's check to name. */
  public MissionDef {
    counters = copy(counters);
    flags = copy(flags);
    timers = copy(timers);
    texts = copy(texts);
    goals = copy(goals);
    events = copy(events);
    stars = copy(stars);
  }

  /**
   * An unchangeable copy of a list; a list that is missing or holds a gap is kept as it is, for the
   * format's check to name.
   */
  static <T> List<T> copy(List<T> list) {
    if (list == null) {
      return null;
    }
    for (T item : list) {
      if (item == null) {
        return list;
      }
    }
    return List.copyOf(list);
  }

  /**
   * What the player starts with: the ship class, its piece of equipment, its rounds and its lives.
   *
   * @param ship the ship class, by id
   * @param ability the piece of equipment carried, one of {@link ShipDef#EQUIPMENT}, or empty for
   *     none
   * @param rounds the rounds carried, one number per weapon mount of the class; empty for full
   *     magazines
   * @param lives how many ships the player has, 1 to 99; when the last is destroyed the mission is
   *     lost
   */
  public record Start(String ship, String ability, List<Integer> rounds, int lives) {

    /** Copies the list. */
    public Start {
      rounds = copy(rounds);
    }
  }

  /**
   * The limits for one star (FX_R10.10): a mission won within every limit of a star, and of every
   * star before it, earns it. A limit of 0 is none. Each star asks no less than the one before it:
   * where the one before has a limit, it has one too, no larger.
   *
   * @param seconds the most seconds the mission may have lasted when it is won; 0 for any
   * @param fuel the most fuel the player may have burnt, from the start to the win; 0 for any
   * @param damage the most damage the player's ships may have taken, the shield's and the hull's
   *     together, in points; 0 for any
   */
  public record Star(double seconds, double fuel, double damage) {}

  /**
   * A text of the mission, shown by an event.
   *
   * @param id the text's name, by which an action shows it
   * @param text the words, in the language the builder wrote them
   */
  public record Text(String id, String text) {}

  /**
   * A goal (FX_R10.02). Every goal can be required or optional, hidden until an event shows it, and
   * have a time limit and a fuel limit.
   *
   * <p>A goal is pending until it is reached or fails. A hidden goal is not judged until it is
   * shown; its limits count from then. Of the types, {@link #PROTECT} and {@link #UNSEEN} hold
   * rather than happen: they fail when broken, and are reached when their time limit is up or when
   * the mission is won.
   *
   * @param id the goal's name, by which events name it
   * @param type what is to be done: one of {@link #TYPES}
   * @param text what the player is told to do, shown in the list of goals
   * @param required true when the mission cannot be won without it; false for an optional goal
   * @param hidden true when it is not shown, nor judged, until an event shows it
   * @param timeLimit seconds from when it is shown until it fails if still pending; 0 for none. A
   *     goal that holds is reached instead
   * @param fuelLimit the most fuel the player may burn from when it is shown; 0 for no limit
   * @param place {@link #REACH}: the zone to be in, the gate to pass or the pad to land on; {@link
   *     #HOLD}: the zone; {@link #COLLECT}: the zone or pad the pickups are brought home to, or
   *     empty when taking them is enough; {@link #DELIVER}: the zone the cargo is left in
   * @param objects {@link #DESTROY}: the objects to destroy; {@link #PROTECT}: those to keep;
   *     {@link #UNSEEN}: the computer ships that keep watch, or empty for all; {@link #DELIVER}:
   *     the cargo to leave in the zone, each of them
   * @param group {@link #DESTROY}: a group of computer ships, of which {@code count} are to be
   *     destroyed; empty for none
   * @param count {@link #DESTROY}: how many of the group, 0 for all of it; {@link #COLLECT}: how
   *     many pickups; {@link #AEROBATICS}: how many whole laps round {@code body}
   * @param minSpeed {@link #REACH}: the least speed to be there with; {@link #AEROBATICS}: a speed
   *     to reach; 0 for none
   * @param maxSpeed {@link #REACH}: the most speed to be there with; 0 for none
   * @param land {@link #REACH}: true when the ship must be landed in the zone
   * @param minHull {@link #PROTECT}: the least hull each kept object may have; 0 for any
   * @param seconds {@link #SURVIVE}: how long to stay in the match; {@link #HOLD}: how long to be
   *     in the zone in all
   * @param body {@link #AEROBATICS}: the body to go round {@code count} times; empty for none
   * @param sling {@link #AEROBATICS}: the body to sling past; empty for none
   * @param sight {@link #UNSEEN}: how near a guard sees the ship gliding, in e
   * @param engineSight {@link #UNSEEN}: how near a guard sees the ship while its engine burns, in
   *     e; at least {@code sight}
   * @param maxDamage {@link #DELIVER}: the most damage a cargo may have taken, in points of its
   *     hull; more fails the goal. 0 for any
   */
  public record Goal(
      String id,
      String type,
      String text,
      boolean required,
      boolean hidden,
      double timeLimit,
      double fuelLimit,
      String place,
      List<String> objects,
      String group,
      int count,
      double minSpeed,
      double maxSpeed,
      boolean land,
      double minHull,
      double seconds,
      String body,
      String sling,
      double sight,
      double engineSight,
      double maxDamage) {

    /** Reach a place: be in a zone, pass a gate or land on a pad (FX_R10.02.01). */
    public static final String REACH = "reach";

    /** Destroy objects, or a number of a group (FX_R10.02.02). */
    public static final String DESTROY = "destroy";

    /** Keep objects until the end (FX_R10.02.03). */
    public static final String PROTECT = "protect";

    /**
     * Take a number of pickups, or bring them home (FX_R10.02.05). It fails when fewer of the
     * level's pickups than it asks for can still count, the rest lost with the ships that held them
     * (docs/adr/0097).
     */
    public static final String COLLECT = "collect";

    /** Stay in the match for a time (FX_R10.02.06). */
    public static final String SURVIVE = "survive";

    /** Be in a zone for a time in all (FX_R10.02.07). */
    public static final String HOLD = "hold";

    /** Reach a speed, go round a body or sling past one (FX_R10.02.08). */
    public static final String AEROBATICS = "aerobatics";

    /** Get by without a guard seeing the ship (FX_R10.02.09). */
    public static final String UNSEEN = "unseen";

    /** Leave a cargo in a zone, damaged no more than a limit (FX_R10.02.04). */
    public static final String DELIVER = "deliver";

    /** The goal types of this version: the nine of chapter 10's table. */
    public static final List<String> TYPES =
        List.of(REACH, DESTROY, PROTECT, DELIVER, COLLECT, SURVIVE, HOLD, AEROBATICS, UNSEEN);

    /** Copies the list. */
    public Goal {
      objects = copy(objects);
    }
  }

  /**
   * An event (FX_R10.04): when its trigger happens and every condition holds, its actions are
   * carried out, after its delay.
   *
   * @param id the event's name, shown in the log of events
   * @param when what sets it off
   * @param conditions what must all hold when it is set off; none for always
   * @param actions what is done, in order
   * @param repeat true when it happens every time; false when only the first time
   * @param delay seconds from when it is set off until its actions are done, 0 to 3600
   */
  public record Event(
      String id,
      Trigger when,
      List<Condition> conditions,
      List<Action> actions,
      boolean repeat,
      double delay) {

    /** Copies the lists. */
    public Event {
      conditions = copy(conditions);
      actions = copy(actions);
    }
  }

  /**
   * What sets an event off (FX_R10.04.01–.13, .37).
   *
   * @param type one of {@link #TYPES}
   * @param object the object it concerns, by name; empty for the player's ship ({@link #ZONE},
   *     {@link #HULL}), any pickup ({@link #PICKUP}), any surface ({@link #LANDED}), any object a
   *     goal names ({@link #LOST}) or any cargo ({@link #DELIVERED})
   * @param zone the zone it concerns ({@link #ZONE}, {@link #SPEED}, {@link #SHOCKWAVE}); for
   *     {@link #DELIVERED} the zone the cargo is left in, or empty for anywhere
   * @param name the counter ({@link #COUNTER}), goal ({@link #GOAL}) or timer ({@link #TIME}) it
   *     concerns, by name; empty for the mission's own time
   * @param value {@link #TIME}: every how many seconds of the mission's time; {@link #HULL}: the
   *     hull it goes below; {@link #COUNTER}: the value reached; {@link #SPEED}: the speed reached
   * @param option {@link #ZONE}: "enter" or "leave"; {@link #GOAL}: "done" or "failed"
   */
  public record Trigger(
      String type, String object, String zone, String name, double value, String option) {

    /** The mission begins (FX_R10.04.01). */
    public static final String START = "start";

    /**
     * A time has passed (FX_R10.04.02): every {@code value} seconds of the mission's time, or when
     * the timer named runs out.
     */
    public static final String TIME = "time";

    /** An object goes into or out of a zone (FX_R10.04.03). */
    public static final String ZONE = "zone";

    /** An object is destroyed (FX_R10.04.04). */
    public static final String DESTROYED = "destroyed";

    /** An object's hull goes below a limit (FX_R10.04.05). */
    public static final String HULL = "hull";

    /** A pickup is taken (FX_R10.04.07). */
    public static final String PICKUP = "pickup";

    /** A counter reaches a value (FX_R10.04.08). */
    public static final String COUNTER = "counter";

    /** A goal is reached or fails (FX_R10.04.09). */
    public static final String GOAL = "goal";

    /** The player lands (FX_R10.04.10). */
    public static final String LANDED = "landed";

    /** The player's ship is destroyed (FX_R10.04.11). */
    public static final String PLAYER_DESTROYED = "playerDestroyed";

    /** A speed is reached in a zone (FX_R10.04.12). */
    public static final String SPEED = "speed";

    /** A shockwave reaches a zone (FX_R10.04.13). */
    public static final String SHOCKWAVE = "shockwave";

    /**
     * An object is lost (FX_R10.04.37): the one named, or with no object named, any the mission
     * needs. A pickup a player's ship holds and has not brought home is lost with that ship when it
     * is destroyed, and only what that ship holds; a goal to collect makes every pickup of the
     * level one the mission needs (docs/adr/0091).
     */
    public static final String LOST = "lost";

    /** A cargo is left: the player lets go of it with the tether, not broken (FX_R10.04.06). */
    public static final String DELIVERED = "delivered";

    /** The triggers of this version: the thirteen of chapter 10's table, and the lost object. */
    public static final List<String> TYPES =
        List.of(
            START,
            TIME,
            ZONE,
            DESTROYED,
            HULL,
            PICKUP,
            COUNTER,
            GOAL,
            LANDED,
            PLAYER_DESTROYED,
            SPEED,
            SHOCKWAVE,
            LOST,
            DELIVERED);
  }

  /**
   * What must hold for an event to happen (FX_R10.04.14–.19).
   *
   * @param type one of {@link #TYPES}
   * @param name the counter ({@link #COUNTER}) or flag ({@link #FLAG}) by name, or the level of
   *     difficulty ({@link #DIFFICULTY}), one of {@link MissionDef#DIFFICULTIES}
   * @param object the object that must be left ({@link #EXISTS}), or the pickup or the cargo the
   *     player must hold ({@link #HAS}), by name: a cargo is held on the player's tether
   * @param compare {@link #COUNTER} and {@link #TIME}: how the value is compared, one of {@link
   *     #COMPARES}
   * @param value {@link #COUNTER}: the value compared with; {@link #FLAG}: 1 for set, 0 for
   *     cleared; {@link #TIME}: the mission's time in seconds
   */
  public record Condition(String type, String name, String object, String compare, double value) {

    /** A counter compared with a value (FX_R10.04.14). */
    public static final String COUNTER = "counter";

    /** A flag is set, or cleared (FX_R10.04.15). */
    public static final String FLAG = "flag";

    /** An object is still there (FX_R10.04.16). */
    public static final String EXISTS = "exists";

    /**
     * The player holds a pickup, or a cargo on its tether (FX_R10.04.17). A pickup lost with the
     * ship that held it, destroyed before it brought the pickup home, is held no more and never
     * comes back (docs/adr/0091).
     */
    public static final String HAS = "has";

    /** The mission's time is before or after a limit (FX_R10.04.18). */
    public static final String TIME = "time";

    /** The mission is played at a level of difficulty (FX_R10.04.19). */
    public static final String DIFFICULTY = "difficulty";

    /** The conditions of this version. */
    public static final List<String> TYPES = List.of(COUNTER, FLAG, EXISTS, HAS, TIME, DIFFICULTY);

    /** The comparisons: below, at most, equal, not equal, at least, above. */
    public static final List<String> COMPARES = List.of("<", "<=", "=", "!=", ">=", ">");
  }

  /**
   * What an event does (FX_R10.04.20–.36). Showing a text or a goal, moving the camera, and playing
   * a sound or changing the music are told by the simulation as events, for the game to carry out.
   *
   * @param type one of {@link #TYPES}
   * @param name the text ({@link #TEXT}), goal ({@link #SHOW_GOAL}, {@link #SET_GOAL}), group of
   *     computer ships ({@link #SEND}), pickup ({@link #PICKUP}), counter ({@link #COUNTER}), flag
   *     ({@link #FLAG}), timer ({@link #TIMER}) or sound or piece of music ({@link #SOUND}), by
   *     name
   * @param object the gravity source ({@link #GRAVITY}: a body or a gravity point), body ({@link
   *     #ORBIT}), loose object ({@link #MOVE}), turret ({@link #TURRET}) or door ({@link #DOOR})
   *     acted on, by name
   * @param option {@link #SHOW_GOAL}: "show" or "hide"; {@link #SET_GOAL}: "done" or "failed";
   *     {@link #ORBIT}: "start" or "stop"; {@link #EXPLODE}: {@code explosion}, which also hurts
   *     near its centre, "wave", which only pushes, or {@link #WORLD_WAVE}, a world wave that
   *     reaches the whole level and hurts near its centre (FX_R14.20, since W9 in mission format 1,
   *     docs/adr/0104); {@link #PICKUP}: "give" or "take"; {@link #COUNTER}: "set" or "add"; {@link
   *     #FLAG}: "set", "clear" or "toggle"; {@link #SOUND}: "sound" or "music"; {@link #END}: "won"
   *     or "lost"; {@link #DOOR}: "open" or "close"
   * @param x {@link #EXPLODE}, {@link #CAMERA}, {@link #CHECKPOINT}, {@link #MOVE}: x of the place
   * @param y the same places' y
   * @param value {@link #GRAVITY}: what the source's strength is multiplied by, 0 (off) to 4, 1 as
   *     the level has it; a star's heat goes with it, and a star turned off burns no more and its
   *     surface no longer destroys (docs/adr/0132); {@link #EXPLODE}: the impulse at the centre, in
   *     mass units times e/s; {@link #COUNTER}: the value set or added; {@link #TIMER}: the timer's
   *     seconds; {@link #CAMERA}: how many seconds the camera stays; {@link #CHECKPOINT}: the way
   *     the ship points when it comes back there, in degrees; {@link #TURRET}: the turret's new
   *     team, or -1 for none
   * @param reach {@link #EXPLODE}: how far the shockwave travels, in e; a world wave's reach is the
   *     level's, from its centre to the farthest corner of the field: this field is 0 and not read
   */
  public record Action(
      String type,
      String name,
      String object,
      String option,
      double x,
      double y,
      double value,
      double reach) {

    /** Show a text (FX_R10.04.20). */
    public static final String TEXT = "text";

    /** Show or hide a goal (FX_R10.04.21). */
    public static final String SHOW_GOAL = "showGoal";

    /** Set a goal as reached or failed (FX_R10.04.22). */
    public static final String SET_GOAL = "setGoal";

    /** Send in a group of computer ships (FX_R10.04.23). */
    public static final String SEND = "send";

    /** Turn a gravity source on or off, or change its strength (FX_R10.04.25). */
    public static final String GRAVITY = "gravity";

    /** Start or stop a body's orbit (FX_R10.04.26). */
    public static final String ORBIT = "orbit";

    /** Set off an explosion or a shockwave (FX_R10.04.27). */
    public static final String EXPLODE = "explode";

    /**
     * The option of {@link #EXPLODE} that sets off a world wave: a shockwave that reaches the whole
     * level, from its centre to the farthest corner of the field, and hurts near its centre as an
     * explosion does (FX_R14.20, docs/adr/0104).
     */
    public static final String WORLD_WAVE = "world";

    /** Give the player a pickup, or take one from the player (FX_R10.04.28). */
    public static final String PICKUP = "pickup";

    /** Change a counter (FX_R10.04.29). */
    public static final String COUNTER = "counter";

    /** Change a flag (FX_R10.04.29). */
    public static final String FLAG = "flag";

    /** Start a timer (FX_R10.04.30). */
    public static final String TIMER = "timer";

    /** Move the camera to a place for a while (FX_R10.04.31, FX_R08.13). */
    public static final String CAMERA = "camera";

    /** Play a sound or change the music (FX_R10.04.32). */
    public static final String SOUND = "sound";

    /** Save a checkpoint (FX_R10.04.33, FX_R10.09). */
    public static final String CHECKPOINT = "checkpoint";

    /** Move a loose object (FX_R10.04.34). */
    public static final String MOVE = "move";

    /** Change a turret's team (FX_R10.04.35). */
    public static final String TURRET = "turret";

    /** End the mission as won or lost (FX_R10.04.36). */
    public static final String END = "end";

    /** Open or close a door (FX_R10.04.24). */
    public static final String DOOR = "door";

    /** The actions of this version. */
    public static final List<String> TYPES =
        List.of(
            TEXT,
            SHOW_GOAL,
            SET_GOAL,
            SEND,
            GRAVITY,
            ORBIT,
            EXPLODE,
            PICKUP,
            COUNTER,
            FLAG,
            TIMER,
            CAMERA,
            SOUND,
            CHECKPOINT,
            MOVE,
            TURRET,
            END,
            DOOR);
  }
}
