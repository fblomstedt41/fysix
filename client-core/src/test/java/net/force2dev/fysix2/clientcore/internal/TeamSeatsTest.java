package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The bots of a team mode's free places are dealt to the two teams by the named opponents' team
 * order (docs/adr/0096), so that a person with bots does not always face the same bots.
 */
class TeamSeatsTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  private static byte[] asset(String path) {
    try {
      return Files.readAllBytes(ASSETS.resolve(path));
    } catch (IOException e) {
      return null;
    }
  }

  @Test
  @Krav("FX_R09.09")
  void onePersonInStridGetsTheTeamOrdersBotsDealtToBothTeams() {
    GameData data = GameData.read(TeamSeatsTest::asset);
    DuelSetup setup =
        new DuelSetup(
            data.levelNames("duel"), data.levelNames("race"), data.ruleNames(), data.ruleLives());
    List<String> names = new ArrayList<>();
    for (var bot : data.personalities.bots()) {
      names.add(bot.name());
    }
    setup.nameBots(names, data.personalities.teamOrder());
    List<List<String>> team = new ArrayList<>();
    for (String mode : LevelDef.TEAM_MODES) {
      team.add(data.levelNames(mode));
    }
    setup.teamLevels(team, java.util.Collections.nCopies(team.size(), 0));
    for (int i = 0; i < 12 && !"battle".equals(setup.modeName()); i++) {
      setup.change(0, 1);
    }
    // One person, in the first seat; the other seats empty.
    setup.seats[1] = DuelSetup.Seat.NONE;
    // Two against two: the shipped team order's first bot faces the person, the second is the
    // person's teammate, the third the first one's (before docs/adr/0096: Ada and Cleo against
    // the person and Bruno, in every match).
    assertEquals(
        List.of(List.of("person", "Frej"), List.of("Gry", "Holger")), teams(setup, 4), "4 ships");
    for (int i = 0; i < 20 && setup.players(16).size() < 8; i++) {
      setup.change(5, 1);
    }
    // Four against four: the next four alternate in the same way, and Cleo, last, sits out.
    assertEquals(
        List.of(List.of("person", "Frej", "Ada", "Dag"), List.of("Gry", "Holger", "Bruno", "Esme")),
        teams(setup, 8),
        "8 ships");
  }

  /** Who flies for each of the two teams, by place: "person", or the bot's personality. */
  private static List<List<String>> teams(DuelSetup setup, int ships) {
    List<Integer> players = setup.players(16);
    assertEquals(ships, players.size());
    List<List<String>> teams = List.of(new ArrayList<>(), new ArrayList<>());
    for (int k = 0; k < players.size(); k++) {
      String who = setup.botPersonalityOf(players.get(k));
      teams.get(setup.teamOf(k)).add(who == null ? "person" : who);
    }
    return teams;
  }
}
