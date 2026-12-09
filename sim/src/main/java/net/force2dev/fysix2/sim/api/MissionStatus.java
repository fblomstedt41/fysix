package net.force2dev.fysix2.sim.api;

import java.util.List;

/**
 * How a mission stands after the latest step (FX_R10.02–FX_R10.05, FX_R10.09, FX_R10.10). Its
 * counters, flags and timers are in the order the mission names them. With several players
 * (FX_R09.12) it is the players' together: one mission, one clock, one set of goals.
 *
 * @param seconds how long the mission has run
 * @param goals every goal, in the mission's order, shown or not
 * @param counters the value of each counter
 * @param flags whether each flag is set
 * @param timers the seconds each timer has left; -1 for one that is not running
 * @param held the pickups the players hold, carried or brought home, in the level's order; with
 *     several players, theirs together (FX_R09.12, docs/adr/0086)
 * @param fuel the fuel the players have burnt since the mission began, together; fuel taken on is
 *     not taken off it (FX_R10.10). A star's limit on it is the mission's times the players
 * @param damage the damage the players' ships have taken since the mission began, together, the
 *     shield's and the hull's, in points; a ship destroyed outright counts what it had left. A
 *     star's limit on it is the mission's times the players
 * @param over true from the step the mission was won or lost
 * @param won true when it was won
 * @param stars the stars the win earned, 0 to 3, by the mission's limits (FX_R10.10); 0 while it
 *     runs and when it was lost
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
    double fuel,
    double damage,
    boolean over,
    boolean won,
    int stars,
    MissionStatus checkpoint) {

  /** The status of a match that is no mission. */
  public static final MissionStatus NONE =
      new MissionStatus(
          0, List.of(), List.of(), List.of(), List.of(), List.of(), 0, 0, false, false, 0, null);

  /** Copies the lists. */
  public MissionStatus {
    goals = List.copyOf(goals);
    counters = List.copyOf(counters);
    flags = List.copyOf(flags);
    timers = List.copyOf(timers);
    held = List.copyOf(held);
  }
}
