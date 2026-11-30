package net.force2dev.fysix2.clientcore.api;

/**
 * The eight base colours of the game's line graphics (FX_R14.19). Everything drawn uses one of
 * these, varied only in strength. Besides what each is named for, four of them are the colours of
 * players 1 to 4 in a duel: {@link #SHIP}, {@link #FLAME}, {@link #LIGHT} and {@link #EMBER}
 * (docs/adr/0031). There are never more than eight.
 */
public enum Palette {
  /** Empty space. */
  BACKGROUND(0.00f, 0.00f, 0.02f),
  /** Walls. */
  WALL(0.25f, 0.55f, 0.95f),
  /** Planets and moons. */
  BODY(0.80f, 0.62f, 0.35f),
  /** The player's ship. */
  SHIP(0.35f, 1.00f, 0.55f),
  /** Fresh exhaust. */
  FLAME(1.00f, 0.95f, 0.60f),
  /** Cooling exhaust. */
  EMBER(1.00f, 0.35f, 0.15f),
  /** Old exhaust and loose rock. */
  SMOKE(0.50f, 0.50f, 0.55f),
  /** Stars and text. */
  LIGHT(0.90f, 0.92f, 1.00f);

  private final float red;
  private final float green;
  private final float blue;

  Palette(float red, float green, float blue) {
    this.red = red;
    this.green = green;
    this.blue = blue;
  }

  /**
   * The red part.
   *
   * @return 0 to 1
   */
  public float red() {
    return red;
  }

  /**
   * The green part.
   *
   * @return 0 to 1
   */
  public float green() {
    return green;
  }

  /**
   * The blue part.
   *
   * @return 0 to 1
   */
  public float blue() {
    return blue;
  }
}
