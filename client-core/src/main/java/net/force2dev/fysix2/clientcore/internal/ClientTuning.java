package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.TuningSet;

/** The tuning values the client uses. The simulation never sees them. */
public final class ClientTuning {

  private double cameraZoom;
  private double cameraBaseView;
  private double cameraOpenView;
  private double cameraMaxView;
  private double cameraSpeedSeconds;
  private double cameraGravityThreshold;
  private double cameraZoomOutTime;
  private double cameraZoomInTime;
  private double assistPathSeconds;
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
        "camera.baseView",
        "camera.openView",
        "camera.maxView",
        "camera.speedSeconds",
        "camera.gravityThreshold",
        "camera.zoomOutTime",
        "camera.zoomInTime",
        "assist.pathSeconds",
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
    cameraBaseView = set.value("camera.baseView");
    cameraOpenView = set.value("camera.openView");
    cameraMaxView = set.value("camera.maxView");
    cameraSpeedSeconds = set.value("camera.speedSeconds");
    cameraGravityThreshold = set.value("camera.gravityThreshold");
    cameraZoomOutTime = set.value("camera.zoomOutTime");
    cameraZoomInTime = set.value("camera.zoomInTime");
    assistPathSeconds = set.value("assist.pathSeconds");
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
      case "camera.baseView" -> cameraBaseView = value;
      case "camera.openView" -> cameraOpenView = value;
      case "camera.maxView" -> cameraMaxView = value;
      case "camera.speedSeconds" -> cameraSpeedSeconds = value;
      case "camera.gravityThreshold" -> cameraGravityThreshold = value;
      case "camera.zoomOutTime" -> cameraZoomOutTime = value;
      case "camera.zoomInTime" -> cameraZoomInTime = value;
      case "assist.pathSeconds" -> assistPathSeconds = value;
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
   * The player's own zoom, on top of what the camera chooses by itself: 1 leaves the camera's
   * choice as it is, 2 shows half as much twice as large.
   *
   * @return the zoom
   */
  public double cameraZoom() {
    return cameraZoom;
  }

  /**
   * How much of the world is shown at the closest: the distance from the middle of the screen to
   * its top edge.
   *
   * @return world units
   */
  public double cameraBaseView() {
    return cameraBaseView;
  }

  /**
   * The same distance in open space, far from walls and bodies.
   *
   * @return world units
   */
  public double cameraOpenView() {
    return cameraOpenView;
  }

  /**
   * The same distance at the most zoomed out the camera goes by itself.
   *
   * @return world units
   */
  public double cameraMaxView() {
    return cameraMaxView;
  }

  /**
   * How many seconds of travel at the present speed fit between the ship and the edge of the
   * screen.
   *
   * @return seconds
   */
  public double cameraSpeedSeconds() {
    return cameraSpeedSeconds;
  }

  /**
   * The pull from a body above which the camera makes room for the whole body.
   *
   * @return e/s²
   */
  public double cameraGravityThreshold() {
    return cameraGravityThreshold;
  }

  /**
   * How long a zoom out takes.
   *
   * @return seconds
   */
  public double cameraZoomOutTime() {
    return cameraZoomOutTime;
  }

  /**
   * How long a zoom in takes.
   *
   * @return seconds
   */
  public double cameraZoomInTime() {
    return cameraZoomInTime;
  }

  /**
   * How far ahead the predicted path is drawn.
   *
   * @return seconds
   */
  public double assistPathSeconds() {
    return assistPathSeconds;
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
