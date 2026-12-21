package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;

/**
 * The level's pads (FX_R07.03.08). A pad is a slab of wall whose top a ship lands on; while a ship
 * of the pad's team, or any ship when the pad is open to all (FX_R07.08), stands landed on it, the
 * pad fills its tank and mends its hull (FX_R02.12), and a checkpoint pad becomes where it comes
 * back.
 */
final class Pads {

  /** How thick a pad's slab is, below its top. */
  private static final double THICKNESS = 20;

  /** How far above the top a landed ship's centre may be, beyond its radius, to stand on it. */
  private static final double STANDING = 2;

  final PadDef[] defs;

  Pads(List<PadDef> pads) {
    defs = pads.toArray(new PadDef[0]);
  }

  /** The pads as walls, named as the pads, so that ships hit them and land on them. */
  List<WallDef> walls() {
    List<WallDef> walls = new ArrayList<>();
    for (PadDef pad : defs) {
      double x0 = pad.x() - pad.width() / 2;
      double x1 = pad.x() + pad.width() / 2;
      double y0 = pad.y() - THICKNESS;
      walls.add(
          new WallDef(
              pad.id(),
              List.of(
                  new Point(x0, y0),
                  new Point(x1, y0),
                  new Point(x1, pad.y()),
                  new Point(x0, pad.y()))));
    }
    return walls;
  }

  /**
   * The pad a landed ship stands on, by where its centre is: above the pad's top, within its width.
   *
   * @return the pad's index, or -1
   */
  int under(double x, double y, double radius) {
    for (int p = 0; p < defs.length; p++) {
      PadDef pad = defs[p];
      double above = y - pad.y();
      if (StrictMath.abs(x - pad.x()) <= pad.width() / 2
          && above >= 0
          && above <= radius + STANDING) {
        return p;
      }
    }
    return -1;
  }

  /** Tells whether a pad serves a team: its own, or every team when it is open to all. */
  boolean serves(int p, int team) {
    return defs[p].team() < 0 || defs[p].team() == team;
  }

  boolean offers(int p, String service) {
    return defs[p].services().contains(service);
  }
}
