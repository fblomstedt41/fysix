package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.ai.api.Bots;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The game's bot flies the difficulty level chosen for its seat (FX_R12.04; the gate's requirements
 * audit of W8, round 3, N2): not only the recording's name for it.
 */
class BotLevelInTheGameTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  private static byte[] asset(String path) {
    try {
      return Files.readAllBytes(ASSETS.resolve(path));
    } catch (IOException e) {
      return null;
    }
  }

  /**
   * At each of the three levels, a duel of two bots that the setup names no one, and so neutral:
   * the controls the match takes from each, step for step for five seconds, are those of the duel
   * bot with all its kit at the level chosen ({@code Bots.duel}), flying the seat's class and
   * seeded by its slot as the game seeds it. A neutral named opponent flies as that bot
   * (PersonalityTest), so a bot made at any other level, or whose level is not passed on, flies
   * otherwise.
   */
  @Test
  @Krav("FX_R12.04")
  void eachBotOfAMatchFliesTheLevelChosenForItsSeat() {
    GameData data = GameData.read(BotLevelInTheGameTest::asset);
    SettingsDef settings = data.shippedSettings;
    Texts texts = Texts.read(BotLevelInTheGameTest::asset).get(Texts.DEFAULT);
    for (int chosen = 0; chosen < DuelSetup.BOT_LEVELS.size(); chosen++) {
      String level = DuelSetup.BOT_LEVELS.get(chosen);
      DuelSetup setup =
          new DuelSetup(
              data.levelNames("duel"), data.levelNames("race"), data.ruleNames(), data.ruleLives());
      setup.carry(data.classes);
      setup.tournamentMatch(
          0,
          0,
          new DuelSetup.Seat[] {DuelSetup.Seat.BOT, DuelSetup.Seat.BOT},
          new int[] {-1, -1},
          new String[] {null, null},
          chosen);
      GameMatch match =
          new GameMatch(
              data,
              setup,
              new InputMapper(settings),
              settings,
              "test",
              texts,
              Collections.nCopies(4, null));
      assertEquals(
          List.of(PersonalitiesDef.NEUTRAL, PersonalitiesDef.NEUTRAL),
          List.of(match.rivals.get(0).personality(), match.rivals.get(1).personality()));
      Bot[] expected = new Bot[2];
      for (int slot = 0; slot < 2; slot++) {
        expected[slot] =
            Bots.duel(
                data.bots, level, setup.shipOf(match.players.get(slot)), data.weapons(), slot);
      }
      List<TickInput> taken = new ArrayList<>();
      match.match.addInputListener(taken::add);
      for (int t = 0; t < 120 * 5; t++) {
        List<PlayerInput> wanted =
            List.of(
                expected[0].decide(match.match.view(), 0),
                expected[1].decide(match.match.view(), 1));
        match.match.step(e -> {});
        assertEquals(wanted, taken.get(t).players(), level + ", step " + t);
      }
    }
  }
}
