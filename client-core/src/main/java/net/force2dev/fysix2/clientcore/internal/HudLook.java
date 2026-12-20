package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import net.force2dev.fysix2.sim.api.Ability;

/**
 * Composes the players' heads-up displays in the cockpit look (docs/adr/0123, docs/adr/0126), as
 * marks rather than text (docs/adr/0130). Each display is:
 *
 * <ul>
 *   <li>a narrow rounded panel in its corner of the pane: a header with the player's name in the
 *       player's colour, the lives as small ships after it and the speed at the right; two dials,
 *       the hull outside the shield and the energy outside the fuel, each with its number in the
 *       middle and its names under it, a shield in directions as four arcs round the middle, its
 *       front up; and under them, as text, the lines that are the player's own;
 *   <li>under the panel, a strip of small chips, each a mark: the weapon with its name, the
 *       equipment with "ready" or a jump's seconds, the second weapon's rounds as a dot each, and
 *       the mass and the acceleration as a weight's and an arrow's mark with their numbers
 *       (FX_R03.05).
 * </ul>
 *
 * The match's goal and the mode's numbers stand once for the pane, in a box at the top in the
 * middle of the room between the panels, a mission's goals with a drawn mark each.
 *
 * <p>A display without a ship to read, one destroyed or aboard a mother ship, is the header and its
 * lines. A dial runs red under a quarter, but is told by its shape and name, not its colour; a mark
 * by its shape (FX_R16.10).
 */
final class HudLook {

  /** The room inside a panel round what it holds. */
  private static final float PAD = 8f;

  /** The header's height. */
  private static final float HEADER = 24f;

  /**
   * The least size of any text of a display, as a share of the text's size: about 10.8 px at the
   * standard size, under which the faces' small letters run into each other (the image review's B1,
   * docs/waves/W9/bilder-runda-4.md).
   */
  private static final float LEAST = 0.72f;

  /** A display's width when it has dials. */
  private static final float CARD = 206f;

  /** A dial's outer radius. */
  private static final float RADIUS = 27f;

  /** How far in a dial's inner ring stands. */
  private static final float RING = 8f;

  /** The rounding of a panel's corners. */
  private static final float CORNER = 10f;

  /** The rounding of a chip's corners. */
  private static final float CHIP_CORNER = 6f;

  /** Under this share a dial runs red. */
  private static final double LOW = 0.25;

  /**
   * A pane lower than this, at the standard size, or with three displays or more, has them smaller:
   * a window lower than the standard 720 pixels, four players' panes of a split screen, and the
   * shared view of three or four.
   */
  private static final float LOW_PANE = 680f;

  /** How much smaller the displays of a crowded pane are. */
  private static final float CROWDED = 0.8f;

  /** The most marks the rounds are shown as; more are told as a number. */
  private static final int MOST_MARKS = 10;

  /** The most lives shown as a ship each; more are one ship and their number. */
  private static final int MOST_LIVES = 5;

  /** A life's step in the header. */
  private static final float LIFE = 15f;

  /** A chip's height. */
  private static final float CHIP = 24f;

  /** A mark's side in a chip. */
  private static final float ICON = 13f;

  /** The room between two chips, and between the panel and its strip. */
  private static final float GAP = 5f;

  /** The room inside the goal box at its sides. */
  private static final float BOX_PAD = 14f;

  /**
   * The least room for the goal box's text between the panels at the top; with less, the box stands
   * under them.
   */
  private static final float BOX_ROOM = 50f;

  /** The most of the pane's width the goal box's text takes. */
  private static final float BOX_SHARE = 0.62f;

  /** A goal's mark's side. */
  private static final float MARK = 12f;

  /**
   * How many lines more than its text a display's panel takes, rounded up: what a mission's lines
   * leave room for.
   */
  static final int FRAME_LINES = 3;

  private HudLook() {}

  /**
   * How wide a line of a display may be to fit in its panel: on the right the layout's room, the
   * panel as wide and its inside; on the left the layout's room less the panel's inside.
   *
   * @param layout the displays' layout in the pane
   * @param corner the display's corner
   * @return the width at the standard size, as {@link TextMetrics#width} counts
   */
  static double room(ScreenLayout.Hud layout, int corner) {
    // On the right a panel is as wide as the layout's room and its inside; on the left, the room
    // reaches across the pane, and the panel's inside comes off it.
    return corner % 2 == 1 ? layout.room(corner) : Math.max(0, layout.room(corner) - 2 * PAD);
  }

  /**
   * What a ship's display reads off its dials and shows in its strip, in place of the lines after
   * the name that say the same.
   *
   * @param hull hull points
   * @param hullMost the class's hull
   * @param shield shield points
   * @param shieldMost the class's shield, and a part's most in a shield in directions
   * @param sectors the parts of a shield in directions, front, left, back and right; empty for a
   *     shield that is one whole
   * @param energy energy points
   * @param energyMost the class's energy
   * @param fuel fuel left
   * @param fuelMost the class's fuel
   * @param speed the ship's speed
   * @param weapon the weapon's name
   * @param kit the equipment
   * @param kitState what the equipment's chip says: that it is ready, or a jump's seconds left;
   *     empty for none
   * @param rounds the second weapon's rounds, "bomb", "mine" or "missile"; empty when it has none
   * @param roundsLeft rounds left
   * @param roundsMost the magazine
   * @param mass what the ship weighs now
   * @param acceleration what the engine makes of it
   * @param covers how many of the display's lines after the name the dials and the strip stand for
   */
  record Gauges(
      double hull,
      double hullMost,
      double shield,
      double shieldMost,
      List<Double> sectors,
      double energy,
      double energyMost,
      double fuel,
      double fuelMost,
      double speed,
      String weapon,
      Ability kit,
      String kitState,
      String rounds,
      int roundsLeft,
      int roundsMost,
      double mass,
      double acceleration,
      int covers) {

    /** Copies the list. */
    Gauges {
      sectors = List.copyOf(sectors);
    }
  }

  /** How a line of the goal box is shown. */
  enum Mark {
    /** A headline in the headings' face: the goal of a duel or the waves, the score, the time. */
    HEAD,
    /** A mission's latest text, in the body's face. */
    STORY,
    /** A goal still to reach: an empty box. */
    OPEN,
    /** A goal that may be left: a ring. */
    OPTIONAL,
    /** A goal reached: a ticked box. */
    DONE,
    /** A goal failed: a crossed box. */
    FAILED,
    /** How many goals more there are than the pane shows. */
    MORE
  }

  /**
   * A line of the goal box.
   *
   * @param mark how it is shown
   * @param text its text
   */
  record Goal(Mark mark, String text) {}

