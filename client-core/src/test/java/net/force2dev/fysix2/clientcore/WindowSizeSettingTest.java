package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The settings have a row for the window's size, among the picture's rows (FX_R16.06,
 * docs/adr/0133): left and right step through the sizes the game offers, the choice is saved, and
 * the window is given the size chosen, no larger than the screen and no smaller than the smallest
 * window the interface is laid out for.
 */
class WindowSizeSettingTest {

  @Test
  @Krav("FX_R16.06")
  void theWindowsSizeIsChosenAmongThePicturesRowsAndSaved() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.select("Inställningar");
    game.press("Enter");
    List<MenuRow> rows = game.menu().rows();
    int full = labels(rows).indexOf("Helskärm");
    MenuRow window = rows.get(full + 1);
    assertEquals("Fönstrets storlek", window.label(), "right after full screen");
    assertEquals(rows.get(full).group(), window.group(), "in the picture's group");
    assertEquals(MenuRow.Kind.SETTING, window.kind(), "changed with left and right");
    game.select("Fönstrets storlek");
    assertEquals("1280 × 720", game.value("Fönstrets storlek"), "the window the game always had");
    List<String> seen = new java.util.ArrayList<>();
    for (int i = 0; i < SettingsDef.WINDOW_SIZES.size(); i++) {
      game.press("Right");
      seen.add(game.value("Fönstrets storlek"));
    }
    assertEquals(List.of("1600 × 900", "1920 × 1080", "skärmens storlek", "1280 × 720"), seen);
    game.press("Left");
    assertEquals("skärmens storlek", game.value("Fönstrets storlek"), "left steps back");
    // Another language keeps the window's size.
    game.select("Språk");
    game.press("Right");
    assertEquals("Window size", game.menu().rows().get(full + 1).label());
    assertEquals("the screen's size", game.menu().rows().get(full + 1).value());
    game.press("Escape");
    assertEquals("screen", game.saved.get(game.saved.size() - 1).windowSize(), "saved");
    assertEquals("screen", game.session.settings().windowSize(), "and in force");
  }

  @Test
  @Krav("FX_R16.06")
  void theWindowGetsTheSizeChosenWithinTheScreenAndNoSmallerThanTheSmallestWindow() {
    assertArrayEquals(new int[] {1280, 720}, ScreenLayout.windowSize("1280x720", 1920, 1080));
    assertArrayEquals(new int[] {1600, 900}, ScreenLayout.windowSize("1600x900", 1920, 1080));
    assertArrayEquals(
        new int[] {1440, 900},
        ScreenLayout.windowSize("1920x1080", 1440, 900),
        "no larger than the screen");
    assertArrayEquals(new int[] {2560, 1440}, ScreenLayout.windowSize("screen", 2560, 1440));
    assertArrayEquals(
        new int[] {ScreenLayout.SMALLEST_WIDTH, ScreenLayout.SMALLEST_HEIGHT},
        ScreenLayout.windowSize("1280x720", 1000, 600),
        "never smaller than the smallest window, 1024 × 640");
  }

  private static List<String> labels(List<MenuRow> rows) {
    return rows.stream().map(MenuRow::label).toList();
  }
}
