package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import net.force2dev.fysix2.clientcore.internal.GameData;
import net.force2dev.fysix2.clientcore.internal.ShippedMatches;
import net.force2dev.fysix2.editorcore.api.LevelCheck;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.Problem;
import net.force2dev.fysix2.format.api.BaseDef;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.HoldZoneDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The shipped levels of the team modes (FX_R09.17, docs/adr/0081): at least three for each, each
 * playable in its modes by as many ships as the mode and its start points allow, in two teams and,
 * where the mode allows it, alone; each opens in the editor without a problem and is saved back the
 * same.
 */
class TeamLevelsTest {

  @Test
  @Krav({"FX_R09.17", "FX_R09.01"})
  void everyTeamModeShipsWithThreeLevelsOrMoreThatArePlayedAndEdited() {
    GameData data = GameSessionTest.data(Map.of());
    List<String> problems = new ArrayList<>();
    for (String mode : LevelDef.TEAM_MODES) {
      int shipped = 0;
      for (String path : GameData.LEVELS) {
        LevelDef level = ShippedMatches.shippedLevel(data, path);
        if (!level.modes().contains(mode)) {
          continue;
        }
        shipped++;
        int most =
            Math.min(
                level.spawns().size(),
                MatchSetup.COLLECT.equals(mode) || MatchSetup.HOLD.equals(mode) ? 8 : 16);
        boolean alone = !MatchSetup.FLAG.equals(mode) && !MatchSetup.BALL.equals(mode);
        for (int n = 2; n <= most; n++) {
          for (boolean teams : alone ? new boolean[] {true, false} : new boolean[] {true}) {
            List<Pilot> pilots = new ArrayList<>();
            for (int i = 0; i < n; i++) {
              pilots.add(new Pilot(ShippedMatches.fighter(data), teams ? i % 2 : i, 3));
            }
            for (String problem :
                Simulations.check(
                    new MatchSetup(
                        level,
                        ShippedMatches.tuning(data),
                        ShippedMatches.timed(data, 300),
                        ShippedMatches.weapons(data),
                        pilots,
                        0L,
                        mode,
                        ShippedMatches.enemyShips(data),
                        null,
                        "medium",
                        3))) {
              problems.add(
                  path + " " + mode + " " + n + (teams ? " in teams" : " alone") + ": " + problem);
            }
          }
        }
        LevelDocument document =
            LevelDocument.open(
                ShippedMatches.file(data, path), path, ShippedMatches.editorDefaults(data));
        for (Problem problem :
            LevelCheck.check(document.level(), null, ShippedMatches.play(data))) {
          problems.add(path + " in the editor: " + problem.message());
        }
        LevelDocument again =
            LevelDocument.open(document.file(path), path, ShippedMatches.editorDefaults(data));
        assertEquals(document.level(), again.level(), path + " saved by the editor reads back");
      }
      assertTrue(shipped >= 3, mode + ": " + shipped + " shipped levels");
    }
    assertEquals(List.of(), problems);
  }

  /** What a test of a description needs: the level, a match on it, and the fighter's engine. */
  private record Facts(LevelDef level, WorldView view, double engine) {

    /** How hard everything pulls at a place, in e/s². */
    double pull(double x, double y) {
      Vec2 g = view.gravityAt(x, y);
      return Math.hypot(g.x(), g.y());
    }

    /** Tells whether a place is beyond the reach of every body, wherever its orbit takes it. */
    boolean beyondEveryBody(double x, double y) {
      for (BodyDef body : level.bodies()) {
        double cx = body.x();
        double cy = body.y();
        double off = 0;
        if (body.orbit() != null) {
          BodyDef centre =
              level.bodies().stream()
                  .filter(b -> b.id().equals(body.orbit().around()))
                  .findFirst()
                  .orElseThrow();
          cx = centre.x();
          cy = centre.y();
          off = body.orbit().radius();
        }
        if (Math.abs(Math.hypot(x - cx, y - cy) - off) < body.range()) {
          return false;
        }
      }
      return true;
    }

