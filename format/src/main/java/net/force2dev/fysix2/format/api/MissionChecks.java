package net.force2dev.fysix2.format.api;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;

/**
 * Checks a mission (docs/adr/0067): that it is well formed by itself ({@link #structure}), and that
 * what it names is in its level, of the right kind ({@link #references}, FX_R10.12). Whether its
 * places can be flown to, and its ship class flown, is the simulation's check, which knows the
 * rules.
 */
public final class MissionChecks {

  /** The largest number, either way, a mission may hold, as for a level. */
  private static final double MAX_NUMBER = 1_000_000;

  /** The longest a mission may last, and the longest delay of an event: ten hours. */
  private static final double MAX_SECONDS = 36_000;

  /** The most lives a player may start with. */
  private static final int MAX_LIVES = 99;

  /** The most a gravity source's strength may be multiplied by. */
  private static final double MAX_GRAVITY_FACTOR = 4;

  /** The strongest blast an event may set off, as for a container or a mine. */
  private static final double MAX_BLAST = 20_000;

  /** The farthest a blast set off by an event may reach, in e. */
  private static final double MAX_REACH = 20_000;

  /** The longest the camera may stay at a place, in seconds. */
  private static final double MAX_CAMERA = 60;

  /** The most of anything a goal may count. */
  private static final int MAX_COUNT = 1000;

  private MissionChecks() {}

  /**
   * Rejects a malformed mission: a value missing or of no meaning, a name used twice, a field set
   * that its type does not use, a name of the mission's own that is not there, a mission that can
   * never be won, or a required goal that is hidden and never shown.
   *
   * @param mission the mission
   * @param source the file's name, for the message
   * @return the same mission
   * @throws FormatException naming the file and the first field that is wrong
   */
  public static MissionDef structure(MissionDef mission, String source) {
    new Structure(mission, source).check();
    return mission;
  }

  /**
   * Lists what a well-formed mission names that its level lacks, or has of another kind: a place to
   * reach that is no zone, gate or pad, an object to destroy that cannot be destroyed, a group no
   * computer ship belongs to, and so on (FX_R10.12). It never throws: a mission or level the format
   * would refuse gives the format's message as its one problem.
   *
   * @param mission the mission
   * @param level its level
   * @return the problems, each naming the mission's field; empty when every name is found
   */
  public static List<String> references(MissionDef mission, LevelDef level) {
    List<String> problems = new ArrayList<>();
    if (level == null) {
      problems.add("the mission has no level");
      return problems;
    }
    try {
      structure(mission, "the mission");
      LevelChecks.structure(level, "the level");
    } catch (FormatException e) {
      return failed(e, problems);
    }
    new References(mission, level, problems).check();
    return problems;
  }

  /** Hands the format's refusal on to the caller as the one problem that can be judged. */
  private static List<String> failed(FormatException e, List<String> problems) {
    problems.add(e.getMessage());
    return problems;
  }

  /** The well-formedness check, field by field. */
  private static final class Structure {

    private final MissionDef mission;
    private final String source;

    Structure(MissionDef mission, String source) {
      this.mission = mission;
      this.source = source;
    }

    void check() {
      require(mission != null, "the file must hold a mission");
      require(
          mission.formatVersion() == FormatVersion.MISSION,
          "formatVersion: this game reads version " + FormatVersion.MISSION);
      text(mission.name(), "name", false);
      text(mission.level(), "level", false);
      text(mission.briefing(), "briefing", true);
      start(mission.start());
      require(
          mission.timeLimit() >= 0 && mission.timeLimit() <= MAX_SECONDS,
          "timeLimit: 0 to " + (long) MAX_SECONDS + " s");
      names(mission.counters(), "counters");
      names(mission.flags(), "flags");
      names(mission.timers(), "timers");
      list(mission.texts(), "texts");
      List<String> textIds = new ArrayList<>();
      for (MissionDef.Text text : mission.texts()) {
        unique(textIds, text == null ? null : text.id(), "texts");
        text(text.text(), "texts[" + text.id() + "].text", true);
      }
      list(mission.goals(), "goals");
      List<String> goalIds = new ArrayList<>();
      for (MissionDef.Goal goal : mission.goals()) {
        unique(goalIds, goal == null ? null : goal.id(), "goals");
        goal(goal, "goals[" + goal.id() + "]");
      }
      list(mission.events(), "events");
      List<String> eventIds = new ArrayList<>();
      for (MissionDef.Event event : mission.events()) {
        unique(eventIds, event == null ? null : event.id(), "events");
        event(event, "events[" + event.id() + "]", textIds, goalIds);
      }
      stars(mission.stars());
      text(mission.summaryWon(), "summaryWon", true);
      text(mission.summaryLost(), "summaryLost", true);
      numbers(mission, "");
      canBeWon();
      hiddenGoalsShown();
    }

