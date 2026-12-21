package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.force2dev.fysix2.clientcore.api.Action;
import net.force2dev.fysix2.clientcore.api.ColourVision;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.clientcore.api.Light;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.Ring;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.ProfilesDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.FlagStatus;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.MissionStatus;
import net.force2dev.fysix2.sim.api.MotherShipState;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.RaceStatus;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.TeamStatus;
import net.force2dev.fysix2.sim.api.TetherState;
import net.force2dev.fysix2.sim.api.WavesStatus;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * What a duel looks like on the screen (FX_R08.12): one camera that frames every ship while they
 * fit in its largest view, and one pane per player when they do not, or from the start when the
 * settings say so. Each player has a zoom of its own, the exhaust, the explosions with their flash,
 * sparks, smoke and shake (FX_R14.13), and the heads-up display (FX_R16.01).
 */
public final class GameView {

  /** How much room the shared camera leaves around the ships. */
  static final double MARGIN = 1.2;

  /** How many lines after the name {@link #hud} writes of a ship in play: what its dials say. */
  private static final int HUD_GAUGE_LINES = 5;

  private static final double ZOOM_DOUBLING_SECONDS = 0.6;

  /** Over how many half widths beyond a camera's view an explosion's shake fades to nothing. */
  private static final double SHAKE_FADE_VIEWS = 2;

  private static final int MAX_PARTICLES = 20_000;
  private static final int PATH_POINTS = 60;

  /** Below this share of its view the shake has stopped. */
  private static final double STILL = 1e-4;

  private final ClientTuning tuning;
  private final ShipDef ship;

  /** The interface's words in the language of the match. */
  private final Texts texts;

  /** The race's gates; none in a duel. */
  private final List<GateDef> gates;

  /** The level, for its pads, zones and gravity points. */
  private final LevelDef level;

  /** The primary weapon as the display shows it, with what it uses. */
  private final String weaponLine;

  /** The class each player's slot flies, for its outline and its display (FX_R03.04). */
  private List<ShipDef> flown = List.of();

  /** The match's weapons, for the display's names of each class's weapons. */
  private List<WeaponDef> weapons;

  /** The weapons whose shots are drawn as darts with a tail: the rocket and the missile. */
  private List<String> darts = List.of();

  /** A beam fired, drawn for a moment as it fades (FX_R06.04.05). */
  private record Beam(double fromX, double fromY, double toX, double toY, int slot, double left) {}

  /** The beams fired lately, fading. */
  private final List<Beam> beams = new ArrayList<>();

  private final List<Integer> players;

  /**
   * Each slot's look, 0 to 3: the colour and mark it is drawn with. The player's own number unless
   * a profile chose another colour (FX_R13.09).
   */
  private List<Integer> looks;

  /** Each slot's name on the display: a profile's name, or null for "Spelare n". */
  private List<String> names;

  private final List<Boolean> bots;
  private final boolean autoZoom;
  private final boolean paths;
  private final boolean splitFromStart;

  /** The player's text size, which says how many lines a pane has room for (FX_R16.15). */
  private final double textScale;

  private final double afterburnerFactor;

  /** How much exhaust, sparks and smoke is drawn, from the settings (FX_R14.16). */
  private final double particleShare;

  /** How much the shockwaves bend the picture, from the settings (FX_R14.16). */
  private final double distortion;

  /** How much the picture shakes at an explosion, from the settings (FX_R08.15). */
  private final double shakeShare;

  /**
   * How bright the flashes of explosions and jumps are, and their light, from the settings
   * (FX_R14.16); dimmed further with fewer flashes (FX_R16.10).
   */
  private final double flashShare;

  /**
   * Fewer flashes (FX_R16.10): no shake, dimmer flashes, and a protected ship that does not blink.
   */
  private final boolean calm;

  /** Whether the background grid is shown (FX_R14.10). */
  private final boolean grid;

  /** The colours the panes are drawn in, for the player's colour vision (FX_R16.10). */
  private final ColourVision colours;

  private final List<AutoZoom> zooms = new ArrayList<>();
  private final double[] half;

  /** Whether each slot's player holds the map key (FX_R16.08). */
  private final boolean[] map;

  private final double[] factor;
  private final Particles particles = new Particles(MAX_PARTICLES, 1L);

  /** Each slot's looks (FX_R13.12): the standard until the players' profiles say otherwise. */
  private List<ProfilesDef.Look> worn = List.of();

  /** The players' ships destroyed in the events of this frame. */
  private final List<SimEvent.Destroyed> destroyed = new ArrayList<>();

  /** The laps of a race as they are flown, and the best lap's ghost (FX_R09.06). */
  private final Ghost ghost;

  /** The speed lines of a sling and of speed over the soft limit (FX_R14.15). */
  private final SpeedLines speedLines;

  /** The soft limit of speed of the rules, in e/s; infinite under rules without one. */
  private final double softCap;

  /** A short slowdown at a huge explosion, in a game of one player (FX_R14.18). */
  private final Slowdown slowdown;

  /** The star dust, as thick as the level says (FX_R14.08). */
  private final Dust dust = new Dust(3L);

  private final Flashes flashes = new Flashes();
  private final ShieldHits shieldHits;

  /**
   * How far each pane's camera is thrown about now, as a share of its view (FX_R08.15): the shared
   * camera's is the first.
   */
  private final double[] shake;

  /**
   * How long more each player's display tells that the ship was brought back for running dry, in
   * seconds (docs/adr/0090, addendum 2026-12-11).
   */
  private final double[] dryLeft;

  /** Whether each player's ship was destroyed when the picture last saw the world. */
  private final boolean[] wasDestroyed;

  private final SplittableRandom shakeDirection = new SplittableRandom(2L);
  private boolean split;
  private double aspect = 16.0 / 9.0;

  /** The shared camera's view, set each frame; kept while no ship is in play. */
  private double shared = -1;

  /**
   * The size of the shared pane as the latest frame drew it, the window the game opens with before
   * any: the displays and the radar the shared camera keeps clear of are laid out in it
   * (docs/adr/0089).
   */
  private int sharedWidth = ScreenLayout.REFERENCE_WIDTH;

  private int sharedHeight = ScreenLayout.REFERENCE_HEIGHT;

  /**
   * How far the shared picture is raised, as a share of the pane's height: 0, or up to the radar's
   * top while something along the bottom would be under the radar; stopped at the world's bottom
   * edge, the edge stands that high (docs/adr/0089). It moves as smoothly as the zoom.
   */
  private double lift;

  /** Whether any person held the fire key this frame (FX_R08.16). */
  private boolean anyoneFiring;

  /**
   * A test play's panel, laid out with the displays of the one pane so that the goal box keeps
   * clear of it (docs/adr/0130); null for none.
   */
  private HudBlock beside;

  /** The mission played, whose goals the display lists and marks; null for any other match. */
  private MissionDef mission;

  /**
   * The mission's latest text, shown until the next (FX_R10.04.20) and typed out as on a message
   * board (FX_R10.07); empty before any.
   */
  private final MessageBoard missionText;

  /** The characters other than spaces the display has typed since it was last asked. */
  private int typed;

  /** The points of each player's aerobatics, and the stunt just flown (FX_R13.05). */
  private final StuntScore stunts;

  /** Where a mission's event has sent the camera (FX_R10.04.31, FX_R08.13). */
  private double cameraX;

  private double cameraY;

  /** Seconds the camera stays there; 0 when it follows the players. */
  private double cameraLeft;

