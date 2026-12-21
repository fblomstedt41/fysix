package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.ProfilesDef;
import net.force2dev.fysix2.format.api.RankingDef;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The ranking list between the profiles (FX_R13.11), the tournament (FX_R13.07) and the named bots
 * (FX_R12.09) in the game's menus and matches (docs/adr/0082).
 */
class TournamentGameTest {

  private static final double FRAME = 1.0 / 60;

  private static GameSessionTest.Game game(MemoryHome home) {
    return new GameSessionTest.Game(Map.of(), null, System.getLogger("test"), home);
  }

  /** Two profiles: Anna with player 2's keys, Bo with player 1's. */
  static MemoryHome annaAndBo() {
    SettingsDef shipped = InputMapperTest.shipped();
    MemoryHome home = new MemoryHome();
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeProfiles(
        new ProfilesDef(
            FormatVersion.PROFILES,
            List.of(
                new ProfilesDef.Profile(
                    "Anna", "yellow", shipped.players().get(1), ProfilesDef.Stats.NONE),
                new ProfilesDef.Profile(
                    "Bo", "red", shipped.players().get(0), ProfilesDef.Stats.NONE))),
        out);
    home.files.put("profiler.json", out.toByteArray());
    return home;
  }

  private static List<String> labels(GameSessionTest.Game game) {
    return game.menu().rows().stream().map(MenuRow::label).toList();
  }

  private static RankingDef ranking(MemoryHome home) {
    return Formats.readRanking(
        new ByteArrayInputStream(home.files.get("ranglista.json")), "ranglista.json");
  }

  /** Changes a row until it shows a value. */
  private static void choose(GameSessionTest.Game game, String row, String value) {
    game.select(row);
    for (int i = 0; i < 30 && !game.value(row).equals(value); i++) {
      game.press("Right");
    }
    assertEquals(value, game.value(row));
  }

  /**
   * Plays the match on the screen with a key held, until the results: under Klassisk a ship that
   * only thrusts crashes into the level three times in about forty seconds.
   */
  private static MenuScreen playHolding(GameSessionTest.Game game, String key) {
    game.session.input().keyDown(key);
    for (int f = 0; f < 120 * 60 && game.session.menu() == null; f++) {
      game.session.frame(FRAME);
    }
    game.session.input().keyUp(key);
    MenuScreen results = game.menu();
    assertTrue(results != null, "the match ended");
    for (int f = 0; f < 100; f++) {
      game.session.frame(FRAME);
    }
    return results;
  }

  @Test
  @Krav("FX_R13.11")
  void aDuelBetweenTwoProfilesMovesTheirRatingsWhichTheRankingPageAndTheProfilePagesShow() {
    MemoryHome home = annaAndBo();
    GameSessionTest.Game game = game(home);
    game.press("Enter");
    choose(game, "Spelare 1", "Bo");
    choose(game, "Spelare 2", "Anna");
    choose(game, "Regler", "Klassisk");
    game.select("Starta");
    game.press("Enter");
    // Bo, on player 1's keys, only thrusts, and crashes three times: Anna wins.
    MenuScreen results = playHolding(game, "Up");
    assertEquals("Anna vann", results.title(), "a profile is named in the results");
    assertTrue(results.lines().get(1).startsWith("Bo\t"), results.lines().toString());
    // The file keeps the profiles in the order they first played a ranked match: by their seats.
    assertEquals(
        List.of(
            new RankingDef.Entry("Bo", 984, 1, 0, 0, 1),
            new RankingDef.Entry("Anna", 1016, 1, 1, 0, 0)),
        ranking(home).players(),
        "updated after the match, and saved");
    game.press("Enter");
    // The ranking's page, from the profiles' list; the next start finds the same.
    for (GameSessionTest.Game g : List.of(game, game(home))) {
      g.select("Profiler");
      g.press("Enter");
      assertEquals(List.of("Anna", "Bo", "Ny profil", "Ranglista"), labels(g));
      g.select("Ranglista");
      g.press("Enter");
      MenuScreen page = g.menu();
      assertEquals("Ranglista", page.title());
      assertTrue(page.lines().get(3).startsWith("1. Anna\t"), page.lines().toString());
      assertTrue(page.lines().get(3).contains("\t1016\t"), page.lines().toString());
      assertTrue(page.lines().get(4).startsWith("2. Bo\t"), page.lines().toString());
      g.press("Escape");
      g.select("Bo");
      g.press("Enter");
      assertTrue(
          g.menu().lines().contains("Ranglista: plats 2 av 2   Betyg 984"),
          g.menu().lines().toString());
      g.press("Escape");
      g.press("Escape");
    }
  }