    private void start(MissionDef.Start start) {
      require(start != null, "start: must be given");
      text(start.ship(), "start.ship", false);
      require(
          start.ability() != null
              && (start.ability().isEmpty() || ShipDef.EQUIPMENT.contains(start.ability())),
          "start.ability: empty for none, or one of " + ShipDef.EQUIPMENT);
      require(start.rounds() != null, "start.rounds: must be given, maybe empty");
      for (int r = 0; r < start.rounds().size(); r++) {
        require(
            start.rounds().get(r) != null && start.rounds().get(r) >= 0,
            "start.rounds[" + r + "]: must not be negative");
      }
      require(start.lives() >= 1 && start.lives() <= MAX_LIVES, "start.lives: 1 to " + MAX_LIVES);
    }

    /**
     * One to three stars, or none (FX_R10.10); no limit negative, no time beyond the longest a
     * mission may last, and each star asking no less than the one before it.
     */
    private void stars(List<MissionDef.Star> stars) {
      list(stars, "stars");
      require(stars.size() <= MissionDef.MOST_STARS, "stars: at most " + MissionDef.MOST_STARS);
      MissionDef.Star before = null;
      for (int s = 0; s < stars.size(); s++) {
        MissionDef.Star star = stars.get(s);
        String where = "stars[" + s + "]";
        require(
            star.seconds() >= 0 && star.seconds() <= MAX_SECONDS,
            where + ".seconds: 0 for any, or at most " + (long) MAX_SECONDS + " s");
        require(star.fuel() >= 0, where + ".fuel: must not be negative");
        require(star.damage() >= 0, where + ".damage: must not be negative");
        if (before != null) {
          noLess(before.seconds(), star.seconds(), where + ".seconds");
          noLess(before.fuel(), star.fuel(), where + ".fuel");
          noLess(before.damage(), star.damage(), where + ".damage");
        }
        before = star;
      }
    }

    /** A limit where the star before has one: present, and no larger (0 is none). */
    private void noLess(double before, double limit, String where) {
      require(
          before == 0 || (limit > 0 && limit <= before),
          where + ": a star asks no less than the star before it, " + before);
    }

