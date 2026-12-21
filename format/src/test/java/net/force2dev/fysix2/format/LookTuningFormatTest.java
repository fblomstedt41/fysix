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
import org.junit.jupiter.api.Test;

/**
 * Tuning format 9 holds the values of W9's glow and light (docs/adr/0100), and of its waves damped
 * behind walls and its loose objects that turn (0104); a file of format 8 gets them, with the
 * values the game ships with, and keeps its own.
 */
class LookTuningFormatTest {

  @Test
  void aTuningFileOfWaveEightGetsTheGlowAndLightValuesTheGameShips() throws IOException {
    TuningSet old;
    try (InputStream in = LookTuningFormatTest.class.getResourceAsStream("/data/v8/tuning.json")) {
      assertNotNull(in, "the version 8 tuning fixture is missing");
      old = Formats.readTuning(in, "data/v8/tuning.json");
    }
    assertEquals(10, FormatVersion.TUNING);
    assertEquals(FormatVersion.TUNING, old.formatVersion());
    assertEquals(0.9, old.value("glow.tight"));
    assertEquals(0.8, old.value("glow.wide"));
    assertEquals(0.08, old.value("glow.threshold"));
    assertEquals(70.0, old.value("light.engineReach"));
    assertEquals(5.0, old.value("light.starReach"));
    assertEquals(0.4, old.value("particle.bounce"));
    assertEquals(4.0, old.value("particle.wakeReach"));
    assertEquals(0.12, old.value("grid.strength"));
    assertEquals(0.45, old.value("dust.strength"));
    assertEquals(8.0, old.value("speedLines.count"));
    // And, since the reviews of part A, the light's and the flashes' last values and the blur's
    // spreads (docs/adr/0100, addendum 2026-12-10).
    assertEquals(1.2, old.value("light.nozzle"));
    assertEquals(0.4, old.value("light.explosionYellow"));
    assertEquals(0.55, old.value("flash.calmProtected"));
    assertEquals(1.0, old.value("glow.tightSpread"));
    assertEquals(1.6, old.value("glow.wideSpread"));
    // And W9's part C1's: the shadow of a wave, a loose object's inertia and the friction of an
    // impact with one (docs/adr/0104).
    assertEquals(0.4, old.value("wave.shadowShare"));
    assertEquals(0.5, old.value("spin.inertia"));
    assertEquals(0.2, old.value("object.friction"));
    assertEquals(1.0, old.value("wave.shadowGrace"));
    assertEquals(25.0, old.value("spin.most"));
    // And, since the review of part B, the backdrop under text over the world (docs/adr/0103).
    assertEquals(0.9, old.value("backdrop.strength"));
    TuningSet shipped;
    try (InputStream in = Files.newInputStream(Path.of("..", "assets", "data", "tuning.json"))) {
      shipped = Formats.readTuning(in, "tuning.json");
    }
    assertEquals(
        OldTuning.asAnOldFileHasThem(shipped),
        old.values(),
        "a file of W8 gets the values the game ships");
  }
}