  /**
   * What a display tells that its dials do not: the lives, as small ships after the name, and the
   * match's goal, for the box at the top of the pane.
   *
   * @param lives the lives; -1 when the display tells none
   * @param title the goal box's heading
   * @param goal the goal box's lines
   * @param from the first of the block's lines that these stand for
   * @param to after the last of them
   */
  record Board(int lives, String title, List<Goal> goal, int from, int to) {

    /** A display that tells neither lives nor a goal. */
    static final Board NONE = new Board(-1, "", List.of(), 0, 0);

    /** Copies the list. */
    Board {
      goal = List.copyOf(goal);
    }
  }

  /**
   * One player's display: its lines, what its dials read, and what it tells apart from them.
   *
   * @param block the lines
   * @param gauges what the dials read; null for a display without
   * @param board the lives and the goal
   */
  record Display(HudBlock block, Gauges gauges, Board board) {}

  /**
   * The dials' names, in the player's language.
   *
   * @param hull the hull
   * @param shield the shield
   * @param energy the energy
   * @param fuel the fuel
   * @param speed the speed
   */
  record Names(String hull, String shield, String energy, String fuel, String speed) {}

  /**
   * The displays of a pane.
   *
   * @param displays the displays
   * @param names the dials' names; null when no display has dials
   * @param width the pane's width in pixels
   * @param height the pane's height in pixels
   * @param textScale the player's text size (FX_R16.15)
   * @param ground how much of the world a panel's ground hides: the tuning's backdrop strength
   * @param inPlay what in play a panel must not hide, as circles: over any, its ground fades as the
   *     radar does ({@link Backdrops#inPlay})
   * @return the drawing
   */
  static InterfaceDrawing draw(
      List<Display> displays,
      Names names,
      int width,
      int height,
      double textScale,
      float ground,
      List<float[]> inPlay) {
    float s = new ScreenLayout.Hud(width, height, textScale).scale();
    Sheet sheet = new Sheet(unit(displays.size(), height, s), s);
    Layout layout = layout(displays, names, width, height, sheet.scale, s);
    for (int d = 0; d < displays.size(); d++) {
      Display display = displays.get(d);
      panel(sheet, display, layout.panels().get(d), names, ground, inPlay);
      for (Chip chip : layout.strips().get(d)) {
        chip(sheet, display, chip, ground, inPlay);
      }
    }
    if (layout.box() != null) {
      box(sheet, layout.box(), ground, inPlay);
    }
    return sheet.done();
  }

  /**
   * Where the displays of a pane stand: each panel's rectangle, then each chip's of their strips,
   * then the goal box's.
   *
   * @param displays the displays
   * @param names the dials' names; null when no display has dials
   * @param width the pane's width in pixels
   * @param height the pane's height in pixels
   * @param textScale the player's text size (FX_R16.15)
   * @return each rectangle's left, bottom, right and top, in pixels from the bottom left corner
   */
  static List<float[]> boxes(
      List<Display> displays, Names names, int width, int height, double textScale) {
    float s = new ScreenLayout.Hud(width, height, textScale).scale();
    Layout layout = layout(displays, names, width, height, unit(displays.size(), height, s), s);
    List<float[]> boxes = new ArrayList<>(layout.panels());
    for (List<Chip> strip : layout.strips()) {
      for (Chip chip : strip) {
        boxes.add(new float[] {chip.x(), chip.y(), chip.x() + chip.w(), chip.y() + chip.h()});
      }
    }
    Box box = layout.box();
    if (box != null) {
      boxes.add(
          new float[] {box.left(), box.bottom(), box.left() + box.w(), box.bottom() + box.h()});
    }
    return boxes;
  }

  /**
   * The size a pane's panels and dials are drawn at: the text's, or smaller in a crowded pane. The
   * lines of text keep the text's size.
   */
  private static float unit(int displays, int height, float s) {
    return displays >= 3 || height / s < LOW_PANE ? s * CROWDED : s;
  }

  // ------------------------------------------------------------------ layout

  /** What a chip of the strip shows. */
  private enum Part {
    WEAPON,
    KIT,
    ROUNDS,
    LOAD
  }

  /**
   * A chip of the strip: what it shows, its left, bottom, width and height, and whether it is its
   * mark alone, without its word.
   */
  private record Chip(Part part, float x, float y, float w, float h, boolean bare) {}

  /** A line of the goal box as laid out: a goal's text goes on from the line before. */
  private record Row(Mark mark, String text, boolean more) {}

  /** The goal box: its left, bottom, width and height, its heading and its rows. */
  private record Box(float left, float bottom, float w, float h, String title, List<Row> rows) {}

  /** Where everything of a pane's displays stands. */
  private record Layout(List<float[]> panels, List<List<Chip>> strips, Box box) {}

  private static Layout layout(
      List<Display> displays, Names names, int width, int height, float u, float s) {
    List<float[]> panels = new ArrayList<>();
    List<List<Chip>> strips = new ArrayList<>();
    for (Display display : displays) {
      float[] panel = frame(display, names, width, height, u, s);
      panels.add(panel);
      // A strip goes no further than the middle when another display stands at the same edge.
      boolean shared = false;
      for (Display other : displays) {
        int corner = display.block().corner();
        shared |= other.block().corner() != corner && other.block().corner() / 2 == corner / 2;
      }
      strips.add(display.gauges() == null ? List.of() : strip(display, panel, width, shared, u, s));
    }
    return new Layout(panels, strips, goalBox(displays, panels, strips, width, height, u, s));
  }

  /**
   * A display's panel: left, bottom, right and top.
   *
   * @param u the size its panel and dials are drawn at
   * @param s the size its lines of text are drawn at
   */
  private static float[] frame(
      Display display, Names names, int width, int height, float u, float s) {
    float wide =
        display.gauges() != null ? CARD * u : ScreenLayout.Hud.BLOCK_WIDTH * s + 2 * PAD * u;
    // Wider when the header's name, at its least size, the lives and the speed do not fit.
    wide = Math.max(wide, header(display, names, u, s) + 2 * PAD * u);
    List<String> rest = rest(display);
    for (String line : rest) {
      wide = Math.max(wide, TextMetrics.width(line) * s + 2 * PAD * u);
    }
    float high = (2 * PAD + HEADER) * u + (display.gauges() != null ? Dials.of(u, s).height() : 0);
    high += rest.size() * TextMetrics.LINE_HEIGHT * s;
    float margin = ScreenLayout.Hud.MARGIN * s;
    int corner = display.block().corner();
    float left = corner % 2 == 1 ? width - margin - wide : margin;
    float top = corner >= 2 ? margin + high : height - margin;
    return new float[] {left, top - high, left + wide, top};
  }

  /**
   * The lines of a display that are shown as text in its panel: those after the name that neither
   * the dials and strip nor the lives and the goal box say.
   */
  private static List<String> rest(Display display) {
    List<String> lines = display.block().lines();
    int covered = 1 + (display.gauges() != null ? display.gauges().covers() : 0);
    Board board = display.board();
    List<String> rest = new ArrayList<>();
    for (int i = covered; i < lines.size(); i++) {
      if (i < board.from() || i >= board.to()) {
        rest.add(lines.get(i));
      }
    }
    return rest;
  }