    private void goal(MissionDef.Goal goal, String where) {
      require(
          goal.type() != null && MissionDef.Goal.TYPES.contains(goal.type()),
          where + ".type: must be one of " + MissionDef.Goal.TYPES);
      text(goal.text(), where + ".text", true);
      text(goal.place(), where + ".place", true);
      text(goal.group(), where + ".group", true);
      text(goal.body(), where + ".body", true);
      text(goal.sling(), where + ".sling", true);
      require(goal.objects() != null, where + ".objects: must be given, maybe empty");
      for (String name : goal.objects()) {
        text(name, where + ".objects", false);
      }
      require(goal.timeLimit() >= 0, where + ".timeLimit: must not be negative");
      require(goal.fuelLimit() >= 0, where + ".fuelLimit: must not be negative");
      unused(goal, where, goalFields(goal.type()), List.of("id", "type", "text"));
      switch (goal.type()) {
        case MissionDef.Goal.REACH -> {
          require(!goal.place().isEmpty(), where + ".place: the zone, gate or pad to reach");
          speeds(goal, where);
        }
        case MissionDef.Goal.DESTROY -> {
          require(
              !goal.objects().isEmpty() || !goal.group().isEmpty(),
              where + ".objects, group: the objects to destroy, or a group, or both");
          count(goal.count(), where, 0);
          require(
              goal.count() == 0 || !goal.group().isEmpty(),
              where + ".count: counts the ships of a group; there is none");
        }
        case MissionDef.Goal.PROTECT -> {
          require(!goal.objects().isEmpty(), where + ".objects: at least one to protect");
          require(goal.minHull() >= 0, where + ".minHull: must not be negative");
        }
        case MissionDef.Goal.COLLECT -> count(goal.count(), where, 1);
        case MissionDef.Goal.SURVIVE -> seconds(goal.seconds(), where);
        case MissionDef.Goal.HOLD -> {
          require(!goal.place().isEmpty(), where + ".place: the zone to hold");
          seconds(goal.seconds(), where);
        }
        case MissionDef.Goal.AEROBATICS -> {
          require(goal.minSpeed() >= 0, where + ".minSpeed: must not be negative");
          require(
              goal.body().isEmpty() == (goal.count() == 0),
              where + ".body, count: a body and how many laps round it, or neither");
          count(goal.count(), where, 0);
          require(
              goal.minSpeed() > 0 || !goal.body().isEmpty() || !goal.sling().isEmpty(),
              where + ": a speed, laps round a body or a sling, at least one");
        }
        case MissionDef.Goal.UNSEEN -> {
          require(goal.sight() > 0, where + ".sight: must be positive");
          require(goal.engineSight() >= goal.sight(), where + ".engineSight: at least the sight");
        }
        case MissionDef.Goal.DELIVER -> {
          require(!goal.objects().isEmpty(), where + ".objects: at least one cargo to deliver");
          require(!goal.place().isEmpty(), where + ".place: the zone to leave it in");
          require(goal.maxDamage() >= 0, where + ".maxDamage: must not be negative; 0 for any");
        }
        default -> throw new IllegalStateException("a type was let through: " + goal.type());
      }
    }

    private void speeds(MissionDef.Goal goal, String where) {
      require(goal.minSpeed() >= 0, where + ".minSpeed: must not be negative");
      require(goal.maxSpeed() >= 0, where + ".maxSpeed: must not be negative; 0 for none");
      require(
          goal.maxSpeed() == 0 || goal.maxSpeed() >= goal.minSpeed(),
          where + ".maxSpeed: at least the least speed");
    }

    private void count(int count, String where, int least) {
      require(
          count >= least && count <= MAX_COUNT, where + ".count: " + least + " to " + MAX_COUNT);
    }

    private void seconds(double seconds, String where) {
      require(
          seconds > 0 && seconds <= MAX_SECONDS,
          where + ".seconds: above 0 and at most " + (long) MAX_SECONDS);
    }

    private void event(
        MissionDef.Event event, String where, List<String> textIds, List<String> goalIds) {
      require(event.when() != null, where + ".when: must be given");
      require(event.conditions() != null, where + ".conditions: must be given, maybe empty");
      require(event.actions() != null, where + ".actions: must be given, maybe empty");
      require(
          event.delay() >= 0 && event.delay() <= MAX_SECONDS,
          where + ".delay: 0 to " + (long) MAX_SECONDS + " s");
      trigger(event.when(), where + ".when", goalIds);
      for (int c = 0; c < event.conditions().size(); c++) {
        condition(event.conditions().get(c), where + ".conditions[" + c + "]");
      }
      for (int a = 0; a < event.actions().size(); a++) {
        action(event.actions().get(a), where + ".actions[" + a + "]", textIds, goalIds);
      }
    }

