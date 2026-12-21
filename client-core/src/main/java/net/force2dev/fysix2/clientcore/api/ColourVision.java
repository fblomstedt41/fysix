package net.force2dev.fysix2.clientcore.api;

import net.force2dev.fysix2.format.api.SettingsDef;

/**
 * The colours the game is drawn in, chosen for the player's colour vision (FX_R16.10,
 * docs/adr/0100). Each choice keeps the eight roles of {@link Palette} and each colour in its
 * family (mint stays a green, indigo a blue-violet), and moves the four players' colours and the
 * red so that they stay apart for that colour vision. The ground, the solid blue and the white do
 * not change. The players are told apart by their marks as well, whatever the colours.
 */
public enum ColourVision {
  /** Style B's colours as the customer chose them. */
  NORMAL(
      SettingsDef.NORMAL_COLOURS,
      Palette.MINT.rgb(),
      Palette.YELLOW.rgb(),
      Palette.ROSE.rgb(),
      Palette.INDIGO.rgb(),
      Palette.RED.rgb()),
  /**
   * For red-green colour blindness, the common kinds (protanopia and deuteranopia): the players
   * kept apart by lightness and by blue against yellow, which such vision still tells apart.
   */
  RED_GREEN("redGreen", 0x69E3AC, 0xFFFF40, 0xE7037E, 0x4368FF, 0xF1130D),
  /** For blue-yellow colour blindness (tritanopia): the players kept apart by red against green. */
  BLUE_YELLOW("blueYellow", 0x1EC844, 0xF5DB00, 0xFF6ACD, 0x726ECF, 0xEF0000);

  private final String id;
  private final int mint;
  private final int yellow;
  private final int rose;
  private final int indigo;
  private final int red;

  ColourVision(String id, int mint, int yellow, int rose, int indigo, int red) {
    this.id = id;
    this.mint = mint;
    this.yellow = yellow;
    this.rose = rose;
    this.indigo = indigo;
    this.red = red;
  }

  /**
   * The word for the choice in the settings file.
   *
   * @return {@code normal}, {@code redGreen} or {@code blueYellow}
   */
  public String id() {
    return id;
  }

  /**
   * The choice a word of the settings file names.
   *
   * @param id the word
   * @return the choice; {@link #NORMAL} for a word that names none
   */
  public static ColourVision of(String id) {
    for (ColourVision vision : values()) {
      if (vision.id.equals(id)) {
        return vision;
      }
    }
    return NORMAL;
  }

  /**
   * The colour a role is drawn in, for this colour vision.
   *
   * @param colour the role
   * @return 0xRRGGBB
   */
  public int rgb(Palette colour) {
    return switch (colour) {
      case MINT -> mint;
      case YELLOW -> yellow;
      case ROSE -> rose;
      case INDIGO -> indigo;
      case RED -> red;
      case BACKGROUND, SOLID, WHITE -> colour.rgb();
    };
  }

  /**
   * The red part of a role's colour.
   *
   * @param colour the role
   * @return 0 to 1
   */
  public float red(Palette colour) {
    return ((rgb(colour) >> 16) & 0xFF) / 255f;
  }

  /**
   * The green part of a role's colour.
   *
   * @param colour the role
   * @return 0 to 1
   */
  public float green(Palette colour) {
    return ((rgb(colour) >> 8) & 0xFF) / 255f;
  }

  /**
   * The blue part of a role's colour.
   *
   * @param colour the role
   * @return 0 to 1
   */
  public float blue(Palette colour) {
    return (rgb(colour) & 0xFF) / 255f;
  }
}
