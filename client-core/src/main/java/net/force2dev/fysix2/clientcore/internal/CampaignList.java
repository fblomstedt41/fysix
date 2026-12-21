package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.TextMetrics;

/**
 * The campaign as the setup shows it beside its rows (FX_R10.11, FX_R13.06, docs/adr/0070): the
 * campaign's name, the beginning of its description, and its missions in order with the one chosen
 * marked. A campaign with more missions than there is room for shows those round the chosen one,
 * between a line that says how many lie above and one that says how many lie below, so that every
 * mission is seen by moving through them. No line is wider than the room it is given.
 */
final class CampaignList {

  /** The most lines the campaign's description takes; a longer one ends in a cut. */
  static final int DESCRIPTION_LINES = 3;

  /** What stands before the mission chosen, and before the others. */
  private static final String CHOSEN = "> ";

  private static final String OTHER = "  ";

  private CampaignList() {}

  /**
   * The lines of the list.
   *
   * @param texts the interface's words
   * @param title the campaign's heading
   * @param description the campaign's description
   * @param missions each mission's line, in the campaign's order
   * @param chosen the index of the mission chosen
   * @param room how many lines there is room for
   * @param width how wide a line may be, in pixels as {@link TextMetrics#width} counts
   * @return the lines, at most {@code room} of them
   */
  static List<String> lines(
      Texts texts,
      String title,
      String description,
      List<String> missions,
      int chosen,
      int room,
      double width) {
    List<String> lines = new ArrayList<>();
    // The missions come first in the reckoning: the heading and the description take what is
    // left when the chosen mission and the lines about those outside have their room.
    int head = Math.max(0, Math.min(1 + DESCRIPTION_LINES, room - Math.min(missions.size(), 3)));
    if (head > 0) {
      lines.add(TextMetrics.fit(title, width));
      lines.addAll(wrapped(description, width, head - 1));
    }
    int left = room - lines.size();
    if (left <= 0) {
      return lines;
    }
    if (missions.size() <= left) {
      for (int m = 0; m < missions.size(); m++) {
        lines.add(line(missions.get(m), m == chosen, width));
      }
      return lines;
    }
    // More missions than lines: those round the chosen one, and a line each for the rest.
    int shown = Math.max(1, left - 2);
    int first = Math.max(0, Math.min(missions.size() - shown, chosen - shown / 2));
    int last = first + shown;
    if (left >= 3) {
      lines.add(first > 0 ? OTHER + texts.format("campaign.above", first) : "");
    }
    for (int m = first; m < last; m++) {
      lines.add(line(missions.get(m), m == chosen, width));
    }
    if (left >= 2) {
      lines.add(
          last < missions.size()
              ? OTHER + texts.format("campaign.below", missions.size() - last)
              : "");
    }
    return lines;
  }

  private static String line(String mission, boolean chosen, double width) {
    String mark = chosen ? CHOSEN : OTHER;
    return mark + TextMetrics.fit(mission, width - TextMetrics.width(mark));
  }

  /**
   * A text broken at spaces into lines no wider than a width; a word wider than that is cut. When
   * the text takes more lines than it may, the last one ends in a cut.
   */
  private static List<String> wrapped(String text, double width, int most) {
    List<String> lines = new ArrayList<>();
    if (most <= 0) {
      return lines;
    }
    String line = "";
    boolean more = false;
    for (String word : text.trim().split("\\s+", -1)) {
      if (word.isEmpty()) {
        continue;
      }
      if (!line.isEmpty() && TextMetrics.width(line + " " + word) > width) {
        if (lines.size() + 1 >= most) {
          more = true;
          break;
        }
        lines.add(line);
        line = "";
      }
      line = line.isEmpty() ? TextMetrics.fit(word, width) : line + " " + word;
    }
    if (more) {
      // The last line it may take says that the text goes on.
      while (!line.isEmpty() && TextMetrics.width(line + TextMetrics.CUT) > width) {
        line = line.substring(0, line.length() - 1);
      }
      line = line.stripTrailing() + TextMetrics.CUT;
    }
    if (!line.isEmpty()) {
      lines.add(line);
    }
    return lines;
  }
}