    private void trigger(MissionDef.Trigger when, String where, List<String> goalIds) {
      require(
          when.type() != null && MissionDef.Trigger.TYPES.contains(when.type()),
          where + ".type: must be one of " + MissionDef.Trigger.TYPES);
      text(when.object(), where + ".object", true);
      text(when.zone(), where + ".zone", true);
      text(when.name(), where + ".name", true);
      text(when.option(), where + ".option", true);
      unused(when, where, triggerFields(when.type()), List.of("type"));
      switch (when.type()) {
        case MissionDef.Trigger.TIME -> {
          if (when.name().isEmpty()) {
            require(
                when.value() > 0 && when.value() <= MAX_SECONDS,
                where + ".value: every how many seconds, above 0");
          } else {
            named(mission.timers(), when.name(), where + ".name", "timer");
            require(when.value() == 0, where + ".value: a timer says when; 0");
          }
        }
        case MissionDef.Trigger.ZONE -> {
          require(!when.zone().isEmpty(), where + ".zone: the zone");
          option(when.option(), List.of("enter", "leave"), where);
        }
        case MissionDef.Trigger.DESTROYED ->
            require(!when.object().isEmpty(), where + ".object: the object");
        case MissionDef.Trigger.HULL -> require(when.value() > 0, where + ".value: above 0");
        case MissionDef.Trigger.COUNTER -> {
          named(mission.counters(), when.name(), where + ".name", "counter");
          whole(when.value(), where + ".value");
        }
        case MissionDef.Trigger.GOAL -> {
          named(goalIds, when.name(), where + ".name", "goal");
          option(when.option(), List.of("done", "failed"), where);
        }
        case MissionDef.Trigger.SPEED -> {
          require(!when.zone().isEmpty(), where + ".zone: the zone");
          require(when.value() > 0, where + ".value: the speed, above 0");
        }
        case MissionDef.Trigger.SHOCKWAVE ->
            require(!when.zone().isEmpty(), where + ".zone: the zone");
        default -> {
          // start, pickup, landed, playerDestroyed and lost need nothing more.
        }
      }
    }

    private void condition(MissionDef.Condition condition, String where) {
      require(condition != null, where + ": must be given");
      require(
          condition.type() != null && MissionDef.Condition.TYPES.contains(condition.type()),
          where + ".type: must be one of " + MissionDef.Condition.TYPES);
      text(condition.name(), where + ".name", true);
      text(condition.object(), where + ".object", true);
      text(condition.compare(), where + ".compare", true);
      unused(condition, where, conditionFields(condition.type()), List.of("type"));
      switch (condition.type()) {
        case MissionDef.Condition.COUNTER -> {
          named(mission.counters(), condition.name(), where + ".name", "counter");
          compare(condition.compare(), where);
          whole(condition.value(), where + ".value");
        }
        case MissionDef.Condition.FLAG -> {
          named(mission.flags(), condition.name(), where + ".name", "flag");
          require(
              condition.value() == 0 || condition.value() == 1,
              where + ".value: 1 for set, 0 for cleared");
        }
        case MissionDef.Condition.EXISTS, MissionDef.Condition.HAS ->
            require(!condition.object().isEmpty(), where + ".object: the object");
        case MissionDef.Condition.TIME -> {
          compare(condition.compare(), where);
          require(condition.value() >= 0, where + ".value: the time, not negative");
        }
        case MissionDef.Condition.DIFFICULTY ->
            require(
                MissionDef.DIFFICULTIES.contains(condition.name()),
                where + ".name: one of " + MissionDef.DIFFICULTIES);
        default -> throw new IllegalStateException("a type was let through: " + condition.type());
      }
    }

