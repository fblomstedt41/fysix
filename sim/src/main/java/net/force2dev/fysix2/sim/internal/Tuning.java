package net.force2dev.fysix2.sim.internal;

import net.force2dev.fysix2.format.api.TuningSet;

/** The tuning values the simulation uses, read once and updated by commands. */
final class Tuning {

  double shipRadius;
  double shipThrustAccel;
  double shipTurnRate;
  double shipTurnRamp;
  double shipTurnStop;
  double gravityShipFactor;
  double gravityFreeBodyFactor;
  double wallRestitution;
  double wallFriction;
  double bodyRestitution;
  double bodyFriction;
  double hardSpeedCap;

  Tuning(TuningSet set) {
    shipRadius = set.value("ship.radius");
    shipThrustAccel = set.value("ship.thrustAccel");
    shipTurnRate = StrictMath.toRadians(set.value("ship.turnRate"));
    shipTurnRamp = set.value("ship.turnRamp");
    shipTurnStop = set.value("ship.turnStop");
    gravityShipFactor = set.value("gravity.shipFactor");
    gravityFreeBodyFactor = set.value("gravity.freeBodyFactor");
    wallRestitution = set.value("wall.restitution");
    wallFriction = set.value("wall.friction");
    bodyRestitution = set.value("body.restitution");
    bodyFriction = set.value("body.friction");
    hardSpeedCap = set.value("speed.hardCap");
  }

  /** Tells whether the simulation uses a value with this name. */
  static boolean isSimulationValue(String name) {
    return switch (name) {
      case "ship.radius",
          "ship.thrustAccel",
          "ship.turnRate",
          "ship.turnRamp",
          "ship.turnStop",
          "gravity.shipFactor",
          "gravity.freeBodyFactor",
          "wall.restitution",
          "wall.friction",
          "body.restitution",
          "body.friction",
          "speed.hardCap" ->
          true;
      default -> false;
    };
  }

  /** Changes one value. The name must be one the simulation uses. */
  void set(String name, double value) {
    switch (name) {
      case "ship.radius" -> shipRadius = value;
      case "ship.thrustAccel" -> shipThrustAccel = value;
      case "ship.turnRate" -> shipTurnRate = StrictMath.toRadians(value);
      case "ship.turnRamp" -> shipTurnRamp = value;
      case "ship.turnStop" -> shipTurnStop = value;
      case "gravity.shipFactor" -> gravityShipFactor = value;
      case "gravity.freeBodyFactor" -> gravityFreeBodyFactor = value;
      case "wall.restitution" -> wallRestitution = value;
      case "wall.friction" -> wallFriction = value;
      case "body.restitution" -> bodyRestitution = value;
      case "body.friction" -> bodyFriction = value;
      case "speed.hardCap" -> hardSpeedCap = value;
      default -> throw new IllegalArgumentException("not a simulation tuning value: " + name);
    }
  }
}
