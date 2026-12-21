package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.TuningSet;

/**
 * The values that decide how the sound behaves, from {@code data/audio.json} (FX_R01.07,
 * docs/adr/0101): which contact and landing are heard and when the warnings sound (moved from the
 * code, as {@code 0055} promised), the gravity tone, a passing wave, the speed tone and the music's
 * layers; and, since release 1.0 (docs/adr/0137), the engine's sound and how far sound carries,
 * which were numbers in the code. Every name must be in the file and every value must be usable.
 *
 * @param quietContact contact slower than this, in e/s, is not heard
 * @param landingAgain a ship that lands again this soon, in seconds, is not heard again
 * @param warnHull below this many hull points the warning sounds
 * @param warnFuel below this much fuel the warning sounds
 * @param gravityQuiet a pull below this, in e/s², is not heard
 * @param gravityFull at this pull and above, the gravity tone is at full strength
 * @param gravityLowPitch the gravity tone's pitch where it is first heard
 * @param gravityHighPitch its pitch at full strength
 * @param waveQuiet a passing wave weaker than this share is not heard
 * @param duckVolume the share by which a passing wave of full strength lowers the rest's volume
 * @param duckPitch the share by which it lowers the rest's pitch
 * @param duckAttack seconds for the rest to go down
 * @param duckHold seconds it stays down
 * @param duckRelease seconds for it to come back
 * @param speedFullOver at this speed over the soft limit, in e/s, the speed tone is at full
 * @param speedLowPitch the speed tone's pitch just over the limit
 * @param speedHighPitch its pitch at full
 * @param enemyNear an enemy ship this near a player's ship, in e, makes the music tense
 * @param fightNear a shot or an explosion this near a player's ship, in e, is a fight
 * @param tensionHold seconds the tension stays after the last enemy was near
 * @param battleHold seconds the battle stays after the last shot near
 * @param musicFade seconds for a layer to come in or go out
 * @param engineIdleVolume the share of its full volume an engine has at idle; the throttle opens it
 *     to full
 * @param engineIdlePitch an engine's pitch at idle
 * @param engineThrottlePitch the pitch the full throttle adds
 * @param engineAfterburnerPitch the pitch a burning afterburner adds on top of the full throttle
 * @param hearingFadeViews a sound beyond a camera's view fades to nothing over this many half
 *     widths of the view (FX_R15.03)
 */