    /** The team bases, of one team each. */
    List<BaseDef> teamBases() {
      return level.bases().stream().filter(b -> b.team() >= 0).toList();
    }

    /** The most anything pulls along the straight way between the two teams' bases. */
    double mostOnTheWayBetweenTheBases() {
      BaseDef a = teamBases().get(0);
      BaseDef b = teamBases().get(1);
      double most = 0;
      for (double t = 0; t <= 1; t += 0.002) {
        most = Math.max(most, pull(a.x() + t * (b.x() - a.x()), a.y() + t * (b.y() - a.y())));
      }
      return most;
    }

    /** The least and the most anything pulls in the first zone to hold, round its middle. */
    double[] inTheZone() {
      HoldZoneDef zone = level.holdZones().get(0);
      double least = Double.MAX_VALUE;
      double most = 0;
      for (double r = zone.inner(); r <= zone.outer(); r += 10) {
        for (int a = 0; a < 72; a++) {
          double pull =
              pull(
                  zone.x() + r * Math.cos(a * Math.PI / 36),
                  zone.y() + r * Math.sin(a * Math.PI / 36));
          least = Math.min(least, pull);
          most = Math.max(most, pull);
        }
      }
      return new double[] {least, most};
    }
  }

  /** A thing a description says, by its words, and whether the level's file bears it out. */
  private record Claim(String level, String words, Predicate<Facts> holds) {}

  /**
   * What the team levels' descriptions say, or said before the W8 gate's level review (its N3 to
   * N5, docs/adr/0091), and whether each is so in the file. A claim is judged when its words are in
   * the description.
   */
  private static final List<Claim> CLAIMS =
      List.of(
          new Claim(
              "levels/mankarusellen.json",
              "kristallerna ligger där planeten drar",
              f ->
                  f.level().crystals().stream()
                              .filter(c -> !f.beyondEveryBody(c.x(), c.y()))
                              .count()
                          * 2
                      > f.level().crystals().size()),
          new Claim(
              "levels/mankarusellen.json",
              "baserna och de flesta kristallerna ligger utanför dragen",
              f ->
                  f.level().bases().stream().allMatch(b -> f.beyondEveryBody(b.x(), b.y()))
                      && f.level().crystals().stream()
                                  .filter(c -> f.beyondEveryBody(c.x(), c.y()))
                                  .count()
                              * 2
                          > f.level().crystals().size()),
          new Claim(
              "levels/mankarusellen.json",
              "bara de fyra närmast planeten",
              f ->
                  f.level().crystals().stream()
                          .filter(c -> !f.beyondEveryBody(c.x(), c.y()))
                          .count()
                      == 4),
          new Claim(
              "levels/brunnarna.json",
              "högt uppe vid väggarna",
              f -> f.teamBases().stream().allMatch(b -> b.y() > f.level().height() / 2)),
          new Claim(
              "levels/brunnarna.json",
              "under halva höjden",
              f -> f.teamBases().stream().allMatch(b -> b.y() < f.level().height() / 2)),
          new Claim(
              "levels/brunnarna.json", "två tak som hänger", f -> f.level().walls().size() == 2),
          new Claim(
              "levels/dubbelstjarnan.json",
              "tar fart runt en planet",
              f -> f.mostOnTheWayBetweenTheBases() > f.engine() / 10),
          new Claim(
              "levels/dubbelstjarnan.json",
              "drar de bara svagt",
              f -> f.mostOnTheWayBetweenTheBases() <= f.engine() / 10),
          new Claim(
              "levels/fyrklovern.json",
              "knuffas ut av minsta stöt",
              f -> f.inTheZone()[1] > f.engine() / 10),
          new Claim(
              "levels/fyrklovern.json",
              "en lätt hand på gasen",
              f -> f.inTheZone()[1] <= f.engine() / 10),
          new Claim(
              "levels/vagskalen.json",
              "på den raka vägen",
              f -> {
                BaseDef a = f.teamBases().get(0);
                BaseDef b = f.teamBases().get(1);
                BodyDef planet = f.level().bodies().get(0);
                double dx = b.x() - a.x();
                double dy = b.y() - a.y();
                double off =
                    Math.abs(dx * (planet.y() - a.y()) - dy * (planet.x() - a.x()))
                        / Math.hypot(dx, dy);
                return off < planet.radius();
              }),
          new Claim(
              "levels/moderskeppen.json",
              "två lag med var sitt moderskepp",
              f ->
                  f.level().motherShips().size() == 2
                      && f.level().motherShips().get(0).team() == 0
                      && f.level().motherShips().get(1).team() == 1),
          new Claim(
              "levels/moderskeppen.json",
              "planeten i mitten skyddar mot tornens eld",
              f -> {
                // The planet stands on the line between the two mother ships, between them.
                var a = f.level().motherShips().get(0);
                var b = f.level().motherShips().get(1);
                BodyDef planet = f.level().bodies().get(0);
                double dx = b.x() - a.x();
                double dy = b.y() - a.y();
                double length = Math.hypot(dx, dy);
                double off =
                    Math.abs(dx * (planet.y() - a.y()) - dy * (planet.x() - a.x())) / length;
                double along = (dx * (planet.x() - a.x()) + dy * (planet.y() - a.y())) / length;
                return off < planet.radius() && along > 0 && along < length;
              }),
          new Claim(
              "levels/vagskalen.json",
              "där den som står still faller",
              f -> f.inTheZone()[0] > f.engine() / 10));

