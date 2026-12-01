package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** How many objects a world holds, and what happens at the limit (W4). */
class CapTest {

  @Test
  @Krav({"FX_R05.16", "FX_R05.01.02"})
  void whenLevelBIsFullTheOldestShotEndsSoANewOneCanBeFired() {
    // A weapon that fires every step, feels no gravity and lives a minute: four ships fill level B.
    WeaponDef spray =
        new WeaponDef(FormatVersion.WEAPON, "spray", 300, 120, 0.01, 1, 0, 0, 60, 0, 0, 0, 4096);
    ShipDef f = TestWorlds.fighter();
    ShipDef sprayer =
        new ShipDef(
            f.formatVersion(),
            "sprayer",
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
            List.of("spray"));
    TestWorlds.Builder builder = TestWorlds.level(100_000, 100_000);
    List<Pilot> pilots = new ArrayList<>();
    List<PlayerInput> fire = new ArrayList<>();
    for (int i = 0; i < 4; i++) {
      builder.spawn(10_000 + i * 20_000, 10_000, 90);
      pilots.add(new Pilot(sprayer, i, 3));
      fire.add(new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN));
    }
    LevelDef level = builder.build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level, TestWorlds.tuning(), TestWorlds.modern(), List.of(spray), pilots, 0L));
    while (sim.view().shotCount() < SimConstants.MAX_SHOTS) {
      TestWorlds.runAll(sim, 1, fire);
    }
    assertTrue(SimConstants.MAX_SHOTS >= 2000, "room for 2000 in level B");
    double oldestBefore = 0;
    for (int s = 0; s < sim.view().shotCount(); s++) {
      oldestBefore = Math.max(oldestBefore, sim.view().shot(s).age());
    }
    List<SimEvent> events = TestWorlds.runAll(sim, 1, fire);
    assertEquals(
        4, events.stream().filter(e -> e instanceof SimEvent.Fired).count(), "not refused");
    assertEquals(SimConstants.MAX_SHOTS, sim.view().shotCount());
    double oldestAfter = 0;
    for (int s = 0; s < sim.view().shotCount(); s++) {
      oldestAfter = Math.max(oldestAfter, sim.view().shot(s).age());
    }
    assertTrue(
        oldestAfter <= oldestBefore + 1e-9,
        "the oldest gave way: " + oldestBefore + " " + oldestAfter);
  }

  @Test
  @Krav("FX_R05.16")
  void whenLevelBIsFullAShotThatDestroysAShipEndsThereAndAllTheWrecksShrapnelFlies() {
    WeaponDef spray =
        new WeaponDef(FormatVersion.WEAPON, "spray", 300, 120, 0.01, 1, 0, 0, 60, 0, 0, 0, 4096);
    WeaponDef killer =
        new WeaponDef(FormatVersion.WEAPON, "killer", 2400, 1, 0.05, 1.5, 1000, 0, 3, 0, 0, 0, 4);
    WeaponDef shrapnel =
        new WeaponDef(
            FormatVersion.WEAPON, "shrapnel", 300, 1, 0.02, 1, 4, 0.0005, 1.5, 1, 0, 0, 64);
    ShipDef f = TestWorlds.fighter();
    ShipDef sprayer = armed(f, "sprayer", "spray");
    ShipDef gunner = armed(f, "gunner", "killer");
    TestWorlds.Builder builder = TestWorlds.level(100_000, 100_000);
    List<Pilot> pilots = new ArrayList<>();
    List<PlayerInput> fill = new ArrayList<>();
    for (int i = 0; i < 4; i++) {
      builder.spawn(10_000 + i * 20_000, 10_000, 90);
      pilots.add(new Pilot(sprayer, i, 3));
      fill.add(new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN));
    }
    // The gunner and its target face each other close, far from the spray: the shot hits in the
    // step after it is fired, while it is still the newest shot of all.
    builder.spawn(90_000, 50_000, 0).spawn(90_040, 50_000, 180);
    pilots.add(new Pilot(gunner, 4, 3));
    pilots.add(new Pilot(f, 5, 3));
    fill.add(PlayerInput.NONE);
    fill.add(PlayerInput.NONE);
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                builder.build(),
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(spray, killer, shrapnel, TestWorlds.cannon()),
                pilots,
                0L));
    while (sim.view().shotCount() < SimConstants.MAX_SHOTS) {
      TestWorlds.runAll(sim, 1, fill);
    }
    // The spray stops (its shots live a minute, so level B stays full) and the gunner fires once:
    // its shot is the newest of all when it hits.
    List<PlayerInput> idle = new ArrayList<>();
    for (int i = 0; i < 6; i++) {
      idle.add(PlayerInput.NONE);
    }
    List<PlayerInput> shoot = new ArrayList<>(idle);
    shoot.set(4, new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN));
    TestWorlds.runAll(sim, 1, shoot);
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0;
        t < 120 && events.stream().noneMatch(SimEvent.Destroyed.class::isInstance);
        t++) {
      events.addAll(TestWorlds.runAll(sim, 1, idle));
    }
    assertTrue(events.stream().anyMatch(SimEvent.Destroyed.class::isInstance), "the target died");
    int killers = 0;
    int pieces = 0;
    for (int s = 0; s < sim.view().shotCount(); s++) {
      String id = sim.view().shot(s).weaponId();
      killers += id.equals("killer") ? 1 : 0;
      pieces += id.equals("shrapnel") ? 1 : 0;
    }
    assertEquals(0, killers, "the shot that hit ended there");
    assertEquals(11, pieces, "one piece per unit of the fighter's mass of 11, all flying");
    assertEquals(SimConstants.MAX_SHOTS, sim.view().shotCount(), "still full");
  }

  @Test
  @Krav("FX_R05.14")
  void aFullLevelBLosesNoShotButByItsLifeOrAHit() {
    // Four sprayers fill level B with shots that live a minute and feel no gravity, flying up into
    // empty space, then stop: for ten seconds nothing ends, so nothing may go.
    WeaponDef spray =
        new WeaponDef(FormatVersion.WEAPON, "spray", 300, 120, 0.01, 1, 0, 0, 60, 0, 0, 0, 4096);
    ShipDef sprayer = armed(TestWorlds.fighter(), "sprayer", "spray");
    TestWorlds.Builder builder = TestWorlds.level(100_000, 100_000);
    List<Pilot> pilots = new ArrayList<>();
    List<PlayerInput> fill = new ArrayList<>();
    List<PlayerInput> idle = new ArrayList<>();
    for (int i = 0; i < 4; i++) {
      builder.spawn(10_000 + i * 20_000, 10_000, 90);
      pilots.add(new Pilot(sprayer, i, 3));
      fill.add(new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN));
      idle.add(PlayerInput.NONE);
    }
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                builder.build(),
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(spray),
                pilots,
                0L));
    while (sim.view().shotCount() < SimConstants.MAX_SHOTS) {
      TestWorlds.runAll(sim, 1, fill);
    }
    for (int t = 0; t < 120 * 10; t++) {
      TestWorlds.runAll(sim, 1, idle);
      assertEquals(SimConstants.MAX_SHOTS, sim.view().shotCount(), "step " + t);
    }
  }

  private static ShipDef armed(ShipDef f, String id, String weapon) {
    return new ShipDef(
        f.formatVersion(),
        id,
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
        List.of(weapon));
  }

  @Test
  @Krav({"FX_R05.16", "FX_R05.01.01"})
  void levelAHoldsTwoHundredShipsAndLooseObjectsAndRefusesAnother() {
    LevelDef level = TestWorlds.level(100_000, 100_000).spawn(1000, 1000, 0).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    // One ship and 199 loose objects make 200.
    for (int i = 0; i < SimConstants.MAX_LEVEL_A - 1; i++) {
      sim.step(
          new TickInput(
              sim.tick(),
              List.of(PlayerInput.NONE),
              List.of(
                  new Command.SpawnFreeBody(
                      5000 + (i % 20) * 100, 5000 + (i / 20) * 100, 0, 0, 5, 1))),
          e -> {});
    }
    assertEquals(SimConstants.MAX_LEVEL_A - 1, sim.view().freeBodyCount());
    assertFalse(sim.view().placementProblem(50_000, 50_000, 5).isEmpty(), "no room");
    IllegalArgumentException refused =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                sim.step(
                    new TickInput(
                        sim.tick(),
                        List.of(PlayerInput.NONE),
                        List.of(new Command.SpawnFreeBody(50_000, 50_000, 0, 0, 5, 1))),
                    e -> {}));
    assertTrue(refused.getMessage().contains("200"), refused.getMessage());
    // A level that would hold more than 200 cannot be played.
    TestWorlds.Builder crowded = TestWorlds.level(100_000, 100_000).spawn(1000, 1000, 0);
    for (int i = 0; i < SimConstants.MAX_LEVEL_A; i++) {
      crowded.free("o" + i, 5000 + (i % 20) * 100, 5000 + (i / 20) * 100, 0, 0, 5, 1);
    }
    assertFalse(Simulations.check(crowded.build(), TestWorlds.tuning(), 1).isEmpty());
  }
}
