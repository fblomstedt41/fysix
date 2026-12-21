package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.MissionStatus;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WaveState;

/**
 * A mission played in the simulation (chapter 10, FX_R10.13, docs/adr/0067): its goals, judged each
 * step from the world; its events, each of the form when, if, do; its counters, flags and timers;
 * and its checkpoint. It runs last in a step, after everything in the world has moved, so that it
 * sees the step's happenings and the world as the step leaves it. Everything it holds is part of
 * the state sum, and nothing in it reads a clock or chance: the same input gives the same mission.
 *
 * <p>The mission is for one to four players together, in the first slots, on one team (FX_R09.12,
 * docs/adr/0086). A goal, trigger, condition or action of "the player" is the players' together:
 * met when any of them meets it, and the pickups they take are theirs together, each brought home
 * by the player who holds it. Each player has its own lives, and the mission is lost when none is
 * left. The fuel and the damage are the players' together; a star's limits on them are the
 * mission's times the players. The computer's ships are its guards and enemies.
 */
final class Mission {

  private static final double DT = SimConstants.TICK_SECONDS;

  /** The first player's slot, whose team the players share (FX_R09.12). */
  private static final int FIRST = 0;

  /**
   * The most of the mission's own happenings (a counter changed, a goal settled, a timer run out)
   * followed in one step. An event that changes a counter that sets it off again would otherwise
   * never let the step end; what is left over is followed in the next step.
   */
  private static final int MOST_SIGNALS = 256;

  /** The most runs of one event that may wait for its delay at once; more are not kept. */
  private static final int MOST_WAITING = 8;

  /** A counter never goes beyond this, either way. */
  private static final long COUNTER_LIMIT = 1_000_000_000L;

  /**
   * A sling must take the ship at least this far round the body, in radians: a quarter of a turn
   * (FX_R10.02.08). The aerobatics the game gives points for count a sling the same way (`Feats`).
   */
  static final double SLING_SWEEP = StrictMath.PI / 2;

  private static final int PENDING = 0;
  private static final int DONE = 1;
  private static final int FAILED = 2;

  private static final int NOT_HELD = 0;
  private static final int HELD = 1;
  private static final int HOME = 2;

  /** Held by a player whose ship was destroyed before it brought it home (docs/adr/0091). */
  private static final int GONE = 3;

  private static final int COUNTER = 0;
  private static final int GOAL = 1;
  private static final int TIMER = 2;

  /** Something of the mission's own that happened, which an event may be waiting for. */
  private record Signal(int kind, int index, long value) {}

  /** An event's actions waiting for its delay to pass. */
  private record Waiting(int event, long due) {}

  /** Whether the match is a mission. */
  final boolean on;

  /** How many players fly the mission together, in the first slots (FX_R09.12). */
  private final int players;

  private final MissionDef def;
  private final String difficulty;
  private final LevelDef level;
  private final Ships ships;
  private final FreeBodies free;
  private final Bodies bodies;
  private final GravityPoints points;
  private final Turrets turrets;
  private final Pickups pickups;
  private final Computers computers;
  private final Zones zones;
  private final Pads pads;
  private final Walls walls;
  private final Doors doors;
  private final Tethers tethers;
  private final Waves waves;
  private final Combat combat;
  private final Rules rules;
  private final Tuning tuning;
  private final int[] nearEdges;

  /** Steps since the mission began. */
  private long time;

  private final long[] counters;
  private final boolean[] flags;

  /** Steps each timer has left; -1 for one that is not running. */
  private final long[] timers;

  private final int[] goalState;
  private final boolean[] shown;

  /** The step from which each goal is judged: when it was first shown; -1 before. */
  private final long[] since;

  /** The fuel the player had burnt when each goal was first shown. */
  private final double[] fuelAt;

  /** Each goal's progress: seconds held, laps flown. */
  private final double[] amount;

  private final boolean[] fastEnough;
  private final boolean[] slung;

  /** For each goal of aerobatics, each player's lap and sling under way: [goal][player]. */
  private final boolean[][] lapIn;

  private final double[][] lapAngle;
  private final double[][] lapSwept;
  private final boolean[][] slingIn;
  private final double[][] slingAngle;
  private final double[][] slingSwept;
  private final boolean[][] slingTouched;

  /**
   * For each of the level's pickups: not held, held by the players, brought home, or lost with the
   * ship that held it.
   */
  private final int[] pickupState;

  /** For each of the level's pickups held: the player who holds it; -1 for none (FX_R09.12). */
  private final int[] holder;

  /** For each goal to deliver, each cargo it names: whether it has been left in the zone. */
  private final boolean[][] delivered;

  /** For each event: whether an event that happens once has happened. */
  private final boolean[] spent;

  /** For each event: what its trigger saw in the step before (inside, below, fast enough). */
  private final boolean[] before;

  private final List<Waiting> waiting = new ArrayList<>();
  private final List<Signal> signals = new ArrayList<>();

  /** The level's objects the mission names, whose destruction and loss it follows. */
  private final List<String> watched = new ArrayList<>();

  /** The objects the mission needs: those a goal protects or a condition asks for. */
  private final List<String> needed = new ArrayList<>();

  private final boolean[] destroyed;
  private final boolean[] lost;

  /** How many times each of the level's computer ships has been destroyed. */
  private final int[] kills;

  /** The fuel the players have burnt since the mission began, together (FX_R10.02's fuel limit). */
  private double fuelUsed;

  /** Each player's fuel after the step before. */
  private final double[] lastFuel;

  /** The damage the players' ships have taken since the mission began, together (FX_R10.10). */
  private double damageTaken;

  private boolean over;
  private boolean won;

  /** The stars the win earned (FX_R10.10); 0 until it is won. */
  private int stars;

  /** The mission as it stood at the latest checkpoint; null before any (FX_R10.09). */
  private MissionStatus saved;

  /** The objects newly lost in this step. */
  private final List<String> lostNow = new ArrayList<>();

  /**
   * The events set off by hand for this step, by the command of the editor's test play (FX_R11.21);
   * none is left once the step is over, so nothing of it is in the state sum.
   */
  private final List<Integer> byHand = new ArrayList<>();

  Mission(
      MissionDef def,
      String difficulty,
      int players,
      LevelDef level,
      Ships ships,
      FreeBodies free,
      Bodies bodies,
      GravityPoints points,
      Turrets turrets,
      Pickups pickups,
      Computers computers,
      Zones zones,
      Pads pads,
      Walls walls,
      Doors doors,
      Tethers tethers,
      Waves waves,
      Combat combat,
      Rules rules,
      Tuning tuning) {
    this.on = def != null;
    this.players = players;
    this.lastFuel = new double[players];
    this.def = def;
    this.difficulty = difficulty;
    this.level = level;
    this.ships = ships;
    this.free = free;
    this.bodies = bodies;
    this.points = points;
    this.turrets = turrets;
    this.pickups = pickups;
    this.computers = computers;
    this.zones = zones;
    this.pads = pads;
    this.walls = walls;
    this.doors = doors;
    this.tethers = tethers;
    this.waves = waves;
    this.combat = combat;
    this.rules = rules;
    this.tuning = tuning;
    this.nearEdges = new int[walls.edgeCount];
    int goals = on ? def.goals().size() : 0;
    int events = on ? def.events().size() : 0;
    counters = new long[on ? def.counters().size() : 0];
    flags = new boolean[on ? def.flags().size() : 0];
    timers = new long[on ? def.timers().size() : 0];
    java.util.Arrays.fill(timers, -1);
    goalState = new int[goals];
    shown = new boolean[goals];
    since = new long[goals];
    fuelAt = new double[goals];
    amount = new double[goals];
    fastEnough = new boolean[goals];
    slung = new boolean[goals];
    lapIn = new boolean[goals][players];
    lapAngle = new double[goals][players];
    lapSwept = new double[goals][players];
    slingIn = new boolean[goals][players];
    slingAngle = new double[goals][players];
    slingSwept = new double[goals][players];
    slingTouched = new boolean[goals][players];
    delivered = new boolean[goals][];
    for (int g = 0; g < goals; g++) {
      shown[g] = !def.goals().get(g).hidden();
      since[g] = shown[g] ? 0 : -1;
      MissionDef.Goal goal = def.goals().get(g);
      delivered[g] =
          new boolean[MissionDef.Goal.DELIVER.equals(goal.type()) ? goal.objects().size() : 0];
    }
    pickupState = new int[level.pickups().size()];
    holder = new int[pickupState.length];
    java.util.Arrays.fill(holder, -1);
    spent = new boolean[events];
    before = new boolean[events];
    kills = new int[level.enemies().size()];
    if (on) {
      for (MissionDef.Goal goal : def.goals()) {
        goal.objects().forEach(this::watch);
        if (MissionDef.Goal.PROTECT.equals(goal.type())
            || MissionDef.Goal.DELIVER.equals(goal.type())) {
          goal.objects().forEach(name -> add(needed, name));
        }
        if (MissionDef.Goal.COLLECT.equals(goal.type())) {
          // A goal to collect counts every pickup of the level (docs/adr/0091).
          level.pickups().forEach(pickup -> add(needed, pickup.id()));
        }
      }
      for (MissionDef.Event event : def.events()) {
        watch(event.when().object());
        for (MissionDef.Condition condition : event.conditions()) {
          watch(condition.object());
          if (MissionDef.Condition.EXISTS.equals(condition.type())
              || (MissionDef.Condition.HAS.equals(condition.type()) && cargo(condition.object()))) {
            add(needed, condition.object());
          }
        }
      }
    }
    destroyed = new boolean[watched.size()];
    lost = new boolean[watched.size()];
  }

