package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.GoalPicture.Place;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import net.force2dev.fysix2.testkit.TestFiles;
import org.junit.jupiter.api.Test;

/**
 * The goals on the screen over every kind of goal the mission format has and every state a goal can
 * be in (FX_R10.08, docs/adr/0067, the third audit; a goal to deliver two cargo, docs/adr/0070, the
 * fourth audit): hidden, shown and pending, reached, failed. One mission on a level made here has a
 * goal of each kind; its events show the goals one by one, change the world under three of them,
 * and then settle them one by one. After each event the display's list, the rings in the world, the
 * dots on the radar and the rings on the map (FX_R16.08) are read whole and compared with the table
 * in {@link GoalPicture}.
 */
class GoalKindsTest {

  private static final String LEVEL = "levels/malprov.json";

  /**
   * The level: a floor, a still planet with a moon round it, a pad, three zones, a gate, a door, a
   * boulder, a container, a mine, a turret, two cargo, three crystals, a guard, and two ships that
   * come in as a group. The first of the two guards a fourth zone, which burns a ship up in a
   * quarter of a second; it comes in there, and burns once the two seconds a ship that comes in
   * cannot be hurt are out.
   */
  private static final String LEVEL_JSON =
      """
      {
        "formatVersion" : 7,
        "name" : "Målprov",
        "width" : 3000.0,
        "height" : 2000.0,
        "walls" : [
          { "id" : "golvet", "points" : [ { "x" : 0, "y" : 0 }, { "x" : 3000, "y" : 0 }, { "x" : 3000, "y" : 40 }, { "x" : 0, "y" : 40 } ], "material" : { "bounce" : 0.5, "friction" : 0.1, "damage" : 1 } }
        ],
        "bodies" : [
          { "id" : "klotet", "x" : 1500, "y" : 1000, "radius" : 150, "surfaceGravity" : 70, "falloff" : 2, "range" : 500, "orbit" : null, "slingBonus" : 0.1, "star" : null },
          { "id" : "månen", "x" : 0, "y" : 0, "radius" : 40, "surfaceGravity" : 20, "falloff" : 2, "range" : 120, "orbit" : { "around" : "klotet", "centerX" : 0, "centerY" : 0, "radius" : 600, "periodSeconds" : 30, "phaseDegrees" : 45 }, "slingBonus" : 0, "star" : null }
        ],
        "freeBodies" : [
          { "id" : "stenblocket", "x" : 2500, "y" : 1500, "velocityX" : 0, "velocityY" : 0, "radius" : 20, "mass" : 200, "hull" : 30, "shape" : [ ], "anchored" : false, "resets" : false }
        ],
        "spawns" : [ { "x" : 300, "y" : 52, "headingDegrees" : 90 } ],
        "uniformGravity" : { "x" : 0, "y" : -20 },
        "deadlyWalls" : false,
        "description" : "En bana för målens alla slag. Gravitationen är ett hinder: klotet drar, och allt faller mot golvet.",
        "builder" : "Fysix",
        "edge" : "wall",
        "drag" : 0,
        "fuel" : "plenty",
        "modes" : [ "mission" ],
        "gravityRole" : "obstacle",
        "minView" : 160,
        "maxView" : 2400,
        "gravityPoints" : [ ],
        "pads" : [ { "id" : "hemmaplattan", "x" : 300, "y" : 40, "width" : 120, "team" : -1, "services" : [ "fuel", "repair" ] } ],
        "zones" : [
          { "id" : "utkiken", "points" : [ { "x" : 2300, "y" : 1300 }, { "x" : 2700, "y" : 1300 }, { "x" : 2700, "y" : 1700 }, { "x" : 2300, "y" : 1700 } ], "gravity" : { "x" : 0, "y" : 0 }, "drag" : 0, "current" : { "x" : 0, "y" : 0 }, "damage" : 0, "noFire" : false },
          { "id" : "hållrutan", "points" : [ { "x" : 400, "y" : 1200 }, { "x" : 800, "y" : 1200 }, { "x" : 800, "y" : 1600 }, { "x" : 400, "y" : 1600 } ], "gravity" : { "x" : 0, "y" : 0 }, "drag" : 0, "current" : { "x" : 0, "y" : 0 }, "damage" : 0, "noFire" : false },
          { "id" : "hörnet", "points" : [ { "x" : 2700, "y" : 100 }, { "x" : 2900, "y" : 100 }, { "x" : 2900, "y" : 300 }, { "x" : 2700, "y" : 300 } ], "gravity" : { "x" : 0, "y" : 0 }, "drag" : 0, "current" : { "x" : 0, "y" : 0 }, "damage" : 0, "noFire" : false },
          { "id" : "brännan", "points" : [ { "x" : 2500, "y" : 600 }, { "x" : 2700, "y" : 600 }, { "x" : 2700, "y" : 1000 }, { "x" : 2500, "y" : 1000 } ], "gravity" : { "x" : 0, "y" : 0 }, "drag" : 0, "current" : { "x" : 0, "y" : 0 }, "damage" : 100, "noFire" : false }
        ],
        "gates" : [ { "id" : "porten", "number" : 1, "x" : 1500, "y" : 400, "directionDegrees" : 0, "width" : 200 } ],
        "turrets" : [ { "id" : "tornet", "x" : 2200, "y" : 700, "team" : -1, "weapon" : "cannon", "directionDegrees" : 0, "fieldOfViewDegrees" : 60, "turnRate" : 90, "hull" : 40 } ],
        "pickups" : [
          { "id" : "kristall-1", "x" : 900, "y" : 600, "fuel" : 10, "energy" : 0, "weapon" : "", "rounds" : 0, "mass" : 1, "size" : 1 },
          { "id" : "kristall-2", "x" : 1500, "y" : 1800, "fuel" : 10, "energy" : 0, "weapon" : "", "rounds" : 0, "mass" : 1, "size" : 1 },
          { "id" : "kristall-3", "x" : 2400, "y" : 400, "fuel" : 10, "energy" : 0, "weapon" : "", "rounds" : 0, "mass" : 1, "size" : 1 }
        ],
        "containers" : [ { "id" : "bränslelagret", "x" : 700, "y" : 52, "radius" : 10, "mass" : 20, "hull" : 10, "strength" : 1200, "anchored" : false, "resets" : false } ],
        "mines" : [ { "id" : "minan", "x" : 150, "y" : 1850, "anchored" : true, "team" : -1, "trigger" : 40, "strength" : 3000 } ],
        "enemies" : [
          { "id" : "vakten", "ship" : "enemy-drone", "x" : 2000, "y" : 1700, "headingDegrees" : 180, "team" : 1, "behaviour" : "guard", "path" : "", "zone" : "utkiken", "escort" : "", "group" : "" },
          { "id" : "våg-1", "ship" : "enemy-drone", "x" : 2600, "y" : 900, "headingDegrees" : 180, "team" : 1, "behaviour" : "guard", "path" : "", "zone" : "brännan", "escort" : "", "group" : "vågen" },
          { "id" : "våg-2", "ship" : "enemy-drone", "x" : 2800, "y" : 1100, "headingDegrees" : 180, "team" : 1, "behaviour" : "guard", "path" : "", "zone" : "hörnet", "escort" : "", "group" : "vågen" }
        ],
        "paths" : [ ],
        "waves" : [ ],
        "doors" : [ { "id" : "slussen", "x" : 1900, "y" : 40, "toX" : 1900, "toY" : 400, "width" : 20, "open" : false, "speed" : 60 } ],
        "cargo" : [
          { "id" : "lådan", "x" : 1100, "y" : 300, "radius" : 8, "mass" : 5, "fragility" : 1 },
          { "id" : "lådan-2", "x" : 1250, "y" : 300, "radius" : 8, "mass" : 5, "fragility" : 1 }
        ]
      }
      """;

