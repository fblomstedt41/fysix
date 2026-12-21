package net.force2dev.fysix2.ai;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.ai.api.Bots;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.BotsDef;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;

/** The shipped data files, and small levels for the bot tests. */
final class BotWorlds {

  private static final Path ASSETS = Path.of("..", "assets");

  private BotWorlds() {}

  private interface Reader<T> {
    T read(InputStream in, String source);
  }

  /**
   * Each file read once for all the tests of a run, since nothing changes it and what is read is
   * immutable: a test that asks a computer's pilot made afresh at every step would otherwise read
   * the same nine files thousands of times (docs/adr/0087).
   */
  private static final Map<String, Object> READ = new ConcurrentHashMap<>();

  @SuppressWarnings("unchecked") // A path is always read by the same reader.
  private static <T> T read(String path, Reader<T> reader) {
    return (T) READ.computeIfAbsent(path, file -> readFile(file, reader));
  }

  private static <T> T readFile(String path, Reader<T> reader) {
    try (InputStream in = Files.newInputStream(ASSETS.resolve(path))) {
      return reader.read(in, path);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  static TuningSet tuning() {
    return read("data/tuning.json", Formats::readTuning);
  }

  static ShipDef fighter() {
    return read("data/ships/fighter.json", Formats::readShip);
  }

  static WeaponDef cannon() {
    return read("data/weapons/cannon.json", Formats::readWeapon);
  }

  /** Every weapon the game ships with: the cannon, the bomb, the minelayer's mine, and shrapnel. */
  static List<WeaponDef> weapons() {
    return List.of(
        cannon(),
        read("data/weapons/bomb.json", Formats::readWeapon),
        read("data/weapons/mine.json", Formats::readWeapon),
        read("data/weapons/shrapnel.json", Formats::readWeapon));
  }

  /** The enemy types the computer flies, as they ship (FX_R12.06). */
  static final List<String> ENEMY_TYPES =
      List.of("enemy-drone", "enemy-fighter", "enemy-bomber", "enemy-minelayer");

  /** The ship classes of the enemy types, as they ship. */
  static List<ShipDef> enemyShips() {
    List<ShipDef> ships = new ArrayList<>();
    for (String type : ENEMY_TYPES) {
      ships.add(read("data/ships/" + type + ".json", Formats::readShip));
    }
    return ships;
  }

  /** A ship class as it ships, by its id. */
  static ShipDef ship(String id) {
    return read("data/ships/" + id + ".json", Formats::readShip);
  }

  /** A weapon as it ships, by its id. */
  static WeaponDef weapon(String id) {
    return read("data/weapons/" + id + ".json", Formats::readWeapon);
  }

  /** A pilot for a computer's slot, at a difficulty level, flying the shipped enemy types. */
  static Bot computer(LevelDef level, String difficulty, long seed) {
    return Bots.computer(bots(), difficulty, level, enemyShips(), weapons(), seed);
  }

  /**
   * A match with the shipped data, of a mode, whose players fly fighters with the given lives, each
   * on a team of its own in a duel and all on team 0 in the mode Waves.
   */
  static MatchSetup computerMatch(LevelDef level, String mode, int... lives) {
    List<Pilot> pilots = new ArrayList<>();
    for (int i = 0; i < lives.length; i++) {
      pilots.add(new Pilot(fighter(), MatchSetup.WAVES.equals(mode) ? 0 : i, lives[i]));
    }
    return new MatchSetup(level, tuning(), modern(), weapons(), pilots, 0L, mode, enemyShips());
  }

  /** The bots' data the game ships with. */
  static BotsDef bots() {
    return read("data/bots.json", Formats::readBots);
  }

  /** The difficulty levels the game ships with, easiest first. */
  static final List<String> LEVELS = List.of("easy", "medium", "hard");

  /** A duel bot of a level, flying the fighter with the cannon. */
  static Bot bot(String level, long seed) {
    return Bots.duel(bots(), level, fighter(), cannon(), seed);
  }

  static RuleSet modern() {
    return read("data/rules/modern.json", Formats::readRules);
  }

  /** An empty field with the given start points, and the given walls and bodies. */
  static LevelDef level(
      List<SpawnDef> spawns, List<WallDef> walls, List<BodyDef> bodies, Point uniformGravity) {
    return new LevelDef(
        FormatVersion.LEVEL,
        "bots",
        20_000,
        20_000,
        walls,
        bodies,
        List.of(),
        spawns,
        uniformGravity,
        false);
  }

  /** A match of fighters with the shipped tuning, cannon and rules, one team per slot. */
  static MatchSetup match(LevelDef level, int... lives) {
    List<Pilot> pilots = new ArrayList<>();
    for (int i = 0; i < lives.length; i++) {
      pilots.add(new Pilot(fighter(), i, lives[i]));
    }
    return new MatchSetup(level, tuning(), modern(), weapons(), pilots, 0L);
  }
}
