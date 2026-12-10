package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.editorcore.api.BodyPlace;
import net.force2dev.fysix2.editorcore.api.CursorReading;
import net.force2dev.fysix2.editorcore.api.GravitySource;
import net.force2dev.fysix2.editorcore.api.PhysicsAids;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.GravityPointDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The editor's window in detail: what is drawn and done is what it should be, not only that it is.
 */
class EditorDetailTest {

  private static final TuningSet TUNING =
      Formats.readTuning(
          new ByteArrayInputStream(ClientFixtures.asset("data/tuning.json")), "tuning.json");
  private static final ShipDef FIGHTER =
      Formats.readShip(
          new ByteArrayInputStream(ClientFixtures.asset("data/ships/fighter.json")), "fighter");
  private static final float PIXEL = 0.01f;

  private static boolean disc(
      List<DrawList.Shape> shapes, float x, float y, double radius, Palette colour) {
    for (DrawList.Shape shape : shapes) {
      if (shape instanceof DrawList.Disc d
          && d.colour() == colour
          && Math.abs(d.x() - x) < PIXEL
          && Math.abs(d.y() - y) < PIXEL
          && Math.abs(d.radius() - radius) < PIXEL) {
        return true;
      }
    }
    return false;
  }

  @Test
  @Krav({"FX_R11.17", "FX_R11.04"})
  void aReleaseOrADragWithoutAPressOnTheCanvasDoesNothing() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorSession editor = game.session.editor();
    EditorHand hand = new EditorHand(editor);
    LevelDef before = editor.level();
    // A press on the overview map, which is not the canvas's; then its release on the canvas.
    editor.tool(EditorSession.Tool.BODY);
    editor.overviewClicked(100, 65, 200, 130);
    editor.pointerDragged(hand.x(2000), hand.y(2000));
    editor.pointerUp(hand.x(2000), hand.y(2000), 0);
    assertEquals(before, editor.level(), "no planet placed");
    editor.tool(EditorSession.Tool.TEST);
    editor.pointerUp(hand.x(1500), hand.y(3000), 0);
    game.session.frame(1.0 / 60);
    assertNotNull(game.session.editor(), "no test play started");
  }

  @Test
  @Krav("FX_R11.12")
  void aWidthTooLargeForTheGameIsListedAsAProblemAndTheEditorGoesOn() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    for (String width : List.of("1e20", "1e9", "200001")) {
      editor.enter("width", width);
      assertEquals(Double.parseDouble(width), editor.level().width(), width);
      List<String> problems = editor.problems().stream().map(EditorSession.ListRow::text).toList();
      assertTrue(
          problems.stream().anyMatch(p -> p.contains("at most 200000 e")), width + ": " + problems);
      // What the window asks for every frame answers, and the pointer still works.
      assertNotNull(editor.canvas(800, 600), width);
      assertNotNull(editor.overview(200, 130), width);
      editor.pointerMoved(hand.x(1000), hand.y(1000));
      assertNotNull(editor.reading(), width);
    }
    editor.enter("width", "6000");
    assertTrue(
        editor.problems().stream().noneMatch(p -> p.text().contains("at most")),
        "a field of a size the game can hold is no problem");
  }

  @Test
  @Krav("FX_R11.02")
  void ctrlSSavesOnesOwnLevelAndAFileThatCannotBeWrittenLeavesItUnsaved() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorSession editor = game.session.editor();
    editor.saveAsOwn("egen");
    editor.enter("name", "Andra namnet");
    assertTrue(editor.title().endsWith("(ändrad)"));
    editor.key("S", true, false);
    LevelDef saved =
        Formats.readLevel(
            new ByteArrayInputStream(game.home.files.get("banor/egen.json")), "banor/egen.json");
    assertEquals("Andra namnet", saved.name(), "Ctrl+S wrote the change");
    assertFalse(editor.title().endsWith("(ändrad)"));
    // A full or locked disk: the level stays changed, and the status says so.
    game.home.refused.add("banor/egen.json");
    editor.enter("name", "Tredje");
    editor.command(EditorSession.Command.SAVE);
    assertEquals(
        "Filen banor/egen.json gick inte att skriva; banan är inte sparad.", editor.status());
    assertTrue(editor.title().endsWith("(ändrad)"), "not marked saved");
    editor.key("Escape", false, false);
    assertTrue(editor.status().startsWith("Banan har ändringar"), "leaving warns");
  }

  @Test
  @Krav("FX_R11.03")
  void aWallsSideIsFastenedToAStepOfFifteenDegrees() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    editor.tool(EditorSession.Tool.WALL);
    hand.click(1000, 1000);
    hand.click(2000, 1000);
    hand.click(2400, 1500);
    hand.key("Enter");
    List<Point> corners = editor.level().walls().get(0).points();
    double degrees =
        Math.toDegrees(
            Math.atan2(
                corners.get(2).y() - corners.get(1).y(), corners.get(2).x() - corners.get(1).x()));
    // 51.3° lies nearest 45° among steps of 15°; a step of 5°, 10° or 25° would give 50°.
    assertEquals(45, degrees, 1e-6, "51.3° is fastened to 45°");
    assertEquals(
        Math.hypot(400, 500),
        Math.hypot(corners.get(2).x() - 2000, corners.get(2).y() - 1000),
        1e-6,
        "keeping the side's length");
  }

  @Test
  @Krav("FX_R11.04")
  void severalObjectsAreTurnedScaledCopiedAndDeletedTogetherEachAsOneStep() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    editor.tool(EditorSession.Tool.BODY);
    hand.click(2000, 2000);
    hand.click(4000, 2000);
    editor.tool(EditorSession.Tool.SELECT);
    hand.key("Escape");
    hand.drag(1500, 1500, 4500, 2500);
    assertEquals("2 föremål valda", editor.propertiesTitle());
    // Turned half a turn about their middle (3000, 2000): they change places.
    editor.tool(EditorSession.Tool.ROTATE);
    hand.drag(3500, 2000, 2500, 2001);
    assertEquals(4000, editor.level().bodies().get(0).x(), 1e-6);
    assertEquals(2000, editor.level().bodies().get(1).x(), 1e-6);
    // Scaled twice about the middle: twice as far from it and twice as large.
    editor.tool(EditorSession.Tool.SCALE);
    hand.drag(3500, 2000, 4000, 2000);
    assertEquals(5000, editor.level().bodies().get(0).x(), 1e-6);
    assertEquals(400, editor.level().bodies().get(1).radius(), 1e-6);
    hand.control("D");
    assertEquals(4, editor.level().bodies().size());
    hand.key("Delete");
    assertEquals(2, editor.level().bodies().size(), "the two copies removed");
    LevelDef placed = editor.level();
    for (int i = 0; i < 4; i++) {
      hand.control("Z");
    }
    assertEquals(2000, editor.level().bodies().get(0).x(), 1e-6, "four steps back to the start");
    assertEquals(200, editor.level().bodies().get(0).radius());
    hand.control("Y");
    hand.control("Y");
    hand.control("Y");
    hand.control("Y");
    assertEquals(placed, editor.level());
  }

  @Test
  @Krav("FX_R11.07")
  void eachSourcesReachAndEngineBoundaryAreDrawnRoundIt() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    editor.tool(EditorSession.Tool.BODY);
    hand.click(3000, 2000);
    editor.enter("surfaceGravity", "400");
    editor.tool(EditorSession.Tool.GRAVITY_POINT);
    hand.click(1500, 3000);
    editor.enter("strength", "500");
    hand.key("F");
    List<DrawList.Shape> shapes = editor.canvas(1280, 720).shapes();
    List<GravitySource> sources = PhysicsAids.of(editor.level(), TUNING, FIGHTER).sources(0);
    assertEquals(2, sources.size());
    for (GravitySource source : sources) {
      float x = hand.x(source.x());
      float y = hand.y(source.y());
      assertTrue(disc(shapes, x, y, source.range() * hand.zoom(), Palette.WHITE), "reach");
      assertTrue(source.engineBoundary() > 0, source.toString());
      assertTrue(
          disc(shapes, x, y, source.engineBoundary() * hand.zoom(), Palette.RED), "boundary");
    }
  }

  @Test
  @Krav("FX_R11.08")
  void theOrbitIsDrawnRoundItsCentreAndTheBodyWhereItIsAtTheTimeShown() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    editor.tool(EditorSession.Tool.BODY);
    hand.click(3000, 2000);
    hand.click(3000, 3000);
    editor.enter("radius", "60");
    editor.choose("orbit", 1);
    editor.choose("orbit.around", 1);
    editor.enter("orbit.radius", "900");
    editor.time(20);
    List<BodyPlace> places = PhysicsAids.of(editor.level(), TUNING, FIGHTER).bodies(20);
    BodyPlace moon = places.get(1);
    List<DrawList.Shape> shapes = editor.canvas(1280, 720).shapes();
    BodyPlace.Circle orbit = moon.orbit();
    assertTrue(
        disc(
            shapes,
            hand.x(orbit.centerX()),
            hand.y(orbit.centerY()),
            orbit.radius() * hand.zoom(),
            Palette.SOLID),
        "the circle round the planet");
    assertTrue(
        disc(
            shapes, hand.x(moon.x()), hand.y(moon.y()), moon.radius() * hand.zoom(), Palette.SOLID),
        "the moon at 20 s");
  }

  @Test
  @Krav("FX_R11.09")
  void theProbesPathIsThePredictionForTheDraggedVelocity() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    editor.tool(EditorSession.Tool.BODY);
    hand.click(3000, 2000);
    // The planet goes round, so the path depends on the time it is let go at: the time shown.
    editor.choose("orbit", 1);
    editor.time(15);
    editor.tool(EditorSession.Tool.PROBE);
    hand.drag(1500, 2000, 1600, 2250);
    PredictedPath expected =
        PhysicsAids.of(editor.level(), TUNING, FIGHTER).probe(15, 1500, 2000, 100, 250, 20, 400);
    Vec2 end = expected.points().get(expected.points().size() - 1);
    boolean drawn = false;
    for (DrawList.Shape shape : editor.canvas(1280, 720).shapes()) {
      if (shape instanceof DrawList.Polyline line
          && line.colour() == Palette.YELLOW
          && line.strength() == 0.8f) {
        drawn =
            Math.abs(line.x(line.size() - 1) - hand.x(end.x())) < PIXEL
                && Math.abs(line.y(line.size() - 1) - hand.y(end.y())) < PIXEL;
      }
    }
    assertTrue(drawn, "the path drawn ends where the prediction for (100, 250) e/s at 15 s does");
  }

  @Test
  @Krav("FX_R11.17")
  void aDragWithTheOtherButtonMovesTheView() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    editor.tool(EditorSession.Tool.BODY);
    hand.click(3000, 2000);
    editor.tool(EditorSession.Tool.SELECT);
    hand.key("Escape");
    float before = planetX(editor);
    hand.rightDrag(1000, 1000, 1500, 1000);
    assertEquals(before + 500 * hand.zoom(), planetX(editor), 1e-3, "the level follows the mouse");
    assertEquals(1, editor.level().bodies().size(), "nothing placed or moved");
  }

  private static float planetX(EditorSession editor) {
    return planet(editor).x();
  }

  private static DrawList.Disc planet(EditorSession editor) {
    for (DrawList.Shape shape : editor.canvas(1280, 720).shapes()) {
      if (shape instanceof DrawList.Disc d && d.colour() == Palette.SOLID && d.strength() == 1f) {
        return d;
      }
    }
    throw new AssertionError("no planet");
  }

  @Test
  @Krav("FX_R11.24")
  void goingToAnObjectPutsItInTheMiddleOfTheView() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    editor.tool(EditorSession.Tool.BODY);
    hand.click(5000, 3000);
    editor.tool(EditorSession.Tool.SELECT);
    hand.key("Escape");
    editor.search("planet");
    editor.goTo(0);
    DrawList.Disc planet = planet(editor);
    assertEquals(640, planet.x(), 1e-3, "in the middle across");
    assertEquals(360, planet.y(), 1e-3, "and up");
  }

  @Test
  @Krav("FX_R11.25")
  void theReadingsAreThoseOfThePhysicsAidsAtTheCursorsPlace() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    editor.tool(EditorSession.Tool.BODY);
    hand.click(3000, 2000);
    editor.enter("surfaceGravity", "400");
    editor.passSpeed("500");
    editor.pointerMoved(hand.x(3000), hand.y(2700));
    CursorReading expected =
        PhysicsAids.of(editor.level(), TUNING, FIGHTER).reading(0, 3000, 2700, 500, 60);
    assertEquals(
        List.of(
            "Flykthastighet: " + Math.round(expected.escapeSpeed()) + " e/s",
            "Cirkelbana: " + Math.round(expected.circularSpeed()) + " e/s runt planet-1",
            "En passage i 500 e/s svänger "
                + Math.round(expected.pass().turnDegrees())
                + " grader."),
        editor.reading());
  }

  @Test
  @Krav("FX_R11.03")
  void aBouncyWallIsDottedAndAHurtfulOneRedAsTheGameDrawsThem() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    editor.tool(EditorSession.Tool.WALL);
    hand.click(1000, 1000);
    hand.click(2000, 1000);
    hand.click(1500, 1500);
    hand.key("Enter");
    editor.enter("material.bounce", "2");
    editor.enter("material.damage", "3");
    WallDef wall = editor.level().walls().get(0);
    assertEquals(new WallDef.Material(2, 1, 3), wall.material());
    List<DrawList.Shape> shapes = editor.canvas(1280, 720).shapes();
    assertTrue(
        shapes.stream()
            .anyMatch(s -> s instanceof DrawList.Polyline l && l.colour() == Palette.RED));
    assertTrue(
        shapes.stream().anyMatch(s -> s instanceof DrawList.Dot d && d.colour() == Palette.SOLID));
  }

  @Test
  @Krav("FX_R11.07")
  void theFieldsArrowsPointToThePlanetAndAreRedWhereItsPullBeatsTheEngine() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    editor.tool(EditorSession.Tool.BODY);
    hand.click(3000, 2000);
    editor.enter("surfaceGravity", "400");
    hand.key("F");
    GravitySource planet = PhysicsAids.of(editor.level(), TUNING, FIGHTER).sources(0).get(0);
    float px = hand.x(planet.x());
    float py = hand.y(planet.y());
    double boundary = planet.engineBoundary() * hand.zoom();
    int red = 0;
    int plain = 0;
    for (DrawList.Shape shape : editor.canvas(1280, 720).shapes()) {
      if (shape instanceof DrawList.Polyline arrow
          && arrow.size() == 5
          && !arrow.closed()
          && arrow.strength() == 0.7f) {
        float x = arrow.x(0);
        float y = arrow.y(0);
        double towards = (arrow.x(1) - x) * (px - x) + (arrow.y(1) - y) * (py - y);
        assertTrue(towards > 0, "the arrow at (" + x + ", " + y + ") points to the planet");
        double distance = Math.hypot(px - x, py - y);
        if (Math.abs(distance - boundary) > 2) {
          assertEquals(
              distance < boundary ? Palette.RED : Palette.SOLID,
              arrow.colour(),
              "the arrow " + distance + " px from the planet, its boundary at " + boundary);
        }
        if (arrow.colour() == Palette.RED) {
          red++;
        } else {
          plain++;
        }
      }
    }
    assertTrue(red > 0 && plain > 0, red + " red arrows and " + plain + " plain");
  }

  @Test
  @Krav("FX_R11.08")
  void aPlanetOnAFixedOrbitIsDrawnOnItsCircleAtTheTimeShown() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    editor.tool(EditorSession.Tool.BODY);
    hand.click(3000, 2000);
    editor.choose("orbit", 1);
    editor.enter("orbit.centerX", "2500");
    editor.enter("orbit.centerY", "1800");
    editor.enter("orbit.radius", "800");
    editor.enter("orbit.periodSeconds", "40");
    editor.time(10);
    BodyPlace place = PhysicsAids.of(editor.level(), TUNING, FIGHTER).bodies(10).get(0);
    assertEquals(2500, place.orbit().centerX());
    assertEquals(1800, place.orbit().centerY());
    assertEquals(800, place.orbit().radius());
    assertEquals(800, Math.hypot(place.x() - 2500, place.y() - 1800), 1e-6);
    List<DrawList.Shape> shapes = editor.canvas(1280, 720).shapes();
    assertTrue(
        disc(shapes, hand.x(2500), hand.y(1800), 800 * hand.zoom(), Palette.SOLID), "the circle");
    assertTrue(
        disc(shapes, hand.x(place.x()), hand.y(place.y()), 200 * hand.zoom(), Palette.SOLID),
        "the planet a quarter of the way round at 10 s");
  }

  @Test
  @Krav("FX_R11.17")
  void theOverviewMapShowsTheLevelAndThePartTheCanvasShows() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    editor.tool(EditorSession.Tool.BODY);
    hand.click(3000, 2000);
    editor.tool(EditorSession.Tool.WALL);
    hand.click(1000, 1000);
    hand.click(2000, 1000);
    hand.click(1500, 1500);
    hand.key("Enter");
    LevelDef level = editor.level();
    double map = Math.min(200 / level.width(), 130 / level.height());
    List<DrawList.Shape> shapes = editor.overview(200, 130).shapes();
    assertTrue(
        shapes.stream()
            .anyMatch(
                s ->
                    s instanceof DrawList.Disc d
                        && d.colour() == Palette.SOLID
                        && Math.abs(d.x() - 100) < PIXEL
                        && Math.abs(d.y() - 65) < PIXEL
                        && Math.abs(d.radius() - 200 * map) < PIXEL),
        "the planet in the map's middle");
    assertTrue(
        shapes.stream()
            .anyMatch(
                s ->
                    s instanceof DrawList.Polyline l
                        && l.colour() == Palette.SOLID
                        && Math.abs(l.x(0) - (100 + (1000 - level.width() / 2) * map)) < PIXEL),
        "the wall");
    double[] frame = frame(shapes);
    assertEquals(1280 / hand.zoom() * map, frame[2] - frame[0], 1e-3, "the canvas's width");
    assertEquals(100, (frame[0] + frame[2]) / 2, 1e-3, "about the level's middle");
    hand.key("Plus");
    frame = frame(editor.overview(200, 130).shapes());
    assertEquals(1280 / hand.zoom() / 1.25 * map, frame[2] - frame[0], 1e-3, "zoomed in");
    editor.overviewClicked(50, 65, 200, 130);
    frame = frame(editor.overview(200, 130).shapes());
    assertEquals(50, (frame[0] + frame[2]) / 2, 1e-3, "moved where the map was clicked");
  }

  /** The left, lower, right and upper edges of the overview map's frame of the canvas. */
  private static double[] frame(List<DrawList.Shape> shapes) {
    for (DrawList.Shape shape : shapes) {
      if (shape instanceof DrawList.Polyline l && l.colour() == Palette.YELLOW) {
        double[] edges = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
        for (int i = 0; i < l.size(); i++) {
          edges[0] = Math.min(edges[0], l.x(i));
          edges[1] = Math.min(edges[1], l.y(i));
          edges[2] = Math.max(edges[2], l.x(i));
          edges[3] = Math.max(edges[3], l.y(i));
        }
        return edges;
      }
    }
    throw new AssertionError("no frame");
  }

  @Test
  @Krav("FX_R11.04")
  void eachPlaceToolPutsItsOwnKindOfObjectWhereClicked() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    List<EditorSession.Tool> tools =
        List.of(
            EditorSession.Tool.BODY,
            EditorSession.Tool.FREE_BODY,
            EditorSession.Tool.SPAWN,
            EditorSession.Tool.GRAVITY_POINT,
            EditorSession.Tool.PAD,
            EditorSession.Tool.GATE);
    for (int i = 0; i < tools.size(); i++) {
      LevelDef before = editor.level();
      editor.tool(tools.get(i));
      hand.click(800 + 800 * i, 3000);
      int[] grown = counts(editor.level());
      int[] was = counts(before);
      for (int k = 0; k < grown.length; k++) {
        assertEquals(k == i ? 1 : 0, grown[k] - was[k], tools.get(i) + " placed kind " + k);
      }
    }
    LevelDef level = editor.level();
    assertEquals(new Point(800, 3000), at(level.bodies().get(0).x(), level.bodies().get(0).y()));
    FreeBodyDef loose = level.freeBodies().get(0);
    assertEquals(new Point(1600, 3000), at(loose.x(), loose.y()));
    SpawnDef spawn = level.spawns().get(level.spawns().size() - 1);
    assertEquals(new Point(2400, 3000), at(spawn.x(), spawn.y()));
    GravityPointDef point = level.gravityPoints().get(0);
    assertEquals(new Point(3200, 3000), at(point.x(), point.y()));
    PadDef pad = level.pads().get(0);
    assertEquals(new Point(4000, 3000), at(pad.x(), pad.y()));
    GateDef gate = level.gates().get(0);
    assertEquals(new Point(4800, 3000), at(gate.x(), gate.y()));
  }

  private static int[] counts(LevelDef level) {
    return new int[] {
      level.bodies().size(),
      level.freeBodies().size(),
      level.spawns().size(),
      level.gravityPoints().size(),
      level.pads().size(),
      level.gates().size()
    };
  }

  private static Point at(double x, double y) {
    return new Point(x, y);
  }
}
