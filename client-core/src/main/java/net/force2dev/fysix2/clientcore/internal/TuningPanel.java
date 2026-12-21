package net.force2dev.fysix2.clientcore.internal;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.TuningSet;

/**
 * The developer panel's list of tuning values: which one is selected and what each is now
 * (FX_R16.11). Changing a value here does not change anything by itself; the change is returned so
 * that the program can send it to the simulation as a command or apply it to the client.
 */
public final class TuningPanel {

  /**
   * A change the player asked for.
   *
   * @param name the name of the value
   * @param value the new value
   */
  public record Change(String name, double value) {}

  /** One notch is five percent. */
  private static final double NOTCH = 1.05;

  /** The first notch up from zero. */
  private static final double ZERO_NOTCH = 0.01;

  private final List<String> names = new ArrayList<>();
  private final List<Double> values = new ArrayList<>();
  private final List<Double> bases = new ArrayList<>();
  private final List<Integer> notches = new ArrayList<>();
  private final java.util.function.Predicate<String> whole;
  private int selected;

  /**
   * Creates a panel listing every value of a tuning set, in file order.
   *
   * @param tuning the tuning data
   */
  public TuningPanel(TuningSet tuning) {
    this(tuning, name -> false);
  }

  /**
   * Creates a panel listing every value of a tuning set, in file order, of which some are taken
   * only as whole numbers and move by one a notch.
   *
   * @param tuning the tuning data
   * @param whole tells, by name, whether a value is taken only as a whole number
   */
  public TuningPanel(TuningSet tuning, java.util.function.Predicate<String> whole) {
    this.whole = whole;
    for (Map.Entry<String, Double> entry : tuning.values().entrySet()) {
      names.add(entry.getKey());
      values.add(entry.getValue());
      bases.add(entry.getValue());
      notches.add(0);
    }
  }

  /** Selects the previous value, wrapping at the top. */
  public void up() {
    selected = (selected + names.size() - 1) % names.size();
  }

  /** Selects the next value, wrapping at the bottom. */
  public void down() {
    selected = (selected + 1) % names.size();
  }

  /**
   * Changes the selected value by one notch: five percent up or down. The value is its base value
   * times 1.05 to the power of the number of notches, kept to four significant digits, so as many
   * notches down as up gives the base value back exactly. A value never reaches zero or changes
   * sign this way. A base value of zero goes to 0.01 on the first notch up and grows from there. A
   * value taken only as a whole number moves by one a notch instead, and stays at one below that,
   * the notches still counted, so that here too as many notches down as up give it back
   * (docs/adr/0088).
   *
   * @param direction +1 to raise, -1 to lower
   * @return the change to carry out
   */
  public Change adjust(int direction) {
    int notch = notches.get(selected) + (direction > 0 ? 1 : -1);
    double base = bases.get(selected);
    if (base == 0 && notch < 0) {
      notch = 0;
    }
    notches.set(selected, notch);
    double changed;
    if (notch == 0) {
      changed = base;
    } else if (whole.test(names.get(selected))) {
      changed = StrictMath.max(1, base + notch);
    } else {
      double raw =
          base == 0 ? ZERO_NOTCH * Math.pow(NOTCH, notch - 1) : base * Math.pow(NOTCH, notch);
      changed = new BigDecimal(raw).round(new MathContext(4)).doubleValue();
    }
    values.set(selected, changed);
    return new Change(names.get(selected), changed);
  }

  /**
   * Sets a value that was changed some other way than through the panel, so that the panel shows
   * what is in use. The value becomes the base that later notches are counted from.
   *
   * @param name the name of the value
   * @param value the value now in use
   */
  public void show(String name, double value) {
    int index = names.indexOf(name);
    if (index < 0) {
      throw new IllegalArgumentException("the panel has no value named " + name);
    }
    values.set(index, value);
    bases.set(index, value);
    notches.set(index, 0);
  }

  /**
   * The index of the selected value.
   *
   * @return 0 to {@link #size()} - 1
   */
  public int selected() {
    return selected;
  }

  /**
   * The number of values listed.
   *
   * @return the size of the list
   */
  public int size() {
    return names.size();
  }

  /**
   * The name of a value.
   *
   * @param index 0 to {@link #size()} - 1
   * @return the name
   */
  public String name(int index) {
    return names.get(index);
  }

  /**
   * The current value.
   *
   * @param index 0 to {@link #size()} - 1
   * @return the value
   */
  public double value(int index) {
    return values.get(index);
  }
}
