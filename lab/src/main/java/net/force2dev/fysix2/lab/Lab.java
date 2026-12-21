package net.force2dev.fysix2.lab;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.TuningSet;

/** The scenes of the lab, in report order. */
final class Lab {

  private Lab() {}

  static List<Scene> scenes() {
    return List.of(
        new GravityCurveScene(),
        new FlybyScene(),
        new SlingshotScene(),
        new OrbitScene(),
        new TunnelScene(),
        new DeterminismScene(),
        new ShippedLevelScene(),
        new SpeedCapScene(),
        new WeaponsScene(),
        new WorldScene(),
        new ObjectsScene(),
        new TetherScene(),
        new MissileAndLaserScene(),
        new MotherShipScene(),
        new AtmosphereScene(),
        new AbilitiesScene(),
        new ForcesScene(),
        new StepTimeScene());
  }

  static TuningSet shippedTuning(Path assets) {
    Path file = assets.resolve("data/tuning.json");
    try (InputStream in = Files.newInputStream(file)) {
      return Formats.readTuning(in, file.toString());
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /**
   * Runs every scene with the shipped tuning values, the results in report order. The scenes share
   * nothing, so they run side by side; the step time's scene reads the clock, so it runs alone once
   * the others are done (docs/adr/0087).
   */
  static List<SceneResult> runAll(Path assets) {
    TuningSet tuning = shippedTuning(assets);
    List<Scene> scenes = scenes();
    List<SceneResult> results =
        new ArrayList<>(
            scenes.parallelStream()
                .map(scene -> scene instanceof StepTimeScene ? null : scene.run(tuning, assets))
                .toList());
    for (int i = 0; i < scenes.size(); i++) {
      if (results.get(i) == null) {
        results.set(i, scenes.get(i).run(tuning, assets));
      }
    }
    return results;
  }
}
