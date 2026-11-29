package net.force2dev.fysix2.sim.api;

/**
 * How the match stands after the latest step.
 *
 * @param over true from the step in which it ended (FX_R09.01.01)
 * @param winner the winning team, or -1 for a draw or while it is not over
 * @param secondsLeft seconds until the time limit, or -1 when there is none
 */
public record MatchStatus(boolean over, int winner, double secondsLeft) {}
