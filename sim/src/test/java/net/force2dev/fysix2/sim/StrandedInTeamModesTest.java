package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A ship stranded on an empty tank in a team mode comes back (flight-lab judge W8, H1;
 * docs/adr/0090): none of the shipped team levels has a pad or a pickup, and lives are endless, so
 * a ship that sat landed dry, or drifted dry, would do so to the end of the match. Landed, it comes
 * back after the delay of a destroyed ship, as in a race and the Waves; flying, after
 * `mode.dryTime`.
 */
class StrandedInTeamModesTest {

  private static final PlayerInput UP = new PlayerInput(0f, 1f, 0, Float.NaN);

  /**
   * A floor with a pull down. Ship 0, of team 0, starts at its team's point (1000, 107) in team 1's
   * small base, beside team 1's flag and a crystal, which it takes at once where the mode has them.
   * The first start point, of every team, stands in team 0's base, by its flag: a ship of team 0
   * brought back comes back there, so that what it still carried would score.
   *
   * @param pull the pull down, e/s²
   */
  private static LevelDef level(double pull) {
    return TestWorlds.level(4000, 4000)
        .box("golv", 0, 0, 4000, 100)
        .uniformGravity(0, -pull)
        .fuel(LevelDef.FUEL_PLENTY)
        .modes(
            LevelDef.MODE_BATTLE,
            LevelDef.MODE_FLAG,
            LevelDef.MODE_COLLECT,
            LevelDef.MODE_BALL,
            LevelDef.MODE_HOLD)
        .spawn(3000, 107, 90, SpawnDef.ANY_TEAM)
        .spawn(1000, 107, 90, 0)
        .spawn(2000, 107, 90, 1)
        .base("a", 3000, 200, 200, 0)
        .base("b", 1000, 121, 30, 1)
        .flag("fa", 3000, 350, 6, 3, 0)
        .flag("fb", 1000, 121, 6, 3, 1)
        .crystal("k", 1000, 121, 5, 2)
        .ball("boll", 2500, 300, 12, 40)
        .holdZone("z", 2000, 3500, "", 0, 200)
        .build();
  }

  private static final List<String> MODES =
      List.of(
          MatchSetup.BATTLE, MatchSetup.FLAG, MatchSetup.COLLECT, MatchSetup.BALL, MatchSetup.HOLD);

  /** What ship 0 takes at its start in a mode; none in the modes without flags or crystals. */
  private static String carried(String mode) {
    return switch (mode) {
      case MatchSetup.FLAG -> "fb";
      case MatchSetup.COLLECT -> "k";
      default -> "";
    };
  }

