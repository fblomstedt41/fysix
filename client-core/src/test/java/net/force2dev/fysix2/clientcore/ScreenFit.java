package net.force2dev.fysix2.clientcore;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import net.force2dev.fysix2.clientcore.internal.MenuLooks;

/**
 * Measures where the interface's text lands in a window (docs/adr/0070, addendum 2026-12-03): each
 * line of a menu is measured where the composer places it and in its face (docs/adr/0125), each
 * line of a display where the painters place it ({@link ScreenLayout}, {@link TextMetrics}), and
 * what passes an edge, reaches the key help or overlaps another text is named; so is what the logic
 * cut with "..." (FX_R16.18, docs/adr/0103 and its addendum of 2026-12-11). What the logic leaves
 * for the player to read on to is counted by {@link #above} and {@link #below}. It covers what the
 * logic hands the painters as lines of text. It does not cover the editor's window, whose widgets
 * libGDX lays out, nor the shapes drawn in the world.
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
   * What of a menu does not fit a window, at a text size: the menu is composed as the game draws it
   * (docs/adr/0125), and each of its texts is measured in its face where it is placed. A text that
   * passes an edge of the window, one other than the key help's that reaches down to the key help,
   * two texts that overlap, and a text the logic cut are named.
   *
   * @return a line for each fault; empty when everything fits
   */
  static List<String> faults(MenuScreen menu, int width, int height, double textScale) {
    return faults(MenuLooks.draw(menu, width, height, textScale), width, height, textScale);
  }

  /**
   * What of a menu's drawing does not fit a window, as {@link #faults(MenuScreen, int, int,
   * double)} measures it: for the drawing the game shows, with the setup's picture (docs/adr/0129).
   *
   * @return a line for each fault; empty when everything fits
   */
  static List<String> faults(InterfaceDrawing drawing, int width, int height, double textScale) {
    ScreenLayout.Menu at = new ScreenLayout.Menu(width, height, textScale);
    List<String> faults = new ArrayList<>();
    float floor = at.helpTop() + RISE * at.scale();
    List<InterfaceDrawing.Text> texts = drawing.texts();
    for (InterfaceDrawing.Text text : texts) {
      String what = "\"" + text.text() + "\"";
      if (text.left() < 0 || text.right() > width) {
        faults.add(what + " passes the window's side: " + text.left() + " to " + text.right());
      }
      if (text.top() + RISE * text.scale() > height || text.bottom() < 0) {
        faults.add(what + " passes the window's top or bottom");
      }
      boolean help = text.top() <= at.helpTop() + 0.5f;
      if (!help && text.bottom() < floor) {
        faults.add(what + " reaches the key help");
      }
      addShortened(faults, what, text.text());
      addMissing(faults, what, text);
    }
    for (int i = 0; i < texts.size(); i++) {
      for (int j = i + 1; j < texts.size(); j++) {
        if (overlap(texts.get(i), texts.get(j))) {
          faults.add("\"" + texts.get(i).text() + "\" and \"" + texts.get(j).text() + "\" overlap");
        }
      }
    }
    return faults;
  }

  /** Whether two texts' lines overlap: each from its top down a line's height, as wide as drawn. */
  private static boolean overlap(InterfaceDrawing.Text a, InterfaceDrawing.Text b) {
    return a.left() < b.right()
        && b.left() < a.right()
        && a.bottom() < b.top()
        && b.bottom() < a.top();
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

  /**
   * Names a text with a letter its face's font lacks, which the painters draw as the mark for a
   * missing letter: a tab of a table drawn as text (docs/adr/0128) shows so, and fits the window.
   */
  private static void addMissing(List<String> faults, String what, InterfaceDrawing.Text text) {
    String letters = TextMetrics.letters(text.face());
    for (char letter : text.text().toCharArray()) {
      if (letter == '\0' || letters.indexOf(letter) < 0) {
        faults.add(what + " has a letter its font lacks: U+" + String.format("%04X", (int) letter));
        return;
      }
    }
  }

  private static void addShortened(List<String> faults, String what, String text) {
    String fault = shortened(what, text);
    if (fault != null) {
      faults.add(fault);
    }
  }

  /**
   * What of the displays of a screen's panes does not fit them, at the standard text size: a panel
   * or a text that passes its pane's edge, and two texts over each other.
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
      // The displays as the composer drew them (docs/adr/0126): every ground and text in the pane,
      // and no text over another.
      InterfaceDrawing display = pane.display();
      for (DrawList list : display.shapes()) {
        for (DrawList.Shape shape : list.shapes()) {
          if (shape instanceof DrawList.Panel panel
              && (panel.x() < 0
                  || panel.y() < 0
                  || panel.x() + panel.width() > pane.width()
                  || panel.y() + panel.height() > pane.height())) {
            faults.add(
                "a display's panel passes the pane's edge at "
                    + textScale
                    + ": "
                    + panel
                    + " in "
                    + pane.width()
                    + " x "
                    + pane.height()
                    + ", lines "
                    + pane.hud());
            break;
          }
        }
      }
      List<InterfaceDrawing.Text> texts = display.texts();
      for (int a = 0; a < texts.size(); a++) {
        InterfaceDrawing.Text text = texts.get(a);
        if (text.left() < 0
            || text.right() > pane.width()
            || text.bottom() < 0
            || text.top() > pane.height()) {
          faults.add("a display's text passes the pane's edge at " + textScale + ": " + text);
        }
        addMissing(faults, "a display's text \"" + text.text() + "\"", text);
        for (int b = a + 1; b < texts.size(); b++) {
          if (overlap(text, texts.get(b))) {
            faults.add(
                "two texts of a display overlap at "
                    + textScale
                    + ": "
                    + text.text()
                    + " and "
                    + texts.get(b).text());
          }
        }
      }
    }
    return faults;
  }
}
