package net.force2dev.fysix2.desktop;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The player's own files in the user's directory. */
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
}
