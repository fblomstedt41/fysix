package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/**
 * A path names one file (docs/adr/0078): the folders of the player's own levels, missions and
 * campaigns are not the folders of any file the game ships with, so that a path in the progress, in
 * a recording's setup or in a campaign's entries says whose file it means.
 */
class OwnFoldersTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  private static String folder(String path) {
    return path.substring(0, path.indexOf('/'));
  }

  @Test
  void noFolderOfThePlayersOwnFilesIsTheFolderOfAFileTheGameShipsWith() {
    // The game as it ships: its levels, its campaigns and every mission they list.
    GameData data =
        GameData.read(
            path -> {
              try {
                return Files.readAllBytes(ASSETS.resolve(path));
              } catch (IOException e) {
                return null;
              }
            });
    List<String> shipped = new ArrayList<>(GameData.LEVELS);
    shipped.addAll(GameData.CAMPAIGNS);
    shipped.addAll(data.missionPaths);
    data.missions.forEach(mission -> shipped.add(mission.level()));
    assertTrue(data.missionPaths.size() >= 11, "the shipped missions are read: " + shipped);
    TreeSet<String> folders = new TreeSet<>();
    shipped.forEach(path -> folders.add(folder(path)));
    List<String> own = List.of(GameFlow.OWN_LEVELS, GameFlow.OWN_MISSIONS, GameFlow.OWN_CAMPAIGNS);
    for (String folder : own) {
      assertFalse(
          folders.contains(folder),
          "the player's own folder '" + folder + "' is one of the game's: " + folders);
    }
    assertEquals(own.size(), new TreeSet<>(own).size(), "each kind has a folder of its own");
  }
}
