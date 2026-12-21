package net.force2dev.fysix2.clientcore.internal;

import java.io.ByteArrayOutputStream;
import java.util.SplittableRandom;
import net.force2dev.fysix2.format.api.SoundDef;

/**
 * Makes a sound from its parameters (FX_R15.11): a tone of the given wave sweeping from one
 * frequency to another, mixed with noise, shaped by an envelope. The result is a WAV file of 16 bit
 * mono at 22 050 samples per second. The same parameters always give the same bytes, on every
 * platform: the noise has a seed of its own, and only {@code StrictMath} is used.
 */
public final class SoundSynth {

  /** Samples per second. */
  public static final int RATE = 22_050;

  private SoundSynth() {}

  /**
   * Makes the sound.
   *
   * @param sound the parameters
   * @return the bytes of a WAV file
   */
  public static byte[] wav(SoundDef sound) {
    return wav(samples(sound));
  }

  /**
   * Writes samples as a WAV file of 16 bit mono at {@link #RATE} samples per second.
   *
   * @param samples the samples
   * @return the bytes of the file
   */
  public static byte[] wav(short[] samples) {
    ByteArrayOutputStream out = new ByteArrayOutputStream(44 + samples.length * 2);
    int data = samples.length * 2;
    out.writeBytes(new byte[] {'R', 'I', 'F', 'F'});
    int32(out, 36 + data);
    out.writeBytes(new byte[] {'W', 'A', 'V', 'E', 'f', 'm', 't', ' '});
    int32(out, 16);
    int16(out, 1);
    int16(out, 1);
    int32(out, RATE);
    int32(out, RATE * 2);
    int16(out, 2);
    int16(out, 16);
    out.writeBytes(new byte[] {'d', 'a', 't', 'a'});
    int32(out, data);
    for (short sample : samples) {
      int16(out, sample);
    }
    return out.toByteArray();
  }

  private static void int32(ByteArrayOutputStream out, int value) {
    out.write(value & 0xff);
    out.write((value >>> 8) & 0xff);
    out.write((value >>> 16) & 0xff);
    out.write((value >>> 24) & 0xff);
  }

  private static void int16(ByteArrayOutputStream out, int value) {
    out.write(value & 0xff);
    out.write((value >>> 8) & 0xff);
  }

  /**
   * The samples of the sound.
   *
   * @param sound the parameters
   * @return one sample per 1/22 050 s
   */
  public static short[] samples(SoundDef sound) {
    int count = (int) StrictMath.round(sound.duration() * RATE);
    short[] out = new short[count];
    SplittableRandom random = new SplittableRandom(sound.id().hashCode());
    double phase = 0;
    for (int i = 0; i < count; i++) {
      double t = (double) i / RATE;
      double share = t / sound.duration();
      double frequency = sound.frequency() + (sound.frequencyEnd() - sound.frequency()) * share;
      phase += 2 * StrictMath.PI * frequency / RATE;
      double turn = phase / (2 * StrictMath.PI);
      double noise = random.nextDouble() * 2 - 1;
      double tone =
          switch (sound.wave()) {
            case "square" -> StrictMath.sin(phase) >= 0 ? 1 : -1;
            case "saw" -> 2 * (turn - StrictMath.floor(turn)) - 1;
            case "noise" -> noise;
            default -> StrictMath.sin(phase);
          };
      double mixed = tone * (1 - sound.noise()) + noise * sound.noise();
      double value = mixed * envelope(sound, t) * sound.volume() * 0.9;
      out[i] = (short) StrictMath.round(StrictMath.max(-1, StrictMath.min(1, value)) * 32_767);
    }
    return out;
  }

  /** The envelope: up during the attack, down to the sustain level, held, down to silence. */
  static double envelope(SoundDef sound, double t) {
    if (sound.loop()) {
      return 1;
    }
    double releaseFrom = sound.duration() - sound.release();
    if (t < sound.attack()) {
      return t / sound.attack();
    }
    if (t < sound.attack() + sound.decay()) {
      return 1 - (1 - sound.sustain()) * (t - sound.attack()) / sound.decay();
    }
    if (t < releaseFrom || sound.release() == 0) {
      return sound.sustain();
    }
    return sound.sustain() * StrictMath.max(0, (sound.duration() - t) / sound.release());
  }
}
