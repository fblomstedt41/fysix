package net.force2dev.fysix2.lab;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.Simulation;

/**
 * Passes at many distances behind and in front of the "slungmåne" of chapter 21, moving at 120 e/s,
 * and the same passes with the moon standing still.
 */
final class SlingshotScene implements Scene {

  private static final double CENTRE = 30_000;
  private static final double ORBIT = 20_000;
  private static final double LEAD = 1500;

  /** The speed the probes are sent in at. */
  static final double ENTRY = 250;

  /**
   * Sends a probe leftward so that it would pass {@code offset} below the moon's centre if the moon
   * stood still. The moon moves straight up, so below is behind it.
   */
  static Track pass(TuningSet tuning, double offset, boolean moving, double entrySpeed) {
    Worlds.Builder level = Worlds.level();
    if (moving) {
      double period = 2 * Math.PI * ORBIT / Worlds.MOON_SPEED;
      level.orbiting(
          "moon",
          Worlds.MOON_RADIUS,
          Worlds.MOON_GRAVITY,
          Worlds.MOON_RANGE,
          CENTRE,
          CENTRE,
          ORBIT,
          period,
          0);
    } else {
      level.body(
          "moon",
          CENTRE + ORBIT,
          CENTRE,
          Worlds.MOON_RADIUS,
          Worlds.MOON_GRAVITY,
          Worlds.MOON_RANGE);
    }
    // A moving moon is higher up by the time the probe arrives; aim where it will be.
    double lead = moving ? Worlds.MOON_SPEED * (LEAD / entrySpeed) : 0;
    level.probe("probe", CENTRE + ORBIT + LEAD, CENTRE - offset + lead, -entrySpeed, 0);
    Simulation sim = Worlds.start(level, tuning);
    Track track = new Track();
    track.offset = offset;
    boolean entered = false;
    for (int tick = 0; tick < 120 * 40 && !track.completed && !track.collided; tick++) {
      FreeBodyState probe = sim.view().freeBody(0);
      BodyState moon = sim.view().body(0);
      double speed = Math.hypot(probe.velocityX(), probe.velocityY());
      Track.Sample sample = new Track.Sample(probe.x(), probe.y(), speed, moon.x(), moon.y());
      track.samples.add(sample);
      if (sample.distance() < Worlds.MOON_RANGE) {
        entered = true;
      } else if (entered) {
        track.completed = true;
        track.exitSpeed = speed;
        track.exitDirectionDegrees =
            Math.toDegrees(Math.atan2(probe.velocityY(), probe.velocityX()));
        break;
      }
      track.collided = Worlds.step(sim);
    }
    return track;
  }

  /**
   * Makes the same pass as {@link #pass} past the moving moon and goes on afterwards: the probe's
   * speed a number of seconds after it left the moon's range, for each of the times given.
   */
  static double[] speedsAfter(
      TuningSet tuning, double offset, double entrySpeed, double... seconds) {
    double period = 2 * Math.PI * ORBIT / Worlds.MOON_SPEED;
    Worlds.Builder level =
        Worlds.level()
            .orbiting(
                "moon",
                Worlds.MOON_RADIUS,
                Worlds.MOON_GRAVITY,
                Worlds.MOON_RANGE,
                CENTRE,
                CENTRE,
                ORBIT,
                period,
                0);
    double lead = Worlds.MOON_SPEED * (LEAD / entrySpeed);
    level.probe("probe", CENTRE + ORBIT + LEAD, CENTRE - offset + lead, -entrySpeed, 0);
    Simulation sim = Worlds.start(level, tuning);
    boolean entered = false;
    long left = -1;
    double[] speeds = new double[seconds.length];
    for (int tick = 0; tick < 120 * 80; tick++) {
      FreeBodyState probe = sim.view().freeBody(0);
      BodyState moon = sim.view().body(0);
      double apart = Math.hypot(probe.x() - moon.x(), probe.y() - moon.y());
      if (apart < Worlds.MOON_RANGE) {
        entered = true;
      } else if (entered && left < 0) {
        left = tick;
      }
      for (int i = 0; i < seconds.length; i++) {
        if (left >= 0 && tick == left + (long) (seconds[i] * 120)) {
          speeds[i] = Math.hypot(probe.velocityX(), probe.velocityY());
        }
      }
      Worlds.step(sim);
    }
    return speeds;
  }

  /** The cleanest pass behind the moving moon with the largest gain of speed. */
  static Track bestPass(TuningSet tuning, double entrySpeed) {
    Track best = null;
    for (double offset = 150; offset <= 800; offset += 25) {
      Track track = pass(tuning, offset, true, entrySpeed);
      if (track.clean() && (best == null || track.exitSpeed > best.exitSpeed)) {
        best = track;
      }
    }
    if (best == null) {
      throw new IllegalStateException("no clean pass behind the moon at " + entrySpeed + " e/s");
    }
    return best;
  }