  @Test
  @Krav({"FX_R13.07", "FX_R13.11", "FX_R12.09"})
  void aTournamentOfThreeIsPlayedInOrderWithItsTableBetweenMatchesResumedAfterARestart() {
    MemoryHome home = annaAndBo();
    GameSessionTest.Game game = game(home);
    game.select("Turnering");
    game.press("Enter");
    assertEquals("Ny turnering", game.menu().title());
    assertEquals(
        List.of(
            "Bana",
            "Regler",
            "Botarnas nivå",
            "Deltagare 1",
            "Deltagare 2",
            "Deltagare 3",
            "Deltagare 4",
            "Deltagare 5",
            "Deltagare 6",
            "Deltagare 7",
            "Deltagare 8",
            "Starta turneringen"),
        labels(game),
        "up to eight entrants");
    choose(game, "Regler", "Klassisk");
    choose(game, "Deltagare 1", "Anna");
    choose(game, "Deltagare 2", "Bo");
    choose(game, "Deltagare 3", "Ada (bot)");
    game.select("Starta turneringen");
    game.press("Enter");
    MenuScreen table = game.menu();
    assertEquals("Turnering", table.title());
    assertTrue(table.lines().contains("Match 1 av 3: Bo mot Ada (bot)"), table.lines().toString());
    // Bo flies the first seat on player 1's keys, though Bo's profile has them too, and crashes.
    game.select("Spela nästa match");
    game.press("Enter");
    MenuScreen results = playHolding(game, "Up");
    assertEquals("Ada (bot) vann", results.title(), "the results name the bot");
    assertEquals(List.of("Till turneringen"), labels(game));
    game.press("Enter");
    table = game.menu();
    assertTrue(table.lines().get(4).startsWith("1. Ada (bot)\t"), table.lines().toString());
    assertTrue(table.lines().get(4).endsWith("\t3"), "3 points for a win: " + table.lines());
    assertTrue(
        table.lines().contains("Match 2 av 3: Ada (bot) mot Anna"), table.lines().toString());
    // The game is closed between matches: the next start resumes the tournament at its table.
    game = game(home);
    game.select("Turnering");
    game.press("Enter");
    assertEquals("Turnering", game.menu().title());
    assertEquals(table.lines(), game.menu().lines(), "where it stood");
    // A match left from the pause is not counted, and is next again.
    game.select("Spela nästa match");
    game.press("Enter");
    for (int f = 0; f < 60; f++) {
      game.session.frame(FRAME);
    }
    game.press("Escape");
    game.select("Avbryt matchen");
    game.press("Enter");
    assertEquals("Turnering", game.menu().title());
    assertEquals(table.lines(), game.menu().lines());
    // Anna flies the second seat on player 2's keys, and crashes; then Anna against Bo, where Anna
    // in the first seat crashes: a match between two profiles, and so ranked.
    game.select("Spela nästa match");
    game.press("Enter");
    playHolding(game, "W");
    game.press("Enter");
    game.select("Spela nästa match");
    game.press("Enter");
    assertEquals("Bo vann", playHolding(game, "Up").title());
    game.press("Enter");
    table = game.menu();
    assertTrue(
        table.lines().contains("Turneringen är slut. Ada (bot) vann."), table.lines().toString());
    assertTrue(table.lines().get(4).endsWith("\t6"), table.lines().toString());
    assertTrue(table.lines().get(5).startsWith("2. Bo\t"), table.lines().toString());
    assertEquals(List.of("Avsluta turneringen", "Till menyn, turneringen sparas"), labels(game));
    assertEquals(
        List.of(
            new RankingDef.Entry("Anna", 984, 1, 0, 0, 1),
            new RankingDef.Entry("Bo", 1016, 1, 1, 0, 0)),
        ranking(home).players(),
        "Bo's win over Anna is ranked; their matches against the bot are not");
    // Ended, it is gone, and the next tournament is set up anew.
    game.select("Avsluta turneringen");
    game.press("Enter");
    assertFalse(home.files.containsKey("turnering.json"));
    game.select("Turnering");
    game.press("Enter");
    assertEquals("Ny turnering", game.menu().title());
  }

  @Test
  @Krav("FX_R13.07")
  void eightEntrantsMakeTwentyEightMatchesAndAnAbandonedTournamentIsGone() {
    MemoryHome home = new MemoryHome();
    GameSessionTest.Game game = game(home);
    game.select("Turnering");
    game.press("Enter");
    choose(game, "Regler", "Klassisk");
    for (int e = 3; e <= 8; e++) {
      choose(game, "Deltagare " + e, "gäst");
    }
    game.select("Starta turneringen");
    game.press("Enter");
    MenuScreen table = game.menu();
    assertTrue(
        table.lines().contains("Match 1 av 28: Gäst 1 mot Gäst 8"), table.lines().toString());
    assertTrue(table.lines().contains("Alla möter alla en gång: vinst 3 poäng, oavgjort 1."));
    assertEquals(8, table.lines().stream().filter(l -> l.matches("\\d\\. Gäst \\d.*")).count());
    // Guests play under the settings' players 1 and 2, and are known by their numbers there; Gäst
    // 1, in the first seat, only thrusts, and crashes three times.
    game.select("Spela nästa match");
    game.press("Enter");
    assertEquals("Spelare 2 vann", playHolding(game, "Up").title());
    game.press("Enter");
    table = game.menu();
    assertTrue(table.lines().get(4).startsWith("1. Gäst 8\t"), table.lines().toString());
    assertTrue(
        table.lines().contains("Match 2 av 28: Gäst 2 mot Gäst 7"), table.lines().toString());
    game.select("Avbryt turneringen");
    game.press("Enter");
    assertEquals("Fysix 2", game.menu().title());
    assertFalse(home.files.containsKey("turnering.json"), "abandoned, it is not kept");
    // No profile has played another: the ranking's page says so.
    game.select("Profiler");
    game.press("Enter");
    game.select("Ranglista");
    game.press("Enter");
    assertTrue(
        game.menu().lines().contains("Ingen profil har spelat en match mot en annan profil än."),
        game.menu().lines().toString());
    game.press("Escape");
    game.press("Escape");
    // Fewer than two cannot start.
    game.select("Turnering");
    game.press("Enter");
    choose(game, "Deltagare 2", "ingen");
    MenuRow start = game.menu().rows().get(game.menu().rows().size() - 1);
    assertEquals(new MenuRow("Starta turneringen", "minst två deltagare", false), start);
  }

