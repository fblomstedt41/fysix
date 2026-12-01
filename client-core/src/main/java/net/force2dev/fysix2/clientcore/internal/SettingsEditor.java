package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.Action;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.SettingsDef;

/**
 * Changes the settings from the menus (FX_R16.06). Every change gives a new set of settings, which
 * takes effect at once.
 */
public final class SettingsEditor {

  /** The rows of the settings menu that open another menu. */
  static final int CONTROLS_FIRST = 15;

  private static final String[] DEVICES = {
    "keyboard", "gamepad1", "gamepad2", "gamepad3", "gamepad4"
  };

  private SettingsEditor() {}

  private static String percent(double share) {
    return Math.round(share * 100) + " %";
  }

  private static String onOff(boolean on) {
    return on ? "på" : "av";
  }

  /** The rows of the settings menu. */
  static List<MenuRow> rows(SettingsDef s) {
    List<MenuRow> rows = new ArrayList<>();
    rows.add(new MenuRow("Ljud: allt", percent(s.volumeAll()), true));
    rows.add(new MenuRow("Ljud: effekter", percent(s.volumeEffects()), true));
    rows.add(new MenuRow("Ljud: musik", percent(s.volumeMusic()), true));
    rows.add(new MenuRow("Ljud: gränssnitt", percent(s.volumeInterface()), true));
    rows.add(new MenuRow("Helskärm", onOff(s.fullscreen()), true));
    rows.add(new MenuRow("Bildsynk", onOff(s.vsync()), true));
    rows.add(new MenuRow("Förvrängning", percent(s.distortion()), true));
    rows.add(new MenuRow("Skärmskak", percent(s.shake()), true));
    rows.add(new MenuRow("Blixtar", percent(s.flashes()), true));
    rows.add(new MenuRow("Partiklar", percent(s.particles()), true));
    rows.add(new MenuRow("Banprognos", onOff(s.predictedPath()), true));
    rows.add(new MenuRow("Automatisk zoom", onOff(s.autoZoom()), true));
    rows.add(new MenuRow("Egen zoom", String.format(Locale.ROOT, "%.2f", s.zoom()), true));
    rows.add(new MenuRow("Delad skärm från början", onOff(s.splitScreen()), true));
    rows.add(new MenuRow("Textstorlek", percent(s.textScale()), true));
    for (int p = 0; p < InputMapper.PLAYERS; p++) {
      rows.add(new MenuRow("Styrning, spelare " + (p + 1), device(s.players().get(p)), true));
    }
    rows.add(new MenuRow("Tangenttestare", "", true));
    rows.add(new MenuRow("Språk", "svenska", true));
    rows.add(new MenuRow("Tillbaka", "", true));
    return rows;
  }

  static String device(SettingsDef.PlayerControlsDef player) {
    return player.device().equals("keyboard")
        ? "tangentbord"
        : "handkontroll " + player.device().substring(7);
  }

  private static double step(double value, int direction, double step, double min, double max) {
    double changed = Math.round((value + direction * step) / step) * step;
    return Math.max(min, Math.min(max, changed));
  }

  /** Changes the choice on a row of the settings menu. */
  static SettingsDef change(SettingsDef s, int row, int direction) {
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
    switch (row) {
      case 0 -> volumeAll = step(volumeAll, direction, 0.1, 0, 1);
      case 1 -> volumeEffects = step(volumeEffects, direction, 0.1, 0, 1);
      case 2 -> volumeMusic = step(volumeMusic, direction, 0.1, 0, 1);
      case 3 -> volumeInterface = step(volumeInterface, direction, 0.1, 0, 1);
      case 4 -> fullscreen = !fullscreen;
      case 5 -> vsync = !vsync;
      case 6 -> distortion = step(distortion, direction, 0.25, 0, 1);
      case 7 -> shake = step(shake, direction, 0.25, 0, 1);
      case 8 -> flashes = step(flashes, direction, 0.25, 0, 1);
      case 9 -> particles = step(particles, direction, 0.25, 0, 1);
      case 10 -> path = !path;
      case 11 -> autoZoom = !autoZoom;
      case 12 -> zoom = Math.max(0.25, Math.min(8, zoom * (direction > 0 ? 1.25 : 0.8)));
      case 13 -> split = !split;
      case 14 -> text = step(text, direction, 0.25, 0.75, 2);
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
        text);
  }

  /**
   * The rows of one player's controls: device, steering, and the key in force for each action
   * (FX_R02.07).
   */
  static List<MenuRow> controlRows(SettingsDef s, InputMapper input, int player) {
    SettingsDef.PlayerControlsDef controls = s.players().get(player);
    boolean keyboard = controls.device().equals("keyboard");
    List<MenuRow> rows = new ArrayList<>();
    rows.add(new MenuRow("Enhet", device(controls), true));
    rows.add(
        new MenuRow(
            "Styrsätt med handkontroll",
            controls.steering().equals("point") ? "peka dit" : "sväng",
            !keyboard));
    for (Action action : Action.values()) {
      rows.add(new MenuRow(action.label(), input.keyFor(player, action), keyboard));
    }
    rows.add(new MenuRow("Tillbaka", "", true));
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
    return new SettingsDef(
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
        s.textScale());
  }
}
