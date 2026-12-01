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
 * bodies, walls, jets and waves at work. Run by `./gradlew perf`, which writes a report.
 */
@Tag("perf")
class StepTimeTest {

  private static final int WARM_UP = 1200;
  private static final int MEASURED = 1200;
  private static final double MOST_MILLIS = 4.0;

  @Test
  @Krav({"FX_R19.02", "FX_R05.01.01", "FX_R05.01.02"})
  void aStepTakesAtMostFourMillisecondsOnAverageUnderFullLoad() throws IOException {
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
    List<PlayerInput> inputs = new ArrayList<>();
    int ships = 4;
    for (int i = 0; i < ships; i++) {
      builder.spawn(8000 + i * 8000, 30_000, 90 + i * 45);
      pilots.add(new Pilot(sprayer, i, 99));
      inputs.add(new PlayerInput(0.3f, 0.5f, PlayerInput.BUTTON_FIRE, Float.NaN));
    }
    for (int k = 0; k < SimConstants.MAX_LEVEL_A - ships; k++) {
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
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level, TestWorlds.tuning(), TestWorlds.modern(), List.of(spray), pilots, 0L));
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
    String report =
        String.format(
            Locale.ROOT,
            "# Step time%n%nLevel A: %d ships and %d loose objects. Level B: %d shots at the start of"
                + " the measured steps.%n%nAverage step over %d steps: **%.3f ms** (at most %.1f ms,"
                + " FX_R19.02).%n",
            ships,
            loose,
            shots,
            MEASURED,
            millis,
            MOST_MILLIS);
    String path = System.getProperty("fysix.perf.report");
    if (path != null) {
      Files.createDirectories(Path.of(path).getParent());
      Files.writeString(Path.of(path), report);
    }
    assertTrue(shots >= 2000, "level B was full enough: " + shots);
    assertTrue(ships + loose >= 200, "level A was full: " + (ships + loose));
    assertTrue(millis <= MOST_MILLIS, report);
  }
}
