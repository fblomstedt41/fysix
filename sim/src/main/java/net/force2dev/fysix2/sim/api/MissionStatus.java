package net.force2dev.fysix2.sim.api;

import java.util.ArrayList;
import java.util.List;

/**
 * How a mission stands after the latest step (FX_R10.02–FX_R10.05, FX_R10.09). Its counters, flags
 * and timers are in the order the mission names them.
 *
 * @param seconds how long the mission has run
 * @param goals every goal, in the mission's order, shown or not
 * @param counters the value of each counter
 * @param flags whether each flag is set
 * @param timers the seconds each timer has left; -1 for one that is not running
 * @param held the pickups the player holds, carried or brought home, in the level's order
 * @param over true from the step the mission was won or lost
 * @param won true when it was won
 * @param checkpoint the mission as it stood when the latest checkpoint was saved, without a
 *     checkpoint of its own; null before any is saved
 */
public record MissionStatus(
    double seconds,
    List<GoalStatus> goals,
    List<Integer> counters,
    List<Boolean> flags,
    List<Double> timers,
    List<String> held,
    boolean over,
    boolean won,
    MissionStatus checkpoint) {

  /** The status of a match that is no mission. */
  public static final MissionStatus NONE =
      new MissionStatus(
          0, List.of(), List.of(), List.of(), List.of(), List.of(), false, false, null);

  /** Copies the lists. */
  public MissionStatus {
    goals = List.copyOf(goals);
    counters = List.copyOf(counters);
    flags = List.copyOf(flags);
    timers = List.copyOf(timers);
    held = List.copyOf(held);
  }

  /**
   * The goals the player is shown now, in the mission's order (FX_R10.08).
   *
   * @return the shown goals
   */
  public List<GoalStatus> shownGoals() {
    List<GoalStatus> shown = new ArrayList<>();
    for (GoalStatus goal : goals) {
      if (goal.shown()) {
        shown.add(goal);
      }
    }
    return shown;
  }
}
