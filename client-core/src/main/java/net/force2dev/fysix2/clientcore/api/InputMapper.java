package net.force2dev.fysix2.clientcore.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.session.api.InputSource;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Turns keys and gamepads into the controls of up to four players, by the settings (FX_R02.05,
 * FX_R02.06). Keys are named as the window program names them, such as {@code "Left"} or {@code
 * "L-Shift"}.
 *
 * <p>Held actions act for as long as they are held; a press is reported once however long the key
 * is held, so pause, menu choices and other one-off actions happen once per press (FX_R02.14).
 */
public final class InputMapper {

  private static final System.Logger LOG = System.getLogger(InputMapper.class.getName());

  /** The most players at one computer. */
  public static final int PLAYERS = 4;

  /** A stick moved less than this is at rest. */
  static final float DEAD_ZONE = 0.2f;

  /** For "point there" steering the stick must be moved at least this far to give a direction. */
  static final float AIM_ZONE = 0.5f;

  /** Below this speed there is no direction of travel to turn against. */
  private static final double SLOWEST_RETRO = 1.0;

  /** The keys that move through the menus whatever the settings say. */
  private static final Map<String, MenuKey> MENU_KEYS = new LinkedHashMap<>();

  static {
    MENU_KEYS.put("Up", MenuKey.UP);
    MENU_KEYS.put("Down", MenuKey.DOWN);
    MENU_KEYS.put("Left", MenuKey.LEFT);
    MENU_KEYS.put("Right", MenuKey.RIGHT);
    MENU_KEYS.put("Enter", MenuKey.CONFIRM);
    MENU_KEYS.put("Space", MenuKey.CONFIRM);
    MENU_KEYS.put("Escape", MenuKey.BACK);
  }

  private final List<SettingsDef.PlayerControlsDef> players;
  private final List<Map<Action, String>> keys = new ArrayList<>();
  private final List<Set<Action>> held = new ArrayList<>();
  private final List<Set<Action>> pressed = new ArrayList<>();
  private final GamepadState[] pads = new GamepadState[PLAYERS];

  /** Each player's gamepad layout: the default, with the buttons the player chose (0133). */
  private final List<Map<Action, List<PadControl>>> padLayouts = new ArrayList<>();

  /** The button of each gamepad pressed last since it was asked, for choosing a new button. */
  private final PadControl[] padPressed = new PadControl[PLAYERS];

  private final Set<String> heldKeys = new LinkedHashSet<>();
  private final Set<MenuKey> menuPressed = EnumSet.noneOf(MenuKey.class);
  private String lastKey;

  /** Whether a gamepad was used since the last key, for the menus' help (FX_R16.19). */
  private boolean padLast;

  /** Whether a press turns thrust, and the ability that acts while held, on and the next off. */
  private final boolean toggleThrust;

  private final boolean toggleAbility;

  /** Each player's thrust and ability as toggled (FX_R16.10, docs/adr/0103). */
  private final boolean[] thrustOn = new boolean[PLAYERS];

  private final boolean[] abilityOn = new boolean[PLAYERS];

  /**
   * Creates the mapper for the players' controls in the settings.
   *
   * @param settings the settings
   */
  public InputMapper(SettingsDef settings) {
    this(settings, false);
  }

  /**
   * Creates the mapper for the players' controls in the settings, keeping which device steers the
   * menus, as when the settings change or a match ends (FX_R16.19, docs/adr/0103, addendum).
   *
   * @param settings the settings
   * @param padInUse whether a gamepad steered the menus last, as {@link #padInUse()} told before
   */
  public InputMapper(SettingsDef settings, boolean padInUse) {
    this.padLast = padInUse;
    this.players = settings.players();
    this.toggleThrust = settings.toggleThrust();
    this.toggleAbility = settings.toggleAbility();
    for (int p = 0; p < PLAYERS; p++) {
      Map<Action, String> map = new EnumMap<>(Action.class);
      for (Map.Entry<String, String> entry : players.get(p).keys().entrySet()) {
        Action action = action(entry.getKey());
        if (action != null) {
          map.put(action, entry.getValue());
        }
      }
      keys.add(map);
      padLayouts.add(
          ownPadLayout(p < settings.padButtons().size() ? settings.padButtons().get(p) : Map.of()));
      held.add(EnumSet.noneOf(Action.class));
      pressed.add(EnumSet.noneOf(Action.class));
      pads[p] = GamepadState.IDLE;
    }
  }

