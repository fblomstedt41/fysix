package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** A destroyed ship explodes with a shockwave and shrapnel (W4). */
class ExplosionTest {

  /** Shrapnel as it ships: 300 e/s, mass 0.02, damage 4. */
  private static WeaponDef shrapnel() {
    return new WeaponDef(
        FormatVersion.WEAPON, "shrapnel", 300, 1, 0.02, 1, 4, 0.0005, 1.5, 1, 0, 0, 64);
  }

  private static ShipDef ofMass(double mass) {
    ShipDef f = TestWorlds.fighter();
    return new ShipDef(
        f.formatVersion(),
        "m" + mass,
        f.shape(),
        f.radius(),
        mass,
        f.engineForce() * mass / 10,
        f.turnRate(),
        f.hull(),
        f.shield(),
        f.shieldDelay(),
        f.shieldRate(),
        f.energy(),
        f.energyRate(),
        0,
        f.fuelMass(),
        f.weapons());
  }

  /**
   * A ship of a mass thrown into a deadly wall, with a second ship standing by; the events of the
   * step it is destroyed in and the simulation.
   */
  private static Object[] wreck(double mass, double bystanderX) {
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .box("wall", 50_100, 49_000, 50_200, 51_000)
            .spawn(50_000, 50_000, 0)
            .spawn(bystanderX, 50_000, 180)
            .deadlyWalls()
            .build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                TestWorlds.classic(),
                List.of(TestWorlds.cannon(), shrapnel()),
                List.of(new Pilot(ofMass(mass), 0, 3), new Pilot(TestWorlds.fighter(), 1, 3)),
                0L));
    for (int t = 0; t < 120 * 5; t++) {
      List<SimEvent> events =
          TestWorlds.runAll(sim, 1, List.of(TestWorlds.thrust(), PlayerInput.NONE));
      if (events.stream().anyMatch(e -> e instanceof SimEvent.Destroyed d && d.slot() == 0)) {
        return new Object[] {events, sim};
      }
    }
    throw new AssertionError("the ship never reached the wall");
  }

  private static List<SimEvent.Exploded> waves(List<SimEvent> events) {
    List<SimEvent.Exploded> found = new ArrayList<>();
    for (SimEvent event : events) {
      if (event instanceof SimEvent.Exploded exploded) {
        found.add(exploded);
      }
    }
    return found;
  }

  @Test
  @Krav({"FX_R06.07", "FX_R14.01", "FX_R14.05", "FX_R18.19"})
  void aDestroyedShipExplodesWithOneWaveWhoseSizeFollowsItsMass() {
    double[][] cases = {{10, 300, 600}, {60, 1000, 2000}, {600, 4000, 8000}};
    for (double[] c : cases) {
      @SuppressWarnings("unchecked")
      List<SimEvent> events = (List<SimEvent>) wreck(c[0], 60_000)[0];
      List<SimEvent.Exploded> waves = waves(events);
      assertEquals(1, waves.size(), "one wave per explosion, mass " + c[0]);
      assertEquals(c[1], waves.get(0).reach(), "the reach for mass " + c[0]);
      assertEquals(c[2], waves.get(0).impulse(), "the impulse for mass " + c[0]);
      SimEvent.Destroyed destroyed =
          (SimEvent.Destroyed)
              events.stream().filter(e -> e instanceof SimEvent.Destroyed).findFirst().get();
      assertEquals(destroyed.x(), waves.get(0).x(), 1e-9, "where the ship was");
    }
  }

  @Test
  @Krav({"FX_R14.13", "FX_R05.09"})
  void theHeavierTheWreckTheMoreShrapnelUpToTheMost() {
    // One piece per unit of mass (shrapnel.perMass 1), never fewer than 4 or more than 64.
    double[][] cases = {{2, 4}, {10, 10}, {30, 30}, {600, 64}};
    for (double[] c : cases) {
      Simulation sim = (Simulation) wreck(c[0], 60_000)[1];
      int pieces = 0;
      for (int i = 0; i < sim.view().shotCount(); i++) {
        pieces += sim.view().shot(i).weaponId().equals("shrapnel") ? 1 : 0;
      }
      assertEquals((int) c[1], pieces, "pieces for mass " + c[0]);
    }
  }

  @Test
  @Krav({"FX_R06.07", "FX_R05.09", "FX_R01.03"})
  void theExplosionThrowsShrapnelThatHurtsAndPushesWhatItHits() {
    // A fighter of mass 10 explodes: ten pieces of shrapnel, spread all round at 300 e/s.
    Object[] wrecked = wreck(10, 50_000 - 150);
    Simulation sim = (Simulation) wrecked[1];
    List<ShotState> pieces = new ArrayList<>();
    for (int i = 0; i < sim.view().shotCount(); i++) {
      if (sim.view().shot(i).weaponId().equals("shrapnel")) {
        pieces.add(sim.view().shot(i));
      }
    }
    assertEquals(10, pieces.size(), "one piece for each unit of mass");
    assertEquals(0, pieces.get(0).owner(), "the wreck's own");
    // The bystander 150 e behind is hit by a piece, hurt and pushed.
    List<SimEvent> events = new ArrayList<>();
    double before = sim.view().ship(1).velocityX();
    for (int t = 0; t < 120 && sim.view().shotCount() > 0; t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(PlayerInput.NONE, PlayerInput.NONE)));
    }
    assertTrue(
        events.stream()
            .anyMatch(
                e ->
                    e instanceof SimEvent.Damaged d
                        && d.slot() == 1
                        && d.cause() == SimEvent.DamageCause.SHOT
                        && d.by() == 0),
        "hurt by the shrapnel: " + events);
    assertTrue(sim.view().ship(1).velocityX() < before, "pushed away from the wreck");
  }

  @Test
  @Krav({"FX_R05.09", "FX_R06.09"})
  void shrapnelBelongsToTheWreckNotToTheShipThatDestroyedIt() {
    // A shooter destroys a target 300 e away; the target's shrapnel is the target's player's.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 10_000, 0)
            .spawn(10_300, 10_000, 180)
            .build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(TestWorlds.cannon(), shrapnel()),
                List.of(
                    new Pilot(TestWorlds.fighter(), 0, 3), new Pilot(TestWorlds.fighter(), 1, 3)),
                0L));
    PlayerInput fire = new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);
    boolean destroyed = false;
    for (int t = 0; t < 120 * 10 && !destroyed; t++) {
      destroyed =
          TestWorlds.runAll(sim, 1, List.of(fire, PlayerInput.NONE)).stream()
              .anyMatch(e -> e instanceof SimEvent.Destroyed d && d.slot() == 1 && d.by() == 0);
    }
    assertTrue(destroyed, "the shooter destroyed the target");
    int pieces = 0;
    for (int i = 0; i < sim.view().shotCount(); i++) {
      ShotState shot = sim.view().shot(i);
      if (shot.weaponId().equals("shrapnel")) {
        pieces++;
        assertEquals(1, shot.owner(), "the wreck's player, not the shooter");
      }
    }
    assertTrue(pieces > 0, "there was shrapnel");
  }
}
