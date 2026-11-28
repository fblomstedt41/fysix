package net.force2dev.fysix2.format.api;

/**
 * A data file could not be used. The message names the file and, when known, the field, so that the
 * player or level builder can fix it (FX_R19.05).
 */
public final class FormatException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  private final String source;

  /**
   * Creates the exception.
   *
   * @param source name of the file or other source the data came from
   * @param problem what is wrong, naming the field when known
   */
  public FormatException(String source, String problem) {
    super(source + ": " + problem);
    this.source = source;
  }

  /**
   * The file or other source the data came from.
   *
   * @return the source name
   */
  public String source() {
    return source;
  }
}
