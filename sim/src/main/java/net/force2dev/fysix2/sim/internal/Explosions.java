package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * What happens when a ship is destroyed: it explodes with one shockwave, small, medium or large by
 * its mass (FX_R06.07, FX_R14.05, FX_R14.01), and throws out shrapnel, light objects with mass that
 * hurt and push what they hit (FX_R05.09). Shrapnel is the weapon {@value #SHRAPNEL} of the match;
 * a match without it explodes with the wave alone.
 */
final class Explosions {

  /** The weapon whose values shrapnel has. */
  static final String SHRAPNEL = "shrapnel";

  private static final int FEWEST = 4;
  private static final int MOST = 64;

  private final Ships ships;
  private final Shots shots;
  private final Waves waves;
  private final Tuning tuning;
  private final WeaponDef shrapnel;

  Explosions(Ships ships, Shots shots, Waves waves, Tuning tuning, List<WeaponDef> weapons) {
    this.ships = ships;
    this.shots = shots;
    this.waves = waves;
    this.tuning = tuning;
    WeaponDef found = null;
    for (WeaponDef weapon : weapons) {
      if (weapon.id().equals(SHRAPNEL)) {
        found = weapon;
      }
    }
    this.shrapnel = found;
  }

  /**
   * Explodes a ship where it is, with the velocity it had.
   *
   * @param by the slot the explosion is booked on, or -1
   */
  void ship(int i, int by, long now, List<SimEvent> out) {
    double mass = ships.mass(i, tuning);
    double x = ships.x[i];
    double y = ships.y[i];
    if (mass >= tuning.waveLargeMass) {
      waves.start(x, y, tuning.waveLargeImpulse, tuning.waveLargeRadius, by, now, out);
    } else if (mass >= tuning.waveMediumMass) {
      waves.start(x, y, tuning.waveMediumImpulse, tuning.waveMediumRadius, by, now, out);
    } else {
      waves.start(x, y, tuning.waveSmallImpulse, tuning.waveSmallRadius, by, now, out);
    }
    if (shrapnel == null) {
      return;
    }
    int pieces =
        (int)
            StrictMath.max(
                FEWEST, StrictMath.min(MOST, StrictMath.round(mass * tuning.shrapnelPerMass)));
    // The wreck's shrapnel is its own player's: the one who destroyed it can be hit by it too.
    int owner = i;
    for (int k = 0; k < pieces && !shots.full(); k++) {
      double angle = 2 * StrictMath.PI * k / pieces;
      double cos = StrictMath.cos(angle);
      double sin = StrictMath.sin(angle);
      shots.add(
          x,
          y,
          ships.vx[i] + cos * shrapnel.muzzleSpeed(),
          ships.vy[i] + sin * shrapnel.muzzleSpeed(),
          owner,
          shrapnel);
    }
  }
}
