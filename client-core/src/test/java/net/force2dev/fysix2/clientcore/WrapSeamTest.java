package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import org.junit.jupiter.api.Test;

/**
 * Where a level's edge wraps, as on Brunnen, a faint broken line marks the seam where the world
 * goes round, so that the player sees the edge: W5's open point, closed in release 1.0
 * (docs/release/1.0/stream-f.md). FX_R07.05 asks for the wrapping edge, not for its seam, so the
 * test is not marked with it.
 */
class WrapSeamTest {

  /** A small open level of the given edge, smaller than the view, so that its whole edge shows. */
  private static LevelDef level(String edge) {
    String json =
        """
        { "formatVersion" : 6, "name" : "Sömmen", "width" : 1600, "height" : 1000,
          "walls" : [ ], "bodies" : [ ], "freeBodies" : [ ],
          "spawns" : [ { "x" : 700, "y" : 500, "headingDegrees" : 0 },
            { "x" : 900, "y" : 500, "headingDegrees" : 180 } ],
          "uniformGravity" : { "x" : 0, "y" : 0 }, "deadlyWalls" : false,
          "description" : "Ett prov", "builder" : "Provet", "edge" : "EDGE", "drag" : 0,
          "fuel" : "plenty", "modes" : [ "duel" ], "gravityRole" : "none",
          "minView" : 2400, "maxView" : 2400, "gravityPoints" : [ ], "pads" : [ ],
          "zones" : [ ], "gates" : [ ], "turrets" : [ ], "pickups" : [ ], "containers" : [ ],
          "mines" : [ ], "enemies" : [ ], "paths" : [ ], "waves" : [ ] }
        """
            .replace("EDGE", edge);
    return Formats.readLevel(
        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), "sommen.json");
  }

  /** The faint straight dashes of a scene: open lines of two points in the colour of the solid. */
  private static List<DrawList.Polyline> dashes(GamePane pane) {
    List<DrawList.Polyline> found = new ArrayList<>();
    for (DrawList.Shape shape : pane.scene().shapes()) {
      if (shape instanceof DrawList.Polyline line
          && !line.closed()
          && line.size() == 2
          && line.colour() == Palette.SOLID
          && line.strength() < 0.5f
          && (line.x(0) == line.x(1) || line.y(0) == line.y(1))) {
        found.add(line);
      }
    }
    return found;
  }

  private static GamePane pane(String edge) {
    GameViewTest.Duel duel =
        new GameViewTest.Duel(level(edge), "modern", 2, InputMapperTest.shipped());
    duel.frames(2);
    List<GamePane> panes = duel.panes();
    assertEquals(1, panes.size(), "one shared pane");
    return panes.get(0);
  }

  @Test
  void aWrappingEdgeIsDrawnAsAFaintBrokenLineRoundTheField() {
    List<DrawList.Polyline> seam = dashes(pane(LevelDef.EDGE_WRAP));
    // Up and down the two sides, along the top and the bottom: two places each way.
    TreeSet<Float> xs = new TreeSet<>();
    TreeSet<Float> ys = new TreeSet<>();
    int upright = 0;
    int level = 0;
    for (DrawList.Polyline dash : seam) {
      if (dash.x(0) == dash.x(1)) {
        xs.add(dash.x(0));
        upright++;
      } else {
        ys.add(dash.y(0));
        level++;
      }
    }
    assertEquals(2, xs.size(), "the two sides: " + xs);
    assertEquals(2, ys.size(), "the top and the bottom: " + ys);
    // They frame the field: 1600 by 1000, the same scale both ways.
    double wide = xs.last() - xs.first();
    double high = ys.last() - ys.first();
    assertEquals(1.6, wide / high, 0.01, "the field's shape: " + wide + " by " + high);
    // Broken: many short dashes a side, with gaps as long as they are.
    assertTrue(upright >= 2 * 8 && level >= 2 * 8, "dashes: " + upright + " and " + level);
    float length = 0;
    for (DrawList.Polyline dash : seam) {
      length += Math.abs(dash.x(1) - dash.x(0)) + Math.abs(dash.y(1) - dash.y(0));
    }
    double drawn = length / (2 * wide + 2 * high);
    assertTrue(drawn > 0.4 && drawn < 0.6, "half the edge drawn: " + drawn);
    assertTrue(seam.stream().allMatch(d -> d.strength() < 0.3f), "faint");
  }

  @Test
  void aWallOrASoftEdgeHasNoSeam() {
    assertEquals(List.of(), dashes(pane(LevelDef.EDGE_WALL)));
    assertEquals(List.of(), dashes(pane(LevelDef.EDGE_SOFT)));
  }
}
