package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.LevelCheck;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.LevelObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.PlayData;
import net.force2dev.fysix2.editorcore.api.Problem;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WaveDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The two parts of the editor's check (FX_R11.12) that came with W6 and W7: a mode without what it
 * needs, for every mode the level format has, and a goal that names an object or a zone the level
 * lacks.
 */
class CheckOfModesAndGoalsTest {

  private static final EditorDefaults DEFAULTS = Shipped.defaults();
  private static final PlayData PLAY = Shipped.play();

  private static List<String> errors(LevelDocument document) {
    return errors(document, PLAY);
  }

  private static List<String> errors(LevelDocument document, PlayData play) {
    return LevelCheck.check(document.level(), document.mission(), play).stream()
        .filter(problem -> problem.severity() == Problem.Severity.ERROR)
        .map(Problem::message)
        .toList();
  }

  private static ObjectId place(LevelDocument document, ObjectKind kind, double x, double y) {
    document.apply(new Edit.Place(kind, x, y));
    List<LevelObject> objects = document.objects();
    for (int i = objects.size() - 1; ; i--) {
      if (objects.get(i).kind() == kind) {
        return objects.get(i).id();
      }
    }
  }

  /** A new level made for one mode only, with what a new level has: its start points. */
  private static LevelDocument levelFor(String mode) {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.apply(new Edit.SetLevelField("modes", List.of(mode)));
    return document;
  }

