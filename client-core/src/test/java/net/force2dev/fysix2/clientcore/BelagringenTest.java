package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.MotherShipState;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The shipped mission Belägringen (docs/adr/0084, the idea table of chapter 9): the mother ship
 * Härskaren knocked out part by part, its shield generator, a turret, its engine before it reaches
 * the station, and its core.
 */
class BelagringenTest {

  static final String FILE = "missions/belagringen.json";

  @Test
  @Krav({"FX_R09.16", "FX_R03.12", "FX_R12.08", "FX_R07.03.17"})
  void belagringenIsWonFromTheMenuPartByPart() {
    List<String> order = new ArrayList<>();
    double[] coreHurt = {Double.NaN};
    double[] stopped = {Double.NaN};
    boolean[] reached = {false};
    String[] shown = {"", ""};
    MissionRun.Result result =
        MissionRun.fromMenu(
            FILE,
            MissionRun.script(FILE),
            300,
            session -> {
              WorldView view = session.view();
              if (view.motherShips().isEmpty()) {
                return;
              }
              MotherShipState mother = view.motherShips().get(0);
              for (MotherShipState.Part part : mother.parts()) {
                String name = part.id().substring(part.id().indexOf('.') + 1);
                if (part.destroyed() && !order.contains(name)) {
                  order.add(name);
                }
                if (name.equals("kärna")
                    && part.hull() < part.fullHull()
                    && Double.isNaN(coreHurt[0])) {
                  coreHurt[0] = order.size();
                }
              }
              if (!mother.moving() && Double.isNaN(stopped[0])) {
                stopped[0] = mother.x();
              }
              reached[0] |= mother.x() >= 4600;
              for (var pane : session.panes(1280, 720)) {
                for (var block : pane.hud()) {
                  List<String> lines = block.lines();
                  for (int k = 0; k + 1 < lines.size() && shown[0].isEmpty(); k++) {
                    if (lines.get(k).startsWith("Härskaren: ")) {
                      shown[0] = lines.get(k);
                      shown[1] = lines.get(k + 1);
                    }
                  }
                }
              }
            });
    assertTrue(result.won(), result.told() + " " + order);
    assertEquals("Belägringen: uppdraget klart", result.title());
    // The scripted pilot's run: 3 stars (93 s, no fuel counted, 15 damage).
    assertEquals(3, result.stars(), result.told());
    assertEquals(3, result.kept());
    // The display named the mother ship's parts while it was near.
    assertTrue(shown[0].startsWith("Härskaren: sköld"), shown[0]);
    assertTrue(shown[1].startsWith("Kärna "), shown[1]);
    for (String goal : List.of("skölden", "tornet", "motorn", "kärnan")) {
      assertEquals(GoalStatus.State.DONE, result.goal(goal), goal);
    }
    // Part by part: the generator before the turret, the turret before the engine, the engine
    // before the core; the core was hurt only once the generator was gone.
    assertTrue(
        order.indexOf("sköld") >= 0 && order.indexOf("sköld") < order.indexOf("aktertorn-babord"),
        order.toString());
    assertTrue(order.indexOf("aktertorn-babord") < order.indexOf("motor"), order.toString());
    assertTrue(order.indexOf("motor") < order.indexOf("kärna"), order.toString());
    assertTrue(coreHurt[0] > order.indexOf("sköld"), "the core was hurt after the generator went");
    // The engine's loss stopped it short of the station.
    assertFalse(Double.isNaN(stopped[0]));
    assertFalse(reached[0], "it never reached the station");
  }

  @Test
  @Krav({"FX_R09.16", "FX_R12.08"})
  void theCoreIsNotHurtWhileTheShieldGeneratorStandsAndTheShortcutIsNotEnough() {
    // A pilot that fires at the core from astern, through the engine, and nothing else: the engine
    // goes, and with it the ship's motion, but the core takes nothing while the generator stands.
    LevelDef level = MissionRun.level(FILE);
    MissionDef mission = MissionRun.mission(FILE);
    assertEquals(1, level.motherShips().size());
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    MissionPilot astern = new Siege(MissionRun.weapon("cannon"), "kärna" + Siege.ASTERN);
    match.fly(astern, 150, () -> false);
    MotherShipState mother = match.view().motherShips().get(0);
    MotherShipState.Part core = Siege.part(mother, "kärna");
    assertTrue(Siege.part(mother, "motor").destroyed(), "the engine in the way went");
    assertEquals(core.fullHull(), core.hull(), "the core took nothing");
    assertFalse(mother.destroyed());
    assertEquals(GoalStatus.State.PENDING, match.goal("kärnan").state());
    assertFalse(match.mission().won());
    assertTrue(
        match.told(SimEvent.ObjectDestroyed.class).stream()
            .noneMatch(d -> d.id().equals("Härskaren.kärna")));
    assertTrue(mission.goals().stream().allMatch(g -> !g.id().equals("kärnan") || g.required()));
  }