  /**
   * Starts the picture of a duel.
   *
   * @param level the level, for the camera's closest and farthest view (FX_R08.07)
   * @param tuningSet the tuning values, with the client's
   * @param ship the ship class, for its outline
   * @param weapons the match's weapons, for the display of the primary weapon
   * @param rules the rule set, which may forbid the automatic zoom and the predicted path
   * @param settings the player's settings
   * @param players the player, 0 to 3, who flies each slot
   * @param bots whether a bot flies each slot
   * @param texts the interface's words, in the language in force (FX_R16.09)
   */
  public GameView(
      LevelDef level,
      TuningSet tuningSet,
      ShipDef ship,
      List<WeaponDef> weapons,
      RuleSet rules,
      SettingsDef settings,
      List<Integer> players,
      List<Boolean> bots,
      Texts texts) {
    this.tuning = new ClientTuning(tuningSet);
    this.missionText = new MessageBoard(tuning.boardCharactersPerSecond());
    this.stunts = new StuntScore(tuning, players.size());
    this.gates = level.gates();
    this.level = level;
    // The level sets how close the camera comes and how far it goes by itself (FX_R08.07).
    tuning.set("camera.baseView", level.minView());
    tuning.set("camera.maxView", level.maxView());
    this.ship = ship;
    this.texts = texts;
    this.weaponLine = weaponLine(ship, weapons, texts);
    this.weapons = List.copyOf(weapons);
    this.players = List.copyOf(players);
    this.looks = this.players;
    this.names = java.util.Collections.nCopies(players.size(), null);
    this.bots = List.copyOf(bots);
    this.autoZoom = rules.autoZoom() && settings.autoZoom();
    this.paths = rules.predictedPath() && settings.predictedPath();
    this.splitFromStart = settings.splitScreen();
    this.textScale = settings.textScale();
    this.afterburnerFactor = tuningSet.value("afterburner.factor");
    this.particleShare = settings.particles();
    this.distortion = settings.distortion();
    this.calm = settings.fewerFlashes();
    this.shakeShare = calm ? 0 : settings.shake();
    this.flashShare = settings.flashes() * (calm ? tuning.flashCalm() : 1);
    this.colours = ColourVision.of(settings.colourVision());
    this.grid = settings.grid();
    this.speedLines = new SpeedLines(players.size());
    this.softCap = rules.softCap() ? tuningSet.value("speed.softCap") : Double.POSITIVE_INFINITY;
    int people = 0;
    for (boolean bot : bots) {
      people += bot ? 0 : 1;
    }
    this.slowdown = new Slowdown(people, calm);
    this.split = splitFromStart;
    ghost = new Ghost(players.size());
    shake = new double[players.size()];
    dryLeft = new double[players.size()];
    wasDestroyed = new boolean[players.size()];
    shieldHits = new ShieldHits(players.size());
    half = new double[players.size()];
    map = new boolean[players.size()];
    factor = new double[players.size()];
    for (int slot = 0; slot < players.size(); slot++) {
      zooms.add(new AutoZoom());
      factor[slot] = settings.zoom();
    }
  }

  /** The view of the classic rules, which have no automatic zoom: a fixed scale. */
  private double fixedHalf() {
    return tuning.cameraOpenView() * 2;
  }

  /**
   * Tells whether the screen is split into one pane per player.
   *
   * @return true when split
   */
  public boolean split() {
    return split;
  }

  /**
   * How much a slot's own camera shows: the distance from the middle of its pane to the top.
   *
   * @param slot the slot
   * @return the distance, in e, before the player's own zoom factor
   */
  public double half(int slot) {
    return half[slot];
  }

  /**
   * A slot's own zoom factor.
   *
   * @param slot the slot
   * @return 0.25 to 8
   */
  public double factor(int slot) {
    return factor[slot];
  }

  /**
   * Carries the picture forward by a frame.
   *
   * @param view the world
   * @param input the players' controls
   * @param events the events of the frame's steps
   * @param seconds the time since the previous frame
   */
  public void update(WorldView view, InputMapper input, List<SimEvent> events, double seconds) {
    double settle = Math.exp(-seconds / tuning.shakeSeconds());
    for (int pane = 0; pane < shake.length; pane++) {
      shake[pane] = shake[pane] * settle < STILL ? 0 : shake[pane] * settle;
    }
    flashes.update(seconds);
    shieldHits.update(seconds);
    for (int b = beams.size() - 1; b >= 0; b--) {
      Beam beam = beams.get(b);
      if (beam.left() <= seconds) {
        beams.remove(b);
      } else {
        beams.set(
            b,
            new Beam(
                beam.fromX(),
                beam.fromY(),
                beam.toX(),
                beam.toY(),
                beam.slot(),
                beam.left() - seconds));
      }
    }
    waveBanner = Math.max(0, waveBanner - seconds);
    for (int slot = 0; slot < dryLeft.length; slot++) {
      dryLeft[slot] = Math.max(0, dryLeft[slot] - seconds);
    }
    cameraLeft = Math.max(0, cameraLeft - seconds);
    // Which explosions are a player's ship's, for the style of its explosion (FX_R13.12).
    destroyed.clear();
    for (SimEvent event : events) {
      if (event instanceof SimEvent.Destroyed gone && gone.slot() < players.size()) {
        destroyed.add(gone);
      }
    }
    for (SimEvent event : events) {
      switch (event) {
        case SimEvent.MissionText text -> missionText.show(missionText(text));
        // In a team match a ship that comes back without having been destroyed was brought back
        // for running dry; its display says so for a while (docs/adr/0090, addendum 2026-12-11).
        case SimEvent.Respawned back
            when back.slot() < dryLeft.length
                && view.teams().on()
                && !wasDestroyed[back.slot()]
                && !destroyedNow(back.slot()) ->
            dryLeft[back.slot()] = tuning.dryNoticeSeconds();
        case SimEvent.Aerobatics flown -> stunts.add(flown);
        case SimEvent.SlingBonus sling -> speedLines.sling(sling.slot(), tuning);
        case SimEvent.CameraMoved moved -> {
          // The camera goes to the place for a while, and then back to the players (FX_R08.13).
          cameraX = moved.x();
          cameraY = moved.y();
          cameraLeft = moved.seconds();
        }
        case SimEvent.Exploded explosion -> explode(view, explosion);
        // A beam is drawn for as long as an explosion's flash lasts (FX_R06.04.05).
        case SimEvent.Beamed beam ->
            beams.add(
                new Beam(
                    beam.fromX(),
                    beam.fromY(),
                    beam.toX(),
                    beam.toY(),
                    beam.slot(),
                    tuning.explosionFlashLife()));
        case SimEvent.Jumped jump -> {
          // A flash where the ship left and where it came out (FX_R06.04.11).
          if (flashShare > 0) {
            double radius = view.ship(jump.slot()).radius() * JUMP_FLASH;
            flashes.add(
                jump.fromX(), jump.fromY(), radius, tuning.explosionFlashLife(), flashShare);
            flashes.add(jump.toX(), jump.toY(), radius, tuning.explosionFlashLife(), flashShare);
          }
        }
        case SimEvent.WentThrough through -> {
          // A flash at the mouth it went in at and at the pair it came out at (FX_R07.03.15).
          if (flashShare > 0) {
            // Its radius as it went through: its index may have moved by the frame's end.
            double radius = through.radius() * JUMP_FLASH;
            flashes.add(
                through.fromX(), through.fromY(), radius, tuning.explosionFlashLife(), flashShare);
            flashes.add(
                through.toX(), through.toY(), radius, tuning.explosionFlashLife(), flashShare);
          }
        }
        case SimEvent.BrokeOff piece -> {
          // A piece of a wall that wears breaks off as a small explosion whose flash would be as
          // wide as the piece, its sparks in the wall's colour and with no flash (FX_R07.07).
          double size = piece.size() / tuning.explosionFlashRadius();
          particles.emitBurst(
              piece.x(),
              piece.y(),
              0,
              0,
              (int) Math.round(tuning.explosionSparks() * size * particleShare),
              tuning.explosionSparkSpeed() * size,
              tuning.explosionSparkLife(),
              WornMarks.colour(view, piece.wall()));
        }
        case SimEvent.Collided hit when hit.mover() == SimEvent.Mover.SHIP ->
            // Sparks in proportion to how hard the ship hit (FX_R14.14).
            particles.emitBurst(
                hit.x(),
                hit.y(),
                0,
                0,
                (int)
                    Math.round(hit.impactSpeed() * tuning.contactSparksPerSpeed() * particleShare),
                hit.impactSpeed(),
                tuning.explosionSparkLife());
        case SimEvent.WaveBegan began -> {
          // The display tells of a wave coming in for a while (FX_R09.01.04).
          waveBegan = began;
          waveBanner = tuning.wavesBannerSeconds();
        }
        case SimEvent.Damaged damaged
            when damaged.shieldLoss() > 0 && damaged.slot() < players.size() -> {
          // The shield shows the side the hit came from (FX_R14.14).
          ShipState ship = view.ship(damaged.slot());
          shieldHits.hit(
              damaged.slot(),
              Math.atan2(damaged.y() - ship.y(), damaged.x() - ship.x()),
              tuning.shieldMarkLife());
        }
        default -> {}
      }
    }
    for (int slot = 0; slot < wasDestroyed.length && slot < view.shipCount(); slot++) {
      wasDestroyed[slot] = view.status(slot).destroyed();
      // A ship destroyed while its display tells of a dry return is told no more of it.
      dryLeft[slot] = wasDestroyed[slot] ? 0 : dryLeft[slot];
    }
    speedLines.update(seconds);
    typed += missionText.type(seconds);
    stunts.age(seconds);
    for (int slot = players.size(); slot < view.shipCount(); slot++) {
      // The computer's ships burn as the players' do (FX_R12.06).
      if (!view.status(slot).destroyed()) {
        particles.emitExhaust(
            view.ship(slot), view.ship(slot).thrust() * particleShare, seconds, tuning);
      }
    }
    for (int slot = 0; slot < players.size(); slot++) {
      ShipState state = view.ship(slot);
      ShipStatus status = view.status(slot);
      if (!status.destroyed()) {
        particles.emitExhaust(
            state,
            (status.afterburner() ? afterburnerFactor : state.thrust()) * particleShare,
            seconds,
            tuning,
            flame(slot));
        particles.emitSideExhaust(state, particleShare, seconds, tuning, flame(slot));
      }
      int player = players.get(slot);
      boolean person = !bots.get(slot);
      map[slot] = person && input.isHeld(player, Action.MAP);
      int direction =
          person
              ? (input.isHeld(player, Action.ZOOM_IN) ? 1 : 0)
                  - (input.isHeld(player, Action.ZOOM_OUT) ? 1 : 0)
              : 0;
      if (direction != 0) {
        factor[slot] =
            Math.max(
                0.25,
                Math.min(
                    8, factor[slot] * Math.pow(2, direction * seconds / ZOOM_DOUBLING_SECONDS)));
      }
      // While the player fires, the zoom changes at most half as fast (FX_R08.16).
      boolean firing = person && input.isHeld(player, Action.FIRE);
      anyoneFiring |= firing;
      double wanted =
          autoZoom
              ? zooms
                  .get(slot)
                  .update(
                      view,
                      focus(view, slot),
                      view.status(slot).team(),
                      tuning,
                      aspect,
                      seconds,
                      firing ? 0.5 : 1.0)
              : fixedHalf();
      // Held, the full-zoom key shows the largest view whatever the player's own zoom, so the view
      // asked for is scaled up by it (FX_R08.11).
      MotherShipState mother = aboard(view, slot);
      if (mother != null) {
        // Aboard a mother ship, the view holds the whole ship and some of its fighting distance
        // round it (FX_R03.13, docs/adr/0117).
        wanted =
            Math.max(
                wanted,
                Math.min(
                    tuning.cameraMaxView(), mother.radius() + tuning.cameraFightDistance() / 2));
      }
      half[slot] =
          person && input.isHeld(player, Action.ZOOM_FULL)
              ? tuning.cameraMaxView() * factor[slot]
              : wanted;
    }
    particles.update(view, seconds, tuning);
    if (!dust.filled()) {
      dust.fill(view, level.dust(), particleShare, tuning);
    }
    dust.update(view, seconds, tuning);
    // Each racing ship's lap, for the best lap's ghost (FX_R09.06, docs/adr/0106).
    ghost.record(view, tuning.ghostSampleSeconds());
    // The shared view moves as each player's own view does: smoothly, and at half the pace while
    // anyone fires (FX_R08.16, the builder's reading for the shared camera; docs/adr/0038). It
    // aims for a view in which what it frames lies clear of the interface (docs/adr/0089).
    SharedFrame.View target =
        split ? new SharedFrame.View(sharedTarget(view), 0) : clearTarget(view);
    double pace = anyoneFiring ? 0.5 : 1.0;
    shared =
        shared < 0
            ? target.half()
            : AutoZoom.approach(shared, target.half(), seconds, tuning, pace);
    lift = AutoZoom.approach(lift, target.lift(), seconds, tuning, pace);
    anyoneFiring = false;
    split = splitFromStart || splitAfter(split, shared, tuning);
  }

