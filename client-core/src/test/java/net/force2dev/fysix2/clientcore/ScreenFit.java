package net.force2dev.fysix2.clientcore;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.clientcore.api.TextMetrics;

/**
 * Measures where the interface's text lands in a window (docs/adr/0070, addendum 2026-12-03): each
 * line of a menu or a display is placed where the painters place it ({@link ScreenLayout}) and
 * measured in the interface's font ({@link TextMetrics}), and what passes an edge, reaches the key
 * help or reaches the column beside it is named. It covers what the logic hands the painters as
 * lines of text. It does not cover the editor's window, whose widgets libGDX lays out, nor the
 * shapes drawn in the world.
 */
final class ScreenFit {

  /** The two windows the lists are measured in: the one the game opens with, and the smallest. */
  static final int[][] WINDOWS = {
    {ScreenLayout.REFERENCE_WIDTH, ScreenLayout.REFERENCE_HEIGHT},
    {ScreenLayout.SMALLEST_WIDTH, ScreenLayout.SMALLEST_HEIGHT}
  };

  /** How far above its top a line's letters may rise: the rings and dots of Å and Ö. */
  private static final float RISE = 4f;

  private ScreenFit() {}

  /**
   * What of a menu does not fit a window, at the standard text size.
   *
   * @return a line for each fault; empty when everything fits
   */
  static List<String> faults(MenuScreen menu, int width, int height) {
    return faults(menu, width, height, 1.0);
  }

  /**
   * What of a menu does not fit a window, at a text size.
   *
   * @return a line for each fault; empty when everything fits
   */
  static List<String> faults(MenuScreen menu, int width, int height, double textScale) {
    ScreenLayout.Menu at = new ScreenLayout.Menu(width, height, textScale);
    List<String> faults = new ArrayList<>();
    float floor = at.helpTop() + RISE * at.scale();
    float titleRight = at.left() + TextMetrics.width(menu.title()) * at.titleScale();
    if (titleRight > width) {
      faults.add("the title passes the right edge: " + menu.title());
    }
    boolean beside = !menu.side().isEmpty();
    for (int r = 0; r < menu.rows().size(); r++) {
      String label = "> " + menu.rows().get(r).label();
      String value = menu.rows().get(r).value();
      if (at.rowTop(r) - at.lineHeight() < floor) {
        faults.add("row " + r + " reaches the key help: " + label);
      }
      if (!value.isEmpty() && right(at.left(), label, at) > at.valueLeft()) {
        faults.add("row " + r + "'s label reaches its value: " + label);
      }
      float edge = beside ? at.sideLeft() : width;
      if (right(at.valueLeft(), value, at) > edge) {
        faults.add("row " + r + "'s value passes " + (beside ? "into the side text" : "the edge"));
      }
    }
    if (menu.side().size() > menu.rows().size() && !menu.lines().isEmpty()) {
      faults.add("the text beside the rows goes on beside the text under them");
    }
    for (int s = 0; s < menu.side().size(); s++) {
      String line = menu.side().get(s);
      if (at.rowTop(s) - at.lineHeight() < floor) {
        faults.add("side line " + s + " reaches the key help: " + line);
      }
      if (right(at.sideLeft(), line, at) > width) {
        faults.add("side line " + s + " passes the right edge: " + line);
      }
    }
    for (int l = 0; l < menu.lines().size(); l++) {
      String line = menu.lines().get(l);
      if (line.isEmpty()) {
        continue;
      }
      if (at.lineTop(menu.rows().size(), l) - at.lineHeight() < floor) {
        faults.add("line " + l + " reaches the key help: " + line);
      }
      if (right(at.left(), line, at) > width) {
        faults.add("line " + l + " passes the right edge: " + line);
      }
    }
    if (right(at.left(), menu.help(), at) > width) {
      faults.add("the key help passes the right edge: " + menu.help());
    }
    return faults;
  }

  private static float right(float left, String text, ScreenLayout.Menu at) {
    return left + TextMetrics.width(text) * at.scale();
  }

  /**
   * What of the displays of a screen's panes does not fit them, at the standard text size: a line
   * that passes its pane's edge, and a display in an upper corner that reaches down past the pane's
   * bottom margin.
   *
   * @return a line for each fault; empty when everything fits
   */
  static List<String> faults(List<GamePane> panes) {
    return faults(panes, 1.0);
  }

  /**
   * What of the displays of a screen's panes does not fit them, at a text size.
   *
   * @return a line for each fault; empty when everything fits
   */
  static List<String> faults(List<GamePane> panes, double textScale) {
    List<String> faults = new ArrayList<>();
    for (GamePane pane : panes) {
      ScreenLayout.Hud at = new ScreenLayout.Hud(pane.width(), pane.height(), textScale);
      for (HudBlock block : pane.hud()) {
        float top = at.top(block.corner(), block.lines().size());
        float bottom = top - block.lines().size() * at.lineHeight();
        if (bottom < 0 || top > pane.height()) {
          faults.add(
              "the display in corner "
                  + block.corner()
                  + " has "
                  + block.lines().size()
                  + " lines, more than the pane's height holds: "
                  + block.lines());
        }
        for (String line : block.lines()) {
          if (at.left(block.corner()) + TextMetrics.width(line) * at.scale() > pane.width()) {
            faults.add("a display's line passes the pane's right edge: " + line);
          }
        }
      }
    }
    return faults;
  }
}
