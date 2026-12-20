package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import net.force2dev.fysix2.clientcore.internal.HudLooks;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The heads-up display in the cockpit look (docs/adr/0123, docs/adr/0126), as marks rather than
 * text (docs/adr/0130): a narrow panel per player with the name, the lives as small ships, the
 * speed and two dials; under it a strip of chips with a mark each for the weapon, the equipment,
 * the rounds and the load; and the match's goal once, in a box at the top of the pane.
 */
class HudLookTest {

  private static final List<String> LINES =
      List.of(
          "Spelare 1",
          "Skrov 80   Sköld 40",
          "Energi 70   Bränsle 60",
          "Fart 42   Kanon (energi)",
          "Massa 13.5   Acceleration 163",
          "Efterbrännare   Bomber 3",
          "Liv 3   Mål: sista skepp kvar");

  /** The duel's lives and goal: the last line, told as ships and in the goal box. */
  private static final Object DUEL = HudLooks.board(3, 6, 7, "Sista skepp kvar");

  private static HudBlock block(int corner) {
    return new HudBlock(Palette.MINT, LINES, corner);
  }

  private static Object gauges() {
    return HudLooks.gauges(80, 40, List.of(), 70, 60);
  }

  private static InterfaceDrawing one(Object gauges) {
    return HudLooks.draw(List.of(block(0)), Arrays.asList(gauges), 1280, 720, 1.0);
  }

  private static InterfaceDrawing duel(int width, int height, double textScale, int... corners) {
    List<HudBlock> blocks = new ArrayList<>();
    List<Object> gauges = new ArrayList<>();
    List<Object> boards = new ArrayList<>();
    for (int corner : corners) {
      blocks.add(block(corner));
      gauges.add(gauges());
      boards.add(DUEL);
    }
    return HudLooks.draw(blocks, gauges, boards, width, height, textScale);
  }

  private static List<float[]> duelBoxes(int width, int height, double textScale, int... corners) {
    List<HudBlock> blocks = new ArrayList<>();
    List<Object> gauges = new ArrayList<>();
    List<Object> boards = new ArrayList<>();
    for (int corner : corners) {
      blocks.add(block(corner));
      gauges.add(gauges());
      boards.add(DUEL);
    }
    return HudLooks.boxes(blocks, gauges, boards, width, height, textScale);
  }

  private static List<String> texts(InterfaceDrawing drawing) {
    return drawing.texts().stream().map(InterfaceDrawing.Text::text).toList();
  }

  private static InterfaceDrawing.Text text(InterfaceDrawing drawing, String text) {
    return drawing.texts().stream()
        .filter(t -> t.text().equals(text))
        .findFirst()
        .orElseThrow(() -> new AssertionError(text + " not in " + texts(drawing)));
  }

  /** The thick lines: the lit part of each dial and ring. */
  private static List<DrawList.Polyline> lit(InterfaceDrawing drawing) {
    List<DrawList.Polyline> lit = new ArrayList<>();
    for (DrawList list : drawing.shapes()) {
      if (list.lineWidth() > 2) {
        list.shapes().forEach(shape -> lit.add((DrawList.Polyline) shape));
      }
    }
    return lit;
  }

  private static List<DrawList.Shape> shapes(InterfaceDrawing drawing) {
    List<DrawList.Shape> shapes = new ArrayList<>();
    drawing.shapes().forEach(list -> shapes.addAll(list.shapes()));
    return shapes;
  }

  /** The small ships of the lives: closed outlines of four points in the player's colour. */
  private static List<DrawList.Polyline> ships(InterfaceDrawing drawing) {
    List<DrawList.Polyline> ships = new ArrayList<>();
    for (DrawList.Shape shape : shapes(drawing)) {
      if (shape instanceof DrawList.Polyline line
          && line.closed()
          && line.size() == 4
          && line.colour() == Palette.MINT) {
        ships.add(line);
      }
    }
    return ships;
  }

  private static boolean inside(float x, float y, float[] box) {
    return x >= box[0] && x <= box[2] && y >= box[1] && y <= box[3];
  }