  /** Tells whether a slot is one of the players' (FX_R09.12). */
  private boolean player(int slot) {
    return slot >= 0 && slot < players;
  }

  /** Tells whether any player is still in the match: with a life left, or in play. */
  private boolean anyInMatch() {
    for (int i = 0; i < players; i++) {
      if (ships.inMatch(i)) {
        return true;
      }
    }
    return false;
  }

  /** The first player still in the match; the first player when none is. */
  private int firstInMatch() {
    for (int i = 0; i < players; i++) {
      if (ships.inMatch(i)) {
        return i;
      }
    }
    return FIRST;
  }

  private void watch(String name) {
    if (!name.isEmpty()) {
      add(watched, name);
    }
  }

  private static void add(List<String> list, String name) {
    if (!list.contains(name)) {
      list.add(name);
    }
  }

  /**
   * Says what is wrong with setting an event off by hand (FX_R11.21).
   *
   * @param event the event's name
   * @return the problem, or an empty text when it can be set off
   */
  String byHandProblem(String event) {
    if (!on) {
      return "only a mission's event can be set off by hand";
    }
    return eventIndex(event) < 0 ? "the mission has no event named '" + event + "'" : "";
  }

  /**
   * Forgets the laps and the sling a player's ship was flying, for every goal: it went through a
   * wormhole, and has not flown round on the way (docs/adr/0115).
   */
  void forget(int i) {
    for (int g = 0; g < lapIn.length; g++) {
      if (i < lapIn[g].length) {
        lapIn[g][i] = false;
        lapSwept[g][i] = 0;
        slingIn[g][i] = false;
        slingSwept[g][i] = 0;
      }
    }
  }

  /**
   * Sets an event off by hand in this step, after the events whose triggers come (FX_R11.21).
   *
   * @param event the event's name, one the mission has
   */
  void byHand(String event) {
    byHand.add(eventIndex(event));
  }

  private int eventIndex(String name) {
    for (int e = 0; e < def.events().size(); e++) {
      if (def.events().get(e).id().equals(name)) {
        return e;
      }
    }
    return -1;
  }

  /** Notes how the world stands as the mission begins, so that its triggers see changes only. */
  void start() {
    if (!on) {
      return;
    }
    for (int i = 0; i < players; i++) {
      lastFuel[i] = ships.fuel[i];
    }
    for (int e = 0; e < def.events().size(); e++) {
      before[e] = state(def.events().get(e).when());
    }
  }

  // ---------------------------------------------------------------------------------------------
  // The step

  /**
   * Judges the goals and the events after the world has taken its step.
   *
   * @param now the step
   * @param out the step's events so far, to which the mission's are added
   */
  void step(long now, List<SimEvent> out) {
    List<Integer> hand = List.copyOf(byHand);
    byHand.clear();
    if (!on || over) {
      return;
    }
    List<SimEvent> world = List.copyOf(out);
    time = now + 1;
    note(world);
    countTimers();
    judgeGoals(world, now, out);
    runWaiting(now, out);
    for (int e = 0; e < def.events().size() && !over; e++) {
      if (triggered(e, world)) {
        fire(e, now, out);
      }
    }
    for (int e : hand) {
      if (!over) {
        happen(e, now, out);
      }
    }
    follow(now, out);
  }

  /** Notes what the world's happenings of the step mean to the mission. */
  private void note(List<SimEvent> world) {
    for (SimEvent event : world) {
      String gone = destroyedName(event);
      if (gone != null) {
        int w = watched.indexOf(gone);
        if (w >= 0) {
          destroyed[w] = true;
        }
      }
      if (event instanceof SimEvent.Destroyed d && !player(d.slot())) {
        int e = enemyIndex(computers.flying(d.slot()));
        if (e >= 0) {
          kills[e]++;
        }
      }
      if (event instanceof SimEvent.ObjectReset back) {
        // Put back where it started (FX_R07.13): it can be destroyed and lost again.
        int w = watched.indexOf(back.id());
        if (w >= 0) {
          destroyed[w] = false;
          lost[w] = false;
        }
      }
      if (event instanceof SimEvent.TetherReleased left && left(left)) {
        leave(left);
      }
      if (event instanceof SimEvent.Damaged hurt && player(hurt.slot())) {
        damageTaken += hurt.shieldLoss() + hurt.hullLoss();
      }
      if (event instanceof SimEvent.PickedUp taken && player(taken.slot())) {
        int p = pickups.index(taken.pickup());
        if (p >= 0 && pickupState[p] == NOT_HELD) {
          pickupState[p] = HELD;
          holder[p] = taken.slot();
        }
      }
    }
    for (int i = 0; i < players; i++) {
      if (ships.classes[i] != null) {
        double fuel = ships.fuel[i];
        if (fuel < lastFuel[i]) {
          fuelUsed += lastFuel[i] - fuel;
        }
        lastFuel[i] = fuel;
      }
    }
    lostNow.clear();
    for (int w = 0; w < watched.size(); w++) {
      if (!lost[w] && isLost(w)) {
        lost[w] = true;
        lostNow.add(watched.get(w));
      }
    }
    for (SimEvent event : world) {
      if (event instanceof SimEvent.Destroyed d && player(d.slot())) {
        loseLoad(d.slot());
      }
    }
  }

  /**
   * What a player's ship holds and has not brought home is lost with the ship, and only what it
   * holds: a teammate's load is its own (FX_R09.12, docs/adr/0091).
   */
  private void loseLoad(int slot) {
    for (int p = 0; p < pickupState.length; p++) {
      if (pickupState[p] == HELD && holder[p] == slot) {
        pickupState[p] = GONE;
        holder[p] = -1;
        lostNow.add(level.pickups().get(p).id());
      }
    }
  }

  /** Tells whether a player let go of a cargo with the tether, rather than it breaking. */
  private boolean left(SimEvent.TetherReleased released) {
    return player(released.slot()) && !released.broke() && !released.cargo().isEmpty();
  }

  /**
   * A cargo let go of: each goal to deliver that is judged and names it has it left in its zone,
   * when it lies in the zone and has taken no more damage than the goal allows (FX_R10.02.04).
   */
  private void leave(SimEvent.TetherReleased left) {
    for (int g = 0; g < goalState.length; g++) {
      MissionDef.Goal goal = def.goals().get(g);
      if (!MissionDef.Goal.DELIVER.equals(goal.type()) || goalState[g] != PENDING || since[g] < 0) {
        continue;
      }
      int z = zone(goal.place());
      for (int k = 0; k < goal.objects().size(); k++) {
        if (goal.objects().get(k).equals(left.cargo())
            && z >= 0
            && zones.contains(z, left.x(), left.y())
            && !tooDamaged(goal, left.cargo())) {
          delivered[g][k] = true;
        }
      }
    }
  }

  /** The damage a cargo has taken: all of its hull once it has broken. */
  private double damage(String name) {
    int w = watched.indexOf(name);
    if (w >= 0 && destroyed[w]) {
      return tuning.cargoHull;
    }
    int f = freeIndex(name);
    return f < 0 ? 0 : tuning.cargoHull - free.hull[f];
  }

