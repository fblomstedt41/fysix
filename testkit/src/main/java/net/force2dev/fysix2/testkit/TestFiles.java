package net.force2dev.fysix2.testkit;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

/**
 * Game files that only tests use (docs/adr/0073): the test campaign {@code campaigns/prov.json},
 * its missions {@code missions/prov.json} and {@code missions/provflygning.json}, and their level
 * {@code levels/uppdragsprov.json}. They were shipped until the game had a tutorial and a campaign
 * of its own; the tests of the mission system, the campaign and the editor still play them, under
 * the same paths.
 */
public final class TestFiles {

  /** The test campaign, which the tests' game has in place of the shipped one. */
  public static final String CAMPAIGN = "campaigns/prov.json";

  private TestFiles() {}

  /**
   * Reads a test file.
   *
   * @param path the file's path as a game file, such as {@code missions/prov.json}
   * @return its bytes, or null when there is no such test file
   */
  public static byte[] bytes(String path) {
    try (InputStream in = TestFiles.class.getResourceAsStream("files/" + path)) {
      return in == null ? null : in.readAllBytes();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
