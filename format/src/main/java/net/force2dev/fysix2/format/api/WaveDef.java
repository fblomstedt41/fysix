package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * One attack of the mode Waves (FX_R09.01.04): the groups of computer ships it sends in. A wave
 * comes once the one before it is beaten, after its pause.
 *
 * @param groups the groups it sends in, by the name the ships of each group carry; a group named
 *     twice comes in twice
 * @param pause seconds between the wave before it being beaten, or the start, and this wave
 */
public record WaveDef(List<String> groups, double pause) {

  /** Copies the list. */
  public WaveDef {
    groups = List.copyOf(groups);
  }
}
