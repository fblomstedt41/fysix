package net.force2dev.fysix2.ai;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.ai.internal.DuelBot;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Tells which of a duel's hits were made by a shot fired along an aim the curved aim found round a
 * body (FX_R12.05): a shot fired while its bot aimed curved, and the hit made by the shot of that
 * ship nearest the point of the hit, as the world stood before the step, fired within a few steps
 * of it. A shot carries no name in the world, so the shot is found by where it was and how old.
 */
final class BentShots {

  /** How many steps apart a shot's firing and its age may put it: shots leave 20 steps apart. */
  private static final int SLACK = 3;

  private final DuelBot[] bots;
  private final List<List<Long>> curvedFires = new ArrayList<>();
  private final boolean[] aimsCurved;
  private final int[] fired;
  private final int[] hits;
  private List<ShotState> before = List.of();

  /**
   * Follows the shots of a duel's bots.
   *
   * @param bots the bot of each slot
   */
  BentShots(DuelBot... bots) {
    this.bots = bots.clone();
    this.aimsCurved = new boolean[bots.length];
    this.fired = new int[bots.length];
    this.hits = new int[bots.length];
    for (int k = 0; k < bots.length; k++) {
      curvedFires.add(new ArrayList<>());
    }
  }

  /** Takes note of the world and the bots' aims before a step, after the bots have decided. */
  void beforeStep(WorldView view) {
    List<ShotState> shots = new ArrayList<>();
    for (int s = 0; s < view.shotCount(); s++) {
      shots.add(view.shot(s));
    }
    before = shots;
    for (int k = 0; k < bots.length; k++) {
      aimsCurved[k] = bots[k].aimsCurved();
    }
  }

  /** Takes note of an event of the step. */
  void accept(SimEvent event) {
    if (event instanceof SimEvent.Fired f && f.slot() < bots.length && aimsCurved[f.slot()]) {
      curvedFires.get(f.slot()).add(f.tick());
      fired[f.slot()]++;
    } else if (event instanceof SimEvent.Damaged d
        && d.cause() == SimEvent.DamageCause.SHOT
        && d.by() >= 0
        && d.by() < bots.length
        && d.by() != d.slot()) {
      ShotState nearest = null;
      double best = Double.MAX_VALUE;
      for (ShotState shot : before) {
        double apart = StrictMath.hypot(shot.x() - d.x(), shot.y() - d.y());
        if (shot.owner() == d.by() && apart < best) {
          best = apart;
          nearest = shot;
        }
      }
      if (nearest == null) {
        return;
      }
      long firedAt = d.tick() - 1 - StrictMath.round(nearest.age() / SimConstants.TICK_SECONDS);
      for (long tick : curvedFires.get(d.by())) {
        if (StrictMath.abs(tick - firedAt) <= SLACK) {
          hits[d.by()]++;
          return;
        }
      }
    }
  }

  /** The shots a slot fired along a curved aim. */
  int fired(int slot) {
    return fired[slot];
  }

  /** The hits of a slot with a shot fired along a curved aim. */
  int hits(int slot) {
    return hits[slot];
  }
}
