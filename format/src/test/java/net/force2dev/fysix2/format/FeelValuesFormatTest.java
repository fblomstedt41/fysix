package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The last feel values that were numbers in the client's code are named values in data files
 * (FX_R01.07, docs/adr/0137): an older file gets them with the values the game ships, which are the
 * numbers the code had, so nothing an older file sets changes.
 */
class FeelValuesFormatTest {

  private static TuningSet shippedAudio() throws IOException {
    try (InputStream in = Files.newInputStream(Path.of("..", "assets", "data", "audio.json"))) {
      return Formats.readAudio(in, "data/audio.json");
    }
  }

  @Test
  @Krav("FX_R01.07")
  void anAudioFileOfVersionOneGetsTheEnginesAndTheHearingsValuesTheGameShips() throws IOException {
    TuningSet old;
    try (InputStream in = FeelValuesFormatTest.class.getResourceAsStream("/data/v1/audio.json")) {
      assertNotNull(in, "the version 1 audio fixture is missing");
      old = Formats.readAudio(in, "data/v1/audio.json");
    }
    assertEquals(2, FormatVersion.AUDIO);
    assertEquals(FormatVersion.AUDIO, old.formatVersion());
    // The numbers AudioDirector had before release 1.0's stream G.
    assertEquals(0.25, old.value("engine.idleVolume"));
    assertEquals(0.8, old.value("engine.idlePitch"));
    assertEquals(0.5, old.value("engine.throttlePitch"));
    assertEquals(0.3, old.value("engine.afterburnerPitch"));
    assertEquals(2.0, old.value("hearing.fadeViews"));
    assertEquals(shippedAudio().values(), old.values(), "a file of version 1 gets what ships");
  }

  @Test
  @Krav("FX_R01.07")
  void aTuningFileOfVersionNineGetsTheCamerasValuesTheGameShips() throws IOException {
    TuningSet old;
    try (InputStream in = FeelValuesFormatTest.class.getResourceAsStream("/data/v9/tuning.json")) {
      assertNotNull(in, "the version 9 tuning fixture is missing");
      old = Formats.readTuning(in, "data/v9/tuning.json");
    }
    assertEquals(10, FormatVersion.TUNING);
    assertEquals(FormatVersion.TUNING, old.formatVersion());
    // The numbers GameView had before release 1.0's stream G.
    assertEquals(1.2, old.value("camera.sharedMargin"));
    assertEquals(0.6, old.value("camera.zoomKeySeconds"));
    assertEquals(2.0, old.value("camera.classicFactor"));
    assertEquals(2.0, old.value("shake.fadeViews"));
    // And AutoZoom's, by the integrator's decision of 2026-12-21 (docs/adr/0137).
    assertEquals(1.15, old.value("camera.ownMargin"));
    assertEquals(1.5, old.value("camera.wallViewPerFree"));
    TuningSet shipped;
    try (InputStream in = Files.newInputStream(Path.of("..", "assets", "data", "tuning.json"))) {
      shipped = Formats.readTuning(in, "tuning.json");
    }
    assertEquals(shipped.values(), old.values(), "a file of version 9 gets what ships");
  }
}
