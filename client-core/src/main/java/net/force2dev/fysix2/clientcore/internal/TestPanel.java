package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.Palette;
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
        asked.add(event);
        return event;
      }
      default -> {
        // Every other key is the player's.
      }
    }
    return null;
  }

  /**
   * The panel's block of the display.
   *
   * @param seconds how long the play has gone on
   * @param player the player's statistics
   * @param status the mission as it stands; {@link MissionStatus#NONE} for a level alone
   * @return the block, in the upper right corner
   */
  HudBlock block(double seconds, PlayerStats player, MissionStatus status) {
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
      missionLines(status, lines);
    }
    return new HudBlock(Palette.LIGHT, lines, 1);
  }

  private void missionLines(MissionStatus status, List<String> lines) {
    lines.add(texts.get("testPlay.goals"));
    for (GoalStatus goal : status.goals()) {
      String state =
          texts.get(
              switch (goal.state()) {
                case PENDING -> "testPlay.pending";
                case DONE -> "testPlay.done";
                case FAILED -> "testPlay.failed";
              });
      if (!goal.shown()) {
        lines.add(texts.format("testPlay.goalHidden", goal.id(), state));
      } else if (goal.needed() > 0) {
        lines.add(
            texts.format(
                "testPlay.goalCounted",
                goal.id(),
                state,
                Texts.number(goal.amount(), 0),
                Texts.number(goal.needed(), 0)));
      } else {
        lines.add(texts.format("testPlay.goal", goal.id(), state));
      }
    }
    if (!mission.counters().isEmpty()) {
      lines.add(texts.get("testPlay.counters"));
      for (int c = 0; c < mission.counters().size() && c < status.counters().size(); c++) {
        lines.add(
            texts.format("testPlay.counter", mission.counters().get(c), status.counters().get(c)));
      }
    }
    if (!mission.flags().isEmpty()) {
      lines.add(texts.get("testPlay.flags"));
      for (int f = 0; f < mission.flags().size() && f < status.flags().size(); f++) {
        lines.add(
            texts.format(
                status.flags().get(f) ? "testPlay.flagSet" : "testPlay.flagClear",
                mission.flags().get(f)));
      }
    }
    if (!mission.timers().isEmpty()) {
      lines.add(texts.get("testPlay.timers"));
      for (int t = 0; t < mission.timers().size() && t < status.timers().size(); t++) {
        double left = status.timers().get(t);
        lines.add(
            left < 0
                ? texts.format("testPlay.timerStopped", mission.timers().get(t))
                : texts.format("testPlay.timer", mission.timers().get(t), Texts.number(left, 1)));
      }
    }
    lines.add(texts.get("testPlay.events"));
    if (fired.isEmpty()) {
      lines.add(texts.get("testPlay.noEvents"));
    }
    for (Fired each : fired.subList(Math.max(0, fired.size() - LOG_LINES), fired.size())) {
      lines.add(
          texts.format(
              each.byHand() ? "testPlay.eventByHand" : "testPlay.event",
              Texts.number(each.seconds(), 1),
              each.event()));
    }
    if (!mission.events().isEmpty()) {
      lines.add(texts.format("testPlay.byHand", mission.events().get(chosen).id()));
    }
  }
}
