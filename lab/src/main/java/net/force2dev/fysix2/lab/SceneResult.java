package net.force2dev.fysix2.lab;

import java.util.List;

/**
 * What one scene found.
 *
 * @param id short name, used for file names
 * @param title heading in the report
 * @param about what the scene sets up and why
 * @param measurements the measured values
 * @param plots diagrams of the scene
 */
record SceneResult(
    String id, String title, String about, List<Measurement> measurements, List<Plot> plots) {

  SceneResult {
    measurements = List.copyOf(measurements);
    plots = List.copyOf(plots);
  }

  /** Whether every requirement of the scene holds. */
  boolean requirementsHold() {
    for (Measurement m : measurements) {
      if (m.kind() == Measurement.Kind.REQUIREMENT && !m.ok()) {
        return false;
      }
    }
    return true;
  }
}
