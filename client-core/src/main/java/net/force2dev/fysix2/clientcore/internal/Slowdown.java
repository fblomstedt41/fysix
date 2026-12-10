package net.force2dev.fysix2.clientcore.internal;

/**
 * A short slowdown at a huge explosion, for one player only (FX_R14.18): the match runs at {@code
 * slowdown.pace} of its speed for a moment and comes back to full over {@code slowdown.seconds} of
 * real time. Never with two or more people at the screen, and never with fewer flashes, which turns
 * off every sudden change of the picture (docs/adr/0105).
 *
 * <p>It changes only how many of the simulation's steps a second of real time holds, through the
 * match loop ({@code Match.setSlowdown}); the steps are the same, so the course of the match, and
 * its recording, are the same with it and without it.
 */
public final class Slowdown {

  private final boolean allowed;
  private double since = Double.POSITIVE_INFINITY;

  /**
   * Creates the slowdown of a match.
   *
   * @param people how many people play at the screen
   * @param calm true with fewer flashes
   */
  public Slowdown(int people, boolean calm) {
    this.allowed = people == 1 && !calm;
  }

  /**
   * Tells whether the match may slow down at all.
   *
   * @return true for one player without fewer flashes
   */
  public boolean allowed() {
    return allowed;
  }

  /**
   * An explosion went off: one as large as {@code slowdown.size} or larger slows the match down,
   * from the start again.
   *
   * @param size the explosion's size, 1 for the reference push
   * @param tuning the client's values
   */
  public void explosion(double size, ClientTuning tuning) {
    if (allowed && size >= tuning.slowdownSize() && tuning.slowdownSeconds() > 0) {
      since = 0;
    }
  }

  /**
   * Lets real time pass.
   *
   * @param seconds real time since the previous frame
   */
  public void pass(double seconds) {
    since += Math.max(0, seconds);
  }

  /**
   * The share of its speed the match runs at now: {@code slowdown.pace} just after a huge
   * explosion, coming back to 1 along a curve that starts flat, so that the moment lingers.
   *
   * @param tuning the client's values
   * @return more than 0, at most 1
   */
  public double pace(ClientTuning tuning) {
    double length = tuning.slowdownSeconds();
    if (!(since < length)) {
      return 1;
    }
    double t = since / length;
    double low =
        Math.max(
            net.force2dev.fysix2.session.api.Match.LEAST_SLOWDOWN,
            Math.min(1, tuning.slowdownPace()));
    return low + (1 - low) * t * t;
  }
}
