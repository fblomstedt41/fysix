package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A ship takes a flag or a crystal by touching it, and only with no wall between them (flight-lab
 * judge W8, N6; docs/adr/0090).
 */
class TakingObjectsTest {

  /**
   * A level with no pull: a ship's centre 6.5 e left of a wall's near face, an object 5.5 e right
   * of its far face, so that the two are within touching reach through a wall up to 3 e thick.
   *
   * @param thickness the wall's thickness; 0 for no wall
   */
  private static LevelDef across(double thickness, String mode) {
    double objectX = 2000 + thickness + 5.5;
    TestWorlds.Builder level =
        TestWorlds.level(4000, 4000)
            .modes(mode)
            .spawn(1993.5, 2000, 90)
            .spawn(3500, 300, 0)
            .base("b0", 300, 300, 150, 0);
    if (thickness > 0) {
      level.box("w", 2000, 1000, 2000 + thickness, 3000);
    }
    if (MatchSetup.FLAG.equals(mode)) {
      // Team 1's flag stands in its base, beyond the wall.
      level
          .base("b1", objectX, 2000, 5, 1)
          .flag("f0", 300, 300, 5, 4, 0)
          .flag("f1", objectX, 2000, 5, 4, 1);
    } else {
      level.base("b1", 3700, 3700, 150, 1).crystal("k", objectX, 2000, 5, 2);
    }
    return level.build();
  }

  /** The objects ship 0 takes in a second at rest. */
  private static List<String> taken(LevelDef level, String mode) {
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                level, mode, TestWorlds.modernFor(60), TestWorlds.tuning(), 0, 0, 1));
    List<String> taken = new ArrayList<>();
    for (int t = 0; t < 120; t++) {
      sim.step(
          new TickInput(sim.tick(), List.of(PlayerInput.NONE, PlayerInput.NONE), List.of()),
          e -> {
            if (e instanceof SimEvent.ObjectTaken o && o.slot() == 0) {
              taken.add(o.id());
            }
          });
    }
    return taken;
  }

  @Test
  @Krav("FX_R04.18")
  void aCrystalOrAFlagBeyondAWallIsNotTakenThroughIt() {
    for (String mode : List.of(MatchSetup.COLLECT, MatchSetup.FLAG)) {
      String object = MatchSetup.FLAG.equals(mode) ? "f1" : "k";
      assertEquals(List.of(object), taken(across(0, mode), mode), mode + ": in reach, taken");
      // The judge took a crystal through walls 1 e and 3 e thick, and not through 5 e.
      for (double thickness : new double[] {0.1, 1, 3}) {
        assertEquals(
            List.of(),
            taken(across(thickness, mode), mode),
            mode + ": not through a wall " + thickness + " e thick");
      }
    }
  }
}
