package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * The points each player's aerobatics give (FX_R13.05): each stunt the simulation recognises is
 * worth the points the client's tuning gives it, they add up over the match, and the latest is
 * shown on the player's display for a while. A computer ship's stunts give no one points.
 */
final class StuntScore {

  private final ClientTuning tuning;
  private final int[] points;
  private final SimEvent.Stunt[] latest;
  private final int[] latestPoints;
  private final double[] left;

  /**
   * A score of nothing.
   *
   * @param tuning the points of each stunt and how long one is shown
   * @param players how many slots the players fly; those after are the computer's
   */
  StuntScore(ClientTuning tuning, int players) {
    this.tuning = tuning;
    points = new int[players];
    latest = new SimEvent.Stunt[players];
    latestPoints = new int[players];
    left = new double[players];
  }

  /** Gives a player the points of a stunt flown, and shows it. */
  void add(SimEvent.Aerobatics flown) {
    int slot = flown.slot();
    if (slot < 0 || slot >= points.length) {
      return;
    }
    int worth = worth(flown.stunt());
    points[slot] += worth;
    latest[slot] = flown.stunt();
    latestPoints[slot] = worth;
    left[slot] = tuning.featShownSeconds();
  }

  /**
   * The points a player's stunts have given in the match so far.
   *
   * @param slot the player's slot
   * @return the sum
   */
  int points(int slot) {
    return slot < points.length ? points[slot] : 0;
  }

  /** Lets the time a stunt is shown run down. */
  void age(double seconds) {
    for (int slot = 0; slot < left.length; slot++) {
      left[slot] = Math.max(0, left[slot] - seconds);
    }
  }

  /** The points a stunt is worth. */
  private int worth(SimEvent.Stunt stunt) {
    return (int)
        Math.round(
            switch (stunt) {
              case SLING -> tuning.featSlingPoints();
              case NEAR_PASS -> tuning.featNearPassPoints();
              case LAP -> tuning.featLapPoints();
              case CURVED_SHOT -> tuning.featCurvedShotPoints();
              case MOVING_LANDING -> tuning.featMovingLandingPoints();
            });
  }

  /** The text of a stunt's name. */
  static String key(SimEvent.Stunt stunt) {
    return switch (stunt) {
      case SLING -> "stunt.sling";
      case NEAR_PASS -> "stunt.nearPass";
      case LAP -> "stunt.lap";
      case CURVED_SHOT -> "stunt.curvedShot";
      case MOVING_LANDING -> "stunt.movingLanding";
    };
  }

  /**
   * The lines of a player's display: the sum, once there is one, and the stunt just flown.
   *
   * @param slot the player's slot
   * @param texts the interface's texts
   * @param lines where the lines are added
   */
  void display(int slot, Texts texts, List<String> lines) {
    if (points[slot] > 0) {
      lines.add(texts.format("hud.stuntPoints", points[slot]));
    }
    if (left[slot] > 0 && latest[slot] != null) {
      lines.add(texts.format("hud.stunt", texts.get(key(latest[slot])), latestPoints[slot]));
    }
  }

  /**
   * The line of the results that tells each player's points; empty when no one has any.
   *
   * @param texts the interface's texts
   * @param players the player, 0 to 3, who flies each slot
   * @return the line
   */
  String results(Texts texts, List<Integer> players) {
    List<String> each = new ArrayList<>();
    boolean any = false;
    for (int slot = 0; slot < points.length; slot++) {
      each.add(texts.format("results.stuntPlayer", players.get(slot) + 1, points[slot]));
      any |= points[slot] > 0;
    }
    return any ? texts.format("results.stunts", String.join("  ", each)) : "";
  }
}
