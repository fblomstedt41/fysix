package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The shipped classes differ as FX_R03.04 says (docs/adr/0080). */
class ClassValuesTest {

  /** The acceleration of a bare class with a full tank, as the Fighter's 200 is counted. */
  private static double acceleration(ShipDef ship) {
    return ship.engineForce() / ship.totalMass(ship.fuel());
  }

  @Test
  @Krav("FX_R03.04")
  void betweenEveryTwoClassesTheAccelerationOrTheTurnRateDiffersByAQuarter() {
    List<ShipDef> classes = new ArrayList<>();
    for (String id : ClassBalanceTest.CLASSES) {
      classes.add(ClassBalanceTest.ship(id));
    }
    assertEquals(List.of("scout", "fighter", "bomber", "defender"), ClassBalanceTest.CLASSES);
    for (int i = 0; i < classes.size(); i++) {
      for (int j = i + 1; j < classes.size(); j++) {
        ShipDef a = classes.get(i);
        ShipDef b = classes.get(j);
        double accel = differs(acceleration(a), acceleration(b));
        double turn = differs(a.turnRate(), b.turnRate());
        assertTrue(
            accel >= 0.25 || turn >= 0.25,
            a.id() + " and " + b.id() + ": " + accel + " and " + turn);
      }
    }
    // The Fighter is the reference of chapter 21: 200 e/s² and 300 degrees a second.
    assertEquals(200, acceleration(classes.get(1)), 1e-9);
    assertEquals(300, classes.get(1).turnRate());
  }

  /** How much two values differ, as a share of the larger. */
  private static double differs(double a, double b) {
    return StrictMath.abs(a - b) / StrictMath.max(a, b);
  }
}
