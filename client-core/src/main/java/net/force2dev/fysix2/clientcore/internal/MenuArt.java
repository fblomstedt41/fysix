package net.force2dev.fysix2.clientcore.internal;

import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;

/**
 * The line art behind the main menu (docs/adr/0100, style B): a planet with its soft rim and the
 * edge of its pull, a moon on its orbit, and a ship slinging past with its exhaust behind it. It
 * stands to the right, clear of the menu's rows, and is drawn in the world's own colours and lines.
 */
final class MenuArt {

  /** Where the planet stands, as shares of the window's width and height. */
  private static final double PLANET_X = 0.74;

  private static final double PLANET_Y = 0.42;

  /** The planet's radius, in pixels at the reference height. */
  private static final double PLANET_RADIUS = 150;

  /** How far the planet's pull reaches and how far out its moon goes, in planet radii. */
  private static final double REACH = 2.3;

  private static final double ORBIT = 1.7;

  /** Where on its orbit the moon is, in radians, and its radius in pixels at reference height. */
  private static final double MOON_ANGLE = 2.4;

  private static final double MOON_RADIUS = 18;

  /** The ship's outline, nose along x, and how many pixels a unit of it is at reference height. */
  private static final float[][] HULL = {{7, 0}, {-5, 4.5f}, {-3, 0}, {-5, -4.5f}};

  private static final double HULL_UNIT = 2.2;

  /** The ship's heading in radians, and how many dots its exhaust has. */
  private static final double HEADING = -0.35;

  private static final int EXHAUST = 14;

  private MenuArt() {}

  /**
   * The art for a window.
   *
   * @param width the window's width in pixels
   * @param height the window's height in pixels
   * @return the shapes, in the window's pixels
   */
  static DrawList draw(int width, int height) {
    double scale = (double) height / ScreenLayout.REFERENCE_HEIGHT;
    DrawList out = new DrawList(SceneBuilder.lineWidth(scale));
    float cx = (float) (width * PLANET_X);
    float cy = (float) (height * PLANET_Y);
    float r = (float) (PLANET_RADIUS * scale);
    out.add(new DrawList.Disc(cx, cy, r, true, Palette.SOLID, SceneBuilder.BODY_FILL));
    out.add(new DrawList.Disc(cx, cy, r, false, Palette.SOLID, 1f));
    SceneBuilder.addRim(cx, cy, r, scale, out);
    SceneBuilder.addReach(cx, cy, (float) (r * REACH), scale, out);
    float orbit = (float) (r * ORBIT);
    out.add(new DrawList.Disc(cx, cy, orbit, false, Palette.WHITE, 0.18f * Palette.GREY));
    float mx = cx + orbit * (float) Math.cos(MOON_ANGLE);
    float my = cy + orbit * (float) Math.sin(MOON_ANGLE);
    float moon = (float) (MOON_RADIUS * scale);
    out.add(new DrawList.Disc(mx, my, moon, true, Palette.BACKGROUND, 1f));
    out.add(new DrawList.Disc(mx, my, moon, true, Palette.SOLID, SceneBuilder.BODY_FILL));
    out.add(new DrawList.Disc(mx, my, moon, false, Palette.SOLID, 1f));
    SceneBuilder.addRim(mx, my, moon, scale, out);
    ship(cx - r * 1.25f, cy - r * 0.95f, scale, out);
    return out;
  }

  /** The ship, player 1's, with its exhaust aging behind it as exhaust does (FX_R14.07). */
  private static void ship(float sx, float sy, double scale, DrawList out) {
    double cos = Math.cos(HEADING);
    double sin = Math.sin(HEADING);
    for (int i = EXHAUST; i >= 1; i--) {
      double age = (double) i / (EXHAUST + 1);
      double back = (12 + i * 6) * scale;
      out.add(
          new DrawList.Dot(
              (float) (sx - cos * back),
              (float) (sy - sin * back + (i % 3 - 1) * scale),
              (float) (2.5 * scale),
              Particles.colourAt(age),
              Particles.strengthAt(age)));
    }
    float[] xy = new float[HULL.length * 2];
    double unit = HULL_UNIT * scale;
    for (int i = 0; i < HULL.length; i++) {
      xy[i * 2] = (float) (sx + (HULL[i][0] * cos - HULL[i][1] * sin) * unit);
      xy[i * 2 + 1] = (float) (sy + (HULL[i][0] * sin + HULL[i][1] * cos) * unit);
    }
    out.add(new DrawList.Polyline(xy, true, Palette.MINT, 1f));
  }
}
