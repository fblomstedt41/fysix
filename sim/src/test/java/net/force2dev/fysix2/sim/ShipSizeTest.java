package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** A ship's size decides where it is hit (FX_R03.03). */
class ShipSizeTest {

  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);

  /** The hits a target of a class takes from one shot that passes 12 e from its centre. */
  private static long hitsOn(ShipDef target) {
    // The shooter fires east along y = 10 000; the target stands 300 e ahead and 12 e above.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 10_000, 0)
            .spawn(10_300, 10_012, 90)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.match(level, TestWorlds.modern(), TestWorlds.fighter(), target));
    List<SimEvent> events = TestWorlds.runAll(sim, 1, List.of(FIRE, PlayerInput.NONE));
    events.addAll(TestWorlds.runAll(sim, 240, List.of(PlayerInput.NONE, PlayerInput.NONE)));
    assertEquals(
        1, events.stream().filter(SimEvent.Fired.class::isInstance).count(), "one shot fired");
    return events.stream().filter(e -> e instanceof SimEvent.Damaged d && d.slot() == 1).count();
  }

  @Test
  @Krav("FX_R03.03")
  void aShotThatPassesASmallShipHitsALargeOneInTheSamePlace() {
    // The cannon's shot has a radius of 1.5: it misses a fighter of radius 6 by 4.5 e, and strikes
    // a ship of radius 20 well inside its circle.
    assertEquals(0, hitsOn(TestWorlds.fighter()), "the small ship is missed");
    ShipDef large = TestWorlds.shipClass("large", 20, 10, 2200, 300);
    assertEquals(1, hitsOn(large), "the large ship is hit");
    assertTrue(large.radius() > 12 + 1.5 && TestWorlds.fighter().radius() < 12 - 1.5);
  }
}
