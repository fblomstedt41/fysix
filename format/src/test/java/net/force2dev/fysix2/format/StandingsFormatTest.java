package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.format.api.RankingDef;
import net.force2dev.fysix2.format.api.StandingsDef;
import net.force2dev.fysix2.format.api.TournamentDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The files of W8's part D (docs/adr/0082): the ranking list, its and the tournament's rules, the
 * named opponents, and a tournament under way.
 */
class StandingsFormatTest {

  private static final Path ASSETS = Path.of("..", "assets");

  private static InputStream text(String json) {
    return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
  }

  private static void assertRejected(Function<String, ?> reader, String json, String expected) {
    FormatException error = assertThrows(FormatException.class, () -> reader.apply(json));
    assertTrue(error.getMessage().contains(expected), error.getMessage());
  }

  private static RankingDef ranking(String json) {
    return Formats.readRanking(text(json), "ranglista.json");
  }

  private static TournamentDef tournament(String json) {
    return Formats.readTournament(text(json), "turnering.json");
  }

  private static PersonalitiesDef personalities(String json) {
    return Formats.readPersonalities(text(json), "data/personalities.json");
  }

  private static StandingsDef standings(String json) {
    return Formats.readStandings(text(json), "data/standings.json");
  }

  private static String written(RankingDef ranking) {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeRanking(ranking, out);
    return out.toString(StandardCharsets.UTF_8);
  }

  private static String written(TournamentDef tournament) {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeTournament(tournament, out);
    return out.toString(StandardCharsets.UTF_8);
  }

  @Test
  @Krav("FX_R13.11")
  void aRankingListKeepsEachProfilesRatingAndRecordAndRefusesOneThatCannotBeTrusted() {
    RankingDef ranking =
        new RankingDef(
            FormatVersion.RANKING,
            List.of(
                new RankingDef.Entry("Anna", 1016, 3, 2, 0, 1),
                new RankingDef.Entry("Bo", 984, 3, 1, 0, 2)));
    String good = written(ranking);
    assertEquals(ranking, ranking(good));
    assertRejected(StandingsFormatTest::ranking, good.replace("\"Bo\"", "\"ANNA\""), "twice");
    assertRejected(StandingsFormatTest::ranking, good.replace("\"Bo\"", "\"\""), "name");
    assertRejected(
        StandingsFormatTest::ranking,
        good.replace("\"matches\" : 3,\n    \"wins\" : 1", "\"matches\" : 4,\n    \"wins\" : 1"),
        "matches");
    assertRejected(
        StandingsFormatTest::ranking, good.replace("\"draws\" : 0", "\"draws\" : -1"), "draws");
    // A file of a newer version is refused, and so set aside by the game as a broken one.
    assertRejected(
        StandingsFormatTest::ranking,
        good.replace("\"formatVersion\" : 1", "\"formatVersion\" : 2"),
        "version");
    assertRejected(StandingsFormatTest::ranking, "{ \"formatVersion\" : 1 }", "players");
  }

  @Test
  @Krav("FX_R13.07")
  void aTournamentUnderWayKeepsItsEntrantsAndMatchesAndRefusesOneThatCannotBeTrusted() {
    TournamentDef tournament =
        new TournamentDef(
            FormatVersion.TOURNAMENT,
            "levels/tvillingarna.json",
            "data/rules/modern.json",
            "medium",
            List.of(
                new TournamentDef.Entrant(TournamentDef.PROFILE, "Anna"),
                new TournamentDef.Entrant(TournamentDef.GUEST, ""),
                new TournamentDef.Entrant(TournamentDef.BOT, "Ada")),
            List.of(
                new TournamentDef.Result(0, 2, 2),
                new TournamentDef.Result(1, 0, TournamentDef.Result.DRAW)));
    String good = written(tournament);
    assertEquals(tournament, tournament(good));
    assertRejected(StandingsFormatTest::tournament, good.replace("\"guest\"", "\"robot\""), "kind");
    assertRejected(
        StandingsFormatTest::tournament,
        good.replace("\"name\" : \"\"", "\"name\" : \"Bo\""),
        "empty for a guest");
    assertRejected(
        StandingsFormatTest::tournament,
        good.replace("\"winner\" : 2", "\"winner\" : 1"),
        "winner");
    assertRejected(
        StandingsFormatTest::tournament, good.replace("\"second\" : 2", "\"second\" : 3"), "first");
    assertRejected(
        StandingsFormatTest::tournament,
        good.replace("\"first\" : 1,\n    \"second\" : 0", "\"first\" : 2,\n    \"second\" : 0"),
        "already");
    assertRejected(
        StandingsFormatTest::tournament,
        written(
            new TournamentDef(
                FormatVersion.TOURNAMENT,
                "levels/tvillingarna.json",
                "data/rules/modern.json",
                "medium",
                tournament.entrants().subList(0, 2),
                List.of(new TournamentDef.Result(0, 1, 0), new TournamentDef.Result(1, 0, 1)))),
        "every pair once");
    assertRejected(
        StandingsFormatTest::tournament,
        good.replace("\"formatVersion\" : 1", "\"formatVersion\" : 2"),
        "version");
  }

