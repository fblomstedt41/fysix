package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.Sound;
import net.force2dev.fysix2.clientcore.internal.AudioDirector;
import net.force2dev.fysix2.clientcore.internal.AudioValues;
import net.force2dev.fysix2.clientcore.internal.Duck;
import net.force2dev.fysix2.format.api.SoundDef;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WaveState;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The sound of the world (W9, docs/adr/0101): the gravity tone, the thump of a passing wave and the
 * rest of the sound ducking under it, and the rising tones of a sling and of speed over the soft
 * limit. Heard by the calls made to a recording sound system.
 */
class SoundOfTheWorldTest {

  private static final double FRAME = 1.0 / 60;

  /**
   * The planet Hemma of the flight lab: its centre, radius 300, surface pull 80 e/s², range 1500 e.
   * Nothing else pulls to the left of it.
   */
  private static final double PLANET_X = 2500;

  private static final double PLANET_Y = 4000;

  private static AudioDirector director(AudioTest.Recorder port) {
    return new AudioDirector(
        port,
        AudioTest.sounds(),
        AudioTest.tuning(),
        AudioTest.values(),
        AudioTest.volumes(1, 1),
        System.getLogger("t"));
  }

  /** A ship at rest at a point. */
  private static ShipState at(double x, double y) {
    return new ShipState(x, y, 0, 0, 0, 0, 0, 10, false);
  }

  /** A ship moving to the right at a speed. */
  private static ShipState moving(double x, double y, double speed) {
    return new ShipState(x, y, speed, 0, 0, 0, 0, 10, false);
  }

  /** The latest call for a sound: its start, or the latest change of it. */
  private static AudioTest.Recorder.Call last(AudioTest.Recorder port, Sound sound) {
    AudioTest.Recorder.Call last = null;
    for (AudioTest.Recorder.Call call : port.calls) {
      if (call.sound() == sound && !call.what().equals("stop")) {
        last = call;
      }
    }
    return last;
  }

  private static float volume(AudioTest.Recorder port, Sound sound) {
    AudioTest.Recorder.Call call = last(port, sound);
    return call == null ? 0 : call.volume();
  }

  /** The gravity tone's volume and pitch with the player's ship at a distance from the planet. */
  private static float[] tone(GameViewTest.Duel duel, double distance) {
    AudioTest.Recorder port = new AudioTest.Recorder();
    AudioDirector audio = director(port);
    audio.match(1, "none", Double.POSITIVE_INFINITY);
    WorldView view =
        new AlteredWorld(duel.sim.view())
            .answer("ship", a -> (int) a[0] == 0 ? at(PLANET_X - distance, PLANET_Y) : at(0, 0))
            .view();
    audio.update(
        view, List.of(), List.of(new AudioDirector.Listener(PLANET_X, PLANET_Y, 1000)), FRAME);
    AudioTest.Recorder.Call call = last(port, Sound.GRAVITY);
    return call == null ? new float[] {0, 0} : new float[] {call.volume(), call.pitch()};
  }

  @Test
  @Krav("FX_R15.04")
  void theGravityToneIsLowAndGrowsWithThePullWhereTheShipIs() {
    GameViewTest.Duel duel = new GameViewTest.Duel("flyglabb", "modern", 1);
    float[] outside = tone(duel, 1600);
    float[] far = tone(duel, 600);
    float[] near = tone(duel, 400);
    float[] surface = tone(duel, 310);
    assertEquals(0f, outside[0], "no pull outside the planet's range: not heard");
    assertTrue(far[0] > 0, "a weak pull is heard: " + far[0]);
    assertTrue(near[0] > far[0] * 1.5, "louder in a stronger pull: " + far[0] + ", " + near[0]);
    assertTrue(surface[0] > near[0], "louder still at the surface: " + surface[0]);
    assertTrue(surface[1] > far[1], "and higher: " + far[1] + ", " + surface[1]);
    // It follows the pull itself: as loud as the pull's share between the quiet and the full pull.
    AudioValues values = AudioTest.values();
    double pull = duel.sim.view().gravityAt(PLANET_X - 400, PLANET_Y).length();
    double share = (pull - values.gravityQuiet()) / (values.gravityFull() - values.gravityQuiet());
    SoundDef def = AudioTest.sounds().get(Sound.GRAVITY);
    assertEquals(share * def.volume(), near[0], 1e-4);
    // A low tone, a loop in the bass, its pitch never below the sound itself.
    assertTrue(def.loop());
    assertTrue(def.frequency() <= 130, "low: " + def.frequency() + " Hz");
    assertTrue(values.gravityLowPitch() >= 1, "never deeper than the engine allows");
  }

