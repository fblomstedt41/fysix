package net.force2dev.fysix2.sim.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import net.force2dev.fysix2.sim.TestWorlds;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * What a loose object lies on, by which its drift is measured and a heap at rest is told
 * (docs/adr/0104, addendum "a heap near a moving moon"; {@link LooseCollisions}).
 */
class WhatAnObjectLiesOnTest {

  /** The world's loose objects, read past its interface: what they lie on is not in the view. */
  private static FreeBodies freeBodiesOf(Simulation sim) throws ReflectiveOperationException {
    Field free = World.class.getDeclaredField("free");
    free.setAccessible(true);
    return (FreeBodies) free.get(sim);
  }

  @Test
  @Krav("FX_R04.25")
  void stonesOnAMoonInOrbitLieOnTheMoonThoughTheTopOneTouchesOnlyStones() throws Exception {
    // Requirements audit round 3, N4: two of the three rules by which an object finds what it
    // lies on had no test: the body it touched, and what the objects it met lie on, down through
    // the heap. No behaviour shows them today. One layer of stones on a moving moon lies still
    // whatever it is judged against, as the contact's own still rules hold; and a heap two or
    // more deep slides on a moving moon (R2-N3), so it is never at rest to be told
    // (docs/adr/0104, addendum). So this reads the rules' result. A moon of radius 200 and
    // surface gravity 80 goes round at 42 e/s. Sixty stones of radius 11 lie round it in a ring,
    // all but touching, so that none can roll off the curve; one more lies on two of them.
    TestWorlds.Builder level =
        TestWorlds.level(20_000, 20_000)
            .spawn(500, 500, 0)
            .orbiting("moon", 200, 80, 4000, 10_000, 10_000, 1000, 2 * Math.PI * 1000 / 42, 0);
    int ring = 60;
    for (int i = 0; i < ring; i++) {
      stone(level, "ring" + i, 212, 2 * Math.PI * i / ring);
    }
    // Above the gap between ring stones 14 and 15, near the top, 22 e from each of their centres.
    double half = 212 * Math.sin(Math.PI / ring);
    stone(
        level,
        "top",
        212 * Math.cos(Math.PI / ring) + Math.sqrt(22 * 22 - half * half) + 1,
        2 * Math.PI * 14.5 / ring);
    Simulation sim = Simulations.create(level.build(), TestWorlds.tuning(), 1);
    TestWorlds.coast(sim, 120 * 10);

    FreeBodies free = freeBodiesOf(sim);
    for (int i = 0; i <= ring; i++) {
      String id = sim.view().freeBody(i).id();
      double out =
          Math.hypot(
              sim.view().freeBody(i).x() - sim.view().body(0).x(),
              sim.view().freeBody(i).y() - sim.view().body(0).y());
      // The moon is body 0. A ring stone touched it and lies on it. The top one, which lies
      // farther out than a stone on the moon could, touched only ring stones, and lies on what
      // they lie on.
      if (i == ring) {
        assertEquals("top", id);
        assertTrue(
            out > 211 + 15, "the top stone, " + out + " e from the moon's centre, is on top");
      }
      assertEquals(0, free.restsOn[i], id + ", " + out + " e from the moon's centre, lies on it");
      double drift = Math.hypot(free.driftX[i], free.driftY[i]);
      assertTrue(
          drift < Mover.REPORT_SPEED,
          id + " drifts " + drift + " e/s against the moon, which goes at 42 e/s");
    }
  }

  /**
   * A stone of radius 11 at a distance {@code d} from the moon's start at (11 000, 10 000), at an
   * angle, moving with the moon, which starts going up at 42 e/s.
   */
  private static void stone(TestWorlds.Builder level, String id, double d, double angle) {
    level.free(
        id, 11_000 + d * Math.cos(angle), 10_000 + d * Math.sin(angle), 0, 42, 11, 11 * 11 / 20.0);
  }
}
