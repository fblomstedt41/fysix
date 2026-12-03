package net.force2dev.fysix2.sim;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.EventSink;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;

/** Builds missions and plays them, for the tests of the mission system (docs/adr/0067). */
final class MissionKit {

  private MissionKit() {}

  /** A goal under construction, with every setting empty. */
  static final class Goal {
    private final String id;
    private final String type;
    private boolean required = true;
    private boolean hidden;
    private double timeLimit;
    private double fuelLimit;
    private String place = "";
    private List<String> objects = List.of();
    private String group = "";
    private int count;
    private double minSpeed;
    private double maxSpeed;
    private boolean land;
    private double minHull;
    private double seconds;
    private String body = "";
    private String sling = "";
    private double sight;
    private double engineSight;
    private double maxDamage;

    Goal(String id, String type) {
      this.id = id;
      this.type = type;
    }

    Goal optional() {
      required = false;
      return this;
    }

    Goal hidden() {
      hidden = true;
      return this;
    }

    Goal timeLimit(double s) {
      timeLimit = s;
      return this;
    }

    Goal fuelLimit(double f) {
      fuelLimit = f;
      return this;
    }

    Goal place(String p) {
      place = p;
      return this;
    }

    Goal objects(String... names) {
      objects = List.of(names);
      return this;
    }

    Goal group(String g, int n) {
      group = g;
      count = n;
      return this;
    }

    Goal count(int n) {
      count = n;
      return this;
    }

    Goal speeds(double least, double most) {
      minSpeed = least;
      maxSpeed = most;
      return this;
    }

    Goal land() {
      land = true;
      return this;
    }

    Goal minHull(double h) {
      minHull = h;
      return this;
    }

    Goal seconds(double s) {
      seconds = s;
      return this;
    }

    Goal laps(String b, int n) {
      body = b;
      count = n;
      return this;
    }

    Goal sling(String b) {
      sling = b;
      return this;
    }

    Goal maxDamage(double most) {
      maxDamage = most;
      return this;
    }

    Goal sight(double gliding, double burning) {
      sight = gliding;
      engineSight = burning;
      return this;
    }

    MissionDef.Goal build() {
      return new MissionDef.Goal(
          id,
          type,
          "the goal " + id,
          required,
          hidden,
          timeLimit,
          fuelLimit,
          place,
          objects,
          group,
          count,
          minSpeed,
          maxSpeed,
          land,
          minHull,
          seconds,
          body,
          sling,
          sight,
          engineSight,
          maxDamage);
    }
  }

  static Goal goal(String id, String type) {
    return new Goal(id, type);
  }

  // Triggers (FX_R10.04.01–.13, .37)

  private static MissionDef.Trigger trigger(
      String type, String object, String zone, String name, double value, String option) {
    return new MissionDef.Trigger(type, object, zone, name, value, option);
  }

  static MissionDef.Trigger start() {
    return trigger(MissionDef.Trigger.START, "", "", "", 0, "");
  }

  static MissionDef.Trigger every(double seconds) {
    return trigger(MissionDef.Trigger.TIME, "", "", "", seconds, "");
  }

  static MissionDef.Trigger timerEnds(String timer) {
    return trigger(MissionDef.Trigger.TIME, "", "", timer, 0, "");
  }

  static MissionDef.Trigger enters(String object, String zone) {
    return trigger(MissionDef.Trigger.ZONE, object, zone, "", 0, "enter");
  }

  static MissionDef.Trigger leaves(String object, String zone) {
    return trigger(MissionDef.Trigger.ZONE, object, zone, "", 0, "leave");
  }

  static MissionDef.Trigger destroyed(String object) {
    return trigger(MissionDef.Trigger.DESTROYED, object, "", "", 0, "");
  }

  static MissionDef.Trigger hullBelow(String object, double hull) {
    return trigger(MissionDef.Trigger.HULL, object, "", "", hull, "");
  }

