package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.FlagStatus;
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
 * The flag rule of Erövra flaggan as the functional specification gives it (FS 3.4.3, FX_R09.07,
 * FX_R09.01.06): a flag is taken at the other team's base and brought to the own; a team scores
 * when it brings the other's flag to its base while its own stands there, and not while its own is
 * away, which must first be brought back; after a score the flags stand at home again. A dropped
 * flag lies in the world as an object until it is taken or returned.
 */
class FlagRuleTest {

  /** The fighter's radius, the flags' and the reach beyond touching. */
  private static final double SHIP = 6;

  private static final double FLAG = 6;

  private static final PlayerInput FORWARD = new PlayerInput(0f, 1f, 0, Float.NaN);

  static FreeBodyState find(Simulation sim, String id) {
    for (int i = 0; i < sim.view().freeBodyCount(); i++) {
      if (sim.view().freeBody(i).id().equals(id)) {
        return sim.view().freeBody(i);
      }
    }
    return null;
  }

  static FlagStatus flag(Simulation sim, String id) {
    for (FlagStatus flag : sim.view().teams().flags()) {
      if (flag.id().equals(id)) {
        return flag;
      }
    }
    throw new AssertionError("no flag " + id);
  }

  private static void step(
      Simulation sim, List<SimEvent> events, List<Command> commands, PlayerInput... inputs) {
    sim.step(new TickInput(sim.tick(), List.of(inputs), commands), events::add);
  }

  /** Two bases on a line in empty space: team 0's large, team 1's small, each with its flag. */
  private static TestWorlds.Builder field() {
    return TestWorlds.level(4000, 2000)
        .modes(LevelDef.MODE_FLAG)
        .base("bas-a", 1000, 1000, 200, 0)
        .flag("flagga-a", 1000, 1000, FLAG, 3, 0)
        .base("bas-b", 1500, 1000, 50, 1)
        .flag("flagga-b", 1500, 1000, FLAG, 3, 1);
  }

