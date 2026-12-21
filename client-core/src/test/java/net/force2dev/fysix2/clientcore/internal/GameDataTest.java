package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.force2dev.fysix2.format.api.CampaignDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** What the game's files say of themselves, asked of the game as it ships. */
class GameDataTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  private static GameData shipped() {
    return GameData.read(
        path -> {
          try {
            return Files.readAllBytes(ASSETS.resolve(path));
          } catch (IOException e) {
            return null;
          }
        });
  }

  @Test
  @Krav("FX_R10.11")
  void everyMissionTheGameHasBelongsToACampaignAndAFileThatIsNoMissionOfItsIsRefused() {
    // A mission ships by being listed in a campaign (docs/adr/0073), so there is no mission in no
    // campaign for the setup, the progress or the results to reckon with (docs/adr/0078).
    GameData data = shipped();
    assertFalse(data.missionPaths.isEmpty());
    for (String mission : data.missionPaths) {
      CampaignDef campaign = data.campaignOf(mission);
      assertTrue(
          campaign.missions().stream().anyMatch(entry -> entry.mission().equals(mission)),
          mission + " is listed in " + campaign.name());
    }
    IllegalArgumentException refused =
        assertThrows(IllegalArgumentException.class, () -> data.campaignOf("missions/ingen.json"));
    assertTrue(refused.getMessage().contains("missions/ingen.json"), refused.getMessage());
  }

  @Test
  @Krav("FX_R09.10")
  void theRuleSetAModeIsPlayedUnderWithoutAChoiceIsItsStandardOrElseTheFirst() {
    GameData data = shipped();
    assertEquals("Modern", data.rules.get(data.standardRules(MatchSetup.DUEL)).name());
    assertEquals("Modern", data.rules.get(data.standardRules(MatchSetup.RACE)).name());
    // No rule set names the mode Mission as its standard: a mission is flown under the first.
    assertTrue(
        data.rules.stream().noneMatch(set -> set.standardFor().contains(MatchSetup.MISSION)));
    assertEquals(0, data.standardRules(MatchSetup.MISSION));
    assertEquals("Modern", data.rules.get(0).name());
    assertEquals(List.of("Modern", "Klassisk", "Bara laser", "Riktad sköld"), data.ruleNames());
  }

  @Test
  @Krav("FX_R18.09")
  void aRecordingsSetupLineIsReadWithItsFilesPathWholeThoughThePathHasSpaces() {
    // A level or a mission placed by hand may have a space in its file's name. The path stands
    // between the mode and the rule set, which is one of the game's own paths.
    assertEquals(
        List.of(
            "duel",
            "banor/min bana.json",
            "data/rules/klassisk.json",
            "3:AFTERBURNER:6:person",
            "3:BRAKE:0:hard"),
        DuelRecording.words(
            "duel banor/min bana.json data/rules/klassisk.json 3:AFTERBURNER:6:person"
                + " 3:BRAKE:0:hard"));
    assertEquals(
        List.of(
            "mission",
            "missions/tre ord  här.json",
            "data/rules/modern.json",
            "medium",
            "3:BRAKE:6:person"),
        DuelRecording.words(
            "mission missions/tre ord  här.json data/rules/modern.json medium 3:BRAKE:6:person"));
    // A line without spaces in its path reads as before, and one that names no rule set of the
    // game's is split at its spaces, for the playback to refuse.
    assertEquals(
        List.of("race", "levels/kanalen.json", "data/rules/modern.json", "3:NONE:6:racer"),
        DuelRecording.words("race levels/kanalen.json data/rules/modern.json 3:NONE:6:racer"));
    assertEquals(
        List.of("duel", "levels/a", "b.json", "data/rules/andra.json", "3:NONE:6:person"),
        DuelRecording.words("duel levels/a b.json data/rules/andra.json 3:NONE:6:person"));
  }
}