  static MissionDef.Trigger pickedUp(String pickup) {
    return trigger(MissionDef.Trigger.PICKUP, pickup, "", "", 0, "");
  }

  static MissionDef.Trigger counterReaches(String counter, double value) {
    return trigger(MissionDef.Trigger.COUNTER, "", "", counter, value, "");
  }

  static MissionDef.Trigger goalSettles(String goal, boolean done) {
    return trigger(MissionDef.Trigger.GOAL, "", "", goal, 0, done ? "done" : "failed");
  }

  static MissionDef.Trigger landed(String surface) {
    return trigger(MissionDef.Trigger.LANDED, surface, "", "", 0, "");
  }

  static MissionDef.Trigger playerDestroyed() {
    return trigger(MissionDef.Trigger.PLAYER_DESTROYED, "", "", "", 0, "");
  }

  static MissionDef.Trigger fastIn(String zone, double speed) {
    return trigger(MissionDef.Trigger.SPEED, "", zone, "", speed, "");
  }

  static MissionDef.Trigger shockwaveReaches(String zone) {
    return trigger(MissionDef.Trigger.SHOCKWAVE, "", zone, "", 0, "");
  }

  static MissionDef.Trigger lost(String object) {
    return trigger(MissionDef.Trigger.LOST, object, "", "", 0, "");
  }

  static MissionDef.Trigger delivered(String cargo, String zone) {
    return trigger(MissionDef.Trigger.DELIVERED, cargo, zone, "", 0, "");
  }

  // Conditions (FX_R10.04.14–.19)

  static MissionDef.Condition counterIs(String counter, String compare, double value) {
    return new MissionDef.Condition(MissionDef.Condition.COUNTER, counter, "", compare, value);
  }

  static MissionDef.Condition flagIs(String flag, boolean set) {
    return new MissionDef.Condition(MissionDef.Condition.FLAG, flag, "", "", set ? 1 : 0);
  }

  static MissionDef.Condition exists(String object) {
    return new MissionDef.Condition(MissionDef.Condition.EXISTS, "", object, "", 0);
  }

  static MissionDef.Condition has(String pickup) {
    return new MissionDef.Condition(MissionDef.Condition.HAS, "", pickup, "", 0);
  }

  static MissionDef.Condition timeIs(String compare, double seconds) {
    return new MissionDef.Condition(MissionDef.Condition.TIME, "", "", compare, seconds);
  }

  static MissionDef.Condition difficultyIs(String level) {
    return new MissionDef.Condition(MissionDef.Condition.DIFFICULTY, level, "", "", 0);
  }

  // Actions (FX_R10.04.20–.36)

  private static MissionDef.Action action(
      String type,
      String name,
      String object,
      String option,
      double x,
      double y,
      double value,
      double reach) {
    return new MissionDef.Action(type, name, object, option, x, y, value, reach);
  }

  static MissionDef.Action text(String id) {
    return action(MissionDef.Action.TEXT, id, "", "", 0, 0, 0, 0);
  }

  static MissionDef.Action showGoal(String goal, boolean show) {
    return action(MissionDef.Action.SHOW_GOAL, goal, "", show ? "show" : "hide", 0, 0, 0, 0);
  }

  static MissionDef.Action setGoal(String goal, boolean done) {
    return action(MissionDef.Action.SET_GOAL, goal, "", done ? "done" : "failed", 0, 0, 0, 0);
  }

  static MissionDef.Action send(String group) {
    return action(MissionDef.Action.SEND, group, "", "", 0, 0, 0, 0);
  }

  static MissionDef.Action gravity(String source, double factor) {
    return action(MissionDef.Action.GRAVITY, "", source, "", 0, 0, factor, 0);
  }

  static MissionDef.Action orbit(String body, boolean run) {
    return action(MissionDef.Action.ORBIT, "", body, run ? "start" : "stop", 0, 0, 0, 0);
  }

