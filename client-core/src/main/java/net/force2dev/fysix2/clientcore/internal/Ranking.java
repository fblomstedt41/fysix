package net.force2dev.fysix2.clientcore.internal;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.clientcore.api.HomeFiles;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.RankingDef;
import net.force2dev.fysix2.format.api.StandingsDef;

/**
 * The local ranking list between the profiles (FX_R13.11, docs/adr/0082), kept in the player's own
 * files beside the profiles and updated after every match in which two profiles played on different
 * sides. The rule is an Elo rating: each pair of such profiles is a game, won by the one on the
 * winning side, and a draw when neither side of the two won. Every pair moves by the step of the
 * rules times what happened less what the two ratings expected, rounded to a whole point, and what
 * one gains the other loses, so the ratings add up to the same sum whatever is played. A file that
 * cannot be read, or is of a newer version, is set aside, and the game starts with no one ranked
 * and says so (FX_R19.10).
 */
final class Ranking {

  /** The file's name in the player's directory. */
  static final String FILE = "ranglista.json";

  private final HomeFiles files;
  private final StandingsDef rules;
  private final List<RankingDef.Entry> players = new ArrayList<>();

  /** The name a broken file was set aside as; empty when none was. */
  private final String setAside;

  Ranking(HomeFiles files, StandingsDef rules, System.Logger logger) {
    this.files = files;
    this.rules = rules;
    String aside = "";
    try {
      byte[] content = files.read(FILE);
      if (content != null) {
        players.addAll(Formats.readRanking(new ByteArrayInputStream(content), FILE).players());
      }
    } catch (RuntimeException e) {
      // Whatever the reading throws, the game starts: as the other stores of the player's files.
      aside = files.setAside(FILE);
      logger.log(
          System.Logger.Level.WARNING,
          "ranglistan gick inte att läsa och är sparad som " + aside,
          e);
    }
    setAside = aside;
  }

  /** What the main menu says of a broken file, in the language in force; empty for none. */
  String notice(Texts texts) {
    return setAside.isEmpty() ? "" : texts.format("notice.ranking", setAside);
  }

  /**
   * The ranked profiles, best first: by rating, and between equal ratings by name.
   *
   * @return the list
   */
  List<RankingDef.Entry> table() {
    List<RankingDef.Entry> table = new ArrayList<>(players);
    table.sort(
        Comparator.comparingInt(RankingDef.Entry::rating)
            .reversed()
            .thenComparing(e -> e.name().toLowerCase(Locale.ROOT)));
    return table;
  }

  /**
   * A profile's place on the list, shared with those of the same rating.
   *
   * @param name the profile's name, whatever its case
   * @return 1 for the best, or 0 when the profile is not ranked
   */
  int place(String name) {
    RankingDef.Entry entry = of(name);
    if (entry == null) {
      return 0;
    }
    int better = 0;
    for (RankingDef.Entry other : players) {
      better += other.rating() > entry.rating() ? 1 : 0;
    }
    return better + 1;
  }

  /**
   * Where a profile stands.
   *
   * @param name the profile's name, whatever its case
   * @return its entry, or null when it has played no ranked match
   */
  RankingDef.Entry of(String name) {
    int at = find(name);
    return at < 0 ? null : players.get(at);
  }

  /**
   * Rates a match that ended and saves the list.
   *
   * @param names the profiles that played it, each once
   * @param sides the side each played on: its team
   * @param winner the side that won, or -1 when the match ended with no winner
   */
  void afterMatch(List<String> names, List<Integer> sides, int winner) {
    List<RankingDef.Entry> before = new ArrayList<>();
    for (String name : names) {
      RankingDef.Entry entry = of(name);
      before.add(
          entry != null ? entry : new RankingDef.Entry(name, rules.startRating(), 0, 0, 0, 0));
    }
    List<RankingDef.Entry> after = rated(before, sides, winner, rules);
    boolean changed = false;
    for (int i = 0; i < after.size(); i++) {
      if (after.get(i).equals(before.get(i))) {
        continue;
      }
      int at = find(after.get(i).name());
      if (at < 0) {
        players.add(after.get(i));
      } else {
        players.set(at, after.get(i));
      }
      changed = true;
    }
    if (changed) {
      save();
    }
  }

  /**
   * The rule (docs/adr/0082): the entries of the profiles of one match after it. A profile with no
   * other on another side played no ranked match and is given back as it was.
   *
   * @param before each profile's entry before the match
   * @param sides the side each played on
   * @param winner the side that won, or -1 for none
   * @param rules the step and the spread of the rating
   * @return each profile's entry after the match, in the same order
   */
  static List<RankingDef.Entry> rated(
      List<RankingDef.Entry> before, List<Integer> sides, int winner, StandingsDef rules) {
    int count = before.size();
    int[] change = new int[count];
    boolean[] ranked = new boolean[count];
    for (int a = 0; a < count; a++) {
      for (int b = a + 1; b < count; b++) {
        if (sides.get(a).equals(sides.get(b))) {
          continue;
        }
        ranked[a] = true;
        ranked[b] = true;
        // What happened for a: a win when a's side won, a loss when b's did, otherwise a draw.
        double score = sides.get(a) == winner ? 1 : sides.get(b) == winner ? 0 : 0.5;
        double expected =
            1
                / (1
                    + StrictMath.pow(
                        10,
                        (before.get(b).rating() - before.get(a).rating()) / rules.ratingSpread()));
        int moved = (int) StrictMath.round(rules.ratingStep() * (score - expected));
        change[a] += moved;
        change[b] -= moved;
      }
    }
    List<RankingDef.Entry> after = new ArrayList<>();
    for (int i = 0; i < count; i++) {
      RankingDef.Entry e = before.get(i);
      if (!ranked[i]) {
        after.add(e);
        continue;
      }
      boolean won = sides.get(i) == winner;
      boolean drawn = winner < 0;
      after.add(
          new RankingDef.Entry(
              e.name(),
              e.rating() + change[i],
              e.matches() + 1,
              e.wins() + (won ? 1 : 0),
              e.draws() + (drawn ? 1 : 0),
              e.losses() + (won || drawn ? 0 : 1)));
    }
    return after;
  }

  /** A profile has a new name: its place goes with it (FX_R13.09). */
  void rename(String from, String to) {
    int at = find(from);
    if (at >= 0) {
      RankingDef.Entry e = players.get(at);
      players.set(
          at, new RankingDef.Entry(to, e.rating(), e.matches(), e.wins(), e.draws(), e.losses()));
      save();
    }
  }

  /** A profile is taken away: it leaves the list. */
  void forget(String name) {
    int at = find(name);
    if (at >= 0) {
      players.remove(at);
      save();
    }
  }

  private int find(String name) {
    for (int i = 0; i < players.size(); i++) {
      if (players.get(i).name().equalsIgnoreCase(name)) {
        return i;
      }
    }
    return -1;
  }

  private void save() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeRanking(new RankingDef(FormatVersion.RANKING, players), out);
    files.write(FILE, out.toByteArray());
  }
}
