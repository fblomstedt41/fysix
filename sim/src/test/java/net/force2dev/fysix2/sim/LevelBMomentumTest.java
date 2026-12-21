package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Missiles and shrapnel, the level B objects besides the cannon's shots, pass their momentum on to
 * the ship they hit (FX_R05.03): its velocity changes by the hit's mass over the ship's times their
 * difference in velocity.
 */
class LevelBMomentumTest {

  private static final PlayerInput IDLE = PlayerInput.NONE;

  /** The shrapnel as it ships. */
  private static final WeaponDef SHRAPNEL =
      new WeaponDef(FormatVersion.WEAPON, "shrapnel", 300, 1, 0.02, 1, 4, 0.0005, 1.5, 1, 0, 0, 64);

  /** A fighter that carries the cannon and six missiles. */
  private static ShipDef withMissiles() {
    ShipDef f = TestWorlds.fighter();
    return new ShipDef(
        f.formatVersion(),
        f.id(),
        f.shape(),
        f.radius(),
        f.mass(),
        f.engineForce(),
        f.turnRate(),
        f.hull(),
        f.shield(),
        f.shieldDelay(),
        f.shieldRate(),
        f.energy(),
        f.energyRate(),
        f.fuel(),
        f.fuelMass(),
        List.of("cannon", "missile"),
        f.equipment(),
        Map.of("missile", 6));
  }

  private static Simulation sim(LevelDef level, ShipDef first) {
    return Simulations.create(
        new MatchSetup(
            level,
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon(), TestWorlds.missile(), SHRAPNEL),
            List.of(new Pilot(first, 0, 3), new Pilot(TestWorlds.fighter(), 1, 3)),
            0L));
  }

  /** The shots in flight, by their velocities. */
  private static List<ShotState> shots(Simulation sim) {
    List<ShotState> all = new ArrayList<>();
    for (int s = 0; s < sim.view().shotCount(); s++) {
      all.add(sim.view().shot(s));
    }
    return all;
  }

  /**
   * Steps until the second ship is hurt, and returns the change of its velocity in that step less
   * what the shots that ended on it in that step should have given it, one after the other: each
   * its mass over the ship's mass times its velocity less the ship's. Fails if none hits.
   */
  private static double[] unexplainedPush(Simulation sim, int most) {
    for (int t = 0; t < most; t++) {
      List<ShotState> before = shots(sim);
      ShipState target = sim.view().ship(1);
      double mass = sim.view().status(1).mass();
      List<SimEvent> events = TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE));
      boolean hurt =
          events.stream().anyMatch(e -> e instanceof SimEvent.Damaged d && d.slot() == 1);
      if (!hurt) {
        continue;
      }
      List<ShotState> after = shots(sim);
      double vx = target.velocityX();
      double vy = target.velocityY();
      int ended = 0;
      for (ShotState shot : before) {
        boolean flies =
            after.stream()
                .anyMatch(
                    s ->
                        s.velocityX() == shot.velocityX()
                            && s.velocityY() == shot.velocityY()
                            && s.weaponId().equals(shot.weaponId()));
        if (!flies) {
          double share = weight(shot.weaponId()) / mass;
          vx += share * (shot.velocityX() - vx);
          vy += share * (shot.velocityY() - vy);
          ended++;
        }
      }
      assertTrue(ended > 0, "a shot ended on it");
      ShipState pushed = sim.view().ship(1);
      assertTrue(
          Math.hypot(
                  pushed.velocityX() - target.velocityX(), pushed.velocityY() - target.velocityY())
              > 0.1,
          "it was pushed: " + pushed);
      return new double[] {pushed.velocityX() - vx, pushed.velocityY() - vy};
    }
    throw new AssertionError("no hit in " + most + " steps");
  }

  private static double weight(String weapon) {
    return switch (weapon) {
      case "missile" -> TestWorlds.missile().shotMass();
      case "shrapnel" -> SHRAPNEL.shotMass();
      default -> TestWorlds.cannon().shotMass();
    };
  }

  @Test
  @Krav("FX_R05.03")
  void aMissilePassesItsMomentumToTheShipItHits() {
    // The target 300 e straight ahead, at rest: the missile flies straight at it.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(10_300, 50_000, 180)
            .build();
    Simulation sim = sim(level, withMissiles());
    TestWorlds.runAll(
        sim, 1, List.of(new PlayerInput(0f, 0f, PlayerInput.BUTTON_SECONDARY, Float.NaN), IDLE));
    assertEquals("missile", sim.view().shot(0).weaponId());
    double[] left = unexplainedPush(sim, 240);
    assertEquals(0, left[0], 1e-9);
    assertEquals(0, left[1], 1e-9);
    // 0.4 of mass at 300 e/s against a fighter of about 11.
    assertTrue(sim.view().ship(1).velocityX() > 10, "pushed: " + sim.view().ship(1));
  }

  @Test
  @Krav("FX_R05.03")
  void shrapnelPassesItsMomentumToTheShipItHits() {
    // A rock of mass 40 broken by a wave beside it throws 40 pieces of shrapnel, one of them along
    // x, at a ship 350 e away: beyond the rock's own wave of 300 e, within the shrapnel's 450 e.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 10_000, 0)
            .spawn(30_350, 30_000, 180)
            .free(new FreeBodyDef("rock", 30_000, 30_000, 0, 0, 8, 40, 5, List.of()))
            .build();
    Simulation sim = sim(level, TestWorlds.fighter());
    sim.step(
        new TickInput(
            sim.tick(),
            List.of(IDLE, IDLE),
            List.of(new Command.Explode(30_000 - 3, 30_000, 1000, 20))),
        e -> {});
    assertEquals(0, sim.view().freeBodyCount(), "the rock broke");
    assertTrue(shots(sim).stream().allMatch(s -> s.weaponId().equals("shrapnel")));
    double[] left = unexplainedPush(sim, 240);
    assertEquals(0, left[0], 1e-9);
    assertEquals(0, left[1], 1e-9);
  }
}
