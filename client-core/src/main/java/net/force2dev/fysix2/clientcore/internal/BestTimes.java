package net.force2dev.fysix2.clientcore.internal;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.clientcore.api.HomeFiles;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.RecordsDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.sim.api.RaceStatus;

/**
 * The best time on each level, per mode and rule set, saved in the player's own directory
 * (FX_R09.05, FX_R13.04). A file that cannot be read is set aside, and the game starts without best
 * times and says so (FX_R19.10).
 */
final class BestTimes {

  /** The file's name in the player's directory. */
  static final String FILE = "rekord.json";

  private final HomeFiles files;
  private final List<RecordsDef.Entry> records = new ArrayList<>();

  /** What happened to a broken file, for the player; empty when nothing did. */
  final String notice;

  BestTimes(HomeFiles files, System.Logger logger) {
    this.files = files;
    String said = "";
    byte[] content = files.read(FILE);
    if (content != null) {
      try {
        records.addAll(Formats.readRecords(new ByteArrayInputStream(content), FILE).records());
      } catch (FormatException e) {
        String aside = files.setAside(FILE);
        said = "Rekorden gick inte att läsa och är sparade som " + aside + ".";
        logger.log(System.Logger.Level.WARNING, said, e);
      }
    }
    notice = said;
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
   * Offers the fastest time a player flew in a race, and says what the results show of the best
   * time. A bot's time is not the player's record. A time set with other rules than the mode's
   * standard is marked as set with changed rules (FX_R13.04).
   *
   * @param level the level's file
   * @param mode the mode
   * @param rules the rules played by
   * @param races each slot's race
   * @param bots whether a bot flew each slot
   * @return the lines for the results; none when the level has no best time yet
   */
  List<String> afterRace(
      String level, String mode, RuleSet rules, List<RaceStatus> races, List<Boolean> bots) {
    double fastest = Double.POSITIVE_INFINITY;
    for (int slot = 0; slot < races.size(); slot++) {
      if (!bots.get(slot) && races.get(slot).finished()) {
        fastest = Math.min(fastest, races.get(slot).seconds());
      }
    }
    boolean changed = !rules.standardFor().contains(mode);
    boolean beaten =
        fastest < Double.POSITIVE_INFINITY && offer(level, mode, rules.id(), changed, fastest);
    RecordsDef.Entry best = best(level, mode, rules.id());
    if (best == null) {
      return List.of();
    }
    return List.of(
        String.format(
            Locale.ROOT,
            "Bästa tid på banan med %s: %.1f s%s%s",
            rules.name(),
            best.seconds(),
            best.changedRules() ? "  (Ändrade regler)" : "",
            beaten ? "  Nytt rekord!" : ""));
  }

  /**
   * Offers a time: it is kept, and the file written, when it beats the best or there is none.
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
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeRecords(new RecordsDef(FormatVersion.RECORDS, records), out);
    files.write(FILE, out.toByteArray());
    return true;
  }
}
