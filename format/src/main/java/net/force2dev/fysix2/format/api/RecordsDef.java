package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * The best times the player has set, kept in the player's own directory (FX_R09.05, FX_R13.04).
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
   */
  public record Entry(
      String level, String mode, String rules, boolean changedRules, double seconds) {}
}
