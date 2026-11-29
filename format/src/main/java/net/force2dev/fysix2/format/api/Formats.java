package net.force2dev.fysix2.format.api;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import net.force2dev.fysix2.format.internal.JsonCodec;
import net.force2dev.fysix2.format.internal.LevelV1ToV2;
import net.force2dev.fysix2.format.internal.Migration;
import net.force2dev.fysix2.format.internal.TuningV1ToV2;

/**
 * Reads and writes the game's data files.
 *
 * <p>Reading is strict: an unknown field, a missing field, a wrong type or a file from a newer
 * version of the game is an error that names the file and the field (FX_R11.14, FX_R19.05). A file
 * from an older version is migrated on the way in.
 */
public final class Formats {

  private static final List<Migration> NO_MIGRATIONS = List.of();

  /** Tuning format 1 to 2: the values that wave W2 added. */
  private static final List<Migration> TUNING_MIGRATIONS = List.of(new TuningV1ToV2());

  /** Level format 1 to 2: every body gets the slingshot bonus it did not have, none. */
  private static final List<Migration> LEVEL_MIGRATIONS = List.of(new LevelV1ToV2());

  private Formats() {}

  /**
   * Reads a level.
   *
   * @param in the JSON text
   * @param source name used in error messages, normally the file name
   * @return the level
   * @throws FormatException when the file cannot be used
   */
  public static LevelDef readLevel(InputStream in, String source) {
    return LevelChecks.structure(
        JsonCodec.read(in, source, LevelDef.class, LEVEL_MIGRATIONS, FormatVersion.LEVEL), source);
  }

  /**
   * Writes a level as readable JSON, in the current version of the level format.
   *
   * @param level the level
   * @param out receives the JSON text
   * @throws IllegalArgumentException when the level says it is of another version
   */
  public static void writeLevel(LevelDef level, OutputStream out) {
    if (level.formatVersion() != FormatVersion.LEVEL) {
      throw new IllegalArgumentException(
          "a level is written in version "
              + FormatVersion.LEVEL
              + ", not "
              + level.formatVersion());
    }
    JsonCodec.write(level, out);
  }

  /**
   * Reads a set of tuning values.
   *
   * @param in the JSON text
   * @param source name used in error messages
   * @return the tuning values
   * @throws FormatException when the file cannot be used
   */
  public static TuningSet readTuning(InputStream in, String source) {
    return JsonCodec.read(in, source, TuningSet.class, TUNING_MIGRATIONS, FormatVersion.TUNING);
  }

  /**
   * Reads a ship shape.
   *
   * @param in the JSON text
   * @param source name used in error messages
   * @return the ship
   * @throws FormatException when the file cannot be used
   */
  public static ShipDef readShip(InputStream in, String source) {
    ShipDef ship = JsonCodec.read(in, source, ShipDef.class, NO_MIGRATIONS, FormatVersion.SHIP);
    if (ship.shape().size() < 3) {
      throw new FormatException(source, "shape: a ship outline needs at least three points");
    }
    return ship;
  }
}
