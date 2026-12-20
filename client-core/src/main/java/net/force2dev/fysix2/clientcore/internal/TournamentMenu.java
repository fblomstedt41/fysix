package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.RankingDef;
import net.force2dev.fysix2.format.api.StandingsDef;
import net.force2dev.fysix2.format.api.TournamentDef;

/**
 * The menus of a tournament (FX_R13.07) and of the ranking list (FX_R13.11), docs/adr/0082: the
 * choices of a new tournament, its table between matches and at the end, and the ranking's page.
 */
final class TournamentMenu {

  /** Each entrant row cycles: no one, a guest, each free profile, each free named bot. */
  private static final int NONE = 0;

  private static final int GUEST = 1;
  private static final int PROFILE = 2;
  private static final int BOT = 3;

  /** The rows before the entrants: the level, the rule set and the bots' level. */
  private static final int FIRST_ENTRANT = 3;

  private int level;
  private int rules;

  /** The bots' level, an index into {@link DuelSetup#BOT_LEVELS}: medium to start with. */
  private int botLevel = 1;

  /** What each entrant row holds: {@link #NONE}, {@link #GUEST}, a profile or a bot. */
  private final int[] kinds = new int[TournamentDef.MOST_ENTRANTS];

  /** For a profile or a bot, its place among the profiles or the named bots. */
  private final int[] which = new int[TournamentDef.MOST_ENTRANTS];

  /** A new tournament starts with two guests, as a duel starts with two people. */
  TournamentMenu() {
    kinds[0] = GUEST;
    kinds[1] = GUEST;
  }

  /** The row that starts the tournament. */
  int startRow() {
    return FIRST_ENTRANT + TournamentDef.MOST_ENTRANTS;
  }

  /** Tells whether at least two entrants are chosen. */
  boolean ready() {
    int count = 0;
    for (int kind : kinds) {
      count += kind == NONE ? 0 : 1;
    }
    return count >= 2;
  }

  /**
   * The rows of a new tournament's choices.
   *
   * @param texts the interface's texts
   * @param levels the duel's levels, by name
   * @param ruleNames the rule sets, by name
   * @param profiles the profiles, by name
   * @param bots the named bots
   * @return the rows; the last starts the tournament
   */
  List<MenuRow> rows(
      Texts texts,
      List<String> levels,
      List<String> ruleNames,
      List<String> profiles,
      List<String> bots) {
    forget(profiles.size(), bots.size());
    // A list of levels made shorter, as when the player's own are read again, keeps a level.
    level = Math.min(level, levels.size() - 1);
    List<MenuRow> rows = new ArrayList<>();
    rows.add(new MenuRow(texts.get("setup.level"), levels.get(level), true));
    rows.add(new MenuRow(texts.get("setup.rules"), ruleNames.get(rules), true));
    rows.add(
        new MenuRow(
            texts.get("tournament.botLevel"),
            texts.get(
                switch (botLevel) {
                  case 0 -> "setup.difficultyEasy";
                  case 1 -> "setup.difficultyMedium";
                  default -> "setup.difficultyHard";
                }),
            true));
    for (int e = 0; e < TournamentDef.MOST_ENTRANTS; e++) {
      String value =
          switch (kinds[e]) {
            case GUEST -> texts.get("tournament.guest");
            case PROFILE -> profiles.get(which[e]);
            case BOT -> texts.format("bot.named", bots.get(which[e]));
            default -> texts.get("setup.nobody");
          };
      rows.add(new MenuRow(texts.format("tournament.entrant", e + 1), value, true));
    }
    // Every row but the start is changed with left and right (docs/adr/0125).
    rows.replaceAll(row -> row.as(MenuRow.Kind.SETTING));
    rows.add(
        new MenuRow(
            texts.get("tournament.start"),
            ready() ? "" : texts.get("tournament.needTwo"),
            ready()));
    return rows;
  }

  /** A profile or a bot no longer there, as one deleted, leaves its row. */
  private void forget(int profiles, int bots) {
    for (int e = 0; e < kinds.length; e++) {
      if ((kinds[e] == PROFILE && which[e] >= profiles) || (kinds[e] == BOT && which[e] >= bots)) {
        kinds[e] = NONE;
      }
    }
  }

