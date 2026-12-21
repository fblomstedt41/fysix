package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.force2dev.fysix2.clientcore.api.AudioPort;
import net.force2dev.fysix2.clientcore.api.Sound;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MusicDef;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.SoundDef;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WaveState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Decides what is heard (FX_R15.01–FX_R15.09): a sound for each event, an engine for each ship that
 * follows its throttle, placed left or right and quieter with distance from the nearest camera, at
 * the volume of its kind. When every voice is taken, the least important sound gives way to a more
 * important one.
 *
 * <p>Since W9 (docs/adr/0101) also, in a match: the gravity tone, which grows with the strongest
 * pull on a player's ship (FX_R15.04); a thump when a pressure wave passes a camera, and the rest
 * of the sound lowered in volume and pitch for a moment (FX_R15.05); a rising tone after a sling
 * and as a player's ship goes over the soft limit of speed (FX_R14.15); and the music of the level,
 * in three layers that follow the situation, which a mission can change (FX_R15.06, FX_R10.04.32).
 * The music and the two tones play outside the 32 voices of the effects.
 *
 * <p>Since release 1.0 (docs/adr/0134) also: each weapon's own shot, a pickup, a tone while a
 * landed ship's tank fills on a pad, and a tone while a homing missile seeks. The two tones play
 * outside the voices too, only while they are heard.
 */
public final class AudioDirector {

  /** The most sounds heard at once (FX_R15.08). The window program has more sources than this. */
  public static final int VOICES = 32;

  /** How a weapon's own shot is named: {@code shot-<weapon>} (docs/adr/0134). */
  private static final String SHOT_OF = "shot-";

  /** How a weapon's own sound in flight is named: {@code flight-<weapon>} (docs/adr/0134). */
  private static final String FLIGHT_OF = "flight-";

  /** The sounds of weapons in flight. */
  private static final List<Sound> FLIGHTS =
      Arrays.stream(Sound.values()).filter(s -> s.id().startsWith(FLIGHT_OF)).toList();

  /** The lowest and highest pitch the sound system plays. */
  private static final double LOWEST_PITCH = 0.5;

  private static final double HIGHEST_PITCH = 2;

  /**
   * Where a camera is, and how far it sees to the side.
   *
   * @param x x of the camera's middle
   * @param y y of the camera's middle
   * @param halfWidth how far it sees from the middle to the side, in e
   */
  public record Listener(double x, double y, double halfWidth) {}

  /**
   * A sound playing in one of the voices.
   *
   * @param volume its volume before a passing wave lowers it
   * @param pitch its pitch before a passing wave lowers it
   * @param ducked true when a passing wave lowers it
   */
  private record Voice(
      Sound sound,
      long id,
      int priority,
      double endsAt,
      int engineOf,
      double volume,
      double pitch,
      double pan,
      boolean ducked) {}

  /** The three layers of a piece of music that play, and how loud the piece is while it fades. */
  private static final class Playing {
    final Sound[] layers = new Sound[MusicDef.LAYERS.size()];
    final long[] voices = new long[MusicDef.LAYERS.size()];
    double level = 1;

    Playing(String piece) {
      for (int i = 0; i < layers.length; i++) {
        layers[i] = MusicSynth.sound(piece, MusicDef.LAYERS.get(i));
        voices[i] = -1;
      }
    }
  }

  private final AudioPort port;
  private final Map<Sound, SoundDef> sounds;

  /** The client's values, for the size of explosions. */
  private final ClientTuning tuning;

  /** The sound's own values (docs/adr/0101). */
  private final AudioValues values;

  private final System.Logger logger;
  private final Set<Sound> failed = EnumSet.noneOf(Sound.class);
  private final List<Voice> voices = new ArrayList<>();
  private SettingsDef settings;
  private double clock;
  private boolean[] warnedHull = new boolean[0];
  private boolean[] warnedFuel = new boolean[0];
  private double[] landedAt = new double[0];

  /** The players of the match: its first slots. None outside a match. */
  private int players;

  /** The soft limit of speed of the match's rules; infinite when they have none. */
  private double softCap = Double.POSITIVE_INFINITY;

  /** The voices of the gravity tone and the speed tone; -1 while they do not play. */
  private long gravityVoice = -1;