  private static Action action(String name) {
    for (Action action : Action.values()) {
      if (action.name().equals(name)) {
        return action;
      }
    }
    return null;
  }

  /**
   * Lists the names in the settings that are no action of the game, for example from a newer or
   * edited file. They are left out; the rest of the settings still hold.
   *
   * @param settings the settings
   * @return one line per unknown name, naming the player, for the log, such as {@code "player 1:
   *     JUMP"}
   */
  public static List<String> unknownActions(SettingsDef settings) {
    List<String> unknown = new ArrayList<>();
    for (int p = 0; p < settings.players().size(); p++) {
      for (String name : settings.players().get(p).keys().keySet()) {
        if (action(name) == null) {
          unknown.add("player " + (p + 1) + ": " + name);
        }
      }
    }
    return unknown;
  }

  /**
   * Takes the gamepads' state from the mapper this one replaces when the settings change, so that a
   * button or the stick held through the change does not count as pressed anew (docs/adr/0133).
   *
   * @param before the mapper this one replaces
   */
  public void holdPads(InputMapper before) {
    System.arraycopy(before.pads, 0, pads, 0, PLAYERS);
  }

  /**
   * Lists the keys that are given to more than one action, which would make one press do two
   * things.
   *
   * @param settings the settings
   * @return one line per key given twice, naming the players and the actions as the settings name
   *     them, such as {@code "Space: player 2 FIRE, player 2 ABILITY"}; empty when none is
   */
  public static List<String> conflicts(SettingsDef settings) {
    Map<String, List<String>> uses = new LinkedHashMap<>();
    for (int p = 0; p < settings.players().size(); p++) {
      for (Map.Entry<String, String> entry : settings.players().get(p).keys().entrySet()) {
        uses.computeIfAbsent(entry.getValue(), k -> new ArrayList<>())
            .add("player " + (p + 1) + " " + entry.getKey());
      }
    }
    List<String> conflicts = new ArrayList<>();
    for (Map.Entry<String, List<String>> entry : uses.entrySet()) {
      if (entry.getValue().size() > 1) {
        conflicts.add(entry.getKey() + ": " + String.join(", ", entry.getValue()));
      }
    }
    return conflicts;
  }

  /**
   * Reports that a key went down. A key that is already down, as when the keyboard repeats it,
   * changes nothing.
   *
   * @param key the key's name
   */
  public void keyDown(String key) {
    if (!heldKeys.add(key)) {
      return;
    }
    lastKey = key;
    padLast = false;
    MenuKey menu = MENU_KEYS.get(key);
    if (menu != null) {
      menuPressed.add(menu);
    }
    for (int p = 0; p < PLAYERS; p++) {
      if (!players.get(p).device().equals("keyboard")) {
        continue;
      }
      for (Map.Entry<Action, String> entry : keys.get(p).entrySet()) {
        if (entry.getValue().equals(key) && held.get(p).add(entry.getKey())) {
          pressed.get(p).add(entry.getKey());
          toggle(p, entry.getKey());
          MenuKey alias = menuAlias(entry.getKey());
          if (alias != null) {
            menuPressed.add(alias);
          }
        }
      }
    }
  }

  /**
   * Reports that a key went up.
   *
   * @param key the key's name
   */
  public void keyUp(String key) {
    heldKeys.remove(key);
    for (int p = 0; p < PLAYERS; p++) {
      for (Map.Entry<Action, String> entry : keys.get(p).entrySet()) {
        if (entry.getValue().equals(key)) {
          held.get(p).remove(entry.getKey());
        }
      }
    }
  }

  private static MenuKey menuAlias(Action action) {
    return switch (action) {
      case TURN_LEFT -> MenuKey.LEFT;
      case TURN_RIGHT -> MenuKey.RIGHT;
      case THRUST -> MenuKey.UP;
      case RETRO -> MenuKey.DOWN;
      case FIRE -> MenuKey.CONFIRM;
      default -> null;
    };
  }

