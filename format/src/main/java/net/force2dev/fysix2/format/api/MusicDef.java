package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * The parameters a piece of music is made from (FX_R15.06, FX_R15.11, docs/adr/0101): a loop of a
 * number of beats in three layers, calm, tension and battle, that play together and are heard by
 * the situation. Each layer is a few voices, each a tone or noise playing a pattern of notes. The
 * game makes one sound file per layer, all of the same length, so that they loop together.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion#MUSIC}
 * @param id the name of the piece, one of {@link LevelDef#MUSIC} other than {@link
 *     LevelDef#MUSIC_NONE}
 * @param tempo beats per minute
 * @param beats the length of the loop, in beats
 * @param steps the steps of a beat; a note pattern has one token per step
 * @param root the tone of note 0, in Hz
 * @param volume the loudness of the whole piece, 0 to 1
 * @param layers the layers, in the order of {@link #LAYERS}
 */
public record MusicDef(
    int formatVersion,
    String id,
    double tempo,
    int beats,
    int steps,
    double root,
    double volume,
    List<Layer> layers) {

  /** The calm layer: always heard while the piece plays. */
  public static final String CALM = "calm";

  /** The layer of tension, heard over the calm one when an enemy is near. */
  public static final String TENSION = "tension";

  /** The layer of battle, heard over the other two in a fight. */
  public static final String BATTLE = "battle";

  /** The layers of every piece, in this order. */
  public static final List<String> LAYERS = List.of(CALM, TENSION, BATTLE);

  /** The waves a voice can have. */
  public static final List<String> WAVES = List.of("sine", "square", "saw", "triangle", "noise");

  /** Copies the list. */
  public MusicDef {
    layers = List.copyOf(layers);
  }

  /**
   * The length of the loop.
   *
   * @return seconds
   */
  public double seconds() {
    return beats * 60.0 / tempo;
  }

  /**
   * One layer of a piece.
   *
   * @param name one of {@link #LAYERS}
   * @param voices the voices that play in it, at least one
   */
  public record Layer(String name, List<Voice> voices) {

    /** Copies the list. */
    public Layer {
      voices = List.copyOf(voices);
    }
  }

  /**
   * One voice of a layer: a pattern of notes played on a wave.
   *
   * @param wave one of {@link #WAVES}
   * @param notes the pattern, one token per step, separated by spaces: a whole number of semitones
   *     above the root starts a note, {@code -} holds the note before, {@code .} is silence. The
   *     pattern repeats; its length must divide the loop's steps
   * @param octave octaves above (or below, when negative) the root
   * @param volume the loudness of the voice, 0 to 1
   * @param attack seconds from silence to full at the start of a note
   * @param release seconds from full to silence after a note ends
   * @param sweep semitones above its note that a note's tone starts at, gliding to the note over
   *     the note's first step, such as {@code 12} for a drum; 0 for a steady tone
   * @param noise how much noise is mixed into the tone, 0 to 1
   */
  public record Voice(
      String wave,
      String notes,
      int octave,
      double volume,
      double attack,
      double release,
      double sweep,
      double noise) {

    /**
     * The tokens of the pattern, one per step.
     *
     * @return the notes, holds ({@code -}) and rests ({@code .}) in order
     */
    public List<String> tokens() {
      return List.of(SPACES.split(notes.trim()));
    }
  }

  private static final java.util.regex.Pattern SPACES = java.util.regex.Pattern.compile("\\s+");
}
