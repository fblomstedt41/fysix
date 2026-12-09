package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.force2dev.fysix2.clientcore.MemoryHome;
import net.force2dev.fysix2.clientcore.api.AudioPort;
import net.force2dev.fysix2.clientcore.api.GameSession;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * How long the game takes to open and to load a level, without the window (FX_R19.04). The window
 * and the program's own start are measured by the smoke run at the gate.
 */
class StartTimeTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  private static byte[] asset(String path) {
    try {
      return Files.readAllBytes(ASSETS.resolve(path));
    } catch (IOException e) {
      return null;
    }
  }

  @Test
  @Tag("timed")
  @Krav("FX_R19.04")
  void theGameReachesItsMainMenuWithinFiveSecondsAndLoadsEveryLevelWithinTwo() {
    long start = System.nanoTime();
    GameSession game =
        GameSession.open(
            StartTimeTest::asset,
            new GameSession.Environment(
                System.getLogger("test"),
                AudioPort.SILENT,
                "test",
                replay -> {},
                new MemoryHome()));
    double opened = (System.nanoTime() - start) / 1e9;
    assertEquals("Fysix 2", game.menu().title());
    assertTrue(opened < 5, "the main menu after " + opened + " s");
    GameData data = GameData.read(StartTimeTest::asset);
    SettingsDef settings = data.shippedSettings;
    Texts texts = Texts.read(StartTimeTest::asset).get(Texts.DEFAULT);
    int levels = 0;
    for (int mode = 0; mode < GameData.MODES.size(); mode++) {
      String name = GameData.MODES.get(mode);
      for (int level = 0; level < data.levelsFor(name).size(); level++) {
        DuelSetup setup =
            new DuelSetup(
                data.levelNames("duel"),
                data.levelNames("race"),
                data.ruleNames(),
                data.ruleLives());
        java.util.List<java.util.List<String>> team = new java.util.ArrayList<>();
        for (String each : net.force2dev.fysix2.format.api.LevelDef.TEAM_MODES) {
          team.add(data.levelNames(each));
        }
        setup.teamLevels(team, java.util.Collections.nCopies(team.size(), Integer.MAX_VALUE));
        // The duel's, the race's and the waves' as before; a team mode by its place in the menu.
        setup.mode = mode < 3 ? mode : DuelSetup.modeIndex(name);
        setup.level = level;
        long before = System.nanoTime();
        GameMatch match =
            new GameMatch(
                data,
                setup,
                new InputMapper(settings),
                settings,
                "test",
                texts,
                java.util.Collections.nCopies(4, null));
        match.frame(1.0 / 60);
        double loaded = (System.nanoTime() - before) / 1e9;
        assertTrue(
            loaded < 2,
            data.levelNames(name).get(level) + " (" + name + ") loaded in " + loaded + " s");
        levels++;
      }
    }
    assertTrue(levels >= data.levels.size(), "every level of the game, in each mode: " + levels);
  }
}
