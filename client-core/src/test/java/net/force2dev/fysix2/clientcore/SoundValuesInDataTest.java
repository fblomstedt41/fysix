package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.Sound;
import net.force2dev.fysix2.clientcore.internal.AudioDirector;
import net.force2dev.fysix2.clientcore.internal.AudioValues;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The engine's sound and how far sound carries follow {@code data/audio.json}, not numbers in the
 * code (FX_R01.07, docs/adr/0137): a copy of the file with a value changed changes what is heard.
 */
class SoundValuesInDataTest {

  private static Map<String, Double> shipped() {
    Path file = Path.of(System.getProperty("fysix.assets")).resolve(AudioValues.FILE);
    try (InputStream in = Files.newInputStream(file)) {
      return new LinkedHashMap<>(Formats.readAudio(in, AudioValues.FILE).values());
    } catch (IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  private static AudioValues values(Map<String, Double> values) {
    return AudioValues.of(new TuningSet(2, values), AudioValues.FILE);
  }

  private static AudioValues with(String name, double value) {
    Map<String, Double> values = shipped();
    values.put(name, value);
    return values(values);
  }

  private static AudioDirector director(AudioTest.Recorder port, AudioValues values) {
    return new AudioDirector(
        port,
        AudioTest.sounds(),
        AudioTest.tuning(),
        values,
        AudioTest.volumes(1, 1),
        System.getLogger("t"));
  }

  /** The last call for slot 0's engine: its first play, then its changes. */
  private static AudioTest.Recorder.Call engine(AudioTest.Recorder port) {
    long voice =
        port.calls.stream()
            .filter(c -> c.what().equals("play") && c.sound() == Sound.ENGINE)
            .findFirst()
            .orElseThrow()
            .voice();
    return port.calls.stream()
        .filter(c -> c.sound() == Sound.ENGINE && c.voice() == voice)
        .reduce((a, b) -> b)
        .orElseThrow();
  }

  @Test
  @Krav("FX_R01.07")
  void anIdleEngineSoundsAtTheFilesVolumeAndPitch() {
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 2);
    AudioTest.Recorder asShipped = new AudioTest.Recorder();
    AudioTest.Recorder louder = new AudioTest.Recorder();
    AudioTest.Recorder higher = new AudioTest.Recorder();
    List<AudioDirector> directors =
        List.of(
            director(asShipped, AudioTest.values()),
            director(louder, with("engine.idleVolume", 0.5)),
            director(higher, with("engine.idlePitch", 1.1)));
    duel.frames(1);
    for (AudioDirector audio : directors) {
      audio.update(duel.sim.view(), List.of(), duel.view.listeners(duel.sim.view()), 1.0 / 60);
    }
    assertEquals(0, duel.sim.view().ship(0).thrust(), "idle");
    AudioTest.Recorder.Call idle = engine(asShipped);
    assertEquals(0.8f, idle.pitch(), 1e-6f, "the shipped idle pitch");
    assertEquals(
        2 * idle.volume(), engine(louder).volume(), 1e-6f, "an idle volume of 0.5, not 0.25");
    assertEquals(1.1f, engine(higher).pitch(), 1e-6f, "an idle pitch of 1.1, not 0.8");
    assertEquals(idle.volume(), engine(higher).volume(), 1e-6f, "the pitch alone changed");
  }

  @Test
  @Krav("FX_R01.07")
  void theThrottleAndTheAfterburnerRaiseTheEngineByTheFilesPitches() {
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 2);
    AudioTest.Recorder asShipped = new AudioTest.Recorder();
    AudioTest.Recorder steeper = new AudioTest.Recorder();
    AudioTest.Recorder burner = new AudioTest.Recorder();
    List<AudioDirector> directors =
        List.of(
            director(asShipped, AudioTest.values()),
            director(steeper, with("engine.throttlePitch", 0.9)),
            director(burner, with("engine.afterburnerPitch", 0.05)));
    duel.controls.set(0, new PlayerInput(0f, 1f, 0, Float.NaN));
    boolean throttled = false;
    for (int f = 0; f < 30 && !throttled; f++) {
      duel.frames(1);
      for (AudioDirector audio : directors) {
        audio.update(duel.sim.view(), List.of(), duel.view.listeners(duel.sim.view()), 1.0 / 60);
      }
      throttled =
          duel.sim.view().ship(0).thrust() > 0.5 && engine(asShipped).what().equals("change");
    }
    assertTrue(throttled, "the throttle opened");
    double thrust = duel.sim.view().ship(0).thrust();
    assertEquals(0.8 + 0.5 * thrust, engine(asShipped).pitch(), 1e-6, "as shipped");
    assertEquals(0.8 + 0.9 * thrust, engine(steeper).pitch(), 1e-6, "a throttle pitch of 0.9");
    duel.controls.set(0, new PlayerInput(0f, 1f, PlayerInput.BUTTON_ABILITY, Float.NaN));
    boolean lit = false;
    for (int f = 0; f < 30 && !lit; f++) {
      duel.frames(1);
      for (AudioDirector audio : directors) {
        audio.update(duel.sim.view(), List.of(), duel.view.listeners(duel.sim.view()), 1.0 / 60);
      }
      lit = duel.sim.view().status(0).afterburner();
    }
    assertTrue(lit, "the afterburner was lit");
    assertEquals(0.8 + 0.5 + 0.3, engine(asShipped).pitch(), 1e-6, "full throttle and 0.3 more");
    assertEquals(0.8 + 0.5 + 0.05, engine(burner).pitch(), 1e-6, "an afterburner pitch of 0.05");
  }

