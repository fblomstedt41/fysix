package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.internal.CameraState;
import net.force2dev.fysix2.clientcore.internal.Starfield;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The light of the background stars is bent near heavy bodies (FX_R14.11, docs/adr/0105): each star
 * is seen pushed out from a body's middle as through a lens, the more the heavier the body and the
 * nearer the star.
 */
class BentLightTest {

  private static final CameraState CAMERA = new CameraState(12_345, 6_789, 1);

  private static List<DrawList.Dot> stars(double[] lenses) {
    DrawList out = new DrawList();
    Starfield.draw(CAMERA, 1280, 720, lenses, out);
    List<DrawList.Dot> dots = new ArrayList<>();
    for (DrawList.Shape shape : out.shapes()) {
      dots.add((DrawList.Dot) shape);
    }
    return dots;
  }

  @Test
  @Krav("FX_R14.11")
  void aStarIsSeenPushedOutFromAHeavyBodyAsThroughALens() {
    // A body in the middle of the screen with a lens of 80 px.
    double cx = 640;
    double cy = 360;
    double lens = 80;
    List<DrawList.Dot> straight = stars(new double[0]);
    List<DrawList.Dot> bent = stars(new double[] {cx, cy, lens});
    assertEquals(straight.size(), bent.size(), "the same stars, as bright");
    int near = 0;
    for (int i = 0; i < straight.size(); i++) {
      DrawList.Dot a = straight.get(i);
      DrawList.Dot b = bent.get(i);
      assertEquals(a.strength(), b.strength());
      assertEquals(Palette.WHITE, b.colour());
      double r = Math.hypot(a.x() - cx, a.y() - cy);
      double seen = Math.hypot(b.x() - cx, b.y() - cy);
      // From r to (r + √(r² + 4E²)) / 2, along the same line from the middle.
      assertEquals((r + Math.sqrt(r * r + 4 * lens * lens)) / 2, seen, 0.01, "star " + i);
      double turn = (a.x() - cx) * (b.y() - cy) - (a.y() - cy) * (b.x() - cx);
      assertEquals(0, turn / (r * seen), 1e-4, "out along its own line");
      if (r < 200) {
        near++;
        assertTrue(seen - r > 20, "bent much near the body: " + (seen - r));
      }
      if (r > 600) {
        assertTrue(seen - r < 11, "and little far from it: " + (seen - r));
      }
    }
    assertTrue(near >= 2, "some stars lie near the body: " + near);
  }

  @Test
  @Krav("FX_R14.11")
  void aHeavierBodyBendsTheLightMoreAndALightOneHardlyAtAll() {
    double[] heavy = {640, 360, 120};
    double[] light = {640, 360, 4};
    List<DrawList.Dot> straight = stars(new double[0]);
    List<DrawList.Dot> byHeavy = stars(heavy);
    List<DrawList.Dot> byLight = stars(light);
    for (int i = 0; i < straight.size(); i++) {
      double r = Math.hypot(straight.get(i).x() - 640, straight.get(i).y() - 360);
      double heavyMove =
          Math.hypot(
              byHeavy.get(i).x() - straight.get(i).x(), byHeavy.get(i).y() - straight.get(i).y());
      double lightMove =
          Math.hypot(
              byLight.get(i).x() - straight.get(i).x(), byLight.get(i).y() - straight.get(i).y());
      if (r > 50) {
        assertTrue(heavyMove > lightMove, "the heavier body bends star " + i + " more");
        assertTrue(lightMove < 1, "a light body hardly at all: " + lightMove);
      }
    }
  }

