package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import net.force2dev.fysix2.clientcore.api.FlightFiles;
import net.force2dev.fysix2.session.api.Replay;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * A match's recording is saved under a name that says what was played (spelprov P4, docs/adr/0078):
 * a mission's is not named as a duel's.
 */
class MatchFilesTest {

  /** Starts the match of a mode, chosen by so many steps to the right, and leaves it at once. */
  private static void playAndLeave(GameSessionTest.Game game, int steps, String mode) {
    game.select("Spela");
    game.press("Enter");
    game.select("Läge");
    while (!game.value("Läge").equals("Duell")) {
      game.press("Right");
    }
    for (int i = 0; i < steps; i++) {
      game.press("Right");
    }
    assertEquals(mode, game.value("Läge"));
    game.select("Starta");
    game.press("Enter");
    if (game.menu() != null) {
      // A mission's briefing.
      game.press("Enter");
    }
    assertTrue(game.session.matchVisible());
    game.session.frame(GameSessionTest.FRAME);
    game.press("Escape");
    game.select("Avbryt matchen");
    game.press("Enter");
  }

  @Test
  @Krav("FX_R18.09")
  void eachModesRecordingIsSavedUnderANameThatSaysWhatWasPlayed(@TempDir Path directory)
      throws IOException {
    GameSessionTest.Game game = new GameSessionTest.Game();
    playAndLeave(game, 0, "Duell");
    playAndLeave(game, 1, "Lopp");
    playAndLeave(game, 2, "Lopp, först i mål");
    playAndLeave(game, 3, "Vågor");
    playAndLeave(game, 4, "Uppdrag");
    assertEquals(5, game.recordings.size());
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    Path folder = directory.resolve("flygningar");
    FlightFiles files = new FlightFiles(folder, () -> "20261203", log);
    game.recordings.forEach(files::saveMatch);
    List<String> names;
    try (Stream<Path> saved = Files.list(folder)) {
      names = saved.map(path -> path.getFileName().toString()).sorted().toList();
    }
    assertEquals(
        List.of(
            "duell-20261203-1.replay",
            "lopp-20261203-2.replay",
            "lopp-20261203-3.replay",
            "uppdrag-20261203-5.replay",
            "vagor-20261203-4.replay"),
        names);
    // Each file is the recording as it is written, and reads back as the match it was.
    Replay mission = Replay.read(Files.readString(folder.resolve("uppdrag-20261203-5.replay")));
    assertEquals(game.recordings.get(4), mission);
    assertTrue(mission.header().setup().startsWith("mission missions/prov.json "));
    assertEquals(
        game.recordings.get(0).write(),
        Files.readString(folder.resolve("duell-20261203-1.replay")));
    // The log says what was saved, by the mode.
    assertEquals(1, log.count("INFO Duellen sparad i "));
    assertEquals(2, log.count("INFO Loppet sparat i "));
    assertEquals(1, log.count("INFO Vågorna sparade i "));
    assertEquals(1, log.count("INFO Uppdraget sparat i "));
  }

  @Test
  void aRecordingThatCannotBeSavedIsReportedByItsMode(@TempDir Path directory) throws IOException {
    GameSessionTest.Game game = new GameSessionTest.Game();
    playAndLeave(game, 4, "Uppdrag");
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    // A file where the directory should be.
    Path blocked = directory.resolve("flygningar");
    Files.writeString(blocked, "in the way");
    new FlightFiles(blocked, () -> "x", log).saveMatch(game.recordings.get(0));
    assertEquals(1, log.count("WARNING Uppdraget kunde inte sparas i "));
  }
}
