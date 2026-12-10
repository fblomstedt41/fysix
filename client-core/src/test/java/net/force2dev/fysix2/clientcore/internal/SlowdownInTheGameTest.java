package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.session.api.Replay;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A short slowdown at a huge explosion, in a game of one player only (FX_R14.18, docs/adr/0105):
 * fewer steps a second for a moment, never with two people at the screen, never with fewer flashes,
 * and never in what a recording holds.
 */
class SlowdownInTheGameTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  private static byte[] asset(String path) {
    try {
      return Files.readAllBytes(ASSETS.resolve(path));
    } catch (IOException e) {
      return null;
    }
  }

  private static final GameData DATA = GameData.read(SlowdownInTheGameTest::asset);

  private static final Texts TEXTS = Texts.read(SlowdownInTheGameTest::asset).get(Texts.DEFAULT);

  /** A duel of two seats on the first duel level. */
  private static GameMatch duel(DuelSetup.Seat second, SettingsDef settings) {
    DuelSetup setup =
        new DuelSetup(
            DATA.levelNames("duel"), DATA.levelNames("race"), DATA.ruleNames(), DATA.ruleLives());
    setup.carry(DATA.classes);
    setup.tournamentMatch(
        0,
        0,
        new DuelSetup.Seat[] {DuelSetup.Seat.PERSON, second},
        new int[] {-1, -1},
        new String[] {null, "Ada"},
        1);
    return new GameMatch(
        DATA,
        setup,
        new InputMapper(settings),
        settings,
        "test",
        TEXTS,
        Collections.nCopies(4, null));
  }

  /** An explosion of a given size: its push is the reference push times the size squared. */
  private static SimEvent.Exploded explosion(GameMatch match, double size) {
    double reference = DATA.tuning.value("explosion.referenceImpulse");
    return new SimEvent.Exploded(
        match.match.tick(), 1000, 1000, reference * size * size, 800, 60, 1000);
  }

  /** The steps a match takes in half a second of real time after an explosion of a size. */
  private static long stepsAfter(GameMatch match, double size) {
    match.picture.update(
        match.match.view(),
        new InputMapper(DATA.shippedSettings),
        List.of(explosion(match, size)),
        0);
    long before = match.match.tick();
    for (int frame = 0; frame < 30; frame++) {
      match.frame(1.0 / 60);
    }
    return match.match.tick() - before;
  }

  @Test
  @Krav("FX_R14.18")
  void aHugeExplosionSlowsAGameOfOnePlayerForAMoment() {
    GameMatch one = duel(DuelSetup.Seat.BOT, DATA.shippedSettings);
    long slowed = stepsAfter(one, 3.5);
    assertTrue(slowed < 45, "fewer than the 60 steps of half a second: " + slowed);
    long after = stepsAfter(one, 0.5);
    assertEquals(60.0, (double) after, 1, "a small one does not, and the moment is over");
    assertEquals(1, one.picture.pace(), "back to full speed");
  }

  @Test
  @Krav("FX_R14.18")
  void theSlowdownStartsAtTheGivenPaceAndComesBackOverItsSeconds() {
    GameMatch one = duel(DuelSetup.Seat.BOT, DATA.shippedSettings);
    one.picture.update(
        one.match.view(), new InputMapper(DATA.shippedSettings), List.of(explosion(one, 3.5)), 0);
    assertEquals(0.35, one.picture.pace(), 1e-9, "slowdown.pace at once");
    one.picture.passRealTime(0.3);
    assertEquals(0.35 + 0.65 * 0.25, one.picture.pace(), 1e-9, "half way, coming back");
    one.picture.passRealTime(0.3);
    assertEquals(1, one.picture.pace(), 1e-9, "after slowdown.seconds, full");
    one.picture.update(
        one.match.view(), new InputMapper(DATA.shippedSettings), List.of(explosion(one, 3.4)), 0);
    assertEquals(1, one.picture.pace(), "smaller than slowdown.size: none");
  }

  @Test
  @Krav("FX_R14.18")
  void neverWithTwoPeopleAtTheScreenNorWithFewerFlashes() {
    GameMatch two = duel(DuelSetup.Seat.PERSON, DATA.shippedSettings);
    assertEquals(60.0, (double) stepsAfter(two, 4), 1, "two people: never");
    SettingsDef s = DATA.shippedSettings;
    SettingsDef calm =
        new SettingsDef(
            s.formatVersion(),
            s.players(),
            s.volumeAll(),
            s.volumeEffects(),
            s.volumeMusic(),
            s.volumeInterface(),
            s.fullscreen(),
            s.vsync(),
            s.distortion(),
            s.shake(),
            s.flashes(),
            s.particles(),
            s.predictedPath(),
            s.autoZoom(),
            s.zoom(),
            s.splitScreen(),
            s.language(),
            s.textScale(),
            s.colourVision(),
            true,
            s.ghost(),
            s.grid(),
            s.toggleThrust(),
            s.toggleAbility());
    GameMatch quiet = duel(DuelSetup.Seat.BOT, calm);
    assertEquals(60.0, (double) stepsAfter(quiet, 4), 1, "fewer flashes: never");
  }

  @Test
  @Krav({"FX_R14.18", "FX_R18.09"})
  void aSlowedMatchIsRecordedStepForStepAndPlaysBackToTheSameState() {
    GameMatch one = duel(DuelSetup.Seat.BOT, DATA.shippedSettings);
    stepsAfter(one, 3.5);
    for (int frame = 0; frame < 30; frame++) {
      one.frame(1.0 / 60);
    }
    Replay recording = one.recording();
    assertEquals(one.match.tick(), recording.steps().size(), "every step taken, slowed or not");
    // The game plays it back with its files, as a recording is checked (FX_R18.09).
    assertEquals(one.match.stateHash(), DuelRecording.play(DATA, "test", recording));
  }
}
