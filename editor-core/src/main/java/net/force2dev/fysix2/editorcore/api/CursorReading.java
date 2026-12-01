package net.force2dev.fysix2.editorcore.api;

/**
 * The numbers the editor shows at the cursor (FX_R11.25), for a ship.
 *
 * @param escapeSpeed the speed a ship needs there to leave the pull of every body in range, in e/s;
 *     zero where no body pulls
 * @param circularSpeed the speed of a circular orbit there around the body that pulls hardest, in
 *     e/s; zero where no body pulls
 * @param around the name of that body, or an empty text where no body pulls
 * @param pass what a pass through the cursor at the given speed does
 */
public record CursorReading(double escapeSpeed, double circularSpeed, String around, Pass pass) {

  /**
   * A ship passing through the cursor at a given speed, at right angles to the direction of the
   * body that pulls hardest, so that the cursor is the nearest it comes. The path after the cursor
   * is the simulation's prediction, with the bodies moving as they will; the path before it is
   * taken as the prediction of a throw the other way, which is exact while the bodies stand still
   * and an estimate when they move.
   *
   * @param outcome how the pass ends
   * @param turnDegrees how many degrees the path turns from where it comes from to where it goes,
   *     when the pass {@link Outcome#LEAVES}; more than 180 for a path that loops round. Otherwise
   *     NaN
   * @param body the body the path runs into, when it {@link Outcome#HITS}; otherwise empty
   */
  public record Pass(Outcome outcome, double turnDegrees, String body) {}

  /** How a pass ends. */
  public enum Outcome {
    /** It leaves: the speed is above the escape speed. */
    LEAVES,
    /** It stays in orbit: the speed is below the escape speed. */
    BOUND,
    /** Its path runs into a body, before or after the cursor. */
    HITS
  }
}
