package net.force2dev.fysix2.session;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.session.api.InputSource;
import net.force2dev.fysix2.session.api.Match;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class MatchTest {

  /** Thrust for the first second, then turn left: the same for everyone, by tick. */
  private static final InputSource SCRIPT =
      (tick, view) ->
          tick < 120
              ? new PlayerInput(0f, 1f, 0, Float.NaN)
              : new PlayerInput(-1f, 0.5f, 0, Float.NaN);

  private static Match match() {
    return new Match(Fixtures.simulation(), List.of(SCRIPT));
  }

  /** Lets three seconds of real time pass in frames of the given length. */
  private static Match playThreeSeconds(double frameSeconds) {
    Match match = match();
    int frames = (int) Math.round(3.0 / frameSeconds);
    for (int i = 0; i < frames; i++) {
      match.advance(frameSeconds, event -> {});
    }
    return match;
  }

  @Test
  @Krav("FX_R04.01")
  void oneSecondOfRealTimeIs120StepsWhateverTheFrameRate() {
    for (double frame : new double[] {1.0 / 30, 1.0 / 60, 1.0 / 144, 1.0 / 240}) {
      Match match = match();
      int frames = (int) Math.round(1.0 / frame);
      for (int i = 0; i < frames; i++) {
        match.advance(frame, event -> {});
      }
      assertTrue(
          Math.abs(match.tick() - 120) <= 1, "frame " + frame + " gave " + match.tick() + " steps");
    }
  }

  @Test
  @Krav({"FX_R04.01", "FX_R04.03"})
  void theCourseOfTheGameDoesNotDependOnTheFrameRate() {
    Match slow = playThreeSeconds(1.0 / 30);
    Match fast = playThreeSeconds(1.0 / 240);
    // Rounding of the frame lengths may leave the two a step apart; bring them level.
    while (slow.tick() < fast.tick()) {
      slow.step(event -> {});
    }
    while (fast.tick() < slow.tick()) {
      fast.step(event -> {});
    }
    assertEquals(slow.stateHash(), fast.stateHash());
  }

  @Test
  @Krav("FX_R04.01")
  void atMostEightStepsAreTakenPerFrameAndTheBacklogIsDropped() {
    Match match = match();
    assertEquals(8, match.advance(2.0, event -> {}));
    assertEquals(8, match.tick());
    // The two seconds are gone: the next normal frame takes a normal number of steps.
    assertEquals(2, match.advance(1.0 / 60, event -> {}));
  }

  @Test
  @Krav("FX_R04.01")
  void alphaTellsHowFarIntoTheNextStepRealTimeHasCome() {
    Match match = match();
    match.advance(1.5 / 120, event -> {});
    assertEquals(1, match.tick());
    assertEquals(0.5, match.alpha(), 1e-9);
    match.advance(-5, event -> {});
    assertEquals(0.5, match.alpha(), 1e-9, "negative time counts as none");
  }

  @Test
  @Krav("FX_R19.03")
  void controlsReachTheSimulationInTheVeryNextStep() {
    boolean[] thrusting = {false};
    Match match =
        new Match(
            Fixtures.simulation(),
            List.of(
                (tick, view) ->
                    thrusting[0] ? new PlayerInput(0f, 1f, 0, Float.NaN) : PlayerInput.NONE));
    match.step(event -> {});
    double before = match.view().ship(0).velocityX();
    thrusting[0] = true;
    match.step(event -> {});
    assertEquals(
        200.0 / 120.0,
        match.view().ship(0).velocityX() - before,
        0.05,
        "the step after the key went down already has the thrust");
  }

  @Test
  @Krav("FX_R18.20")
  void aSubmittedCommandGoesIntoTheNextStepOnly() {
    Match match = match();
    int[] commandsSeen = {0};
    match.addInputListener(input -> commandsSeen[0] += input.commands().size());
    match.submit(new Command.SetTuning("ship.thrustAccel", 400));
    match.step(event -> {});
    match.step(event -> {});
    assertEquals(1, commandsSeen[0]);
    assertEquals((400.0 + 400.0) / 120.0, match.view().ship(0).velocityX(), 0.2);
  }

  @Test
  void aMatchNeedsOneInputSourcePerPlayerSlot() {
    assertThrows(IllegalArgumentException.class, () -> new Match(Fixtures.simulation(), List.of()));
  }

  @Test
  void aTimeThatIsNotANumberIsRefusedAndTheMatchGoesOn() {
    Match match = match();
    assertThrows(IllegalArgumentException.class, () -> match.advance(Double.NaN, event -> {}));
    assertThrows(
        IllegalArgumentException.class, () -> match.advance(Double.POSITIVE_INFINITY, event -> {}));
    assertEquals(2, match.advance(2.0 / 120 + 1e-9, event -> {}));
  }
}
