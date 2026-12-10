package net.force2dev.fysix2.client.gdx.render;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.Palette;

/**
 * Places the flight lab's text on the screen: measurements in the upper left corner, the tuning
 * panel under them, key help at the bottom. What the lines say is decided by the client logic.
 */
public final class LabInterface {

  /** The screen height the text sizes are meant for; on a higher screen the text grows with it. */
  private static final float REFERENCE_HEIGHT = 720f;

  private static final float MARGIN = 16f;

  /** Where the column of tuning values starts, to the right of the longest name. */
  private static final float VALUE_COLUMN = 210f;

  private LabInterface() {}

  /**
   * Draws the interface of the running lab.
   *
   * @param text the text painter
   * @param width width of the target in pixels
   * @param height height of the target in pixels
   * @param status the measurement lines
   * @param panel the names of the tuning panel, empty when the panel is closed
   * @param panelValues the values of the tuning panel, one per name
   * @param panelHelp the keys of the tuning panel, shown above it
   * @param help the key help
   */
  public static void paint(
      TextPainter text,
      int width,
      int height,
      List<String> status,
      List<String> panel,
      List<String> panelValues,
      String panelHelp,
      String help) {
    float scale = Math.max(1f, height / REFERENCE_HEIGHT);
    float margin = MARGIN * scale;
    text.begin(width, height, scale);
    float below = text.lines(status, margin, height - margin, Palette.WHITE, 0.9f);
    if (!panel.isEmpty()) {
      below = text.lines(List.of("", panelHelp), margin, below, Palette.WHITE, 0.6f);
      text.lines(panel, margin, below, Palette.YELLOW, 0.9f);
      text.lines(panelValues, margin + VALUE_COLUMN * scale, below, Palette.YELLOW, 0.9f);
    }
    text.lines(List.of(help), margin, margin + 16 * scale, Palette.WHITE, 0.5f);
    text.end();
  }

  /**
   * Draws the message shown instead of the lab when it cannot run.
   *
   * @param text the text painter
   * @param width width of the target in pixels
   * @param height height of the target in pixels
   * @param lines what went wrong and what the player can do
   */
  public static void paintFailure(TextPainter text, int width, int height, List<String> lines) {
    float scale = Math.max(1f, height / REFERENCE_HEIGHT);
    float margin = MARGIN * scale;
    text.begin(width, height, scale);
    text.lines(lines, margin, height - margin, Palette.RED, 1f);
    text.end();
  }
}
