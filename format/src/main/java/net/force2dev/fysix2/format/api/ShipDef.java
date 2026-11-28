package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * The shape of a ship class, drawn as line graphics (FX_R03.11). How the ship flies is set by the
 * tuning values, not here.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param id name of the ship class
 * @param shape outline as a closed polygon in e, with the nose along the positive x axis and the
 *     origin at the centre of mass
 */
public record ShipDef(int formatVersion, String id, List<Point> shape) {

  /** Copies the outline. */
  public ShipDef {
    shape = List.copyOf(shape);
  }
}
