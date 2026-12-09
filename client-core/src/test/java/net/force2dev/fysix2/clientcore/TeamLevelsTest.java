package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.internal.GameData;
import net.force2dev.fysix2.clientcore.internal.ShippedMatches;
import net.force2dev.fysix2.editorcore.api.LevelCheck;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.Problem;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.Simulations;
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
                        List.of(),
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
}