  private boolean tooDamaged(MissionDef.Goal goal, String name) {
    return goal.maxDamage() > 0 && damage(name) > goal.maxDamage();
  }

  /** Tells whether a name is one of the level's cargo. */
  private boolean cargo(String name) {
    return level.cargo().stream().anyMatch(c -> c.id().equals(name));
  }

  /** The name of the object an event of the world says was destroyed; null for none. */
  private String destroyedName(SimEvent event) {
    if (event instanceof SimEvent.ObjectDestroyed gone) {
      return gone.id();
    }
    if (event instanceof SimEvent.Destroyed d && !player(d.slot())) {
      EnemyDef enemy = computers.flying(d.slot());
      return enemy == null ? null : enemy.id();
    }
    return null;
  }

  /**
   * Tells whether an object the mission names is lost: destroyed, caught inside a body, or, on a
   * level with a soft edge, beyond the field (FX_R10.04.37).
   */
  private boolean isLost(int w) {
    String name = watched.get(w);
    if (destroyed[w]) {
      return true;
    }
    int e = enemyIndex(name);
    if (e >= 0) {
      return kills[e] > 0;
    }
    int f = freeIndex(name);
    if (f < 0) {
      return pickups.index(name) < 0 && turrets.index(name) < 0 && inLevel(name);
    }
    boolean outside =
        LevelDef.EDGE_SOFT.equals(level.edge())
            && (free.x[f] < 0
                || free.y[f] < 0
                || free.x[f] > level.width()
                || free.y[f] > level.height());
    return free.crushed[f] || outside;
  }

  /** Tells whether a loose object of a name was in the level from the start. */
  private boolean inLevel(String name) {
    return level.freeBodies().stream().anyMatch(o -> o.id().equals(name))
        || level.containers().stream().anyMatch(o -> o.id().equals(name))
        || level.mines().stream().anyMatch(o -> o.id().equals(name))
        || cargo(name);
  }

  private void countTimers() {
    for (int t = 0; t < timers.length; t++) {
      if (timers[t] > 0 && --timers[t] == 0) {
        timers[t] = -1;
        signals.add(new Signal(TIMER, t, 0));
      }
    }
  }

  // ---------------------------------------------------------------------------------------------
  // Goals (FX_R10.02)

  private void judgeGoals(List<SimEvent> world, long now, List<SimEvent> out) {
    for (int g = 0; g < goalState.length; g++) {
      MissionDef.Goal goal = def.goals().get(g);
      if (goalState[g] != PENDING || since[g] < 0) {
        continue;
      }
      if (goal.fuelLimit() > 0 && fuelUsed - fuelAt[g] > goal.fuelLimit()) {
        settle(g, FAILED, now, out);
        continue;
      }
      int verdict =
          switch (goal.type()) {
            case MissionDef.Goal.REACH -> reached(goal) ? DONE : PENDING;
            case MissionDef.Goal.DESTROY ->
                destroyedCount(goal) >= destroyNeeded(goal) ? DONE : PENDING;
            case MissionDef.Goal.PROTECT -> kept(goal) ? PENDING : FAILED;
            case MissionDef.Goal.COLLECT -> collectedOrShort(goal);
            case MissionDef.Goal.SURVIVE ->
                anyInMatch() && time - since[g] >= steps(goal.seconds()) ? DONE : PENDING;
            case MissionDef.Goal.HOLD -> held(g, goal) ? DONE : PENDING;
            case MissionDef.Goal.AEROBATICS -> flown(g, goal, world) ? DONE : PENDING;
            case MissionDef.Goal.UNSEEN -> seen(goal) ? FAILED : PENDING;
            case MissionDef.Goal.DELIVER -> deliveredOrBroken(g, goal);
            default -> PENDING;
          };
      if (verdict == PENDING
          && goal.timeLimit() > 0
          && time - since[g] >= steps(goal.timeLimit())) {
        verdict = holds(goal) ? DONE : FAILED;
      }
      if (verdict != PENDING) {
        settle(g, verdict, now, out);
      }
    }
  }

  /**
   * Deliver (FX_R10.02.04): reached when every cargo it names has been left in its zone; failed
   * when one has taken more damage than it allows, as a broken cargo has.
   */
  private int deliveredOrBroken(int g, MissionDef.Goal goal) {
    for (String name : goal.objects()) {
      if (tooDamaged(goal, name)) {
        return FAILED;
      }
    }
    for (boolean left : delivered[g]) {
      if (!left) {
        return PENDING;
      }
    }
    return DONE;
  }

  /** Tells whether a goal holds rather than happens: it is kept until the end (FX_R10.02.03). */
  private static boolean holds(MissionDef.Goal goal) {
    return MissionDef.Goal.PROTECT.equals(goal.type())
        || MissionDef.Goal.UNSEEN.equals(goal.type());
  }

  /**
   * Reach a place (FX_R10.02.01): a player in the zone, through the gate the way it points, or
   * landed on the pad; at a speed within the goal's, and landed when it asks. Any player reaches it
   * for all (FX_R09.12).
   */
  private boolean reached(MissionDef.Goal goal) {
    for (int i = 0; i < players; i++) {
      if (reached(goal, i)) {
        return true;
      }
    }
    return false;
  }

  /** Tells whether one player reaches a place in this step. */
  private boolean reached(MissionDef.Goal goal, int i) {
    if (ships.destroyed[i]) {
      return false;
    }
    double speed = StrictMath.hypot(ships.vx[i], ships.vy[i]);
    if (speed < goal.minSpeed() || (goal.maxSpeed() > 0 && speed > goal.maxSpeed())) {
      return false;
    }
    if (goal.land() && !ships.landed(i)) {
      return false;
    }
    int z = zone(goal.place());
    if (z >= 0) {
      return zones.contains(z, ships.x[i], ships.y[i]);
    }
    GateDef gate = gate(goal.place());
    if (gate != null) {
      return passed(gate, i);
    }
    return onPad(pad(goal.place()), i);
  }

  /** Tells whether a player passed a gate the way it points in this step. */
  private boolean passed(GateDef gate, int i) {
    double px = combat.startX[i];
    double py = combat.startY[i];
    double dx = ships.x[i] - px;
    double dy = ships.y[i] - py;
    if (StrictMath.abs(dx) > level.width() / 2 || StrictMath.abs(dy) > level.height() / 2) {
      // Across a wrapping edge: the straight way from where it was is not the way it went.
      return false;
    }
    double dirX = StrictMath.cos(StrictMath.toRadians(gate.directionDegrees()));
    double dirY = StrictMath.sin(StrictMath.toRadians(gate.directionDegrees()));
    double halfX = -dirY * gate.width() / 2;
    double halfY = dirX * gate.width() / 2;
    double crossing =
        Geometry.pathCrossesSegment(
            px, py, dx, dy, gate.x() - halfX, gate.y() - halfY, gate.x() + halfX, gate.y() + halfY);
    return crossing <= 1 && dx * dirX + dy * dirY > 0;
  }

  /** Tells whether a player stands landed on a pad. */
  private boolean onPad(int p, int i) {
    return p >= 0
        && !ships.destroyed[i]
        && ships.landedOn[i] == Ships.ON_WALL
        && pads.under(ships.x[i], ships.y[i], ships.radius(i, tuning)) == p;
  }

  /** How many a destroy goal asks for: each object named, and the number of its group. */
  private int destroyNeeded(MissionDef.Goal goal) {
    int group = goal.group().isEmpty() ? 0 : goal.count() > 0 ? goal.count() : groupSize(goal);
    return goal.objects().size() + group;
  }

  private int groupSize(MissionDef.Goal goal) {
    int n = 0;
    for (EnemyDef enemy : level.enemies()) {
      n += enemy.group().equals(goal.group()) ? 1 : 0;
    }
    return n;
  }

  /**
   * How far a destroy goal has come (FX_R10.02.02): each named object destroyed, and of its group,
   * the ships destroyed: every destruction for a number, every ship at least once for all. An
   * object lost otherwise, caught inside a body or gone beyond a soft edge, counts as destroyed: it
   * can be destroyed no more, and the goal would otherwise never be reached (the chaos run).
   */
  private int destroyedCount(MissionDef.Goal goal) {
    int n = 0;
    for (String name : goal.objects()) {
      int w = watched.indexOf(name);
      n += destroyed[w] || lost[w] ? 1 : 0;
    }
    if (!goal.group().isEmpty()) {
      int ofGroup = 0;
      for (int e = 0; e < kills.length; e++) {
        if (level.enemies().get(e).group().equals(goal.group())) {
          ofGroup += goal.count() > 0 ? kills[e] : StrictMath.min(1, kills[e]);
        }
      }
      n += StrictMath.min(ofGroup, goal.count() > 0 ? goal.count() : groupSize(goal));
    }
    return n;
  }

