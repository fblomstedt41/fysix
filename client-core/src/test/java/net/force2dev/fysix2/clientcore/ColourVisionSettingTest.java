package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.ColourVision;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The visual part of accessibility (FX_R16.10, docs/adr/0100): a choice of colours for impaired
 * colour vision and fewer flashes, each a setting that takes effect (FX_R16.06). That the painters
 * draw in the colours a frame carries is shown by the render test {@code ColoursRenderTest}.
 */
class ColourVisionSettingTest {

  /** The shipped settings with a choice of colours and of flashes. */
  static SettingsDef settings(String vision, boolean fewerFlashes) {
    SettingsDef s = InputMapperTest.shipped();
    return new SettingsDef(
        s.formatVersion(),
        s.players(),
        s.volumeAll(),
        s.volumeEffects(),
        s.volumeMusic(),
        s.volumeInterface(),
        s.fullscreen(),
        s.vsync(),
        s.distortion(),
        s.shake(),
        s.flashes(),
        s.particles(),
        s.predictedPath(),
        s.autoZoom(),
        s.zoom(),
        false,
        s.language(),
        s.textScale(),
        vision,
        fewerFlashes);
  }

  @Test
  @Krav({"FX_R16.10", "FX_R16.06"})
  void theColoursForColourVisionAreChosenInTheSettingsAndColourTheGame() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    assertEquals(ColourVision.NORMAL, game.session.colours(), "style B's own colours at first");
    game.select("Inställningar");
    game.press("Enter");
    game.select("Färgseende");
    assertEquals("normalt", game.value("Färgseende"));
    game.press("Right");
    assertEquals("rött-grönt", game.value("Färgseende"));
    assertEquals(ColourVision.RED_GREEN, game.session.colours(), "at once");
    game.press("Right");
    assertEquals("blått-gult", game.value("Färgseende"));
    assertEquals(ColourVision.BLUE_YELLOW, game.session.colours());
    game.press("Right");
    assertEquals("normalt", game.value("Färgseende"), "and round again");
    game.press("Left");
    assertEquals("blått-gult", game.value("Färgseende"));
    game.press("Escape");
    assertEquals("blueYellow", game.saved.get(game.saved.size() - 1).colourVision(), "and kept");
    // A match is drawn in them: every pane's frame carries the colours, for the painters.
    GameViewTest.Duel duel = GameViewTest.duelInStillSpace(settings("redGreen", false));
    duel.frames(2);
    for (GamePane pane : duel.panes()) {
      assertEquals(ColourVision.RED_GREEN, pane.colours());
      assertEquals(ColourVision.RED_GREEN, pane.frame().colours());
    }
  }

  @Test
  @Krav({"FX_R16.10", "FX_R16.06"})
  void fewerFlashesIsChosenInTheSettings() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.select("Inställningar");
    game.press("Enter");
    game.select("Färre blixtar");
    assertEquals("av", game.value("Färre blixtar"));
    game.press("Right");
    assertEquals("på", game.value("Färre blixtar"));
    game.press("Escape");
    assertTrue(game.saved.get(game.saved.size() - 1).fewerFlashes(), "kept");
  }

  /** The largest flash's strength in a pane, 0 when there is none. */
  private static float flash(DrawList scene) {
    float strongest = 0;
    for (DrawList.Shape shape : scene.shapes()) {
      if (shape instanceof DrawList.Disc disc && disc.filled() && disc.colour() == Palette.WHITE) {
        strongest = Math.max(strongest, disc.strength());
      }
    }
    return strongest;
  }

  @Test
  @Krav({"FX_R16.10", "FX_R16.06"})
  void withFewerFlashesAnExplosionShakesNothingAndItsFlashAndLightAreDimmed() {
    float[] flash = new float[2];
    float[] light = new float[2];
    double[] shake = new double[2];
    for (int k = 0; k < 2; k++) {
      GameViewTest.Duel duel = GameViewTest.duelInStillSpace(settings("normal", k == 1));
      duel.frames(2);
      GameViewTest.explodeAt(duel, 5000, 10_150, 2400);
      GamePane pane = duel.panes().get(0);
      flash[k] = flash(pane.scene());
      light[k] = pane.lights().get(0).strength();
      shake[k] = duel.view.shake(0);
    }
    double calm = ClientFixtures.clientTuning().flashCalm();
    assertTrue(shake[0] > 0, "an explosion near shakes the picture: " + shake[0]);
    assertEquals(0, shake[1], 0, "with fewer flashes it does not");
    assertTrue(flash[0] > 0.9f, "a bright flash: " + flash[0]);
    assertEquals(flash[0] * calm, flash[1], 1e-5, "with fewer flashes 0.3 as bright");
    assertEquals(light[0] * calm, light[1], 1e-5, "and so is its light");
  }

  /** The strengths of player 1's outline over some frames, while it is protected. */
  private static List<Float> protectedOutline(SettingsDef settings) {
    // Player 2 faces player 1 1500 e away and fires until player 1 is shot down; player 1 comes
    // back protected two seconds later.
    LevelDef open =
        new LevelDef(
            FormatVersion.LEVEL,
            "open",
            20_000,
            20_000,
            List.of(),
            List.of(),
            List.of(),
            List.of(new SpawnDef(10_000, 10_000, 180), new SpawnDef(8_500, 10_000, 0)),
            new Point(0, 0),
            false);
    GameViewTest.Duel duel = new GameViewTest.Duel(open, "modern", 2, settings);
    duel.controls.set(1, new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN));
    for (int f = 0; f < 60 * 30 && !duel.sim.view().status(0).destroyed(); f++) {
      duel.frames(1);
    }
    duel.controls.set(1, PlayerInput.NONE);
    assertTrue(duel.sim.view().status(0).destroyed(), "player 1 is shot down");
    int frames = 0;
    while (!(duel.sim.view().status(0).invulnerable() > 1.0) && frames++ < 600) {
      duel.frames(1);
    }
    assertTrue(duel.sim.view().status(0).invulnerable() > 1.0, "player 1 is back and protected");
    List<Float> strengths = new ArrayList<>();
    for (int f = 0; f < 20; f++) {
      duel.frames(1);
      for (DrawList.Shape shape : duel.panes().get(0).scene().shapes()) {
        if (shape instanceof DrawList.Polyline line
            && line.closed()
            && line.colour() == Palette.MINT
            && line.size() > 3) {
          strengths.add(line.strength());
        }
      }
    }
    return strengths;
  }

  @Test
  @Krav({"FX_R16.10", "FX_R16.06"})
  void withFewerFlashesAProtectedShipDoesNotBlink() {
    List<Float> blinking = protectedOutline(settings("normal", false));
    assertTrue(blinking.contains(1f) && blinking.contains(0.3f), "it blinks: " + blinking);
    List<Float> steady = protectedOutline(settings("normal", true));
    assertFalse(steady.isEmpty());
    for (float strength : steady) {
      assertEquals(
          ClientFixtures.clientTuning().flashCalmProtected(),
          strength,
          1e-6,
          "steadily faint: " + steady);
    }
  }
}
