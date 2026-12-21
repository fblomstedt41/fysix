package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A duel of two bots plays behind the main menu (FX_R16.13, docs/adr/0133): it starts once the menu
 * has been drawn, so the menu comes first; it is dimmed under the menu, which the keys still steer;
 * it stops when an item is chosen; it makes no sound and keeps no recording, profile or record; and
 * with fewer flashes the menu stays still.
 */
class MenuDemoTest {

  private static final int W = 1280;
  private static final int H = 720;

  private static void frames(GameSessionTest.Game game, int n) {
    for (int f = 0; f < n; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
  }

  /** The main menu drawn, as the window draws it each frame, and a frame after it. */
  private static void drawn(GameSessionTest.Game game) {
    game.session.menuDrawing(W, H);
    game.session.frame(GameSessionTest.FRAME);
  }

  private static boolean dimmed(GameSessionTest.Game game) {
    List<DrawList.Shape> art = game.session.menuArt(W, H).shapes();
    return !art.isEmpty()
        && art.get(0) instanceof DrawList.Panel panel
        && panel.width() >= W
        && panel.height() >= H
        && panel.colour() == Palette.BACKGROUND
        && panel.strength() > 0.4f;
  }

  @Test
  @Krav("FX_R16.13")
  void aDuelOfBotsPlaysDimmedBehindTheMainMenuOnceTheMenuIsDrawn() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    frames(game, 10);
    assertTrue(game.session.demoPanes(W, H).isEmpty(), "nothing before the menu is drawn");
    assertFalse(dimmed(game));
    drawn(game);
    List<GamePane> panes = game.session.demoPanes(W, H);
    assertFalse(panes.isEmpty(), "a match behind the menu");
    assertFalse(game.session.matchVisible(), "not a match of the player's");
    for (GamePane pane : panes) {
      assertTrue(pane.hud().isEmpty(), "the world only: no display");
      assertTrue(pane.overlay().shapes().isEmpty(), "no radar");
      assertTrue(pane.display().texts().isEmpty(), "and no text");
    }
    assertTrue(dimmed(game), "dimmed under the menu");
    DrawList before = game.session.demoPanes(W, H).get(0).scene();
    frames(game, 90);
    assertNotEquals(
        before.shapes(), game.session.demoPanes(W, H).get(0).scene().shapes(), "the bots fly");
    // The keys still steer the menu.
    assertEquals("Fysix 2", game.menu().title());
    String first = game.selected();
    game.press("Down");
    assertNotEquals(first, game.selected());
    assertFalse(game.session.demoPanes(W, H).isEmpty(), "moving in the menu chooses nothing");
  }

  @Test
  @Krav("FX_R16.13")
  void theMatchStopsWhenAnItemIsChosenAndPlaysAgainBackInTheMainMenu() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    drawn(game);
    assertFalse(game.session.demoPanes(W, H).isEmpty());
    game.select("Inställningar");
    game.press("Enter");
    assertEquals("Inställningar", game.menu().title());
    assertTrue(game.session.demoPanes(W, H).isEmpty(), "stopped when the item was chosen");
    assertFalse(dimmed(game));
    game.press("Escape");
    frames(game, 5);
    assertTrue(game.session.demoPanes(W, H).isEmpty(), "not before the menu is drawn again");
    drawn(game);
    assertFalse(game.session.demoPanes(W, H).isEmpty(), "and again behind the main menu");
  }

  @Test
  @Krav("FX_R16.13")
  void theMatchBehindTheMenuMakesNoSoundAndKeepsNoRecordingProfileOrRecord() {
    AudioTest.Recorder heard = new AudioTest.Recorder();
    MemoryHome home = new MemoryHome();
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of(), InputMapperTest.shipped(), System.getLogger("test"), home, heard);
    AudioTest.Recorder still = new AudioTest.Recorder();
    MemoryHome stillHome = new MemoryHome();
    GameSessionTest.Game menuOnly =
        new GameSessionTest.Game(
            Map.of(), InputMapperTest.shipped(), System.getLogger("test"), stillHome, still);
    drawn(game);
    menuOnly.session.frame(GameSessionTest.FRAME);
    // Past the longest a level is shown, so one match has given way to the next.
    int frames = (int) Math.ceil(70 * 60.0);
    for (int f = 0; f < frames; f++) {
      game.session.frame(GameSessionTest.FRAME);
      menuOnly.session.frame(GameSessionTest.FRAME);
    }
    assertFalse(game.session.demoPanes(W, H).isEmpty(), "still playing");
    assertEquals(sounds(still), sounds(heard), "the same sounds as the menu alone");
    assertTrue(game.recordings.isEmpty(), "no recording");
    assertEquals(stillHome.written, home.written, "no file written: no profile, no record");
  }

  private static List<String> sounds(AudioTest.Recorder recorder) {
    return recorder.calls.stream().map(c -> c.what() + " " + c.sound()).toList();
  }

  @Test
  @Krav({"FX_R16.13", "FX_R16.10"})
  void withFewerFlashesTheMenuStaysStill() {
    SettingsDef calm = HoldOrToggleTest.choosing(InputMapperTest.shipped(), false, false);
    calm =
        new SettingsDef(
            calm.formatVersion(),
            calm.players(),
            calm.volumeAll(),
            calm.volumeEffects(),
            calm.volumeMusic(),
            calm.volumeInterface(),
            calm.fullscreen(),
            calm.vsync(),
            calm.distortion(),
            calm.shake(),
            calm.flashes(),
            calm.particles(),
            calm.predictedPath(),
            calm.autoZoom(),
            calm.zoom(),
            calm.splitScreen(),
            calm.language(),
            calm.textScale(),
            calm.colourVision(),
            true,
            calm.ghost(),
            calm.grid(),
            calm.toggleThrust(),
            calm.toggleAbility());
    GameSessionTest.Game game = new GameSessionTest.Game(Map.of(), calm, System.getLogger("test"));
    drawn(game);
    frames(game, 30);
    assertTrue(game.session.demoPanes(W, H).isEmpty(), "no match behind the menu");
    assertFalse(dimmed(game));
  }
}