  private static MissionDef.Goal goal(
      String id,
      String type,
      boolean required,
      boolean hidden,
      String place,
      List<String> objects,
      String group,
      int count,
      double seconds,
      String body,
      String sling,
      double sight) {
    return new MissionDef.Goal(
        id,
        type,
        "Målet " + id,
        required,
        hidden,
        0,
        0,
        place,
        objects,
        group,
        count,
        0,
        0,
        false,
        0,
        seconds,
        body,
        sling,
        sight,
        sight * 2,
        0);
  }

  /**
   * The goals whose kinds the test goes through, in the mission's order: every type of the format,
   * and for the types that name things, every kind of thing: a gate, a zone and a pad as places; a
   * loose object, a turret, a computer ship by its name, a container, a mine, a group of ships, and
   * two cargo to deliver, as objects; a body to fly round and one to sling round.
   */
  private static List<MissionDef.Goal> kinds(boolean required) {
    List<String> none = List.of();
    return List.of(
        goal("nå", MissionDef.Goal.REACH, required, true, "porten", none, "", 0, 0, "", "", 0),
        goal("håll", MissionDef.Goal.HOLD, required, true, "hållrutan", none, "", 0, 5, "", "", 0),
        goal(
            "samla",
            MissionDef.Goal.COLLECT,
            required,
            true,
            "hemmaplattan",
            none,
            "",
            3,
            0,
            "",
            "",
            0),
        goal(
            "lämna",
            MissionDef.Goal.DELIVER,
            required,
            true,
            "utkiken",
            List.of("lådan", "lådan-2"),
            "",
            0,
            0,
            "",
            "",
            0),
        goal(
            "förstör",
            MissionDef.Goal.DESTROY,
            required,
            true,
            "",
            List.of("stenblocket", "tornet", "vakten"),
            "",
            0,
            0,
            "",
            "",
            0),
        goal(
            "skydda",
            MissionDef.Goal.PROTECT,
            false,
            true,
            "",
            List.of("bränslelagret", "minan"),
            "",
            0,
            0,
            "",
            "",
            0),
        goal(
            "konst",
            MissionDef.Goal.AEROBATICS,
            false,
            true,
            "",
            none,
            "",
            1,
            0,
            "månen",
            "klotet",
            0),
        goal("överlev", MissionDef.Goal.SURVIVE, required, true, "", none, "", 0, 60, "", "", 0),
        goal(
            "osedd",
            MissionDef.Goal.UNSEEN,
            false,
            true,
            "",
            List.of("vakten"),
            "",
            0,
            0,
            "",
            "",
            250),
        goal("gruppen", MissionDef.Goal.DESTROY, false, true, "", none, "vågen", 0, 0, "", "", 0));
  }