  @Test
  @Krav("FX_R11.12")
  void everyModeOfTheLevelFormatIsAnErrorWithoutWhatItNeeds() {
    for (String mode : LevelDef.MODES) {
      LevelDocument document = levelFor(mode);
      switch (mode) {
        case "duel" -> {
          assertEquals(List.of(), errors(document), "a new level has what a duel needs");
          // A start point for each player the game seats.
          document.apply(new Edit.Delete(List.of(document.idOf(ObjectKind.SPAWN, 3))));
          assertEquals(
              List.of("the level has 3 start points but 4 are needed"), errors(document), mode);
        }
        case "race" -> {
          // A gate to fly through, and start points as a duel.
          assertEquals(
              List.of("gates: a level for races needs at least one"), errors(document), mode);
          place(document, ObjectKind.GATE, 3000, 3000);
          assertEquals(List.of(), errors(document), mode);
          document.apply(new Edit.Delete(List.of(document.idOf(ObjectKind.SPAWN, 3))));
          assertEquals(
              List.of("the level has 3 start points but 4 are needed"), errors(document), mode);
        }
        case LevelDef.MODE_WAVES -> {
          // A wave to send, a group for it, and a computer ship in the group.
          assertEquals(
              List.of("waves: a level for the mode waves needs at least one"),
              errors(document),
              mode);
          document.apply(
              new Edit.SetLevelField("waves", List.of(new WaveDef(List.of("anfall"), 0))));
          List<String> withoutShips = errors(document);
          assertEquals(1, withoutShips.size(), withoutShips.toString());
          assertTrue(
              withoutShips.get(0).startsWith("waves[0].groups: ")
                  && withoutShips.get(0).contains("'anfall'"),
              withoutShips.toString());
          ObjectId ship = place(document, ObjectKind.ENEMY, 3000, 3000);
          document.apply(new Edit.SetField(ship, "group", "anfall"));
          assertEquals(List.of(), errors(document), mode);
          document.apply(new Edit.Delete(List.of(document.idOf(ObjectKind.SPAWN, 3))));
          assertEquals(
              List.of("the level has 3 start points but 4 are needed"), errors(document), mode);
        }
        case LevelDef.MODE_MISSION -> {
          // A start point for the one who flies it, and its mission's level must be for missions.
          assertEquals(List.of(), errors(document), mode);
          for (int spawn = 3; spawn >= 0; spawn--) {
            document.apply(new Edit.Delete(List.of(document.idOf(ObjectKind.SPAWN, spawn))));
          }
          assertEquals(
              List.of("spawns: a level needs at least one start point"), errors(document), mode);
          document.undo();
          assertEquals(List.of(), errors(document), "one start point is enough for a mission");
          mission(document);
          assertEquals(List.of(), errors(document), "with a mission that can be won");
          document.apply(new Edit.SetLevelField("modes", List.of("duel")));
          List<String> notForMissions = errors(document);
          assertTrue(
              notForMissions.contains("the level is not for the mode 'mission' (FX_R09.02)"),
              notForMissions.toString());
        }
        case LevelDef.MODE_BATTLE -> {
          // Start points, as a duel; nothing more (FX_R09.01.05).
          assertEquals(List.of(), errors(document), mode);
          document.apply(new Edit.Delete(List.of(document.idOf(ObjectKind.SPAWN, 3))));
          assertEquals(
              List.of("the level has 3 start points but 4 are needed"), errors(document), mode);
        }
        case LevelDef.MODE_FLAG -> {
          // A base of each team, and a flag of each standing in its team's base (FX_R09.07).
          assertEquals(
              List.of("bases: a level for the modes 'flag' and 'ball' needs a base of team 0"),
              errors(document),
              mode);
          teamBases(document);
          assertEquals(
              List.of("flags: a level for the mode 'flag' needs one flag of team 0, not 0"),
              errors(document),
              mode);
          place(document, ObjectKind.FLAG, 1000, 600);
          ObjectId other = place(document, ObjectKind.FLAG, 5000, 600);
          document.apply(new Edit.SetField(other, "team", 1));
          assertEquals(List.of(), errors(document), mode);
        }
        case LevelDef.MODE_BALL -> {
          // A goal of each team, and the ball (FX_R09.01.08).
          assertEquals(
              List.of("bases: a level for the modes 'flag' and 'ball' needs a base of team 0"),
              errors(document),
              mode);
          teamBases(document);
          assertEquals(
              List.of("balls: a level for the mode 'ball' needs one ball, not 0"),
              errors(document),
              mode);
          place(document, ObjectKind.BALL, 3000, 3600);
          assertEquals(List.of(), errors(document), mode);
        }
        case LevelDef.MODE_COLLECT -> {
          // A crystal, and a base to bring it to (FX_R09.01.07).
          assertEquals(
              List.of("crystals: a level for the mode 'collect' needs at least one"),
              errors(document),
              mode);
          place(document, ObjectKind.CRYSTAL, 2000, 600);
          assertEquals(
              List.of("bases: a level for the mode 'collect' needs one"), errors(document), mode);
          ObjectId base = place(document, ObjectKind.BASE, 1000, 600);
          document.apply(new Edit.SetField(base, "team", -1));
          assertEquals(List.of(), errors(document), mode);
        }
        case LevelDef.MODE_HOLD -> {
          // A zone to hold (FX_R09.01.09).
          assertEquals(
              List.of("holdZones: a level for the mode 'hold' needs at least one"),
              errors(document),
              mode);
          place(document, ObjectKind.HOLD_ZONE, 4500, 3500);
          assertEquals(List.of(), errors(document), mode);
        }
        default -> fail("the mode '" + mode + "' has no case here: say what it needs");
      }
    }
  }

  /** A base of team 0 and one of team 1, far apart. */
  private static void teamBases(LevelDocument document) {
    place(document, ObjectKind.BASE, 1000, 600);
    ObjectId other = place(document, ObjectKind.BASE, 5000, 600);
    document.apply(new Edit.SetField(other, "team", 1));
  }

  /** Gives the level a mission with one goal, to survive, which names nothing in the level. */
  private static void mission(LevelDocument document) {
    document.apply(new Edit.SetMission(DEFAULTS.newMission("banor/ny.json")));
    document.apply(new Edit.AddMissionEntry("goals"));
    document.apply(new Edit.SetMissionField("goals.0.type", MissionDef.Goal.SURVIVE));
  }

  /** The errors about the level's first start point. */
  private static List<String> ofTheFirstStart(LevelDocument document, PlayData play) {
    return errors(document, play).stream().filter(text -> text.startsWith("spawns[0]: ")).toList();
  }