  /** Protect (FX_R10.02.03): every object named is there, with at least the least hull. */
  private boolean kept(MissionDef.Goal goal) {
    for (String name : goal.objects()) {
      int w = watched.indexOf(name);
      if (destroyed[w] || lost[w]) {
        return false;
      }
      double hull = hull(name);
      if (goal.minHull() > 0 && hull < goal.minHull()) {
        return false;
      }
    }
    return true;
  }

  /**
   * Collect (FX_R10.02.05): the pickups the players hold, or, with a base, those brought home. A
   * player brings home what it holds by being in the base's zone or landed on its pad; what another
   * player holds stays with that one (FX_R09.12).
   */
  private int collected(MissionDef.Goal goal) {
    int n = 0;
    for (int p = 0; p < pickupState.length; p++) {
      if (pickupState[p] == HELD
          && !goal.place().isEmpty()
          && atPlace(goal.place(), player(holder[p]) ? holder[p] : FIRST)) {
        pickupState[p] = HOME;
      }
      n +=
          goal.place().isEmpty()
              ? (pickupState[p] == HELD || pickupState[p] == HOME ? 1 : 0)
              : (pickupState[p] == HOME ? 1 : 0);
    }
    return n;
  }

  /**
   * Collect (FX_R10.02.05, FX_R10.03): reached when enough are collected; failed when fewer of the
   * level's pickups than it asks for can still count, because the rest were lost with the ships
   * that held them. Without this a goal that needs every pickup would go on for ever once one is
   * lost: neither won nor lost (docs/adr/0097).
   */
  private int collectedOrShort(MissionDef.Goal goal) {
    if (collected(goal) >= goal.count()) {
      return DONE;
    }
    int left = 0;
    for (int state : pickupState) {
      left += state == GONE ? 0 : 1;
    }
    return left < goal.count() ? FAILED : PENDING;
  }

  /** Tells whether a player is in a zone, or landed on a pad, of a name. */
  private boolean atPlace(String place, int i) {
    int z = zone(place);
    if (z >= 0) {
      return !ships.destroyed[i] && zones.contains(z, ships.x[i], ships.y[i]);
    }
    return onPad(pad(place), i);
  }

  /**
   * Hold (FX_R10.02.07): the seconds a player has been in the zone, in all; a step with several of
   * them there counts once (FX_R09.12).
   */
  private boolean held(int g, MissionDef.Goal goal) {
    boolean there = false;
    for (int i = 0; i < players && !there; i++) {
      there = atPlace(goal.place(), i);
    }
    if (there) {
      amount[g] += DT;
    }
    return amount[g] >= goal.seconds() - DT / 2;
  }

  /**
   * Aerobatics (FX_R10.02.08): every part asked for, each at some time: a speed, whole laps round a
   * body without landing or leaving its range, and a sling past a body: a quarter of a turn or more
   * within three of its radii, without touching it. Each part may be flown by any player; a lap and
   * a sling are each one player's (FX_R09.12).
   */
  private boolean flown(int g, MissionDef.Goal goal, List<SimEvent> world) {
    int b = body(goal.body());
    int s = body(goal.sling());
    for (int i = 0; i < players; i++) {
      fly(g, goal, world, b, s, i);
    }
    return (goal.minSpeed() == 0 || fastEnough[g])
        && (b < 0 || amount[g] >= goal.count())
        && (s < 0 || slung[g]);
  }

  /** Follows one player's speed, laps and sling for a goal of aerobatics. */
  private void fly(int g, MissionDef.Goal goal, List<SimEvent> world, int b, int s, int i) {
    boolean flying = !ships.destroyed[i] && !ships.landed(i);
    double x = ships.x[i];
    double y = ships.y[i];
    if (goal.minSpeed() > 0
        && !ships.destroyed[i]
        && StrictMath.hypot(ships.vx[i], ships.vy[i]) >= goal.minSpeed()) {
      fastEnough[g] = true;
    }
    if (b >= 0) {
      double dx = x - bodies.x[b];
      double dy = y - bodies.y[b];
      boolean in = flying && dx * dx + dy * dy < bodies.defs[b].range() * bodies.defs[b].range();
      double angle = StrictMath.atan2(dy, dx);
      if (in && lapIn[g][i]) {
        lapSwept[g][i] += StrictMath.IEEEremainder(angle - lapAngle[g][i], 2 * StrictMath.PI);
      } else {
        lapSwept[g][i] = 0;
      }
      lapIn[g][i] = in;
      lapAngle[g][i] = angle;
      double laps = StrictMath.floor(StrictMath.abs(lapSwept[g][i]) / (2 * StrictMath.PI));
      amount[g] = StrictMath.max(amount[g], laps);
    }
    if (s >= 0) {
      double dx = x - bodies.x[s];
      double dy = y - bodies.y[s];
      double near = SlingPassages.NEAR_ZONE_RADII * bodies.defs[s].radius();
      boolean in = !ships.destroyed[i] && dx * dx + dy * dy < near * near;
      double angle = StrictMath.atan2(dy, dx);
      if (in && slingIn[g][i]) {
        slingSwept[g][i] += StrictMath.IEEEremainder(angle - slingAngle[g][i], 2 * StrictMath.PI);
      } else if (in) {
        slingSwept[g][i] = 0;
        slingTouched[g][i] = false;
      } else if (slingIn[g][i]
          && !slingTouched[g][i]
          && StrictMath.abs(slingSwept[g][i]) >= SLING_SWEEP) {
        slung[g] = true;
      }
      if (in && (ships.landedOn[i] == s || touched(world, s, i))) {
        slingTouched[g][i] = true;
      }
      slingIn[g][i] = in;
      slingAngle[g][i] = angle;
    }
  }

  /** Tells whether a player hit a body in the step. */
  private boolean touched(List<SimEvent> world, int b, int i) {
    for (SimEvent event : world) {
      if (event instanceof SimEvent.Collided hit
          && hit.mover() == SimEvent.Mover.SHIP
          && hit.moverIndex() == i
          && hit.surface() == SimEvent.Surface.BODY
          && hit.surfaceId().equals(bodies.defs[b].id())) {
        return true;
      }
    }
    return false;
  }

  /**
   * Unseen (FX_R10.02.09): a guard sees a player when both are in play, the player is within the
   * goal's sight of it, or within its engine sight while the engine or afterburner burns, and no
   * wall or body stands between them. The guards are computer ships; a guard sees all round. A
   * player seen is the players seen (FX_R09.12).
   */
  private boolean seen(MissionDef.Goal goal) {
    for (int i = 0; i < players; i++) {
      if (seen(goal, i)) {
        return true;
      }
    }
    return false;
  }

  /** Tells whether a guard sees one player. */
  private boolean seen(MissionDef.Goal goal, int i) {
    if (ships.destroyed[i]) {
      return false;
    }
    boolean burning = ships.thrust[i] > 0 || ships.burst[i] > 0;
    double reach = burning ? goal.engineSight() : goal.sight();
    for (int slot = computers.first; slot < computers.first + computers.count; slot++) {
      EnemyDef guard = computers.flying(slot);
      if (guard == null
          || ships.destroyed[slot]
          || (!goal.objects().isEmpty() && !goal.objects().contains(guard.id()))) {
        continue;
      }
      double dx = ships.x[i] - ships.x[slot];
      double dy = ships.y[i] - ships.y[slot];
      if (dx * dx + dy * dy <= reach * reach && clear(ships.x[slot], ships.y[slot], dx, dy)) {
        return true;
      }
    }
    return false;
  }

  /** Tells whether no wall and no body stands on the straight way from a point by a distance. */
  private boolean clear(double x, double y, double dx, double dy) {
    for (int b = 0; b < bodies.count; b++) {
      if (Geometry.pathReachesCircle(
              x - bodies.x[b], y - bodies.y[b], dx, dy, bodies.defs[b].radius())
          <= 1) {
        return false;
      }
    }
    return !walls.edgeCrosses(x, y, x + dx, y + dy, nearEdges);
  }

