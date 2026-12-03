package net.force2dev.fysix2.editorcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.editorcore.api.Problem;
import net.force2dev.fysix2.editorcore.api.Problem.Severity;
import net.force2dev.fysix2.format.api.CampaignChecks;
import net.force2dev.fysix2.format.api.CampaignDef;
import net.force2dev.fysix2.format.api.FormatException;

/** The editor's check of a campaign (FX_R11.19, docs/adr/0074). */
public final class CampaignProblems {

  /** The source the format's check is told: every message begins with it and a colon. */
  private static final String SOURCE = "campaign";

  private CampaignProblems() {}

  /**
   * Lists a campaign's problems, mission by mission in the campaign's order, then the first thing
   * the format refuses that is not already said.
   *
   * @param campaign the campaign
   * @param files the mission files there are
   * @return the problems, each an error
   */
  public static List<Problem> problems(CampaignDef campaign, List<String> files) {
    List<String> messages = new ArrayList<>();
    List<String> refused = new ArrayList<>();
    if (whole(campaign)) {
      missions(campaign, files, messages, refused);
    }
    try {
      CampaignChecks.structure(campaign, SOURCE);
    } catch (FormatException e) {
      failed(e, refused, messages);
    }
    List<Problem> problems = new ArrayList<>();
    for (String message : messages) {
      problems.add(new Problem(Severity.ERROR, null, -1, message));
    }
    return problems;
  }

  /**
   * Passes the format's error on to the list the editor shows the builder (FX_R18.10), unless the
   * check has already said why the format refuses the same field. The format stops at its first
   * problem, and says of a mission that waits for one not listed before it only that; where the
   * check has said why, that is enough. A mission file that is not there is no such reason: the
   * format does not refuse it, so its message never stands in for the format's.
   *
   * @param refused what the check has listed that the format refuses too
   */
  private static void failed(FormatException e, List<String> refused, List<String> out) {
    String message = e.getMessage();
    String where = where(message);
    boolean said = false;
    for (String each : refused) {
      said |= where(each).equals(where);
    }
    if (!said) {
      out.add(message);
    }
  }

  /** Where a message says its problem is: the source and the field, before the second colon. */
  private static String where(String message) {
    int colon = message.indexOf(": ", SOURCE.length() + 2);
    return colon < 0 ? message : message.substring(0, colon);
  }

  /**
   * Whether every list and name the check below reads is there; the format names one that is not.
   */
  private static boolean whole(CampaignDef campaign) {
    if (campaign.missions() == null) {
      return false;
    }
    for (CampaignDef.Entry entry : campaign.missions()) {
      if (entry == null || entry.mission() == null || entry.after() == null) {
        return false;
      }
      for (String name : entry.after()) {
        if (name == null) {
          return false;
        }
      }
    }
    return true;
  }

  /** Lists a problem that the format refuses the campaign for, too. */
  private static void refuse(List<String> out, List<String> refused, String message) {
    out.add(message);
    refused.add(message);
  }

  /**
   * The check's own rules, mission by mission. Every problem but a mission file that is not there
   * is one the format refuses the campaign for, and is noted as such.
   */
  private static void missions(
      CampaignDef campaign, List<String> files, List<String> out, List<String> refused) {
    List<String> order = new ArrayList<>();
    for (CampaignDef.Entry entry : campaign.missions()) {
      order.add(entry.mission());
    }
    for (int m = 0; m < order.size(); m++) {
      CampaignDef.Entry entry = campaign.missions().get(m);
      String mission = entry.mission();
      String file = SOURCE + ": missions[" + m + "].mission: ";
      String after = SOURCE + ": missions[" + m + "].after: ";
      if (!files.contains(mission)) {
        out.add(file + "there is no mission file '" + mission + "'");
      }
      if (order.indexOf(mission) < m) {
        // The format's own words for it.
        refuse(out, refused, file + "'" + mission + "' is listed more than once");
      }
      if (m == 0 && !entry.after().isEmpty()) {
        refuse(
            out,
            refused,
            after
                + "the campaign's first mission is locked: it waits for '"
                + String.join("', '", entry.after())
                + "', and the first must be open from the start");
      }
      for (String name : entry.after()) {
        int at = order.indexOf(name);
        if (name.equals(mission)) {
          refuse(out, refused, after + "a mission cannot open itself");
        } else if (at < 0) {
          refuse(
              out,
              refused,
              after
                  + "'"
                  + name
                  + "' is not a mission of the campaign, so it could never be won to open this"
                  + " one");
        } else if (waitsFor(campaign, order, name, mission)) {
          refuse(
              out,
              refused,
              after
                  + "'"
                  + name
                  + "' waits for this mission in its turn, so neither could ever be opened");
        } else if (at > m && m > 0) {
          // Of the first mission this is said already: whatever it waits for is listed after it.
          refuse(
              out,
              refused,
              after
                  + "'"
                  + name
                  + "' is listed after it, and a mission is opened by missions listed before it;"
                  + " move one of them");
        }
      }
    }
  }

  /**
   * Whether a mission waits for another, itself or through the missions that open it: then the
   * other, if it waits for the first, is one of a ring that can never be opened.
   */
  private static boolean waitsFor(
      CampaignDef campaign, List<String> order, String mission, String other) {
    List<String> seen = new ArrayList<>(List.of(mission));
    for (int next = 0; next < seen.size(); next++) {
      int at = order.indexOf(seen.get(next));
      if (at < 0) {
        continue;
      }
      for (String name : campaign.missions().get(at).after()) {
        if (name.equals(other)) {
          return true;
        }
        if (!seen.contains(name)) {
          seen.add(name);
        }
      }
    }
    return false;
  }
}