    private void action(
        MissionDef.Action action, String where, List<String> textIds, List<String> goalIds) {
      require(action != null, where + ": must be given");
      require(
          action.type() != null && MissionDef.Action.TYPES.contains(action.type()),
          where + ".type: must be one of " + MissionDef.Action.TYPES);
      text(action.name(), where + ".name", true);
      text(action.object(), where + ".object", true);
      text(action.option(), where + ".option", true);
      unused(action, where, actionFields(action.type()), List.of("type"));
      switch (action.type()) {
        case MissionDef.Action.TEXT -> named(textIds, action.name(), where + ".name", "text");
        case MissionDef.Action.SHOW_GOAL -> {
          named(goalIds, action.name(), where + ".name", "goal");
          option(action.option(), List.of("show", "hide"), where);
        }
        case MissionDef.Action.SET_GOAL -> {
          named(goalIds, action.name(), where + ".name", "goal");
          option(action.option(), List.of("done", "failed"), where);
        }
        case MissionDef.Action.SEND ->
            require(!action.name().isEmpty(), where + ".name: the group to send in");
        case MissionDef.Action.PICKUP -> {
          require(!action.name().isEmpty(), where + ".name: the pickup");
          option(action.option(), List.of("give", "take"), where);
        }
        case MissionDef.Action.GRAVITY -> {
          require(!action.object().isEmpty(), where + ".object: the body or gravity point");
          require(
              action.value() >= 0 && action.value() <= MAX_GRAVITY_FACTOR,
              where + ".value: 0 (off) to " + (long) MAX_GRAVITY_FACTOR);
        }
        case MissionDef.Action.ORBIT -> {
          require(!action.object().isEmpty(), where + ".object: the body");
          option(action.option(), List.of("start", "stop"), where);
        }
        case MissionDef.Action.EXPLODE -> {
          option(action.option(), List.of("explosion", "wave"), where);
          require(
              action.value() > 0 && action.value() <= MAX_BLAST,
              where + ".value: the impulse, above 0 and at most " + (long) MAX_BLAST);
          require(
              action.reach() > 0 && action.reach() <= MAX_REACH,
              where + ".reach: above 0 and at most " + (long) MAX_REACH);
        }
        case MissionDef.Action.COUNTER -> {
          named(mission.counters(), action.name(), where + ".name", "counter");
          option(action.option(), List.of("set", "add"), where);
          whole(action.value(), where + ".value");
        }
        case MissionDef.Action.FLAG -> {
          named(mission.flags(), action.name(), where + ".name", "flag");
          option(action.option(), List.of("set", "clear", "toggle"), where);
        }
        case MissionDef.Action.TIMER -> {
          named(mission.timers(), action.name(), where + ".name", "timer");
          require(
              action.value() > 0 && action.value() <= MAX_SECONDS,
              where + ".value: the timer's seconds, above 0");
        }
        case MissionDef.Action.CAMERA ->
            require(
                action.value() > 0 && action.value() <= MAX_CAMERA,
                where + ".value: seconds, above 0 and at most " + (long) MAX_CAMERA);
        case MissionDef.Action.SOUND -> {
          require(!action.name().isEmpty(), where + ".name: the sound or music");
          option(action.option(), List.of("sound", "music"), where);
        }
        case MissionDef.Action.MOVE ->
            require(!action.object().isEmpty(), where + ".object: the loose object");
        case MissionDef.Action.TURRET -> {
          require(!action.object().isEmpty(), where + ".object: the turret");
          whole(action.value(), where + ".value");
          require(action.value() >= -1, where + ".value: a team, or -1 for none");
        }
        case MissionDef.Action.END -> option(action.option(), List.of("won", "lost"), where);
        case MissionDef.Action.DOOR -> {
          require(!action.object().isEmpty(), where + ".object: the door");
          option(action.option(), List.of("open", "close"), where);
        }
        default -> {
          // checkpoint: any place; the simulation judges it.
        }
      }
    }

    /**
     * A mission that can never be won locks: it must have a required goal that can be reached as it
     * is flown, a time limit, or an event that ends it won.
     */
    private void canBeWon() {
      boolean reachable = mission.timeLimit() > 0;
      for (MissionDef.Goal goal : mission.goals()) {
        boolean holds =
            MissionDef.Goal.PROTECT.equals(goal.type())
                || MissionDef.Goal.UNSEEN.equals(goal.type());
        reachable |= goal.required() && (!holds || goal.timeLimit() > 0);
      }
      for (MissionDef.Event event : mission.events()) {
        for (MissionDef.Action action : event.actions()) {
          reachable |= MissionDef.Action.END.equals(action.type()) && "won".equals(action.option());
        }
      }
      require(
          reachable,
          "goals: the mission can never be won; give it a required goal to reach, a time limit,"
              + " or an event that ends it won");
    }

    /** A required goal that is hidden and that no event shows is never judged: it locks. */
    private void hiddenGoalsShown() {
      for (MissionDef.Goal goal : mission.goals()) {
        if (!goal.required() || !goal.hidden()) {
          continue;
        }
        boolean shown = false;
        for (MissionDef.Event event : mission.events()) {
          for (MissionDef.Action action : event.actions()) {
            shown |=
                MissionDef.Action.SHOW_GOAL.equals(action.type())
                    && "show".equals(action.option())
                    && goal.id().equals(action.name());
          }
        }
        require(
            shown,
            "goals["
                + goal.id()
                + "].hidden: a required goal no event shows is never judged, and the mission"
                + " can never be won");
      }
    }

    private void option(String option, List<String> allowed, String where) {
      require(allowed.contains(option), where + ".option: one of " + allowed);
    }

