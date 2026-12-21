package net.force2dev.fysix2.clientcore.api;

/**
 * Plays, changes and stops sounds; the window program's sound system behind it. Every sound is
 * loaded when the port is made, so nothing is loaded or made while the game runs (FX_R15.08).
 *
 * <p>A port may throw when the sound system fails; the game logs it and goes on (FX_R15.09).
 */
public interface AudioPort {

  /** A port that plays nothing. */
  AudioPort SILENT =
      new AudioPort() {
        @Override
        public long play(Sound sound, float volume, float pitch, float pan, boolean loop) {
          return -1;
        }

        @Override
        public void change(Sound sound, long voice, float volume, float pitch, float pan) {}

        @Override
        public void stop(Sound sound, long voice) {}
      };

  /**
   * Starts a sound.
   *
   * @param sound the sound
   * @param volume 0 to 1
   * @param pitch 0.5 to 2; 1 is the sound as it is
   * @param pan -1 left to 1 right
   * @param loop true to play it until stopped
   * @return the voice it plays in, or -1 when it could not be started
   */
  long play(Sound sound, float volume, float pitch, float pan, boolean loop);

  /**
   * Changes a sound that is playing.
   *
   * @param sound the sound
   * @param voice the voice {@link #play} gave
   * @param volume 0 to 1
   * @param pitch 0.5 to 2
   * @param pan -1 to 1
   */
  void change(Sound sound, long voice, float volume, float pitch, float pan);

  /**
   * Stops a sound that is playing.
   *
   * @param sound the sound
   * @param voice the voice {@link #play} gave
   */
  void stop(Sound sound, long voice);
}
