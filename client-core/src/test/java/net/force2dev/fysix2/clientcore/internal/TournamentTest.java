package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.MemoryHome;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.TournamentDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A tournament of up to eight, all against all, three points for a win and one for a draw
 * (FX_R13.07, docs/adr/0082): its order of matches, its table, and how it is kept between starts.
 */
class TournamentTest {

  private static final System.Logger LOG = System.getLogger("test");

  private static TournamentDef.Entrant profile(String name) {
    return new TournamentDef.Entrant(TournamentDef.PROFILE, name);
  }

  private static TournamentDef fresh(int entrants) {
    List<TournamentDef.Entrant> all = new ArrayList<>();
    for (int i = 0; i < entrants; i++) {
      all.add(profile("P" + i));
    }
    return new TournamentDef(
        FormatVersion.TOURNAMENT,
        "levels/tvillingarna.json",
        "data/rules/modern.json",
        "medium",
        all,
        List.of());
  }

  @Test
  @Krav("FX_R13.07")
  void everyEntrantMeetsEveryOtherOnceAndNoOneTwiceInARound() {
    for (int n = 2; n <= TournamentDef.MOST_ENTRANTS; n++) {
      List<int[]> order = Tournament.order(n);
      assertEquals(n * (n - 1) / 2, order.size(), n + " entrants");
      boolean[][] met = new boolean[n][n];
      for (int[] pair : order) {
        assertFalse(met[pair[0]][pair[1]], n + ": " + pair[0] + " and " + pair[1] + " twice");
        met[pair[0]][pair[1]] = true;
        met[pair[1]][pair[0]] = true;
      }
      // A round is n / 2 matches (n even) or (n - 1) / 2 (n odd, one sits out); in each, no one
      // plays twice, so that the players rest between their matches as evenly as they can.
      int perRound = n / 2;
      for (int r = 0; r * perRound < order.size(); r++) {
        boolean[] plays = new boolean[n];
        for (int m = r * perRound; m < (r + 1) * perRound; m++) {
          for (int e : order.get(m)) {
            assertFalse(plays[e], n + ": round " + r + " has " + e + " twice");
            plays[e] = true;
          }
        }
      }
      assertEquals(
          order.stream().map(p -> p[0] + "-" + p[1]).toList(),
          Tournament.order(n).stream().map(p -> p[0] + "-" + p[1]).toList(),
          "the same order every time");
    }
    // Three: the second and third meet first, the first rests.
    assertArrayEquals(new int[] {1, 2}, Tournament.order(3).get(0));
  }

  @Test
  @Krav("FX_R13.07")
  void theTableGivesThreeForAWinAndOneForADrawAndOrdersByPointsThenWins() {
    TournamentDef t = fresh(4);
    List<int[]> order = Tournament.order(4);
    // The first entrant of each match wins, but for the third match, a draw.
    for (int m = 0; m < order.size(); m++) {
      assertArrayEquals(order.get(m), Tournament.next(t), "match " + m);
      t = Tournament.withResult(t, m == 2 ? TournamentDef.Result.DRAW : order.get(m)[0]);
    }
    assertNull(Tournament.next(t), "every match played");
    List<Tournament.Standing> table = Tournament.table(t, RankingTest.RULES);
    int points = 0;
    for (Tournament.Standing s : table) {
      assertEquals(3, s.played());
      assertEquals(s.won() * 3 + s.drawn(), s.points(), "3 for a win, 1 for a draw");
      assertEquals(s.played(), s.won() + s.drawn() + s.lost());
      points += s.points();
    }
    assertEquals(5 * 3 + 2, points, "five decided matches and one draw");
    for (int i = 1; i < table.size(); i++) {
      Tournament.Standing a = table.get(i - 1);
      Tournament.Standing b = table.get(i);
      assertTrue(
          a.points() > b.points()
              || (a.points() == b.points() && a.won() > b.won())
              || (a.points() == b.points() && a.won() == b.won() && a.entrant() < b.entrant()),
          "by points, then wins, then the order they were entered");
    }
    assertEquals(1, Tournament.places(table).get(0));
    // Two guests who draw their one match share the first place, and the page says so.
    TournamentDef two =
        new TournamentDef(
            FormatVersion.TOURNAMENT,
            "levels/tvillingarna.json",
            "data/rules/modern.json",
            "medium",
            List.of(
                new TournamentDef.Entrant(TournamentDef.GUEST, ""),
                new TournamentDef.Entrant(TournamentDef.GUEST, "")),
            List.of(new TournamentDef.Result(0, 1, TournamentDef.Result.DRAW)));
    List<String> lines =
        TournamentMenu.tableLines(RankingTest.SWEDISH, two, RankingTest.RULES, 1000);
    assertTrue(
        lines.contains("Turneringen är slut. Delad första plats: Gäst 1, Gäst 2."),
        lines.toString());
    assertEquals(List.of(1, 1), Tournament.places(Tournament.table(two, RankingTest.RULES)));
  }

  @Test
  @Krav("FX_R13.07")
  void aTournamentUnderWayIsKeptAfterEachMatchResumedAtTheNextStartAndGoneWhenEnded() {
    MemoryHome home = new MemoryHome();
    Tournament store = new Tournament(home, t -> true, LOG);
    assertNull(store.current());
    store.start(fresh(3));
    store.played(2);
    Tournament next = new Tournament(home, t -> true, LOG);
    assertEquals(1, next.current().played().size(), "resumed where it stood");
    assertArrayEquals(Tournament.order(3).get(1), Tournament.next(next.current()));
    next.end();
    assertFalse(home.files.containsKey(Tournament.FILE), "an ended tournament is gone");
    assertNull(new Tournament(home, t -> true, LOG).current());
  }

  @Test
  @Krav({"FX_R13.07", "FX_R19.10"})
  void aTournamentThatCannotBeResumedIsSetAsideAndTheMenuSaysSo() {
    TournamentDef outOfOrder =
        new TournamentDef(
            FormatVersion.TOURNAMENT,
            "levels/tvillingarna.json",
            "data/rules/modern.json",
            "medium",
            fresh(3).entrants(),
            List.of(new TournamentDef.Result(0, 1, 0)));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeTournament(outOfOrder, out);
    for (byte[] content :
        List.of(
            out.toByteArray(),
            "{ \"formatVersion\" : 2 }".getBytes(StandardCharsets.UTF_8),
            "[".getBytes(StandardCharsets.UTF_8))) {
      MemoryHome home = new MemoryHome();
      home.files.put(Tournament.FILE, content);
      Tournament store = new Tournament(home, t -> true, LOG);
      assertNull(store.current());
      assertTrue(home.files.containsKey("turnering.json.trasig"));
      assertFalse(store.notice(RankingTest.SWEDISH).isEmpty());
    }
    // One whose level the game no longer has cannot be played on: set aside too.
    MemoryHome home = new MemoryHome();
    new Tournament(home, t -> true, LOG).start(fresh(2));
    assertNull(new Tournament(home, t -> false, LOG).current());
    assertTrue(home.files.containsKey("turnering.json.trasig"));
  }
}
