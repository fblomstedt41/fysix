package net.force2dev.fysix2.lab;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.Simulation;

/** Technical spike: what one simulation step costs with 200 bodies and 200 loose objects. */
final class StepTimeScene implements Scene {

  private static final int COLUMNS = 20;
  private static final int ROWS = 10;
  private static final double SPACING = 4000;
  private static final int WARM_UP = 600;
  private static final int TIMED = 2400;

  @Override
  public SceneResult run(TuningSet tuning, Path assets) {
    Worlds.Builder level = Worlds.level();
    double radius = 100;
    double gravity = 60;
    for (int row = 0; row < ROWS; row++) {
      for (int column = 0; column < COLUMNS; column++) {
        double x = 8000 + column * SPACING;
        double y = 8000 + row * SPACING;
        String id = "b" + row + "-" + column;
        // The last cell has no probe: with the ship that makes the 200 of level A (0045).
        boolean probe = row < ROWS - 1 || column < COLUMNS - 1;
        if ((row + column) % 2 == 0) {
          level.body(id, x, y, radius, gravity, 800);
          // In a circular orbit 250 e from the centre.
          double pull = gravity * (radius / 250) * (radius / 250);
          if (probe) {
            level.probe("p" + row + "-" + column, x + 250, y, 0, Math.sqrt(pull * 250));
          }
        } else {
          level.orbiting(id, radius, gravity, 800, x, y, 400, 60, 0);
          if (probe) {
            level.probe("p" + row + "-" + column, x, y, 0, 0);
          }
        }
      }
    }
    Simulation sim = Worlds.start(level, tuning);
    for (int i = 0; i < WARM_UP; i++) {
      Worlds.step(sim);
    }
    long[] nanos = new long[TIMED];
    for (int i = 0; i < TIMED; i++) {
      long before = System.nanoTime();
      Worlds.step(sim);
      nanos[i] = System.nanoTime() - before;
    }
    long total = 0;
    for (long n : nanos) {
      total += n;
    }
    Arrays.sort(nanos);
    List<Measurement> measurements = new ArrayList<>();
    measurements.add(Measurement.info("Kroppar", sim.view().bodyCount(), "st", "hälften i bana"));
    measurements.add(Measurement.info("Fria föremål", sim.view().freeBodyCount(), "st"));
    measurements.add(
        Measurement.info(
            "Stegtid i snitt",
            total / 1e6 / TIMED,
            "ms",
            "FX_R19.02 kräver högst 4 ms vid full last (W4)"));
    measurements.add(
        Measurement.info("Stegtid, sämsta hundradelen", nanos[TIMED * 99 / 100] / 1e6, "ms"));
    measurements.add(Measurement.info("Stegtid, längsta", nanos[TIMED - 1] / 1e6, "ms"));
    return new SceneResult(
        "stegtid",
        "Tekniskt prov: stegtid med 200 kroppar",
        "Tvåhundra kroppar i ett rutnät, varannan i egen bana, med ett fritt föremål vid var och en,"
            + " stegas i 20 sekunder efter uppvärmning. Tiderna beror på datorn och varierar mellan"
            + " körningar.",
        measurements,
        List.of());
  }
}