  private long speedVoice = -1;

  /** The voice of the tone of a tank filling; -1 while it is not heard. */
  private long refuelVoice = -1;

  /** The voices of the weapons in flight; -1 for one that is not heard. */
  private final Map<Sound, Long> flying = new EnumMap<>(Sound.class);

  /** Each ship's fuel in the previous frame, to hear it rise; NaN before the first. */
  private double[] fuelBefore = new double[0];

  /** The piece of music the match plays, or {@link LevelDef#MUSIC_NONE}. */
  private String music = LevelDef.MUSIC_NONE;

  /** The layers of the piece that play now; null for none. */
  private Playing playing;

  /** Pieces that fade out after a change of music. */
  private final List<Playing> fading = new ArrayList<>();

  private MusicMood mood;

  private Duck duck;

  /** How far down the duck was in the previous frame. */
  private double ducked;

  /** The waves under way in the previous frame, to tell how far each has come since. */
  private List<WaveState> waves = List.of();

  /**
   * Creates the director.
   *
   * @param port where sounds are played
   * @param sounds the parameters of every sound, for its kind, importance and length
   * @param tuning the client's values, for how large an explosion is
   * @param values the sound's own values (docs/adr/0101)
   * @param settings the volumes
   * @param logger where failures of the sound system are logged
   */
  public AudioDirector(
      AudioPort port,
      Map<Sound, SoundDef> sounds,
      ClientTuning tuning,
      AudioValues values,
      SettingsDef settings,
      System.Logger logger) {
    this.port = port;
    this.sounds = new EnumMap<>(sounds);
    this.tuning = tuning;
    this.values = values;
    this.settings = settings;
    this.logger = logger;
    this.mood = new MusicMood(values);
    this.duck = new Duck(values.duckAttack(), values.duckHold(), values.duckRelease());
  }

  /**
   * A match begins: from its next frame, the gravity tone, the speed tone and the level's music
   * play, for the players of the first slots.
   *
   * @param players how many of the first slots the players fly
   * @param music the level's music: one of {@link LevelDef#MUSIC}
   * @param softCap the soft limit of speed of the match's rules, in e/s; infinite for none
   */
  public void match(int players, String music, double softCap) {
    stopAll();
    this.players = players;
    this.softCap = softCap;
    this.music = known(music) ? music : LevelDef.MUSIC_NONE;
    mood = new MusicMood(values);
    duck = new Duck(values.duckAttack(), values.duckHold(), values.duckRelease());
    ducked = 0;
    waves = List.of();
  }

  /**
   * The piece of music the match plays now.
   *
   * @return one of {@link LevelDef#MUSIC}
   */
  public String music() {
    return music;
  }

  /** Tells whether the game has a piece of music, or whether it is none. */
  private static boolean known(String piece) {
    return LevelDef.MUSIC.contains(piece)
        && (piece.equals(LevelDef.MUSIC_NONE) || MusicSynth.sound(piece, MusicDef.CALM) != null);
  }

  /**
   * Uses new volumes from now on.
   *
   * @param settings the settings
   */
  public void settings(SettingsDef settings) {
    this.settings = settings;
  }

  private double categoryVolume(Sound sound) {
    return settings.volumeAll()
        * switch (sounds.get(sound).category()) {
          case "interface" -> settings.volumeInterface();
          case "music" -> settings.volumeMusic();
          default -> settings.volumeEffects();
        };
  }

  /**
   * Plays an interface sound, centred.
   *
   * @param sound the sound
   */
  public void ui(Sound sound) {
    start(sound, 1, 1, 0, -1, true);
  }

  /**
   * Lets time pass outside a match, so that the interface's sounds that have ended give their
   * voices back. Without it, the menus' sounds and a message board's (FX_R10.07) would fill every
   * voice and the next would not be heard.
   *
   * @param seconds the time since the previous frame
   */
  public void pass(double seconds) {
    clock += seconds;
    voices.removeIf(voice -> voice.engineOf < 0 && voice.endsAt <= clock);
  }

