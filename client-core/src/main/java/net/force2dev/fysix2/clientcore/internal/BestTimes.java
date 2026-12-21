package net.force2dev.fysix2.clientcore.internal;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.HomeFiles;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.RecordsDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.sim.api.RaceStatus;

/**
 * The best time on each level, per mode and rule set, saved in the player's own directory
 * (FX_R09.05, FX_R13.04), and the ghost of each profile's best lap there (FX_R09.06, docs/adr/0106,
 * 0107). A file that cannot be read is set aside, and the game starts without best times and says
 * so (FX_R19.10).
 */
final class BestTimes {

  /** The file's name in the player's directory. */
  static final String FILE = "rekord.json";

  private final HomeFiles files;
  private final List<RecordsDef.Entry> records = new ArrayList<>();
  private final List<RecordsDef.Ghost> ghosts = new ArrayList<>();

  /** The name a broken file was set aside under; null when nothing was. */
  private final String setAside;

  BestTimes(HomeFiles files, System.Logger logger) {
    this.files = files;
    String aside = null;
    try {
      byte[] content = files.read(FILE);
      if (content != null) {
        RecordsDef read = Formats.readRecords(new ByteArrayInputStream(content), FILE);
        records.addAll(read.records());
        ghosts.addAll(read.ghosts());
      }
    } catch (RuntimeException e) {
      // A format error names the field; whatever else goes wrong with the player's file, the game
      // starts without it too (FX_R19.10; architecture review W6, round 2, D3).
      aside = files.setAside(FILE);
      logger.log(
          System.Logger.Level.WARNING,
          "Rekorden gick inte att läsa och är sparade som " + aside + ".",
          e);
    }
    setAside = aside;
  }

  /**
   * What happened to a broken file, for the player, in the language in force (FX_R19.10).
   *
   * @param texts the interface's texts
   * @return the notice; empty when nothing happened
   */
  String notice(Texts texts) {
    return setAside == null ? "" : texts.format("notice.records", setAside);
  }

  /**
   * The best time set, or null when there is none.
   *
   * @param level the level's file
   * @param mode the mode
   * @param rules the rule set's id
   * @return the best time's entry, or null
   */
  RecordsDef.Entry best(String level, String mode, String rules) {
    for (RecordsDef.Entry entry : records) {
      if (entry.level().equals(level) && entry.mode().equals(mode) && entry.rules().equals(rules)) {
        return entry;
      }
    }
    return null;
  }

  /**
   * The lap of a profile's best race, for its ghost: kept per profile, so that each player races
   * their own (docs/adr/0107, answer 3). The people who play without a profile share one.
   *
   * @param profile the profile's name; empty for a person without one
   * @param level the level's file
   * @param mode the mode
   * @param rules the rule set's id
   * @return the lap's moments; empty when the profile has none here
   */
  List<RecordsDef.Sample> ghost(String profile, String level, String mode, String rules) {
    RecordsDef.Ghost ghost = ghostOf(profile, level, mode, rules);
    return ghost == null ? List.of() : ghost.lap();
  }

  private RecordsDef.Ghost ghostOf(String profile, String level, String mode, String rules) {
    for (RecordsDef.Ghost ghost : ghosts) {
      if (ghost.profile().equals(profile)
          && ghost.level().equals(level)
          && ghost.mode().equals(mode)
          && ghost.rules().equals(rules)) {
        return ghost;
      }
    }
    return null;
  }