  /**
   * Reports what a gamepad says now. Buttons pressed since the last report count as presses. In the
   * menus A chooses, Start goes back (and pauses a match), and the left stick steps; in a match the
   * layout of {@link #gamepadControls} holds.
   *
   * @param pad 1 to 4
   * @param state the pad's state
   */
  public void gamepad(int pad, GamepadState state) {
    GamepadState before = pads[pad - 1];
    pads[pad - 1] = state;
    // A button pressed or the stick tilted makes the gamepad the device in use (FX_R16.19).
    for (PadControl control : PadControl.values()) {
      if (newlyDown(state, before, control)) {
        padLast = true;
      }
    }
    for (PadControl control : PadControl.values()) {
      if (padChoosable(control) && newlyDown(state, before, control)) {
        padPressed[pad - 1] = control;
      }
    }
    if (newlyDown(state, before, PadControl.A)) {
      menuPressed.add(MenuKey.CONFIRM);
    }
    if (newlyDown(state, before, MENU_BACK)) {
      menuPressed.add(MenuKey.BACK);
    }
    // The stick moves through the menus: a push past the dead zone is one step.
    if (state.stickY() > AIM_ZONE && before.stickY() <= AIM_ZONE) {
      menuPressed.add(MenuKey.UP);
    }
    if (state.stickY() < -AIM_ZONE && before.stickY() >= -AIM_ZONE) {
      menuPressed.add(MenuKey.DOWN);
    }
    if (state.stickX() > AIM_ZONE && before.stickX() <= AIM_ZONE) {
      menuPressed.add(MenuKey.RIGHT);
    }
    if (state.stickX() < -AIM_ZONE && before.stickX() >= -AIM_ZONE) {
      menuPressed.add(MenuKey.LEFT);
    }
    for (int p = 0; p < PLAYERS; p++) {
      if (players.get(p).device().equals("gamepad" + pad)) {
        if (newlyDown(state, before, PadControl.RIGHT_TRIGGER)) {
          toggle(p, Action.THRUST);
        }
        for (Map.Entry<Action, List<PadControl>> entry : padLayouts.get(p).entrySet()) {
          if (BY_BUTTON.contains(entry.getKey())) {
            boolean down = false;
            for (PadControl control : entry.getValue()) {
              down |= isDown(state, control);
            }
            setHeld(p, entry.getKey(), down);
          }
        }
      }
    }
  }

  private static boolean newlyDown(GamepadState now, GamepadState before, PadControl control) {
    return isDown(now, control) && !isDown(before, control);
  }

  /** Whether a control is down: a button held, a trigger pulled or the stick tilted. */
  private static boolean isDown(GamepadState state, PadControl control) {
    return switch (control) {
      case LEFT_STICK -> Math.hypot(state.stickX(), state.stickY()) >= DEAD_ZONE;
      case RIGHT_TRIGGER -> state.rightTrigger() >= DEAD_ZONE;
      case LEFT_TRIGGER -> state.leftTrigger() >= HALF;
      default -> state.buttons().contains(control);
    };
  }

  /** A new press of thrust or the ability turns it on or off, where the settings toggle it. */
  private void toggle(int player, Action action) {
    if (action == Action.THRUST && toggleThrust) {
      thrustOn[player] = !thrustOn[player];
    }
    if (action == Action.ABILITY && toggleAbility) {
      abilityOn[player] = !abilityOn[player];
    }
  }

  private void setHeld(int player, Action action, boolean down) {
    if (down) {
      if (held.get(player).add(action)) {
        pressed.get(player).add(action);
        toggle(player, action);
      }
    } else {
      held.get(player).remove(action);
    }
  }

  /**
   * Tells whether a player holds an action.
   *
   * @param player 0 to 3
   * @param action the action
   * @return true while held
   */
  public boolean isHeld(int player, Action action) {
    return held.get(player).contains(action);
  }

  /**
   * Tells whether a player pressed an action since this was last asked; asking clears it.
   *
   * @param player 0 to 3
   * @param action the action
   * @return true once per press
   */
  public boolean takePress(int player, Action action) {
    return pressed.get(player).remove(action);
  }

  /**
   * Tells whether a menu key was pressed since this was last asked; asking clears it.
   *
   * @param key the menu key
   * @return true once per press
   */
  public boolean takeMenuPress(MenuKey key) {
    return menuPressed.remove(key);
  }