  /**
   * The points a player's aerobatics have given in the match, which a profile keeps to unlock looks
   * (FX_R13.05, FX_R13.12).
   *
   * @param slot the player's slot
   * @return the sum
   */
  public int stuntPoints(int slot) {
    return stunts.points(slot);
  }

  /**
   * The laps of the race being flown, and the ghost of the best lap shown in it (FX_R09.06).
   *
   * @return the race's ghost
   */
  public Ghost ghost() {
    return ghost;
  }

  /** Whether the events of this update destroyed a player's ship. */
  private boolean destroyedNow(int slot) {
    for (SimEvent.Destroyed gone : destroyed) {
      if (gone.slot() == slot) {
        return true;
      }
    }
    return false;
  }

  /**
   * Draws each person's ghost, of their own best lap, where its ship was at this moment of the
   * race, faint, in that player's colour, on the level and under everything that flies (FX_R09.06,
   * docs/adr/0106, 0107).
   */
  private void addGhost(
      WorldView view, double alpha, CameraState camera, int width, int height, DrawList out) {
    for (int slot = 0; slot < bots.size(); slot++) {
      if (bots.get(slot)) {
        continue;
      }
      ghost.draw(
          slot,
          (view.tick() + alpha) * SimConstants.TICK_SECONDS,
          classOf(slot),
          GameScene.colour(looks, slot),
          (float) tuning.ghostStrength(),
          camera,
          width,
          height,
          out);
    }
  }

  /**
   * Whether the screen is split after a frame (FX_R08.12, FX_R08.17, docs/adr/0106): the panes of a
   * split screen join into one shared view when the shared view comes below {@code
   * camera.joinShare} of the largest view, and split again when it goes beyond the largest view.
   * Between the two the screen stays as it was, so that players at the edge of one threshold do not
   * make the picture jump back and forth.
   *
   * @param split whether the screen was split
   * @param shared how much the shared view shows now: the distance from the middle to the top, in e
   * @param tuning the client's values, with the largest view and the share
   * @return whether it is split now
   */
  public static boolean splitAfter(boolean split, double shared, ClientTuning tuning) {
    if (shared > tuning.cameraMaxView()) {
      return true;
    }
    if (shared < tuning.cameraJoinShare() * tuning.cameraMaxView()) {
      return false;
    }
    return split;
  }

  /**
   * How large an explosion is drawn and heard: 1 for the reference push, twice that for a push four
   * times as strong (FX_R14.13). The push follows the mass of what exploded (FX_R14.05).
   *
   * @param explosion the explosion
   * @param tuning the client's values
   * @return the size, greater than zero
   */
  static double size(SimEvent.Exploded explosion, ClientTuning tuning) {
    return Math.sqrt(explosion.impulse() / tuning.explosionReferenceImpulse());
  }

  /**
   * Shows an explosion (FX_R14.13): a flash, sparks and smoke, and a shake of each camera that sees
   * it, all as large as the explosion and as much as the settings allow (FX_R14.16).
   */
  private void explode(WorldView view, SimEvent.Exploded explosion) {
    double size = size(explosion, tuning);
    slowdown.explosion(size, tuning);
    double x = explosion.x();
    double y = explosion.y();
    if (flashShare > 0) {
      flashes.add(
          x, y, tuning.explosionFlashRadius() * size, tuning.explosionFlashLife(), flashShare);
    }
    int sparks = (int) Math.round(tuning.explosionSparks() * size * particleShare);
    int owner = owner(explosion);
    String style =
        owner < 0 || owner >= worn.size() ? ProfilesDef.STANDARD : worn.get(owner).explosion();
    switch (style) {
      case ProfilesDef.RING ->
          // A ring of sparks, as many, at the fastest spark's speed (docs/adr/0106).
          particles.emitRing(
              x, y, sparks, tuning.explosionSparkSpeed() * size, tuning.explosionSparkLife());
      case ProfilesDef.EMBERS ->
          particles.emitBurst(
              x,
              y,
              0,
              0,
              sparks,
              tuning.explosionSparkSpeed() * size,
              tuning.explosionSparkLife(),
              GameScene.colour(looks, owner));
      default ->
          particles.emitBurst(
              x, y, 0, 0, sparks, tuning.explosionSparkSpeed() * size, tuning.explosionSparkLife());
    }
    particles.emitSmoke(
        x,
        y,
        (int) Math.round(tuning.explosionSmoke() * size * particleShare),
        tuning.explosionSmokeSpeed() * size,
        tuning.explosionSmokeLife());
    // Each camera shakes by how near the explosion is to what it shows: fully within its view,
    // fading to nothing at three times as far, as the sound does (FX_R15.03).
    List<AudioDirector.Listener> cameras = listeners(view);
    for (int pane = 0; pane < cameras.size(); pane++) {
      double near = AudioDirector.fade(x, y, List.of(cameras.get(pane)), SHAKE_FADE_VIEWS);
      shake[pane] = Math.max(shake[pane], tuning.shakeAmplitude() * size * near * shakeShare);
    }
  }

