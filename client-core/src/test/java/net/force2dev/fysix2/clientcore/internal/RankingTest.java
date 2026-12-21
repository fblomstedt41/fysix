package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.force2dev.fysix2.clientcore.MemoryHome;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.RankingDef;
import net.force2dev.fysix2.format.api.StandingsDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The ranking list between the profiles (FX_R13.11, docs/adr/0082): an Elo rating, moved after
 * every match two profiles played on different sides, kept in the player's files.
 */
class RankingTest {

  /** The game's own files. */
  static byte[] asset(String path) {
    try {
      return java.nio.file.Files.readAllBytes(
          java.nio.file.Path.of(System.getProperty("fysix.assets")).resolve(path));
    } catch (java.io.IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  /** The shipped rules: start 1000, step 32, spread 400. */
  static final StandingsDef RULES =
      Formats.readStandings(
          new ByteArrayInputStream(asset("data/standings.json")), "data/standings.json");

  static final Texts SWEDISH = Texts.read(RankingTest::asset).get("sv");

  private static final System.Logger LOG = System.getLogger("test");

  private static RankingDef saved(MemoryHome home) {
    return Formats.readRanking(
        new ByteArrayInputStream(home.files.get(Ranking.FILE)), Ranking.FILE);
  }

  @Test
  @Krav("FX_R13.11")
  void aWinBetweenTwoNewProfilesMovesEachBySixteenAndTheListIsKeptForTheNextStart() {
    MemoryHome home = new MemoryHome();
    Ranking ranking = new Ranking(home, RULES, LOG);
    assertEquals(List.of(), ranking.table());
    ranking.afterMatch(List.of("Anna", "Bo"), List.of(0, 1), 0);
    assertEquals(
        List.of(
            new RankingDef.Entry("Anna", 1016, 1, 1, 0, 0),
            new RankingDef.Entry("Bo", 984, 1, 0, 0, 1)),
        ranking.table());
    assertEquals(saved(home).players(), ranking.table(), "saved after the match");
    // The next start reads it, and the order is by rating.
    Ranking next = new Ranking(home, RULES, LOG);
    next.afterMatch(List.of("Bo", "Anna"), List.of(0, 1), 0);
    // Bo, rated 32 below Anna, is expected to win 45 % of the time: an upset gives 17 points.
    assertEquals(
        List.of(
            new RankingDef.Entry("Bo", 1001, 2, 1, 0, 1),
            new RankingDef.Entry("Anna", 999, 2, 1, 0, 1)),
        next.table());
    assertEquals(1, next.place("bo"), "found whatever its case");
    assertEquals(2, next.place("Anna"));
    assertEquals(0, next.place("Cecilia"), "not ranked");
  }

  @Test
  @Krav("FX_R13.11")
  void aDrawPullsTwoRatingsTogetherAndTwoWhoBothLostToAThirdSideDrawWithEachOther() {
    MemoryHome home = new MemoryHome();
    Ranking ranking = new Ranking(home, RULES, LOG);
    ranking.afterMatch(List.of("Anna", "Bo"), List.of(0, 1), 0);
    ranking.afterMatch(List.of("Anna", "Bo"), List.of(0, 1), -1);
    // Anna 1016 against Bo 984 draws: Bo gains round(32 * (0.5 - 0.454)) = 1.
    assertEquals(1015, ranking.of("Anna").rating());
    assertEquals(985, ranking.of("Bo").rating());
    assertEquals(1, ranking.of("Bo").draws());
    // Three profiles, each on a side of its own, and a bot's side, 3, wins: no profile beat
    // another, so each pair of them is a draw; the bot is not ranked.
    ranking.afterMatch(List.of("Anna", "Bo", "Cecilia"), List.of(0, 1, 2), 3);
    // Cecilia, new at 1000, draws with Anna at 1015 (+1) and with Bo at 985 (-1).
    assertEquals(new RankingDef.Entry("Cecilia", 1000, 1, 0, 0, 1), ranking.of("Cecilia"));
    assertEquals(1013, ranking.of("Anna").rating(), "-1 against Bo, -1 against Cecilia");
    assertEquals(987, ranking.of("Bo").rating(), "+1 against each");
    assertEquals(1, ranking.of("Anna").losses(), "the match itself the bot won");
    // Teammates are not rated against each other: one team of two profiles, the other a bot.
    List<RankingDef.Entry> before = ranking.table();
    ranking.afterMatch(List.of("Anna", "Bo"), List.of(0, 0), 0);
    assertEquals(before, ranking.table(), "no other profile on another side: no ranked match");
    // A match of one profile against bots changes nothing either.
    ranking.afterMatch(List.of("Anna"), List.of(0), 1);
    assertEquals(before, ranking.table());
  }

  @Test
  @Krav("FX_R13.11")
  void theRuleIsDeterministicAndKeepsTheSumOfTheRatingsOverManySeededMatches() {
    for (long seed = 1; seed <= 20; seed++) {
      List<RankingDef.Entry> first = playSeeded(seed);
      assertEquals(first, playSeeded(seed), "seed " + seed + ": the same matches, the same list");
      int sum = first.stream().mapToInt(RankingDef.Entry::rating).sum();
      assertEquals(RULES.startRating() * first.size(), sum, "seed " + seed + ": nothing is made");
    }
  }

  /** Two hundred matches of two to four of six profiles, sides and winners drawn from a seed. */
  private static List<RankingDef.Entry> playSeeded(long seed) {
    SplittableRandom random = new SplittableRandom(seed);
    Ranking ranking = new Ranking(new MemoryHome(), RULES, LOG);
    List<String> all = List.of("Anna", "Bo", "Cecilia", "Dan", "Eva", "Filip");
    for (int m = 0; m < 200; m++) {
      List<String> names = new ArrayList<>(all);
      int count = random.nextInt(2, 5);
      List<String> playing = new ArrayList<>();
      List<Integer> teams = new ArrayList<>();
      for (int p = 0; p < count; p++) {
        playing.add(names.remove(random.nextInt(names.size())));
        teams.add(random.nextInt(count));
      }
      ranking.afterMatch(playing, teams, random.nextInt(-1, count));
    }
    return ranking.table();
  }

  @Test
  @Krav({"FX_R13.11", "FX_R19.10"})
  void aBrokenOrNewerListIsSetAsideAndTheGameStartsWithNoneAndSaysSo() {
    for (String content :
        List.of(
            "{ \"formatVersion\" : 1, \"players\" : [ { \"name\" : \"\" } ] }",
            "{ \"formatVersion\" : 2, \"players\" : [] }",
            "not json")) {
      MemoryHome home = new MemoryHome();
      home.files.put(Ranking.FILE, content.getBytes(StandardCharsets.UTF_8));
      Ranking ranking = new Ranking(home, RULES, LOG);
      assertEquals(List.of(), ranking.table(), content);
      assertTrue(home.files.containsKey("ranglista.json.trasig"), content);
      assertTrue(ranking.notice(SWEDISH).contains("ranglista.json.trasig"));
    }
    MemoryHome home = new MemoryHome();
    assertEquals("", new Ranking(home, RULES, LOG).notice(SWEDISH));
  }

  @Test
  @Krav("FX_R13.11")
  void aProfileRenamedKeepsItsPlaceAndOneDeletedLeavesTheList() {
    MemoryHome home = new MemoryHome();
    Ranking ranking = new Ranking(home, RULES, LOG);
    ranking.afterMatch(List.of("Anna", "Bo"), List.of(0, 1), 1);
    ranking.rename("anna", "Annika");
    assertEquals(984, ranking.of("Annika").rating());
    assertNull(ranking.of("Anna"));
    ranking.forget("Bo");
    assertEquals(List.of(new RankingDef.Entry("Annika", 984, 1, 0, 0, 1)), saved(home).players());
    assertEquals(FormatVersion.RANKING, saved(home).formatVersion());
  }
}