  /**
   * Offers the fastest time a player flew in a race, and says what the results show of the best
   * time. A bot's time is not the player's record. A time set with other rules than the mode's
   * standard is marked as set with changed rules (FX_R13.04).
   *
   * @param level the level's file
   * @param mode the mode
   * @param rules the rules played by
   * @param races each slot's race
   * @param bots whether a bot flew each slot
   * @param profiles the name of each slot's profile; empty for a person without one, or a bot
   * @param laps each slot's lap as the picture kept it, so that each profile's best lap is kept as
   *     its ghost (FX_R09.06)
   * @param texts the interface's texts
   * @return the lines for the results; none when the level has no best time yet
   */
  List<String> afterRace(
      String level,
      String mode,
      RuleSet rules,
      List<RaceStatus> races,
      List<Boolean> bots,
      List<String> profiles,
      List<List<RecordsDef.Sample>> laps,
      Texts texts) {
    double fastest = Double.POSITIVE_INFINITY;
    boolean newGhost = false;
    for (int slot = 0; slot < races.size(); slot++) {
      if (bots.get(slot) || !races.get(slot).finished()) {
        continue;
      }
      double seconds = races.get(slot).seconds();
      fastest = StrictMath.min(fastest, seconds);
      String profile = slot < profiles.size() ? profiles.get(slot) : "";
      List<RecordsDef.Sample> lap = slot < laps.size() ? laps.get(slot) : List.of();
      newGhost |= offerGhost(profile, level, mode, rules.id(), seconds, lap);
    }
    boolean changed = !rules.standardFor().contains(mode);
    boolean beaten =
        fastest < Double.POSITIVE_INFINITY && offer(level, mode, rules.id(), changed, fastest);
    if (beaten || newGhost) {
      save();
    }
    RecordsDef.Entry best = best(level, mode, rules.id());
    if (best == null) {
      return List.of();
    }
    StringBuilder line =
        new StringBuilder(
            texts.format(
                "records.best", texts.name(rules.name()), Texts.number(best.seconds(), 1)));
    if (best.changedRules()) {
      line.append(SEPARATOR).append(texts.get("records.changedRules"));
    }
    if (beaten) {
      line.append(SEPARATOR).append(texts.get("records.new"));
    }
    return List.of(line.toString());
  }

  /** What stands between the parts of the line of the best time. */
  private static final String SEPARATOR = "  ";

  /**
   * Offers a time: it is kept when it beats the best or there is none.
   *
   * @return true when it is a new best time
   */
  boolean offer(String level, String mode, String rules, boolean changedRules, double seconds) {
    RecordsDef.Entry old = best(level, mode, rules);
    if (old != null && old.seconds() <= seconds) {
      return false;
    }
    if (old != null) {
      records.remove(old);
    }
    records.add(new RecordsDef.Entry(level, mode, rules, changedRules, seconds));
    return true;
  }

  /**
   * Offers a profile's lap: it is kept as the profile's ghost when it is faster than the profile's
   * best lap there, or the profile has none.
   *
   * @return true when it is kept
   */
  private boolean offerGhost(
      String profile,
      String level,
      String mode,
      String rules,
      double seconds,
      List<RecordsDef.Sample> lap) {
    RecordsDef.Ghost old = ghostOf(profile, level, mode, rules);
    if (lap.isEmpty() || (old != null && old.seconds() <= seconds)) {
      return false;
    }
    if (old != null) {
      ghosts.remove(old);
    }
    ghosts.add(new RecordsDef.Ghost(profile, level, mode, rules, seconds, lap));
    return true;
  }

  /**
   * A profile is renamed: the ghosts of its best laps keep to it under its new name, as its wins do
   * (FX_R13.09). The best times are no one's and stay as they are.
   *
   * @param from the old name
   * @param to the new name
   */
  void rename(String from, String to) {
    boolean changed = false;
    for (int i = 0; i < ghosts.size(); i++) {
      RecordsDef.Ghost ghost = ghosts.get(i);
      if (ghost.profile().equalsIgnoreCase(from)) {
        ghosts.set(
            i,
            new RecordsDef.Ghost(
                to, ghost.level(), ghost.mode(), ghost.rules(), ghost.seconds(), ghost.lap()));
        changed = true;
      }
    }
    if (changed) {
      save();
    }
  }

  /**
   * A profile is taken away: the ghosts of its best laps go with it, as its wins do. The best times
   * stay.
   *
   * @param profile the profile's name
   */
  void forget(String profile) {
    if (ghosts.removeIf(ghost -> ghost.profile().equalsIgnoreCase(profile))) {
      save();
    }
  }

  /** Writes the best times and the ghosts to the player's file. */
  private void save() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeRecords(new RecordsDef(FormatVersion.RECORDS, records, ghosts), out);
    files.write(FILE, out.toByteArray());
  }
}
