package net.force2dev.fysix2.lab;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.Simulation;

/**
 * A pass grazing the surface of the "slungkropp" of chapter 21, which stands still. Chapter 21
 * expects a turn of about 85 degrees for an approach at 250 e/s (half the escape speed) and about
 * 40 degrees at 500 e/s, and no change of speed.
 */
final class FlybyScene implements Scene {

  static final double CENTRE = 50_000;

  /** How close to the centre the probe passes: just clear of the surface. */
  static final double CLOSEST = Worlds.GIANT_RADIUS + Worlds.PROBE_RADIUS + 2;

  private static Worlds.Builder giant() {
    return Worlds.level()
        .body(
            "giant", CENTRE, CENTRE, Worlds.GIANT_RADIUS, Worlds.GIANT_GRAVITY, Worlds.GIANT_RANGE);
  }

  private static Track run(Simulation sim) {
    Track track = new Track();
    boolean entered = false;
    for (int tick = 0; tick < 120 * 240 && !track.completed; tick++) {
      FreeBodyState probe = sim.view().freeBody(0);
      BodyState body = sim.view().body(0);
      double speed = Math.hypot(probe.velocityX(), probe.velocityY());
      Track.Sample sample = new Track.Sample(probe.x(), probe.y(), speed, body.x(), body.y());
      track.samples.add(sample);
      if (sample.distance() < Worlds.GIANT_RANGE) {
        entered = true;
      } else if (entered) {
        track.completed = true;
        track.exitSpeed = speed;
        track.exitDirectionDegrees =
            Math.toDegrees(Math.atan2(probe.velocityY(), probe.velocityX()));
        break;
      }
      track.collided |= Worlds.step(sim);
    }
    return track;
  }

  /**
   * A whole pass that grazes the surface, with the energy chapter 21 counts with: the speed at the
   * closest point is what an object has there after coming in at {@code approachSpeed} from far
   * away, if the body pulled as far as that.
   *
   * <p>The way in is found by first simulating the way out from the closest point; the field does
   * not change, so the way in is its mirror image. The whole pass is then simulated from there.
   */
  static Track pass(TuningSet tuning, double approachSpeed) {
    double escapeSquared =
        2 * Worlds.GIANT_GRAVITY * Worlds.GIANT_RADIUS * Worlds.GIANT_RADIUS / CLOSEST;
    double speedAtClosest = Math.sqrt(approachSpeed * approachSpeed + escapeSquared);
    Simulation outward =
        Worlds.start(giant().probe("probe", CENTRE + CLOSEST, CENTRE, 0, speedAtClosest), tuning);
    FreeBodyState out = outward.view().freeBody(0);
    // Just outside the range, so that the pass begins where the body does not pull, but without
    // a stretch of open space where the soft speed cap would take speed away first.
    while (Math.hypot(out.x() - CENTRE, out.y() - CENTRE) <= Worlds.GIANT_RANGE + 1) {
      Worlds.step(outward);
      out = outward.view().freeBody(0);
    }
    Simulation whole =
        Worlds.start(
            giant()
                .probe("probe", out.x(), 2 * CENTRE - out.y(), -out.velocityX(), out.velocityY()),
            tuning);
    Track track = run(whole);
    track.entryDirectionDegrees = Math.toDegrees(Math.atan2(out.velocityY(), -out.velocityX()));
    return track;
  }

  @Override
  public SceneResult run(TuningSet tuning, Path assets) {
    List<Measurement> measurements = new ArrayList<>();
    Plot plot = new Plot("passage.svg", "Passage vid slungkroppens yta", "x (e)", "y (e)", true);
    plot.circle("slungkropp", CENTRE, CENTRE, Worlds.GIANT_RADIUS);
    double[][] cases = {{250, 85}, {500, 40}};
    for (double[] c : cases) {
      Track track = pass(tuning, c[0]);
      String name = "Infart " + Measurement.number(c[0]) + " e/s (kap. 21:s energi)";
      measurements.add(
          new Measurement(
              name + ": passagen fullföljd utan krock",
              track.clean() ? 1 : 0,
              "",
              "1",
              Measurement.Kind.REQUIREMENT,
              track.clean()));
      // The speed is compared where the body's pull begins and ends: outside it, in open space,
      // the soft speed cap is at work and has nothing to do with the passage.
      double entrySpeed = Double.NaN;
      double exitSpeed = Double.NaN;
      double closest = Double.POSITIVE_INFINITY;
      double fastest = 0;
      for (Track.Sample sample : track.samples) {
        if (sample.distance() < Worlds.GIANT_RANGE) {
          if (Double.isNaN(entrySpeed)) {
            entrySpeed = sample.speed();
          }
          exitSpeed = sample.speed();
        }
        closest = Math.min(closest, sample.distance());
        fastest = Math.max(fastest, sample.speed());
      }
      measurements.add(
          Measurement.info(
              name + ": fart vid räckviddens kant",
              entrySpeed,
              "e/s",
              "fältet tar slut vid 4 000 e"));
      measurements.add(Measurement.info(name + ": högsta fart", fastest, "e/s"));
      measurements.add(
          Measurement.info(
              name + ": minsta avstånd till ytan",
              closest - Worlds.GIANT_RADIUS,
              "e",
              "sondens radie är 3"));
      measurements.add(
          Measurement.near(
              name + ": fart ut jämfört med fart in",
              exitSpeed - entrySpeed,
              "e/s",
              0,
              1.0,
              "FX_R04.13, FX_R04.15"));
      double turn = Math.abs(track.exitDirectionDegrees - track.entryDirectionDegrees);
      turn = turn > 180 ? 360 - turn : turn;
      measurements.add(Measurement.guide(name + ": sväng", turn, "grader", c[1], 0.2, "kap. 21"));
      List<double[]> path = new ArrayList<>();
      for (int i = 0; i < track.samples.size(); i += 4) {
        path.add(new double[] {track.samples.get(i).x(), track.samples.get(i).y()});
      }
      plot.line("infart " + Measurement.number(c[0]) + " e/s", path);
    }
    return new SceneResult(
        "passage",
        "Passage förbi en stillastående kropp",
        "En sond passerar tätt över ytan på slungkroppen i kapitel 21 (radie 500, ytgravitation 250,"
            + " räckvidd 4 000). Kapitel 21 räknar infarten som farten långt bort, om kroppen drog"
            + " hur långt som helst; här har sonden samma energi, vilket ger en högre fart vid"
            + " räckviddens kant. Farten ut ska vara densamma som farten in, eftersom kroppen står"
            + " still.",
        measurements,
        List.of(plot));
  }
}