  /**
   * How wide a display's header must be: the name at its least size, the lives after it, and the
   * speed with three figures or more.
   */
  private static float header(Display display, Names names, float u, float s) {
    List<String> lines = display.block().lines();
    float need =
        width(TextMetrics.Face.HEADING, caps(lines.isEmpty() ? "" : lines.get(0)), LEAST * s);
    int lives = display.board().lives();
    if (lives >= 0) {
      need += livesWidth(u, s, lives) + 8 * u;
    }
    Gauges gauges = display.gauges();
    if (gauges != null && names != null) {
      String figures = Texts.number(gauges.speed(), 0);
      need +=
          10 * u + speedWidth(names.speed() + " " + (figures.length() < 3 ? "000" : figures), u, s);
    }
    return need;
  }

  /** How wide the speed is drawn, its name and figures in capitals. */
  private static float speedWidth(String speed, float u, float s) {
    return width(TextMetrics.Face.HEADING, caps(speed), speedSize(u, s));
  }

  private static float speedSize(float u, float s) {
    return Math.max(LEAST * s, 0.68f * u);
  }

  /** The size of the strip's and the lives' texts. */
  private static float small(float u, float s) {
    return Math.max(LEAST * s, 0.6f * u);
  }

  /**
   * A display's strip: its chips beside each other under the panel, or over it in a corner at the
   * bottom; starting at the panel's left edge, or ending at its right on the right. Those that do
   * not fit across the pane, or to its middle when another display stands at the same edge, go on a
   * row of their own.
   */
  private static List<Chip> strip(
      Display display, float[] panel, int width, boolean shared, float u, float s) {
    Gauges g = display.gauges();
    float size = small(u, s);
    float margin = ScreenLayout.Hud.MARGIN * s;
    float gap = GAP * u;
    float across = shared ? width / 2f - margin - gap : width - 2 * margin;
    float bareWidth = (8 + ICON + 8) * u;
    List<Part> parts = new ArrayList<>();
    List<Float> widths = new ArrayList<>();
    List<Boolean> bare = new ArrayList<>();
    parts.add(Part.WEAPON);
    widths.add(textChip(caps(g.weapon()), size, u));
    bare.add(false);
    if (g.kit() != Ability.NONE) {
      parts.add(Part.KIT);
      widths.add(g.kitState().isEmpty() ? bareWidth : textChip(caps(g.kitState()), size, u));
      bare.add(g.kitState().isEmpty());
    }
    if (!g.rounds().isEmpty()) {
      parts.add(Part.ROUNDS);
      widths.add(
          g.roundsMost() > MOST_MARKS
              ? textChip(String.valueOf(g.roundsLeft()), size, u)
              : (8 + ICON + 8 + 10 * g.roundsMost() + 2) * u);
      bare.add(false);
    }
    parts.add(Part.LOAD);
    widths.add(
        (8 + ICON + 5 + 10 + ICON + 5 + 9) * u
            + width(TextMetrics.Face.HEADING, Texts.number(g.mass(), 1), size)
            + width(TextMetrics.Face.HEADING, Texts.number(g.acceleration(), 0), size));
    bare.add(false);
    // A strip too long for one row leaves out the weapon's name, then the equipment's word: the
    // marks stay (docs/adr/0130).
    for (int i = 0; i < 2 && i < parts.size() - 1 && total(widths, gap) > across; i++) {
      if (parts.get(i) != Part.ROUNDS) {
        widths.set(i, bareWidth);
        bare.set(i, true);
      }
    }
    int corner = display.block().corner();
    boolean right = corner % 2 == 1;
    boolean down = corner < 2;
    float h = CHIP * u;
    List<Chip> chips = new ArrayList<>();
    float y = down ? panel[1] - gap - h : panel[3] + gap;
    int from = 0;
    while (from < parts.size()) {
      // As many as fit across the pane, at least one.
      int to = from + 1;
      float row = widths.get(from);
      while (to < parts.size() && row + gap + widths.get(to) <= across) {
        row += gap + widths.get(to);
        to++;
      }
      float x = right ? panel[2] - row : panel[0];
      x =
          right
              ? Math.max(shared ? width / 2f + gap : margin, x)
              : Math.min(x, (shared ? width / 2f - gap : width - margin) - row);
      for (int i = from; i < to; i++) {
        chips.add(new Chip(parts.get(i), x, y, widths.get(i), h, bare.get(i)));
        x += widths.get(i) + gap;
      }
      // The rows of a strip stand closer to each other than to the panel.
      y += down ? -(h + gap / 2) : h + gap / 2;
      from = to;
    }
    return chips;
  }

  /** How wide chips stand in one row. */
  private static float total(List<Float> widths, float gap) {
    float total = -gap;
    for (float w : widths) {
      total += w + gap;
    }
    return total;
  }

  /** A chip's width with a mark and a text after it. */
  private static float textChip(String text, float size, float u) {
    return (8 + ICON + 6 + 9) * u + width(TextMetrics.Face.HEADING, text, size);
  }

