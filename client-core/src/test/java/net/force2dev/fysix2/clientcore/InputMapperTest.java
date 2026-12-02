package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.Action;
import net.force2dev.fysix2.clientcore.api.GamepadState;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.clientcore.api.MenuKey;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class InputMapperTest {

  static SettingsDef shipped() {
    Path file = Path.of(System.getProperty("fysix.assets")).resolve("data/settings.json");
    try (InputStream in = Files.newInputStream(file)) {
      return Formats.readSettings(in, "settings.json");
    } catch (IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  /** The shipped settings with one player's controls replaced. */
  static SettingsDef with(SettingsDef s, int player, SettingsDef.PlayerControlsDef controls) {
    List<SettingsDef.PlayerControlsDef> players = new ArrayList<>(s.players());
    players.set(player, controls);
    return new SettingsDef(
        s.formatVersion(),
        players,
        s.volumeAll(),
        s.volumeEffects(),
        s.volumeMusic(),
        s.volumeInterface(),
        s.fullscreen(),
        s.vsync(),
        s.effects(),
        s.predictedPath(),
        s.autoZoom(),
        s.zoom(),
        s.splitScreen(),
        s.language(),
        s.textScale());
  }

  private static PlayerInput input(InputMapper mapper, int player) {
    return mapper.source(player, player).inputFor(0, null);
  }

  @Test
  @Krav("FX_R02.14")
  void aOneOffActionHappensOncePerPressHoweverLongTheKeyIsHeld() {
    InputMapper mapper = new InputMapper(shipped());
    mapper.keyDown(".");
    // The keyboard repeats a held key; that is not a new press.
    mapper.keyDown(".");
    mapper.keyDown(".");
    assertTrue(mapper.takePress(0, Action.FIRE));
    assertFalse(mapper.takePress(0, Action.FIRE));
    assertTrue(mapper.isHeld(0, Action.FIRE));
    mapper.keyUp(".");
    assertFalse(mapper.isHeld(0, Action.FIRE));
    mapper.keyDown(".");
    assertTrue(mapper.takePress(0, Action.FIRE), "a new press after the key went up");
    mapper.keyDown("Escape");
    mapper.keyDown("Escape");
    assertTrue(mapper.takeMenuPress(MenuKey.BACK));
    assertFalse(mapper.takeMenuPress(MenuKey.BACK), "pausing once per press");
  }

  @Test
  @Krav({"FX_R02.06", "FX_R01.04"})
  void twoPlayersShareTheKeyboardEachWithTheirOwnKeys() {
    InputMapper mapper = new InputMapper(shipped());
    for (String key : List.of("Up", "Left", ".", "W", "D", "L-Shift")) {
      mapper.keyDown(key);
    }
    PlayerInput one = input(mapper, 0);
    PlayerInput two = input(mapper, 1);
    assertEquals(new PlayerInput(-1f, 1f, PlayerInput.BUTTON_FIRE, Float.NaN), one);
    assertEquals(new PlayerInput(1f, 1f, PlayerInput.BUTTON_FIRE, Float.NaN), two);
    mapper.keyUp("Up");
    assertEquals(0f, input(mapper, 0).thrust());
    assertEquals(1f, input(mapper, 1).thrust(), "the other player is untouched");
    assertEquals(List.of(), InputMapper.conflicts(shipped()));
  }

  @Test
  @Krav({"FX_R06.04.08", "FX_R02.05"})
  void theTetherHasAKeyOfItsOwnForEachPlayer() {
    InputMapper mapper = new InputMapper(shipped());
    mapper.keyDown("Enter");
    mapper.keyDown("F");
    assertTrue(input(mapper, 0).isHeld(PlayerInput.BUTTON_TETHER), "player 1's Enter");
    assertTrue(input(mapper, 1).isHeld(PlayerInput.BUTTON_TETHER), "player 2's F");
    assertFalse(input(mapper, 0).isHeld(PlayerInput.BUTTON_ABILITY), "not the ability's button");
    assertEquals("Enter", mapper.keyFor(0, Action.TETHER), "as the menus show it");
  }

  @Test
  @Krav({"FX_R02.05", "FX_R02.07"})
  void everyKeyCanBeChangedPerPlayerAndTheMenusShowTheKeysInForce() {
    SettingsDef shipped = shipped();
    InputMapper before = new InputMapper(shipped);
    assertEquals(".", before.keyFor(0, Action.FIRE));
    assertEquals("L-Shift", before.keyFor(1, Action.FIRE));
    // Player 3 is on a gamepad: it has no key, and the gamepad drives the fire (the menus then
    // name the gamepad, see GameSessionTest).
    assertEquals("–", before.keyFor(2, Action.FIRE));
    assertTrue(before.gamepadDrives(2, Action.FIRE));
    assertFalse(before.gamepadDrives(2, Action.RETRO), "a gamepad has no control to turn back");
    assertFalse(before.gamepadDrives(0, Action.FIRE), "player 1 is on the keyboard");
    Map<String, String> keys = new LinkedHashMap<>(shipped.players().get(1).keys());
    keys.put("FIRE", "Space");
    SettingsDef changed =
        with(shipped, 1, new SettingsDef.PlayerControlsDef("keyboard", "turn", keys));
    InputMapper after = new InputMapper(changed);
    assertEquals("Space", after.keyFor(1, Action.FIRE));
    after.keyDown("Space");
    assertTrue(after.isHeld(1, Action.FIRE));
    after.keyUp("Space");
    after.keyDown("L-Shift");
    assertFalse(after.isHeld(1, Action.FIRE), "the old key no longer fires");
    // A key given to two actions is reported, so that the settings can refuse it.
    keys.put("ABILITY", "Space");
    SettingsDef twice =
        with(shipped, 1, new SettingsDef.PlayerControlsDef("keyboard", "turn", keys));
    assertEquals(List.of("Space: player 2 FIRE, player 2 ABILITY"), InputMapper.conflicts(twice));
  }

  @Test
  @Krav("FX_R02.04")
  void aGamepadGivesThrottleWithoutStepsAndSteersByTurningOrByPointing() {
    SettingsDef shipped = shipped();
    // Player 3 points with the stick, as shipped; player 2 is given a gamepad that turns.
    SettingsDef s =
        with(shipped, 1, new SettingsDef.PlayerControlsDef("gamepad2", "turn", Map.of()));
    InputMapper mapper = new InputMapper(s);
    mapper.gamepad(1, new GamepadState(0f, 1f, 0.37f, true, false, false, false, false));
    PlayerInput pointing = input(mapper, 2);
    assertEquals(0.37f, pointing.thrust());
    assertEquals((float) (Math.PI / 2), pointing.aimAngle(), 1e-6);
    assertTrue(pointing.isHeld(PlayerInput.BUTTON_FIRE));
    mapper.gamepad(1, new GamepadState(0.3f, 0.2f, 0f, false, false, false, false, false));
    assertTrue(Float.isNaN(input(mapper, 2).aimAngle()), "a small push gives no direction");
    mapper.gamepad(2, new GamepadState(0.6f, 0f, 1f, false, true, false, false, false));
    PlayerInput turning = input(mapper, 1);
    assertEquals(0.6f, turning.turn());
    assertTrue(Float.isNaN(turning.aimAngle()));
    assertTrue(turning.isHeld(PlayerInput.BUTTON_ABILITY));
    mapper.gamepad(2, new GamepadState(0.1f, 0f, 0f, false, false, false, false, false));
    assertEquals(0f, input(mapper, 1).turn(), "inside the dead zone");
  }

  @Test
  @Krav("FX_R16.05")
  void theMenusAreReachedFromTheFixedKeysFromEveryPlayersKeysAndFromGamepads() {
    InputMapper mapper = new InputMapper(shipped());
    mapper.keyDown("Down");
    mapper.keyDown("Enter");
    mapper.keyDown("W");
    mapper.gamepad(1, new GamepadState(0f, 0f, 0f, false, false, false, false, true));
    assertTrue(mapper.takeMenuPress(MenuKey.DOWN));
    assertTrue(mapper.takeMenuPress(MenuKey.CONFIRM));
    assertTrue(mapper.takeMenuPress(MenuKey.UP), "player 2's thrust moves up");
    assertTrue(mapper.takeMenuPress(MenuKey.BACK), "the gamepad's back button");
    mapper.keyDown("Left");
    mapper.clearPresses();
    assertFalse(mapper.takeMenuPress(MenuKey.LEFT));
  }

  @Test
  @Krav("FX_R16.14")
  void theKeyTesterSeesEveryKeyHeldAtOnce() {
    InputMapper mapper = new InputMapper(shipped());
    for (String key : List.of("W", "A", "L-Shift", "Up", "Right", ".")) {
      mapper.keyDown(key);
    }
    assertEquals(List.of("W", "A", "L-Shift", "Up", "Right", "."), mapper.heldKeys());
    mapper.keyUp("A");
    assertEquals(List.of("W", "L-Shift", "Up", "Right", "."), mapper.heldKeys());
  }

  @Test
  @Krav("FX_R02.14")
  void aGamepadsBackButtonHeldDownPausesOnce() {
    InputMapper mapper = new InputMapper(shipped());
    GamepadState back = new GamepadState(0f, 0f, 0f, false, false, false, false, true);
    // The gamepad is read every frame; a button held for many frames is one press.
    mapper.gamepad(1, back);
    assertTrue(mapper.takeMenuPress(MenuKey.BACK));
    for (int frame = 0; frame < 10; frame++) {
      mapper.gamepad(1, back);
      assertFalse(mapper.takeMenuPress(MenuKey.BACK), "frame " + frame);
    }
    mapper.gamepad(1, GamepadState.IDLE);
    mapper.gamepad(1, back);
    assertTrue(mapper.takeMenuPress(MenuKey.BACK), "a new press after the button went up");
    // The confirm button and a push of the stick are one step each, however long they are held.
    GamepadState confirm = new GamepadState(0f, 0f, 0f, false, false, false, true, false);
    GamepadState up = new GamepadState(0f, 1f, 0f, false, false, false, false, false);
    GamepadState down = new GamepadState(0f, -1f, 0f, false, false, false, false, false);
    GamepadState right = new GamepadState(1f, 0f, 0f, false, false, false, false, false);
    GamepadState left = new GamepadState(-1f, 0f, 0f, false, false, false, false, false);
    java.util.Map<GamepadState, MenuKey> keys =
        java.util.Map.of(
            confirm, MenuKey.CONFIRM,
            up, MenuKey.UP,
            down, MenuKey.DOWN,
            right, MenuKey.RIGHT,
            left, MenuKey.LEFT);
    for (GamepadState held : List.of(confirm, up, down, right, left)) {
      mapper.gamepad(1, GamepadState.IDLE);
      mapper.clearPresses();
      mapper.gamepad(1, held);
      MenuKey key = keys.get(held);
      assertTrue(mapper.takeMenuPress(key), key + " pressed");
      for (int frame = 0; frame < 10; frame++) {
        mapper.gamepad(1, held);
        assertFalse(mapper.takeMenuPress(key), key + " held, frame " + frame);
      }
    }
  }

  @Test
  @Krav("FX_R02.15")
  void inADuelTheTurnAgainstTravelKeyAimsTheNoseStraightBackAlongTheMotion() {
    GameViewTest.Duel duel = new GameViewTest.Duel("tvillingarna", "modern", 2);
    duel.controls.set(1, new PlayerInput(0.4f, 1f, 0, Float.NaN));
    duel.frames(60);
    ShipState ship = duel.sim.view().ship(1);
    assertTrue(ship.speed() > 50, "moving: " + ship.speed());
    InputMapper mapper = new InputMapper(shipped());
    mapper.keyDown(shipped().players().get(1).keys().get("RETRO"));
    PlayerInput input = mapper.source(1, 1).inputFor(duel.sim.tick(), duel.sim.view());
    assertEquals(
        Math.atan2(-ship.velocityY(), -ship.velocityX()), input.aimAngle(), 1e-6, "straight back");
  }
}