  /**
   * When a part of Härskaren was destroyed, in the mission's seconds; not a number if it was not.
   */
  private static double destroyedAt(MissionRun.Match match, String part) {
    for (SimEvent.ObjectDestroyed gone : match.told(SimEvent.ObjectDestroyed.class)) {
      if (gone.id().equals("Härskaren." + part)) {
        return gone.tick() * SimConstants.TICK_SECONDS;
      }
    }
    return Double.NaN;
  }

  private static String text(String id) {
    return MissionRun.mission(FILE).texts().stream()
        .filter(text -> text.id().equals(id))
        .findFirst()
        .orElseThrow()
        .text();
  }

  @Test
  @Krav({"FX_R09.16", "FX_R12.08"})
  void theTurretAndTheEngineAreNotKnockedOutForThePlayerByBlowingUpTheCoreFirst() {
    // The W8 gate's mission review, D2 (docs/adr/0091): when the core goes, every part left breaks
    // up, and that ticked the goals for the turret and the engine. Its plan B: the hangar, then the
    // bow and the generator from ahead, then the hull section babord3 and the core behind it from
    // port, the turret and the engine never fired at. Before, it was won with three stars at 81.8
    // s.
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    Siege planned =
        new Siege(
            MissionRun.weapon("cannon"),
            List.of("hangar", "bog", "sköld", "babord3", "kärna"),
            List.of(-100.0, 0.0, 0.0, 90.0, 90.0));
    match.fly(planned, 300, () -> match.mission().over());
    double core = destroyedAt(match, "kärna");
    String told =
        (match.mission().won() ? "won" : "lost")
            + " at "
            + match.mission().seconds()
            + " s with "
            + match.mission().stars()
            + " stars; the core went at "
            + core
            + " s";
    assertFalse(Double.isNaN(core), "the plan blew up the core: " + told);
    assertEquals(core, destroyedAt(match, "aktertorn-babord"), "the turret broke up with it");
    assertEquals(core, destroyedAt(match, "motor"), "and the engine");
    assertTrue(match.mission().over(), told);
    assertFalse(match.mission().won(), "won without the turret and the engine: " + told);
    assertEquals(
        "för tidigt", match.told(SimEvent.MissionText.class).getLast().id(), "and told why");
  }

  @Test
  @Krav("FX_R09.16")
  void theTextAfterTheEngineSendsThePlayerToTheSideTheCoreIsOpenFrom() {
    // The review's D3: the text told when the engine goes said to fire at the core from ahead,
    // where the armour (500 hull) and the hull sections cover it, and followed, the core went 58.4
    // s after the engine. A pilot that does what the texts say, the core from the side `motor`
    // names, wins, with the core gone soon after the engine.
    String after = text("motor");
    double side = after.contains("bakifrån") ? 180 : after.contains("framifrån") ? 0 : Double.NaN;
    assertFalse(Double.isNaN(side), "the text names a side: " + after);
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    Siege following =
        new Siege(
            MissionRun.weapon("cannon"),
            List.of("hangar", "bog", "sköld", "aktertorn-babord", "motor", "kärna"),
            List.of(-100.0, 0.0, 0.0, 120.0, 180.0, side));
    match.fly(following, 300, () -> match.mission().over());
    double engine = destroyedAt(match, "motor");
    double core = destroyedAt(match, "kärna");
    String told =
        (match.mission().won() ? "won" : "lost")
            + " at "
            + match.mission().seconds()
            + " s; the engine went at "
            + engine
            + " s and the core at "
            + core
            + " s";
    assertTrue(match.mission().won(), told);
    assertTrue(core - engine < 20, "the core went soon after the engine: " + told);
  }
}
