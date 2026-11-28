package net.force2dev.fysix2.lab;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;

/** The shipped level flown twice with the same scripted controls. */
final class DeterminismScene implements Scene {

  private static final int SECONDS = 120;
  private static final long SEED = 20_261_128L;

  static LevelDef shippedLevel(Path assets) {
    Path file = assets.resolve("levels/flyglabb.json");
    try (InputStream in = Files.newInputStream(file)) {
      return Formats.readLevel(in, file.toString());
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** Flies with controls drawn from a seed and returns the state sum at every whole second. */
  private static List<Long> fly(LevelDef level, TuningSet tuning, int[] collisions) {
    Simulation sim = Simulations.create(level, tuning, 1);
    SplittableRandom random = new SplittableRandom(SEED);
    List<Long> sums = new ArrayList<>();
    PlayerInput input = PlayerInput.NONE;
    for (int tick = 0; tick < SECONDS * 120; tick++) {
      if (tick % 30 == 0) {
        input =
            new PlayerInput(random.nextInt(3) - 1, random.nextInt(4) == 0 ? 0f : 1f, 0, Float.NaN);
      }
      sim.step(new TickInput(tick, List.of(input), List.of()), event -> collisions[0]++);
      if ((tick + 1) % 120 == 0) {
        sums.add(sim.stateHash());
      }
    }
    return sums;
  }

  @Override
  public SceneResult run(TuningSet tuning, Path assets) {
    LevelDef level = shippedLevel(assets);
    int[] collisionsFirst = {0};
    int[] collisionsSecond = {0};
    List<Long> first = fly(level, tuning, collisionsFirst);
    List<Long> second = fly(level, tuning, collisionsSecond);
    int differing = 0;
    for (int i = 0; i < first.size(); i++) {
      differing += first.get(i).equals(second.get(i)) ? 0 : 1;
    }
    String last = String.format(Locale.ROOT, "0x%016x", first.get(first.size() - 1));
    List<Measurement> measurements = new ArrayList<>();
    measurements.add(
        Measurement.atMost(
            "Kontrollpunkter där de två körningarna skiljer sig", differing, "st", 0, "FX_R04.03"));
    measurements.add(Measurement.info("Kontrollpunkter", first.size(), "st", "en per sekund"));
    measurements.add(
        Measurement.info(
            "Krockar under flygningen",
            collisionsFirst[0],
            "st",
            "visar att körningen inte var händelselös"));
    measurements.add(
        Measurement.info(
            "Tillståndssumma efter sista steget",
            first.size(),
            "",
            last + " (jämför mellan operativsystem)"));
    return new SceneResult(
        "determinism",
        "Samma indata, samma förlopp",
        "Den medföljande banan flygs i två minuter med reglage dragna ur ett fast frö, två gånger."
            + " Tillståndssumman jämförs varje sekund. Värdet efter sista steget ska också vara"
            + " detsamma på macOS, Windows och Linux; det går bara att jämföra när labbet körs där.",
        measurements,
        List.of());
  }
}
