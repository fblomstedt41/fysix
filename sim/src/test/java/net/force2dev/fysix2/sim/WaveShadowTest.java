package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A wave's push is damped behind walls and bodies (FX_R14.06, docs/adr/0104): what a straight line
 * from the wave's centre meets a wall or a body on the way to is pushed by the tuning's share of
 * the push, {@code wave.shadowShare}. A body the wave starts inside does not shade it. What the
 * wave hurts and what it sets off are not damped.
 */
class WaveShadowTest {

  private static final double SHADOW = 0.4;

  private static List<SimEvent> step(Simulation sim, Command... commands) {
    List<SimEvent> events = new ArrayList<>();
    List<PlayerInput> idle = new ArrayList<>();
    for (int i = 0; i < sim.view().shipCount(); i++) {
      idle.add(PlayerInput.NONE);
    }
    sim.step(new TickInput(sim.tick(), idle, List.of(commands)), events::add);
    return events;
  }

  private static List<SimEvent> blast(Simulation sim, double x, double y, double push) {
    List<SimEvent> events = step(sim, new Command.Explode(x, y, push, 1000));
    for (int t = 0; t < 180; t++) {
      events.addAll(step(sim));
    }
    return events;
  }

  private static double speed(Simulation sim, int free) {
    return Math.hypot(sim.view().freeBody(free).velocityX(), sim.view().freeBody(free).velocityY());
  }

  private static TuningSet tuning() {
    return TestWorlds.tuningWith(Map.of("wave.shadowShare", SHADOW));
  }

  @Test
  @Krav("FX_R14.06")
  void anObjectBehindAWallIsPushedByTheShadowsShareOfWhatOneInTheOpenGets() {
    // Two stones 400 e from the centre: one east, behind a thin wall; one north, in the open.
    LevelDef level =
        TestWorlds.level(20_000, 20_000)
            .spawn(2000, 2000, 0)
            .box("screen", 10_190, 9900, 10_210, 10_100)
            .free("behind", 10_400, 10_000, 0, 0, 5, 2)
            .free("open", 10_000, 10_400, 0, 0, 5, 2)
            .build();
    Simulation sim = Simulations.create(level, tuning(), 1);
    blast(sim, 10_000, 10_000, 1000);
    double open = speed(sim, 1);
    // 1000 at the centre, 0.6 of it at 400 e, over a mass of 2: about 300 e/s.
    assertEquals(300, open, 5, "the open one");
    assertEquals(SHADOW * open, speed(sim, 0), 2, "the one behind the wall");
    assertTrue(sim.view().freeBody(0).velocityX() > 0, "still away from the centre");
  }

  @Test
  @Krav("FX_R14.06")
  void aWaveThatBurstsOnAWallsFaceShadesOnlyWhatLiesBehindTheWall() {
    // A wall from x 10 000 to 10 040; a blast on its west face, and a hair inside it. A stone west
    // of it, on the blast's side, and one east of it, behind the wall.
    for (double x : new double[] {10_000, 10_000.5}) {
      LevelDef level =
          TestWorlds.level(20_000, 20_000)
              .spawn(2000, 2000, 0)
              .box("wall", 10_000, 9000, 10_040, 11_000)
              .free("front", 9600, 10_000, 0, 0, 5, 2)
              .free("behind", 10_440, 10_000, 0, 0, 5, 2)
              .build();
      Simulation sim = Simulations.create(level, tuning(), 1);
      blast(sim, x, 10_000, 1000);
      double front = speed(sim, 0);
      assertEquals(1000 * (1 - (x - 9600) / 1000) / 2, front, 2, "on the blast's side, at " + x);
      assertEquals(SHADOW * 1000 * (1 - (10_440 - x) / 1000) / 2, speed(sim, 1), 2, "behind");
    }
  }

  @Test
  @Krav("FX_R14.06")
  void anObjectBehindABodyIsShadedButABodyTheWaveStartsInShadesNothing() {
    // A planet of almost no pull between the centre and a stone south of it; a stone west in the
    // open, at the same distance.
    LevelDef level =
        TestWorlds.level(20_000, 20_000)
            .spawn(2000, 2000, 0)
            .body("planet", 10_000, 9800, 80, 0.001, 120)
            .free("behind", 10_000, 9600, 0, 0, 5, 2)
            .free("open", 9600, 10_000, 0, 0, 5, 2)
            .build();
    Simulation sim = Simulations.create(level, tuning(), 1);
    blast(sim, 10_000, 10_000, 1000);
    assertEquals(SHADOW * speed(sim, 1), speed(sim, 0), 2, "behind the planet");
    // The same wave set off inside the planet: it is not shaded by the body it starts in.
    Simulation inside = Simulations.create(level, tuning(), 1);
    blast(inside, 10_000, 9800, 1000);
    double north = speed(inside, 0);
    double west = speed(inside, 1);
    // 200 e south, and 447 e west-north-west: the push falls with distance alone.
    assertEquals(1000 * (1 - 200.0 / 1000) / 2, north, 4, "out from the planet it starts in");
    assertEquals(1000 * (1 - Math.hypot(400, 200) / 1000) / 2, west, 4);
  }

