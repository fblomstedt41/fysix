package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.internal.Camera;
import net.force2dev.fysix2.clientcore.internal.CameraState;
import net.force2dev.fysix2.clientcore.internal.ClientTuning;
import net.force2dev.fysix2.clientcore.internal.Particles;
import net.force2dev.fysix2.clientcore.internal.SceneBuilder;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class CameraAndSceneTest {

  private static final int W = 1280;
  private static final int H = 720;

  /** No limit on how far the camera looks ahead. */
  private static final double FAR = Double.POSITIVE_INFINITY;

  private static ShipState moving(double vx, double vy) {
    return new ShipState(1000, 2000, vx, vy, 0, 0, 0, 6);
  }

  @Test
  @Krav("FX_R08.01")
  void theCameraFollowsTheShipAndLooksAheadInProportionToItsSpeed() {
    assertEquals(new CameraState(1000, 2000, 1.5), Camera.follow(moving(0, 0), 0, 0.25, FAR, 1.5));
    CameraState slow = Camera.follow(moving(100, 0), 0, 0.25, FAR, 1);
    CameraState fast = Camera.follow(moving(400, 0), 0, 0.25, FAR, 1);
    assertEquals(1025.0, slow.x(), 1e-9);
    assertEquals(1100.0, fast.x(), 1e-9, "four times the speed looks four times as far ahead");
    CameraState diagonal = Camera.follow(moving(0, -200), 0, 0.25, FAR, 1);
    assertEquals(1950.0, diagonal.y(), 1e-9, "ahead means in the direction of travel");
  }

  @Test
  @Krav("FX_R08.01")
  void howeverFastTheShipGoesItStaysOnTheScreen() {
    // Zoom 2 on a 720 pixel screen shows 180 e from the centre to the top edge; the limit is half.
    ClientTuning tuning = ClientFixtures.clientTuning();
    tuning.set("camera.zoom", 2.0);
    CameraState slow = Camera.follow(moving(0, 200), 0, tuning, H);
    assertEquals(2050.0, slow.y(), 1e-9, "below the limit the shift is in proportion");
    assertEquals(2.0, slow.zoom(), 0.0);
    for (double speed : new double[] {360, 720, 1500}) {
      CameraState fast = Camera.follow(moving(0, speed), 0, tuning, H);
      assertEquals(2090.0, fast.y(), 1e-9, "at " + speed + " e/s the shift stops at 90 e");
      float shipOnScreen = fast.screenY(2000, H);
      assertEquals(180f, shipOnScreen, 1e-3f, "the ship is a quarter of the screen from the edge");
    }
    CameraState diagonal = Camera.follow(moving(900, -1200), 0, tuning, H);
    assertEquals(1000 + 54.0, diagonal.x(), 1e-9, "the limit is on the distance, not per axis");
    assertEquals(2000 - 72.0, diagonal.y(), 1e-9);
    // The same on a denser screen: the same share of the screen.
    CameraState dense = Camera.follow(moving(0, 1500), 0, tuning, 2 * H);
    assertEquals(2090.0, dense.y(), 1e-9);
    assertEquals(4.0, dense.zoom(), 0.0);
  }

  @Test
  @Krav("FX_R04.01")
  void betweenStepsTheCameraMovesOnWithTheShip() {
    CameraState atStep = Camera.follow(moving(240, 0), 0, 0, FAR, 1);
    CameraState halfway = Camera.follow(moving(240, 0), 0.5, 0, FAR, 1);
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
    CameraState camera = Camera.follow(sim.view().ship(0), 0, 0, FAR, 2);
    DrawList list =
        SceneBuilder.build(
            sim.view(), 0, camera, new Particles(10, 1), ClientFixtures.ship(), W, H);
    DrawList.Polyline ship = (DrawList.Polyline) list.shapes().get(list.shapes().size() - 1);
    assertEquals(Palette.SHIP, ship.colour());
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
  @Krav("FX_R14.19")
  void theSceneIsDrawnBackToFrontWithTheShipLast() {
    Simulation sim = ClientFixtures.simulation();
    Particles particles = new Particles(100, 1);
    ClientFixtures.step(sim, 30, new PlayerInput(0f, 1f, 0, Float.NaN));
    particles.emitExhaust(sim.view().ship(0), 0.1, ClientFixtures.clientTuning());
    CameraState camera = Camera.follow(sim.view().ship(0), 0, 0, FAR, 0.5);
    List<DrawList.Shape> shapes =
        SceneBuilder.build(sim.view(), 0, camera, particles, ClientFixtures.ship(), W, H).shapes();
    int lastStar = -1;
    int firstBody = -1;
    int wall = -1;
    int stone = -1;
    int firstExhaust = -1;
    for (int i = 0; i < shapes.size(); i++) {
      DrawList.Shape shape = shapes.get(i);
      if (shape instanceof DrawList.Dot && shape.colour() == Palette.LIGHT) {
        lastStar = i;
      } else if (shape.colour() == Palette.BODY && firstBody < 0) {
        firstBody = i;
      } else if (shape.colour() == Palette.WALL) {
        wall = i;
      } else if (shape instanceof DrawList.Disc && shape.colour() == Palette.SMOKE) {
        stone = i;
      } else if (shape instanceof DrawList.Dot && firstExhaust < 0) {
        firstExhaust = i;
      }
    }
    assertTrue(lastStar >= 0 && firstBody > lastStar, "bodies are drawn over the stars");
    assertTrue(wall > firstBody && stone > wall, "then walls, then loose objects");
    assertTrue(firstExhaust > stone, "then exhaust");
    assertEquals(Palette.SHIP, shapes.get(shapes.size() - 1).colour(), "the ship is on top");
  }

  @Test
  void aScreenTwiceAsDenseShowsTheSameSceneTwiceAsLarge() {
    Simulation sim = ClientFixtures.simulation();
    Particles particles = new Particles(100, 1);
    ClientFixtures.step(sim, 30, new PlayerInput(0.5f, 1f, 0, Float.NaN));
    particles.emitExhaust(sim.view().ship(0), 0.1, ClientFixtures.clientTuning());
    assertEquals(0.5, Camera.pixelsPerUnit(0.5, 720), 0.0);
    assertEquals(1.0, Camera.pixelsPerUnit(0.5, 1440), 0.0);
    CameraState normal = Camera.follow(sim.view().ship(0), 0, ClientFixtures.clientTuning(), H);
    CameraState dense = Camera.follow(sim.view().ship(0), 0, ClientFixtures.clientTuning(), 2 * H);
    DrawList one =
        SceneBuilder.build(sim.view(), 0, normal, particles, ClientFixtures.ship(), W, H);
    DrawList two =
        SceneBuilder.build(sim.view(), 0, dense, particles, ClientFixtures.ship(), 2 * W, 2 * H);
    assertEquals(1f, one.lineWidth(), 0f);
    assertEquals(2f, two.lineWidth(), 0f, "lines are twice as wide, so they look the same");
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
      if (shape instanceof DrawList.Disc disc && disc.colour() == Palette.SMOKE) {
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
    CameraState camera = Camera.follow(sim.view().ship(0), 0, 0, FAR, 2);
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
      } else if (shapes.get(i) instanceof DrawList.Dot dot && dot.colour() == Palette.LIGHT) {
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
}
