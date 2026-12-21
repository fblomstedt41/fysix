package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.force2dev.fysix2.clientcore.api.AudioPort;
import net.force2dev.fysix2.clientcore.api.Sound;
import net.force2dev.fysix2.clientcore.internal.AudioDirector;
import net.force2dev.fysix2.clientcore.internal.AudioValues;
import net.force2dev.fysix2.clientcore.internal.ClientTuning;
import net.force2dev.fysix2.clientcore.internal.SoundFiles;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.SoundDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** What is heard, by recorded calls to the sound system (W3). */
class AudioTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  /** A sound system that writes down what it is asked to do. */
  static final class Recorder implements AudioPort {
    record Call(
        String what, Sound sound, long voice, float volume, float pitch, float pan, boolean loop) {}

    final List<Call> calls = new ArrayList<>();
    final Set<Long> playing = new HashSet<>();
    Sound broken;
    Sound refused;
    Sound brokenChange;
    long next;

    /**
     * Every call stays within the port's range (`AudioPort`): volume 0 to 1, pitch 0.5 to 2, pan -1
     * to 1. A call outside it fails the test that made it.
     */
    static void inRange(Sound sound, float volume, float pitch, float pan) {
      if (!(volume >= 0 && volume <= 1 && pitch >= 0.5f && pitch <= 2 && pan >= -1 && pan <= 1)) {
        throw new AssertionError(
            sound
                + " outside the port's range: volume "
                + volume
                + ", pitch "
                + pitch
                + ", pan "
                + pan);
      }
    }

    @Override
    public long play(Sound sound, float volume, float pitch, float pan, boolean loop) {
      inRange(sound, volume, pitch, pan);
      if (sound == broken) {
        throw new IllegalStateException("no source for " + sound);
      }
      if (sound == refused) {
        return -1;
      }
      long voice = next++;
      playing.add(voice);
      calls.add(new Call("play", sound, voice, volume, pitch, pan, loop));
      return voice;
    }

    @Override
    public void change(Sound sound, long voice, float volume, float pitch, float pan) {
      inRange(sound, volume, pitch, pan);
      if (sound == brokenChange) {
        throw new IllegalStateException("no source for " + sound);
      }
      calls.add(new Call("change", sound, voice, volume, pitch, pan, false));
    }

    @Override
    public void stop(Sound sound, long voice) {
      playing.remove(voice);
      calls.add(new Call("stop", sound, voice, 0, 0, 0, false));
    }

    List<Sound> played() {
      return calls.stream().filter(c -> c.what().equals("play")).map(Call::sound).toList();
    }
  }

  /** A logger that keeps what it is told. */
  static final class Log implements System.Logger {
    final List<String> lines = new ArrayList<>();

    @Override
    public String getName() {
      return "test";
    }

    @Override
    public boolean isLoggable(Level level) {
      return true;
    }

    @Override
    public void log(Level level, ResourceBundle bundle, String message, Throwable thrown) {
      lines.add(level + " " + message);
    }

    @Override
    public void log(Level level, ResourceBundle bundle, String format, Object... params) {
      lines.add(level + " " + format);
    }

    @Override
    public void log(Level level, Supplier<String> supplier) {
      lines.add(level + " " + supplier.get());
    }
  }

  static Map<Sound, SoundDef> sounds() {
    Map<Sound, SoundDef> sounds = new EnumMap<>(Sound.class);
    for (Sound sound : Sound.values()) {
      try {
        sounds.put(sound, SoundFiles.read(ASSETS, sound));
      } catch (IOException e) {
        throw new java.io.UncheckedIOException(e);
      }
    }
    return sounds;
  }

  static AudioValues values() {
    try (java.io.InputStream in = Files.newInputStream(ASSETS.resolve(AudioValues.FILE))) {
      return AudioValues.of(Formats.readAudio(in, AudioValues.FILE), AudioValues.FILE);
    } catch (IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  static ClientTuning tuning() {
    try (java.io.InputStream in = Files.newInputStream(ASSETS.resolve("data/tuning.json"))) {
      return new ClientTuning(Formats.readTuning(in, "data/tuning.json"));
    } catch (IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  static SettingsDef volumes(double effects, double ui) {
    SettingsDef s = InputMapperTest.shipped();
    return new SettingsDef(
        s.formatVersion(),
        s.players(),
        1.0,
        effects,
        s.volumeMusic(),
        ui,
        s.fullscreen(),
        s.vsync(),
        s.effects(),
        s.predictedPath(),
        s.autoZoom(),
        s.zoom(),
        s.splitScreen(),
        s.language(),
        s.textScale());
  }

  private static final List<AudioDirector.Listener> HERE =
      List.of(new AudioDirector.Listener(0, 0, 1000));

  @Test
  @Krav("FX_R15.01")
  void everyShipHasAnEngineThatFollowsTheThrottleAndIsTheDeepestSound() {
    Recorder port = new Recorder();
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 2);
    AudioDirector audio =
        new AudioDirector(port, sounds(), tuning(), values(), volumes(1, 1), System.getLogger("t"));
    duel.frames(1);
    audio.update(duel.sim.view(), List.of(), duel.view.listeners(duel.sim.view()), 1.0 / 60);
    assertEquals(List.of(Sound.ENGINE, Sound.ENGINE), port.played(), "one engine per ship");
    AudioTest.Recorder.Call idle = port.calls.get(0);
    duel.controls.set(0, new PlayerInput(0f, 1f, 0, Float.NaN));
    duel.frames(1);
    audio.update(duel.sim.view(), List.of(), duel.view.listeners(duel.sim.view()), 1.0 / 60);
    AudioTest.Recorder.Call full =
        port.calls.stream()
            .filter(c -> c.what().equals("change") && c.voice() == idle.voice())
            .reduce((a, b) -> b)
            .orElseThrow();
    assertTrue(full.volume() > idle.volume() * 2, idle + " then " + full);
    assertTrue(full.pitch() > idle.pitch(), "higher with the throttle");
    // The engine is the deepest sound of all.
    Map<Sound, SoundDef> sounds = sounds();
    double engine =
        Math.min(sounds.get(Sound.ENGINE).frequency(), sounds.get(Sound.ENGINE).frequencyEnd());
    for (Sound sound : Sound.values()) {
      if (sound != Sound.ENGINE) {
        SoundDef def = sounds.get(sound);
        assertTrue(Math.min(def.frequency(), def.frequencyEnd()) > engine, sound.id());
      }
    }
    assertTrue(sounds.get(Sound.ENGINE).loop());
  }

  @Test
  @Krav({"FX_R15.02", "FX_R10.04.32"})
  void everyEventHasASoundOfItsOwn() throws IOException {
    Recorder port = new Recorder();
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 2);
    AudioDirector audio =
        new AudioDirector(port, sounds(), tuning(), values(), volumes(1, 1), System.getLogger("t"));
    List<SimEvent> events =
        List.of(
            new SimEvent.Fired(1, 0, "cannon", 0, 0),
            new SimEvent.Damaged(1, 1, 0, SimEvent.DamageCause.SHOT, 10, 0, 0, 0),
            new SimEvent.Damaged(1, 1, 0, SimEvent.DamageCause.SHOT, 2, 8, 0, 0),
            new SimEvent.Collided(1, SimEvent.Mover.SHIP, 0, SimEvent.Surface.WALL, "w", 0, 0, 150),
            new SimEvent.ShipsCollided(1, 0, 1, 0, 0, 90),
            new SimEvent.Exploded(1, 0, 0, 2000, 800, 60, 1000),
            new SimEvent.Landed(1, 0, SimEvent.Surface.WALL, "w", 30),
            new SimEvent.Respawned(1, 1, 1, 0, 0),
            new SimEvent.WaveBegan(1, 2, 5),
            new SimEvent.PickedUp(1, 0, "kit"));
    audio.update(duel.sim.view(), events, HERE, 0.01);
    List<Sound> heard = new ArrayList<>(port.played());
    heard.removeIf(sound -> sound == Sound.ENGINE);
    assertEquals(
        List.of(
            Sound.SHOT,
            Sound.SHIELD_HIT,
            Sound.HULL_HIT,
            Sound.CONTACT,
            Sound.BUMP,
            Sound.EXPLOSION,
            Sound.LANDING,
            Sound.RESPAWN,
            Sound.WAVE,
            Sound.PICKUP),
        heard);
    // A wave coming in concerns every player: heard from no side, at full strength.
    AudioTest.Recorder.Call wave =
        port.calls.stream().filter(c -> c.sound() == Sound.WAVE).findFirst().orElseThrow();
    assertEquals(0f, wave.pan());
    assertEquals(sounds().get(Sound.WAVE).volume(), wave.volume(), 1e-6);
    // A mission's sound is heard by its name; a piece the game lacks changes no music.
    Recorder missionPort = new Recorder();
    AudioDirector missionAudio =
        new AudioDirector(
            missionPort, sounds(), tuning(), values(), volumes(1, 1), System.getLogger("t"));
    missionAudio.update(
        duel.sim.view(),
        List.of(
            new SimEvent.MissionSound(1, "explosion", false),
            new SimEvent.MissionSound(1, "tension", true),
            new SimEvent.MissionSound(1, "no-such-sound", false)),
        HERE,
        0.01);
    List<Sound> mission = new ArrayList<>(missionPort.played());
    mission.removeIf(sound -> sound == Sound.ENGINE);
    assertEquals(List.of(Sound.EXPLOSION), mission);
    // No two sounds share a file, and no two files sound alike.
    Set<String> contents = new HashSet<>();
    for (Sound sound : Sound.values()) {
      byte[] wav = Files.readAllBytes(ASSETS.resolve("sounds/" + sound.id() + ".wav"));
      assertTrue(contents.add(java.util.HexFormat.of().formatHex(wav)), sound.id());
    }
  }

  @Test
  void aShipRestingOnAnotherIsNotHeard() {
    // The physics judge's N16: a ship resting on another touches it in every step. Like a ship
    // resting on a wall, a bump that slow is not heard; a real one is.
    Recorder port = new Recorder();
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 2);
    AudioDirector audio =
        new AudioDirector(port, sounds(), tuning(), values(), volumes(1, 1), System.getLogger("t"));
    List<SimEvent> resting = List.of(new SimEvent.ShipsCollided(1, 0, 1, 0, 0, 0.3));
    for (int step = 0; step < 120; step++) {
      audio.update(duel.sim.view(), resting, HERE, 1.0 / 120);
    }
    assertFalse(port.played().contains(Sound.BUMP), "a second of resting was heard");
    audio.update(duel.sim.view(), List.of(new SimEvent.ShipsCollided(1, 0, 1, 0, 0, 90)), HERE, 0);
    assertTrue(port.played().contains(Sound.BUMP), "a real bump is heard");
  }

  @Test
  void aShipThatLandsAgainAndAgainInAPileIsHeardOnce() {
    // The playtest leader's F1: a ship at the bottom of a pile is pushed off the floor and lands
    // again every other step. That is heard once; a landing after a while is heard again.
    Recorder port = new Recorder();
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 2);
    AudioDirector audio =
        new AudioDirector(port, sounds(), tuning(), values(), volumes(1, 1), System.getLogger("t"));
    List<SimEvent> landing = List.of(new SimEvent.Landed(1, 0, SimEvent.Surface.WALL, "w", 0.3));
    for (int step = 0; step < 120; step++) {
      audio.update(duel.sim.view(), step % 2 == 0 ? landing : List.of(), HERE, 1.0 / 120);
    }
    assertEquals(1, port.played().stream().filter(s -> s == Sound.LANDING).count());
    audio.update(duel.sim.view(), List.of(), HERE, 2);
    audio.update(duel.sim.view(), landing, HERE, 1.0 / 120);
    assertEquals(2, port.played().stream().filter(s -> s == Sound.LANDING).count());
  }

  @Test
  @Krav("FX_R15.02")
  void aHullOrATankRunningLowIsWarnedOfOnce() {
    // Two fighters 300 e apart in open space; the second fires at the first.
    net.force2dev.fysix2.format.api.LevelDef level =
        new net.force2dev.fysix2.format.api.LevelDef(
            net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
            "open",
            20_000,
            20_000,
            List.of(),
            List.of(),
            List.of(),
            List.of(
                new net.force2dev.fysix2.format.api.SpawnDef(10_000, 10_000, 0),
                new net.force2dev.fysix2.format.api.SpawnDef(10_300, 10_000, 180)),
            new net.force2dev.fysix2.format.api.Point(0, 0),
            false);
    net.force2dev.fysix2.format.api.ShipDef fighter =
        GameViewTest.read(
            "data/ships/fighter.json", net.force2dev.fysix2.format.api.Formats::readShip);
    net.force2dev.fysix2.sim.api.Simulation sim =
        net.force2dev.fysix2.sim.api.Simulations.create(
            new net.force2dev.fysix2.sim.api.MatchSetup(
                level,
                GameViewTest.read(
                    "data/tuning.json", net.force2dev.fysix2.format.api.Formats::readTuning),
                GameViewTest.read(
                    "data/rules/modern.json", net.force2dev.fysix2.format.api.Formats::readRules),
                List.of(
                    GameViewTest.read(
                        "data/weapons/cannon.json",
                        net.force2dev.fysix2.format.api.Formats::readWeapon),
                    GameViewTest.read(
                        "data/weapons/bomb.json",
                        net.force2dev.fysix2.format.api.Formats::readWeapon)),
                List.of(
                    new net.force2dev.fysix2.sim.api.Pilot(fighter, 0, 3),
                    new net.force2dev.fysix2.sim.api.Pilot(fighter, 1, 3)),
                0L));
    Recorder port = new Recorder();
    AudioDirector audio =
        new AudioDirector(port, sounds(), tuning(), values(), volumes(1, 1), System.getLogger("t"));
    List<AudioDirector.Listener> camera = List.of(new AudioDirector.Listener(10_150, 10_000, 1000));
    List<PlayerInput> inputs =
        List.of(PlayerInput.NONE, new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN));
    for (int f = 0; f < 60 * 30 && sim.view().status(0).hull() >= 30; f++) {
      List<SimEvent> events = new ArrayList<>();
      for (int s = 0; s < 2; s++) {
        sim.step(
            new net.force2dev.fysix2.sim.api.TickInput(sim.tick(), inputs, List.of()), events::add);
      }
      audio.update(sim.view(), events, camera, 1.0 / 60);
    }
    assertTrue(sim.view().status(0).hull() < 30, "the hull ran low");
    for (int f = 0; f < 30; f++) {
      audio.update(sim.view(), List.of(), camera, 1.0 / 60);
    }
    assertEquals(1, port.played().stream().filter(s -> s == Sound.LOW_HULL).count(), "once");
  }

  @Test
  @Krav("FX_R15.03")
  void soundsArePlacedLeftOrRightAndAreQuieterFarFromTheCamera() {
    assertTrue(AudioDirectorProbe.pan(500, 0, HERE) > 0.4);
    assertTrue(AudioDirectorProbe.pan(-500, 0, HERE) < -0.4);
    assertEquals(0.0, AudioDirectorProbe.pan(0, 300, HERE), 1e-9);
    assertEquals(1.0, AudioDirectorProbe.reach(800, 0, HERE), "within the view, full");
    double farther = AudioDirectorProbe.reach(2000, 0, HERE);
    assertTrue(farther > 0 && farther < 1, "beyond the view, quieter: " + farther);
    assertEquals(0.0, AudioDirectorProbe.reach(3500, 0, HERE), "three views away, silent");
    // With two panes, the nearest camera decides.
    List<AudioDirector.Listener> two =
        List.of(
            new AudioDirector.Listener(0, 0, 1000), new AudioDirector.Listener(10_000, 0, 1000));
    assertEquals(1.0, AudioDirectorProbe.reach(9500, 0, two));
  }

  @Test
  @Krav("FX_R15.07")
  void effectsAndInterfaceHaveVolumesOfTheirOwn() {
    Recorder port = new Recorder();
    AudioDirector quietEffects =
        new AudioDirector(port, sounds(), tuning(), values(), volumes(0, 1), System.getLogger("t"));
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 2);
    quietEffects.update(
        duel.sim.view(), List.of(new SimEvent.Fired(1, 0, "cannon", 0, 0)), HERE, 0.01);
    quietEffects.ui(Sound.MENU_MOVE);
    assertFalse(port.played().contains(Sound.SHOT), "effects at nothing");
    assertTrue(port.played().contains(Sound.MENU_MOVE));
    Recorder other = new Recorder();
    AudioDirector quietMenus =
        new AudioDirector(
            other, sounds(), tuning(), values(), volumes(1, 0), System.getLogger("t"));
    quietMenus.ui(Sound.MENU_MOVE);
    quietMenus.update(
        duel.sim.view(), List.of(new SimEvent.Fired(1, 0, "cannon", 0, 0)), HERE, 0.01);
    assertFalse(other.played().contains(Sound.MENU_MOVE));
    assertTrue(other.played().contains(Sound.SHOT));
  }

  @Test
  @Krav("FX_R15.08")
  void thirtyTwoSoundsPlayAtOnceAndTheLeastImportantGivesWay() {
    Recorder port = new Recorder();
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 2);
    AudioDirector audio =
        new AudioDirector(port, sounds(), tuning(), values(), volumes(1, 1), System.getLogger("t"));
    List<SimEvent> shots = new ArrayList<>();
    for (int i = 0; i < 40; i++) {
      shots.add(new SimEvent.Fired(1, 0, "cannon", 0, 0));
    }
    audio.update(duel.sim.view(), shots, HERE, 0.001);
    assertEquals(32, audio.playing(), "every voice taken, no more");
    assertEquals(32, port.playing.size());
    // An explosion matters more than a shot: a shot gives way.
    audio.update(
        duel.sim.view(), List.of(new SimEvent.Exploded(1, 0, 0, 2000, 800, 60, 1000)), HERE, 0.001);
    assertTrue(port.played().contains(Sound.EXPLOSION));
    assertTrue(
        port.calls.stream().anyMatch(c -> c.what().equals("stop") && c.sound() == Sound.SHOT));
    assertEquals(32, audio.playing());
    // Ended sounds free their voices.
    audio.update(duel.sim.view(), List.of(), HERE, 2.0);
    assertTrue(audio.playing() <= 2, "only the engines are left: " + audio.playing());
  }

  @Test
  @Krav("FX_R14.13")
  void aLargerExplosionIsHeardDeeperAndFartherAway() throws IOException {
    TuningSet tuning;
    try (java.io.InputStream in = Files.newInputStream(ASSETS.resolve("data/tuning.json"))) {
      tuning = Formats.readTuning(in, "data/tuning.json");
    }
    // The three sizes of wave that a destroyed object sets off by its mass (FX_R14.05).
    double[] impulses = {
      tuning.value("wave.smallImpulse"),
      tuning.value("wave.mediumImpulse"),
      tuning.value("wave.largeImpulse")
    };
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 2);
    float[] pitch = new float[3];
    float[] far = new float[3];
    for (int k = 0; k < 3; k++) {
      for (double x : new double[] {0, 2500}) {
        Recorder port = new Recorder();
        AudioDirector audio =
            new AudioDirector(
                port, sounds(), tuning(), values(), volumes(1, 1), System.getLogger("t"));
        audio.update(
            duel.sim.view(),
            List.of(new SimEvent.Exploded(1, x, 0, impulses[k], 800, 60, 1000)),
            HERE,
            0.001);
        Recorder.Call call =
            port.calls.stream()
                .filter(c -> c.sound() == Sound.EXPLOSION)
                .findFirst()
                .orElse(new Recorder.Call("none", Sound.EXPLOSION, -1, 0, 1, 0, false));
        if (x == 0) {
          pitch[k] = call.pitch();
        } else {
          far[k] = call.volume();
        }
      }
    }
    for (int k = 1; k < 3; k++) {
      assertTrue(pitch[k] < pitch[k - 1], "deeper: " + java.util.Arrays.toString(pitch));
      assertTrue(far[k] > far[k - 1], "heard farther: " + java.util.Arrays.toString(far));
    }
  }

  @Test
  @Krav("FX_R15.09")
  void aFailingSoundIsLoggedAndTheGameGoesOn() {
    Recorder port = new Recorder();
    port.broken = Sound.SHOT;
    Log log = new Log();
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 2);
    AudioDirector audio = new AudioDirector(port, sounds(), tuning(), values(), volumes(1, 1), log);
    List<SimEvent> events =
        List.of(
            new SimEvent.Fired(1, 0, "cannon", 0, 0),
            new SimEvent.Fired(2, 0, "cannon", 0, 0),
            new SimEvent.Exploded(2, 0, 0, 2000, 800, 60, 1000));
    audio.update(duel.sim.view(), events, HERE, 0.01);
    assertEquals(1, log.lines.size(), log.lines.toString());
    assertTrue(log.lines.get(0).startsWith("ERROR ljud: shot"), log.lines.get(0));
    assertTrue(port.played().contains(Sound.EXPLOSION), "the other sounds still play");
  }

  @Test
  @Krav({"FX_R15.10", "FX_R15.11"})
  void everySoundIsAFileMadeFromItsParameterFile() throws IOException {
    for (Sound sound : Sound.values()) {
      Path wav = ASSETS.resolve("sounds/" + sound.id() + ".wav");
      assertTrue(Files.exists(wav), wav.toString());
      SoundDef def = SoundFiles.read(ASSETS, sound);
      assertEquals(sound.id(), def.id());
      assertArrayEquals(
          SoundFiles.make(ASSETS, sound),
          Files.readAllBytes(wav),
          sound.id() + ".wav is not what its parameters make; run ./gradlew sounds");
    }
  }

  @Test
  @Krav("FX_R15.12")
  void theInventoryListsEveryFileTheGameShipsWith() throws IOException {
    String inventory = Files.readString(ASSETS.resolve("../docs/material.md"));
    List<String> missing = new ArrayList<>();
    try (Stream<Path> files = Files.walk(ASSETS)) {
      for (Path file : files.filter(Files::isRegularFile).toList()) {
        String name = ASSETS.relativize(file).toString().replace(java.io.File.separatorChar, '/');
        if (!inventory.contains("`" + name + "`")) {
          missing.add(name);
        }
      }
    }
    assertEquals(List.of(), missing, "files missing in docs/material.md");
  }

  @Test
  @Krav("FX_R15.07")
  void theVolumeOfEverythingScalesEverySound() {
    Recorder full = new Recorder();
    Recorder half = new Recorder();
    SettingsDef s = InputMapperTest.shipped();
    SettingsDef halfAll =
        new SettingsDef(
            s.formatVersion(),
            s.players(),
            0.5,
            1.0,
            s.volumeMusic(),
            1.0,
            s.fullscreen(),
            s.vsync(),
            s.effects(),
            s.predictedPath(),
            s.autoZoom(),
            s.zoom(),
            s.splitScreen(),
            s.language(),
            s.textScale());
    new AudioDirector(full, sounds(), tuning(), values(), volumes(1, 1), System.getLogger("t"))
        .ui(Sound.MENU_MOVE);
    new AudioDirector(half, sounds(), tuning(), values(), halfAll, System.getLogger("t"))
        .ui(Sound.MENU_MOVE);
    assertEquals(full.calls.get(0).volume() / 2, half.calls.get(0).volume(), 1e-6);
    // In a match: an effect, the engine and the music each at half (FX_R15.07, "allt").
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 1);
    duel.frames(1);
    Recorder[] ports = {new Recorder(), new Recorder()};
    SettingsDef[] settings = {volumes(1, 1), halfAll};
    for (int i = 0; i < 2; i++) {
      AudioDirector audio =
          new AudioDirector(
              ports[i], sounds(), tuning(), values(), settings[i], System.getLogger("t"));
      audio.match(1, "orbit", Double.POSITIVE_INFINITY);
      var ship = duel.sim.view().ship(0);
      audio.update(
          duel.sim.view(),
          List.of(new SimEvent.Fired(1, 0, "cannon", ship.x(), ship.y())),
          duel.view.listeners(duel.sim.view()),
          1.0 / 60);
    }
    for (Sound sound : List.of(Sound.SHOT, Sound.ENGINE, Sound.MUSIC_ORBIT_CALM)) {
      float whole = firstPlay(ports[0], sound).volume();
      assertTrue(whole > 0, sound + " heard");
      assertEquals(whole / 2, firstPlay(ports[1], sound).volume(), 1e-6, sound.id());
    }
  }

  private static Recorder.Call firstPlay(Recorder port, Sound sound) {
    return port.calls.stream()
        .filter(c -> c.what().equals("play") && c.sound() == sound)
        .findFirst()
        .orElseThrow();
  }

  @Test
  @Krav("FX_R15.09")
  void aSoundTheSystemRefusesWithoutThrowingIsLoggedToo() {
    Recorder port = new Recorder();
    port.refused = Sound.MENU_MOVE;
    Log log = new Log();
    AudioDirector audio = new AudioDirector(port, sounds(), tuning(), values(), volumes(1, 1), log);
    audio.ui(Sound.MENU_MOVE);
    audio.ui(Sound.MENU_MOVE);
    assertEquals(1, log.lines.size(), log.lines.toString());
    assertTrue(log.lines.get(0).startsWith("ERROR"), "as an error: " + log.lines.get(0));
    assertTrue(log.lines.get(0).contains("menu-move"), log.lines.get(0));
  }

  @Test
  @Krav("FX_R15.01")
  void theEngineIsTheDeepestSoundAtEveryThrottleWithTheAfterburnerToo() {
    Recorder port = new Recorder();
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 2);
    AudioDirector audio =
        new AudioDirector(port, sounds(), tuning(), values(), volumes(1, 1), System.getLogger("t"));
    duel.controls.set(0, new PlayerInput(0f, 1f, PlayerInput.BUTTON_ABILITY, Float.NaN));
    float highest = 0;
    boolean lit = false;
    for (int f = 0; f < 30; f++) {
      duel.frames(1);
      lit |= duel.sim.view().status(0).afterburner();
      audio.update(duel.sim.view(), List.of(), duel.view.listeners(duel.sim.view()), 1.0 / 60);
      for (Recorder.Call call : port.calls) {
        if (call.sound() == Sound.ENGINE) {
          highest = Math.max(highest, call.pitch());
        }
      }
    }
    assertTrue(lit, "the afterburner was lit");
    Map<Sound, SoundDef> sounds = sounds();
    SoundDef engine = sounds.get(Sound.ENGINE);
    double top = Math.max(engine.frequency(), engine.frequencyEnd()) * highest;
    for (Sound sound : Sound.values()) {
      SoundDef def = sounds.get(sound);
      if (sound != Sound.ENGINE) {
        assertTrue(
            Math.min(def.frequency(), def.frequencyEnd()) > top,
            sound.id() + " is not above the engine at full throttle, " + top + " Hz");
      }
    }
  }

  @Test
  @Krav("FX_R15.03")
  void aSoundAtAnEventIsPlayedToTheSideItHappenedOnAndQuieterFarAway() {
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 2);
    float[] right = shotAt(duel, 500);
    float[] left = shotAt(duel, -500);
    float[] far = shotAt(duel, 2000);
    assertTrue(right[1] > 0.4, "to the right: " + right[1]);
    assertTrue(left[1] < -0.4, "to the left: " + left[1]);
    assertTrue(far[0] < right[0] * 0.9, "quieter far away: " + far[0] + " against " + right[0]);
  }

  /** The volume and pan a shot fired at a distance to the side of the camera is played with. */
  private static float[] shotAt(GameViewTest.Duel duel, double x) {
    Recorder port = new Recorder();
    AudioDirector audio =
        new AudioDirector(port, sounds(), tuning(), values(), volumes(1, 1), System.getLogger("t"));
    audio.update(duel.sim.view(), List.of(new SimEvent.Fired(1, 0, "cannon", x, 0)), HERE, 0.001);
    Recorder.Call shot =
        port.calls.stream().filter(c -> c.sound() == Sound.SHOT).findFirst().orElseThrow();
    return new float[] {shot.volume(), shot.pan()};
  }

  @Test
  @Krav("FX_R15.08")
  void whenEveryVoiceIsTakenTheLeastImportantSoundGivesWayNotAMoreImportantOne() {
    Recorder port = new Recorder();
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 2);
    AudioDirector audio =
        new AudioDirector(port, sounds(), tuning(), values(), volumes(1, 1), System.getLogger("t"));
    // Two explosions and thirty shots take every voice.
    List<SimEvent> events = new ArrayList<>();
    events.add(new SimEvent.Exploded(1, 0, 0, 2000, 800, 60, 1000));
    events.add(new SimEvent.Exploded(1, 0, 0, 2000, 800, 60, 1000));
    for (int i = 0; i < 30; i++) {
      events.add(new SimEvent.Fired(1, 0, "cannon", 0, 0));
    }
    audio.update(duel.sim.view(), events, HERE, 0.001);
    assertEquals(32, audio.playing());
    // A third explosion: a shot gives way, never one of the explosions.
    audio.update(
        duel.sim.view(), List.of(new SimEvent.Exploded(2, 0, 0, 2000, 800, 60, 1000)), HERE, 0.001);
    List<Sound> stopped =
        port.calls.stream().filter(c -> c.what().equals("stop")).map(Recorder.Call::sound).toList();
    assertEquals(List.of(Sound.SHOT), stopped);
    assertEquals(3, port.played().stream().filter(s -> s == Sound.EXPLOSION).count());
  }

  @Test
  @Krav({"FX_R15.01", "FX_R15.03"})
  void theEngineLoopsWithoutABreakAndIsHeardOnTheSideItsShipIsOn() {
    Recorder port = new Recorder();
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 2);
    AudioDirector audio =
        new AudioDirector(port, sounds(), tuning(), values(), volumes(1, 1), System.getLogger("t"));
    // A camera far to the left of both ships: every engine is to the right.
    var ship = duel.sim.view().ship(0);
    List<AudioDirector.Listener> left =
        List.of(new AudioDirector.Listener(ship.x() - 900, ship.y(), 1000));
    duel.frames(1);
    audio.update(duel.sim.view(), List.of(), left, 1.0 / 60);
    Recorder.Call started = port.calls.get(0);
    assertEquals(Sound.ENGINE, started.sound());
    assertTrue(started.loop(), "the engine loops");
    duel.frames(1);
    audio.update(duel.sim.view(), List.of(), left, 1.0 / 60);
    Recorder.Call changed =
        port.calls.stream()
            .filter(c -> c.what().equals("change") && c.voice() == started.voice())
            .reduce((a, b) -> b)
            .orElseThrow();
    assertTrue(changed.pan() > 0.4, "to the right while it plays: " + changed.pan());
  }

  @Test
  @Krav("FX_R15.03")
  void aSoundFarAboveOrBelowTheCameraIsQuieterToo() {
    assertEquals(1.0, AudioDirectorProbe.reach(0, 800, HERE), "within the view, full");
    double above = AudioDirectorProbe.reach(0, 2000, HERE);
    assertTrue(above > 0 && above < 1, "above the view, quieter: " + above);
    assertEquals(0.0, AudioDirectorProbe.reach(0, -3500, HERE), "three views below, silent");
  }

  @Test
  @Krav("FX_R15.09")
  void anEngineThatCannotBeChangedIsLoggedAsAnError() {
    Recorder port = new Recorder();
    port.brokenChange = Sound.ENGINE;
    Log log = new Log();
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 2);
    AudioDirector audio = new AudioDirector(port, sounds(), tuning(), values(), volumes(1, 1), log);
    for (int f = 0; f < 3; f++) {
      duel.frames(1);
      audio.update(duel.sim.view(), List.of(), HERE, 1.0 / 60);
    }
    assertFalse(log.lines.isEmpty(), "logged");
    assertTrue(log.lines.get(0).startsWith("ERROR"), "as an error: " + log.lines.get(0));
  }

  @Test
  @Krav("FX_R15.09")
  void eachSoundThatFailsIsLoggedOnceAndEveryOneOfThem() {
    Recorder port = new Recorder();
    port.broken = Sound.SHOT;
    port.refused = Sound.MENU_MOVE;
    Log log = new Log();
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 2);
    AudioDirector audio = new AudioDirector(port, sounds(), tuning(), values(), volumes(1, 1), log);
    for (int k = 0; k < 3; k++) {
      audio.update(duel.sim.view(), List.of(new SimEvent.Fired(1, 0, "cannon", 0, 0)), HERE, 0.01);
      audio.ui(Sound.MENU_MOVE);
    }
    assertEquals(2, log.lines.size(), log.lines.toString());
    assertTrue(log.lines.stream().anyMatch(l -> l.contains("shot")), log.lines.toString());
    assertTrue(log.lines.stream().anyMatch(l -> l.contains("menu-move")), log.lines.toString());
  }

  /** The weapons the game has: the files under {@code data/weapons}, by their names. */
  private static List<String> weaponIds() throws IOException {
    try (Stream<Path> files = Files.list(ASSETS.resolve("data/weapons"))) {
      return files
          .map(file -> file.getFileName().toString())
          .filter(name -> name.endsWith(".json"))
          .map(name -> name.substring(0, name.length() - ".json".length()))
          .sorted()
          .toList();
    }
  }

  @Test
  @Krav("FX_R15.02")
  void eachWeaponIsHeardWithAShotOfItsOwn() throws IOException {
    GameViewTest.Duel duel = new GameViewTest.Duel("grottan", "modern", 2);
    Map<String, Sound> heard = new java.util.TreeMap<>();
    for (String weapon : weaponIds()) {
      // Shrapnel is the pieces an explosion throws out: no ship and no turret fires it.
      if (weapon.equals("shrapnel")) {
        continue;
      }
      for (boolean turret : new boolean[] {false, true}) {
        Recorder port = new Recorder();
        AudioDirector audio =
            new AudioDirector(
                port, sounds(), tuning(), values(), volumes(1, 1), System.getLogger("t"));
        SimEvent fired =
            turret
                ? new SimEvent.TurretFired(1, "tornet", weapon, 0, 0)
                : new SimEvent.Fired(1, 0, weapon, 0, 0);
        audio.update(duel.sim.view(), List.of(fired), HERE, 0.01);
        List<Sound> played = new ArrayList<>(port.played());
        played.removeIf(sound -> sound == Sound.ENGINE);
        assertEquals(1, played.size(), weapon + ": " + played);
        Sound before = heard.put(weapon, played.get(0));
        assertTrue(before == null || before == played.get(0), weapon + ": the same from a turret");
      }
    }
    assertTrue(
        heard
            .keySet()
            .containsAll(List.of("spreader", "rocket", "missile", "laser", "bomb", "mine")),
        heard.toString());
    assertEquals(Sound.SHOT, heard.get("cannon"), "the cannon's is the shot");
    for (Map.Entry<String, Sound> weapon : heard.entrySet()) {
      if (!weapon.getKey().equals("cannon")) {
        assertTrue(
            weapon.getValue() != Sound.SHOT,
            weapon.getKey() + " borrows the cannon's shot: " + heard);
      }
    }
    assertEquals(
        heard.size(), new HashSet<>(heard.values()).size(), "no two weapons share one: " + heard);
  }

  /** A level with a pad that fills tanks, and a ship that starts over it. */
  private static final String PAD =
      """
      { "formatVersion" : 6, "name" : "Plattan", "width" : 2000, "height" : 2000,
        "walls" : [ ], "bodies" : [ ], "freeBodies" : [ ],
        "spawns" : [ { "x" : 1000, "y" : 1040, "headingDegrees" : 90 } ],
        "uniformGravity" : { "x" : 0, "y" : -60 }, "deadlyWalls" : false,
        "description" : "Ett prov", "builder" : "Provet", "edge" : "wall", "drag" : 0,
        "fuel" : "plenty", "modes" : [ "duel" ], "gravityRole" : "none",
        "minView" : 180, "maxView" : 2400, "gravityPoints" : [ ],
        "pads" : [ { "id" : "macken", "x" : 1000, "y" : 1000, "width" : 160, "team" : -1,
          "services" : [ "fuel" ] } ],
        "zones" : [ ], "gates" : [ ], "turrets" : [ ], "pickups" : [ ], "containers" : [ ],
        "mines" : [ ], "enemies" : [ ], "paths" : [ ], "waves" : [ ] }
      """;

  /** A match of the shipped files on a level, one pilot per ship class given. */
  private static net.force2dev.fysix2.sim.api.Simulation match(
      net.force2dev.fysix2.format.api.LevelDef level, String... classes) {
    List<net.force2dev.fysix2.sim.api.Pilot> pilots = new ArrayList<>();
    for (int i = 0; i < classes.length; i++) {
      pilots.add(
          new net.force2dev.fysix2.sim.api.Pilot(
              GameViewTest.read("data/ships/" + classes[i] + ".json", Formats::readShip), i, 3));
    }
    List<net.force2dev.fysix2.format.api.WeaponDef> weapons = new ArrayList<>();
    for (String weapon : List.of("cannon", "bomb", "spreader", "missile", "shrapnel")) {
      weapons.add(GameViewTest.read("data/weapons/" + weapon + ".json", Formats::readWeapon));
    }
    return net.force2dev.fysix2.sim.api.Simulations.create(
        new net.force2dev.fysix2.sim.api.MatchSetup(
            level,
            GameViewTest.read("data/tuning.json", Formats::readTuning),
            GameViewTest.read("data/rules/modern.json", Formats::readRules),
            weapons,
            pilots,
            0L));
  }

  /** A frame of a match: two steps with the inputs, heard. */
  private static void frame(
      net.force2dev.fysix2.sim.api.Simulation sim,
      List<PlayerInput> inputs,
      AudioDirector audio,
      List<AudioDirector.Listener> camera) {
    List<SimEvent> events = new ArrayList<>();
    for (int s = 0; s < 2; s++) {
      sim.step(
          new net.force2dev.fysix2.sim.api.TickInput(sim.tick(), inputs, List.of()), events::add);
    }
    audio.update(sim.view(), events, camera, 1.0 / 60);
  }

  @Test
  @Krav("FX_R15.02")
  void aShipFillingItsTankOnAPadIsHeardUntilTheTankIsFull() {
    net.force2dev.fysix2.sim.api.Simulation sim =
        match(
            Formats.readLevel(
                new java.io.ByteArrayInputStream(
                    PAD.getBytes(java.nio.charset.StandardCharsets.UTF_8)),
                "plattan.json"),
            "fighter");
    double tank = GameViewTest.read("data/ships/fighter.json", Formats::readShip).fuel();
    Recorder port = new Recorder();
    AudioDirector audio =
        new AudioDirector(port, sounds(), tuning(), values(), volumes(1, 1), System.getLogger("t"));
    List<AudioDirector.Listener> camera = List.of(new AudioDirector.Listener(1000, 1000, 1000));
    // Up from the pad for a second, burning fuel, and down again slowly, the engine holding the
    // fall back; landed, the pad fills the tank.
    List<PlayerInput> up = List.of(new PlayerInput(0f, 1f, 0, Float.NaN));
    List<PlayerInput> none = List.of(PlayerInput.NONE);
    double heardAt = Double.NaN;
    boolean landedWhenHeard = false;
    double stoppedAt = Double.NaN;
    for (int f = 0; f < 60 * 30 && Double.isNaN(stoppedAt); f++) {
      boolean braking = f >= 60 && sim.view().ship(0).velocityY() < -30;
      frame(sim, f < 60 || braking ? up : none, audio, camera);
      if (f < 60) {
        assertFalse(port.played().contains(Sound.REFUEL), "not heard while the tank empties");
      }
      if (Double.isNaN(heardAt) && port.played().contains(Sound.REFUEL)) {
        heardAt = sim.view().status(0).fuel();
        landedWhenHeard = sim.view().ship(0).landed();
      }
      if (port.calls.stream().anyMatch(c -> c.what().equals("stop") && c.sound() == Sound.REFUEL)) {
        stoppedAt = sim.view().status(0).fuel();
      }
    }
    assertTrue(landedWhenHeard, "heard once the ship stands on the pad, at fuel " + heardAt);
    assertTrue(heardAt < tank - 0.5, "heard as the filling begins: " + heardAt);
    assertEquals(tank, stoppedAt, 1e-6, "heard until the tank is full");
    assertEquals(
        1, port.played().stream().filter(s -> s == Sound.REFUEL).count(), "one tone throughout");
    Recorder.Call tone =
        port.calls.stream().filter(c -> c.sound() == Sound.REFUEL).findFirst().orElseThrow();
    assertTrue(tone.loop(), "a tone that runs while the tank fills");
  }

  @Test
  @Krav("FX_R15.02")
  void aHomingMissileIsHeardSeekingWhileItFlies() {
    // A scout and a fighter in open space; the scout fires its second weapon, a homing missile.
    net.force2dev.fysix2.format.api.LevelDef open =
        new net.force2dev.fysix2.format.api.LevelDef(
            net.force2dev.fysix2.format.api.FormatVersion.LEVEL,
            "open",
            20_000,
            20_000,
            List.of(),
            List.of(),
            List.of(),
            List.of(
                new net.force2dev.fysix2.format.api.SpawnDef(10_000, 10_000, 0),
                new net.force2dev.fysix2.format.api.SpawnDef(10_600, 10_300, 180)),
            new net.force2dev.fysix2.format.api.Point(0, 0),
            false);
    net.force2dev.fysix2.sim.api.Simulation sim = match(open, "scout", "fighter");
    Recorder port = new Recorder();
    AudioDirector audio =
        new AudioDirector(port, sounds(), tuning(), values(), volumes(1, 1), System.getLogger("t"));
    List<AudioDirector.Listener> camera = List.of(new AudioDirector.Listener(10_300, 10_000, 1000));
    List<PlayerInput> still = List.of(PlayerInput.NONE, PlayerInput.NONE);
    for (int f = 0; f < 30; f++) {
      frame(sim, still, audio, camera);
    }
    assertFalse(port.played().contains(Sound.MISSILE_FLIGHT), "nothing seeks yet");
    frame(
        sim,
        List.of(new PlayerInput(0f, 0f, PlayerInput.BUTTON_SECONDARY, Float.NaN), PlayerInput.NONE),
        audio,
        camera);
    assertTrue(port.played().contains(Sound.SHOT_MISSILE), "the launch: " + port.played());
    assertEquals(1, sim.view().shotCount(), "one missile in flight");
    assertTrue(port.played().contains(Sound.MISSILE_FLIGHT), "and its seeking: " + port.played());
    Recorder.Call seeking =
        port.calls.stream()
            .filter(c -> c.sound() == Sound.MISSILE_FLIGHT)
            .findFirst()
            .orElseThrow();
    assertTrue(seeking.loop() && seeking.volume() > 0, seeking.toString());
    assertTrue(seeking.pan() < 0, "from the missile's side, left of the camera: " + seeking);
    // Heard until it is gone, and then no more.
    java.util.function.BooleanSupplier stopped =
        () ->
            port.calls.stream()
                .anyMatch(c -> c.what().equals("stop") && c.sound() == Sound.MISSILE_FLIGHT);
    for (int f = 0; f < 60 * 8 && sim.view().shotCount() > 0; f++) {
      frame(sim, still, audio, camera);
      assertEquals(
          sim.view().shotCount() == 0, stopped.getAsBoolean(), "heard while it flies, frame " + f);
    }
    assertEquals(0, sim.view().shotCount(), "the missile has hit or burnt out");
    assertTrue(stopped.getAsBoolean(), "stopped with the missile gone");
  }
}