  /**
   * Changes the choice on a row.
   *
   * @param row the row
   * @param direction +1 for the next choice, -1 for the previous
   * @param levels the number of the duel's levels
   * @param ruleSets the number of rule sets
   * @param profiles the number of profiles
   * @param bots the number of named bots
   */
  void change(int row, int direction, int levels, int ruleSets, int profiles, int bots) {
    switch (row) {
      case 0 -> level = Math.floorMod(level + direction, levels);
      case 1 -> rules = Math.floorMod(rules + direction, ruleSets);
      case 2 -> botLevel = Math.floorMod(botLevel + direction, DuelSetup.BOT_LEVELS.size());
      default -> {
        int e = row - FIRST_ENTRANT;
        if (e >= 0 && e < kinds.length) {
          next(e, direction, profiles, bots);
        }
      }
    }
  }

  /** The next choice of an entrant row: no one, a guest, each free profile, each free bot. */
  private void next(int entrant, int direction, int profiles, int bots) {
    List<int[]> choices = new ArrayList<>();
    choices.add(new int[] {NONE, 0});
    choices.add(new int[] {GUEST, 0});
    for (int p = 0; p < profiles; p++) {
      if (free(entrant, PROFILE, p)) {
        choices.add(new int[] {PROFILE, p});
      }
    }
    for (int b = 0; b < bots; b++) {
      if (free(entrant, BOT, b)) {
        choices.add(new int[] {BOT, b});
      }
    }
    int at = 0;
    for (int c = 0; c < choices.size(); c++) {
      int[] choice = choices.get(c);
      boolean same =
          choice[0] == kinds[entrant]
              && (kinds[entrant] == NONE || kinds[entrant] == GUEST || choice[1] == which[entrant]);
      if (same) {
        at = c;
      }
    }
    int[] chosen = choices.get(Math.floorMod(at + direction, choices.size()));
    kinds[entrant] = chosen[0];
    which[entrant] = chosen[1];
  }

  /** Tells whether no other entrant row holds a profile or a bot. */
  private boolean free(int entrant, int kind, int index) {
    for (int e = 0; e < kinds.length; e++) {
      if (e != entrant && kinds[e] == kind && which[e] == index) {
        return false;
      }
    }
    return true;
  }

  /**
   * The tournament the choices make: the entrants in the order of their rows.
   *
   * @param levelPath the chosen level's file
   * @param rulesPath the chosen rule set's file
   * @param profiles the profiles, by name
   * @param bots the named bots
   * @return the tournament, with no match played
   */
  TournamentDef tournament(
      String levelPath, String rulesPath, List<String> profiles, List<String> bots) {
    List<TournamentDef.Entrant> entrants = new ArrayList<>();
    for (int e = 0; e < kinds.length; e++) {
      switch (kinds[e]) {
        case GUEST -> entrants.add(new TournamentDef.Entrant(TournamentDef.GUEST, ""));
        case PROFILE ->
            entrants.add(new TournamentDef.Entrant(TournamentDef.PROFILE, profiles.get(which[e])));
        case BOT -> entrants.add(new TournamentDef.Entrant(TournamentDef.BOT, bots.get(which[e])));
        default -> {}
      }
    }
    return new TournamentDef(
        FormatVersion.TOURNAMENT,
        levelPath,
        rulesPath,
        DuelSetup.BOT_LEVELS.get(botLevel),
        entrants,
        List.of());
  }

  /** The level chosen, by its place among the duel's. */
  int level() {
    return level;
  }

  /** The rule set chosen, by its place. */
  int rules() {
    return rules;
  }

  /**
   * An entrant's name: its profile's, its bot's, or a guest's by its place.
   *
   * @param texts the interface's texts
   * @param tournament the tournament
   * @param entrant the entrant's place
   * @return the name
   */
  static String name(Texts texts, TournamentDef tournament, int entrant) {
    TournamentDef.Entrant e = tournament.entrants().get(entrant);
    return switch (e.kind()) {
      case TournamentDef.GUEST -> texts.format("tournament.guestName", entrant + 1);
      case TournamentDef.BOT -> texts.format("bot.named", e.name());
      default -> e.name();
    };
  }

