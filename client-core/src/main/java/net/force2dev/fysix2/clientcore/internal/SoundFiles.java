package net.force2dev.fysix2.clientcore.internal;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import net.force2dev.fysix2.clientcore.api.Sound;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.MusicDef;
import net.force2dev.fysix2.format.api.SoundDef;

/**
 * Writes the game's sound files from their parameter files: {@code sounds/<id>.json} becomes {@code
 * sounds/<id>.wav}, and {@code music/<piece>.json} the three layers {@code
 * sounds/music-<piece>-<layer>.wav} (FX_R15.11, docs/adr/0101). Run by {@code ./gradlew sounds}.
 */
public final class SoundFiles {

  private static final System.Logger LOG = System.getLogger(SoundFiles.class.getName());

  private SoundFiles() {}

  /**
   * Reads the parameters of a sound from the assets directory: its own file, or for a layer of
   * music its piece's.
   *
   * @param assets the assets directory
   * @param sound the sound
   * @return the parameters
   * @throws IOException when the file cannot be read
   */
  public static SoundDef read(Path assets, Sound sound) throws IOException {
    if (MusicSynth.isMusic(sound)) {
      return MusicSynth.def(music(assets, MusicSynth.piece(sound)), sound);
    }
    String name = "sounds/" + sound.id() + ".json";
    try (InputStream in = Files.newInputStream(assets.resolve(name))) {
      return Formats.readSound(in, name);
    }
  }

  /**
   * Reads the parameters of a piece of music from the assets directory.
   *
   * @param assets the assets directory
   * @param piece the piece's name
   * @return the parameters
   * @throws IOException when the file cannot be read
   */
  public static MusicDef music(Path assets, String piece) throws IOException {
    String name = "music/" + piece + ".json";
    try (InputStream in = Files.newInputStream(assets.resolve(name))) {
      return Formats.readMusic(in, name);
    }
  }

  /**
   * Makes a sound's file from its parameters.
   *
   * @param assets the assets directory, for the parameters
   * @param sound the sound
   * @return the bytes of its WAV file
   * @throws IOException when the parameters cannot be read
   */
  public static byte[] make(Path assets, Sound sound) throws IOException {
    if (MusicSynth.isMusic(sound)) {
      return MusicSynth.wav(music(assets, MusicSynth.piece(sound)), MusicSynth.layer(sound));
    }
    return SoundSynth.wav(read(assets, sound));
  }

  /**
   * Writes every sound file.
   *
   * @param args the assets directory
   * @throws IOException when a file cannot be read or written
   */
  public static void main(String[] args) throws IOException {
    Path assets = Path.of(args[0]);
    for (Sound sound : Sound.values()) {
      Path out = assets.resolve("sounds/" + sound.id() + ".wav");
      Files.write(out, make(assets, sound));
      LOG.log(System.Logger.Level.INFO, "skrev " + out);
    }
  }
}
