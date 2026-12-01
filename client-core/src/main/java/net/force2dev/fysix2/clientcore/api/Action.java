package net.force2dev.fysix2.clientcore.api;

/** What a player can do in a match, whichever key or button does it (FX_R02.05). */
public enum Action {
  /** Rotate counter-clockwise. */
  TURN_LEFT("Sväng vänster"),
  /** Rotate clockwise. */
  TURN_RIGHT("Sväng höger"),
  /** Run the engine. */
  THRUST("Gas"),
  /** Turn the nose against the direction of travel while held (FX_R02.15). */
  RETRO("Vänd mot färden"),
  /** Fire the primary weapon. */
  FIRE("Skjut"),
  /** Use the ability: afterburner or brake. */
  ABILITY("Förmåga"),
  /** Fire the weapon in the second mount, such as the bomb (FX_R06.04.07). */
  SECONDARY("Andra vapnet"),
  /** Zoom all the way out while held (FX_R08.11). */
  ZOOM_FULL("Zooma ut helt"),
  /** Zoom in while held. */
  ZOOM_IN("Zooma in"),
  /** Zoom out while held. */
  ZOOM_OUT("Zooma ut");

  private final String label;

  Action(String label) {
    this.label = label;
  }

  /**
   * The name shown in the menus.
   *
   * @return the name in Swedish
   */
  public String label() {
    return label;
  }
}
