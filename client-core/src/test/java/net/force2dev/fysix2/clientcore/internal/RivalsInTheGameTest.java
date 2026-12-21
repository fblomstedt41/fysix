package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The game's bots are the named opponents of their seats, and each is told the match's events, so
 * that it remembers who shot it down (FX_R12.09, docs/adr/0082).
 */
class RivalsInTheGameTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  private static byte[] asset(String path) {
    try {
      return Files.readAllBytes(ASSETS.resolve(path));
    } catch (IOException e) {
      return null;
    }
  }

  @Test
  @Krav("FX_R12.09")
  void eachBotOfAMatchIsItsSeatsNamedOpponentAndRemembersWhoShotItDown() {
    GameData data = GameData.read(RivalsInTheGameTest::asset);
    SettingsDef settings = data.shippedSettings;
    Texts texts = Texts.read(RivalsInTheGameTest::asset).get(Texts.DEFAULT);
    DuelSetup setup =
        new DuelSetup(
            data.levelNames("duel"), data.levelNames("race"), data.ruleNames(), data.ruleLives());
    setup.carry(data.classes);
    setup.nameBots(List.of("Ada", "Bruno", "Cleo", "Dag"), List.of("Ada", "Bruno", "Cleo", "Dag"));
    // Two bots, medium, on the first duel level.
    setup.tournamentMatch(
        0,
        0,
        new DuelSetup.Seat[] {DuelSetup.Seat.BOT, DuelSetup.Seat.BOT},
        new int[] {-1, -1},
        new String[] {null, null},
        1);
    GameMatch match =
        new GameMatch(
            data,
            setup,
            new InputMapper(settings),
            settings,
            "test",
            texts,
            java.util.Collections.nCopies(4, null));
    assertEquals(List.of("Ada", "Bruno"), match.botNames);
    assertEquals("Ada", match.rivals.get(0).name());
    assertEquals("Bruno", match.rivals.get(1).name());
    // Each flies with its named bot's traits, as the shipped data gives them.
    assertEquals(data.personalities.bot("Ada"), match.rivals.get(0).personality());
    assertEquals(data.personalities.bot("Bruno"), match.rivals.get(1).personality());
    SimEvent.Destroyed first = null;
    for (int f = 0; f < 60 * 180 && first == null; f++) {
      match.frame(1.0 / 60);
      for (SimEvent e : match.events) {
        if (first == null
            && e instanceof SimEvent.Destroyed d
            && d.by() >= 0
            && d.by() != d.slot()) {
          first = d;
        }
      }
    }
    assertTrue(first != null, "one bot shot the other down within three minutes");
    assertEquals(
        first.by(),
        match.rivals.get(first.slot()).shotDownBy(),
        "the bot shot down remembers who did it, from the match's own events");
    assertEquals(-1, match.rivals.get(first.by()).shotDownBy(), "the other was not shot down");
  }

  @Test
  @Krav("FX_R12.09")
  void theFreePlacesOfATeamModeAreNamedOpponentsTooEachNameOnceAndThenNumbered() {
    GameData data = GameData.read(RivalsInTheGameTest::asset);
    SettingsDef settings = data.shippedSettings;
    Texts texts = Texts.read(RivalsInTheGameTest::asset).get(Texts.DEFAULT);
    DuelSetup setup =
        new DuelSetup(
            data.levelNames("duel"), data.levelNames("race"), data.ruleNames(), data.ruleLives());
    setup.carry(data.classes);
    List<String> named = new java.util.ArrayList<>();
    for (var bot : data.personalities.bots()) {
      named.add(bot.name());
    }
    setup.nameBots(named, data.personalities.teamOrder());
    List<List<String>> team = new java.util.ArrayList<>();
    for (String mode : net.force2dev.fysix2.format.api.LevelDef.TEAM_MODES) {
      team.add(data.levelNames(mode));
    }
    setup.teamLevels(team, java.util.Collections.nCopies(team.size(), 0));
    // Strid, on a level of sixteen start points, with sixteen ships: two people, a bot in the
    // third seat, and thirteen free places.
    for (int i = 0; i < 12 && !"battle".equals(setup.modeName()); i++) {
      setup.change(0, 1);
    }
    for (int i = 0;
        i < 8 && data.levels.get(data.levelsFor("battle").get(setup.level)).spawns().size() < 16;
        i++) {
      setup.change(1, 1);
    }
    for (int i = 0; i < 20 && setup.players(16).size() < 16; i++) {
      setup.change(5, 1);
    }
    setup.seats[2] = DuelSetup.Seat.BOT;
    GameMatch match =
        new GameMatch(
            data,
            setup,
            new InputMapper(settings),
            settings,
            "test",
            texts,
            java.util.Collections.nCopies(4, null));
    assertEquals(16, match.players.size());
    // The seat's bot is Cleo, the third; the free places take the others in the data's team order
    // (docs/adr/0096), then the list again, each name with its number.
    List<String> bots =
        List.of(
            "Cleo",
            "Gry",
            "Frej",
            "Holger",
            "Ada",
            "Bruno",
            "Dag",
            "Esme",
            "Gry 2",
            "Frej 2",
            "Holger 2",
            "Ada 2",
            "Bruno 2",
            "Dag 2");
    assertEquals(bots, match.botNames.subList(2, 16));
    assertEquals(bots, match.names.subList(2, 16), "named in the results' rows");
    assertEquals(14, match.rivals.size(), "each of the fourteen a named opponent");
    for (int k = 0; k < bots.size(); k++) {
      assertEquals(bots.get(k), match.rivals.get(k).name());
    }
    // A second name flies with the first one's personality: each rival is made with the traits
    // of the named bot whose name it bears, "Holger 2" with Holger's.
    assertEquals("Holger 2", setup.botNameOf(match.players.get(12)));
    assertEquals("Holger", setup.botPersonalityOf(match.players.get(12)));
    assertEquals("Gry", setup.botPersonalityOf(match.players.get(3)));
    for (int k = 0; k < bots.size(); k++) {
      PersonalitiesDef.Personality first =
          data.personalities.bot(bots.get(k).replaceFirst(" \\d+$", ""));
      assertEquals(
          new PersonalitiesDef.Personality(bots.get(k), first.aggression(), first.caution()),
          match.rivals.get(k).personality(),
          bots.get(k) + " flies with " + first.name() + "'s traits");
    }
    // Each is told the match's events, a free place's bot too.
    for (int f = 0; f < 60 * 60; f++) {
      match.frame(1.0 / 60);
    }
    boolean remembers = false;
    for (int k = 1; k < match.rivals.size(); k++) {
      remembers |= match.rivals.get(k).shotDownBy() >= 0;
    }
    assertTrue(remembers, "a free place's bot remembers who shot it down within a minute");
  }
}
