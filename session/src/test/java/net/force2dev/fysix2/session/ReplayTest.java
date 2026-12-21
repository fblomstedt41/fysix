package net.force2dev.fysix2.session;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.SplittableRandom;
import net.force2dev.fysix2.session.api.Match;
import net.force2dev.fysix2.session.api.Playback;
import net.force2dev.fysix2.session.api.Recorder;
import net.force2dev.fysix2.session.api.Replay;
import net.force2dev.fysix2.session.api.ReplayException;
import net.force2dev.fysix2.session.api.ReplayHeader;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class ReplayTest {

  private static final ReplayHeader HEADER =
      new ReplayHeader(
          "test-build",
          Replay.checksum("level".getBytes(StandardCharsets.UTF_8)),
          Replay.checksum("data".getBytes(StandardCharsets.UTF_8)),
          1,
          0L);

  /** Plays twenty seconds with awkward float values and a tuning change, and records it. */
  private static Replay record() {
    SplittableRandom random = new SplittableRandom(5);
    PlayerInput[] current = {PlayerInput.NONE};
    Match match =
        new Match(
            Fixtures.simulation(),
            List.of(
                (tick, view) -> {
                  if (tick % 15 == 0) {
                    current[0] =
                        new PlayerInput(
                            (float) random.nextDouble(-1, 1),
                            (float) random.nextDouble(0, 1),
                            random.nextInt(16),
                            random.nextBoolean() ? Float.NaN : (float) random.nextDouble(-3, 3));
                  }
                  return current[0];
                }));
    Recorder recorder = new Recorder(HEADER);
    match.addInputListener(recorder);
    for (int i = 0; i < 120 * 20; i++) {
      if (i == 700) {
        match.submit(new Command.SetTuning("ship.thrustAccel", 333.3333333333333));
      }
      if (i == 900) {
        // Sandbox commands with values that have no short decimal form.
        match.submit(new Command.SpawnFreeBody(1000.1, 3000.7, -33.3, 1.0 / 3, 7.7, 0.1));
        match.submit(new Command.Explode(1100.3, 2900.9, 123.456, 999.9));
      }
      match.step(event -> {});
    }
    return recorder.finish(match.stateHash());
  }

  @Test
  @Krav("FX_R18.09")
  void aRecordedMatchPlaysBackToExactlyTheSameState() {
    Replay recorded = record();
    Replay read = Replay.read(recorded.write());
    assertEquals(recorded, read, "writing and reading must not change a single value");
    Simulation fresh = Fixtures.simulation();
    Playback.run(read, HEADER, fresh, event -> {});
    assertEquals(recorded.endHash(), fresh.stateHash());
    assertEquals(120 * 20, fresh.tick());
  }

  @Test
  @Krav("FX_R18.09")
  void aRecordingThatNoLongerLeadsToItsEndStateIsRefused() {
    Replay recorded = record();
    Replay tampered = new Replay(recorded.header(), recorded.steps(), recorded.endHash() + 1);
    ReplayException error =
        assertThrows(
            ReplayException.class,
            () -> Playback.run(tampered, HEADER, Fixtures.simulation(), event -> {}));
    assertTrue(error.getMessage().contains("another state"), error.getMessage());
  }

  @Test
  @Krav("FX_R18.23")
  void aRecordingMadeWithAnotherProgramLevelOrDataIsRefused() {
    Replay recorded = record();
    String otherSum = Replay.checksum("other".getBytes(StandardCharsets.UTF_8));
    assertRefused(
        recorded,
        new ReplayHeader("newer", HEADER.levelChecksum(), HEADER.dataChecksum(), 1, 0L),
        "program version");
    assertRefused(
        recorded, new ReplayHeader("test-build", otherSum, HEADER.dataChecksum(), 1, 0L), "level");
    assertRefused(
        recorded,
        new ReplayHeader("test-build", HEADER.levelChecksum(), otherSum, 1, 0L),
        "tuning data");
    assertRefused(
        recorded,
        new ReplayHeader("test-build", HEADER.levelChecksum(), HEADER.dataChecksum(), 2, 0L),
        "player slots");
  }

  private static void assertRefused(Replay replay, ReplayHeader current, String expected) {
    Simulation fresh = Fixtures.simulation();
    ReplayException error =
        assertThrows(
            ReplayException.class, () -> Playback.run(replay, current, fresh, event -> {}));
    assertTrue(error.getMessage().contains(expected), error.getMessage());
    assertEquals(0, fresh.tick(), "nothing may be played before the header is accepted");
  }

  @Test
  @Krav("FX_R18.23")
  void theHeaderCarriesProgramVersionAndChecksums() {
    String text = record().write();
    assertTrue(text.startsWith("fysix2-replay 2\nbuild test-build\nlevel "), text.substring(0, 80));
    assertTrue(text.contains("\nseed 0\nsetup -\nt 0 "), "the setup line after the seed");
    assertEquals(64, HEADER.levelChecksum().length());
    assertEquals(
        "b94d27b9934d3e08a52e52d7da7dabfac484efe37a5380ee9088f7ace2efcde9",
        Replay.checksum("hello world".getBytes(StandardCharsets.UTF_8)));
  }

  @Test
  @Krav("FX_R18.09")
  void aMatchsSetupLineIsWrittenAndReadBack() {
    ReplayHeader duel =
        new ReplayHeader(
            "test-build",
            HEADER.levelChecksum(),
            HEADER.dataChecksum(),
            1,
            7L,
            "duel levels/grottan.json data/rules/modern.json 3:AFTERBURNER");
    Replay replay = new Replay(duel, record().steps(), 1L);
    assertEquals(duel, Replay.read(replay.write()).header());
    assertThrows(
        IllegalArgumentException.class,
        () -> new ReplayHeader("b", "l", "d", 1, 0L, "two\nlines"),
        "the setup is one line");
  }

  @Test
  @Krav("FX_R18.09")
  void aRecordingOfTheFirstVersionIsStillReadAndPlaysBack() throws java.io.IOException {
    String text;
    try (java.io.InputStream in =
        ReplayTest.class.getResourceAsStream("/replay/v1/flight.replay")) {
      assertTrue(in != null, "the version 1 sample is missing");
      text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
    assertTrue(text.startsWith("fysix2-replay 1\n"));
    Replay old = Replay.read(text);
    assertEquals(ReplayHeader.NO_SETUP, old.header().setup(), "a flight of the lab");
    assertEquals("w3-dev", old.header().build());
    Simulation fresh = Fixtures.simulation();
    Playback.run(old, old.header(), fresh, event -> {});
    assertEquals(old.endHash(), fresh.stateHash());
    assertEquals(120, fresh.tick());
  }

  @Test
  @Krav("FX_R18.09")
  void aDamagedOrCutShortRecordingIsAnErrorNotACrash() {
    String text = record().write();
    assertThrows(ReplayException.class, () -> Replay.read("something else"));
    assertThrows(ReplayException.class, () -> Replay.read(text.substring(0, text.length() / 2)));
    assertThrows(
        ReplayException.class, () -> Replay.read(text.replaceFirst("\nt 5 \\| ", "\nt five | ")));
    assertThrows(ReplayException.class, () -> Replay.read(text.replace("players 1", "players 2")));
  }

  @Test
  @Krav("FX_R18.09")
  void damagedValuesAndStepsOutOfOrderAreReportedAsADamagedRecording() {
    String text = record().write();
    // A turn of 8 is outside what a control can give.
    String badValue = text.replaceFirst("\nt 5 \\| \\S+ ", "\nt 5 | 0x1.0p3 ");
    assertNotEquals(text, badValue);
    assertThrows(ReplayException.class, () -> Replay.read(badValue));
    String outOfOrder = text.replaceFirst("\nt 6 \\| ", "\nt 9 | ");
    assertNotEquals(text, outOfOrder);
    assertThrows(ReplayException.class, () -> Replay.read(outOfOrder));
    String badCommand =
        text.replaceFirst("\nc tuning ship.thrustAccel ", "\nc tuning ship.thrustAccel x");
    assertNotEquals(text, badCommand);
    assertThrows(ReplayException.class, () -> Replay.read(badCommand));
  }

  @Test
  @Krav("FX_R18.09")
  void aRecordingThatCouldNotBeReadBackCannotBeMade() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new ReplayHeader("two\nlines", HEADER.levelChecksum(), HEADER.dataChecksum(), 1, 0L));
    assertThrows(
        IllegalArgumentException.class,
        () -> new ReplayHeader("build", "", HEADER.dataChecksum(), 1, 0L));
    assertThrows(
        IllegalArgumentException.class,
        () -> new ReplayHeader("build", HEADER.levelChecksum(), HEADER.dataChecksum(), 0, 0L));
    TickInput withSpace =
        new TickInput(
            0, List.of(PlayerInput.NONE), List.of(new Command.SetTuning("ship thrust", 1.0)));
    assertThrows(IllegalArgumentException.class, () -> new Replay(HEADER, List.of(withSpace), 0L));
    TickInput wrongNumber = new TickInput(3, List.of(PlayerInput.NONE), List.of());
    assertThrows(
        IllegalArgumentException.class, () -> new Replay(HEADER, List.of(wrongNumber), 0L));
  }

  @Test
  @Krav("FX_R18.09")
  void aStepTheSimulationRefusedIsNotPartOfTheRecording() {
    Match match = new Match(Fixtures.simulation(), List.of((tick, view) -> PlayerInput.NONE));
    Recorder recorder = new Recorder(HEADER);
    match.addInputListener(recorder);
    match.submit(new Command.SetTuning("no.such.value", 1.0));
    assertThrows(IllegalArgumentException.class, () -> match.step(event -> {}));
    assertEquals(0, match.tick());
    match.step(event -> {});
    match.step(event -> {});
    Replay replay = recorder.finish(match.stateHash());
    assertEquals(2, replay.steps().size());
    Playback.run(Replay.read(replay.write()), HEADER, Fixtures.simulation(), event -> {});
  }

  @Test
  @Krav("FX_R18.09")
  void theSeedIsWrittenAndReadBack() {
    ReplayHeader seeded =
        new ReplayHeader("test-build", HEADER.levelChecksum(), HEADER.dataChecksum(), 1, -77L);
    Replay replay = new Replay(seeded, List.of(), 0L);
    assertTrue(replay.write().contains("\nseed -77\n"), replay.write());
    assertEquals(-77L, Replay.read(replay.write()).header().seed());
  }

  @Test
  void anEventSetOffByHandInATestPlayIsNotRecorded() {
    TickInput byHand =
        new TickInput(0, List.of(PlayerInput.NONE), List.of(new Command.SetOffEvent("e")));
    IllegalArgumentException refused =
        assertThrows(IllegalArgumentException.class, () -> new Replay(HEADER, List.of(byHand), 0L));
    assertTrue(refused.getMessage().contains("not recorded"), refused.getMessage());
  }

  @Test
  @Krav("FX_R18.09")
  void aRecordedCommandTheSimulationRefusesIsADamagedRecording() {
    TickInput bad =
        new TickInput(0, List.of(PlayerInput.NONE), List.of(new Command.SetTuning("no.such", 1)));
    Replay replay = new Replay(HEADER, List.of(bad), 0L);
    assertThrows(
        ReplayException.class,
        () -> Playback.run(replay, HEADER, Fixtures.simulation(), event -> {}));
  }

  @Test
  @Krav("FX_R18.09")
  void aStepIsRecordedAlsoWhenTheReceiverOfItsEventsFails() {
    // Full throttle straight at the planet: the ship hits it within the five seconds.
    Match match =
        new Match(
            Fixtures.simulation(), List.of((tick, view) -> new PlayerInput(0f, 1f, 0, Float.NaN)));
    Recorder recorder = new Recorder(HEADER);
    match.addInputListener(recorder);
    int failed = 0;
    for (int i = 0; i < 600; i++) {
      try {
        match.step(
            event -> {
              throw new IllegalStateException("the receiver broke");
            });
      } catch (IllegalStateException e) {
        failed++;
      }
    }
    assertTrue(failed > 0, "the fixture should give events for the receiver to fail on");
    assertEquals(600, match.tick());
    Replay replay = recorder.finish(match.stateHash());
    assertEquals(600, replay.steps().size(), failed + " receivers failed");
    Playback.run(replay, HEADER, Fixtures.simulation(), event -> {});
  }

  @Test
  @Krav({"FX_R18.09", "FX_R18.20"})
  void sandboxCommandsAreWrittenAndReadBackBitForBit() {
    Replay recorded = record();
    String text = recorded.write();
    assertTrue(text.contains("\nc spawn "), "the recording holds a spawn command");
    assertTrue(text.contains("\nc explode "), "and an explosion");
    Replay read = Replay.read(text);
    assertEquals(recorded.steps(), read.steps());
    assertThrows(
        ReplayException.class,
        () -> Replay.read(text.replaceFirst("\nc explode \\S+ ", "\nc explode ")));
    assertThrows(
        ReplayException.class, () -> Replay.read(text.replaceFirst("\nc spawn ", "\nc spawn x ")));
  }
}
