package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.force2dev.fysix2.clientcore.internal.GameData;
import net.force2dev.fysix2.clientcore.internal.ShippedMatches;
import net.force2dev.fysix2.editorcore.api.LevelCheck;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.Problem;
import net.force2dev.fysix2.format.api.CampaignDef;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The walks over the missions the game ships with (docs/adr/0073): every file under {@code
 * assets/missions} is offered by the game and has a scripted pilot that plays it through, so that
 * no mission ships unplayed; and every one is what the game's own editor makes: it opens there with
 * its level, the editor's check finds nothing wrong, and saving it gives its files back.
 */
class ShippedMissionsTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  private static List<String> files(String folder) {
    try (Stream<Path> files = Files.list(ASSETS.resolve(folder))) {
      return files
          .map(path -> folder + "/" + path.getFileName())
          .filter(name -> name.endsWith(".json"))
          .sorted()
          .toList();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @Test
  @Krav("FX_R09.16")
  void everyShippedMissionHasAScriptThatPlaysItThrough() {
    List<String> shipped = files("missions");
    assertTrue(shipped.contains("missions/ovningen.json"), "the tutorial ships: " + shipped);
    // The game offers the missions its campaigns list (docs/adr/0073).
    List<String> offered =
        ShippedMatches.files(GameSessionTest.data(GameSessionTest.shipped())).stream()
            .sorted()
            .toList();
    for (String file : shipped) {
      assertTrue(
          MissionScripts.SCRIPTS.containsKey(file),
          file
              + " has no scripted pilot: give it one in MissionScripts and a test class of its"
              + " own with a playthrough, beside SlunganTest, before it ships (docs/adr/0073)");
      assertTrue(
          offered.contains(file),
          file + " lies among the game's files, and no campaign of the game lists it");
    }
    // Each is won by its script, from its start to its end.
    for (String file : shipped) {
      MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), file);
      match.fly(MissionRun.script(file), 600, () -> match.mission().over());
      assertTrue(
          match.mission().won(),
          file + " is not won by its script; its goals: " + match.mission().goals());
      assertTrue(match.mission().stars() >= 1, file + " gives its script no star");
    }
    // And nothing is played that does not ship.
    assertEquals(shipped, MissionScripts.SCRIPTS.keySet().stream().sorted().toList());
    assertEquals(shipped, offered);
    assertEquals(files("campaigns"), GameData.CAMPAIGNS.stream().sorted().toList());
  }

  @Test
  @Krav({"FX_R09.16", "FX_R10.14"})
  void everyShippedMissionOpensInTheEditorWithoutAProblemAndIsSavedBackAsItsFiles() {
    GameData data = GameSessionTest.data(GameSessionTest.shipped());
    for (String file : files("missions")) {
      MissionDef mission = MissionRun.mission(file);
      String levelFile = mission.level();
      LevelDocument document =
          LevelDocument.open(
              MissionRun.bytes(file),
              file,
              MissionRun.bytes(levelFile),
              levelFile,
              ShippedMatches.editorDefaults(data));
      List<String> problems = new ArrayList<>();
      for (Problem problem :
          LevelCheck.check(document.level(), document.mission(), ShippedMatches.play(data))) {
        problems.add(problem.severity() + " " + problem.message());
      }
      assertEquals(List.of(), problems, "the editor's check of " + file);
      // What the editor saves is the file, byte for byte: nothing in a shipped mission or its
      // level is beyond what the editor writes.
      assertEquals(
          new String(MissionRun.bytes(file), StandardCharsets.UTF_8),
          new String(document.missionFile(file), StandardCharsets.UTF_8),
          file + " as the editor saves it");
      assertEquals(
          new String(MissionRun.bytes(levelFile), StandardCharsets.UTF_8),
          new String(document.file(levelFile), StandardCharsets.UTF_8),
          levelFile + " as the editor saves it");
      // The level is made for missions, and the game offers it for nothing else.
      LevelDef level = document.level();
      assertEquals(List.of(LevelDef.MODE_MISSION), level.modes(), levelFile);
    }
  }

  @Test
  @Krav({"FX_R09.16", "FX_R10.11"})
  void theShippedCampaignStartsWithTheTutorialAndEachMissionIsOpenedByTheOneBefore() {
    assertEquals(1, GameData.CAMPAIGNS.size());
    String file = GameData.CAMPAIGNS.get(0);
    CampaignDef campaign =
        Formats.readCampaign(new ByteArrayInputStream(MissionRun.bytes(file)), file);
    List<CampaignDef.Entry> missions = campaign.missions();
    assertEquals("missions/ovningen.json", missions.get(0).mission(), "the tutorial comes first");
    assertEquals(List.of(), missions.get(0).after(), "and is open from the start");
    // The tutorial and a campaign of at least ten missions after it (FX_R09.16).
    assertTrue(missions.size() - 1 >= 10, "ten missions after the tutorial: " + missions.size());
    for (int m = 1; m < missions.size(); m++) {
      assertEquals(
          List.of(missions.get(m - 1).mission()),
          missions.get(m).after(),
          missions.get(m).mission() + " is opened by the mission before it");
    }
    // Every shipped mission is in the campaign, which is the order the menu offers them in.
    List<String> order = new ArrayList<>();
    for (CampaignDef.Entry entry : missions) {
      order.add(entry.mission());
    }
    assertEquals(ShippedMatches.files(GameSessionTest.data(GameSessionTest.shipped())), order);
    assertEquals(files("missions"), order.stream().sorted().toList());
  }
}