  private static MissionDef.Event at(String id, double seconds, MissionDef.Action... actions) {
    return new MissionDef.Event(
        id,
        new MissionDef.Trigger(MissionDef.Trigger.TIME, "", "", "", seconds, ""),
        List.of(),
        List.of(actions),
        false,
        0);
  }

  private static MissionDef.Action action(String type, String name, String object, String option) {
    return new MissionDef.Action(type, name, object, option, 0, 0, 0, 0);
  }

  /** When the door starts to open. */
  private static final double DOOR_AT = 0.25;

  /** When the first goal is shown; each next one a quarter of a second later. */
  private static final double SHOWN_FROM = 0.5;

  /** When the group of ships comes in: after the goal that names it is shown. */
  private static final double SENT_AT = 3.25;

  /**
   * When a crystal is given to the player and the boulder is blown up. The blast throws the guard,
   * which hovers beside the boulder, against the roof, where it is lost half a second later.
   */
  private static final double WORLD_AT = 3.75;

  /** When the world's changes are read: the guard is lost by then, and the first of the group. */
  private static final double WORLD_READ = 5.75;

  /** When the first goal is settled; each next one a quarter of a second later. */
  private static final double SETTLED_FROM = 6.0;

  private static final double STEP = 0.25;

  /**
   * The mission: every goal of {@link #kinds} hidden at the start; a required goal that is always
   * shown and pending; and an optional goal that is never shown. The events open the door, show the
   * goals one by one, send the group in, change the world under three goals, settle the goals one
   * by one, reached or failed, and end the mission.
   *
   * @param reached true for the mission whose goals are reached and which is won; false for the one
   *     whose goals fail, all of them optional there so that the mission goes on, and which is lost
   */
  private static MissionDef mission(boolean reached) {
    List<MissionDef.Goal> goals = new ArrayList<>(kinds(reached));
    List<String> none = List.of();
    goals.add(
        goal("kvar", MissionDef.Goal.REACH, true, false, "hörnet", none, "", 0, 0, "", "", 0));
    goals.add(
        goal("dold", MissionDef.Goal.REACH, false, true, "utkiken", none, "", 0, 0, "", "", 0));
    List<MissionDef.Event> events = new ArrayList<>();
    events.add(at("sluss", DOOR_AT, action(MissionDef.Action.DOOR, "", "slussen", "open")));
    events.add(at("in", SENT_AT, action(MissionDef.Action.SEND, "vågen", "", "")));
    List<MissionDef.Goal> kinds = kinds(reached);
    for (int g = 0; g < kinds.size(); g++) {
      events.add(
          at(
              "visa-" + kinds.get(g).id(),
              SHOWN_FROM + g * STEP,
              action(MissionDef.Action.SHOW_GOAL, kinds.get(g).id(), "", "show")));
    }
    events.add(
        at(
            "världen",
            WORLD_AT,
            action(MissionDef.Action.PICKUP, "kristall-1", "", "give"),
            new MissionDef.Action(
                MissionDef.Action.EXPLODE, "", "", "explosion", 2500, 1400, 20000, 300)));
    for (int g = 0; g < kinds.size(); g++) {
      events.add(
          at(
              "avgör-" + kinds.get(g).id(),
              SETTLED_FROM + g * STEP,
              action(
                  MissionDef.Action.SET_GOAL, kinds.get(g).id(), "", reached ? "done" : "failed")));
    }
    events.add(
        at(
            "slut",
            SETTLED_FROM + kinds.size() * STEP + STEP,
            action(MissionDef.Action.END, "", "", reached ? "won" : "lost")));
    return new MissionDef(
        FormatVersion.MISSION,
        reached ? "Alla nås" : "Alla faller",
        LEVEL,
        "Ett mål av varje slag.",
        new MissionDef.Start("fighter", "afterburner", List.of(), 3),
        0,
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        goals,
        events,
        List.of(),
        "",
        "");
  }

