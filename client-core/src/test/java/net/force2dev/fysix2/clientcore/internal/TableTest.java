package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import net.force2dev.fysix2.format.api.TournamentDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A table in a menu's lines (docs/adr/0128): split to fit, its heading setting its columns alone,
 * its heading kept on top as it is read on through, and drawn in columns wherever the menu shows
 * it, in its lines or among its rows.
 */
class TableTest {

  private static final List<String> HEADINGS =
      List.of("skott", "träffar", "nedskjutna", "förluster", "krascher", "flygtid");

  private static List<List<String>> numbers(int rows) {
    List<List<String>> numbers = new ArrayList<>();
    for (int r = 0; r < rows; r++) {
      numbers.add(List.of("" + r * 7, "1", "12", "0", "3", r * 11 + " s"));
    }
    return numbers;
  }

  @Test
  @Krav("FX_R16.18")
  void aTableTooWideIsSplitIntoPartsThatFitEachWithAHeadingThatSetsItsColumnsAlone() {
    List<String> names = List.of("Spelare 1", "Bruno (bot)", "Anna");
    List<String> lines = Table.parts(HEADINGS, names, numbers(3), 260);
    List<List<String>> parts = parts(lines);
    assertTrue(parts.size() > 1, "split: " + lines);
    int columns = 0;
    for (List<String> part : parts) {
      assertTrue(Table.width(part) <= 260, Table.width(part) + " wide: " + part);
      assertTrue(Table.heading(part.get(0)), "a heading first: " + part);
      float[] all = Table.columns(part);
      float[] heading = Table.columns(List.of(part.get(0)));
      for (int c = 0; c < all.length; c++) {
        assertEquals(all[c], heading[c], "column " + c + " as wide as its heading: " + part);
      }
      columns += all.length - 1;
    }
    assertEquals(HEADINGS.size(), columns, "every column once");
  }

  @Test
  @Krav("FX_R16.18")
  void aNameTooLongForTheRoomIsCutSoThatEveryPartFits() {
    String longest = "WWWWWWWWWWWWWWWW";
    List<String> lines = Table.parts(HEADINGS, List.of(longest, "Bo"), numbers(2), 180);
    for (List<String> part : parts(lines)) {
      assertTrue(Table.width(part) <= 180, Table.width(part) + " wide: " + part);
      assertTrue(Table.cells(part.get(1)).get(0).endsWith(TextMetrics.CUT), part.get(1));
    }
  }

  @Test
  void aTabInACellIsNoBreakBetweenCells() {
    assertEquals(List.of("Anna Bo", "3"), Table.cells(Table.row(List.of("Anna\tBo", "3"))));
  }

  @Test
  @Krav("FX_R16.18")
  void readOnInsideATableItsHeadingTakesTheFirstPlaceInView() {
    List<String> lines = new ArrayList<>(List.of("Inledning", ""));
    lines.addAll(Table.parts(HEADINGS.subList(0, 2), names(6), numbers(6), 1000));
    lines.addAll(List.of("", "Slut"));
    int heading = 2;
    assertEquals(lines.subList(0, 4), Table.inView(lines, 0, 4), "the table's start in view");
    assertEquals(lines.subList(2, 6), Table.inView(lines, 2, 6), "its heading first in view");
    List<String> inside = Table.inView(lines, 5, 9);
    assertEquals(lines.get(heading), inside.get(0), "the heading in the first row's place");
    assertEquals(lines.subList(6, 9), inside.subList(1, 4));
    assertEquals(lines.subList(9, 11), Table.inView(lines, 9, 11), "past the table, as it is");
  }

  @Test
  @Krav("FX_R16.18")
  void withRoomForOneLineEveryRowOfATableIsShownInItsTurn() {
    List<String> lines = new ArrayList<>(List.of("Inledning", ""));
    lines.addAll(Table.parts(HEADINGS.subList(0, 2), names(3), numbers(3), 1000));
    for (int first = 0; first < lines.size(); first++) {
      assertEquals(
          List.of(lines.get(first)),
          Table.inView(lines, first, first + 1),
          "the one line in view is the line itself, at " + first);
    }
  }

  @Test
  @Krav({"FX_R16.16", "FX_R16.18"})
  void aTablesColumnsStandStillAsItIsReadOnThrough() {
    List<String> lines = new ArrayList<>(List.of("Inledning", ""));
    List<String> names =
        List.of("1. Ada", "2. Bruno (bot)", "3. Cecilia", "4. Bo", "5. WWWWWWWWW", "6. Li");
    lines.addAll(Table.parts(HEADINGS.subList(0, 4), names, numbers(6), 1000));
    Map<Integer, List<Float>> seen = new TreeMap<>();
    for (int first = 0; first + 4 <= lines.size(); first++) {
      MenuScreen menu =
          new MenuScreen(
              "Turnering",
              List.of(new MenuRow("Till menyn", "", true)),
              0,
              Table.inView(lines, first, first + 4),
              "");
      List<InterfaceDrawing.Text> texts = MenuLook.draw(menu, 1280, 720, 2.0).texts();
      for (InterfaceDrawing.Text name : texts) {
        if (!name.text().equals("3. Cecilia")) {
          continue;
        }
        List<Float> edges = new ArrayList<>();
        for (InterfaceDrawing.Text cell : texts) {
          if (Math.abs(cell.top() - name.top()) < 0.5f && cell.left() > name.right()) {
            edges.add(cell.right());
          }
        }
        edges.sort(Float::compare);
        List<Float> before = seen.putIfAbsent(0, edges);
        if (before != null) {
          assertEquals(before, edges, "the columns where they stood, read on to line " + first);
        }
      }
    }
    assertFalse(seen.isEmpty(), "the row was in view");
  }

