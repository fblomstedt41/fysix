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
  private int selected;

  /**
   * Creates a panel listing every value of a tuning set, in file order.
   *
   * @param tuning the tuning data
   */
  public TuningPanel(TuningSet tuning) {
    for (Map.Entry<String, Double> entry : tuning.values().entrySet()) {
      names.add(entry.getKey());
      values.add(entry.getValue());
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
   * Changes the selected value by one notch: five percent up or down, kept to four significant
   * digits. A value never reaches zero or changes sign this way, so the panel cannot produce a
   * value the game has no meaning for. A value that is zero goes to 0.01 and back.
   *
   * @param direction +1 to raise, -1 to lower
   * @return the change to carry out
   */
  public Change adjust(int direction) {
    double current = values.get(selected);
    double changed;
    if (current == 0) {
      changed = direction > 0 ? ZERO_NOTCH : 0;
    } else if (current == ZERO_NOTCH && direction < 0) {
      changed = 0;
    } else {
      double raw = direction > 0 ? current * NOTCH : current / NOTCH;
      changed = new BigDecimal(raw).round(new MathContext(4)).doubleValue();
    }
    values.set(selected, changed);
    return new Change(names.get(selected), changed);
  }

  /**
   * Sets a value that was changed some other way than through the panel, so that the panel shows
   * what is in use.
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