  private static byte[] written(MissionDef mission) {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeMission(mission, out);
    return out.toByteArray();
  }

  private static final String REACHED = "missions/prov.json";
  private static final String FAILED = "missions/faller.json";

  private static Map<String, byte[]> files() {
    Map<String, byte[]> files = new LinkedHashMap<>();
    files.put(LEVEL, LEVEL_JSON.getBytes(StandardCharsets.UTF_8));
    files.put(REACHED, written(mission(true)));
    files.put(FAILED, written(mission(false)));
    files.put(
        TestFiles.CAMPAIGN,
        ("{ \"formatVersion\": 1, \"name\": \"Målen\", \"description\": \"\", \"missions\": ["
                + " { \"mission\": \""
                + REACHED
                + "\", \"after\": [] }, { \"mission\": \""
                + FAILED
                + "\", \"after\": [] } ] }")
            .getBytes(StandardCharsets.UTF_8));
    return files;
  }

  private static final int WIDTH = 1280;
  private static final int HEIGHT = 720;

  private static void playTo(GameSessionTest.Game game, double seconds) {
    while (game.session.view().mission().seconds() < seconds - 1e-6) {
      assertFalse(game.session.view().mission().over(), "the mission goes on to " + seconds);
      game.session.frame(GameSessionTest.FRAME);
    }
  }

