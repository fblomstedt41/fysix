package net.force2dev.fysix2.desktop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The program's version comes from the build and from git, not from a label set by hand. */
class VersionTest {

  private static String git(String... args) throws IOException, InterruptedException {
    String[] command = new String[args.length + 1];
    command[0] = "git";
    System.arraycopy(args, 0, command, 1, args.length);
    Process process =
        // Run where the test runs, inside the repository.
        new ProcessBuilder(command).redirectErrorStream(true).start();
    String out = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    assertEquals(0, process.waitFor(), out);
    return out.strip();
  }

  @Test
  @Krav("FX_R18.23")
  void theProgramVersionIsTheCommitTheProgramWasBuiltFrom() throws Exception {
    String version = Version.current();
    String commit = git("rev-parse", "--short=12", "HEAD");
    assertTrue(version.contains(commit), version + " names the commit " + commit);
    boolean changed = !git("status", "--porcelain", "--untracked-files=no").isEmpty();
    assertEquals(changed, version.endsWith("-dirty"), "a changed tree is said: " + version);
  }

  @Test
  @Krav("FX_R18.23")
  void theProgramVersionIsTheReleaseVersionAPlusAndTheCommit() throws Exception {
    // The release version is set in one place, gradle.properties (docs/adr/0136); the build gives
    // it to the tests as well as to the program and its package.
    String release = System.getProperty("fysix.releaseVersion");
    assertTrue(release != null && release.matches("\\d+\\.\\d+\\.\\d+"), "release " + release);
    String version = Version.current();
    String commit = git("rev-parse", "--short=12", "HEAD");
    assertTrue(
        version.startsWith(release + "+" + commit), version + " is " + release + "+" + commit);
  }
}