  @Test
  @Krav("FX_R12.09")
  void theNamedOpponentsHaveTraitsAndEffectsOnTheBotsNumbersOnly() {
    String good =
        "{ \"formatVersion\" : 1, \"keepAway\" : 0.5,"
            + " \"effects\" : [ { \"trait\" : \"aggression\", \"value\" : \"closeIn\","
            + " \"factor\" : 0.5 }, { \"trait\" : \"caution\", \"value\" : \"eagerness\","
            + " \"factor\" : 0.7 } ],"
            + " \"bots\" : [ { \"name\" : \"Ada\", \"aggression\" : 0.8, \"caution\" : 0.2 } ] }";
    PersonalitiesDef read = personalities(good);
    assertEquals(new PersonalitiesDef.Personality("Ada", 0.8, 0.2), read.bot("Ada"));
    assertEquals(0.2, read.bot("Ada").trait(PersonalitiesDef.CAUTION));
    assertEquals(0, read.keepAway(read.bot("Ada")), "not cautious: never turns away");
    assertEquals(
        0.5 * 0.6,
        read.keepAway(new PersonalitiesDef.Personality("B", 0.5, 0.8)),
        1e-9,
        "from the keepAway at a caution of 1, down to none at ½");
    assertRejected(
        StandingsFormatTest::personalities, good.replace("\"closeIn\"", "\"level\""), "value");
    assertRejected(
        StandingsFormatTest::personalities, good.replace("\"closeIn\"", "\"aim\""), "value");
    // A whole number of ships would be scaled to a fraction, which the team bots cut off unseen
    // (docs/adr/0092, addendum of 2026-12-10).
    assertRejected(
        StandingsFormatTest::personalities,
        good.replace("\"closeIn\"", "\"defendEvery\""),
        "value");
    // Nor a count of the curved aim's headings: a factor would make a fraction of it, or pass the
    // bound on what a decision costs (docs/adr/0119).
    assertRejected(
        StandingsFormatTest::personalities,
        good.replace("\"closeIn\"", "\"curveHeadings\""),
        "value");
    assertRejected(
        StandingsFormatTest::personalities,
        good.replace("\"closeIn\"", "\"curveNarrow\""),
        "value");
    assertRejected(StandingsFormatTest::personalities, good.replace("0.5 }", "0 }"), "factor");
    assertRejected(StandingsFormatTest::personalities, good.replace("0.5 }", "25 }"), "factor");
    assertRejected(StandingsFormatTest::personalities, good.replace("0.5,", "1.5,"), "keepAway");
    assertRejected(
        StandingsFormatTest::personalities,
        good.replace("\"caution\" : 0.2", "\"caution\" : 1.2"),
        "caution");
    assertRejected(
        StandingsFormatTest::personalities,
        good.replace("\"aggression\", \"value\"", "\"fear\", \"value\""),
        "trait");
    assertRejected(
        StandingsFormatTest::personalities,
        good.replace(
            "\"caution\", \"value\" : \"eagerness\"", "\"aggression\", \"value\" : \"closeIn\""),
        "once already");
  }

