package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.Action;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ZoneDef;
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
    // The scripted pilot's run: 3 stars (73 s, no damage; the level's fuel never runs out).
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

  /** What the script's run of the third step did with the brake and the engine. */
  private static final class Stop {
    /** Frames the script held the key of the ship's equipment. */
    int brakeKey;

    /** Frames the simulation told of the brake being on. */
    int braking;

    /** The ship's speed when the brake first was on, and how far its nose was off its way. */
    double speedAtBrake;

    double noseOff;

    /** Frames the engine's key was held, or the engine on, from the brake's first step on. */
    int engineAfter;

    /** The most speed the ship had inside the square. */
    double fastestInside;
  }

  /** Flies the script to the third step and through it, at most some seconds, and watches. */
  private static Stop flyTheThirdStep(MissionRun.Match match, double seconds) {
    MissionPilot script = MissionRun.script(FILE);
    ZoneDef square = MissionScripts.zone(MissionRun.level(FILE), "stopprutan");
    assertTrue(
        match.fly(script, 60, () -> open(match.mission().goals()).equals(List.of("bromsa"))),
        "the script came to the third step");
    Stop stop = new Stop();
    match.fly(
        flight -> {
          ShipState ship = flight.ship();
          if (MissionScripts.inside(square, ship.x(), ship.y())) {
            stop.fastestInside = Math.max(stop.fastestInside, ship.speed());
          }
          if (flight.view().status(0).braking() && stop.braking++ == 0) {
            stop.speedAtBrake = ship.speed();
            stop.noseOff =
                Math.abs(
                    Flight.wrap(ship.heading() - Math.atan2(ship.velocityY(), ship.velocityX())));
          }
          script.fly(flight);
          if (flight.keys().contains(Action.ABILITY)) {
            stop.brakeKey++;
          }
          if (stop.braking > 0 && (flight.keys().contains(Action.THRUST) || ship.thrust() > 0)) {
            stop.engineAfter++;
          }
        },
        seconds,
        () -> done(match, "bromsa"));
    return stop;
  }

  /**
   * The third step as the script flies it (docs/adr/0073): into the square nose first at speed, and
   * there the brake's key alone. The mission format cannot ask for the brake itself, so this shows
   * that the tutorial's ship has a brake that stops it when the step's text says to use it, and
   * that the scripted run rests on it; it does not show that the step needs the brake, and it does
   * not: turning round and burning stops the ship too.
   */
  @Test
  @Krav("FX_R02.16")
  void theScriptStopsInTheThirdStepWithTheBrakeAloneAndWithoutABrakeItDoesNotStop() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    Stop stop = flyTheThirdStep(match, 40);
    assertTrue(done(match, "bromsa"), "stopped in the square");
    assertTrue(stop.brakeKey > 0 && stop.braking > 0, "the brake's key was held, and it braked");
    assertTrue(stop.speedAtBrake > 200, "it came into the square at " + stop.speedAtBrake);
    assertTrue(
        stop.noseOff < Math.toRadians(30),
        "nose first, not turned round: " + Math.toDegrees(stop.noseOff));
    assertEquals(0, stop.engineAfter, "the engine was off from the brake's first step to the stop");
    assertTrue(match.view().ship(0).speed() <= 10, "at rest: " + match.view().ship(0).speed());

    // The same mission with the brake taken off its ship: the script holds the same key, nothing
    // brakes, and the ship goes through the square at speed with the step left to do.
    MissionRun.Match without = withoutTheBrake();
    Stop none = flyTheThirdStep(without, 40);
    assertTrue(none.brakeKey > 0, "the script held the brake's key");
    assertEquals(0, none.braking, "and nothing braked");
    assertTrue(none.fastestInside > 200, "through the square at " + none.fastestInside);
    assertEquals(List.of("bromsa"), open(without.mission().goals()), "the step is still to do");
  }

  /**
   * The tutorial in a match of its own, with the brake taken off its ship in the mission's file.
   */
  private static MissionRun.Match withoutTheBrake() {
    String file = new String(MissionRun.bytes(FILE), java.nio.charset.StandardCharsets.UTF_8);
    String bare = file.replace("\"ability\" : \"brake\"", "\"ability\" : \"\"");
    assertFalse(bare.equals(file), "the tutorial's ship carries the brake");
    java.util.Map<String, byte[]> files = new java.util.LinkedHashMap<>(GameSessionTest.shipped());
    files.put(FILE, bare.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    return new MissionRun.Match(GameSessionTest.data(files), FILE);
  }

  /**
   * What the tutorial does not ask (docs/adr/0073): the third step is made without a brake too, by
   * turning round and burning, as its text also says. Not tagged with FX_R02.16: it shows a limit
   * of the step, not a part of the requirement.
   */
  @Test
  void theThirdStepIsAlsoMadeWithoutABrakeByTurningRoundAndBurning() {
    MissionRun.Match without = withoutTheBrake();
    MissionPilot script = MissionRun.script(FILE);
    Point stop = MissionScripts.middle(MissionRun.level(FILE), "stopprutan");
    assertTrue(
        without.fly(script, 60, () -> open(without.mission().goals()).equals(List.of("bromsa"))));
    int[] braking = {0};
    assertTrue(
        without.fly(
            flight -> {
              braking[0] += flight.view().status(0).braking() ? 1 : 0;
              flight.flyTo(stop.x(), stop.y(), 300, 0);
            },
            40,
            () -> done(without, "bromsa")),
        "stopped in the square with the engine alone");
    assertEquals(0, braking[0], "no brake was on");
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

  @Test
  @Krav({"FX_R02.16", "FX_R09.16"})
  void theSlingStepIsNotMadeOnTheCannonsRecoilOrABombsBlast() {
    GateDef gate = MissionScripts.gate(MissionRun.level(FILE), "fartporten");
    MissionPilot script = MissionRun.script(FILE);
    double softCap =
        net.force2dev.fysix2.clientcore.internal.ShippedMatches.tuning(MissionRun.shipped())
            .value("speed.softCap");
    List<String> made = new ArrayList<>();
    List<String> tried = new ArrayList<>();
    int[] shots = {0};
    // The mission review's shortcuts H1 and H5, tried at the tutorial's gate (docs/adr/0077).
    // Recoil: to the engine's top speed in open space, and then the nose backward and the fire
    // key held, the engine off, all the way to the gate. Within a body's pull, speed above the
    // engine's limit does not fall back. From the step's own start, toward a pass beside the heavy
    // body; and from the hall in the west, through the pulls of both bodies.
    for (double[] run : new double[][] {{0, 0, 600}, {0, 0, 1000}, {2900, 3500, 900}}) {
      MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
      assertTrue(
          match.fly(script, 200, () -> open(match.mission().goals()).equals(List.of("slunga"))));
      BodyState iron = match.view().body(1);
      int before = match.told(SimEvent.Fired.class).size();
      if (run[0] > 0) {
        match.fly(
            flight -> flight.flyTo(run[0], run[1], 300, 0),
            90,
            () ->
                Math.hypot(match.view().ship(0).x() - run[0], match.view().ship(0).y() - run[1])
                        < 30
                    && match.view().ship(0).speed() < 8);
      }
      boolean[] turned = {false};
      match.fly(
          flight -> {
            ShipState ship = flight.ship();
            turned[0] |= ship.speed() > softCap - 2;
            if (!turned[0]) {
              flight.flyTo(iron.x(), iron.y() + run[2], 5000, 5000);
            } else {
              flight.turnTo(Math.atan2(-ship.velocityY(), -ship.velocityX()));
              flight.fire();
            }
          },
          60,
          () -> match.view().ship(0).x() > gate.x() + 50 || match.view().status(0).destroyed());
      shots[0] += firedInAPull(match, before);
      String told =
          "on recoil from "
              + (run[0] > 0 ? "the hall" : "the step's start")
              + ", passing "
              + run[2]
              + " e beside the heavy body: at the gate's line at "
              + Math.round(match.view().ship(0).speed())
              + " e/s";
      tried.add(told);
      if (done(match, "slunga")) {
        made.add(told);
      }
    }
    // A bomb: from rest, let go ahead with the nose a little off the line, passed at full thrust,
    // and its blast behind the ship. Before the gate; and far to the west, in the hall, with the
    // engine off from the blast on, since what a blast gives is kept through both bodies' pulls.
    for (double[] from : new double[][] {{gate.x() - 800, gate.y()}, {2900, gate.y() + 900}}) {
      for (double off : new double[] {4, 6, 8}) {
        MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
        assertTrue(
            match.fly(script, 200, () -> open(match.mission().goals()).equals(List.of("slunga"))));
        int before = match.told(SimEvent.Fired.class).size();
        int[] phase = {0};
        int[] since = {0};
        match.fly(
            flight -> {
              ShipState ship = flight.ship();
              if (phase[0] == 0) {
                flight.flyTo(from[0], from[1], 300, 0);
                phase[0] = flight.distanceTo(from[0], from[1]) < 30 && ship.speed() < 8 ? 1 : 0;
              } else if (phase[0] == 1) {
                if (flight.turnTo(0) < Math.toRadians(1)) {
                  flight.thrust();
                }
                phase[0] = ship.speed() >= 110 ? 2 : 1;
              } else if (phase[0] == 2) {
                if (flight.turnTo(Math.toRadians(off)) < Math.toRadians(1)) {
                  flight.fireSecond();
                  phase[0] = 3;
                }
              } else if (since[0]++ < 150 || from[0] > 5000) {
                flight.turnTo(0);
                flight.thrust();
              }
            },
            120,
            () -> match.view().ship(0).x() > gate.x() + 50 || match.view().status(0).destroyed());
        shots[0] += firedInAPull(match, before);
        String run =
            "on a bomb let go at x "
                + from[0]
                + ", "
                + off
                + "° off the line: at the gate's line at "
                + Math.round(match.view().ship(0).speed())
                + " e/s";
        tried.add(run);
        if (done(match, "slunga")) {
          made.add(run);
        }
      }
    }
    assertEquals(List.of(), made, "the sling step made without a sling; tried: " + tried);
    assertEquals(0, shots[0], "no weapon fires within the pull of the planet or the heavy body");
  }

  /** How many of a match's shots, from a count on, were fired within a body's pull. */
  private static int firedInAPull(MissionRun.Match match, int from) {
    List<SimEvent.Fired> fired = match.told(SimEvent.Fired.class);
    int within = 0;
    for (SimEvent.Fired shot : fired.subList(from, fired.size())) {
      for (int b = 0; b < match.view().bodyCount(); b++) {
        BodyState body = match.view().body(b);
        within += Math.hypot(shot.x() - body.x(), shot.y() - body.y()) < body.range() ? 1 : 0;
      }
    }
    return within;
  }

  @Test
  @Krav("FX_R02.16")
  void theOrbitStepsHintWorksWhenFollowedAndCoastingAloneAsTheOldHintSaidDoesNot() {
    MissionDef mission = MissionRun.mission(FILE);
    String hint = "";
    for (MissionDef.Text text : mission.texts()) {
      hint = text.id().equals("bana") ? text.text() : hint;
    }
    // The mission review's defect B6 (docs/adr/0077): the step said to aim beside the planet and
    // let it bend the path, and a ship that did that and coasted made the lap in 1 flight of 24.
    // The text now gives a speed and a hand, and the pilot below does what it says and no more.
    assertTrue(hint.contains("under 100"), "the hint gives the speed: " + hint);
    assertTrue(hint.contains("korta gaspådrag"), "and the hand: " + hint);
    assertTrue(hint.contains("styr runt"), hint);
    List<String> missed = new ArrayList<>();
    int flown = 0;
    for (double speed : new double[] {50, 70, 90}) {
      for (double distance : new double[] {400, 600, 800, 1000}) {
        for (int way = -1; way <= 1; way += 2) {
          int round = way;
          MissionRun.Match match = toTheOrbitStep();
          BodyState planet = match.view().body(0);
          boolean made =
              match.fly(
                  flight -> {
                    ShipState ship = flight.ship();
                    if (!flight.flying()) {
                      return;
                    }
                    double dx = ship.x() - planet.x();
                    double dy = ship.y() - planet.y();
                    double r = Math.hypot(dx, dy);
                    if (ship.speed() > 100) {
                      // "Under 100": the brake's key takes off what is too much.
                      flight.brake();
                      return;
                    }
                    // "Round the planet": the way round at the speed, and outward when nearer
                    // the planet than the pilot means to be, inward when farther; never as much
                    // as 100 in all.
                    double out = Math.max(-40, Math.min(40, (distance - r) * 0.3));
                    double wx = round * -dy / r * speed + dx / r * out;
                    double wy = round * dx / r * speed + dy / r * out;
                    double lacking = Math.hypot(wx - ship.velocityX(), wy - ship.velocityY());
                    boolean nose =
                        flight.turnTo(Math.atan2(wy - ship.velocityY(), wx - ship.velocityX()))
                            < Math.toRadians(15);
                    // "Short bursts": a sixth of a second of engine, and a third without.
                    boolean burst = flight.view().tick() % 60 < 20;
                    if (nose && burst && lacking > 10) {
                      flight.thrust();
                    }
                  },
                  240,
                  () -> done(match, "bana"));
          flown++;
          if (!made) {
            missed.add(speed + " e/s at " + distance + " e, " + (way > 0 ? "left" : "right"));
          }
        }
      }
    }
    assertEquals(List.of(), missed, "flights that followed the hint and did not make the lap");
    assertEquals(24, flown);

    // And the hint as it was, for the contrast: the nose at a point beside the planet's middle,
    // the engine on up to a speed, and then nothing.
    int coasted = 0;
    int laps = 0;
    for (double beside : new double[] {300, 400, 600}) {
      for (double speed : new double[] {80, 110, 140, 170, 200, 250, 300, 400}) {
        MissionRun.Match match = toTheOrbitStep();
        BodyState planet = match.view().body(0);
        boolean[] let = {false};
        laps +=
            match.fly(
                    flight -> {
                      ShipState ship = flight.ship();
                      let[0] |= ship.speed() >= speed;
                      double aim =
                          Math.atan2(planet.y() + beside - ship.y(), planet.x() - ship.x());
                      if (flight.flying() && !let[0] && flight.turnTo(aim) < Math.toRadians(1)) {
                        flight.thrust();
                      }
                    },
                    90,
                    () -> done(match, "bana"))
                ? 1
                : 0;
        coasted++;
      }
    }
    assertTrue(laps * 4 < coasted, "coasting made the lap in " + laps + " flights of " + coasted);
  }

  @Test
  @Krav("FX_R02.16")
  void theOrbitStepSaysThatTheLapCountsOnlyInsideTheFaintRingAndALapOutsideItDoesNot() {
    MissionDef mission = MissionRun.mission(FILE);
    String hint = "";
    for (MissionDef.Text text : mission.texts()) {
      hint = text.id().equals("bana") ? text.text() : hint;
    }
    // The second mission review's M8 (docs/adr/0077, addendum): the lap counts only within the
    // planet's range, 1 300 e, which the display draws as a faint ring round it (the edge of its
    // pull), and the step did not say so. A pilot that circles the planet at a steady distance,
    // once outside the ring and once inside it.
    assertTrue(hint.contains("svaga ring"), "the step names the ring: " + hint);
    for (double radius : new double[] {1550, 1050}) {
      MissionRun.Match match = toTheOrbitStep();
      BodyState planet = match.view().body(0);
      double[] swept = {0, Double.NaN};
      match.fly(
          flight -> {
            ShipState ship = flight.ship();
            double dx = ship.x() - planet.x();
            double dy = ship.y() - planet.y();
            double r = Math.hypot(dx, dy);
            double angle = Math.atan2(dy, dx);
            if (!Double.isNaN(swept[1]) && Math.abs(r - radius) < 60) {
              swept[0] += Flight.wrap(angle - swept[1]);
            }
            swept[1] = angle;
            double out = Math.max(-40, Math.min(40, (radius - r) * 0.5));
            flight.steer(-dy / r * 90 + dx / r * out, dx / r * 90 + dy / r * out, 0.5, true);
          },
          200,
          () -> Math.abs(swept[0]) > 2 * Math.PI + 0.3 || done(match, "bana"));
      boolean inside = radius < planet.range();
      assertTrue(Math.abs(swept[0]) > 2 * Math.PI || done(match, "bana"), "a whole turn round");
      assertEquals(
          inside,
          done(match, "bana"),
          "a lap " + radius + " e from the planet, its ring at " + planet.range());
    }
  }

  /** A match flown by the script to the fifth step, the ship then at rest at its checkpoint. */
  private static MissionRun.Match toTheOrbitStep() {
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    assertTrue(
        match.fly(
            MissionRun.script(FILE),
            200,
            () -> open(match.mission().goals()).equals(List.of("bana"))));
    SimEvent.CheckpointSaved saved = match.told(SimEvent.CheckpointSaved.class).getLast();
    match.fly(
        flight -> flight.flyTo(saved.x(), saved.y(), 250, 0),
        60,
        () ->
            Math.hypot(match.view().ship(0).x() - saved.x(), match.view().ship(0).y() - saved.y())
                    < 20
                && match.view().ship(0).speed() < 5);
    return match;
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
