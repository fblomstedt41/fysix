package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.Action;
import net.force2dev.fysix2.clientcore.api.GamepadState;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.clientcore.api.PadControl;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Each player can give the actions their gamepad's buttons drive other buttons (FX_R02.05,
 * docs/adr/0133): the controls' page takes the next button of the player's gamepad, as it takes the
 * next key on the keyboard; a button the player chose for another action is refused; the stick and
 * the throttle stay as they are. A player who chose nothing has the default layout.
 */
class PadButtonsTest {

  private static GamepadState holding(PadControl button) {
    return new GamepadState(0f, 0f, 0f, 0f, EnumSet.of(button));
  }

  /** Presses and lets go a button of gamepad 1, a frame each. */
  private static void padPress(GameSessionTest.Game game, PadControl button) {
    game.session.input().gamepad(1, holding(button));
    game.session.frame(GameSessionTest.FRAME);
    game.session.input().gamepad(1, GamepadState.IDLE);
    game.session.frame(GameSessionTest.FRAME);
  }

  private static boolean fires(InputMapper mapper, int player, PadControl button) {
    mapper.gamepad(player - 1, holding(button));
    boolean fire = mapper.isHeld(player, Action.FIRE);
    mapper.gamepad(player - 1, GamepadState.IDLE);
    return fire;
  }

  @Test
  @Krav("FX_R02.05")
  void aPlayerWhoChoseNothingHasTheDefaultButtonsAndAChosenButtonDrivesItsActionAlone() {
    SettingsDef shipped = InputMapperTest.shipped();
    assertEquals(SettingsDef.DEFAULT_PAD_BUTTONS, shipped.padButtons(), "the default layout");
    InputMapper standard = new InputMapper(shipped);
    // Player 3 is on gamepad 1 and player 4 on gamepad 2.
    assertEquals(
        List.of(PadControl.A, PadControl.RIGHT_BUMPER), standard.gamepadControls(2, Action.FIRE));
    assertEquals(List.of(PadControl.Y), standard.gamepadControls(2, Action.ZOOM_FULL));
    assertTrue(fires(standard, 2, PadControl.A));

    SettingsDef chosen =
        shipped.withPadButtons(List.of(Map.of(), Map.of(), Map.of("FIRE", "Y"), Map.of()));
    InputMapper own = new InputMapper(chosen);
    assertEquals(List.of(PadControl.Y), own.gamepadControls(2, Action.FIRE));
    assertEquals(List.of(), own.gamepadControls(2, Action.ZOOM_FULL), "Y is fire's alone now");
    assertTrue(fires(own, 2, PadControl.Y), "Y fires");
    assertFalse(fires(own, 2, PadControl.A), "A no longer does");
    assertTrue(fires(own, 3, PadControl.A), "player 4 keeps the default layout");
    assertEquals(
        List.of(PadControl.LEFT_STICK), own.gamepadControls(2, Action.TURN_LEFT), "the stick");
  }

  @Test
  @Krav("FX_R02.05")
  void theControlsPageTakesTheNextButtonOfThePlayersGamepadAndRefusesOneAlreadyChosen() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.select("Inställningar");
    game.press("Enter");
    game.select("Styrning, spelare 3");
    game.press("Enter");
    assertEquals("handkontroll 1", game.value("Enhet"));
    assertEquals("A / RB", game.value("Skjut"));
    for (MenuRow row : game.menu().rows()) {
      if (row.label().equals("Gas") || row.label().startsWith("Sväng")) {
        assertFalse(row.enabled(), "the throttle and the stick stay: " + row.label());
      }
    }
    game.select("Skjut");
    game.press("Enter");
    assertTrue(
        game.menu().lines().get(0).contains("Tryck den nya knappen för Skjut"),
        game.menu().lines().toString());
    padPress(game, PadControl.Y);
    assertEquals("Y", game.value("Skjut"));
    assertEquals("–", game.value("Zooma ut helt"), "the action Y was the default of loses it");
    assertEquals("Skjut: Y", game.menu().lines().get(0));
    assertEquals(List.of(PadControl.Y), game.session.input().gamepadControls(2, Action.FIRE));

    // A button the player chose for another action is refused.
    game.select("Andra vapnet");
    game.press("Enter");
    padPress(game, PadControl.Y);
    assertEquals("X", game.value("Andra vapnet"));
    assertTrue(
        game.menu().lines().get(0).contains("används redan"), game.menu().lines().toString());
    // Start cancels.
    game.press("Enter");
    padPress(game, PadControl.START);
    assertEquals("X", game.value("Andra vapnet"));

    game.press("Escape");
    game.press("Escape");
    SettingsDef saved = game.saved.get(game.saved.size() - 1);
    assertEquals(Map.of("FIRE", "Y"), saved.padButtons().get(2), "saved for player 3");
    assertEquals(Map.of(), saved.padButtons().get(3), "player 4 chose nothing");
  }

  @Test
  @Krav("FX_R02.05")
  void aButtonOrTheStickHeldWhileTheControlsChangeIsNotPressedAnew() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.select("Inställningar");
    game.press("Enter");
    game.select("Styrning, spelare 3");
    game.press("Enter");
    game.select("Enhet");
    assertEquals("handkontroll 1", game.value("Enhet"));
    // The stick held to the right for a few frames is one step, though each step makes the
    // controls anew.
    GamepadState right = new GamepadState(1f, 0f, 0f, 0f, EnumSet.noneOf(PadControl.class));
    for (int f = 0; f < 4; f++) {
      game.session.input().gamepad(1, right);
      game.session.frame(GameSessionTest.FRAME);
    }
    game.session.input().gamepad(1, GamepadState.IDLE);
    game.session.frame(GameSessionTest.FRAME);
    assertEquals("handkontroll 2", game.value("Enhet"), "one step for one push");
  }

  @Test
  @Krav("FX_R02.05")
  void aButtonOrActionTheGameDoesNotKnowIsLeftOutWithAWarningInTheLog() {
    // The settings' check cannot know the game's actions and buttons (docs/adr/0133), so a name
    // mistyped in the file is first met here.
    java.util.logging.Logger log = java.util.logging.Logger.getLogger(InputMapper.class.getName());
    List<String> warned = new java.util.ArrayList<>();
    java.util.logging.Handler kept =
        new java.util.logging.Handler() {
          @Override
          public void publish(java.util.logging.LogRecord entry) {
            warned.add(entry.getLevel() + " " + entry.getMessage());
          }

          @Override
          public void flush() {}

          @Override
          public void close() {}
        };
    log.addHandler(kept);
    try {
      InputMapper own =
          new InputMapper(
              InputMapperTest.shipped()
                  .withPadButtons(
                      List.of(Map.of(), Map.of(), Map.of("FIRE", "Z", "SKJUT", "Y"), Map.of())));
      assertEquals(
          List.of(PadControl.A, PadControl.RIGHT_BUMPER),
          own.gamepadControls(2, Action.FIRE),
          "fire keeps its default buttons");
      assertEquals(2, warned.size(), warned.toString());
      assertTrue(warned.stream().allMatch(line -> line.startsWith("WARNING ")), warned.toString());
      assertTrue(warned.stream().anyMatch(line -> line.contains("FIRE = Z")), warned.toString());
      assertTrue(warned.stream().anyMatch(line -> line.contains("SKJUT = Y")), warned.toString());
    } finally {
      log.removeHandler(kept);
    }
  }
}
