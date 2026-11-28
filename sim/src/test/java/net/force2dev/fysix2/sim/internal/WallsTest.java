package net.force2dev.fysix2.sim.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.TestWorlds;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class WallsTest {

  private static Walls walls(LevelDef level) {
    return new Walls(level.walls(), level.width(), level.height());
  }

  @Test
  @Krav("FX_R04.22")
  void anEdgeJustAcrossACellBorderIsFound() {
    // Cells are 256 wide. The wall lies in the second column, starting 2 e past the border.
    LevelDef level =
        TestWorlds.level(2048, 2048).box("w", 258, 100, 300, 140).spawn(50, 50, 0).build();
    Walls walls = walls(level);
    int[] out = new int[walls.edgeCount];
    // A box in the first column that reaches 3 e into the second.
    int found = walls.query(240, 110, 259, 130, out);
    assertTrue(found > 0, "the wall across the border was not found");
    // A box that stays 10 e short of the border has no reason to find it.
    assertEquals(0, walls.query(100, 300, 246, 400, out));
  }

  @Test
  @Krav("FX_R04.22")
  void anEdgeSpanningManyCellsIsReportedOnce() {
    LevelDef level =
        TestWorlds.level(2048, 2048).box("long", 10, 500, 2000, 520).spawn(50, 50, 0).build();
    Walls walls = walls(level);
    int[] out = new int[walls.edgeCount];
    int found = walls.query(0, 0, 2048, 2048, out);
    assertEquals(4, found);
    assertEquals(
        List.of(0, 1, 2, 3), List.of(out[0], out[1], out[2], out[3]).stream().sorted().toList());
  }

  @Test
  @Krav("FX_R04.22")
  void queriesOutsideTheFieldAreClampedNotLost() {
    LevelDef level =
        TestWorlds.level(1000, 1000).box("edge", 990, 0, 1000, 1000).spawn(50, 50, 0).build();
    Walls walls = walls(level);
    int[] out = new int[walls.edgeCount];
    assertTrue(walls.query(995, 500, 5000, 600, out) > 0);
    assertTrue(walls.query(-100, -100, -50, -50, out) >= 0);
  }

  @Test
  void pointsInsideAndOutsideAPolygonAreToldApart() {
    LevelDef level =
        TestWorlds.level(1000, 1000)
            .wall("tri", 100, 100, 500, 100, 300, 400)
            .spawn(50, 50, 0)
            .build();
    Walls walls = walls(level);
    assertTrue(walls.contains(300, 200));
    assertTrue(!walls.contains(120, 300));
    assertEquals(100.0, walls.distanceToNearestEdge(300, 0), 1e-12);
  }
}
