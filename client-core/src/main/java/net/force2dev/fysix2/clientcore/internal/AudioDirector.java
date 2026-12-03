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
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.SoundDef;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Decides what is heard (FX_R15.01–FX_R15.09): a sound for each event, an engine for each ship that
 * follows its throttle, placed left or right and quieter with distance from the nearest camera, at
 * the volume of its kind. When every voice is taken, the least important sound gives way to a more
 * important one.
 */
public final class AudioDirector {

  /** The most sounds heard at once (FX_R15.08). The window program has more sources than this. */
  public static final int VOICES = 32;

  /** Contact slower than this is not heard, with a wall or a body or between ships. */
  private static final double QUIET_CONTACT = 20;

  /**
   * A ship that lands again this soon, in seconds, after its last landing is not heard again: one
   * at the bottom of a pile is pushed off the floor and lands again every other step.
   */
  private static final double LANDING_AGAIN = 1;

  /** Below this many hull points, and this much fuel, the warnings sound. */
  private static final double WARN_HULL = 30;

  private static final double WARN_FUEL = 20;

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

  private record Voice(Sound sound, long id, int priority, double endsAt, int engineOf) {}

  private final AudioPort port;
  private final Map<Sound, SoundDef> sounds;

  /** The client's values, for the size of explosions. */
  private final ClientTuning tuning;

  private final System.Logger logger;
  private final Set<Sound> failed = EnumSet.noneOf(Sound.class);
  private final List<Voice> voices = new ArrayList<>();
  private SettingsDef settings;
  private double clock;
  private boolean[] warnedHull = new boolean[0];
  private boolean[] warnedFuel = new boolean[0];
  private double[] landedAt = new double[0];

  /**
   * Creates the director.
   *
   * @param port where sounds are played
   * @param sounds the parameters of every sound, for its kind, importance and length
   * @param tuning the client's values, for how large an explosion is
   * @param settings the volumes
   * @param logger where failures of the sound system are logged
   */
  public AudioDirector(
      AudioPort port,
      Map<Sound, SoundDef> sounds,
      ClientTuning tuning,
      SettingsDef settings,
      System.Logger logger) {
    this.port = port;
    this.sounds = new EnumMap<>(sounds);
    this.tuning = tuning;
    this.settings = settings;
    this.logger = logger;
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
    start(sound, 1, 1, 0, -1);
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
    for (SimEvent event : events) {
      switch (event) {
        case SimEvent.Fired fired -> at(Sound.SHOT, fired.x(), fired.y(), listeners);
        case SimEvent.TurretFired fired -> at(Sound.SHOT, fired.x(), fired.y(), listeners);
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
          if (hit.mover() == SimEvent.Mover.SHIP && hit.impactSpeed() >= QUIET_CONTACT) {
            at(Sound.CONTACT, hit.x(), hit.y(), listeners);
          }
        }
        case SimEvent.ShipsCollided bump -> {
          if (bump.impactSpeed() >= QUIET_CONTACT) {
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
                -1);
          }
        }
        case SimEvent.Landed landed -> {
          if (landedAt.length != view.shipCount()) {
            landedAt = new double[view.shipCount()];
            Arrays.fill(landedAt, Double.NEGATIVE_INFINITY);
          }
          if (clock - landedAt[landed.slot()] >= LANDING_AGAIN) {
            ShipState ship = view.ship(landed.slot());
            at(Sound.LANDING, ship.x(), ship.y(), listeners);
          }
          landedAt[landed.slot()] = clock;
        }
        case SimEvent.Respawned back -> at(Sound.RESPAWN, back.x(), back.y(), listeners);
        // A wave coming in concerns every player: heard from no side, at full strength.
        case SimEvent.WaveBegan began -> start(Sound.WAVE, 1, 1, 0, -1);
        case SimEvent.MissionSound mission when !mission.music() -> {
          // A mission's sound is heard as the interface's are, wherever the camera is
          // (FX_R10.04.32). The game has no music yet: a change of music waits for it (W9).
          for (Sound sound : Sound.values()) {
            if (sound.id().equals(mission.name())) {
              ui(sound);
            }
          }
        }
        default -> {}
      }
    }
    warnings(view, listeners);
    engines(view, listeners);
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
      boolean lowHull = status.hull() < WARN_HULL;
      boolean lowFuel = status.fuel() < WARN_FUEL;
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
      double volume = (0.25 + 0.75 * throttle) * reach(ship.x(), ship.y(), listeners);
      double pitch = 0.8 + 0.5 * throttle + (status.afterburner() ? 0.3 : 0);
      double pan = pan(ship.x(), ship.y(), listeners);
      if (engine == null) {
        start(Sound.ENGINE, volume, pitch, pan, slot);
      } else {
        try {
          port.change(
              Sound.ENGINE,
              engine.id,
              (float) (volume * categoryVolume(Sound.ENGINE) * sounds.get(Sound.ENGINE).volume()),
              (float) pitch,
              (float) pan);
        } catch (RuntimeException e) {
          failed(Sound.ENGINE, e);
        }
      }
    }
  }

  /** Stops every sound, as when a match ends or is paused. */
  public void stopAll() {
    for (Voice voice : new ArrayList<>(voices)) {
      stop(voice);
    }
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
      start(sound, reach, 1, pan(x, y, listeners), -1);
    }
  }

  /**
   * How loud a sound at a point is: full within the nearest camera's view, falling to nothing at
   * three times as far (FX_R15.03).
   *
   * @param x x of the point
   * @param y y of the point
   * @param listeners the cameras
   * @return 0 to 1
   */
  public static double reachOf(double x, double y, List<Listener> listeners) {
    return reach(x, y, listeners);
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

  /** Full within the nearest camera's view, falling to nothing at three times as far. */
  static double reach(double x, double y, List<Listener> listeners) {
    return reach(x, y, listeners, 1);
  }

  /** The same for a sound heard a number of times as far. */
  private static double reach(double x, double y, List<Listener> listeners, double farther) {
    double best = 0;
    for (Listener listener : listeners) {
      double distance = Math.hypot(x - listener.x(), y - listener.y()) / farther;
      double share = 1 - (distance - listener.halfWidth()) / (2 * listener.halfWidth());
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

  private void start(Sound sound, double reach, double pitch, double pan, int engineOf) {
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
      long id = port.play(sound, (float) volume, (float) pitch, (float) pan, def.loop());
      if (id >= 0) {
        voices.add(
            new Voice(
                sound,
                id,
                def.priority(),
                def.loop() ? Double.MAX_VALUE : clock + def.duration(),
                engineOf));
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
