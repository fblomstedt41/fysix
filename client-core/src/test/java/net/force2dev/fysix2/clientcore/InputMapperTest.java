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
import net.force2dev.fysix2.clientcore.api.PadControl;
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

  /**
   * A gamepad with its stick, its right trigger and the buttons held; the left trigger released.
   */
  static GamepadState pad(float stickX, float stickY, float rightTrigger, PadControl... buttons) {
    return new GamepadState(
        stickX,
        stickY,
        0f,
        rightTrigger,
        List.of(buttons).isEmpty()
            ? java.util.EnumSet.noneOf(PadControl.class)
            : java.util.EnumSet.copyOf(List.of(buttons)));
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
  @Krav({"FX_R03.14", "FX_R02.05"})
  void theSideThrustersHaveAKeyOfTheirOwnForEachSideAndEachPlayer() {
    InputMapper mapper = new InputMapper(shipped());
    mapper.keyDown("O");
    mapper.keyDown("C");
    assertEquals(PlayerInput.BUTTON_SIDE_LEFT, input(mapper, 0).buttons(), "player 1's O");
    assertEquals(PlayerInput.BUTTON_SIDE_RIGHT, input(mapper, 1).buttons(), "player 2's C");
    mapper.keyUp("O");
    mapper.keyDown("P");
    assertEquals(PlayerInput.BUTTON_SIDE_RIGHT, input(mapper, 0).buttons(), "player 1's P");
    mapper.keyDown("Z");
    assertEquals(
        PlayerInput.BUTTON_SIDE_LEFT | PlayerInput.BUTTON_SIDE_RIGHT,
        input(mapper, 1).buttons(),
        "player 2's Z with C: both, which push neither way");
    assertEquals("O", mapper.keyFor(0, Action.SIDE_LEFT), "as the menus show it");
    assertEquals("Z", mapper.keyFor(1, Action.SIDE_LEFT));
    assertEquals(List.of(), InputMapper.conflicts(shipped()));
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
    assertTrue(before.gamepadDrives(2, Action.RETRO), "a gamepad drives every action");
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
    mapper.gamepad(1, pad(0f, 1f, 0.37f, PadControl.A));
    PlayerInput pointing = input(mapper, 2);
    assertEquals(0.37f, pointing.thrust());
    assertEquals((float) (Math.PI / 2), pointing.aimAngle(), 1e-6);
    assertTrue(pointing.isHeld(PlayerInput.BUTTON_FIRE));
    mapper.gamepad(1, pad(0.3f, 0.2f, 0f));
    assertTrue(Float.isNaN(input(mapper, 2).aimAngle()), "a small push gives no direction");
    mapper.gamepad(2, pad(0.6f, 0f, 1f, PadControl.B));
    PlayerInput turning = input(mapper, 1);
    assertEquals(0.6f, turning.turn());
    assertTrue(Float.isNaN(turning.aimAngle()));
    assertTrue(turning.isHeld(PlayerInput.BUTTON_ABILITY));
    mapper.gamepad(2, pad(0.1f, 0f, 0f));
    assertEquals(0f, input(mapper, 1).turn(), "inside the dead zone");
  }

  @Test
  @Krav("FX_R02.06")
  void everyActionAKeyboardPlayerHasReachesTheShipFromAGamepad() {
    // A moving ship in slot 1, for turning against the travel.
    GameViewTest.Duel duel = new GameViewTest.Duel("tvillingarna", "modern", 2);
    duel.controls.set(1, new PlayerInput(0.4f, 1f, 0, Float.NaN));
    duel.frames(60);
    ShipState ship = duel.sim.view().ship(1);
    assertTrue(ship.speed() > 50, "moving: " + ship.speed());
    float back = (float) Math.atan2(-ship.velocityY(), -ship.velocityX());
    // Player 3 is on gamepad 1; it is given turning, as player 4 keeps the shipped pointing.
    SettingsDef s =
        with(shipped(), 2, new SettingsDef.PlayerControlsDef("gamepad1", "turn", Map.of()));
    GamepadState leftTrigger =
        new GamepadState(0f, 0f, 1f, 0f, java.util.EnumSet.noneOf(PadControl.class));
    for (Action action : Action.values()) {
      GamepadState state =
          switch (action) {
            case TURN_LEFT -> pad(-1f, 0f, 0f);
            case TURN_RIGHT -> pad(1f, 0f, 0f);
            case THRUST -> pad(0f, 0f, 1f);
            case RETRO -> pad(0f, 0f, 0f, PadControl.LEFT_STICK_PRESS);
            case FIRE -> pad(0f, 0f, 0f, PadControl.A);
            case ABILITY -> pad(0f, 0f, 0f, PadControl.B);
            case SECONDARY -> pad(0f, 0f, 0f, PadControl.X);
            case TETHER -> leftTrigger;
            case SIDE_LEFT -> pad(0f, 0f, 0f, PadControl.DPAD_LEFT);
            case SIDE_RIGHT -> pad(0f, 0f, 0f, PadControl.DPAD_RIGHT);
            case ZOOM_FULL -> pad(0f, 0f, 0f, PadControl.Y);
            case ZOOM_IN -> pad(0f, 0f, 0f, PadControl.DPAD_UP);
            case ZOOM_OUT -> pad(0f, 0f, 0f, PadControl.DPAD_DOWN);
            case MAP -> pad(0f, 0f, 0f, PadControl.BACK);
          };
      InputMapper mapper = new InputMapper(s);
      mapper.gamepad(1, state);
      // What the ship is given, as the match asks for it.
      PlayerInput in = mapper.source(2, 1).inputFor(duel.sim.tick(), duel.sim.view());
      String what = action + " from " + state;
      switch (action) {
        case TURN_LEFT -> assertEquals(-1f, in.turn(), what);
        case TURN_RIGHT -> assertEquals(1f, in.turn(), what);
        case THRUST -> assertEquals(1f, in.thrust(), what);
        case RETRO -> assertEquals(back, in.aimAngle(), 1e-6, what);
        case FIRE -> assertEquals(PlayerInput.BUTTON_FIRE, in.buttons(), what);
        case ABILITY -> assertEquals(PlayerInput.BUTTON_ABILITY, in.buttons(), what);
        case SECONDARY -> assertEquals(PlayerInput.BUTTON_SECONDARY, in.buttons(), what);
        case TETHER -> assertEquals(PlayerInput.BUTTON_TETHER, in.buttons(), what);
        case SIDE_LEFT -> assertEquals(PlayerInput.BUTTON_SIDE_LEFT, in.buttons(), what);
        case SIDE_RIGHT -> assertEquals(PlayerInput.BUTTON_SIDE_RIGHT, in.buttons(), what);
        // The view's actions: the picture asks whether they are held.
        case ZOOM_FULL, ZOOM_IN, ZOOM_OUT, MAP -> assertEquals(0, in.buttons(), what);
      }
      if (action != Action.TURN_LEFT && action != Action.TURN_RIGHT && action != Action.THRUST) {
        assertTrue(mapper.isHeld(2, action), what + " held");
        assertTrue(mapper.takePress(2, action), what + " pressed");
        for (Action other : Action.values()) {
          assertEquals(other == action, mapper.isHeld(2, other), what + ": " + other);
        }
      }
      for (int player : List.of(0, 1, 3)) {
        for (Action other : Action.values()) {
          assertFalse(mapper.isHeld(player, other), what + " reaches player " + (player + 1));
        }
      }
      mapper.gamepad(1, GamepadState.IDLE);
      assertEquals(
          new PlayerInput(0f, 0f, 0, Float.NaN),
          mapper.source(2, 1).inputFor(duel.sim.tick(), duel.sim.view()),
          what + ", let go");
    }
    // The second button of the fire and of the ability.
    InputMapper mapper = new InputMapper(s);
    mapper.gamepad(1, pad(0f, 0f, 0f, PadControl.RIGHT_BUMPER, PadControl.LEFT_BUMPER));
    assertEquals(
        PlayerInput.BUTTON_FIRE | PlayerInput.BUTTON_ABILITY,
        mapper.source(2, 1).inputFor(duel.sim.tick(), duel.sim.view()).buttons());
    // The map's button does not pause the match; Start does.
    mapper.clearPresses();
    mapper.gamepad(1, pad(0f, 0f, 0f, PadControl.BACK));
    assertFalse(mapper.takeMenuPress(MenuKey.BACK), "Back shows the map, it does not pause");
    // Player 4 points with the stick: with the stick at rest, the stick's press turns back.
    mapper.gamepad(2, pad(0.1f, 0.1f, 0f, PadControl.LEFT_STICK_PRESS));
    assertEquals(
        back,
        mapper.source(3, 1).inputFor(duel.sim.tick(), duel.sim.view()).aimAngle(),
        1e-6,
        "pointing, the stick at rest");
    mapper.gamepad(2, pad(0f, 1f, 0f, PadControl.LEFT_STICK_PRESS));
    assertEquals(
        (float) (Math.PI / 2),
        mapper.source(3, 1).inputFor(duel.sim.tick(), duel.sim.view()).aimAngle(),
        1e-6,
        "the stick pointing wins");
  }

  @Test
  @Krav({"FX_R16.05", "FX_R02.05"})
  void theMenusAreReachedFromTheFixedKeysFromEveryPlayersKeysAndFromGamepads() {
    InputMapper mapper = new InputMapper(shipped());
    mapper.keyDown("Down");
    mapper.keyDown("Enter");
    mapper.keyDown("W");
    mapper.gamepad(1, pad(0f, 0f, 0f, PadControl.START));
    assertTrue(mapper.takeMenuPress(MenuKey.DOWN));
    assertTrue(mapper.takeMenuPress(MenuKey.CONFIRM));
    assertTrue(mapper.takeMenuPress(MenuKey.UP), "player 2's thrust moves up");
    assertTrue(mapper.takeMenuPress(MenuKey.BACK), "the gamepad's Start button");
    mapper.keyDown("Left");
    mapper.clearPresses();
    assertFalse(mapper.takeMenuPress(MenuKey.LEFT));
  }

  @Test
  @Krav("FX_R02.05")
  void theMenuKeysStayFixedWhateverThePlayersBindAndWhereverTheyPlay() {
    // Player 1 puts its thrust, fire and turns on the menu keys; player 2 plays on a gamepad and
    // has no keys. Arrows, Enter, space and Esc still reach the menus, each as itself.
    Map<String, String> taken = new LinkedHashMap<>();
    taken.put("THRUST", "Escape");
    taken.put("FIRE", "Space");
    taken.put("TURN_LEFT", "Enter");
    taken.put("TURN_RIGHT", "Down");
    SettingsDef settings =
        with(
            with(shipped(), 0, new SettingsDef.PlayerControlsDef("keyboard", "turn", taken)),
            1,
            new SettingsDef.PlayerControlsDef("gamepad1", "point", Map.of()));
    Map<String, MenuKey> fixed = new LinkedHashMap<>();
    fixed.put("Up", MenuKey.UP);
    fixed.put("Down", MenuKey.DOWN);
    fixed.put("Left", MenuKey.LEFT);
    fixed.put("Right", MenuKey.RIGHT);
    fixed.put("Enter", MenuKey.CONFIRM);
    fixed.put("Space", MenuKey.CONFIRM);
    fixed.put("Escape", MenuKey.BACK);
    for (Map.Entry<String, MenuKey> key : fixed.entrySet()) {
      InputMapper mapper = new InputMapper(settings);
      mapper.keyDown(key.getKey());
      assertTrue(mapper.takeMenuPress(key.getValue()), key.getKey() + " is " + key.getValue());
    }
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
  void aGamepadsStartButtonHeldDownPausesOnce() {
    InputMapper mapper = new InputMapper(shipped());
    GamepadState back = pad(0f, 0f, 0f, PadControl.START);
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
    GamepadState confirm = pad(0f, 0f, 0f, PadControl.A);
    GamepadState up = pad(0f, 1f, 0f);
    GamepadState down = pad(0f, -1f, 0f);
    GamepadState right = pad(1f, 0f, 0f);
    GamepadState left = pad(-1f, 0f, 0f);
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
