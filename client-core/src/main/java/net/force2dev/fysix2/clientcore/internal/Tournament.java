package net.force2dev.fysix2.clientcore.internal;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import net.force2dev.fysix2.clientcore.api.HomeFiles;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.StandingsDef;
import net.force2dev.fysix2.format.api.TournamentDef;

/**
 * A tournament of up to eight local players, all against all, with points for a win and a draw
 * (FX_R13.07, docs/adr/0082). The matches follow a fixed order, round by round, so that no one
 * plays twice in a round. The tournament under way is saved in the player's own files after it
 * starts and after every match, so that one interrupted, by leaving its table or closing the game,
 * is resumed where it stood; it is gone once ended or abandoned. A file that cannot be read, is of
 * a newer version, does not follow the order, or names a level or rule set the game no longer has
 * is set aside, and the menu says so (FX_R19.10).
 */
final class Tournament {

  /** The file's name in the player's directory. */
  static final String FILE = "turnering.json";

  private final HomeFiles files;
  private TournamentDef current;

  /** The name a broken file was set aside as; empty when none was. */
  private final String setAside;

  /**
   * Reads the tournament under way, if any.
   *
   * @param files the player's files
   * @param playable whether the game can play a tournament's matches: it has the level, the rules
   *     and the bots' level it names
   * @param logger where a file set aside is told
   */
  Tournament(HomeFiles files, Predicate<TournamentDef> playable, System.Logger logger) {
    this.files = files;
    String aside = "";
    try {
      byte[] content = files.read(FILE);
      if (content != null) {
        TournamentDef read = Formats.readTournament(new ByteArrayInputStream(content), FILE);
        List<int[]> order = order(read.entrants().size());
        for (int m = 0; m < read.played().size(); m++) {
          TournamentDef.Result result = read.played().get(m);
          if (result.first() != order.get(m)[0] || result.second() != order.get(m)[1]) {
            throw new IllegalStateException(
                "played[" + m + "]: not the match its order gives here");
          }
        }
        if (!playable.test(read)) {
          throw new IllegalStateException("the game has not the level, rules or bots it names");
        }
        current = read;
      }
    } catch (RuntimeException e) {
      // Whatever the reading throws, the game starts: as the other stores of the player's files.
      aside = files.setAside(FILE);
      logger.log(
          System.Logger.Level.WARNING,
          "turneringen gick inte att läsa och är sparad som " + aside,
          e);
    }
    setAside = aside;
  }

  /** What the main menu says of a broken file, in the language in force; empty for none. */
  String notice(Texts texts) {
    return setAside.isEmpty() ? "" : texts.format("notice.tournament", setAside);
  }

  /**
   * The tournament under way.
   *
   * @return it, or null when there is none
   */
  TournamentDef current() {
    return current;
  }

  /** Starts a tournament, and saves it. */
  void start(TournamentDef fresh) {
    current = fresh;
    save();
  }

  /**
   * Keeps the result of the next match, and saves.
   *
   * @param winner the entrant who won, or {@link TournamentDef.Result#DRAW}
   */
  void played(int winner) {
    current = withResult(current, winner);
    save();
  }

  /** A profile has a new name: an entrant that is that profile keeps to it (FX_R13.09). */
  void rename(String from, String to) {
    if (current == null) {
      return;
    }
    List<TournamentDef.Entrant> entrants = new ArrayList<>();
    boolean changed = false;
    for (TournamentDef.Entrant e : current.entrants()) {
      boolean renamed = TournamentDef.PROFILE.equals(e.kind()) && e.name().equalsIgnoreCase(from);
      entrants.add(renamed ? new TournamentDef.Entrant(e.kind(), to) : e);
      changed |= renamed;
    }
    if (changed) {
      current =
          new TournamentDef(
              current.formatVersion(),
              current.level(),
              current.rules(),
              current.botLevel(),
              entrants,
              current.played());
      save();
    }
  }

  /** Ends the tournament, played out or abandoned: it is no longer kept. */
  void end() {
    current = null;
    files.delete(FILE);
  }