  /**
   * Hears a frame of a match: the events of its steps and the engines.
   *
   * @param view the world
   * @param events the events of the frame's steps
   * @param listeners the cameras, one per pane
   * @param seconds the time since the previous frame
   */
  public void update(
      WorldView view, List<SimEvent> events, List<Listener> listeners, double seconds) {
    pass(seconds);
    duck.pass(seconds);
    for (SimEvent event : events) {
      switch (event) {
        case SimEvent.Fired fired -> at(shotOf(fired.weaponId()), fired.x(), fired.y(), listeners);
        case SimEvent.TurretFired fired ->
            at(shotOf(fired.weaponId()), fired.x(), fired.y(), listeners);
        case SimEvent.PickedUp picked -> {
          ShipState ship = view.ship(picked.slot());
          at(Sound.PICKUP, ship.x(), ship.y(), listeners);
        }
        case SimEvent.Damaged damaged -> {
          if (damaged.cause() == SimEvent.DamageCause.SHOT) {
            at(
                damaged.hullLoss() > 0 ? Sound.HULL_HIT : Sound.SHIELD_HIT,
                damaged.x(),
                damaged.y(),
                listeners);
          }
        }
        case SimEvent.Collided hit -> {
          if (hit.mover() == SimEvent.Mover.SHIP && hit.impactSpeed() >= values.quietContact()) {
            at(Sound.CONTACT, hit.x(), hit.y(), listeners);
          }
        }
        case SimEvent.ShipsCollided bump -> {
          if (bump.impactSpeed() >= values.quietContact()) {
            at(Sound.BUMP, bump.x(), bump.y(), listeners);
          }
        }
        case SimEvent.Exploded explosion -> {
          // A larger explosion is heard farther and deeper, a smaller one quieter and higher
          // (FX_R14.13).
          double size = GameView.size(explosion, tuning);
          double reach = reach(explosion.x(), explosion.y(), listeners, size) * Math.min(1, size);
          if (reach > 0) {
            start(
                Sound.EXPLOSION,
                reach,
                Math.max(LOWEST_PITCH, Math.min(HIGHEST_PITCH, 1 / Math.sqrt(size))),
                pan(explosion.x(), explosion.y(), listeners),
                -1,
                true);
          }
        }
        case SimEvent.Landed landed -> {
          if (landedAt.length != view.shipCount()) {
            landedAt = new double[view.shipCount()];
            Arrays.fill(landedAt, Double.NEGATIVE_INFINITY);
          }
          if (clock - landedAt[landed.slot()] >= values.landingAgain()) {
            ShipState ship = view.ship(landed.slot());
            at(Sound.LANDING, ship.x(), ship.y(), listeners);
          }
          landedAt[landed.slot()] = clock;
        }
        case SimEvent.Respawned back -> at(Sound.RESPAWN, back.x(), back.y(), listeners);
        // A wave coming in concerns every player: heard from no side, at full strength.
        case SimEvent.WaveBegan began -> start(Sound.WAVE, 1, 1, 0, -1, true);
        // A player's sling is heard as a rising tone from the ship (FX_R14.15).
        case SimEvent.SlingBonus sling when sling.slot() < players -> {
          ShipState ship = view.ship(sling.slot());
          at(Sound.SLING, ship.x(), ship.y(), listeners);
        }
        case SimEvent.MissionSound mission when mission.music() -> change(mission.name());
        case SimEvent.MissionSound mission -> {
          // A mission's sound is heard as the interface's are, wherever the camera is
          // (FX_R10.04.32): one played once, not one the director keeps running.
          Sound sound = missionSound(mission.name());
          if (sound != null) {
            ui(sound);
          }
        }
        default -> {}
      }
    }
    waves(view, listeners);
    warnings(view, listeners);
    refuelling(view, events, listeners);
    flights(view, listeners);
    engines(view, listeners);
    if (players > 0) {
      gravity(view);
      speed(view);
      music(view, events, seconds);
    }
    duckPlaying();
  }

  /**
   * A weapon's own shot, {@code shot-<weapon>}; the shot of the cannon, {@link Sound#SHOT}, for a
   * weapon that has none (docs/adr/0134).
   */
  private static Sound shotOf(String weapon) {
    for (Sound sound : Sound.values()) {
      if (sound.id().equals(SHOT_OF + weapon)) {
        return sound;
      }
    }
    return Sound.SHOT;
  }

