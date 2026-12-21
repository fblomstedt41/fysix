package net.force2dev.fysix2.lab;

import java.util.Locale;

/**
 * One measured value and what it is compared with.
 *
 * @param name what was measured
 * @param value the measured value
 * @param unit the unit of the value
 * @param expected what the value is compared with, in words
 * @param kind how binding the comparison is
 * @param ok whether the value is as expected; always true for {@link Kind#INFO}
 */
record Measurement(String name, double value, String unit, String expected, Kind kind, boolean ok) {

  /** How binding a comparison is. */
  enum Kind {
    /** A requirement: the lab fails when it does not hold. */
    REQUIREMENT("krav"),
    /** A guide value from chapter 21: reported, for the reviewer and the owner to weigh. */
    GUIDE("riktvärde"),
    /** A plain measurement. */
    INFO("mätvärde");

    private final String label;

    Kind(String label) {
      this.label = label;
    }

    String label() {
      return label;
    }
  }

  /** A requirement that the value is at most a limit. */
  static Measurement atMost(String name, double value, String unit, double limit, String krav) {
    return new Measurement(
        name,
        value,
        unit,
        "högst " + number(limit) + " (" + krav + ")",
        Kind.REQUIREMENT,
        value <= limit);
  }

  /** A requirement that the value is at least a limit. */
  static Measurement atLeast(String name, double value, String unit, double limit, String krav) {
    return new Measurement(
        name,
        value,
        unit,
        "minst " + number(limit) + " (" + krav + ")",
        Kind.REQUIREMENT,
        value >= limit);
  }

  /** A requirement that the value lies within a tolerance of a target. */
  static Measurement near(
      String name, double value, String unit, double target, double tolerance, String krav) {
    return new Measurement(
        name,
        value,
        unit,
        number(target) + " ± " + number(tolerance) + " (" + krav + ")",
        Kind.REQUIREMENT,
        Math.abs(value - target) <= tolerance);
  }

  /** A guide value: within a share of the target counts as met. */
  static Measurement guide(
      String name, double value, String unit, double target, double share, String source) {
    return new Measurement(
        name,
        value,
        unit,
        "cirka " + number(target) + " (" + source + "), inom " + Math.round(share * 100) + " %",
        Kind.GUIDE,
        Math.abs(value - target) <= Math.abs(target) * share);
  }

  /** A plain measurement. */
  static Measurement info(String name, double value, String unit) {
    return new Measurement(name, value, unit, "–", Kind.INFO, true);
  }

  /** A plain measurement with a note on what to compare it with. */
  static Measurement info(String name, double value, String unit, String note) {
    return new Measurement(name, value, unit, note, Kind.INFO, true);
  }

  /** Formats a number with as many decimals as its size calls for. */
  static String number(double value) {
    double size = Math.abs(value);
    if (size != 0 && size < 0.01) {
      return String.format(Locale.ROOT, "%.2e", value);
    }
    if (size >= 1000 || value == Math.rint(value)) {
      return String.format(Locale.ROOT, "%.0f", value);
    }
    return String.format(Locale.ROOT, size >= 100 ? "%.1f" : "%.2f", value);
  }
}
