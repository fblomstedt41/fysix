package net.force2dev.fysix2.clientcore.internal;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.session.api.Replay;
import net.force2dev.fysix2.session.api.ReplayHeader;
import net.force2dev.fysix2.sim.api.Simulations;

/**
 * The files the flight lab flies with, read and checked, and the recording header that names them
 * (FX_R18.23).
 *
 * @param level the level
 * @param ship the ship's outline
 * @param tuning the tuning values as they are in the file
 * @param header the header every recording of a flight carries
 */
public record LabFiles(LevelDef level, ShipDef ship, TuningSet tuning, ReplayHeader header) {

  /**
   * Reads and checks the lab's files. A tuning file must hold exactly the values the game uses: a
   * misspelt name would otherwise be a dead row in the panel and a missing one a crash; and every
   * client value must be one the client has a meaning for.
   *
   * @param read reads a file by its path, giving null when there is no such file
   * @param levelFile the path of the level
   * @param tuningFile the path of the tuning values
   * @param shipFile the path of the ship
   * @param build the program version, for the header
   * @param seed the seed every flight is made with, for the header
   * @return the files
   * @throws FormatException naming the file and the field when a file is missing or wrong
   */
  public static LabFiles read(
      Function<String, byte[]> read,
      String levelFile,
      String tuningFile,
      String shipFile,
      String build,
      long seed) {
    byte[] levelBytes = required(read, levelFile);
    byte[] tuningBytes = required(read, tuningFile);
    byte[] shipBytes = required(read, shipFile);
    LevelDef level = Formats.readLevel(new ByteArrayInputStream(levelBytes), levelFile);
    TuningSet tuning = Formats.readTuning(new ByteArrayInputStream(tuningBytes), tuningFile);
    ShipDef ship = Formats.readShip(new ByteArrayInputStream(shipBytes), shipFile);
    List<String> known = new ArrayList<>(Simulations.tuningNames());
    known.addAll(ClientTuning.names());
    for (String name : tuning.values().keySet()) {
      if (!known.contains(name)) {
        throw new FormatException(tuningFile, "values." + name + ": no part of the game uses it");
      }
    }
    for (String name : known) {
      if (!tuning.values().containsKey(name)) {
        throw new FormatException(tuningFile, "values." + name + ": the value is missing");
      }
    }
    for (String name : ClientTuning.names()) {
      String problem = ClientTuning.problem(name, tuning.value(name));
      if (!problem.isEmpty()) {
        throw new FormatException(tuningFile, "values." + name + ": " + problem);
      }
    }
    ByteArrayOutputStream data = new ByteArrayOutputStream();
    data.writeBytes(tuningBytes);
    data.writeBytes(shipBytes);
    ReplayHeader header =
        new ReplayHeader(
            build, Replay.checksum(levelBytes), Replay.checksum(data.toByteArray()), 1, seed);
    return new LabFiles(level, ship, tuning, header);
  }

  private static byte[] required(Function<String, byte[]> read, String path) {
    byte[] content = read.apply(path);
    if (content == null) {
      throw new FormatException(path, "the file is missing");
    }
    return content;
  }
}
