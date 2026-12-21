package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.Action;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.clientcore.api.MenuGroup;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.clientcore.api.PadControl;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.SettingsDef;

/**
 * Changes the settings from the menus (FX_R16.06). Every change gives a new set of settings, which
 * takes effect at once.
 */
public final class SettingsEditor {

  /** The row of the window's size, in the picture's group (FX_R16.06, docs/adr/0133). */
  static final int WINDOW_SIZE = 5;

  /** The row of the colours for the player's colour vision (FX_R16.10). */
  static final int COLOUR_VISION = 16;

  /** The row of fewer flashes (FX_R16.10). */
  static final int FEWER_FLASHES = 17;

  /** The row that chooses whether thrust is held or toggled (FX_R16.10, docs/adr/0103). */
  static final int TOGGLE_THRUST = 18;

  /** The row that chooses whether the ability is held or toggled. */
  static final int TOGGLE_ABILITY = 19;

  /** The row of the ghost of the best lap in a race (FX_R09.06, docs/adr/0106). */
  static final int GHOST = 20;

  /** The row of the background grid (FX_R14.10). */
  static final int GRID = 21;

  /** The rows of the settings menu that open another menu. */
  static final int CONTROLS_FIRST = 22;

  /** The row of the language, after the controls of each player and the key tester. */
  static final int LANGUAGE = CONTROLS_FIRST + InputMapper.PLAYERS + 1;

  private static final String[] DEVICES = {
    "keyboard", "gamepad1", "gamepad2", "gamepad3", "gamepad4"
  };

  private SettingsEditor() {}

  private static String percent(double share, Texts texts) {
    return texts.format("value.percent", Math.round(share * 100));
  }

  private static String holdOrToggle(boolean toggle, Texts texts) {
    return toggle ? texts.get("value.toggle") : texts.get("value.hold");
  }

  private static String onOff(boolean on, Texts texts) {
    return on ? texts.get("value.on") : texts.get("value.off");
  }

  /** The rows of the settings menu, in the language in force. */
  static List<MenuRow> rows(SettingsDef s, Texts texts) {
    List<MenuRow> rows = new ArrayList<>();
    rows.add(new MenuRow(texts.get("settings.volumeAll"), percent(s.volumeAll(), texts), true));
    rows.add(
        new MenuRow(texts.get("settings.volumeEffects"), percent(s.volumeEffects(), texts), true));
    rows.add(new MenuRow(texts.get("settings.volumeMusic"), percent(s.volumeMusic(), texts), true));
    rows.add(
        new MenuRow(
            texts.get("settings.volumeInterface"), percent(s.volumeInterface(), texts), true));
    rows.add(new MenuRow(texts.get("settings.fullscreen"), onOff(s.fullscreen(), texts), true));
    rows.add(
        new MenuRow(texts.get("settings.windowSize"), windowSize(s.windowSize(), texts), true));
    rows.add(new MenuRow(texts.get("settings.vsync"), onOff(s.vsync(), texts), true));
    rows.add(new MenuRow(texts.get("settings.distortion"), percent(s.distortion(), texts), true));
    rows.add(new MenuRow(texts.get("settings.shake"), percent(s.shake(), texts), true));
    rows.add(new MenuRow(texts.get("settings.flashes"), percent(s.flashes(), texts), true));
    rows.add(new MenuRow(texts.get("settings.particles"), percent(s.particles(), texts), true));
    rows.add(
        new MenuRow(texts.get("settings.predictedPath"), onOff(s.predictedPath(), texts), true));
    rows.add(new MenuRow(texts.get("settings.autoZoom"), onOff(s.autoZoom(), texts), true));
    rows.add(new MenuRow(texts.get("settings.zoom"), Texts.number(s.zoom(), 2), true));
    rows.add(new MenuRow(texts.get("settings.splitScreen"), onOff(s.splitScreen(), texts), true));
    rows.add(new MenuRow(texts.get("settings.textSize"), percent(s.textScale(), texts), true));
    rows.add(
        new MenuRow(
            texts.get("settings.colourVision"), texts.get(visionKey(s.colourVision())), true));
    rows.add(new MenuRow(texts.get("settings.fewerFlashes"), onOff(s.fewerFlashes(), texts), true));
    rows.add(
        new MenuRow(texts.get("settings.thrust"), holdOrToggle(s.toggleThrust(), texts), true));
    rows.add(
        new MenuRow(texts.get("settings.ability"), holdOrToggle(s.toggleAbility(), texts), true));
    rows.add(new MenuRow(texts.get("settings.ghost"), onOff(s.ghost(), texts), true));
    rows.add(new MenuRow(texts.get("settings.grid"), onOff(s.grid(), texts), true));
    for (int p = 0; p < InputMapper.PLAYERS; p++) {
      rows.add(
          new MenuRow(
              texts.format("controls.title", p + 1), device(s.players().get(p), texts), true));
    }
    rows.add(new MenuRow(texts.get("keyTest.title"), "", true));
    rows.add(new MenuRow(texts.get("settings.language"), texts.get("language.name"), true));
    rows.add(new MenuRow(texts.get("menu.back"), "", true));
    // Each row in its group, and those that left and right change marked so (docs/adr/0125); the
    // rows of the players' controls open their pages, and the last goes back.
    List<MenuRow> grouped = new ArrayList<>();
    for (int r = 0; r < rows.size() - 1; r++) {
      MenuRow row = rows.get(r).in(GROUP_OF[r]);
      boolean opens = r >= CONTROLS_FIRST && r < LANGUAGE;
      grouped.add(opens ? row : row.as(MenuRow.Kind.SETTING));
    }
    grouped.add(rows.get(rows.size() - 1));
    return grouped;
  }

