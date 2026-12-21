package net.force2dev.fysix2.desktop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Logger;
import java.util.stream.Stream;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;

/**
 * The program's log and recordings in the player's directory (docs/adr/0136). Isolated: a test adds
 * a handler to the root logger, which every test in the JVM shares.
 */
@Isolated
class ProgramFilesTest {

  @Test
  void recordingsGoToThePlayersDirectoryUnlessThePropertyNamesAnotherFolder(@TempDir Path home) {
    assertEquals(home.resolve("flygningar"), ProgramFiles.flightDirectory(home, null));
    assertEquals(home.resolve("flygningar"), ProgramFiles.flightDirectory(home, " "));
    Path other = home.resolve("annan");
    assertEquals(other, ProgramFiles.flightDirectory(home, other.toString()));
  }

  @Test
  @Krav("FX_R18.10")
  void whatIsLoggedIsWrittenToTheLogInThePlayersDirectoryAndEarlierRunsAreKept(@TempDir Path home)
      throws IOException {
    for (int run = 1; run <= ProgramFiles.LOG_FILES + 2; run++) {
      Handler file = ProgramFiles.startLog(home);
      assertNotNull(file, "the log is open");
      try {
        System.getLogger("fysix.test")
            .log(System.Logger.Level.WARNING, "körning " + run, new IllegalStateException("prov"));
      } finally {
        Logger.getLogger("").removeHandler(file);
        file.close();
      }
    }
    Path logs = home.resolve("logs");
    String newest = Files.readString(logs.resolve(ProgramFiles.NEWEST_LOG), StandardCharsets.UTF_8);
    int last = ProgramFiles.LOG_FILES + 2;
    assertTrue(newest.contains("WARNING fysix.test: körning " + last), newest);
    assertTrue(newest.contains("java.lang.IllegalStateException: prov"), newest);
    assertTrue(newest.contains("\tat "), "with where it was thrown: " + newest);
    assertFalse(newest.contains("körning " + (last - 1)), "a new file for each run");
    assertTrue(
        Files.readString(logs.resolve("fysix2.1.log")).contains("körning " + (last - 1)),
        "the run before is kept");
    try (Stream<Path> files = Files.list(logs)) {
      List<String> names =
          files.map(f -> f.getFileName().toString()).filter(n -> n.endsWith(".log")).toList();
      assertEquals(ProgramFiles.LOG_FILES, names.size(), "only the newest are kept: " + names);
    }
  }

  @Test
  void aLogThatCannotBeOpenedLeavesTheGameWithoutTheFile(@TempDir Path home) throws IOException {
    // A file where the log's folder should be.
    Files.write(home.resolve("logs"), new byte[] {1});
    assertNull(ProgramFiles.startLog(home));
  }
}
