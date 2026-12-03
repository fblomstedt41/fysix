package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.format.api.CampaignDef;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A mission's star limits are shown to the player (spelprov P6, docs/adr/0078): in the setup, where
 * the player chooses the mission, and in the results, where the player is judged, with the time,
 * fuel and damage to the precision the limits have. Each screen is measured to fit its window as
 * {@link ScreenFit} measures.
 */
class StarLimitsTest {

  private static final String HEADING = "Stjärnornas gränser (högst):";

  /** The lines of the setup's side column from the star limits' heading on. */
  private static List<String> limits(MenuScreen menu) {
    List<String> side = menu.side();
    int at = side.indexOf(HEADING);
    assertTrue(at > 0, "the star limits have their heading beside the rows: " + side);
    assertEquals("", side.get(at - 1), "a line apart from the campaign's missions");
    return side.subList(at + 1, side.size());
  }

  @Test
  @Krav("FX_R13.06")
  void theSetupShowsTheLimitsOfEachStarOfTheMissionChosen() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    MissionMenusTest.toMissions(game);
    assertEquals("Provuppdraget", game.value("Uppdrag"));
    // The first star asks only for a win, and has no line.
    assertEquals(
        List.of("  **·  tid 300 s, skada 100", "  ***  tid 180 s, bränsle 90, skada 40"),
        limits(game.menu()));
    // They follow the mission chosen, a locked one too: its limits can be read before it opens.
    game.select("Uppdrag");
    game.press("Right");
    assertEquals("Provflygningen (låst)", game.value("Uppdrag"));
    assertEquals(
        List.of("  **·  tid 120 s, skada 50", "  ***  tid 60 s, bränsle 40, skada 10"),
        limits(game.menu()));
    for (int[] window : ScreenFit.WINDOWS) {
      MenuScreen menu = game.session.menu(window[0], window[1]);
      assertEquals(List.of(), ScreenFit.faults(menu, window[0], window[1]));
      assertEquals(2, limits(menu).size(), "in a window of " + window[0] + " by " + window[1]);
    }
  }

  /** A number as a limit is written: with the decimals it has, and none when it is whole. */
  private static String number(double value) {
    String text = String.format(Locale.ROOT, "%.3f", value).replaceAll("0+$", "");
    return text.endsWith(".") ? text.substring(0, text.length() - 1) : text;
  }

  /** How many decimals a limit is written with in its file. */
  private static int decimals(double value) {
    String text = number(value);
    return text.contains(".") ? text.length() - text.indexOf('.') - 1 : 0;
  }

  private static String number(double value, int decimals) {
    return String.format(Locale.ROOT, "%." + decimals + "f", value);
  }

  /**
   * The words a star's limits are written in, worked out apart from the game's own way: each
   * measure with the most decimals any of the mission's limits of it has.
   */
  private static String words(MissionDef.Star star, List<MissionDef.Star> all) {
    int seconds = all.stream().mapToInt(s -> decimals(s.seconds())).max().orElse(0);
    int fuel = all.stream().mapToInt(s -> decimals(s.fuel())).max().orElse(0);
    int damage = all.stream().mapToInt(s -> decimals(s.damage())).max().orElse(0);
    List<String> parts = new ArrayList<>();
    if (star.seconds() > 0) {
      parts.add("tid " + number(star.seconds(), seconds) + " s");
    }
    if (star.fuel() > 0) {
      parts.add("bränsle " + number(star.fuel(), fuel));
    }
    if (star.damage() > 0) {
      parts.add("skada " + number(star.damage(), damage));
    }
    return String.join(", ", parts);
  }

  @Test
  @Krav("FX_R13.06")
  void everyShippedMissionsLimitsStandWholeInTheSetupInBothWindows() {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            GameSessionTest.shipped(), InputMapperTest.shipped(), System.getLogger("test"));
    MissionMenusTest.toMissions(game);
    game.select("Uppdrag");
    CampaignDef campaign =
        Formats.readCampaign(
            new ByteArrayInputStream(
                GameSessionTest.shipped().get(GameSessionTest.SHIPPED_CAMPAIGN)),
            GameSessionTest.SHIPPED_CAMPAIGN);
    assertTrue(campaign.missions().size() >= 11, "the tutorial and ten missions");
    int withLimits = 0;
    for (CampaignDef.Entry entry : campaign.missions()) {
      MissionDef mission =
          Formats.readMission(
              new ByteArrayInputStream(ClientFixtures.asset(entry.mission())), entry.mission());
      List<String> expected = new ArrayList<>();
      for (int s = 0; s < mission.stars().size(); s++) {
        String words = words(mission.stars().get(s), mission.stars());
        if (!words.isEmpty()) {
          String marks = "*".repeat(s + 1) + "·".repeat(mission.stars().size() - s - 1);
          expected.add("  " + marks + "  " + words);
        }
      }
      withLimits += expected.isEmpty() ? 0 : 1;
      for (int[] window : ScreenFit.WINDOWS) {
        MenuScreen menu = game.session.menu(window[0], window[1]);
        String where = mission.name() + " in a window of " + window[0] + " by " + window[1];
        assertEquals(List.of(), ScreenFit.faults(menu, window[0], window[1]), where);
        // Each line whole: none is cut to fit, and none is left out for want of room. A mission
        // whose stars have no limit at all has no heading either.
        assertEquals(
            expected, expected.isEmpty() ? limitLinesOf(menu.side()) : limits(menu), where);
        assertTrue(
            menu.side().stream().anyMatch(line -> line.startsWith("> ")),
            "the mission chosen is still in the campaign's list: " + menu.side());
      }
      game.press("Right");
    }
    assertTrue(withLimits >= 10, "the shipped missions have limits to show: " + withLimits);
  }

  /** The lines of a side column from the limits' heading on, the heading too; none without one. */
  private static List<String> limitLinesOf(List<String> side) {
    int at = side.indexOf(HEADING);
    return at < 0 ? List.of() : side.subList(at, side.size());
  }

  /** A test mission, won by an event after a delay, with star limits given. */
  private static byte[] wonAfter(double seconds, List<MissionDef.Star> stars) {
    MissionDef won =
        Formats.readMission(
            new ByteArrayInputStream(MissionGameTest.wonAfterASecond()), "walk-won.json");
    List<MissionDef.Event> events = new ArrayList<>();
    for (MissionDef.Event event : won.events()) {
      events.add(
          event.id().equals("walk")
              ? new MissionDef.Event(
                  event.id(),
                  event.when(),
                  event.conditions(),
                  event.actions(),
                  event.repeat(),
                  seconds)
              : event);
    }
    assertTrue(
        won.events().stream().anyMatch(event -> event.id().equals("walk")),
        "the event that wins the mission is there");
    MissionDef changed =
        new MissionDef(
            won.formatVersion(),
            won.name(),
            won.level(),
            won.briefing(),
            won.start(),
            won.timeLimit(),
            won.counters(),
            won.flags(),
            won.timers(),
            won.texts(),
            won.goals(),
            events,
            stars,
            won.summaryWon(),
            won.summaryLost());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeMission(changed, out);
    return out.toByteArray();
  }

  /** Plays the first mission of a game to its results, the engine on for its first half second. */
  private static GameSessionTest.Game played(byte[] mission) {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of("missions/prov.json", mission),
            InputMapperTest.shipped(),
            System.getLogger("test"));
    MissionMenusTest.toMissions(game);
    game.select("Starta");
    game.press("Enter");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    game.session.input().keyDown("Up");
    for (int f = 0; f < 30; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    game.session.input().keyUp("Up");
    game.playUntilResults(10);
    return game;
  }

  private static String line(GameSessionTest.Game game, String start) {
    return game.menu().lines().stream().filter(l -> l.startsWith(start)).findFirst().orElse("");
  }

  @Test
  @Krav("FX_R13.06")
  void theResultsShowTheNextStarsLimitsAndTheMeasuresToTheLimitsPrecision() {
    // Two stars of three: the third asks for half a second and 3.5 of fuel, so the time and the
    // fuel are shown with a decimal, and the damage, whose limits are whole, without.
    GameSessionTest.Game game =
        played(
            wonAfter(
                1.25,
                List.of(
                    new MissionDef.Star(0, 0, 0),
                    new MissionDef.Star(60, 0, 100),
                    new MissionDef.Star(0.5, 3.5, 40))));
    assertEquals("Provuppdraget: uppdraget klart", game.menu().title());
    double fuel = game.session.view().mission().fuel();
    assertTrue(fuel > 0.1 && fuel < 60, "the engine burnt fuel on the way: " + fuel);
    String stars = line(game, "Stjärnor ");
    assertTrue(
        stars.matches("Stjärnor \\*\\*·   tid 1\\.3 s, bränsle \\d+\\.\\d, skada 0"),
        game.menu().lines().toString());
    // The fuel shown is the fuel burnt, rounded up to the tenth.
    String shown = stars.replaceAll(".*bränsle ([\\d.]+),.*", "$1");
    assertEquals(Math.ceil(fuel * 10 - 1e-9) / 10, Double.parseDouble(shown), 1e-9);
    List<String> lines = game.menu().lines();
    assertEquals(
        "För *** krävs högst: tid 0.5 s, bränsle 3.5, skada 40",
        lines.get(lines.indexOf(stars) + 1),
        "the limits of the star not earned, under the stars earned");
    for (int[] window : ScreenFit.WINDOWS) {
      MenuScreen results = game.session.menu(window[0], window[1]);
      assertEquals(List.of(), ScreenFit.faults(results, window[0], window[1]));
      assertTrue(results.lines().contains("För *** krävs högst: tid 0.5 s, bränsle 3.5, skada 40"));
    }
  }

  @Test
  @Krav("FX_R13.06")
  void aWinWithEveryStarHasNoNextStarAndOneWithNoStarIsShownTheFirstStarsLimits() {
    // Every star earned: nothing more to ask.
    GameSessionTest.Game all =
        played(wonAfter(0.5, List.of(new MissionDef.Star(0, 0, 0), new MissionDef.Star(60, 0, 0))));
    assertTrue(
        line(all, "Stjärnor ").startsWith("Stjärnor **   tid 1 s, "), "" + all.menu().lines());
    assertEquals("", line(all, "För "), all.menu().lines().toString());
    // Won a step past one second, against a limit of one second: the star is not earned, and the
    // time is not shown as the 1 s that would have earned it.
    GameSessionTest.Game one =
        played(wonAfter(1, List.of(new MissionDef.Star(0, 0, 0), new MissionDef.Star(1, 0, 20))));
    double seconds = one.session.view().mission().seconds();
    assertTrue(seconds > 1 && seconds < 1.02, "a step past the second: " + seconds);
    assertTrue(
        line(one, "Stjärnor ").startsWith("Stjärnor *·   tid 2 s, "), "" + one.menu().lines());
    assertEquals("För ** krävs högst: tid 1 s, skada 20", line(one, "För "));
    // No star earned, since the first has a limit of its own: that limit is the next star's.
    GameSessionTest.Game none =
        played(
            wonAfter(1.9, List.of(new MissionDef.Star(1, 0, 0), new MissionDef.Star(0.5, 0, 0))));
    assertEquals("Provuppdraget: uppdraget klart", none.menu().title());
    assertTrue(
        line(none, "Stjärnor ").startsWith("Stjärnor ··   tid 2.0 s, "), "" + none.menu().lines());
    assertEquals("För *· krävs högst: tid 1.0 s", line(none, "För "));
  }
}
