package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
    // A tenth of a second a character: three in 0.3 s, and a space is typed but not heard.
    assertEquals(3, board.type(0.3));
    assertEquals("Hej", board.visible());
    assertEquals(0, board.type(0.1), "the space");
    assertEquals("Hej ", board.visible());
    assertEquals(2, board.type(1));
    assertEquals("Hej då", board.visible());
    assertEquals(0, board.type(1), "nothing more to type");
    assertEquals("Hej då", board.visible());
  }

  @Test
  @Krav("FX_R10.07")
  void aNewTextStartsOverFromItsFirstCharacter() {
    MessageBoard board = new MessageBoard(10);
    board.show("Första");
    board.type(0.25);
    assertEquals("Fö", board.visible());
    board.show("Andra");
    assertEquals("", board.visible(), "a new text starts from its first character");
    assertEquals(5, board.type(2));
    assertEquals("Andra", board.visible());
    board.show("");
    assertEquals(0, board.type(1), "an empty text has nothing to type");
  }
}
