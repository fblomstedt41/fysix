package net.force2dev.fysix2.clientcore.api;

/**
 * The game's sounds, each its own (FX_R15.02). Each is made from a parameter file and lies as a
 * file under {@code assets/sounds}, named by its id, that can be replaced (FX_R15.10, FX_R15.11).
 */
public enum Sound {
  /** The engine: one sound for as long as the ship lives, following the throttle (FX_R15.01). */
  ENGINE("engine"),
  /** A shot fired. */
  SHOT("shot"),
  /** A hit on the shield. */
  SHIELD_HIT("shield-hit"),
  /** A hit on the hull. */
  HULL_HIT("hull-hit"),
  /** A ship hitting a wall or a body. */
  CONTACT("contact"),
  /** Two ships running into each other. */
  BUMP("bump"),
  /** A ship destroyed. */
  EXPLOSION("explosion"),
  /** A ship landing. */
  LANDING("landing"),
  /** A destroyed ship coming back. */
  RESPAWN("respawn"),
  /** The warning for a hull that is nearly gone. */
  LOW_HULL("warning-hull"),
  /** The warning for a tank that is nearly empty. */
  LOW_FUEL("warning-fuel"),
  /** A wave of the mode Waves coming in: heard by all, from no side (FX_R09.01.04). */
  WAVE("wave"),
  /** Moving through a menu. */
  MENU_MOVE("menu-move"),
  /** Choosing in a menu. */
  MENU_CHOOSE("menu-choose"),
  /** Going back in a menu. */
  MENU_BACK("menu-back"),
  /** A character typed on a mission's message board (FX_R10.07). */
  TYPE("type");

  private final String id;

  Sound(String id) {
    this.id = id;
  }

  /**
   * The name of the sound's files: {@code sounds/<id>.json} and {@code sounds/<id>.wav}.
   *
   * @return the id
   */
  public String id() {
    return id;
  }
}