  @Test
  @Krav("FX_R13.11")
  void aTeamMatchRanksEachProfileAgainstTheProfilesOfTheOtherTeamNotItsTeammates() {
    // Anna and Carl on the red team, Bo and a bot on the blue; Anna and Bo ranked before.
    SettingsDef shipped = InputMapperTest.shipped();
    MemoryHome home = new MemoryHome();
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeProfiles(
        new ProfilesDef(
            FormatVersion.PROFILES,
            List.of(
                new ProfilesDef.Profile(
                    "Anna", "yellow", shipped.players().get(0), ProfilesDef.Stats.NONE),
                new ProfilesDef.Profile(
                    "Bo", "red", shipped.players().get(1), ProfilesDef.Stats.NONE),
                new ProfilesDef.Profile(
                    "Carl", "green", shipped.players().get(2), ProfilesDef.Stats.NONE))),
        out);
    home.files.put("profiler.json", out.toByteArray());
    ByteArrayOutputStream list = new ByteArrayOutputStream();
    Formats.writeRanking(
        new RankingDef(
            FormatVersion.RANKING,
            List.of(
                new RankingDef.Entry("Anna", 1100, 4, 3, 0, 1),
                new RankingDef.Entry("Bo", 1000, 4, 1, 0, 3))),
        list);
    home.files.put("ranglista.json", list.toByteArray());
    GameSessionTest.Game game = game(home);
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 12 && !"Strid".equals(game.value("Läge")); i++) {
      game.press("Right");
    }
    assertEquals("Strid", game.value("Läge"));
    assertEquals("två lag", game.value("Lag"));
    assertEquals("4", game.value("Skepp"));
    choose(game, "Spelare 1", "Anna");
    choose(game, "Spelare 2", "Bo");
    choose(game, "Spelare 3", "Carl");
    choose(game, "Spelare 4", "bot Dag, svår");
    game.select("Starta");
    game.press("Enter");
    // The places take the teams in turn: Anna and Carl red (0), Bo and the bot blue (1). The
    // people fly nothing; the bot shoots the red ships down until blue has its three points.
    for (int slot = 0; slot < 4; slot++) {
      assertEquals(slot % 2, game.session.view().status(slot).team());
    }
    game.playUntilResults(200);
    MenuScreen results = game.menu();
    assertTrue(results != null, "the match ended");
    assertTrue(results.title().startsWith("Blå laget vann  0 - 3"), results.title());
    // Each pair on different teams is one game, from the ratings before the match: Anna (1100)
    // loses to Bo (1000), -20 and +20; Carl (new, 1000) loses to Bo, -16 and +16. Anna and Carl
    // are teammates, not rated against each other (else Anna -4 and Carl +4 more); the bot is no
    // profile. Each of the three played one ranked match.
    assertEquals(
        List.of(
            new RankingDef.Entry("Anna", 1080, 5, 3, 0, 2),
            new RankingDef.Entry("Bo", 1036, 5, 2, 0, 3),
            new RankingDef.Entry("Carl", 984, 1, 0, 0, 1)),
        ranking(home).players(),
        "updated after the team match, and saved");
  }

  @Test
  @Krav("FX_R12.09")
  void aBotIsNamedInTheSetupAndTheResults() {
    GameSessionTest.Game game = game(new MemoryHome());
    game.press("Enter");
    // Each seat's bot has the name of its place among the named bots.
    choose(game, "Spelare 3", "bot Cleo, svår");
    choose(game, "Spelare 3", "ingen");
    choose(game, "Spelare 2", "bot Bruno, lätt");
    game.selectNth("liv", 1);
    game.press("Left");
    game.press("Left");
    game.select("Starta");
    game.press("Enter");
    game.playUntilResults(300);
    MenuScreen results = game.menu();
    assertEquals("Bruno (bot) vann", results.title());
    assertTrue(results.lines().get(1).startsWith("Spelare 1\t"), results.lines().toString());
    assertTrue(results.lines().get(2).startsWith("Bruno (bot)\t"), results.lines().toString());
    assertNull(game.home.files.get("ranglista.json"), "no profile played: nothing ranked");
  }
}
