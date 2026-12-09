package net.force2dev.fysix2.sim.api;

import java.util.List;

/**
 * The state of a match of a team mode after the latest step (docs/adr/0081): the points, the flags,
 * what each ship carries and who holds each zone. A match of any other mode has {@link #NONE}.
 *
 * @param on whether the match is of a team mode
 * @param mode the mode, as {@link MatchSetup} names it; empty when none
 * @param scores the points of each team, by the team's number, from team 0 to the highest team in
 *     the match
 * @param scoreLimit the points that win at once; 0 for none
 * @param flags the flags of Erövra flaggan; empty in any other mode
 * @param crystals how many crystals each slot's ship carries, by slot; zeros but in Samlarkamp
 * @param zones the zones of Håll zonen; empty in any other mode
 * @param byTeam whether the ships start and come back at the start points of their teams: when the
 *     match is played in two teams, 0 and 1
 * @param carry the most crystals a ship carries; 0 but in Samlarkamp
 * @param tether how near a ship's centre must be to the ball's for its tether to hook it, in e; 0
 *     but in Boll
 */
public record TeamStatus(
    boolean on,
    String mode,
    List<Integer> scores,
    int scoreLimit,
    List<FlagStatus> flags,
    List<Integer> crystals,
    List<ZoneStatus> zones,
    boolean byTeam,
    int carry,
    double tether) {

  /** A match of no team mode. */
  public static final TeamStatus NONE =
      new TeamStatus(false, "", List.of(), 0, List.of(), List.of(), List.of(), false, 0, 0);

  /** Copies the lists. */
  public TeamStatus {
    scores = List.copyOf(scores);
    flags = List.copyOf(flags);
    crystals = List.copyOf(crystals);
    zones = List.copyOf(zones);
  }
}
