package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * The step time under full load (FX_R19.02): 200 objects of level A and some 2000 of level B, with
 * bodies, walls and jets at work, timed once without waves and once more with eight live pressure
 * waves (ADR 0131, row W4.G3); both runs must keep the 4 ms limit. Run by `./gradlew perf`, which
 * writes a report.
 */
@Tag("perf")
class StepTimeTest {

  private static final int WARM_UP = 1200;
  private static final int MEASURED = 1200;
  private static final double MOST_MILLIS = 4.0;

  @Test
  @Krav({"FX_R19.02", "FX_R05.01.01", "FX_R05.01.02", "FX_R04.22"})
  void aStepTakesAtMostFourMillisecondsOnAverageUnderFullLoad() throws IOException {
    int ships = 4;
    List<PlayerInput> inputs = inputs(ships, true);
    Simulation sim = world(ships, SimConstants.MAX_LEVEL_A - ships);
    for (int t = 0; t < WARM_UP; t++) {
      sim.step(new TickInput(sim.tick(), inputs, List.of()), e -> {});
    }
    int shots = sim.view().shotCount();
    int loose = sim.view().freeBodyCount();
    long start = System.nanoTime();
    for (int t = 0; t < MEASURED; t++) {
      sim.step(new TickInput(sim.tick(), inputs, List.of()), e -> {});
    }
    double millis = (System.nanoTime() - start) / 1e6 / MEASURED;
    // The same load with eight live waves, kept at eight by setting off a new one when one ends
    // (FX_R19.02, decided at the W4 gate: ADR 0131, row W4.G3).
    long wavesStart = System.nanoTime();
    int set = 0;
    long live = 0;
    for (int t = 0; t < MEASURED; t++) {
      List<net.force2dev.fysix2.sim.api.Command> commands = new java.util.ArrayList<>();
      for (int w = sim.view().waveCount(); w < 8; w++) {
        commands.add(
            new net.force2dev.fysix2.sim.api.Command.Explode(
                4_000 + (set++ % 8) * 4_000, 20_000, 6_000, 2_000));
      }
      sim.step(new TickInput(sim.tick(), inputs, commands), e -> {});
      live += sim.view().waveCount();
    }
    double withWaves = (System.nanoTime() - wavesStart) / 1e6 / MEASURED;
    String report =
        String.format(
            Locale.ROOT,
            "# Step time%n%nLevel A: %d ships and %d loose objects. Level B: %d shots at the start of"
                + " the measured steps.%n%nAverage step over %d steps: **%.3f ms** (at most %.1f ms,"
                + " FX_R19.02).%n%nThe same load with eight live waves (%.1f live after a step on"
                + " average; %d set off): **%.3f ms** on average (at most %.1f ms, FX_R19.02).%n",
            ships,
            loose,
            shots,
            MEASURED,
            millis,
            MOST_MILLIS,
            (double) live / MEASURED,
            set,
            withWaves,
            MOST_MILLIS);
    String path = System.getProperty("fysix.perf.report");
    if (path != null) {
      Files.createDirectories(Path.of(path).getParent());
      Files.writeString(Path.of(path), report);
    }
    assertTrue(shots >= 2000, "level B was full enough: " + shots);
    assertTrue(ships + loose >= 200, "level A was full: " + (ships + loose));
    assertTrue(millis <= MOST_MILLIS, report);
    assertTrue(live >= 7L * MEASURED, "eight waves were live: " + (double) live / MEASURED);
    assertTrue(withWaves <= MOST_MILLIS, report);
  }

  /** The bytes this thread has had allocated, as the JVM counts them. */
  private static long allocated() {
    return ((com.sun.management.ThreadMXBean)
            java.lang.management.ManagementFactory.getThreadMXBean())
        .getCurrentThreadAllocatedBytes();
  }

  /** The mean bytes allocated by a step of a world, after warming up. */
  private static double bytesPerStep(Simulation sim, List<PlayerInput> inputs) {
    List<TickInput> steps = new ArrayList<>();
    for (int t = 0; t < WARM_UP + MEASURED; t++) {
      steps.add(new TickInput(t, inputs, List.of()));
    }
    for (int t = 0; t < WARM_UP; t++) {
      sim.step(steps.get(t), e -> {});
    }
    long before = allocated();
    for (int t = WARM_UP; t < WARM_UP + MEASURED; t++) {
      sim.step(steps.get(t), e -> {});
    }
    return (double) (allocated() - before) / MEASURED;
  }