  @Test
  @Krav("FX_R16.16")
  void aShipInPlayIsReadOffTwoDialsAndAStripOfMarksNotWords() {
    InterfaceDrawing drawing = one(gauges());
    List<String> texts = texts(drawing);
    for (String shown :
        List.of(
            "SPELARE 1",
            "FART 42",
            "80",
            "40",
            "70",
            "60",
            "SKROV",
            "SKÖLD",
            "ENERGI",
            "BRÄNSLE",
            "KANON",
            "REDO",
            "13.5",
            "163")) {
      assertTrue(texts.contains(shown), shown + " in " + texts);
    }
    // The column of words beside the dials is gone: the lines the dials and the strip say are not
    // written out, nor what the weapon is fed by, nor the names of the mass and acceleration.
    for (String said : LINES.subList(1, 6)) {
      assertFalse(texts.contains(said), said + " written out");
    }
    for (String word : List.of("Kanon (energi)", "Efterbrännare", "Bomber", "Massa", "MASSA")) {
      assertTrue(texts.stream().noneMatch(t -> t.startsWith(word)), word + " in " + texts);
    }
    assertEquals(4, lit(drawing).size(), "the hull, the shield, the energy and the fuel lit");
    // The bombs as dots: three full, one spent.
    long full = 0;
    long spent = 0;
    for (DrawList.Shape shape : shapes(drawing)) {
      if (shape instanceof DrawList.Disc disc && disc.colour() == Palette.MINT) {
        if (disc.filled()) {
          full++;
        } else {
          spent++;
        }
      }
    }
    assertEquals(3, full, "bombs left");
    assertEquals(1, spent, "bombs spent");
  }

  @Test
  @Krav("FX_R16.16")
  void thePanelIsNarrowAndItsStripStandsUnderItInChipsInThePane() {
    List<float[]> boxes =
        HudLooks.boxes(
            List.of(block(0), block(1)), Arrays.asList(gauges(), gauges()), 1280, 720, 1.0);
    float[] left = boxes.get(0);
    float[] right = boxes.get(1);
    assertEquals(206, left[2] - left[0], 0.5, "the panel's width");
    List<float[]> chips = boxes.subList(2, boxes.size());
    assertEquals(2 * 4, chips.size(), "the weapon, the equipment, the rounds and the load, twice");
    for (int c = 0; c < chips.size(); c++) {
      float[] chip = chips.get(c);
      float[] panel = c < 4 ? left : right;
      assertTrue(chip[3] < panel[1], "a chip under its panel");
      assertTrue(panel[1] - chip[3] < 10, "just under it");
      assertTrue(chip[0] >= 0 && chip[2] <= 1280, "in the pane");
    }
    // On the left the strip starts at the panel's left edge; on the right it ends at its right.
    assertEquals(left[0], chips.get(0)[0], 0.5);
    assertEquals(right[2], chips.get(7)[2], 0.5);
    // In a corner at the bottom, the strip stands over the panel.
    float[] low = HudLooks.boxes(List.of(block(2)), Arrays.asList(gauges()), 1280, 720, 1.0).get(0);
    float[] lowChip =
        HudLooks.boxes(List.of(block(2)), Arrays.asList(gauges()), 1280, 720, 1.0).get(1);
    assertTrue(lowChip[1] > low[3], "over the panel at the bottom");
  }

  @Test
  @Krav("FX_R03.05")
  void theMassAndTheAccelerationStandInTheStripAfterTheirMarks() {
    InterfaceDrawing drawing = one(gauges());
    List<float[]> boxes =
        HudLooks.boxes(List.of(block(0)), Arrays.asList(gauges()), 1280, 720, 1.0);
    float[] load = boxes.get(boxes.size() - 1);
    InterfaceDrawing.Text mass = text(drawing, "13.5");
    InterfaceDrawing.Text acceleration = text(drawing, "163");
    for (InterfaceDrawing.Text number : List.of(mass, acceleration)) {
      assertTrue(
          inside(number.left(), number.top() - 4, load), number.text() + " in the load's chip");
    }
    assertTrue(mass.right() < acceleration.left(), "the mass first");
    // Each after a mark: white lines in the chip, left of the number.
    for (InterfaceDrawing.Text number : List.of(mass, acceleration)) {
      boolean marked = false;
      for (DrawList.Shape shape : shapes(drawing)) {
        if (shape instanceof DrawList.Polyline line
            && line.colour() == Palette.WHITE
            && inside(line.x(0), line.y(0), load)
            && line.x(0) < number.left()
            && line.x(0) > number.left() - 25) {
          marked = true;
        }
      }
      assertTrue(marked, "a mark before " + number.text());
    }
  }

