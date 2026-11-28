package net.force2dev.fysix2.session;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class ReplayTest {

  private static final ReplayHeader HEADER =
      new ReplayHeader(
          "test-build",
          Replay.checksum("level".getBytes(StandardCharsets.UTF_8)),
          Replay.checksum("data".getBytes(StandardCharsets.UTF_8)),
          1);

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
      match.step(event -> {});
    }
    return recorder.finish(match.simulation().stateHash());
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
        new ReplayHeader("newer", HEADER.levelChecksum(), HEADER.dataChecksum(), 1),
        "program version");
    assertRefused(
        recorded, new ReplayHeader("test-build", otherSum, HEADER.dataChecksum(), 1), "level");
    assertRefused(
        recorded,
        new ReplayHeader("test-build", HEADER.levelChecksum(), otherSum, 1),
        "tuning data");
    assertRefused(
        recorded,
        new ReplayHeader("test-build", HEADER.levelChecksum(), HEADER.dataChecksum(), 2),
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
    assertTrue(text.startsWith("fysix2-replay 1\nbuild test-build\nlevel "), text.substring(0, 80));
    assertEquals(64, HEADER.levelChecksum().length());
    assertEquals(
        "b94d27b9934d3e08a52e52d7da7dabfac484efe37a5380ee9088f7ace2efcde9",
        Replay.checksum("hello world".getBytes(StandardCharsets.UTF_8)));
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
}
