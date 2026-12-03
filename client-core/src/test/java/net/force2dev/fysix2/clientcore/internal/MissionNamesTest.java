package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.testkit.Krav;
import net.force2dev.fysix2.testkit.TestFiles;
import org.junit.jupiter.api.Test;

/** What the game and its missions must call by the same names (docs/adr/0067). */
class MissionNamesTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  @Test
  @Krav("FX_R10.04.19")
  void theSetupsLevelsOfDifficultyAreTheMissionsOwn() {
    // The setup's row chooses one of these names, and a mission's condition asks for one.
    assertEquals(MissionDef.DIFFICULTIES, DuelSetup.BOT_LEVELS);
  }

  @Test
  @Krav("FX_R10.04.32")
  void aMissionThatPlaysASoundTheGameLacksStopsTheGameAtStart() throws IOException {
    String shipped = new String(TestFiles.bytes("missions/prov.json"), StandardCharsets.UTF_8);
    String silent = shipped.replace("\"name\": \"explosion\"", "\"name\": \"fanfare\"");
    assertTrue(!silent.equals(shipped));
    FormatException error =
        assertThrows(
            FormatException.class,
            () ->
                GameData.read(
                    path -> {
                      if (path.equals("missions/prov.json")) {
                        return silent.getBytes(StandardCharsets.UTF_8);
                      }
                      if (path.equals(GameData.CAMPAIGNS.get(0))) {
                        // The test campaign, which lists the mission.
                        return TestFiles.bytes(TestFiles.CAMPAIGN);
                      }
                      try {
                        return Files.readAllBytes(ASSETS.resolve(path));
                      } catch (IOException e) {
                        return TestFiles.bytes(path);
                      }
                    }));
    assertTrue(
        error.getMessage().startsWith("missions/prov.json: events[stenen]"), error.getMessage());
    assertTrue(error.getMessage().contains("no sound named 'fanfare'"), error.getMessage());
  }
}
