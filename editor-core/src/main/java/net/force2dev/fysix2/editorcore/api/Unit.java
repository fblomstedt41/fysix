package net.force2dev.fysix2.editorcore.api;

/** The unit a field of the level format is given in (docs/adr/0004). */
public enum Unit {
  /** No unit: a name, a choice, a yes or no, a count or a pure number. */
  NONE(""),
  /** A length, in world units. */
  E("e"),
  /** A speed. */
  E_PER_SECOND("e/s"),
  /** An acceleration, such as a pull of gravity. */
  E_PER_SECOND_SQUARED("e/s²"),
  /** A time. */
  SECONDS("s"),
  /** An angle, counter-clockwise from the x axis. */
  DEGREES("°"),
  /** A share lost per second. */
  PER_SECOND("/s"),
  /** A share of something, 1 being the whole. */
  SHARE(""),
  /** A factor on a tuning value, 1 being the standard. */
  FACTOR("×"),
  /** A mass, in mass units, which only matter relative to each other. */
  MASS("mass"),
  /** Hull or shield points. */
  POINTS("points"),
  /** Hull and shield points per second. */
  POINTS_PER_SECOND("points/s"),
  /** A turning speed. */
  DEGREES_PER_SECOND("°/s"),
  /** An impulse, such as a blast's push: mass units times e/s. */
  IMPULSE("mass·e/s");

  private final String symbol;

  Unit(String symbol) {
    this.symbol = symbol;
  }

  /**
   * How the unit is written after a value.
   *
   * @return the symbol, empty for a value without one
   */
  public String symbol() {
    return symbol;
  }
}
