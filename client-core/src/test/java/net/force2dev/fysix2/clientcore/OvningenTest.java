package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The shipped tutorial, Övningen (FX_R02.16, docs/adr/0073): six steps in order, one at a time,
 * each told on the board and reached only by doing it: turn, thrust, brake, hover, an orbit round a
 * planet and a sling. A step done wrong, or a ship lost, does not lock it: the step is still there
 * to do, and the ship comes back at the step it was on.
 */
class OvningenTest {

  static final String FILE = "missions/ovningen.json";

  /** The six steps, in the mission's order, and the word each step's text names it by. */
  private static final List<String> STEPS =
      List.of("vrid", "gasa", "bromsa", "sväva", "bana", "slunga");

  /** The goals the player is shown and has still to reach, in the mission's order. */
  private static List<String> open(List<GoalStatus> goals) {
    List<String> open = new ArrayList<>();
    for (GoalStatus goal : goals) {
      if (goal.shown() && goal.state() == GoalStatus.State.PENDING) {
        open.add(goal.id());
      }
    }
    return open;
  }

  @Test
  @Krav({"FX_R02.16", "FX_R09.16", "FX_R01.09"})
  void theTutorialIsWonFromTheMenuOneStepAtATimeEachToldOnTheBoard() {
    List<String> order = new ArrayList<>();
    List<String> board = new ArrayList<>();
    int[] since = {0};
    MissionRun.Result result =
        MissionRun.fromMenu(
            FILE,
            MissionRun.script(FILE),
            240,
            session -> {
              List<String> open = open(session.view().mission().goals());
              // One step at a time: the player is never shown two things to do.
              assertTrue(open.size() <= 1, "one step at a time: " + open);
              if (!open.isEmpty() && (order.isEmpty() || !order.getLast().equals(open.get(0)))) {
                order.add(open.get(0));
                since[0] = 0;
              }
              // Half a second into a step, the board is typing out what to do in it.
              if (++since[0] == 30 && board.size() < order.size()) {
                for (GamePane pane : session.panes(1280, 720)) {
                  for (HudBlock block : pane.hud()) {
                    for (String line : block.lines()) {
                      if (line.startsWith("> ")) {
                        board.add(line);
                      }
                    }
                  }
                }
              }
            });
    assertEquals(STEPS, order, "the six steps, in order");
    assertEquals(6, board.size(), board.toString());
    for (int step = 0; step < 6; step++) {
      assertTrue(
          board.get(step).startsWith("> Steg " + (step + 1) + " av 6, " + STEPS.get(step)),
          "the board says what to do in step " + (step + 1) + ": " + board.get(step));
    }
    assertTrue(result.won(), result.told());
    assertEquals("Övningen: uppdraget klart", result.title());
    assertEquals("Modern", result.rules(), "the rule set the setup starts a mission under");
    // The scripted pilot's run: 3 stars (75 s, no damage; the level's fuel never runs out).
    assertEquals(3, result.stars(), result.told());
    assertEquals(3, result.kept(), "the win is kept in the player's own files");
    assertTrue(
        result.lines().stream().anyMatch(line -> line.startsWith("Stjärnor ***")),
        result.lines().toString());
  }

  @Test
  @Krav("FX_R02.16")
  void eachStepIsReachedOnlyByDoingItAndAStepDoneWrongIsStillThereToDo() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    LevelDef level = MissionRun.level(FILE);
    MissionPilot script = MissionRun.script(FILE);
    Point ring = MissionScripts.middle(level, "ringen");
    Point stop = MissionScripts.middle(level, "stopprutan");
    Point hover = MissionScripts.middle(level, "svävrutan");
    GateDef gate = MissionScripts.gate(level, "fartporten");

    // 1. Turn: firing without turning the nose at the target does not hit it.
    match.fly(Flight::fire, 3, () -> false);
    assertEquals(List.of("vrid"), open(match.mission().goals()), "fired the way it stood");
    assertTrue(match.fly(script, 20, () -> done(match, "vrid")), "turned and fired");

    // 2. Thrust: turning the nose at the ring without the engine goes nowhere.
    match.fly(
        flight ->
            flight.turnTo(Math.atan2(ring.y() - flight.ship().y(), ring.x() - flight.ship().x())),
        3,
        () -> false);
    assertEquals(List.of("gasa"), open(match.mission().goals()), "turned, engine off");
    assertTrue(match.fly(script, 30, () -> done(match, "gasa")), "thrust into the ring");

