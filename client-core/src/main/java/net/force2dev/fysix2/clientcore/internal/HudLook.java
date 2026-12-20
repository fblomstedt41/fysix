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

/**
 * Composes the players' heads-up displays in the cockpit look the customer chose on 2026-12-20
 * (docs/adr/0123, docs/adr/0126). Each display is a rounded panel in its corner of the pane:
 *
 * <ul>
 *   <li>a header with the player's name in the player's colour and the speed at the right;
 *   <li>two dials, the hull outside the shield and the energy outside the fuel, each with its
 *       number in the middle and its name under it, a shield in directions as four arcs round the
 *       middle, its front up;
 *   <li>beside the dials, the weapon, the equipment and the second weapon's rounds as marks;
 *   <li>under them, small, the mass and the acceleration (FX_R03.05);
 *   <li>and under a rule, the rest of the display's lines as text: the mode's numbers, the goals.
 * </ul>
 *
 * A display without a ship to read, one destroyed or aboard a mother ship, is the header and its
 * lines. A dial runs red under a quarter, but is told by its shape and name, not its colour
 * (FX_R16.10).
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
  private static final float CARD = 280f;

  /** A dial's outer radius. */
  private static final float RADIUS = 27f;

  /** How far in a dial's inner ring stands. */
  private static final float RING = 8f;

  /** Where the text beside the dials begins, from the panel's left. */
  private static final float BESIDE = 166f;

  /** The rounding of a panel's corners. */
  private static final float CORNER = 10f;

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
   * What a ship's display reads off its dials, in place of the lines after the name that say the
   * same.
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
   * @param weapon the weapon's line
   * @param kit the equipment
   * @param rounds the name of the second weapon's rounds; empty when it has none
   * @param roundsLeft rounds left
   * @param roundsMost the magazine
   * @param mass what the ship weighs now
   * @param acceleration what the engine makes of it
   * @param covers how many of the display's lines after the name the dials stand for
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
      String kit,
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

  /**
   * The dials' names, in the player's language.
   *
   * @param hull the hull
   * @param shield the shield
   * @param energy the energy
   * @param fuel the fuel
   * @param speed the speed
   * @param mass the mass
   * @param acceleration the acceleration
   */
  record Names(
      String hull,
      String shield,
      String energy,
      String fuel,
      String speed,
      String mass,
      String acceleration) {}

  /**
   * The displays of a pane.
   *
   * @param blocks the displays
   * @param gauges each display's dials, in the same order; null for one without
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
      List<HudBlock> blocks,
      List<Gauges> gauges,
      Names names,
      int width,
      int height,
      double textScale,
      float ground,
      List<float[]> inPlay) {
    float s = new ScreenLayout.Hud(width, height, textScale).scale();
    Sheet sheet = new Sheet(unit(blocks.size(), height, s), s);
    for (int b = 0; b < blocks.size(); b++) {
      block(sheet, blocks.get(b), gauges.get(b), names, width, height, ground, inPlay);
    }
    return sheet.done();
  }

  /**
   * Where the displays of a pane stand: each panel's rectangle.
   *
   * @param blocks the displays
   * @param gauges each display's dials, in the same order; null for one without
   * @param width the pane's width in pixels
   * @param height the pane's height in pixels
   * @param textScale the player's text size (FX_R16.15)
   * @return each rectangle's left, bottom, right and top, in pixels from the bottom left corner
   */
  static List<float[]> boxes(
      List<HudBlock> blocks, List<Gauges> gauges, int width, int height, double textScale) {
    float s = new ScreenLayout.Hud(width, height, textScale).scale();
    float u = unit(blocks.size(), height, s);
    List<float[]> boxes = new ArrayList<>();
    for (int b = 0; b < blocks.size(); b++) {
      boxes.add(frame(blocks.get(b), gauges.get(b), width, height, u, s));
    }
    return boxes;
  }

  /**
   * The size a pane's panels and dials are drawn at: the text's, or smaller in a crowded pane. The
   * lines of text under the dials keep the text's size.
   */
  private static float unit(int blocks, int height, float s) {
    return blocks >= 3 || height / s < LOW_PANE ? s * CROWDED : s;
  }

  /**
   * A display's panel: left, bottom, right and top.
   *
   * @param u the size its panel and dials are drawn at
   * @param s the size its lines of text are drawn at
   */
  private static float[] frame(
      HudBlock block, Gauges gauges, int width, int height, float u, float s) {
    float wide = gauges != null ? CARD * u : ScreenLayout.Hud.BLOCK_WIDTH * s + 2 * PAD * u;
    for (String line : rest(block, gauges)) {
      wide = Math.max(wide, TextMetrics.width(line) * s + 2 * PAD * u);
    }
    float high = (2 * PAD + HEADER) * u + (gauges != null ? Dials.of(u, s).height() : 0);
    high += rest(block, gauges).size() * TextMetrics.LINE_HEIGHT * s;
    float margin = ScreenLayout.Hud.MARGIN * s;
    float left = block.corner() % 2 == 1 ? width - margin - wide : margin;
    float top = block.corner() >= 2 ? margin + high : height - margin;
    return new float[] {left, top - high, left + wide, top};
  }

  /** The lines of a display that are shown as text: those after the name the dials do not say. */
  private static List<String> rest(HudBlock block, Gauges gauges) {
    List<String> lines = block.lines();
    int from = 1 + (gauges != null ? gauges.covers() : 0);
    return from >= lines.size() ? List.of() : lines.subList(from, lines.size());
  }

  private static void block(
      Sheet sheet,
      HudBlock block,
      Gauges gauges,
      Names names,
      int width,
      int height,
      float ground,
      List<float[]> inPlay) {
    float s = sheet.scale;
    float[] box = frame(block, gauges, width, height, s, sheet.textScale);
    float left = box[0];
    float bottom = box[1];
    float wide = box[2] - box[0];
    float top = box[3];
    // The ground, faded as the radar fades where a ship or a shot is under it (the W9 image
    // review's D1).
    List<DrawList.Panel> panels =
        Strokes.fill(left, bottom, wide, top - bottom, CORNER * s, Palette.BACKGROUND, ground);
    boolean over =
        Backdrops.overAny(
            new DrawList.Panel(left, bottom, wide, top - bottom, Palette.BACKGROUND, ground),
            inPlay);
    for (DrawList.Panel panel : panels) {
      sheet.ground.add(over ? Backdrops.faded(panel) : panel);
    }
    Strokes.outline(sheet.thin, left, bottom, wide, top - bottom, CORNER * s, block.colour(), 0.6f);
    float in = left + PAD * s;
    float right = left + wide - PAD * s;
    float y = top - PAD * s;
    // The header: the name in the player's colour, and the speed.
    float speedWidth = 0;
    if (gauges != null) {
      String speed = caps(names.speed() + " " + Texts.number(gauges.speed(), 0));
      float size = Math.max(LEAST * sheet.textScale, 0.68f * s);
      speedWidth = width(TextMetrics.Face.HEADING, speed, size);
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
    float room = right - in - (speedWidth > 0 ? speedWidth + 10 * s : 0);
    sheet.text(
        name,
        in,
        y,
        fit(TextMetrics.Face.HEADING, name, 0.92f * s, room, LEAST * sheet.textScale),
        TextMetrics.Face.HEADING,
        block.lineColour(0),
        1f);
    y -= HEADER * s;
    Strokes.line(sheet.thin, in, y + 3 * s, right, y + 3 * s, block.colour(), 0.3f);
    if (gauges != null) {
      dials(sheet, block, gauges, names, left, y, right);
      y -= Dials.of(s, sheet.textScale).height();
    }
    List<String> rest = rest(block, gauges);
    for (int i = 0; i < rest.size(); i++) {
      sheet.text(
          rest.get(i),
          in,
          y,
          sheet.textScale,
          TextMetrics.Face.BODY,
          block.lineColour(1 + (gauges != null ? gauges.covers() : 0) + i),
          0.95f);
      y -= TextMetrics.LINE_HEIGHT * sheet.textScale;
    }
  }

  /**
   * The sizes of the dials' part: its texts never under {@link #LEAST} of the text's size, so that
   * their letters stand whole and apart, and its rows placed by those sizes.
   */
  private record Dials(
      float r, float number, float small, float label, float column, float height) {

    static Dials of(float u, float s) {
      float least = LEAST * s;
      float r = RADIUS * u;
      float number = Math.max(least, 1.0f * u);
      float small = Math.max(least, 0.6f * u);
      float label = Math.max(least, 0.55f * u);
      float column = Math.max(least, 0.8f * u);
      float line = TextMetrics.LINE_HEIGHT;
      // As high as the dials with their names, or the five lines beside them if those are higher.
      float height =
          Math.max(8 * u + 2 * r + 2 * u + 2 * line * label + 3 * u, 6 * u + 5 * line * column);
      return new Dials(r, number, small, label, column, height);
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

  /** The two dials and what stands beside them. */
  private static void dials(
      Sheet sheet, HudBlock block, Gauges g, Names names, float left, float top, float right) {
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
    // Beside the dials, in the body's face, which keeps small letters apart: the weapon, the
    // equipment, the rounds, and what the ship weighs and what the engine makes of it (FX_R03.05).
    float x = left + BESIDE * u;
    float room = right - x;
    float line = TextMetrics.LINE_HEIGHT * d.column();
    float y = top - 4 * u;
    column(sheet, g.weapon(), x, y, d.column(), room, 0.95f);
    y -= line;
    column(sheet, g.kit(), x, y, d.column(), room, 0.8f);
    y -= line;
    if (!g.rounds().isEmpty()) {
      rounds(sheet, block, g, d, x, y, room);
      y -= line;
    }
    column(sheet, names.mass() + " " + Texts.number(g.mass(), 1), x, y, d.column(), room, 0.65f);
    y -= line;
    column(
        sheet,
        names.acceleration() + " " + Texts.number(g.acceleration(), 0),
        x,
        y,
        d.column(),
        room,
        0.65f);
  }

  private static void column(
      Sheet sheet, String text, float x, float top, float size, float room, float strength) {
    sheet.text(
        text,
        x,
        top,
        fit(TextMetrics.Face.BODY, text, size, room, LEAST * sheet.textScale),
        TextMetrics.Face.BODY,
        Palette.WHITE,
        strength);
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

  /** The second weapon's rounds: their name and a mark for each, hollow for those spent. */
  private static void rounds(
      Sheet sheet, HudBlock block, Gauges g, Dials d, float x, float top, float room) {
    float u = sheet.scale;
    String name = g.rounds();
    float size = d.column();
    float nameWidth = width(TextMetrics.Face.BODY, name, size);
    float step = 10 * u;
    float marks = Math.min(g.roundsMost(), MOST_MARKS);
    if (g.roundsMost() > MOST_MARKS || nameWidth + 10 * u + marks * step > room) {
      column(sheet, name + " " + g.roundsLeft(), x, top, size, room, 0.8f);
      return;
    }
    sheet.text(name, x, top, size, TextMetrics.Face.BODY, Palette.WHITE, 0.8f);
    float mx = x + nameWidth + 10 * u;
    float my = top - 0.32f * TextMetrics.LINE_HEIGHT * size;
    for (int i = 0; i < g.roundsMost(); i++) {
      sheet.thin.add(
          new DrawList.Disc(
              mx + i * step,
              my,
              3.5f * u,
              i < g.roundsLeft(),
              block.colour(),
              i < g.roundsLeft() ? 0.95f : 0.4f));
    }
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
