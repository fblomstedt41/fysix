package net.force2dev.fysix2.session;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.TickInput;
import org.junit.jupiter.api.Test;

/**
 * The technical trial of wave W4 (docs/genomforandeplan.md, W4): two simulations, one on each
 * player's machine, that exchange nothing but their players' controls, stay step for step the same
 * as each other and as one simulation fed the same controls. The messages arrive late and out of
 * order over a pretend network; a simulation waits for a step until it has both players' controls.
 * This shows that {@link TickInput}, {@link PlayerInput} and the state sum are enough for the
 * network of wave W10 (docs/waves/W4/natverksprov.md).
 */
class LockstepTrialTest {

  /** A player's controls are sent this many steps before the step they are for. */
  private static final int DELAY = 3;

  /** The longest a message takes, in steps; longer than the delay, so that a side has to wait. */
  private static final int SLOWEST = 6;

  private static final int STEPS = 120 * 60;

  /** Real time stops here if the sides never finish, which would be a deadlock. */
  private static final int LONGEST = STEPS * 2;

  private record Message(long tick, int slot, PlayerInput input, long arrives) {}

  /** What one side has: its simulation, the controls it knows by step, and its sum per step. */
  private static final class Side {
    final Simulation simulation = DuelSessionTest.duel(Ability.NONE);
    final Map<Long, PlayerInput[]> known = new LinkedHashMap<>();
    final List<Message> inbox = new ArrayList<>();
    final List<Long> sums = new ArrayList<>();
    int waits;

    PlayerInput[] at(long tick) {
      return known.computeIfAbsent(tick, t -> new PlayerInput[2]);
    }
  }

  private static PlayerInput hand(SplittableRandom random) {
    return new PlayerInput(
        (float) random.nextDouble(-1, 1),
        random.nextBoolean() ? 1f : 0f,
        random.nextInt(4) == 0 ? PlayerInput.BUTTON_FIRE : 0,
        Float.NaN);
  }

  @Test
  void twoSimulationsThatOnlyExchangeControlsStayTheSameThroughLateAndReorderedMessages() {
    Side[] sides = {new Side(), new Side()};
    SplittableRandom network = new SplittableRandom(9);
    SplittableRandom[] hands = {new SplittableRandom(1), new SplittableRandom(2)};
    Map<Long, PlayerInput[]> agreed = new LinkedHashMap<>();
    for (Side side : sides) {
      for (long t = 0; t < DELAY; t++) {
        side.at(t)[0] = PlayerInput.NONE;
        side.at(t)[1] = PlayerInput.NONE;
      }
    }
    for (long t = 0; t < DELAY; t++) {
      agreed.put(t, new PlayerInput[] {PlayerInput.NONE, PlayerInput.NONE});
    }
    // Real time runs on until both sides have played every step.
    long now = 0;
    for (; sides[0].sums.size() < STEPS || sides[1].sums.size() < STEPS; now++) {
      assertTrue(now < LONGEST, "the sides stopped waiting for each other's controls");
      for (int me = 0; me < 2; me++) {
        Side side = sides[me];
        long tick = now + DELAY;
        if (tick < STEPS) {
          PlayerInput mine = hand(hands[me]);
          side.at(tick)[me] = mine;
          agreed.computeIfAbsent(tick, t -> new PlayerInput[2])[me] = mine;
          long arrives = now + 1 + network.nextInt(SLOWEST);
          sides[1 - me].inbox.add(new Message(tick, me, mine, arrives));
        }
      }
      for (Side side : sides) {
        final long time = now;
        side.inbox.removeIf(
            message -> {
              if (message.arrives() <= time) {
                side.at(message.tick())[message.slot()] = message.input();
                return true;
              }
              return false;
            });
        // Every step whose controls have all come is played; then the side waits for the next.
        while (true) {
          long next = side.simulation.tick();
          PlayerInput[] both = side.known.get(next);
          if (next >= STEPS) {
            break;
          }
          if (both == null || both[0] == null || both[1] == null) {
            side.waits++;
            break;
          }
          side.simulation.step(new TickInput(next, List.of(both[0], both[1]), List.of()), e -> {});
          side.sums.add(side.simulation.stateHash());
          side.known.remove(next);
        }
      }
    }
    Simulation alone = DuelSessionTest.duel(Ability.NONE);
    for (long t = 0; t < STEPS; t++) {
      PlayerInput[] both = agreed.get(t);
      alone.step(new TickInput(t, List.of(both[0], both[1]), List.of()), e -> {});
      long sum = alone.stateHash();
      assertEquals(sum, sides[0].sums.get((int) t), "the first side at step " + t);
      assertEquals(sum, sides[1].sums.get((int) t), "the second side at step " + t);
    }
    assertTrue(sides[0].waits > 0 && sides[1].waits > 0, "late messages made each side wait");
  }
}