  /**
   * The player's slot whose ship an explosion is, when a player's ship was destroyed where it
   * happened in the same step; -1 for any other explosion.
   */
  private int owner(SimEvent.Exploded explosion) {
    for (SimEvent.Destroyed gone : destroyed) {
      if (gone.tick() == explosion.tick()
          && Math.hypot(gone.x() - explosion.x(), gone.y() - explosion.y()) < SAME_PLACE) {
        return gone.slot();
      }
    }
    return -1;
  }

  /** How near, in e, an explosion must be to a destroyed ship to be that ship's. */
  private static final double SAME_PLACE = 1e-6;

  /**
   * How far a pane's camera is thrown about now (FX_R08.15).
   *
   * @param pane 0 for the shared camera, or a slot's pane when the screen is split
   * @return a share of the distance from the middle of the pane to its top
   */
  public double shake(int pane) {
    return shake[pane];
  }

  /** The camera thrown off its place by the shake, in a new direction each frame. */
  private CameraState shaken(CameraState camera, int pane, int height) {
    if (shake[pane] == 0) {
      return camera;
    }
    double angle = shakeDirection.nextDouble() * 2 * Math.PI;
    double distance = shake[pane] * height / 2.0 / camera.zoom();
    return new CameraState(
        camera.x() + Math.cos(angle) * distance,
        camera.y() + Math.sin(angle) * distance,
        camera.zoom());
  }

  /**
   * Where the cameras are, for placing the sounds (FX_R15.03): the shared camera, or each player's.
   *
   * @param view the world
   * @return one listener per pane
   */
  public List<AudioDirector.Listener> listeners(WorldView view) {
    List<AudioDirector.Listener> listeners = new ArrayList<>();
    if (!split) {
      double[] centre = sharedCentre(view, 0);
      listeners.add(new AudioDirector.Listener(centre[0], centre[1], sharedHalf(view) * aspect));
      return listeners;
    }
    for (int slot = 0; slot < players.size(); slot++) {
      ShipState state = focus(view, slot);
      listeners.add(
          new AudioDirector.Listener(state.x(), state.y(), half[slot] / factor[slot] * aspect));
    }
    return listeners;
  }

  /**
   * The match's particles: the exhaust, sparks and smoke in flight (FX_R14.07, FX_R14.13), for the
   * stress level that keeps them full (FX_R19.01, docs/adr/0102) and for the tests, since style B's
   * young exhaust and sparks are white as the stars are and the store, not the colour, tells them
   * apart (docs/adr/0100).
   *
   * @return the particles
   */
  public Particles particles() {
    return particles;
  }

  /**
   * The share of its speed the match is to run at in the next frame: below 1 for a moment after a
   * huge explosion in a game of one player, else 1 (FX_R14.18).
   *
   * @return more than 0, at most 1
   */
  public double pace() {
    return slowdown.pace(tuning);
  }

  /**
   * Lets real time pass for the slowdown, which lasts a moment of real time whatever the game's
   * pace.
   *
   * @param seconds real time since the previous frame
   */
  public void passRealTime(double seconds) {
    slowdown.pass(seconds);
  }

  /**
   * The speed lines of the players' ships in play (FX_R14.15): over the effects, under the ships.
   */
  private void addSpeedLines(
      WorldView view, double alpha, CameraState camera, int width, int height, DrawList out) {
    double ahead = alpha * SimConstants.TICK_SECONDS;
    double scale = Camera.screenScale(height);
    for (int slot = 0; slot < players.size(); slot++) {
      if (view.status(slot).destroyed()) {
        continue;
      }
      ShipState ship = view.ship(slot);
      double share = speedLines.share(slot, ship, softCap, tuning);
      if (share > 0) {
        speedLines.add(
            ship,
            share,
            camera.screenX(ship.x() + ship.velocityX() * ahead, width),
            camera.screenY(ship.y() + ship.velocityY() * ahead, height),
            ship.radius() * 2 * camera.zoom(),
            scale,
            tuning,
            out);
      }
    }
  }

  /**
   * The match's star dust (FX_R14.08). The game never asks for it: it is the tests' way to see the
   * dust the match keeps.
   *
   * @return the dust
   */
  public Dust dust() {
    return dust;
  }

  /**
   * How much the shared camera shows: the view of the latest frame, or before the first frame what
   * it will ask for.
   *
   * @param view the world
   * @return the distance from the middle of the pane to the top, in e
   */
  public double sharedHalf(WorldView view) {
    return shared < 0 ? sharedTarget(view) : shared;
  }

  /**
   * How much the shared camera must show to frame every ship in play: the largest of the players'
   * own views, and the spread of the ships with a margin.
   */
  private double sharedTarget(WorldView view) {
    double minX = Double.MAX_VALUE;
    double maxX = -Double.MAX_VALUE;
    double minY = Double.MAX_VALUE;
    double maxY = -Double.MAX_VALUE;
    double largest = 0;
    for (int slot = 0; slot < players.size(); slot++) {
      if (!inPlay(view, slot)) {
        continue;
      }
      ShipState state = focus(view, slot);
      minX = Math.min(minX, state.x());
      maxX = Math.max(maxX, state.x());
      minY = Math.min(minY, state.y());
      maxY = Math.max(maxY, state.y());
      largest = Math.max(largest, half[slot] / factor[slot]);
    }
    if (minX > maxX) {
      // Every ship is destroyed at once, as two that hit each other last: keep the view there was,
      // or the largest one before there was any.
      return shared > 0 ? shared : tuning.cameraMaxView();
    }
    double spread = Math.max((maxY - minY) / 2, (maxX - minX) / 2 / aspect) * MARGIN;
    return Math.max(largest, spread);
  }

  /**
   * How much the shared camera must show for the seats' ships, and a team mode's objects in the
   * picture, to lie clear of the displays and the radar (docs/adr/0089, the builder's choice): at
   * least what the ships ask, and at most the largest view; at the largest view still raised or
   * lowered, so that what lies at the world's top edge comes out from under the goal box
   * (docs/adr/0130). A view of one seat is that ship's own, in the middle and stopped at the
   * world's edges as FX_R08.18 asks, and is left as it is.
   */
  private SharedFrame.View clearTarget(WorldView view) {
    double half = sharedTarget(view);
    if (players.size() < 2) {
      return new SharedFrame.View(half, 0);
    }
    // The displays as the shared pane shows them now, one in the corner of each seat.
    List<HudLook.Display> hud = new ArrayList<>();
    for (int slot = 0; slot < players.size(); slot++) {
      hud.add(display(view, slot, slot, sharedWidth, sharedHeight));
    }
    double[] centre = sharedCentre(view, 0);
    return SharedFrame.clear(
        view,
        players.size(),
        centre[0],
        centre[1],
        half,
        tuning.cameraMaxView(),
        sharedWidth,
        sharedHeight,
        SharedFrame.covered(hud, gaugeNames(), sharedWidth, sharedHeight, textScale));
  }

  /** Where the shared camera looks: the middle of the ships in play, or of all when none is. */
  private double[] sharedCentre(WorldView view, double alpha) {
    if (cameraLeft > 0) {
      return new double[] {cameraX, cameraY};
    }
    // Between steps the ships are drawn further along their way, and the camera goes with them
    // (FX_R04.01).
    double between = alpha * SimConstants.TICK_SECONDS;
    double minX = Double.MAX_VALUE;
    double maxX = -Double.MAX_VALUE;
    double minY = Double.MAX_VALUE;
    double maxY = -Double.MAX_VALUE;
    for (int pass = 0; pass < 2 && minX > maxX; pass++) {
      for (int slot = 0; slot < players.size(); slot++) {
        if (pass == 0 && !inPlay(view, slot)) {
          continue;
        }
        ShipState state = focus(view, slot);
        double x = state.x() + state.velocityX() * between;
        double y = state.y() + state.velocityY() * between;
        minX = Math.min(minX, x);
        maxX = Math.max(maxX, x);
        minY = Math.min(minY, y);
        maxY = Math.max(maxY, y);
      }
    }
    return new double[] {(minX + maxX) / 2, (minY + maxY) / 2};
  }

