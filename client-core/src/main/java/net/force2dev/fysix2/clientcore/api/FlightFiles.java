package net.force2dev.fysix2.clientcore.api;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;

/**
 * Saves every flight of the lab as two files: the recording, and the tuning values that were in use
 * when the flight ended. They are what a test flight leaves behind for the reviewers.
 */
public final class FlightFiles {

  private final Path directory;
  private final Supplier<String> stamp;
  private final System.Logger logger;
  private int saved;

  /**
   * Creates a saver.
   *
   * @param directory where the files go; created when the first flight is saved
   * @param stamp gives the time of saving as text for the file names; the caller owns the clock
   * @param logger is told where each flight was saved, or that it could not be
   */
  public FlightFiles(Path directory, Supplier<String> stamp, System.Logger logger) {
    this.directory = directory;
    this.stamp = stamp;
    this.logger = logger;
  }

  /**
   * Saves a flight. A flight that cannot be saved is reported in the log and otherwise ignored:
   * flying matters more than the file.
   *
   * @param flight the flight
   */
  public void save(LabSession.Flight flight) {
    saved++;
    String name = "flygning-" + stamp.get() + "-" + saved;
    try {
      Files.createDirectories(directory);
      Files.writeString(
          directory.resolve(name + ".replay"), flight.replay().write(), StandardCharsets.UTF_8);
      Files.write(directory.resolve(name + "-varden.txt"), flight.tuning(), StandardCharsets.UTF_8);
      logger.log(
          System.Logger.Level.INFO, "Flygningen sparad i " + directory.resolve(name + ".replay"));
    } catch (IOException e) {
      logger.log(System.Logger.Level.WARNING, "Flygningen kunde inte sparas i " + directory, e);
    }
  }
}
