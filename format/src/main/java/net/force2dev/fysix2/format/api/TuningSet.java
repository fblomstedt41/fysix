package net.force2dev.fysix2.format.api;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The named numbers that decide how the game feels: thrust, turn rate, bounce and so on
 * (FX_R01.07). They live in a data file and can be changed while the game runs.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param values name to value, in file order
 */
public record TuningSet(int formatVersion, Map<String, Double> values) {

  /** Copies the values, keeping their order. */
  public TuningSet {
    values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
  }

  /**
   * Looks up a value that must exist.
   *
   * @param name the name of the value, for example {@code "ship.thrustAccel"}
   * @return the value
   * @throws FormatException when the name is missing, so that a typo cannot pass silently
   */
  public double value(String name) {
    Double value = values.get(name);
    if (value == null) {
      throw new FormatException("tuning", "missing tuning value '" + name + "'");
    }
    return value;
  }

  /**
   * Returns a copy with one value changed or added.
   *
   * @param name the name of the value
   * @param value the new value
   * @return the changed set; this one is untouched
   */
  public TuningSet with(String name, double value) {
    Map<String, Double> changed = new LinkedHashMap<>(values);
    changed.put(name, value);
    return new TuningSet(formatVersion, changed);
  }
}
