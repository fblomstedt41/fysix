package net.force2dev.fysix2.client.gdx;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.force2dev.fysix2.format.api.Formats;
import org.junit.jupiter.api.Test;

/**
 * The probe's own levels are read only when the images are rendered, which the fast tests do not
 * do. Reading them here makes a level the format no longer accepts fail at the commit, not at the
 * gate.
 */
class ProbeLevelsTest {

  @Test
  void everyProbeLevelIsALevelTheGameCanRead() throws IOException, URISyntaxException {
    List<Path> levels = new ArrayList<>(levelsIn("/probe"));
    levels.addAll(levelsIn("/probe-start"));
    assertTrue(levels.size() >= 10, "found only " + levels);
    for (Path level : levels) {
      assertDoesNotThrow(
          () -> {
            try (InputStream in = Files.newInputStream(level)) {
              Formats.readLevel(in, level.toString());
            }
          },
          level.toString());
    }
  }

  /** The JSON files of a frozen set, except its data folder, which holds tuning and ships. */
  private static List<Path> levelsIn(String set) throws IOException, URISyntaxException {
    Path root = Path.of(ProbeLevelsTest.class.getResource(set).toURI());
    try (Stream<Path> files = Files.walk(root)) {
      return files
          .filter(path -> path.toString().endsWith(".json"))
          .filter(path -> !root.relativize(path).startsWith("data"))
          .sorted()
          .toList();
    }
  }
}
