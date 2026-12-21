package net.force2dev.fysix2.lab;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.Simulation;

/**
 * Objects at the hard speed cap fired at a wall one unit thick, at many angles and from many
 * distances, and at a body. Nothing may come out on the other side.
 */
final class TunnelScene implements Scene {

  private static final double WALL_X = 50_000;
  private static final double CENTRE = 50_000;

  @Override
  public SceneResult run(TuningSet tuning, Path assets) {
    double cap = tuning.value("speed.hardCap");
    int wallCases = 0;
    int wallBounced = 0;
    double deepestIntoWall = Double.NEGATIVE_INFINITY;
    for (int angle = -75; angle <= 75; angle += 15) {
      // Different start distances put the wall at different places within the step of 12.5 e.
      for (int k = 0; k < 10; k++) {
        double startX = WALL_X - 1000 - k * 1.31;
        double radians = Math.toRadians(angle);
        Simulation sim =
            Worlds.start(
                Worlds.level()
                    .wall("thin", WALL_X, 20_000, WALL_X + 1, 80_000)
                    .probe(
                        "probe", startX, CENTRE, cap * Math.cos(radians), cap * Math.sin(radians)),
                tuning);
        boolean bounced = false;
        for (int tick = 0; tick < 5 * 120; tick++) {
          bounced |= Worlds.step(sim);
          FreeBodyState probe = sim.view().freeBody(0);
          deepestIntoWall = Math.max(deepestIntoWall, probe.x() + probe.radius() - WALL_X);
        }
        wallCases++;
        wallBounced += bounced ? 1 : 0;
      }
    }
    int bodyCases = 0;
    int bodyBounced = 0;
    double deepestIntoBody = Double.NEGATIVE_INFINITY;
    for (double aim = -450; aim <= 450; aim += 50) {
      for (int k = 0; k < 4; k++) {
        Simulation sim =
            Worlds.start(
                Worlds.level()
                    .body(
                        "giant",
                        CENTRE,
                        CENTRE,
                        Worlds.GIANT_RADIUS,
                        Worlds.GIANT_GRAVITY,
                        Worlds.GIANT_RANGE)
                    .probe("probe", CENTRE - 6000 - k * 3.1, CENTRE + aim, cap, 0),
                tuning);
        boolean bounced = false;
        for (int tick = 0; tick < 8 * 120; tick++) {
          bounced |= Worlds.step(sim);
          FreeBodyState probe = sim.view().freeBody(0);
          double depth =
              Worlds.GIANT_RADIUS
                  + probe.radius()
                  - Math.hypot(probe.x() - CENTRE, probe.y() - CENTRE);
          deepestIntoBody = Math.max(deepestIntoBody, depth);
        }
        bodyCases++;
        bodyBounced += bounced ? 1 : 0;
      }
    }
    List<Measurement> measurements = new ArrayList<>();
    measurements.add(Measurement.info("Fart", cap, "e/s", "hårda taket; 12,5 e per steg"));
    measurements.add(Measurement.info("Skott mot en vägg 1 e tjock", wallCases, "st"));
    measurements.add(
        Measurement.atLeast(
            "Andel som studsade mot väggen",
            (double) wallBounced / wallCases,
            "",
            1.0,
            "FX_R04.18"));
    measurements.add(
        Measurement.atMost(
            "Djupast in i väggen efter ett steg",
            deepestIntoWall,
            "e",
            1e-6,
            "FX_R04.18, FX_R04.19"));
    measurements.add(Measurement.info("Skott mot slungkroppen", bodyCases, "st"));
    measurements.add(
        Measurement.atLeast(
            "Andel som studsade mot kroppen",
            (double) bodyBounced / bodyCases,
            "",
            1.0,
            "FX_R04.18"));
    measurements.add(
        Measurement.atMost(
            "Djupast in i kroppen efter ett steg", deepestIntoBody, "e", 1e-6, "FX_R04.18"));
    return new SceneResult(
        "tunnling",
        "Ingen tunnling i högsta fart",
        "Föremål skjuts i det hårda fartaket mot en vägg som är en enhet tjock, i elva vinklar och"
            + " från tio avstånd, och mot slungkroppen på nitton höjder från fyra avstånd. Inget får"
            + " passera, och inget får vara kvar inne i väggen eller kroppen efter ett steg.",
        measurements,
        List.of());
  }
}
