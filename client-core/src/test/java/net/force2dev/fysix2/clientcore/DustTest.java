package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.force2dev.fysix2.clientcore.internal.ClientTuning;
import net.force2dev.fysix2.clientcore.internal.Dust;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.WaveState;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Star dust: sparse grains drawn toward the bodies and swirling round them, pushed by ships, engine
 * jets and pressure waves, as thick as the level says (FX_R14.08, docs/adr/0105).
 */
class DustTest {

  private static final ClientTuning TUNING = ClientFixtures.clientTuning();

  /** The fixtures' planet: at (99 000, 49 000), radius 300, pulling out to 2000 e. */
  private static final double PLANET_X = 99_000;

  private static final double PLANET_Y = 49_000;

  /** A world of the fixtures' size whose walls and bodies are those of the fixtures. */
  private static Dust one(Simulation sim, double x, double y) {
    Dust dust = new Dust(1);
    dust.fill(sim.view(), 0.0001, 1, TUNING);
    assertEquals(1, dust.count(), "one grain over the fixtures' 100 000 by 100 000 e");
    dust.put(0, x, y, 0, 0);
    return dust;
  }

  @Test
  @Krav("FX_R14.08")
  void theLevelSaysHowThickTheDustLiesAndTheSettingsShareCountsToo() {
    WorldView view = ClientFixtures.simulation().view();
    // The fixtures' level is 100 000 by 100 000 e: 10 000 squares of 1000 e.
    Dust thin = new Dust(1);
    thin.fill(view, 0.2, 1, TUNING);
    assertEquals(2000, thin.count(), "0.2 grains a square");
    Dust half = new Dust(1);
    half.fill(view, 0.2, 0.5, TUNING);
    assertEquals(1000, half.count(), "half the particles, half the dust (FX_R14.16)");
    Dust none = new Dust(1);
    none.fill(view, 0, 1, TUNING);
    assertEquals(0, none.count(), "a level with no dust");
    Dust thick = new Dust(1);
    thick.fill(view, 30, 1, TUNING);
    assertEquals(4000, thick.count(), "never more than dust.most");
    for (int i = 0; i < thin.count(); i++) {
      double dx = thin.x(i) - PLANET_X;
      double dy = thin.y(i) - PLANET_Y;
      assertTrue(Math.hypot(dx, dy) >= 300, "no grain inside the planet");
      assertTrue(thin.x(i) >= 0 && thin.x(i) <= 100_000 && thin.y(i) >= 0 && thin.y(i) <= 100_000);
    }
  }

  @Test
  @Krav("FX_R14.08")
  void aGrainIsDrawnTowardABodyAndSwirlsRoundIt() {
    Simulation sim = ClientFixtures.simulation();
    // 800 e right of the planet's middle, at rest.
    Dust dust = one(sim, PLANET_X + 800, PLANET_Y);
    for (int frame = 0; frame < 120; frame++) {
      dust.update(sim.view(), 1.0 / 60, TUNING);
    }
    double dx = dust.x(0) - PLANET_X;
    double dy = dust.y(0) - PLANET_Y;
    assertTrue(Math.hypot(dx, dy) < 800 - 5, "nearer the planet: " + Math.hypot(dx, dy));
    assertTrue(dy > 5, "and on its way round it, counterclockwise: " + dy);
    // Its way turns round the planet, against the pull: it moves across the line to the middle.
    double across = (dust.velocityY(0) * dx - dust.velocityX(0) * dy) / Math.hypot(dx, dy);
    assertTrue(across > 5, "it swirls round: " + across);
  }

  @Test
  @Krav("FX_R14.08")
  void aShipPassingThroughTheDustPushesItAside() {
    Simulation sim = ClientFixtures.simulation();
    ShipState ship = new ShipState(30_000, 30_000, 400, 0, 0, 0, 0, 6, false);
    WorldView view = new AlteredWorld(sim.view()).answer("ship", args -> ship).view();
    Dust dust = one(sim, 30_015, 30_008);
    dust.update(view, 0.05, TUNING);
    assertTrue(dust.velocityY(0) > 20, "pushed up, out of its way: " + dust.velocityY(0));
  }

