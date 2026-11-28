package net.force2dev.fysix2.desktop;

import java.io.IOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import net.force2dev.fysix2.clientcore.api.LabSession;

/**
 * Saves every flight of the lab: the recording, and the tuning values that were in use when it
 * ended. The files are what the owner's test flight leaves behind for the reviewers.
 */
final class FlightFiles {

  private static final Logger LOG = System.getLogger(FlightFiles.class.getName());
  private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

  private final Path directory;
  private int saved;

  /**
   * Creates a saver.
   *
   * @param directory where the files go, or null to save nothing
   */
  FlightFiles(Path directory) {
    this.directory = directory;
  }

  void save(LabSession.Flight flight) {
    if (directory == null) {
      return;
    }
    saved++;
    String name =
        "flygning-" + LocalDateTime.now(ZoneId.systemDefault()).format(STAMP) + "-" + saved;
    try {
      Files.createDirectories(directory);
      Files.writeString(
          directory.resolve(name + ".replay"), flight.replay().write(), StandardCharsets.UTF_8);
      Files.write(directory.resolve(name + "-varden.txt"), flight.tuning(), StandardCharsets.UTF_8);
      LOG.log(Level.INFO, "Flygningen sparad i " + directory.resolve(name + ".replay"));
    } catch (IOException e) {
      // Flying matters more than the file: report it and go on.
      LOG.log(Level.WARNING, "Flygningen kunde inte sparas i " + directory, e);
    }
  }
}
