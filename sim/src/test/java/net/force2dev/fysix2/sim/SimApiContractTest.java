package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class SimApiContractTest {

  @Test
  @Krav("FX_R04.01")
  void simulationRunsAt120StepsPerSecond() {
    assertEquals(120, SimConstants.TICKS_PER_SECOND);
    assertEquals(1.0 / 120.0, SimConstants.TICK_SECONDS);
  }

  @Test
  void playerInputRejectsValuesOutsideTheControlRanges() {
    assertThrows(IllegalArgumentException.class, () -> new PlayerInput(1.01f, 0f, 0, Float.NaN));
    assertThrows(IllegalArgumentException.class, () -> new PlayerInput(-1.01f, 0f, 0, Float.NaN));
    assertThrows(IllegalArgumentException.class, () -> new PlayerInput(0f, 1.01f, 0, Float.NaN));
    assertThrows(IllegalArgumentException.class, () -> new PlayerInput(0f, -0.01f, 0, Float.NaN));
    assertThrows(IllegalArgumentException.class, () -> new PlayerInput(Float.NaN, 0f, 0, 0f));
    assertThrows(
        IllegalArgumentException.class, () -> new PlayerInput(0f, 0f, 0, Float.POSITIVE_INFINITY));
  }

  @Test
  void playerInputReportsHeldButtons() {
    PlayerInput input =
        new PlayerInput(0f, 1f, PlayerInput.BUTTON_FIRE | PlayerInput.BUTTON_TETHER, Float.NaN);
    assertTrue(input.isHeld(PlayerInput.BUTTON_FIRE));
    assertTrue(input.isHeld(PlayerInput.BUTTON_TETHER));
    assertFalse(input.isHeld(PlayerInput.BUTTON_ABILITY));
    assertFalse(PlayerInput.NONE.isHeld(PlayerInput.BUTTON_FIRE));
  }

  @Test
  void tickInputCannotChangeAfterItIsCreated() {
    List<PlayerInput> players = new ArrayList<>(List.of(PlayerInput.NONE));
    List<Command> commands = new ArrayList<>();
    TickInput input = new TickInput(7, players, commands);

    players.add(PlayerInput.NONE);
    commands.add(new Command.SetTuning("ship.radius", 6));

    assertEquals(1, input.players().size());
    assertEquals(0, input.commands().size());
    assertThrows(UnsupportedOperationException.class, () -> input.players().add(PlayerInput.NONE));
    assertThrows(IllegalArgumentException.class, () -> new TickInput(-1, players, commands));
  }

  private static LevelDef dropOnFloor() {
    return TestWorlds.level(2000, 2000)
        .box("floor", 0, 0, 2000, 40)
        .free("stone", 1000, 60, 0, -300, 5)
        .spawn(300, 300, 0)
        .build();
  }

  private static TickInput idle(Simulation sim) {
    return new TickInput(sim.tick(), List.of(PlayerInput.NONE), List.of());
  }

  @Test
  @Krav("FX_R18.19")
  void eventsAreHandedOverWhenTheStepIsComplete() {
    Simulation sim = Simulations.create(dropOnFloor(), TestWorlds.tuning(), 1);
    List<String> seen = new ArrayList<>();
    for (int i = 0; i < 20; i++) {
      long stepNumber = sim.tick();
      sim.step(
          idle(sim),
          event -> {
            // The world is already at the next tick, and the event says in which step it happened.
            assertEquals(stepNumber + 1, sim.tick());
            assertEquals(stepNumber, event.tick());
            seen.add(event.toString());
          });
    }
    assertFalse(seen.isEmpty(), "the stone should have hit the floor");
  }

  @Test
  @Krav("FX_R18.19")
  void aReceiverOfEventsCannotStepTheSimulation() {
    Simulation sim = Simulations.create(dropOnFloor(), TestWorlds.tuning(), 1);
    int[] refused = {0};
    for (int i = 0; i < 20; i++) {
      sim.step(
          idle(sim),
          event -> {
            assertThrows(IllegalStateException.class, () -> sim.step(idle(sim), e -> {}));
            refused[0]++;
          });
    }
    assertTrue(refused[0] > 0);
    assertEquals(20, sim.tick(), "only the twenty outer steps were taken");
  }

  @Test
  @Krav("FX_R18.19")
  void aReceiverThatFailsLeavesTheWorldWholeAndUsable() {
    Simulation failing = Simulations.create(dropOnFloor(), TestWorlds.tuning(), 1);
    Simulation calm = Simulations.create(dropOnFloor(), TestWorlds.tuning(), 1);
    int thrown = 0;
    for (int i = 0; i < 60; i++) {
      calm.step(idle(calm), event -> {});
      try {
        failing.step(
            idle(failing),
            event -> {
              throw new IllegalStateException("the receiver broke");
            });
      } catch (IllegalStateException e) {
        thrown++;
      }
    }
    assertTrue(thrown > 0);
    assertEquals(calm.tick(), failing.tick());
    assertEquals(calm.stateHash(), failing.stateHash(), "the step itself was complete each time");
  }

  @Test
  @Krav({"FX_R05.15", "FX_R18.19"})
  void theViewIsNotTheSimulation() {
    Simulation sim = Simulations.create(dropOnFloor(), TestWorlds.tuning(), 1);
    Object view = sim.view();
    assertFalse(view instanceof Simulation, "a holder of the view must not be able to step");
    assertSame(sim.view(), view, "the same view follows the world");
    sim.step(idle(sim), event -> {});
    assertEquals(1, sim.view().tick());
  }

  @Test
  @Krav("FX_R04.03")
  void theStateSumCoversTuningValuesAndTheSeed() {
    LevelDef level = dropOnFloor();
    Simulation plain = Simulations.create(level, TestWorlds.tuning(), 1);
    Simulation same = Simulations.create(level, TestWorlds.tuning(), 1, 0L);
    Simulation seeded = Simulations.create(level, TestWorlds.tuning(), 1, 7L);
    Simulation tuned =
        Simulations.create(level, TestWorlds.tuning().with("ship.thrustAccel", 201.0), 1);
    assertEquals(plain.stateHash(), same.stateHash());
    assertNotEquals(plain.stateHash(), seeded.stateHash());
    assertNotEquals(plain.stateHash(), tuned.stateHash());
    // A value changed by command is part of the state from that step on, also when nothing has
    // yet moved differently.
    Simulation commanded = Simulations.create(level, TestWorlds.tuning(), 1);
    commanded.step(
        new TickInput(
            0, List.of(PlayerInput.NONE), List.of(new Command.SetTuning("wall.friction", 0.3))),
        event -> {});
    plain.step(idle(plain), event -> {});
    assertNotEquals(plain.stateHash(), commanded.stateHash());
  }

  @Test
  @Krav("FX_R01.07")
  void theSimulationNamesTheTuningValuesItUsesAndRefusesOthers() {
    assertEquals(82, Simulations.tuningNames().size());
    assertTrue(Simulations.tuningNames().contains("ship.thrustAccel"));
    assertEquals(
        Simulations.tuningNames().size(),
        TestWorlds.tuning().values().size(),
        "the test tuning has exactly the simulation's values");
    Simulation sim = Simulations.create(dropOnFloor(), TestWorlds.tuning(), 1);
    for (String name : Simulations.tuningNames()) {
      double value = TestWorlds.tuning().value(name);
      sim.step(
          new TickInput(
              sim.tick(), List.of(PlayerInput.NONE), List.of(new Command.SetTuning(name, value))),
          event -> {});
    }
    IllegalArgumentException unknown =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                sim.step(
                    new TickInput(
                        sim.tick(),
                        List.of(PlayerInput.NONE),
                        List.of(new Command.SetTuning("ship.mass", 100))),
                    event -> {}));
    assertTrue(unknown.getMessage().contains("ship.mass"), unknown.getMessage());
  }

  @Test
  @Krav({"FX_R14.06", "FX_R04.25"})
  void theShareOfAShadedPushAndTheFrictionOfAnImpactAreSharesAndAnObjectHasAnInertia() {
    // W9's part C1 (docs/adr/0104): a share of the push, and a friction, from 0 to 1; an inertia
    // above 0, which an object that turns is divided by.
    for (String share : List.of("wave.shadowShare", "object.friction")) {
      assertEquals("", Simulations.tuningProblem(share, 0));
      assertEquals("", Simulations.tuningProblem(share, 1));
      assertNotEquals("", Simulations.tuningProblem(share, 1.01), share);
      assertNotEquals("", Simulations.tuningProblem(share, -0.1), share);
    }
    assertEquals("", Simulations.tuningProblem("spin.inertia", 0.5));
    assertNotEquals("", Simulations.tuningProblem("spin.inertia", 0), "spin.inertia 0");
    // After the part's reviews (0104, addendum): a grace of 0 or more e, and a most spin above 0.
    assertEquals("", Simulations.tuningProblem("wave.shadowGrace", 0));
    assertNotEquals("", Simulations.tuningProblem("wave.shadowGrace", -1), "a negative grace");
    assertEquals("", Simulations.tuningProblem("spin.most", 25));
    assertNotEquals("", Simulations.tuningProblem("spin.most", 0), "spin.most 0");
  }

  @Test
  @Krav("FX_R04.25")
  void aLooseObjectsStateMadeWithTheConstructorOfBeforeW9HasNotTurned() {
    // The architecture review's N1 (docs/adr/0104, addendum): the constructor of thirteen fields
    // is kept, and gives an angle and a spin of 0.
    var state =
        new net.force2dev.fysix2.sim.api.FreeBodyState(
            "stone",
            1,
            2,
            3,
            4,
            5,
            6,
            0,
            List.of(),
            net.force2dev.fysix2.sim.api.FreeBodyState.Kind.LOOSE,
            false,
            -1,
            0);
    assertEquals(0, state.angle());
    assertEquals(0, state.spin());
  }
}
