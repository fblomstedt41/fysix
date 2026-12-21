package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** Every mission the game ships is opened in the editor and saved as one's own (FX_R11.26). */
class ShippedMissionsAsOwnTest {

  @Test
  @Krav("FX_R11.26")
  void everyShippedMissionOpensInTheEditorAndIsSavedAsOwnWithItsLevel() {
    // The shipped campaign as itself, and so the missions the game ships (docs/adr/0073).
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            GameSessionTest.shipped(), InputMapperTest.shipped(), System.getLogger("test"));
    game.select("Editor");
    game.press("Enter");
    EditorSession editor = game.session.editor();
    List<String> missions = new ArrayList<>();
    for (String entry : editor.levels()) {
      if (entry.endsWith(" (uppdrag)")) {
        missions.add(entry.substring(0, entry.length() - " (uppdrag)".length()));
      }
    }
    assertTrue(missions.size() >= 11, "the tutorial and ten missions: " + missions);
    int n = 0;
    for (String path : missions) {
      editor.open(editor.levels().indexOf(path + " (uppdrag)"));
      assertEquals("Öppnade " + path + ".", editor.status());
      MissionDef shipped =
          Formats.readMission(new ByteArrayInputStream(ClientFixtures.asset(path)), path);
      String own = "eget-" + n++;
      editor.saveAsOwn(own);
      assertEquals(
          "Sparad som banor/" + own + ".json med uppdraget uppdrag/" + own + ".json.",
          editor.status(),
          path);
      assertTrue(game.home.files.containsKey("banor/" + own + ".json"), path + ": its level");
      MissionDef saved =
          Formats.readMission(
              new ByteArrayInputStream(game.home.files.get("uppdrag/" + own + ".json")), own);
      assertEquals("banor/" + own + ".json", saved.level(), path + " names its own level");
      assertEquals(shipped.name(), saved.name(), path);
      assertEquals(shipped.goals(), saved.goals(), path);
      assertEquals(shipped.events(), saved.events(), path);
      // One's own copy is opened again as the same mission.
      editor.open(editor.levels().indexOf("uppdrag/" + own + ".json (eget uppdrag)"));
      assertEquals(saved, editor.mission(), own);
    }
  }
}
