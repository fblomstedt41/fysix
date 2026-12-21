package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A start point's direction and team (FX_R07.03.16), and where a ship of a team comes back when its
 * own start point is taken (FX_R07.14).
 */
class StartPointTest {

  private static final PlayerInput IDLE = PlayerInput.NONE;

  private static List<SimEvent> step(Simulation sim, List<Command> commands) {
    List<SimEvent> events = new ArrayList<>();
    List<PlayerInput> inputs = new ArrayList<>();
    for (int i = 0; i < sim.view().shipCount(); i++) {
      inputs.add(IDLE);
    }
    sim.step(new TickInput(sim.tick(), inputs, commands), events::add);
    return events;
  }

  /** Steps until a ship comes back, at most ten seconds, and tells where. */
  private static SimEvent.Respawned untilBack(Simulation sim) {
    for (int t = 0; t < 10 * 120; t++) {
      for (SimEvent e : step(sim, List.of())) {
        if (e instanceof SimEvent.Respawned back) {
          return back;
        }
      }
    }
    throw new AssertionError("no ship came back");
  }

  /**
   * Two teams in Strid. Team 0's start points are 0 and 2, team 1's are 1 and 3, so that the start
   * point after team 1's own is one of team 0's, and free.
   */
  private static Simulation twoTeams() {
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .modes(LevelDef.MODE_BATTLE)
            .spawn(3000, 500, 180, 0)
            .spawn(500, 500, 90, 1)
            .spawn(3000, 2500, 180, 0)
            .spawn(500, 2500, 90, 1)
            .build();
    return Simulations.create(
        TestWorlds.teamMatch(
            level, MatchSetup.BATTLE, TestWorlds.modernFor(600), TestWorlds.tuning(), 0, 0, 1));
  }

  /** Blows up team 1's ship at its own start point, and lets the blast pass. */
  private static void destroyTheSecond(Simulation sim) {
    assertEquals(500, sim.view().ship(1).x(), 1e-9, "team 1's ship at its own start point");
    assertEquals(500, sim.view().ship(1).y(), 1e-9);
    step(sim, List.of(new Command.Explode(497, 500, 20_000, 30)));
    assertTrue(sim.view().status(1).destroyed());
    for (int t = 0; t < 60; t++) {
      step(sim, List.of());
    }
  }

  @Test
  @Krav("FX_R07.03.16")
  void aShipStartsAndComesBackFacingItsStartPointsDirection() {
    Simulation sim = twoTeams();
    assertEquals(StrictMath.PI, sim.view().ship(0).heading(), 1e-9, "team 0's points face west");
    assertEquals(StrictMath.PI / 2, sim.view().ship(1).heading(), 1e-9, "team 1's face north");
    // Team 1's ship turns before it is destroyed; it comes back facing its start point's way.
    for (int t = 0; t < 60; t++) {
      sim.step(new TickInput(sim.tick(), List.of(IDLE, TestWorlds.turn(1f)), List.of()), e -> {});
    }
    assertTrue(StrictMath.abs(sim.view().ship(1).heading() - StrictMath.PI / 2) > 0.5, "it turned");
    sim.step(
        new TickInput(
            sim.tick(), List.of(IDLE, IDLE), List.of(new Command.Explode(497, 500, 20_000, 30))),
        e -> {});
    assertTrue(sim.view().status(1).destroyed());
    SimEvent.Respawned back = untilBack(sim);
    assertEquals(1, back.slot());
    assertEquals(1, back.spawn(), "at its own start point");
    assertEquals(StrictMath.PI / 2, sim.view().ship(1).heading(), 1e-9, "facing north again");
  }

  @Test
  @Krav("FX_R07.14")
  void aShipWhoseStartPointIsTakenComesBackAtTheNextFreeOneOfItsOwnTeam() {
    Simulation sim = twoTeams();
    destroyTheSecond(sim);
    // A stone on team 1's own start point. Start point 2, the next one, is free but team 0's.
    step(sim, List.of(new Command.SpawnFreeBody(500, 500, 0, 0, 10, 50)));
    SimEvent.Respawned back = untilBack(sim);
    assertEquals(1, back.slot());
    assertEquals(3, back.spawn(), "team 1's next free start point, not team 0's");
    assertEquals(500, sim.view().ship(1).x(), 1e-9);
    assertEquals(2500, sim.view().ship(1).y(), 1e-9);
  }

  @Test
  @Krav("FX_R07.14")
  void withNoStartPointOfItsTeamFreeAShipClearsItsOwnAndNeverTakesTheOtherTeams() {
    Simulation sim = twoTeams();
    destroyTheSecond(sim);
    // Stones on both of team 1's start points; team 0's second start point stays free.
    step(
        sim,
        List.of(
            new Command.SpawnFreeBody(500, 500, 0, 0, 10, 50),
            new Command.SpawnFreeBody(500, 2500, 0, 0, 10, 50)));
    SimEvent.Respawned back = untilBack(sim);
    assertEquals(1, back.spawn(), "its own start point");
    double gap = Math.hypot(sim.view().freeBody(0).x() - 500, sim.view().freeBody(0).y() - 500);
    assertTrue(gap >= 6 + 10, "the stone there was pushed clear: " + gap);
  }
}