  /**
   * The group of each row of the settings but the last: the sound, the picture, the camera, what
   * makes the game easier to read with the language, the play, and the controls.
   */
  private static final int[] GROUP_OF = {
    0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 3, 3, 3, 4, 4, 4, 4, 5, 5, 5, 5, 5, 3
  };

  /** The keys of the groups' captions, in the order of {@link #GROUP_OF}. */
  private static final List<String> GROUP_KEYS =
      List.of(
          "settings.sound",
          "settings.picture",
          "settings.camera",
          "settings.reading",
          "settings.play",
          "settings.controls");

  /**
   * The groups of the settings' rows (docs/adr/0125).
   *
   * @param texts the interface's texts
   * @return the groups
   */
  static List<MenuGroup> groups(Texts texts) {
    List<MenuGroup> groups = new ArrayList<>();
    for (String key : GROUP_KEYS) {
      groups.add(new MenuGroup(texts.get(key), Palette.SOLID));
    }
    return groups;
  }

  /**
   * A window size as the menu shows it: its width by its height, or the screen's size
   * (docs/adr/0133).
   */
  static String windowSize(String size, Texts texts) {
    return size.equals(SettingsDef.SCREEN_WINDOW)
        ? texts.get("value.screenSize")
        : size.replace("x", " × ");
  }

  /** The key of the name of a choice of colours for colour vision (FX_R16.10). */
  private static String visionKey(String vision) {
    return switch (vision) {
      case "redGreen" -> "vision.redGreen";
      case "blueYellow" -> "vision.blueYellow";
      default -> "vision.normal";
    };
  }

  static String device(SettingsDef.PlayerControlsDef player, Texts texts) {
    return player.device().equals("keyboard")
        ? texts.get("device.keyboard")
        : texts.format("device.gamepad", player.device().substring(7));
  }

  /** The controls of a gamepad by their names, either of them, or "–" when there is none. */
  static String padNames(List<PadControl> controls, Texts texts) {
    if (controls.isEmpty()) {
      return "–";
    }
    List<String> names = new ArrayList<>();
    for (PadControl control : controls) {
      names.add(texts.get(padKey(control)));
    }
    return String.join(" / ", names);
  }