  /**
   * The order of the matches of a tournament: round by round, by the circle method, each entrant
   * meeting each other once. With an odd number one entrant sits out each round. Who flies the
   * first seat alternates, so that no one has it in every match.
   *
   * @param entrants the number of entrants
   * @return each match as the places of the entrants of its first and second seat
   */
  static List<int[]> order(int entrants) {
    int seats = entrants + entrants % 2;
    int fixed = seats - 1;
    List<int[]> order = new ArrayList<>();
    for (int round = 0; round < seats - 1; round++) {
      for (int i = 0; i < seats / 2; i++) {
        int a = i == 0 ? round : (round + i) % fixed;
        int b = i == 0 ? fixed : (round - i + fixed) % fixed;
        if (a >= entrants || b >= entrants) {
          // The one who meets the empty seat sits this round out.
          continue;
        }
        // The entrant who stays put would otherwise have the second seat in every match.
        boolean swap = i == 0 && round % 2 == 1;
        order.add(swap ? new int[] {b, a} : new int[] {a, b});
      }
    }
    return order;
  }

  /**
   * The next match of a tournament.
   *
   * @param tournament the tournament
   * @return the places of the entrants of its first and second seat, or null when all are played
   */
  static int[] next(TournamentDef tournament) {
    List<int[]> order = order(tournament.entrants().size());
    int played = tournament.played().size();
    return played < order.size() ? order.get(played) : null;
  }

  /**
   * A tournament with the result of its next match added.
   *
   * @param tournament the tournament
   * @param winner the entrant who won, or {@link TournamentDef.Result#DRAW}
   * @return the tournament after the match
   */
  static TournamentDef withResult(TournamentDef tournament, int winner) {
    int[] match = next(tournament);
    List<TournamentDef.Result> played = new ArrayList<>(tournament.played());
    played.add(new TournamentDef.Result(match[0], match[1], winner));
    return new TournamentDef(
        tournament.formatVersion(),
        tournament.level(),
        tournament.rules(),
        tournament.botLevel(),
        tournament.entrants(),
        played);
  }

  /**
   * One entrant's line in the table.
   *
   * @param entrant its place among the entrants
   * @param played the matches it has played
   * @param won the matches it won
   * @param drawn the matches that ended with no winner
   * @param lost the matches it lost
   * @param points its points: for each win and each draw what the rules give
   */
  record Standing(int entrant, int played, int won, int drawn, int lost, int points) {}

  /**
   * The table: every entrant by its points, then by its wins, then in the order they were entered.
   *
   * @param tournament the tournament
   * @param rules the points of a win and of a draw
   * @return a line per entrant, the best first
   */
  static List<Standing> table(TournamentDef tournament, StandingsDef rules) {
    int count = tournament.entrants().size();
    int[] won = new int[count];
    int[] drawn = new int[count];
    int[] lost = new int[count];
    for (TournamentDef.Result result : tournament.played()) {
      if (result.winner() == TournamentDef.Result.DRAW) {
        drawn[result.first()]++;
        drawn[result.second()]++;
      } else {
        won[result.winner()]++;
        lost[result.winner() == result.first() ? result.second() : result.first()]++;
      }
    }
    List<Standing> table = new ArrayList<>();
    for (int e = 0; e < count; e++) {
      table.add(
          new Standing(
              e,
              won[e] + drawn[e] + lost[e],
              won[e],
              drawn[e],
              lost[e],
              won[e] * rules.winPoints() + drawn[e] * rules.drawPoints()));
    }
    table.sort(
        Comparator.comparingInt(Standing::points)
            .reversed()
            .thenComparing(Comparator.comparingInt(Standing::won).reversed())
            .thenComparingInt(Standing::entrant));
    return table;
  }

  /**
   * The places of a table's lines: those with as many points and wins share a place.
   *
   * @param table the table, as {@link #table} orders it
   * @return each line's place, from 1
   */
  static List<Integer> places(List<Standing> table) {
    List<Integer> places = new ArrayList<>();
    for (int i = 0; i < table.size(); i++) {
      Standing s = table.get(i);
      boolean shared =
          i > 0 && table.get(i - 1).points() == s.points() && table.get(i - 1).won() == s.won();
      places.add(shared ? places.get(i - 1) : i + 1);
    }
    return places;
  }

  private void save() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeTournament(current, out);
    files.write(FILE, out.toByteArray());
  }
}
