package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.internal.Camera;
import net.force2dev.fysix2.clientcore.internal.CameraState;
import net.force2dev.fysix2.clientcore.internal.Particles;
import net.force2dev.fysix2.clientcore.internal.SceneBuilder;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class CameraAndSceneTest {

  private static final int W = 1280;
  private static final int H = 720;

  private static ShipState moving(double vx, double vy) {
    return new ShipState(1000, 2000, vx, vy, 0, 0, 0, 6);
  }

  @Test
  @Krav("FX_R08.18")
  void inOpenSpaceTheShipIsAlwaysInTheMiddleOfTheScreenHoweverFastItGoes() {
    Simulation sim = ClientFixtures.simulation();
    for (double[] velocity : new double[][] {{0, 0}, {400, 0}, {0, -1500}, {-900, 1200}}) {
      ShipState ship = new ShipState(50_000, 50_000, velocity[0], velocity[1], 0, 0, 0, 6);
      CameraState camera = Camera.follow(ship, 0, 360.0, 1.0, sim.view(), W, H);
      assertEquals(640f, camera.screenX(ship.x(), W), 0f);
      assertEquals(360f, camera.screenY(ship.y(), H), 0f);
    }
  }

  @Test
  @Krav("FX_R08.18")
  void atTheEdgeOfTheWorldTheViewStopsAndTheShipMovesOutFromTheMiddle() {
    // The world of the fixture is 100 000 wide and high; at zoom 1 the view is 1280 by 720.
    Simulation sim = ClientFixtures.simulation();
    // 300 from the left edge: the edge of the world lies along the left side of the screen.
    ShipState nearLeft = new ShipState(300, 50_000, -200, 0, 0, 0, 0, 6);
    CameraState stopped = Camera.follow(nearLeft, 0, 360.0, 1.0, sim.view(), W, H);
    assertEquals(0f, stopped.screenX(0, W), 0f, "the world's edge is the screen's edge");
    assertEquals(300f, stopped.screenX(nearLeft.x(), W), 0f, "the ship is left of the middle");
    assertEquals(360f, stopped.screenY(nearLeft.y(), H), 0f, "and still in the middle up and down");
    // Going back, the ship is in the middle again as soon as there is room.
    ShipState back = new ShipState(641, 50_000, 200, 0, 0, 0, 0, 6);
    assertEquals(640f, Camera.follow(back, 0, 360.0, 1.0, sim.view(), W, H).screenX(641, W), 0f);
    // The same at the top right corner, on both axes at once.
    ShipState corner = new ShipState(99_900, 99_950, 0, 0, 0, 0, 0, 6);
    CameraState atCorner = Camera.follow(corner, 0, 360.0, 1.0, sim.view(), W, H);
    assertEquals(1280f, atCorner.screenX(100_000, W), 0f);
    assertEquals(720f, atCorner.screenY(100_000, H), 0f);
    assertEquals(1180f, atCorner.screenX(corner.x(), W), 0f);
    assertEquals(670f, atCorner.screenY(corner.y(), H), 0f);
  }

  @Test
  @Krav("FX_R08.18")
  void aWorldSmallerThanTheViewIsShownInTheMiddle() {
    CameraState wide = Camera.withinWorld(new CameraState(100, 100, 0.5), W, H, 1000, 5000);
    assertEquals(500.0, wide.x(), 0.0, "the view is 2560 wide and the world 1000: centred");
    assertEquals(720.0, wide.y(), 0.0, "the view is 1440 high and the world 5000: stopped");
    assertEquals(0.5, wide.zoom(), 0.0);
  }

  @Test
  @Krav("FX_R04.01")
  void betweenStepsTheCameraMovesOnWithTheShip() {
    CameraState atStep = Camera.follow(moving(240, 0), 0, 1);
    CameraState halfway = Camera.follow(moving(240, 0), 0.5, 1);
    assertEquals(1.0, halfway.x() - atStep.x(), 1e-9, "half a step at 240 e/s is 1 e");
  }

  @Test
  @Krav("FX_R18.24")
  void shapesFarOutInALargeLevelArePlacedAsExactlyAsNearTheOrigin() {
    // Two world points 0.01 e apart, 99 000 e from the origin. Narrowed to single precision as
    // world coordinates they would be the same number; relative to the camera they stay apart.
    CameraState camera = new CameraState(99_000, 50_000, 8);
    float a = camera.screenX(99_000.00, W);
    float b = camera.screenX(99_000.01, W);
    assertEquals(640.0f, a, 0.0f);
    assertEquals(0.08f, b - a, 1e-4f);
    assertEquals((float) 99_000.00, (float) 99_000.003, 0.0f, "why it matters");
  }

  @Test
  @Krav("FX_R18.24")
  void theShipIsDrawnAtTheCentreWhereverItIsInTheWorld() {
    Simulation sim = ClientFixtures.simulation();
    CameraState camera = Camera.follow(sim.view().ship(0), 0, 2);
    DrawList list =
        SceneBuilder.build(
            sim.view(), 0, camera, new Particles(10, 1), ClientFixtures.ship(), W, H);
    DrawList.Polyline ship = (DrawList.Polyline) list.shapes().get(list.shapes().size() - 1);
    assertEquals(Palette.MINT, ship.colour());
    // Nose 7 e ahead of the centre at zoom 2, pointing right.
    assertEquals(640 + 14, ship.x(0), 1e-3);
    assertEquals(360, ship.y(0), 1e-3);
    assertEquals(640 - 10, ship.x(1), 1e-3);
    assertEquals(360 + 9, ship.y(1), 1e-3);
  }

  @Test
  @Krav({"FX_R03.11", "FX_R04.29"})
  void theShipOutlineTurnsWithTheHeading() {
    Simulation sim = ClientFixtures.simulation();
    // Aim straight up and let the ship settle there.
    ClientFixtures.step(sim, 120, new PlayerInput(0f, 0f, 0, (float) (Math.PI / 2)));
    CameraState camera = new CameraState(sim.view().ship(0).x(), sim.view().ship(0).y(), 1);
    DrawList list =
        SceneBuilder.build(
            sim.view(), 0, camera, new Particles(10, 1), ClientFixtures.ship(), W, H);
    DrawList.Polyline ship = (DrawList.Polyline) list.shapes().get(list.shapes().size() - 1);
    assertEquals(640, ship.x(0), 0.01, "the nose is straight above the centre");
    assertEquals(360 + 7, ship.y(0), 0.01);
    assertTrue(ship.closed());
  }

  @Test
  void theSceneIsDrawnBackToFrontWithTheShipLast() {
    Simulation sim = ClientFixtures.simulation();
    Particles particles = new Particles(100, 1);
    ClientFixtures.step(sim, 30, new PlayerInput(0f, 1f, 0, Float.NaN));
    particles.emitExhaust(sim.view().ship(0), 0.1, ClientFixtures.clientTuning());
    CameraState camera = Camera.follow(sim.view().ship(0), 0, 0.5);
    List<DrawList.Shape> shapes =
        SceneBuilder.build(sim.view(), 0, camera, particles, ClientFixtures.ship(), W, H).shapes();
    int lastStar = -1;
    int firstBody = -1;
    int wall = -1;
    int stone = -1;
    int firstExhaust = -1;
    // Planets and walls share the colour of what is solid and are told apart by shape: a body is
    // a circle, a wall a closed outline (docs/adr/0100). Stars and the hottest exhaust are both
    // white dots; the stars are those before the first body.
    for (int i = 0; i < shapes.size(); i++) {
      DrawList.Shape shape = shapes.get(i);
      if (shape instanceof DrawList.Dot && shape.colour() == Palette.WHITE && firstBody < 0) {
        lastStar = i;
      } else if (shape instanceof DrawList.Disc && shape.colour() == Palette.SOLID) {
        firstBody = firstBody < 0 ? i : firstBody;
      } else if (shape instanceof DrawList.Polyline line
          && line.closed()
          && shape.colour() == Palette.SOLID) {
        wall = i;
      } else if (shape instanceof DrawList.Disc && shape.colour() == Palette.WHITE) {
        stone = i;
      } else if (shape instanceof DrawList.Dot && stone >= 0 && firstExhaust < 0) {
        firstExhaust = i;
      }
    }
    assertTrue(lastStar >= 0 && firstBody > lastStar, "bodies are drawn over the stars");
    assertTrue(wall > firstBody && stone > wall, "then walls, then loose objects");
    assertTrue(firstExhaust > stone, "then exhaust");
    assertEquals(Palette.MINT, shapes.get(shapes.size() - 1).colour(), "the ship is on top");
  }

  @Test
  void aScreenTwiceAsDenseShowsTheSameSceneTwiceAsLarge() {
    Simulation sim = ClientFixtures.simulation();
    Particles particles = new Particles(100, 1);
    ClientFixtures.step(sim, 30, new PlayerInput(0.5f, 1f, 0, Float.NaN));
    particles.emitExhaust(sim.view().ship(0), 0.1, ClientFixtures.clientTuning());
    assertEquals(0.5, Camera.pixelsPerUnit(0.5, 720), 0.0);
    assertEquals(1.0, Camera.pixelsPerUnit(0.5, 1440), 0.0);
    CameraState normal = Camera.follow(sim.view().ship(0), 0, 360.0, 1.0, sim.view(), W, H);
    CameraState dense = Camera.follow(sim.view().ship(0), 0, 360.0, 1.0, sim.view(), 2 * W, 2 * H);
    DrawList one =
        SceneBuilder.build(sim.view(), 0, normal, particles, ClientFixtures.ship(), W, H);
    DrawList two =
        SceneBuilder.build(sim.view(), 0, dense, particles, ClientFixtures.ship(), 2 * W, 2 * H);
    // Style B's lines are 1.6 pixels wide at the reference height (docs/adr/0100).
    assertEquals(1.6f, one.lineWidth(), 1e-6f);
    assertEquals(3.2f, two.lineWidth(), 1e-6f, "lines are twice as wide, so they look the same");
    assertEquals(one.shapes().size(), two.shapes().size());
    for (int i = 0; i < one.shapes().size(); i++) {
      switch (one.shapes().get(i)) {
        case DrawList.Dot dot -> {
          DrawList.Dot other = (DrawList.Dot) two.shapes().get(i);
          assertEquals(2 * dot.x(), other.x(), 0.01);
          assertEquals(2 * dot.y(), other.y(), 0.01);
          assertEquals(2 * dot.size(), other.size(), 1e-4);
        }
        case DrawList.Disc disc -> {
          DrawList.Disc other = (DrawList.Disc) two.shapes().get(i);
          assertEquals(2 * disc.x(), other.x(), 0.01);
          assertEquals(2 * disc.radius(), other.radius(), 0.01);
        }
        case DrawList.Polyline line -> {
          DrawList.Polyline other = (DrawList.Polyline) two.shapes().get(i);
          for (int k = 0; k < line.size(); k++) {
            assertEquals(2 * line.x(k), other.x(k), 0.01);
            assertEquals(2 * line.y(k), other.y(k), 0.01);
          }
        }
        case DrawList.Panel panel -> throw new AssertionError("the world has no backdrop");
      }
    }
  }

  @Test
  @Krav("FX_R04.01")
  void betweenStepsEverythingThatMovesIsDrawnFurtherAlongItsWay() {
    Simulation sim = ClientFixtures.simulation();
    ClientFixtures.step(sim, 120, new PlayerInput(0f, 1f, 0, Float.NaN));
    double speed = sim.view().ship(0).velocityX();
    assertTrue(speed > 100, "the ship should be moving right: " + speed);
    // The camera stands still, so the ship's own motion between two steps shows.
    CameraState camera = new CameraState(sim.view().ship(0).x(), sim.view().ship(0).y(), 4);
    Particles none = new Particles(10, 1);
    DrawList atStep = SceneBuilder.build(sim.view(), 0, camera, none, ClientFixtures.ship(), W, H);
    DrawList halfway =
        SceneBuilder.build(sim.view(), 0.5, camera, none, ClientFixtures.ship(), W, H);
    DrawList.Polyline before = (DrawList.Polyline) atStep.shapes().get(atStep.shapes().size() - 1);
    DrawList.Polyline after = (DrawList.Polyline) halfway.shapes().get(halfway.shapes().size() - 1);
    // Half a step at this speed, at 4 pixels per unit.
    assertEquals(speed / 240 * 4, after.x(0) - before.x(0), 1e-3);
    // It is also falling a little toward the planet below.
    double falling = sim.view().ship(0).velocityY();
    assertTrue(falling < 0);
    assertEquals(falling / 240 * 4, after.y(0) - before.y(0), 1e-3);
    // And so is the loose stone, the only grey circle in the scene.
    double stoneFalling = sim.view().freeBody(0).velocityY();
    assertTrue(stoneFalling < -1, "the stone should be falling: " + stoneFalling);
    assertEquals(stoneFalling / 240 * 4, stone(halfway).y() - stone(atStep).y(), 1e-3);
  }

  private static DrawList.Disc stone(DrawList list) {
    for (DrawList.Shape shape : list.shapes()) {
      if (shape instanceof DrawList.Disc disc && disc.colour() == Palette.WHITE) {
        return disc;
      }
    }
    throw new AssertionError("no stone in the scene");
  }

  @Test
  @Krav("FX_R14.07")
  void everyExhaustParticleIsDrawnWithTheColourAndStrengthOfItsAge() {
    Simulation sim = ClientFixtures.simulation();
    Particles particles = new Particles(1000, 1);
    for (int i = 0; i < 60; i++) {
      ClientFixtures.step(sim, 1, new PlayerInput(0f, 1f, 0, Float.NaN));
      particles.emitExhaust(sim.view().ship(0), 1.0 / 120, ClientFixtures.clientTuning());
      particles.update(sim.view(), 1.0 / 120, ClientFixtures.clientTuning());
    }
    CameraState camera = Camera.follow(sim.view().ship(0), 0, 2);
    List<DrawList.Shape> shapes =
        SceneBuilder.build(sim.view(), 0, camera, particles, ClientFixtures.ship(), W, H).shapes();
    // The particles are the dots just before the ship, in the order of the store.
    int first = shapes.size() - 1 - particles.count();
    boolean fresh = false;
    boolean faded = false;
    for (int i = 0; i < particles.count(); i++) {
      DrawList.Dot dot = (DrawList.Dot) shapes.get(first + i);
      double age = particles.ageFraction(i);
      assertEquals(Particles.colourAt(age), dot.colour());
      assertEquals(Particles.strengthAt(age), dot.strength(), 0f);
      fresh |= dot.strength() > 0.9f;
      faded |= dot.strength() < 0.5f;
    }
    assertTrue(fresh && faded, "half a second of exhaust holds both new and fading particles");
  }

  @Test
  void aBodyHidesTheStarsBehindIt() {
    Simulation sim = ClientFixtures.simulation();
    // Looking straight at the planet: its disc is first painted in the background colour, at full
    // strength, and only then tinted.
    CameraState camera = new CameraState(99_000, 49_000, 1);
    List<DrawList.Shape> shapes =
        SceneBuilder.build(sim.view(), 0, camera, new Particles(10, 1), ClientFixtures.ship(), W, H)
            .shapes();
    int cover = -1;
    int lastStar = -1;
    for (int i = 0; i < shapes.size(); i++) {
      if (shapes.get(i) instanceof DrawList.Disc disc && disc.colour() == Palette.BACKGROUND) {
        assertTrue(disc.filled());
        assertEquals(1f, disc.strength(), 0f);
        assertEquals(300f, disc.radius(), 1e-3f);
        cover = i;
      } else if (shapes.get(i) instanceof DrawList.Dot dot && dot.colour() == Palette.WHITE) {
        lastStar = i;
      }
    }
    assertTrue(cover > lastStar && lastStar >= 0, "the cover is drawn after every star");
  }

  @Test
  @Krav("FX_R14.19")
  void thePaletteHasEightBaseColours() {
    assertEquals(8, Palette.values().length);
  }

  /** The first filled circle of a colour in a scene. */
  private static DrawList.Disc disc(DrawList list, Palette colour) {
    for (DrawList.Shape shape : list.shapes()) {
      if (shape instanceof DrawList.Disc disc && disc.colour() == colour) {
        return disc;
      }
    }
    throw new AssertionError("no " + colour + " circle in the scene");
  }

  @Test
  @Krav("FX_R04.01")
  void betweenStepsABodyInOrbitIsDrawnFurtherAlongItsWay() {
    LevelDef level =
        new LevelDef(
            2,
            "orbit",
            40_000,
            40_000,
            List.of(),
            List.of(
                new BodyDef(
                    "moon",
                    0,
                    0,
                    100,
                    40,
                    2,
                    400,
                    new OrbitDef(null, 20_000, 20_000, 1000, 60, 0),
                    0)),
            List.of(),
            List.of(new SpawnDef(5000, 5000, 0)),
            new Point(0, 0),
            false);
    Simulation sim = Simulations.create(level, ClientFixtures.tuning(), 1);
    ClientFixtures.step(sim, 30, PlayerInput.NONE);
    var moon = sim.view().body(0);
    assertTrue(Math.hypot(moon.velocityX(), moon.velocityY()) > 100, "the moon moves");
    CameraState camera = new CameraState(moon.x(), moon.y(), 4);
    Particles none = new Particles(10, 1);
    DrawList atStep = SceneBuilder.build(sim.view(), 0, camera, none, ClientFixtures.ship(), W, H);
    DrawList halfway =
        SceneBuilder.build(sim.view(), 0.5, camera, none, ClientFixtures.ship(), W, H);
    DrawList.Disc before = disc(atStep, Palette.SOLID);
    DrawList.Disc after = disc(halfway, Palette.SOLID);
    assertEquals(moon.velocityX() / 240 * 4, after.x() - before.x(), 1e-3);
    assertEquals(moon.velocityY() / 240 * 4, after.y() - before.y(), 1e-3);
  }

  @Test
  @Krav("FX_R18.24")
  void bodiesAndWallsFarOutAreDrawnAsExactlyAsNearTheOrigin() {
    // A body and a wall corner 0.01 e beyond 99 000 e: in single precision that would be gone.
    LevelDef level =
        new LevelDef(
            2,
            "far",
            100_000,
            100_000,
            List.of(
                new WallDef(
                    "far-vagg",
                    List.of(
                        new Point(99_000.01, 40_000),
                        new Point(99_500, 40_000),
                        new Point(99_500, 40_100),
                        new Point(99_000.01, 40_100)))),
            List.of(new BodyDef("far", 99_000.01, 60_000, 50, 10, 2, 100, null, 0)),
            List.of(),
            List.of(new SpawnDef(50_000, 50_000, 0)),
            new Point(0, 0),
            false,
            "",
            "",
            // Without walls round the field: they stay where the field is and do not move with the
            // test.
            net.force2dev.fysix2.format.api.LevelDef.EDGE_SOFT,
            0,
            net.force2dev.fysix2.format.api.LevelDef.FUEL_PLENTY,
            java.util.List.of("duel"),
            "none",
            net.force2dev.fysix2.format.api.LevelDef.DEFAULT_MIN_VIEW,
            net.force2dev.fysix2.format.api.LevelDef.DEFAULT_MAX_VIEW,
            java.util.List.of(),
            java.util.List.of(),
            java.util.List.of(),
            java.util.List.of());
    Simulation sim = Simulations.create(level, ClientFixtures.tuning(), 1);
    CameraState camera = new CameraState(99_000, 50_000, 8);
    DrawList scene =
        SceneBuilder.build(
            sim.view(), 0, camera, new Particles(10, 1), ClientFixtures.ship(), W, H);
    assertEquals(640.08f, disc(scene, Palette.SOLID).x(), 1e-4f, "the body");
    float wallLeft = Float.MAX_VALUE;
    for (DrawList.Shape shape : scene.shapes()) {
      // The wall is the closed outline; the body's reach is drawn in open dashes of the same
      // colour.
      if (shape.colour() == Palette.SOLID
          && shape instanceof DrawList.Polyline line
          && line.closed()) {
        for (int i = 0; i < line.size(); i++) {
          wallLeft = Math.min(wallLeft, line.x(i));
        }
      }
    }
    assertEquals(640.08f, wallLeft, 1e-4f, "the wall");
  }

  @Test
  @Krav({"FX_R07.03.04", "FX_R04.17"})
  void anAsteroidIsDrawnAsItsOutlineAndAStoneAsACircle() {
    List<Point> rock = List.of(new Point(9, 0), new Point(-6, 7), new Point(-6, -7));
    LevelDef level =
        new LevelDef(
            4,
            "rocks",
            40_000,
            40_000,
            List.of(),
            List.of(),
            List.of(
                new net.force2dev.fysix2.format.api.FreeBodyDef(
                    "rock", 20_000, 20_000, 0, 0, 8, 40, 15, rock),
                new net.force2dev.fysix2.format.api.FreeBodyDef(
                    "stone", 20_100, 20_000, 0, 0, 8, 40)),
            List.of(new SpawnDef(5000, 5000, 0)),
            new Point(0, 0),
            false);
    Simulation sim = Simulations.create(level, ClientFixtures.tuning(), 1);
    CameraState camera = new CameraState(20_000, 20_000, 4);
    DrawList scene =
        SceneBuilder.build(
            sim.view(), 0, camera, new Particles(10, 1), ClientFixtures.ship(), W, H);
    DrawList.Polyline outline = null;
    int circles = 0;
    for (DrawList.Shape shape : scene.shapes()) {
      if (shape.colour() == Palette.WHITE && shape instanceof DrawList.Polyline line) {
        outline = line;
      } else if (shape.colour() == Palette.WHITE && shape instanceof DrawList.Disc) {
        circles++;
      }
    }
    assertTrue(outline != null && outline.closed(), "the asteroid's outline");
    assertEquals(3, outline.size());
    // Its nose 9 e right of its centre, at 4 pixels per unit.
    assertEquals(640 + 9 * 4, outline.x(0), 1e-3);
    assertEquals(1, circles, "the stone");
  }

  @Test
  @Krav("FX_R04.25")
  void anAsteroidThatTurnsIsDrawnTurned() {
    // An asteroid struck off its centre by a stone turns (docs/adr/0104), and its outline with it.
    List<Point> rock = List.of(new Point(9, 0), new Point(-6, 7), new Point(-6, -7));
    LevelDef level =
        new LevelDef(
            4,
            "rocks",
            40_000,
            40_000,
            List.of(),
            List.of(),
            List.of(
                new net.force2dev.fysix2.format.api.FreeBodyDef(
                    "rock", 20_000, 20_000, 0, 0, 8, 40, 15, rock),
                new net.force2dev.fysix2.format.api.FreeBodyDef(
                    "stone", 19_900, 20_010, 300, 0, 8, 40)),
            List.of(new SpawnDef(5000, 5000, 0)),
            new Point(0, 0),
            false);
    Simulation sim = Simulations.create(level, ClientFixtures.tuning(), 1);
    for (int t = 0; t < 120; t++) {
      sim.step(
          new net.force2dev.fysix2.sim.api.TickInput(
              t, List.of(net.force2dev.fysix2.sim.api.PlayerInput.NONE), List.of()),
          event -> {});
    }
    var turned = sim.view().freeBody(0);
    assertTrue(Math.abs(turned.angle()) > 0.1, "it turns: " + turned);
    CameraState camera = new CameraState(turned.x(), turned.y(), 4);
    DrawList scene =
        SceneBuilder.build(
            sim.view(), 0, camera, new Particles(10, 1), ClientFixtures.ship(), W, H);
    DrawList.Polyline outline = null;
    for (DrawList.Shape shape : scene.shapes()) {
      if (shape.colour() == Palette.WHITE && shape instanceof DrawList.Polyline line) {
        outline = line;
      }
    }
    assertTrue(outline != null && outline.closed(), "the asteroid's outline");
    // Its nose 9 e from its centre, turned by its angle, at 4 pixels per unit.
    assertEquals(640 + 9 * 4 * Math.cos(turned.angle()), outline.x(0), 1e-3);
    assertEquals(360 + 9 * 4 * Math.sin(turned.angle()), outline.y(0), 1e-3);
  }
}
