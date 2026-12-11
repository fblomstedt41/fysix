package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * The best times the player has set, kept in the player's own directory (FX_R09.05, FX_R13.04), and
 * since version 2 the ghost of each profile's best lap (FX_R09.06, docs/adr/0106, 0107).
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param records the best times on this computer, one per level, mode and rule set, whoever set
 *     them
 * @param ghosts the ghosts of the best laps, one per profile, level, mode and rule set
 */
public record RecordsDef(int formatVersion, List<Entry> records, List<Ghost> ghosts) {

  /** Copies the lists; a file without them is wrong. */
  public RecordsDef {
    if (records == null) {
      throw new IllegalArgumentException("records: must be a list, empty when there are none");
    }
    if (ghosts == null) {
      throw new IllegalArgumentException("ghosts: must be a list, empty when there are none");
    }
    records = List.copyOf(records);
    ghosts = List.copyOf(ghosts);
  }

  /**
   * Best times without ghosts, as version 1 kept them.
   *
   * @param formatVersion version of the file format
   * @param records the best times
   */
  public RecordsDef(int formatVersion, List<Entry> records) {
    this(formatVersion, records, List.of());
  }

  /**
   * One best time.
   *
   * @param level the level's file, as the game names it
   * @param mode the mode it was set in
   * @param rules the id of the rule set it was set under
   * @param changedRules true when the rule set is not the standard for the mode: such a time is
   *     shown with "Ändrade regler" (FX_R13.04)
   * @param seconds the time, with its penalties
   */
  public record Entry(
      String level, String mode, String rules, boolean changedRules, double seconds) {}

  /**
   * The ghost of a profile's best lap on a level, in a mode, under a rule set (FX_R09.06): where
   * the ship was through the lap, so that the profile races it in its next race there.
   *
   * @param profile the name of the profile that flew it; empty for a person who played without a
   *     profile
   * @param level the level's file, as the game names it
   * @param mode the mode it was flown in
   * @param rules the id of the rule set it was flown under
   * @param seconds the lap's time, with its penalties
   * @param lap where the ship was, in order of time
   */
  public record Ghost(
      String profile, String level, String mode, String rules, double seconds, List<Sample> lap) {

    /** Copies the list; a ghost without its lap is wrong. */
    public Ghost {
      if (lap == null) {
        throw new IllegalArgumentException("lap: must be a list of moments");
      }
      lap = List.copyOf(lap);
    }
  }

  /**
   * Where the ship was at a moment of its lap.
   *
   * @param t seconds since the race began, not less than the sample before
   * @param x the ship's middle, in e
   * @param y the ship's middle, in e
   * @param heading the way the ship pointed, in radians counter-clockwise from the x axis
   */
  public record Sample(double t, double x, double y, double heading) {}
}