  @Test
  @Krav("FX_R15.04")
  void withSeveralPlayersTheToneFollowsTheStrongestPullAmongTheirShips() {
    GameViewTest.Duel duel = new GameViewTest.Duel("flyglabb", "modern", 2);
    AudioTest.Recorder port = new AudioTest.Recorder();
    AudioDirector audio = director(port);
    audio.match(2, "none", Double.POSITIVE_INFINITY);
    WorldView view =
        new AlteredWorld(duel.sim.view())
            .answer(
                "ship",
                a -> (int) a[0] == 0 ? at(PLANET_X - 1600, PLANET_Y) : at(PLANET_X + 400, PLANET_Y))
            .view();
    audio.update(
        view, List.of(), List.of(new AudioDirector.Listener(PLANET_X, PLANET_Y, 1000)), FRAME);
    float both = volume(port, Sound.GRAVITY);
    assertEquals(tone(duel, 400)[0], both, 1e-4, "the player near the planet decides");
    assertEquals(
        1, port.played().stream().filter(s -> s == Sound.GRAVITY).count(), "one tone for all");
    // Once the game is out of a match, it is gone with every other sound.
    audio.stopAll();
    assertTrue(
        port.calls.stream().anyMatch(c -> c.what().equals("stop") && c.sound() == Sound.GRAVITY));
  }

  @Test
  @Krav("FX_R15.05")
  void aWaveDucksTheRestOfTheSoundForAMomentAndThenLetsItBack() {
    AudioValues values = AudioTest.values();
    Duck duck = new Duck(values.duckAttack(), values.duckHold(), values.duckRelease());
    assertEquals(0, duck.level());
    duck.trigger(1);
    duck.pass(values.duckAttack() / 2);
    assertEquals(0.5, duck.level(), 1e-9, "going down over the attack");
    duck.pass(values.duckAttack() / 2);
    assertEquals(1, duck.level(), 1e-9, "down");
    duck.pass(values.duckHold());
    assertEquals(1, duck.level(), 1e-9, "held");
    duck.pass(values.duckRelease() / 2);
    assertEquals(0.5, duck.level(), 1e-9, "coming back over the release");
    // A weaker wave meanwhile does not pull it down further, nor start it over.
    duck.trigger(0.3);
    assertEquals(0.5, duck.level(), 1e-9);
    // A stronger one goes down from where it is, without a jump.
    duck.trigger(0.9);
    assertEquals(0.5, duck.level(), 1e-9, "no jump");
    duck.pass(values.duckAttack());
    assertEquals(0.9, duck.level(), 1e-9);
    duck.pass(values.duckHold() + values.duckRelease());
    assertEquals(0, duck.level(), 1e-9, "and back in full");
    duck.pass(1);
    assertEquals(0, duck.level());
  }

  /** A wave from the planet's centre whose front has come a distance. */
  private static WaveState wave(double radius) {
    return new WaveState(PLANET_X, PLANET_Y, radius, 60, 2000, 4000, 800);
  }

