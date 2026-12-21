package net.force2dev.fysix2.sim.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** The time in which a turret's shot meets a ship, under drag. */
class TurretsTest {

  /**
   * Cases where rounding near the root left a gap of about −1e-13 e that Newton's steps, one ulp
   * each, could not close in their rounds, so that the turret found no meeting (flight lab W6,
   * round 2, N2): the ship's place and velocity from the turret, the shot's speed and the drag.
   * They are the first twelve of the review's sweep (seed 20261203), the third and sixth being the
   * two it traced.
   */
  private static final List<double[]> STALLED =
      List.of(
          new double[] {
            761.8858593630063,
            -142.47526671180003,
            1.7014993041947406,
            -7.349314946976027,
            1995.285546026841,
            0.005865498301398617
          },
          new double[] {
            -18.191735273706602,
            12.610723295925608,
            12.290879100943599,
            -5.117395503213,
            723.6422748930711,
            0.5551968170786292
          },
          new double[] {
            -1300.9344039798505,
            969.9908695448963,
            494.8931795272711,
            209.12589339561566,
            1485.3150415769005,
            0.005641073885819528
          },
          new double[] {
            39.5273120752732,
            20.69375132431251,
            14.208472424240178,
            -825.0119151114088,
            1980.2787960982123,
            0.3352632043236203
          },
          new double[] {
            1360.3597784041008,
            -1903.182987929093,
            -32.06455184727837,
            27.166463268209377,
            1264.7639843804657,
            0.0019359360117252376
          },
          new double[] {
            124.38667353491614,
            -103.87353193819992,
            -728.2893701148029,
            -269.6012306377677,
            1538.9246691606616,
            0.06881459928917441
          });

  @Test
  void theMeetingUnderDragIsFoundWhereRoundingLeavesAGapNewtonsStepsCannotClose() {
    List<String> wrong = new java.util.ArrayList<>();
    for (double[] c : STALLED) {
      double found = Turrets.meeting(c[0], c[1], c[2], c[3], c[4], c[5]);
      double reference = bisected(c);
      assertTrue(Double.isFinite(reference), "the case has a meeting");
      if (!(StrictMath.abs(found - reference) <= 1e-9 * reference)) {
        wrong.add(STALLED.indexOf(c) + ": " + found + " for " + reference);
      }
    }
    assertEquals(List.of(), wrong);
  }

  /** The first meeting, by a scan in steps of a millisecond and then halving: infinity for none. */
  private static double bisected(double[] c) {
    double step = 0.001;
    double before = gap(c, 0);
    for (double t = step; t <= 10; t += step) {
      double now = gap(c, t);
      if (before < 0 && now >= 0) {
        double low = t - step;
        double high = t;
        for (int i = 0; i < 80; i++) {
          double middle = (low + high) / 2;
          if (gap(c, middle) >= 0) {
            high = middle;
          } else {
            low = middle;
          }
        }
        return high;
      }
      before = now;
    }
    return Double.POSITIVE_INFINITY;
  }

  /** How far the shot has gone beyond the ship's distance at a time. */
  private static double gap(double[] c, double t) {
    double ax = c[0] + c[2] * t;
    double ay = c[1] + c[3] * t;
    return c[4] * (1 - StrictMath.exp(-c[5] * t)) / c[5] - StrictMath.sqrt(ax * ax + ay * ay);
  }
}
