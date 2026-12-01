package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The bomb: the fighter's second weapon, which explodes with a wave that pushes more than it hurts.
 */
class BombTest {

  private static final PlayerInput BOMB =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_SECONDARY, Float.NaN);

  /** A fighter with the cannon and the bomb. */
  private static ShipDef armed() {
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
        List.of("cannon", "bomb"));
  }

  private static Simulation duel(LevelDef level) {
    return Simulations.create(
        new MatchSetup(
            level,
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon(), TestWorlds.bomb()),
            List.of(new Pilot(armed(), 0, 3), new Pilot(TestWorlds.fighter(), 1, 3)),
            0L));
  }

  @Test
  @Krav("FX_R06.04.07")
  void theSecondButtonDropsABombThatExplodesWhenItsFuseRunsOut() {
    // Far from anything, the bomb flies its two seconds and goes off where it is.
    Simulation sim =
        duel(
            TestWorlds.level(100_000, 100_000)
                .spawn(10_000, 10_000, 0)
                .spawn(60_000, 60_000, 0)
                .build());
    List<SimEvent> events =
        new ArrayList<>(TestWorlds.runAll(sim, 1, List.of(BOMB, PlayerInput.NONE)));
    SimEvent.Fired fired =
        (SimEvent.Fired) events.stream().filter(e -> e instanceof SimEvent.Fired).findFirst().get();
    assertEquals("bomb", fired.weaponId());
    assertEquals(100.0 - 30 + 20.0 / 120, sim.view().status(0).energy(), 1e-9, "a bomb costs 30");
    for (int t = 0; t < 240 + 5; t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(PlayerInput.NONE, PlayerInput.NONE)));
    }
    List<SimEvent.Exploded> waves =
        events.stream()
            .filter(e -> e instanceof SimEvent.Exploded)
            .map(e -> (SimEvent.Exploded) e)
            .toList();
    assertEquals(1, waves.size(), events.toString());
    assertEquals(6000.0, waves.get(0).impulse());
    assertEquals(1200.0, waves.get(0).reach());
    // 2 s at 150 e/s from the nose, less the recoil: about 300 e in front.
    assertEquals(10_300, waves.get(0).x(), 15);
  }

  @Test
  @Krav("FX_R06.04.07")
  void aBombGoesOffWhereItHitsAndPushesMoreThanItHurts() {
    // The other fighter 100 e in front: the bomb hits it and goes off there.
    Simulation sim =
        duel(
            TestWorlds.level(100_000, 100_000)
                .spawn(10_000, 10_000, 0)
                .spawn(10_100, 10_000, 180)
                .build());
    List<SimEvent> events =
        new ArrayList<>(TestWorlds.runAll(sim, 1, List.of(BOMB, PlayerInput.NONE)));
    for (int t = 0; t < 120; t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(PlayerInput.NONE, PlayerInput.NONE)));
    }
    assertEquals(
        1,
        events.stream().filter(e -> e instanceof SimEvent.Exploded).count(),
        "went off on the hit");
    double hurt =
        events.stream()
            .filter(e -> e instanceof SimEvent.Damaged d && d.slot() == 1)
            .mapToDouble(
                e -> ((SimEvent.Damaged) e).shieldLoss() + ((SimEvent.Damaged) e).hullLoss())
            .sum();
    double push = Math.abs(sim.view().ship(1).velocityX());
    // Near the centre the push is about 6000 over 11, some 540 e/s; the damage at most 6000 times
    // 0.005, 30: a quarter of what a ship's explosion of the same impulse does.
    assertTrue(push > 300, "thrown away: " + push);
    assertTrue(hurt > 0 && hurt <= 30, "hurt a little: " + hurt);
  }
}
