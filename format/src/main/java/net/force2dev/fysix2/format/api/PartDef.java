package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * A part of a mother ship (FX_R03.12, docs/adr/0084): a circle of the ship's shape with a hull of
 * its own, hit and destroyed by itself. The parts together are the ship's shape for everything that
 * hits it: ships, shots, beams, missiles and shockwaves meet the parts, not the outline. The place
 * is in the ship's own frame, the nose along the positive x axis, as a ship class's outline is.
 *
 * <p>What a part's loss does depends on its kind (see the kinds' constants). In a level a part is
 * named by its mother ship's name, a full stop and the part's own name ({@link
 * MotherShipDef#partName}), so that a mission can name it.
 *
 * @param id the part's name, unique within the class
 * @param kind what the part is: one of {@link #KINDS}
 * @param x where its centre lies along the nose, in e from the ship's centre
 * @param y where its centre lies across, in e to the left of the nose
 * @param radius the radius of its circle, in e
 * @param hull its hull points; at zero the part is destroyed
 * @param weapon a turret's weapon, by id, one of the class's weapons; empty for every other kind
 * @param directionDegrees a turret's middle of view, or a hangar's door, in degrees counter-
 *     clockwise from the nose; 0 for every other kind
 * @param fieldOfViewDegrees a turret's field of view, centred on its direction, above 0 and at most
 *     360; 0 for every other kind
 * @param turnRate how fast a turret's barrel turns, in degrees per second; 0 for every other kind
 */
public record PartDef(
    String id,
    String kind,
    double x,
    double y,
    double radius,
    double hull,
    String weapon,
    double directionDegrees,
    double fieldOfViewDegrees,
    double turnRate) {

  /** A section of the hull: it covers what lies behind it, and its loss opens the way in. */
  public static final String HULL = "hull";

  /** A cannon turret that aims by itself (FX_R06.10); its loss silences it alone. */
  public static final String TURRET = "turret";

  /** The shield generator: while one stands, a shield takes the damage of every part first. */
  public static final String SHIELD = "shield";

  /** The engine: while one stands, the ship moves; when the last is lost it stops. */
  public static final String ENGINE = "engine";

  /** The core: when it is lost, the whole ship is destroyed. A class has exactly one. */
  public static final String CORE = "core";

  /** The hangar, from whose door the ship launches its fighters; when the last is lost it stops. */
  public static final String HANGAR = "hangar";

  /** The kinds a part can be. */
  public static final List<String> KINDS = List.of(HULL, TURRET, SHIELD, ENGINE, CORE, HANGAR);
}
