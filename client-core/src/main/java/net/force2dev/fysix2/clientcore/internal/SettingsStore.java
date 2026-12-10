package net.force2dev.fysix2.clientcore.internal;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.HomeFiles;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.SettingsDef;

/**
 * The player's settings in the player's own files (FX_R19.09). A settings file that cannot be read
 * is set aside, and the game starts with the shipped settings and says so (FX_R19.10).
 */
final class SettingsStore {

  /** The file's name in the player's directory. */
  static final String FILE = "settings.json";

  private final HomeFiles files;

  /** The settings the game starts with. */
  final SettingsDef first;

  /** The name a broken file was set aside under; null when nothing was. */
  private final String setAside;

  /**
   * Reads the player's settings.
   *
   * @param files the player's own files
   * @param shipped the shipped settings, or null when the game's data could not be read
   * @param logger where a broken file is logged
   */
  SettingsStore(HomeFiles files, SettingsDef shipped, System.Logger logger) {
    this.files = files;
    SettingsDef read = null;
    String aside = null;
    try {
      byte[] content = files.read(FILE);
      if (content != null) {
        read = Formats.readSettings(new ByteArrayInputStream(content), FILE);
      }
    } catch (RuntimeException e) {
      // A format error names the field; whatever else goes wrong with the player's file, the game
      // starts without it too (FX_R19.10; architecture review W6, round 2, D3).
      aside = files.setAside(FILE);
      logger.log(
          System.Logger.Level.WARNING,
          "Inställningarna gick inte att läsa och är sparade som "
              + aside
              + "; spelet börjar med förvalen.",
          e);
    }
    first = read != null ? read : shipped != null ? shipped : windowOnly();
    setAside = aside;
  }

  /**
   * What happened to a broken file, for the player, in the language in force (FX_R19.10).
   *
   * @param texts the interface's texts
   * @return the notice; empty when nothing happened
   */
  String notice(Texts texts) {
    return setAside == null ? "" : texts.format("notice.settings", setAside);
  }

  /** Keeps the settings for the next start. */
  void save(SettingsDef settings) {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeSettings(settings, out);
    files.write(FILE, out.toByteArray());
  }

  /**
   * Settings for a game that could not read its own data and can only show what is wrong: no player
   * keys, a window, no sound.
   */
  private static SettingsDef windowOnly() {
    SettingsDef.PlayerControlsDef none =
        new SettingsDef.PlayerControlsDef("keyboard", "turn", Map.of());
    return new SettingsDef(
        FormatVersion.SETTINGS,
        List.of(none, none, none, none),
        0,
        0,
        0,
        0,
        false,
        true,
        0,
        0,
        0,
        0,
        false,
        false,
        1,
        false,
        Texts.DEFAULT,
        1,
        SettingsDef.NORMAL_COLOURS,
        false,
        true,
        true,
        false,
        false);
  }
}
