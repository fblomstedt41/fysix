package net.force2dev.fysix2.lab;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.TickInput;

/**
 * The soft speed cap of FX_R04.15 as it is built: the engine takes a ship to the cap and no
 * further, speed above the cap falls back in open space, and nothing is taken inside a body's
 * range, so a passage is never braked.
 */
final class SpeedCapScene implements Scene {

  /** A cap so far away that it never acts: the comparison for "not braked". */
  private static final double NO_CAP = 9000;

  private static double speedOf(FreeBodyState body) {
    return Math.hypot(body.velocityX(), body.velocityY());
  }

  @Override
  public SceneResult run(TuningSet tuning, Path assets) {
    double cap = tuning.value("speed.softCap");
    double seconds = tuning.value("speed.softCapTime");
    List<Measurement> measurements = new ArrayList<>();

    // The engine alone, in open space.
    Simulation engine = Worlds.start(Worlds.level(), tuning);
    PlayerInput thrust = new PlayerInput(0f, 1f, 0, Float.NaN);
    for (int tick = 0; tick < 120 * 10; tick++) {
      engine.step(new TickInput(tick, List.of(thrust), List.of()), event -> {});
    }
    // Whether the engine may take the ship past the cap in open space is the builder's choice
    // until the owner has answered, so it is a guide value and not a requirement.
    double reached = engine.view().ship(0).speed();
    measurements.add(
        new Measurement(
            "Gasen i botten i tio sekunder i fri rymd: fart",
            reached,
            "e/s",
            "450 (byggarens förval, docs/adr/0016; utan tak 2 000)",
            Measurement.Kind.GUIDE,
            Math.abs(reached - cap) < 1e-6));

    // An object already above the cap, in open space.
    Simulation fast =
        Worlds.start(Worlds.level().probe("fast", 20_000, 50_000, cap + 300, 0), tuning);
    for (int tick = 0; tick < (int) (seconds * 120); tick++) {
      Worlds.step(fast);
    }
    measurements.add(
        Measurement.near(
            "Föremål 300 e/s över taket i fri rymd, efter en tidskonstant: fart över taket",
            speedOf(fast.view().freeBody(0)) - cap,
            "e/s",
            300 / Math.E,
            0.5,
            "FX_R04.15"));

    // Passes behind the moon: the same pass with the cap and with the cap far away must leave the
    // moon's range at exactly the same speed. Afterwards, in open space, the excess falls away.
    TuningSet uncapped = tuning.with("speed.softCap", NO_CAP);
    for (double entry : new double[] {250, 400, 450}) {
      Track best = SlingshotScene.bestPass(tuning, entry);
      Track same = SlingshotScene.pass(uncapped, best.offset, true, entry);
      String name = "Slungmånen, infart " + Measurement.number(entry) + " e/s";
      measurements.add(
          Measurement.info(name + ": fart ut ur månens räckvidd", best.exitSpeed, "e/s"));
      measurements.add(
          Measurement.near(
              name + ": fart ut med tak jämfört med utan tak",
              best.exitSpeed - same.exitSpeed,
              "e/s",
              0,
              1e-9,
              "FX_R04.15: taket bromsar inte under passagen"));
      double[] later = SlingshotScene.speedsAfter(tuning, best.offset, entry, 3, 10);
      measurements.add(
          Measurement.info(name + ": fart tre sekunder efter slungan", later[0], "e/s"));
      measurements.add(
          Measurement.info(
              name + ": fart tio sekunder efter slungan",
              later[1],
              "e/s",
              "över taket faller farten tillbaka mot " + Measurement.number(cap)));
    }
    return new SceneResult(
        "fartak",
        "Det mjuka fartaket",
        "FX_R04.15 som det är byggt i W2 (`docs/adr/0016`): motorn tar skeppet till taket plus den"
            + " lokala flykthastigheten och inte längre; fart över taket faller i fri rymd"
            + " tillbaka mot det med tidskonstanten; inne i en kropps räckvidd tas ingenting, så"
            + " att en passage aldrig bromsas. Fart som en slunga gett över taket får alltså"
            + " behållas en stund och sjunker sedan.",
        measurements,
        List.of());
  }
}
