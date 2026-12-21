package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** Pickups: each gives what it holds, once, to the first ship that touches it (FX_R07.03.11). */
class PickupTest {

  /**
   * The fighter with the cannon and a bomb mount whose magazine holds four, and energy that does
   * not recharge, so that what a pickup gives can be seen.
   */
  private static ShipDef bomber() {
    ShipDef f = TestWorlds.fighter();
    Map<String, Integer> magazines = new LinkedHashMap<>();
    magazines.put("bomb", 4);
    return new ShipDef(
        FormatVersion.SHIP,
        "bomber",
        f.shape(),
        f.radius(),
        f.mass(),
        f.engineForce(),
        f.turnRate(),
        f.hull(),
        f.shield(),
        f.shieldDelay(),
        f.shieldRate(),
        f.energy(),
        0,
        f.fuel(),
        f.fuelMass(),
        List.of("cannon", "bomb"),
        Map.of(),
        magazines);
  }

  /** A pickup at a place, of fuel, energy, rounds of the bomb, and a change of mass and size. */
  private static PickupDef pickup(
      String id, double x, double fuel, double energy, int bombs, double mass, double size) {
    return new PickupDef(id, x, 1000, fuel, energy, bombs > 0 ? "bomb" : "", bombs, mass, size);
  }

  /**
   * A bomber starting at (1000, 1000) facing east, with a full tank on the level's plenty and one
   * bomb of four, and the pickups ahead of it on its line; a second slot far off.
   */
  private static Simulation match(PickupDef... pickups) {
    TestWorlds.Builder level =
        TestWorlds.level(20_000, 4000)
            .fuel(LevelDef.FUEL_PLENTY)
            .spawn(1000, 1000, 0)
            .spawn(10_000, 3000, 0);
    for (PickupDef pickup : pickups) {
      level.pickup(pickup);
    }
    return Simulations.create(
        new MatchSetup(
            level.build(),
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon(), TestWorlds.bomb()),
            List.of(
                new Pilot(bomber(), 0, 3, Ability.NONE, List.of(0, 1)), new Pilot(bomber(), 1, 3)),
            0L));
  }

  private static List<SimEvent> step(Simulation sim, PlayerInput input) {
    List<SimEvent> events = new ArrayList<>();
    sim.step(new TickInput(sim.tick(), List.of(input, PlayerInput.NONE), List.of()), events::add);
    return events;
  }

  private static List<SimEvent.PickedUp> taken(List<SimEvent> events) {
    return events.stream()
        .filter(e -> e instanceof SimEvent.PickedUp)
        .map(e -> (SimEvent.PickedUp) e)
        .toList();
  }

  /**
   * Flies east: full thrust for a second, firing the cannon for the first 70 steps, then coasts.
   * Returns the status before and after each pickup.
   */
  private static Map<String, ShipStatus[]> fly(Simulation sim, int steps, List<SimEvent> events) {
    Map<String, ShipStatus[]> around = new LinkedHashMap<>();
    PlayerInput firing = new PlayerInput(0f, 1f, PlayerInput.BUTTON_FIRE, Float.NaN);
    for (int t = 0; t < steps; t++) {
      ShipStatus before = sim.view().status(0);
      List<SimEvent> now =
          step(sim, t < 70 ? firing : t < 120 ? TestWorlds.thrust() : PlayerInput.NONE);
      events.addAll(now);
      for (SimEvent.PickedUp p : taken(now)) {
        around.put(p.pickup(), new ShipStatus[] {before, sim.view().status(0)});
      }
    }
    return around;
  }

  @Test
  @Krav({"FX_R07.03.11", "FX_R03.15"})
  void fuelEnergyAndRoundsAreGivenUpToWhatTheShipHoldsOnceAndThePickupIsGone() {
    Simulation sim =
        match(
            pickup("bränsle", 1400, 0.5, 0, 0, 1, 1),
            pickup("energi", 1800, 0, 10, 0, 1, 1),
            pickup("bomber", 2200, 0, 0, 2, 1, 1),
            pickup("mer", 2600, 30, 30, 5, 1, 1));
    // Some energy spent first: four shots of the cannon at the start, of 4 each.
    List<SimEvent> events = new ArrayList<>();
    Map<String, ShipStatus[]> around = fly(sim, 120 * 12, events);
    assertEquals(
        List.of("bränsle", "energi", "bomber", "mer"),
        taken(events).stream().map(SimEvent.PickedUp::pickup).toList(),
        "each once, in the order flown through");
    assertTrue(taken(events).stream().allMatch(p -> p.slot() == 0));
    // A second of full thrust burnt a unit of the tank of 100, so there was room for the half.
    ShipStatus[] fuel = around.get("bränsle");
    assertEquals(99.0, fuel[0].fuel(), 1e-9);
    assertEquals(99.5, fuel[1].fuel(), 1e-9);
    // Four shots took 16 of the energy; the pickup gives 10 of it back.
    ShipStatus[] energy = around.get("energi");
    assertEquals(84.0, energy[0].energy(), 1e-9);
    assertEquals(94.0, energy[1].energy(), 1e-9);
    // One bomb of four, and two more.
    assertEquals(List.of(0, 1), around.get("bomber")[0].rounds());
    assertEquals(List.of(0, 3), around.get("bomber")[1].rounds());
    // The last gives more than there is room for: up to the tank, the most energy, the magazine.
    ShipStatus full = around.get("mer")[1];
    assertEquals(100.0, full.fuel());
    assertEquals(100.0, full.energy());
    assertEquals(List.of(0, 4), full.rounds());
    assertEquals(List.of(), sim.view().pickups(), "all gone");
  }

  @Test
  @Krav("FX_R07.03.11")
  void aPickupIsTakenByTheFirstShipToTouchItAndByNoOtherAfter() {
    Simulation sim = match(pickup("tank", 1300, 20, 0, 0, 1, 1));
    assertEquals(1, sim.view().pickups().size());
    List<SimEvent> events = new ArrayList<>();
    fly(sim, 120 * 4, events);
    assertEquals(1, taken(events).size());
    assertEquals(List.of(), sim.view().pickups());
    // Flying back through the same place gives nothing more.
    double fuel = sim.view().status(0).fuel();
    List<SimEvent> back = new ArrayList<>();
    for (int t = 0; t < 120 * 2; t++) {
      back.addAll(step(sim, PlayerInput.NONE));
    }
    assertEquals(List.of(), taken(back));
    assertEquals(fuel, sim.view().status(0).fuel(), "coasting burns nothing, and nothing is given");
  }

  @Test
  @Krav({"FX_R07.03.11", "FX_R03.10"})
  void aChangeOfMassAndSizeLastsItsTimeAndThenTheShipIsAsItWas() {
    Simulation sim = match(pickup("tung", 1300, 0, 0, 0, 2, 1.5));
    List<SimEvent> events = new ArrayList<>();
    Map<String, ShipStatus[]> around = fly(sim, 120 * 3, events);
    ShipStatus before = around.get("tung")[0];
    ShipStatus after = around.get("tung")[1];
    assertEquals(2.0, after.massChange());
    assertEquals(1.5, after.sizeChange());
    assertEquals(2 * before.mass(), after.mass(), 1e-9, "twice as heavy");
    assertEquals(before.acceleration() / 2, after.acceleration(), 1e-9, "half the push");
    assertEquals(9.0, sim.view().ship(0).radius(), "half again as large");
    assertEquals(10.0, after.changeLeft(), 1e-9, "for the ten seconds of the tuning value");
    // Ten seconds after it was taken, all is as it was.
    long at = taken(events).get(0).tick();
    while (sim.tick() <= at + 1200) {
      step(sim, PlayerInput.NONE);
    }
    ShipStatus later = sim.view().status(0);
    assertEquals(1.0, later.massChange());
    assertEquals(1.0, later.sizeChange());
    assertEquals(0.0, later.changeLeft());
    assertEquals(6.0, sim.view().ship(0).radius());
    assertEquals(before.mass(), later.mass(), 1e-9);
  }

  @Test
  @Krav("FX_R07.03.11")
  void roundsOfAWeaponTheShipDoesNotCarryAreNotGivenButTheRestIs() {
    // The fighter carries only the cannon: the bomb's rounds are nothing to it, the fuel is not.
    TestWorlds.Builder level =
        TestWorlds.level(20_000, 4000)
            .fuel(LevelDef.FUEL_PLENTY)
            .pickup(pickup("blandat", 1300, 1, 0, 3, 1, 1))
            .spawn(1000, 1000, 0)
            .spawn(10_000, 3000, 0);
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                level.build(), TestWorlds.modern(), TestWorlds.fighter(), TestWorlds.fighter()));
    List<SimEvent> events = new ArrayList<>();
    Map<String, ShipStatus[]> around = fly(sim, 120 * 3, events);
    ShipStatus[] mixed = around.get("blandat");
    assertEquals(mixed[0].rounds(), mixed[1].rounds());
    assertEquals(mixed[0].fuel() + 1, mixed[1].fuel(), 1e-12);
  }

  @Test
  @Krav({"FX_R07.03.11", "FX_R03.10"})
  void aShipMadeLighterAndSmallerPushesHarderAndIsHitAsSmaller() {
    Simulation sim = match(pickup("lätt", 1300, 0, 0, 0, 0.5, 0.75));
    List<SimEvent> events = new ArrayList<>();
    Map<String, ShipStatus[]> around = fly(sim, 120 * 3, events);
    ShipStatus before = around.get("lätt")[0];
    ShipStatus after = around.get("lätt")[1];
    assertEquals(before.mass() / 2, after.mass(), 1e-9, "half as heavy");
    assertEquals(2 * before.acceleration(), after.acceleration(), 1e-9, "twice the push");
    assertEquals(4.5, sim.view().ship(0).radius(), "three quarters as large");
  }

  @Test
  @Krav({"FX_R07.03.11", "FX_R03.10"})
  void aShipGrowsOnlyWhereItsLargerCircleFits() {
    // A corridor 20 e high: the fighter's 6 fits, twice that does not. The pickup lies in it.
    TestWorlds.Builder level =
        TestWorlds.level(20_000, 4000)
            .fuel(LevelDef.FUEL_PLENTY)
            .box("tak", 1100, 1010, 1600, 1100)
            .box("golv", 1100, 900, 1600, 990)
            .pickup(pickup("stor", 1300, 0, 0, 0, 1, 2))
            .spawn(1000, 1000, 0)
            .spawn(10_000, 3000, 0);
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level.build(),
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(TestWorlds.cannon(), TestWorlds.bomb()),
                List.of(
                    new Pilot(bomber(), 0, 3, Ability.NONE, List.of(0, 1)),
                    new Pilot(bomber(), 1, 3)),
                0L));
    List<SimEvent> events = new ArrayList<>();
    double widest = 0;
    boolean grown = false;
    for (int t = 0; t < 120 * 5 && !grown; t++) {
      events.addAll(step(sim, t < 120 ? TestWorlds.thrust() : PlayerInput.NONE));
      double x = sim.view().ship(0).x();
      double radius = sim.view().ship(0).radius();
      if (x > 1100 && x < 1600) {
        widest = Math.max(widest, radius);
      }
      grown = radius == 12;
      if (grown) {
        // The walls' nearest corner is at the corridor's end, 10 e above or below its middle.
        double y = sim.view().ship(0).y();
        double corner = Math.hypot(x - 1600, Math.min(1010 - y, y - 990));
        assertTrue(x > 1600 && corner >= 12, "it grew only once its circle fitted: at " + x);
      }
    }
    assertEquals(1, taken(events).size(), "taken in the corridor");
    assertEquals(6.0, widest, "not grown in the corridor");
    assertTrue(grown, "grown once out of it");
  }
}
