package net.force2dev.fysix2.clientcore.api;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;
import net.force2dev.fysix2.session.api.Replay;
import net.force2dev.fysix2.sim.api.MatchSetup;

/**
 * Saves every flight of the lab as two files: the recording, and the tuning values that were in use
 * when the flight ended; and the recording of every match, named by its mode (FX_R18.09,
 * docs/adr/0078). They are what a test flight or a playtest leaves behind for the reviewers.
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

  /**
   * Saves the recording of a match under a name that says what was played (docs/adr/0078): {@code
   * duell-}, {@code lopp-}, {@code vagor-} or {@code uppdrag-}, and since release 1.0 a team mode's
   * by its mode, {@code strid-}, {@code flagga-}, {@code samlarkamp-}, {@code boll-} or {@code
   * zon-} (docs/adr/0134); then the time of saving and the number of the file among those saved.
   * The mode is the first word of the recording's setup, up to a slash; a recording that names none
   * of these is saved as a duel's, as every match was before. One that cannot be saved is reported
   * in the log and otherwise ignored. The name is only for the reader: a recording plays back
   * whatever its file is called.
   *
   * @param replay the recording
   */
  public void saveMatch(Replay replay) {
    saved++;
    // A team mode's first word carries its points and time after the mode: "flag/3/120".
    String mode = replay.header().setup().split(" ", 2)[0].split("/", 2)[0];
    Path file = directory.resolve(prefix(mode) + stamp.get() + "-" + saved + ".replay");
    try {
      Files.createDirectories(directory);
      Files.writeString(file, replay.write(), StandardCharsets.UTF_8);
      logger.log(
          System.Logger.Level.INFO,
          switch (mode) {
                case MatchSetup.RACE, MatchSetup.RACE_FIRST -> "Loppet sparat i ";
                case MatchSetup.WAVES -> "Vågorna sparade i ";
                case MatchSetup.MISSION -> "Uppdraget sparat i ";
                case MatchSetup.BATTLE,
                    MatchSetup.FLAG,
                    MatchSetup.COLLECT,
                    MatchSetup.BALL,
                    MatchSetup.HOLD ->
                    "Lagmatchen sparad i ";
                default -> "Duellen sparad i ";
              }
              + file);
    } catch (IOException e) {
      logger.log(
          System.Logger.Level.WARNING,
          switch (mode) {
                case MatchSetup.RACE, MatchSetup.RACE_FIRST -> "Loppet kunde inte sparas i ";
                case MatchSetup.WAVES -> "Vågorna kunde inte sparas i ";
                case MatchSetup.MISSION -> "Uppdraget kunde inte sparas i ";
                case MatchSetup.BATTLE,
                    MatchSetup.FLAG,
                    MatchSetup.COLLECT,
                    MatchSetup.BALL,
                    MatchSetup.HOLD ->
                    "Lagmatchen kunde inte sparas i ";
                default -> "Duellen kunde inte sparas i ";
              }
              + directory,
          e);
    }
  }

  /** How the file of a mode's recording begins. */
  private static String prefix(String mode) {
    return switch (mode) {
      case MatchSetup.RACE, MatchSetup.RACE_FIRST -> "lopp-";
      case MatchSetup.WAVES -> "vagor-";
      case MatchSetup.MISSION -> "uppdrag-";
      case MatchSetup.BATTLE -> "strid-";
      case MatchSetup.FLAG -> "flagga-";
      case MatchSetup.COLLECT -> "samlarkamp-";
      case MatchSetup.BALL -> "boll-";
      case MatchSetup.HOLD -> "zon-";
      default -> "duell-";
    };
  }
}
