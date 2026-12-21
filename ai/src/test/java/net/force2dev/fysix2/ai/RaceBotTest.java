package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.ai.api.Bots;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** W5's proof that every shipped race level can be finished: a racing bot finishes each one. */
class RaceBotTest {

  private static final int MOST_SECONDS = 180;

  @Test
  @Krav("FX_R09.01.02")
  void aRacingBotFinishesEveryShippedRaceLevel() throws IOException {
    List<String> races = new ArrayList<>();
    try (Stream<Path> files = Files.list(Path.of("..", "assets", "levels"))) {
      for (Path file : files.sorted().toList()) {
        String path = "levels/" + file.getFileName();
        if (DuelLevelsTest.level(path).modes().contains(MatchSetup.RACE)) {
          races.add(path);
        }
      }
    }
    assertFalse(races.isEmpty(), "at least one race level ships");
    for (String path : races) {
      LevelDef level = DuelLevelsTest.level(path);
      Simulation sim =
          Simulations.create(
              new MatchSetup(
                  level,
                  BotWorlds.tuning(),
                  BotWorlds.modern(),
                  BotWorlds.weapons(),
                  List.of(new Pilot(BotWorlds.fighter(), 0, 3)),
                  0L,
                  MatchSetup.RACE));
      Bot bot = Bots.racer();
      for (int t = 0; t < MOST_SECONDS * 120 && !sim.view().match().over(); t++) {
        sim.step(new TickInput(sim.tick(), List.of(bot.decide(sim.view(), 0)), List.of()), e -> {});
      }
      assertTrue(
          sim.view().race(0).finished(),
          path
              + ": not finished in "
              + MOST_SECONDS
              + " s; next gate "
              + sim.view().race(0).nextGate()
              + " at "
              + sim.view().ship(0));
    }
  }
}