  @Test
  @Krav("FX_R18.07")
  void aFileOfTheNamedOpponentsOfVersionOneSeatsTheTeamsFreePlacesInTheOpponentsOrder()
      throws IOException {
    // Version 2 holds the order in which a team mode's free places take the opponents' names
    // (docs/adr/0096); the game took the opponents' own order before, and a file of version 1
    // gets that order.
    PersonalitiesDef old;
    try (var in = StandingsFormatTest.class.getResourceAsStream("/data/v1/personalities.json")) {
      old = Formats.readPersonalities(in, "data/v1/personalities.json");
    }
    assertEquals(FormatVersion.PERSONALITIES, old.formatVersion());
    assertEquals(
        List.of("Ada", "Bruno", "Cleo", "Dag", "Esme", "Frej", "Gry", "Holger"), old.teamOrder());
    PersonalitiesDef shipped;
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/personalities.json"))) {
      shipped = Formats.readPersonalities(in, "data/personalities.json");
    }
    assertEquals(old.bots(), shipped.bots(), "the opponents are the same");
    assertEquals(old.effects(), shipped.effects());
    // A file of version 1 may not hold a field of version 2.
    String v1 =
        "{ \"formatVersion\" : 1, \"keepAway\" : 0.5, \"effects\" : [],"
            + " \"bots\" : [ { \"name\" : \"Ada\", \"aggression\" : 0.8, \"caution\" : 0.2 } ],"
            + " \"teamOrder\" : [ \"Ada\" ] }";
    assertRejected(StandingsFormatTest::personalities, v1, "teamOrder");
  }

  @Test
  @Krav("FX_R19.05")
  void theTeamOrderNamesEveryOpponentOnce() {
    String good =
        "{ \"formatVersion\" : 2, \"keepAway\" : 0.5, \"effects\" : [],"
            + " \"bots\" : [ { \"name\" : \"Ada\", \"aggression\" : 0.8, \"caution\" : 0.2 },"
            + " { \"name\" : \"Bo\", \"aggression\" : 0.5, \"caution\" : 0.5 } ],"
            + " \"teamOrder\" : [ \"Bo\", \"Ada\" ] }";
    assertEquals(List.of("Bo", "Ada"), personalities(good).teamOrder());
    assertRejected(
        StandingsFormatTest::personalities,
        good.replace("[ \"Bo\", \"Ada\" ]", "[ \"Bo\", \"Cleo\" ]"),
        "teamOrder[1]: 'Cleo' is not a bot's name");
    assertRejected(
        StandingsFormatTest::personalities,
        good.replace("[ \"Bo\", \"Ada\" ]", "[ \"Bo\", \"Bo\" ]"),
        "teamOrder[1]: 'Bo' twice");
    assertRejected(
        StandingsFormatTest::personalities,
        good.replace("[ \"Bo\", \"Ada\" ]", "[ \"Bo\" ]"),
        "teamOrder: a list of every bot's name once");
  }

  @Test
  @Krav({"FX_R13.07", "FX_R13.11", "FX_R12.09"})
  void theShippedRulesGiveThreePointsForAWinAndOneForADrawAndEveryOpponentADistinctName()
      throws IOException {
    StandingsDef rules;
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/standings.json"))) {
      rules = Formats.readStandings(in, "data/standings.json");
    }
    assertEquals(3, rules.winPoints(), "FX_R13.07");
    assertEquals(1, rules.drawPoints(), "FX_R13.07");
    assertTrue(rules.startRating() > 0 && rules.ratingStep() > 0);
    PersonalitiesDef bots;
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/personalities.json"))) {
      bots = Formats.readPersonalities(in, "data/personalities.json");
    }
    assertTrue(
        bots.bots().size() >= TournamentDef.MOST_ENTRANTS,
        "a tournament of eight bots has a name for each");
    assertRejected(
        StandingsFormatTest::standings,
        "{ \"formatVersion\" : 1, \"startRating\" : 1000, \"ratingStep\" : 32,"
            + " \"ratingSpread\" : 400, \"winPoints\" : 1, \"drawPoints\" : 1 }",
        "drawPoints");
    assertRejected(
        StandingsFormatTest::standings,
        "{ \"formatVersion\" : 1, \"startRating\" : 1000, \"ratingStep\" : 0,"
            + " \"ratingSpread\" : 400, \"winPoints\" : 3, \"drawPoints\" : 1 }",
        "ratingStep");
  }
}
