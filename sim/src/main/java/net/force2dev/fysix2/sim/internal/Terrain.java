package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * Walls that wear (FX_R07.07, docs/adr/0116): each piece of a wall whose material wears has the
 * material's toughness as hull, and shots, blasts and hard contacts take from it as they would from
 * a ship's. A piece whose hull runs out breaks off, and what was behind it is open.
 *
 * <p>Each wear is the damage the same thing does to a ship: a shot's damage where it strikes; a
 * blast's damage at the piece's nearest point, as a ship standing there would take it, falling to
 * nothing at the share {@code wave.damageReach} of its reach, with nothing shading it; a contact's
 * speed over the threshold times the damage factor of walls, as a standard wall hurts a ship.
 */
final class Terrain {

  private final Walls walls;
  private final Tuning tuning;
  private final double[] hull;

  Terrain(Walls walls, Tuning tuning) {
    this.walls = walls;
    this.tuning = tuning;
    this.hull = new double[walls.pieces];
    for (int p = 0; p < walls.pieces; p++) {
      hull[p] = walls.walls.get(walls.wallOfPiece[p]).material().toughness();
    }
  }

  /**
   * A shot or a beam struck a wall's edge.
   *
   * @param edge the edge it struck, as {@link Walls} numbers them
   * @param damage the weapon's damage
   */
  void struck(int edge, double damage, long now, List<SimEvent> out) {
    int p = walls.pieceOf[edge];
    if (p >= 0) {
      wear(p, damage, now, out);
    }
  }

  /**
   * Something hit a wall's edge hard: as hard as a ship would be hurt by.
   *
   * @param edge the edge it hit
   * @param speed its speed toward the wall
   */
  void hit(int edge, double speed, long now, List<SimEvent> out) {
    int p = edge >= 0 ? walls.pieceOf[edge] : -1;
    double over = speed - tuning.wallDamageThreshold;
    if (p >= 0 && over > 0) {
      wear(p, over * tuning.wallDamageFactor, now, out);
    }
  }

  /**
   * A blast's wave started: every piece within the reach it hurts in is worn as a ship there would
   * be hurt.
   *
   * @param push the wave's push at its centre
   * @param reach how far it reaches
   * @param damagePerPush the damage a ship takes per unit of push
   */
  void blast(
      double x,
      double y,
      double push,
      double reach,
      double damagePerPush,
      long now,
      List<SimEvent> out) {
    if (walls.pieces == 0 || !(push > 0) || !(reach > 0) || !(damagePerPush > 0)) {
      return;
    }
    double half = Walls.WEAR_CELL / 2;
    double hurtWithin = tuning.waveDamageReach * reach;
    for (int p = 0; p < walls.pieces; p++) {
      if (walls.gone(p)) {
        continue;
      }
      // The nearest point of the piece's square.
      double dx = StrictMath.max(0, StrictMath.abs(x - walls.pieceX[p]) - half);
      double dy = StrictMath.max(0, StrictMath.abs(y - walls.pieceY[p]) - half);
      double d = StrictMath.sqrt(dx * dx + dy * dy);
      if (d < hurtWithin) {
        wear(p, push * damagePerPush * (1 - d / hurtWithin), now, out);
      }
    }
  }

  private void wear(int p, double amount, long now, List<SimEvent> out) {
    if (walls.gone(p) || !(amount > 0)) {
      return;
    }
    hull[p] -= amount;
    if (hull[p] <= 0) {
      walls.breakOff(p);
      out.add(
          new SimEvent.BrokeOff(
              now,
              walls.walls.get(walls.wallOfPiece[p]).id(),
              walls.pieceX[p],
              walls.pieceY[p],
              Walls.WEAR_CELL));
    }
  }

  /** The hull left in a piece. */
  double hull(int p) {
    return hull[p];
  }

  /** Mixes every piece's hull into the state sum; a level with no wall that wears adds nothing. */
  long hash(long hash) {
    long h = hash;
    for (int p = 0; p < walls.pieces; p++) {
      h = StateHash.mix(h, Double.doubleToLongBits(hull[p]));
    }
    return h;
  }
}
