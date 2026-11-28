package net.force2dev.fysix2.session.api;

/** A recording cannot be played: it is damaged, or was made with another program, level or data. */
public final class ReplayException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  /**
   * Creates the exception.
   *
   * @param message what is wrong
   */
  public ReplayException(String message) {
    super(message);
  }
}