  @Override
  public SceneResult run(TuningSet tuning, Path assets) {
    List<double[]> movingCurve = new ArrayList<>();
    List<double[]> stillCurve = new ArrayList<>();
    double bestGain = Double.NEGATIVE_INFINITY;
    double bestOffset = Double.NaN;
    double worstLoss = Double.POSITIVE_INFINITY;
    double worstOffset = Double.NaN;
    double largestStillChange = 0;
    int behind = 0;
    int behindGained = 0;
    int inFront = 0;
    int inFrontLost = 0;
    int collided = 0;
    for (double offset = -800; offset <= 800; offset += 25) {
      Track moving = pass(tuning, offset, true, ENTRY);
      Track still = pass(tuning, offset, false, ENTRY);
      if (still.clean()) {
        largestStillChange = Math.max(largestStillChange, Math.abs(still.exitSpeed - ENTRY));
        stillCurve.add(new double[] {offset, still.exitSpeed - ENTRY});
      } else {
        stillCurve.add(new double[] {offset, Double.NaN});
      }
      if (!moving.clean()) {
        collided += moving.collided ? 1 : 0;
        // No value here: the line in the diagram is broken, not drawn across.
        movingCurve.add(new double[] {offset, Double.NaN});
        continue;
      }
      double gain = moving.exitSpeed - ENTRY;
      movingCurve.add(new double[] {offset, gain});
      if (gain > bestGain) {
        bestGain = gain;
        bestOffset = offset;
      }
      if (gain < worstLoss) {
        worstLoss = gain;
        worstOffset = offset;
      }
      if (offset >= 200) {
        behind++;
        behindGained += gain > 0 ? 1 : 0;
      } else if (offset <= -200) {
        inFront++;
        inFrontLost += gain < 0 ? 1 : 0;
      }
    }
    List<Measurement> measurements = new ArrayList<>();
    measurements.add(
        Measurement.atLeast(
            "Största fartvinst bakom månen", bestGain, "e/s", Worlds.MOON_SPEED / 4, "FX_R04.13"));
    measurements.add(
        Measurement.atMost(
            "Största fartvinst jämfört med dubbla månens fart",
            bestGain,
            "e/s",
            2 * Worlds.MOON_SPEED,
            "teoretiskt tak, kap. 21"));
    measurements.add(Measurement.info("Avstånd bakom månen vid största vinst", bestOffset, "e"));
    measurements.add(
        Measurement.atLeast(
            "Andel passager minst 200 e bakom månen som vann fart",
            behind == 0 ? 0 : (double) behindGained / behind,
            "",
            1.0,
            "FX_R04.13"));
    measurements.add(
        Measurement.info(
            "Andel passager minst 200 e framför månen som förlorade fart",
            inFront == 0 ? 0 : (double) inFrontLost / inFront,
            "",
            "väntat 1"));
    measurements.add(Measurement.info("Största fartförlust", worstLoss, "e/s", "framför månen"));
    measurements.add(
        Measurement.info("Avstånd vid största förlust (negativt är framför)", worstOffset, "e"));
    measurements.add(
        Measurement.atMost(
            "Största fartändring förbi samma måne när den står still",
            largestStillChange,
            "e/s",
            0.25,
            "FX_R04.13"));
    measurements.add(Measurement.info("Passager som slutade i krock med månen", collided, "st"));
    for (double entry : new double[] {120, 400}) {
      measurements.add(
          Measurement.info(
              "Största fartvinst vid infart " + Measurement.number(entry) + " e/s",
              bestPass(tuning, entry).exitSpeed - entry,
              "e/s",
              "långsam infart svänger mer runt månen"));
    }

    Plot gains =
        new Plot(
            "slunga-vinst.svg",
            "Fartändring efter passage",
            "avstånd bakom månens centrum (e); negativt är framför",
            "e/s",
            false);
    gains.line("månen i rörelse", movingCurve);
    gains.line("månen står still", stillCurve);

    Track best = pass(tuning, bestOffset, true, ENTRY);
    Plot path =
        new Plot(
            "slunga-bana.svg",
            "Bästa passagen, sedd från månen",
            "x relativt månen (e)",
            "y (e)",
            true);
    path.circle("måne", 0, 0, Worlds.MOON_RADIUS);
    List<double[]> relative = new ArrayList<>();
    for (int i = 0; i < best.samples.size(); i += 2) {
      Track.Sample s = best.samples.get(i);
      if (s.distance() <= Worlds.MOON_RANGE) {
        relative.add(new double[] {s.x() - s.bodyX(), s.y() - s.bodyY()});
      }
    }
    path.line("sonden", relative);

    return new SceneResult(
        "slunga",
        "Slunga förbi en måne i bana",
        "Sonder skickas i 250 e/s förbi slungmånen i kapitel 21 (radie 150, ytgravitation 200, fart"
            + " 120 e/s), på avstånd från 800 e framför till 800 e bakom. Farten mäts när sonden"
            + " lämnat månens räckvidd, där månen inte drar alls. Samma passager görs med månen"
            + " stillastående.",
        measurements,
        List.of(gains, path));
  }
}
