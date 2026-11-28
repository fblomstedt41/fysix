package net.force2dev.fysix2.session.api;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.sim.api.TickInput;

/** Collects the input of every step of a match, to make a {@link Replay} of it. */
public final class Recorder implements Match.InputListener {

  private final ReplayHeader header;
  private final List<TickInput> steps = new ArrayList<>();

  /**
   * Creates a recorder. Attach it with {@link Match#addInputListener} before the first step.
   *
   * @param header what the match is played with
   */
  public Recorder(ReplayHeader header) {
    this.header = header;
  }

  @Override
  public void stepping(TickInput input) {
    steps.add(input);
  }

  /**
   * Finishes the recording.
   *
   * @param endHash the simulation's state checksum now
   * @return the recording so far
   */
  public Replay finish(long endHash) {
    return new Replay(header, steps, endHash);
  }
}