  @Test
  @Krav("FX_R15.05")
  void aPressureWavePassingTheCameraIsHeardAsAThumpAndTheRestGoesLowerAndDeeper() {
    GameViewTest.Duel duel = new GameViewTest.Duel("flyglabb", "modern", 1);
    AudioTest.Recorder port = new AudioTest.Recorder();
    AudioDirector audio = director(port);
    audio.match(1, "orbit", Double.POSITIVE_INFINITY);
    // The camera 1000 e from where the wave began.
    List<AudioDirector.Listener> camera =
        List.of(new AudioDirector.Listener(PLANET_X - 1000, PLANET_Y, 1000));
    double[] front = {0};
    WorldView view =
        new AlteredWorld(duel.sim.view())
            .answer("ship", a -> at(PLANET_X - 1000, PLANET_Y + 100))
            .answer("waveCount", a -> 1)
            .answer("wave", a -> wave(front[0]))
            .view();
    front[0] = 500;
    audio.update(view, List.of(), camera, FRAME);
    AudioTest.Recorder.Call engine = last(port, Sound.ENGINE);
    AudioTest.Recorder.Call music = last(port, Sound.MUSIC_ORBIT_CALM);
    assertTrue(port.played().stream().noneMatch(s -> s == Sound.THUMP), "not yet at the camera");
    // The front passes the camera.
    front[0] = 1020;
    audio.update(view, List.of(), camera, FRAME);
    assertEquals(
        1,
        port.played().stream().filter(s -> s == Sound.THUMP).count(),
        "a thump: " + port.played());
    // Once down, the rest is lower in volume and in pitch: the engine and the music alike.
    for (int f = 0; f < 5; f++) {
      front[0] += 800 * FRAME;
      audio.update(view, List.of(), camera, FRAME);
    }
    AudioValues values = AudioTest.values();
    // At 1000 e of a reach of 2000 the wave is at half its strength.
    double down = 1 - values.duckVolume() * 0.5;
    double deeper = 1 - values.duckPitch() * 0.5;
    AudioTest.Recorder.Call engineDown = last(port, Sound.ENGINE);
    AudioTest.Recorder.Call musicDown = last(port, Sound.MUSIC_ORBIT_CALM);
    assertEquals(engine.volume() * down, engineDown.volume(), 1e-3);
    assertEquals(engine.pitch() * deeper, engineDown.pitch(), 1e-3);
    assertEquals(music.volume() * down, musicDown.volume(), 1e-3);
    assertEquals(music.pitch() * deeper, musicDown.pitch(), 1e-3);
    // A sound that starts meanwhile starts low and deep too; the thump itself does not.
    audio.update(
        view,
        List.of(new SimEvent.Fired(1, 0, "cannon", PLANET_X - 1000, PLANET_Y)),
        camera,
        FRAME);
    AudioTest.Recorder.Call shot = last(port, Sound.SHOT);
    assertEquals(deeper, shot.pitch(), 1e-3);
    AudioTest.Recorder.Call thump = last(port, Sound.THUMP);
    assertEquals(1f, thump.pitch());
    // A moment later, everything is back as it was.
    for (int f = 0; f < 60 * 2; f++) {
      audio.update(view, List.of(), camera, FRAME);
    }
    assertEquals(engine.volume(), last(port, Sound.ENGINE).volume(), 1e-4);
    assertEquals(engine.pitch(), last(port, Sound.ENGINE).pitch(), 1e-4);
    assertEquals(music.volume(), last(port, Sound.MUSIC_ORBIT_CALM).volume(), 1e-4);
    // The wave passed once: one thump.
    assertEquals(1, port.played().stream().filter(s -> s == Sound.THUMP).count());
  }

