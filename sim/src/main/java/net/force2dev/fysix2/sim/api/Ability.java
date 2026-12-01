package net.force2dev.fysix2.sim.api;

import net.force2dev.fysix2.format.api.ShipDef;

/** What the ability button does, chosen with the ship as equipment. */
public enum Ability {
  /** Nothing. */
  NONE,
  /**
   * A short burst of the engine at a multiple of its force, drawing fuel while it burns
   * (FX_R06.04.09).
   */
  AFTERBURNER,
  /**
   * The engine's force against the direction of travel, without turning the ship (FX_R06.04.10).
   */
  BRAKE;

  /**
   * The name of the piece of equipment in a ship class's file (FX_R03.06).
   *
   * @return the name, or the empty name for none
   */
  public String item() {
    return switch (this) {
      case AFTERBURNER -> ShipDef.AFTERBURNER;
      case BRAKE -> ShipDef.BRAKE;
      case NONE -> "";
    };
  }
}
