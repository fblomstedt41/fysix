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
  BRAKE,
  /**
   * Moves the ship a short way along its nose at once, short of a wall, body, loose object or ship
   * in the way; then it takes long to charge (FX_R06.04.11).
   */
  JUMP,
  /**
   * Empties the shield in a small shockwave round the ship, as strong as the shield was full; the
   * wave pushes and hurts others, never the ship itself (FX_R06.04.12).
   */
  SHIELD_PULSE;

  /**
   * The name of the piece of equipment in a ship class's file (FX_R03.06).
   *
   * @return the name, or the empty name for none
   */
  public String item() {
    return switch (this) {
      case AFTERBURNER -> ShipDef.AFTERBURNER;
      case BRAKE -> ShipDef.BRAKE;
      case JUMP -> ShipDef.JUMP;
      case SHIELD_PULSE -> ShipDef.SHIELD_PULSE;
      case NONE -> "";
    };
  }
}
