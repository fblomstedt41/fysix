package net.force2dev.fysix2.clientcore;

import java.util.List;
import net.force2dev.fysix2.clientcore.internal.AudioDirector;

/** Reaches the director's placing of sounds, which is package-private in its own package. */
final class AudioDirectorProbe {

  private AudioDirectorProbe() {}

  static double pan(double x, double y, List<AudioDirector.Listener> listeners) {
    return AudioDirector.panOf(x, y, listeners);
  }

  static double reach(double x, double y, List<AudioDirector.Listener> listeners) {
    return AudioDirector.reachOf(x, y, listeners, AudioTest.values().hearingFadeViews());
  }
}
