package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.LinkedHashSet;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Each player's colour is its own (FX_R14.19, docs/adr/0100): no two players share one, and no
 * enemy, nothing shared, nothing solid and not the ground has a player's colour. The players are
 * also told apart by a mark of their own (GameViewTest).
 */
class PlayerColoursTest {

  @Test
  @Krav("FX_R14.19")
  void everyPlayerHasAColourThatNoOtherPlayerNoEnemyAndNothingSharedHas() {
    List<Palette> players = PlayerLook.COLOURS;
    assertEquals(
        List.of(Palette.MINT, Palette.YELLOW, Palette.ROSE, Palette.INDIGO),
        players,
        "mint, yellow, rose and indigo");
    assertEquals(4, new LinkedHashSet<>(players).size(), "four different colours");
    for (Palette colour :
        List.of(GameScene.COMPUTER, Palette.WHITE, Palette.SOLID, Palette.BACKGROUND)) {
      assertFalse(players.contains(colour), colour + " is no player's");
    }
    assertEquals(Palette.RED, GameScene.COMPUTER, "the computer is red");
    assertEquals(4, new LinkedHashSet<>(PlayerLook.MARKS).size(), "and four different marks");
  }
}