  @Test
  @Krav("FX_R14.11")
  void aBodysLensGrowsWithTheRootOfItsMass() {
    // lens.strength (0.8) times the radius times √(surface pull / 100), in pixels: the flight
    // lab's planet Hemma at zoom 0.5.
    GameViewTest.Duel duel = new GameViewTest.Duel("flyglabb", "modern", 1);
    net.force2dev.fysix2.sim.api.WorldView view = duel.sim.view();
    double[] lenses = Starfield.lenses(view, 0, new CameraState(0, 0, 0.5), 1280, 720, 0.8);
    net.force2dev.fysix2.sim.api.BodyState body = view.body(0);
    assertEquals(
        0.8 * body.radius() * Math.sqrt(body.surfaceGravity() / 100) * 0.5, lenses[2], 1e-9);
    // Four times the pull at the same radius is four times the mass, and twice the lens.
    net.force2dev.fysix2.sim.api.BodyState heavier =
        new net.force2dev.fysix2.sim.api.BodyState(
            "heavier",
            body.x(),
            body.y(),
            0,
            0,
            body.radius(),
            4 * body.surfaceGravity(),
            body.range(),
            0,
            0);
    net.force2dev.fysix2.sim.api.WorldView four =
        new AlteredWorld(view).answer("body", args -> heavier).view();
    double[] twice = Starfield.lenses(four, 0, new CameraState(0, 0, 0.5), 1280, 720, 0.8);
    assertEquals(2 * lenses[2], twice[2], 1e-9);
    assertEquals(0, Starfield.lenses(view, 0, new CameraState(0, 0, 0.5), 1280, 720, 0).length);
    // One lens for every body: the planet, the giant and the moon of the flight lab's level.
    assertEquals(3 * view.bodyCount(), lenses.length);
    for (int b = 0; b < view.bodyCount(); b++) {
      net.force2dev.fysix2.sim.api.BodyState each = view.body(b);
      assertEquals(
          0.8 * each.radius() * Math.sqrt(each.surfaceGravity() / 100) * 0.5,
          lenses[b * 3 + 2],
          1e-9,
          "the lens of " + each.id());
    }
  }

  @Test
  @Krav("FX_R14.11")
  void aMatchShowsTheStarsBentNearItsPlanet() {
    // The flight lab's level: the ship starts on the planet Hemma; the giant Jätten lies beyond.
    // The game's tuning is the shipped one, whose lens.strength is the fixtures' too.
    GameViewTest.Duel duel = new GameViewTest.Duel("flyglabb", "modern", 1);
    duel.frames(1);
    CameraState camera = duel.view.sharedCamera(duel.sim.view(), 0, 1280, 720);
    List<DrawList.Shape> scene = duel.panes().get(0).scene().shapes();
    DrawList plain = new DrawList();
    Starfield.draw(camera, 1280, 720, plain);
    DrawList bent = new DrawList();
    Starfield.draw(
        camera,
        1280,
        720,
        Starfield.lenses(
            duel.sim.view(), 0, camera, 1280, 720, ClientFixtures.clientTuning().lensStrength()),
        bent);
    int moved = 0;
    for (int i = 0; i < plain.shapes().size(); i++) {
      DrawList.Dot star = (DrawList.Dot) plain.shapes().get(i);
      DrawList.Dot lensed = (DrawList.Dot) bent.shapes().get(i);
      DrawList.Dot shown = (DrawList.Dot) scene.get(i);
      assertEquals(lensed, shown, "star " + i + " is drawn where the lenses show it");
      moved += Math.hypot(shown.x() - star.x(), shown.y() - star.y()) > 0.5 ? 1 : 0;
    }
    assertTrue(moved > 3, "stars bent away from the planet: " + moved);
  }

  @Test
  @Krav("FX_R14.11")
  void eachOfTwoHeavyBodiesBendsTheLightNearIt() {
    // Two lenses of 80 px, at the screen's left and right thirds.
    List<DrawList.Dot> straight = stars(new double[0]);
    List<DrawList.Dot> bent = stars(new double[] {427, 360, 80, 853, 360, 80});
    int nearLeft = 0;
    int nearRight = 0;
    for (int i = 0; i < straight.size(); i++) {
      DrawList.Dot a = straight.get(i);
      DrawList.Dot b = bent.get(i);
      double left = Math.hypot(a.x() - 427, a.y() - 360);
      double right = Math.hypot(a.x() - 853, a.y() - 360);
      if (left < 150) {
        nearLeft++;
        assertTrue(
            Math.hypot(b.x() - 427, b.y() - 360) - left > 10, "pushed out from the left one");
      }
      if (right < 150) {
        nearRight++;
        assertTrue(
            Math.hypot(b.x() - 853, b.y() - 360) - right > 10, "pushed out from the right one");
      }
    }
    assertTrue(nearLeft > 0 && nearRight > 0, "stars near both: " + nearLeft + ", " + nearRight);
  }
}