  /** The key of a gamepad control's name in the menus. */
  static String padKey(PadControl control) {
    return switch (control) {
      case LEFT_STICK -> "pad.stick";
      case LEFT_STICK_PRESS -> "pad.stickPress";
      case RIGHT_TRIGGER -> "pad.rt";
      case LEFT_TRIGGER -> "pad.lt";
      case A -> "pad.a";
      case B -> "pad.b";
      case X -> "pad.x";
      case Y -> "pad.y";
      case LEFT_BUMPER -> "pad.lb";
      case RIGHT_BUMPER -> "pad.rb";
      case BACK -> "pad.back";
      case START -> "pad.start";
      case DPAD_UP -> "pad.dpadUp";
      case DPAD_DOWN -> "pad.dpadDown";
      case DPAD_LEFT -> "pad.dpadLeft";
      case DPAD_RIGHT -> "pad.dpadRight";
    };
  }

  /** The key of an action's name in the menus. */
  static String actionKey(Action action) {
    return switch (action) {
      case TURN_LEFT -> "action.turnLeft";
      case TURN_RIGHT -> "action.turnRight";
      case THRUST -> "action.thrust";
      case RETRO -> "action.retro";
      case FIRE -> "action.fire";
      case ABILITY -> "action.ability";
      case SECONDARY -> "action.secondary";
      case TETHER -> "action.tether";
      case SIDE_LEFT -> "action.sideLeft";
      case SIDE_RIGHT -> "action.sideRight";
      case ZOOM_FULL -> "action.zoomFull";
      case ZOOM_IN -> "action.zoomIn";
      case ZOOM_OUT -> "action.zoomOut";
      case MAP -> "action.map";
    };
  }

  /**
   * The settings with another language for the interface (FX_R16.09).
   *
   * @param s the settings
   * @param language one of {@link Texts#LANGUAGES}
   * @return the settings with that language
   */
  static SettingsDef withLanguage(SettingsDef s, String language) {
    return keeping(
        s,
        new SettingsDef(
            FormatVersion.SETTINGS,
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
            language,
            s.textScale(),
            s.colourVision(),
            s.fewerFlashes(),
            s.ghost(),
            s.grid(),
            s.toggleThrust(),
            s.toggleAbility()));
  }

  /**
   * Settings made by the constructor that does not name release 1.0's fields, with those of the
   * settings they came from: the window's size and the players' gamepad buttons (docs/adr/0133).
   */
  private static SettingsDef keeping(SettingsDef from, SettingsDef made) {
    return made.withWindowSize(from.windowSize()).withPadButtons(from.padButtons());
  }

  private static double step(double value, int direction, double step, double min, double max) {
    double changed = Math.round((value + direction * step) / step) * step;
    return Math.max(min, Math.min(max, changed));
  }