  /** Settles a pending goal as reached or failed, and tells of it. */
  private void settle(int g, int state, long now, List<SimEvent> out) {
    if (goalState[g] != PENDING) {
      return;
    }
    goalState[g] = state;
    out.add(new SimEvent.GoalChanged(now, def.goals().get(g).id(), stateOf(state), shown[g]));
    signals.add(new Signal(GOAL, g, state));
  }

  /** Shows or hides a goal (FX_R10.04.21); a goal first shown is judged from then on. */
  private void show(int g, boolean show, long now, List<SimEvent> out) {
    if (shown[g] == show) {
      return;
    }
    shown[g] = show;
    if (show && since[g] < 0) {
      since[g] = time;
      fuelAt[g] = fuelUsed;
    }
    out.add(new SimEvent.GoalChanged(now, def.goals().get(g).id(), stateOf(goalState[g]), show));
  }

  private static GoalStatus.State stateOf(int state) {
    return switch (state) {
      case DONE -> GoalStatus.State.DONE;
      case FAILED -> GoalStatus.State.FAILED;
      default -> GoalStatus.State.PENDING;
    };
  }

  // ---------------------------------------------------------------------------------------------
  // Events (FX_R10.04)

  /** What a trigger that is a state sees now: inside a zone, below a hull, fast in a zone. */
  private boolean state(MissionDef.Trigger when) {
    return switch (when.type()) {
      case MissionDef.Trigger.ZONE -> inside(when.object(), zone(when.zone()));
      case MissionDef.Trigger.HULL -> hull(when.object()) < when.value();
      case MissionDef.Trigger.SPEED -> fastIn(zone(when.zone()), when.value());
      default -> false;
    };
  }

  /** Tells whether an event's trigger came in the step, from what happened in the world. */
  private boolean triggered(int e, List<SimEvent> world) {
    MissionDef.Trigger when = def.events().get(e).when();
    return switch (when.type()) {
      case MissionDef.Trigger.START -> time == 1;
      case MissionDef.Trigger.TIME -> {
        long every = steps(when.value());
        yield when.name().isEmpty() && every > 0 && time % every == 0;
      }
      case MissionDef.Trigger.ZONE, MissionDef.Trigger.HULL, MissionDef.Trigger.SPEED -> {
        boolean now = state(when);
        boolean was = before[e];
        before[e] = now;
        boolean leave = "leave".equals(when.option());
        yield leave ? was && !now : now && !was;
      }
      case MissionDef.Trigger.DESTROYED ->
          world.stream().anyMatch(event -> when.object().equals(destroyedName(event)));
      case MissionDef.Trigger.PICKUP ->
          world.stream()
              .anyMatch(
                  event ->
                      event instanceof SimEvent.PickedUp taken
                          && player(taken.slot())
                          && (when.object().isEmpty() || when.object().equals(taken.pickup())));
      case MissionDef.Trigger.LANDED ->
          world.stream()
              .anyMatch(
                  event ->
                      event instanceof SimEvent.Landed landed
                          && player(landed.slot())
                          && (when.object().isEmpty() || when.object().equals(landed.surfaceId())));
      case MissionDef.Trigger.PLAYER_DESTROYED ->
          world.stream()
              .anyMatch(event -> event instanceof SimEvent.Destroyed d && player(d.slot()));
      case MissionDef.Trigger.SHOCKWAVE -> waveReached(zone(when.zone()));
      case MissionDef.Trigger.DELIVERED ->
          world.stream()
              .anyMatch(
                  event ->
                      event instanceof SimEvent.TetherReleased left
                          && left(left)
                          && (when.object().isEmpty() || when.object().equals(left.cargo()))
                          && (when.zone().isEmpty()
                              || zones.contains(zone(when.zone()), left.x(), left.y())));
      case MissionDef.Trigger.LOST ->
          lostNow.stream()
              .anyMatch(
                  name ->
                      when.object().isEmpty() ? needed.contains(name) : when.object().equals(name));
      // A counter, a goal and a timer are the mission's own: they come as signals.
      default -> false;
    };
  }

  /** How far from a point the farthest corner of the level's field is. */
  private double farthestCorner(double px, double py) {
    double dx = StrictMath.max(px, level.width() - px);
    double dy = StrictMath.max(py, level.height() - py);
    return StrictMath.sqrt(dx * dx + dy * dy);
  }

  /** Tells whether a shockwave's front came to a zone in the step (FX_R10.04.13). */
  private boolean waveReached(int z) {
    for (int w = 0; w < waves.count(); w++) {
      WaveState wave = waves.state(w);
      double distance = distanceTo(z, wave.x(), wave.y());
      double was = StrictMath.max(0, wave.radius() - wave.frontSpeed() * DT);
      boolean reached =
          distance <= wave.radius()
              && distance <= wave.reach()
              && (distance > was || (distance == 0 && was == 0));
      if (reached) {
        return true;
      }
    }
    return false;
  }

  /** The distance from a point to a zone: 0 inside it. */
  private double distanceTo(int z, double x, double y) {
    if (zones.contains(z, x, y)) {
      return 0;
    }
    List<Point> corners = zones.defs[z].points();
    double nearest = Double.MAX_VALUE;
    for (int k = 0; k < corners.size(); k++) {
      Point a = corners.get(k);
      Point b = corners.get((k + 1) % corners.size());
      nearest =
          StrictMath.min(nearest, Geometry.distanceToSegment(x, y, a.x(), a.y(), b.x(), b.y()));
    }
    return nearest;
  }

  /** The mission's own happenings set off the events waiting for them, in order. */
  private void follow(long now, List<SimEvent> out) {
    int handled = 0;
    while (!signals.isEmpty() && handled < MOST_SIGNALS && !over) {
      Signal signal = signals.remove(0);
      handled++;
      for (int e = 0; e < def.events().size() && !over; e++) {
        if (answers(def.events().get(e).when(), signal)) {
          fire(e, now, out);
        }
      }
    }
  }

  private boolean answers(MissionDef.Trigger when, Signal signal) {
    return switch (when.type()) {
      case MissionDef.Trigger.COUNTER ->
          signal.kind() == COUNTER
              && signal.index() == def.counters().indexOf(when.name())
              && signal.value() == (long) when.value();
      case MissionDef.Trigger.GOAL ->
          signal.kind() == GOAL
              && signal.index() == goalIndex(when.name())
              && signal.value() == ("done".equals(when.option()) ? DONE : FAILED);
      case MissionDef.Trigger.TIME ->
          signal.kind() == TIMER && signal.index() == def.timers().indexOf(when.name());
      default -> false;
    };
  }

  /** An event's trigger came: if its conditions hold, it happens, now or after its delay. */
  private void fire(int e, long now, List<SimEvent> out) {
    MissionDef.Event event = def.events().get(e);
    if (spent[e] || !conditionsHold(event)) {
      return;
    }
    happen(e, now, out);
  }

  /**
   * An event happens: it is told, one that happens once is spent, and its actions are done now or
   * after its delay.
   */
  private void happen(int e, long now, List<SimEvent> out) {
    MissionDef.Event event = def.events().get(e);
    spent[e] |= !event.repeat();
    out.add(new SimEvent.EventFired(now, event.id()));
    long delay = steps(event.delay());
    if (delay == 0) {
      run(e, now, out);
    } else if (waitingFor(e) < MOST_WAITING) {
      waiting.add(new Waiting(e, time + delay));
    }
  }

  private int waitingFor(int e) {
    int n = 0;
    for (Waiting run : waiting) {
      n += run.event() == e ? 1 : 0;
    }
    return n;
  }

  /** Carries out the actions whose delay has passed, in the order they were set off. */
  private void runWaiting(long now, List<SimEvent> out) {
    List<Waiting> due = new ArrayList<>();
    for (Waiting run : waiting) {
      if (run.due() <= time) {
        due.add(run);
      }
    }
    waiting.removeAll(due);
    for (Waiting run : due) {
      if (!over) {
        run(run.event(), now, out);
      }
    }
  }

  private boolean conditionsHold(MissionDef.Event event) {
    for (MissionDef.Condition condition : event.conditions()) {
      if (!holds(condition)) {
        return false;
      }
    }
    return true;
  }

