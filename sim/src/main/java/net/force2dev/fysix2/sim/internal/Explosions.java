package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.FreeBodyState;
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
  private final FreeBodies free;
  private final Shots shots;
  private final Waves waves;
  private final Tuning tuning;
  private final WeaponDef shrapnel;

  Explosions(
      Ships ships,
      FreeBodies free,
      Shots shots,
      Waves waves,
      Tuning tuning,
      List<WeaponDef> weapons) {
    this.ships = ships;
    this.free = free;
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
   * Explodes a ship where it is, with the velocity it had. Its shrapnel is its own player's: the
   * one who destroyed it can be hit by it too.
   *
   * @param by the slot the explosion is booked on, or -1
   */
  void ship(int i, int by, long now, List<SimEvent> out) {
    explode(
        ships.x[i], ships.y[i], ships.vx[i], ships.vy[i], ships.mass(i, tuning), i, by, now, out);
  }

  /**
   * Explodes a loose object where it is. An asteroid explodes by its mass, with shrapnel that is no
   * one's (FX_R07.03.04, FX_R14.05); a container or a mine with a shockwave of its strength, which
   * reaches the farther the stronger it is, and no shrapnel (FX_R05.10); a mine a ship laid with
   * the blast of the weapon that laid it (FX_R06.04.06).
   *
   * @param by the slot the explosion is booked on, or -1
   */
  void object(int f, int by, long now, List<SimEvent> out) {
    if (free.kind[f] == FreeBodyState.Kind.CARGO) {
      // A cargo breaks; it does not explode (FX_R07.03.12).
      return;
    }
    if (free.kind[f] == FreeBodyState.Kind.PART) {
      part(f, by, now, out);
      return;
    }
    if (free.blast[f] != null) {
      blast(free.x[f], free.y[f], free.blast[f], by, now, out);
      return;
    }
    if (free.explosive(f)) {
      double strength = free.strength[f];
      waves.start(
          free.x[f], free.y[f], strength, strength * tuning.explosiveReachPerImpulse, by, now, out);
      return;
    }
    explode(free.x[f], free.y[f], free.vx[f], free.vy[f], free.defs[f].mass(), -1, by, now, out);
  }

  /**
   * A mother ship's part explodes as an object of its mass, with no shrapnel, and its wave spares
   * the rest of its ship, so that one part's loss does not take its neighbours (docs/adr/0084).
   */
  private void part(int f, int by, long now, List<SimEvent> out) {
    double mass = free.defs[f].mass();
    int w;
    if (mass >= tuning.waveLargeMass) {
      w = wave(f, tuning.waveLargeImpulse, tuning.waveLargeRadius, by, now, out);
    } else if (mass >= tuning.waveMediumMass) {
      w = wave(f, tuning.waveMediumImpulse, tuning.waveMediumRadius, by, now, out);
    } else {
      w = wave(f, tuning.waveSmallImpulse, tuning.waveSmallRadius, by, now, out);
    }
    for (int k = 0; k < free.count; k++) {
      if (k != f && free.mother[k] == free.mother[f]) {
        free.waved[k] |= 1L << w;
      }
    }
  }

  private int wave(int f, double impulse, double reach, int by, long now, List<SimEvent> out) {
    return waves.start(
        free.x[f], free.y[f], impulse, reach, tuning.waveDamagePerImpulse, by, now, out);
  }

  /**
   * Sets off the blast of a shot that explodes where it ends, as a bomb (FX_R06.04.07).
   *
   * @param owner the slot of the player whose shot it was, or -1
   */
  void blast(double x, double y, WeaponDef weapon, int owner, long now, List<SimEvent> out) {
    waves.start(
        x,
        y,
        weapon.blastImpulse(),
        weapon.blastReach(),
        weapon.blastDamagePerImpulse(),
        owner,
        now,
        out);
  }

  private void explode(
      double x,
      double y,
      double vx,
      double vy,
      double mass,
      int owner,
      int by,
      long now,
      List<SimEvent> out) {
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
    for (int k = 0; k < pieces; k++) {
      double angle = 2 * StrictMath.PI * k / pieces;
      shots.add(
          x,
          y,
          vx + StrictMath.cos(angle) * shrapnel.muzzleSpeed(),
          vy + StrictMath.sin(angle) * shrapnel.muzzleSpeed(),
          owner,
          shrapnel);
    }
  }
}