  private static GoalStatus status(WorldView view, MissionDef mission, String id) {
    for (int g = 0; g < mission.goals().size(); g++) {
      if (mission.goals().get(g).id().equals(id)) {
        return view.mission().goals().get(g);
      }
    }
    throw new AssertionError("no goal " + id);
  }

  /**
   * Reads the screen whole and compares it with the table: the display's list, the rings in the
   * world and the dots on the radar; then, with the map key held for a frame, the map.
   */
  private static void assertTheScreen(
      GameSessionTest.Game game, MissionDef mission, LevelDef level, String when) {
    WorldView view = game.session.view();
    GamePane pane = game.session.panes(WIDTH, HEIGHT).get(0);
    assertEquals(
        GoalPicture.displayLines(mission, view.mission().goals()),
        GoalPicture.listed(pane),
        "the display's list " + when);
    // The goal box the player reads: each goal's text and its mark, as the game has them.
    List<String> boxed = DrawnDisplay.goals(pane);
    assertEquals(
        GoalPicture.fitted(GoalPicture.boxLines(mission, view.mission().goals()), boxed),
        boxed,
        "the goal box " + when);
    List<Place> marks = GoalPicture.marks(mission, level, view);
    GoalPicture.assertRingedInTheWorld(pane, view, marks, when);
    GoalPicture.assertDottedOnTheRadar(pane, view, marks, when);
    game.session.input().keyDown("N");
    game.session.frame(GameSessionTest.FRAME);
    GamePane map = game.session.panes(WIDTH, HEIGHT).get(0);
    game.session.input().keyUp("N");
    view = game.session.view();
    assertEquals(
        GoalPicture.displayLines(mission, view.mission().goals()),
        GoalPicture.listed(map),
        "the display stays over the map " + when);
    MapPicture.assertShows(
        map,
        level,
        view,
        GoalPicture.marks(mission, level, view),
        List.of(0),
        List.of(Palette.MINT),
        when);
    game.session.frame(GameSessionTest.FRAME);
  }

  /** A pending goal's line, with its count when it is counted. */
  private static String pending(MissionDef.Goal kind, String counted) {
    return kind.required()
        ? "[ ] " + kind.text() + counted
        : "( ) " + kind.text() + counted + " (valfritt)";
  }

  private static boolean has(List<Place> places, double x, double y) {
    return places.stream().anyMatch(p -> Math.hypot(p.x() - x, p.y() - y) < 1);
  }

