package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.sim.api.Command;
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

  private static final Point ZERO = new Point(0, 0);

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

  /**
   * Team 1's ship takes team 0's flag at once and flies toward team 0's ship, 286 e away, and is
   * blown up after a third of a second: the dropped flag drifts on toward team 0's ship. A wall
   * stands across the field just in front of that ship, its far face 6.5 e from the ship's centre,
   * so that the flag stopped at the wall lies within touching reach of the ship through it.
   *
   * @param thickness the wall's thickness; 0 for no wall
   * @return whether team 0's ship returned its flag within twelve seconds
   */
  private static boolean returnedAcross(double thickness) {
    TestWorlds.Builder level =
        TestWorlds.level(4000, 2000)
            .modes(MatchSetup.FLAG)
            .base("bas-a", 1000, 1000, 200, 0)
            .flag("flagga-a", 1000, 1000, 6, 3, 0)
            .base("bas-b", 3500, 1000, 50, 1)
            .flag("flagga-b", 3500, 1000, 6, 3, 1)
            .spawn(1300, 1000, 180, 0)
            .spawn(1014, 1000, 0, 1);
    if (thickness > 0) {
      level.box("w", 1293.5 - thickness, 0, 1293.5, 2000);
    }
    // Two zones with a pull toward the wall's line and a drag, so that the flag comes to rest
    // against the wall's near face and team 0's ship against its far face.
    level
        .zone("hit", 1150, 900, 1293.5 - thickness, 1100, new Point(40, 0), 1, ZERO, 0, false)
        .zone("dit", 1293.5, 900, 1450, 1100, new Point(-40, 0), 1, ZERO, 0, false);
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                level.build(),
                MatchSetup.FLAG,
                TestWorlds.modernFor(120),
                TestWorlds.tuningWith(Map.of("respawn.delay", 60.0)),
                0,
                0,
                1));
    PlayerInput forward = new PlayerInput(0f, 1f, 0, Float.NaN);
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 40; t++) {
      sim.step(
          new TickInput(sim.tick(), List.of(PlayerInput.NONE, forward), List.of()), events::add);
    }
    double x1 = sim.view().ship(1).x();
    sim.step(
        new TickInput(
            sim.tick(),
            List.of(PlayerInput.NONE, PlayerInput.NONE),
            List.of(new Command.Explode(x1 - 3, 1000, 20_000, 30))),
        events::add);
    assertEquals(
        1,
        events.stream()
            .filter(e -> e instanceof SimEvent.ObjectDropped d && d.id().equals("flagga-a"))
            .count(),
        "ship 1 dropped team 0's flag");
    for (int t = 0; t < 12 * 120; t++) {
      sim.step(
          new TickInput(sim.tick(), List.of(PlayerInput.NONE, PlayerInput.NONE), List.of()),
          events::add);
    }
    return events.stream()
        .anyMatch(e -> e instanceof SimEvent.FlagReturned r && r.id().equals("flagga-a"));
  }

  @Test
  @Krav("FX_R04.18")
  void aShipDoesNotReturnItsOwnDroppedFlagThroughAWall() {
    // The W8 gate's requirements audit, round 2, N5: docs/adr/0090 says the clear line holds for
    // returning one's own dropped flag too.
    assertEquals(true, returnedAcross(0), "with no wall, the flag drifts to the ship: returned");
    for (double thickness : new double[] {0.1, 1}) {
      assertEquals(
          false, returnedAcross(thickness), "not through a wall " + thickness + " e thick");
    }
  }
}
