package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.internal.DuelRecording;
import net.force2dev.fysix2.session.api.Replay;
import net.force2dev.fysix2.session.api.ReplayException;
import net.force2dev.fysix2.session.api.ReplayHeader;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The team modes in the game (docs/adr/0081): chosen in the setup with their limit of points,
 * length, ships and teams; the places the seats leave free flown by bots (FX_R09.09); played with
 * the points, the time and what a ship carries on the display; ended with the points in the
 * results; and recorded, so that they play back.
 */
class TeamGameTest {

  /** Goes to the mode in the setup by name, to the right. */
  private static void mode(GameSessionTest.Game game, String name) {
    game.select("Läge");
    for (int i = 0; i < 12 && !name.equals(game.value("Läge")); i++) {
      game.press("Right");
    }
    assertEquals(name, game.value("Läge"));
  }

  @Test
  @Krav({"FX_R09.09", "FX_R09.01.06", "FX_R16.04", "FX_R16.01"})
  void aFlagMatchOfOnePersonFillsTheFreePlacesWithBotsShowsThePointsAndPlaysBack() {
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), null, System.getLogger("test"), new MemoryHome());
    game.press("Enter");
    mode(game, "Erövra flaggan");
    assertEquals("Dubbelstjärnan", game.value("Bana"), "the first shipped level of the mode");
    assertEquals("två lag", game.value("Lag"), "always two teams");
    game.select("Tid");
    game.press("Left");
    assertEquals("2 min", game.value("Tid"));
    game.select("Skepp");
    assertEquals("4", game.value("Skepp"));
    game.press("Right");
    game.press("Right");
    assertEquals("6", game.value("Skepp"));
    // One person; the second seat left empty: five bots fill the places.
    game.selectNth("Spelare 2", 1);
    game.press("Left");
    assertEquals("ingen", game.value("Spelare 2"));
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    assertEquals(6, game.session.view().shipCount(), "six ships: the person's and five bots");
    assertEquals(0, game.session.view().status(0).team());
    assertEquals(1, game.session.view().status(1).team());
    assertEquals(0, game.session.view().status(2).team());
    List<String> shown = new ArrayList<>();
    int boxed = 0;
    // Each free place's ship is flown: it uses its engine, turns and fires.
    boolean[] thrust = new boolean[6];
    boolean[] turned = new boolean[6];
    boolean[] fired = new boolean[6];
    for (int f = 0; f < 60 * 130 && game.menu() == null; f++) {
      game.session.frame(GameSessionTest.FRAME);
      if (game.session.matchVisible()) {
        var view = game.session.view();
        for (int slot = 1; slot < 6; slot++) {
          thrust[slot] |= view.ship(slot).thrust() > 0;
          turned[slot] |= view.ship(slot).turnRate() != 0;
        }
        for (int s = 0; s < view.shotCount(); s++) {
          int owner = view.shot(s).owner();
          if (owner >= 0 && owner < 6) {
            fired[owner] = true;
          }
        }
      }
      if (f % 60 == 0) {
        for (GamePane pane : game.session.panes(1280, 720)) {
          assertEquals(1, pane.hud().size(), "a block for the one person, none for the bots");
          for (HudBlock block : pane.hud()) {
            shown.addAll(block.lines());
          }
          if (game.session.matchVisible()) {
            // The teams' points and the time, once each in the goal box the player reads, as the
            // match has them (docs/adr/0130; the requirements auditor's round 5, B1).
            List<Integer> points = game.session.view().teams().scores();
            List<String> box = DrawnDisplay.box(pane);
            String score = "Röda " + points.get(0) + " - Blå " + points.get(1);
            assertEquals(1, box.stream().filter(score::equals).count(), score + " in " + box);
            assertEquals(
                1,
                box.stream().filter(r -> r.matches("\\d+ s kvar, först till 3")).count(),
                "the time in " + box);
            // The time is the match's, to the whole second (the requirements auditor's F10).
            MissionGameTest.assertTimeLeft(game, box, "(\\d+) s kvar, först till 3");
            boxed++;
          }
        }
      }
    }
    for (int slot = 1; slot < 6; slot++) {
      assertTrue(thrust[slot] && turned[slot] && fired[slot], "free place " + slot + " was flown");
    }
    assertTrue(boxed > 60, "the goal box read through the match: " + boxed);
    assertTrue(shown.stream().anyMatch(l -> l.startsWith("Röda ")), "the points: " + shown);
    assertTrue(shown.stream().anyMatch(l -> l.contains(" s kvar, först till 3")), shown.toString());
    assertTrue(shown.contains("Er flagga står hemma"), shown.toString());
    String title = game.menu().title();
    assertTrue(
        title.startsWith("Oavgjort") || title.contains("laget vann"), "the results: " + title);
    assertTrue(title.matches(".* \\d+ - \\d+"), "with the points: " + title);
    Replay recorded = game.recordings.get(0);
    assertTrue(recorded.header().setup().startsWith("flag/3/120 "), recorded.header().setup());
    assertEquals(
        recorded.endHash(),
        DuelRecording.play(GameSessionTest.data(Map.of()), "test-build", recorded),
        "it plays back");
  }

  /** The limits of points the setup offers each team mode, its default first (docs/adr/0094). */
  private static final Map<String, List<String>> LIMITS = new java.util.LinkedHashMap<>();

  static {
    List<String> fewPoints =
        List.of("först till 3 poäng", "först till 5 poäng", "först till 10 poäng", "flest poäng");
    LIMITS.put("Strid", fewPoints);
    LIMITS.put("Erövra flaggan", fewPoints);
    LIMITS.put(
        "Samlarkamp",
        List.of(
            "först till 20 poäng", "först till 30 poäng", "flest poäng", "först till 10 poäng"));
    LIMITS.put("Boll", fewPoints);
    LIMITS.put(
        "Håll zonen",
        List.of(
            "först till 60 poäng", "först till 100 poäng", "flest poäng", "först till 30 poäng"));
  }

  @Test
  @Krav("FX_R16.04")
  void eachTeamModeOffersLimitsOfPointsScaledToHowItScoresAndKeepsItsOwnChoice() {
    // The W8 gate's levels review, round 2, B2 (docs/adr/0094): every team mode started at first
    // to 3 points, and Håll zonen (a point a second a team holds a zone alone) and Samlarkamp (a
    // point a crystal brought home) were then over seconds after the first arrival.
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), null, System.getLogger("test"), new MemoryHome());
    game.press("Enter");
    for (Map.Entry<String, List<String>> mode : LIMITS.entrySet()) {
      mode(game, mode.getKey());
      game.select("Mål");
      List<String> offered = new ArrayList<>();
      for (int i = 0; i < mode.getValue().size(); i++) {
        offered.add(game.value("Mål"));
        game.press("Right");
      }
      assertEquals(mode.getValue(), offered, mode.getKey() + ", from its default");
      assertEquals(mode.getValue().get(0), game.value("Mål"), "and round to it");
    }
    // A choice is the mode's own: another mode's is not changed by it.
    mode(game, "Håll zonen");
    game.select("Mål");
    game.press("Right");
    assertEquals(LIMITS.get("Håll zonen").get(1), game.value("Mål"));
    mode(game, "Samlarkamp");
    assertEquals(LIMITS.get("Samlarkamp").get(0), game.value("Mål"));
    mode(game, "Håll zonen");
    assertEquals(LIMITS.get("Håll zonen").get(1), game.value("Mål"));
    game.select("Mål");
    game.press("Left");
    assertEquals(LIMITS.get("Håll zonen").get(0), game.value("Mål"));
    // The match is played to the mode's default, and its recording's line carries it.
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    assertEquals(60, game.session.view().teams().scoreLimit());
    game.press("Escape");
    game.select("Avbryt matchen");
    game.press("Enter");
    Replay recorded = game.recordings.get(0);
    String setup = recorded.header().setup();
    assertTrue(setup.startsWith("hold/60/180 "), setup);
    assertEquals(
        recorded.endHash(),
        DuelRecording.play(GameSessionTest.data(Map.of()), "test-build", recorded),
        "it plays back");
    // A line written before, at the old default of first to 3, is still read and played: the
    // match was left before any point, so the limit did not decide it.
    ReplayHeader header = recorded.header();
    Replay old =
        new Replay(
            new ReplayHeader(
                header.build(),
                header.levelChecksum(),
                header.dataChecksum(),
                header.players(),
                header.seed(),
                setup.replaceFirst("^hold/60/", "hold/3/")),
            recorded.steps(),
            recorded.endHash());
    assertEquals(
        recorded.endHash(),
        DuelRecording.play(GameSessionTest.data(Map.of()), "test-build", old),
        "the old line plays back");
  }

  @Test
  @Krav("FX_R18.09")
  void aDamagedMatchLineIsRefusedAsADamagedRecordingNotAsAnyOtherError() {
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), null, System.getLogger("test"), new MemoryHome());
    game.press("Enter");
    mode(game, "Erövra flaggan");
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    game.press("Escape");
    game.select("Avbryt matchen");
    game.press("Enter");
    Replay recorded = game.recordings.get(0);
    String setup = recorded.header().setup();
    assertTrue(setup.startsWith("flag/3/") && setup.endsWith(":1"), setup);
    // A duel's word with a team mode's limit and length; a slot of a third team in a flag match.
    for (String damaged :
        List.of(setup.replaceFirst("^flag/", "duel/"), setup.replaceFirst(":1$", ":2"))) {
      ReplayHeader header = recorded.header();
      Replay broken =
          new Replay(
              new ReplayHeader(
                  header.build(),
                  header.levelChecksum(),
                  header.dataChecksum(),
                  header.players(),
                  header.seed(),
                  damaged),
              recorded.steps(),
              recorded.endHash());
      ReplayException error =
          assertThrows(
              ReplayException.class,
              () -> DuelRecording.play(GameSessionTest.data(Map.of()), "test-build", broken),
              damaged);
      assertTrue(error.getMessage().contains(damaged), error.getMessage());
    }
  }

  @Test
  @Krav("FX_R16.04")
  void aTeamModesSetupIsTitledByItsModeAndARacesByTheRace() {
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), null, System.getLogger("test"), new MemoryHome());
    game.press("Enter");
    for (String name : List.of("Strid", "Erövra flaggan", "Samlarkamp", "Boll", "Håll zonen")) {
      mode(game, name);
      assertEquals(name, game.menu().title(), "the setup of " + name);
    }
    mode(game, "Lopp");
    assertEquals("Lopp", game.menu().title());
    mode(game, "Lopp, först i mål");
    assertEquals("Lopp", game.menu().title());
  }

  @Test
  @Krav({"FX_R09.09", "FX_R09.01.05"})
  void battleAllAgainstAllOffersUpToSixteenShipsAndEachIsATeamOfItsOwn() {
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), null, System.getLogger("test"), new MemoryHome());
    game.press("Enter");
    mode(game, "Strid");
    game.select("Bana");
    for (int i = 0; i < 4 && !"Fyrklövern".equals(game.value("Bana")); i++) {
      game.press("Right");
    }
    assertEquals("Fyrklövern", game.value("Bana"));
    game.select("Lag");
    game.press("Right");
    assertEquals("alla mot alla", game.value("Lag"));
    game.select("Skepp");
    List<String> counts = new ArrayList<>();
    for (int i = 0; i < 15; i++) {
      counts.add(game.value("Skepp"));
      game.press("Right");
    }
    assertEquals("16", counts.get(12), counts.toString());
    assertEquals("2", counts.get(13), "and round to two: " + counts);
    for (int i = 0; i < 16 && !"16".equals(game.value("Skepp")); i++) {
      game.press("Left");
    }
    assertEquals("16", game.value("Skepp"));
    game.select("Starta");
    game.press("Enter");
    assertEquals(16, game.session.view().shipCount());
    for (int slot = 0; slot < 16; slot++) {
      assertEquals(slot, game.session.view().status(slot).team(), "alone");
    }
    for (int f = 0; f < 120; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    int blocks = 0;
    for (GamePane pane : game.session.panes(1280, 720)) {
      blocks += pane.hud().size();
    }
    assertEquals(2, blocks, "a block for each of the two persons, none for the fourteen bots");
  }
}