  @Test
  @Krav("FX_R15.05")
  void everyOtherSoundDucksUnderAPassingWaveTheTonesWhatPlaysAlreadyAndWhatStarts() {
    GameViewTest.Duel duel = new GameViewTest.Duel("flyglabb", "modern", 1);
    AudioTest.Recorder port = new AudioTest.Recorder();
    AudioDirector audio = director(port);
    // A soft limit of 450 e/s, which the ship is over: the speed tone plays.
    audio.match(1, "orbit", 450);
    List<AudioDirector.Listener> camera =
        List.of(new AudioDirector.Listener(PLANET_X - 1000, PLANET_Y, 1000));
    double[] front = {500};
    // The ship 400 e from the planet, in its pull: the gravity tone plays.
    WorldView view =
        new AlteredWorld(duel.sim.view())
            .answer("ship", a -> moving(PLANET_X - 400, PLANET_Y, 650))
            .answer("waveCount", a -> 1)
            .answer("wave", a -> wave(front[0]))
            .view();
    // An explosion away from the ship, playing before the front comes.
    audio.update(
        view,
        List.of(new SimEvent.Exploded(1, PLANET_X - 1700, PLANET_Y, 2000, 800, 60, 1000)),
        camera,
        FRAME);
    List<Sound> before = List.of(Sound.EXPLOSION, Sound.GRAVITY, Sound.SPEED);
    List<AudioTest.Recorder.Call> base = new java.util.ArrayList<>();
    for (Sound sound : before) {
      AudioTest.Recorder.Call call = last(port, sound);
      assertTrue(call != null && call.volume() > 0, sound + " plays: " + call);
      base.add(call);
    }
    front[0] = 1020;
    audio.update(view, List.of(), camera, FRAME);
    for (int f = 0; f < 5; f++) {
      front[0] += 800 * FRAME;
      audio.update(view, List.of(), camera, FRAME);
    }
    AudioValues values = AudioTest.values();
    double down = 1 - values.duckVolume() * 0.5;
    double deeper = 1 - values.duckPitch() * 0.5;
    for (int i = 0; i < before.size(); i++) {
      AudioTest.Recorder.Call now = last(port, before.get(i));
      assertEquals("change", now.what(), before.get(i).id());
      assertEquals(base.get(i).volume() * down, now.volume(), 1e-3, before.get(i).id());
      assertEquals(base.get(i).pitch() * deeper, now.pitch(), 1e-3, before.get(i).id());
    }
    // The sound of a wave of the mode Waves, starting meanwhile, starts low and deep.
    audio.update(view, List.of(new SimEvent.WaveBegan(9, 2, 5)), camera, FRAME);
    AudioTest.Recorder.Call coming = last(port, Sound.WAVE);
    assertEquals(AudioTest.sounds().get(Sound.WAVE).volume() * down, coming.volume(), 1e-3);
    assertEquals(deeper, coming.pitch(), 1e-3);
  }

  @Test
  @Krav("FX_R15.05")
  void inASplitScreenAWavePassingAnyCameraIsHeard() {
    GameViewTest.Duel duel = new GameViewTest.Duel("flyglabb", "modern", 1);
    AudioTest.Recorder port = new AudioTest.Recorder();
    AudioDirector audio = director(port);
    audio.match(1, "orbit", Double.POSITIVE_INFINITY);
    // Two panes: the first far beyond the wave's reach, the second 1000 e from its centre. The
    // ship is neither: 1800 e from the centre, where this front has not come.
    List<AudioDirector.Listener> panes =
        List.of(
            new AudioDirector.Listener(PLANET_X - 1500, PLANET_Y + 2900, 1000),
            new AudioDirector.Listener(PLANET_X - 1000, PLANET_Y, 1000));
    double[] front = {500};
    WorldView view =
        new AlteredWorld(duel.sim.view())
            .answer("ship", a -> at(PLANET_X + 1800, PLANET_Y))
            .answer("waveCount", a -> 1)
            .answer("wave", a -> wave(front[0]))
            .view();
    audio.update(view, List.of(), panes, FRAME);
    float music = last(port, Sound.MUSIC_ORBIT_CALM).volume();
    front[0] = 1020;
    for (int f = 0; f < 6; f++) {
      audio.update(view, List.of(), panes, FRAME);
      front[0] += 800 * FRAME;
    }
    assertEquals(1, port.played().stream().filter(s -> s == Sound.THUMP).count(), "the thump");
    double down = 1 - AudioTest.values().duckVolume() * 0.5;
    assertEquals(music * down, last(port, Sound.MUSIC_ORBIT_CALM).volume(), 1e-3, "and the duck");
  }

  /** The thump's volume with the camera at a distance from the centre of a wave of reach 2000. */
  private static float thumpAt(double distance) {
    GameViewTest.Duel duel = new GameViewTest.Duel("flyglabb", "modern", 1);
    AudioTest.Recorder port = new AudioTest.Recorder();
    AudioDirector audio = director(port);
    audio.match(1, "none", Double.POSITIVE_INFINITY);
    List<AudioDirector.Listener> camera =
        List.of(new AudioDirector.Listener(PLANET_X - distance, PLANET_Y, 1000));
    double[] front = {distance - 10};
    WorldView view =
        new AlteredWorld(duel.sim.view())
            .answer("waveCount", a -> 1)
            .answer("wave", a -> wave(front[0]))
            .view();
    audio.update(view, List.of(), camera, FRAME);
    front[0] = distance + 10;
    audio.update(view, List.of(), camera, FRAME);
    return last(port, Sound.THUMP).volume();
  }

