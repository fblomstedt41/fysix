package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.ProfilesDef;
import net.force2dev.fysix2.format.api.ProgressDef;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The campaign in the game (FX_R10.11, FX_R13.06, docs/adr/0070): its missions in order with their
 * stars, a mission opened by winning the ones it names, and the progress kept in the player's own
 * files, for each profile and for a player without one (FX_R13.09, FX_R19.09).
 */
class CampaignGameTest {

  /** A game whose first mission an event wins after a second, with two stars of three. */
  private static GameSessionTest.Game game(MemoryHome home) {
    return new GameSessionTest.Game(
        Map.of("missions/prov.json", MissionGameTest.wonAfterASecond()),
        InputMapperTest.shipped(),
        System.getLogger("test"),
        home);
  }

  /** Into the setup, with the mode Mission chosen. */
  private static void toMissions(GameSessionTest.Game game) {
    game.select("Spela");
    game.press("Enter");
    game.select("Läge");
    // The setup keeps the mode chosen before.
    for (int i = 0; i < 5 && !game.value("Läge").equals("Uppdrag"); i++) {
      game.press("Right");
    }
    assertEquals("Uppdrag", game.value("Läge"));
  }

  private static MenuRow row(GameSessionTest.Game game, String label) {
    return game.menu().rows().stream()
        .filter(r -> r.label().equals(label))
        .findFirst()
        .orElseThrow();
  }

  /** Wins the first mission and goes back to the main menu. */
  private static void winTheFirst(GameSessionTest.Game game) {
    toMissions(game);
    game.select("Starta");
    game.press("Enter");
    // Through the briefing (FX_R10.07).
    game.press("Enter");
    game.playUntilResults(10);
    assertEquals("Provuppdraget: uppdraget klart", game.menu().title());
    // The results offer the mission the win opened first (docs/adr/0078).
    game.select("Till menyn");
    game.press("Enter");
  }

  private static ProgressDef saved(MemoryHome home) {
    return Formats.readProgress(
        new ByteArrayInputStream(home.files.get("framsteg.json")), "framsteg.json");
  }

  @Test
  @Krav({"FX_R10.11", "FX_R13.06"})
  void theCampaignShowsItsMissionsInOrderWithTheirStarsAndKeepsALockedOneShut() {
    GameSessionTest.Game game = game(new MemoryHome());
    toMissions(game);
    List<String> lines = game.menu().side();
    assertTrue(lines.contains("Kampanjen Provkampanjen"), lines.toString());
    assertTrue(lines.contains("> 1. Provuppdraget  ···"), lines.toString());
    assertTrue(
        lines.contains("  2. Provflygningen  låst: vinn först Provuppdraget"), lines.toString());
    // The second is locked: it can be chosen and read about, not started.
    game.select("Uppdrag");
    game.press("Right");
    assertEquals("Provflygningen (låst)", game.value("Uppdrag"));
    assertTrue(game.menu().side().contains("> 2. Provflygningen  låst: vinn först Provuppdraget"));
    MenuRow start = row(game, "Starta");
    assertFalse(start.enabled());
    assertEquals("låst", start.value());
  }

  @Test
  @Krav({"FX_R10.11", "FX_R13.06", "FX_R19.09"})
  void winningAMissionOpensTheNextAndTheProgressIsKeptForTheNextStart() {
    MemoryHome home = new MemoryHome();
    GameSessionTest.Game game = game(home);
    winTheFirst(game);
    assertEquals(List.of(new ProgressDef.Entry("", "missions/prov.json", 2)), saved(home).won());
    toMissions(game);
    List<String> lines = game.menu().side();
    assertTrue(lines.contains("> 1. Provuppdraget  **·"), lines.toString());
    assertTrue(lines.contains("  2. Provflygningen  ···"), lines.toString());
    assertEquals("Provuppdraget  **·", game.value("Uppdrag"));
    game.select("Uppdrag");
    game.press("Right");
    assertEquals("Provflygningen", game.value("Uppdrag"));
    assertTrue(row(game, "Starta").enabled());
    // The next start of the game reads the progress from the player's files.
    GameSessionTest.Game next = game(home);
    toMissions(next);
    assertTrue(next.menu().side().contains("  2. Provflygningen  ···"));
    // A better win keeps the better stars; a worse one does not lower them.
    home.files.put("framsteg.json", written(new ProgressDef.Entry("", "missions/prov.json", 3)));
    GameSessionTest.Game better = game(home);
    winTheFirst(better);
    assertEquals(3, saved(home).won().get(0).stars());
  }

  @Test
  @Krav({"FX_R13.06", "FX_R19.09"})
  void aBetterWinRaisesTheStarsInThePlayersFileAndTheNextStartShowsThem() {
    MemoryHome home = new MemoryHome();
    byte[] oneStar = written(new ProgressDef.Entry("", "missions/prov.json", 1));
    home.files.put("framsteg.json", oneStar);
    GameSessionTest.Game before = game(home);
    toMissions(before);
    assertTrue(
        before.menu().side().contains("> 1. Provuppdraget  *··"), before.menu().side().toString());
    // The game's win earns two stars: one more than the file has.
    GameSessionTest.Game game = game(home);
    winTheFirst(game);
    assertEquals(List.of(new ProgressDef.Entry("", "missions/prov.json", 2)), saved(home).won());
    // The next start of the game reads the better stars from the player's files.
    GameSessionTest.Game next = game(home);
    toMissions(next);
    assertTrue(
        next.menu().side().contains("> 1. Provuppdraget  **·"), next.menu().side().toString());
    assertEquals("Provuppdraget  **·", next.value("Uppdrag"));
  }