  /** Changes the choice on a row of the settings menu. */
  static SettingsDef change(SettingsDef s, int row, int direction) {
    if (row == LANGUAGE) {
      // The next language the game has; the menus change at once (FX_R16.09).
      int at = Texts.LANGUAGES.indexOf(s.language());
      return withLanguage(
          s, Texts.LANGUAGES.get(Math.floorMod(at + direction, Texts.LANGUAGES.size())));
    }
    double volumeAll = s.volumeAll();
    double volumeEffects = s.volumeEffects();
    double volumeMusic = s.volumeMusic();
    double volumeInterface = s.volumeInterface();
    boolean fullscreen = s.fullscreen();
    boolean vsync = s.vsync();
    double distortion = s.distortion();
    double shake = s.shake();
    double flashes = s.flashes();
    double particles = s.particles();
    boolean path = s.predictedPath();
    boolean autoZoom = s.autoZoom();
    double zoom = s.zoom();
    boolean split = s.splitScreen();
    double text = s.textScale();
    String vision = s.colourVision();
    boolean fewerFlashes = s.fewerFlashes();
    boolean ghost = s.ghost();
    boolean grid = s.grid();
    boolean toggleThrust = s.toggleThrust();
    boolean toggleAbility = s.toggleAbility();
    String window = s.windowSize();
    switch (row) {
      case 0 -> volumeAll = step(volumeAll, direction, 0.1, 0, 1);
      case 1 -> volumeEffects = step(volumeEffects, direction, 0.1, 0, 1);
      case 2 -> volumeMusic = step(volumeMusic, direction, 0.1, 0, 1);
      case 3 -> volumeInterface = step(volumeInterface, direction, 0.1, 0, 1);
      case 4 -> fullscreen = !fullscreen;
      case WINDOW_SIZE -> {
        List<String> sizes = SettingsDef.WINDOW_SIZES;
        window = sizes.get(Math.floorMod(sizes.indexOf(window) + direction, sizes.size()));
      }
      case 6 -> vsync = !vsync;
      case 7 -> distortion = step(distortion, direction, 0.25, 0, 1);
      case 8 -> shake = step(shake, direction, 0.25, 0, 1);
      case 9 -> flashes = step(flashes, direction, 0.25, 0, 1);
      case 10 -> particles = step(particles, direction, 0.25, 0, 1);
      case 11 -> path = !path;
      case 12 -> autoZoom = !autoZoom;
      case 13 -> zoom = Math.max(0.25, Math.min(8, zoom * (direction > 0 ? 1.25 : 0.8)));
      case 14 -> split = !split;
      case 15 -> text = step(text, direction, 0.25, 0.75, 2);
      case COLOUR_VISION -> {
        List<String> visions = SettingsDef.COLOUR_VISIONS;
        vision = visions.get(Math.floorMod(visions.indexOf(vision) + direction, visions.size()));
      }
      case FEWER_FLASHES -> fewerFlashes = !fewerFlashes;
      case GHOST -> ghost = !ghost;
      case GRID -> grid = !grid;
      case TOGGLE_THRUST -> toggleThrust = !toggleThrust;
      case TOGGLE_ABILITY -> toggleAbility = !toggleAbility;
      default -> {
        return s;
      }
    }
    return new SettingsDef(
        FormatVersion.SETTINGS,
        s.players(),
        volumeAll,
        volumeEffects,
        volumeMusic,
        volumeInterface,
        fullscreen,
        vsync,
        distortion,
        shake,
        flashes,
        particles,
        path,
        autoZoom,
        zoom,
        split,
        s.language(),
        text,
        vision,
        fewerFlashes,
        ghost,
        grid,
        toggleThrust,
        toggleAbility,
        window,
        s.padButtons());
  }

  /**
   * The rows of one player's controls: device, steering, and the key in force for each action
   * (FX_R02.07).
   */
  static List<MenuRow> controlRows(SettingsDef s, InputMapper input, int player, Texts texts) {
    SettingsDef.PlayerControlsDef controls = s.players().get(player);
    boolean keyboard = controls.device().equals("keyboard");
    List<MenuRow> rows = new ArrayList<>();
    // The device and the steering are changed with left and right (docs/adr/0125); a key's row
    // takes a new key.
    rows.add(
        new MenuRow(texts.get("controls.device"), device(controls, texts), true)
            .as(MenuRow.Kind.SETTING));
    rows.add(
        new MenuRow(
                texts.get("controls.steering"),
                controls.steering().equals("point")
                    ? texts.get("controls.point")
                    : texts.get("controls.turn"),
                !keyboard)
            .as(MenuRow.Kind.SETTING));
    for (Action action : Action.values()) {
      // A gamepad is shown by its controls for the action (FX_R02.07, docs/adr/0095); a button's
      // row takes a new button, the stick's and the throttle's cannot be changed (docs/adr/0133).
      String key =
          keyboard
              ? input.keyFor(player, action)
              : padNames(input.gamepadControls(player, action), texts);
      boolean changes = keyboard || InputMapper.padRebindable(action);
      rows.add(new MenuRow(texts.get(actionKey(action)), key, changes));
    }
    rows.add(new MenuRow(texts.get("menu.back"), "", true));
    return rows;
  }

