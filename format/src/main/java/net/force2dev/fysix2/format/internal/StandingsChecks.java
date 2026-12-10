package net.force2dev.fysix2.format.internal;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.format.api.BotsDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.format.api.RankingDef;
import net.force2dev.fysix2.format.api.StandingsDef;
import net.force2dev.fysix2.format.api.TournamentDef;

/**
 * Rejects a ranking list, its rules, the named opponents or a tournament whose values the game has
 * no meaning for (docs/adr/0082).
 */
public final class StandingsChecks {

  private StandingsChecks() {}

  /** The longest name of a profile or a named opponent. */
  private static final int NAME_LENGTH = 16;

  /** The smallest factor of a trait's effect; the largest is its inverse. */
  private static final double SMALLEST_FACTOR = 0.05;

  /**
   * The numbers of the bots' data that must be whole: {@code defendEvery}, a count of ships, which
   * the team bots take as a whole number. No trait may change them.
   */
  private static final List<String> WHOLE_VALUES = List.of("defendEvery");

  /** The farthest a rating may lie from nothing, so that sums of ratings stay exact. */
  private static final int LARGEST_RATING = 1_000_000;

  private static void require(boolean ok, String source, String problem) {
    if (!ok) {
      throw new FormatException(source, problem);
    }
  }

  private static boolean whole(List<?> list) {
    if (list == null) {
      return false;
    }
    for (Object item : list) {
      if (item == null) {
        return false;
      }
    }
    return true;
  }

  private static boolean named(String name) {
    return name != null && !name.isBlank() && name.length() <= NAME_LENGTH;
  }

  /**
   * Checks the ranking list.
   *
   * @param ranking the list
   * @param source name used in the error message
   * @return the same list
   * @throws FormatException naming the first value that is wrong
   */
  public static RankingDef ranking(RankingDef ranking, String source) {
    require(whole(ranking.players()), source, "players: a list, empty when no one is ranked");
    List<String> names = new ArrayList<>();
    for (int i = 0; i < ranking.players().size(); i++) {
      RankingDef.Entry entry = ranking.players().get(i);
      String where = "players[" + i + "].";
      require(named(entry.name()), source, where + "name: 1 to 16 characters");
      String key = entry.name().toLowerCase(Locale.ROOT);
      require(!names.contains(key), source, where + "name: '" + entry.name() + "' is ranked twice");
      names.add(key);
      require(
          StrictMath.abs(entry.rating()) <= LARGEST_RATING,
          source,
          where + "rating: within " + LARGEST_RATING + " of 0");
      require(
          entry.wins() >= 0 && entry.draws() >= 0 && entry.losses() >= 0,
          source,
          where + "wins, draws, losses: not negative");
      require(
          entry.matches() == entry.wins() + entry.draws() + entry.losses(),
          source,
          where + "matches: the wins, draws and losses together");
    }
    return ranking;
  }

  /**
   * Checks the rules of the ranking and the tournament.
   *
   * @param standings the rules
   * @param source name used in the error message
   * @return the same rules
   * @throws FormatException naming the first value that is wrong
   */
  public static StandingsDef standings(StandingsDef standings, String source) {
    require(
        standings.startRating() > 0 && standings.startRating() <= LARGEST_RATING,
        source,
        "startRating: above 0, at most " + LARGEST_RATING);
    require(
        standings.ratingStep() > 0 && standings.ratingStep() <= 400,
        source,
        "ratingStep: above 0, at most 400");
    require(
        standings.ratingSpread() >= 100 && standings.ratingSpread() <= 10_000,
        source,
        "ratingSpread: 100 to 10000");
    require(
        standings.drawPoints() >= 0 && standings.winPoints() > standings.drawPoints(),
        source,
        "winPoints, drawPoints: a draw gives no fewer than 0 points and fewer than a win");
    return standings;
  }

  /**
   * The values a trait may change: the numbers of the bots' data, every bot's and a level's, but
   * not a whole number, which a factor would make a fraction (docs/adr/0092, addendum of
   * 2026-12-10).
   *
   * @return their names
   */
  public static List<String> traitValues() {
    List<String> names = new ArrayList<>();
    for (Class<?> type : List.of(BotsDef.Behaviour.class, BotsDef.Level.class)) {
      for (RecordComponent component : type.getRecordComponents()) {
        if (component.getType() == double.class && !WHOLE_VALUES.contains(component.getName())) {
          names.add(component.getName());
        }
      }
    }
    return names;
  }

