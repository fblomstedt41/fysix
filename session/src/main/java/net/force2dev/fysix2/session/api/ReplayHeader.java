package net.force2dev.fysix2.session.api;

/**
 * What a recorded match was played with. A recording is only valid against exactly the same
 * program, level and data (FX_R18.23).
 *
 * @param build identifies the program version
 * @param levelChecksum checksum of the level file
 * @param dataChecksum checksum of the data files that decide the match, as the recording program
 *     names them: the tuning for the flight lab; the tuning, ship, weapons and rule set for a duel
 * @param players the number of slots: the players' and the computer's ships' (docs/adr/0065)
 * @param seed the seed the simulation was created with; a recording is played back with the same
 * @param setup what the recording program needs to set the match up again, in its own words on one
 *     line, such as the level, the rule set and each slot's ship; "-" when the program needs
 *     nothing more, as the flight lab (FX_R18.09)
 */
public record ReplayHeader(
    String build, String levelChecksum, String dataChecksum, int players, long seed, String setup) {

  /** What the setup line of a recording is when the program needs nothing more than the files. */
  public static final String NO_SETUP = "-";

  /**
   * A header for a program that needs nothing more than the files to set the match up again.
   *
   * @param build identifies the program version
   * @param levelChecksum checksum of the level file
   * @param dataChecksum checksum of the data files that decide the match
   * @param players the number of slots: the players' and the computer's ships'
   * @param seed the seed the simulation was created with
   */
  public ReplayHeader(
      String build, String levelChecksum, String dataChecksum, int players, long seed) {
    this(build, levelChecksum, dataChecksum, players, seed, NO_SETUP);
  }

  /**
   * Checks that the header can be written as lines of text.
   *
   * @throws IllegalArgumentException when a text is empty or holds a line break, or when there is
   *     no player slot
   */
  public ReplayHeader {
    requireLine(build, "build");
    requireLine(levelChecksum, "level checksum");
    requireLine(dataChecksum, "data checksum");
    requireLine(setup, "setup");
    if (players < 1) {
      throw new IllegalArgumentException("a match has at least one player slot: " + players);
    }
  }

  private static void requireLine(String value, String what) {
    if (value.isBlank()
        || !value.equals(value.strip())
        || value.chars().anyMatch(c -> c < 0x20 || c == 0x2028 || c == 0x2029 || c == 0x85)) {
      throw new IllegalArgumentException(what + " must be one line of text: '" + value + "'");
    }
  }
}
