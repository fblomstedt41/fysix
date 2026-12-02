package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * Mines go off when a ship comes near (FX_R06.04.06): a ship in play whose centre comes within a
 * mine's trigger distance of the mine's centre sets it off, unless the ship is of the mine's team.
 * The blast is booked on no one. That a mine also goes off when it is hurt or a strong shockwave
 * passes it, as a container does, is {@link Combat#hurtObject} and {@link Waves} (FX_R05.10).
 */
final class Mines {

  private final Ships ships;
  private final FreeBodies free;
  private final Combat combat;

  Mines(Ships ships, FreeBodies free, Combat combat) {
    this.ships = ships;
    this.free = free;
    this.combat = combat;
  }

  /** Sets off every mine a ship has come near. */
  void step(long now, List<SimEvent> out) {
    // Backwards, since a mine that goes off is replaced by the last object.
    for (int f = free.count - 1; f >= 0; f--) {
      if (free.kind[f] != FreeBodyState.Kind.MINE) {
        continue;
      }
      double reach = free.trigger[f];
      for (int i = 0; i < ships.count; i++) {
        if (ships.destroyed[i] || (free.team[f] >= 0 && ships.team[i] == free.team[f])) {
          continue;
        }
        double dx = ships.x[i] - free.x[f];
        double dy = ships.y[i] - free.y[f];
        if (dx * dx + dy * dy <= reach * reach) {
          combat.setOff(f, -1, now, out);
          break;
        }
      }
    }
  }
}
