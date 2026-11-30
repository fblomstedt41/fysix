package net.force2dev.fysix2.desktop;

import com.badlogic.gdx.Gdx;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.file.Files;
import java.nio.file.Path;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.SettingsDef;

/**
 * The player's settings in the user's own directory, {@code ~/.fysix2/settings.json}. When there is
 * none, or it cannot be used, the game starts from the shipped settings and says why in the log.
 */
final class SettingsFile {

  private static final Logger LOG = System.getLogger(SettingsFile.class.getName());

  private SettingsFile() {}

  static Path path() {
    return Path.of(System.getProperty("user.home"), ".fysix2", "settings.json");
  }

  static SettingsDef read() {
    Path file = path();
    if (Files.exists(file)) {
      try (InputStream in = Files.newInputStream(file)) {
        return Formats.readSettings(in, file.toString());
      } catch (IOException | FormatException e) {
        LOG.log(Level.WARNING, "Inställningarna gick inte att läsa; spelet börjar med förvalen", e);
      }
    }
    byte[] shipped = Gdx.files.internal("data/settings.json").readBytes();
    return Formats.readSettings(new ByteArrayInputStream(shipped), "data/settings.json");
  }

  static void write(SettingsDef settings) {
    Path file = path();
    try {
      Files.createDirectories(file.getParent());
      try (OutputStream out = Files.newOutputStream(file)) {
        Formats.writeSettings(settings, out);
      }
    } catch (IOException e) {
      LOG.log(Level.ERROR, "Inställningarna gick inte att spara i " + file, e);
    }
  }
}
