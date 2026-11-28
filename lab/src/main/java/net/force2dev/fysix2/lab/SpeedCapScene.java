package net.force2dev.fysix2.lab;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Technical spike for wave W2: would the soft speed limit of FX_R04.15 brake a pass? The limit is
 * not built yet; this scene computes, along passes the simulation really makes, how far the speed
 * is from the limit of 450 e/s above the local escape speed.
 */
final class SpeedCapScene implements Scene {

  /** Escape speed by whole distance from a lone body, from the measured pull. */
  private static double[] escapeTable(WorldView view, double x, double y, double range) {
    double[] table = new double[(int) range + 2];
    double fallen = 0;
    double step = 0.25;
    double previous = 0;
    int whole = (int) range;
    for (double r = range; r >= 1; r -= step) {
      double pull = view.gravityAt(x + r, y).length();
      fallen += (previous + pull) / 2 * step;
      previous = pull;
      if (r <= whole) {
        table[whole] = Math.sqrt(2 * fallen);
        whole--;
      }
    }
    return table;
  }

  /**
   * The smallest distance to the limit along the part of a track that lies within {@code within} of
   * the body; negative means the limit would brake there.
   */
  private static double smallestMargin(Track track, double[] escape, double within) {
    double smallest = Double.POSITIVE_INFINITY;
    for (Track.Sample s : track.samples) {
      if (s.distance() <= within) {
        int r = (int) Math.min(s.distance(), escape.length - 1);
        smallest = Math.min(smallest, Worlds.SOFT_CAP + escape[r] - s.speed());
      }
    }
    return smallest;
  }

  private static Measurement inside(String name, double value) {
    return new Measurement(
        name,
        value,
        "e/s",
        "minst 0, annars bromsar taket nära kroppen (FX_R04.15, W2)",
        Measurement.Kind.GUIDE,
        value >= 0);
  }

  private static Measurement outside(String name, double speed) {
    double margin = Worlds.SOFT_CAP - speed;
    return Measurement.info(
        name,
        margin,
        "e/s",
        margin >= 0 ? "taket rör inte farten" : "taket bromsar ner mot 450 e/s");
  }

  @Override
  public SceneResult run(TuningSet tuning, Path assets) {
    List<Measurement> measurements = new ArrayList<>();
    Simulation giant =
        Worlds.start(
            Worlds.level()
                .body(
                    "giant",
                    50_000,
                    50_000,
                    Worlds.GIANT_RADIUS,
                    Worlds.GIANT_GRAVITY,
                    Worlds.GIANT_RANGE),
            tuning);
    double[] giantEscape = escapeTable(giant.view(), 50_000, 50_000, Worlds.GIANT_RANGE);
    for (double approach : new double[] {250, 500}) {
      Track track = FlybyScene.pass(tuning, approach);
      String name =
          "Slungkroppen, infart " + Measurement.number(approach) + " e/s (kap. 21:s energi)";
      measurements.add(outside(name + ": marginal i fri rymd före och efter", track.exitSpeed));
      measurements.add(
          inside(
              name + ": minsta marginal innanför halva räckvidden",
              smallestMargin(track, giantEscape, Worlds.GIANT_RANGE / 2)));
    }
    Simulation moon =
        Worlds.start(
            Worlds.level()
                .body(
                    "moon",
                    50_000,
                    50_000,
                    Worlds.MOON_RADIUS,
                    Worlds.MOON_GRAVITY,
                    Worlds.MOON_RANGE),
            tuning);
    double[] moonEscape = escapeTable(moon.view(), 50_000, 50_000, Worlds.MOON_RANGE);
    measurements.add(
        Measurement.info(
            "Slungmånens flykthastighet vid ytan",
            moonEscape[(int) Worlds.MOON_RADIUS],
            "e/s",
            "kap. 21: cirka 245"));
    for (double entry : new double[] {250, 400, 450}) {
      Track best = SlingshotScene.bestPass(tuning, entry);
      String name = "Slungmånen, infart " + Measurement.number(entry) + " e/s";
      measurements.add(
          Measurement.info(name + ": fart efter bästa passagen", best.exitSpeed, "e/s"));
      measurements.add(
          inside(
              name + ": minsta marginal innanför halva räckvidden",
              smallestMargin(best, moonEscape, Worlds.MOON_RANGE / 2)));
      measurements.add(outside(name + ": marginal i fri rymd efter slungan", best.exitSpeed));
    }
    // How often a pass at the limit speed goes over the limit while still inside the moon's field,
    // where the rule says the limit must not take speed away.
    int passes = 0;
    int over = 0;
    for (double offset = -800; offset <= 800; offset += 12.5) {
      Track track = SlingshotScene.pass(tuning, offset, true, Worlds.SOFT_CAP);
      if (track.clean()) {
        passes++;
        over += smallestMargin(track, moonEscape, Worlds.MOON_RANGE) < 0 ? 1 : 0;
      }
    }
    measurements.add(
        new Measurement(
            "Slungmånen, infart 450 e/s: andel passager över gränsen redan inne i fältet",
            passes == 0 ? 0 : (double) over / passes,
            "",
            "0, annars bromsar taket under passagen (FX_R04.15, W2); " + passes + " passager",
            Measurement.Kind.GUIDE,
            over == 0));
    return new SceneResult(
        "fartak",
        "Tekniskt prov: det mjuka fartaket (inför W2)",
        "FX_R04.15 säger att fart över 450 e/s plus den lokala flykthastigheten ska bromsas, men att"
            + " taket inte får minska farten under en passage. Taket är inte byggt än. Här räknas,"
            + " längs passager som simuleringen verkligen gör, hur långt farten är från gränsen:"
            + " dels nära kroppen, där flykthastigheten höjer gränsen, dels i fri rymd, där gränsen"
            + " är 450 e/s. Negativ marginal betyder att taket skulle bromsa där. Negativ marginal i"
            + " fri rymd efter en slunga betyder att taket sedan tar tillbaka den delen av vinsten"
            + " med tidskonstanten 3 s.",
        measurements,
        List.of());
  }
}
