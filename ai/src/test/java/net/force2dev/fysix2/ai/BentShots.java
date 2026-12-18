package net.force2dev.fysix2.ai;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.ai.internal.DuelBot;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Tells which of a duel's hits were made by a shot of the gun fired along an aim the curved aim
 * found (FX_R12.05): a shot of the gun fired while its bot aimed curved, and the hit made by the
 * shot of the gun of that ship nearest the point of the hit, as the world stood before the step,
 * fired within a few steps of it. A shot carries no name in the world, so the shot is found by
 * where it was and how old. Of those hits it tells apart the ones round a body: whose straight line
 * from the muzzle to the point of the hit goes through a body. That is a sign of a bent shot, not a
 * proof: the bodies are taken as they stood at the hit, not along the flight nor at the firing (a
 * moon moves meanwhile), and a line that only grazes a body by a few e could have been flown by a
 * straight shot to a ship's hull beside it (the series' two such hits went 12.5 and 5.3 e deep;
 * docs/adr/0119).
 */
final class BentShots {

  /** How many steps apart a shot's firing and its age may put it: shots leave 20 steps apart. */
  private static final int SLACK = 3;

  /** A shot of the gun fired along a curved aim: when, and from where. */
  private record Fire(long tick, double x, double y) {}

  private final DuelBot[] bots;
  private final String gun;
  private final List<List<Fire>> curvedFires = new ArrayList<>();
  private final boolean[] aimsCurved;
  private final int[] fired;
  private final int[] hits;
  private final int[] roundHits;
  private List<ShotState> before = List.of();
  private List<BodyState> bodies = List.of();

  /**
   * Follows the shots of a duel's bots.
   *
   * @param gun the weapon of the bots' gun, whose shots alone are counted
   * @param bots the bot of each slot
   */
  BentShots(String gun, DuelBot... bots) {
    this.gun = gun;
    this.bots = bots.clone();
    this.aimsCurved = new boolean[bots.length];
    this.fired = new int[bots.length];
    this.hits = new int[bots.length];
    this.roundHits = new int[bots.length];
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
    List<BodyState> now = new ArrayList<>();
    for (int b = 0; b < view.bodyCount(); b++) {
      now.add(view.body(b));
    }
    bodies = now;
    for (int k = 0; k < bots.length; k++) {
      aimsCurved[k] = bots[k].aimsCurved();
    }
  }

  /** Takes note of an event of the step. */
  void accept(SimEvent event) {
    if (event instanceof SimEvent.Fired f
        && f.slot() < bots.length
        && aimsCurved[f.slot()]
        && f.weaponId().equals(gun)) {
      curvedFires.get(f.slot()).add(new Fire(f.tick(), f.x(), f.y()));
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
        if (shot.owner() == d.by() && shot.weaponId().equals(gun) && apart < best) {
          best = apart;
          nearest = shot;
        }
      }
      if (nearest == null) {
        return;
      }
      long firedAt = d.tick() - 1 - StrictMath.round(nearest.age() / SimConstants.TICK_SECONDS);
      for (Fire fire : curvedFires.get(d.by())) {
        if (StrictMath.abs(fire.tick() - firedAt) <= SLACK) {
          hits[d.by()]++;
          if (throughABody(fire.x(), fire.y(), d.x(), d.y())) {
            roundHits[d.by()]++;
          }
          return;
        }
      }
    }
  }

  /** Tells whether the straight line between two points goes through a body as it stands now. */
  private boolean throughABody(double x0, double y0, double x1, double y1) {
    double dx = x1 - x0;
    double dy = y1 - y0;
    double length2 = dx * dx + dy * dy;
    for (BodyState body : bodies) {
      double u = length2 > 0 ? ((body.x() - x0) * dx + (body.y() - y0) * dy) / length2 : 0;
      u = StrictMath.max(0, StrictMath.min(1, u));
      if (StrictMath.hypot(x0 + u * dx - body.x(), y0 + u * dy - body.y()) < body.radius()) {
        return true;
      }
    }
    return false;
  }

  /** The shots of the gun a slot fired along a curved aim. */
  int fired(int slot) {
    return fired[slot];
  }

  /** The hits of a slot with a shot of the gun fired along a curved aim. */
  int hits(int slot) {
    return hits[slot];
  }

  /**
   * The hits of a slot with a shot of the gun fired along a curved aim whose straight line from the
   * muzzle to the point of the hit goes through a body as it stood at the hit.
   */
  int roundHits(int slot) {
    return roundHits[slot];
  }
}