  /** A level made for one mode only, with what the mode needs, so that nothing is wrong with it. */
  private static LevelDocument wholeLevelFor(String mode) {
    LevelDocument document = levelFor(mode);
    if (mode.equals("race")) {
      place(document, ObjectKind.GATE, 3000, 3000);
    }
    if (mode.equals(LevelDef.MODE_WAVES)) {
      ObjectId ship = place(document, ObjectKind.ENEMY, 3000, 3000);
      document.apply(new Edit.SetField(ship, "group", "anfall"));
      document.apply(new Edit.SetLevelField("waves", List.of(new WaveDef(List.of("anfall"), 0))));
    }
    if (mode.equals(LevelDef.MODE_FLAG) || mode.equals(LevelDef.MODE_BALL)) {
      teamBases(document);
    }
    if (mode.equals(LevelDef.MODE_FLAG)) {
      place(document, ObjectKind.FLAG, 1000, 600);
      ObjectId other = place(document, ObjectKind.FLAG, 5000, 600);
      document.apply(new Edit.SetField(other, "team", 1));
    }
    if (mode.equals(LevelDef.MODE_BALL)) {
      place(document, ObjectKind.BALL, 3000, 3600);
    }
    if (mode.equals(LevelDef.MODE_COLLECT)) {
      place(document, ObjectKind.CRYSTAL, 2000, 600);
      ObjectId base = place(document, ObjectKind.BASE, 1000, 600);
      document.apply(new Edit.SetField(base, "team", -1));
    }
    if (mode.equals(LevelDef.MODE_HOLD)) {
      place(document, ObjectKind.HOLD_ZONE, 4500, 3500);
    }
    assertEquals(List.of(), errors(document), mode);
    return document;
  }

  private static void theFirstStartIsJudged(LevelDocument document, String what) {
    theFirstStartIsJudged(document, what, PLAY);
  }

  /** A wall over the first start point, a planet on it, and a planet that pulls too hard at it. */
  private static void theFirstStartIsJudged(LevelDocument document, String what, PlayData play) {
    assertEquals(List.of(), ofTheFirstStart(document, play), what);
    document.apply(
        new Edit.AddPolygon(
            ObjectKind.WALL,
            List.of(
                new net.force2dev.fysix2.format.api.Point(900, 1900),
                new net.force2dev.fysix2.format.api.Point(1100, 1900),
                new net.force2dev.fysix2.format.api.Point(1000, 2100))));
    List<String> inWall = ofTheFirstStart(document, play);
    assertEquals(1, inWall.size(), what + ": " + errors(document, play));
    assertTrue(inWall.get(0).contains("inside or touching a wall"), what + ": " + inWall);
    document.undo();
    ObjectId planet = place(document, ObjectKind.BODY, 1100, 2000);
    List<String> inBody = ofTheFirstStart(document, play);
    assertEquals(1, inBody.size(), what + ": " + errors(document, play));
    assertTrue(inBody.get(0).contains("inside the body"), what + ": " + inBody);
    // 300 e from the start point: a pull of 250 e/s² at the surface, 200 e out, is 111 there, and
    // the engine wins; 500 e/s² is 222 there, more than any ship of the game lifts with.
    document.apply(new Edit.SetField(planet, "y", 2300));
    document.apply(new Edit.SetField(planet, "x", 1000));
    document.apply(new Edit.SetField(planet, "surfaceGravity", 250));
    assertEquals(List.of(), ofTheFirstStart(document, play), what);
    document.apply(new Edit.SetField(planet, "surfaceGravity", 500));
    List<String> pulled = ofTheFirstStart(document, play);
    assertEquals(1, pulled.size(), what + ": " + errors(document, play));
    assertTrue(pulled.get(0).contains("stronger than the ship's engine"), what + ": " + pulled);
    for (int step = 0; step < 5; step++) {
      document.undo();
    }
    assertEquals(List.of(), ofTheFirstStart(document, play), what);
  }

