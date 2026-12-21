package net.force2dev.fysix2.sim.api;

/**
 * The controls of one player for one simulation step.
 *
 * <p>Humans, bots, replays and remote players all reach the simulation as this record, so a bot
 * cannot do anything a player cannot (FX_R12.01).
 *
 * @param turn rotation command from -1 (full left, counter-clockwise) to +1 (full right, clockwise)
 * @param thrust throttle from 0 (off) to 1 (full)
 * @param buttons bit set of held action buttons, see the {@code BUTTON_} constants
 * @param aimAngle desired heading in radians for "point there" steering, counter-clockwise from the
 *     positive x axis; {@link Float#NaN} when the player steers with {@code turn}. When set, {@code
 *     turn} is ignored
 */
public record PlayerInput(float turn, float thrust, int buttons, float aimAngle) {

  /** Primary weapon. */
  public static final int BUTTON_FIRE = 1;

  /** Secondary weapon. */
  public static final int BUTTON_SECONDARY = 1 << 1;

  /** Ability: brake, afterburner or jump, depending on the loadout. */
  public static final int BUTTON_ABILITY = 1 << 2;

  /** Tether or tractor beam. */
  public static final int BUTTON_TETHER = 1 << 3;

  /**
   * The side thrusters push the ship to its left, for a class that has them (FX_R03.14,
   * docs/adr/0112).
   */
  public static final int BUTTON_SIDE_LEFT = 1 << 4;

  /**
   * The side thrusters push the ship to its right, for a class that has them (FX_R03.14,
   * docs/adr/0112).
   */
  public static final int BUTTON_SIDE_RIGHT = 1 << 5;

  /**
   * Every button there is. A new button is a new constant and a new bit here; bits outside are
   * refused, so that an input can never carry something no version of the game gave a meaning.
   */
  private static final int ALL_BUTTONS =
      BUTTON_FIRE
          | BUTTON_SECONDARY
          | BUTTON_ABILITY
          | BUTTON_TETHER
          | BUTTON_SIDE_LEFT
          | BUTTON_SIDE_RIGHT;

  /** No controls touched. */
  public static final PlayerInput NONE = new PlayerInput(0f, 0f, 0, Float.NaN);

  /** Rejects values outside the documented ranges, so bad input fails at the boundary. */
  public PlayerInput {
    if (!(turn >= -1f && turn <= 1f)) {
      throw new IllegalArgumentException("turn must be within [-1, 1]: " + turn);
    }
    if (!(thrust >= 0f && thrust <= 1f)) {
      throw new IllegalArgumentException("thrust must be within [0, 1]: " + thrust);
    }
    if (Float.isInfinite(aimAngle)) {
      throw new IllegalArgumentException("aimAngle must be finite or NaN");
    }
    if ((buttons & ~ALL_BUTTONS) != 0) {
      throw new IllegalArgumentException(
          "buttons holds bits that are no button: " + Integer.toBinaryString(buttons));
    }
  }

  /**
   * Tells whether a button is held.
   *
   * @param button one of the {@code BUTTON_} constants
   * @return true when the bit is set
   */
  public boolean isHeld(int button) {
    return (buttons & button) != 0;
  }

  /**
   * Tells whether the player steers by pointing.
   *
   * @return true when {@link #aimAngle} is set
   */
  public boolean hasAim() {
    return !Float.isNaN(aimAngle);
  }
}
