package net.force2dev.fysix2.format.api;

/**
 * The parameters a sound is made from (FX_R15.11): a tone or noise with a sweep and an envelope.
 * The game's sounds are made from these files, so every sound can be made again and changed.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param id name of the sound
 * @param category {@code "effect"}, {@code "interface"} or {@code "music"}, for its volume
 * @param priority 1 to 10; when every voice is taken, a sound gives way to a more important one
 * @param wave {@code "sine"}, {@code "square"}, {@code "saw"} or {@code "noise"}
 * @param frequency the tone at the start, in Hz
 * @param frequencyEnd the tone at the end, in Hz
 * @param noise how much noise is mixed into the tone, 0 to 1
 * @param attack seconds from silence to full
 * @param decay seconds from full to the sustain level
 * @param sustain the level held until the release, 0 to 1
 * @param release seconds from the sustain level to silence, at the end
 * @param duration the length of the sound, in seconds
 * @param volume the loudness, 0 to 1
 * @param loop true for a sound that plays until stopped, such as the engine
 */
public record SoundDef(
    int formatVersion,
    String id,
    String category,
    int priority,
    String wave,
    double frequency,
    double frequencyEnd,
    double noise,
    double attack,
    double decay,
    double sustain,
    double release,
    double duration,
    double volume,
    boolean loop) {}
