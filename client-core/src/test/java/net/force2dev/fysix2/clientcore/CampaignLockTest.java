package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.CampaignKit.Entry;
import net.force2dev.fysix2.format.api.ProgressDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The campaign's lock over every way into a mission and every kind of player (FX_R10.11,
 * docs/adr/0070, the third audit). The ways: the setup's start row, the results' rows Nästa
 * uppdrag, Flyg igen and Försök igen, and the pause menu's Börja om uppdraget. The players: one
 * seated with a profile, the player without one, and a second profile. The campaign is {@link
 * CampaignKit}'s five missions: two open from the start, one opened by one other, one by two, and
 * one more by the second.
 *
 * <p>On each way the board is followed too (FX_R10.07): the briefing where the way shows one, the
 * texts and the summary of the mission flown.
 */
class CampaignLockTest {

  /** How a mission stands in the setup for the player seated. */
  private record Standing(boolean open, String told) {

    /** Open and not won. */
    static final Standing OPEN = new Standing(true, "···");

    /** Open and won with the two stars a flight of four and a half seconds earns. */
    static final Standing WON = new Standing(true, "**·");

    /** Shut until the missions named are won. */
    static Standing shut(String... missing) {
      return new Standing(false, "låst: vinn först " + String.join(", ", missing));
    }
  }

  /** The campaign as a player who has won nothing meets it. */
  private static Map<Entry, Standing> untouched() {
    Map<Entry, Standing> campaign = new LinkedHashMap<>();
    campaign.put(CampaignKit.FORSTA, Standing.OPEN);
    campaign.put(CampaignKit.ANDRA, Standing.shut("Första"));
    campaign.put(CampaignKit.TREDJE, Standing.shut("Första", "Andra"));
    campaign.put(CampaignKit.FRIA, Standing.OPEN);
    campaign.put(CampaignKit.SISTA, Standing.shut("Andra"));
    return campaign;
  }

  private static Map<Entry, Standing> with(
      Map<Entry, Standing> campaign, Entry mission, Standing standing) {
    Map<Entry, Standing> changed = new LinkedHashMap<>(campaign);
    changed.put(mission, standing);
    return changed;
  }

  /**
   * The setup's whole picture of the campaign for the player seated: the missions in the campaign's
   * order in the mission's row and in the list beside it, each open, won or shut with the missions
   * still to win; and for each, whether the start row lets it be started.
   */
  private static void assertTheSetupShows(
      GameSessionTest.Game game, String player, Map<Entry, Standing> campaign) {
    assertEquals("Uppdrag", game.menu().title());
    List<Entry> order = new ArrayList<>(campaign.keySet());
    assertEquals(CampaignKit.MISSIONS, order);
    // The mission's row goes through the campaign in its order, from the first.
    game.select("Uppdrag");
    for (int i = 0; i < order.size() && !game.value("Uppdrag").startsWith("Första"); i++) {
      game.press("Right");
    }
    for (int m = 0; m < order.size(); m++) {
      Entry mission = order.get(m);
      Standing standing = campaign.get(mission);
      String who = "for " + (player.isEmpty() ? "the player without a profile" : player) + ", ";
      String row =
          !standing.open()
              ? mission.name() + " (låst)"
              : standing.equals(Standing.WON) ? mission.name() + "  **·" : mission.name();
      assertEquals(row, game.value("Uppdrag"), who + "the mission's row, " + (m + 1) + " of 5");
      // The list beside the rows: the campaign's missions in order, the chosen one marked.
      List<String> list = new ArrayList<>();
      list.add("Kampanjen Fem uppdrag");
      for (int o = 0; o < order.size(); o++) {
        list.add(
            (o == m ? "> " : "  ")
                + (o + 1)
                + ". "
                + order.get(o).name()
                + "  "
                + campaign.get(order.get(o)).told());
      }
      assertEquals(list, game.menu().side().subList(0, list.size()), who + mission.name());
      // The start row: open to start, or shut and passed by.
      assertEquals(standing.open(), CampaignKit.row(game, "Starta").enabled(), who + row);
      assertEquals(standing.open() ? "" : "låst", CampaignKit.row(game, "Starta").value());
      if (!standing.open()) {
        for (int i = 0; i < game.menu().rows().size(); i++) {
          game.press("Down");
          assertNotEquals("Starta", game.selected(), who + "the start row is passed by");
        }
        assertEquals("Uppdrag", game.menu().title(), who + "still the setup, and no briefing");
        game.select("Uppdrag");
      }
      game.press("Right");
    }
    assertTrue(game.value("Uppdrag").startsWith("Första"), "after the last comes the first");
  }

  private static List<ProgressDef.Entry> and(
      List<ProgressDef.Entry> before, String player, Entry mission) {
    List<ProgressDef.Entry> after = new ArrayList<>(before);
    after.add(new ProgressDef.Entry(player, mission.file(), 2));
    return after;
  }