  @Test
  @Krav("FX_R01.07")
  void aSoundCarriesAsFarBeyondTheViewAsTheFileSays() {
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 2);
    List<AudioDirector.Listener> here = List.of(new AudioDirector.Listener(0, 0, 1000));
    AudioTest.Recorder asShipped = new AudioTest.Recorder();
    AudioTest.Recorder farther = new AudioTest.Recorder();
    AudioDirector shippedAudio = director(asShipped, AudioTest.values());
    AudioDirector fartherAudio = director(farther, with("hearing.fadeViews", 4));
    // A bump three half widths out: silent as shipped (full to one, nothing at three), heard when
    // the sound fades over four half widths beyond the view, at 1 - 2/4 of a bump beside the
    // camera.
    List<SimEvent> far = List.of(new SimEvent.ShipsCollided(1, 0, 1, 3000, 0, 90));
    List<SimEvent> near = List.of(new SimEvent.ShipsCollided(2, 0, 1, 0, 0, 90));
    shippedAudio.update(duel.sim.view(), far, here, 0.01);
    fartherAudio.update(duel.sim.view(), far, here, 0.01);
    fartherAudio.update(duel.sim.view(), near, here, 0.01);
    assertTrue(!asShipped.played().contains(Sound.BUMP), "as shipped, three half widths: silent");
    List<AudioTest.Recorder.Call> bumps =
        farther.calls.stream().filter(c -> c.sound() == Sound.BUMP).toList();
    assertEquals(2, bumps.size(), "heard far and near: " + bumps);
    assertEquals(0.5f * bumps.get(1).volume(), bumps.get(0).volume(), 1e-6f);
  }

  @Test
  @Krav("FX_R01.07")
  void anAudioFileWithoutTheEnginesValuesOrWithUnusableOnesIsRefused() {
    for (String name :
        List.of(
            "engine.idleVolume",
            "engine.idlePitch",
            "engine.throttlePitch",
            "engine.afterburnerPitch",
            "hearing.fadeViews")) {
      Map<String, Double> values = shipped();
      values.remove(name);
      FormatException error = assertThrows(FormatException.class, () -> values(values));
      assertTrue(error.getMessage().contains(name + ": the value is missing"), error.getMessage());
    }
    for (Object[] wrong :
        new Object[][] {
          {"engine.idleVolume", 1.5},
          {"engine.idlePitch", 0.4},
          {"engine.idlePitch", 2.5},
          {"hearing.fadeViews", 0.0},
          // At full throttle with the afterburner the engine would go above the highest pitch.
          {"engine.afterburnerPitch", 0.8}
        }) {
      String name = (String) wrong[0];
      FormatException error =
          assertThrows(FormatException.class, () -> with(name, (Double) wrong[1]));
      assertTrue(error.getMessage().contains("values." + name), error.getMessage());
    }
  }
}
