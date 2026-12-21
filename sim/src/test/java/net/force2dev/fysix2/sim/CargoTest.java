package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Cargo (FX_R07.03.12): a body with a mass and a fragility, hurt by its knocks as a ship is, times
 * its fragility; when its hull is used up it breaks, and it is put back where it started
 * (FX_R07.13).
 */
class CargoTest {

  private static FreeBodyState find(Simulation sim, String id) {
    for (int i = 0; i < sim.view().freeBodyCount(); i++) {
      if (sim.view().freeBody(i).id().equals(id)) {
        return sim.view().freeBody(i);
      }
    }
    return null;
  }

  @Test
  @Krav({"FX_R07.03.12", "FX_R07.13"})
  void aCargoIsHurtByItsKnocksTimesItsFragilityAndPutBackWhenItBreaks() {
    // Two cargo dropped 100 e under 200 e/s² land at 200 e/s, 120 over the threshold of
    // 80, which hurts a ship's hull by 120 × 0.5 = 60.
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                TestWorlds.level(4000, 4000)
                    .uniformGravity(0, -200)
                    .box("golv", 0, 0, 4000, 40)
                    .cargo("vanlig", 1200, 196, 6, 5, 1)
                    .cargo("seg", 1000, 146, 6, 5, 0)
                    .cargo("skör", 1400, 146, 6, 5, 2)
                    .spawn(3000, 47, 90)
                    .spawn(3500, 47, 90)
                    .build(),
                TestWorlds.modern(),
                TestWorlds.fighter(),
                TestWorlds.fighter()));
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 180; t++) {
      sim.step(
          new TickInput(sim.tick(), List.of(PlayerInput.NONE, PlayerInput.NONE), List.of()),
          events::add);
    }
    assertEquals(100, find(sim, "seg").hull(), "fragility 0: nothing hurts it");
    double ordinary = find(sim, "vanlig").hull();
    // Dropped from 150 e, at √(2 × 200 × 150) = 245 e/s, 165 over the threshold, alone in its
    // step: hurt by 165 × 0.5 = 82.5, its own and no other's.
    assertEquals(100 - 82.5, ordinary, 1, "fragility 1: hurt as a ship's hull is");
    assertTrue(
        events.stream()
            .anyMatch(e -> e instanceof SimEvent.ObjectDestroyed d && d.id().equals("skör")),
        "fragility 2: 120 of a hull of 100, broken");
    assertTrue(
        events.stream().noneMatch(e -> e instanceof SimEvent.Exploded),
        "a cargo breaks; it does not explode");
    assertTrue(
        events.stream().anyMatch(e -> e instanceof SimEvent.ObjectReset r && r.id().equals("skör")),
        "a cargo is always put back");
    assertEquals(5, find(sim, "vanlig").mass(), "its mass is its own");
  }
}
