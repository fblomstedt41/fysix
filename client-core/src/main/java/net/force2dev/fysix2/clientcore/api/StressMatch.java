package net.force2dev.fysix2.clientcore.api;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiFunction;
import net.force2dev.fysix2.clientcore.internal.GameView;
import net.force2dev.fysix2.clientcore.internal.Particles;
import net.force2dev.fysix2.clientcore.internal.Texts;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.session.api.InputSource;
import net.force2dev.fysix2.session.api.Match;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.WaveState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The stress level of FX_R19.01 as a match on the screen, for measuring the frame time in the real
 * window (docs/adr/0102): four ships that turn and spray shots, 196 rocks, a planet with a moon and
 * walls, from {@code assets/stress}. Each frame the match is played on as a duel is, shockwaves are
 * set off so that {@link #WAVES} are live, and the particle store is filled up to {@link
 * #PARTICLES}, so that the load the requirement names is held. The match is drawn as a duel of four
 * players is, through the same picture, on one pane; no sound is played.
 */
public final class StressMatch {

  /** The level, relative to the assets directory. */
  public static final String LEVEL_FILE = "stress/level.json";

  /** The ships' class, relative to the assets directory. */
  public static final String SHIP_FILE = "stress/sprayer.json";

  /** The ships' weapon, relative to the assets directory. */
  public static final String WEAPON_FILE = "stress/spray.json";

  /** Objects of level A in the level: the ships and the rocks (FX_R05.01.01). */
  public static final int BODIES = 200;

  /** Objects of level B the ships keep in the air at least (FX_R05.01.02). */
  public static final int SHOTS = 2000;

  /** Particles of level C, kept full (FX_R05.01.03). */
  public static final int PARTICLES = 20_000;

  /** Shockwaves kept live. */
  public static final int WAVES = 8;

  /** The longest a particle filled in lives, in seconds; the oldest give way to new ones. */
  private static final double PARTICLE_LIFE = 6;

  /**
   * How far the shortest shockwave set off by the stress level reaches, in e. Each of the eight
   * places reaches one step further, so that the waves end at different times and are not all set
   * off again in one step.
   */
  private static final double WAVE_REACH = 1100;

  /** How much further each place's shockwave reaches than the one before, in e. */
  private static final double WAVE_REACH_STEP = 100;

  /** The push at a shockwave's centre, in mass units times e/s. */
  private static final double WAVE_PUSH = 3000;

  /**
   * What the stress level holds now.
   *
   * @param bodies objects of level A: ships and rocks
   * @param shots objects of level B: shots in the air
   * @param particles particles of level C
   * @param waves live shockwaves
   */
  public record Load(int bodies, int shots, int particles, int waves) {}

  private final Match match;
  private final GameView picture;
  private final InputMapper input;
  private final LevelDef level;
  private final List<SimEvent> events = new ArrayList<>();

  /** Counts the shockwaves set off, to spread them over the level. */
  private long wavesSet;

  /** The step the latest shockwaves were set off before, or -1 before any. */
  private long submittedAt = -1;

  /** Counts the particles filled in, to spread them over the level. */
  private long particlesSet;

  private StressMatch(Match match, GameView picture, InputMapper input, LevelDef level) {
    this.match = match;
    this.picture = picture;
    this.input = input;
    this.level = level;
  }

  /**
   * Opens the stress level.
   *
   * @param assets reads the game's files
   * @return the stress level, at its start
   * @throws IllegalStateException when a file is missing
   * @throws net.force2dev.fysix2.format.api.FormatException when a file is broken
   */
  public static StressMatch open(LabSession.Assets assets) {
    LevelDef level = read(assets, LEVEL_FILE, Formats::readLevel);
    ShipDef ship = read(assets, SHIP_FILE, Formats::readShip);
    WeaponDef weapon = read(assets, WEAPON_FILE, Formats::readWeapon);
    TuningSet tuning = read(assets, LabSession.TUNING_FILE, Formats::readTuning);
    RuleSet rules = read(assets, "data/rules/modern.json", Formats::readRules);
    SettingsDef settings = read(assets, "data/settings.json", Formats::readSettings);
    Texts texts = Texts.read(assets::read).get(Texts.DEFAULT);
    int ships = level.spawns().size();
    List<Pilot> pilots = new ArrayList<>();
    List<Integer> players = new ArrayList<>();
    for (int slot = 0; slot < ships; slot++) {
      pilots.add(new Pilot(ship, slot, 99));
      players.add(slot);
    }
    List<WeaponDef> weapons = List.of(weapon);
    // Each ship turns and thrusts a little as it sprays, so that its shots fan out round it.
    PlayerInput spraying = new PlayerInput(1f, 0.5f, PlayerInput.BUTTON_FIRE, Float.NaN);
    List<InputSource> sources =
        new ArrayList<>(Collections.nCopies(ships, (InputSource) (tick, view) -> spraying));
    Match match =
        new Match(
            Simulations.create(new MatchSetup(level, tuning, rules, weapons, pilots, 0L)), sources);
    InputMapper input = new InputMapper(settings);
    GameView picture =
        new GameView(
            level,
            tuning,
            ship,
            weapons,
            rules,
            settings,
            players,
            Collections.nCopies(ships, true),
            texts);
    return new StressMatch(match, picture, input, level);
  }

  private static <T> T read(
      LabSession.Assets assets, String path, BiFunction<InputStream, String, T> format) {
    byte[] bytes = assets.read(path);
    if (bytes == null) {
      throw new IllegalStateException("the stress level's file is missing: " + path);
    }
    return format.apply(new ByteArrayInputStream(bytes), path);
  }

  /**
   * Carries the stress level forward by the time of one frame: shockwaves are set off to replace
   * those that end in the next step, so that {@link #WAVES} are live (seven for a moment when one
   * ends in a later step of the same frame), the match is played on, the picture follows, and the
   * particles are filled up to {@link #PARTICLES}.
   *
   * @param seconds the time since the previous frame
   */
  public void frame(double seconds) {
    WorldView view = match.view();
    // Once for each step, as many as will not be live after it: a frame shorter than a step sees
    // the waves of the last step again, and a wave that ends in the next step is replaced in it.
    for (int live = lastingTheStep(view); live < WAVES && match.tick() != submittedAt; live++) {
      // Eight places round the planet, in turn.
      int place = (int) (wavesSet % WAVES);
      double angle = 2 * Math.PI * place / WAVES;
      double x = level.width() / 2 + Math.cos(angle) * level.width() * 0.3;
      double y = level.height() / 2 + Math.sin(angle) * level.height() * 0.3;
      match.submit(new Command.Explode(x, y, WAVE_PUSH, WAVE_REACH + place * WAVE_REACH_STEP));
      wavesSet++;
    }
    submittedAt = match.tick();
    events.clear();
    match.advance(seconds, events::add);
    picture.update(match.view(), input, events, seconds);
    Particles particles = picture.particles();
    while (particles.count() < PARTICLES) {
      // Spread over the level by two primes, so that they lie all over the picture.
      long n = particlesSet++;
      int before = particles.count();
      particles.emitSmoke(
          (double) ((n * 7919L) % (long) level.width()),
          (double) ((n * 104_729L) % (long) level.height()),
          1,
          60,
          PARTICLE_LIFE);
      if (particles.count() == before) {
        throw new IllegalStateException(
            "the picture's particle store holds fewer than " + PARTICLES + ": " + before);
      }
    }
  }

  /**
   * The waves still live after the next step: a wave ends once its front's back passes its reach.
   */
  private static int lastingTheStep(WorldView view) {
    int lasting = 0;
    for (int w = 0; w < view.waveCount(); w++) {
      WaveState wave = view.wave(w);
      if (wave.radius() + wave.frontSpeed() * SimConstants.TICK_SECONDS - wave.frontWidth()
          <= wave.reach()) {
        lasting++;
      }
    }
    return lasting;
  }

  /**
   * The panes of the screen, as a duel of four players is drawn.
   *
   * @param width width of the screen in pixels
   * @param height height of the screen in pixels
   * @return the panes
   */
  public List<GamePane> panes(int width, int height) {
    return picture.panes(match.view(), match.alpha(), width, height);
  }

  /**
   * What the stress level holds now.
   *
   * @return the load
   */
  public Load load() {
    WorldView view = match.view();
    return new Load(
        view.shipCount() + view.freeBodyCount(),
        view.shotCount(),
        picture.particles().count(),
        view.waveCount());
  }
}
