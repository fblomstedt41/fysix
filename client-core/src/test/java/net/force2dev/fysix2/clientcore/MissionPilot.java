package net.force2dev.fysix2.clientcore;

/**
 * A scripted pilot of a shipped mission (docs/adr/0073): once a frame it looks at the world through
 * its {@link Flight} and chooses the keys to hold, by rules of the mission's goals and the world,
 * not by a list of key frames.
 */
@FunctionalInterface
interface MissionPilot {

  /**
   * Chooses the keys of the next frame.
   *
   * @param flight the pilot's hands, already looking at the world before the frame
   */
  void fly(Flight flight);
}
