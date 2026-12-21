package net.force2dev.fysix2.sim.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.TestWorlds;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class WallsTest {

  private static Walls walls(LevelDef level) {
    return new Walls(level.walls(), level.width(), level.height());
  }

  @Test
  @Krav({"FX_R04.22", "FX_R04.17"})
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
  @Krav({"FX_R04.22", "FX_R07.03.06"})
  void aSlantingDoorIsListedOnlyInTheCellsItCovers() {
    LevelDef level =
        TestWorlds.level(20_000, 20_000)
            .door("snett", 1000, 1000, 19_000, 19_000, 40, true, 100)
            .spawn(50, 50, 0)
            .build();
    List<net.force2dev.fysix2.format.api.WallDef> slabs = Doors.slabs(level.doors());
    Walls walls = new Walls(slabs, 1, level.width(), level.height());
    walls.door(0, 1);
    int[] out = new int[walls.edgeCount];
    assertEquals(4, walls.query(9_900, 9_900, 10_100, 10_100, out), "along the door");
    assertEquals(0, walls.query(15_000, 3_000, 15_200, 3_200, out), "in its box, far from it");
    walls.door(0, 0);
    assertEquals(0, walls.query(9_900, 9_900, 10_100, 10_100, out), "open: no edges at all");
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

  /**
   * A U of 96 by 80 whose notch, 8 e wide, comes down to y 20 through the middle of a column of
   * squares: cutting the square above the notch's bottom leaves an edge along its side with no wall
   * on either side, which must not be in play.
   */
  private static Walls cutU() {
    WallDef.Material wears = new WallDef.Material(1, 1, 1, 10);
    List<Point> u =
        List.of(
            new Point(0, 0),
            new Point(96, 0),
            new Point(96, 80),
            new Point(44, 80),
            new Point(44, 20),
            new Point(36, 20),
            new Point(36, 80),
            new Point(0, 80));
    return new Walls(List.of(new WallDef("u", u, wears)), 0, 1024, 1024, true);
  }

  private static double lengthInPlay(Walls walls) {
    double length = 0;
    for (int e = 0; e < walls.edgeCount; e++) {
      if (walls.inPlay(e)) {
        length += Math.hypot(walls.bx[e] - walls.ax[e], walls.by[e] - walls.ay[e]);
      }
    }
    return length;
  }

  @Test
  @Krav("FX_R07.07")
  void aWallThatWearsIsCutIntoPiecesWhoseEdgesInPlayAreItsOutline() {
    Walls walls = cutU();
    assertEquals(6 * 5, walls.pieces, "six columns of 16 e, five rows");
    // The outline: 96 + 80 + 52 + 60 + 8 + 60 + 36 + 80.
    assertEquals(472, lengthInPlay(walls), 1e-9);
    List<Point> u = walls.walls.get(0).points();
    for (double x = 0.5; x < 100; x += 3) {
      for (double y = 0.5; y < 84; y += 3) {
        assertEquals(Geometry.inPolygon(u, x, y), walls.contains(x, y), x + "," + y);
      }
    }
    int[] out = new int[walls.edgeCount];
    int listed = walls.query(0, 0, 1024, 1024, out);
    for (int k = 0; k < listed; k++) {
      assertTrue(walls.inPlay(out[k]));
    }
  }

  @Test
  @Krav("FX_R07.07")
  void aPieceThatBreaksOffOpensItsSquareAndBringsItsNeighboursEdgesIntoPlay() {
    Walls walls = cutU();
    // The piece of the square (64..80, 32..48), with wall on all four sides.
    int piece = -1;
    for (int p = 0; p < walls.pieces; p++) {
      if (walls.pieceX[p] == 72 && walls.pieceY[p] == 40) {
        piece = p;
      }
    }
    assertTrue(piece >= 0);
    int[] out = new int[walls.edgeCount];
    assertFalse(walls.edgeWithin(72, 40, 8.5, out), "inside the wall: no edge near");
    walls.breakOff(piece);
    assertTrue(walls.gone(piece));
    assertEquals(472 + 4 * 16, lengthInPlay(walls), 1e-9, "a square hole's four sides");
    assertFalse(walls.contains(72, 40), "open where it was");
    assertTrue(walls.contains(72, 30), "the wall below it stands");
    assertTrue(walls.edgeWithin(72, 40, 8.5, out), "its neighbours' edges are found");
    assertEquals(1, walls.goneCount());
  }

  @Test
  @Krav("FX_R07.07")
  void aPieceUnderANarrowNotchBreaksOffAndTheProngsAboveItAreClosedBelow() {
    Walls walls = cutU();
    // The square (32..48, 16..32) holds the notch's bottom; the square above it holds two prongs
    // either side of the notch, whose sides along y 32 are wall under the prongs only.
    int piece = -1;
    for (int p = 0; p < walls.pieces; p++) {
      if (walls.pieceX[p] == 40 && walls.pieceY[p] == 24) {
        piece = p;
      }
    }
    assertTrue(piece >= 0);
    walls.breakOff(piece);
    // Gone: the notch's bottom (8) and its sides up to y 32 (2 * 12); come: the hole's bottom and
    // sides (3 * 16) and the prongs' undersides (2 * 4).
    assertEquals(472 - 8 - 24 + 48 + 8, lengthInPlay(walls), 1e-9);
    int[] out = new int[walls.edgeCount];
    assertTrue(walls.edgeWithin(34, 32, 1, out), "the left prong is closed below");
    assertTrue(walls.edgeWithin(46, 32, 1, out), "the right prong is closed below");
    assertFalse(walls.edgeWithin(40, 32, 1, out), "the notch is open");
  }

  /**
   * Whether a point is inside the edges in play, by how many of them a ray from it to the right
   * crosses: the wall as the moving things meet it.
   */
  private static boolean insideEdges(Walls walls, double x, double y) {
    boolean inside = false;
    for (int e = 0; e < walls.edgeCount; e++) {
      if (!walls.inPlay(e) || (walls.ay[e] > y) == (walls.by[e] > y)) {
        continue;
      }
      double t = (y - walls.ay[e]) / (walls.by[e] - walls.ay[e]);
      if (walls.ax[e] + (walls.bx[e] - walls.ax[e]) * t > x) {
        inside = !inside;
      }
    }
    return inside;
  }

  @Test
  @Krav("FX_R07.07")
  void roughRoundWallsWithPiecesBrokenOffAreClosedByTheirEdgesInPlay() {
    // Rough round walls whose outline runs close along the squares' lines and wiggles across
    // them, so that a square holds two slivers: with pieces broken off, the edges in play must
    // close exactly what is left, no more and no less.
    for (long seed = 0; seed < 40; seed++) {
      SplittableRandom random = new SplittableRandom(seed);
      double rough = seed < 20 ? 0.02 : 0.05;
      int corners = 80;
      List<Point> outline = new ArrayList<>();
      for (int k = 0; k < corners; k++) {
        double angle = 2 * Math.PI * k / corners;
        double radius = 120 * (1 + rough * (2 * random.nextDouble() - 1));
        outline.add(new Point(500 + radius * Math.cos(angle), 500 + radius * Math.sin(angle)));
      }
      Walls walls =
          new Walls(
              List.of(new WallDef("rund", outline, new WallDef.Material(1, 1, 1, 10))),
              0,
              1024,
              1024,
              true);
      boolean[][] gone = new boolean[64][64];
      for (int p = 0; p < walls.pieces; p++) {
        if (random.nextDouble() < 0.3) {
          walls.breakOff(p);
          gone[(int) (walls.pieceX[p] / 16)][(int) (walls.pieceY[p] / 16)] = true;
        }
      }
      for (double x = 370.37; x < 630; x += 3) {
        for (double y = 370.53; y < 630; y += 3) {
          boolean left = Geometry.inPolygon(outline, x, y) && !gone[(int) (x / 16)][(int) (y / 16)];
          assertEquals(left, insideEdges(walls, x, y), "seed " + seed + " at " + x + "," + y);
        }
      }
    }
  }

  @Test
  @Krav("FX_R07.07")
  void thePiecesOutlinesTogetherAreTheWallAndNoneCoversTheNotch() {
    Walls walls = cutU();
    double area = 0;
    for (int p = 0; p < walls.pieces; p++) {
      List<Point> outline = walls.outlineOf(p);
      double twice = 0;
      for (int i = 0; i < outline.size(); i++) {
        Point a = outline.get(i);
        Point b = outline.get((i + 1) % outline.size());
        twice += a.x() * b.y() - b.x() * a.y();
      }
      area += Math.abs(twice) / 2;
      for (double y = 21; y < 80; y += 4) {
        assertFalse(Geometry.inPolygon(outline, 40, y), "piece " + p + " covers the notch at " + y);
      }
    }
    assertEquals(96 * 80 - 8 * 60, area, 1e-9);
  }

  @Test
  @Krav("FX_R07.07")
  void wallsWithTheirCornersOnTheGridWithPiecesBrokenOffAreClosedByTheirEdgesInPlay() {
    // Skylines whose corners lie on a grid of 8 or 4, as the editor's snapping lays them: many
    // corners lie on the squares' lines, where the cut must meet them exactly.
    for (long seed = 0; seed < 40; seed++) {
      SplittableRandom random = new SplittableRandom(seed);
      int grid = seed < 20 ? 8 : 4;
      List<Point> outline = new ArrayList<>();
      outline.add(new Point(400, 400));
      double x = 400;
      int columns = 192 / grid;
      outline.add(new Point(400 + columns * grid, 400));
      double previous = -1;
      for (int c = columns - 1; c >= 0; c--) {
        double top = 400 + grid * (1 + random.nextInt(160 / grid));
        x = 400 + (c + 1) * grid;
        if (top != previous) {
          if (previous >= 0) {
            outline.add(new Point(x, previous));
          }
          outline.add(new Point(x, top));
        }
        previous = top;
      }
      outline.add(new Point(400, previous));
      Walls walls =
          new Walls(
              List.of(new WallDef("trappa", outline, new WallDef.Material(1, 1, 1, 10))),
              0,
              1024,
              1024,
              true);
      boolean[][] gone = new boolean[64][64];
      for (int p = 0; p < walls.pieces; p++) {
        if (random.nextDouble() < 0.3) {
          walls.breakOff(p);
          gone[(int) (walls.pieceX[p] / 16)][(int) (walls.pieceY[p] / 16)] = true;
        }
      }
      for (double px = 390.37; px < 600; px += 3) {
        for (double py = 390.53; py < 570; py += 3) {
          boolean left =
              Geometry.inPolygon(outline, px, py) && !gone[(int) (px / 16)][(int) (py / 16)];
          assertEquals(left, insideEdges(walls, px, py), "seed " + seed + " at " + px + "," + py);
        }
      }
    }
  }
}
