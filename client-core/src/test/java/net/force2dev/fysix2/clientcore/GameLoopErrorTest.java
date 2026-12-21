package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.AudioPort;
import net.force2dev.fysix2.clientcore.api.GameSession;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** An error in the game's loop is logged once and brings the player to the main menu (W1, W3). */
class GameLoopErrorTest {

  private static final int W = 1280;
  private static final int H = 720;

  private static void press(GameSession session, String key) {
    session.input().keyDown(key);
    session.frame(GameSessionTest.FRAME);
    session.input().keyUp(key);
    session.frame(GameSessionTest.FRAME);
  }

  private static String selected(GameSession session) {
    return session.menu().rows().get(session.menu().selected()).label();
  }

  private static void select(GameSession session, String label) {
    for (int i = 0; i < 60 && !selected(session).equals(label); i++) {
      press(session, "Down");
    }
    assertEquals(label, selected(session));
  }

  @Test
  @Krav("FX_R19.06")
  void anErrorInTheGameLoopIsLoggedOnceAndTheGameGoesOnAtTheMainMenu() {
    // The program around the game fails to keep the recording of a duel, as a full disk would.
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    GameSession session =
        GameSession.open(
            path -> GameSessionTest.file(Map.of(), path),
            new GameSession.Environment(
                log,
                AudioPort.SILENT,
                "test-build",
                replay -> {
                  throw new IllegalStateException("disken är full");
                },
                new MemoryHome()));
    press(session, "Enter");
    select(session, "Starta");
    press(session, "Enter");
    assertTrue(session.matchVisible(), "the duel is on");
    for (int f = 0; f < 60; f++) {
      session.frame(GameSessionTest.FRAME);
    }
    // Left from the pause menu, the duel's recording is handed over, and that fails.
    press(session, "Escape");
    select(session, "Avbryt matchen");
    press(session, "Enter");
    assertFalse(session.matchVisible(), "the duel is let go");
    assertEquals("Fysix 2", session.menu().title(), "at the main menu");
    assertEquals(
        List.of("Fel: disken är full"), session.menu().lines(), "which says what happened");
    assertEquals(1, log.count("ERROR ett fel i spelslingan"), log.lines.toString());
    // Frame after frame, nothing more is logged, and the game goes on from the menu.
    for (int f = 0; f < 120; f++) {
      session.frame(GameSessionTest.FRAME);
    }
    assertEquals(1, log.count("ERROR ett fel i spelslingan"), log.lines.toString());
    press(session, "Enter");
    assertEquals("Duell", session.menu().title(), "a new match can be set up");
    assertTrue(session.menu().rows().stream().map(MenuRow::label).toList().contains("Starta"));
  }

  /**
   * Plays a duel for a second and leaves it from the pause menu, which hands its recording over.
   */
  private static void playAndLeave(GameSession session) {
    select(session, "Starta");
    press(session, "Enter");
    assertTrue(session.matchVisible(), "the duel is on");
    for (int f = 0; f < 60; f++) {
      session.frame(GameSessionTest.FRAME);
    }
    press(session, "Escape");
    select(session, "Avbryt matchen");
    press(session, "Enter");
    assertFalse(session.matchVisible(), "the duel is let go");
  }

  @Test
  @Krav("FX_R19.06")
  void anErrorWithoutAMessageIsNamedByItsClassAndLoggedAgainWhenItComesBackLater() {
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    GameSession session =
        GameSession.open(
            path -> GameSessionTest.file(Map.of(), path),
            new GameSession.Environment(
                log,
                AudioPort.SILENT,
                "test-build",
                replay -> {
                  throw new IllegalStateException();
                },
                new MemoryHome()));
    press(session, "Enter");
    playAndLeave(session);
    assertEquals("Fysix 2", session.menu().title(), "at the main menu");
    assertEquals(
        List.of("Fel: java.lang.IllegalStateException"),
        session.menu().lines(),
        "the error is named by its class, never as null");
    assertEquals(1, log.count("ERROR ett fel i spelslingan"), log.lines.toString());
    for (int f = 0; f < 120; f++) {
      session.frame(GameSessionTest.FRAME);
    }
    // The same fault, met again in a later match after frames that went through, is logged again.
    press(session, "Enter");
    playAndLeave(session);
    assertEquals(2, log.count("ERROR ett fel i spelslingan"), log.lines.toString());
  }

  /** A text file without one of the displays' texts; the other texts are the shipped ones. */
  private static byte[] withoutText(String file, String key) {
    try {
      String text = Files.readString(Path.of(System.getProperty("fysix.assets")).resolve(file));
      String line = "\n\\s*\"" + java.util.regex.Pattern.quote(key) + "\" : \"[^\"]*\",";
      String without = text.replaceFirst(line, "");
      assertTrue(without.length() < text.length(), key + " is in " + file);
      return without.getBytes(StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  @Test
  @Krav("FX_R19.06")
  void anErrorWhileTheMenusDuelIsDrawnIsLoggedOnceAndTheMainMenuGoesOnWithoutTheDuel() {
    // Both languages lack a text of the displays, which the duel's panes are made with; the
    // first panes after the duel starts are made before any frame of it has run.
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    String key = "hud.hullShield";
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of(
                "text/sv.json", withoutText("text/sv.json", key),
                "text/en.json", withoutText("text/en.json", key)),
            InputMapperTest.shipped(),
            log);
    GameSession session = game.session;
    session.menuDrawing(W, H);
    session.frame(GameSessionTest.FRAME);
    assertTrue(session.demoPanes(W, H).isEmpty(), "no panes, and the program goes on");
    assertEquals("Fysix 2", session.menu().title(), "at the main menu");
    assertEquals(
        List.of("Fel: no text 'hud.hullShield' in text/sv.json"),
        session.menu().lines(),
        "which says what happened");
    assertEquals(1, log.count("ERROR ett fel i spelslingan"), log.lines.toString());
    // Drawn frame after frame as the window draws it, the menu shows no duel and logs no more.
    for (int f = 0; f < 120; f++) {
      session.menuDrawing(W, H);
      session.frame(GameSessionTest.FRAME);
      assertTrue(session.demoPanes(W, H).isEmpty(), "the broken duel is not started again");
    }
    assertEquals(1, log.count("ERROR ett fel i spelslingan"), log.lines.toString());
    press(session, "Enter");
    assertEquals("Duell", session.menu().title(), "a match can still be set up");
  }
}