  @Test
  @Krav({"FX_R16.16", "FX_R16.01"})
  void theLivesAreShipsAfterTheNameAndTheGoalStandsOnceInABoxAtTheTop() {
    InterfaceDrawing drawing = duel(1280, 720, 1.0, 0, 1);
    List<String> texts = texts(drawing);
    assertFalse(texts.contains("Liv 3   Mål: sista skepp kvar"), "the line is told otherwise");
    assertEquals(1, texts.stream().filter("Sista skepp kvar"::equals).count(), "once: " + texts);
    assertTrue(texts.contains("MÅL"), "the box's heading");
    List<float[]> boxes = duelBoxes(1280, 720, 1.0, 0, 1);
    float[] left = boxes.get(0);
    float[] right = boxes.get(1);
    float[] box = boxes.get(boxes.size() - 1);
    assertTrue(box[0] > left[2] && box[2] < right[0], "between the panels");
    assertEquals(1280 / 2f, (box[0] + box[2]) / 2, 1, "in the middle");
    assertEquals(720 - ScreenLayout.Hud.MARGIN, box[3], 0.5, "at the top");
    InterfaceDrawing.Text goal = text(drawing, "Sista skepp kvar");
    assertTrue(inside(goal.left() + goal.width() / 2, goal.top() - 4, box), "the goal in it");
    // Three ships after each name, in the header.
    List<DrawList.Polyline> ships = ships(drawing);
    assertEquals(6, ships.size(), "three lives each");
    InterfaceDrawing.Text name = drawing.texts().get(texts.indexOf("SPELARE 1"));
    for (DrawList.Polyline ship : ships.subList(0, 3)) {
      assertTrue(ship.x(0) > name.right(), "after the name");
      assertTrue(ship.y(1) < name.top() && ship.y(1) > name.bottom(), "on its line");
    }
    // Many lives are one ship and their number.
    InterfaceDrawing eight =
        HudLooks.draw(
            List.of(block(0)),
            Arrays.asList(gauges()),
            List.of(HudLooks.board(8, 6, 7, "Sista skepp kvar")),
            1280,
            720,
            1.0);
    assertEquals(1, ships(eight).size());
    assertTrue(texts(eight).contains("8"), texts(eight).toString());
  }

  @Test
  @Krav("FX_R16.16")
  void theNameKeepsItsSizeAsTheSpeedGainsFigures() {
    // The image review's B4 (docs/waves/W9/bilder-runda-8.md): the header jumped as the speed
    // passed 10 and 100.
    List<Float> sizes = new ArrayList<>();
    for (double speed : new double[] {0, 61, 250}) {
      InterfaceDrawing drawing =
          HudLooks.draw(
              List.of(block(0)),
              Arrays.asList(HudLooks.moving(80, 40, List.of(), 70, 60, speed)),
              List.of(DUEL),
              1280,
              720,
              1.0);
      sizes.add(text(drawing, "SPELARE 1").scale());
      assertTrue(texts(drawing).contains("FART " + (int) speed), texts(drawing).toString());
    }
    assertEquals(sizes.get(0), sizes.get(1), "at 61");
    assertEquals(sizes.get(0), sizes.get(2), "at 250");
  }

  @Test
  @Krav("FX_R16.16")
  void aHeadlineKeepsItsCaseAndItsGaps() {
    // The image review's B3: in capitals a time's "s" read as a 5, and the wave's line lost the
    // gap between its parts.
    InterfaceDrawing drawing =
        HudLooks.draw(
            List.of(block(0)),
            Arrays.asList(gauges()),
            List.of(HudLooks.board(3, 6, 7, "Tid kvar 90 s", "Våg 1 av 6   Fiender kvar 3")),
            1280,
            720,
            1.0);
    List<String> texts = texts(drawing);
    assertTrue(texts.contains("Tid kvar 90 s"), texts.toString());
    assertTrue(texts.contains("Våg 1 av 6   Fiender kvar 3"), texts.toString());
  }

