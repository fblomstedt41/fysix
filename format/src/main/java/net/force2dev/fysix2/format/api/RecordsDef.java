package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * The best times the player has set, kept in the player's own directory (FX_R09.05, FX_R13.04), and
 * since version 2 the ghost of each best time's lap (FX_R09.06, docs/adr/0106).
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param records one per level, mode and rule set
 */
public record RecordsDef(int formatVersion, List<Entry> records) {

  /** Copies the list; a file without one is wrong. */
  public RecordsDef {
    if (records == null) {
      throw new IllegalArgumentException("records: must be a list, empty when there are none");
    }
    records = List.copyOf(records);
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
   * @param ghost where the ship that set the time was through its lap, in order of time, so that a
   *     ghost of it can be shown in the next race (FX_R09.06); empty when none was kept, as for a
   *     time of version 1
   */
  public record Entry(
      String level,
      String mode,
      String rules,
      boolean changedRules,
      double seconds,
      List<Sample> ghost) {

    /** Copies the list. */
    public Entry {
      ghost = List.copyOf(ghost);
    }

    /**
     * A best time without a ghost, as version 1 kept it.
     *
     * @param level the level's file
     * @param mode the mode
     * @param rules the rule set's id
     * @param changedRules true when the rule set is not the standard for the mode
     * @param seconds the time
     */
    public Entry(String level, String mode, String rules, boolean changedRules, double seconds) {
      this(level, mode, rules, changedRules, seconds, List.of());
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
