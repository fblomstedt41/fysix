package net.force2dev.fysix2.clientcore;

import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WeaponDef;

/**
 * Scripted fire from a stand: the ship flies to a place, stops there, aims with {@link Flight#aim}
 * and fires while a shot fired now would hit; when the recoil or a pull has carried it off, it
 * flies back and stops again.
 */
final class FireStand {

  private boolean there;
  private int misses;

  /**
   * Flies and fires for a frame.
   *
   * @param at the stand
   * @param x x of the target, which stands still
   * @param y y of the target
   * @param weapon the weapon fired with the fire key
   * @param hit how near the target's middle a shot must pass for the pilot to fire, in e
   * @return false when the nose has come to rest on the best heading there is from the stand, and
   *     it does not hit: the stand is no good
   */
  boolean fly(Flight flight, Point at, double x, double y, WeaponDef weapon, double hit) {
    double away = flight.distanceTo(at.x(), at.y());
    if (there && (away > 30 || flight.ship().speed() > 12)) {
      there = false;
    } else if (!there && away < 6 && flight.ship().speed() < 3) {
      there = true;
      misses = 0;
    }
    if (!there) {
      flight.flyTo(at.x(), at.y(), 250, 0);
      return true;
    }
    double turning = Math.abs(flight.ship().turnRate());
    double miss = flight.aim(x, y, weapon);
    if (miss < hit) {
      flight.fire();
      misses = 0;
    } else if (turning < 1e-3 && ++misses > 40) {
      there = false;
      return false;
    }
    return true;
  }
}