  /** A weapon's own sound in flight, {@code flight-<weapon>}; null for one that has none. */
  private static Sound flightOf(String weapon) {
    for (Sound sound : FLIGHTS) {
      if (sound.id().equals(FLIGHT_OF + weapon)) {
        return sound;
      }
    }
    return null;
  }

  /**
   * The tone of a tank filling (docs/adr/0134): heard while a landed ship's fuel rises, from the
   * loudest such ship. A pickup or a comeback fills a tank at once and is not heard as filling.
   */
  private void refuelling(WorldView view, List<SimEvent> events, List<Listener> listeners) {
    int ships = view.shipCount();
    if (fuelBefore.length != ships) {
      fuelBefore = new double[ships];
      Arrays.fill(fuelBefore, Double.NaN);
    }
    boolean[] atOnce = new boolean[ships];
    for (SimEvent event : events) {
      switch (event) {
        case SimEvent.PickedUp picked when picked.slot() < ships -> atOnce[picked.slot()] = true;
        case SimEvent.Respawned back when back.slot() < ships -> atOnce[back.slot()] = true;
        default -> {}
      }
    }
    double level = 0;
    double side = 0;
    for (int slot = 0; slot < ships; slot++) {
      ShipStatus status = view.status(slot);
      double fuel = status.fuel();
      ShipState ship = view.ship(slot);
      if (!status.destroyed() && ship.landed() && !atOnce[slot] && fuel > fuelBefore[slot]) {
        double reach = reach(ship.x(), ship.y(), listeners);
        if (reach > level) {
          level = reach;
          side = pan(ship.x(), ship.y(), listeners);
        }
      }
      fuelBefore[slot] = fuel;
    }
    refuelVoice = whileHeard(Sound.REFUEL, refuelVoice, level, side);
  }

  /**
   * The weapons in flight that have a sound of their own, such as a homing missile seeking
   * (docs/adr/0134): each heard from the loudest of its shots while any flies.
   */
  private void flights(WorldView view, List<Listener> listeners) {
    Map<Sound, double[]> loudest = new EnumMap<>(Sound.class);
    for (int i = 0; i < view.shotCount(); i++) {
      ShotState shot = view.shot(i);
      Sound sound = flightOf(shot.weaponId());
      if (sound != null) {
        double reach = reach(shot.x(), shot.y(), listeners);
        double[] best = loudest.get(sound);
        if (reach > 0 && (best == null || reach > best[0])) {
          loudest.put(sound, new double[] {reach, pan(shot.x(), shot.y(), listeners)});
        }
      }
    }
    for (Sound sound : FLIGHTS) {
      double[] best = loudest.getOrDefault(sound, new double[] {0, 0});
      flying.put(sound, whileHeard(sound, flying.getOrDefault(sound, -1L), best[0], best[1]));
    }
  }

  /**
   * Starts, changes or stops a tone that plays outside the voices of the effects only while it is
   * heard: started when it is first heard, stopped when it no longer is.
   *
   * @return its voice, or -1 while it does not play
   */
  private long whileHeard(Sound sound, long voice, double level, double pan) {
    if (!(level > 0)) {
      if (voice >= 0) {
        stopVoice(sound, voice);
      }
      return -1;
    }
    double volume = level * categoryVolume(sound) * sounds.get(sound).volume() * duckVolume();
    double pitch = duckPitch();
    if (voice < 0) {
      return play(sound, volume, pitch, pan, true);
    }
    change(sound, voice, volume, pitch, pan);
    return voice;
  }

  /**
   * The sound a mission may play by a name: one that plays once, neither a loop nor a layer of
   * music (FX_R10.04.32).
   *
   * @param name the name the mission gives
   * @return the sound, or null when the game has none of that name a mission can play
   */
  public Sound missionSound(String name) {
    return missionSound(name, sounds);
  }

  /**
   * The sound a mission may play by a name: one whose parameters say it plays once and that is no
   * layer of music (FX_R10.04.32).
   *
   * @param name the name the mission gives
   * @param sounds the parameters of every sound, which say which loop
   * @return the sound, or null when the game has none of that name a mission can play
   */
  public static Sound missionSound(String name, Map<Sound, SoundDef> sounds) {
    for (Sound sound : Sound.values()) {
      if (sound.id().equals(name) && !MusicSynth.isMusic(sound) && !sounds.get(sound).loop()) {
        return sound;
      }
    }
    return null;
  }

