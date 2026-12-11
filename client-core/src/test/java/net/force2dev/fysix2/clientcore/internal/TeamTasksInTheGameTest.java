package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.sim.api.ZoneStatus;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The game tells its bots the personality of every slot's bot, so that a team's bots share the
 * tasks of Håll zonen by personality and not by slot (docs/adr/0109).
 */
class TeamTasksInTheGameTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  private static byte[] asset(String path) {
    try {
      return Files.readAllBytes(ASSETS.resolve(path));
    } catch (IOException e) {
      return null;
    }
  }

  @Test
  @Krav({"FX_R09.09", "FX_R12.09"})
  void inHoldTheZoneTheGamesBoldestBotOfATeamHoldsWhateverItsSeat() {
    GameData data = GameData.read(TeamTasksInTheGameTest::asset);
    SettingsDef settings = data.shippedSettings;
    Texts texts = Texts.read(TeamTasksInTheGameTest::asset).get(Texts.DEFAULT);
    DuelSetup setup =
        new DuelSetup(
            data.levelNames("duel"), data.levelNames("race"), data.ruleNames(), data.ruleLives());
    setup.carry(data.classes);
    List<String> named = new ArrayList<>();
    for (var bot : data.personalities.bots()) {
      named.add(bot.name());
    }
    setup.nameBots(named, data.personalities.teamOrder());
    List<List<String>> team = new ArrayList<>();
    for (String mode : LevelDef.TEAM_MODES) {
      team.add(data.levelNames(mode));
    }
    setup.teamLevels(team, java.util.Collections.nCopies(team.size(), 0));
    for (int i = 0; i < 12 && !"hold".equals(setup.modeName()); i++) {
      setup.change(0, 1);
    }
    for (int i = 0;
        i < 8
            && !"Månkarusellen"
                .equals(data.levels.get(data.levelsFor("hold").get(setup.level)).name());
        i++) {
      setup.change(1, 1);
    }
    // Four bots in the four seats, two against two: Ada and Cleo for one team, Bruno and Dag for
    // the other, alternating by place. Bruno is first by place of his team and Dag the bolder (the
    // less cautious, 0.5 against 0.6): Dag holds and Bruno goes to contest the zone that Ada, the
    // boldest of the other team, holds; Cleo, the more cautious there, contests Dag's.
    for (int seat = 0; seat < 4; seat++) {
      setup.seats[seat] = DuelSetup.Seat.BOT;
    }
    GameMatch match =
        new GameMatch(
            data,
            setup,
            new InputMapper(settings),
            settings,
            "test",
            texts,
            java.util.Collections.nCopies(4, null));
    assertEquals("Månkarusellen", match.level.name());
    assertEquals(List.of("Ada", "Bruno", "Cleo", "Dag"), match.botNames);
    List<Map<String, Integer>> ticks = new ArrayList<>();
    for (int i = 0; i < 4; i++) {
      ticks.add(new LinkedHashMap<>());
    }
    // Forty-five seconds of play.
    for (int f = 0; f < 60 * 45; f++) {
      match.frame(1.0 / 60);
      WorldView view = match.view();
      for (int i = 0; i < 4 && view.tick() >= 120; i++) {
        if (view.status(i).destroyed()) {
          continue;
        }
        ShipState ship = view.ship(i);
        for (ZoneStatus zone : view.teams().zones()) {
          double d = StrictMath.hypot(ship.x() - zone.x(), ship.y() - zone.y());
          if (d >= zone.inner() && d <= zone.outer()) {
            ticks.get(i).merge(zone.id(), 1, Integer::sum);
          }
        }
      }
    }
    List<String> most = new ArrayList<>();
    for (Map<String, Integer> slot : ticks) {
      String best = "none";
      int bestTicks = 0;
      for (Map.Entry<String, Integer> e : slot.entrySet()) {
        if (e.getValue() > bestTicks) {
          bestTicks = e.getValue();
          best = e.getKey();
        }
      }
      most.add(best);
    }
    String where = "Ada, Bruno, Cleo, Dag mostly in " + most;
    assertEquals(most.get(0), most.get(1), "Bruno contests the zone Ada holds: " + where);
    assertEquals(most.get(3), most.get(2), "Cleo contests the zone Dag holds: " + where);
    assertTrue(!most.get(0).equals(most.get(3)), "the two holders keep apart: " + where);
  }
}