  /**
   * Where the shared camera looks in a frame, before any shake: at the middle of the ships in play,
   * showing as much as the shared view has come to, raised as far as it has been to keep the radar
   * clear, and stopped at the edges of the world, the bottom edge as high as it is raised
   * (docs/adr/0089).
   *
   * @param view the world
   * @param alpha how far real time has come into the next step
   * @param width width of the screen in pixels
   * @param height height of the screen in pixels
   * @return where the camera looks
   */
  public CameraState sharedCamera(WorldView view, double alpha, int width, int height) {
    double[] centre = sharedCentre(view, alpha);
    return SharedFrame.place(centre[0], centre[1], sharedHalf(view), lift, view, width, height);
  }

  /**
   * The panes of the screen.
   *
   * @param view the world
   * @param alpha how far real time has come into the next step
   * @param width width of the screen in pixels
   * @param height height of the screen in pixels
   * @return one pane, or one per player when the screen is split
   */
  public List<GamePane> panes(WorldView view, double alpha, int width, int height) {
    List<GamePane> panes = new ArrayList<>();
    int n = players.size();
    if (!split) {
      aspect = (double) width / height;
      CameraState camera = sharedCamera(view, alpha, width, height);
      List<HudLook.Display> hud = new ArrayList<>();
      for (int slot = 0; slot < n; slot++) {
        hud.add(display(view, slot, slot, width, height));
      }
      if (beside != null) {
        // A test play's panel, in the upper right corner (FX_R11.16), laid out with the displays.
        hud.add(new HudLook.Display(beside, null, HudLook.Board.NONE));
      }
      sharedWidth = width;
      sharedHeight = height;
      List<Integer> people = new ArrayList<>();
      for (int slot = 0; slot < n; slot++) {
        if (!bots.get(slot)) {
          people.add(slot);
        }
      }
      panes.add(
          pane(view, alpha, shaken(camera, 0, height), camera, 0, 0, width, height, hud, people));
      return panes;
    }
    boolean two = n == 2;
    int paneWidth = width / 2;
    int paneHeight = two ? height : height / 2;
    aspect = (double) paneWidth / paneHeight;
    for (int slot = 0; slot < n; slot++) {
      int x = (slot % 2) * paneWidth;
      int y = two ? 0 : (slot < 2 ? paneHeight : 0);
      ShipState state = focus(view, slot);
      CameraState camera =
          Camera.follow(state, alpha, half[slot], factor[slot], view, paneWidth, paneHeight);
      panes.add(
          pane(
              view,
              alpha,
              shaken(camera, slot, paneHeight),
              camera,
              x,
              y,
              paneWidth,
              paneHeight,
              List.of(display(view, slot, 0, paneWidth, paneHeight)),
              List.of(slot)));
    }
    return panes;
  }

  /** The mother ship a seat is aboard, at its helm or its guns (FX_R03.13), or null. */
  static MotherShipState aboard(WorldView view, int slot) {
    for (MotherShipState mother : view.motherShips()) {
      if (!mother.destroyed() && mother.aboard(slot)) {
        return mother;
      }
    }
    return null;
  }

  /**
   * What a seat's camera follows: its own ship, or the mother ship it is aboard, as a ship of its
   * radius where it is, moving as it moves.
   */
  static ShipState focus(WorldView view, int slot) {
    MotherShipState mother = aboard(view, slot);
    return mother == null
        ? view.ship(slot)
        : new ShipState(
            mother.x(),
            mother.y(),
            mother.velocityX(),
            mother.velocityY(),
            mother.heading(),
            0,
            0,
            mother.radius(),
            false,
            0);
  }

  /** Tells whether a seat is in play: its ship, or aboard a mother ship. */
  private static boolean inPlay(WorldView view, int slot) {
    return !view.status(slot).destroyed() || aboard(view, slot) != null;
  }

  /**
   * One pane: the world through the shaken camera, and the radar and arrows of the still one, since
   * the interface does not shake.
   */
  private GamePane pane(
      WorldView view,
      double alpha,
      CameraState camera,
      CameraState still,
      int x,
      int y,
      int width,
      int height,
      List<HudLook.Display> displays,
      List<Integer> owners) {
    List<HudBlock> hud = displays.stream().map(HudLook.Display::block).toList();
    for (int owner : owners) {
      if (map[owner]) {
        // While a player of the pane holds the map key, the pane is the map of the whole level,
        // without the radar or the bending of explosions (FX_R16.08); framed, with its legend
        // under it (docs/adr/0127).
        List<double[]> goals = MissionMarks.of(mission, level, view);
        MapLook.Legend legend =
            new MapLook.Legend(
                mapNames(),
                MapLook.kinds(level, view, goals, owners),
                PlayerLook.COLOURS.get(looks.get(owner)),
                otherShip(view, owners));
        float below = MapLook.below(legend, width, height, textScale);
        return new GamePane(
            x,
            y,
            width,
            height,
            MapView.build(level, view, goals, owners, looks, width, height, below),
            List.of(),
            List.of(),
            Lights.glow(tuning),
            colours,
            new DrawList(),
            hud,
            HudLook.joined(
                MapLook.draw(legend, view.width(), view.height(), width, height, textScale),
                HudLook.draw(
                    displays, gaugeNames(), width, height, textScale, backdrop(), List.of())));
      }
    }
    List<PredictedPath> predicted = new ArrayList<>();
    for (int slot = 0; slot < players.size(); slot++) {
      ShipState state = view.ship(slot);
      predicted.add(
          paths && !bots.get(slot) && !state.landed() && !view.status(slot).destroyed()
              ? view.predictPath(
                  state.x(),
                  state.y(),
                  state.velocityX(),
                  state.velocityY(),
                  tuning.assistPathSeconds(),
                  PATH_POINTS)
              : null);
    }
    List<Ring> rings = WaveRings.rings(view, alpha, camera, width, height, distortion);
    List<double[]> goals = MissionMarks.of(mission, level, view);
    DrawList scene =
        GameScene.build(
            view,
            alpha,
            camera,
            particles,
            dust,
            flashes,
            shieldHits,
            shapes(),
            computerShapes,
            darts,
            beamLines(),
            looks,
            predicted,
            worn,
            level.decor(),
            width,
            height,
            calm,
            (float) tuning.flashCalmProtected(),
            tuning,
            back -> {
              if (grid) {
                BendingGrid.add(
                    view, camera, width, height, Camera.screenScale(height), tuning, calm, back);
              }
            },
            under -> {
              if (LevelDef.EDGE_WRAP.equals(level.edge())) {
                // Where the world goes round, a faint seam (docs/release/1.0/stream-f.md).
                SceneBuilder.addSeam(
                    view.width(),
                    view.height(),
                    camera,
                    width,
                    height,
                    Camera.screenScale(height),
                    under);
              }
              LevelMarks.add(level, view, camera, width, height, looks, under);
              addGhost(view, alpha, camera, width, height, under);
              TeamMarks.add(view, camera, width, height, under);
              addGates(view, camera, width, height, owners, under);
              MissionMarks.draw(goals, camera, width, height, under);
            },
            over -> {
              addSpeedLines(view, alpha, camera, width, height, over);
              MotherMarks.add(
                  view,
                  computerShapes,
                  slot -> PlayerLook.COLOURS.get(looks.get(slot)),
                  camera,
                  width,
                  height,
                  over);
              TeamMarks.addCarried(view, camera, width, height, over);
            });
    List<Light> lights =
        Lights.of(view, alpha, camera, width, height, tuning, afterburnerFactor, flashes);
    return new GamePane(
        x,
        y,
        width,
        height,
        scene,
        rings,
        lights,
        Lights.glow(tuning),
        colours,
        Radar.build(
            view,
            still,
            width,
            height,
            looks,
            owners,
            gates,
            goals,
            LevelDef.EDGE_WRAP.equals(level.edge())),
        hud,
        HudLook.draw(
            displays,
            gaugeNames(),
            width,
            height,
            textScale,
            backdrop(),
            underDisplays(view, camera, width, height)));
  }

  /**
   * What in play a display's ground fades over: the ships and the shots (the W9 image review's D1),
   * and a team mode's objects, as the radar fades over them (docs/adr/0130).
   */
  private static List<float[]> underDisplays(
      WorldView view, CameraState camera, int width, int height) {
    List<float[]> under = new ArrayList<>(Backdrops.inPlay(view, camera, width, height));
    under.addAll(SharedFrame.objects(view, camera, width, height));
    return under;
  }

