package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.clientcore.internal.ClientTuning;
import net.force2dev.fysix2.clientcore.internal.GameView;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The panes of a split screen join into one shared view when the players come close, and split
 * again when they part (FX_R08.17, docs/adr/0106): at two thresholds of the shared view, apart, so
 * that the picture does not jump back and forth at one; both from the tuning file.
 */
class PanesJoinTest {

  @Test
  @Krav("FX_R08.17")
  void theSplitHoldsBetweenTheThresholdsAndChangesOnlyBeyondThem() {
    ClientTuning tuning = ClientFixtures.clientTuning();
    double most = tuning.cameraMaxView();
    double join = tuning.cameraJoinShare() * most;
    assertEquals(0.8, tuning.cameraJoinShare(), "the shipped share, from the tuning file");
    // Split: it stays split until the shared view is below the join threshold.
    assertTrue(GameView.splitAfter(true, most * 1.1, tuning));
    assertTrue(GameView.splitAfter(true, most, tuning));
    assertTrue(GameView.splitAfter(true, join + 1, tuning), "between the thresholds: held");
    assertFalse(GameView.splitAfter(true, join - 1, tuning), "below it: joined");
    // Joined: it stays joined until the shared view is beyond the largest.
    assertFalse(GameView.splitAfter(false, join - 1, tuning));
    assertFalse(GameView.splitAfter(false, join + 1, tuning), "between the thresholds: held");
    assertFalse(GameView.splitAfter(false, most, tuning));
    assertTrue(GameView.splitAfter(false, most + 1, tuning), "beyond it: split");
    // The share is the tuning file's: another value moves the join threshold.
    tuning.set("camera.joinShare", 0.5);
    assertTrue(GameView.splitAfter(true, 0.6 * most, tuning));
    assertFalse(GameView.splitAfter(true, 0.4 * most, tuning));
    // A share of 1 or more would leave no room between the thresholds.
    assertFalse(ClientTuning.problem("camera.joinShare", 1.0).isEmpty());
    assertFalse(ClientTuning.problem("camera.joinShare", 0).isEmpty());
    assertTrue(ClientTuning.problem("camera.joinShare", 0.8).isEmpty());
  }

  @Test
  @Krav("FX_R08.17")
  void twoPlayersPanesJoinAsTheyComeCloseAndSplitAgainFartherApartAsTheyPart() {
    // An open field; the two start 12 000 e apart, too far for one view, facing each other on
    // lines 300 e apart so that they pass without touching.
    LevelDef open =
        new LevelDef(
            FormatVersion.LEVEL,
            "open",
            40_000,
            20_000,
            List.of(),
            List.of(),
            List.of(),
            List.of(new SpawnDef(14_000, 10_000, 0), new SpawnDef(26_000, 10_300, 180)),
            new Point(0, 0),
            false);
    GameViewTest.Duel duel = new GameViewTest.Duel(open, "modern", 2, InputMapperTest.shipped());
    duel.controls.set(0, new PlayerInput(0f, 1f, 0, 0f));
    duel.controls.set(1, new PlayerInput(0f, 1f, 0, (float) Math.PI));
    duel.frames(1);
    assertTrue(duel.view.split(), "too far apart at the start");
    assertEquals(2, duel.panes().size());
    int frames = 0;
    while (duel.view.split() && frames++ < 60 * 60) {
      duel.frames(1);
    }
    assertFalse(duel.view.split(), "they came close enough to share a view");
    assertEquals(1, duel.panes().size(), "one pane");
    double joinedAt = apart(duel);
    // Engines off: they drift past each other and on, apart.
    duel.controls.set(0, new PlayerInput(0f, 0f, 0, 0f));
    duel.controls.set(1, new PlayerInput(0f, 0f, 0, (float) Math.PI));
    boolean passed = false;
    frames = 0;
    while (!duel.view.split() && frames++ < 60 * 120) {
      duel.frames(1);
      passed |= duel.sim.view().ship(0).x() > duel.sim.view().ship(1).x();
    }
    assertTrue(passed, "they passed each other");
    assertTrue(duel.view.split(), "they parted far enough to split again");
    assertEquals(2, duel.panes().size());
    double splitAt = apart(duel);
    // Joined nearer than they split: between the two the picture held, joined.
    assertTrue(splitAt > joinedAt * 1.15, "joined at " + joinedAt + ", split at " + splitAt);
  }

  private static double apart(GameViewTest.Duel duel) {
    return Math.abs(duel.sim.view().ship(0).x() - duel.sim.view().ship(1).x());
  }
}