  /**
   * Turns off thrust and the ability where the settings toggle them (FX_R16.10, docs/adr/0103,
   * addendum), as when the screen changes, so that no engine runs on into the next screen.
   */
  public void releaseToggles() {
    java.util.Arrays.fill(thrustOn, false);
    java.util.Arrays.fill(abilityOn, false);
  }

  /**
   * Whether the menus are steered with a gamepad: a gamepad's button was pressed or its stick or a
   * trigger moved since the last key went down. The menus' help then names the gamepad's buttons
   * (FX_R16.19, docs/adr/0103).
   *
   * @return true after a gamepad was used, false at the start and after a key
   */
  public boolean padInUse() {
    return padLast;
  }

  /**
   * The key that went down last since this was asked, for choosing a new key in the settings;
   * asking clears it.
   *
   * @return the key's name, or null when none went down
   */
  public String takeKeyPress() {
    String key = lastKey;
    lastKey = null;
    return key;
  }

  /**
   * The button of a gamepad pressed last since this was asked, for choosing a new button in the
   * settings (FX_R02.05, docs/adr/0133); asking clears it. The stick, the throttle and Start are
   * not counted: see {@link #padChoosable}.
   *
   * @param pad 1 to 4
   * @return the button, or null when none was pressed
   */
  public PadControl takePadPress(int pad) {
    PadControl button = padPressed[pad - 1];
    padPressed[pad - 1] = null;
    return button;
  }

  /** Forgets every press not yet asked about, for example when a screen changes. */
  public void clearPresses() {
    lastKey = null;
    java.util.Arrays.fill(padPressed, null);
    menuPressed.clear();
    for (Set<Action> set : pressed) {
      set.clear();
    }
  }

  /**
   * The keys held down right now, in the order they went down, for the key tester (FX_R16.14).
   *
   * @return the key names
   */
  public List<String> heldKeys() {
    return List.copyOf(heldKeys);
  }

  /**
   * Which controls of a gamepad drive each action in a match by default (docs/adr/0095): the left
   * stick steers, the right trigger gives gas, and the rest are buttons. An action with two
   * controls is driven by either. Fixed at start-up: the map cannot be changed, and its lists are
   * immutable. A player's own buttons change it for that player, see {@link #ownPadLayout}.
   */
  private static final Map<Action, List<PadControl>> PAD_LAYOUT = padLayout();

  private static Map<Action, List<PadControl>> padLayout() {
    Map<Action, List<PadControl>> layout = new EnumMap<>(Action.class);
    layout.put(Action.TURN_LEFT, List.of(PadControl.LEFT_STICK));
    layout.put(Action.TURN_RIGHT, List.of(PadControl.LEFT_STICK));
    layout.put(Action.THRUST, List.of(PadControl.RIGHT_TRIGGER));
    layout.put(Action.RETRO, List.of(PadControl.LEFT_STICK_PRESS));
    layout.put(Action.FIRE, List.of(PadControl.A, PadControl.RIGHT_BUMPER));
    layout.put(Action.ABILITY, List.of(PadControl.B, PadControl.LEFT_BUMPER));
    layout.put(Action.SECONDARY, List.of(PadControl.X));
    layout.put(Action.TETHER, List.of(PadControl.LEFT_TRIGGER));
    layout.put(Action.ZOOM_FULL, List.of(PadControl.Y));
    layout.put(Action.ZOOM_IN, List.of(PadControl.DPAD_UP));
    layout.put(Action.ZOOM_OUT, List.of(PadControl.DPAD_DOWN));
    layout.put(Action.SIDE_LEFT, List.of(PadControl.DPAD_LEFT));
    layout.put(Action.SIDE_RIGHT, List.of(PadControl.DPAD_RIGHT));
    layout.put(Action.MAP, List.of(PadControl.BACK));
    return Collections.unmodifiableMap(layout);
  }

