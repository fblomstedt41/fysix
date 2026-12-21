package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The duel behind the main menu is played on the shipped duel levels in turn, a level at a time,
 * the next when the match ends or has been shown its longest (FX_R16.13, docs/adr/0133); never on a
 * level of the player's own.
 */
class MenuDemoTurnsTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  private static byte[] asset(String path) {
    try {
      return Files.readAllBytes(ASSETS.resolve(path));
    } catch (IOException e) {
      return null;
    }
  }

  @Test
  @Krav("FX_R16.13")
  void theShippedDuelLevelsArePlayedInTurnEachAtMostItsLongest() {
    GameData data = GameData.read(MenuDemoTurnsTest::asset);
    SettingsDef settings = data.shippedSettings;
    Texts texts = Texts.read(MenuDemoTurnsTest::asset).get(Texts.DEFAULT);
    List<Integer> duel = data.levelsFor(MatchSetup.DUEL);
    int shipped = 0;
    for (int level : duel) {
      shipped += data.own(level) ? 0 : 1;
    }
    assertTrue(shipped >= 2, "levels to take turns: " + shipped);
    MenuDemo demo = new MenuDemo(data, shipped);
    assertFalse(demo.playing());
    List<String> played = new ArrayList<>();
    for (int turn = 0; turn <= shipped; turn++) {
      demo.frame(1.0 / 60, settings, "test", texts);
      assertTrue(demo.playing());
      played.add(demo.levelPath());
      assertEquals(data.levelPaths.get(duel.get(turn % shipped)), demo.levelPath(), "turn " + turn);
      demo.stop();
    }
    assertEquals(played.get(0), played.get(shipped), "round again after the last");

    // A level is shown at most its longest, then the next comes.
    demo.frame(1.0 / 60, settings, "test", texts);
    String first = demo.levelPath();
    int frames = (int) Math.ceil(MenuDemo.MOST_SECONDS * 4) + 2;
    for (int f = 0; f < frames; f++) {
      demo.frame(0.25, settings, "test", texts);
    }
    assertFalse(first.equals(demo.levelPath()), "the next level after " + MenuDemo.MOST_SECONDS);
  }
}
