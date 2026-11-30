package net.force2dev.fysix2.client.gdx.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Disposable;
import java.util.EnumMap;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.AudioPort;
import net.force2dev.fysix2.clientcore.api.Sound;

/**
 * The game's sounds through libGDX. Every sound file is loaded once, when this is made, so nothing
 * is loaded while the game runs (FX_R15.08); the files lie under {@code sounds/} and can be
 * replaced (FX_R15.10). The program sets up 48 sources, more than the 32 voices the game uses.
 */
public final class GdxAudio implements AudioPort, Disposable {

  private final Map<Sound, com.badlogic.gdx.audio.Sound> sounds = new EnumMap<>(Sound.class);
  private long started;

  /** Loads every sound. */
  public GdxAudio() {
    for (Sound sound : Sound.values()) {
      sounds.put(sound, Gdx.audio.newSound(Gdx.files.internal("sounds/" + sound.id() + ".wav")));
    }
  }

  @Override
  public long play(Sound sound, float volume, float pitch, float pan, boolean loop) {
    com.badlogic.gdx.audio.Sound s = sounds.get(sound);
    long voice = loop ? s.loop(volume, pitch, pan) : s.play(volume, pitch, pan);
    if (voice >= 0) {
      started++;
    }
    return voice;
  }

  /**
   * How many sounds libGDX has started so far, for the smoke test of the window.
   *
   * @return the number
   */
  public long started() {
    return started;
  }

  @Override
  public void change(Sound sound, long voice, float volume, float pitch, float pan) {
    com.badlogic.gdx.audio.Sound s = sounds.get(sound);
    s.setPitch(voice, pitch);
    s.setPan(voice, pan, volume);
  }

  @Override
  public void stop(Sound sound, long voice) {
    sounds.get(sound).stop(voice);
  }

  @Override
  public void dispose() {
    for (com.badlogic.gdx.audio.Sound sound : sounds.values()) {
      sound.dispose();
    }
  }
}
