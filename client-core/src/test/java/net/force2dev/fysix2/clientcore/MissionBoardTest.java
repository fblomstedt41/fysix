package net.force2dev.fysix2.clientcore;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.ProgressDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The message board over every text it shows (FX_R10.07, docs/adr/0070, the third and the fourth
 * audit): the briefing before a mission, the mission's texts during it, one of them shown again
 * while it stands, and the summary after it, won and lost, for each mission of a campaign of five,
 * the first of the game's list and the four that are not.
 */
class MissionBoardTest {

  @Test
  @Krav("FX_R10.07")
  void everyTextOfEveryMissionIsItsOwnTypedCharacterByCharacterEachWithASoundWonAndLost() {
    // Every mission is open: each is won already in the player's files.
    MemoryHome home = new MemoryHome();
    List<ProgressDef.Entry> won = new ArrayList<>();
    for (CampaignKit.Entry mission : CampaignKit.MISSIONS) {
      won.add(new ProgressDef.Entry("", mission.file(), 1));
    }
    ByteArrayOutputStream progress = new ByteArrayOutputStream();
    Formats.writeProgress(new ProgressDef(FormatVersion.PROGRESS, won), progress);
    home.files.put("framsteg.json", progress.toByteArray());
    AudioTest.Recorder port = new AudioTest.Recorder();
    GameSessionTest.Game game = CampaignKit.game(home, port);
    for (CampaignKit.Entry mission : CampaignKit.MISSIONS) {
      for (boolean wins : new boolean[] {true, false}) {
        CampaignKit.toMissions(game);
        CampaignKit.choose(game, mission);
        CampaignKit.difficulty(game, wins);
        game.select("Starta");
        port.calls.clear();
        game.press("Enter");
        // The briefing before the mission, the two texts during it and the second again, and the
        // summary after it.
        CampaignKit.throughTheBriefing(game, port, mission);
        CampaignKit.flyToTheResults(game, port, mission, wins);
        game.select("Till menyn");
        game.press("Enter");
      }
    }
  }
}
