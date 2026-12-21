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

  @Test
  @Krav("FX_R18.09")
  void eachTeamModesRecordingIsNamedByItsModeAndAnOldOnePlaysBack(@TempDir Path directory)
      throws IOException {
    // The five team modes follow the mission among the modes (docs/adr/0134).
    GameSessionTest.Game game = new GameSessionTest.Game();
    playAndLeave(game, 5, "Strid");
    playAndLeave(game, 6, "Erövra flaggan");
    playAndLeave(game, 7, "Samlarkamp");
    playAndLeave(game, 8, "Boll");
    playAndLeave(game, 9, "Håll zonen");
    assertEquals(5, game.recordings.size());
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    Path folder = directory.resolve("flygningar");
    FlightFiles files = new FlightFiles(folder, () -> "20261221", log);
    game.recordings.forEach(files::saveMatch);
    List<String> names;
    try (Stream<Path> saved = Files.list(folder)) {
      names = saved.map(path -> path.getFileName().toString()).sorted().toList();
    }
    assertEquals(
        List.of(
            "boll-20261221-4.replay",
            "flagga-20261221-2.replay",
            "samlarkamp-20261221-3.replay",
            "strid-20261221-1.replay",
            "zon-20261221-5.replay"),
        names);
    assertEquals(5, log.count("INFO Lagmatchen sparad i "), "logged as a team match's");
    assertEquals(0, log.count("INFO Duellen sparad i "), "not as a duel's");
    // A recording saved before, under a duel's name, reads back and plays as the match it was:
    // the name is only for the reader.
    Replay flag = game.recordings.get(1);
    Path old = folder.resolve("duell-20261203-1.replay");
    Files.writeString(old, flag.write());
    Replay read = Replay.read(Files.readString(old));
    assertEquals(flag, read);
    assertEquals(
        flag.endHash(),
        net.force2dev.fysix2.clientcore.internal.DuelRecording.play(
            GameSessionTest.data(java.util.Map.of()), "test-build", read),
        "it plays back");
  }

  @Test
  void aTeamMatchsRecordingThatCannotBeSavedIsReportedAsATeamMatchs(@TempDir Path directory)
      throws IOException {
    GameSessionTest.Game game = new GameSessionTest.Game();
    playAndLeave(game, 5, "Strid");
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    Path blocked = directory.resolve("flygningar");
    Files.writeString(blocked, "in the way");
    new FlightFiles(blocked, () -> "x", log).saveMatch(game.recordings.get(0));
    assertEquals(1, log.count("WARNING Lagmatchen kunde inte sparas i "));
    assertEquals(0, log.count("WARNING Duellen kunde inte sparas i "));
  }

  @Test
  @Krav("FX_R18.09")
  void theFolderKeepsTheNewestRecordingsAndAnOlderOneGoesWithItsValues(@TempDir Path directory)
      throws IOException {
    // Since release 1.0 every match is saved in the player's own folder (docs/adr/0136), so the
    // folder keeps only the newest; a flight's values go with its recording, and a file of the
    // player's own is left alone.
    GameSessionTest.Game game = new GameSessionTest.Game();
    playAndLeave(game, 0, "Duell");
    Path folder = directory.resolve("flygningar");
    Files.createDirectories(folder);
    Path oldFlight = folder.resolve("flygning-20261101-1.replay");
    Path oldValues = folder.resolve("flygning-20261101-1-varden.txt");
    Path own = folder.resolve("min-anteckning.txt");
    Files.writeString(oldFlight, game.recordings.get(0).write());
    Files.writeString(oldValues, "värden");
    Files.writeString(own, "egen");
    java.nio.file.attribute.FileTime long_ago =
        java.nio.file.attribute.FileTime.fromMillis(1_000_000_000_000L);
    Files.setLastModifiedTime(oldFlight, long_ago);
    Files.setLastModifiedTime(oldValues, long_ago);
    FlightFiles files = new FlightFiles(folder, () -> "20261221", new ClientFixtures.Kept());
    for (int i = 0; i < FlightFiles.KEPT; i++) {
      files.saveMatch(game.recordings.get(0));
    }
    assertTrue(Files.notExists(oldFlight), "the oldest recording goes");
    assertTrue(Files.notExists(oldValues), "with its values");
    assertTrue(Files.exists(own), "the player's own file stays");
    files.saveMatch(game.recordings.get(0));
    List<String> names;
    try (Stream<Path> saved = Files.list(folder)) {
      names = saved.map(path -> path.getFileName().toString()).toList();
    }
    assertEquals(FlightFiles.KEPT + 1, names.size(), "the newest kept and the player's own file");
    assertTrue(names.contains("duell-20261221-201.replay"), "the newest is kept");
    assertTrue(
        names.stream().noneMatch(name -> name.equals("duell-20261221-1.replay")),
        "the oldest of this run goes when one more is saved: "
            + names.stream().sorted().limit(3).toList());
  }

  @Test
  @Krav("FX_R18.09")
  void aRecordingThatCannotBeClearedAwayIsLoggedAsThatAndTheNewOneAsSaved(@TempDir Path directory)
      throws IOException {
    // The oldest recording's values are a folder with a file in it, which cannot be deleted.
    GameSessionTest.Game game = new GameSessionTest.Game();
    playAndLeave(game, 0, "Duell");
    Path folder = directory.resolve("flygningar");
    Files.createDirectories(folder.resolve("flygning-20261101-1-varden.txt"));
    Files.writeString(folder.resolve("flygning-20261101-1-varden.txt").resolve("egen"), "egen");
    Path oldFlight = folder.resolve("flygning-20261101-1.replay");
    Files.writeString(oldFlight, game.recordings.get(0).write());
    Files.setLastModifiedTime(
        oldFlight, java.nio.file.attribute.FileTime.fromMillis(1_000_000_000_000L));
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    FlightFiles files = new FlightFiles(folder, () -> "20261221", log);
    for (int i = 0; i < FlightFiles.KEPT; i++) {
      files.saveMatch(game.recordings.get(0));
    }
    assertTrue(Files.exists(folder.resolve("duell-20261221-200.replay")), "the newest is saved");
    assertEquals(FlightFiles.KEPT, log.count("INFO Duellen sparad i "), log.lines.toString());
    assertEquals(0, log.count("WARNING Duellen kunde inte sparas i "), log.lines.toString());
    assertEquals(
        1, log.count("WARNING Gamla inspelningar kunde inte tas bort i "), log.lines.toString());
  }
}