  /**
   * The goal box: each display's goal lines, each once, in a box at the top in the middle of the
   * room between the panels at the top; or, where that is too narrow or the box would lie over a
   * strip, in the middle under them; or, where that would lie over a display or the radar, over the
   * radar. Null when no display has a goal.
   */
  private static Box goalBox(
      List<Display> displays,
      List<float[]> panels,
      List<List<Chip>> strips,
      int width,
      int height,
      float u,
      float s) {
    List<Goal> goals = new ArrayList<>();
    String title = "";
    for (Display display : displays) {
      for (Goal goal : display.board().goal()) {
        if (!goals.contains(goal)) {
          goals.add(goal);
        }
      }
      if (title.isEmpty()) {
        title = display.board().title();
      }
    }
    if (goals.isEmpty()) {
      return null;
    }
    // What the box must keep clear of: every panel and chip, and the radar.
    List<float[]> taken = new ArrayList<>(panels);
    for (List<Chip> strip : strips) {
      for (Chip chip : strip) {
        taken.add(new float[] {chip.x(), chip.y(), chip.x() + chip.w(), chip.y() + chip.h()});
      }
    }
    double[] radar = Radar.square(width, height);
    taken.add(new float[] {(float) radar[0], (float) radar[1], (float) radar[2], (float) radar[3]});
    float margin = ScreenLayout.Hud.MARGIN * s;
    float pad = BOX_PAD * u;
    // Between the panels at the top.
    float freeLeft = 0;
    float freeRight = width;
    float lowest = height;
    for (int d = 0; d < displays.size(); d++) {
      int corner = displays.get(d).block().corner();
      if (corner >= 2) {
        continue;
      }
      if (corner == 0) {
        freeLeft = Math.max(freeLeft, panels.get(d)[2]);
      } else {
        freeRight = Math.min(freeRight, panels.get(d)[0]);
      }
      lowest = Math.min(lowest, panels.get(d)[1]);
      for (Chip chip : strips.get(d)) {
        lowest = Math.min(lowest, chip.y());
      }
    }
    float wide = Math.min(width - 2 * margin, Math.max(BOX_SHARE * width, BOX_ROOM * s + 2 * pad));
    float between = Math.min(freeRight - freeLeft - 2 * margin, BOX_SHARE * width);
    Box top = null;
    if (between - 2 * pad >= BOX_ROOM * s) {
      // In the middle of the screen if it is clear there, else of the room between the panels.
      Box centred =
          goalBox(goals, title, between - 2 * pad, width / 2f, height - margin, width, u, s);
      if (!over(centred, taken) && centred.bottom() >= margin) {
        return centred;
      }
      top =
          goalBox(
              goals,
              title,
              between - 2 * pad,
              (freeLeft + freeRight) / 2,
              height - margin,
              width,
              u,
              s);
      if (!over(top, taken) && top.bottom() >= margin) {
        return top;
      }
    }
    // Elsewhere, at the first place clear of everything: under the panels and strips at the top,
    // then under or over any of them, in the middle or beside one; or else under those at the top.
    Box laid = goalBox(goals, title, wide - 2 * pad, width / 2f, height - margin, width, u, s);
    List<Float> tops = new ArrayList<>(List.of(lowest - margin));
    List<Float> middles = new ArrayList<>(List.of(width / 2f));
    for (float[] rect : taken) {
      tops.add(rect[1] - margin);
      tops.add(rect[3] + margin + laid.h());
      middles.add(rect[2] + margin + laid.w() / 2);
      middles.add(rect[0] - margin - laid.w() / 2);
    }
    for (float at : tops) {
      for (float middle : middles) {
        Box tried = goalBox(goals, title, wide - 2 * pad, middle, at, width, u, s);
        if (tried.bottom() >= margin && at <= height - margin && !over(tried, taken)) {
          return tried;
        }
      }
    }
    // No place is clear: at the top between the panels if it fits there, or else under them, but
    // in the pane.
    if (top != null && top.bottom() >= margin) {
      return top;
    }
    Box under = goalBox(goals, title, wide - 2 * pad, width / 2f, lowest - margin, width, u, s);
    return under.bottom() >= margin
        ? under
        : goalBox(goals, title, wide - 2 * pad, width / 2f, margin + under.h(), width, u, s);
  }

  /** Whether a box lies over any of the rectangles. */
  private static boolean over(Box box, List<float[]> taken) {
    for (float[] rect : taken) {
      if (box.left() < rect[2]
          && rect[0] < box.left() + box.w()
          && box.bottom() < rect[3]
          && rect[1] < box.bottom() + box.h()) {
        return true;
      }
    }
    return false;
  }

  /**
   * The goal box with its lines broken to the room, its top where given and its middle as near the
   * middle given as the pane allows.
   */
  private static Box goalBox(
      List<Goal> goals,
      String heading,
      float most,
      float middle,
      float top,
      int width,
      float u,
      float s) {
    float head = headSize(u, s);
    float label = labelSize(u, s);
    float mark = (MARK + 8) * u;
    List<Row> rows = new ArrayList<>();
    for (Goal goal : goals) {
      if (goal.mark() == Mark.HEAD) {
        // As written, not in capitals: a time's "s" in capitals reads as a 5 (the image review's
        // B3, docs/waves/W9/bilder-runda-8.md).
        for (String part : wrap(TextMetrics.Face.HEADING, goal.text().strip(), head, most)) {
          rows.add(new Row(Mark.HEAD, part, false));
        }
        continue;
      }
      boolean marked = marked(goal.mark());
      boolean first = true;
      for (String part : wrap(TextMetrics.Face.BODY, goal.text(), s, marked ? most - mark : most)) {
        rows.add(new Row(goal.mark(), part, !first));
        first = false;
      }
    }
    String title = caps(heading);
    float wide = width(TextMetrics.Face.HEADING, title, label);
    float high = 2 * PAD * u + TextMetrics.LINE_HEIGHT * label + 4 * u;
    for (Row row : rows) {
      float w =
          row.mark() == Mark.HEAD
              ? width(TextMetrics.Face.HEADING, row.text(), head)
              : width(TextMetrics.Face.BODY, row.text(), s) + (marked(row.mark()) ? mark : 0);
      wide = Math.max(wide, Math.min(w, most));
      high += TextMetrics.LINE_HEIGHT * (row.mark() == Mark.HEAD ? head : s);
    }
    float pad = BOX_PAD * u;
    float w = wide + 2 * pad;
    float margin = ScreenLayout.Hud.MARGIN * s;
    float left = Math.max(margin, Math.min(middle - w / 2, width - margin - w));
    return new Box(left, top - high, w, high, title, rows);
  }

  private static boolean marked(Mark mark) {
    return mark == Mark.OPEN || mark == Mark.OPTIONAL || mark == Mark.DONE || mark == Mark.FAILED;
  }

  private static float headSize(float u, float s) {
    return Math.max(LEAST * s, 0.78f * u);
  }

  private static float labelSize(float u, float s) {
    return Math.max(LEAST * s, 0.55f * u);
  }

  /** A text broken into lines no wider than the room, at its words. */
  private static List<String> wrap(TextMetrics.Face face, String text, float size, float room) {
    // Each word with the spaces before it, so that a line keeps its wider gaps, as the three
    // spaces between a line's parts (the image review's B3).
    List<String> words = new ArrayList<>();
    StringBuilder word = new StringBuilder();
    for (char c : text.strip().toCharArray()) {
      if (c != ' ' && !word.isEmpty() && word.charAt(word.length() - 1) == ' ') {
        words.add(word.toString());
        word = new StringBuilder();
      }
      word.append(c);
    }
    words.add(word.toString());
    // The words, each after its spaces: "a   b c" is "a   ", "b ", "c".
    List<String> lines = new ArrayList<>();
    String line = "";
    for (String next : words) {
      String tried = line + next;
      if (!line.isEmpty() && width(face, tried.strip(), size) > room) {
        lines.add(line.strip());
        line = next;
      } else {
        line = tried;
      }
    }
    if (!line.isBlank()) {
      lines.add(line.strip());
    }
    return lines;
  }

  // ------------------------------------------------------------------ drawing