  @Test
  @Krav({"FX_R16.16", "FX_R16.18"})
  void aTableAmongTheRowsOfAMenuTooLongForTheWindowIsDrawnInColumns() {
    List<MenuRow> rows = new ArrayList<>(List.of(new MenuRow("OK", "", true)));
    for (String line : Table.parts(HEADINGS, names(3), numbers(3), 1000)) {
      rows.add(new MenuRow(line, "", false).as(MenuRow.Kind.TEXT));
    }
    MenuScreen menu = new MenuScreen("Turnering", rows, 0, List.of(), "");
    List<InterfaceDrawing.Text> texts = MenuLook.draw(menu, 1280, 720, 1.0).texts();
    for (InterfaceDrawing.Text text : texts) {
      assertFalse(text.text().indexOf(Table.CELL) >= 0, "a cell drawn alone: " + text);
    }
    // Inside the panel's frame: the rows' panel is as wide as the table is drawn.
    float frame = 0;
    for (DrawList list : MenuLook.draw(menu, 1280, 720, 1.0).shapes()) {
      for (DrawList.Shape shape : list.shapes()) {
        if (shape instanceof DrawList.Polyline line && line.closed()) {
          for (int i = 0; i < line.size(); i++) {
            frame = Math.max(frame, line.x(i));
          }
        }
      }
    }
    for (InterfaceDrawing.Text text : texts) {
      assertTrue(
          text.right() < frame,
          text.text() + " ends at " + text.right() + ", the frame at " + frame);
    }
    float headingRight = right(texts, HEADINGS.get(HEADINGS.size() - 1));
    for (int r = 0; r < 3; r++) {
      float name = right(texts, "Gäst " + (r + 1));
      float last = 0;
      for (InterfaceDrawing.Text cell : texts) {
        if (Math.abs(cell.top() - top(texts, "Gäst " + (r + 1))) < 0.5f && cell.left() > name) {
          last = Math.max(last, cell.right());
        }
      }
      assertEquals(headingRight, last, 0.5f, "the last column under its heading, row " + r);
    }
  }

  @Test
  @Krav("FX_R16.18")
  void theTournamentsTableIsSplitAndItsNamesCutToFitTheRoom() {
    List<TournamentDef.Entrant> entrants = new ArrayList<>();
    for (int e = 0; e < TournamentDef.MOST_ENTRANTS; e++) {
      entrants.add(new TournamentDef.Entrant(TournamentDef.PROFILE, "WWWWWWWWWWWWWWW" + e));
    }
    TournamentDef tournament =
        new TournamentDef(
            net.force2dev.fysix2.format.api.FormatVersion.TOURNAMENT,
            "levels/tvillingarna.json",
            "data/rules/modern.json",
            "medium",
            entrants,
            List.of());
    List<String> lines =
        TournamentMenu.tableLines(RankingTest.SWEDISH, tournament, RankingTest.RULES, 300);
    List<List<String>> parts = parts(lines);
    assertFalse(parts.isEmpty(), lines.toString());
    for (List<String> part : parts) {
      assertTrue(Table.width(part) <= 300, Table.width(part) + " wide: " + part);
    }
  }

  private static List<String> names(int count) {
    List<String> names = new ArrayList<>();
    for (int n = 1; n <= count; n++) {
      names.add("Gäst " + n);
    }
    return names;
  }

  /** The tables among lines, each run of rows. */
  private static List<List<String>> parts(List<String> lines) {
    List<List<String>> parts = new ArrayList<>();
    List<String> part = new ArrayList<>();
    for (String line : lines) {
      if (Table.isRow(line)) {
        part.add(line);
      } else if (!part.isEmpty()) {
        parts.add(part);
        part = new ArrayList<>();
      }
    }
    if (!part.isEmpty()) {
      parts.add(part);
    }
    return parts;
  }

  private static float right(List<InterfaceDrawing.Text> texts, String text) {
    return find(texts, text).right();
  }

  private static float top(List<InterfaceDrawing.Text> texts, String text) {
    return find(texts, text).top();
  }

  private static InterfaceDrawing.Text find(List<InterfaceDrawing.Text> texts, String text) {
    return texts.stream()
        .filter(t -> t.text().strip().equals(text))
        .findFirst()
        .orElseThrow(() -> new AssertionError("no " + text + " in " + texts));
  }
}
