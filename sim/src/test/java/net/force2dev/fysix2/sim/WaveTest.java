package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.WaveState;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** Shockwaves in the simulation (W4). */
class WaveTest {

  private static final double DT = 1.0 / 120;

  private static List<SimEvent> step(
      Simulation sim, List<PlayerInput> inputs, Command... commands) {
    List<SimEvent> events = new ArrayList<>();
    sim.step(new TickInput(sim.tick(), inputs, List.of(commands)), events::add);
    return events;
  }

  @Test
  @Krav("FX_R14.01")
  void aWaveIsAnEventWithCentreImpulseFrontAndReachThatGrowsUntilItIsGone() {
    LevelDef level = TestWorlds.level(20_000, 20_000).spawn(2000, 2000, 0).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    List<SimEvent> events =
        step(sim, List.of(PlayerInput.NONE), new Command.Explode(10_000, 10_000, 500, 300));
    assertEquals(List.of(new SimEvent.Exploded(0, 10_000, 10_000, 500, 800, 60, 300)), events);
    assertEquals(1, sim.view().waveCount());
    WaveState wave = sim.view().wave(0);
    assertEquals(new WaveState(10_000, 10_000, 800 * DT, 60, 300, 500, 800), wave);
    // Its front reaches 300 e and passes it by its width: (300 + 60) / 800 s, then it is gone.
    int steps = 1;
    while (sim.view().waveCount() > 0 && steps < 1000) {
      step(sim, List.of(PlayerInput.NONE));
      steps++;
    }
    assertEquals(Math.ceil((300 + 60) / (800 * DT)), steps, 1, "gone once its front has passed");
  }

  @Test
  @Krav({"FX_R14.02", "FX_R05.08"})
  void theFrontPushesEachObjectOnceHoweverLongItTakesToPass() {
    // A stone drifting outward at 10 e/s stays in the front for several steps.
    LevelDef level =
        TestWorlds.level(20_000, 20_000)
            .spawn(2000, 2000, 0)
            .free("stone", 10_400, 10_000, 10, 0, 5, 2)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    step(sim, List.of(PlayerInput.NONE), new Command.Explode(10_000, 10_000, 1000, 1000));
    TestWorlds.coast(sim, 120);
    // Pushed once: 1000 at the centre, (1 - 400/1000) of it at 400 e, over a mass of 2: 300 e/s,
    // a little less since the stone has drifted some 5 e by the time the front comes. Twice would
    // be 600.
    double pushed = sim.view().freeBody(0).velocityX() - 10;
    assertEquals(1000 * (1 - 405.0 / 1000) / 2, pushed, 1.0, "once, not once per step: " + pushed);
  }

  @Test
  @Krav({"FX_R14.02", "FX_R05.02"})
  void aWaveHurtsAShipNearItsCentreAndPushesShotsToo() {
    // A duel: a fighter 50 e from the centre is hurt, one 400 e away only pushed.
    LevelDef level =
        TestWorlds.level(20_000, 20_000)
            .spawn(10_050, 10_000, 0)
            .spawn(10_400, 10_000, 0)
            .spawn(2000, 2000, 90)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                level,
                TestWorlds.modern(),
                TestWorlds.fighter(),
                TestWorlds.fighter(),
                TestWorlds.fighter()));
    PlayerInput fire = new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);
    List<PlayerInput> idle = List.of(PlayerInput.NONE, PlayerInput.NONE, PlayerInput.NONE);
    step(sim, List.of(PlayerInput.NONE, PlayerInput.NONE, fire));
    double shotBefore = sim.view().shot(0).velocityX();
    List<SimEvent> events = step(sim, idle, new Command.Explode(10_000, 10_000, 1000, 1000));
    for (int t = 0; t < 120; t++) {
      events.addAll(step(sim, idle));
    }
    List<SimEvent.Damaged> hurt =
        events.stream()
            .filter(e -> e instanceof SimEvent.Damaged)
            .map(e -> (SimEvent.Damaged) e)
            .toList();
    assertEquals(1, hurt.size(), events.toString());
    assertEquals(0, hurt.get(0).slot());
    assertEquals(SimEvent.DamageCause.WAVE, hurt.get(0).cause());
    // Within a quarter of the reach: 1000 times 0.02, falling to nothing at 250 e.
    double damage = hurt.get(0).shieldLoss() + hurt.get(0).hullLoss();
    assertEquals(1000 * 0.02 * (1 - 50.0 / 250), damage, 1e-9);
    assertTrue(sim.view().ship(1).velocityX() > 1, "the farther ship was pushed");
    // The shot was fired straight up from (2000, 2000), far outside the reach: untouched.
    assertEquals(shotBefore, sim.view().shot(0).velocityX(), 1e-9);
  }

  @Test
  @Krav({"FX_R05.02", "FX_R14.02", "FX_R05.08"})
  void aWavePushesAShotAsIfItWeighedAtLeastTheLeastMass() {
    // A shot fired straight up, and a wave 100 e to its left: the front throws it right. The shot
    // weighs 0.05; it is pushed as if it weighed 50, the least mass (0041), so it is nudged aside
    // and not hurled, and a ship's own shots are not turned back on it.
    LevelDef level = TestWorlds.level(20_000, 20_000).spawn(10_000, 5000, 90).build();
    Simulation sim =
        Simulations.create(TestWorlds.match(level, TestWorlds.modern(), TestWorlds.fighter()));
    step(sim, List.of(new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN)));
    double x = sim.view().shot(0).x();
    double y = sim.view().shot(0).y();
    step(sim, List.of(PlayerInput.NONE), new Command.Explode(x - 100, y, 1000, 1000));
    for (int t = 0; t < 30; t++) {
      step(sim, List.of(PlayerInput.NONE));
    }
    // About 1000 times 0.87 over 50: some 17 e/s to the right, not the 17 000 its own mass would
    // give.
    double pushed =
        Math.hypot(sim.view().shot(0).velocityX(), sim.view().shot(0).velocityY() - 600);
    assertTrue(pushed > 15 && pushed < 20, "pushed by " + pushed + ": " + sim.view().shot(0));
    assertTrue(sim.view().shot(0).velocityX() > 5, "away from the centre, to the right");
  }
}