    // 3. Brake: flying through the square at speed is not stopping in it.
    match.fly(
        flight -> flight.flyTo(stop.x() + 900, stop.y(), 300, 300),
        30,
        () -> match.view().ship(0).x() > stop.x() + 400);
    assertTrue(match.view().ship(0).x() > stop.x() + 400, "went through the square");
    assertEquals(List.of("bromsa"), open(match.mission().goals()), "through it at speed");
    assertTrue(match.fly(script, 40, () -> done(match, "bromsa")), "came back and stopped in it");

    // 4. Hover: flying through the square over the pad is not hovering in it.
    match.fly(
        flight -> flight.flyTo(hover.x() - 450, hover.y(), 250, 0),
        30,
        () -> match.view().ship(0).x() > hover.x() - 480 && match.view().ship(0).speed() < 10);
    match.fly(
        flight -> flight.flyTo(hover.x() + 900, hover.y(), 250, 250),
        30,
        () -> match.view().ship(0).x() > hover.x() + 400);
    GoalStatus hovered = match.goal("sväva");
    assertTrue(
        hovered.amount() > 0.5 && hovered.amount() < 3,
        "went through the square in " + hovered.amount() + " s");
    assertEquals(GoalStatus.State.PENDING, hovered.state(), "through it without hovering");
    // Nor is falling through it: at rest just above the square, with the engine off, the pull over
    // the pad takes the ship down through the square and out of it.
    double above = MissionScripts.zone(level, "svävrutan").points().get(2).y() + 30;
    match.fly(
        flight -> flight.flyTo(hover.x(), above, 250, 0),
        40,
        () ->
            Math.hypot(match.view().ship(0).x() - hover.x(), match.view().ship(0).y() - above) < 15
                && match.view().ship(0).speed() < 8);
    double before = match.goal("sväva").amount();
    match.fly(flight -> {}, 5, () -> false);
    double fell = match.goal("sväva").amount() - before;
    assertTrue(fell > 0.5 && fell < 3, "fell through the square in " + fell + " s");
    assertTrue(match.view().ship(0).y() < hover.y() - 100, "and out of it, down to the pad");
    assertEquals(GoalStatus.State.PENDING, match.goal("sväva").state(), "the engine off");
    assertTrue(match.fly(script, 60, () -> done(match, "sväva")), "hovered there for its seconds");

    // 5. Orbit: half a lap round the planet and away is not a lap.
    BodyState planet = match.view().body(0);
    assertEquals("Klotet", planet.id());
    double[] swept = {0, Double.NaN};
    match.fly(
        flight -> {
          double angle = Math.atan2(flight.ship().y() - planet.y(), flight.ship().x() - planet.x());
          if (flight.distanceTo(planet.x(), planet.y()) < planet.range()) {
            swept[0] += Double.isNaN(swept[1]) ? 0 : Math.abs(Flight.wrap(angle - swept[1]));
            swept[1] = angle;
          }
          flight.orbit("Klotet", 400);
        },
        120,
        () -> swept[0] > Math.PI);
    assertTrue(swept[0] > Math.PI, "half a lap flown");
    match.fly(
        flight -> flight.flyTo(planet.x(), planet.y() + planet.range() + 300, 300, 0),
        60,
        () -> match.view().ship(0).y() > planet.y() + planet.range() + 100);
    assertEquals(List.of("bana"), open(match.mission().goals()), "half a lap, and away");
    assertTrue(match.fly(script, 120, () -> done(match, "bana")), "a whole lap round the planet");