  @Test
  @Krav("FX_R14.06")
  void aWallShadesTheShipsPushButNotWhatTheWaveHurtsNorWhatItSetsOff() {
    // A ship 100 e east of the centre behind a thin wall, and a container 200 e north of it
    // behind another; then the same without the walls.
    double[] pushed = new double[2];
    double[] hurt = new double[2];
    boolean[] setOff = new boolean[2];
    for (int k = 0; k < 2; k++) {
      TestWorlds.Builder builder =
          TestWorlds.level(20_000, 20_000)
              .spawn(10_100, 10_000, 0)
              .container("tunna", 10_000, 10_200, 6, 3, 5, 400);
      if (k == 0) {
        builder.box("screen", 10_040, 9900, 10_050, 10_100);
        builder.box("cover", 9900, 10_140, 10_100, 10_150);
      }
      Simulation sim =
          Simulations.create(
              new net.force2dev.fysix2.sim.api.MatchSetup(
                  builder.build(),
                  tuning(),
                  TestWorlds.modern(),
                  List.of(TestWorlds.cannon()),
                  List.of(new net.force2dev.fysix2.sim.api.Pilot(TestWorlds.fighter(), 0, 3)),
                  0L));
      List<SimEvent> events = step(sim, new Command.Explode(10_000, 10_000, 1000, 1000));
      for (int t = 0; t < 20; t++) {
        events.addAll(step(sim));
      }
      pushed[k] = sim.view().ship(0).velocityX();
      for (int t = 0; t < 40; t++) {
        events.addAll(step(sim));
      }
      for (SimEvent event : events) {
        if (event instanceof SimEvent.Damaged d && d.cause() == SimEvent.DamageCause.WAVE) {
          hurt[k] += d.shieldLoss() + d.hullLoss();
        }
        setOff[k] |= event instanceof SimEvent.ObjectDestroyed o && o.id().equals("tunna");
      }
    }
    assertEquals(SHADOW * pushed[1], pushed[0], 1, "the ship's push is shaded");
    assertTrue(hurt[1] > 0, "the wave hurts the ship near its centre");
    assertEquals(hurt[1], hurt[0], 1e-9, "the same behind the wall");
    assertTrue(setOff[0] && setOff[1], "the container is set off with the wall and without");
  }

  @Test
  @Krav("FX_R14.06")
  void aMovingMoonShadesFromBothItsFacesAsItStoodWhenTheBlastCame() {
    // The flight-lab review's D2 (docs/adr/0104, addendum): a moon at 120 e/s that moved over a
    // blast's centre stopped shading. A blast 2 e off its leading face and one 2 e off its trailing
    // face: a stone straight through the moon is shaded both times, and a stone on the blast's own
    // side is not.
    double period = 2 * Math.PI * 2000 / 120;
    for (int face : new int[] {1, -1}) {
      // At phase 0 the moon stands at (8 000, 6 000) and moves up: its leading face is above.
      double cy = 6000 + face * 152;
      LevelDef level =
          TestWorlds.level(20_000, 20_000)
              .spawn(2000, 2000, 0)
              .orbiting("moon", 150, 0.001, 160, 6000, 6000, 2000, period, 0)
              .free("through", 8000, cy - face * 452, 0, 0, 5, 2)
              .free("own side", 8000, cy + face * 452, 0, 0, 5, 2)
              .build();
      Simulation sim = Simulations.create(level, tuning(), 1);
      blast(sim, 8000, cy, 1000);
      double open = 1000 * (1 - 452.0 / 1000) / 2;
      String side = face > 0 ? "leading" : "trailing";
      assertEquals(SHADOW * open, speed(sim, 0), 3, "through the moon, from its " + side + " face");
      assertEquals(open, speed(sim, 1), 3, "on the blast's side of its " + side + " face");
    }
  }

  @Test
  @Krav("FX_R14.06")
  void aShotBehindAWallIsPushedByTheShadowsShare() {
    // A shot fired straight up, and a blast 100 e to its left: with a wall between, and without.
    double[] pushed = new double[2];
    for (int k = 0; k < 2; k++) {
      TestWorlds.Builder builder = TestWorlds.level(20_000, 20_000).spawn(10_000, 5000, 90);
      if (k == 0) {
        builder.box("screen", 9940, 4900, 9950, 5600);
      }
      Simulation sim =
          Simulations.create(
              new net.force2dev.fysix2.sim.api.MatchSetup(
                  builder.build(),
                  tuning(),
                  TestWorlds.modern(),
                  List.of(TestWorlds.cannon()),
                  List.of(new net.force2dev.fysix2.sim.api.Pilot(TestWorlds.fighter(), 0, 3)),
                  0L));
      List<PlayerInput> fire = List.of(new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN));
      sim.step(new TickInput(sim.tick(), fire, List.of()), e -> {});
      double x = sim.view().shot(0).x();
      double y = sim.view().shot(0).y();
      step(sim, new Command.Explode(x - 100, y, 1000, 1000));
      for (int t = 0; t < 30; t++) {
        step(sim);
      }
      pushed[k] = sim.view().shot(0).velocityX();
    }
    assertTrue(pushed[1] > 5, "pushed in the open: " + pushed[1]);
    assertEquals(SHADOW * pushed[1], pushed[0], 0.05, "behind the wall");
  }
}
