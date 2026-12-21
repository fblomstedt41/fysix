package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** Equipment and ammunition weigh, and a landed ship changes its equipment on a pad (W5). */
class EquipmentTest {

  private static final double DT = 1.0 / 120;

  /** A weapon whose every shot takes a round of 0.25. */
  private static final WeaponDef DART =
      new WeaponDef(FormatVersion.WEAPON, "dart", 600, 6, 0.25, 1.5, 0, 0, 3, 1, 0, 1, 12);

  /** The fighter's hull, engine and tank, carrying an afterburner of 2, a brake of 1, 4 darts. */
  private static final ShipDef LADEN = laden();

  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);
  private static final PlayerInput ABILITY =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_ABILITY, Float.NaN);

  private static ShipDef laden() {
    ShipDef f = TestWorlds.fighter();
    Map<String, Double> equipment = new LinkedHashMap<>();
    equipment.put(ShipDef.AFTERBURNER, 2.0);
    equipment.put(ShipDef.BRAKE, 1.0);
    Map<String, Integer> magazines = new LinkedHashMap<>();
    magazines.put("dart", 4);
    return new ShipDef(
        FormatVersion.SHIP,
        "laden",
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
        f.energyRate(),
        f.fuel(),
        f.fuelMass(),
        List.of("dart"),
        equipment,
        magazines);
  }

  private static Simulation match(TestWorlds.Builder level, Pilot... pilots) {
    return Simulations.create(
        new MatchSetup(
            level.build(),
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(DART),
            List.of(pilots),
            0L));
  }

  private static List<SimEvent> run(Simulation sim, int ticks, PlayerInput... inputs) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < ticks; t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(inputs)));
    }
    return events;
  }

  @Test
  @Krav({"FX_R03.06", "FX_R03.02"})
  void aShipAcceleratesByItsEngineOverTheMassOfHullEquipmentAmmunitionAndFuel() {
    Simulation sim =
        match(
            TestWorlds.level(100_000, 100_000).spawn(10_000, 10_000, 0).spawn(10_000, 60_000, 0),
            new Pilot(LADEN, 0, 3, Ability.NONE, List.of(0)),
            new Pilot(LADEN, 1, 3, Ability.AFTERBURNER, List.of(4)));
    // Bare: 10 of hull and 100 × 0.01 of fuel. Laden: 2 more for the afterburner, 4 × 0.25 for
    // darts.
    assertEquals(11, sim.view().status(0).mass(), 1e-12);
    assertEquals(14, sim.view().status(1).mass(), 1e-12);
    assertEquals(2200 / 11.0, sim.view().status(0).acceleration(), 1e-9);
    assertEquals(2200 / 14.0, sim.view().status(1).acceleration(), 1e-9);
    run(sim, 1, TestWorlds.thrust(), TestWorlds.thrust());
    assertEquals(2200 / 11.0 * DT, sim.view().ship(0).velocityX(), 1e-9, "the bare ship");
    assertEquals(2200 / 14.0 * DT, sim.view().ship(1).velocityX(), 1e-9, "the laden ship");
  }

  @Test
  @Krav("FX_R03.06")
  void eachRoundFiredLeavesTheShipLighterAndWithoutRoundsTheWeaponIsSilent() {
    Simulation sim =
        match(
            TestWorlds.level(100_000, 100_000).spawn(10_000, 10_000, 0),
            new Pilot(LADEN, 0, 3, Ability.NONE, List.of(2)));
    List<SimEvent> events = run(sim, 1, FIRE);
    assertEquals(1, events.stream().filter(SimEvent.Fired.class::isInstance).count());
    assertEquals(List.of(1), sim.view().status(0).rounds());
    assertEquals(11.25, sim.view().status(0).mass(), 1e-12, "one round of 0.25 left");
    // The recoil pushes the ship as it is once the round has left.
    assertEquals(-0.25 * 600 / 11.25, sim.view().ship(0).velocityX(), 1e-9);
    events = run(sim, 120, FIRE);
    assertEquals(1, events.stream().filter(SimEvent.Fired.class::isInstance).count(), "one more");
    assertEquals(List.of(0), sim.view().status(0).rounds());
    assertEquals(11, sim.view().status(0).mass(), 1e-12);
    assertEquals(
        0, run(sim, 120, FIRE).stream().filter(SimEvent.Fired.class::isInstance).count(), "empty");
  }

  /**
   * A laden ship carrying 3 darts dropped from 506 e onto a pad in a pull of 40 e/s² downward, nose
   * up, firing its darts away on the way down.
   */
  private static Simulation dropOnto(String... services) {
    Simulation sim =
        match(
            TestWorlds.level(100_000, 100_000)
                .spawn(10_000, 50_506, 90)
                .uniformGravity(0, -40)
                .pad("platta", 10_000, 50_000, 200, -1, services),
            new Pilot(LADEN, 0, 3, Ability.AFTERBURNER, List.of(3)));
    run(sim, 60, FIRE);
    assertEquals(List.of(0), sim.view().status(0).rounds(), "fired away");
    for (int t = 0; t < 120 * 20 && !sim.view().ship(0).landed(); t++) {
      run(sim, 1, PlayerInput.NONE);
    }
    assertTrue(sim.view().ship(0).landed(), "it came to rest on the pad");
    return sim;
  }

  @Test
  @Krav({"FX_R03.07", "FX_R02.12", "FX_R07.03.08"})
  void aShipLandedOnAnEquipmentPadSwapsItsEquipmentAndHasItsRoundsFilled() {
    Simulation sim = dropOnto(PadDef.EQUIPMENT);
    assertEquals(List.of(3), sim.view().status(0).rounds(), "filled to the load chosen, not 4");
    List<Ability> worn = new ArrayList<>();
    for (int press = 0; press < 3; press++) {
      List<SimEvent> events = run(sim, 1, ABILITY);
      run(sim, 1, PlayerInput.NONE);
      SimEvent.EquipmentChanged change =
          (SimEvent.EquipmentChanged)
              events.stream()
                  .filter(SimEvent.EquipmentChanged.class::isInstance)
                  .findFirst()
                  .orElseThrow();
      assertEquals(sim.view().status(0).ability(), change.ability());
      assertFalse(sim.view().status(0).afterburner(), "the press does not fire the ability");
      assertTrue(sim.view().ship(0).landed(), "and the ship stays on the pad");
      worn.add(change.ability());
    }
    assertEquals(List.of(Ability.BRAKE, Ability.NONE, Ability.AFTERBURNER), worn);
    // Held, the button changes the equipment once, not every step.
    assertEquals(
        1,
        run(sim, 30, ABILITY).stream().filter(SimEvent.EquipmentChanged.class::isInstance).count());
  }

  @Test
  @Krav({"FX_R03.07", "FX_R07.03.08"})
  void onAPadWithoutEquipmentTheAbilityFiresAndNothingIsFilled() {
    Simulation sim = dropOnto(PadDef.FUEL);
    assertEquals(List.of(0), sim.view().status(0).rounds(), "a fuel pad has no rounds");
    List<SimEvent> events = run(sim, 1, ABILITY);
    assertTrue(events.stream().noneMatch(SimEvent.EquipmentChanged.class::isInstance));
    assertTrue(sim.view().status(0).afterburner(), "the afterburner burns");
  }

  @Test
  @Krav("FX_R03.07")
  void aShipComesBackWithTheRoundsItsPilotChose() {
    Simulation sim =
        match(
            TestWorlds.level(100_000, 100_000)
                .spawn(10_000, 50_506, 90)
                .uniformGravity(0, -40)
                .wall("golv", 9_000, 49_900, 11_000, 49_900, 11_000, 50_000, 9_000, 50_000)
                .deadlyWalls(),
            new Pilot(LADEN, 0, 3, Ability.NONE, List.of(3)));
    run(sim, 60, FIRE);
    assertEquals(List.of(0), sim.view().status(0).rounds());
    for (int t = 0; t < 120 * 20 && !sim.view().status(0).destroyed(); t++) {
      run(sim, 1, PlayerInput.NONE);
    }
    assertTrue(sim.view().status(0).destroyed(), "crashed into the deadly floor");
    for (int t = 0; t < 120 * 10 && sim.view().status(0).destroyed(); t++) {
      run(sim, 1, PlayerInput.NONE);
    }
    assertFalse(sim.view().status(0).destroyed(), "back");
    assertEquals(List.of(3), sim.view().status(0).rounds());
  }

  @Test
  @Krav("FX_R03.07")
  void aPilotCarriesOnlyWhatItsClassCanCarry() {
    ShipDef bare = TestWorlds.fighter();
    assertThrows(
        IllegalArgumentException.class, () -> new Pilot(LADEN, 0, 3, Ability.NONE, List.of(5)));
    assertThrows(
        IllegalArgumentException.class, () -> new Pilot(LADEN, 0, 3, Ability.NONE, List.of()));
    assertThrows(
        IllegalArgumentException.class, () -> new Pilot(bare, 0, 3, Ability.NONE, List.of(1)));
    assertEquals(List.of(4), new Pilot(LADEN, 0, 3).rounds(), "full magazines unless chosen");
  }

  @Test
  @Krav({"FX_R07.09", "FX_R03.06"})
  void aStartPointIsCheckedForTheEngineWithTheLoadThePilotCarries() {
    // 354 e from the planet the pull is 250 × (300/354)² = 180 e/s²: the bare ship (2200/11 =
    // 200 e/s²) lifts off, the laden one (2200/14 = 157 e/s²) cannot.
    LevelDef level =
        TestWorlds.level(6000, 6000)
            .body("planet", 3000, 3000, 300, 250, 1500)
            .spawn(3354, 3000, 0)
            .build();
    MatchSetup bare =
        new MatchSetup(
            level,
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(DART),
            List.of(new Pilot(LADEN, 0, 3, Ability.NONE, List.of(0))),
            0L);
    assertEquals(List.of(), Simulations.check(bare));
    MatchSetup laden =
        new MatchSetup(
            level,
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(DART),
            List.of(new Pilot(LADEN, 0, 3, Ability.AFTERBURNER, List.of(4))),
            0L);
    List<String> problems = Simulations.check(laden);
    assertEquals(1, problems.size(), problems.toString());
    assertTrue(
        problems.get(0).startsWith("spawns[0]: gravity here is 180 e/s²")
            && problems.get(0).contains("stronger than the ship's engine (157 e/s²)"),
        problems.toString());
  }
}