  /** A ground under a part of a display, faded where something in play is under it. */
  private static void ground(
      Sheet sheet,
      float left,
      float bottom,
      float wide,
      float high,
      float corner,
      float strength,
      List<float[]> inPlay) {
    // Faded as the radar fades where a ship or a shot is under it (the W9 image review's D1).
    boolean over =
        Backdrops.overAny(
            new DrawList.Panel(left, bottom, wide, high, Palette.BACKGROUND, strength), inPlay);
    for (DrawList.Panel panel :
        Strokes.fill(left, bottom, wide, high, corner, Palette.BACKGROUND, strength)) {
      sheet.ground.add(over ? Backdrops.faded(panel) : panel);
    }
  }

  private static void panel(
      Sheet sheet, Display display, float[] box, Names names, float ground, List<float[]> inPlay) {
    float s = sheet.scale;
    HudBlock block = display.block();
    Gauges gauges = display.gauges();
    float left = box[0];
    float bottom = box[1];
    float wide = box[2] - box[0];
    float top = box[3];
    ground(sheet, left, bottom, wide, top - bottom, CORNER * s, ground, inPlay);
    Strokes.outline(sheet.thin, left, bottom, wide, top - bottom, CORNER * s, block.colour(), 0.6f);
    float in = left + PAD * s;
    float right = left + wide - PAD * s;
    float y = top - PAD * s;
    // The header: the name in the player's colour, the lives after it, and the speed.
    float speedWidth = 0;
    if (gauges != null) {
      String speed = caps(names.speed() + " " + Texts.number(gauges.speed(), 0));
      float size = speedSize(s, sheet.textScale);
      speedWidth = speedWidth(speed, s, sheet.textScale);
      sheet.text(
          speed,
          right - speedWidth,
          y - 3 * s,
          size,
          TextMetrics.Face.HEADING,
          Palette.WHITE,
          0.75f);
    }
    String name = caps(block.lines().isEmpty() ? "" : block.lines().get(0));
    // The name keeps its size as the speed gains figures: room is left for three (the image
    // review's B4).
    float reserved =
        gauges == null
            ? 0
            : Math.max(speedWidth, speedWidth(names.speed() + " 000", s, sheet.textScale));
    float room = right - in - (reserved > 0 ? reserved + 10 * s : 0);
    int lives = display.board().lives();
    float livesWidth = lives >= 0 ? livesWidth(s, sheet.textScale, lives) + 8 * s : 0;
    float nameSize =
        fit(TextMetrics.Face.HEADING, name, 0.92f * s, room - livesWidth, LEAST * sheet.textScale);
    sheet.text(name, in, y, nameSize, TextMetrics.Face.HEADING, block.lineColour(0), 1f);
    if (lives >= 0) {
      lives(
          sheet,
          lives,
          in + width(TextMetrics.Face.HEADING, name, nameSize) + 8 * s,
          y - 0.6f * TextMetrics.LINE_HEIGHT * nameSize,
          block.colour());
    }
    y -= HEADER * s;
    Strokes.line(sheet.thin, in, y + 3 * s, right, y + 3 * s, block.colour(), 0.3f);
    if (gauges != null) {
      dials(sheet, block, gauges, names, left, y);
      y -= Dials.of(s, sheet.textScale).height();
    }
    // The player's own lines, as text: the respawn, a race's gate, a warning, the stunts.
    List<String> lines = block.lines();
    int covered = 1 + (gauges != null ? gauges.covers() : 0);
    for (int i = covered; i < lines.size(); i++) {
      if (i >= display.board().from() && i < display.board().to()) {
        continue;
      }
      sheet.text(
          lines.get(i), in, y, sheet.textScale, TextMetrics.Face.BODY, block.lineColour(i), 0.95f);
      y -= TextMetrics.LINE_HEIGHT * sheet.textScale;
    }
  }

  /** How wide the lives are drawn. */
  private static float livesWidth(float u, float s, int lives) {
    if (lives > MOST_LIVES) {
      return LIFE * u + width(TextMetrics.Face.HEADING, String.valueOf(lives), small(u, s));
    }
    return Math.max(1, lives) * LIFE * u;
  }

  /**
   * The lives as small ships, nose to the right as the ships fly; more than {@link #MOST_LIVES} as
   * one and their number, and none as one faint.
   */
  private static void lives(Sheet sheet, int lives, float x, float y, Palette colour) {
    float s = sheet.scale;
    int ships = lives > MOST_LIVES ? 1 : Math.max(1, lives);
    for (int i = 0; i < ships; i++) {
      lifeMark(sheet, x + 6 * s + i * LIFE * s, y, 12 * s, colour, lives == 0 ? 0.3f : 0.95f);
    }
    if (lives > MOST_LIVES) {
      float size = small(s, sheet.textScale);
      sheet.text(
          String.valueOf(lives),
          x + LIFE * s,
          y + 0.5f * TextMetrics.LINE_HEIGHT * size,
          size,
          TextMetrics.Face.HEADING,
          Palette.WHITE,
          0.9f);
    }
  }

  /**
   * The sizes of the dials' part: its texts never under {@link #LEAST} of the text's size, so that
   * their letters stand whole and apart, and its rows placed by those sizes.
   */
  private record Dials(float r, float number, float small, float label, float height) {

    static Dials of(float u, float s) {
      float least = LEAST * s;
      float r = RADIUS * u;
      float number = Math.max(least, 1.0f * u);
      float small = Math.max(least, 0.6f * u);
      float label = Math.max(least, 0.55f * u);
      // As high as the dials with their names.
      float height = 8 * u + 2 * r + 2 * u + 2 * TextMetrics.LINE_HEIGHT * label + 3 * u;
      return new Dials(r, number, small, label, height);
    }

    /** The middle of the dials, under the part's top. */
    float middle(float top, float u) {
      return top - 8 * u - r;
    }

    /** The top of the dials' first name. */
    float labelTop(float top, float u) {
      return middle(top, u) - r - 2 * u;
    }
  }

  /** The two dials. */
  private static void dials(
      Sheet sheet, HudBlock block, Gauges g, Names names, float left, float top) {
    float u = sheet.scale;
    Dials d = Dials.of(u, sheet.textScale);
    float cy = d.middle(top, u);
    float first = left + (PAD + 8) * u + d.r();
    float second = first + 2 * d.r() + 22 * u;
    float labelTop = d.labelTop(top, u);
    dial(sheet, d, first, cy, share(g.hull(), g.hullMost()), block.colour(), g.hull());
    labels(sheet, d, first, labelTop, caps(names.hull()), caps(names.shield()));
    if (g.sectors().isEmpty()) {
      ring(sheet, d, first, cy, share(g.shield(), g.shieldMost()), g.shield());
    } else {
      sectors(sheet, d, first, cy, g);
    }
    dial(sheet, d, second, cy, share(g.energy(), g.energyMost()), block.colour(), g.energy());
    labels(sheet, d, second, labelTop, caps(names.energy()), caps(names.fuel()));
    ring(sheet, d, second, cy, share(g.fuel(), g.fuelMost()), g.fuel());
  }