  @Test
  @Krav("FX_R01.08")
  void eachTeamLevelsDescriptionSaysOnlyWhatItsFileHolds() {
    // The W8 gate's level review, N3 to N5: Månkarusellen said its crystals lay where the planet
    // pulls (four of ten do), Brunnarna that its bases stood high up (at 37 % of its height),
    // Dubbelstjärnan that a carrier gains speed round a planet (the straight way feels at most
    // 5.5 e/s²), Fyrklövern that the slightest knock pushes a ship out of the saddle (whose pull
    // is under 3 e/s²). Worked out from each file, with the fighter's engine as the measure.
    GameData data = GameSessionTest.data(Map.of());
    List<String> wrong = new ArrayList<>();
    for (String path : GameData.LEVELS) {
      LevelDef level = ShippedMatches.shippedLevel(data, path);
      if (level.modes().stream().noneMatch(LevelDef.TEAM_MODES::contains)) {
        continue;
      }
      String mode = level.modes().get(0);
      List<Pilot> pilots =
          List.of(
              new Pilot(ShippedMatches.fighter(data), 0, 3),
              new Pilot(ShippedMatches.fighter(data), 1, 3));
      Simulation match =
          Simulations.create(
              new MatchSetup(
                  level,
                  ShippedMatches.tuning(data),
                  ShippedMatches.timed(data, 300),
                  ShippedMatches.weapons(data),
                  pilots,
                  0L,
                  mode,
                  ShippedMatches.enemyShips(data),
                  null,
                  "medium",
                  3));
      Facts facts = new Facts(level, match.view(), match.view().status(0).acceleration());
      String said = level.description().toLowerCase(Locale.ROOT);
      int judged = 0;
      for (Claim claim : CLAIMS) {
        if (claim.level().equals(path) && said.contains(claim.words())) {
          judged++;
          if (!claim.holds().test(facts)) {
            wrong.add(level.name() + " says \"" + claim.words() + "\", and it is not so");
          }
        }
      }
      if (judged == 0) {
        wrong.add(level.name() + ": nothing its description says is checked here");
      }
    }
    assertEquals(List.of(), wrong);
  }
}
