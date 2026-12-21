package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** A level 100,000 e wide plays as one a screen wide (FX_R07.02). */
class WideLevelTest {

  /** The widest shipped level, at the far end of which the ship flies. */
  private static final String WIDE = "levels/solvinden.json";

  /** A quiet place at the far end of the wide level: out of the wind and every planet's reach. */
  private static final double FAR_X = 98_500;

  private static final double FAR_Y = 1_500;

  /** A copy of a level whose first start point is the given one, for a duel. */
  private static LevelDef from(LevelDef l, double x, double y) {
    List<SpawnDef> spawns = new ArrayList<>();
    spawns.add(new SpawnDef(x, y, 90));
    spawns.addAll(l.spawns());
    return new LevelDef(
        l.formatVersion(),
        l.name(),
        l.width(),
        l.height(),
        l.walls(),
        l.bodies(),
        l.freeBodies(),
        spawns,
        l.uniformGravity(),
        l.deadlyWalls(),
        l.description(),
        l.builder(),
        l.edge(),
        l.drag(),
        l.fuel(),
        List.of("duel"),
        l.gravityRole(),
        l.minView(),
        l.maxView(),
        l.gravityPoints(),
        l.pads(),
        l.zones(),
        List.of());
  }

  /**
   * A level about one screen across at the wide level's farthest view: 2,400 by 1,800 e, empty, and
   * otherwise as the wide one. The second ship waits in a corner the shots do not go toward.
   */
  private static LevelDef oneScreen(LevelDef like) {
    return new LevelDef(
        FormatVersion.LEVEL,
        "En skärm",
        2_400,
        1_800,
        List.of(),
        List.of(),
        List.of(),
        List.of(new SpawnDef(1_200, 900, 90), new SpawnDef(2_300, 1_700, 90)),
        new Point(0, 0),
        false,
        "",
        "",
        like.edge(),
        like.drag(),
        like.fuel(),
        List.of("duel"),
        "none",
        like.minView(),
        like.maxView(),
        List.of(),
        List.of(),
        List.of(),
        List.of());
  }

  /** What the first player does each step: gas, a turn under gas, a shot, and a glide. */
  private static PlayerInput manoeuvre(int t) {
    if (t < 120) {
      return new PlayerInput(0f, 1f, 0, Float.NaN);
    }
    if (t < 240) {
      return new PlayerInput(0.6f, 0.7f, t % 20 == 0 ? PlayerInput.BUTTON_FIRE : 0, Float.NaN);
    }
    return PlayerInput.NONE;
  }

  @Test
  @Krav("FX_R07.02")
  void aShipFliesTheSameAtTheFarEndOfTheWidestLevelAsOnALevelOneScreenWide() throws IOException {
    LevelDef wide = DuelLevelsTest.level(WIDE);
    assertTrue(wide.width() >= 100_000, "the widest level is at least 100,000 e wide");
    Simulation far =
        Simulations.create(DuelLevelsTest.setup(from(wide, FAR_X, FAR_Y), BotWorlds.modern(), 2));
    Simulation small =
        Simulations.create(DuelLevelsTest.setup(oneScreen(wide), BotWorlds.modern(), 2));
    assertEquals(0.0, far.view().gravityAt(FAR_X, FAR_Y).x(), "nothing pulls there");
    assertEquals(0.0, far.view().gravityAt(FAR_X, FAR_Y).y(), "nothing pulls there");
    for (int t = 0; t < 4 * 120; t++) {
      List<PlayerInput> inputs = List.of(manoeuvre(t), PlayerInput.NONE);
      far.step(new TickInput(far.tick(), inputs, List.of()), e -> {});
      small.step(new TickInput(small.tick(), inputs, List.of()), e -> {});
      ShipState a = far.view().ship(0);
      ShipState b = small.view().ship(0);
      String when = "after step " + t + ": " + a + " against " + b;
      assertEquals(b.x() - 1_200, a.x() - FAR_X, 1e-6, when);
      assertEquals(b.y() - 900, a.y() - FAR_Y, 1e-6, when);
      assertEquals(b.velocityX(), a.velocityX(), 1e-6, when);
      assertEquals(b.velocityY(), a.velocityY(), 1e-6, when);
      assertEquals(b.heading(), a.heading(), 1e-9, when);
      assertEquals(small.view().shotCount(), far.view().shotCount(), when);
      for (int s = 0; s < far.view().shotCount(); s++) {
        assertEquals(small.view().shot(s).x() - 1_200, far.view().shot(s).x() - FAR_X, 1e-6);
        assertEquals(small.view().shot(s).y() - 900, far.view().shot(s).y() - FAR_Y, 1e-6);
      }
      assertEquals(small.view().status(0).fuel(), far.view().status(0).fuel(), 1e-9, when);
    }
    // The ship went somewhere: the comparison was not of two ships at rest.
    ShipState moved = far.view().ship(0);
    assertTrue(StrictMath.hypot(moved.x() - FAR_X, moved.y() - FAR_Y) > 200, moved.toString());
  }
}