  private static byte[] written(ProgressDef.Entry... entries) {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeProgress(new ProgressDef(FormatVersion.PROGRESS, List.of(entries)), out);
    return out.toByteArray();
  }

  @Test
  @Krav({"FX_R13.09", "FX_R10.11"})
  void aProfileKeepsItsOwnProgressThroughARenameAndShowsIt() {
    MemoryHome home = new MemoryHome();
    SettingsDef shipped = InputMapperTest.shipped();
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeProfiles(
        new ProfilesDef(
            FormatVersion.PROFILES,
            List.of(
                new ProfilesDef.Profile(
                    "Anna", "red", shipped.players().get(0), ProfilesDef.Stats.NONE))),
        out);
    home.files.put("profiler.json", out.toByteArray());
    GameSessionTest.Game game = game(home);
    toMissions(game);
    game.selectNth("Spelare 1", 1);
    game.press("Right");
    assertEquals("Anna", game.value("Spelare 1"));
    game.select("Starta");
    game.press("Enter");
    // Through the briefing (FX_R10.07).
    game.press("Enter");
    game.playUntilResults(10);
    game.select("Till menyn");
    game.press("Enter");
    assertEquals(
        List.of(new ProgressDef.Entry("Anna", "missions/prov.json", 2)), saved(home).won());
    // Anna's win is hers: the second mission is open to her, and still shut to the guest.
    toMissions(game);
    assertEquals("Anna", game.value("Spelare 1"));
    assertTrue(
        game.menu().side().contains("  2. Provflygningen  ···"), game.menu().side().toString());
    game.selectNth("Spelare 1", 1);
    game.press("Left");
    assertEquals("människa", game.value("Spelare 1"));
    assertTrue(
        game.menu().side().contains("  2. Provflygningen  låst: vinn först Provuppdraget"),
        game.menu().side().toString());
    game.press("Escape");
    // The profile's page shows it, and a new name keeps it.
    game.select("Profiler");
    game.press("Enter");
    game.select("Anna");
    game.press("Enter");
    assertTrue(
        game.menu().lines().contains("Uppdrag vunna 1   Stjärnor 2"),
        game.menu().lines().toString());
    game.select("Namn");
    game.press("Enter");
    for (int i = 0; i < 4; i++) {
      game.press("Delete");
    }
    game.press("B");
    game.press("O");
    game.press("Enter");
    assertEquals("Bo", game.menu().title());
    assertTrue(game.menu().lines().contains("Uppdrag vunna 1   Stjärnor 2"));
    assertEquals(List.of(new ProgressDef.Entry("Bo", "missions/prov.json", 2)), saved(home).won());
    // A profile taken away takes its progress with it.
    game.select("Ta bort");
    game.press("Enter");
    assertEquals(List.of(), saved(home).won());
  }

  @Test
  @Krav("FX_R10.11")
  void aLostMissionOpensNothingAndIsNotKept() throws java.io.IOException {
    MemoryHome home = new MemoryHome();
    byte[] lostAfterThreeSeconds;
    try (var in = CampaignGameTest.class.getResourceAsStream("/missions/walk-lost.json")) {
      lostAfterThreeSeconds = in.readAllBytes();
    }
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of("missions/prov.json", lostAfterThreeSeconds),
            InputMapperTest.shipped(),
            System.getLogger("test"),
            home);
    toMissions(game);
    game.select("Starta");
    game.press("Enter");
    // Through the briefing (FX_R10.07).
    game.press("Enter");
    game.playUntilResults(10);
    assertEquals("Provuppdraget: uppdraget misslyckades", game.menu().title());
    assertFalse(home.files.containsKey("framsteg.json"), "nothing is won");
    game.select("Till menyn");
    game.press("Enter");
    toMissions(game);
    assertTrue(game.menu().side().contains("  2. Provflygningen  låst: vinn först Provuppdraget"));
  }

  @Test
  @Krav("FX_R10.11")
  void aCampaignThatNamesAMissionTheGameLacksStopsTheGameAtStart() {
    byte[] campaign =
        """
        { "formatVersion": 1, "name": "K", "description": "",
          "missions": [ { "mission": "missions/borta.json", "after": [] } ] }
        """
            .getBytes(StandardCharsets.UTF_8);
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of("campaigns/prov.json", campaign),
            InputMapperTest.shipped(),
            System.getLogger("test"));
    assertTrue(
        String.join(" ", game.menu().lines())
            .contains(
                GameSessionTest.SHIPPED_CAMPAIGN
                    + ": missions[0].mission: the game has no mission"),
        game.menu().lines().toString());
  }

  @Test
  @Krav("FX_R19.10")
  void aBrokenProgressFileIsSetAsideAndTheMainMenuSaysSo() {
    MemoryHome home = new MemoryHome();
    home.files.put("framsteg.json", "{".getBytes(StandardCharsets.UTF_8));
    GameSessionTest.Game game = game(home);
    assertTrue(
        game.menu()
            .lines()
            .contains("Framstegen gick inte att läsa och är sparade som framsteg.json.trasig."),
        game.menu().lines().toString());
    assertTrue(home.files.containsKey("framsteg.json.trasig"));
    toMissions(game);
    assertTrue(game.menu().side().contains("  2. Provflygningen  låst: vinn först Provuppdraget"));
  }
}