  /** Tells whether a condition holds now (FX_R10.04.14–.19). */
  private boolean holds(MissionDef.Condition condition) {
    return switch (condition.type()) {
      case MissionDef.Condition.COUNTER ->
          compare(
              (double) counters[def.counters().indexOf(condition.name())],
              condition.compare(),
              condition.value());
      case MissionDef.Condition.FLAG ->
          flags[def.flags().indexOf(condition.name())] == (condition.value() == 1);
      case MissionDef.Condition.EXISTS -> exists(condition.object());
      case MissionDef.Condition.HAS -> {
        int p = pickups.index(condition.object());
        // A cargo is held on a player's tether (FX_R10.04.17, FX_R09.12).
        yield p >= 0 ? pickupState[p] == HELD || pickupState[p] == HOME : towed(condition.object());
      }
      case MissionDef.Condition.TIME -> compare(time * DT, condition.compare(), condition.value());
      case MissionDef.Condition.DIFFICULTY -> condition.name().equals(difficulty);
      default -> false;
    };
  }

  /** Tells whether a cargo of a name hangs on a player's tether. */
  private boolean towed(String name) {
    for (int i = 0; i < players && !name.isEmpty(); i++) {
      if (tethers.cargoName(i).equals(name)) {
        return true;
      }
    }
    return false;
  }

  private static boolean compare(double a, String how, double b) {
    return switch (how) {
      case "<" -> a < b;
      case "<=" -> a <= b;
      case "=" -> a == b;
      case "!=" -> a != b;
      case ">=" -> a >= b;
      case ">" -> a > b;
      default -> false;
    };
  }

  /** Carries out an event's actions, in order, until one ends the mission. */
  private void run(int e, long now, List<SimEvent> out) {
    for (MissionDef.Action action : def.events().get(e).actions()) {
      if (over) {
        return;
      }
      act(action, now, out);
    }
  }

  /** Carries out one action (FX_R10.04.20–.36). */
  private void act(MissionDef.Action action, long now, List<SimEvent> out) {
    switch (action.type()) {
      case MissionDef.Action.TEXT ->
          out.add(new SimEvent.MissionText(now, action.name(), text(action.name())));
      case MissionDef.Action.SHOW_GOAL ->
          show(goalIndex(action.name()), "show".equals(action.option()), now, out);
      case MissionDef.Action.SET_GOAL ->
          settle(
              goalIndex(action.name()), "done".equals(action.option()) ? DONE : FAILED, now, out);
      case MissionDef.Action.SEND -> computers.send(action.name());
      case MissionDef.Action.GRAVITY -> {
        int b = body(action.object());
        if (b >= 0) {
          bodies.strength[b] = action.value();
        } else {
          int p = point(action.object());
          if (p >= 0) {
            points.strength[p] = action.value();
          }
        }
      }
      case MissionDef.Action.ORBIT -> {
        int b = body(action.object());
        if (b >= 0 && "stop".equals(action.option())) {
          bodies.stop(b, time);
        } else if (b >= 0) {
          bodies.start(b, time);
        }
      }
      case MissionDef.Action.EXPLODE -> {
        // A world wave reaches the whole level: from its centre to the farthest corner of the
        // field (FX_R14.20, docs/adr/0104). It hurts near its centre as an explosion does.
        boolean world = MissionDef.Action.WORLD_WAVE.equals(action.option());
        double reach = world ? farthestCorner(action.x(), action.y()) : action.reach();
        waves.start(
            action.x(),
            action.y(),
            action.value(),
            reach,
            world || "explosion".equals(action.option()) ? tuning.waveDamagePerImpulse : 0,
            -1,
            now,
            out);
      }
      case MissionDef.Action.PICKUP -> {
        int p = pickups.index(action.name());
        if (p >= 0 && "give".equals(action.option())) {
          // Given to the first player still in the match (FX_R09.12).
          int to = firstInMatch();
          pickups.give(to, p);
          if (pickupState[p] == NOT_HELD) {
            holder[p] = to;
          }
          pickupState[p] = StrictMath.max(pickupState[p], HELD);
        } else if (p >= 0) {
          pickupState[p] = NOT_HELD;
          holder[p] = -1;
        }
      }
      case MissionDef.Action.COUNTER -> {
        int c = def.counters().indexOf(action.name());
        long value = (long) action.value();
        long next = "add".equals(action.option()) ? counters[c] + value : value;
        next = StrictMath.max(-COUNTER_LIMIT, StrictMath.min(COUNTER_LIMIT, next));
        if (next != counters[c]) {
          counters[c] = next;
          signals.add(new Signal(COUNTER, c, next));
        }
      }
      case MissionDef.Action.FLAG -> {
        int f = def.flags().indexOf(action.name());
        flags[f] =
            switch (action.option()) {
              case "set" -> true;
              case "clear" -> false;
              default -> !flags[f];
            };
      }
      case MissionDef.Action.TIMER ->
          timers[def.timers().indexOf(action.name())] = steps(action.value());
      case MissionDef.Action.CAMERA ->
          out.add(new SimEvent.CameraMoved(now, action.x(), action.y(), action.value()));
      case MissionDef.Action.SOUND ->
          out.add(new SimEvent.MissionSound(now, action.name(), "music".equals(action.option())));
      case MissionDef.Action.CHECKPOINT -> {
        saved = status(null);
        // Every player's place to come back at (FX_R10.09, FX_R09.12).
        for (int i = 0; i < players; i++) {
          ships.placeAt(i, action.x(), action.y(), StrictMath.toRadians(action.value()));
        }
        out.add(new SimEvent.CheckpointSaved(now, action.x(), action.y()));
      }
      case MissionDef.Action.MOVE -> move(action.object(), action.x(), action.y());
      case MissionDef.Action.TURRET -> {
        int t = turrets.index(action.object());
        if (t >= 0) {
          turrets.setTeam(t, (int) action.value());
        }
      }
      case MissionDef.Action.END -> end("won".equals(action.option()), now, out);
      case MissionDef.Action.DOOR -> {
        int d = doors.index(action.object());
        if (d >= 0) {
          doors.set(d, "open".equals(action.option()));
        }
      }
      default -> {
        // Every type is above; the format refuses any other.
      }
    }
  }

  /**
   * Moves a loose object to a place, at rest (FX_R10.04.34). An object no longer there, or a place
   * in or touching a wall, inside a body or outside the field, leaves it where it is.
   */
  private void move(String name, double x, double y) {
    int f = freeIndex(name);
    if (f < 0) {
      return;
    }
    double radius = free.defs[f].radius();
    if (x < 0 || y < 0 || x > level.width() || y > level.height()) {
      return;
    }
    if (walls.contains(x, y) || walls.edgeWithin(x, y, radius, nearEdges)) {
      return;
    }
    for (int b = 0; b < bodies.count; b++) {
      double reach = bodies.defs[b].radius() + radius;
      double dx = x - bodies.x[b];
      double dy = y - bodies.y[b];
      if (dx * dx + dy * dy < reach * reach) {
        return;
      }
    }
    free.x[f] = x;
    free.y[f] = y;
    free.vx[f] = 0;
    free.vy[f] = 0;
    free.spin[f] = 0;
    free.driftX[f] = 0;
    free.driftY[f] = 0;
    free.restsOn[f] = FreeBodies.LEVEL;
  }

  private String text(String id) {
    for (MissionDef.Text text : def.texts()) {
      if (text.id().equals(id)) {
        return text.text();
      }
    }
    return "";
  }

  // ---------------------------------------------------------------------------------------------
  // The end (FX_R10.03)

  /** Decides, after a step, whether the mission is won or lost. */
  void check(long now, List<SimEvent> out) {
    if (!on || over) {
      return;
    }
    if (!anyInMatch()) {
      // No player has a life left (FX_R10.03, FX_R09.12).
      end(false, now, out);
      return;
    }
    boolean anyFailed = false;
    for (int g = 0; g < goalState.length; g++) {
      anyFailed |= def.goals().get(g).required() && goalState[g] == FAILED;
    }
    if (anyFailed) {
      end(false, now, out);
    } else if (wonByGoals()) {
      end(true, now, out);
    } else {
      long limit = limitSteps();
      if (limit > 0 && time >= limit) {
        end(allRequiredHeld(), now, out);
      }
    }
  }

  /**
   * The mission is won when every required goal is reached, or holds and is judged, with at least
   * one required goal reached; a goal that holds is reached when the mission ends.
   */
  private boolean wonByGoals() {
    boolean reached = false;
    for (int g = 0; g < goalState.length; g++) {
      MissionDef.Goal goal = def.goals().get(g);
      if (!goal.required()) {
        continue;
      }
      if (goalState[g] == DONE) {
        reached = true;
      } else if (!(goalState[g] == PENDING && holdsToTheEnd(g))) {
        return false;
      }
    }
    return reached;
  }

