package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.io.IOException;
import java.util.List;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** A duel between two bots always ends in the same state (W3). */
class MatchDeterminismTest {

  /**
   * The state after a minute of a duel between two bots on Månringen under Modern, as computed when
   * this test was written (macOS on Apple M1, Java 21). Any platform, and any later change that is
   * not meant to alter the game, must give the same value. Recorded again in wave W5, when the
   * engine began to burn fuel and the tuning values gained the fuel and edge values
   * (docs/adr/0052), on top of the W4 gate's changes to the jet and the least mass of a shot in a
   * wave (0055). Recorded again when the fighter came to carry equipment and bombs that weigh
   * (0060), and at the W5 gate, when the tuning values gained race.lostTime (0056). Recorded again
   * in wave W6, when the tuning values gained the mines, what sets off an explosive, the turrets
   * and the pickups (0062), and when the simple bot gave way to the duel bot at the middle level,
   * with seeds 0 and 1 (0063). Recorded again in wave W7, when the tuning values gained the
   * tether's and the cargo's; with those five left out of the sum it is the value before (0068).
   * Recorded again in W7's part A, when the tuning values gained when a pass is near and a shot
   * curved and the sum the aerobatics' state; with those left out it is 0x88dd3744ab0d7c36 (0070).
   * Recorded again at the W7 gate, when the sum began to cover whether a landing on a moving body
   * has been told of; with that left out it is the value before, 0xb7ca0e6fb7ca6af2 (0070).
   * Recorded again in W8, when the tuning values gained the jump's and the shield pulse's five;
   * with those left out of the sum it is the value before, 0x9623fde489aaff52 (0080). Recorded
   * again in W9's part C1, when the tuning values gained the shadow of a wave and the turn of a
   * loose object; with those three left out of the sum it is the value before, 0x67babce9189b0f90,
   * with the shadow and the turning on: the duel turns nothing and shades no push (0104). Recorded
   * again after the part's reviews, when the tuning values gained the grace of a wave's shadow and
   * the most spin; with those five left out it is the same value before, 0x67babce9189b0f90 (0104,
   * addendum). Recorded again for release 1.0, when the shipped wall damage came to begin at the
   * landing's limit, 60 e/s and not 80 (FX_R02.11); before, it was 0x4ba26170f03cd841.
   */
  static final long REFERENCE_AFTER_ONE_MINUTE = 0xf9ab8b174683ae9bL;

  private static long duel(LevelDef level, boolean classic, int steps) throws IOException {
    Simulation sim =
        Simulations.create(
            DuelLevelsTest.setup(
                level, classic ? DuelLevelsTest.classic() : BotWorlds.modern(), 2));
    Bot a = BotWorlds.bot("medium", 0);
    Bot b = BotWorlds.bot("medium", 1);
    for (int t = 0; t < steps; t++) {
      List<PlayerInput> inputs = List.of(a.decide(sim.view(), 0), b.decide(sim.view(), 1));
      sim.step(new TickInput(sim.tick(), inputs, List.of()), e -> {});
    }
    return sim.stateHash();
  }

  @Test
  @Krav({"FX_R04.03", "FX_R12.01"})
  void aMinuteOfABotDuelEndsInTheRecordedState() throws IOException {
    LevelDef level = DuelLevelsTest.level("levels/manringen.json");
    long sum = duel(level, false, 120 * 60);
    assertEquals(
        REFERENCE_AFTER_ONE_MINUTE,
        sum,
        "if the game was changed on purpose, record the new value: " + Long.toHexString(sum));
    assertEquals(sum, duel(level, false, 120 * 60), "and again");
  }

  @Test
  @Krav("FX_R09.10")
  void theRuleSetIsPartOfTheStateFromTheStart() throws IOException {
    LevelDef level = DuelLevelsTest.level("levels/grottan.json");
    assertNotEquals(duel(level, false, 0), duel(level, true, 0));
  }
}