  /** Flies one of the two missions through, hands off, reading the screen after each event. */
  private static void fly(GameSessionTest.Game game, boolean reached) {
    MissionDef mission = mission(reached);
    LevelDef level =
        Formats.readLevel(
            new ByteArrayInputStream(LEVEL_JSON.getBytes(StandardCharsets.UTF_8)), LEVEL);
    List<MissionDef.Goal> kinds = kinds(reached);
    CampaignKit.toMissions(game);
    game.select("Uppdrag");
    if (!reached) {
      game.press("Right");
    }
    assertEquals(mission.name(), game.value("Uppdrag"));
    game.select("Starta");
    game.press("Enter");
    game.press("Enter");
    assertTrue(game.session.matchVisible());

    // Hidden: of the twelve goals only the one shown from the start is listed and marked.
    playTo(game, DOOR_AT + 0.1);
    WorldView view = game.session.view();
    for (MissionDef.Goal kind : kinds) {
      assertFalse(status(view, mission, kind.id()).shown(), kind.id() + " is hidden");
    }
    assertEquals(
        List.of("[ ] Målet kvar"), GoalPicture.listed(game.session.panes(WIDTH, HEIGHT).get(0)));
    assertEquals(List.of(new Place(2800, 200)), GoalPicture.marks(mission, level, view));
    assertTheScreen(game, mission, level, "with every kind hidden");

    // Shown, one by one: each is listed in its place, and marked by its kind.
    for (int g = 0; g < kinds.size(); g++) {
      MissionDef.Goal kind = kinds.get(g);
      playTo(game, SHOWN_FROM + g * STEP + 0.1);
      view = game.session.view();
      GoalStatus now = status(view, mission, kind.id());
      assertTrue(now.shown(), kind.id() + " is shown");
      assertEquals(GoalStatus.State.PENDING, now.state(), kind.id());
      List<String> listed = GoalPicture.listed(game.session.panes(WIDTH, HEIGHT).get(0));
      assertEquals(g + 2, listed.size(), "the goals shown so far, and the one always shown");
      String line = listed.get(g);
      assertTrue(
          kind.required()
              ? line.startsWith("[ ] Målet " + kind.id())
              : line.startsWith("( ) Målet " + kind.id()) && line.endsWith(" (valfritt)"),
          "the goal " + kind.id() + " pending: " + line);
      assertTheScreen(game, mission, level, "with " + kind.id() + " shown");
    }
    // The table's places, as the level has them, for the kinds that stand still.
    view = game.session.view();
    List<Place> marks = GoalPicture.marks(mission, level, view);
    assertTrue(has(marks, 1500, 400), "reach: the gate " + marks);
    assertTrue(has(marks, 600, 1400), "hold: the middle of its zone " + marks);
    assertTrue(
        has(marks, 900, 600) && has(marks, 1500, 1800) && has(marks, 2400, 400),
        "collect: the three crystals " + marks);
    assertTrue(has(marks, 300, 40), "collect: the pad to bring them to " + marks);
    assertTrue(has(marks, 2500, 1500), "deliver: the middle of the zone to leave it in " + marks);
    // Deliver: each of the two cargo, where it lies, and the zone (the fourth audit's D2).
    List<Place> deliver = GoalPicture.places(kinds.get(3), level, view);
    assertEquals(3, deliver.size(), "deliver: the two cargo and the zone " + deliver);
    assertTrue(
        Math.abs(deliver.get(0).x() - 1100) < 1 && Math.abs(deliver.get(1).x() - 1250) < 1,
        "deliver: the first cargo and the second, each where it lies " + deliver);
    assertTrue(has(marks, 2200, 700), "destroy: the turret " + marks);
    assertTrue(has(marks, 150, 1850), "protect: the mine " + marks);
    assertTrue(has(marks, 1500, 1000), "aerobatics: the body to sling round " + marks);
    // The gate, the hold's zone, the crystals and the pad, the two cargo and their zone, the
    // boulder, the turret and the guard, the container and the mine, the moon and the planet, and
    // the corner: seventeen places. The goal of the group is shown, and no ship of the group is in
    // play.
    assertEquals(17, marks.size(), "seventeen places are marked: " + marks);
    WorldView shown = view;
    assertTrue(
        GoalPicture.places(kinds.get(4), level, view).stream()
            .anyMatch(p -> p.x() == shown.ship(1).x() && p.y() == shown.ship(1).y()),
        "destroy: the guard named, where it flies");
    List<String> listed = GoalPicture.listed(game.session.panes(WIDTH, HEIGHT).get(0));
    assertEquals(pending(kinds.get(2), " (0/3)"), listed.get(2), "collect, counted");
    assertEquals(pending(kinds.get(3), " (0/2)"), listed.get(3), "deliver two, counted");
    assertEquals(pending(kinds.get(4), " (0/3)"), listed.get(4), "destroy, counted");
    assertEquals(pending(kinds.get(9), " (0/2)"), listed.get(9), "destroy a group, counted");

    // The group comes in: its two ships are marked, where they fly.
    playTo(game, SENT_AT + 0.25);
    view = game.session.view();
    marks = GoalPicture.marks(mission, level, view);
    assertEquals(19, marks.size(), "with the two ships of the group: " + marks);
    assertEquals(2, GoalPicture.places(kinds.get(9), level, view).size());
    assertTheScreen(game, mission, level, "with the group come in");

    // The world changes under three pending goals: a crystal is taken; the boulder, the guard and
    // the ship of the group that came in where it burns are destroyed.
    assertEquals(3, GoalPicture.places(kinds.get(4), level, view).size(), "the three to destroy");
    playTo(game, WORLD_READ);
    view = game.session.view();
    assertTrue(view.status(1).destroyed() && view.enemy(1).id().equals("vakten"), "the guard");
    assertTrue(view.status(2).destroyed() && view.enemy(2).id().equals("våg-1"), "våg-1");
    assertFalse(view.status(3).destroyed(), "våg-2 is in play");
    marks = GoalPicture.marks(mission, level, view);
    assertFalse(has(marks, 900, 600), "the crystal taken is marked no more: " + marks);
    assertTrue(has(marks, 1500, 1800) && has(marks, 2400, 400), "the two left are: " + marks);
    assertEquals(
        List.of(new Place(2200, 700)),
        GoalPicture.places(kinds.get(4), level, view),
        "the boulder and the guard are gone, the turret is still to destroy");
    assertEquals(
        List.of(new Place(view.ship(3).x(), view.ship(3).y())),
        GoalPicture.places(kinds.get(9), level, view),
        "of the group, the ship still in play");
    assertEquals(15, marks.size(), "four places fewer: " + marks);
    listed = GoalPicture.listed(game.session.panes(WIDTH, HEIGHT).get(0));
    assertEquals(pending(kinds.get(4), " (2/3)"), listed.get(4), "two of the three destroyed");
    assertEquals(pending(kinds.get(9), " (1/2)"), listed.get(9), "one of the group destroyed");
    assertTheScreen(game, mission, level, "with a crystal taken and three things destroyed");

    // Settled, one by one: each is told reached or failed, and its marks go.
    for (int g = 0; g < kinds.size(); g++) {
      MissionDef.Goal kind = kinds.get(g);
      playTo(game, SETTLED_FROM + g * STEP + 0.1);
      view = game.session.view();
      assertEquals(
          reached ? GoalStatus.State.DONE : GoalStatus.State.FAILED,
          status(view, mission, kind.id()).state(),
          kind.id());
      listed = GoalPicture.listed(game.session.panes(WIDTH, HEIGHT).get(0));
      assertEquals(
          reached
              ? "[x] Målet " + kind.id() + ": klart"
              : "[!] Målet " + kind.id() + ": misslyckades",
          listed.get(g),
          "the goal " + kind.id() + " settled");
      assertTheScreen(game, mission, level, "with " + kind.id() + " settled");
    }
    view = game.session.view();
    assertEquals(
        List.of(new Place(2800, 200)),
        GoalPicture.marks(mission, level, view),
        "only the goal still pending is marked");

    // The results list each goal shown, as it ended, and not the one never shown.
    MissionDef told = mission;
    game.playUntilResults(10);
    assertEquals(
        mission.name() + (reached ? ": uppdraget klart" : ": uppdraget misslyckades"),
        game.menu().title());
    List<String> lines = game.menu().lines();
    List<String> ended = new ArrayList<>();
    for (MissionDef.Goal kind : kinds) {
      ended.add(
          reached
              ? "[x] Målet " + kind.id() + ": klart"
              : "[!] Målet " + kind.id() + ": misslyckades");
    }
    ended.add("[ ] Målet kvar");
    assertEquals(
        ended,
        lines.subList(lines.size() - ended.size(), lines.size()),
        "the results' goals: " + lines);
    assertEquals(
        ended,
        GoalPicture.resultLines(told, game.session.view().mission().goals()),
        "as the table has it");
    assertFalse(lines.stream().anyMatch(line -> line.contains("Målet dold")), lines.toString());
    game.select("Till menyn");
    game.press("Enter");
  }

  @Test
  @Krav({"FX_R10.08", "FX_R16.08"})
  void everyKindOfGoalIsListedAndMarkedWhileShownAndPendingAndToldReachedOrFailedWithoutAMark() {
    GameSessionTest.Game game =
        new GameSessionTest.Game(files(), InputMapperTest.shipped(), System.getLogger("test"));
    assertEquals("Fysix 2", game.menu().title(), game.menu().lines().toString());
    fly(game, true);
    fly(game, false);
  }
}