    private void compare(String compare, String where) {
      require(
          MissionDef.Condition.COMPARES.contains(compare),
          where + ".compare: one of " + MissionDef.Condition.COMPARES);
    }

    private void whole(double value, String where) {
      require(value == StrictMath.rint(value), where + ": a whole number");
    }

    private void named(List<String> among, String name, String where, String what) {
      require(
          among.contains(name), where + ": the mission has no " + what + " named '" + name + "'");
    }

    private void names(List<String> names, String where) {
      list(names, where);
      List<String> seen = new ArrayList<>();
      for (String name : names) {
        unique(seen, name, where);
      }
    }

    private void list(List<?> list, String where) {
      boolean whole = list != null;
      for (int i = 0; whole && i < list.size(); i++) {
        whole = list.get(i) != null;
      }
      require(whole, where + ": must be a list, maybe empty");
    }

    private void unique(List<String> seen, String id, String where) {
      require(id != null && !id.isBlank(), where + ": every entry needs a name");
      require(!seen.contains(id), where + "[" + id + "]: the name is used more than once");
      seen.add(id);
    }

    private void text(String value, String where, boolean mayBeEmpty) {
      require(
          value != null && (mayBeEmpty || !value.isBlank()),
          where + (mayBeEmpty ? ": must be given, maybe empty" : ": must be given"));
    }

    /**
     * A field its type does not use must be empty, zero or false, so that every field written has
     * an effect.
     */
    private void unused(Record record, String where, List<String> used, List<String> always) {
      for (RecordComponent component : record.getClass().getRecordComponents()) {
        String field = component.getName();
        if (used.contains(field) || always.contains(field)) {
          continue;
        }
        Object value = read(component, record);
        boolean empty =
            value == null
                || (value instanceof String text && text.isEmpty())
                || (value instanceof Double number && number == 0)
                || (value instanceof Integer whole && whole == 0)
                || (value instanceof Boolean on && !on)
                || (value instanceof List<?> list && list.isEmpty());
        require(empty, where + "." + field + ": not used by this type; leave it empty");
      }
    }

    /**
     * Every number must be a number, no larger than {@link #MAX_NUMBER} either way, and zero or no
     * smaller than {@link LevelChecks#SMALLEST_NUMBER} either way, as in a level.
     */
    private void numbers(Object value, String where) {
      if (value instanceof Double number) {
        require(Double.isFinite(number), where + ": must be a number, not " + number);
        require(
            StrictMath.abs(number) <= MAX_NUMBER,
            where + ": must be within " + (long) MAX_NUMBER + " either way");
        require(
            number == 0 || StrictMath.abs(number) >= LevelChecks.SMALLEST_NUMBER,
            where + ": must be 0, or at least 0.000001 either way");
      } else if (value instanceof Integer whole) {
        require(
            StrictMath.abs((long) whole) <= MAX_NUMBER,
            where + ": must be within " + (long) MAX_NUMBER + " either way");
      } else if (value instanceof Record record) {
        for (RecordComponent component : record.getClass().getRecordComponents()) {
          numbers(
              read(component, record),
              where.isEmpty() ? component.getName() : where + "." + component.getName());
        }
      } else if (value instanceof List<?> list) {
        for (int i = 0; i < list.size(); i++) {
          Object item = list.get(i);
          String id = item instanceof Record record ? idOf(record) : null;
          numbers(item, where + "[" + (id != null ? id : String.valueOf(i)) + "]");
        }
      }
    }

    private void require(boolean ok, String problem) {
      if (!ok) {
        throw new FormatException(source, problem);
      }
    }
  }

  /** A record's name, by which the checks name an entry of a list; null for one without. */
  private static String idOf(Record record) {
    for (RecordComponent component : record.getClass().getRecordComponents()) {
      if (component.getName().equals("id") && component.getType() == String.class) {
        return (String) read(component, record);
      }
    }
    return null;
  }

  private static Object read(RecordComponent component, Record record) {
    try {
      return component.getAccessor().invoke(record);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("a field of the mission cannot be read", e);
    }
  }