  /** Changes the device or the steering of a player. */
  static SettingsDef changeControls(SettingsDef s, int player, int row, int direction) {
    SettingsDef.PlayerControlsDef c = s.players().get(player);
    SettingsDef.PlayerControlsDef changed = c;
    if (row == 0) {
      int index = 0;
      for (int i = 0; i < DEVICES.length; i++) {
        if (DEVICES[i].equals(c.device())) {
          index = i;
        }
      }
      changed =
          new SettingsDef.PlayerControlsDef(
              DEVICES[Math.floorMod(index + direction, DEVICES.length)], c.steering(), c.keys());
    } else if (row == 1) {
      changed =
          new SettingsDef.PlayerControlsDef(
              c.device(), c.steering().equals("point") ? "turn" : "point", c.keys());
    }
    return withPlayer(s, player, changed);
  }

  /**
   * Gives an action a new key. A key that another action already has is refused, so that no press
   * does two things.
   *
   * @return the new settings, or null when the key is taken
   */
  static SettingsDef bind(SettingsDef s, int player, Action action, String key) {
    SettingsDef.PlayerControlsDef c = s.players().get(player);
    Map<String, String> keys = new LinkedHashMap<>(c.keys());
    keys.put(action.name(), key);
    SettingsDef changed =
        withPlayer(s, player, new SettingsDef.PlayerControlsDef(c.device(), c.steering(), keys));
    return InputMapper.conflicts(changed).isEmpty() ? changed : null;
  }

  /**
   * Gives an action of a player's gamepad a new button (FX_R02.05, docs/adr/0133). A button the
   * player chose for another action is refused, so that no press does two things; a button the
   * action had by default goes to it alone, and the action it was the default of loses it.
   *
   * @param s the settings
   * @param player 0 to 3
   * @param action an action a button drives, see {@link InputMapper#padRebindable}
   * @param button a button the player can choose, see {@link InputMapper#padChoosable}
   * @return the new settings, or null when the button is taken
   */
  static SettingsDef bindPad(SettingsDef s, int player, Action action, PadControl button) {
    Map<String, String> own = new LinkedHashMap<>(s.padButtons().get(player));
    for (Map.Entry<String, String> entry : own.entrySet()) {
      if (entry.getValue().equals(button.name()) && !entry.getKey().equals(action.name())) {
        return null;
      }
    }
    own.put(action.name(), button.name());
    List<Map<String, String>> buttons = new ArrayList<>(s.padButtons());
    buttons.set(player, own);
    return s.withPadButtons(buttons);
  }

  /**
   * Gives each keyboard player the shipped key for an action its settings lack, when no player has
   * that key already: a settings file from before an action came, as the bomb's, gets its key
   * (FX_R02.05). A key someone already uses is not given twice; the action then has none.
   *
   * @param s the player's settings
   * @param shipped the settings the game ships with
   * @return the settings with the keys filled in
   */
  static SettingsDef withMissingKeys(SettingsDef s, SettingsDef shipped) {
    java.util.Set<String> used = new java.util.HashSet<>();
    for (SettingsDef.PlayerControlsDef player : s.players()) {
      used.addAll(player.keys().values());
    }
    SettingsDef result = s;
    for (int p = 0; p < s.players().size() && p < shipped.players().size(); p++) {
      SettingsDef.PlayerControlsDef player = result.players().get(p);
      if (!player.device().equals("keyboard")) {
        continue;
      }
      for (Action action : Action.values()) {
        String key = shipped.players().get(p).keys().get(action.name());
        if (!player.keys().containsKey(action.name()) && key != null && used.add(key)) {
          SettingsDef bound = bind(result, p, action, key);
          if (bound != null) {
            result = bound;
            player = result.players().get(p);
          }
        }
      }
    }
    return result;
  }

  private static SettingsDef withPlayer(
      SettingsDef s, int player, SettingsDef.PlayerControlsDef controls) {
    List<SettingsDef.PlayerControlsDef> players = new ArrayList<>(s.players());
    players.set(player, controls);
    return withPlayers(s, players);
  }

  /** The settings with every player's controls replaced, such as by the players' profiles. */
  static SettingsDef withPlayers(SettingsDef s, List<SettingsDef.PlayerControlsDef> players) {
    return keeping(
        s,
        new SettingsDef(
            FormatVersion.SETTINGS,
            players,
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
            s.toggleThrust(),
            s.toggleAbility()));
  }
}
