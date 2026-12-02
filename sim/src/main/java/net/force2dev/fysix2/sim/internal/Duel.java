package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * When a duel is over: when one team is left with ships in the match, or when the time is up
 * (FX_R09.01.01). Only the players' ships count: a ship the computer flies is part of the level, as
 * a turret is, and neither wins nor loses. The flight lab never ends.
 */
final class Duel {

  /** No team won: a draw, or the match is not over. */
  static final int NO_TEAM = -1;

  private final Ships ships;
  private final Rules rules;

  /** The players' slots: the first ones. */
  private final int players;

  private final int teamsAtStart;
  boolean over;
  int winner = NO_TEAM;

  Duel(Ships ships, Rules rules, int players) {
    this.ships = ships;
    this.rules = rules;
    this.players = players;
    this.teamsAtStart = teams(true).size();
  }

  private List<Integer> teams(boolean all) {
    List<Integer> teams = new ArrayList<>();
    for (int i = 0; i < players; i++) {
      if ((all || ships.inMatch(i)) && !teams.contains(ships.team[i])) {
        teams.add(ships.team[i]);
      }
    }
    return teams;
  }

  /** Decides, after a step, whether the match is over and who won. */
  void check(long now, long ticksDone, List<SimEvent> out) {
    if (over || !rules.lastStanding) {
      return;
    }
    List<Integer> left = teams(false);
    if (left.isEmpty() || (teamsAtStart >= 2 && left.size() == 1)) {
      end(now, left.size() == 1 ? left.get(0) : NO_TEAM, out);
    } else if (rules.timeLimitSteps > 0 && ticksDone >= rules.timeLimitSteps) {
      end(now, mostLives(left), out);
    }
  }

  /** The team with the most lives left, or none when two or more have as many. */
  private int mostLives(List<Integer> teams) {
    int best = NO_TEAM;
    int bestLives = -1;
    boolean tied = false;
    for (int team : teams) {
      int lives = 0;
      for (int i = 0; i < players; i++) {
        lives += ships.team[i] == team ? ships.lives[i] : 0;
      }
      if (lives > bestLives) {
        best = team;
        bestLives = lives;
        tied = false;
      } else if (lives == bestLives) {
        tied = true;
      }
    }
    return tied ? NO_TEAM : best;
  }

  private void end(long now, int team, List<SimEvent> out) {
    over = true;
    winner = team;
    out.add(new SimEvent.MatchOver(now, team));
  }

  long hash(long hash) {
    if (!rules.lastStanding) {
      // The flight lab never ends; its state is what it was before matches came.
      return hash;
    }
    return StateHash.mix(StateHash.mix(hash, over ? 1 : 0), winner);
  }
}
