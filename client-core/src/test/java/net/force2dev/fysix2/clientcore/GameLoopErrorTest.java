package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.AudioPort;
import net.force2dev.fysix2.clientcore.api.GameSession;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** An error in the game's loop is logged once and brings the player to the main menu (W1, W3). */
class GameLoopErrorTest {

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
}
