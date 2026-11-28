package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.TuningSet;

/** The tuning values the client uses. The simulation never sees them. */
public final class ClientTuning {

  private double cameraZoom;
  private double cameraLookAhead;
  private double cameraLookAheadLimit;
  private double exhaustRate;
  private double exhaustSpeed;
  private double exhaustSpread;
  private double exhaustLife;
  private double exhaustGravityFactor;

  /**
   * The names of the values the client uses.
   *
   * @return the names
   */
  public static List<String> names() {
    return List.of(
        "camera.zoom",
        "camera.lookAhead",
        "camera.lookAheadLimit",
        "exhaust.rate",
        "exhaust.speed",
        "exhaust.spread",
        "exhaust.life",
        "exhaust.gravityFactor");
  }

  /**
   * Reads the client's values.
   *
   * @param set the tuning data
   */
  public ClientTuning(TuningSet set) {
    cameraZoom = set.value("camera.zoom");
    cameraLookAhead = set.value("camera.lookAhead");
    cameraLookAheadLimit = set.value("camera.lookAheadLimit");
    exhaustRate = set.value("exhaust.rate");
    exhaustSpeed = set.value("exhaust.speed");
    exhaustSpread = set.value("exhaust.spread");
    exhaustLife = set.value("exhaust.life");
    exhaustGravityFactor = set.value("exhaust.gravityFactor");
  }

  /**
   * Changes a value if the client uses it.
   *
   * @param name the name of the value
   * @param value the new value
   * @return true when the name is one of the client's
   */
  public boolean set(String name, double value) {
    switch (name) {
      case "camera.zoom" -> cameraZoom = value;
      case "camera.lookAhead" -> cameraLookAhead = value;
      case "camera.lookAheadLimit" -> cameraLookAheadLimit = value;
      case "exhaust.rate" -> exhaustRate = value;
      case "exhaust.speed" -> exhaustSpeed = value;
      case "exhaust.spread" -> exhaustSpread = value;
      case "exhaust.life" -> exhaustLife = value;
      case "exhaust.gravityFactor" -> exhaustGravityFactor = value;
      default -> {
        return false;
      }
    }
    return true;
  }

  /**
   * The zoom setting: 1 shows 720 world units from the top of the screen to the bottom, 2 shows
   * half as much twice as large.
   *
   * @return the zoom
   */
  public double cameraZoom() {
    return cameraZoom;
  }

  /**
   * How many seconds of travel the camera looks ahead.
   *
   * @return seconds
   */
  public double cameraLookAhead() {
    return cameraLookAhead;
  }

  /**
   * How far from the centre of the screen looking ahead may move the ship, as a share of the
   * distance from the centre to the top edge.
   *
   * @return 0 (the ship stays in the centre) to 1 (the ship may reach the edge)
   */
  public double cameraLookAheadLimit() {
    return cameraLookAheadLimit;
  }

  /**
   * Exhaust particles per second at full throttle.
   *
   * @return particles per second
   */
  public double exhaustRate() {
    return exhaustRate;
  }

  /**
   * Speed of the exhaust out of the nozzle, relative to the ship.
   *
   * @return e/s
   */
  public double exhaustSpeed() {
    return exhaustSpeed;
  }

  /**
   * Half the opening angle of the exhaust.
   *
   * @return degrees
   */
  public double exhaustSpread() {
    return exhaustSpread;
  }

  /**
   * How long an exhaust particle lives.
   *
   * @return seconds
   */
  public double exhaustLife() {
    return exhaustLife;
  }

  /**
   * How strongly gravity pulls on exhaust, relative to other objects.
   *
   * @return the factor
   */
  public double exhaustGravityFactor() {
    return exhaustGravityFactor;
  }
}
