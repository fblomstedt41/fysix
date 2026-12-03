package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.session.api.PlayerStats;
import net.force2dev.fysix2.sim.api.EventSink;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.MissionStatus;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * The panel of a test play from the editor (docs/adr/0071), in the pane's upper right corner: the
 * time, the fuel burnt, the top speed and the damage taken, as a basis for star limits and records
 * (FX_R11.16); and, of a mission, the events set off in order, the counters' values, the flags, the
 * timers and the goals' state, and the event the builder may set off by hand (FX_R11.21). Of a
 * mission, the time, fuel and damage are the mission's own ({@link MissionStatus}), which its stars
 * judge (FX_R10.10, docs/adr/0070); of a level alone, the match's time and statistics and the
 * damage counted alike, the shield's and the hull's. It reads the match's events and statistics,
 * and decides nothing of the play.
 */
final class TestPanel implements EventSink {

  /** How many of the latest events set off the panel lists. */
  static final int LOG_LINES = 8;

  /** The key that chooses the event before, the one after, and the one that sets it off. */
  static final String PREVIOUS = "F6";

  static final String NEXT = "F7";

  static final String SET_OFF = "F8";

  /** An event set off: when, which, and whether by hand. */
  private record Fired(double seconds, String event, boolean byHand) {}

  private final MissionDef mission;
  private final Texts texts;
  private final List<Fired> fired = new ArrayList<>();

  /** The events set off by hand and not yet told by the simulation. */
  private final List<String> asked = new ArrayList<>();

  private double damage;
  private int chosen;

  /**
   * A panel.
   *
   * @param mission the mission played, or null for a test play of a level alone
   * @param texts the interface's words
   */
  TestPanel(MissionDef mission, Texts texts) {
    this.mission = mission;
    this.texts = texts;
  }

  @Override
  public void accept(SimEvent event) {
    if (event instanceof SimEvent.EventFired set) {
      fired.add(
          new Fired(
              set.tick() * SimConstants.TICK_SECONDS, set.event(), asked.remove(set.event())));
    } else if (event instanceof SimEvent.Damaged hurt && hurt.slot() == 0) {
      // The damage the player's ship took, to its shield and its hull, as a mission counts it.
      damage += hurt.shieldLoss() + hurt.hullLoss();
    }
  }

  /**
   * An event is set off by hand: when the simulation tells of it, the panel lists it as such. Said
   * for the key that sets one off, and for each one among the steps a test play from a checkpoint
   * is wound forward through (FX_R11.28).
   *
   * @param event the event's name
   */
  void setOffByHand(String event) {
    asked.add(event);
  }

  /**
   * A key pressed during the test play: the event before or after is chosen, or the one chosen is
   * set off by hand.
   *
   * @param key the key's name
   * @return the event to set off, or null
   */
  String key(String key) {
    if (mission == null || mission.events().isEmpty()) {
      return null;
    }
    int events = mission.events().size();
    switch (key) {
      case PREVIOUS -> chosen = Math.floorMod(chosen - 1, events);
      case NEXT -> chosen = Math.floorMod(chosen + 1, events);
      case SET_OFF -> {
        String event = mission.events().get(chosen).id();
        setOffByHand(event);
        return event;
      }
      default -> {
        // Every other key is the player's.
      }
    }
    return null;
  }

  /**
   * The panel's block of the display, fitted to its place (docs/adr/0071, addendum 2026-12-03): no
   * more lines than the pane has room for, and none wider than a display. A mission with more
   * goals, counters, flags or timers than there is room for shows the beginning of each list, as
   * many of each as fit, and a line under it that says how many more there are; the headings, the
   * latest events and the event to set off by hand are always there. A name too long for its line
   * is cut, not the state or the number after it.
   *
   * @param seconds how long the play has gone on
   * @param player the player's statistics
   * @param status the mission as it stands; {@link MissionStatus#NONE} for a level alone
   * @param room how many lines the pane has room for in its corner
   * @param width how wide a line may be, in pixels as {@code TextMetrics.width} counts
   * @return the block, in the upper right corner
   */
  HudBlock block(double seconds, PlayerStats player, MissionStatus status, int room, double width) {
    // Of a mission, the numbers its stars are judged by, so that the panel reads what they judge.
    boolean ofMission = mission != null;
    double time = ofMission ? status.seconds() : seconds;
    double fuel = ofMission ? status.fuel() : player.fuelUsed();
    double lost = ofMission ? status.damage() : damage;
    List<String> lines = new ArrayList<>();
    lines.add(texts.get("testPlay.title"));
    lines.add(texts.format("testPlay.stats", Texts.number(time, 1), Texts.number(fuel, 0)));
    lines.add(
        texts.format("testPlay.stats2", Texts.number(player.topSpeed(), 0), Texts.number(lost, 0)));
    if (mission != null) {
      missionLines(status, lines, room, width);
    }
    return new HudBlock(Palette.LIGHT, lines.subList(0, Math.min(lines.size(), room)), 1);
  }