  /** When the time is up: won if no required goal is left to reach. */
  private boolean allRequiredHeld() {
    for (int g = 0; g < goalState.length; g++) {
      if (def.goals().get(g).required()
          && goalState[g] != DONE
          && !(goalState[g] == PENDING && holdsToTheEnd(g))) {
        return false;
      }
    }
    return true;
  }

  /** A goal that holds without a time limit, judged: it is reached when the mission is won. */
  private boolean holdsToTheEnd(int g) {
    MissionDef.Goal goal = def.goals().get(g);
    return holds(goal) && goal.timeLimit() == 0 && since[g] >= 0;
  }

  private void end(boolean winning, long now, List<SimEvent> out) {
    if (winning) {
      for (int g = 0; g < goalState.length; g++) {
        if (goalState[g] == PENDING && holds(def.goals().get(g)) && since[g] >= 0) {
          settle(g, DONE, now, out);
        }
      }
    }
    over = true;
    won = winning;
    stars = winning ? starsEarned() : 0;
    out.add(new SimEvent.MatchOver(now, winning ? ships.team[FIRST] : Duel.NO_TEAM));
  }

  /**
   * The stars a win earns (FX_R10.10): one for each star, from the first, whose every limit the
   * mission kept, and every star's before it. The time is the mission's; the fuel and the damage
   * are the players' together, held to the star's limit times the players (FX_R09.12).
   */
  private int starsEarned() {
    int earned = 0;
    for (MissionDef.Star star : def.stars()) {
      if (!within(time * DT, star.seconds())
          || !within(fuelUsed, star.fuel() * players)
          || !within(damageTaken, star.damage() * players)) {
        break;
      }
      earned++;
    }
    return earned;
  }

  /** A measure within a limit; a limit of 0 is none. */
  private static boolean within(double measure, double limit) {
    return limit == 0 || measure <= limit;
  }

  boolean over() {
    return over;
  }

  /**
   * Tells whether a ship is a player's of a mission that is won: nothing hurts it any more (the W9
   * gate's levels review, D1; docs/adr/0104, addendum 2026-12-11). The world goes on while the game
   * shows the end, and a wave the mission set off, or anything else, would otherwise take a ship
   * that has won and count a loss against it. A lost mission spares nothing, and the computer's
   * ships are hurt as before.
   *
   * @param ship the ship's slot
   */
  boolean spares(int ship) {
    return on && over && won && ship < players;
  }

  /** The winning team: the players' when it was won; -1 while it runs or when it was lost. */
  int winner() {
    return over && won ? ships.team[FIRST] : Duel.NO_TEAM;
  }

  /** The steps the mission lasts: its own limit or the rules', the shorter; 0 for none. */
  long limitSteps() {
    long own = on ? steps(def.timeLimit()) : 0;
    long theirs = rules.timeLimitSteps;
    if (own == 0) {
      return theirs;
    }
    return theirs == 0 ? own : StrictMath.min(own, theirs);
  }

  // ---------------------------------------------------------------------------------------------
  // The level's things by name (FX_R10.12)

  /** The level's mother ships, which a mission names as it names any object (docs/adr/0084). */
  private MotherShips motherShips;

  /** Lets the mission see the mother ships: whether one exists, where it is, its core's hull. */
  void seeMotherShips(MotherShips ships) {
    this.motherShips = ships;
  }

  /** The index of the mother ship of a name, or -1 for none. */
  private int motherIndex(String name) {
    return motherShips == null ? -1 : motherShips.index(name);
  }

  private boolean exists(String name) {
    int m = motherIndex(name);
    if (m >= 0) {
      return !motherShips.destroyed[m];
    }
    int e = enemyIndex(name);
    if (e >= 0) {
      int slot = computers.slotOf(e);
      return slot >= 0 && !ships.destroyed[slot];
    }
    int p = pickups.index(name);
    if (p >= 0) {
      return !pickups.taken(p);
    }
    return freeIndex(name) >= 0;
  }

  /**
   * Tells whether a player (for an empty name: the first in makes it so, the last out ends it), a
   * computer ship or a loose object is in a zone.
   */
  private boolean inside(String name, int z) {
    if (z < 0) {
      return false;
    }
    if (name.isEmpty()) {
      for (int i = 0; i < players; i++) {
        if (!ships.destroyed[i] && zones.contains(z, ships.x[i], ships.y[i])) {
          return true;
        }
      }
      return false;
    }
    int m = motherIndex(name);
    if (m >= 0) {
      // A mother ship is in a zone when its centre is.
      return !motherShips.destroyed[m] && zones.contains(z, motherShips.x[m], motherShips.y[m]);
    }
    int e = enemyIndex(name);
    if (e >= 0) {
      int slot = computers.slotOf(e);
      return slot >= 0 && !ships.destroyed[slot] && zones.contains(z, ships.x[slot], ships.y[slot]);
    }
    int f = freeIndex(name);
    return f >= 0 && zones.contains(z, free.x[f], free.y[f]);
  }

  /**
   * The hull of the players (for an empty name: the weakest in play's, FX_R09.12), a computer ship
   * or a loose object. One destroyed has none left; one not yet in play has no number.
   */
  private double hull(String name) {
    if (name.isEmpty()) {
      return playersHull();
    }
    int m = motherIndex(name);
    if (m >= 0) {
      // A mother ship's hull is its core's.
      return motherShips.destroyed[m] ? 0 : motherShips.hull(m);
    }
    int e = enemyIndex(name);
    if (e >= 0) {
      int slot = computers.slotOf(e);
      if (slot < 0) {
        return Double.NaN;
      }
      return ships.destroyed[slot] ? 0 : ships.hull[slot];
    }
    int f = freeIndex(name);
    if (f >= 0) {
      return free.hull[f];
    }
    int w = watched.indexOf(name);
    return w >= 0 && destroyed[w] ? 0 : Double.NaN;
  }

  /** The weakest hull of the players in play; of them all when none is. */
  private double playersHull() {
    double least = Double.POSITIVE_INFINITY;
    for (int i = 0; i < players; i++) {
      if (!ships.destroyed[i]) {
        least = StrictMath.min(least, ships.hull[i]);
      }
    }
    if (least == Double.POSITIVE_INFINITY) {
      least = ships.hull[FIRST];
      for (int i = 1; i < players; i++) {
        least = StrictMath.min(least, ships.hull[i]);
      }
    }
    return least;
  }

  /** Tells whether a player in a zone is at a speed. */
  private boolean fastIn(int z, double speed) {
    for (int i = 0; i < players && z >= 0; i++) {
      if (!ships.destroyed[i]
          && zones.contains(z, ships.x[i], ships.y[i])
          && StrictMath.hypot(ships.vx[i], ships.vy[i]) >= speed) {
        return true;
      }
    }
    return false;
  }

  private int enemyIndex(EnemyDef enemy) {
    return enemy == null ? -1 : enemyIndex(enemy.id());
  }

  private int enemyIndex(String name) {
    for (int e = 0; e < level.enemies().size(); e++) {
      if (level.enemies().get(e).id().equals(name)) {
        return e;
      }
    }
    return -1;
  }

  private int freeIndex(String name) {
    for (int f = 0; f < free.count; f++) {
      if (free.defs[f].id().equals(name)) {
        return f;
      }
    }
    return -1;
  }

  private int zone(String name) {
    for (int z = 0; z < level.zones().size(); z++) {
      if (level.zones().get(z).id().equals(name)) {
        return z;
      }
    }
    return -1;
  }

  private GateDef gate(String name) {
    for (GateDef gate : level.gates()) {
      if (gate.id().equals(name)) {
        return gate;
      }
    }
    return null;
  }

  private int pad(String name) {
    for (int p = 0; p < level.pads().size(); p++) {
      if (level.pads().get(p).id().equals(name)) {
        return p;
      }
    }
    return -1;
  }

  private int body(String name) {
    for (int b = 0; b < level.bodies().size(); b++) {
      if (level.bodies().get(b).id().equals(name)) {
        return b;
      }
    }
    return -1;
  }

