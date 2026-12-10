package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import java.util.SplittableRandom;
import net.force2dev.fysix2.clientcore.api.Sound;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MusicDef;
import net.force2dev.fysix2.format.api.SoundDef;

/**
 * Makes the layers of a piece of music from its parameters (FX_R15.06, FX_R15.11, docs/adr/0101),
 * and knows which of the game's sounds is which layer of which piece.
 *
 * <p>Each layer is one loop of the piece's length: its voices play their patterns of notes, each
 * note rising from silence, held, and falling to silence. A note that sounds past the end of the
 * loop goes on at its start, so the loop has no seam. The same parameters always give the same
 * samples on every platform: the noise of each voice has a seed of its own, and only {@code
 * StrictMath} is used.
 */
public final class MusicSynth {

  /** The beginning of the id of every layer of music: {@code music-<piece>-<layer>}. */
  private static final String PREFIX = "music-";

  /** How loud a full mix is: below full scale, as the sounds are. */
  private static final double HEADROOM = 0.9;

  private MusicSynth() {}

  /**
   * Tells whether a sound is a layer of music.
   *
   * @param sound the sound
   * @return true for a layer of one of the pieces
   */
  public static boolean isMusic(Sound sound) {
    return sound.id().startsWith(PREFIX);
  }

  /**
   * The piece a layer of music belongs to.
   *
   * @param sound a layer of music
   * @return the piece's name, one of {@link LevelDef#MUSIC}
   */
  public static String piece(Sound sound) {
    String rest = sound.id().substring(PREFIX.length());
    return rest.substring(0, rest.lastIndexOf('-'));
  }

  /**
   * The layer a sound of music is.
   *
   * @param sound a layer of music
   * @return one of {@link MusicDef#LAYERS}
   */
  public static String layer(Sound sound) {
    return sound.id().substring(sound.id().lastIndexOf('-') + 1);
  }

  /**
   * The sound of one layer of a piece.
   *
   * @param piece the piece's name
   * @param layer one of {@link MusicDef#LAYERS}
   * @return the sound, or null when the game has no such piece
   */
  public static Sound sound(String piece, String layer) {
    String id = PREFIX + piece + "-" + layer;
    for (Sound sound : Sound.values()) {
      if (sound.id().equals(id)) {
        return sound;
      }
    }
    return null;
  }

  /**
   * The parameters a layer is played by: music, the most important of all, looping, as long as the
   * piece, and as deep as its deepest note.
   *
   * @param piece the piece
   * @param sound one of its layers
   * @return the parameters
   */
  public static SoundDef def(MusicDef piece, Sound sound) {
    double lowest = lowest(piece, layerOf(piece, layer(sound)));
    return new SoundDef(
        1,
        sound.id(),
        "music",
        10,
        "sine",
        lowest,
        lowest,
        0,
        0,
        0,
        1,
        0,
        piece.seconds(),
        1,
        true);
  }

  /** The lowest tone any note of a layer goes to, in Hz. */
  private static double lowest(MusicDef piece, MusicDef.Layer layer) {
    double lowest = Double.MAX_VALUE;
    for (MusicDef.Voice voice : layer.voices()) {
      for (String token : voice.tokens()) {
        if (isNote(token)) {
          double note = frequency(piece, voice, Integer.parseInt(token));
          lowest = StrictMath.min(lowest, note * StrictMath.min(1, glide(voice.sweep())));
        }
      }
    }
    return lowest;
  }

  private static MusicDef.Layer layerOf(MusicDef piece, String name) {
    for (MusicDef.Layer layer : piece.layers()) {
      if (layer.name().equals(name)) {
        return layer;
      }
    }
    throw new IllegalArgumentException(piece.id() + " has no layer " + name);
  }

  private static boolean isNote(String token) {
    return !token.equals("-") && !token.equals(".");
  }

  private static double frequency(MusicDef piece, MusicDef.Voice voice, int note) {
    return piece.root() * StrictMath.pow(2, (note + 12.0 * voice.octave()) / 12);
  }

  /** The factor of a glide of a number of semitones. */
  private static double glide(double semitones) {
    return StrictMath.pow(2, semitones / 12);
  }

