package net.force2dev.fysix2.clientcore;

import java.util.ArrayList;
import java.util.List;

/**
 * The check every sound file of the game must pass (the plan's W9 proof, "Ljudfilerna klarar
 * kontrollen"; docs/adr/0101): a WAV file of 16 bit mono at 22 050 samples per second, as long as
 * its parameters say, below full scale, with no offset from zero, and with no click: a sound that
 * plays once starts and ends at silence, and a loop's end runs into its start as smoothly as any
 * two samples inside it.
 */
final class SoundCheck {

  /** Samples per second. */
  static final int RATE = 22_050;

  /** The highest a sample may reach, as a share of full scale: a margin below clipping. */
  static final double PEAK = 0.95;

  /** The most the mean of the samples may stray from zero, as a share of full scale. */
  static final double OFFSET = 0.02;

  /** The most a sound that plays once may differ from silence at its first and last sample. */
  static final double EDGE = 0.02;

  private SoundCheck() {}

  /**
   * What is wrong with a sound file.
   *
   * @param name the sound's name, for the messages
   * @param wav the bytes of the file
   * @param seconds the length its parameters give
   * @param loop true for a sound that loops
   * @return the problems, each naming the sound; empty when it passes
   */
  static List<String> problems(String name, byte[] wav, double seconds, boolean loop) {
    List<String> problems = new ArrayList<>();
    if (wav.length < 44
        || !text(wav, 0).equals("RIFF")
        || !text(wav, 8).equals("WAVE")
        || !text(wav, 12).equals("fmt ")
        || !text(wav, 36).equals("data")) {
      problems.add(name + ": not a WAV file with a format and a data chunk");
      return problems;
    }
    if (int16(wav, 20) != 1) {
      problems.add(name + ": not plain PCM");
    }
    if (int16(wav, 22) != 1) {
      problems.add(name + ": " + int16(wav, 22) + " channels, not mono");
    }
    if (int32(wav, 24) != RATE) {
      problems.add(name + ": " + int32(wav, 24) + " samples a second, not " + RATE);
    }
    if (int16(wav, 34) != 16) {
      problems.add(name + ": " + int16(wav, 34) + " bits, not 16");
    }
    int data = int32(wav, 40);
    if (data != wav.length - 44 || data % 2 != 0) {
      problems.add(
          name + ": the data chunk says " + data + " bytes, the file holds " + (wav.length - 44));
      return problems;
    }
    int count = data / 2;
    long expected = Math.round(seconds * RATE);
    if (count != expected) {
      problems.add(name + ": " + count + " samples, its parameters give " + expected);
    }
    if (count < 2) {
      problems.add(name + ": no sound");
      return problems;
    }
    double[] s = new double[count];
    for (int i = 0; i < count; i++) {
      s[i] = (short) int16(wav, 44 + 2 * i) / 32_768.0;
    }
    double peak = 0;
    double sum = 0;
    double largestStep = 0;
    for (int i = 0; i < count; i++) {
      peak = Math.max(peak, Math.abs(s[i]));
      sum += s[i];
      if (i > 0) {
        largestStep = Math.max(largestStep, Math.abs(s[i] - s[i - 1]));
      }
    }
    if (peak > PEAK) {
      problems.add(name + ": peak " + share(peak) + " of full scale, above " + share(PEAK));
    }
    double offset = sum / count;
    if (Math.abs(offset) > OFFSET) {
      problems.add(name + ": offset " + share(offset) + " of full scale from zero");
    }
    if (loop) {
      double seam = Math.abs(s[0] - s[count - 1]);
      if (seam > largestStep) {
        problems.add(
            name
                + ": clicks where the loop starts again: a step of "
                + share(seam)
                + ", the largest inside is "
                + share(largestStep));
      }
    } else {
      if (Math.abs(s[0]) > EDGE) {
        problems.add(name + ": clicks at its start: " + share(s[0]) + " of full scale");
      }
      if (Math.abs(s[count - 1]) > EDGE) {
        problems.add(name + ": clicks at its end: " + share(s[count - 1]) + " of full scale");
      }
    }
    return problems;
  }

  private static String share(double value) {
    return String.format(java.util.Locale.ROOT, "%.3f", value);
  }

  private static String text(byte[] b, int at) {
    return new String(b, at, 4, java.nio.charset.StandardCharsets.US_ASCII);
  }

  private static int int16(byte[] b, int at) {
    return (b[at] & 0xff) | (b[at + 1] & 0xff) << 8;
  }

  private static int int32(byte[] b, int at) {
    return int16(b, at) | int16(b, at + 2) << 16;
  }
}
