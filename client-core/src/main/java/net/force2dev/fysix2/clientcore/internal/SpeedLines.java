package net.force2dev.fysix2.clientcore.internal;

import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.sim.api.ShipState;

/**
 * Speed lines (FX_R14.15, the visual half): short faint lines along a player's ship's way,
 * streaming past it, after a successful sling and while the ship flies faster than the soft limit
 * of speed. The more over the limit, and the fresher the sling, the more lines and the stronger.
 *
 * <p>The sound half, the rising tone, is {@code AudioDirector}'s.
 */
public final class SpeedLines {

  /** The most lines round a ship at once. */
  static final int LINES = 8;

  /** How strongly a line is drawn at full. */
  static final float STRENGTH = 0.55f;

  /** A line is this many pixels long at the reference height at full, half as long at least. */
  private static final double LENGTH = 46;

  /** The lines lie within this many of the ship's drawn lengths of it, across its way and along. */
  private static final double ACROSS = 2.2;

  private static final double ALONG = 3.0;

  /** A line streams past the ship and starts again this many times a second. */
  private static final double PASSES = 2.5;

  private final double[] slingLeft;
  private double time;

  /**
   * Creates the speed lines of a match.
   *
   * @param players the number of players' slots
   */
  public SpeedLines(int players) {
    slingLeft = new double[players];
  }

  /**
   * A player's ship has got a sling's bonus: its lines are shown for {@code speedLines.seconds},
   * fading.
   *
   * @param slot the player's slot
   * @param tuning the client's values
   */
  public void sling(int slot, ClientTuning tuning) {
    if (slot >= 0 && slot < slingLeft.length) {
      slingLeft[slot] = tuning.speedLinesSeconds();
    }
  }

  /**
   * Lets time pass.
   *
   * @param seconds time passed
   */
  public void update(double seconds) {
    time += seconds;
    for (int slot = 0; slot < slingLeft.length; slot++) {
      slingLeft[slot] = Math.max(0, slingLeft[slot] - seconds);
    }
  }

  /**
   * How strongly a player's ship shows its speed now: the fresher share of a sling, or how far over
   * the soft limit it flies, whichever is more.
   *
   * @param slot the player's slot
   * @param ship the ship
   * @param softCap the soft limit of speed, in e/s; infinite under rules without one
   * @param tuning the client's values
   * @return 0 (no lines) to 1
   */
  public double share(int slot, ShipState ship, double softCap, ClientTuning tuning) {
    double sling =
        slot < slingLeft.length && tuning.speedLinesSeconds() > 0
            ? slingLeft[slot] / tuning.speedLinesSeconds()
            : 0;
    double over = Math.hypot(ship.velocityX(), ship.velocityY()) - softCap;
    double fast =
        over > 0 && tuning.speedLinesFullOver() > 0
            ? Math.min(1, over / tuning.speedLinesFullOver())
            : over > 0 ? 1 : 0;
    return Math.max(sling, fast);
  }

  /**
   * Adds a ship's lines: as many of {@link #LINES} as its share, each along its way, streaming
   * backward past it.
   *
   * @param ship the ship
   * @param share how strongly it shows its speed, 0 to 1
   * @param x the ship's middle on the screen
   * @param y the ship's middle on the screen
   * @param shipPixels how long the ship is drawn, in pixels
   * @param scale the screen's size against the reference screen
   * @param out receives the lines
   */
  public void add(
      ShipState ship,
      double share,
      float x,
      float y,
      double shipPixels,
      double scale,
      DrawList out) {
    if (share <= 0) {
      return;
    }
    double speed = Math.hypot(ship.velocityX(), ship.velocityY());
    double dirX = speed > 1 ? ship.velocityX() / speed : Math.cos(ship.heading());
    double dirY = speed > 1 ? ship.velocityY() / speed : Math.sin(ship.heading());
    double size = Math.max(shipPixels, 8 * scale);
    double length = LENGTH * scale * (0.5 + 0.5 * share);
    int lines = (int) Math.ceil(LINES * share);
    for (int k = 0; k < lines; k++) {
      // Each line has a place across the way of its own, and streams from ahead to behind.
      double across = (((k * 0.618034) % 1.0) * 2 - 1) * ACROSS * size;
      double phase = (time * PASSES + k * 0.381966) % 1.0;
      double along = (1 - 2 * phase) * ALONG * size;
      double fromX = x + dirX * along - dirY * across;
      double fromY = y + dirY * along + dirX * across;
      out.add(
          new DrawList.Polyline(
              new float[] {
                (float) fromX,
                (float) fromY,
                (float) (fromX - dirX * length),
                (float) (fromY - dirY * length)
              },
              false,
              Palette.WHITE,
              (float) (STRENGTH * share)));
    }
  }
}
