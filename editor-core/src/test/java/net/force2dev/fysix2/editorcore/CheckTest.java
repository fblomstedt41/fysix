package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.LevelCheck;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.LevelObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.PlayData;
import net.force2dev.fysix2.editorcore.api.Problem;
import net.force2dev.fysix2.editorcore.api.Problem.Severity;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class CheckTest {

  private static final EditorDefaults DEFAULTS = Shipped.defaults();
  private static final PlayData PLAY = Shipped.play();

  private static List<Problem> check(LevelDocument document) {
    return LevelCheck.check(document.level(), PLAY);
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

  /** The one problem of a severity, which must be about the given object. */
  private static Problem only(
      LevelDocument document, Severity severity, ObjectId about, String saying) {
    List<Problem> found = check(document).stream().filter(p -> p.severity() == severity).toList();
    assertEquals(1, found.size(), found.toString());
    Problem problem = found.get(0);
    assertTrue(problem.message().contains(saying), problem.message());
    if (about == null) {
      assertEquals(null, problem.kind(), problem.toString());
    } else {
      assertEquals(about, document.idOf(problem.kind(), problem.index()), problem.toString());
    }
    return problem;
  }

  private static LevelDocument fresh() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    assertEquals(List.of(), check(document), "a new level has nothing wrong");
    return document;
  }

  @Test
  @Krav({"FX_R11.12", "FX_R11.27"})
  void everyShippedLevelPassesTheCheck() {
    for (String path : Shipped.levels()) {
      LevelDocument document = LevelDocument.open(Shipped.bytes(path), path, DEFAULTS);
      assertEquals(List.of(), check(document), path);
    }
  }

  @Test
  @Krav("FX_R11.12")
  void aStartPointInAWallOrABodyIsAnError() {
    LevelDocument document = fresh();
    ObjectId start = document.idOf(ObjectKind.SPAWN, 0);
    document.apply(
        new Edit.AddPolygon(
            ObjectKind.WALL,
            List.of(new Point(900, 1900), new Point(1100, 1900), new Point(1000, 2100))));
    only(document, Severity.ERROR, start, "inside or touching a wall");
    document.undo();
    place(document, ObjectKind.BODY, 1100, 2000);
    only(document, Severity.ERROR, start, "inside the body 'planet-1'");
  }

  @Test
  @Krav("FX_R11.12")
  void aStartPointWhereThePullIsStrongerThanTheEngineIsAnError() {
    LevelDocument document = fresh();
    ObjectId start = document.idOf(ObjectKind.SPAWN, 1);
    ObjectId planet = place(document, ObjectKind.BODY, 5000, 2300);
    // 300 e from the start point; a pull of 250 e/s² at 200 e is 111 at 300: the engine wins.
    document.apply(new Edit.SetField(planet, "surfaceGravity", 250));
    assertEquals(List.of(), check(document));
    // At 500 e/s² on the surface it is 222 there: stronger than the Fighter's 200.
    document.apply(new Edit.SetField(planet, "surfaceGravity", 500));
    only(document, Severity.ERROR, start, "stronger than the ship's engine");
  }

  @Test
  @Krav({"FX_R11.12", "FX_R07.09", "FX_R03.06"})
  void theStartPointsAreJudgedWithTheHeaviestLoadAPlayerMayChoose() {
    LevelDocument document = fresh();
    ObjectId start = document.idOf(ObjectKind.SPAWN, 1);
    ObjectId planet = place(document, ObjectKind.BODY, 5000, 2300);
    // 405 e/s² at 200 e is 180 at 300 e: the bare Fighter's 200 would lift off, but with its four
    // bombs, its rounds and its afterburner it has 163, and a player may choose that load.
    document.apply(new Edit.SetField(planet, "surfaceGravity", 405));
    only(document, Severity.ERROR, start, "stronger than the ship's engine (163 e/s²)");
  }

  @Test
  @Krav("FX_R11.12")
  void theStartPointsAreJudgedWithTheFighterTheGamePlaysWith() {
    LevelDocument document = fresh();
    ObjectId start = document.idOf(ObjectKind.SPAWN, 1);
    ObjectId planet = place(document, ObjectKind.BODY, 5000, 2300);
    document.apply(new Edit.SetField(planet, "surfaceGravity", 250));
    assertEquals(List.of(), check(document), "111 e/s² against the Fighter's 200");
    // A Fighter with a third of the engine, 67 e/s², cannot lift off there.
    ShipDef fighter = PLAY.fighter();
    ShipDef weak =
        new ShipDef(
            fighter.formatVersion(),
            fighter.id(),
            fighter.shape(),
            fighter.radius(),
            fighter.mass(),
            fighter.engineForce() / 3,
            fighter.turnRate(),
            fighter.hull(),
            fighter.shield(),
            fighter.shieldDelay(),
            fighter.shieldRate(),
            fighter.energy(),
            fighter.energyRate(),
            fighter.fuel(),
            fighter.fuelMass(),
            fighter.weapons());
    PlayData weaker =
        new PlayData(PLAY.tuning(), weak, PLAY.ruleSets(), PLAY.weapons(), PLAY.players());
    List<Problem> found = LevelCheck.check(document.level(), weaker);
    assertEquals(1, found.size(), found.toString());
    assertEquals(start, document.idOf(found.get(0).kind(), found.get(0).index()));
    assertTrue(found.get(0).message().contains("(67 e/s²)"), found.get(0).message());
  }

  @Test
  @Krav("FX_R11.12")
  void aNumberThatIsInfiniteOrNotANumberIsAnErrorNotACrash() {
    LevelDef level =
        new LevelDef(
            FormatVersion.LEVEL,
            "broken",
            Double.POSITIVE_INFINITY,
            4000,
            List.of(),
            List.of(),
            List.of(),
            List.of(new SpawnDef(1000, 2000, Double.NaN), new SpawnDef(5000, 2000, 180)),
            new Point(0, 0),
            false);
    List<Problem> found = LevelCheck.check(level, PLAY);
    assertEquals(
        List.of(
            "width: must be a number, not Infinity",
            "spawns[0].headingDegrees: must be a number, not NaN"),
        found.stream().map(Problem::message).toList());
    assertEquals(ObjectKind.SPAWN, found.get(1).kind());
    assertEquals(0, found.get(1).index());
  }

  @Test
  @Krav("FX_R11.12")
  void anOrbitAroundABodyThatIsMissingIsAnError() {
    LevelDocument document = fresh();
    ObjectId planet = place(document, ObjectKind.BODY, 3000, 2000);
    ObjectId moon = place(document, ObjectKind.BODY, 3000, 2500);
    document.apply(new Edit.SetField(moon, "radius", 40));
    document.apply(new Edit.SetField(moon, "orbit", new OrbitDef("planet-1", 0, 0, 500, 30, 90)));
    assertEquals(List.of(), check(document));
    document.apply(new Edit.Delete(List.of(planet)));
    only(document, Severity.ERROR, moon, "no body named 'planet-1'");
  }

  @Test
  @Krav("FX_R11.12")
  void aZoneWhollyInsideWallsIsAnError() {
    LevelDocument document = fresh();
    ObjectId zone = place(document, ObjectKind.ZONE, 3000, 1000);
    assertEquals(List.of(), check(document));
    // Two walls that together cover the zone's 400 by 300 e.
    document.apply(
        new Edit.AddPolygon(
            ObjectKind.WALL,
            List.of(
                new Point(2700, 800),
                new Point(3010, 800),
                new Point(3010, 1200),
                new Point(2700, 1200))));
    assertEquals(List.of(), check(document), "half of it is still free");
    document.apply(
        new Edit.AddPolygon(
            ObjectKind.WALL,
            List.of(
                new Point(3000, 800),
                new Point(3300, 800),
                new Point(3300, 1200),
                new Point(3000, 1200))));
    only(document, Severity.ERROR, zone, "wholly inside walls");
  }

  @Test
  @Krav("FX_R11.12")
  void aModeWithoutTheObjectsItNeedsIsAnError() {
    LevelDocument document = fresh();
    document.apply(new Edit.SetLevelField("modes", List.of("duel", "race")));
    only(document, Severity.ERROR, null, "a level for races needs at least one");
    place(document, ObjectKind.GATE, 3000, 3000);
    assertEquals(List.of(), check(document));
    document.apply(new Edit.Delete(List.of(document.idOf(ObjectKind.SPAWN, 1))));
    only(document, Severity.ERROR, null, "the level has 3 start points but 4 are needed");
    // The game seats four in every mode, so a race needs four start points too.
    document.apply(new Edit.SetLevelField("modes", List.of("race")));
    only(document, Severity.ERROR, null, "the level has 3 start points but 4 are needed");
    document.undo();
    document.undo();
    assertEquals(List.of(), check(document));
  }

  @Test
  @Krav("FX_R11.12")
  void whatWouldMakeTheFileUnreadableIsAnError() {
    LevelDocument document = fresh();
    ObjectId wall = place(document, ObjectKind.WALL, 3000, 3000);
    document.apply(new Edit.RemovePoint(wall, 0));
    document.apply(new Edit.RemovePoint(wall, 0));
    only(document, Severity.ERROR, wall, "points: at least three");
  }

  @Test
  @Krav("FX_R11.27")
  void aBodyWhosePathCrossesAWallIsWarnedOf() {
    LevelDocument document = fresh();
    ObjectId moon = place(document, ObjectKind.BODY, 0, 0);
    document.apply(new Edit.SetField(moon, "orbit", new OrbitDef(null, 3000, 2000, 800, 40, 0)));
    document.apply(new Edit.SetField(moon, "radius", 50));
    assertEquals(List.of(), check(document));
    // A wall 820 e from the centre: the moon's path, 750 to 850 e out, runs into it.
    document.apply(
        new Edit.AddPolygon(
            ObjectKind.WALL,
            List.of(new Point(3820, 1900), new Point(3900, 1900), new Point(3900, 2100))));
    only(document, Severity.WARNING, moon, "crosses the wall 'wall-1'");
    assertTrue(check(document).stream().noneMatch(p -> p.severity() == Severity.ERROR));
  }

  @Test
  @Krav("FX_R11.27")
  void aBodyWhosePathCrossesAnotherBodysPathIsWarnedOf() {
    LevelDocument document = fresh();
    place(document, ObjectKind.BODY, 3000, 2000);
    ObjectId inner = place(document, ObjectKind.BODY, 0, 0);
    ObjectId outer = place(document, ObjectKind.BODY, 0, 0);
    for (ObjectId moon : List.of(inner, outer)) {
      document.apply(new Edit.SetField(moon, "radius", 30));
    }
    document.apply(new Edit.SetField(inner, "orbit", new OrbitDef("planet-1", 0, 0, 500, 20, 0)));
    document.apply(new Edit.SetField(outer, "orbit", new OrbitDef("planet-1", 0, 0, 900, 50, 0)));
    assertEquals(List.of(), check(document), "two circles 400 e apart");
    document.apply(new Edit.SetField(outer, "orbit.radius", 540));
    only(document, Severity.WARNING, inner, "crosses the path of the body 'planet-3'");
    // A moon of the inner moon sweeps round with it: 200 e round a body 500 e out, it comes 290 to
    // 710 e from the planet, and crosses the outer moon's path, 670 to 730 e out.
    document.apply(new Edit.SetField(outer, "orbit.radius", 700));
    assertEquals(List.of(), check(document));
    ObjectId small = place(document, ObjectKind.BODY, 0, 0);
    document.apply(new Edit.SetField(small, "radius", 10));
    document.apply(new Edit.SetField(small, "orbit", new OrbitDef("planet-2", 0, 0, 200, 5, 0)));
    // A pair is reported once, at the body listed first.
    only(document, Severity.WARNING, outer, "crosses the path of the body 'planet-4'");
    // 380 e round it, it would reach to 110 e from the planet's centre, inside the planet.
    document.apply(new Edit.SetField(small, "orbit.radius", 380));
    assertTrue(
        check(document).stream()
            .anyMatch(p -> p.message().contains("runs through the body 'planet-1'")),
        check(document).toString());
  }

  @Test
  @Krav("FX_R11.27")
  void bodiesThatGoRoundTogetherOnOneCircleAreNotWarnedOfUnlessTheyTouch() {
    LevelDocument document = fresh();
    ObjectId first = place(document, ObjectKind.BODY, 0, 0);
    ObjectId second = place(document, ObjectKind.BODY, 0, 0);
    document.apply(new Edit.SetField(first, "orbit", new OrbitDef(null, 3000, 2000, 900, 60, 90)));
    document.apply(
        new Edit.SetField(second, "orbit", new OrbitDef(null, 3000, 2000, 900, 60, 270)));
    assertEquals(List.of(), check(document), "opposite each other on the same circle");
    document.apply(new Edit.SetField(second, "orbit.phaseDegrees", 100));
    only(document, Severity.WARNING, first, "overlaps the body 'planet-2'");
  }

  @Test
  @Krav("FX_R11.27")
  void aMoonWhosePathRunsThroughABodyThatStandsStillIsWarnedOf() {
    LevelDocument document = fresh();
    ObjectId moon = place(document, ObjectKind.BODY, 0, 0);
    document.apply(new Edit.SetField(moon, "radius", 40));
    document.apply(new Edit.SetField(moon, "orbit", new OrbitDef(null, 3000, 2000, 700, 60, 90)));
    place(document, ObjectKind.BODY, 3000, 1300);
    only(document, Severity.WARNING, moon, "runs through the body 'planet-2'");
  }
}
