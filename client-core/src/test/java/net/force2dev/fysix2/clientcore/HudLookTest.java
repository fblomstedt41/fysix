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
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import net.force2dev.fysix2.clientcore.internal.HudLooks;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The heads-up display in the cockpit look the customer chose on 2026-12-20 (docs/adr/0123,
 * docs/adr/0126): a panel per player with the name and the speed in a header, two dials for the
 * hull and shield and the energy and fuel, the weapon and the equipment beside them, and the rest
 * of the lines as text under them.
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

  private static HudBlock block(int corner) {
    return new HudBlock(Palette.MINT, LINES, corner);
  }

  private static InterfaceDrawing one(Object gauges) {
    return HudLooks.draw(List.of(block(0)), Arrays.asList(gauges), 1280, 720, 1.0);
  }

  private static List<String> texts(InterfaceDrawing drawing) {
    return drawing.texts().stream().map(InterfaceDrawing.Text::text).toList();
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

  @Test
  @Krav("FX_R16.16")
  void aShipInPlayIsReadOffTwoDialsWithTheirNamesAndItsOtherLinesStayText() {
    InterfaceDrawing drawing = one(HudLooks.gauges(80, 40, List.of(), 70, 60));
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
            "Kanon (energi)",
            "Efterbrännare",
            "Bomber",
            "Massa 13.5",
            "Acceleration 163",
            "Liv 3   Mål: sista skepp kvar")) {
      assertTrue(texts.contains(shown), shown + " in " + texts);
    }
    // The lines the dials say are not written out as well.
    for (String said : LINES.subList(1, 6)) {
      assertFalse(texts.contains(said), said + " written beside its dial");
    }
    assertEquals(4, lit(drawing).size(), "the hull, the shield, the energy and the fuel lit");
    // The bombs as marks: three full, one spent.
    long full = 0;
    long spent = 0;
    for (DrawList list : drawing.shapes()) {
      for (DrawList.Shape shape : list.shapes()) {
        if (shape instanceof DrawList.Disc disc && disc.colour() == Palette.MINT) {
          if (disc.filled()) {
            full++;
          } else {
            spent++;
          }
        }
      }
    }
    assertEquals(3, full, "bombs left");
    assertEquals(1, spent, "bombs spent");
  }

  @Test
  @Krav("FX_R16.16")
  void aDialUnderAQuarterRunsRedAndIsToldByItsNameNotOnlyItsColour() {
    assertTrue(
        lit(one(HudLooks.gauges(80, 40, List.of(), 70, 60))).stream()
            .noneMatch(line -> line.colour() == Palette.RED),
        "nothing low");
    List<DrawList.Polyline> low = lit(one(HudLooks.gauges(20, 40, List.of(), 70, 10)));
    assertEquals(
        2, low.stream().filter(line -> line.colour() == Palette.RED).count(), "the hull and fuel");
  }

  @Test
  @Krav("FX_R06.11")
  void aShieldInDirectionsIsFourArcsRoundTheDialsMiddleTheFrontUp() {
    InterfaceDrawing whole = one(HudLooks.gauges(80, 40, List.of(), 70, 60));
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
    Object gauges = HudLooks.gauges(80, 40, List.of(), 70, 60);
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
