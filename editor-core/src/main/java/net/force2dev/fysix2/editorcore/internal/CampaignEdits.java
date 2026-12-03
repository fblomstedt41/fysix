package net.force2dev.fysix2.editorcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.CampaignDef;

/**
 * The changes the editor makes to a campaign (FX_R11.19, docs/adr/0074), each from one campaign to
 * the next; a change that cannot be made throws, and the campaign is as it was.
 */
public final class CampaignEdits {

  private CampaignEdits() {}

  /**
   * Gives a campaign another name.
   *
   * @param campaign the campaign
   * @param name the name
   * @return the campaign with the name
   * @throws IllegalArgumentException when the name is null
   */
  public static CampaignDef named(CampaignDef campaign, String name) {
    if (name == null) {
      throw new IllegalArgumentException("a campaign's name is a text, maybe empty for now");
    }
    return new CampaignDef(
        campaign.formatVersion(), name, campaign.description(), campaign.missions());
  }

  /**
   * Gives a campaign another description.
   *
   * @param campaign the campaign
   * @param description the description
   * @return the campaign with the description
   * @throws IllegalArgumentException when the description is null
   */
  public static CampaignDef described(CampaignDef campaign, String description) {
    if (description == null) {
      throw new IllegalArgumentException("a campaign's description is a text, maybe empty");
    }
    return new CampaignDef(
        campaign.formatVersion(), campaign.name(), description, campaign.missions());
  }

  /**
   * Adds a mission last, open from the start.
   *
   * @param campaign the campaign
   * @param mission the path of the mission's file
   * @return the campaign with the mission
   * @throws IllegalArgumentException when the path is empty or the campaign has the mission
   */
  public static CampaignDef added(CampaignDef campaign, String mission) {
    if (mission == null || mission.isBlank()) {
      throw new IllegalArgumentException("a mission is added by the path of its file");
    }
    if (place(campaign, mission) >= 0) {
      throw new IllegalArgumentException("'" + mission + "' is already in the campaign");
    }
    List<CampaignDef.Entry> missions = new ArrayList<>(campaign.missions());
    missions.add(new CampaignDef.Entry(mission, List.of()));
    return with(campaign, missions);
  }

  /**
   * Takes a mission out. What the others are opened by is left as it was chosen: one that names the
   * mission removed is for the check to list.
   *
   * @param campaign the campaign
   * @param index the mission's place, from 0
   * @return the campaign without the mission
   * @throws IllegalArgumentException when the campaign has no such mission
   */
  public static CampaignDef removed(CampaignDef campaign, int index) {
    has(campaign, index);
    List<CampaignDef.Entry> missions = new ArrayList<>(campaign.missions());
    missions.remove(index);
    return with(campaign, missions);
  }

  /**
   * Moves a mission in the campaign's order.
   *
   * @param campaign the campaign
   * @param index the mission's place, from 0
   * @param places how many places down; negative for up
   * @return the campaign with the mission at its new place
   * @throws IllegalArgumentException when the campaign has no such mission or no such place
   */
  public static CampaignDef moved(CampaignDef campaign, int index, int places) {
    CampaignDef.Entry entry = entry(campaign, index);
    int to = index + places;
    if (to < 0 || to >= campaign.missions().size()) {
      throw new IllegalArgumentException(
          "missions[" + index + "] cannot be moved to place " + to + " of the campaign");
    }
    List<CampaignDef.Entry> missions = new ArrayList<>(campaign.missions());
    missions.remove(index);
    missions.add(to, entry);
    return with(campaign, missions);
  }

  /**
   * Has a mission opened, or no longer opened, by another. A mission is opened only by another
   * mission of the campaign; any name it holds can be taken out.
   *
   * @param campaign the campaign
   * @param index the mission's place, from 0
   * @param by the path of the other mission
   * @param opens whether the other is to open it
   * @return the campaign with the choice made
   * @throws IllegalArgumentException when the campaign has no such mission, or the other is to open
   *     it and is the mission itself or no mission of the campaign
   */
  public static CampaignDef opened(CampaignDef campaign, int index, String by, boolean opens) {
    CampaignDef.Entry entry = entry(campaign, index);
    List<String> after = new ArrayList<>(entry.after());
    if (!opens) {
      after.removeIf(name -> name.equals(by));
    } else if (entry.mission().equals(by)) {
      throw new IllegalArgumentException("missions[" + index + "]: a mission cannot open itself");
    } else if (place(campaign, by) < 0) {
      throw new IllegalArgumentException(
          "missions[" + index + "]: '" + by + "' is not a mission of the campaign");
    } else if (!after.contains(by)) {
      after.add(by);
    }
    List<CampaignDef.Entry> missions = new ArrayList<>(campaign.missions());
    missions.set(index, new CampaignDef.Entry(entry.mission(), after));
    return with(campaign, missions);
  }

  private static CampaignDef with(CampaignDef campaign, List<CampaignDef.Entry> missions) {
    return new CampaignDef(
        campaign.formatVersion(), campaign.name(), campaign.description(), missions);
  }

  private static void has(CampaignDef campaign, int index) {
    if (index < 0 || index >= campaign.missions().size()) {
      throw new IllegalArgumentException("the campaign has no mission " + index);
    }
  }

  private static CampaignDef.Entry entry(CampaignDef campaign, int index) {
    has(campaign, index);
    return campaign.missions().get(index);
  }

  /** The place of a mission in the campaign, by its path; -1 when it is not in it. */
  private static int place(CampaignDef campaign, String mission) {
    for (int m = 0; m < campaign.missions().size(); m++) {
      if (campaign.missions().get(m).mission().equals(mission)) {
        return m;
      }
    }
    return -1;
  }
}
