package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * FX_R03.04 read as the classes are flown (flight-lab judge W8, N5; docs/adr/0090): each class as
 * it starts a match, with a full tank, full magazines and each piece of equipment it may carry, or
 * none, measured in the simulation: the acceleration its status gives, and the turn rate it holds
 * at full turn. {@link ClassValuesTest} holds the bare classes, as ADR 0080 counts them.
 */
class ClassesAsFlownTest {

  /** A class as it starts a match with a piece of equipment: e/s², and degrees a second. */
  private record Flown(String id, Ability kit, double acceleration, double turn) {

    @Override
    public String toString() {
      return String.format(
          Locale.ROOT, "%s with %s: %.1f e/s², %.1f °/s", id, kit, acceleration, turn);
    }
  }

  /** Starts a match of the class with the equipment in an empty field, and flies it a second. */
  private static Flown fly(ShipDef ship, Ability kit) {
    LevelDef level =
        BotWorlds.level(
            List.of(new SpawnDef(10_000, 10_000, 90), new SpawnDef(15_000, 15_000, 90)),
            List.of(),
            List.of(),
            new Point(0, 0));
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                BotWorlds.tuning(),
                BotWorlds.modern(),
                ClassBalanceTest.weapons(),
                List.of(new Pilot(ship, 0, 3, kit), new Pilot(ship, 1, 3)),
                0L));
    double acceleration = sim.view().status(0).acceleration();
    // Full turn for a second: the turn rate ramps up within a tenth of a second and then holds.
    PlayerInput turn = new PlayerInput(1f, 0f, 0, Float.NaN);
    for (int t = 0; t < 120; t++) {
      sim.step(new TickInput(sim.tick(), List.of(turn, PlayerInput.NONE), List.of()), e -> {});
    }
    assertEquals(
        acceleration,
        sim.view().status(0).acceleration(),
        1e-12,
        "turning burns no fuel and fires nothing: the same mass");
    return new Flown(
        ship.id(),
        kit,
        acceleration,
        StrictMath.toDegrees(StrictMath.abs(sim.view().ship(0).turnRate())));
  }

  /** How much two values differ, as a share of the larger. */
  private static double differs(double a, double b) {
    return StrictMath.abs(a - b) / StrictMath.max(a, b);
  }

  @Test
  @Krav("FX_R03.04")
  void asAMatchStartsEveryTwoClassesDifferByAQuarterInAccelerationOrTurnRateWhateverTheyCarry() {
    List<List<Flown>> classes = new ArrayList<>();
    for (String id : ClassBalanceTest.CLASSES) {
      ShipDef ship = ClassBalanceTest.ship(id);
      List<Flown> kits = new ArrayList<>();
      for (Ability kit : Ability.values()) {
        if (kit == Ability.NONE || ship.equipment().containsKey(kit.item())) {
          kits.add(fly(ship, kit));
        }
      }
      assertEquals(Ability.values().length, kits.size(), id + " may carry every piece");
      classes.add(kits);
    }
    List<String> tooAlike = new ArrayList<>();
    for (int i = 0; i < classes.size(); i++) {
      for (int j = i + 1; j < classes.size(); j++) {
        for (Flown a : classes.get(i)) {
          for (Flown b : classes.get(j)) {
            double accel = differs(a.acceleration(), b.acceleration());
            double turn = differs(a.turn(), b.turn());
            if (accel < 0.25 && turn < 0.25) {
              tooAlike.add(
                  String.format(Locale.ROOT, "%s and %s: %.3f and %.3f", a, b, accel, turn));
            }
          }
        }
      }
    }
    assertTrue(tooAlike.isEmpty(), "less than 25 % apart in both:\n" + String.join("\n", tooAlike));
  }
}