  @Test
  @Krav({"FX_R10.08", "FX_R16.10"})
  void aMissionsGoalsStandInTheBoxWithAMarkEachToldByItsShape() {
    HudBlock mission =
        new HudBlock(
            Palette.MINT,
            List.of(
                "Spelare 1",
                "Skrov 80   Sköld 40",
                "Energi 70   Bränsle 60",
                "Fart 42   Kanon (energi)",
                "Massa 13.5   Acceleration 163",
                "Efterbrännare   Bomber 3",
                "Liv 2   Tid kvar 90 s",
                "> Flyg till basen",
                "[ ] Ta hem kristallerna (0/6)",
                "( ) Flyg runt jätten (valfritt)",
                "[x] Starta: klart",
                "[!] Skydda tornet: misslyckades"),
            0);
    Object board =
        HudLooks.board(
            2,
            6,
            12,
            "Tid kvar 90 s",
            "> Flyg till basen",
            "[ ] Ta hem kristallerna (0/6)",
            "( ) Flyg runt jätten",
            "[x] Starta",
            "[!] Skydda tornet");
    InterfaceDrawing drawing =
        HudLooks.draw(List.of(mission), Arrays.asList(gauges()), List.of(board), 1280, 720, 1.0);
    List<String> texts = texts(drawing);
    for (String shown :
        List.of(
            "Tid kvar 90 s",
            "Flyg till basen",
            "Ta hem kristallerna (0/6)",
            "Flyg runt jätten",
            "Starta",
            "Skydda tornet")) {
      assertTrue(texts.contains(shown), shown + " in " + texts);
    }
    assertTrue(texts.stream().noneMatch(t -> t.startsWith("[") || t.startsWith("(")), "no marks");
    List<float[]> boxes =
        HudLooks.boxes(List.of(mission), Arrays.asList(gauges()), List.of(board), 1280, 720, 1.0);
    float[] box = boxes.get(boxes.size() - 1);
    // Before each goal its mark: a box open, ticked or crossed, or a ring for one that may be
    // left, each a shape of its own, so that a colour is not the only sign.
    int squares = 0;
    int ticks = 0;
    int crossings = 0;
    int rings = 0;
    for (DrawList.Shape shape : shapes(drawing)) {
      if (shape instanceof DrawList.Polyline line && inside(line.x(0), line.y(0), box)) {
        if (line.closed() && line.size() == 4) {
          squares++;
        } else if (!line.closed() && line.size() == 3) {
          ticks++;
        } else if (!line.closed() && line.size() == 2) {
          crossings++;
        }
      } else if (shape instanceof DrawList.Disc disc
          && !disc.filled()
          && inside(disc.x(), disc.y(), box)) {
        rings++;
      }
    }
    assertEquals(3, squares, "the open, the reached and the failed goal's boxes");
    assertEquals(1, ticks, "the reached goal's tick");
    assertEquals(2, crossings, "the failed goal's cross");
    assertEquals(1, rings, "the goal that may be left");
  }

  @Test
  @Krav("FX_R16.16")
  void noPartOfADisplayLiesOverAnotherAndAllStandInThePane() {
    int[][] panes = {{1280, 720}, {1024, 640}, {640, 720}, {640, 360}};
    int[][] seats = {{0}, {0, 1}, {0, 1, 2}, {0, 1, 2, 3}};
    for (int[] pane : panes) {
      for (int[] corners : seats) {
        for (double size : new double[] {1.0, 1.5, 2.0}) {
          if (pane[0] == 640 && corners.length > 1) {
            continue; // a split screen's pane has one display
          }
          // Four panels and their strips fill the smallest window at the largest text: the goal
          // box has no room clear of them there (a limit, docs/adr/0130).
          boolean full = pane[0] == 1024 && corners.length == 4 && size == 2.0;
          List<float[]> boxes = duelBoxes(pane[0], pane[1], size, corners);
          String at = pane[0] + " x " + pane[1] + " at " + size + " with " + corners.length;
          for (int a = 0; a < boxes.size(); a++) {
            float[] one = boxes.get(a);
            assertTrue(
                one[0] >= 0 && one[1] >= 0 && one[2] <= pane[0] && one[3] <= pane[1],
                "in the pane, " + at + ": " + Arrays.toString(one));
            for (int b = a + 1; b < boxes.size(); b++) {
              float[] two = boxes.get(b);
              if (full && b == boxes.size() - 1) {
                continue;
              }
              assertFalse(
                  one[0] < two[2] && two[0] < one[2] && one[1] < two[3] && two[1] < one[3],
                  "over each other, " + at + ": " + Arrays.toString(one) + Arrays.toString(two));
            }
          }
        }
      }
    }
  }