  /** A dial: its track, its share lit, its marks and its number. */
  private static void dial(
      Sheet sheet, Dials d, float cx, float cy, double share, Palette colour, double value) {
    float u = sheet.scale;
    float r = d.r();
    Strokes.arc(sheet.thin, cx, cy, r, 225, -45, Palette.WHITE, 0.15f);
    Strokes.arc(
        sheet.thick, cx, cy, r, 225, 225 - 270 * share, share < LOW ? Palette.RED : colour, 0.95f);
    for (int t = 0; t <= 10; t++) {
      double a = Math.toRadians(225 - 27 * t);
      float from = r + 3 * u;
      float to = r + (t % 5 == 0 ? 7 : 5) * u;
      Strokes.line(
          sheet.thin,
          (float) (cx + from * Math.cos(a)),
          (float) (cy + from * Math.sin(a)),
          (float) (cx + to * Math.cos(a)),
          (float) (cy + to * Math.sin(a)),
          Palette.WHITE,
          t % 5 == 0 ? 0.6f : 0.25f);
    }
    String number = Texts.number(value, 0);
    float size =
        fit(
            TextMetrics.Face.HEADING,
            number,
            d.number(),
            2 * (r - RING * u) - 2 * u,
            LEAST * sheet.textScale);
    sheet.text(
        number,
        cx - width(TextMetrics.Face.HEADING, number, size) / 2,
        numberTop(d, cy),
        size,
        TextMetrics.Face.HEADING,
        Palette.WHITE,
        1f);
  }

  /** The top of a dial's number: its letters about the dial's middle. */
  private static float numberTop(Dials d, float cy) {
    return cy + 0.6f * TextMetrics.LINE_HEIGHT * d.number();
  }

  /** Under a dial its names, the outer ring's over the inner's, each as its ring is drawn. */
  private static void labels(
      Sheet sheet, Dials d, float cx, float top, String outer, String inner) {
    label(sheet, d, outer, cx, top, Palette.WHITE, 0.75f);
    label(sheet, d, inner, cx, top - TextMetrics.LINE_HEIGHT * d.label(), Palette.SOLID, 0.95f);
  }

  private static void label(
      Sheet sheet, Dials d, String name, float cx, float top, Palette colour, float strength) {
    float u = sheet.scale;
    float size =
        fit(TextMetrics.Face.HEADING, name, d.label(), 2 * d.r() + 20 * u, LEAST * sheet.textScale);
    sheet.text(
        name,
        cx - width(TextMetrics.Face.HEADING, name, size) / 2,
        top,
        size,
        TextMetrics.Face.HEADING,
        colour,
        strength);
  }

  /** A dial's inner ring with its share lit, and its number small under the dial's. */
  private static void ring(Sheet sheet, Dials d, float cx, float cy, double share, double value) {
    float r = d.r() - RING * sheet.scale;
    Strokes.arc(sheet.thin, cx, cy, r, 225, -45, Palette.WHITE, 0.12f);
    Strokes.arc(
        sheet.thick,
        cx,
        cy,
        r,
        225,
        225 - 270 * share,
        share < LOW ? Palette.RED : Palette.SOLID,
        0.9f);
    inner(sheet, d, cx, cy, value, Palette.SOLID);
  }

  /**
   * A shield in directions round a dial's middle: four arcs, the front up, the left to the left,
   * each lit from its middle out as far as its part is full (FX_R06.11, docs/adr/0114).
   */
  private static void sectors(Sheet sheet, Dials d, float cx, float cy, Gauges g) {
    float r = d.r() - RING * sheet.scale;
    double total = 0;
    for (int part = 0; part < g.sectors().size(); part++) {
      double middle = 90 + 90 * part;
      double share = share(g.sectors().get(part), g.shieldMost());
      Strokes.arc(sheet.thin, cx, cy, r, middle - 34, middle + 34, Palette.WHITE, 0.12f);
      Strokes.arc(
          sheet.thick,
          cx,
          cy,
          r,
          middle - 34 * share,
          middle + 34 * share,
          share < LOW ? Palette.RED : Palette.SOLID,
          0.9f);
      total += g.sectors().get(part);
    }
    // The back's arc runs under the number: the number in white, so that it reads over it.
    inner(sheet, d, cx, cy, total / Math.max(1, g.sectors().size()), Palette.WHITE);
  }

  /** The inner ring's number, just under the dial's. */
  private static void inner(
      Sheet sheet, Dials d, float cx, float cy, double value, Palette colour) {
    String number = Texts.number(value, 0);
    float size = d.small();
    sheet.text(
        number,
        cx - width(TextMetrics.Face.HEADING, number, size) / 2,
        numberTop(d, cy) - TextMetrics.LINE_HEIGHT * d.number(),
        size,
        TextMetrics.Face.HEADING,
        colour,
        1f);
  }

  /** A chip of the strip: its ground, its frame in the player's colour, its mark and its text. */
  private static void chip(
      Sheet sheet, Display display, Chip chip, float ground, List<float[]> inPlay) {
    float u = sheet.scale;
    Gauges g = display.gauges();
    Palette colour = display.block().colour();
    ground(sheet, chip.x(), chip.y(), chip.w(), chip.h(), CHIP_CORNER * u, ground, inPlay);
    Strokes.outline(
        sheet.thin, chip.x(), chip.y(), chip.w(), chip.h(), CHIP_CORNER * u, colour, 0.5f);
    float size = small(u, sheet.textScale);
    float icon = ICON * u;
    float x = chip.x() + 8 * u;
    float mid = chip.y() + chip.h() / 2;
    float textTop = mid + 0.42f * TextMetrics.LINE_HEIGHT * size;
    float after = x + icon + 6 * u;
    switch (chip.part()) {
      case WEAPON -> {
        gunMark(sheet, x, mid, icon, Palette.WHITE);
        if (!chip.bare()) {
          chipText(sheet, caps(g.weapon()), after, textTop, size, Palette.WHITE, 0.9f);
        }
      }
      case KIT -> {
        kitMark(sheet, g.kit(), x, mid, icon, colour);
        if (!chip.bare()) {
          chipText(sheet, caps(g.kitState()), after, textTop, size, colour, 0.9f);
        }
      }
      case ROUNDS -> {
        roundsMark(sheet, g.rounds(), x, mid, icon, Palette.WHITE);
        if (g.roundsMost() > MOST_MARKS) {
          chipText(sheet, String.valueOf(g.roundsLeft()), after, textTop, size, colour, 0.9f);
        } else {
          // A dot for each round, hollow for those spent.
          for (int i = 0; i < g.roundsMost(); i++) {
            sheet.thin.add(
                new DrawList.Disc(
                    x + icon + 11 * u + i * 10 * u,
                    mid,
                    3.3f * u,
                    i < g.roundsLeft(),
                    colour,
                    i < g.roundsLeft() ? 0.95f : 0.4f));
          }
        }
      }
      case LOAD -> {
        // What the ship weighs, and what the engine makes of it (FX_R03.05).
        String mass = Texts.number(g.mass(), 1);
        weightMark(sheet, x, mid, icon, Palette.WHITE);
        float cx = x + icon + 5 * u;
        chipText(sheet, mass, cx, textTop, size, Palette.WHITE, 0.8f);
        cx += width(TextMetrics.Face.HEADING, mass, size) + 10 * u;
        arrowMark(sheet, cx, mid, icon, Palette.WHITE);
        chipText(
            sheet,
            Texts.number(g.acceleration(), 0),
            cx + icon + 5 * u,
            textTop,
            size,
            Palette.WHITE,
            0.8f);
      }
    }
  }