  private int point(String name) {
    for (int p = 0; p < level.gravityPoints().size(); p++) {
      if (level.gravityPoints().get(p).id().equals(name)) {
        return p;
      }
    }
    return -1;
  }

  private int goalIndex(String name) {
    for (int g = 0; g < def.goals().size(); g++) {
      if (def.goals().get(g).id().equals(name)) {
        return g;
      }
    }
    return -1;
  }

  private static long steps(double seconds) {
    return StrictMath.round(seconds * SimConstants.TICKS_PER_SECOND);
  }

  // ---------------------------------------------------------------------------------------------
  // The view and the state sum

  /**
   * The mission as it stands.
   *
   * @param checkpoint the checkpoint to tell of, or null
   */
  MissionStatus status(MissionStatus checkpoint) {
    if (!on) {
      return MissionStatus.NONE;
    }
    List<GoalStatus> goals = new ArrayList<>();
    for (int g = 0; g < goalState.length; g++) {
      MissionDef.Goal goal = def.goals().get(g);
      double done;
      double of;
      switch (goal.type()) {
        case MissionDef.Goal.DESTROY -> {
          done = destroyedCount(goal);
          of = destroyNeeded(goal);
        }
        case MissionDef.Goal.COLLECT -> {
          done = countCollected(goal);
          of = goal.count();
        }
        case MissionDef.Goal.SURVIVE -> {
          done = since[g] < 0 ? 0 : StrictMath.min(goal.seconds(), (time - since[g]) * DT);
          of = goal.seconds();
        }
        case MissionDef.Goal.HOLD -> {
          done = StrictMath.min(goal.seconds(), amount[g]);
          of = goal.seconds();
        }
        case MissionDef.Goal.AEROBATICS -> {
          done = goal.body().isEmpty() ? 0 : StrictMath.min(goal.count(), amount[g]);
          of = goal.body().isEmpty() ? 0 : goal.count();
        }
        case MissionDef.Goal.DELIVER -> {
          int left = 0;
          for (boolean each : delivered[g]) {
            left += each ? 1 : 0;
          }
          done = left;
          of = delivered[g].length;
        }
        default -> {
          done = 0;
          of = 0;
        }
      }
      goals.add(new GoalStatus(goal.id(), stateOf(goalState[g]), shown[g], done, of));
    }
    List<Integer> counted = new ArrayList<>();
    for (long value : counters) {
      counted.add((int) value);
    }
    List<Boolean> set = new ArrayList<>();
    for (boolean flag : flags) {
      set.add(flag);
    }
    List<Double> left = new ArrayList<>();
    for (long steps : timers) {
      left.add(steps < 0 ? -1 : steps * DT);
    }
    List<String> holding = new ArrayList<>();
    for (int p = 0; p < pickupState.length; p++) {
      if (pickupState[p] == HELD || pickupState[p] == HOME) {
        holding.add(level.pickups().get(p).id());
      }
    }
    return new MissionStatus(
        time * DT,
        goals,
        counted,
        set,
        left,
        holding,
        fuelUsed,
        damageTaken,
        over,
        won,
        stars,
        checkpoint);
  }

  /** The view's status: as it stands, with the latest checkpoint. */
  MissionStatus status() {
    return status(saved);
  }

  private int countCollected(MissionDef.Goal goal) {
    int n = 0;
    for (int state : pickupState) {
      n +=
          goal.place().isEmpty()
              ? (state == HELD || state == HOME ? 1 : 0)
              : (state == HOME ? 1 : 0);
    }
    return n;
  }

  /** Adds the mission's state to a state sum; nothing for a match that is no mission. */
  long hash(long hash) {
    if (!on) {
      return hash;
    }
    long h = StateHash.mix(hash, time);
    // The level of difficulty decides what the conditions find, and the computer ships' pilots.
    h = StateHash.mix(h, MissionDef.DIFFICULTIES.indexOf(difficulty));
    h = bodies.hash(points.hash(turrets.hashTeams(h)));
    for (long value : counters) {
      h = StateHash.mix(h, value);
    }
    for (boolean flag : flags) {
      h = StateHash.mix(h, flag ? 1 : 0);
    }
    for (long steps : timers) {
      h = StateHash.mix(h, steps);
    }
    for (int g = 0; g < goalState.length; g++) {
      h = StateHash.mix(h, goalState[g]);
      h = StateHash.mix(h, shown[g] ? 1 : 0);
      h = StateHash.mix(h, since[g]);
      h = StateHash.mix(h, Double.doubleToLongBits(fuelAt[g]));
      h = StateHash.mix(h, Double.doubleToLongBits(amount[g]));
      h = StateHash.mix(h, fastEnough[g] ? 1 : 0);
      h = StateHash.mix(h, slung[g] ? 1 : 0);
      // Each player's lap and sling, the first player's first: one player's as before.
      for (int i = 0; i < players; i++) {
        h = StateHash.mix(h, lapIn[g][i] ? 1 : 0);
        h = StateHash.mix(h, Double.doubleToLongBits(lapAngle[g][i]));
        h = StateHash.mix(h, Double.doubleToLongBits(lapSwept[g][i]));
        h = StateHash.mix(h, slingIn[g][i] ? 1 : 0);
        h = StateHash.mix(h, Double.doubleToLongBits(slingAngle[g][i]));
        h = StateHash.mix(h, Double.doubleToLongBits(slingSwept[g][i]));
        h = StateHash.mix(h, slingTouched[g][i] ? 1 : 0);
      }
    }
    for (int state : pickupState) {
      h = StateHash.mix(h, state);
    }
    if (players > 1) {
      // Who holds each pickup; with one player always the one, and not summed (FX_R09.12).
      for (int who : holder) {
        h = StateHash.mix(h, who);
      }
    }
    for (boolean[] goal : delivered) {
      for (boolean left : goal) {
        h = StateHash.mix(h, left ? 1 : 0);
      }
    }
    for (int e = 0; e < spent.length; e++) {
      h = StateHash.mix(h, spent[e] ? 1 : 0);
      h = StateHash.mix(h, before[e] ? 1 : 0);
    }
    for (Waiting run : waiting) {
      h = StateHash.mix(StateHash.mix(h, run.event()), run.due());
    }
    for (Signal signal : signals) {
      h =
          StateHash.mix(
              StateHash.mix(StateHash.mix(h, signal.kind()), signal.index()), signal.value());
    }
    for (int w = 0; w < watched.size(); w++) {
      h = StateHash.mix(h, destroyed[w] ? 1 : 0);
      h = StateHash.mix(h, lost[w] ? 1 : 0);
    }
    for (int k : kills) {
      h = StateHash.mix(h, k);
    }
    h = StateHash.mix(h, Double.doubleToLongBits(fuelUsed));
    for (double fuel : lastFuel) {
      h = StateHash.mix(h, Double.doubleToLongBits(fuel));
    }
    h = StateHash.mix(h, Double.doubleToLongBits(damageTaken));
    h = StateHash.mix(h, over ? 1 : 0);
    h = StateHash.mix(h, won ? 1 : 0);
    h = StateHash.mix(h, stars);
    return saved == null ? StateHash.mix(h, 0) : hash(StateHash.mix(h, 1), saved);
  }

  /** Adds a saved checkpoint to a state sum, field by field, in a fixed order. */
  private static long hash(long hash, MissionStatus status) {
    long h = StateHash.mix(hash, Double.doubleToLongBits(status.seconds()));
    for (GoalStatus goal : status.goals()) {
      h =
          StateHash.mix(
              h,
              goal.state() == GoalStatus.State.DONE
                  ? DONE
                  : goal.state() == GoalStatus.State.FAILED ? FAILED : PENDING);
      h = StateHash.mix(h, goal.shown() ? 1 : 0);
      h = StateHash.mix(h, Double.doubleToLongBits(goal.amount()));
    }
    for (int value : status.counters()) {
      h = StateHash.mix(h, value);
    }
    for (boolean flag : status.flags()) {
      h = StateHash.mix(h, flag ? 1 : 0);
    }
    for (double left : status.timers()) {
      h = StateHash.mix(h, Double.doubleToLongBits(left));
    }
    for (String pickup : status.held()) {
      // A text's hash code is the same on every platform: the language fixes how it is made.
      h = StateHash.mix(h, pickup.hashCode());
    }
    h = StateHash.mix(h, Double.doubleToLongBits(status.fuel()));
    return StateHash.mix(h, Double.doubleToLongBits(status.damage()));
  }
}
