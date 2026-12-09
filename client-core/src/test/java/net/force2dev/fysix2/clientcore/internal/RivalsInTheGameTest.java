package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.InputMapper;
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
    setup.nameBots(List.of("Ada", "Bruno", "Cleo", "Dag"));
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
}
