package net.force2dev.fysix2.desktop;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;

/**
 * The player's own files in the user's directory. Isolated: a test changes {@code user.home}, which
 * every test in the JVM shares.
 */
@Isolated
class HomeDirectoryTest {

  @Test
  @Krav("FX_R19.09")
  void aFileWrittenIsReadAgainByTheNextStartAndLiesInTheUsersOwnDirectory(@TempDir Path home)
      throws IOException {
    Path root = home.resolve(".fysix2");
    byte[] content = "{}".getBytes(StandardCharsets.UTF_8);
    assertNull(new HomeDirectory(root).read("rekord.json"), "none yet");
    new HomeDirectory(root).write("rekord.json", content);
    assertArrayEquals(content, new HomeDirectory(root).read("rekord.json"));
    assertArrayEquals(content, Files.readAllBytes(root.resolve("rekord.json")));
    assertFalse(Files.exists(root.resolve("rekord.json.ny")), "no half-written file is left");
    String user = System.getProperty("user.home");
    try {
      System.setProperty("user.home", home.toString());
      HomeDirectory.ofUser().write("prov.json", content);
      assertTrue(Files.exists(root.resolve("prov.json")), "under the user's home, not the game's");
    } finally {
      System.setProperty("user.home", user);
    }
  }

  @Test
  @Krav("FX_R19.10")
  void aBrokenFileIsMovedAsideWithoutLosingAnEarlierOne(@TempDir Path root) throws IOException {
    HomeDirectory files = new HomeDirectory(root);
    files.write("rekord.json", new byte[] {1});
    assertEquals("rekord.json.trasig", files.setAside("rekord.json"));
    files.write("rekord.json", new byte[] {2});
    assertEquals("rekord.json.trasig2", files.setAside("rekord.json"));
    assertArrayEquals(new byte[] {1}, Files.readAllBytes(root.resolve("rekord.json.trasig")));
    assertArrayEquals(new byte[] {2}, Files.readAllBytes(root.resolve("rekord.json.trasig2")));
    assertNull(files.read("rekord.json"));
  }

  @Test
  @Krav("FX_R19.10")
  void aBrokenFileThatCannotBeMovedAsideKeepsItsNameAndTheCallerIsToldSo(@TempDir Path root)
      throws IOException {
    HomeDirectory files = new HomeDirectory(root);
    files.write("rekord.json", new byte[] {1});
    // A folder nothing can be moved into or out of, as on a locked disk.
    java.util.Set<java.nio.file.attribute.PosixFilePermission> before =
        Files.getPosixFilePermissions(root);
    Files.setPosixFilePermissions(
        root, java.nio.file.attribute.PosixFilePermissions.fromString("r-xr-xr-x"));
    try {
      assertEquals("rekord.json", files.setAside("rekord.json"), "the name it still has");
    } finally {
      Files.setPosixFilePermissions(root, before);
    }
    assertArrayEquals(new byte[] {1}, Files.readAllBytes(root.resolve("rekord.json")));
    assertFalse(Files.exists(root.resolve("rekord.json.trasig")));
  }

  @Test
  @Krav({"FX_R19.09", "FX_R11.02"})
  void aFileThatCannotBeWrittenIsSaidSoAndLeavesNothingBehind(@TempDir Path root)
      throws IOException {
    // A file where the folder should be: nothing can be written under it.
    Files.write(root.resolve("banor"), new byte[] {9});
    HomeDirectory files = new HomeDirectory(root);
    assertFalse(files.write("banor/egen.json", new byte[] {1}), "not written");
    assertFalse(Files.exists(root.resolve("banor/egen.json.ny")));
    assertArrayEquals(new byte[] {9}, Files.readAllBytes(root.resolve("banor")));
    assertTrue(files.write("rekord.json", new byte[] {2}), "written");
  }

  @Test
  @Krav("FX_R19.09")
  void aFileNoLongerNeededIsRemovedAndOneThatIsNotThereIsNoFailure(@TempDir Path root)
      throws IOException {
    HomeDirectory files = new HomeDirectory(root);
    files.write("turnering.json", new byte[] {1});
    assertTrue(files.delete("turnering.json"));
    assertNull(files.read("turnering.json"));
    assertTrue(files.delete("turnering.json"), "already gone");
    // A folder that holds a file cannot be removed: it stays, and the call says so.
    files.write("banor/egen.json", new byte[] {2});
    assertFalse(files.delete("banor"));
    assertTrue(Files.exists(root.resolve("banor/egen.json")));
  }

  @Test
  @Krav("FX_R18.14")
  void theFilesOfAFolderAreListedInOrderAndAMissingFolderHasNone(@TempDir Path root) {
    HomeDirectory files = new HomeDirectory(root);
    assertEquals(java.util.List.of(), files.list("banor"));
    files.write("banor/b.json", new byte[] {1});
    files.write("banor/a.json", new byte[] {2});
    files.write("rekord.json", new byte[] {3});
    assertEquals(java.util.List.of("a.json", "b.json"), files.list("banor"));
    assertArrayEquals(new byte[] {2}, files.read("banor/a.json"));
  }

  @Test
  @Krav("FX_R18.14")
  void theShippedFilesTravelInTheProgramItselfWhereverItIsStartedFrom() {
    // The program's own package carries the game's files, so that the window finds them through
    // libGDX's internal files even when it is not started in the assets folder.
    assertFalse(
        Files.exists(Path.of("levels/grottan.json")), "the tests do not run in the assets folder");
    com.badlogic.gdx.Files before = com.badlogic.gdx.Gdx.files;
    try {
      com.badlogic.gdx.Gdx.files = new com.badlogic.gdx.backends.lwjgl3.Lwjgl3Files();
      for (String path :
          java.util.List.of("levels/grottan.json", "data/tuning.json", "text/sv.json")) {
        assertNotNull(HomeDirectoryTest.class.getResource("/" + path), path);
        assertNotNull(LabMode.read(path), "the program reads " + path);
      }
    } finally {
      com.badlogic.gdx.Gdx.files = before;
    }
  }
}
