package net.force2dev.fysix2.lab;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.AtmosphereDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.Simulation;

/**
 * A body's atmosphere as it is built (FX_R04.30, docs/adr/0086): the braking in the shell is
 * measured against the shell's own values. A probe moving through the shell keeps {@code
 * e^(-drag·t)} of its speed against the body after {@code t} seconds; one beyond the shell's top
 * keeps all of it; the air of a moving body carries what stands still in it toward the body's
 * velocity; and a probe falling onto a planet meets the surface slower through air than without.
 */
final class AtmosphereScene implements Scene {

  /** The shell measured: its height above the surface, in e, and its drag, per second. */
  private static final double HEIGHT = 200;

  private static final double DRAG = 0.6;

  /** The body: a planet of chapter 21's size, here without pull so that only the air acts. */
  private static final double CX = 50_000;

  private static final double CY = 50_000;

  /** The speed the probes are given, in e/s. */
  private static final double SPEED = 200;

  /** How long the probes are watched, in seconds. */
  private static final double SECONDS = 1;

  private static double speedOf(FreeBodyState probe) {
    return Math.hypot(probe.velocityX(), probe.velocityY());
  }

  private static int steps(double seconds) {
    return (int) Math.round(seconds * SimConstants.TICKS_PER_SECOND);
  }

  @Override
  public SceneResult run(TuningSet tuning, Path assets) {
    List<Measurement> measurements = new ArrayList<>();
    AtmosphereDef air = new AtmosphereDef(HEIGHT, DRAG);
    double top = Worlds.PLANET_RADIUS + HEIGHT;

    // Two probes along the shell, one 100 e above the surface and one 100 e beyond the shell.
    Simulation still =
        Worlds.start(
            Worlds.level()
                .body("luftklot", CX, CY, Worlds.PLANET_RADIUS, 0, Worlds.PLANET_RANGE, air)
                .probe("i skalet", CX - 75, CY + Worlds.PLANET_RADIUS + 100, SPEED, 0)
                .probe("utanför", CX - 75, CY + top + 100, SPEED, 0),
            tuning);
    for (int i = 0; i < steps(SECONDS); i++) {
      Worlds.step(still);
    }
    double inside = speedOf(still.view().freeBody(0));
    double kept = SPEED * Math.exp(-DRAG * SECONDS);
    measurements.add(
        Measurement.near(
            "Sond 100 e över ytan, "
                + Measurement.number(SPEED)
                + " e/s längs skalet, motstånd "
                + Measurement.number(DRAG)
                + "/s: fart efter en sekund",
            inside,
            "e/s",
            kept,
            0.01,
            "FX_R04.30: farten mot kroppen avtar som e^(-motstånd·t)"));
    measurements.add(
        Measurement.near(
            "Sond 100 e utanför skalets topp: tappad fart efter en sekund",
            SPEED - speedOf(still.view().freeBody(1)),
            "e/s",
            0,
            1e-9,
            "FX_R04.30: utanför skalet bromsar inget"));

    // A moon without pull on a slow circle; a probe at rest beside it, in its shell.
    double period = 600;
    double orbit = 3000;
    Simulation moving =
        Worlds.start(
            Worlds.level()
                .orbiting(
                    "luftmåne",
                    Worlds.PLANET_RADIUS,
                    0,
                    Worlds.PLANET_RANGE,
                    CX,
                    CY,
                    orbit,
                    period,
                    0,
                    air)
                .probe("vid sidan", CX + orbit + Worlds.PLANET_RADIUS + 100, CY, 0, 0),
            tuning);
    for (int i = 0; i < steps(SECONDS); i++) {
      Worlds.step(moving);
    }
    double moonSpeed = 2 * Math.PI * orbit / period;
    double carried = moving.view().freeBody(0).velocityY();
    measurements.add(
        Measurement.near(
            "Sond i vila i skalet runt en måne i "
                + Measurement.number(moonSpeed)
                + " e/s: fart med månen efter en sekund",
            carried,
            "e/s",
            moonSpeed * (1 - Math.exp(-DRAG * SECONDS)),
            0.02 * moonSpeed,
            "FX_R04.30: luften följer sin kropp"));

    // A probe let go 800 e above a planet falls onto it, through air and without.
    double without = fall(tuning, null);
    double through = fall(tuning, new AtmosphereDef(400, DRAG));
    measurements.add(
        Measurement.info("Fritt fall mot en planet utan luft: fart mot ytan", without, "e/s"));
    measurements.add(
        Measurement.atMost(
            "Fritt fall genom 400 e luft, motstånd "
                + Measurement.number(DRAG)
                + "/s: fart mot ytan",
            through,
            "e/s",
            without * 0.8,
            "FX_R04.30: skalet bromsar ett fall"));
    return new SceneResult(
        "atmosfar",
        "Atmosfär",
        "FX_R04.30 som det är byggt i W8 (`docs/adr/0086`): en kropp kan ha ett skal av luft från"
            + " ytan upp till en höjd. I skalet förlorar skepp, skott, lösa föremål och last farten"
            + " mot kroppen som e^(-motstånd·t), lika mycket på varje höjd; utanför skalet bromsar"
            + " inget. Luften följer sin kropp, så det som står still i en rörlig kropps skal dras"
            + " med. Kroppen här drar inte, så att bara luften verkar; i fallet drar planeten som i"
            + " kapitel 21.",
        measurements,
        List.of());
  }

  /** The speed a probe let go 800 e above a planet has when it meets the surface. */
  private static double fall(TuningSet tuning, AtmosphereDef air) {
    double start = Worlds.PLANET_RADIUS + 800;
    Simulation sim =
        Worlds.start(
            Worlds.level()
                .body(
                    "planet",
                    CX,
                    CY,
                    Worlds.PLANET_RADIUS,
                    Worlds.PLANET_GRAVITY,
                    Worlds.PLANET_RANGE,
                    air)
                .probe("fall", CX, CY + start, 0, 0),
            tuning);
    double speed = 0;
    for (int i = 0; i < steps(60); i++) {
      FreeBodyState probe = sim.view().freeBody(0);
      if (probe.y() - CY < Worlds.PLANET_RADIUS + Worlds.PROBE_RADIUS + 2) {
        break;
      }
      speed = speedOf(probe);
      Worlds.step(sim);
    }
    return speed;
  }
}
