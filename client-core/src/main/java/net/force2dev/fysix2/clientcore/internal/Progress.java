package net.force2dev.fysix2.clientcore.internal;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.HomeFiles;
import net.force2dev.fysix2.format.api.CampaignDef;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.ProgressDef;

/**
 * The missions each player has won and the best stars of each, saved in the player's own files
 * (FX_R10.11, FX_R13.06, FX_R13.09, FX_R19.09, docs/adr/0070). A player is a profile, by its name,
 * or the player without one, by an empty name. A file that cannot be read is set aside, and the
 * game starts with nothing won and says so (FX_R19.10).
 */
final class Progress {

  /** The file's name in the player's directory. */
  static final String FILE = "framsteg.json";

  /** The stars of a mission not won. */
  static final int NOT_WON = -1;

  private final HomeFiles files;
  private final List<ProgressDef.Entry> won = new ArrayList<>();

  /** The name a broken file was set aside as; empty when none was. */
  private final String setAside;

  Progress(HomeFiles files, System.Logger logger) {
    this.files = files;
    String aside = "";
    byte[] content = files.read(FILE);
    if (content != null) {
      try {
        won.addAll(Formats.readProgress(new ByteArrayInputStream(content), FILE).won());
      } catch (RuntimeException e) {
        // Whatever the reading throws, the game starts: as the other stores of the player's files.
        aside = files.setAside(FILE);
        logger.log(
            System.Logger.Level.WARNING,
            "framstegen gick inte att läsa och är sparade som " + aside,
            e);
      }
    }
    setAside = aside;
  }

  /** What the main menu says of a broken file, in the language in force; empty for none. */
  String notice(Texts texts) {
    return setAside.isEmpty() ? "" : texts.format("notice.progress", setAside);
  }

  /**
   * The best stars a player's wins of a mission earned.
   *
   * @param player the profile's name, or empty
   * @param mission the mission's file
   * @return 0 to 3, or {@link #NOT_WON}
   */
  int stars(String player, String mission) {
    int at = find(player, mission);
    return at < 0 ? NOT_WON : won.get(at).stars();
  }

  /**
   * Keeps a win: the stars, when more than a win before earned, and saves.
   *
   * @param player the profile's name, or empty
   * @param mission the mission's file
   * @param stars the stars this win earned
   */
  void win(String player, String mission, int stars) {
    int at = find(player, mission);
    if (at < 0) {
      won.add(new ProgressDef.Entry(player, mission, stars));
    } else if (stars > won.get(at).stars()) {
      won.set(at, new ProgressDef.Entry(won.get(at).player(), mission, stars));
    } else {
      return;
    }
    save();
  }

  /**
   * The missions of a campaign a player has still to win before a mission of it is opened: none for
   * a mission open to the player (FX_R10.11). A mission in no campaign is always open.
   *
   * @param campaign the mission's campaign, or null
   * @param player the profile's name, or empty
   * @param mission the mission's file
   * @return the files of the missions still to win, in the campaign's order
   */
  List<String> stillToWin(CampaignDef campaign, String player, String mission) {
    List<String> missing = new ArrayList<>();
    if (campaign == null) {
      return missing;
    }
    for (CampaignDef.Entry entry : campaign.missions()) {
      if (entry.mission().equals(mission)) {
        for (String before : entry.after()) {
          if (stars(player, before) == NOT_WON) {
            missing.add(before);
          }
        }
      }
    }
    return missing;
  }

  /** How many missions a player has won. */
  int wins(String player) {
    int n = 0;
    for (ProgressDef.Entry entry : won) {
      n += entry.player().equalsIgnoreCase(player) ? 1 : 0;
    }
    return n;
  }

  /** How many stars a player's wins have earned, the best of each mission. */
  int allStars(String player) {
    int n = 0;
    for (ProgressDef.Entry entry : won) {
      n += entry.player().equalsIgnoreCase(player) ? entry.stars() : 0;
    }
    return n;
  }

  /** A profile has a new name: its wins go with it (FX_R13.09). */
  void rename(String from, String to) {
    boolean changed = false;
    for (int i = 0; i < won.size(); i++) {
      ProgressDef.Entry entry = won.get(i);
      if (entry.player().equalsIgnoreCase(from)) {
        won.set(i, new ProgressDef.Entry(to, entry.mission(), entry.stars()));
        changed = true;
      }
    }
    if (changed) {
      save();
    }
  }

  /** A profile is taken away: its wins go with it. */
  void forget(String player) {
    if (won.removeIf(entry -> entry.player().equalsIgnoreCase(player))) {
      save();
    }
  }

  private int find(String player, String mission) {
    for (int i = 0; i < won.size(); i++) {
      if (won.get(i).player().equalsIgnoreCase(player) && won.get(i).mission().equals(mission)) {
        return i;
      }
    }
    return -1;
  }

  private void save() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeProgress(new ProgressDef(FormatVersion.PROGRESS, won), out);
    files.write(FILE, out.toByteArray());
  }
}
