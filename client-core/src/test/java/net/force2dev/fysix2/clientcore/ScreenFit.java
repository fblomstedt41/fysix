package net.force2dev.fysix2.clientcore;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.clientcore.api.TextMetrics;

/**
 * Measures where the interface's text lands in a window (docs/adr/0070, addendum 2026-12-03): each
 * line of a menu or a display is placed where the painters place it ({@link ScreenLayout}) and
 * measured in the interface's font ({@link TextMetrics}), and what passes an edge, reaches the key
 * help or reaches the column beside it is named; so is what the logic cut with "..." (FX_R16.18,
 * docs/adr/0103 and its addendum of 2026-12-11). What the logic leaves for the player to read on to
 * is counted by {@link #above} and {@link #below}. It covers what the logic hands the painters as
 * lines of text. It does not cover the editor's window, whose widgets libGDX lays out, nor the
 * shapes drawn in the world.
 */
final class ScreenFit {

  /** The two windows the lists are measured in: the one the game opens with, and the smallest. */
  static final int[][] WINDOWS = {
    {ScreenLayout.REFERENCE_WIDTH, ScreenLayout.REFERENCE_HEIGHT},
    {ScreenLayout.SMALLEST_WIDTH, ScreenLayout.SMALLEST_HEIGHT}
  };

  /**
   * The lines and rows that say how much of a menu stands above or below what is shown, in both
   * languages: "(3 rader nedanför)" and the like. They are not faults in themselves: what they
   * count is read on to with the keys, and {@link ScreenWalkFitTest} reads on to it.
   */
  private static final List<Pattern> ABOVE = markers("menu.above", "menu.rowsAbove");

  private static final List<Pattern> BELOW = markers("menu.below", "menu.rowsBelow");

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
      addShortened(faults, "row " + r + "'s label", menu.rows().get(r).label());
      addShortened(faults, "row " + r + "'s value", value);
      if (right(at.labelLeft(), menu.rows().get(r).label(), at) > width) {
        faults.add("row " + r + "'s label passes the right edge: " + label);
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
      addShortened(faults, "side line " + s, line);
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
      addShortened(faults, "line " + l, line);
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

  /**
   * What of the displays of a screen's panes the logic cut with {@link TextMetrics#CUT}. A display
   * cannot be read on through: a name of the player's own too long for it is cut there by design
   * (ListsFitTest), and the walk holds the game's own texts to no cut (ScreenWalkFitTest).
   *
   * @return a line for each cut line
   */
  static List<String> cuts(List<GamePane> panes) {
    List<String> faults = new ArrayList<>();
    for (GamePane pane : panes) {
      for (HudBlock block : pane.hud()) {
        block.lines().forEach(line -> addShortened(faults, "a display's line", line));
      }
    }
    return faults;
  }

  /**
   * What the logic cut of a text to make it fit: a text that ends in {@link TextMetrics#CUT}.
   *
   * @return a fault, or null
   */
  static String shortened(String what, String text) {
    return text.endsWith(TextMetrics.CUT) ? what + " was cut: " + text : null;
  }

  /**
   * How many lines or rows of a menu stand above what is shown, as its first line or row says.
   *
   * @return the number; 0 when the menu says none
   */
  static int above(MenuScreen menu) {
    return count(menu, ABOVE);
  }

  /**
   * How many lines or rows of a menu stand below what is shown, as its last line or row says.
   *
   * @return the number; 0 when the menu says none
   */
  static int below(MenuScreen menu) {
    return count(menu, BELOW);
  }

  /**
   * Whether a line or a row's label is one that says how much stands above or below what is shown.
   *
   * @return true for such a line
   */
  static boolean marker(String text) {
    return java.util.stream.Stream.concat(ABOVE.stream(), BELOW.stream())
        .anyMatch(p -> p.matcher(text).matches());
  }

  private static int count(MenuScreen menu, List<Pattern> markers) {
    List<String> texts = new ArrayList<>(menu.lines());
    menu.rows().forEach(row -> texts.add(row.label()));
    int count = 0;
    for (String text : texts) {
      for (Pattern p : markers) {
        Matcher m = p.matcher(text);
        if (m.matches()) {
          count += Integer.parseInt(m.group(1));
        }
      }
    }
    return count;
  }

  private static List<Pattern> markers(String... keys) {
    List<Pattern> patterns = new ArrayList<>();
    for (String language : List.of("sv", "en")) {
      for (String key : keys) {
        String text = ClientFixtures.texts(language).format(key, 7);
        patterns.add(Pattern.compile(Pattern.quote(text).replace("7", "\\E(\\d+)\\Q")));
      }
    }
    return patterns;
  }

  private static void addShortened(List<String> faults, String what, String text) {
    String fault = shortened(what, text);
    if (fault != null) {
      faults.add(fault);
    }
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