  @Test
  @Krav("FX_R18.17")
  void aStepAllocatesNothingForEachObjectItMoves() throws IOException {
    // The same four ships and planet, once alone and once with 196 rocks and some 2000 shots.
    double light = bytesPerStep(world(4, 0), inputs(4, false));
    Simulation full = world(4, SimConstants.MAX_LEVEL_A - 4);
    double heavy = bytesPerStep(full, inputs(4, true));
    int objects = full.view().freeBodyCount() + full.view().shotCount();
    double perObject = (heavy - light) / objects;
    String report =
        String.format(
            Locale.ROOT,
            "# Memory per step%n%nFour ships alone: %.0f bytes a step. With %d more objects: %.0f"
                + " bytes a step, %.2f bytes per object and step (FX_R18.17).%n",
            light,
            objects,
            heavy,
            perObject);
    String path = System.getProperty("fysix.perf.report");
    if (path != null) {
      Files.createDirectories(Path.of(path).getParent());
      // Beside the step time's report, which the other test writes.
      Files.writeString(Path.of(path).resolveSibling("minne.md"), report);
    }
    assertTrue(objects >= 2000, "the world was full: " + objects);
    // Events of shots fired and hits take a little; an object moved takes nothing.
    assertTrue(perObject < 1, report);
  }

  /**
   * Ships that spray shots, a planet with a moon, walls round a box, and a seeded spread of rocks.
   */
  private static Simulation world(int ships, int rocks) {
    WeaponDef spray =
        new WeaponDef(FormatVersion.WEAPON, "spray", 300, 120, 0.01, 1, 1, 0, 60, 1, 0, 0, 600);
    ShipDef f = TestWorlds.fighter();
    ShipDef sprayer =
        new ShipDef(
            f.formatVersion(),
            "sprayer",
            f.shape(),
            f.radius(),
            f.mass(),
            f.engineForce(),
            f.turnRate(),
            f.hull(),
            f.shield(),
            f.shieldDelay(),
            f.shieldRate(),
            f.energy(),
            f.energyRate(),
            f.fuel(),
            f.fuelMass(),
            List.of("spray"));
    // A seeded spread of loose objects, a planet with a moon, and walls round a box.
    SplittableRandom random = new SplittableRandom(4);
    TestWorlds.Builder builder =
        TestWorlds.level(40_000, 40_000)
            .body("planet", 20_000, 20_000, 600, 80, 6000)
            .orbiting("moon", 150, 200, 900, 20_000, 20_000, 3000, 80, 0)
            .box("north", 5000, 34_000, 35_000, 34_200)
            .box("south", 5000, 5800, 35_000, 6000);
    List<Pilot> pilots = new ArrayList<>();
    for (int i = 0; i < ships; i++) {
      builder.spawn(8000 + i * 8000, 30_000, 90 + i * 45);
      pilots.add(new Pilot(sprayer, i, 99));
    }
    for (int k = 0; k < rocks; k++) {
      double x = 7000 + random.nextDouble(26_000);
      double y = 8000 + random.nextDouble(6000);
      builder.free(
          new FreeBodyDef(
              "rock" + k,
              x,
              y,
              random.nextDouble(-50, 50),
              random.nextDouble(-50, 50),
              10,
              20,
              0,
              List.of()));
    }
    LevelDef level = builder.build();
    return Simulations.create(
        new MatchSetup(
            level, TestWorlds.tuning(), TestWorlds.modern(), List.of(spray), pilots, 0L));
  }

  /** Each ship turns and thrusts a little, and fires or not. */
  private static List<PlayerInput> inputs(int ships, boolean firing) {
    List<PlayerInput> inputs = new ArrayList<>();
    for (int i = 0; i < ships; i++) {
      inputs.add(new PlayerInput(0.3f, 0.5f, firing ? PlayerInput.BUTTON_FIRE : 0, Float.NaN));
    }
    return inputs;
  }
}