  @Test
  @Krav("FX_R15.05")
  void theThumpIsAsStrongAsTheWaveWhereItPasses() {
    // A wave of 4000 against a reference of 600 is of full size; its push falls evenly to nothing
    // at the reach: three quarters left at 500 e, a quarter at 1500 e.
    double thump = AudioTest.sounds().get(Sound.THUMP).volume();
    assertEquals(0.75 * thump, thumpAt(500), 1e-4);
    assertEquals(0.25 * thump, thumpAt(1500), 1e-4);
  }

  @Test
  void aDuckNeverTakesASoundBelowTheLowestPitchTheSoundSystemPlays() {
    GameViewTest.Duel duel = new GameViewTest.Duel("flyglabb", "modern", 1);
    AudioTest.Recorder port = new AudioTest.Recorder();
    AudioDirector audio = director(port);
    audio.match(1, "none", Double.POSITIVE_INFINITY);
    // A huge explosion at the camera, heard at the lowest pitch, 0.5; its own wave passes the
    // camera at nearly full strength. The recorder fails any call below 0.5.
    List<AudioDirector.Listener> camera =
        List.of(new AudioDirector.Listener(PLANET_X - 50, PLANET_Y, 1000));
    double[] front = {10};
    WorldView view =
        new AlteredWorld(duel.sim.view())
            .answer("waveCount", a -> 1)
            .answer("wave", a -> new WaveState(PLANET_X, PLANET_Y, front[0], 60, 2000, 24000, 800))
            .view();
    audio.update(
        view,
        List.of(new SimEvent.Exploded(1, PLANET_X, PLANET_Y, 24000, 800, 60, 2000)),
        camera,
        FRAME);
    assertEquals(0.5f, last(port, Sound.EXPLOSION).pitch());
    front[0] = 100;
    for (int f = 0; f < 10; f++) {
      audio.update(view, List.of(), camera, FRAME);
    }
    assertEquals("change", last(port, Sound.EXPLOSION).what(), "the duck reached it");
    assertEquals(0.5f, last(port, Sound.EXPLOSION).pitch(), "held at the port's lowest pitch");
  }