  /**
   * The rows of the tournament's table: the next match, leaving and abandoning; once every match is
   * played, ending it and leaving.
   *
   * @param texts the interface's texts
   * @param tournament the tournament
   * @return the rows
   */
  static List<MenuRow> tableRows(Texts texts, TournamentDef tournament) {
    int[] next = Tournament.next(tournament);
    if (next == null) {
      return List.of(
          new MenuRow(texts.get("tournament.end"), "", true),
          new MenuRow(texts.get("tournament.leave"), "", true));
    }
    return List.of(
        new MenuRow(texts.get("tournament.play"), "", true),
        new MenuRow(texts.get("tournament.leave"), "", true),
        new MenuRow(texts.get("tournament.abandon"), "", true));
  }

  /**
   * What the tournament's page says: the points, whose keys each seat takes, the table, and the
   * next match or who won.
   *
   * @param texts the interface's texts
   * @param tournament the tournament
   * @param rules the points of a win and of a draw
   * @return the lines
   */
  static List<String> tableLines(Texts texts, TournamentDef tournament, StandingsDef rules) {
    List<String> lines = new ArrayList<>();
    lines.add(texts.format("tournament.rules", rules.winPoints(), rules.drawPoints()));
    lines.add(texts.get("tournament.keys"));
    lines.add("");
    String header = texts.get("tournament.header");
    lines.add(header);
    List<Integer> columns = GameFlow.columnEnds(header);
    List<Tournament.Standing> table = Tournament.table(tournament, rules);
    List<Integer> places = Tournament.places(table);
    for (int i = 0; i < table.size(); i++) {
      Tournament.Standing s = table.get(i);
      lines.add(
          aligned(
              places.get(i) + ". " + name(texts, tournament, s.entrant()),
              List.of(
                  Integer.toString(s.played()),
                  Integer.toString(s.won()),
                  Integer.toString(s.drawn()),
                  Integer.toString(s.lost()),
                  Integer.toString(s.points())),
              columns));
    }
    lines.add("");
    int[] next = Tournament.next(tournament);
    if (next != null) {
      lines.add(
          texts.format(
              "tournament.next",
              tournament.played().size() + 1,
              Tournament.order(tournament.entrants().size()).size(),
              name(texts, tournament, next[0]),
              name(texts, tournament, next[1])));
    } else {
      List<String> first = new ArrayList<>();
      for (int i = 0; i < table.size() && places.get(i) == 1; i++) {
        first.add(name(texts, tournament, table.get(i).entrant()));
      }
      lines.add(
          first.size() == 1
              ? texts.format("tournament.won", first.get(0))
              : texts.format("tournament.shared", String.join(", ", first)));
    }
    return lines;
  }

  /**
   * What the ranking's page says (FX_R13.11): the rule, then the profiles best first, each with its
   * place, rating and record; or that no one is ranked yet.
   *
   * @param texts the interface's texts
   * @param ranking the ranking list
   * @param rules the rating every profile starts at
   * @return the lines
   */
  static List<String> rankingLines(Texts texts, Ranking ranking, StandingsDef rules) {
    List<String> lines = new ArrayList<>();
    lines.add(texts.format("ranking.rule", rules.startRating()));
    lines.add("");
    List<RankingDef.Entry> table = ranking.table();
    if (table.isEmpty()) {
      lines.add(texts.get("ranking.empty"));
      return lines;
    }
    String header = texts.get("ranking.header");
    lines.add(header);
    List<Integer> columns = GameFlow.columnEnds(header);
    for (RankingDef.Entry e : table) {
      lines.add(
          aligned(
              ranking.place(e.name()) + ". " + e.name(),
              List.of(
                  Integer.toString(e.rating()),
                  Integer.toString(e.matches()),
                  Integer.toString(e.wins()),
                  Integer.toString(e.draws()),
                  Integer.toString(e.losses())),
              columns));
    }
    return lines;
  }

  /**
   * A row of a table: its name, then each number ending under the end of its column's heading, to
   * within half a space, by the widths the interface's font gives the letters, as the results do.
   */
  private static String aligned(String name, List<String> numbers, List<Integer> columns) {
    StringBuilder row = new StringBuilder(name);
    for (int n = 0; n < numbers.size(); n++) {
      int end = n < columns.size() ? columns.get(n) : 0;
      int room = end - TextMetrics.width(row.toString()) - TextMetrics.width(numbers.get(n));
      int spaces = Math.max(1, Math.round(room / (float) TextMetrics.width(" ")));
      row.append(" ".repeat(spaces)).append(numbers.get(n));
    }
    return row.toString();
  }
}
