package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.internal.ClientTuning;
import net.force2dev.fysix2.clientcore.internal.Particles;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WaveState;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class ParticlesTest {

  private static final ClientTuning TUNING = ClientFixtures.clientTuning();

  /** A ship at full throttle pointing right, moving up at 300 e/s. */
  private static ShipState thrusting() {
    return new ShipState(99_000, 50_000, 0, 300, 0, 0, 1.0, 6);
  }

  @Test
  @Krav("FX_R05.06")
  void exhaustIsBornWithTheShipsVelocityPlusItsOwnBackward() {
    Particles particles = new Particles(1000, 3);
    particles.emitExhaust(thrusting(), 0.5, TUNING);
    assertEquals(120, particles.count(), "240 per second for half a second");
    for (int i = 0; i < particles.count(); i++) {
      // Backward is left for a ship pointing right: 220 e/s give or take 30 %, within 12 degrees.
      assertTrue(
          particles.velocityX(i) < -140 && particles.velocityX(i) > -290,
          "vx " + particles.velocityX(i));
      double sideways = particles.velocityY(i) - 300;
      assertTrue(
          Math.abs(sideways) < 290 * Math.sin(Math.toRadians(12.5)),
          "vy " + particles.velocityY(i));
      assertEquals(99_000 - 6, particles.x(i), 1e-9, "born at the nozzle behind the ship");
    }
  }

  @Test
  @Krav("FX_R05.06")
  void noThrottleNoExhaustAndHalfThrottleHalfAsMuch() {
    Particles none = new Particles(1000, 3);
    none.emitExhaust(new ShipState(0, 0, 0, 0, 0, 0, 0.0, 6), 1.0, TUNING);
    assertEquals(0, none.count());
    Particles half = new Particles(1000, 3);
    half.emitExhaust(new ShipState(0, 0, 0, 0, 0, 0, 0.5, 6), 1.0, TUNING);
    assertEquals(120, half.count());
  }

  @Test
  void sideThrustersBlowOutOfTheSideAwayFromTheirPushInProportionToTheirForce() {
    Particles left = new Particles(1000, 3);
    // Pointing right, moving up at 300 e/s, pushed to its left, up, by half the engine's force.
    ShipState ship = new ShipState(99_000, 50_000, 0, 300, 0, 0, 0, 6, false, 0.5);
    left.emitSideExhaust(ship, 1.0, 0.5, TUNING, Palette.YELLOW);
    assertEquals(60, left.count(), "half the engine's 240 a second for half a second");
    for (int i = 0; i < left.count(); i++) {
      assertEquals(50_000 - 6, left.y(i), 1e-9, "born at the right side");
      assertEquals(99_000, left.x(i), 1e-9);
      double down = left.velocityY(i) - 300;
      assertTrue(down < -140 && down > -290, "blown out to the right: " + down);
    }
    Particles right = new Particles(1000, 3);
    right.emitSideExhaust(
        new ShipState(99_000, 50_000, 0, 0, 0, 0, 0, 6, false, -0.5),
        1.0,
        0.5,
        TUNING,
        Palette.YELLOW);
    assertTrue(right.y(0) > 50_000, "pushed to the right, it blows out of the left side");
    Particles none = new Particles(1000, 3);
    none.emitSideExhaust(new ShipState(0, 0, 0, 0, 0, 0, 1, 6), 1.0, 1.0, TUNING, Palette.YELLOW);
    assertEquals(0, none.count(), "thrusters that do not push blow nothing");
  }

  @Test
  @Krav({"FX_R05.06", "FX_R05.02"})
  void exhaustMovesFreelyAndFallsInTheGravityField() {
    Simulation sim = ClientFixtures.simulation();
    Particles particles = new Particles(1000, 3);
    // The planet is 1000 e straight below the ship: the pull there is 80 * 0.3² = 7.2 e/s².
    particles.emitExhaust(new ShipState(99_000, 50_000, 0, 0, 0, 0, 1.0, 6), 1.0 / 240, TUNING);
    assertEquals(1, particles.count());
    double vyBefore = particles.velocityY(0);
    double xBefore = particles.x(0);
    particles.update(sim.view(), 0.1, TUNING);
    assertEquals(-0.72, particles.velocityY(0) - vyBefore, 0.01, "a tenth of a second of gravity");
    assertEquals(particles.velocityX(0) * 0.1, particles.x(0) - xBefore, 1e-9);
  }

  @Test
  @Krav({"FX_R05.02", "FX_R05.06", "FX_R05.08"})
  void aParticleInAWavesFrontAndInAnotherShipsJetMovesByGravityAlone() {
    // The ship's engine as strong as the jet's reference force: its jet reaches 60 e behind the
    // nozzle. An explosion 100 e below a point 40 e behind the ship: once its front has spread to
    // that point, the point lies both in the front and in the jet, and out of the ship's wake.
    Simulation sim =
        Simulations.create(
            ClientFixtures.simulationLevel(),
            ClientFixtures.tuning().with("ship.thrustAccel", 2200.0),
            1);
    PlayerInput thrust = new PlayerInput(0f, 1f, 0, Float.NaN);
    ShipState start = sim.view().ship(0);
    sim.step(
        new TickInput(
            sim.tick(),
            List.of(thrust),
            List.of(new Command.Explode(start.x() - 40, start.y() - 100, 4000, 1000))),
        e -> {});
    while (sim.view().wave(0).radius() < 100) {
      sim.step(new TickInput(sim.tick(), List.of(thrust), List.of()), e -> {});
    }
    ShipState ship = sim.view().ship(0);
    WaveState wave = sim.view().wave(0);
    assertTrue(ship.thrust() > 0, "the engine burns");
    // The point behind the ship nearest the front.
    double best = Double.MAX_VALUE;
    double px = 0;
    double py = 0;
    for (double d = 30; d <= 55; d += 0.25) {
      double x = ship.x() - d * Math.cos(ship.heading());
      double y = ship.y() - d * Math.sin(ship.heading());
      double off = Math.abs(Math.hypot(x - wave.x(), y - wave.y()) - wave.radius());
      if (off < best) {
        best = off;
        px = x;
        py = y;
      }
    }
    assertTrue(best < wave.frontWidth() / 4, "in the front: " + best);
    double fromShip = Math.hypot(px - ship.x(), py - ship.y());
    assertTrue(fromShip > 4 * ship.radius() && fromShip - ship.radius() < 60, "in the jet");
    Particles particles = new Particles(1000, 3);
    particles.emitSmoke(px, py, 1, 0, 10);
    double seconds = 1.0 / 120;
    particles.update(sim.view(), seconds, TUNING);
    Vec2 gravity = sim.view().gravityAt(px, py);
    double vx = gravity.x() * TUNING.exhaustGravityFactor() * seconds;
    double vy = gravity.y() * TUNING.exhaustGravityFactor() * seconds;
    assertEquals(vx, particles.velocityX(0), 1e-9, "not pushed across");
    assertEquals(vy, particles.velocityY(0), 1e-9, "not pushed along");
    assertEquals(px + vx * seconds, particles.x(0), 1e-9);
    assertEquals(py + vy * seconds, particles.y(0), 1e-9);
  }

  @Test
  @Krav("FX_R04.15")
  void aParticleFasterThanTheSoftCapKeepsItsSpeedInOpenSpace() {
    Simulation sim = ClientFixtures.simulation();
    // Far from the level's planet: no pull, so nothing but a soft cap could slow it.
    double px = 20_000;
    double py = 20_000;
    Vec2 pull = sim.view().gravityAt(px, py);
    assertEquals(0, Math.hypot(pull.x(), pull.y()), 1e-12, "open space");
    assertTrue(700 > ClientFixtures.tuning().value("speed.softCap"), "over the soft cap");
    Particles particles = new Particles(1000, 3);
    particles.emitRing(px, py, 1, 700, 10);
    for (int step = 0; step < 30; step++) {
      particles.update(sim.view(), 0.1, TUNING);
    }
    assertEquals(1, particles.count());
    assertEquals(
        700,
        Math.hypot(particles.velocityX(0), particles.velocityY(0)),
        1e-9,
        "level C has no soft cap");
    assertEquals(px + 700 * 3, particles.x(0), 1e-6);
  }

  @Test
  @Krav("FX_R14.07")
  void exhaustGoesFromWhiteYellowOverRedToGreyAndFadesAway() {
    // White-hot at the nozzle, then yellow, red, and grey: white drawn faint (docs/adr/0100).
    assertEquals(Palette.WHITE, Particles.colourAt(0.0));
    assertEquals(Palette.YELLOW, Particles.colourAt(0.15));
    assertEquals(Palette.RED, Particles.colourAt(0.4));
    assertEquals(Palette.WHITE, Particles.colourAt(0.8));
    assertTrue(Particles.greyAt(0.8) && !Particles.greyAt(0.0));
    assertEquals(1.0f, Particles.strengthAt(0.0), 0f);
    assertEquals(
        0.2f * Palette.GREY, Particles.strengthAt(0.8), 1e-6f, "grey is white drawn faint");
    assertTrue(Particles.strengthAt(0.5) < Particles.strengthAt(0.2));
    assertEquals(0.0f, Particles.strengthAt(1.0), 0f);
  }

  @Test
  @Krav("FX_R14.07")
  void aParticleIsGoneWhenItsLifeIsOver() {
    Simulation sim = ClientFixtures.simulation();
    Particles particles = new Particles(1000, 3);
    particles.emitExhaust(thrusting(), 0.25, TUNING);
    assertTrue(particles.count() > 0);
    // Lives are 0.36 to 0.84 s: after one second none is left.
    for (int i = 0; i < 10; i++) {
      particles.update(sim.view(), 0.1, TUNING);
    }
    assertEquals(0, particles.count());
  }

  @Test
  void whenTheStoreIsFullTheOldestGivesWay() {
    Simulation sim = ClientFixtures.simulation();
    Particles particles = new Particles(50, 3);
    particles.emitExhaust(thrusting(), 0.2, TUNING);
    assertEquals(48, particles.count());
    particles.update(sim.view(), 0.2, TUNING);
    particles.emitExhaust(thrusting(), 0.2, TUNING);
    assertEquals(50, particles.count());
    int fresh = 0;
    for (int i = 0; i < particles.count(); i++) {
      fresh += particles.ageFraction(i) == 0 ? 1 : 0;
    }
    assertEquals(48, fresh, "the newcomers are all there; the oldest made room");
  }

  @Test
  @Krav("FX_R05.15")
  void particlesLeaveTheSimulationUntouched() {
    Simulation with = ClientFixtures.simulation();
    Simulation without = ClientFixtures.simulation();
    Particles particles = new Particles(20_000, 3);
    for (int i = 0; i < 240; i++) {
      ClientFixtures.step(
          with, 1, new net.force2dev.fysix2.sim.api.PlayerInput(0.3f, 1f, 0, Float.NaN));
      ClientFixtures.step(
          without, 1, new net.force2dev.fysix2.sim.api.PlayerInput(0.3f, 1f, 0, Float.NaN));
      particles.emitExhaust(with.view().ship(0), 1.0 / 120, TUNING);
      particles.update(with.view(), 1.0 / 120, TUNING);
    }
    assertTrue(particles.count() > 50);
    assertEquals(without.stateHash(), with.stateHash());
  }

  @Test
  @Krav("FX_R05.14")
  void whenTheStoreIsFullTheOldestParticleGivesWayNotTheOneNearestItsEnd() {
    // Far from any body, so nothing moves the particles apart from their own still start.
    Simulation sim = ClientFixtures.simulation();
    Particles particles = new Particles(2, 1);
    ClientTuning tuning = ClientFixtures.clientTuning();
    particles.emitBurst(30_000, 30_000, 0, 0, 1, 0, 10);
    particles.update(sim.view(), 2, tuning);
    particles.emitBurst(31_000, 30_000, 0, 0, 1, 0, 1);
    particles.update(sim.view(), 0.5, tuning);
    // The first is the oldest, 2.5 s of 10; the second the nearest its end, 0.5 s of 1.
    particles.emitBurst(32_000, 30_000, 0, 0, 1, 0, 1);
    assertEquals(2, particles.count());
    for (int i = 0; i < particles.count(); i++) {
      assertTrue(particles.x(i) > 30_500, "the oldest, at 30 000, gave way: " + particles.x(i));
    }
  }
}
