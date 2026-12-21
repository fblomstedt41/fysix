package net.force2dev.fysix2.clientcore.api;

/**
 * The eight base colours of the game's line graphics (FX_R14.19), in the style chosen for W9, "made
 * for the glow" (docs/adr/0099, docs/adr/0100). Everything drawn uses one of these, varied only in
 * strength. Each is named for its colour and has a role: four are the players' own and belong to no
 * enemy and to nothing shared, so that colour alone already tells a player apart; the players'
 * marks tell them apart by shape as well. There are never more than eight.
 */
public enum Palette {
  /** Empty space: a deep blue-black, a little above black so that a glow has a ground to lie on. */
  BACKGROUND(0x05040F),
  /** Everything solid: walls, planets and moons, told apart by their shape. */
  SOLID(0x3399E0),
  /** Player 1. */
  MINT(0x59F2A6),
  /** Player 2, fresh exhaust, suns and the chosen row of a menu. */
  YELLOW(0xFFDB40),
  /** Player 3. */
  ROSE(0xF26B99),
  /** Player 4. */
  INDIGO(0x7366FF),
  /** The computer's ships and shots, danger and warnings, and cooling exhaust. */
  RED(0xFF4C26),
  /**
   * Text, stars and everything shared, such as a pad open to all. Drawn faint, it is the grey of
   * old exhaust, smoke and loose rock.
   */
  WHITE(0xEBF0FF);

  /** How much fainter white is drawn where it stands for grey. */
  public static final float GREY = 0.55f;

  private final int rgb;

  Palette(int rgb) {
    this.rgb = rgb;
  }

  /**
   * The colour as one number, red in the high byte.
   *
   * @return 0xRRGGBB
   */
  public int rgb() {
    return rgb;
  }

  /**
   * The red part.
   *
   * @return 0 to 1
   */
  public float red() {
    return ((rgb >> 16) & 0xFF) / 255f;
  }

  /**
   * The green part.
   *
   * @return 0 to 1
   */
  public float green() {
    return ((rgb >> 8) & 0xFF) / 255f;
  }

  /**
   * The blue part.
   *
   * @return 0 to 1
   */
  public float blue() {
    return (rgb & 0xFF) / 255f;
  }
}
