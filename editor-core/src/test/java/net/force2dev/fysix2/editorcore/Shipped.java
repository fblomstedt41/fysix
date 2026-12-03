package net.force2dev.fysix2.editorcore;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.PlayData;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;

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
    try (InputStream in = Files.newInputStream(ASSETS.resolve(EditorDefaults.FILE));
        InputStream mission = Files.newInputStream(ASSETS.resolve(EditorDefaults.MISSION_FILE))) {
      return EditorDefaults.of(Formats.readLevel(in, EditorDefaults.FILE))
          .withMission(Formats.readMission(mission, EditorDefaults.MISSION_FILE));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** The test mission, which shipped with the game before its campaign did, and its level. */
  static net.force2dev.fysix2.editorcore.api.LevelDocument provMission() {
    return net.force2dev.fysix2.editorcore.api.LevelDocument.open(
        net.force2dev.fysix2.testkit.TestFiles.bytes("missions/prov.json"),
        "missions/prov.json",
        net.force2dev.fysix2.testkit.TestFiles.bytes("levels/uppdragsprov.json"),
        "levels/uppdragsprov.json",
        defaults());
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

  /** What the game plays a level with: its tuning, the Fighter, every rule set and weapon. */
  static PlayData play() {
    List<RuleSet> rules = new ArrayList<>();
    List<WeaponDef> weapons = new ArrayList<>();
    try (Stream<Path> files = Files.list(ASSETS.resolve("data/rules"))) {
      for (Path file : files.sorted().toList()) {
        try (InputStream in = Files.newInputStream(file)) {
          rules.add(Formats.readRules(in, file.getFileName().toString()));
        }
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    try (Stream<Path> files = Files.list(ASSETS.resolve("data/weapons"))) {
      for (Path file : files.sorted().toList()) {
        try (InputStream in = Files.newInputStream(file)) {
          weapons.add(Formats.readWeapon(in, file.getFileName().toString()));
        }
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    List<ShipDef> enemies = new ArrayList<>();
    try (Stream<Path> files = Files.list(ASSETS.resolve("data/ships"))) {
      for (Path file : files.sorted().toList()) {
        if (file.getFileName().toString().startsWith("enemy-")) {
          try (InputStream in = Files.newInputStream(file)) {
            enemies.add(Formats.readShip(in, file.getFileName().toString()));
          }
        }
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    // The game offers a level to four players (GameData.checkPlayable).
    return new PlayData(tuning(), fighter(), rules, weapons, 4, enemies);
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
