package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The message board, which types a text out character by character (FX_R10.07). */
class MessageBoardTest {

  @Test
  @Krav("FX_R10.07")
  void aTextIsTypedOutAtTheBoardsRateAndEachCharacterTypedIsCounted() {
    MessageBoard board = new MessageBoard(10);
    board.show("Hej då");
    assertEquals("", board.visible());
    assertFalse(board.done());
    // A tenth of a second a character: three in 0.3 s, and a space is typed but not heard.
    assertEquals(3, board.type(0.3));
    assertEquals("Hej", board.visible());
    assertEquals(0, board.type(0.1), "the space");
    assertEquals("Hej ", board.visible());
    assertEquals(2, board.type(1));
    assertEquals("Hej då", board.visible());
    assertTrue(board.done());
    assertEquals(0, board.type(1), "nothing more to type");
  }

  @Test
  @Krav("FX_R10.07")
  void aNewTextStartsOverAndATextCanBeShownWholeAtOnce() {
    MessageBoard board = new MessageBoard(10);
    board.show("Första");
    board.type(0.25);
    assertEquals("Fö", board.visible());
    board.show("Andra");
    assertEquals("", board.visible(), "a new text starts from its first character");
    board.finish();
    assertEquals("Andra", board.visible());
    assertTrue(board.done());
    board.show("");
    assertTrue(board.done(), "an empty text is done at once");
  }
}
