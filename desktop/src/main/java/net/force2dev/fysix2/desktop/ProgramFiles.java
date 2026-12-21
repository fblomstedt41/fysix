package net.force2dev.fysix2.desktop;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Where the program keeps its log and its recordings: in the player's own directory, {@code
 * ~/.fysix2}, beside the settings (docs/adr/0136). The log is {@code logs/fysix2.0.log}, the
 * newest, and the runs before it in {@code fysix2.1.log} and on; recordings go to {@code
 * flygningar}, unless the property {@code fysix.flightDir} names another folder, as {@code
 * ./gradlew run} does.
 */
final class ProgramFiles {

  /** The property that names another folder for the recordings. */
  static final String FLIGHT_DIR_PROPERTY = "fysix.flightDir";

  /** The recordings' folder in the player's directory. */
  static final String FLIGHT_FOLDER = "flygningar";

  /** The log's folder in the player's directory. */
  static final String LOG_FOLDER = "logs";

  /** The log's files: {@code %g} is 0 for the newest. */
  static final String LOG_PATTERN = "fysix2.%g.log";

  /** The newest log's file. */
  static final String NEWEST_LOG = "fysix2.0.log";

  /** How large a log file grows before the next is begun. */
  static final int LOG_BYTES = 1_000_000;

  /** How many log files are kept: this run's and the runs' before. */
  static final int LOG_FILES = 5;

  private ProgramFiles() {}

  /**
   * The recordings' folder.
   *
   * @param home the player's directory
   * @param property the value of {@link #FLIGHT_DIR_PROPERTY}, or null
   * @return the folder the property names, or {@code flygningar} in the player's directory
   */
  static Path flightDirectory(Path home, String property) {
    return property == null || property.isBlank() ? home.resolve(FLIGHT_FOLDER) : Path.of(property);
  }

  /**
   * Begins the log in the player's directory: everything logged through {@link System.Logger} from
   * now on is written to its file as well. A new file is begun at each start, and the older ones
   * are kept. When the folder cannot be written, the game goes on without the file, and says so.
   *
   * @param home the player's directory
   * @return the handler that writes the file, or null when there is none
   */
  static Handler startLog(Path home) {
    Path directory = home.resolve(LOG_FOLDER);
    try {
      Files.createDirectories(directory);
      FileHandler file =
          new FileHandler(
              directory.resolve(LOG_PATTERN).toString(), LOG_BYTES, LOG_FILES, /* append */ false);
      file.setEncoding(StandardCharsets.UTF_8.name());
      file.setFormatter(new Line());
      Logger.getLogger("").addHandler(file);
      return file;
    } catch (IOException | RuntimeException e) {
      System.getLogger(ProgramFiles.class.getName())
          .log(System.Logger.Level.WARNING, "Loggfilen gick inte att öppna i " + directory, e);
      return null;
    }
  }

  /** One line for each message: the time, the level, the logger and the message; then any error. */
  static final class Line extends Formatter {

    private static final DateTimeFormatter TIME =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS").withZone(ZoneId.systemDefault());

    @Override
    public String format(LogRecord record) {
      StringBuilder line =
          new StringBuilder()
              .append(TIME.format(Instant.ofEpochMilli(record.getMillis())))
              .append(' ')
              .append(record.getLevel().getName())
              .append(' ')
              .append(record.getLoggerName())
              .append(": ")
              .append(formatMessage(record))
              .append(System.lineSeparator());
      // The error and its causes, each with where it was thrown.
      int depth = 0;
      for (Throwable t = record.getThrown(); t != null && depth++ < 20; t = t.getCause()) {
        line.append(depth == 1 ? "" : "Caused by: ").append(t).append(System.lineSeparator());
        for (StackTraceElement at : t.getStackTrace()) {
          line.append("\tat ").append(at).append(System.lineSeparator());
        }
      }
      return line.toString();
    }
  }
}