  /** A list of the panel: its heading, and a line for each thing it lists. */
  private record Listed(String heading, List<String> items) {}

  private void missionLines(MissionStatus status, List<String> lines, int room, double width) {
    List<String> goals = new ArrayList<>();
    for (GoalStatus goal : status.goals()) {
      String state =
          texts.get(
              switch (goal.state()) {
                case PENDING -> "testPlay.pending";
                case DONE -> "testPlay.done";
                case FAILED -> "testPlay.failed";
              });
      if (!goal.shown()) {
        goals.add(named(goal.id(), width, id -> texts.format("testPlay.goalHidden", id, state)));
      } else if (goal.needed() > 0) {
        goals.add(
            named(
                goal.id(),
                width,
                id ->
                    texts.format(
                        "testPlay.goalCounted",
                        id,
                        state,
                        Texts.number(goal.amount(), 0),
                        Texts.number(goal.needed(), 0))));
      } else {
        goals.add(named(goal.id(), width, id -> texts.format("testPlay.goal", id, state)));
      }
    }
    List<String> counters = new ArrayList<>();
    for (int c = 0; c < mission.counters().size() && c < status.counters().size(); c++) {
      int value = status.counters().get(c);
      counters.add(
          named(mission.counters().get(c), width, n -> texts.format("testPlay.counter", n, value)));
    }
    List<String> flags = new ArrayList<>();
    for (int f = 0; f < mission.flags().size() && f < status.flags().size(); f++) {
      String key = status.flags().get(f) ? "testPlay.flagSet" : "testPlay.flagClear";
      flags.add(named(mission.flags().get(f), width, n -> texts.format(key, n)));
    }
    List<String> timers = new ArrayList<>();
    for (int t = 0; t < mission.timers().size() && t < status.timers().size(); t++) {
      double left = status.timers().get(t);
      timers.add(
          named(
              mission.timers().get(t),
              width,
              n ->
                  left < 0
                      ? texts.format("testPlay.timerStopped", n)
                      : texts.format("testPlay.timer", n, Texts.number(left, 1))));
    }
    List<String> events = new ArrayList<>();
    if (fired.isEmpty()) {
      events.add(texts.get("testPlay.noEvents"));
    }
    for (Fired each : fired.subList(Math.max(0, fired.size() - LOG_LINES), fired.size())) {
      events.add(
          named(
              each.event(),
              width,
              n ->
                  texts.format(
                      each.byHand() ? "testPlay.eventByHand" : "testPlay.event",
                      Texts.number(each.seconds(), 1),
                      n)));
    }
    List<String> byHand = new ArrayList<>();
    if (!mission.events().isEmpty()) {
      String event = mission.events().get(chosen).id();
      String oneLine = texts.format("testPlay.byHand", event);
      if (TextMetrics.width(oneLine) <= width) {
        byHand.add(oneLine);
      } else {
        // Too wide for one line: the keys, and the event's name on a line of its own.
        byHand.add(texts.format("testPlay.byHand", "").stripTrailing());
        byHand.add(named(event, width, n -> texts.format("testPlay.byHandEvent", n)));
      }
    }
    // The goals always have their heading; the other lists only when the mission has any.
    List<Listed> lists = new ArrayList<>();
    lists.add(new Listed(texts.get("testPlay.goals"), goals));
    if (!mission.counters().isEmpty()) {
      lists.add(new Listed(texts.get("testPlay.counters"), counters));
    }
    if (!mission.flags().isEmpty()) {
      lists.add(new Listed(texts.get("testPlay.flags"), flags));
    }
    if (!mission.timers().isEmpty()) {
      lists.add(new Listed(texts.get("testPlay.timers"), timers));
    }
    // What the lists may take: the pane's room less the lines above, the events and the keys.
    int forLists = room - lines.size() - 1 - events.size() - byHand.size();
    int most = most(lists, forLists);
    for (Listed list : lists) {
      lines.add(list.heading());
      if (list.items().size() <= most) {
        lines.addAll(list.items());
      } else {
        lines.addAll(list.items().subList(0, most - 1));
        lines.add(texts.format("testPlay.more", list.items().size() - (most - 1)));
      }
    }
    lines.add(texts.get("testPlay.events"));
    lines.addAll(events);
    lines.addAll(byHand);
  }

  /**
   * The most lines each list may take under its heading, the same for all, so that together they
   * take no more than a number of lines; a list with more to show gives its last line to saying how
   * many more. At least two: one thing and that line.
   */
  private static int most(List<Listed> lists, int room) {
    int most = 2;
    for (Listed list : lists) {
      most = Math.max(most, list.items().size());
    }
    while (most > 2 && taken(lists, most) > room) {
      most--;
    }
    return most;
  }

  private static int taken(List<Listed> lists, int most) {
    int taken = 0;
    for (Listed list : lists) {
      taken += 1 + Math.min(most, list.items().size());
    }
    return taken;
  }

  private static String named(String name, double room, UnaryOperator<String> line) {
    return TextFit.named(name, room, line);
  }
}
