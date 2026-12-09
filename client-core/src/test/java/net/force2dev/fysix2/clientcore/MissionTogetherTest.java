package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.clientcore.internal.DuelRecording;
import net.force2dev.fysix2.session.api.Replay;
import net.force2dev.fysix2.session.api.ReplayException;
import net.force2dev.fysix2.session.api.ReplayHeader;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A shipped mission flown by two players together from the game's menu (FX_R09.12, FX_R09.01.03,
 * docs/adr/0086): the setup's row of players, each seat with its own keys, the screen split between
 * them, the mission won together, and its recording, with a slot word for each player, played back.
 * The setup offers no more players than a mission's level has start points.
 */
class MissionTogetherTest {

  private static final String SAMLAREN = "missions/samlaren.json";

  @Test
  @Krav({"FX_R09.12", "FX_R09.01.03"})
  void samlarenIsWonByTwoScriptedPilotsFlyingTogetherEachWithItsOwnKeys() {
    MissionRun.Together run =
        MissionRun.together(
            SAMLAREN, List.of(MissionRun.script(SAMLAREN), MissionRun.script(SAMLAREN)), 150);
    assertTrue(run.won(), "won together: " + run);
    // The screen is shared while the two are near each other and split when they are far apart,
    // as in every match of several people; each has a block of the display all the while.
    assertEquals(2, run.blocks(), "a block of the display for each person");
    for (int slot = 0; slot < 2; slot++) {
      assertTrue(
          run.farthest().get(slot) > 1000,
          "player " + (slot + 1) + " flew out to the ring: " + run.farthest());
    }
    Replay recording = run.recording();
    assertNotNull(recording, "the mission was recorded");
    String setup = recording.header().setup();
    assertTrue(setup.startsWith("mission missions/samlaren.json "), setup);
    assertEquals(2, setup.split(" ").length - 4, "a slot word for each player: " + setup);
    assertEquals(
        recording.endHash(),
        DuelRecording.play(
            GameSessionTest.data(GameSessionTest.shipped()), "test-build", recording),
        "it plays back");
  }

  @Test
  @Krav({"FX_R09.12", "FX_R09.01.03"})
  void theSetupOffersAMissionToNoMorePlayersThanItsLevelHasStartPointsFor() {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            GameSessionTest.shipped(),
            InputMapperTest.shipped(),
            System.getLogger("test"),
            new MemoryHome());
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 8 && !game.value("Läge").equals("Uppdrag"); i++) {
      game.press("Right");
    }
    // The first mission, Övningen: one start point, one player, and the row cannot be changed.
    assertEquals("1", game.value("Antal spelare"));
    assertTrue(
        game.menu().rows().stream()
            .noneMatch(row -> row.label().equals("Antal spelare") && row.enabled()),
        "one player only");
    game.select("Uppdrag");
    for (int i = 0; i < 40 && !game.value("Uppdrag").startsWith("Samlaren"); i++) {
      game.press("Right");
    }
    // Samlaren's level has four start points: one to four, and round again.
    game.select("Antal spelare");
    for (String count : List.of("2", "3", "4", "1")) {
      game.press("Right");
      assertEquals(count, game.value("Antal spelare"));
    }
  }

  @Test
  @Krav({"FX_R09.12", "FX_R09.01.03"})
  void aRecordingThatNamesMorePlayersThanTheMissionTakesIsRefused() {
    // Övningen's level has one start point: a recording of two players is of no match it allows.
    String two =
        "mission missions/ovningen.json data/rules/modern.json medium"
            + " 99:BRAKE:0,0:person 99:BRAKE:0,0:person";
    // Five: more than any mission takes.
    String five =
        "mission missions/samlaren.json data/rules/modern.json medium"
            + " 3:BRAKE::person".repeat(5);
    for (String setup : List.of(two, five)) {
      Replay recording =
          new Replay(new ReplayHeader("test-build", "-", "-", 6, 0L, setup), List.of(), 0L);
      ReplayException refused =
          assertThrows(
              ReplayException.class,
              () ->
                  DuelRecording.play(
                      GameSessionTest.data(GameSessionTest.shipped()), "test-build", recording),
              setup);
      assertTrue(
          refused.getMessage().contains("players") || refused.getMessage().contains("start points"),
          refused.getMessage());
    }
  }
}