  /**
   * Draws the race's gates as lines across their direction, with a mark of the way they point; the
   * next gate of the pane's players brighter (FX_R07.03.10).
   */
  private void addGates(
      WorldView view,
      CameraState camera,
      int width,
      int height,
      List<Integer> owners,
      DrawList out) {
    List<GateDef> next = new ArrayList<>();
    for (int owner : owners) {
      GateDef gate = Radar.nextGate(view, owner, gates);
      if (gate != null) {
        next.add(gate);
      }
    }
    for (GateDef gate : gates) {
      double dirX = Math.cos(Math.toRadians(gate.directionDegrees()));
      double dirY = Math.sin(Math.toRadians(gate.directionDegrees()));
      double hx = -dirY * gate.width() / 2;
      double hy = dirX * gate.width() / 2;
      float strength = next.contains(gate) ? 1f : 0.4f;
      out.add(
          new DrawList.Polyline(
              new float[] {
                camera.screenX(gate.x() - hx, width),
                camera.screenY(gate.y() - hy, height),
                camera.screenX(gate.x() + hx, width),
                camera.screenY(gate.y() + hy, height)
              },
              false,
              Palette.WHITE,
              strength));
      // A chevron at the middle, pointing the way the gate is passed.
      double size = gate.width() / 8;
      out.add(
          new DrawList.Polyline(
              new float[] {
                camera.screenX(gate.x() - dirX * size + hx / 4, width),
                camera.screenY(gate.y() - dirY * size + hy / 4, height),
                camera.screenX(gate.x(), width),
                camera.screenY(gate.y(), height),
                camera.screenX(gate.x() - dirX * size - hx / 4, width),
                camera.screenY(gate.y() - dirY * size - hy / 4, height)
              },
              false,
              Palette.WHITE,
              strength));
    }
  }

  /**
   * The outline of each player's slot, and of each slot a bot flies in a team mode's free place
   * (docs/adr/0083).
   */
  private List<ShipDef> shapes() {
    List<ShipDef> shapes = new ArrayList<>();
    for (int slot = 0; slot < Math.max(players.size(), flown.size()); slot++) {
      shapes.add(classOf(slot));
    }
    return shapes;
  }

  /** The beams to draw: from, to, the slot that fired, and how much is left of each, 0 to 1. */
  private List<double[]> beamLines() {
    List<double[]> lines = new ArrayList<>();
    for (Beam beam : beams) {
      lines.add(
          new double[] {
            beam.fromX(),
            beam.fromY(),
            beam.toX(),
            beam.toY(),
            beam.slot(),
            beam.left() / tuning.explosionFlashLife()
          });
    }
    return lines;
  }

  /** The weapons' names in the display; a weapon without one is shown by its id. */
  private static String weaponName(String id, Texts texts) {
    return switch (id) {
      case "cannon" -> texts.get("weapon.cannon");
      case "spreader" -> texts.get("weapon.spreader");
      case "rocket" -> texts.get("weapon.rocket");
      case "missile" -> texts.get("weapon.missile");
      case "laser" -> texts.get("weapon.laser");
      default -> id;
    };
  }

  /** The display's name of a second weapon's rounds: bombs, mines or missiles. */
  private static String roundsName(String id, Texts texts) {
    return switch (id) {
      case "bomb" -> texts.get("hud.rounds.bomb");
      case "mine" -> texts.get("hud.rounds.mine");
      case "missile" -> texts.get("hud.rounds.missile");
      default -> id;
    };
  }

  private static String weaponLine(ShipDef ship, List<WeaponDef> weapons, Texts texts) {
    if (ship.weapons().isEmpty()) {
      return texts.get("weapon.none");
    }
    String id = ship.weapons().get(0);
    String name = weaponName(id, texts);
    for (WeaponDef weapon : weapons) {
      if (weapon.id().equals(id)) {
        return weapon.ammoCost() > 0
            ? texts.format("weapon.ammo", name)
            : texts.format("weapon.energy", name);
      }
    }
    return name;
  }

  /** Tells whether a ship is outside the playing field. */
  private static boolean outside(WorldView view, ShipState ship) {
    return ship.x() < 0 || ship.y() < 0 || ship.x() > view.width() || ship.y() > view.height();
  }

  /**
   * How much of the ground a backdrop under text over the world lays: the tuning's value.
   *
   * @return 0 to 1
   */
  float backdrop() {
    return (float) tuning.backdropStrength();
  }

  /**
   * One player's heads-up display: what the ship has left, its speed, weapon, lives and goal. A
   * mission's lines are fitted to the pane the display stands in ({@link #missionLines}).
   */
  HudBlock hud(WorldView view, int slot, int corner, int paneWidth, int paneHeight) {
    return display(view, slot, corner, paneWidth, paneHeight).block();
  }

  /**
   * One player's display as the composer draws it (docs/adr/0130): its lines, what its dials and
   * strip read, and which of its lines are its lives and the match's goal, for the ships after the
   * name and the goal box.
   */
  HudLook.Display display(WorldView view, int slot, int corner, int paneWidth, int paneHeight) {
    Told told = new Told();
    ScreenLayout.Hud layout = new ScreenLayout.Hud(paneWidth, paneHeight, textScale);
    ShipStatus status = view.status(slot);
    ShipState state = view.ship(slot);
    List<String> lines = new ArrayList<>();
    int player = players.get(slot) + 1;
    lines.add(
        bots.get(slot)
            ? names.get(slot) != null
                ? texts.format("bot.named", names.get(slot))
                : texts.format("hud.playerBot", player)
            : names.get(slot) != null ? names.get(slot) : texts.format("player.name", player));
    MotherShipState mother = aboard(view, slot);
    if (mother != null) {
      // Aboard a mother ship: the post, and at the helm the ship's speed (FX_R03.13).
      lines.add(
          mother.helm() == slot
              ? texts.format(
                  "hud.helm",
                  mother.id(),
                  Texts.number(Math.hypot(mother.velocityX(), mother.velocityY()), 0))
              : texts.format("hud.gunner", mother.id()));
    } else if (status.destroyed()) {
      lines.add(
          status.lives() > 0
              ? texts.format("hud.respawn", Texts.number(status.respawnIn(), 1))
              : texts.get("hud.out"));
    } else {
      // A shield in directions shows each part: front, left, back, right (FX_R06.11, 0114).
      List<Double> parts = status.sectors();
      lines.add(
          parts.isEmpty()
              ? texts.format(
                  "hud.hullShield",
                  Texts.number(status.hull(), 0),
                  Texts.number(status.shield(), 0))
              : texts.format(
                  "hud.hullSectors",
                  Texts.number(status.hull(), 0),
                  Texts.number(parts.get(0), 0),
                  Texts.number(parts.get(1), 0),
                  Texts.number(parts.get(2), 0),
                  Texts.number(parts.get(3), 0)));
      lines.add(
          texts.format(
              "hud.energyFuel", Texts.number(status.energy(), 0), Texts.number(status.fuel(), 0)));
      lines.add(
          texts.format(
              "hud.speedWeapon",
              Texts.number(state.speed(), 0),
              slot < flown.size() ? weaponLine(classOf(slot), weapons, texts) : weaponLine));
      // What the ship weighs and what the engine makes of it, so that a heavy load can be seen
      // (FX_R03.05); and what it carries, which a pad can change (FX_R03.07).
      lines.add(
          texts.format(
              "hud.load", Texts.number(status.mass(), 1), Texts.number(status.acceleration(), 0)));
      // The equipment, a jump's charge while it charges (FX_R06.04.11), and the rounds left of the
      // second weapon: the fighter's bombs, the bomber's mines or the scout's missiles.
      String kit = kit(status);
      ShipDef flies = classOf(slot);
      int second = flies.weapons().size() > 1 ? 1 : -1;
      String secondId = second > 0 ? flies.weapons().get(second) : "";
      lines.add(
          second > 0 && flies.magazine(secondId) > 0 && second < status.rounds().size()
              ? texts.format(
                  "hud.kit", kit, roundsName(secondId, texts), status.rounds().get(second))
              : texts.format("hud.kitOnly", kit));
    }
    RaceStatus race = view.race(slot);
    WavesStatus waves = view.waves();
    if (waves.waves() > 0) {
      // In the waves: the lives, and the wave under way or coming (FX_R09.01.04).
      told.from = lines.size();
      told.lives = status.lives();
      lines.add(texts.format("hud.livesTogether", status.lives()));
      told.head(texts.get("hud.box.waves"));
      lines.add(
          waves.nextIn() > 0
              ? texts.format(
                  "hud.waveComing", waves.wave(), waves.waves(), Texts.number(waves.nextIn(), 0))
              : texts.format("hud.wave", waves.wave(), waves.waves(), waves.left()));
      told.head(lines.getLast());
      if (waveBanner > 0 && waveBegan != null && waveBegan.wave() == waves.wave()) {
        // For a while after a wave comes in, a line more says so.
        lines.add(
            texts.format("hud.waveBegan", waveBegan.wave(), waves.waves(), waveBegan.ships()));
        told.head(lines.getLast());
      }
      told.to = lines.size();
    } else if (mission != null) {
      // The lines that follow the mission's keep their room: at most four.
      told.from = lines.size();
      told.lives = status.lives();
      missionLines(
          view,
          status,
          lines,
          layout.lines() - lines.size() - 4 - HudLook.FRAME_LINES,
          HudLook.room(layout, corner),
          told.goal);
      told.to = lines.size();
    } else if (view.teams().on()) {
      // In a team mode: the points, the time, and what the ship carries (docs/adr/0081).
      teamLines(view, slot, lines, told);
    } else if (race.gates() > 0) {
      // In a race: the next gate and the time, or the time at the finish (FX_R09.05).
      lines.add(
          race.finished()
              ? texts.format("hud.finished", Texts.number(race.seconds(), 1))
              : texts.format(
                  "hud.gate", race.nextGate(), race.gates(), Texts.number(race.seconds(), 1)));
    } else {
      told.from = lines.size();
      told.lives = status.lives();
      lines.add(texts.format("hud.lives", status.lives()));
      told.head(texts.get("hud.box.lastShip"));
      told.to = lines.size();
    }
    if (!status.destroyed() && outside(view, state)) {
      // Beyond a soft edge the pull brings the ship back; the player is told why (FX_R07.05).
      lines.add(texts.get("hud.outside"));
    }
    if (status.invulnerable() > 0 && !status.destroyed()) {
      lines.add(texts.format("hud.protected", Texts.number(status.invulnerable(), 1)));
    }
    if (dryLeft[slot] > 0) {
      lines.add(texts.get("hud.backDry"));
    }
    if (!status.destroyed() || mother != null) {
      // A mother ship near: its parts and what is left of them (FX_R03.12, docs/adr/0084); aboard
      // one, its own first.
      MotherMarks.display(view, focus(view, slot), tuning.cameraFightDistance(), texts, lines);
    }
    // The points of the player's aerobatics, and the stunt just flown (FX_R13.05).
    stunts.display(slot, texts, lines);
    return new HudLook.Display(
        new HudBlock(PlayerLook.COLOURS.get(looks.get(slot)), lines, corner),
        gauges(view, slot),
        told.board(texts.get("hud.box.goal")));
  }