  static MissionDef.Action explode(
      boolean explosion, double x, double y, double push, double reach) {
    return action(
        MissionDef.Action.EXPLODE, "", "", explosion ? "explosion" : "wave", x, y, push, reach);
  }

  static MissionDef.Action give(String pickup) {
    return action(MissionDef.Action.PICKUP, pickup, "", "give", 0, 0, 0, 0);
  }

  static MissionDef.Action take(String pickup) {
    return action(MissionDef.Action.PICKUP, pickup, "", "take", 0, 0, 0, 0);
  }

  static MissionDef.Action counter(String counter, String option, double value) {
    return action(MissionDef.Action.COUNTER, counter, "", option, 0, 0, value, 0);
  }

  static MissionDef.Action flag(String flag, String option) {
    return action(MissionDef.Action.FLAG, flag, "", option, 0, 0, 0, 0);
  }

  static MissionDef.Action timer(String timer, double seconds) {
    return action(MissionDef.Action.TIMER, timer, "", "", 0, 0, seconds, 0);
  }

  static MissionDef.Action camera(double x, double y, double seconds) {
    return action(MissionDef.Action.CAMERA, "", "", "", x, y, seconds, 0);
  }

  static MissionDef.Action sound(String name, boolean music) {
    return action(MissionDef.Action.SOUND, name, "", music ? "music" : "sound", 0, 0, 0, 0);
  }

  static MissionDef.Action checkpoint(double x, double y, double heading) {
    return action(MissionDef.Action.CHECKPOINT, "", "", "", x, y, heading, 0);
  }

  static MissionDef.Action move(String object, double x, double y) {
    return action(MissionDef.Action.MOVE, "", object, "", x, y, 0, 0);
  }

  static MissionDef.Action turret(String turret, int team) {
    return action(MissionDef.Action.TURRET, "", turret, "", 0, 0, team, 0);
  }

  static MissionDef.Action door(String door, boolean open) {
    return action(MissionDef.Action.DOOR, "", door, open ? "open" : "close", 0, 0, 0, 0);
  }

  static MissionDef.Action end(boolean won) {
    return action(MissionDef.Action.END, "", "", won ? "won" : "lost", 0, 0, 0, 0);
  }

  /** An event that happens once, at once, whenever its conditions hold. */
  static MissionDef.Event on(String id, MissionDef.Trigger when, MissionDef.Action... actions) {
    return new MissionDef.Event(id, when, List.of(), List.of(actions), false, 0);
  }

  /** An event with conditions, once or every time, after a delay. */
  static MissionDef.Event on(
      String id,
      MissionDef.Trigger when,
      List<MissionDef.Condition> conditions,
      boolean repeat,
      double delay,
      MissionDef.Action... actions) {
    return new MissionDef.Event(id, when, conditions, List.of(actions), repeat, delay);
  }

  /** A mission under construction. */
  static final class Mission {
    private final List<MissionDef.Goal> goals = new ArrayList<>();
    private final List<MissionDef.Event> events = new ArrayList<>();
    private final List<String> counters = new ArrayList<>();
    private final List<String> flags = new ArrayList<>();
    private final List<String> timers = new ArrayList<>();
    private final List<MissionDef.Text> texts = new ArrayList<>();
    private final List<MissionDef.Star> stars = new ArrayList<>();
    private double timeLimit = 3600;
    private int lives = 3;

    /** A star's limits: seconds, fuel and damage, 0 for none (FX_R10.10). */
    Mission star(double seconds, double fuel, double damage) {
      stars.add(new MissionDef.Star(seconds, fuel, damage));
      return this;
    }

    Mission goal(Goal goal) {
      goals.add(goal.build());
      return this;
    }

    Mission event(MissionDef.Event event) {
      events.add(event);
      return this;
    }

    Mission counters(String... names) {
      counters.addAll(Arrays.asList(names));
      return this;
    }

    Mission flags(String... names) {
      flags.addAll(Arrays.asList(names));
      return this;
    }

