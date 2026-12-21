package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The duel levels that ship with the game (W3, and two more in W5). */
class DuelLevelsTest {

  /** Every shipped duel level; the long run of bot matches plays them all. */
  static final List<String> DUEL_LEVELS =
      List.of(
          "levels/tvillingarna.json",
          "levels/grottan.json",
          "levels/manringen.json",
          "levels/gruvan.json",
          "levels/bastionerna.json");

  /** The flight lab's own level names the duel but is not one of the game's. */
  private static final String FLIGHT_LAB = "levels/flyglabb.json";

  static LevelDef level(String path) throws IOException {
    try (InputStream in = Files.newInputStream(Path.of("..", "assets").resolve(path))) {
      return Formats.readLevel(in, path);
    }
  }

  static RuleSet classic() throws IOException {
    try (InputStream in =
        Files.newInputStream(Path.of("..", "assets", "data", "rules", "klassisk.json"))) {
      return Formats.readRules(in, "klassisk.json");
    }
  }

  static MatchSetup setup(LevelDef level, RuleSet rules, int players) {
    List<Pilot> pilots = new ArrayList<>();
    for (int i = 0; i < players; i++) {
      pilots.add(new Pilot(BotWorlds.fighter(), i, rules.lives()));
    }
    return new MatchSetup(level, BotWorlds.tuning(), rules, BotWorlds.weapons(), pilots, 0L);
  }

  @Test
  void theBotTestsAndTheLongRunCoverEveryShippedDuelLevel() throws IOException {
    // A duel level added to the game but not to this list would never meet the bots.
    List<String> shipped = new ArrayList<>();
    try (java.util.stream.Stream<Path> files = Files.list(Path.of("..", "assets", "levels"))) {
      for (Path file : files.sorted().toList()) {
        String path = "levels/" + file.getFileName();
        if (!path.equals(FLIGHT_LAB) && level(path).modes().contains(MatchSetup.DUEL)) {
          shipped.add(path);
        }
      }
    }
    assertEquals(shipped.stream().sorted().toList(), DUEL_LEVELS.stream().sorted().toList());
  }

  @Test
  @Krav({"FX_R09.01.01", "FX_R01.04"})
  void everyDuelLevelCanBePlayedByTwoToFourUnderBothRuleSets() throws IOException {
    assertEquals(5, DUEL_LEVELS.size(), "five duel levels");
    for (String path : DUEL_LEVELS) {
      LevelDef level = level(path);
      assertTrue(level.spawns().size() >= 4, path + " has room for four");
      for (RuleSet rules : List.of(BotWorlds.modern(), classic())) {
        for (int players = 2; players <= 4; players++) {
          assertEquals(
              List.of(),
              Simulations.check(setup(level, rules, players)),
              path + ", " + rules.id() + ", " + players + " players");
        }
      }
    }
  }

  @Test
  @Krav("FX_R12.13")
  void twoMediumBotsFinishADuelOnEveryLevel() throws IOException {
    for (String path : DUEL_LEVELS) {
      Simulation sim = Simulations.create(setup(level(path), BotWorlds.modern(), 2));
      Bot a = BotWorlds.bot("medium", 0);
      Bot b = BotWorlds.bot("medium", 1);
      for (int t = 0; t < 120 * 600 && !sim.view().match().over(); t++) {
        List<PlayerInput> inputs = List.of(a.decide(sim.view(), 0), b.decide(sim.view(), 1));
        sim.step(new TickInput(sim.tick(), inputs, List.of()), e -> {});
      }
      assertTrue(sim.view().match().over(), path + ": decided within ten minutes");
    }
  }

  @Test
  @Krav("FX_R12.13")
  void aBotOfEveryLevelFinishesAShipThatLandsAndSitsStillOnEveryLevel() throws IOException {
    // Player 1 does nothing: in the caves it falls to the floor and lands; elsewhere it drifts.
    for (String difficulty : BotWorlds.LEVELS) {
      for (String path : DUEL_LEVELS) {
        Simulation sim = Simulations.create(setup(level(path), BotWorlds.modern(), 2));
        Bot bot = BotWorlds.bot(difficulty, 1);
        for (int t = 0; t < 120 * 240 && !sim.view().match().over(); t++) {
          List<PlayerInput> inputs = List.of(PlayerInput.NONE, bot.decide(sim.view(), 1));
          sim.step(new TickInput(sim.tick(), inputs, List.of()), e -> {});
        }
        String where = difficulty + ", " + path;
        assertTrue(sim.view().match().over(), where + ": done within four minutes");
        assertEquals(1, sim.view().match().winner(), where);
      }
    }
  }
}
