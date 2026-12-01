package net.force2dev.fysix2.desktop;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * The program's version: the commit it was built from, which the build writes into the program's
 * resources. Every recording carries it, and one made with another version is not played back
 * (FX_R18.23).
 */
final class Version {

  /** Where the build puts the version. */
  static final String RESOURCE = "/fysix2/version.txt";

  /** The version of a program not built by Gradle, which has no version file. */
  static final String UNKNOWN = "unknown";

  private Version() {}

  /** The version this program was built as. */
  static String current() {
    try (InputStream in = Version.class.getResourceAsStream(RESOURCE)) {
      if (in == null) {
        return UNKNOWN;
      }
      String text = new String(in.readAllBytes(), StandardCharsets.UTF_8).strip();
      return text.isEmpty() || text.lines().count() != 1 ? UNKNOWN : text;
    } catch (IOException e) {
      throw new java.io.UncheckedIOException("the version file cannot be read", e);
    }
  }
}