  @Test
  @Krav({"FX_R09.07", "FX_R09.01.06", "FX_R09.08"})
  void aTeamScoresOnlyWhenItsOwnFlagStandsAtHomeAndAfterAScoreBothFlagsAreHome() {
    // Ship 0 of team 0 starts touching team 1's flag; ship 1 of team 1 starts touching team 0's.
    // Each takes the other's flag in the first step. A long delay keeps ship 1 away once it is
    // destroyed.
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                field()
                    .spawn(1500 - FLAG - SHIP - 2, 1000, 180, 0)
                    .spawn(1000 + FLAG + SHIP + 2, 1000, 0, 1)
                    .build(),
                MatchSetup.FLAG,
                TestWorlds.modernFor(120),
                TestWorlds.tuningWith(Map.of("respawn.delay", 60.0)),
                0,
                0,
                1));
    List<SimEvent> events = new ArrayList<>();
    double massBefore = sim.view().status(0).mass();
    double accelerationBefore = sim.view().status(0).acceleration();
    step(sim, events, List.of(), PlayerInput.NONE, PlayerInput.NONE);
    assertEquals(FlagStatus.Where.CARRIED, flag(sim, "flagga-b").where());
    assertEquals(0, flag(sim, "flagga-b").carrier());
    assertEquals(1, flag(sim, "flagga-a").carrier());
    assertTrue(
        events.stream()
            .anyMatch(e -> e instanceof SimEvent.ObjectTaken t && t.id().equals("flagga-b")));
    // A carried flag is no loose object; its mass is the carrier's (FX_R09.08).
    assertEquals(null, find(sim, "flagga-b"));
    assertEquals(massBefore + 3, sim.view().status(0).mass(), 1e-9);
    assertTrue(sim.view().status(0).acceleration() < accelerationBefore);
    // Ship 1 is blown up where it took the flag: team 0's flag lies there, inside team 0's base.
    double x1 = sim.view().ship(1).x();
    step(
        sim,
        events,
        List.of(new Command.Explode(x1 - 3, 1000, 20_000, 30)),
        PlayerInput.NONE,
        PlayerInput.NONE);
    assertTrue(sim.view().status(1).destroyed(), "the blast destroys ship 1");
    assertEquals(FlagStatus.Where.DROPPED, flag(sim, "flagga-a").where());
    FreeBodyState dropped = find(sim, "flagga-a");
    assertNotNull(dropped, "a dropped flag lies in the world (FX_R09.07)");
    assertEquals(FreeBodyState.Kind.FLAG, dropped.kind());
    assertFalse(dropped.anchored(), "a dropped flag can be pushed");
    // Ship 0 flies home through its base. While its own flag is not home, bringing the other's
    // there scores nothing; on its way it touches its own flag and so returns it; then it scores.
    long returnedAt = -1;
    long scoredAt = -1;
    for (int t = 0; t < 900 && scoredAt < 0; t++) {
      int from = events.size();
      step(sim, events, List.of(), FORWARD, PlayerInput.NONE);
      boolean inBase =
          StrictMath.hypot(sim.view().ship(0).x() - 1000, sim.view().ship(0).y() - 1000) <= 200;
      for (SimEvent e : events.subList(from, events.size())) {
        if (e instanceof SimEvent.FlagReturned r && r.id().equals("flagga-a")) {
          assertEquals(0, r.slot(), "returned by the team's own ship");
          returnedAt = sim.tick();
        }
        if (e instanceof SimEvent.Scored s) {
          assertEquals(0, s.team());
          assertEquals(SimEvent.Score.CAPTURE, s.how());
          scoredAt = sim.tick();
        }
      }
      if (inBase && returnedAt < 0) {
        assertEquals(0, sim.view().teams().scores().get(0), "no score while the own flag is away");
      }
    }
    assertTrue(returnedAt > 0, "ship 0 touched its own dropped flag and returned it");
    assertTrue(scoredAt > returnedAt, "it scored after its flag was home: " + scoredAt);
    assertEquals(List.of(1, 0), sim.view().teams().scores());
    // After a score, both flags stand at home.
    step(sim, events, List.of(), PlayerInput.NONE, PlayerInput.NONE);
    for (String id : List.of("flagga-a", "flagga-b")) {
      assertEquals(FlagStatus.Where.HOME, flag(sim, id).where(), id);
      assertTrue(find(sim, id).anchored(), id + " stands anchored at home");
    }
    assertEquals(1500, find(sim, "flagga-b").x(), 1e-9);
    assertEquals(massBefore, sim.view().status(0).mass(), 1e-9, "the carrier is light again");
  }

  @Test
  @Krav({"FX_R09.07", "FX_R09.08"})
  void aDroppedFlagDriftsAsAnObjectUntilATeamShipTouchesItAndReturnsIt() {
    // No gravity: the flag dropped by a moving carrier goes on with its velocity, straight to a
    // ship of the flag's own team, which returns it home.
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                field().spawn(1300, 1000, 180, 0).spawn(1000 + FLAG + SHIP + 2, 1000, 0, 1).build(),
                MatchSetup.FLAG,
                TestWorlds.modernFor(120),
                TestWorlds.tuningWith(Map.of("respawn.delay", 60.0)),
                0,
                0,
                1));
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 40; t++) {
      step(sim, events, List.of(), PlayerInput.NONE, FORWARD);
    }
    assertEquals(1, flag(sim, "flagga-a").carrier());
    double speed = sim.view().ship(1).velocityX();
    assertTrue(speed > 20, "ship 1 flies toward ship 0: " + speed);
    double x1 = sim.view().ship(1).x();
    step(
        sim,
        events,
        List.of(new Command.Explode(x1 - 3, 1000, 20_000, 30)),
        PlayerInput.NONE,
        PlayerInput.NONE);
    FreeBodyState dropped = find(sim, "flagga-a");
    assertNotNull(dropped);
    assertTrue(
        dropped.velocityX() > 0.5 * speed,
        "it goes on with its carrier's velocity: " + dropped.velocityX());
    assertTrue(
        events.stream()
            .anyMatch(e -> e instanceof SimEvent.ObjectDropped d && d.id().equals("flagga-a")));
    boolean returned = false;
    for (int t = 0; t < 900 && !returned; t++) {
      int from = events.size();
      step(sim, events, List.of(), PlayerInput.NONE, PlayerInput.NONE);
      for (SimEvent e : events.subList(from, events.size())) {
        returned |= e instanceof SimEvent.FlagReturned r && r.slot() == 0;
      }
      if (!returned) {
        assertEquals(FlagStatus.Where.DROPPED, flag(sim, "flagga-a").where(), "lies until then");
      }
    }
    assertTrue(returned);
    step(sim, events, List.of(), PlayerInput.NONE, PlayerInput.NONE);
    assertEquals(FlagStatus.Where.HOME, flag(sim, "flagga-a").where());
    assertEquals(1000, find(sim, "flagga-a").x(), 1e-9);
    assertEquals(List.of(0, 0), sim.view().teams().scores(), "returning scores nothing");
  }

  @Test
  @Krav("FX_R09.07")
  void aDroppedFlagIsTakenAgainByAnotherShipOfTheTeamThatDroppedIt() {
    // Ships 1 and 2 are team 1's: ship 1 takes team 0's flag and is blown up where it took it;
    // ship 2 flies to the flag where it lies and carries it on. Team 0's ship is far away.
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                field()
                    .spawn(3500, 1000, 0, 0)
                    .spawn(1000 + FLAG + SHIP + 2, 1000, 0, 1)
                    .spawn(1100, 1000, 180, 1)
                    .build(),
                MatchSetup.FLAG,
                TestWorlds.modernFor(120),
                TestWorlds.tuningWith(Map.of("respawn.delay", 60.0)),
                0,
                0,
                1,
                1));
    List<SimEvent> events = new ArrayList<>();
    step(sim, events, List.of(), PlayerInput.NONE, PlayerInput.NONE, PlayerInput.NONE);
    assertEquals(1, flag(sim, "flagga-a").carrier());
    double x1 = sim.view().ship(1).x();
    step(
        sim,
        events,
        List.of(new Command.Explode(x1 - 3, 1000, 20_000, 30)),
        PlayerInput.NONE,
        PlayerInput.NONE,
        PlayerInput.NONE);
    assertTrue(sim.view().status(1).destroyed());
    assertEquals(FlagStatus.Where.DROPPED, flag(sim, "flagga-a").where());
    boolean taken = false;
    for (int t = 0; t < 600 && !taken; t++) {
      int from = events.size();
      step(sim, events, List.of(), PlayerInput.NONE, PlayerInput.NONE, FORWARD);
      for (SimEvent e : events.subList(from, events.size())) {
        taken |= e instanceof SimEvent.ObjectTaken o && o.slot() == 2 && o.id().equals("flagga-a");
      }
    }
    assertTrue(taken, "ship 2 took the dropped flag");
    assertEquals(FlagStatus.Where.CARRIED, flag(sim, "flagga-a").where());
    assertEquals(2, flag(sim, "flagga-a").carrier());
    // It carries it on: the flag is no loose object, and goes where ship 2 goes.
    for (int t = 0; t < 120; t++) {
      step(sim, events, List.of(), PlayerInput.NONE, PlayerInput.NONE, FORWARD);
    }
    assertEquals(2, flag(sim, "flagga-a").carrier());
    assertEquals(null, find(sim, "flagga-a"));
  }

  @Test
  @Krav("FX_R09.08")
  void aDroppedFlagFallsInGravityAndABlastPushesIt() {
    // A pull downward and a floor. Team 0's flag, dropped where its carrier is blown up 1 000 e
    // above the floor, falls to it and lies; then a blast beside it pushes it along the floor.
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                field()
                    .uniformGravity(0, -50)
                    .box("golv", 0, 0, 4000, 40)
                    .spawn(3500, 1000, 0, 0)
                    .spawn(1000 + FLAG + SHIP + 2, 1000, 0, 1)
                    .build(),
                MatchSetup.FLAG,
                TestWorlds.modernFor(120),
                TestWorlds.tuningWith(Map.of("respawn.delay", 60.0)),
                0,
                0,
                1));
    List<SimEvent> events = new ArrayList<>();
    step(sim, events, List.of(), PlayerInput.NONE, PlayerInput.NONE);
    assertEquals(1, flag(sim, "flagga-a").carrier());
    double x1 = sim.view().ship(1).x();
    double y1 = sim.view().ship(1).y();
    step(
        sim,
        events,
        List.of(new Command.Explode(x1 - 3, y1, 20_000, 30)),
        PlayerInput.NONE,
        PlayerInput.NONE);
    FreeBodyState dropped = find(sim, "flagga-a");
    assertNotNull(dropped);
    double y = dropped.y();
    for (int t = 0; t < 3600; t++) {
      step(sim, events, List.of(), PlayerInput.NONE, PlayerInput.NONE);
    }
    FreeBodyState fallen = find(sim, "flagga-a");
    assertTrue(fallen.y() < y - 500, "it fell: from " + y + " to " + fallen.y());
    assertEquals(40 + FLAG, fallen.y(), 1, "it lies on the floor");
    assertEquals(0, StrictMath.hypot(fallen.velocityX(), fallen.velocityY()), 1, "at rest");
    assertEquals(FlagStatus.Where.DROPPED, flag(sim, "flagga-a").where());
    double x = fallen.x();
    step(
        sim,
        events,
        List.of(new Command.Explode(x - 20, fallen.y(), 2000, 100)),
        PlayerInput.NONE,
        PlayerInput.NONE);
    for (int t = 0; t < 60; t++) {
      step(sim, events, List.of(), PlayerInput.NONE, PlayerInput.NONE);
    }
    assertTrue(find(sim, "flagga-a").x() > x + 5, "the blast pushed it");
  }

  @Test
  @Krav({"FX_R09.07", "FX_R07.13"})
  void aDroppedFlagThatLeavesTheFieldIsPutBackAtHome() {
    // A soft edge: what goes beyond it is lost, and a mode's object comes back where it started.
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                field()
                    .edge(LevelDef.EDGE_SOFT)
                    .spawn(3000, 1000, 0, 0)
                    .spawn(1000 + FLAG + SHIP + 2, 1000, 90, 1)
                    .build(),
                MatchSetup.FLAG,
                TestWorlds.modernFor(120),
                TestWorlds.tuningWith(Map.of("respawn.delay", 60.0)),
                0,
                0,
                1));
    List<SimEvent> events = new ArrayList<>();
    // Ship 1 takes team 0's flag and flies up, out of the field.
    for (int t = 0; t < 600 && sim.view().ship(1).y() < 1990; t++) {
      step(sim, events, List.of(), PlayerInput.NONE, FORWARD);
    }
    double y1 = sim.view().ship(1).y();
    step(
        sim,
        events,
        List.of(new Command.Explode(sim.view().ship(1).x(), y1 + 2, 20_000, 200)),
        PlayerInput.NONE,
        PlayerInput.NONE);
    assertEquals(FlagStatus.Where.DROPPED, flag(sim, "flagga-a").where());
    boolean back = false;
    for (int t = 0; t < 600 && !back; t++) {
      int from = events.size();
      step(sim, events, List.of(), PlayerInput.NONE, PlayerInput.NONE);
      for (SimEvent e : events.subList(from, events.size())) {
        back |= e instanceof SimEvent.ObjectReset r && r.id().equals("flagga-a");
      }
    }
    assertTrue(back, "the flag gone beyond the edge is put back");
    assertEquals(FlagStatus.Where.HOME, flag(sim, "flagga-a").where());
    assertEquals(1000, find(sim, "flagga-a").y(), 1e-9);
  }
}
