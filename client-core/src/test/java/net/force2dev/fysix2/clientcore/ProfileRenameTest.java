package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.ProfilesDef;
import net.force2dev.fysix2.format.api.ProgressDef;
import net.force2dev.fysix2.format.api.RankingDef;
import net.force2dev.fysix2.format.api.RecordsDef;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.TournamentDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * What a profile keeps under its name in the player's files follows it through a rename, and goes
 * with it when it is taken away (FX_R13.09, FX_R09.06; docs/adr/0106, addendum 2026-12-11): its
 * wins, its place on the ranking list, its place in a tournament under way, and the ghosts of its
 * best laps. Every file the game keeps by a profile's name is listed here.
 */
class ProfileRenameTest {

  private static final String LEVEL = "levels/tvillingarna.json";

  private static final String RULES = "data/rules/modern.json";

  /** The files the game keeps by a profile's name, besides the profiles' own. */
  private static final List<String> KEYED_BY_NAME =
      List.of("framsteg.json", "ranglista.json", "turnering.json", "rekord.json");

  /** A ghost's lap: two moments. */
  private static RecordsDef.Ghost ghost(String profile, double seconds) {
    return new RecordsDef.Ghost(
        profile,
        LEVEL,
        "race",
        RULES,
        seconds,
        List.of(new RecordsDef.Sample(0, 100, 200, 0), new RecordsDef.Sample(0.1, 110, 200, 0)));
  }

  /** The player's files: two profiles, Anna and Cilla, with something under each name. */
  private static MemoryHome home() {
    MemoryHome home = new MemoryHome();
    SettingsDef shipped = InputMapperTest.shipped();
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeProfiles(
        new ProfilesDef(
            FormatVersion.PROFILES,
            List.of(
                new ProfilesDef.Profile(
                    "Anna", "red", shipped.players().get(0), ProfilesDef.Stats.NONE),
                new ProfilesDef.Profile(
                    "Cilla", "green", shipped.players().get(1), ProfilesDef.Stats.NONE))),
        out);
    home.files.put("profiler.json", out.toByteArray());
    out = new ByteArrayOutputStream();
    Formats.writeProgress(
        new ProgressDef(
            FormatVersion.PROGRESS,
            List.of(
                new ProgressDef.Entry("Anna", "missions/prov.json", 2),
                new ProgressDef.Entry("Cilla", "missions/prov.json", 3))),
        out);
    home.files.put("framsteg.json", out.toByteArray());
    out = new ByteArrayOutputStream();
    Formats.writeRanking(
        new RankingDef(
            FormatVersion.RANKING,
            List.of(
                new RankingDef.Entry("Anna", 1520, 2, 1, 0, 1),
                new RankingDef.Entry("Cilla", 1480, 2, 1, 0, 1))),
        out);
    home.files.put("ranglista.json", out.toByteArray());
    out = new ByteArrayOutputStream();
    Formats.writeTournament(
        new TournamentDef(
            FormatVersion.TOURNAMENT,
            LEVEL,
            RULES,
            "medium",
            List.of(
                new TournamentDef.Entrant(TournamentDef.PROFILE, "Anna"),
                new TournamentDef.Entrant(TournamentDef.PROFILE, "Cilla")),
            List.of()),
        out);
    home.files.put("turnering.json", out.toByteArray());
    out = new ByteArrayOutputStream();
    Formats.writeRecords(
        new RecordsDef(
            FormatVersion.RECORDS,
            List.of(new RecordsDef.Entry(LEVEL, "race", RULES, false, 40)),
            List.of(ghost("Anna", 41), ghost("Cilla", 42), ghost("", 43))),
        out);
    home.files.put("rekord.json", out.toByteArray());
    return home;
  }

  private static String text(MemoryHome home, String file) {
    byte[] content = home.files.get(file);
    return content == null ? "" : new String(content, StandardCharsets.UTF_8);
  }

  private static RecordsDef records(MemoryHome home) {
    return Formats.readRecords(
        new ByteArrayInputStream(home.files.get("rekord.json")), "rekord.json");
  }

  @Test
  @Krav({"FX_R13.09", "FX_R09.06"})
  void aRenamedProfileKeepsEverythingKeptByItsNameAndADeletedOneTakesItAway() {
    // The W9 gate's architecture review, round 2, D1: a renamed profile kept its wins, its place on
    // the ranking list and in a tournament, but lost the ghosts of its best laps, which stayed in
    // the file under the old name for any new profile of that name to race.
    MemoryHome home = home();
    for (String file : KEYED_BY_NAME) {
      assertTrue(text(home, file).contains("\"Anna\""), file + " holds something of Anna's");
    }
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of(), InputMapperTest.shipped(), System.getLogger("test"), home);
    game.select("Profiler");
    game.press("Enter");
    game.select("Anna");
    game.press("Enter");
    game.select("Namn");
    game.press("Enter");
    for (int i = 0; i < 4; i++) {
      game.press("Delete");
    }
    for (String key : List.of("B", "O", "D", "I", "L")) {
      game.press(key);
    }
    game.press("Enter");
    assertEquals("Bodil", game.menu().title());
    // Renamed: no file of the player's holds the old name any more, and each that held it holds the
    // new one. Cilla's and the guest's are as they were.
    for (Map.Entry<String, byte[]> file : home.files.entrySet()) {
      assertFalse(
          new String(file.getValue(), StandardCharsets.UTF_8).contains("\"Anna\""),
          file.getKey() + " still holds the old name");
    }
    for (String file : KEYED_BY_NAME) {
      assertTrue(text(home, file).contains("\"Bodil\""), file + " follows the new name");
      assertTrue(text(home, file).contains("\"Cilla\""), file + " keeps Cilla's");
    }
    assertEquals(
        List.of(ghost("Bodil", 41), ghost("Cilla", 42), ghost("", 43)), records(home).ghosts());
    // Taken away: its wins, its place on the ranking list and its ghosts go with it; the best
    // time on the level, which is no one's, stays.
    game.select("Ta bort");
    game.press("Enter");
    for (String file : List.of("framsteg.json", "ranglista.json", "rekord.json")) {
      assertFalse(text(home, file).contains("\"Bodil\""), file + " still holds the deleted one");
      assertTrue(text(home, file).contains("\"Cilla\""), file + " keeps Cilla's");
    }
    assertEquals(List.of(ghost("Cilla", 42), ghost("", 43)), records(home).ghosts());
    assertEquals(1, records(home).records().size(), "the level's best time stays");
  }
}
