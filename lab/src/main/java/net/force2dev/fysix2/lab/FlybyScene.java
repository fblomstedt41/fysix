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

  /**
   * Simulates the outgoing half of a pass: the probe starts at its closest point, moving straight
   * up, at the speed an object has there after coming in from outside the range at {@code
   * approachSpeed}. The field does not change, so the incoming half is the mirror image.
   */
  static Track outgoingHalf(TuningSet tuning, double approachSpeed) {
    Simulation empty = Worlds.start(giant(), tuning);
    double fallen = Worlds.potential(empty.view(), CENTRE, CENTRE, CLOSEST, Worlds.GIANT_RANGE);
    double speedAtClosest = Math.sqrt(approachSpeed * approachSpeed + 2 * fallen);
    Simulation sim =
        Worlds.start(giant().probe("probe", CENTRE + CLOSEST, CENTRE, 0, speedAtClosest), tuning);
    Track track = new Track();
    for (int tick = 0; tick < 120 * 120 && !track.completed; tick++) {
      FreeBodyState probe = sim.view().freeBody(0);
      BodyState body = sim.view().body(0);
      double speed = Math.hypot(probe.velocityX(), probe.velocityY());
      track.samples.add(new Track.Sample(probe.x(), probe.y(), speed, body.x(), body.y()));
      if (Math.hypot(probe.x() - body.x(), probe.y() - body.y()) > Worlds.GIANT_RANGE) {
        track.completed = true;
        track.exitSpeed = speed;
        track.exitDirectionDegrees =
            Math.toDegrees(Math.atan2(probe.velocityY(), probe.velocityX()));
      } else {
        track.collided |= Worlds.step(sim);
      }
    }
    return track;
  }

  @Override
  public SceneResult run(TuningSet tuning, Path assets) {
    List<Measurement> measurements = new ArrayList<>();
    Plot plot = new Plot("passage.svg", "Passage vid slungkroppens yta", "x (e)", "y (e)", true);
    plot.circle("slungkropp", CENTRE, CENTRE, Worlds.GIANT_RADIUS);
    double[][] cases = {{250, 85}, {500, 40}};
    for (double[] c : cases) {
      double approach = c[0];
      Track track = outgoingHalf(tuning, approach);
      String name = "Infart " + Measurement.number(approach) + " e/s";
      measurements.add(
          new Measurement(
              name + ": passagen fullföljd utan krock",
              track.clean() ? 1 : 0,
              "",
              "1",
              Measurement.Kind.REQUIREMENT,
              track.clean()));
      measurements.add(
          Measurement.info(name + ": fart närmast ytan", track.samples.get(0).speed(), "e/s"));
      measurements.add(
          Measurement.near(
              name + ": fart ut ur räckvidden",
              track.exitSpeed,
              "e/s",
              approach,
              1.0,
              "FX_R04.13"));
      // The probe starts straight up (90 degrees); the whole pass turns twice what this half does.
      double turn = 2 * (track.exitDirectionDegrees - 90);
      measurements.add(Measurement.guide(name + ": sväng", turn, "grader", c[1], 0.2, "kap. 21"));
      List<double[]> path = new ArrayList<>();
      for (int i = track.samples.size() - 1; i >= 0; i -= 4) {
        path.add(new double[] {track.samples.get(i).x(), 2 * CENTRE - track.samples.get(i).y()});
      }
      for (int i = 0; i < track.samples.size(); i += 4) {
        path.add(new double[] {track.samples.get(i).x(), track.samples.get(i).y()});
      }
      plot.line(name, path);
    }
    return new SceneResult(
        "passage",
        "Passage förbi en stillastående kropp",
        "En sond passerar tätt över ytan på slungkroppen i kapitel 21 (radie 500, ytgravitation 250,"
            + " räckvidd 4 000). Farten ut ska vara densamma som farten in, eftersom kroppen står"
            + " still. Svängen jämförs med kapitel 21, som räknade med oändlig räckvidd.",
        measurements,
        List.of(plot));
  }
}
