package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * The time a frame of 20,000 particles of level C takes the client (FX_R05.01.03): moving them in
 * the gravity of the twin planets and building their shapes. Run by `./gradlew perf`, which writes
 * a report. Drawing them on the graphics card is not measured here.
 */
@Tag("perf")
class ParticleTimeTest {

  private static final int PARTICLES = 20_000;
  private static final int WARM_UP = 600;
  private static final int MEASURED = 600;
  private static final double MOST_MILLIS = 4.0;
  private static final double FRAME = 1.0 / 60;

  private static <T> T read(String path, java.util.function.BiFunction<InputStream, String, T> f)
      throws IOException {
    try (InputStream in =
        Files.newInputStream(Path.of(System.getProperty("fysix.assets")).resolve(path))) {
      return f.apply(in, path);
    }
  }

  @Test
  @Krav("FX_R05.01.03")
  void aFrameOfTwentyThousandParticlesTakesAtMostFourMilliseconds() throws IOException {
    TuningSet tuningSet = read("data/tuning.json", Formats::readTuning);
    LevelDef level = read("levels/tvillingarna.json", Formats::readLevel);
    ShipDef fighter = read("data/ships/fighter.json", Formats::readShip);
    WeaponDef cannon = read("data/weapons/cannon.json", Formats::readWeapon);
    WeaponDef bomb = read("data/weapons/bomb.json", Formats::readWeapon);
    RuleSet rules = read("data/rules/modern.json", Formats::readRules);
    WorldView view =
        Simulations.create(
                new MatchSetup(
                    level,
                    tuningSet,
                    rules,
                    List.of(cannon, bomb),
                    List.of(new Pilot(fighter, 0, 3), new Pilot(fighter, 1, 3)),
                    0L))
            .view();
    ClientTuning tuning = new ClientTuning(tuningSet);
    Particles particles = new Particles(PARTICLES, 3L);
    CameraState camera = new CameraState(level.width() / 2, level.height() / 2, 0.1);
    double frameMillis = 0;
    long drawn = 0;
    for (int f = 0; f < WARM_UP + MEASURED; f++) {
      // Kept full: smoke and sparks thrown out all over the level, long-lived.
      while (particles.count() < PARTICLES) {
        int n = particles.count();
        particles.emitSmoke(
            (double) ((f * 7919L + n * 104_729L) % (long) level.width()),
            (double) ((n * 7907L) % (long) level.height()),
            100,
            40,
            60);
      }
      long start = System.nanoTime();
      particles.update(view, FRAME, tuning);
      DrawList out = new DrawList();
      SceneBuilder.addParticles(particles, camera, 1920, 1080, 1.5, out);
      long end = System.nanoTime();
      if (f >= WARM_UP) {
        frameMillis += (end - start) / 1e6;
        drawn += out.shapes().size();
      }
    }
    double millis = frameMillis / MEASURED;
    double perFrame = (double) drawn / MEASURED;
    String report =
        String.format(
            Locale.ROOT,
            "# Particle time%n%nLevel C: %d particles in the gravity of %d bodies, %.0f drawn per"
                + " frame.%n%nAverage frame over %d frames, moving them and building their shapes:"
                + " **%.3f ms** (at most %.1f ms, FX_R05.01.03). Drawing them on the graphics card"
                + " is not measured.%n",
            PARTICLES,
            view.bodyCount(),
            perFrame,
            MEASURED,
            millis,
            MOST_MILLIS);
    String path = System.getProperty("fysix.perf.report");
    if (path != null) {
      Files.createDirectories(Path.of(path).getParent());
      Files.writeString(Path.of(path), report);
    }
    assertTrue(perFrame >= PARTICLES * 0.95, "the level was full: " + perFrame);
    assertEquals(PARTICLES, particles.count());
    assertTrue(millis <= MOST_MILLIS, report);
  }
}
