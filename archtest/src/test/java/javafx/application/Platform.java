package javafx.application;

/** Fixture: stands in for JavaFX's platform, so that a planted violation can use JavaFX. */
public final class Platform {

  private Platform() {}

  /** Stands in for JavaFX's question whether it runs on its own thread. */
  public static boolean isFxApplicationThread() {
    return false;
  }
}