  /**
   * Makes one layer as a WAV file.
   *
   * @param piece the piece
   * @param layer one of {@link MusicDef#LAYERS}
   * @return the bytes of a WAV file of 16 bit mono at {@link SoundSynth#RATE}
   */
  public static byte[] wav(MusicDef piece, String layer) {
    return SoundSynth.wav(samples(piece, layer));
  }

  /**
   * The samples of one layer: exactly one loop.
   *
   * @param piece the piece
   * @param layer one of {@link MusicDef#LAYERS}
   * @return one sample per 1/22 050 s
   */
  public static short[] samples(MusicDef piece, String layer) {
    int count = length(piece);
    double[] mix = new double[count];
    List<MusicDef.Voice> voices = layerOf(piece, layer).voices();
    for (int v = 0; v < voices.size(); v++) {
      play(piece, voices.get(v), (piece.id() + "-" + layer + "-" + v).hashCode(), mix);
    }
    short[] out = new short[count];
    for (int i = 0; i < count; i++) {
      double value = mix[i] * piece.volume() * HEADROOM;
      out[i] = (short) StrictMath.round(StrictMath.max(-1, StrictMath.min(1, value)) * 32_767);
    }
    return out;
  }

  /**
   * The samples of one loop of a piece.
   *
   * @param piece the piece
   * @return the number of samples of each layer
   */
  public static int length(MusicDef piece) {
    return (int) StrictMath.round(piece.seconds() * SoundSynth.RATE);
  }

  /** Adds every note of a voice to the mix, the end of a note past the loop at its start. */
  private static void play(MusicDef piece, MusicDef.Voice voice, long seed, double[] mix) {
    int count = mix.length;
    int total = piece.beats() * piece.steps();
    List<String> tokens = voice.tokens();
    SplittableRandom random = new SplittableRandom(seed);
    double stepSamples = (double) count / total;
    int attack = StrictMath.max(1, (int) StrictMath.round(voice.attack() * SoundSynth.RATE));
    int release = StrictMath.max(1, (int) StrictMath.round(voice.release() * SoundSynth.RATE));
    for (int step = 0; step < total; step++) {
      String token = tokens.get(step % tokens.size());
      if (!isNote(token)) {
        continue;
      }
      int held = 1;
      while (held < tokens.size()
          && (step % tokens.size()) + held < tokens.size()
          && tokens.get((step % tokens.size()) + held).equals("-")) {
        held++;
      }
      int start = (int) StrictMath.round(step * stepSamples);
      int end = (int) StrictMath.round((step + held) * stepSamples);
      double frequency = frequency(piece, voice, Integer.parseInt(token));
      note(voice, frequency, start, end - start, attack, release, stepSamples, random, mix);
    }
  }

  /** One note: up over the attack, held, and down over the release after it ends. */
  private static void note(
      MusicDef.Voice voice,
      double frequency,
      int start,
      int length,
      int attack,
      int release,
      double sweepSamples,
      SplittableRandom random,
      double[] mix) {
    double phase = 0;
    double atEnd = StrictMath.min(1, (double) length / attack);
    for (int j = 0; j < length + release; j++) {
      double glide = j < sweepSamples ? glide(voice.sweep() * (1 - j / sweepSamples)) : 1;
      phase += 2 * StrictMath.PI * frequency * glide / SoundSynth.RATE;
      double turn = phase / (2 * StrictMath.PI);
      double cycle = turn - StrictMath.floor(turn);
      double noise = random.nextDouble() * 2 - 1;
      double tone =
          switch (voice.wave()) {
            case "square" -> cycle < 0.5 ? 1 : -1;
            case "saw" -> 2 * cycle - 1;
            case "triangle" -> 1 - 4 * StrictMath.abs(cycle - 0.5);
            case "noise" -> noise;
            default -> StrictMath.sin(phase);
          };
      double envelope =
          j < length
              ? StrictMath.min(1, (double) j / attack)
              : atEnd * (1 - (double) (j - length) / release);
      double mixed = tone * (1 - voice.noise()) + noise * voice.noise();
      mix[(start + j) % mix.length] += mixed * envelope * voice.volume();
    }
  }
}
