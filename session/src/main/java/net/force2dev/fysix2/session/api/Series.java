package net.force2dev.fysix2.session.api;

import java.util.ArrayList;
import java.util.List;

/** Duels played in a row until a team has won a set number of them (FX_R13.03). */
public final class Series {

  private final int winsNeeded;
  private final List<Integer> winners = new ArrayList<>();

  /**
   * Starts a series.
   *
   * @param winsNeeded the number of wins that takes the series, at least 1
   */
  public Series(int winsNeeded) {
    if (winsNeeded < 1) {
      throw new IllegalArgumentException("a series needs at least one win: " + winsNeeded);
    }
    this.winsNeeded = winsNeeded;
  }

  /**
   * Notes how a match ended.
   *
   * @param winner the winning team, or -1 for a draw, which counts for no one
   * @throws IllegalStateException when the series is already won
   */
  public void matchEnded(int winner) {
    if (winner() >= 0) {
      throw new IllegalStateException("the series is already won by team " + winner());
    }
    winners.add(winner);
  }

  /**
   * The wins of a team so far.
   *
   * @param team the team
   * @return the number of matches it won
   */
  public int wins(int team) {
    int n = 0;
    for (int winner : winners) {
      n += winner == team ? 1 : 0;
    }
    return n;
  }

  /**
   * The matches played, draws included.
   *
   * @return the number of matches
   */
  public int played() {
    return winners.size();
  }

  /**
   * The team that has taken the series.
   *
   * @return the team, or -1 while no team has the wins needed
   */
  public int winner() {
    for (int winner : winners) {
      if (winner >= 0 && wins(winner) >= winsNeeded) {
        return winner;
      }
    }
    return -1;
  }

  /**
   * The number of wins that takes the series.
   *
   * @return the number
   */
  public int winsNeeded() {
    return winsNeeded;
  }
}
