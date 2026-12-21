package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * The level's pickups (FX_R07.03.11): the first ship of a class in play whose circle touches a
 * pickup's takes it, gets what it holds, and the pickup is gone for the rest of the match. Fuel
 * fills the tank up to what a full tank holds on the level (FX_R03.15); energy up to the class's
 * most; rounds of a weapon up to the class's magazine, when the class carries the weapon; and a
 * change of mass or size lasts the tuning value {@code pickup.changeTime} (FX_R03.10).
 */
final class Pickups {

  private final PickupDef[] defs;
  private final boolean[] taken;
  private final Ships ships;
  private final Tuning tuning;

  /** How many of the first slots take pickups. */
  private final int takers;

  /**
   * The level's pickups, none taken.
   *
   * @param takers how many of the first slots take pickups: all of them, or in a mission only the
   *     player's, whose goals the pickups are (FX_R10.02.05, docs/adr/0067)
   */
  Pickups(List<PickupDef> pickups, Ships ships, Tuning tuning, int takers) {
    this.defs = pickups.toArray(new PickupDef[0]);
    this.taken = new boolean[defs.length];
    this.ships = ships;
    this.tuning = tuning;
    this.takers = takers;
  }

  /** Every pickup a ship touches is taken by the first ship of the slots that does. */
  void step(long now, List<SimEvent> out) {
    for (int p = 0; p < defs.length; p++) {
      if (taken[p]) {
        continue;
      }
      PickupDef pickup = defs[p];
      for (int i = 0; i < takers; i++) {
        if (ships.classes[i] == null || ships.destroyed[i]) {
          continue;
        }
        double dx = ships.x[i] - pickup.x();
        double dy = ships.y[i] - pickup.y();
        double reach = ships.radius(i, tuning) + tuning.pickupRadius;
        if (dx * dx + dy * dy <= reach * reach) {
          take(i, pickup);
          taken[p] = true;
          out.add(new SimEvent.PickedUp(now, i, pickup.id()));
          break;
        }
      }
    }
  }

  private void take(int i, PickupDef pickup) {
    ShipDef ship = ships.classes[i];
    ships.fuel[i] = StrictMath.min(ships.tank(i), ships.fuel[i] + pickup.fuel());
    ships.energy[i] = StrictMath.min(ship.energy(), ships.energy[i] + pickup.energy());
    if (pickup.rounds() > 0) {
      for (int w = 0; w < ships.rounds[i].length; w++) {
        if (ship.weapons().get(w).equals(pickup.weapon())) {
          ships.rounds[i][w] =
              StrictMath.min(ship.magazine(pickup.weapon()), ships.rounds[i][w] + pickup.rounds());
        }
      }
    }
    if (pickup.mass() != 1 || pickup.size() != 1) {
      ships.change(
          i,
          pickup.mass(),
          pickup.size(),
          (int) StrictMath.round(tuning.pickupChangeTime * SimConstants.TICKS_PER_SECOND));
    }
  }

  /** The index of the pickup of a name, or -1 when the level has none of it. */
  int index(String id) {
    for (int p = 0; p < defs.length; p++) {
      if (defs[p].id().equals(id)) {
        return p;
      }
    }
    return -1;
  }

  /** Tells whether a pickup has been taken, or given away by a mission (FX_R10.04.28). */
  boolean taken(int p) {
    return taken[p];
  }

  /**
   * Gives a ship a pickup, as a mission's event does (FX_R10.04.28): when it still lies in the
   * world it is taken from there and the ship gets what it holds; one already taken gives nothing
   * more.
   */
  void give(int i, int p) {
    if (!taken[p] && ships.classes[i] != null) {
      take(i, defs[p]);
      taken[p] = true;
    }
  }

  /** The pickups not yet taken, in level order. */
  List<PickupDef> left() {
    List<PickupDef> left = new ArrayList<>();
    for (int p = 0; p < defs.length; p++) {
      if (!taken[p]) {
        left.add(defs[p]);
      }
    }
    return List.copyOf(left);
  }

  /** Adds which pickups are taken to a state sum; a level without pickups adds nothing. */
  long hash(long hash) {
    long h = hash;
    for (boolean gone : taken) {
      h = StateHash.mix(h, gone ? 1 : 0);
    }
    return h;
  }
}
