package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimConstants;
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
  @Krav("FX_R12.01")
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
  @Krav("FX_R12.01")
  void playerInputReportsHeldButtons() {
    PlayerInput input =
        new PlayerInput(0f, 1f, PlayerInput.BUTTON_FIRE | PlayerInput.BUTTON_TETHER, Float.NaN);
    assertTrue(input.isHeld(PlayerInput.BUTTON_FIRE));
    assertTrue(input.isHeld(PlayerInput.BUTTON_TETHER));
    assertFalse(input.isHeld(PlayerInput.BUTTON_ABILITY));
    assertFalse(PlayerInput.NONE.isHeld(PlayerInput.BUTTON_FIRE));
  }

  @Test
  @Krav("FX_R18.20")
  void tickInputCannotChangeAfterItIsCreated() {
    List<PlayerInput> players = new ArrayList<>(List.of(PlayerInput.NONE));
    List<Command> commands = new ArrayList<>();
    TickInput input = new TickInput(7, players, commands);

    players.add(PlayerInput.NONE);
    commands.add(new Command() {});

    assertEquals(1, input.players().size());
    assertEquals(0, input.commands().size());
    assertThrows(UnsupportedOperationException.class, () -> input.players().add(PlayerInput.NONE));
    assertThrows(IllegalArgumentException.class, () -> new TickInput(-1, players, commands));
  }
}
