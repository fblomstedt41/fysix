package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.MissionDef;

/**
 * How the stars of a mission are written (FX_R13.06): a mark for each star earned and a dot for
 * each still to earn, so that the screen shows how many there are and how many are had. The
 * built-in font has no star, so the mark is an asterisk. And how a star's limits and the measures
 * judged by them are written (docs/adr/0078): with the decimals the mission's limits have, so that
 * a limit of 3.5 is not shown as 4.
 */
final class Stars {

  /** A star earned. */
  static final char EARNED = '*';

  /** A star still to earn. */
  static final char MISSING = '·';

  /** The most decimals a limit or a measure is written with. */
  private static final int MOST_DECIMALS = 3;

  /** What a limit may differ by from a number of so many decimals and still be written as it. */
  private static final double EXACT = 1e-9;

  private Stars() {}

  /**
   * The marks of the stars.
   *
   * @param earned how many were earned
   * @param of how many the mission gives
   * @return one mark per star the mission gives; empty for a mission that gives none
   */
  static String marks(int earned, int of) {
    StringBuilder marks = new StringBuilder();
    for (int s = 0; s < of; s++) {
      marks.append(s < earned ? EARNED : MISSING);
    }
    return marks.toString();
  }

  /**
   * A mission's stars as a match of some players together is held to them (FX_R09.12,
   * docs/adr/0086): the time as the mission gives it, the fuel and the damage the mission's times
   * the players, since those are the players' together.
   *
   * @param stars the mission's stars
   * @param players how many players fly it
   * @return the stars the match is held to
   */
  static List<MissionDef.Star> forPlayers(List<MissionDef.Star> stars, int players) {
    List<MissionDef.Star> held = new ArrayList<>();
    for (MissionDef.Star star : stars) {
      held.add(new MissionDef.Star(star.seconds(), star.fuel() * players, star.damage() * players));
    }
    return held;
  }

  /**
   * How many decimals a mission's time, fuel and damage are written with: for each, the most that
   * any star's limit of it has, so that every limit is shown as the builder gave it and a measure
   * is shown as exactly as the limit it is judged by.
   *
   * @param stars the mission's stars
   * @return the decimals of the seconds, the fuel and the damage, in that order
   */
  static int[] decimals(List<MissionDef.Star> stars) {
    int[] decimals = new int[3];
    for (MissionDef.Star star : stars) {
      decimals[0] = Math.max(decimals[0], decimals(star.seconds()));
      decimals[1] = Math.max(decimals[1], decimals(star.fuel()));
      decimals[2] = Math.max(decimals[2], decimals(star.damage()));
    }
    return decimals;
  }

  /** The fewest decimals a number is written whole with, at most {@link #MOST_DECIMALS}. */
  private static int decimals(double value) {
    double scaled = value;
    for (int d = 0; d < MOST_DECIMALS; d++) {
      if (Math.abs(scaled - Math.rint(scaled)) < EXACT) {
        return d;
      }
      scaled *= 10;
    }
    return MOST_DECIMALS;
  }

  /**
   * A star's limits in words, such as "tid 37 s, bränsle 3.5": the measures it limits and no
   * others.
   *
   * @param texts the interface's words
   * @param star the star
   * @param decimals the decimals of the mission's measures, as {@link #decimals(List)} gives them
   * @return the words; empty for a star without a limit, which a win earns
   */
  static String limits(Texts texts, MissionDef.Star star, int[] decimals) {
    List<String> parts = new ArrayList<>();
    if (star.seconds() > 0) {
      parts.add(texts.format("stars.seconds", Texts.number(star.seconds(), decimals[0])));
    }
    if (star.fuel() > 0) {
      parts.add(texts.format("stars.fuel", Texts.number(star.fuel(), decimals[1])));
    }
    if (star.damage() > 0) {
      parts.add(texts.format("stars.damage", Texts.number(star.damage(), decimals[2])));
    }
    return String.join(", ", parts);
  }

  /**
   * A time, a fuel or a damage that the stars were judged by, written with a number of decimals and
   * rounded up to them: a star is earned at or under its limit, so a measure shown at or under a
   * limit is one that kept it, and 37.02 s against a limit of 37 s is not shown as 37.
   *
   * @param value the measure
   * @param decimals how many decimals
   * @return the number as text
   */
  static String measure(double value, int decimals) {
    double unit = Math.pow(10, decimals);
    return Texts.number(Math.max(0.0, Math.ceil(value * unit - EXACT)) / unit, decimals);
  }
}