  /**
   * A pressure wave whose front has passed a camera since the previous frame is heard as a thump,
   * as strong as the wave is there, and lowers the rest of the sound for a moment (FX_R15.05).
   */
  private void waves(WorldView view, List<Listener> listeners) {
    List<WaveState> now = new ArrayList<>();
    for (int i = 0; i < view.waveCount(); i++) {
      WaveState wave = view.wave(i);
      now.add(wave);
      double before = 0;
      for (WaveState old : waves) {
        if (old.x() == wave.x()
            && old.y() == wave.y()
            && old.impulse() == wave.impulse()
            && old.reach() == wave.reach()) {
          before = old.radius();
        }
      }
      double strongest = 0;
      for (Listener listener : listeners) {
        double distance = Math.hypot(listener.x() - wave.x(), listener.y() - wave.y());
        if (distance > before && distance <= wave.radius() && distance < wave.reach()) {
          double size = Math.min(1, Math.sqrt(wave.impulse() / tuning.explosionReferenceImpulse()));
          strongest = Math.max(strongest, size * (1 - distance / wave.reach()));
        }
      }
      if (strongest >= values.waveQuiet() && strongest > 0) {
        start(Sound.THUMP, strongest, 1, 0, -1, false);
        duck.trigger(strongest);
      }
    }
    waves = now;
  }

  /** What a passing wave leaves of the volume now. */
  private double duckVolume() {
    return 1 - values.duckVolume() * duck.level();
  }

  /** What a passing wave leaves of the pitch now. */
  private double duckPitch() {
    return 1 - values.duckPitch() * duck.level();
  }

  /** While the duck moves, the sounds that play once follow it. */
  private void duckPlaying() {
    double level = duck.level();
    if (level == ducked) {
      return;
    }
    ducked = level;
    for (Voice voice : voices) {
      if (voice.ducked && voice.engineOf < 0) {
        change(
            voice.sound,
            voice.id,
            voice.volume * duckVolume(),
            voice.pitch * duckPitch(),
            voice.pan);
      }
    }
  }

  /**
   * The gravity tone: one for all players, as loud and as high as the strongest pull on a living
   * player's ship, between the quiet and the full pull (FX_R15.04). Heard from no side.
   */
  private void gravity(WorldView view) {
    double level = 0;
    for (int slot = 0; slot < Math.min(players, view.shipCount()); slot++) {
      if (!view.status(slot).destroyed()) {
        ShipState ship = view.ship(slot);
        double pull = view.gravityAt(ship.x(), ship.y()).length();
        double share =
            (pull - values.gravityQuiet()) / (values.gravityFull() - values.gravityQuiet());
        level = Math.max(level, Math.max(0, Math.min(1, share)));
      }
    }
    double pitch =
        values.gravityLowPitch() + (values.gravityHighPitch() - values.gravityLowPitch()) * level;
    gravityVoice = steady(Sound.GRAVITY, gravityVoice, level, pitch);
  }

  /**
   * The speed tone: heard and rising as the fastest living player's ship goes over the soft limit
   * of speed, full at a set speed over it (FX_R14.15).
   */
  private void speed(WorldView view) {
    double level = 0;
    for (int slot = 0; slot < Math.min(players, view.shipCount()); slot++) {
      if (!view.status(slot).destroyed()) {
        ShipState ship = view.ship(slot);
        double over = Math.hypot(ship.velocityX(), ship.velocityY()) - softCap;
        level = Math.max(level, Math.max(0, Math.min(1, over / values.speedFullOver())));
      }
    }
    double pitch =
        values.speedLowPitch() + (values.speedHighPitch() - values.speedLowPitch()) * level;
    speedVoice = steady(Sound.SPEED, speedVoice, level, pitch);
  }

  /**
   * Starts or changes a tone that runs for the whole match, outside the voices of the effects.
   *
   * @return its voice, or -1 when it could not be started
   */
  private long steady(Sound sound, long voice, double level, double pitch) {
    double volume = level * categoryVolume(sound) * sounds.get(sound).volume() * duckVolume();
    double heard = Math.max(LOWEST_PITCH, Math.min(HIGHEST_PITCH, pitch * duckPitch()));
    if (voice < 0) {
      return play(sound, volume, heard, 0, true);
    }
    change(sound, voice, volume, heard, 0);
    return voice;
  }

