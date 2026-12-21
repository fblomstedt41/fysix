package net.force2dev.fysix2.editorcore.api;

import java.util.List;
import net.force2dev.fysix2.editorcore.internal.CampaignProblems;
import net.force2dev.fysix2.format.api.CampaignDef;

/**
 * Lists what is wrong with a campaign (FX_R11.19, docs/adr/0074), as the editor shows it while the
 * campaign is put together. Every problem is an error and begins with {@code "campaign: "} and
 * where it is, as {@code "campaign: missions[1].after: …"}:
 *
 * <ul>
 *   <li>a mission whose file is not among the files there are;
 *   <li>a mission listed twice;
 *   <li>a mission opened by one that is not a mission of the campaign, or by itself;
 *   <li>missions that wait for each other, in a ring of two or more, so that none of them could
 *       ever be opened;
 *   <li>a first mission that is locked;
 *   <li>a mission opened by one listed after it, which the campaign format refuses: a campaign's
 *       order is an order its missions can be won in (docs/adr/0070);
 *   <li>and the first thing the format refuses besides ({@code CampaignChecks.structure}): no name,
 *       no mission.
 * </ul>
 *
 * <p>All but the first stop the campaign being saved ({@link CampaignDocument#file}): the format
 * refuses them.
 */
public final class CampaignCheck {

  private CampaignCheck() {}

  /**
   * Checks a campaign.
   *
   * @param campaign the campaign, which may be unfinished
   * @param missions the mission files there are, by the paths a campaign names them by
   * @return the problems, mission by mission in the campaign's order; empty when there is nothing
   *     to report
   */
  public static List<Problem> check(CampaignDef campaign, List<String> missions) {
    return CampaignProblems.problems(campaign, missions);
  }
}