  /**
   * Checks the named opponents.
   *
   * @param personalities the opponents and what their traits do
   * @param source name used in the error message
   * @return the same opponents
   * @throws FormatException naming the first value that is wrong
   */
  public static PersonalitiesDef personalities(PersonalitiesDef personalities, String source) {
    require(
        personalities.keepAway() >= 0 && personalities.keepAway() <= 1,
        source,
        "keepAway: a share of the distance a bot closes in to (closeIn of its firing range), 0 to 1");
    require(whole(personalities.effects()), source, "effects: a list");
    List<String> values = traitValues();
    List<String> seen = new ArrayList<>();
    for (int i = 0; i < personalities.effects().size(); i++) {
      PersonalitiesDef.Effect effect = personalities.effects().get(i);
      String where = "effects[" + i + "].";
      require(
          PersonalitiesDef.TRAITS.contains(effect.trait()),
          source,
          where + "trait: one of " + PersonalitiesDef.TRAITS);
      require(
          values.contains(effect.value()),
          source,
          where + "value: a number of the bots' data that is not a whole one, one of " + values);
      require(
          effect.factor() >= SMALLEST_FACTOR && effect.factor() <= 1 / SMALLEST_FACTOR,
          source,
          where + "factor: from " + SMALLEST_FACTOR + " to " + 1 / SMALLEST_FACTOR);
      String key = effect.trait() + " " + effect.value();
      require(
          !seen.contains(key),
          source,
          where + ": " + effect.trait() + " changes " + effect.value() + " once already");
      seen.add(key);
    }
    require(
        whole(personalities.bots()) && !personalities.bots().isEmpty(),
        source,
        "bots: a list of at least one");
    List<String> names = new ArrayList<>();
    for (int i = 0; i < personalities.bots().size(); i++) {
      PersonalitiesDef.Personality bot = personalities.bots().get(i);
      String where = "bots[" + i + "].";
      require(named(bot.name()), source, where + "name: 1 to 16 characters");
      String key = bot.name().toLowerCase(Locale.ROOT);
      require(!names.contains(key), source, where + "name: '" + bot.name() + "' is taken");
      names.add(key);
      require(bot.aggression() >= 0 && bot.aggression() <= 1, source, where + "aggression: 0 to 1");
      require(bot.caution() >= 0 && bot.caution() <= 1, source, where + "caution: 0 to 1");
    }
    require(
        whole(personalities.teamOrder())
            && personalities.teamOrder().size() == personalities.bots().size(),
        source,
        "teamOrder: a list of every bot's name once");
    List<String> ordered = new ArrayList<>();
    for (int i = 0; i < personalities.teamOrder().size(); i++) {
      String name = personalities.teamOrder().get(i);
      boolean known = false;
      for (PersonalitiesDef.Personality bot : personalities.bots()) {
        known |= bot.name().equals(name);
      }
      require(known, source, "teamOrder[" + i + "]: '" + name + "' is not a bot's name");
      require(!ordered.contains(name), source, "teamOrder[" + i + "]: '" + name + "' twice");
      ordered.add(name);
    }
    return personalities;
  }

  /**
   * Checks a tournament under way. Whether its level, rules, profiles and bots are the game's, and
   * whether its matches are the ones its order gives, is the game's check.
   *
   * @param tournament the tournament
   * @param source name used in the error message
   * @return the same tournament
   * @throws FormatException naming the first value that is wrong
   */
  public static TournamentDef tournament(TournamentDef tournament, String source) {
    require(tournament.level() != null && !tournament.level().isBlank(), source, "level: its file");
    require(tournament.rules() != null && !tournament.rules().isBlank(), source, "rules: its file");
    require(
        tournament.botLevel() != null && !tournament.botLevel().isBlank(),
        source,
        "botLevel: a level of the bots' data");
    require(
        whole(tournament.entrants())
            && tournament.entrants().size() >= 2
            && tournament.entrants().size() <= TournamentDef.MOST_ENTRANTS,
        source,
        "entrants: 2 to " + TournamentDef.MOST_ENTRANTS);
    List<String> names = new ArrayList<>();
    for (int i = 0; i < tournament.entrants().size(); i++) {
      TournamentDef.Entrant entrant = tournament.entrants().get(i);
      String where = "entrants[" + i + "].";
      require(
          TournamentDef.KINDS.contains(entrant.kind()),
          source,
          where + "kind: one of " + TournamentDef.KINDS);
      boolean guest = TournamentDef.GUEST.equals(entrant.kind());
      require(
          guest ? "".equals(entrant.name()) : named(entrant.name()),
          source,
          where + "name: " + (guest ? "empty for a guest" : "1 to 16 characters"));
      if (!guest) {
        String key = entrant.kind() + " " + entrant.name().toLowerCase(Locale.ROOT);
        require(!names.contains(key), source, where + "name: '" + entrant.name() + "' twice");
        names.add(key);
      }
    }
    int count = tournament.entrants().size();
    require(whole(tournament.played()), source, "played: a list, empty before the first match");
    require(
        tournament.played().size() <= count * (count - 1) / 2,
        source,
        "played: no more matches than every pair once");
    List<String> pairs = new ArrayList<>();
    for (int i = 0; i < tournament.played().size(); i++) {
      TournamentDef.Result result = tournament.played().get(i);
      String where = "played[" + i + "].";
      require(
          result.first() >= 0
              && result.first() < count
              && result.second() >= 0
              && result.second() < count
              && result.first() != result.second(),
          source,
          where + "first, second: two entrants, by their places");
      require(
          result.winner() == result.first()
              || result.winner() == result.second()
              || result.winner() == TournamentDef.Result.DRAW,
          source,
          where + "winner: first, second, or " + TournamentDef.Result.DRAW + " for a draw");
      String pair =
          StrictMath.min(result.first(), result.second())
              + " "
              + StrictMath.max(result.first(), result.second());
      require(!pairs.contains(pair), source, where + ": the two have played each other already");
      pairs.add(pair);
    }
    return tournament;
  }
}
