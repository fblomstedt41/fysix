package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.force2dev.fysix2.clientcore.api.GamepadState;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Thrust and the ability are held or toggled, as the player chooses in the settings (FX_R16.10,
 * docs/adr/0103): held, they act while the key or button is down; toggled, a press turns them on
 * and the next turns them off. The ability is toggled only where holding it means something, the
 * brake; the abilities that act once per press keep acting once per press.
 */
class HoldOrToggleTest {

  /** The shipped settings with thrust and the ability held or toggled. */
  static SettingsDef choosing(SettingsDef s, boolean thrust, boolean ability) {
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
        s.splitScreen(),
        s.language(),
        s.textScale(),
        s.colourVision(),
        s.fewerFlashes(),
        s.ghost(),
        s.grid(),
        thrust,
        ability);
  }

  private static float thrust(InputMapper mapper, int player) {
    return mapper.source(player, player).inputFor(0, null).thrust();
  }

  private static void tap(InputMapper mapper, String key) {
    mapper.keyDown(key);
    mapper.keyUp(key);
  }

  private static void pull(InputMapper mapper) {
    mapper.gamepad(1, InputMapperTest.pad(0f, 0f, 1f));
    mapper.gamepad(1, GamepadState.IDLE);
  }

  @Test
  @Krav("FX_R16.10")
  void heldTheEngineRunsWhileTheKeyIsDownAndToggledAPressTurnsItOnAndTheNextOff() {
    SettingsDef shipped = InputMapperTest.shipped();
    InputMapper held = new InputMapper(shipped);
    held.keyDown("Up");
    assertEquals(1f, thrust(held, 0));
    held.keyUp("Up");
    assertEquals(0f, thrust(held, 0), "held: off when let go");

    InputMapper toggled = new InputMapper(choosing(shipped, true, false));
    tap(toggled, "Up");
    assertEquals(1f, thrust(toggled, 0), "toggled: on after the key is let go");
    assertEquals(0f, thrust(toggled, 1), "player 2's engine is player 2's");
    tap(toggled, "Up");
    assertEquals(0f, thrust(toggled, 0), "toggled: the next press turns it off");

    // Player 3 is on gamepad 1: the throttle, pulled and let go.
    assertEquals("gamepad1", shipped.players().get(2).device());
    held.gamepad(1, InputMapperTest.pad(0f, 0f, 0.6f));
    assertEquals(0.6f, thrust(held, 2), 1e-6f, "held: the throttle as far as it is pulled");
    held.gamepad(1, GamepadState.IDLE);
    assertEquals(0f, thrust(held, 2));
    pull(toggled);
    assertEquals(1f, thrust(toggled, 2), "toggled: a pull turns the engine on");
    pull(toggled);
    assertEquals(0f, thrust(toggled, 2), "toggled: the next pull turns it off");
  }

  private static boolean ability(InputMapper mapper, GameViewTest.Duel duel) {
    PlayerInput input = mapper.source(0, 0).inputFor(duel.sim.tick(), duel.sim.view());
    return input.isHeld(PlayerInput.BUTTON_ABILITY);
  }

  @Test
  @Krav("FX_R16.10")
  void toggledTheBrakeStaysOnUntilTheNextPressAndAnAbilityOfOnePressActsAtEachPress() {
    SettingsDef toggling = choosing(InputMapperTest.shipped(), false, true);
    String key = toggling.players().get(0).keys().get("ABILITY");
    GameViewTest.Duel brake =
        new GameViewTest.Duel("tvillingarna", "modern", 2, toggling, Ability.BRAKE);
    InputMapper mapper = new InputMapper(toggling);
    tap(mapper, key);
    assertTrue(ability(mapper, brake), "the brake on after the key is let go");
    tap(mapper, key);
    assertFalse(ability(mapper, brake), "the next press turns it off");

    GameViewTest.Duel burner =
        new GameViewTest.Duel("tvillingarna", "modern", 2, toggling, Ability.AFTERBURNER);
    InputMapper once = new InputMapper(toggling);
    for (int press = 0; press < 2; press++) {
      once.keyDown(key);
      assertTrue(ability(once, burner), "press " + press + " reaches the ship");
      once.keyUp(key);
      assertFalse(ability(once, burner), "and is let go");
    }

    InputMapper held = new InputMapper(InputMapperTest.shipped());
    tap(held, key);
    assertFalse(ability(held, brake), "held: the brake is off when let go");
  }

  @Test
  @Krav({"FX_R16.10", "FX_R16.06"})
  void thrustAndTheAbilityAreChosenInTheSettingsAndActAtOnce() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.select("Inställningar");
    game.press("Enter");
    game.select("Gas");
    assertEquals("håll", game.value("Gas"));
    game.press("Right");
    assertEquals("växla", game.value("Gas"));
    game.select("Förmåga");
    assertEquals("håll", game.value("Förmåga"));
    game.press("Right");
    assertEquals("växla", game.value("Förmåga"));
    game.press("Escape");
    SettingsDef saved = game.saved.get(game.saved.size() - 1);
    assertTrue(saved.toggleThrust() && saved.toggleAbility(), "saved");
    tap(game.session.input(), "Up");
    assertEquals(1f, thrust(game.session.input(), 0), "the game's controls toggle at once");
  }

  /** A duel against no one, with thrust and the ability toggled, the ship's ability chosen. */
  private static GameSessionTest.Game toggledDuel(String equipment) {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            java.util.Map.of(),
            choosing(InputMapperTest.shipped(), true, true),
            System.getLogger("test"));
    game.press("Enter");
    if (equipment != null) {
      game.selectNth("   skepp och utrustning", 1);
      for (int i = 0; i < 24 && !game.value("   skepp och utrustning").contains(equipment); i++) {
        game.press("Right");
      }
      assertTrue(game.value("   skepp och utrustning").contains(equipment), equipment);
    }
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    return game;
  }

  @Test
  @Krav("FX_R16.10")
  void inAMatchAToggledEngineRunsAfterTheKeyIsLetGoAndStopsAtTheNextPress() {
    GameSessionTest.Game game = toggledDuel(null);
    for (int f = 0; f < 30; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    double still = game.session.view().ship(0).speed();
    game.press("Up");
    for (int f = 0; f < 60; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    assertTrue(game.session.view().ship(0).thrust() > 0, "the engine runs, the key let go");
    double faster = game.session.view().ship(0).speed();
    assertTrue(faster > still + 20, "the ship speeds up: " + still + " to " + faster);
    game.press("Up");
    game.session.frame(GameSessionTest.FRAME);
    assertEquals(0.0, game.session.view().ship(0).thrust(), "the next press stops it");
  }

  @Test
  @Krav("FX_R16.10")
  void inAMatchAToggledBrakeStaysOnAfterTheKeyIsLetGo() {
    GameSessionTest.Game game = toggledDuel("broms");
    assertEquals(Ability.BRAKE, game.session.view().status(0).ability());
    String key = InputMapperTest.shipped().players().get(0).keys().get("ABILITY");
    game.press(key);
    for (int f = 0; f < 10; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    assertTrue(game.session.view().status(0).braking(), "the brake on, the key let go");
    game.press(key);
    game.session.frame(GameSessionTest.FRAME);
    assertFalse(game.session.view().status(0).braking(), "the next press turns it off");
  }

  @Test
  @Krav("FX_R16.10")
  void aToggledEngineIsTurnedOffWhenTheScreenChangesSoItDoesNotRunOnAfterAPause() {
    GameSessionTest.Game game = toggledDuel(null);
    game.press("Up");
    for (int f = 0; f < 10; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    assertTrue(game.session.view().ship(0).thrust() > 0, "toggled on");
    game.press("Escape");
    game.press("Escape");
    for (int f = 0; f < 10; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    assertEquals(0.0, game.session.view().ship(0).thrust(), "off after the pause");
  }
}
