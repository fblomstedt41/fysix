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
    assertEquals(2500.0, waves.get(0).impulse());
    assertEquals(250.0, waves.get(0).reach());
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
    // Near the centre the push is about 2500 over 11, some 230 e/s; the damage at most 2500 times
    // 0.012, 30.
    assertTrue(push > 150, "thrown away: " + push);
    assertTrue(hurt > 0 && hurt <= 30, "hurt a little: " + hurt);
  }

  @Test
  @Krav("FX_R06.04.07")
  void aBombThatGoesOffOnItsFuseLeavesItsThrowerAlone() {
    // The fuse burns two seconds at 150 e/s: the blast is some 300 e away, beyond its reach of 250.
    Simulation sim =
        duel(
            TestWorlds.level(100_000, 100_000)
                .spawn(10_000, 10_000, 0)
                .spawn(60_000, 60_000, 0)
                .build());
    List<SimEvent> events =
        new ArrayList<>(TestWorlds.runAll(sim, 1, List.of(BOMB, PlayerInput.NONE)));
    double before = sim.view().ship(0).velocityX();
    for (int t = 0; t < 240 + 5; t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(PlayerInput.NONE, PlayerInput.NONE)));
    }
    assertEquals(1, events.stream().filter(SimEvent.Exploded.class::isInstance).count());
    assertEquals(before, sim.view().ship(0).velocityX(), 1e-9, "not thrown by its own bomb");
    assertTrue(
        events.stream().noneMatch(e -> e instanceof SimEvent.Damaged d && d.slot() == 0),
        "nor hurt");
  }
}
