package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.internal.CameraState;
import net.force2dev.fysix2.clientcore.internal.Particles;
import net.force2dev.fysix2.clientcore.internal.SceneBuilder;
import net.force2dev.fysix2.format.api.AtmosphereDef;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** A body's shell of air is shown in the world as a faint shell (FX_R04.30, docs/adr/0086). */
class AtmosphereSceneTest {

  private static final int W = 1280;
  private static final int H = 720;

  /** A level with a planet with air at (2000, 2000) and a moon without at (3000, 2000). */
  private static Simulation world() {
    LevelDef level =
        new LevelDef(
            1,
            "luft",
            6000,
            4000,
            List.of(),
            List.of(
                new BodyDef(
                    "planet",
                    2000,
                    2000,
                    150,
                    60,
                    2,
                    1200,
                    null,
                    0,
                    null,
                    new AtmosphereDef(100, 0.8)),
                new BodyDef("måne", 3000, 2000, 50, 30, 2, 400, null, 0)),
            List.of(),
            List.of(new SpawnDef(2500, 3000, 0)),
            new Point(0, 0),
            false);
    return Simulations.create(level, ClientFixtures.tuning(), 1);
  }

  @Test
  @Krav("FX_R04.30")
  void aBodysAirIsAFaintShellToItsTopDrawnUnderTheBodyAndABodyWithoutHasNone() {
    Simulation sim = world();
    CameraState camera = new CameraState(2500, 2000, 0.5);
    List<DrawList.Shape> shapes =
        SceneBuilder.build(sim.view(), 0, camera, new Particles(10, 1), ClientFixtures.ship(), W, H)
            .shapes();
    List<Integer> air = new ArrayList<>();
    int firstSolid = -1;
    for (int i = 0; i < shapes.size(); i++) {
      if (shapes.get(i) instanceof DrawList.Disc disc) {
        if (disc.colour() == Palette.LIGHT) {
          air.add(i);
          // At the shell's top: 250 e from the centre at half size; around the planet.
          assertEquals(125f, disc.radius(), 1e-3f);
          assertEquals(camera.screenX(2000, W), disc.x(), 1e-3f);
          assertTrue(disc.strength() < 0.3f, "faint: " + disc.strength());
        } else if (disc.colour() == Palette.BACKGROUND && firstSolid < 0) {
          firstSolid = i;
        }
      }
    }
    assertEquals(2, air.size(), "the shell filled and its edge, for the planet only");
    assertTrue(air.get(1) < firstSolid, "under the body, which hides the shell's middle");
  }
}