  @Test
  @Krav("FX_R16.16")
  void aDialUnderAQuarterRunsRedAndIsToldByItsNameNotOnlyItsColour() {
    assertTrue(
        lit(one(gauges())).stream().noneMatch(line -> line.colour() == Palette.RED), "nothing low");
    List<DrawList.Polyline> low = lit(one(HudLooks.gauges(20, 40, List.of(), 70, 10)));
    assertEquals(
        2, low.stream().filter(line -> line.colour() == Palette.RED).count(), "the hull and fuel");
  }

  @Test
  @Krav("FX_R06.11")
  void aShieldInDirectionsIsFourArcsRoundTheDialsMiddleTheFrontUp() {
    InterfaceDrawing whole = one(gauges());
    // Front, left and right full, the back gone: three arcs lit, none at the back.
    InterfaceDrawing parts =
        one(HudLooks.gauges(80, 75, List.of(100.0, 100.0, 0.0, 100.0), 70, 60));
    assertEquals(4 - 1 + 3, lit(parts).size(), "the hull, the energy, the fuel and three parts");
    DrawList.Polyline hull = lit(whole).get(0);
    // The dial's middle: the hull's arc runs round it at its radius from the left down.
    float cx = hull.x(0) + (float) (27 / Math.sqrt(2));
    float cy = hull.y(0) + (float) (27 / Math.sqrt(2));
    List<DrawList.Polyline> arcs = lit(parts).subList(1, 4);
    assertTrue(arcs.stream().anyMatch(arc -> arc.y(arc.size() / 2) > cy + 10), "the front, above");
    assertTrue(arcs.stream().anyMatch(arc -> arc.x(arc.size() / 2) < cx - 10), "the left");
    assertTrue(arcs.stream().anyMatch(arc -> arc.x(arc.size() / 2) > cx + 10), "the right");
    assertTrue(
        arcs.stream().noneMatch(arc -> arc.y(arc.size() / 2) < cy - 10), "no back: it is gone");
  }

  @Test
  @Krav("FX_R16.16")
  void aShipWithoutDialsShowsItsNameAndItsLines() {
    HudBlock out = new HudBlock(Palette.MINT, List.of("Spelare 1", "Tillbaka om 2.5 s"), 0);
    InterfaceDrawing drawing =
        HudLooks.draw(List.of(out), Arrays.asList((Object) null), 1280, 720, 1.0);
    assertEquals(List.of("SPELARE 1", "Tillbaka om 2.5 s"), texts(drawing));
    assertTrue(lit(drawing).isEmpty(), "no dials");
  }

  @Test
  @Krav("FX_R16.16")
  void aCrowdedPaneHasSmallerPanelsButItsLinesKeepTheTextSize() {
    Object gauges = gauges();
    float alone = width(HudLooks.boxes(List.of(block(0)), Arrays.asList(gauges), 1280, 720, 1.0));
    List<HudBlock> four = List.of(block(0), block(1), block(2), block(3));
    List<Object> all = Arrays.asList(gauges, gauges, gauges, gauges);
    float crowded = width(HudLooks.boxes(four, all, 1280, 720, 1.0));
    assertTrue(crowded < alone, crowded + " not under " + alone);
    float low = width(HudLooks.boxes(List.of(block(0)), Arrays.asList(gauges), 1024, 640, 1.0));
    assertTrue(low < alone, "a window lower than 720: " + low);
    for (InterfaceDrawing.Text text : HudLooks.draw(four, all, 1280, 720, 1.0).texts()) {
      if (text.face() == TextMetrics.Face.BODY && text.text().startsWith("Liv")) {
        assertEquals(1.0f, text.scale(), "a line at the text's size");
      }
    }
  }

  private static float width(List<float[]> boxes) {
    return boxes.get(0)[2] - boxes.get(0)[0];
  }
}
