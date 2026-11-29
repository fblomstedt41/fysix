package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Ship format 1 to 2. Version 1 held only the outline; how every ship flew was set by the tuning
 * values, which gave it a radius of 6 e, 200 e/s² and 300 degrees per second. Version 2 holds the
 * ship class (FX_R03.01). A version 1 file gets the values of the fighter as it shipped in wave W3,
 * which flies like the ship of the tuning values with a full tank.
 */
public final class ShipV1ToV2 implements Migration {

  private static final String[] NAMES = {
    "radius",
    "mass",
    "engineForce",
    "turnRate",
    "hull",
    "shield",
    "shieldDelay",
    "shieldRate",
    "energy",
    "energyRate",
    "fuel",
    "fuelMass"
  };

  private static final double[] VALUES = {6, 10, 2200, 300, 100, 50, 3, 10, 100, 20, 100, 0.01};

  /** Creates the migration. */
  public ShipV1ToV2() {}

  @Override
  public int from() {
    return 1;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode ship) {
      for (String name : NAMES) {
        if (ship.has(name) || ship.has("weapons")) {
          throw new IllegalArgumentException(
              "unknown field '" + (ship.has(name) ? name : "weapons") + "' in version 1");
        }
      }
      for (int i = 0; i < NAMES.length; i++) {
        ship.put(NAMES[i], VALUES[i]);
      }
      ship.putArray("weapons").add("cannon");
    }
    return document;
  }
}
