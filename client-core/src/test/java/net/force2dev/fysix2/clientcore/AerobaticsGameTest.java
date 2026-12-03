package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Aerobatics in the game (FX_R13.05): each stunt the simulation recognises gives its points, from
 * the client's tuning, and the player's display shows it for a while and keeps the sum.
 */
class AerobaticsGameTest {

  private static final double FRAME = 1.0 / 60;

  private static List<String> display(GameViewTest.Duel duel, int slot) {
    return duel.panes().stream().flatMap(pane -> pane.hud().stream()).toList().get(slot).lines();
  }

  private static void flown(GameViewTest.Duel duel, int slot, SimEvent.Stunt stunt) {
    duel.view.update(
        duel.sim.view(),
        duel.input,
        List.of(new SimEvent.Aerobatics(duel.sim.tick(), slot, stunt, "öster")),
        FRAME);
  }

  @Test
  @Krav("FX_R13.05")
  void eachStuntIsShownWithItsPointsAndTheSumIsKept() {
    GameViewTest.Duel duel = new GameViewTest.Duel("tvillingarna", "modern", 2);
    duel.frames(1);
    assertFalse(String.join("\n", display(duel, 0)).contains("Flygkonst"), "nothing flown yet");
    flown(duel, 0, SimEvent.Stunt.SLING);
    assertTrue(display(duel, 0).contains("Slunga! +100"), display(duel, 0).toString());
    assertTrue(display(duel, 0).contains("Flygkonst 100 p"));
    assertFalse(String.join("\n", display(duel, 1)).contains("Flygkonst"), "the other's is not");
    // The recognition fades after its time; the sum stays.
    duel.frames(160);
    assertFalse(display(duel, 0).contains("Slunga! +100"), display(duel, 0).toString());
    assertTrue(display(duel, 0).contains("Flygkonst 100 p"));
    flown(duel, 0, SimEvent.Stunt.NEAR_PASS);
    assertTrue(display(duel, 0).contains("Nära passage! +50"));
    flown(duel, 0, SimEvent.Stunt.LAP);
    assertTrue(display(duel, 0).contains("Fullt varv! +200"), "the latest is shown");
    flown(duel, 0, SimEvent.Stunt.CURVED_SHOT);
    assertTrue(display(duel, 0).contains("Krökt skott! +150"));
    flown(duel, 0, SimEvent.Stunt.MOVING_LANDING);
    assertTrue(display(duel, 0).contains("Landning på rörlig kropp! +100"));
    assertTrue(display(duel, 0).contains("Flygkonst 600 p"), display(duel, 0).toString());
    flown(duel, 1, SimEvent.Stunt.LAP);
    assertTrue(display(duel, 1).contains("Flygkonst 200 p"));
    assertEquals(
        "Flygkonst: spelare 1 600 p  spelare 2 200 p", duel.view.aerobaticsResults(), "results");
  }
}