  @Test
  @Krav("FX_R14.08")
  void anEngineJetBlowsTheDustBehindTheShipAway() {
    Simulation sim = ClientFixtures.simulation();
    // A still ship pointing right at full thrust: its jet blows to the left.
    ShipState ship = new ShipState(30_000, 30_000, 0, 0, 0, 0, 1, 6, false);
    WorldView view = new AlteredWorld(sim.view()).answer("ship", args -> ship).view();
    Dust behind = one(sim, 29_900, 30_005);
    Dust ahead = one(sim, 30_100, 30_005);
    Dust aside = one(sim, 29_900, 30_150);
    for (int frame = 0; frame < 6; frame++) {
      behind.update(view, 1.0 / 60, TUNING);
      ahead.update(view, 1.0 / 60, TUNING);
      aside.update(view, 1.0 / 60, TUNING);
    }
    assertTrue(behind.velocityX(0) < -30, "blown away backward: " + behind.velocityX(0));
    assertEquals(0, ahead.velocityX(0), 1e-9, "the jet blows backward only");
    assertEquals(0, aside.velocityX(0), 1e-9, "and within its cone");
    // Half thrust blows half as far: not at 144 e behind the nozzle, where full thrust does.
    ShipState half = new ShipState(30_000, 30_000, 0, 0, 0, 0, 0.5, 6, false);
    WorldView halfView = new AlteredWorld(sim.view()).answer("ship", args -> half).view();
    Dust far = one(sim, 29_850, 30_005);
    Dust farHalf = one(sim, 29_850, 30_005);
    for (int frame = 0; frame < 6; frame++) {
      far.update(view, 1.0 / 60, TUNING);
      farHalf.update(halfView, 1.0 / 60, TUNING);
    }
    assertTrue(far.velocityX(0) < -5, "full thrust reaches it: " + far.velocityX(0));
    assertEquals(0, farHalf.velocityX(0), 1e-9, "half thrust does not");
  }

  @Test
  @Krav("FX_R14.08")
  void aPressureWaveThrowsTheDustOutwardAsItsFrontPasses() {
    Simulation sim = ClientFixtures.simulation();
    // A wave at (30 000, 30 000) whose front has just come to 510 e at 800 e/s, reaching 2000 e.
    WaveState wave = new WaveState(30_000, 30_000, 510, 60, 2000, 2000, 800);
    WorldView view =
        new AlteredWorld(sim.view())
            .answer("waveCount", args -> 1)
            .answer("wave", args -> wave)
            .view();
    Dust passed = one(sim, 30_000 + 500, 30_000);
    Dust ahead = one(sim, 30_000, 30_000 + 900);
    Dust passedLongAgo = one(sim, 30_000 - 200, 30_000);
    passed.update(view, 1.0 / 60, TUNING);
    ahead.update(view, 1.0 / 60, TUNING);
    passedLongAgo.update(view, 1.0 / 60, TUNING);
    // 150 e/s at the wave's start, three quarters of it left at 510 of 2000 e.
    assertEquals(150 * (1 - 510.0 / 2000), passed.velocityX(0), 1, "thrown outward");
    assertEquals(0, ahead.velocityY(0), 1e-9, "the front has not come to it yet");
    assertEquals(0, passedLongAgo.velocityX(0), 1e-9, "the front passed it long ago");
  }

  @Test
  @Krav("FX_R14.08")
  void aGrainThatReachesABodyComesBackElsewhereFadingIn() {
    Simulation sim = ClientFixtures.simulation();
    Dust dust = one(sim, PLANET_X, PLANET_Y + 305);
    dust.put(0, PLANET_X, PLANET_Y + 305, 0, -300);
    dust.update(sim.view(), 0.05, TUNING);
    assertEquals(1, dust.count(), "as thick as before");
    assertTrue(
        Math.hypot(dust.x(0) - PLANET_X, dust.y(0) - PLANET_Y) > 300, "not inside the planet");
    assertEquals(0, dust.seen(0), 1e-9, "it comes in unseen");
    dust.update(sim.view(), 0.5, TUNING);
    assertEquals(0.5, dust.seen(0), 1e-9, "and fades in over a second");
  }

  @Test
  @Krav({"FX_R14.08", "FX_R05.15"})
  void theDustLeavesTheSimulationUntouched() {
    Simulation with = ClientFixtures.simulation();
    Simulation without = ClientFixtures.simulation();
    Dust dust = new Dust(3);
    dust.fill(with.view(), 0.4, 1, TUNING);
    for (int i = 0; i < 240; i++) {
      ClientFixtures.step(with, 1, new PlayerInput(0.3f, 1f, 0, Float.NaN));
      ClientFixtures.step(without, 1, new PlayerInput(0.3f, 1f, 0, Float.NaN));
      dust.update(with.view(), 1.0 / 120, TUNING);
    }
    assertEquals(4000, dust.count());
    assertEquals(without.stateHash(), with.stateHash());
  }

