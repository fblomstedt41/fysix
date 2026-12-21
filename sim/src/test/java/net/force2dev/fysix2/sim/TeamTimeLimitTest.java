package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Every team mode ends when its time is up (FX_R09.03). The duel, the race, the waves and the
 * mission have tests of their own: RespawnTest, RaceTest, ComputerShipTest and MissionGoalTest.
 */
class TeamTimeLimitTest {

  @Test
  @Krav("FX_R09.03")
  void everyTeamModeEndsWhenItsTimeIsUp() {
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .modes(
                LevelDef.MODE_BATTLE,
                LevelDef.MODE_FLAG,
                LevelDef.MODE_COLLECT,
                LevelDef.MODE_BALL,
                LevelDef.MODE_HOLD)
            .spawn(1000, 2000, 0)
            .spawn(3000, 2000, 180)
            .base("a", 500, 500, 100, 0)
            .base("b", 3500, 500, 100, 1)
            .base("alla", 2000, 500, 100, -1)
            .flag("fa", 500, 500, 6, 3, 0)
            .flag("fb", 3500, 500, 6, 3, 1)
            .ball("boll", 2000, 3000, 12, 40)
            .crystal("k", 2000, 1000, 5, 2)
            .holdZone("z", 2000, 3500, "", 0, 200)
            .build();
    for (String mode :
        List.of(
            MatchSetup.BATTLE,
            MatchSetup.FLAG,
            MatchSetup.COLLECT,
            MatchSetup.BALL,
            MatchSetup.HOLD)) {
      MatchSetup setup =
          TestWorlds.teamMatch(level, mode, TestWorlds.modernFor(3), TestWorlds.tuning(), 0, 0, 1);
      assertEquals(List.of(), Simulations.check(setup), mode);
      Simulation sim = Simulations.create(setup);
      List<PlayerInput> still = List.of(PlayerInput.NONE, PlayerInput.NONE);
      for (int t = 0; t < 3 * 120 - 1; t++) {
        sim.step(new TickInput(sim.tick(), still, List.of()), e -> {});
      }
      assertFalse(sim.view().match().over(), mode + " goes on until the time is up");
      sim.step(new TickInput(sim.tick(), still, List.of()), e -> {});
      assertTrue(sim.view().match().over(), mode + " is over when the time is up");
      assertEquals(-1, sim.view().match().winner(), mode + ": no points, a draw");
    }
  }
}