  /**
   * A player's gamepad layout: the default, where each action the player chose a button for has
   * that button alone, and no other action keeps it (FX_R02.05, docs/adr/0133). A name that is no
   * action, an action the stick or the throttle drives, and a control no player can choose are left
   * out; a name of no action or no button is logged as a warning, for the settings' check cannot
   * know them.
   *
   * @param chosen the buttons the player chose, by the action's name and the button's
   * @return the layout, which cannot be changed
   */
  private static Map<Action, List<PadControl>> ownPadLayout(Map<String, String> chosen) {
    Map<Action, PadControl> own = new EnumMap<>(Action.class);
    for (Map.Entry<String, String> entry : chosen.entrySet()) {
      Action action = action(entry.getKey());
      PadControl button = control(entry.getValue());
      if (action == null || button == null) {
        LOG.log(
            System.Logger.Level.WARNING,
            "okänd handling eller knapp i inställningarna, utelämnad: "
                + entry.getKey()
                + " = "
                + entry.getValue());
      }
      if (action != null && padRebindable(action) && button != null && padChoosable(button)) {
        own.put(action, button);
      }
    }
    Map<Action, List<PadControl>> layout = new EnumMap<>(Action.class);
    for (Map.Entry<Action, List<PadControl>> entry : PAD_LAYOUT.entrySet()) {
      PadControl mine = own.get(entry.getKey());
      List<PadControl> controls = new ArrayList<>();
      if (mine != null) {
        controls.add(mine);
      } else {
        for (PadControl control : entry.getValue()) {
          if (!own.containsValue(control)) {
            controls.add(control);
          }
        }
      }
      layout.put(entry.getKey(), List.copyOf(controls));
    }
    return Collections.unmodifiableMap(layout);
  }

  private static PadControl control(String name) {
    for (PadControl control : PadControl.values()) {
      if (control.name().equals(name)) {
        return control;
      }
    }
    return null;
  }

  /**
   * Whether a player can choose the gamepad button for an action (FX_R02.05, docs/adr/0133): the
   * actions a button drives; the stick steers and the right trigger gives gas.
   *
   * @param action the action
   * @return true for an action driven by a button
   */
  public static boolean padRebindable(Action action) {
    return BY_BUTTON.contains(action);
  }

  /**
   * Whether a player can give a control of the gamepad to an action: every button and the left
   * trigger, but not the stick and the right trigger, which act through numbers, and not Start,
   * which goes back in the menus and pauses a match (docs/adr/0133).
   *
   * @param control the control
   * @return true when it can be chosen
   */
  public static boolean padChoosable(PadControl control) {
    return control != PadControl.LEFT_STICK
        && control != PadControl.RIGHT_TRIGGER
        && control != MENU_BACK;
  }

  /**
   * The actions a gamepad drives by its buttons; the stick and the throttle act through numbers.
   */
  private static final Set<Action> BY_BUTTON =
      EnumSet.complementOf(EnumSet.of(Action.TURN_LEFT, Action.TURN_RIGHT, Action.THRUST));

  /** The button that goes back in the menus and pauses a match. */
  private static final PadControl MENU_BACK = PadControl.START;

  /** A trigger pulled this far counts as pressed. */
  private static final float HALF = 0.5f;

  /**
   * The key a player has for an action, as the menus show it (FX_R02.07).
   *
   * @param player 0 to 3
   * @param action the action
   * @return the key's name, or "–" when there is none; a player on a gamepad has no keys, see
   *     {@link #gamepadDrives}
   */
  public String keyFor(int player, Action action) {
    if (!players.get(player).device().equals("keyboard")) {
      return "–";
    }
    return keys.get(player).getOrDefault(action, "–");
  }

  /**
   * Tells whether a player's gamepad drives an action, which the menus then show instead of a key
   * (FX_R02.07).
   *
   * @param player 0 to 3
   * @param action the action
   * @return true when the player uses a gamepad and the gamepad has a control for the action
   */
  public boolean gamepadDrives(int player, Action action) {
    return !gamepadControls(player, action).isEmpty();
  }

  /**
   * The controls of a player's gamepad that drive an action, as the menus show them (FX_R02.07).
   *
   * @param player 0 to 3
   * @param action the action
   * @return the controls, either of which drives it, by the player's own layout (docs/adr/0133);
   *     empty for a player on the keyboard
   */
  public List<PadControl> gamepadControls(int player, Action action) {
    if (players.get(player).device().equals("keyboard")) {
      return List.of();
    }
    return padLayouts.get(player).getOrDefault(action, List.of());
  }

