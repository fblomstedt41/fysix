package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The end of a match is shown for a time of the game, not of the computer's clock (FX_R02.13):
 * neither a pause nor the game's speed changes the step at which the results come.
 */
class MatchEndTimeTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  private static byte[] asset(String path) {
    try {
      return Files.readAllBytes(ASSETS.resolve(path));
    } catch (IOException e) {
      return null;
    }
  }

  private static final GameData DATA = GameData.read(MatchEndTimeTest::asset);

  private static final Texts TEXTS = Texts.read(MatchEndTimeTest::asset).get(Texts.DEFAULT);

  /** The mission Flykten, which a player who does nothing loses within seconds. */
  private static GameMatch flykten() {
    DuelSetup setup =
        new DuelSetup(
            DATA.levelNames("duel"), DATA.levelNames("race"), DATA.ruleNames(), DATA.ruleLives());
    setup.mode = DuelSetup.modeIndex("mission");
    setup.level = DATA.missionPaths.indexOf("missions/flykten.json");
    assertTrue(setup.level >= 0, DATA.missionPaths.toString());
    return new GameMatch(
        DATA,
        setup,
        new InputMapper(DATA.shippedSettings),
        DATA.shippedSettings,
        "test",
        TEXTS,
        Collections.nCopies(4, null));
  }

  /**
   * The step the match ended at, the step at which its end had been shown long enough, and the step
   * before the frame that got there.
   */
  private record End(long over, long finished, long before) {

    /** Asserts that the results came with the first frame that had shown two seconds of steps. */
    void cameAfterTwoSecondsOfTheGame(String how) {
      long shown = (long) (GameMatch.END_SECONDS * SimConstants.TICKS_PER_SECOND);
      assertTrue(finished - over >= shown && before - over < shown, how + ": " + this);
    }
  }

  /**
   * Plays frames of a sixtieth of a second until the results are due; once the match is over, it is
   * paused for a number of frames first.
   */
  private static End play(GameMatch match, int pausedFrames) {
    long over = -1;
    long before = -1;
    for (int frame = 0; frame < 60 * 120 && !match.finished(); frame++) {
      before = match.match.tick();
      match.frame(1.0 / 60);
      SimEvent.MatchOver end =
          match.events.stream()
              .filter(SimEvent.MatchOver.class::isInstance)
              .map(SimEvent.MatchOver.class::cast)
              .findFirst()
              .orElse(null);
      if (end != null) {
        over = end.tick();
        match.match.setPaused(true);
        for (int p = 0; p < pausedFrames; p++) {
          match.frame(1.0 / 60);
        }
        match.match.setPaused(false);
      }
    }
    assertTrue(over >= 0 && match.finished(), "the match ended");
    return new End(over, match.match.tick(), before);
  }

  @Test
  @Krav("FX_R02.13")
  void theEndOfAMatchIsShownForTwoSecondsOfGameTimeWhateverThePauseAndTheSpeed() {
    End plain = play(flykten(), 0);
    plain.cameAfterTwoSecondsOfTheGame("played through");
    End paused = play(flykten(), 60 * 5);
    paused.cameAfterTwoSecondsOfTheGame("five seconds of pause at the end");
    assertEquals(plain, paused, "the pause changes nothing");
    GameMatch slow = flykten();
    slow.match.setSpeed(0.5);
    End half = play(slow, 0);
    half.cameAfterTwoSecondsOfTheGame("half the game's speed");
    assertEquals(plain.over(), half.over(), "the same match");
    GameMatch fast = flykten();
    fast.match.setSpeed(1.5);
    End more = play(fast, 0);
    more.cameAfterTwoSecondsOfTheGame("one and a half times the game's speed");
    assertEquals(plain.over(), more.over(), "the same match");
  }
}
