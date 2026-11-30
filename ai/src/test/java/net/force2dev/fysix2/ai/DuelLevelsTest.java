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
import net.force2dev.fysix2.ai.api.Bots;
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

/** The duel levels that ship with the game (W3). */
class DuelLevelsTest {

  static final List<String> DUEL_LEVELS =
      List.of("levels/tvillingarna.json", "levels/grottan.json", "levels/manringen.json");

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
    return new MatchSetup(
        level, BotWorlds.tuning(), rules, List.of(BotWorlds.cannon()), pilots, 0L);
  }

  @Test
  @Krav({"FX_R09.01.01", "FX_R01.04"})
  void everyDuelLevelCanBePlayedByTwoToFourUnderBothRuleSets() throws IOException {
    assertEquals(3, DUEL_LEVELS.size(), "at least three duel levels");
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
  void twoSimpleBotsFinishADuelOnEveryLevel() throws IOException {
    for (String path : DUEL_LEVELS) {
      Simulation sim = Simulations.create(setup(level(path), BotWorlds.modern(), 2));
      Bot a = Bots.simple(600);
      Bot b = Bots.simple(600);
      for (int t = 0; t < 120 * 600 && !sim.view().match().over(); t++) {
        List<PlayerInput> inputs = List.of(a.decide(sim.view(), 0), b.decide(sim.view(), 1));
        sim.step(new TickInput(sim.tick(), inputs, List.of()), e -> {});
      }
      assertTrue(sim.view().match().over(), path + ": decided within ten minutes");
    }
  }

  @Test
  @Krav("FX_R12.13")
  void theBotFinishesAShipThatLandsAndSitsStillOnEveryLevel() throws IOException {
    // Player 1 does nothing: in the cave it falls to the floor and lands; elsewhere it drifts.
    for (String path : DUEL_LEVELS) {
      Simulation sim = Simulations.create(setup(level(path), BotWorlds.modern(), 2));
      Bot bot = Bots.simple(600);
      for (int t = 0; t < 120 * 240 && !sim.view().match().over(); t++) {
        List<PlayerInput> inputs = List.of(PlayerInput.NONE, bot.decide(sim.view(), 1));
        sim.step(new TickInput(sim.tick(), inputs, List.of()), e -> {});
      }
      assertTrue(sim.view().match().over(), path + ": done within four minutes");
      assertEquals(1, sim.view().match().winner(), path);
    }
  }
}