  @Test
  @Krav("FX_R11.12")
  void aStartPointInAWallOrABodyOrPulledTooHardIsAnErrorInALevelForEveryMode() {
    for (String mode : LevelDef.MODES) {
      theFirstStartIsJudged(wholeLevelFor(mode), mode);
    }
    // A level made for missions is judged the same with its mission in hand: one that is whole,
    // and one with a goal just added, whose place is still to choose.
    LevelDocument whole = wholeLevelFor(LevelDef.MODE_MISSION);
    mission(whole);
    assertEquals(List.of(), errors(whole));
    theFirstStartIsJudged(whole, "with a mission that is whole");
    LevelDocument unfinished = wholeLevelFor(LevelDef.MODE_MISSION);
    unfinished.apply(new Edit.SetMission(DEFAULTS.newMission("banor/ny.json")));
    unfinished.apply(new Edit.AddMissionEntry("goals"));
    unfinished.apply(new Edit.SetMissionField("goals.0.type", MissionDef.Goal.HOLD));
    List<String> unfinishedErrors = errors(unfinished);
    assertEquals(1, unfinishedErrors.size(), unfinishedErrors.toString());
    assertTrue(unfinishedErrors.get(0).startsWith("mission: goals["), unfinishedErrors.toString());
    theFirstStartIsJudged(unfinished, "with a mission that is not finished");
    // And with a goal that names a zone the level lacks.
    LevelDocument naming = wholeLevelFor(LevelDef.MODE_MISSION);
    naming.apply(new Edit.SetMission(DEFAULTS.newMission("banor/ny.json")));
    naming.apply(new Edit.AddMissionEntry("goals"));
    naming.apply(new Edit.SetMissionField("goals.0.type", MissionDef.Goal.HOLD));
    naming.apply(new Edit.SetMissionField("goals.0.place", "borta"));
    assertEquals(1, errors(naming).size(), errors(naming).toString());
    theFirstStartIsJudged(naming, "with a goal that names a zone the level lacks");
    // And with a mission that starts the player in a ship the game has none of, so that no match of
    // the mission can be made (round 2's note 8): that is listed, and the start point is judged.
    LevelDocument unseated = wholeLevelFor(LevelDef.MODE_MISSION);
    mission(unseated);
    unseated.apply(new Edit.SetMissionField("start.ship", "pråmen"));
    List<String> unseatedErrors = errors(unseated);
    assertEquals(1, unseatedErrors.size(), unseatedErrors.toString());
    assertTrue(
        unseatedErrors.get(0).startsWith("mission: start: ")
            && unseatedErrors.get(0).contains("'pråmen'"),
        unseatedErrors.toString());
    theFirstStartIsJudged(unseated, "with a mission that starts the player in a ship not had");
    // And with a mission that starts the player with more bombs than the Fighter's magazine holds
    // (the fourth audit's note 5): that is listed, and the start point is judged.
    LevelDocument overloaded = wholeLevelFor(LevelDef.MODE_MISSION);
    mission(overloaded);
    overloaded.apply(new Edit.SetMissionField("start.rounds", List.of(0, 9)));
    List<String> overloadedErrors = errors(overloaded);
    assertEquals(1, overloadedErrors.size(), overloadedErrors.toString());
    assertTrue(
        overloadedErrors.get(0).startsWith("mission: start: ")
            && overloadedErrors.get(0).contains("bomb: 9 rounds"),
        overloadedErrors.toString());
    theFirstStartIsJudged(overloaded, "with a mission that starts the player with more bombs");
    // And with equipment the ship class cannot carry: the game's Fighter carries a brake, so it is
    // played here with a Fighter whose file has none, and a mission that starts it with one.
    LevelDocument braked = wholeLevelFor(LevelDef.MODE_MISSION);
    mission(braked);
    braked.apply(new Edit.SetMissionField("start.ability", ShipDef.BRAKE));
    assertEquals(List.of(), errors(braked), "the game's Fighter carries a brake");
    PlayData noBrake = withoutABrake(PLAY);
    List<String> unequipped = errors(braked, noBrake);
    assertEquals(1, unequipped.size(), unequipped.toString());
    assertTrue(
        unequipped.get(0).startsWith("mission: start: ")
            && unequipped.get(0).contains("cannot carry the brake"),
        unequipped.toString());
    theFirstStartIsJudged(braked, "with a mission that starts the player with a brake", noBrake);
  }

