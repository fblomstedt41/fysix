package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.sim.api.Ability;

/**
 * Lets the tests outside the package compose the displays of a pane as the game draws them
 * (docs/adr/0126, docs/adr/0130), from what a ship reads and what its display tells.
 */
public final class HudLooks {

  private static final HudLook.Names NAMES =
      new HudLook.Names("Skrov", "Sköld", "Energi", "Bränsle", "Fart");

  private HudLooks() {}

  /**
   * What a ship's dials and strip read, with the class's most of each at 100, the cannon, the
   * afterburner ready, three bombs of four, and five lines after the name that they say.
   *
   * @param hull hull points
   * @param shield shield points
   * @param sectors the parts of a shield in directions; empty for one whole
   * @param energy energy points
   * @param fuel fuel left
   * @return the reading, as an object the tests pass back to {@link #draw}
   */
  public static Object gauges(
      double hull, double shield, List<Double> sectors, double energy, double fuel) {
    return moving(hull, shield, sectors, energy, fuel, 42);
  }

  /**
   * As {@link #gauges}, at a speed.
   *
   * @param hull hull points
   * @param shield shield points
   * @param sectors the parts of a shield in directions; empty for one whole
   * @param energy energy points
   * @param fuel fuel left
   * @param speed the ship's speed
   * @return the reading, as an object the tests pass back to {@link #draw}
   */
  public static Object moving(
      double hull, double shield, List<Double> sectors, double energy, double fuel, double speed) {
    return new HudLook.Gauges(
        hull,
        100,
        shield,
        100,
        sectors,
        energy,
        100,
        fuel,
        100,
        speed,
        "Kanon",
        Ability.AFTERBURNER,
        "Redo",
        "bomb",
        3,
        4,
        13.5,
        163,
        5);
  }

  /**
   * What a display tells apart from its dials: its lives, and the goal box's lines, a line marked
   * as a display writes it ("[ ] ", "( ) ", "[x] ", "[!] ", "&gt; ") a mission's, any other a
   * headline.
   *
   * @param lives the lives; -1 for none
   * @param from the first of the display's lines these stand for
   * @param to after the last of them
   * @param goal the goal box's lines
   * @return the board, as an object the tests pass back to {@link #draw}
   */
  public static Object board(int lives, int from, int to, String... goal) {
    List<HudLook.Goal> lines = new ArrayList<>();
    for (String line : goal) {
      HudLook.Mark mark = HudLook.Mark.HEAD;
      String text = line;
      for (String[] pair :
          new String[][] {
            {"[ ] ", "OPEN"},
            {"( ) ", "OPTIONAL"},
            {"[x] ", "DONE"},
            {"[!] ", "FAILED"},
            {"> ", "STORY"}
          }) {
        if (line.startsWith(pair[0])) {
          mark = HudLook.Mark.valueOf(pair[1]);
          text = line.substring(pair[0].length());
        }
      }
      lines.add(new HudLook.Goal(mark, text));
    }
    return new HudLook.Board(lives, "Mål", lines, from, to);
  }

  /**
   * The displays of a pane as the game draws them, none telling lives or a goal apart.
   *
   * @param blocks the displays
   * @param gauges each display's reading from {@link #gauges}, or null for one without dials
   * @param width the pane's width in pixels
   * @param height the pane's height in pixels
   * @param textScale the player's text size
   * @return the drawing
   */
  public static InterfaceDrawing draw(
      List<HudBlock> blocks, List<Object> gauges, int width, int height, double textScale) {
    return draw(blocks, gauges, none(blocks), width, height, textScale);
  }

  /**
   * The displays of a pane as the game draws them.
   *
   * @param blocks the displays
   * @param gauges each display's reading from {@link #gauges}, or null for one without dials
   * @param boards each display's board from {@link #board}
   * @param width the pane's width in pixels
   * @param height the pane's height in pixels
   * @param textScale the player's text size
   * @return the drawing
   */
  public static InterfaceDrawing draw(
      List<HudBlock> blocks,
      List<Object> gauges,
      List<Object> boards,
      int width,
      int height,
      double textScale) {
    return HudLook.draw(
        displays(blocks, gauges, boards), NAMES, width, height, textScale, 0.8f, List.of());
  }

  /**
   * Where the displays of a pane stand, none telling lives or a goal apart.
   *
   * @param blocks the displays
   * @param gauges each display's reading from {@link #gauges}, or null for one without dials
   * @param width the pane's width in pixels
   * @param height the pane's height in pixels
   * @param textScale the player's text size
   * @return each panel's left, bottom, right and top, then each chip's, then the goal box's
   */
  public static List<float[]> boxes(
      List<HudBlock> blocks, List<Object> gauges, int width, int height, double textScale) {
    return boxes(blocks, gauges, none(blocks), width, height, textScale);
  }

  /**
   * Where the displays of a pane stand.
   *
   * @param blocks the displays
   * @param gauges each display's reading from {@link #gauges}, or null for one without dials
   * @param boards each display's board from {@link #board}
   * @param width the pane's width in pixels
   * @param height the pane's height in pixels
   * @param textScale the player's text size
   * @return each panel's left, bottom, right and top, then each chip's, then the goal box's
   */
  public static List<float[]> boxes(
      List<HudBlock> blocks,
      List<Object> gauges,
      List<Object> boards,
      int width,
      int height,
      double textScale) {
    return HudLook.boxes(displays(blocks, gauges, boards), NAMES, width, height, textScale);
  }

  private static List<Object> none(List<HudBlock> blocks) {
    return new ArrayList<>(Collections.nCopies(blocks.size(), HudLook.Board.NONE));
  }

  private static List<HudLook.Display> displays(
      List<HudBlock> blocks, List<Object> gauges, List<Object> boards) {
    List<HudLook.Display> displays = new ArrayList<>();
    for (int i = 0; i < blocks.size(); i++) {
      displays.add(
          new HudLook.Display(
              blocks.get(i), (HudLook.Gauges) gauges.get(i), (HudLook.Board) boards.get(i)));
    }
    return displays;
  }
}