  @Test
  @Krav("FX_R15.01")
  void theSoundsValuesCannotTakeATonesPitchBelowItsOwnNorTheDuckBelowAnOctave() {
    net.force2dev.fysix2.format.api.TuningSet shipped;
    try (var in =
        java.nio.file.Files.newInputStream(
            java.nio.file.Path.of(System.getProperty("fysix.assets")).resolve(AudioValues.FILE))) {
      shipped = net.force2dev.fysix2.format.api.Formats.readAudio(in, AudioValues.FILE);
    } catch (java.io.IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
    for (String[] wrong :
        new String[][] {
          {"gravity.lowPitch", "0.9"}, {"speed.lowPitch", "0.6"}, {"wave.duckPitch", "0.6"}
        }) {
      java.util.Map<String, Double> values = new java.util.LinkedHashMap<>(shipped.values());
      values.put(wrong[0], Double.parseDouble(wrong[1]));
      var error =
          org.junit.jupiter.api.Assertions.assertThrows(
              net.force2dev.fysix2.format.api.FormatException.class,
              () ->
                  AudioValues.of(
                      new net.force2dev.fysix2.format.api.TuningSet(1, values), AudioValues.FILE));
      assertTrue(error.getMessage().contains(wrong[0]), error.getMessage());
    }
  }

  @Test
  @Krav("FX_R15.04")
  void aDestroyedPlayersShipSetsNoGravityTone() {
    GameViewTest.Duel duel = new GameViewTest.Duel("flyglabb", "modern", 1);
    AudioTest.Recorder port = new AudioTest.Recorder();
    AudioDirector audio = director(port);
    audio.match(1, "none", Double.POSITIVE_INFINITY);
    WorldView base = duel.sim.view();
    WorldView view =
        new AlteredWorld(base)
            .answer("ship", a -> at(PLANET_X - 310, PLANET_Y))
            .answer("status", a -> MusicTest.status(base.status(0), 0, true))
            .view();
    audio.update(
        view, List.of(), List.of(new AudioDirector.Listener(PLANET_X, PLANET_Y, 1000)), FRAME);
    assertEquals(0f, volume(port, Sound.GRAVITY), "the wreck at the surface pulls no tone");
    assertTrue(tone(duel, 310)[0] > 0, "as the living ship there does");
  }

  @Test
  @Krav("FX_R15.05")
  void aWaveThatEndsBeforeTheCameraOrIsTooWeakThereIsNotHeard() {
    GameViewTest.Duel duel = new GameViewTest.Duel("flyglabb", "modern", 1);
    AudioTest.Recorder port = new AudioTest.Recorder();
    AudioDirector audio = director(port);
    audio.match(1, "none", Double.POSITIVE_INFINITY);
    // The camera 1990 e from the centre of a wave that reaches 2000: almost nothing left of it.
    List<AudioDirector.Listener> camera =
        List.of(new AudioDirector.Listener(PLANET_X - 1990, PLANET_Y, 1000));
    double[] front = {1900};
    WorldView view =
        new AlteredWorld(duel.sim.view())
            .answer("waveCount", a -> 1)
            .answer("wave", a -> wave(front[0]))
            .view();
    audio.update(view, List.of(), camera, FRAME);
    front[0] = 1995;
    audio.update(view, List.of(), camera, FRAME);
    assertTrue(port.played().stream().noneMatch(s -> s == Sound.THUMP), port.played().toString());
  }

  @Test
  @Krav("FX_R14.15")
  void aSlingIsHeardAsARisingToneAndSpeedOverTheSoftLimitAsATone() {
    GameViewTest.Duel duel = new GameViewTest.Duel("flyglabb", "modern", 1);
    AudioTest.Recorder port = new AudioTest.Recorder();
    AudioDirector audio = director(port);
    audio.match(1, "none", 450);
    double[] speed = {300};
    WorldView view =
        new AlteredWorld(duel.sim.view()).answer("ship", a -> moving(1000, 1000, speed[0])).view();
    List<AudioDirector.Listener> camera = List.of(new AudioDirector.Listener(1000, 1000, 1000));
    audio.update(view, List.of(new SimEvent.SlingBonus(1, 0, "hemma", 80, 120)), camera, FRAME);
    assertTrue(port.played().contains(Sound.SLING), "the sling: " + port.played());
    SoundDef sling = AudioTest.sounds().get(Sound.SLING);
    assertTrue(sling.frequencyEnd() > sling.frequency(), "rising");
    assertEquals(0f, volume(port, Sound.SPEED), "below the limit, no speed tone");
    List<Float> volumes = new ArrayList<>();
    List<Float> pitches = new ArrayList<>();
    for (double s : new double[] {500, 650, 850}) {
      speed[0] = s;
      audio.update(view, List.of(), camera, FRAME);
      volumes.add(volume(port, Sound.SPEED));
      pitches.add(last(port, Sound.SPEED).pitch());
    }
    assertTrue(volumes.get(0) > 0, "heard over the limit: " + volumes);
    assertTrue(volumes.get(2) > volumes.get(1) && volumes.get(1) > volumes.get(0), "" + volumes);
    assertTrue(pitches.get(2) > pitches.get(1) && pitches.get(1) > pitches.get(0), "" + pitches);
    // Without a soft limit in the rules, no speed tone at all.
    AudioTest.Recorder free = new AudioTest.Recorder();
    AudioDirector unlimited = director(free);
    unlimited.match(1, "none", Double.POSITIVE_INFINITY);
    unlimited.update(view, List.of(), camera, FRAME);
    assertEquals(0f, volume(free, Sound.SPEED));
  }
}