  private static void chipText(
      Sheet sheet, String text, float x, float top, float size, Palette colour, float strength) {
    sheet.text(text, x, top, size, TextMetrics.Face.HEADING, colour, strength);
  }

  /** The goal box: its ground and frame, its heading, and its rows. */
  private static void box(Sheet sheet, Box box, float ground, List<float[]> inPlay) {
    float u = sheet.scale;
    float s = sheet.textScale;
    float head = headSize(u, s);
    float label = labelSize(u, s);
    float pad = BOX_PAD * u;
    float most = box.w() - 2 * pad;
    ground(sheet, box.left(), box.bottom(), box.w(), box.h(), CORNER * u, ground, inPlay);
    Strokes.outline(
        sheet.thin, box.left(), box.bottom(), box.w(), box.h(), CORNER * u, Palette.SOLID, 0.55f);
    float middle = box.left() + box.w() / 2;
    float y = box.bottom() + box.h() - PAD * u;
    sheet.text(
        box.title(),
        middle - width(TextMetrics.Face.HEADING, box.title(), label) / 2,
        y,
        label,
        TextMetrics.Face.HEADING,
        Palette.SOLID,
        1f);
    y -= TextMetrics.LINE_HEIGHT * label + 4 * u;
    for (Row row : box.rows()) {
      if (row.mark() == Mark.HEAD) {
        float size = fit(TextMetrics.Face.HEADING, row.text(), head, most, LEAST * s);
        sheet.text(
            row.text(),
            middle - width(TextMetrics.Face.HEADING, row.text(), size) / 2,
            y,
            size,
            TextMetrics.Face.HEADING,
            Palette.WHITE,
            0.95f);
        y -= TextMetrics.LINE_HEIGHT * head;
        continue;
      }
      float x = box.left() + pad;
      if (marked(row.mark())) {
        if (!row.more()) {
          goalMark(sheet, row.mark(), x, y - 0.4f * TextMetrics.LINE_HEIGHT * s, MARK * u);
        }
        x += (MARK + 8) * u;
      }
      sheet.text(
          row.text(),
          x,
          y,
          s,
          TextMetrics.Face.BODY,
          row.mark() == Mark.DONE ? Palette.SOLID : Palette.WHITE,
          switch (row.mark()) {
            case STORY, MORE -> 0.7f;
            case OPTIONAL -> 0.8f;
            default -> 0.95f;
          });
      y -= TextMetrics.LINE_HEIGHT * s;
    }
  }

  // ------------------------------------------------------------------ marks

  private static void lines(
      Sheet sheet, boolean closed, Palette colour, float strength, float... points) {
    sheet.thin.add(new DrawList.Polyline(points, closed, colour, strength));
  }

  /**
   * A goal's mark, its middle at y: an empty box, a ring for one that may be left, a ticked box, a
   * crossed box.
   */
  private static void goalMark(Sheet sheet, Mark mark, float x, float y, float side) {
    float h = side / 2;
    if (mark == Mark.OPTIONAL) {
      sheet.thin.add(new DrawList.Disc(x + h, y, h * 0.9f, false, Palette.WHITE, 0.6f));
      return;
    }
    Palette colour =
        mark == Mark.FAILED ? Palette.RED : mark == Mark.DONE ? Palette.SOLID : Palette.WHITE;
    lines(sheet, true, colour, 0.85f, x, y - h, x + side, y - h, x + side, y + h, x, y + h);
    if (mark == Mark.DONE) {
      lines(
          sheet,
          false,
          colour,
          0.95f,
          x + 0.2f * side,
          y,
          x + 0.42f * side,
          y - 0.25f * side,
          x + 0.82f * side,
          y + 0.3f * side);
    } else if (mark == Mark.FAILED) {
      Strokes.line(
          sheet.thin,
          x + 0.2f * side,
          y - 0.3f * side,
          x + 0.8f * side,
          y + 0.3f * side,
          colour,
          0.95f);
      Strokes.line(
          sheet.thin,
          x + 0.2f * side,
          y + 0.3f * side,
          x + 0.8f * side,
          y - 0.3f * side,
          colour,
          0.95f);
    }
  }

  /** A life: a ship's outline, nose to the right, its notch at the back, its middle at x, y. */
  private static void lifeMark(
      Sheet sheet, float x, float y, float size, Palette colour, float strength) {
    float h = size * 0.42f;
    lines(
        sheet,
        true,
        colour,
        strength,
        x - size / 2,
        y + h,
        x + size / 2,
        y,
        x - size / 2,
        y - h,
        x - size * 0.25f,
        y);
  }

  /** A gun: a body and a barrel, left to right, its middle at y. */
  private static void gunMark(Sheet sheet, float x, float y, float side, Palette colour) {
    lines(
        sheet,
        true,
        colour,
        0.9f,
        x,
        y - 0.22f * side,
        x + 0.5f * side,
        y - 0.22f * side,
        x + 0.5f * side,
        y + 0.22f * side,
        x,
        y + 0.22f * side);
    Strokes.line(sheet.thin, x + 0.5f * side, y, x + side, y, colour, 0.9f);
    Strokes.line(
        sheet.thin,
        x + 0.15f * side,
        y - 0.22f * side,
        x + 0.15f * side,
        y - 0.48f * side,
        colour,
        0.9f);
  }

