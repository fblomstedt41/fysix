package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.editorcore.api.BodyPlace;
import net.force2dev.fysix2.editorcore.api.CursorReading;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.FieldSample;
import net.force2dev.fysix2.editorcore.api.GravitySource;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.LevelObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.PhysicsAids;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class AidsTest {

  private static final EditorDefaults DEFAULTS = Shipped.defaults();
  private static final TuningSet TUNING = Shipped.tuning();
  private static final ShipDef FIGHTER = Shipped.fighter();

  private static ObjectId place(LevelDocument document, ObjectKind kind, double x, double y) {
    document.apply(new Edit.Place(kind, x, y));
    List<LevelObject> objects = document.objects();
    for (int i = objects.size() - 1; ; i--) {
      if (objects.get(i).kind() == kind) {
        return objects.get(i).id();
      }
    }
  }

  /** A planet of radius 300 and 250 e/s² at the surface, falling off as Newton has it. */
  private static LevelDocument planet(double range) {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    ObjectId planet = place(document, ObjectKind.BODY, 3000, 2000);
    document.apply(
        List.of(
            new Edit.SetField(planet, "radius", 300),
            new Edit.SetField(planet, "surfaceGravity", 250),
            new Edit.SetField(planet, "range", range)));
    return document;
  }

  @Test
  @Krav("FX_R11.07")
  void theFightersAccelerationIsReadFromItsShipClass() {
    PhysicsAids aids = PhysicsAids.of(planet(1500).level(), TUNING, FIGHTER);
    assertEquals(
        FIGHTER.engineForce() / FIGHTER.totalMass(FIGHTER.fuel()), aids.fighterAcceleration());
    assertEquals(200, aids.fighterAcceleration(), 1e-9, "2200 over 10 + 100 × 0.01");
  }

  @Test
  @Krav("FX_R11.07")
  void eachSourceHasItsReachAndTheCircleWhereItsPullEqualsTheFightersAcceleration() {
    LevelDocument document = planet(1500);
    ObjectId point = place(document, ObjectKind.GRAVITY_POINT, 1500, 3200);
    document.apply(new Edit.SetField(point, "strength", 400));
    List<GravitySource> sources = PhysicsAids.of(document.level(), TUNING, FIGHTER).sources(0);
    assertEquals(2, sources.size());
    GravitySource body = sources.get(0);
    assertEquals(ObjectKind.BODY, body.kind());
    assertEquals(new Point(3000, 2000), new Point(body.x(), body.y()));
    assertEquals(1500, body.range());
    // 250 × (300 / r)² = 200 at r = 300 × √1.25.
    assertEquals(300 * StrictMath.sqrt(1.25), body.engineBoundary(), 1e-6);
    GravitySource gravityPoint = sources.get(1);
    assertEquals(ObjectKind.GRAVITY_POINT, gravityPoint.kind());
    assertEquals("point-1", gravityPoint.id());
    assertEquals(800, gravityPoint.range());
    // 400 × (50 / r)² = 200 at r = 50 × √2.
    assertEquals(50 * StrictMath.sqrt(2), gravityPoint.engineBoundary(), 1e-6);

    // A Fighter with half the engine is held back from farther out: the measure is the ship's.
    ShipDef weaker =
        new ShipDef(
            FormatVersion.SHIP,
            "weaker",
            FIGHTER.shape(),
            FIGHTER.radius(),
            FIGHTER.mass(),
            FIGHTER.engineForce() / 2,
            FIGHTER.turnRate(),
            FIGHTER.hull(),
            FIGHTER.shield(),
            FIGHTER.shieldDelay(),
            FIGHTER.shieldRate(),
            FIGHTER.energy(),
            FIGHTER.energyRate(),
            FIGHTER.fuel(),
            FIGHTER.fuelMass(),
            FIGHTER.weapons());
    GravitySource farther = PhysicsAids.of(document.level(), TUNING, weaker).sources(0).get(0);
    assertEquals(300 * StrictMath.sqrt(2.5), farther.engineBoundary(), 1e-6);

    // A ship that feels gravity half as hard again is held back from farther out.
    TuningSet harder = TUNING.with("gravity.shipFactor", 1.5);
    GravitySource felt = PhysicsAids.of(document.level(), harder, FIGHTER).sources(0).get(0);
    assertEquals(300 * StrictMath.sqrt(1.5 * 1.25), felt.engineBoundary(), 1e-6);
    FieldSample sample =
        PhysicsAids.of(document.level(), harder, FIGHTER)
            .field(0, 3350, 2000, 3350, 2000, 1, 1)
            .get(0);
    assertEquals(-1.5 * 250 * StrictMath.pow(300.0 / 350, 2), sample.pullX(), 1e-6);

    // A planet too weak to hold a Fighter has no such circle.
    document.apply(new Edit.SetField(document.idOf(ObjectKind.BODY, 0), "surfaceGravity", 150));
    assertEquals(
        0, PhysicsAids.of(document.level(), TUNING, FIGHTER).sources(0).get(0).engineBoundary());
  }

  @Test
  @Krav("FX_R11.07")
  void theFieldGivesThePullAtEachPointAndWhetherItBeatsTheEngine() {
    LevelDocument document = planet(1500);
    PhysicsAids aids = PhysicsAids.of(document.level(), TUNING, FIGHTER);
    List<FieldSample> samples = aids.field(0, 3300, 2000, 4300, 2000, 10, 1);
    assertEquals(10, samples.size());
    FieldSample near = samples.get(0);
    assertEquals(3350, near.x(), 1e-9);
    // 350 e out the pull is 250 × (300/350)² = 184 e/s², toward the planet: below the engine.
    assertEquals(-250 * StrictMath.pow(300.0 / 350, 2), near.pullX(), 1e-6);
    assertEquals(0, near.pullY(), 1e-9);
    assertFalse(near.beyondEngine());
    FieldSample inside = aids.field(0, 3300, 2000, 3320, 2000, 1, 1).get(0);
    assertTrue(inside.beyondEngine(), "310 e out it is 234 e/s²");
    // The level's pull in a fixed direction is part of the field.
    document.apply(new Edit.SetLevelField("uniformGravity", new Point(0, -250)));
    FieldSample far =
        PhysicsAids.of(document.level(), TUNING, FIGHTER).field(0, 0, 0, 100, 100, 1, 1).get(0);
    assertEquals(-250, far.pullY(), 1e-9);
    assertTrue(far.beyondEngine());
  }

  @Test
  @Krav("FX_R11.08")
  void theBodiesAreWhereTheirOrbitsPutThemAtAGameTime() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    place(document, ObjectKind.BODY, 3000, 2000);
    ObjectId moon = place(document, ObjectKind.BODY, 0, 0);
    ObjectId small = place(document, ObjectKind.BODY, 0, 0);
    document.apply(
        List.of(
            new Edit.SetField(moon, "radius", 50),
            new Edit.SetField(moon, "orbit", new OrbitDef("planet-1", 0, 0, 700, 60, 90)),
            new Edit.SetField(small, "radius", 10),
            new Edit.SetField(small, "orbit", new OrbitDef("planet-2", 0, 0, 100, -10, 0))));
    PhysicsAids aids = PhysicsAids.of(document.level(), TUNING, FIGHTER);

    List<BodyPlace> start = aids.bodies(0);
    assertNull(start.get(0).orbit(), "the planet stands still");
    assertNear(new Point(3000, 2700), start.get(1));
    assertNear(new Point(3100, 2700), start.get(2));

    // A quarter of the moon's lap later it is on the planet's left; the small moon, going
    // clockwise round it in 10 s, has gone one and a half laps and is on the moon's left.
    List<BodyPlace> later = aids.bodies(15);
    assertNear(new Point(2300, 2000), later.get(1));
    assertNear(new Point(2200, 2000), later.get(2));
    BodyPlace.Circle circle = later.get(2).orbit();
    assertEquals(2300, circle.centerX(), 1e-6, "the circle goes round with the moon");
    assertEquals(100, circle.radius());
    assertTrue(circle.clockwise());
    assertEquals(new BodyPlace.Circle(3000, 2000, 700, false), later.get(1).orbit());

    // Going back in time gives the same places as before.
    assertEquals(start, aids.bodies(0));
    assertThrows(IllegalArgumentException.class, () -> aids.bodies(-1));
  }

  private static void assertNear(Point expected, BodyPlace actual) {
    assertEquals(expected.x(), actual.x(), 1e-6, actual.toString());
    assertEquals(expected.y(), actual.y(), 1e-6, actual.toString());
  }

  @Test
  @Krav("FX_R11.09")
  void aProbeBodyTakesThePathAThrownObjectTakesWithTheBodiesMoving() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    place(document, ObjectKind.BODY, 3000, 2000);
    ObjectId moon = place(document, ObjectKind.BODY, 0, 0);
    document.apply(
        List.of(
            new Edit.SetField(moon, "radius", 80),
            new Edit.SetField(moon, "surfaceGravity", 150),
            new Edit.SetField(moon, "range", 900),
            new Edit.SetField(moon, "orbit", new OrbitDef("planet-1", 0, 0, 900, 20, 0))));
    LevelDef level = document.level();
    PhysicsAids aids = PhysicsAids.of(level, TUNING, FIGHTER);
    double release = 7.5;
    int steps = 360;
    PredictedPath probe = aids.probe(release, 3000, 3200, 120, -40, steps / 120.0, steps);

    // The same throw in the game: a loose object put out at that moment.
    Simulation game = Simulations.create(level, TUNING, 2);
    List<PlayerInput> idle = List.of(PlayerInput.NONE, PlayerInput.NONE);
    while (game.tick() < release * 120) {
      game.step(new TickInput(game.tick(), idle, List.of()), e -> {});
    }
    game.step(
        new TickInput(
            game.tick(), idle, List.of(new Command.SpawnFreeBody(3000, 3200, 120, -40, 1, 1))),
        e -> {});
    List<Vec2> thrown = new ArrayList<>();
    thrown.add(new Vec2(game.view().freeBody(0).x(), game.view().freeBody(0).y()));
    for (int i = 1; i < probe.points().size(); i++) {
      game.step(new TickInput(game.tick(), idle, List.of()), e -> {});
      thrown.add(new Vec2(game.view().freeBody(0).x(), game.view().freeBody(0).y()));
    }
    assertEquals(steps, probe.points().size());
    for (int i = 0; i < steps; i++) {
      assertEquals(thrown.get(i).x(), probe.points().get(i).x(), 1e-6, "step " + i);
      assertEquals(thrown.get(i).y(), probe.points().get(i).y(), 1e-6, "step " + i);
    }
    // Let go ten seconds later, with the moon elsewhere, the same throw goes another way.
    PredictedPath later = aids.probe(release + 10, 3000, 3200, 120, -40, steps / 120.0, steps);
    assertNotEquals(probe.points().get(steps - 1), later.points().get(later.points().size() - 1));
  }

  @Test
  @Krav("FX_R11.25")
  void atTheCursorTheEscapeSpeedIsWhatItTakesToLeave() {
    PhysicsAids aids = PhysicsAids.of(planet(3000).level(), TUNING, FIGHTER);
    CursorReading reading = aids.reading(0, 3000, 2600, 100, 60);
    assertEquals("planet-1", reading.around());
    double escape = reading.escapeSpeed();
    assertTrue(escape > 0);
    // Thrown straight up a little faster, it leaves the planet's reach; a little slower, it falls.
    PredictedPath faster = aids.probe(0, 3000, 2600, 0, escape * 1.05, 120, 1200);
    Vec2 end = faster.points().get(faster.points().size() - 1);
    assertTrue(end.y() - 2000 > 3000, "left the reach: " + end);
    PredictedPath slower = aids.probe(0, 3000, 2600, 0, escape * 0.95, 120, 1200);
    assertEquals("planet-1", slower.endsOn(), "fell back");
  }

  @Test
  @Krav("FX_R11.25")
  void atTheCursorTheCircularSpeedKeepsAThrowAtTheSameDistance() {
    PhysicsAids aids = PhysicsAids.of(planet(3000).level(), TUNING, FIGHTER);
    CursorReading reading = aids.reading(0, 3000, 2600, 100, 60);
    // 600 e out the pull is 62.5 e/s², and a circle needs √(62.5 × 600) = 194 e/s.
    assertEquals(StrictMath.sqrt(62.5 * 600), reading.circularSpeed(), 1e-6);
    PredictedPath lap = aids.probe(0, 3000, 2600, -reading.circularSpeed(), 0, 20, 200);
    for (Vec2 p : lap.points()) {
      assertEquals(600, StrictMath.hypot(p.x() - 3000, p.y() - 2000), 6, p.toString());
    }
  }

  @Test
  @Krav("FX_R11.25")
  void atTheCursorAPassTurnsAsItsSpeedSays() {
    // A planet of 100 e/s² and radius 200 pulls as a point mass of μ = 4·10⁶ e³/s².
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.apply(new Edit.SetLevelField("width", 40_000));
    document.apply(new Edit.SetLevelField("height", 40_000));
    ObjectId planet = place(document, ObjectKind.BODY, 20_000, 20_000);
    document.apply(new Edit.SetField(planet, "range", 15_000));
    PhysicsAids aids = PhysicsAids.of(document.level(), TUNING, FIGHTER);
    double mu = 100 * 200 * 200;
    double periapsis = 1000;
    // A hyperbola with eccentricity 2 turns by 2·asin(1/2) = 60°; it passes at √(3μ/r).
    double speed = StrictMath.sqrt(3 * mu / periapsis);
    CursorReading reading = aids.reading(0, 20_000, 20_000 - periapsis, speed, 300);
    assertEquals(CursorReading.Outcome.LEAVES, reading.pass().outcome());
    assertEquals(60, reading.pass().turnDegrees(), 3, "against Newton's hyperbola");
    // Faster turns less; below the escape speed the pass never leaves.
    double faster =
        aids.reading(0, 20_000, 20_000 - periapsis, speed * 1.5, 300).pass().turnDegrees();
    assertTrue(faster < reading.pass().turnDegrees() - 10, faster + "°");
    // The escape speed is a little below Newton's √(2μ/r) = 89 e/s, as the pull ends at the range.
    CursorReading bound = aids.reading(0, 20_000, 20_000 - periapsis, speed * 0.7, 300);
    assertEquals(StrictMath.sqrt(2 * mu / periapsis), bound.escapeSpeed(), 6);
    assertTrue(speed * 0.7 < bound.escapeSpeed());
    assertEquals(CursorReading.Outcome.BOUND, bound.pass().outcome());
    // A pass that grazes the surface runs into the planet.
    CursorReading grazing = aids.reading(0, 20_000, 19_797, speed, 300);
    assertEquals(CursorReading.Outcome.HITS, grazing.pass().outcome());
    assertEquals("planet-1", grazing.pass().body());
  }
}