  /** Starts a sound outside the voices of the effects; a failure is logged. */
  private long play(Sound sound, double volume, double pitch, double pan, boolean loop) {
    try {
      long id = send(sound, volume, pitch, pan, loop);
      if (id < 0) {
        failed(sound, null);
      }
      return id;
    } catch (RuntimeException e) {
      failed(sound, e);
      return -1;
    }
  }

  /**
   * Starts a sound on the port. Every play and change goes to the port within its range: volume 0
   * to 1, pitch 0.5 to 2, pan -1 to 1, whatever a passing wave has done to them.
   */
  private long send(Sound sound, double volume, double pitch, double pan, boolean loop) {
    return port.play(
        sound,
        (float) within(volume, 0, 1, 0),
        (float) within(pitch, LOWEST_PITCH, HIGHEST_PITCH, 1),
        (float) within(pan, -1, 1, 0),
        loop);
  }

  /** A value held within a range; a value that is no number, the range's own fallback. */
  private static double within(double value, double low, double high, double otherwise) {
    return Double.isNaN(value) ? otherwise : Math.max(low, Math.min(high, value));
  }

  private void change(Sound sound, long voice, double volume, double pitch, double pan) {
    try {
      port.change(
          sound,
          voice,
          (float) within(volume, 0, 1, 0),
          (float) within(pitch, LOWEST_PITCH, HIGHEST_PITCH, 1),
          (float) within(pan, -1, 1, 0));
    } catch (RuntimeException e) {
      failed(sound, e);
    }
  }

  /** A mission changes the music: to another of the game's pieces, or to none (FX_R10.04.32). */
  private void change(String piece) {
    if (!known(piece) || piece.equals(music)) {
      return;
    }
    if (playing != null) {
      fading.add(playing);
      playing = null;
    }
    music = piece;
  }

  /**
   * The music: the three layers of the piece, started together so that they loop together, each as
   * loud as the situation asks (FX_R15.06); a piece changed from fades out and stops.
   */
  private void music(WorldView view, List<SimEvent> events, double seconds) {
    mood.update(MusicMood.situation(view, events, players, values), seconds);
    double volume = categoryVolume(Sound.MUSIC_ORBIT_CALM) * duckVolume();
    double pitch = duckPitch();
    for (Playing old : new ArrayList<>(fading)) {
      old.level -= seconds / values.musicFade();
      if (old.level <= 0) {
        stop(old);
        fading.remove(old);
      } else {
        layers(old, volume * old.level, pitch);
      }
    }
    if (playing == null && !music.equals(LevelDef.MUSIC_NONE)) {
      playing = new Playing(music);
    }
    if (playing != null) {
      layers(playing, volume, pitch);
    }
  }

  /** Plays or changes each layer of a piece: started all in the same frame, never again. */
  private void layers(Playing piece, double volume, double pitch) {
    boolean start = piece.voices[0] < 0;
    for (int i = 0; i < piece.layers.length; i++) {
      double layer = volume * mood.volume(MusicDef.LAYERS.get(i));
      if (start) {
        piece.voices[i] = play(piece.layers[i], layer, pitch, 0, true);
      } else if (piece.voices[i] >= 0) {
        change(piece.layers[i], piece.voices[i], layer, pitch, 0);
      }
    }
  }

  private void stop(Playing piece) {
    for (int i = 0; i < piece.layers.length; i++) {
      if (piece.voices[i] >= 0) {
        stopVoice(piece.layers[i], piece.voices[i]);
        piece.voices[i] = -1;
      }
    }
  }

  private void stopVoice(Sound sound, long voice) {
    try {
      port.stop(sound, voice);
    } catch (RuntimeException e) {
      failed(sound, e);
    }
  }

