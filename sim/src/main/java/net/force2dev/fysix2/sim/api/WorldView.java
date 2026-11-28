package net.force2dev.fysix2.sim.api;

/**
 * Read-only view of the simulated world, for rendering, particles, the camera, bots and the editor.
 *
 * <p>Holders of a view can look but never change anything, which is what guarantees that particles
 * and other presentation code cannot affect the outcome of a match (FX_R05.15). Queries are added
 * by the waves that need them; existing queries do not change meaning.
 */
public interface WorldView {

  /**
   * The number of steps the world has taken.
   *
   * @return the tick number of the state this view shows
   */
  long tick();
}