  private static List<SimEvent> run(Simulation sim, int ticks, PlayerInput first) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < ticks; t++) {
      sim.step(new TickInput(sim.tick(), List.of(first, PlayerInput.NONE), List.of()), events::add);
    }
    return events;
  }

  @Test
  @Krav({"FX_R09.01.05", "FX_R09.01.06", "FX_R09.01.07", "FX_R09.01.08", "FX_R09.01.09"})
  void inEveryTeamModeAShipLandedWithAnEmptyTankComesBackAndLeavesWhatItCarriedWhereItSat() {
    for (String mode : MODES) {
      // An engine that burns its tank in a short hop, as in the Waves' test.
      Simulation sim =
          Simulations.create(
              TestWorlds.teamMatch(
                  level(50),
                  mode,
                  TestWorlds.modernFor(120),
                  TestWorlds.tuning().with("fuel.engineRate", 1000),
                  0,
                  0,
                  1));
      assertEquals(1000, sim.view().ship(0).x(), 1e-9, mode + ": at its team's start point");
      List<SimEvent> events = new ArrayList<>(run(sim, 13, UP));
      for (int t = 0; t < 240 && !sim.view().ship(0).landed(); t++) {
        events.addAll(run(sim, 1, PlayerInput.NONE));
      }
      assertTrue(sim.view().ship(0).landed(), mode + ": back on the floor");
      assertEquals(0, sim.view().status(0).fuel(), mode + ": with an empty tank");
      double satX = sim.view().ship(0).x();
      double satY = sim.view().ship(0).y();
      String carried = carried(mode);
      if (!carried.isEmpty()) {
        assertTrue(
            events.stream().anyMatch(e -> e instanceof SimEvent.ObjectTaken o && o.slot() == 0),
            mode + ": it took " + carried);
      }
      events.clear();
      // The delay of a destroyed ship, respawn.delay 2 s, and a step or two.
      events.addAll(run(sim, 120 * 2 + 2, PlayerInput.NONE));
      SimEvent.Respawned back =
          events.stream()
              .filter(e -> e instanceof SimEvent.Respawned r && r.slot() == 0)
              .map(SimEvent.Respawned.class::cast)
              .findFirst()
              .orElseThrow(() -> new AssertionError(mode + ": never came back"));
      assertEquals(0, back.spawn(), mode + ": at the next free start point of its team");
      assertTrue(
          events.stream().noneMatch(SimEvent.Destroyed.class::isInstance),
          mode + ": not destroyed");
      assertTrue(
          sim.view().status(0).fuel() > 0.5 * TestWorlds.fighter().fuel(),
          mode + ": fuelled: " + sim.view().status(0).fuel());
      assertFalse(sim.view().match().over(), mode + ": the match goes on");
      assertTrue(
          events.stream().noneMatch(SimEvent.Scored.class::isInstance),
          mode + ": nothing scored by coming back");
      if (!carried.isEmpty()) {
        SimEvent.ObjectDropped dropped =
            events.stream()
                .filter(e -> e instanceof SimEvent.ObjectDropped d && d.slot() == 0)
                .map(SimEvent.ObjectDropped.class::cast)
                .findFirst()
                .orElseThrow(() -> new AssertionError(mode + ": kept " + carried));
        assertEquals(carried, dropped.id(), mode);
        assertEquals(satX, dropped.x(), 1e-9, mode + ": left where it sat");
        assertEquals(satY, dropped.y(), 1e-9, mode + ": left where it sat");
        FreeBodyState left = null;
        for (int f = 0; f < sim.view().freeBodyCount(); f++) {
          if (sim.view().freeBody(f).id().equals(carried)) {
            left = sim.view().freeBody(f);
          }
        }
        assertTrue(left != null, mode + ": in the world");
        assertEquals(satX, left.x(), 20, mode + ": and lies there");
      }
    }
  }

  @Test
  @Krav({"FX_R09.01.05", "FX_R09.01.06", "FX_R09.01.07", "FX_R09.01.08", "FX_R09.01.09"})
  void inEveryTeamModeAShipDriftingOnAnEmptyTankComesBackAfterTheDryTimeAndLeavesWhatItCarried() {
    // No pull: the ship burns its tank in a short push up and drifts on, never to land. Without
    // the rule it would drift so to the end of the match.
    double dryTime = TestWorlds.tuning().value("mode.dryTime");
    for (String mode : MODES) {
      Simulation sim =
          Simulations.create(
              TestWorlds.teamMatch(
                  level(0),
                  mode,
                  TestWorlds.modernFor(120),
                  TestWorlds.tuning().with("fuel.engineRate", 1000),
                  0,
                  0,
                  1));
      List<SimEvent> events = new ArrayList<>(run(sim, 1, UP));
      int pushed = 1;
      while (sim.view().status(0).fuel() > 0 && pushed < 120) {
        events.addAll(run(sim, 1, UP));
        pushed++;
      }
      assertEquals(0, sim.view().status(0).fuel(), mode + ": an empty tank");
      String carried = carried(mode);
      if (!carried.isEmpty()) {
        assertTrue(
            events.stream().anyMatch(e -> e instanceof SimEvent.ObjectTaken o && o.slot() == 0),
            mode + ": it took " + carried);
      }
      events.clear();
      // Half a second short of the dry time it still drifts.
      int before = (int) StrictMath.round((dryTime - 0.5) * 120);
      events.addAll(run(sim, before, PlayerInput.NONE));
      assertFalse(sim.view().ship(0).landed(), mode + ": never landed");
      assertTrue(sim.view().ship(0).velocityY() > 5, mode + ": drifting up: " + sim.view().ship(0));
      assertTrue(
          events.stream().noneMatch(e -> e instanceof SimEvent.Respawned r && r.slot() == 0),
          mode + ": not back before the dry time");
      double vx = sim.view().ship(0).velocityX();
      double vy = sim.view().ship(0).velocityY();
      events.addAll(run(sim, 120, PlayerInput.NONE));
      SimEvent.Respawned back =
          events.stream()
              .filter(e -> e instanceof SimEvent.Respawned r && r.slot() == 0)
              .map(SimEvent.Respawned.class::cast)
              .findFirst()
              .orElseThrow(() -> new AssertionError(mode + ": never came back"));
      assertEquals(0, back.spawn(), mode + ": at the next free start point of its team");
      assertTrue(
          events.stream().noneMatch(SimEvent.Destroyed.class::isInstance),
          mode + ": not destroyed");
      assertTrue(
          events.stream().noneMatch(SimEvent.Scored.class::isInstance),
          mode + ": nothing scored by coming back");
      if (!carried.isEmpty()) {
        assertTrue(
            events.stream()
                .anyMatch(
                    e ->
                        e instanceof SimEvent.ObjectDropped d
                            && d.slot() == 0
                            && d.id().equals(carried)),
            mode + ": left " + carried + " where it was");
        for (int f = 0; f < sim.view().freeBodyCount(); f++) {
          FreeBodyState left = sim.view().freeBody(f);
          if (left.id().equals(carried)) {
            assertEquals(vx, left.velocityX(), 1e-9, mode + ": drifting on as the ship did");
            assertEquals(vy, left.velocityY(), 1e-9, mode + ": drifting on as the ship did");
          }
        }
      }
    }
  }

  @Test
  void aPadThatFillsTheTankEndsTheCountOfFlyingDry() {
    // The W8 gate's requirements audit, round 2, N6 (docs/adr/0090: "a pad fills the tank and ends
    // the count"). A weak pull and a fuel pad under ship 0's start point. Ship 0 burns its tank in
    // one push up, falls back onto the pad dry after most of mode.dryTime, fills its tank there,
    // and does the same again: each flight is dry for less than mode.dryTime, both together for
    // more. It is never brought back.
    double dryTime = TestWorlds.tuning().value("mode.dryTime");
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .box("golv", 0, 0, 4000, 100)
            .uniformGravity(0, -5)
            .fuel(LevelDef.FUEL_PLENTY)
            .modes(LevelDef.MODE_BATTLE)
            .spawn(1000, 107, 90, 0)
            .spawn(3000, 107, 90, 1)
            .pad("depå", 1000, 100, 60, 0, "fuel")
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                level,
                MatchSetup.BATTLE,
                TestWorlds.modernFor(120),
                TestWorlds.tuning().with("fuel.engineRate", 1000),
                0,
                0,
                1));
    double tank = sim.view().status(0).fuel();
    List<SimEvent> events = new ArrayList<>();
    double dryInAll = 0;
    for (int flight = 0; flight < 2; flight++) {
      int pushed = 0;
      while (sim.view().status(0).fuel() > 0 && pushed < 120) {
        events.addAll(run(sim, 1, UP));
        pushed++;
      }
      assertEquals(0, sim.view().status(0).fuel(), "flight " + flight + ": an empty tank");
      int dry = 0;
      while (sim.view().status(0).fuel() <= 0 && dry < 120 * 30) {
        events.addAll(run(sim, 1, PlayerInput.NONE));
        dry++;
      }
      assertTrue(
          events.stream().noneMatch(e -> e instanceof SimEvent.Respawned r && r.slot() == 0),
          "flight " + flight + ": not brought back, " + (dryInAll + dry / 120.0) + " s dry in all");
      assertTrue(sim.view().ship(0).landed(), "flight " + flight + ": landed on the pad");
      assertTrue(dry < dryTime * 120, "flight " + flight + ": dry for less: " + dry / 120.0);
      dryInAll += dry / 120.0;
      // On the pad until the tank is full again.
      for (int t = 0; t < 120 * 30 && sim.view().status(0).fuel() < tank; t++) {
        events.addAll(run(sim, 1, PlayerInput.NONE));
      }
      assertEquals(tank, sim.view().status(0).fuel(), 1e-9, "flight " + flight + ": filled");
    }
    assertTrue(dryInAll > dryTime, "dry for longer in all: " + dryInAll);
    assertTrue(
        events.stream().noneMatch(e -> e instanceof SimEvent.Respawned r && r.slot() == 0),
        "the pad ended each count: ship 0 was never brought back");
  }
}