    Mission timers(String... names) {
      timers.addAll(Arrays.asList(names));
      return this;
    }

    Mission text(String id, String words) {
      texts.add(new MissionDef.Text(id, words));
      return this;
    }

    /** The mission's own time limit; 0 for none. The default, an hour, lets it always end. */
    Mission timeLimit(double seconds) {
      timeLimit = seconds;
      return this;
    }

    Mission lives(int n) {
      lives = n;
      return this;
    }

    MissionDef build() {
      return new MissionDef(
          FormatVersion.MISSION,
          "test mission",
          "levels/test.json",
          "",
          new MissionDef.Start("fighter", "", List.of(), lives),
          timeLimit,
          counters,
          flags,
          timers,
          texts,
          goals,
          events,
          stars,
          "",
          "");
    }
  }

  static Mission mission() {
    return new Mission();
  }

  /** A level for missions: 2000 by 2000, a floor, a start point at (300, 100) pointing up. */
  static TestWorlds.Builder level() {
    return TestWorlds.level(2000, 2000)
        .modes(LevelDef.MODE_MISSION)
        .box("floor", 0, 0, 2000, 40)
        .spawn(300, 100, 90);
  }

  /** A computer ship of the fighter class that hunts, in play from the start or of a group. */
  static EnemyDef enemy(String id, double x, double y, String group) {
    return new EnemyDef(id, "fighter", x, y, 0, 1, EnemyDef.HUNT, "", "", "", group);
  }

  /** The match of a mission: the fighter, the cannon and the bomb, at medium. */
  static MatchSetup setup(LevelDef level, MissionDef mission) {
    return setup(level, mission, MissionDef.MEDIUM);
  }

  static MatchSetup setup(LevelDef level, MissionDef mission, String difficulty) {
    ShipDef fighter = TestWorlds.fighter();
    return MatchSetup.mission(
        level,
        TestWorlds.tuning(),
        TestWorlds.modern(),
        List.of(TestWorlds.cannon(), TestWorlds.bomb()),
        Pilot.forMission(mission, fighter, 0),
        7L,
        List.of(fighter),
        mission,
        difficulty);
  }

  static Simulation play(LevelDef level, MissionDef mission) {
    return Simulations.create(setup(level, mission));
  }

  static Simulation play(LevelDef level, MissionDef mission, String difficulty) {
    return Simulations.create(setup(level, mission, difficulty));
  }

  /** Steps a mission with the player's input, the computer's ships idle, collecting events. */
  static List<SimEvent> run(Simulation sim, int ticks, PlayerInput player) {
    List<SimEvent> events = new ArrayList<>();
    EventSink sink = events::add;
    for (int i = 0; i < ticks; i++) {
      List<PlayerInput> inputs = new ArrayList<>();
      inputs.add(player);
      while (inputs.size() < sim.view().shipCount()) {
        inputs.add(PlayerInput.NONE);
      }
      sim.step(new TickInput(sim.tick(), inputs, List.of()), sink);
    }
    return events;
  }

  /** Steps a mission with no controls touched. */
  static List<SimEvent> coast(Simulation sim, int ticks) {
    return run(sim, ticks, PlayerInput.NONE);
  }

  /** The events of a kind among the given. */
  static <T extends SimEvent> List<T> only(List<SimEvent> events, Class<T> kind) {
    return events.stream().filter(kind::isInstance).map(kind::cast).toList();
  }

  /** The names of the mission's events that fired, in order. */
  static List<String> fired(List<SimEvent> events) {
    return only(events, SimEvent.EventFired.class).stream()
        .map(SimEvent.EventFired::event)
        .toList();
  }

  /** A goal's state as the view has it. */
  static GoalStatus.State state(Simulation sim, String goal) {
    return status(sim, goal).state();
  }

  static GoalStatus status(Simulation sim, String goal) {
    return sim.view().mission().goals().stream()
        .filter(g -> g.id().equals(goal))
        .findFirst()
        .orElseThrow();
  }
}
