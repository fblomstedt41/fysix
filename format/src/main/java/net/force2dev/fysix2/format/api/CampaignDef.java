package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * A campaign, format version 1 (FX_R10.11, docs/adr/0070): missions in the order the campaign shows
 * them, each opened when the player has won every mission it names. It lies in a file of its own,
 * {@code campaigns/<name>.json} among the game's files and {@code kampanjer/<name>.json} among the
 * player's own, and names its missions by their paths: among the game's files for a campaign that
 * ships with the game, and among the game's or the player's own for one built in the editor
 * (docs/adr/0074). The player's own missions lie in a folder of their own, so a path names one file
 * (docs/adr/0078).
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param name the campaign's name, shown to the player
 * @param description what the player is told of the campaign; may be empty
 * @param missions the missions, in order; at least one
 */
public record CampaignDef(
    int formatVersion, String name, String description, List<Entry> missions) {

  /** Copies the list; a list that is missing or holds a gap is kept for the format's check. */
  public CampaignDef {
    missions = MissionDef.copy(missions);
  }

  /**
   * A mission of the campaign.
   *
   * @param mission the mission's path, such as {@code missions/slungan.json} for one of the game's
   *     and {@code uppdrag/min.json} for one of the player's own
   * @param after the missions of this campaign, by path, that must all be won before this one is
   *     opened; each is listed before it. Empty for a mission open from the start
   */
  public record Entry(String mission, List<String> after) {

    /** Copies the list. */
    public Entry {
      after = MissionDef.copy(after);
    }
  }
}