  @Test
  @Krav("FX_R14.08")
  void aMatchSpreadsTheLevelsDustAndDrawsTheGrainsInItsPane() {
    // Grottan, of level format 5, gets the standard 30 grains a square of 1000 e; it is 7000 by
    // 4500 e.
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 1);
    duel.frames(2);
    Dust dust = duel.view.dust();
    assertEquals(945, dust.count());
    net.force2dev.fysix2.clientcore.api.GamePane pane = duel.panes().get(0);
    java.util.Set<String> dots = new java.util.HashSet<>();
    for (net.force2dev.fysix2.clientcore.api.DrawList.Shape shape : pane.scene().shapes()) {
      if (shape instanceof net.force2dev.fysix2.clientcore.api.DrawList.Dot dot) {
        dots.add(Math.round(dot.x()) + "," + Math.round(dot.y()));
      } else if (shape instanceof net.force2dev.fysix2.clientcore.api.DrawList.Polyline line
          && line.size() == 2) {
        // A moving grain is a streak from where it is back along its way.
        dots.add(Math.round(line.x(0)) + "," + Math.round(line.y(0)));
      }
    }
    net.force2dev.fysix2.clientcore.internal.CameraState camera =
        duel.view.sharedCamera(duel.sim.view(), 0, 1280, 720);
    int inPane = 0;
    for (int i = 0; i < dust.count(); i++) {
      float x = camera.screenX(dust.x(i), 1280);
      float y = camera.screenY(dust.y(i), 720);
      if (x > 2 && y > 2 && x < 1278 && y < 718) {
        inPane++;
        assertTrue(dots.contains(Math.round(x) + "," + Math.round(y)), "grain " + i + " drawn");
      }
    }
    assertTrue(inPane > 5, "some grains are in the pane: " + inPane);
  }

  @Test
  @Krav("FX_R14.08")
  void aMatchTakesHowThickTheDustLiesFromItsLevel() throws java.io.IOException {
    // Dubbelstjärnan asks for 45 grains a square of 1000 e; it is 5000 by 3000 e. Played here as a
    // duel, which the level is not made for, only to see its dust.
    String json =
        java.nio.file.Files.readString(
            java.nio.file.Path.of(
                System.getProperty("fysix.assets"), "levels/dubbelstjarnan.json"));
    net.force2dev.fysix2.format.api.LevelDef level =
        net.force2dev.fysix2.format.api.Formats.readLevel(
            new java.io.ByteArrayInputStream(
                json.replace("\"modes\": [", "\"modes\": [\"duel\", ")
                    .getBytes(java.nio.charset.StandardCharsets.UTF_8)),
            "dubbelstjarnan.json");
    GameViewTest.Duel duel = new GameViewTest.Duel(level, "modern", 1, InputMapperTest.shipped());
    duel.frames(1);
    assertEquals(45 * 5 * 3, duel.view.dust().count());
  }

  @Test
  @Krav("FX_R14.08")
  void aMovingGrainIsDrawnAsAStreakBackAlongItsWay() {
    // The fixtures' world, far from its planet; a grain moving right at 100 e/s, one at rest.
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 1);
    duel.frames(1);
    Dust dust = duel.view.dust();
    net.force2dev.fysix2.clientcore.internal.CameraState camera =
        duel.view.sharedCamera(duel.sim.view(), 0, 1280, 720);
    double cx = camera.x();
    double cy = camera.y();
    for (int i = 0; i < dust.count(); i++) {
      dust.put(i, -10_000, -10_000, 0, 0);
    }
    dust.put(0, cx, cy, 100 / camera.zoom() / 0.25 / 10, 0);
    dust.put(1, cx, cy + 50 / camera.zoom(), 0, 0);
    java.util.List<net.force2dev.fysix2.clientcore.api.DrawList.Shape> shapes =
        duel.panes().get(0).scene().shapes();
    float sx = camera.screenX(cx, 1280);
    float sy = camera.screenY(cy, 720);
    boolean streak = false;
    boolean dot = false;
    for (net.force2dev.fysix2.clientcore.api.DrawList.Shape shape : shapes) {
      if (shape instanceof net.force2dev.fysix2.clientcore.api.DrawList.Polyline line
          && line.size() == 2
          && Math.abs(line.x(0) - sx) < 0.01
          && Math.abs(line.y(0) - sy) < 0.01) {
        streak = true;
        assertEquals(sx - 10, line.x(1), 0.01, "10 px back along its way");
        assertEquals(sy, line.y(1), 0.01);
      }
      if (shape instanceof net.force2dev.fysix2.clientcore.api.DrawList.Dot d
          && Math.abs(d.x() - sx) < 0.01
          && Math.abs(d.y() - camera.screenY(cy + 50 / camera.zoom(), 720)) < 0.01) {
        dot = true;
      }
    }
    assertTrue(streak, "the moving grain is a streak");
    assertTrue(dot, "the grain at rest a dot");
  }
}
