package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;

/**
 * Lets the tests outside the package compose the displays of a pane as the game draws them
 * (docs/adr/0126), from what a ship reads.
 */
public final class HudLooks {

  private HudLooks() {}

  /**
   * What a ship's dials read, with the class's most of each at 100 and five lines after the name
   * that the dials say.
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
        42,
        "Kanon (energi)",
        "Efterbrännare",
        "Bomber",
        3,
        4,
        13.5,
        163,
        5);
  }

  /**
   * The displays of a pane as the game draws them.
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
    return HudLook.draw(
        blocks,
        read(gauges),
        new HudLook.Names("Skrov", "Sköld", "Energi", "Bränsle", "Fart", "Massa", "Acceleration"),
        width,
        height,
        textScale,
        0.8f,
        List.of());
  }

  /**
   * Where the displays of a pane stand.
   *
   * @param blocks the displays
   * @param gauges each display's reading from {@link #gauges}, or null for one without dials
   * @param width the pane's width in pixels
   * @param height the pane's height in pixels
   * @param textScale the player's text size
   * @return each panel's left, bottom, right and top
   */
  public static List<float[]> boxes(
      List<HudBlock> blocks, List<Object> gauges, int width, int height, double textScale) {
    return HudLook.boxes(blocks, read(gauges), width, height, textScale);
  }

  private static List<HudLook.Gauges> read(List<Object> gauges) {
    List<HudLook.Gauges> read = new ArrayList<>();
    gauges.forEach(g -> read.add((HudLook.Gauges) g));
    return read;
  }
}
