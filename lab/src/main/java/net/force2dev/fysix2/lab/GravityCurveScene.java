package net.force2dev.fysix2.lab;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.WorldView;

/** The pull of the two reference bodies of chapter 21, from the centre out past the range. */
final class GravityCurveScene implements Scene {

  @Override
  public SceneResult run(TuningSet tuning, Path assets) {
    Simulation sim =
        Worlds.start(
            Worlds.level()
                .body(
                    "planet",
                    30_000,
                    50_000,
                    Worlds.PLANET_RADIUS,
                    Worlds.PLANET_GRAVITY,
                    Worlds.PLANET_RANGE)
                .body(
                    "giant",
                    70_000,
                    50_000,
                    Worlds.GIANT_RADIUS,
                    Worlds.GIANT_GRAVITY,
                    Worlds.GIANT_RANGE),
            tuning);
    WorldView view = sim.view();
    List<Measurement> measurements = new ArrayList<>();
    Plot plot =
        new Plot(
            "gravitation.svg", "Dragning mot avstånd", "avstånd från centrum (e)", "e/s²", false);
    curve(
        view,
        "Landbar planet",
        30_000,
        Worlds.PLANET_RADIUS,
        Worlds.PLANET_GRAVITY,
        Worlds.PLANET_RANGE,
        220,
        measurements,
        plot);
    curve(
        view,
        "Slungkropp",
        70_000,
        Worlds.GIANT_RADIUS,
        Worlds.GIANT_GRAVITY,
        Worlds.GIANT_RANGE,
        500,
        measurements,
        plot);
    return new SceneResult(
        "gravitation",
        "Gravitationskurvan",
        "Dragningen från den landbara planeten och slungkroppen i kapitel 21, mätt var fjärdedels"
            + " enhet från centrum till förbi räckvidden. Flykthastigheten är räknad ur den mätta"
            + " kurvan; kapitel 21 anger den som om räckvidden vore oändlig.",
        measurements,
        List.of(plot));
  }

  private static void curve(
      WorldView view,
      String name,
      double centreX,
      double radius,
      double surfaceGravity,
      double range,
      double chapterEscape,
      List<Measurement> out,
      Plot plot) {
    double step = 0.25;
    double strongest = 0;
    double largestJump = 0;
    double beyond = 0;
    double previous = view.gravityAt(centreX + step, 50_000).length();
    List<double[]> points = new ArrayList<>();
    for (double r = step; r <= range + 200; r += step) {
      double pull = view.gravityAt(centreX + r, 50_000).length();
      strongest = Math.max(strongest, pull);
      largestJump = Math.max(largestJump, Math.abs(pull - previous));
      if (r >= range) {
        beyond = Math.max(beyond, pull);
      }
      previous = pull;
      if (Math.rint(r) == r && ((long) r) % 10 == 0) {
        points.add(new double[] {r, pull});
      }
    }
    plot.line(name, points);
    double atSurface = view.gravityAt(centreX + radius, 50_000).length();
    out.add(
        Measurement.atMost(
            name + ": starkaste dragning", strongest, "e/s²", surfaceGravity, "FX_R04.07"));
    out.add(
        Measurement.near(
            name + ": dragning vid ytan", atSurface, "e/s²", surfaceGravity, 1e-9, "FX_R04.05"));
    out.add(
        Measurement.atMost(
            name + ": dragning vid och bortom räckvidden", beyond, "e/s²", 0, "FX_R04.08"));
    out.add(
        Measurement.atMost(
            name + ": största språng mellan två mätpunkter",
            largestJump,
            "e/s²",
            surfaceGravity * 0.005,
            "FX_R04.08, kontinuerlig"));
    out.add(
        Measurement.guide(
            name + ": flykthastighet från ytan",
            Worlds.escapeSpeed(view, centreX, 50_000, radius, range),
            "e/s",
            chapterEscape,
            0.15,
            "kap. 21"));
  }
}