  /** The mission the latest recording is of: the one that was flown. */
  private static void assertFlown(GameSessionTest.Game game, Entry mission) {
    String setup = game.recordings.get(game.recordings.size() - 1).header().setup();
    assertTrue(setup.startsWith("mission " + mission.file() + " "), "the mission flown: " + setup);
  }

  /**
   * One player's way through the campaign from nothing won, by each of the five ways into a
   * mission. At each step the lock is the player's own: what the setup shows and lets start, what
   * the results offer, and what is kept in the player's files.
   *
   * @param winsTheThird whether the player goes on to win Tredje at the end, from the setup
   */
  private static void walk(
      GameSessionTest.Game game,
      AudioTest.Recorder port,
      MemoryHome home,
      String player,
      boolean winsTheThird) {
    List<ProgressDef.Entry> kept = CampaignKit.saved(home);
    CampaignKit.toMissions(game);
    CampaignKit.seat(game, player);
    assertTheSetupShows(game, player, untouched());

    // 1. The setup's start row: Första, through its briefing, and won.
    CampaignKit.choose(game, CampaignKit.FORSTA);
    CampaignKit.difficulty(game, true);
    game.select("Starta");
    port.calls.clear();
    game.press("Enter");
    CampaignKit.throughTheBriefing(game, port, CampaignKit.FORSTA);
    CampaignKit.flyToTheResults(game, port, CampaignKit.FORSTA, true);
    assertFlown(game, CampaignKit.FORSTA);
    // The win opens Andra and is kept. Tredje waits for Andra; Fria is not Första's to open.
    assertEquals(
        List.of("Nästa uppdrag: Andra", "Flyg igen", "Till menyn"), CampaignKit.rows(game));
    kept = and(kept, player, CampaignKit.FORSTA);
    assertEquals(kept, CampaignKit.saved(home));

    // 2. The results' Flyg igen: the same mission anew, without its briefing.
    game.select("Flyg igen");
    port.calls.clear();
    game.press("Enter");
    CampaignKit.assertTheMissionIsOn(game);
    CampaignKit.flyToTheResults(game, port, CampaignKit.FORSTA, true);
    assertFlown(game, CampaignKit.FORSTA);
    assertEquals(
        List.of("Nästa uppdrag: Andra", "Flyg igen", "Till menyn"), CampaignKit.rows(game));
    assertEquals(kept, CampaignKit.saved(home), "a second win of the same stars adds nothing");

    // 3. The results' Nästa uppdrag: Andra, through its own briefing.
    game.select("Nästa uppdrag");
    port.calls.clear();
    game.press("Enter");
    CampaignKit.throughTheBriefing(game, port, CampaignKit.ANDRA);

    // 4. The pause menu's Börja om uppdraget, a second in: Andra anew, without its briefing.
    for (int f = 0; f < 60; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    game.press("Escape");
    assertEquals(
        List.of("Fortsätt", "Börja om uppdraget", "Avbryt matchen"), CampaignKit.rows(game));
    game.select("Börja om uppdraget");
    port.calls.clear();
    game.press("Enter");
    CampaignKit.assertTheMissionIsOn(game);
    assertFlown(game, CampaignKit.ANDRA);
    CampaignKit.flyToTheResults(game, port, CampaignKit.ANDRA, true);
    assertFlown(game, CampaignKit.ANDRA);
    // Andra won with Första opens Tredje, and alone it opens Sista: both offered, in the
    // campaign's order.
    assertEquals(
        List.of("Nästa uppdrag: Tredje", "Nästa uppdrag: Sista", "Flyg igen", "Till menyn"),
        CampaignKit.rows(game));
    kept = and(kept, player, CampaignKit.ANDRA);
    assertEquals(kept, CampaignKit.saved(home));

    // On to Tredje by the results; back from its briefing is the setup, with Tredje chosen.
    game.selectNth("Nästa uppdrag", 1);
    port.calls.clear();
    game.press("Enter");
    assertEquals("Genomgång: Tredje", game.menu().title());
    CampaignKit.assertTypedOut(
        game,
        port,
        () -> CampaignKit.briefingBoard(game),
        CampaignKit.TREDJE.briefing(),
        "the briefing");
    game.press("Escape");
    assertEquals("Uppdrag", game.menu().title());
    assertEquals("Tredje", game.value("Uppdrag"));
    Map<Entry, Standing> now =
        with(
            with(
                with(
                    with(untouched(), CampaignKit.FORSTA, Standing.WON),
                    CampaignKit.ANDRA,
                    Standing.WON),
                CampaignKit.TREDJE,
                Standing.OPEN),
            CampaignKit.SISTA,
            Standing.OPEN);
    assertTheSetupShows(game, player, now);

    // The setup's start row again, for a mission that is not the first: Tredje, and lost.
    CampaignKit.choose(game, CampaignKit.TREDJE);
    CampaignKit.difficulty(game, false);
    game.select("Starta");
    port.calls.clear();
    game.press("Enter");
    CampaignKit.throughTheBriefing(game, port, CampaignKit.TREDJE);
    CampaignKit.flyToTheResults(game, port, CampaignKit.TREDJE, false);
    assertFlown(game, CampaignKit.TREDJE);
    assertEquals(List.of("Försök igen", "Till menyn"), CampaignKit.rows(game));
    assertEquals(kept, CampaignKit.saved(home), "a loss is not kept");

    // 5. The results' Försök igen: Tredje anew, without its briefing, and lost again.
    game.select("Försök igen");
    port.calls.clear();
    game.press("Enter");
    CampaignKit.assertTheMissionIsOn(game);
    CampaignKit.flyToTheResults(game, port, CampaignKit.TREDJE, false);
    assertFlown(game, CampaignKit.TREDJE);
    assertEquals(List.of("Försök igen", "Till menyn"), CampaignKit.rows(game));
    assertEquals(kept, CampaignKit.saved(home));
    game.select("Till menyn");
    game.press("Enter");
    CampaignKit.toMissions(game);
    assertTheSetupShows(game, player, now);

    if (winsTheThird) {
      // The last mission of its branch: its win opens nothing more.
      CampaignKit.choose(game, CampaignKit.TREDJE);
      CampaignKit.difficulty(game, true);
      game.select("Starta");
      port.calls.clear();
      game.press("Enter");
      CampaignKit.throughTheBriefing(game, port, CampaignKit.TREDJE);
      CampaignKit.flyToTheResults(game, port, CampaignKit.TREDJE, true);
      assertEquals(List.of("Flyg igen", "Till menyn"), CampaignKit.rows(game));
      kept = and(kept, player, CampaignKit.TREDJE);
      assertEquals(kept, CampaignKit.saved(home));
      game.select("Till menyn");
      game.press("Enter");
      CampaignKit.toMissions(game);
      assertTheSetupShows(game, player, with(now, CampaignKit.TREDJE, Standing.WON));
    }
    CampaignKit.difficulty(game, true);
    game.press("Escape");
    assertEquals("Fysix 2", game.menu().title());
  }

  @Test
  @Krav({"FX_R10.11", "FX_R10.07"})
  void onEveryWayIntoAMissionTheLockIsThatOfThePlayerSeatedAndTheWinsAreKeptForThatPlayer() {
    MemoryHome home = new MemoryHome();
    CampaignKit.profiles(home, "Anna", "Bo");
    AudioTest.Recorder port = new AudioTest.Recorder();
    GameSessionTest.Game game = CampaignKit.game(home, port);
    assertFalse(home.files.containsKey("framsteg.json"), "nothing is won at the start");

    // Anna, seated with her profile, wins all three of the chain. The player without a profile
    // then meets the campaign as shut as Anna did, and stops with Tredje open and not won.
    walk(game, port, home, "Anna", true);
    walk(game, port, home, "", false);

    Map<Entry, Standing> anna = new LinkedHashMap<>();
    anna.put(CampaignKit.FORSTA, Standing.WON);
    anna.put(CampaignKit.ANDRA, Standing.WON);
    anna.put(CampaignKit.TREDJE, Standing.WON);
    anna.put(CampaignKit.FRIA, Standing.OPEN);
    anna.put(CampaignKit.SISTA, Standing.OPEN);
    Map<Entry, Standing> guest = with(anna, CampaignKit.TREDJE, Standing.OPEN);
    List<ProgressDef.Entry> kept =
        List.of(
            new ProgressDef.Entry("Anna", CampaignKit.FORSTA.file(), 2),
            new ProgressDef.Entry("Anna", CampaignKit.ANDRA.file(), 2),
            new ProgressDef.Entry("Anna", CampaignKit.TREDJE.file(), 2),
            new ProgressDef.Entry("", CampaignKit.FORSTA.file(), 2),
            new ProgressDef.Entry("", CampaignKit.ANDRA.file(), 2));
    assertEquals(kept, CampaignKit.saved(home));

    // The progress is saved: the next start of the game reads each player's own from the files.
    AudioTest.Recorder nextPort = new AudioTest.Recorder();
    GameSessionTest.Game next = CampaignKit.game(home, nextPort);
    CampaignKit.toMissions(next);
    CampaignKit.seat(next, "Anna");
    assertTheSetupShows(next, "Anna", anna);
    CampaignKit.seat(next, "");
    assertTheSetupShows(next, "", guest);
    CampaignKit.seat(next, "Bo");
    assertTheSetupShows(next, "Bo", untouched());
    next.press("Escape");

    // Bo, a second profile, in the game started anew: as shut for him as for the first two,
    // whatever they have won, and his wins are his.
    walk(next, nextPort, home, "Bo", false);
    List<ProgressDef.Entry> all = new ArrayList<>(kept);
    all.add(new ProgressDef.Entry("Bo", CampaignKit.FORSTA.file(), 2));
    all.add(new ProgressDef.Entry("Bo", CampaignKit.ANDRA.file(), 2));
    assertEquals(all, CampaignKit.saved(home));
    CampaignKit.toMissions(next);
    CampaignKit.seat(next, "Anna");
    assertTheSetupShows(next, "Anna", anna);
    CampaignKit.seat(next, "");
    assertTheSetupShows(next, "", guest);
  }
}