  /**
   * The equipment's mark: two chevrons for the afterburner, two bars for the brake, an arc for the
   * jump, two rings for the shield's pulse.
   */
  private static void kitMark(
      Sheet sheet, Ability kit, float x, float y, float side, Palette colour) {
    switch (kit) {
      case AFTERBURNER -> {
        lines(
            sheet,
            false,
            colour,
            0.95f,
            x,
            y - 0.45f * side,
            x + 0.4f * side,
            y,
            x,
            y + 0.45f * side);
        lines(
            sheet,
            false,
            colour,
            0.95f,
            x + 0.45f * side,
            y - 0.45f * side,
            x + 0.85f * side,
            y,
            x + 0.45f * side,
            y + 0.45f * side);
      }
      case BRAKE -> {
        Strokes.line(
            sheet.thin,
            x + 0.3f * side,
            y - 0.45f * side,
            x + 0.3f * side,
            y + 0.45f * side,
            colour,
            0.95f);
        Strokes.line(
            sheet.thin,
            x + 0.7f * side,
            y - 0.45f * side,
            x + 0.7f * side,
            y + 0.45f * side,
            colour,
            0.95f);
      }
      case JUMP ->
          Strokes.arc(
              sheet.thin, x + 0.5f * side, y - 0.3f * side, 0.45f * side, 180, 0, colour, 0.95f);
      case SHIELD_PULSE -> {
        sheet.thin.add(new DrawList.Disc(x + 0.5f * side, y, 0.45f * side, false, colour, 0.95f));
        sheet.thin.add(new DrawList.Disc(x + 0.5f * side, y, 0.2f * side, false, colour, 0.95f));
      }
      case NONE -> {}
    }
  }

  /** The rounds' mark: a bomb with its fuse, a mine with its spikes, or a missile with its fins. */
  private static void roundsMark(
      Sheet sheet, String rounds, float x, float y, float side, Palette colour) {
    switch (rounds) {
      case "mine" -> {
        float cx = x + 0.5f * side;
        sheet.thin.add(new DrawList.Disc(cx, y, 0.26f * side, false, colour, 0.9f));
        for (int i = 0; i < 4; i++) {
          double a = Math.toRadians(45 + 90 * i);
          Strokes.line(
              sheet.thin,
              (float) (cx + 0.3f * side * Math.cos(a)),
              (float) (y + 0.3f * side * Math.sin(a)),
              (float) (cx + 0.48f * side * Math.cos(a)),
              (float) (y + 0.48f * side * Math.sin(a)),
              colour,
              0.9f);
        }
      }
      case "missile" -> {
        lines(
            sheet,
            true,
            colour,
            0.9f,
            x + 0.1f * side,
            y - 0.12f * side,
            x + 0.75f * side,
            y - 0.12f * side,
            x + side,
            y,
            x + 0.75f * side,
            y + 0.12f * side,
            x + 0.1f * side,
            y + 0.12f * side);
        lines(sheet, false, colour, 0.9f, x, y - 0.4f * side, x + 0.25f * side, y - 0.12f * side);
        lines(sheet, false, colour, 0.9f, x, y + 0.4f * side, x + 0.25f * side, y + 0.12f * side);
      }
      default -> {
        sheet.thin.add(
            new DrawList.Disc(
                x + 0.42f * side, y - 0.08f * side, 0.36f * side, false, colour, 0.9f));
        Strokes.line(
            sheet.thin,
            x + 0.68f * side,
            y + 0.18f * side,
            x + 0.95f * side,
            y + 0.45f * side,
            colour,
            0.9f);
      }
    }
  }

  /** A weight: a block narrowing upward with a ring on top. */
  private static void weightMark(Sheet sheet, float x, float y, float side, Palette colour) {
    lines(
        sheet,
        true,
        colour,
        0.75f,
        x + 0.1f * side,
        y - 0.45f * side,
        x + 0.9f * side,
        y - 0.45f * side,
        x + 0.75f * side,
        y + 0.25f * side,
        x + 0.25f * side,
        y + 0.25f * side);
    sheet.thin.add(
        new DrawList.Disc(x + 0.5f * side, y + 0.38f * side, 0.12f * side, false, colour, 0.75f));
  }

  /** An arrow up to the right: the push the engine gives. */
  private static void arrowMark(Sheet sheet, float x, float y, float side, Palette colour) {
    Strokes.line(
        sheet.thin,
        x + 0.1f * side,
        y - 0.4f * side,
        x + 0.9f * side,
        y + 0.4f * side,
        colour,
        0.75f);
    lines(
        sheet,
        false,
        colour,
        0.75f,
        x + 0.45f * side,
        y + 0.4f * side,
        x + 0.9f * side,
        y + 0.4f * side,
        x + 0.9f * side,
        y - 0.05f * side);
  }

  /**
   * Two drawings as one: each list of the second's shapes after the first's list in the same place,
   * so that all the grounds come before all the lines, and the second's texts after the first's.
   */
  static InterfaceDrawing joined(InterfaceDrawing first, InterfaceDrawing second) {
    List<DrawList> shapes = new ArrayList<>();
    for (int i = 0; i < Math.max(first.shapes().size(), second.shapes().size()); i++) {
      DrawList one = i < first.shapes().size() ? first.shapes().get(i) : null;
      DrawList two = i < second.shapes().size() ? second.shapes().get(i) : null;
      DrawList both = new DrawList((one != null ? one : two).lineWidth());
      for (DrawList list : Arrays.asList(one, two)) {
        if (list != null) {
          list.shapes().forEach(both::add);
        }
      }
      shapes.add(both);
    }
    List<InterfaceDrawing.Text> texts = new ArrayList<>(first.texts());
    texts.addAll(second.texts());
    return new InterfaceDrawing(shapes, texts);
  }

  // ------------------------------------------------------------------ helpers

  private static double share(double value, double most) {
    return most <= 0 ? 0 : Math.clamp(value / most, 0, 1);
  }

  private static String caps(String text) {
    return text.strip().toUpperCase(Locale.ROOT);
  }

  private static float width(TextMetrics.Face face, String text, float size) {
    return TextMetrics.width(face, text) * size;
  }

  /** A text's size: the size wished, or smaller to fit the room, but not under the least. */
  private static float fit(
      TextMetrics.Face face, String text, float size, float room, float least) {
    float wide = width(face, text, size);
    return wide <= room || wide == 0 ? size : Math.max(least, size * room / wide);
  }

  /** The shapes and texts being composed: the grounds first, then the lines, then the thick. */
  private static final class Sheet {
    final DrawList ground;
    final DrawList thin;
    final DrawList thick;
    final List<InterfaceDrawing.Text> texts = new ArrayList<>();
    final float scale;
    final float textScale;

    /**
     * @param scale the size the panels and dials are drawn at
     * @param textScale the size the lines of text are drawn at
     */
    Sheet(float scale, float textScale) {
      this.scale = scale;
      this.textScale = textScale;
      this.ground = new DrawList(1.5f * scale);
      this.thin = new DrawList(1.5f * scale);
      this.thick = new DrawList(3f * scale);
    }

    void text(
        String text,
        float left,
        float top,
        float size,
        TextMetrics.Face face,
        Palette colour,
        float strength) {
      if (!text.isEmpty()) {
        texts.add(new InterfaceDrawing.Text(text, left, top, size, face, colour, strength));
      }
    }

    InterfaceDrawing done() {
      return new InterfaceDrawing(List.of(ground, thin, thick), texts);
    }
  }
}