  /**
   * The controls of a gamepad that are down right now, in the order of {@link PadControl}, for the
   * key tester: the stick when tilted, a trigger when pulled.
   *
   * @param pad 1 to 4
   * @return the controls
   */
  public List<PadControl> heldPadControls(int pad) {
    List<PadControl> down = new ArrayList<>();
    for (PadControl control : PadControl.values()) {
      if (isDown(pads[pad - 1], control)) {
        down.add(control);
      }
    }
    return down;
  }

  /**
   * The controls of one player as an input source for its slot in a match.
   *
   * @param player 0 to 3
   * @param slot the slot the player flies
   * @return the source
   */
  public InputSource source(int player, int slot) {
    return (tick, view) -> input(player, slot, view);
  }

  private PlayerInput input(int player, int slot, WorldView view) {
    Set<Action> now = held.get(player);
    // Toggled, the brake, the one ability that acts while held, stays on from one press to the
    // next; an ability that acts once per press reaches the ship at each press (docs/adr/0103).
    boolean holds = actsWhileHeld(view, slot);
    if (!holds) {
      // A ship whose ability acts once per press keeps nothing toggled, so that the brake, taken
      // at an equipment pad, starts off.
      abilityOn[player] = false;
    }
    boolean ability = (toggleAbility && holds) ? abilityOn[player] : now.contains(Action.ABILITY);
    int buttons =
        (now.contains(Action.FIRE) ? PlayerInput.BUTTON_FIRE : 0)
            | (ability ? PlayerInput.BUTTON_ABILITY : 0)
            | (now.contains(Action.SECONDARY) ? PlayerInput.BUTTON_SECONDARY : 0)
            | (now.contains(Action.TETHER) ? PlayerInput.BUTTON_TETHER : 0)
            | (now.contains(Action.SIDE_LEFT) ? PlayerInput.BUTTON_SIDE_LEFT : 0)
            | (now.contains(Action.SIDE_RIGHT) ? PlayerInput.BUTTON_SIDE_RIGHT : 0);
    SettingsDef.PlayerControlsDef controls = players.get(player);
    boolean retro = now.contains(Action.RETRO);
    if (controls.device().startsWith("gamepad")) {
      GamepadState pad = pads[Integer.parseInt(controls.device().substring(7)) - 1];
      float throttle =
          toggleThrust
              ? (thrustOn[player] ? 1f : 0f)
              : Math.max(0f, Math.min(1f, pad.rightTrigger()));
      if (controls.steering().equals("point")) {
        // The stick points; at rest, the retro button turns the nose against the travel.
        double length = Math.hypot(pad.stickX(), pad.stickY());
        float aim =
            length >= AIM_ZONE
                ? (float) Math.atan2(pad.stickY(), pad.stickX())
                : retro ? against(view, slot) : Float.NaN;
        return new PlayerInput(0f, throttle, buttons, aim);
      }
      float turn =
          Math.abs(pad.stickX()) < DEAD_ZONE ? 0f : Math.max(-1f, Math.min(1f, pad.stickX()));
      float aim = retro && turn == 0f ? against(view, slot) : Float.NaN;
      return new PlayerInput(turn, throttle, buttons, aim);
    }
    float turn =
        (now.contains(Action.TURN_RIGHT) ? 1f : 0f) - (now.contains(Action.TURN_LEFT) ? 1f : 0f);
    float aim = retro && turn == 0f ? against(view, slot) : Float.NaN;
    boolean thrust = toggleThrust ? thrustOn[player] : now.contains(Action.THRUST);
    return new PlayerInput(turn, thrust ? 1f : 0f, buttons, aim);
  }

  /** Whether the ability of the ship in a slot acts while its button is held: the brake. */
  private static boolean actsWhileHeld(WorldView view, int slot) {
    return view != null
        && slot < view.shipCount()
        && view.status(slot).ability() == net.force2dev.fysix2.sim.api.Ability.BRAKE;
  }

  /** The direction against a ship's travel, or none when it is all but still (FX_R02.15). */
  private static float against(WorldView view, int slot) {
    if (view == null) {
      return Float.NaN;
    }
    ShipState ship = view.ship(slot);
    return ship.speed() > SLOWEST_RETRO
        ? (float) Math.atan2(-ship.velocityY(), -ship.velocityX())
        : Float.NaN;
  }
}