  /** The warnings sound once when the hull or the fuel runs low, and again after recovering. */
  private void warnings(WorldView view, List<Listener> listeners) {
    if (warnedHull.length != view.shipCount()) {
      warnedHull = new boolean[view.shipCount()];
      warnedFuel = new boolean[view.shipCount()];
    }
    for (int slot = 0; slot < view.shipCount(); slot++) {
      ShipStatus status = view.status(slot);
      if (status.destroyed()) {
        warnedHull[slot] = false;
        warnedFuel[slot] = false;
        continue;
      }
      ShipState ship = view.ship(slot);
      boolean lowHull = status.hull() < values.warnHull();
      boolean lowFuel = status.fuel() < values.warnFuel();
      if (lowHull && !warnedHull[slot]) {
        at(Sound.LOW_HULL, ship.x(), ship.y(), listeners);
      }
      if (lowFuel && !warnedFuel[slot]) {
        at(Sound.LOW_FUEL, ship.x(), ship.y(), listeners);
      }
      warnedHull[slot] = lowHull;
      warnedFuel[slot] = lowFuel;
    }
  }

  /**
   * One engine per ship in play, always running: louder and higher with the throttle, higher still
   * while an afterburner burns (FX_R15.01).
   */
  private void engines(WorldView view, List<Listener> listeners) {
    for (int slot = 0; slot < view.shipCount(); slot++) {
      Voice engine = engineOf(slot);
      ShipStatus status = view.status(slot);
      if (status.destroyed()) {
        if (engine != null) {
          stop(engine);
        }
        continue;
      }
      ShipState ship = view.ship(slot);
      double throttle = status.afterburner() ? 1 : ship.thrust();
      double idle = values.engineIdleVolume();
      double volume = (idle + (1 - idle) * throttle) * reach(ship.x(), ship.y(), listeners);
      double pitch =
          values.engineIdlePitch()
              + values.engineThrottlePitch() * throttle
              + (status.afterburner() ? values.engineAfterburnerPitch() : 0);
      double pan = pan(ship.x(), ship.y(), listeners);
      if (engine == null) {
        start(Sound.ENGINE, volume, pitch, pan, slot, true);
      } else {
        change(
            Sound.ENGINE,
            engine.id,
            volume
                * categoryVolume(Sound.ENGINE)
                * sounds.get(Sound.ENGINE).volume()
                * duckVolume(),
            pitch * duckPitch(),
            pan);
      }
    }
  }

  /**
   * Stops every sound, as when a match ends or is paused. The gravity tone, the speed tone and the
   * music start again with the match's next frame.
   */
  public void stopAll() {
    for (Voice voice : new ArrayList<>(voices)) {
      stop(voice);
    }
    if (gravityVoice >= 0) {
      stopVoice(Sound.GRAVITY, gravityVoice);
      gravityVoice = -1;
    }
    if (speedVoice >= 0) {
      stopVoice(Sound.SPEED, speedVoice);
      speedVoice = -1;
    }
    if (refuelVoice >= 0) {
      stopVoice(Sound.REFUEL, refuelVoice);
      refuelVoice = -1;
    }
    for (Map.Entry<Sound, Long> flight : flying.entrySet()) {
      if (flight.getValue() >= 0) {
        stopVoice(flight.getKey(), flight.getValue());
      }
    }
    flying.clear();
    if (playing != null) {
      stop(playing);
      playing = null;
    }
    for (Playing old : fading) {
      stop(old);
    }
    fading.clear();
  }

  private Voice engineOf(int slot) {
    for (Voice voice : voices) {
      if (voice.engineOf == slot) {
        return voice;
      }
    }
    return null;
  }

  private void at(Sound sound, double x, double y, List<Listener> listeners) {
    double reach = reach(x, y, listeners);
    if (reach > 0) {
      start(sound, reach, 1, pan(x, y, listeners), -1, true);
    }
  }

  /**
   * How loud a sound at a point is: full within the nearest camera's view, falling beyond it to
   * nothing over a number of half widths of the view, {@code hearing.fadeViews} in {@code
   * data/audio.json}; at the shipped 2, nothing at three times as far (FX_R15.03).
   *
   * @param x x of the point
   * @param y y of the point
   * @param listeners the cameras
   * @param fadeViews over how many half widths beyond the view the sound fades
   * @return 0 to 1
   */
  public static double reachOf(double x, double y, List<Listener> listeners, double fadeViews) {
    return fade(x, y, listeners, fadeViews);
  }