public record AudioValues(
    double quietContact,
    double landingAgain,
    double warnHull,
    double warnFuel,
    double gravityQuiet,
    double gravityFull,
    double gravityLowPitch,
    double gravityHighPitch,
    double waveQuiet,
    double duckVolume,
    double duckPitch,
    double duckAttack,
    double duckHold,
    double duckRelease,
    double speedFullOver,
    double speedLowPitch,
    double speedHighPitch,
    double enemyNear,
    double fightNear,
    double tensionHold,
    double battleHold,
    double musicFade,
    double engineIdleVolume,
    double engineIdlePitch,
    double engineThrottlePitch,
    double engineAfterburnerPitch,
    double hearingFadeViews) {

  /** The file the values are read from. */
  public static final String FILE = "data/audio.json";

  /** The names in the file, in the order of the record's fields. */
  public static final List<String> NAMES =
      List.of(
          "contact.quietSpeed",
          "landing.againSeconds",
          "warning.hull",
          "warning.fuel",
          "gravity.quietPull",
          "gravity.fullPull",
          "gravity.lowPitch",
          "gravity.highPitch",
          "wave.quietStrength",
          "wave.duckVolume",
          "wave.duckPitch",
          "wave.duckAttack",
          "wave.duckHold",
          "wave.duckRelease",
          "speed.fullOver",
          "speed.lowPitch",
          "speed.highPitch",
          "music.enemyNear",
          "music.fightNear",
          "music.tensionHold",
          "music.battleHold",
          "music.fadeSeconds",
          "engine.idleVolume",
          "engine.idlePitch",
          "engine.throttlePitch",
          "engine.afterburnerPitch",
          "hearing.fadeViews");

  /**
   * The most a passing wave lowers the pitch: to half. What it would take below the sound system's
   * lowest pitch, 0.5, is held there.
   */
  public static final double MOST_DUCK_PITCH = 0.5;

  /** The values that must lie between 0 and 1. */
  private static final List<String> SHARES =
      List.of("wave.quietStrength", "wave.duckVolume", "wave.duckPitch", "engine.idleVolume");

  /** The pitches, which the sound system plays from 0.5 to 2. */
  private static final List<String> PITCHES =
      List.of(
          "gravity.lowPitch",
          "gravity.highPitch",
          "speed.lowPitch",
          "speed.highPitch",
          "engine.idlePitch");

  /** The values that must be greater than zero. */
  private static final List<String> POSITIVE =
      List.of(
          "gravity.fullPull",
          "wave.duckAttack",
          "wave.duckRelease",
          "speed.fullOver",
          "music.fadeSeconds",
          "hearing.fadeViews");

  /**
   * Reads the values, checking each.
   *
   * @param values the file's values
   * @param file the file's name, for the messages
   * @return the values
   * @throws FormatException naming a value that is missing, unknown or unusable
   */
  public static AudioValues of(TuningSet values, String file) {
    for (String name : values.values().keySet()) {
      if (!NAMES.contains(name)) {
        throw new FormatException(file, "values." + name + ": no part of the sound uses it");
      }
    }
    double[] v = new double[NAMES.size()];
    for (int i = 0; i < v.length; i++) {
      String name = NAMES.get(i);
      if (!values.values().containsKey(name)) {
        throw new FormatException(file, "values." + name + ": the value is missing");
      }
      v[i] = values.value(name);
      if (!(v[i] >= 0)) {
        throw new FormatException(file, "values." + name + ": must not be negative");
      }
      if (v[i] == 0 && POSITIVE.contains(name)) {
        throw new FormatException(file, "values." + name + ": must be greater than zero");
      }
      if (v[i] > 1 && SHARES.contains(name)) {
        throw new FormatException(file, "values." + name + ": must be 0 to 1");
      }
      if ((v[i] < 0.5 || v[i] > 2) && PITCHES.contains(name)) {
        throw new FormatException(file, "values." + name + ": a pitch is 0.5 to 2");
      }
    }
    for (String low : List.of("gravity.lowPitch", "speed.lowPitch")) {
      // The tones never go below their own pitch, so that the engine stays the deepest sound
      // (FX_R15.01).
      if (v[NAMES.indexOf(low)] < 1) {
        throw new FormatException(file, "values." + low + ": at least 1, below the engine");
      }
    }
    if (v[NAMES.indexOf("wave.duckPitch")] > MOST_DUCK_PITCH) {
      throw new FormatException(
          file, "values.wave.duckPitch: at most " + MOST_DUCK_PITCH + ", an octave down");
    }
    double top =
        v[NAMES.indexOf("engine.idlePitch")]
            + v[NAMES.indexOf("engine.throttlePitch")]
            + v[NAMES.indexOf("engine.afterburnerPitch")];
    if (top > 2) {
      // At full throttle with the afterburner the engine would be held at the highest pitch, and
      // the afterburner would not be heard.
      throw new FormatException(
          file,
          "values.engine.afterburnerPitch: the engine's highest pitch, idle, throttle and"
              + " afterburner together, is "
              + top
              + "; a pitch is at most 2");
    }
    if (v[NAMES.indexOf("gravity.quietPull")] >= v[NAMES.indexOf("gravity.fullPull")]) {
      throw new FormatException(
          file, "values.gravity.fullPull: must be greater than gravity.quietPull");
    }
    return new AudioValues(
        v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7], v[8], v[9], v[10], v[11], v[12], v[13],
        v[14], v[15], v[16], v[17], v[18], v[19], v[20], v[21], v[22], v[23], v[24], v[25], v[26]);
  }
}