  /** What a display tells apart from its dials, gathered as its lines are written. */
  private static final class Told {
    /** The lives; -1 when the display tells none. */
    int lives = -1;

    /** The first of the lines that the lives and the goal box stand for. */
    int from;

    /** After the last of them. */
    int to;

    /** The goal box's lines. */
    final List<HudLook.Goal> goal = new ArrayList<>();

    void head(String text) {
      goal.add(new HudLook.Goal(HudLook.Mark.HEAD, text));
    }

    HudLook.Board board(String title) {
      return lives < 0 && goal.isEmpty()
          ? HudLook.Board.NONE
          : new HudLook.Board(lives, title, goal, from, to);
    }
  }

  /** What the equipment's chip says: that it is ready, or a jump's charge (FX_R06.04.11). */
  private String kitState(ShipStatus status) {
    if (status.ability() == net.force2dev.fysix2.sim.api.Ability.NONE) {
      return "";
    }
    return status.ability() == net.force2dev.fysix2.sim.api.Ability.JUMP
            && status.abilityCharge() > 0
        ? texts.format("hud.kitSeconds", Texts.number(status.abilityCharge(), 0))
        : texts.get("hud.kitReady");
  }

  /** The equipment's name, or a jump's charge while it charges (FX_R06.04.11). */
  private String kit(ShipStatus status) {
    return status.ability() == net.force2dev.fysix2.sim.api.Ability.JUMP
            && status.abilityCharge() > 0
        ? texts.format("hud.jumpCharging", Texts.number(status.abilityCharge(), 0))
        : texts.get(
            switch (status.ability()) {
              case AFTERBURNER -> "hud.afterburner";
              case BRAKE -> "hud.brake";
              case JUMP -> "hud.jump";
              case SHIELD_PULSE -> "hud.shieldPulse";
              case NONE -> "hud.noEquipment";
            });
  }

  /**
   * What one player's display reads off its dials and shows in its strip (docs/adr/0126,
   * docs/adr/0130): the numbers of the five lines after the name that {@link #hud} writes of a ship
   * in play; null for a ship destroyed or aboard a mother ship, whose display has no dials.
   */
  private HudLook.Gauges gauges(WorldView view, int slot) {
    ShipStatus status = view.status(slot);
    if (status.destroyed() || aboard(view, slot) != null) {
      return null;
    }
    ShipDef flies = classOf(slot);
    int second = flies.weapons().size() > 1 ? 1 : -1;
    String secondId = second > 0 ? flies.weapons().get(second) : "";
    boolean rounds = second > 0 && flies.magazine(secondId) > 0 && second < status.rounds().size();
    return new HudLook.Gauges(
        status.hull(),
        flies.hull(),
        status.shield(),
        flies.shield(),
        status.sectors(),
        status.energy(),
        flies.energy(),
        status.fuel(),
        flies.fuel(),
        view.ship(slot).speed(),
        flies.weapons().isEmpty()
            ? texts.get("weapon.none")
            : weaponName(flies.weapons().get(0), texts),
        status.ability(),
        kitState(status),
        rounds ? secondId : "",
        rounds ? status.rounds().get(second) : 0,
        rounds ? flies.magazine(secondId) : 0,
        status.mass(),
        status.acceleration(),
        HUD_GAUGE_LINES);
  }

  /** The map's legend, in the player's language. */
  private MapLook.Names mapNames() {
    return new MapLook.Names(
        texts.get("map.name"),
        texts.get("map.body"),
        texts.get("map.orbit"),
        texts.get("map.wall"),
        texts.get("map.door"),
        texts.get("map.goal"),
        texts.get("map.ship"),
        texts.get("map.you"));
  }

  /** The colour of the first ship in play that is not the pane's own, as the map draws it. */
  private Palette otherShip(WorldView view, List<Integer> owners) {
    for (int slot = 0; slot < view.shipCount(); slot++) {
      if (!owners.contains(slot) && !view.status(slot).destroyed()) {
        return slot < looks.size() ? PlayerLook.COLOURS.get(looks.get(slot)) : Palette.RED;
      }
    }
    return Palette.RED;
  }

  /** The dials' names, in the player's language. */
  private HudLook.Names gaugeNames() {
    return new HudLook.Names(
        texts.get("hud.gauge.hull"),
        texts.get("hud.gauge.shield"),
        texts.get("hud.gauge.energy"),
        texts.get("hud.gauge.fuel"),
        texts.get("hud.gauge.speed"));
  }

  /**
   * The mission's lines of the display (FX_R10.08): the lives and the time left, the latest text,
   * and each goal shown, with a mark for reached or failed and how far it has come. They are fitted
   * to the pane (docs/adr/0070, addendum 2026-12-03): a text or a goal's text too wide for the pane
   * is cut, not the mark or the count round it; and of more goals than the pane has room for, the
   * first are shown and a last line says how many more there are.
   *
   * @param room how many lines the mission may take
   * @param width how wide a line may be, in pixels as {@code TextMetrics.width} counts
   * @param box the goal box's lines, the same whole and with a mark each (docs/adr/0130)
   */
  private void missionLines(
      WorldView view,
      ShipStatus status,
      List<String> lines,
      int room,
      double width,
      List<HudLook.Goal> box) {
    double left = view.match().secondsLeft();
    lines.add(
        left >= 0
            ? texts.format("hud.missionTime", status.lives(), Texts.number(left, 0))
            : texts.format("hud.missionLives", status.lives()));
    if (left >= 0) {
      box.add(
          new HudLook.Goal(
              HudLook.Mark.HEAD, texts.format("hud.box.timeLeft", Texts.number(left, 0))));
    }
    if (!missionText.visible().isEmpty()) {
      lines.add(
          TextFit.named(
              missionText.visible(), width, typed -> texts.format("hud.missionText", typed)));
      box.add(new HudLook.Goal(HudLook.Mark.STORY, missionText.visible()));
    }
    int forGoals = room - (missionText.visible().isEmpty() ? 1 : 2);
    List<HudLook.Goal> items = new ArrayList<>();
    List<String> goals = goalLines(view, width, items);
    if (goals.size() <= Math.max(2, forGoals)) {
      lines.addAll(goals);
      box.addAll(items);
    } else {
      int shown = Math.max(1, forGoals - 1);
      lines.addAll(goals.subList(0, shown));
      box.addAll(items.subList(0, shown));
      lines.add(texts.format("hud.goalsMore", goals.size() - shown));
      box.add(new HudLook.Goal(HudLook.Mark.MORE, lines.getLast()));
    }
  }

