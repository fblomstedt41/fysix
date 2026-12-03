package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * The missions each player has won, and the stars each win earned at best, kept in the player's own
 * directory (FX_R10.11, FX_R13.06, FX_R13.09, FX_R19.09, docs/adr/0070). A campaign's mission is
 * open to a player who has won every mission it names.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param won one entry per player and mission won
 */
public record ProgressDef(int formatVersion, List<Entry> won) {

  /** Copies the list; a list that is missing or holds a gap is kept for the format's check. */
  public ProgressDef {
    won = MissionDef.copy(won);
  }

  /**
   * A mission a player has won.
   *
   * @param player the profile's name, as the profiles have it; empty for a player without a profile
   * @param mission the mission's path among the game's files, such as {@code missions/slungan.json}
   * @param stars the most stars a win of it has earned, 0 to {@link MissionDef#MOST_STARS}
   */
  public record Entry(String player, String mission, int stars) {}
}
