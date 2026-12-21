package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class DeterminismTest {

  /** A busy little world: walls, a planet, a moon on a path, a stone in orbit, a ship. */
  private static LevelDef busy() {
    return TestWorlds.level(4000, 4000)
        .box("floor", 0, 0, 4000, 40)
        .box("roof", 0, 3960, 4000, 4000)
        .box("left", 0, 40, 40, 3960)
        .box("right", 3960, 40, 4000, 3960)
        .body("planet", 2000, 2000, 300, 80, 1500)
        .orbiting("moon", 80, 120, 500, 2000, 2000, 900, 40, 0)
        .free("stone", 2000, 2600, -109.5, 0, 8)
        .spawn(600, 2000, 0)
        .build();
  }

  private static List<PlayerInput> script(long seed, int ticks) {
    SplittableRandom random = new SplittableRandom(seed);
    List<PlayerInput> inputs = new ArrayList<>();
    PlayerInput current = PlayerInput.NONE;
    for (int i = 0; i < ticks; i++) {
      if (i % 20 == 0) {
        current =
            new PlayerInput(random.nextInt(3) - 1, random.nextBoolean() ? 1f : 0f, 0, Float.NaN);
      }
      inputs.add(current);
    }
    return inputs;
  }

  private static long[] hashes(List<PlayerInput> inputs, List<SimEvent> events) {
    Simulation sim = Simulations.create(busy(), TestWorlds.tuning(), 1);
    long[] hashes = new long[inputs.size()];
    for (int i = 0; i < inputs.size(); i++) {
      sim.step(new TickInput(i, List.of(inputs.get(i)), List.of()), events::add);
      hashes[i] = sim.stateHash();
    }
    return hashes;
  }

  @Test
  @Krav({"FX_R04.03", "FX_R18.08"})
  void theSameInputsGiveExactlyTheSameCourseOfEvents() {
    List<PlayerInput> inputs = script(42, 120 * 60);
    List<SimEvent> firstEvents = new ArrayList<>();
    List<SimEvent> secondEvents = new ArrayList<>();
    long[] first = hashes(inputs, firstEvents);
    long[] second = hashes(inputs, secondEvents);
    for (int i = 0; i < first.length; i++) {
      assertEquals(first[i], second[i], "the runs differ at tick " + i);
    }
    assertEquals(firstEvents, secondEvents);
  }

  @Test
  @Krav("FX_R04.03")
  void differentInputsGiveADifferentState() {
    long[] first = hashes(script(42, 600), new ArrayList<>());
    long[] second = hashes(script(43, 600), new ArrayList<>());
    assertNotEquals(first[599], second[599]);
  }

  /**
   * The state after one minute of a fixed script, as computed when this test was written (macOS on
   * Apple M1, Java 21). Any platform, and any later change that is not meant to alter the physics,
   * must give the same value.
   *
   * <p>Recorded anew at the W1 gate, when the sum began to cover the tuning values and the seed and
   * friction and resting contact were corrected (docs/adr/0013), and again in wave W2, when landing
   * and the soft speed cap came (docs/adr/0016), and when the number of loose objects became part
   * of the sum with the sandbox (docs/adr/0018). Recorded again in wave W3, when the tuning values
   * gained the values for weapons, damage, respawn and the afterburner, and the sum covers every
   * tuning value (docs/adr/0023). Recorded again in wave W5, when the tuning values gained the
   * engine's fuel, the scarce tank, the soft edge, the pads and the race (docs/adr/0052, 0054,
   * 0056), on top of the W4 gate's raised least mass of a shot in a wave (0055). Recorded again at
   * the W5 gate, when the tuning values gained the time a lost racer is given (race.lostTime,
   * 0056), and in wave W6, when they gained the mines, what sets off an explosive, and the turrets
   * (0062). Recorded again in wave W7, when they gained the tether's and the cargo's values, which
   * the sum covers; with those five left out of the sum it is the value before (0068). Recorded
   * again in W7's part A, when the tuning values gained when a pass is near and a shot curved, and
   * the sum began to cover what each ship does round each body and the way each shot was fired;
   * with those left out of the sum it is the value before, 0x7f32d4426c473cf7 (0070). Recorded
   * again at the W7 gate, when the sum began to cover whether a ship's landing on a moving body has
   * been told of; with that left out of the sum it is the value before, 0x0acdee8adce132c5 (0070,
   * the addendum on a landing). Recorded again in W8, when the tuning values gained the jump's and
   * the shield pulse's five; with those left out of the sum it is the value before,
   * 0xe647ccfbd394ee05 (0080). Recorded again in W9's part C1, when the tuning values gained the
   * shadow of a wave and the turn of a loose object; with those three left out of the sum it is the
   * value before, 0xf4e9a937045e0a77, with the shadow and the turning on: the script turns nothing
   * and sets off no wave (0104). Recorded again after the part's reviews, when the tuning values
   * gained the grace of a wave's shadow and the most spin; with those five left out it is the same
   * value before, 0xf4e9a937045e0a77 (0104, addendum). Recorded again when a loose object gained
   * its drift, which the sum covers once the object has moved; with the drift left out of the sum
   * it is the value before, 0x3dc6b311882869e2: the script's stones turn nothing (0104, addendum "a
   * heap at rest stops turning").
   */
  static final long REFERENCE_HASH_AFTER_ONE_MINUTE = 0xd6ecf9de551e44a8L;

  @Test
  @Krav("FX_R04.03")
  void theStateAfterAFixedScriptMatchesTheRecordedReference() {
    long[] course = hashes(script(42, 120 * 60), new ArrayList<>());
    assertEquals(
        REFERENCE_HASH_AFTER_ONE_MINUTE,
        course[course.length - 1],
        "if the physics was changed on purpose, record the new value: "
            + Long.toHexString(course[course.length - 1]));
  }
}
