package net.force2dev.fysix2.format.api;

import net.force2dev.fysix2.format.internal.DataChecks;

/**
 * The check of a campaign by itself (FX_R10.11, docs/adr/0070): the one {@link
 * Formats#readCampaign} makes of a file, for a campaign made in memory, as the editor makes one
 * (docs/adr/0074). {@link LevelChecks} and {@link MissionChecks} are the same for a level and a
 * mission.
 */
public final class CampaignChecks {

  private CampaignChecks() {}

  /**
   * Refuses a campaign without a name, with no mission, with a mission listed twice, or with a
   * mission opened by one that is not listed before it, itself included, or named twice. It stops
   * at the first problem. Whether the missions it names are there is for the one who has the files.
   *
   * @param campaign the campaign
   * @param source the file's name, for the error message
   * @return the same campaign
   * @throws FormatException naming the file and the field when it is wrong
   */
  public static CampaignDef structure(CampaignDef campaign, String source) {
    return DataChecks.campaign(campaign, source);
  }
}