  /**
   * Where a sound at a point is heard: left or right of the nearest camera, by the share of its
   * view (FX_R15.03).
   *
   * @param x x of the point
   * @param y y of the point
   * @param listeners the cameras
   * @return -1 left to 1 right
   */
  public static double panOf(double x, double y, List<Listener> listeners) {
    return pan(x, y, listeners);
  }

  /** Full within the nearest camera's view, falling to nothing as far beyond as the file says. */
  private double reach(double x, double y, List<Listener> listeners) {
    return fade(x, y, listeners, 1, values.hearingFadeViews());
  }

  /** The same for a sound heard a number of times as far. */
  private double reach(double x, double y, List<Listener> listeners, double farther) {
    return fade(x, y, listeners, farther, values.hearingFadeViews());
  }

  /**
   * Full within the nearest camera's view, falling beyond it to nothing over {@code fadeViews} half
   * widths of the view.
   */
  static double fade(double x, double y, List<Listener> listeners, double fadeViews) {
    return fade(x, y, listeners, 1, fadeViews);
  }

  private static double fade(
      double x, double y, List<Listener> listeners, double farther, double fadeViews) {
    double best = 0;
    for (Listener listener : listeners) {
      double distance = Math.hypot(x - listener.x(), y - listener.y()) / farther;
      double share = 1 - (distance - listener.halfWidth()) / (fadeViews * listener.halfWidth());
      best = Math.max(best, Math.max(0, Math.min(1, share)));
    }
    return best;
  }

  /** Left or right of the nearest camera, by the share of its view. */
  static double pan(double x, double y, List<Listener> listeners) {
    Listener nearest = null;
    double distance = Double.MAX_VALUE;
    for (Listener listener : listeners) {
      double d = Math.hypot(x - listener.x(), y - listener.y());
      if (d < distance) {
        distance = d;
        nearest = listener;
      }
    }
    return nearest == null ? 0 : Math.max(-1, Math.min(1, (x - nearest.x()) / nearest.halfWidth()));
  }

  /**
   * Starts a sound in one of the voices.
   *
   * @param ducked true when a passing wave lowers it (FX_R15.05)
   */
  private void start(
      Sound sound, double reach, double pitch, double pan, int engineOf, boolean ducked) {
    SoundDef def = sounds.get(sound);
    double volume = reach * categoryVolume(sound) * def.volume();
    if (!(volume > 0) && engineOf < 0) {
      // A sound that would not be heard takes no voice.
      return;
    }
    if (voices.size() >= VOICES) {
      Voice least = null;
      for (Voice voice : voices) {
        if (least == null || voice.priority < least.priority) {
          least = voice;
        }
      }
      if (least.priority >= def.priority()) {
        return;
      }
      stop(least);
    }
    try {
      double down = ducked ? duckVolume() : 1;
      double deeper = ducked ? duckPitch() : 1;
      long id = send(sound, volume * down, pitch * deeper, pan, def.loop());
      if (id >= 0) {
        voices.add(
            new Voice(
                sound,
                id,
                def.priority(),
                def.loop() ? Double.MAX_VALUE : clock + def.duration(),
                engineOf,
                volume,
                pitch,
                pan,
                ducked));
      } else {
        // libGDX says a sound could not be started by giving no voice, not by throwing.
        failed(sound, null);
      }
    } catch (RuntimeException e) {
      failed(sound, e);
    }
  }

  private void stop(Voice voice) {
    voices.remove(voice);
    try {
      port.stop(voice.sound, voice.id);
    } catch (RuntimeException e) {
      failed(voice.sound, e);
    }
  }

  /**
   * A failure is logged, once per sound, and the game goes on (FX_R15.09).
   *
   * @param e what was thrown, or null when the sound system refused the sound without throwing
   */
  private void failed(Sound sound, RuntimeException e) {
    if (failed.add(sound)) {
      if (e == null) {
        logger.log(
            System.Logger.Level.ERROR,
            "ljud: " + sound.id() + " gick inte att spela: ljudsystemet gav ingen röst");
      } else {
        logger.log(System.Logger.Level.ERROR, "ljud: " + sound.id() + " gick inte att spela", e);
      }
    }
  }

  /**
   * The sounds playing now, for tests and the readout.
   *
   * @return how many voices are taken
   */
  public int playing() {
    return voices.size();
  }
}
