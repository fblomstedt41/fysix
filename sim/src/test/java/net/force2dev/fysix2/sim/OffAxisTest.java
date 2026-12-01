package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * W4's pushes in other directions than along the x axis, which the first tests used: the
 * requirements review at the W4 gate planted faults that kept only the x part
 * (docs/waves/W4/krav.md, S1–S5).
 */
class OffAxisTest {

  private static final double FIGHTER = 10 + 100 * 0.01;
  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);
  private static final List<PlayerInput> IDLE2 = List.of(PlayerInput.NONE, PlayerInput.NONE);

  @Test
  @Krav({"FX_R05.04", "FX_R05.03", "FX_R01.03"})
  void recoilAndAHitsPushFollowTheShotUpwardToo() {
    // The shooter points up at a target 300 e above it.
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                TestWorlds.level(100_000, 100_000)
                    .spawn(10_000, 10_000, 90)
                    .spawn(10_000, 10_300, 270)
                    .build(),
                TestWorlds.modern(),
                TestWorlds.fighter(),
                TestWorlds.fighter()));
    double shot = TestWorlds.cannon().shotMass();
    TestWorlds.runAll(sim, 1, List.of(FIRE, PlayerInput.NONE));
    assertEquals(-shot * 600 / FIGHTER, sim.view().ship(0).velocityY(), 1e-9, "recoil, down");
    assertEquals(0, sim.view().ship(0).velocityX(), 1e-9, "none across");
    for (int t = 0; t < 120 && sim.view().ship(1).velocityY() == 0; t++) {
      TestWorlds.runAll(sim, 1, IDLE2);
    }
    assertEquals(shot * 600 / FIGHTER, sim.view().ship(1).velocityY(), 1e-9, "pushed up");
    assertEquals(0, sim.view().ship(1).velocityX(), 1e-9, "not across");
  }

  @Test
  @Krav("FX_R05.05")
  void theJetPushesStraightBackWhateverWayTheShipPoints() {
    // Pointing up: the jet points down, and a stone 30 e under the nozzle is pushed down.
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                TestWorlds.level(100_000, 100_000)
                    .spawn(10_000, 10_000, 90)
                    .free("stone", 10_000, 9994 - 30, 0, 0, 3, 10)
                    .build(),
                TestWorlds.modern(),
                TestWorlds.fighter()));
    TestWorlds.runAll(sim, 1, List.of(TestWorlds.thrust()));
    assertTrue(sim.view().freeBody(0).velocityY() < -1, "pushed down");
    assertEquals(0, sim.view().freeBody(0).velocityX(), 1e-6, "not across");
  }

  @Test
  @Krav({"FX_R01.03", "FX_R05.13"})
  void aLooseCollisionAtAnAngleKeepsMomentumInBothDirections() {
    // A stone flies up and right into a stone at rest, off centre.
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                TestWorlds.level(100_000, 100_000)
                    .spawn(1_000, 1_000, 0)
                    .free("a", 30_000, 30_000, 120, 90, 5, 10)
                    .free("b", 30_100, 30_080, 0, 0, 8, 30)
                    .build(),
                TestWorlds.modern(),
                TestWorlds.fighter()));
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 240; t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(PlayerInput.NONE)));
    }
    assertTrue(events.stream().anyMatch(SimEvent.Collided.class::isInstance), "they met");
    var a = sim.view().freeBody(0);
    var b = sim.view().freeBody(1);
    assertEquals(10 * 120, 10 * a.velocityX() + 30 * b.velocityX(), 1e-6, "along x");
    assertEquals(10 * 90, 10 * a.velocityY() + 30 * b.velocityY(), 1e-6, "along y");
    assertTrue(Math.abs(b.velocityY()) > 1, "the struck stone moves up too");
  }

  @Test
  @Krav({"FX_R14.05", "FX_R07.03.04", "FX_R14.13"})
  void aHeavierAsteroidExplodesInALargerWaveWithMoreShrapnel() {
    WeaponDef shrapnel =
        new WeaponDef(
            FormatVersion.WEAPON, "shrapnel", 300, 1, 0.02, 1, 4, 0.0005, 1.5, 1, 0, 0, 64);
    List<Point> rock = List.of(new Point(10, 0), new Point(0, 10), new Point(-10, 0));
    double[][] cases = {{40, 600, 40}, {60, 2000, 60}, {600, 8000, 64}};
    for (double[] c : cases) {
      Simulation sim =
          Simulations.create(
              new MatchSetup(
                  TestWorlds.level(100_000, 100_000)
                      .spawn(10_000, 10_000, 0)
                      .spawn(60_000, 60_000, 0)
                      .free(new FreeBodyDef("rock", 10_300, 10_000, 0, 0, 10, c[0], 1, rock))
                      .build(),
                  TestWorlds.tuning(),
                  TestWorlds.modern(),
                  List.of(TestWorlds.cannon(), shrapnel),
                  List.of(
                      new Pilot(TestWorlds.fighter(), 0, 3), new Pilot(TestWorlds.fighter(), 1, 3)),
                  0L));
      List<SimEvent> events =
          new ArrayList<>(TestWorlds.runAll(sim, 1, List.of(FIRE, PlayerInput.NONE)));
      for (int t = 0;
          t < 120 && events.stream().noneMatch(SimEvent.Exploded.class::isInstance);
          t++) {
        events.addAll(TestWorlds.runAll(sim, 1, IDLE2));
      }
      SimEvent.Exploded wave =
          events.stream()
              .filter(SimEvent.Exploded.class::isInstance)
              .map(SimEvent.Exploded.class::cast)
              .findFirst()
              .orElseThrow();
      assertEquals(c[1], wave.impulse(), "the wave of a rock of mass " + c[0]);
      int pieces = 0;
      for (int s = 0; s < sim.view().shotCount(); s++) {
        pieces += sim.view().shot(s).weaponId().equals("shrapnel") ? 1 : 0;
      }
      assertEquals((int) c[2], pieces, "the shrapnel of a rock of mass " + c[0]);
    }
  }
}
