package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The picture's own clocks, such as the mission's text typed out on the display, run on the game's
 * time (FX_R02.13): at half the game's speed a text takes twice the real time, and while a huge
 * explosion slows the game (FX_R14.18) the text slows with it.
 */
class PictureTimeTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  private static byte[] asset(String path) {
    try {
      return Files.readAllBytes(ASSETS.resolve(path));
    } catch (IOException e) {
      return null;
    }
  }

  /** The shipped data, with the game's speed of the standard rule set changed. */
  private static GameData data(double gameSpeed) {
    return GameData.read(
        path -> {
          byte[] bytes = asset(path);
          if (!path.equals("data/rules/modern.json")) {
            return bytes;
          }
          String text = new String(bytes, StandardCharsets.UTF_8);
          assertTrue(text.contains("\"gameSpeed\" : 1,"), text);
          return text.replace("\"gameSpeed\" : 1,", "\"gameSpeed\" : " + gameSpeed + ",")
              .getBytes(StandardCharsets.UTF_8);
        });
  }

  /** The mission Flykten, whose first text is typed out on the display as it starts. */
  private static GameMatch flykten(GameData data) {
    DuelSetup setup =
        new DuelSetup(
            data.levelNames("duel"), data.levelNames("race"), data.ruleNames(), data.ruleLives());
    setup.mode = DuelSetup.modeIndex("mission");
    setup.level = data.missionPaths.indexOf("missions/flykten.json");
    assertTrue(setup.level >= 0, data.missionPaths.toString());
    return new GameMatch(
        data,
        setup,
        new InputMapper(data.shippedSettings),
        data.shippedSettings,
        "test",
        Texts.read(PictureTimeTest::asset).get(Texts.DEFAULT),
        Collections.nCopies(4, null));
  }

  /** The characters typed in a number of frames of a sixtieth of a second. */
  private static int typedIn(GameMatch match, int frames) {
    int typed = 0;
    for (int f = 0; f < frames; f++) {
      match.frame(1.0 / 60);
      typed += match.picture.takeTyped();
    }
    return typed;
  }

  @Test
  @Krav("FX_R02.13")
  void atHalfTheGamesSpeedTheMissionsTextIsTypedHalfAsFast() {
    GameMatch full = flykten(data(1));
    GameMatch half = flykten(data(0.5));
    assertEquals(0.5, half.rules.gameSpeed(), "the rule set's speed is the match's");
    // Half a second of real time: half a second of the game at full speed, a quarter at half.
    int atFull = typedIn(full, 30);
    int atHalf = typedIn(half, 30);
    assertTrue(atFull >= 10, "typed at full speed: " + atFull);
    assertEquals(atFull / 2.0, atHalf, 1.0, "at half speed half as much: " + atFull);
  }

  /**
   * The characters typed in a number of frames while a huge explosion holds the game at its
   * slowdown: the explosion is told to the picture again before each frame.
   */
  private static int typedWhileSlowed(GameMatch match, GameData data, int frames) {
    double huge = data.tuning.value("explosion.referenceImpulse") * 3.5 * 3.5;
    int typed = 0;
    for (int f = 0; f < frames; f++) {
      SimEvent.Exploded boom =
          new SimEvent.Exploded(match.match.tick(), 1000, 1000, huge, 800, 60, 1000);
      match.picture.update(
          match.match.view(), new InputMapper(data.shippedSettings), List.of(boom), 0);
      match.frame(1.0 / 60);
      typed += match.picture.takeTyped();
    }
    return typed;
  }

  @Test
  @Krav("FX_R02.13")
  void whileAHugeExplosionSlowsTheGameTheMissionsTextIsTypedAsSlowly() {
    GameData data = data(1);
    GameMatch full = flykten(data);
    GameMatch slowed = flykten(data);
    int atFull = typedIn(full, 60);
    int whileSlowed = typedWhileSlowed(slowed, data, 60);
    double pace = slowed.picture.pace();
    assertTrue(pace < 0.5, "the game is slowed: " + pace);
    assertTrue(atFull >= 20, "typed at full speed: " + atFull);
    assertEquals(
        atFull * pace, whileSlowed, 1.5, "slowed as the game is, at " + pace + ": " + atFull);
  }
}
