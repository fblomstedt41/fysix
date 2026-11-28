package net.force2dev.fysix2.lab;

import java.nio.file.Path;
import net.force2dev.fysix2.format.api.TuningSet;

/** A staged situation that is simulated and measured. */
interface Scene {

  /**
   * Runs the scene.
   *
   * @param tuning the shipped tuning values
   * @param assets the directory of shipped data and levels
   * @return what was measured
   */
  SceneResult run(TuningSet tuning, Path assets);
}
