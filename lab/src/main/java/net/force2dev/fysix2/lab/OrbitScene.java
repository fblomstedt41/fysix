package net.force2dev.fysix2.lab;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.Simulation;

/** A loose object in a circular orbit two surface radii from the centre, for ten minutes. */
final class OrbitScene implements Scene {

  private static final double CENTRE = 50_000;
  private static final int SECONDS = 600;

  @Override
  public SceneResult run(TuningSet tuning, Path assets) {
    double distance = 2 * Worlds.PLANET_RADIUS;
    // Falloff 2: at twice the radius the pull is a quarter of the surface gravity.
    double pull = Worlds.PLANET_GRAVITY / 4 * tuning.value("gravity.freeBodyFactor");
    double speed = Math.sqrt(pull * distance);
    Simulation sim =
        Worlds.start(
            Worlds.level()
                .body(
                    "planet",
                    CENTRE,
                    CENTRE,
                    Worlds.PLANET_RADIUS,
                    Worlds.PLANET_GRAVITY,
                    Worlds.PLANET_RANGE)
                .probe("probe", CENTRE + distance, CENTRE, 0, speed),
            tuning);
    double nearest = distance;
    double farthest = distance;
    int collisions = 0;
    List<double[]> curve = new ArrayList<>();
    for (int tick = 0; tick < SECONDS * 120; tick++) {
      collisions += Worlds.step(sim) ? 1 : 0;
      FreeBodyState probe = sim.view().freeBody(0);
      double r = Math.hypot(probe.x() - CENTRE, probe.y() - CENTRE);
      nearest = Math.min(nearest, r);
      farthest = Math.max(farthest, r);
      if (tick % 120 == 0) {
        curve.add(new double[] {tick / 120.0, r});
      }
    }
    List<Measurement> measurements = new ArrayList<>();
    measurements.add(Measurement.info("Banfart", speed, "e/s"));
    measurements.add(
        Measurement.atLeast(
            "Minsta avstånd under tio minuter", nearest, "e", distance * 0.95, "FX_R04.23"));
    measurements.add(
        Measurement.atMost(
            "Största avstånd under tio minuter", farthest, "e", distance * 1.05, "FX_R04.23"));
    measurements.add(Measurement.atMost("Krockar", collisions, "st", 0, "FX_R04.23"));
    measurements.add(Measurement.info("Varv", SECONDS * speed / (2 * Math.PI * distance), "st"));
    Plot plot =
        new Plot(
            "bana.svg", "Avstånd till planetens centrum under tio minuter", "tid (s)", "e", false);
    plot.line("avstånd", curve);
    return new SceneResult(
        "bana",
        "Cirkelbana i tio minuter",
        "Ett fritt föremål läggs i cirkelbana två ytradier från centrum på den landbara planeten i"
            + " kapitel 21 och lämnas i tio minuter (72 000 steg). Avståndet ska hålla sig inom 5 %.",
        measurements,
        List.of(plot));
  }
}
