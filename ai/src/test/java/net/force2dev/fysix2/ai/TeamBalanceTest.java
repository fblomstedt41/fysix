package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * The plan's proof of W8's team modes (docs/genomforandeplan.md, W8; docs/adr/0081): on the shipped
 * levels, which are mirrored, each team wins half the matches, 50 ± 5 %. Every level is played in
 * each of its team modes, two medium bots against two, with the slots swapped: for each seed team 0
 * plays once in the first two slots and once in the last two, so that the order the simulation
 * takes the ships in favours neither team. A draw counts half to each, so a level and mode where no
 * one scores would be even by draws alone: on every level and mode at least a fifth of the matches
 * must end with points scored (docs/adr/0088). The matches last at most two minutes and are won at
 * three points; the test shows that they end, and how many end with points scored and how many at
 * the limit. Too long for every commit: it runs in {@code check}. The numbers go to
 * build/bots/lag.md in this module.
 */
@Tag("slow")
class TeamBalanceTest {

  /** The seeds of each level and mode; each is played twice, the slots swapped. */
  static final int SEEDS = 200;

  private static final double SECONDS = 120;

  private static final int LIMIT = 3;

  /** The least share of a level and mode's matches that must end with points scored. */
  private static final double SCORED_FLOOR = 0.2;

  /** What a level and mode came to. */
  record Row(
      String level,
      String mode,
      int matches,
      int wins0,
      int wins1,
      int draws,
      int withPoints,
      int atLimit) {

    double share0() {
      return (wins0 + draws / 2.0) / matches;
    }
  }

  @Test
  @Krav({"FX_R09.01.05", "FX_R09.01.06", "FX_R09.01.07", "FX_R09.01.08", "FX_R09.01.09"})
  void onEveryMirroredLevelEachTeamWinsHalfTheMatchesWithinFivePoints() throws IOException {
    long start = System.nanoTime();
    List<Row> rows = new ArrayList<>();
    for (String path : TeamMatches.LEVELS) {
      LevelDef level = TeamMatches.level(path);
      for (String mode : level.modes()) {
        int wins0 = 0;
        int wins1 = 0;
        int draws = 0;
        int withPoints = 0;
        int atLimit = 0;
        for (long seed = 1; seed <= SEEDS; seed++) {
          for (int[] teams : new int[][] {{0, 0, 1, 1}, {1, 1, 0, 0}}) {
            TeamMatches.Result r = TeamMatches.play(level, mode, SECONDS, LIMIT, seed, teams);
            wins0 += r.winner() == 0 ? 1 : 0;
            wins1 += r.winner() == 1 ? 1 : 0;
            draws += r.winner() < 0 ? 1 : 0;
            withPoints += r.points() > 0 ? 1 : 0;
            atLimit += r.atLimit() ? 1 : 0;
          }
        }
        rows.add(new Row(level.name(), mode, 2 * SEEDS, wins0, wins1, draws, withPoints, atLimit));
      }
    }
    write(rows, (System.nanoTime() - start) / 1e9);
    List<String> off = new ArrayList<>();
    List<String> scoreless = new ArrayList<>();
    int withPoints = 0;
    int matches = 0;
    for (Row row : rows) {
      if (StrictMath.abs(row.share0() - 0.5) > 0.05) {
        off.add(row.level() + " " + row.mode() + ": " + row.share0());
      }
      if (row.withPoints() < SCORED_FLOOR * row.matches()) {
        scoreless.add(row.level() + " " + row.mode() + ": " + row.withPoints());
      }
      withPoints += row.withPoints();
      matches += row.matches();
    }
    assertTrue(off.isEmpty(), "a team's share beyond 50 ± 5 %: " + off);
    assertTrue(
        scoreless.isEmpty(),
        "fewer than a fifth of the matches end with points scored, so draws make the share: "
            + scoreless);
    assertTrue(
        withPoints * 2 > matches,
        "most matches end with points scored: " + withPoints + " of " + matches);
  }

  private static void write(List<Row> rows, double seconds) throws IOException {
    StringBuilder report = new StringBuilder("# Team modes: each team's share\n\n");
    report.append(
        String.format(
            Locale.ROOT,
            "Two medium bots against two, %d seeds a level and mode, each played twice with the"
                + " slots swapped; at most %d s, won at %d points; a draw counts half; at least a"
                + " fifth of each row's matches end with points. %.0f s.%n%n",
            SEEDS,
            (int) SECONDS,
            LIMIT,
            seconds));
    report.append(
        "| Level | Mode | Matches | Team 0 won | Team 1 won | Draws | Team 0's share |"
            + " 95 % interval | With points | At the limit |\n");
    report.append("|---|---|---|---|---|---|---|---|---|---|\n");
    for (Row row : rows) {
      double p = row.share0();
      double half = 1.96 * StrictMath.sqrt(p * (1 - p) / row.matches());
      report.append(
          String.format(
              Locale.ROOT,
              "| %s | %s | %d | %d | %d | %d | %.1f %% | %.1f–%.1f %% | %d | %d |%n",
              row.level(),
              row.mode(),
              row.matches(),
              row.wins0(),
              row.wins1(),
              row.draws(),
              100 * p,
              100 * (p - half),
              100 * (p + half),
              row.withPoints(),
              row.atLimit()));
    }
    Path out = Path.of("build", "bots", "lag.md");
    Files.createDirectories(out.getParent());
    Files.writeString(out, report.toString(), StandardCharsets.UTF_8);
  }
}
