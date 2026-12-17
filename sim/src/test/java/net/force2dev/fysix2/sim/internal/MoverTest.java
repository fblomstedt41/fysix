package net.force2dev.fysix2.sim.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.TestWorlds;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** Moving one circle through a step, and out of what it overlaps at the end (FX_R04.19). */
class MoverTest {

  @Test
  @Krav("FX_R04.19")
  void aCircleWhoseMiddleIsInsideAWallIsLedOutOfItNotDeeperIn() {
    // Nothing the game does should leave a middle inside a wall; if something still does, the
    // push-out must undo it, not drive the circle on to a radius deep, where it would count as
    // only touching the wall and stay (flight lab W5 round 2 and W6, N4).
    LevelDef level =
        TestWorlds.level(4000, 4000).box("vägg", 1000, 1000, 1100, 3000).spawn(500, 500, 0).build();
    Walls walls = new Walls(level.walls(), level.width(), level.height());
    Bodies bodies = new Bodies(level.bodies());
    bodies.update(0);
    Mover mover = new Mover(walls, bodies, new Tuning(TestWorlds.tuning()));
    for (double depth : new double[] {0.5, 3, 5.5}) {
      for (double speed : new double[] {0, 30}) {
        mover.x = 1000 + depth;
        mover.y = 2000;
        mover.vx = speed;
        mover.vy = 0;
        mover.move(6, 0, (body, surface, x, y, nx, ny, impact) -> {});
        String what = depth + " e in, at " + speed + " e/s into the wall";
        assertEquals(994, mover.x, 1e-9, what + ": back out, touching the face");
        assertEquals(2000, mover.y, 1e-9, what);
        assertTrue(mover.vx <= 0, what + ": still going in at " + mover.vx);
      }
    }
  }
}
