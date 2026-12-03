package net.force2dev.fysix2.clientcore.internal;

/**
 * How the stars of a mission are written (FX_R13.06): a mark for each star earned and a dot for
 * each still to earn, so that the screen shows how many there are and how many are had. The
 * built-in font has no star, so the mark is an asterisk.
 */
final class Stars {

  /** A star earned. */
  static final char EARNED = '*';

  /** A star still to earn. */
  static final char MISSING = '·';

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
}