  /** The fields a goal of a type uses, besides its name, type, text and the common settings. */
  private static List<String> goalFields(String type) {
    List<String> common = List.of("required", "hidden", "timeLimit", "fuelLimit");
    List<String> own =
        switch (type) {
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
    List<String> all = new ArrayList<>(common);
    all.addAll(own);
    return all;
  }

  /** The fields a trigger of a type uses. */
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

  /** The fields a condition of a type uses. */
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

  /** The fields an action of a type uses. */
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

  /** The check of what the mission names in its level (FX_R10.12). */
  private static final class References {

    private final MissionDef mission;
    private final LevelDef level;
    private final List<String> problems;

    References(MissionDef mission, LevelDef level, List<String> problems) {
      this.mission = mission;
      this.level = level;
      this.problems = problems;
    }

    void check() {
      for (MissionDef.Goal goal : mission.goals()) {
        goal(goal, "goals[" + goal.id() + "]");
      }
      for (MissionDef.Event event : mission.events()) {
        String where = "events[" + event.id() + "]";
        trigger(event.when(), where + ".when");
        for (int c = 0; c < event.conditions().size(); c++) {
          condition(event.conditions().get(c), where + ".conditions[" + c + "]");
        }
        for (int a = 0; a < event.actions().size(); a++) {
          action(event.actions().get(a), where + ".actions[" + a + "]");
        }
      }
    }

    private void goal(MissionDef.Goal goal, String where) {
      switch (goal.type()) {
        case MissionDef.Goal.REACH ->
            find(goal.place(), where + ".place", "zone, gate or pad", zones(), gates(), pads());
        case MissionDef.Goal.HOLD -> find(goal.place(), where + ".place", "zone", zones());
        case MissionDef.Goal.COLLECT ->
            find(goal.place(), where + ".place", "zone or pad", zones(), pads());
        case MissionDef.Goal.DESTROY -> {
          for (String name : goal.objects()) {
            find(name, where + ".objects", "object that can be destroyed", destructible());
          }
          group(goal.group(), where + ".group");
        }
        case MissionDef.Goal.PROTECT -> {
          for (String name : goal.objects()) {
            find(name, where + ".objects", "ship or object", things());
          }
        }
        case MissionDef.Goal.AEROBATICS -> {
          find(goal.body(), where + ".body", "body", bodies());
          find(goal.sling(), where + ".sling", "body", bodies());
        }
        case MissionDef.Goal.UNSEEN -> {
          for (String name : goal.objects()) {
            find(name, where + ".objects", "computer ship", enemies());
          }
        }
        case MissionDef.Goal.DELIVER -> {
          for (String name : goal.objects()) {
            find(name, where + ".objects", "cargo", cargo());
          }
          find(goal.place(), where + ".place", "zone", zones());
        }
        default -> {
          // survive names nothing in the level.
        }
      }
    }

    private void trigger(MissionDef.Trigger when, String where) {
      find(when.zone(), where + ".zone", "zone", zones());
      switch (when.type()) {
        case MissionDef.Trigger.ZONE ->
            find(when.object(), where + ".object", "ship or loose object", movers());
        case MissionDef.Trigger.DESTROYED ->
            find(when.object(), where + ".object", "object that can be destroyed", destructible());
        case MissionDef.Trigger.HULL ->
            find(when.object(), where + ".object", "object with a hull", destructible());
        case MissionDef.Trigger.PICKUP ->
            find(when.object(), where + ".object", "pickup", pickups());
        case MissionDef.Trigger.LANDED ->
            find(when.object(), where + ".object", "pad, wall or body", pads(), walls(), bodies());
        case MissionDef.Trigger.LOST ->
            find(when.object(), where + ".object", "ship or object", things());
        case MissionDef.Trigger.DELIVERED ->
            find(when.object(), where + ".object", "cargo", cargo());
        default -> {
          // The rest name only the mission's own counters, goals and timers.
        }
      }
    }

    private void condition(MissionDef.Condition condition, String where) {
      switch (condition.type()) {
        case MissionDef.Condition.EXISTS ->
            find(
                condition.object(),
                where + ".object",
                "ship, object or pickup",
                things(),
                pickups());
        case MissionDef.Condition.HAS ->
            find(condition.object(), where + ".object", "pickup or cargo", pickups(), cargo());
        default -> {
          // The rest name only the mission's own counters and flags.
        }
      }
    }

    private void action(MissionDef.Action action, String where) {
      switch (action.type()) {
        case MissionDef.Action.SEND -> group(action.name(), where + ".name");
        case MissionDef.Action.PICKUP -> find(action.name(), where + ".name", "pickup", pickups());
        case MissionDef.Action.GRAVITY ->
            find(action.object(), where + ".object", "body or gravity point", bodies(), points());
        case MissionDef.Action.ORBIT ->
            find(action.object(), where + ".object", "body in orbit", orbiting());
        case MissionDef.Action.MOVE ->
            find(action.object(), where + ".object", "loose object, container or mine", loose());
        case MissionDef.Action.TURRET ->
            find(action.object(), where + ".object", "turret", turrets());
        case MissionDef.Action.DOOR -> find(action.object(), where + ".object", "door", doors());
        default -> {
          // The rest name only the mission's own things, or a place.
        }
      }
    }

    private void group(String group, String where) {
      if (group.isEmpty()) {
        return;
      }
      for (EnemyDef enemy : level.enemies()) {
        if (enemy.group().equals(group)) {
          return;
        }
      }
      problems.add(where + ": no computer ship of the level is of the group '" + group + "'");
    }

    @SafeVarargs
    private void find(String name, String where, String what, List<String>... among) {
      if (name.isEmpty()) {
        return;
      }
      for (List<String> names : among) {
        if (names.contains(name)) {
          return;
        }
      }
      problems.add(where + ": the level has no " + what + " named '" + name + "'");
    }

    private List<String> zones() {
      return level.zones().stream().map(ZoneDef::id).toList();
    }

    private List<String> gates() {
      return level.gates().stream().map(GateDef::id).toList();
    }

    private List<String> pads() {
      return level.pads().stream().map(PadDef::id).toList();
    }

    private List<String> walls() {
      return level.walls().stream().map(WallDef::id).toList();
    }

    private List<String> bodies() {
      return level.bodies().stream().map(BodyDef::id).toList();
    }

    private List<String> orbiting() {
      return level.bodies().stream().filter(b -> b.orbit() != null).map(BodyDef::id).toList();
    }

    private List<String> points() {
      return level.gravityPoints().stream().map(GravityPointDef::id).toList();
    }

    private List<String> pickups() {
      return level.pickups().stream().map(PickupDef::id).toList();
    }

    private List<String> enemies() {
      return level.enemies().stream().map(EnemyDef::id).toList();
    }

    private List<String> turrets() {
      return level.turrets().stream().map(TurretDef::id).toList();
    }

    private List<String> doors() {
      return level.doors().stream().map(DoorDef::id).toList();
    }

    private List<String> cargo() {
      return level.cargo().stream().map(CargoDef::id).toList();
    }

    /** The loose objects an event may move: stones, asteroids, containers, mines and cargo. */
    private List<String> loose() {
      List<String> names = new ArrayList<>();
      level.freeBodies().forEach(f -> names.add(f.id()));
      level.containers().forEach(c -> names.add(c.id()));
      level.mines().forEach(m -> names.add(m.id()));
      names.addAll(cargo());
      return names;
    }

    /** What moves and can be in a zone: the computer ships and the loose objects. */
    private List<String> movers() {
      List<String> names = new ArrayList<>(enemies());
      names.addAll(loose());
      return names;
    }

    /** Every ship and object of the level: the computer ships, loose objects and turrets. */
    private List<String> things() {
      List<String> names = movers();
      names.addAll(turrets());
      return names;
    }

    /**
     * What can be destroyed: the computer ships, asteroids, containers, mines and turrets with a
     * hull.
     */
    private List<String> destructible() {
      List<String> names = new ArrayList<>(enemies());
      level.freeBodies().stream().filter(f -> f.hull() > 0).forEach(f -> names.add(f.id()));
      level.containers().forEach(c -> names.add(c.id()));
      level.mines().forEach(m -> names.add(m.id()));
      level.turrets().stream().filter(t -> t.hull() > 0).forEach(t -> names.add(t.id()));
      // A cargo breaks when its hull, the tuning values', is used up.
      names.addAll(cargo());
      return names;
    }
  }
}