  /** The same play data, with a Fighter whose file gives it no brake. */
  private static PlayData withoutABrake(PlayData play) {
    ShipDef fighter = play.fighter();
    Map<String, Double> equipment = new LinkedHashMap<>(fighter.equipment());
    equipment.remove(ShipDef.BRAKE);
    return new PlayData(
        play.tuning(),
        new ShipDef(
            fighter.formatVersion(),
            fighter.id(),
            fighter.shape(),
            fighter.radius(),
            fighter.mass(),
            fighter.engineForce(),
            fighter.turnRate(),
            fighter.hull(),
            fighter.shield(),
            fighter.shieldDelay(),
            fighter.shieldRate(),
            fighter.energy(),
            fighter.energyRate(),
            fighter.fuel(),
            fighter.fuelMass(),
            fighter.weapons(),
            equipment,
            fighter.magazines()),
        play.ruleSets(),
        play.weapons(),
        play.players(),
        play.ships());
  }

  @Test
  @Krav("FX_R11.12")
  void aGoalThatNamesAnObjectOrAZoneTheLevelLacksIsAnError() {
    LevelDocument document = levelFor(LevelDef.MODE_MISSION);
    document.apply(
        new Edit.AddPolygon(
            ObjectKind.ZONE,
            List.of(
                new net.force2dev.fysix2.format.api.Point(4000, 1000),
                new net.force2dev.fysix2.format.api.Point(4400, 1000),
                new net.force2dev.fysix2.format.api.Point(4400, 1400),
                new net.force2dev.fysix2.format.api.Point(4000, 1400))));
    ObjectId zone = document.idOf(ObjectKind.ZONE, 0);
    ObjectId container = place(document, ObjectKind.CONTAINER, 3000, 3000);
    String zoneName = document.level().zones().get(0).id();
    String containerName = document.level().containers().get(0).id();
    document.apply(new Edit.SetMission(DEFAULTS.newMission("banor/ny.json")));
    // A goal to hold the zone, and a goal to destroy the container.
    document.apply(new Edit.AddMissionEntry("goals"));
    document.apply(new Edit.SetMissionField("goals.0.type", MissionDef.Goal.HOLD));
    document.apply(new Edit.SetMissionField("goals.0.place", zoneName));
    document.apply(new Edit.AddMissionEntry("goals"));
    document.apply(new Edit.SetMissionField("goals.1.type", MissionDef.Goal.DESTROY));
    document.apply(new Edit.SetMissionField("goals.1.objects", List.of(containerName)));
    assertEquals(List.of(), errors(document), "both are there");
    String hold = document.mission().goals().get(0).id();
    String destroy = document.mission().goals().get(1).id();
    // The zone removed: the goal that names it is listed.
    document.apply(new Edit.Delete(List.of(zone)));
    assertEquals(
        List.of(
            "mission: goals[" + hold + "].place: the level has no zone named '" + zoneName + "'"),
        errors(document));
    // The object removed too: each goal is listed, by its name.
    document.apply(new Edit.Delete(List.of(container)));
    List<String> both = errors(document);
    assertEquals(2, both.size(), both.toString());
    assertTrue(both.get(0).startsWith("mission: goals[" + hold + "].place: "), both.toString());
    assertTrue(
        both.get(1).startsWith("mission: goals[" + destroy + "].objects")
            && both.get(1).contains("'" + containerName + "'"),
        both.toString());
    // Put back, nothing is wrong.
    document.undo();
    document.undo();
    assertEquals(List.of(), errors(document));
  }
}