  /**
   * A line for each goal the player is shown, in the mission's order; and each as the goal box
   * shows it, whole, its mark for its state.
   */
  private List<String> goalLines(WorldView view, double width, List<HudLook.Goal> items) {
    List<String> lines = new ArrayList<>();
    MissionStatus standing = view.mission();
    for (int g = 0; g < standing.goals().size() && g < mission.goals().size(); g++) {
      GoalStatus goal = standing.goals().get(g);
      if (!goal.shown()) {
        continue;
      }
      boolean counted = goal.needed() > 0 && goal.state() == GoalStatus.State.PENDING;
      String key =
          switch (goal.state()) {
            case DONE -> "hud.goalDone";
            case FAILED -> "hud.goalFailed";
            case PENDING -> mission.goals().get(g).required() ? "hud.goal" : "hud.goalOptional";
          };
      String whole = mission.goals().get(g).text();
      items.add(
          new HudLook.Goal(
              switch (goal.state()) {
                case DONE -> HudLook.Mark.DONE;
                case FAILED -> HudLook.Mark.FAILED;
                case PENDING ->
                    mission.goals().get(g).required() ? HudLook.Mark.OPEN : HudLook.Mark.OPTIONAL;
              },
              counted
                  ? texts.format(
                      "hud.goalProgress",
                      whole,
                      Texts.number(goal.amount(), 0),
                      Texts.number(goal.needed(), 0))
                  : whole));
      lines.add(
          TextFit.named(
              mission.goals().get(g).text(),
              width,
              text ->
                  texts.format(
                      key,
                      counted
                          ? texts.format(
                              "hud.goalProgress",
                              text,
                              Texts.number(goal.amount(), 0),
                              Texts.number(goal.needed(), 0))
                          : text)));
    }
    return lines;
  }

  /**
   * The line of the results that tells each player's points for aerobatics (FX_R13.05).
   *
   * @return the line; empty when no one flew any
   */
  public String aerobaticsResults() {
    return stunts.results(texts, players);
  }

  /**
   * How many characters other than spaces the display has typed of the mission's text since it was
   * last asked, for the game to sound them (FX_R10.07).
   *
   * @return the characters
   */
  int takeTyped() {
    int count = typed;
    typed = 0;
    return count;
  }

  /**
   * Gives the panel of a test play from the editor, to stand in the upper right corner of the one
   * pane with the displays (FX_R11.16).
   *
   * @param panel the panel; null for none
   */
  void beside(HudBlock panel) {
    this.beside = panel;
  }

  /**
   * A mission's text as the player is shown it: the shown mission's text of the same id, in the
   * language in force (FX_R16.09); the simulation's own when the mission has none.
   */
  private String missionText(SimEvent.MissionText event) {
    if (mission != null) {
      for (MissionDef.Text text : mission.texts()) {
        if (text.id().equals(event.id())) {
          return text.text();
        }
      }
    }
    return event.text();
  }

  /**
   * Gives the mission played, whose goals the display lists and marks (FX_R10.08).
   *
   * @param played the mission
   */
  void mission(MissionDef played) {
    this.mission = played;
  }

  /** A jump's flash is this many times the ship's radius across. */
  private static final double JUMP_FLASH = 2.5;

  /**
   * Gives the class each player's slot flies, so that each is drawn with its own outline and its
   * display names its weapons (FX_R03.04, docs/adr/0080).
   *
   * @param classes the class of each player's slot
   * @param matchWeapons the match's weapons
   */
  void classes(List<ShipDef> classes, List<WeaponDef> matchWeapons) {
    this.flown = List.copyOf(classes);
    this.weapons = List.copyOf(matchWeapons);
    List<String> tailed = new ArrayList<>();
    for (WeaponDef weapon : matchWeapons) {
      if (weapon.seeks() || (weapon.explodes() && weapon.damage() > 0)) {
        tailed.add(weapon.id());
      }
    }
    this.darts = List.copyOf(tailed);
  }

  /** The class a player's slot flies. */
  private ShipDef classOf(int slot) {
    return slot < flown.size() ? flown.get(slot) : ship;
  }

  /**
   * Gives the classes the computer's ships fly, so that each is drawn with its own outline
   * (FX_R12.06).
   *
   * @param classes the ship classes of the match's computer ships
   */
  void computers(List<ShipDef> classes) {
    this.computerShapes = List.copyOf(classes);
  }

  /** The outlines of the computer's ships, by their classes. */
  private List<ShipDef> computerShapes = List.of();

  /** The latest wave to come in, or null before one has. */
  private SimEvent.WaveBegan waveBegan;

  /** How long the display goes on telling of it, in seconds. */
  private double waveBanner;

  /**
   * The lines of a team mode: the teams' points and the limit, the time left, what the ship
   * carries, and in Erövra flaggan where the team's own flag is (docs/adr/0081).
   */
  private void teamLines(WorldView view, int slot, List<String> lines, Told told) {
    TeamStatus teams = view.teams();
    int team = view.status(slot).team();
    List<Integer> scores = teams.scores();
    // The score of the teams and the time are the same for everyone: the goal box's; a player's
    // own score and what the ship carries are the player's own.
    told.from = lines.size();
    if (teams.byTeam() && scores.size() == 2) {
      lines.add(texts.format("hud.teamScore", scores.get(0), scores.get(1)));
      told.head(lines.getLast());
    } else {
      int best = 0;
      for (int s : scores) {
        best = Math.max(best, s);
      }
      lines.add(texts.format("hud.ownScore", team < scores.size() ? scores.get(team) : 0, best));
      told.from = lines.size();
    }
    double left = view.match().secondsLeft();
    lines.add(
        teams.scoreLimit() > 0
            ? texts.format("hud.timeToPoints", Texts.number(left, 0), teams.scoreLimit())
            : texts.format("hud.timeLeft", Texts.number(left, 0)));
    told.head(lines.getLast());
    told.to = lines.size();
    for (FlagStatus flag : teams.flags()) {
      if (flag.carrier() == slot) {
        lines.add(texts.get("hud.carriesFlag"));
      }
      if (flag.team() == team) {
        lines.add(
            texts.get(
                switch (flag.where()) {
                  case HOME -> "hud.flagHome";
                  case CARRIED -> "hud.flagCarried";
                  case DROPPED -> "hud.flagDropped";
                  case AWAY -> "hud.flagAway";
                }));
      }
    }
    if (slot < teams.crystals().size() && teams.crystals().get(slot) > 0) {
      lines.add(texts.format("hud.carriesCrystals", teams.crystals().get(slot), teams.carry()));
    }
    for (TetherState tether : view.tethers()) {
      if (tether.slot() == slot && !tether.cargo().isEmpty() && teams.tether() > 0) {
        lines.add(texts.get("hud.towsBall"));
      }
    }
  }

  /**
   * Draws each slot in a look of its own and names it, as the players' profiles say (FX_R13.09).
   *
   * @param looks the colour and mark of each slot, 0 to 3
   * @param names each slot's name, or null for the player's number
   */
  void dress(List<Integer> looks, List<String> names) {
    this.looks = List.copyOf(looks);
    this.names = new ArrayList<>(names);
  }

  /**
   * Draws each slot in the looks its player has chosen and unlocked: the ship's shape, the colour
   * of its engine's flame and the style of its explosion (FX_R13.12, docs/adr/0106). They change
   * the picture only; the simulation is given none of them.
   *
   * @param worn each slot's looks, the standard for a slot without a profile
   */
  public void wear(List<ProfilesDef.Look> worn) {
    this.worn = List.copyOf(worn);
  }

  /** The colour between white and red of a slot's exhaust and sparks, by its flame's look. */
  private Palette flame(int slot) {
    String look = slot < worn.size() ? worn.get(slot).flame() : ProfilesDef.STANDARD;
    return switch (look) {
      case ProfilesDef.WHITE_FLAME -> Palette.WHITE;
      case ProfilesDef.OWN_FLAME -> GameScene.colour(looks, slot);
      default -> Palette.YELLOW;
    };
  }
}