    // 6. Sling: through the gate at all the speed the engine gives in open space, round the heavy
    // body's pull and not through it, is too slow.
    BodyState iron = match.view().body(1);
    assertEquals("Järnklotet", iron.id());
    double clear = iron.range() + 250;
    double fromX = iron.x() - 300;
    double fromY = iron.y() + clear + 200;
    match.fly(
        flight -> flight.flyTo(fromX, fromY, 300, 0),
        90,
        () ->
            Math.hypot(match.view().ship(0).x() - fromX, match.view().ship(0).y() - fromY) < 60
                && match.view().ship(0).speed() < 10);
    double[] fastest = {0};
    double crossAt = gate.y() + gate.width() / 2 - 150;
    match.fly(
        flight -> {
          fastest[0] = Math.max(fastest[0], flight.ship().speed());
          flight.flyTo(gate.x() + 600, crossAt - 250, 5000, 5000);
        },
        60,
        () -> match.view().ship(0).x() > gate.x() + 100);
    ShipState after = match.view().ship(0);
    assertTrue(after.x() > gate.x() + 100, "came through the gate's line: " + after);
    assertTrue(Math.abs(after.y() - gate.y()) < gate.width() / 2, "within the gate: " + after);
    double softCap =
        net.force2dev.fysix2.clientcore.internal.ShippedMatches.tuning(MissionRun.shipped())
            .value("speed.softCap");
    double asked = MissionScripts.goal(MissionRun.mission(FILE), "slunga").minSpeed();
    assertTrue(asked > softCap, "the gate asks for more than the engine's own top speed");
    assertTrue(
        fastest[0] > softCap - 5 && fastest[0] < softCap + 1,
        "full thrust in open space gives " + fastest[0]);
    assertEquals(List.of("slunga"), open(match.mission().goals()), "through the gate too slow");
    assertFalse(match.mission().over());
    assertTrue(match.fly(script, 120, () -> match.mission().over()), "slung past the heavy body");
    assertTrue(match.mission().won(), "every step done wrong first, and the tutorial still won");

    // Each step was told on the board as it came, and each step after the first saved a
    // checkpoint.
    List<String> told = new ArrayList<>();
    for (SimEvent.MissionText text : match.told(SimEvent.MissionText.class)) {
      told.add(text.id());
    }
    assertEquals(STEPS, told);
    assertEquals(5, match.told(SimEvent.CheckpointSaved.class).size());
  }

  private static boolean done(MissionRun.Match match, String goal) {
    return match.goal(goal).state() == GoalStatus.State.DONE;
  }

  @Test
  @Krav({"FX_R02.16", "FX_R10.09"})
  void aShipLostInAStepComesBackAtThatStepAndTheTutorialIsStillWon() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    MissionDef mission = MissionRun.mission(FILE);
    MissionPilot script = MissionRun.script(FILE);
    assertEquals(99, mission.start().lives(), "more lives than a beginner can lose");
    assertEquals(0, mission.timeLimit(), "and no clock");
    // To the last step, and there straight into the heavy body at full thrust.
    assertTrue(
        match.fly(script, 200, () -> open(match.mission().goals()).equals(List.of("slunga"))));
    BodyState iron = match.view().body(1);
    match.fly(
        flight ->
            flight.push(iron.x() - flight.ship().x(), iron.y() - flight.ship().y(), Flight.EXACT),
        60,
        () -> match.view().status(0).destroyed());
    assertTrue(match.view().status(0).destroyed(), "the ship was lost on the heavy body");
    assertEquals(List.of("igen"), lastTexts(match, 1), "and the board says it starts over");
    // It comes back at the checkpoint the fifth step saved, with the sixth step still to do.
    SimEvent.CheckpointSaved saved = match.told(SimEvent.CheckpointSaved.class).getLast();
    assertTrue(match.fly(flight -> {}, 10, () -> !match.view().status(0).destroyed()));
    ShipState back = match.view().ship(0);
    assertEquals(saved.x(), back.x(), 1.0);
    assertEquals(saved.y(), back.y(), 1.0);
    BodyState planet = match.view().body(0);
    assertTrue(
        back.x() > planet.x() + planet.range()
            && Math.hypot(back.x() - iron.x(), back.y() - iron.y()) > iron.range(),
        "past the planet of the step before, and outside the heavy body's pull: " + back);
    assertEquals(98, match.view().status(0).lives());
    assertEquals(List.of("slunga"), open(match.mission().goals()));
    assertTrue(match.fly(script, 120, () -> match.mission().over()));
    assertTrue(match.mission().won(), "won after a ship lost");
  }

  private static List<String> lastTexts(MissionRun.Match match, int count) {
    List<SimEvent.MissionText> texts = match.told(SimEvent.MissionText.class);
    List<String> last = new ArrayList<>();
    for (int t = Math.max(0, texts.size() - count); t < texts.size(); t++) {
      last.add(texts.get(t).id());
    }
    return last;
  }
}
