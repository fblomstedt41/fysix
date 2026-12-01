package net.force2dev.fysix2.editorcore;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;

/** The files the game ships with, as the editor's tests read them. */
final class Shipped {

  static final Path ASSETS = Path.of("..", "assets");

  private Shipped() {}

  static byte[] bytes(String path) {
    try {
      return Files.readAllBytes(ASSETS.resolve(path));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  static EditorDefaults defaults() {
    try (InputStream in = Files.newInputStream(ASSETS.resolve(EditorDefaults.FILE))) {
      return EditorDefaults.of(Formats.readLevel(in, EditorDefaults.FILE));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  static TuningSet tuning() {
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/tuning.json"))) {
      return Formats.readTuning(in, "data/tuning.json");
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  static ShipDef fighter() {
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/ships/fighter.json"))) {
      return Formats.readShip(in, "data/ships/fighter.json");
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** Every level in {@code assets/levels}, as paths under the assets, in name order. */
  static List<String> levels() {
    try (Stream<Path> files = Files.list(ASSETS.resolve("levels"))) {
      List<String> levels =
          files
              .map(path -> "levels/" + path.getFileName())
              .filter(name -> name.endsWith(".json"))
              .sorted()
              .toList();
      if (levels.isEmpty()) {
        throw new AssertionError("no shipped levels found under " + ASSETS);
      }
      return levels;
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
