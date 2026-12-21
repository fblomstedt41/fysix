package net.force2dev.fysix2.client.gdx;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.HdpiMode;
import com.badlogic.gdx.graphics.glutils.HdpiUtils;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.Deflater;
import net.force2dev.fysix2.client.gdx.editor.EditorScreen;
import net.force2dev.fysix2.client.gdx.editor.EditorSkin;
import net.force2dev.fysix2.client.gdx.render.DistortionStage;
import net.force2dev.fysix2.client.gdx.render.DrawListPainter;
import net.force2dev.fysix2.client.gdx.render.GlowStage;
import net.force2dev.fysix2.client.gdx.render.LabInterface;
import net.force2dev.fysix2.client.gdx.render.LightStage;
import net.force2dev.fysix2.client.gdx.render.ProbeScene;
import net.force2dev.fysix2.client.gdx.render.RenderPipeline;
import net.force2dev.fysix2.client.gdx.render.RenderStage;
import net.force2dev.fysix2.client.gdx.render.ScreenPainter;
import net.force2dev.fysix2.client.gdx.render.TextPainter;
import net.force2dev.fysix2.client.gdx.render.WorldStage;
import net.force2dev.fysix2.clientcore.api.AudioPort;
import net.force2dev.fysix2.clientcore.api.ColourVision;
import net.force2dev.fysix2.clientcore.api.Control;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.FrameContext;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.GameSession;
import net.force2dev.fysix2.clientcore.api.Glow;
import net.force2dev.fysix2.clientcore.api.HomeFiles;
import net.force2dev.fysix2.clientcore.api.LabSession;
import net.force2dev.fysix2.clientcore.api.Light;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.Ring;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.clientcore.internal.ClientTuning;
import net.force2dev.fysix2.clientcore.internal.Lights;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.ProgressDef;

/**
 * Renders fixed scenes through the real pipeline in a hidden window and writes them as PNG files,
 * so that ordinary tests can compare them with reference images.
 *
 * <p>Run by the Gradle task {@code renderProbe}; the argument is the output directory. Writes:
 *
 * <ul>
 *   <li>{@code world.png}: the scene after the world stage only
 *   <li>{@code norings.png}: world and distortion with no shockwave fronts
 *   <li>{@code distorted.png}: world and distortion with one front, without glow
 *   <li>{@code chain.png}: the program's standard chain (world, light, distortion, glow) with one
 *       front, the two lights of {@code lit.png} with the shipped haze, and the shipped glow
 *   <li>{@code screen.png}: the same frame presented at screen size with an interface marker drawn
 *       last, right on the shockwave front
 *   <li>{@code chain-flat.png}, {@code chain-unlit.png}, {@code chain-noglow.png}: the frame of
 *       {@code chain.png} through the same chain without its front, without its lights, and without
 *       its glow
 *   <li>{@code lab.png}, {@code lab-dense.png}, {@code lab-wide.png}: the flight lab drawn by the
 *       program's own code from the probe's frozen data: at the start zoom, on a screen twice as
 *       dense, and zoomed out with the zoom key
 *   <li>{@code lab-screen.png}: the lab's whole screen with measurements and the tuning panel
 *   <li>{@code lab-failure.png}: what the lab shows when its level file is missing
 *   <li>{@code lab-start.png}, {@code lab-start-dense.png}, {@code lab-liftoff.png}: the first view
 *       of the game as shipped at the W1 gate (a second frozen set of data), with the interface, on
 *       two screens, and after a second of thrust
 *   <li>{@code lab-object-before.png}, {@code lab-object.png}: the sandbox, the frame before and
 *       the frame after an object is put out in front of the ship
 *   <li>{@code lab-blast.png}, {@code lab-blast-flat.png}: a third of a second after an explosion,
 *       with its front and, the same moment, without
 *   <li>{@code lit.png}: the scene lit by one white light, through the world and light stages only
 *       (FX_R14.12)
 *   <li>{@code colours-normal.png}, {@code colours-redGreen.png}, {@code colours-blueYellow.png}: a
 *       disc of each player's colour and the red, in the colours for each colour vision (FX_R16.10)
 *   <li>{@code glow-tight.png}, {@code glow-wide.png}: the scene through the glow stage, with its
 *       tight step only and with its wide step only (FX_R14.12)
 *   <li>{@code flash.png}: an explosion's flash at its first brightness with player 2's ship on its
 *       middle, through the standard chain with the light and glow the game ships (FX_R14.17)
 *   <li>{@code game-enemies-redGreen.png}: the enemies' picture in the colours for red-green colour
 *       vision, chosen in the settings menu (FX_R16.10)
 *   <li>{@code timing-game.properties}: the mean frame time at 1920x1080 of the light probe's game
 *       scene, painted and through the standard chain
 *   <li>{@code game-light.png}: a game on a probe level of its own, with an engine under thrust by
 *       a floor, a mine just gone off and a sun, each lighting what is near (FX_R14.12)
 *   <li>{@code timing.properties}: mean frame time of the full chain with eight fronts, sixteen
 *       lights and the shipped glow at 1920x1080
 *   <li>{@code editor.png}: the level editor's window on Tvillingarna, with the gravity field shown
 *       and the moon chosen
 *   <li>{@code editor-mission.png}: the editor's mission tool on the shipped tutorial, its goal to
 *       hover in hand and the goal's zone, which a click chooses, ringed
 *   <li>{@code editor-campaign.png}: the editor's campaign tool on the first shipped campaign, its
 *       missions in order, each with what opens it, as boxes on as many lines as the panel's width
 *       needs, and its buttons (docs/adr/0074)
 *   <li>{@code editor-campaign-long.png}: the campaign tool on a campaign of forty missions whose
 *       files have long names and are not there: a name broken onto lines, and boxes one to a line
 *       with their words cut
 *   <li>{@code editor-ship.png}: the editor's ship tool with a class started from the bomber and
 *       its nose drawn out: the ship large on the canvas with its radius, the reach its corners may
 *       have, its centre and its nose, and the class's page in the panel (docs/adr/0118)
 *   <li>{@code layout.txt}: for each editor window above, laid out at 1280 by 720 and at the
 *       smallest window the interface is laid out for, what of it was cut at the property panel's
 *       edge or the window's; a line per window that says nothing was, when nothing was
 *   <li>{@code game-menu.png}, {@code game-setup.png}, {@code game-split.png}, {@code
 *       game-pause.png}, {@code game-shared.png}: the main menu, the duel's setup, a split duel,
 *       the pause and a shared duel
 *   <li>{@code game-marks.png}, {@code game-objects.png}: W5's objects, and W6's with W7's closed
 *       door, open door and cargo at rest, round two ships, on probe levels of their own
 *   <li>{@code game-tether.png}: W7's tether on a probe level of its own: player 1 with a cargo on
 *       a slack tether that hangs beside it, and player 2 under thrust with a cargo carried on a
 *       taut one
 *   <li>{@code game-door.png}, {@code game-door-map.png}: two seconds into the probe's own mission,
 *       a door half out and closing and one half in and opening, each with its chevron; and the
 *       same moment on the map of the level, which draws the doors as far as they are out
 *   <li>{@code game-results.png}: the results of the same mission, won: the rows of a won mission
 *       (docs/adr/0078), its summary typed out, two stars of three earned and under them what the
 *       third asks, its goals, and the line of the aerobatics, a near pass
 *   <li>{@code editor-testplay.png}: a test play of the same mission from the editor, with the test
 *       play's panel: goals, a counter, a flag, a timer, the events set off, one of them by hand,
 *       and the event to set off next
 *   <li>{@code game-classes.png}: W8's four ship classes on a probe level of their own
 *       (docs/adr/0080): player 1 a defender that has just fired its laser, player 2 a scout firing
 *       its spreader and its missile, and two bots, a bomber and a fighter, firing at the nearest
 *   <li>{@code game-shield.png}, {@code game-shield-parts.png}: W9b's shield in directions
 *       (docs/adr/0114): the same match under the rule set Riktad sköld, every ship's shield in
 *       four arcs; and two seconds later, the defender's front and right worn, the ships drawn as
 *       rings
 *   <li>{@code game-ranking.png}, {@code game-tournament.png}: W8's ranking list between four
 *       profiles, and the table of a tournament of five, a profile, two guests and two named bots,
 *       after four of its ten matches (docs/adr/0082)
 *   <li>{@code game-team-setup.png}, {@code game-team-results.png}: the setup of Strid on
 *       Fyrklövern with sixteen ships, and the results of a match of Strid of two minutes played to
 *       its end (docs/adr/0081)
 *   <li>{@code game-setup-bomber.png}: the duel's setup with player 1 in the bomber (docs/adr/0080)
 *   <li>{@code game-tournament-setup.png}, {@code game-tournament-end.png}: a new tournament's
 *       setup with a profile and a named bot among its entrants, and a tournament of three played
 *       to its end (docs/adr/0082)
 *   <li>{@code game-mother.png}, {@code game-mother-combat.png}: W8's mother ship on a probe level
 *       of its own (docs/adr/0084): a second in, player 1 before its bow within fighting distance,
 *       the camera zoomed out on the whole ship and the display naming its parts; and six seconds
 *       later, player 1 firing at the bow through the shield and a turret firing at player 2
 *   <li>{@code game-atmosphere.png}: W8's atmospheres on a probe level of their own
 *       (docs/adr/0086): a planet's shell of air, a moon without, a ship and a stone in the air
 *   <li>{@code game-mission-together.png}: W8's Samlaren flown by two people in a split screen
 *       (docs/adr/0086)
 *   <li>{@code editor-team.png}, {@code editor-mother.png}, {@code editor-atmosphere.png}: W8's
 *       objects in the editor: Vågskålen's flags, bases, crystals and zone with a ball placed, the
 *       zone's panel; Belägringen's mother ship and its panel; and Tvillingarna's western planet
 *       given air, the air's fields in the panel (docs/adr/0081, 0084, 0086)
 *   <li>{@code game-enemies.png}: one computer ship of each enemy class beside the two players, in
 *       their class outlines
 *   <li>{@code game-race.png}: a race alone in the canal
 *   <li>{@code game-battle.png}, {@code game-flag.png}, {@code game-collect.png}, {@code
 *       game-ball.png}, {@code game-hold.png}: the team modes of W8, each on a shipped level of its
 *       own, two persons and bots, some seconds in (docs/adr/0081), the shared camera keeping what
 *       it frames clear of the interface (docs/adr/0089)
 *   <li>{@code game-waves.png}: the mode Waves on Vågbrytaren, two players together, two seconds
 *       into the first wave
 *   <li>{@code game-campaign.png}: the tutorial's setup with the shipped campaign beside its rows
 *       (docs/adr/0070, addendum 2026-12-03), and since docs/adr/0078 the limits of the mission's
 *       stars under the campaign's list and the rule row shown and not chosen
 *   <li>{@code game-briefing.png}, {@code game-map.png}, {@code game-tutorial.png}: the tutorial's
 *       briefing a second into being typed out, the map of its level, and its first step six
 *       seconds in
 *   <li>{@code game-map-bodies.txt}: where {@code game-map.png}'s bodies filled in the solid blue
 *       lie, and how strongly they are drawn
 *   <li>{@code interface-glow.png}: a filled yellow disc drawn in the interface's layer and laid
 *       over the ground through the glow the game ships (FX_R16.16, docs/adr/0103)
 *   <li>{@code game-dust.png}, {@code game-speedlines.png}, {@code game-grid-wave.png}: W9 part
 *       C2's effects (docs/adr/0105): a heavy planet in thick star dust with the bending grid and
 *       the bent stars; player 1 diving past it at over 700 e/s with its speed lines; and a mine's
 *       wave rippling the grid on the light's probe level
 *   <li>{@code game-wormhole.png}: W9b part D's wormhole (docs/adr/0115): its two mouths as rings,
 *       player 1 just come out at the second, with a flash at each
 *   <li>{@code game-worn.png}: W9b part E's worn terrain (docs/adr/0116): the two players have shot
 *       into a wall that wears between them, each from its side, with the grain of its pieces and
 *       the dust of the last pieces broken off; above it, rock that does not wear
 *   <li>{@code game-crew.png}: W9b part F's mother ship flown by two (docs/adr/0117): Strid on
 *       Moderskeppen, players 1 and 3 crewing Västra, the one at the helm turning it under its
 *       engine and the one at the guns aiming up and firing, its outline in the helm's colour and
 *       the aim's line in the gunner's
 *   <li>{@code game-decor.png}: W9 part E's decor on a probe level of its own, the layers moved
 *       against the camera at their own speeds (docs/adr/0106)
 *   <li>{@code editor-decor.png}: the decor probe's level in the editor, its nebula chosen with the
 *       tool Välj in hand
 *   <li>{@code editor-block.png}: the building block tool, the decor probe's pillar chosen and
 *       saved as a block, the panel listing it and the block taken in hand, not placed
 *   <li>{@code game-ghost.png}: a race on Runt planeten with the ghost of the best lap ahead of
 *       player 1 (FX_R09.06)
 *   <li>{@code game-looks.png}: a profile wearing unlocked looks, the fins, the flame in its own
 *       colour and the ring explosion, beside player 2 in the standard looks (FX_R13.12)
 *   <li>{@code game-joined.png}: two players' split panes joined into one as they came close
 *       (FX_R08.17)
 *   <li>{@code distorted-eight.png}: world and distortion with eight fronts at once, without glow
 *       (FX_R14.03, FX_R14.04)
 *   <li>{@code game-eight-rings.png}, {@code game-no-rings.png}: a shared pane of a duel in Grottan
 *       painted by the program's painter with eight fronts in the pane, and the same pane without
 *       them: the fronts reach the image chain only through the painter's hand-off of the pane
 *       (FX_R14.04; the W4 requirement review's C8)
 * </ul>
 *
 * <p>The images that have a reference are those {@code GameRenderTest}, {@code FlightLabRenderTest}
 * and {@code RenderChainTest} compare; the image review approves each before it is installed.
 */
public final class RenderProbe extends ApplicationAdapter {

  static final int WIDTH = 640;
  static final int HEIGHT = 360;
  private static final int TIMED_FRAMES = 120;

  private final Path outputDir;
  private boolean done;

  private RenderProbe(Path outputDir) {
    this.outputDir = outputDir;
  }

  /**
   * Starts the probe.
   *
   * @param args the output directory
   */
  public static void main(String[] args) {
    Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
    config.setTitle("fysix2 render probe");
    config.setWindowedMode(WIDTH, HEIGHT);
    config.setInitialVisible(false);
    config.disableAudio(true);
    config.useVsync(false);
    config.setForegroundFPS(0);
    try {
      new Lwjgl3Application(new RenderProbe(Path.of(args[0])), config);
    } catch (RuntimeException e) {
      System.err.println(
          "The render probe could not open its window. It needs a logged-in desktop session with"
              + " the display awake (a sleeping display reports no monitor).");
      throw e;
    }
  }

  @Override
  public void render() {
    if (done) {
      return;
    }
    done = true;
    try {
      Files.createDirectories(outputDir);
      renderImages();
      renderFlightLab();
      renderGame();
      renderTether();
      renderAtmosphere();
      renderLight();
      renderEffects();
      renderMissionTogether();
      renderClasses();
      renderShieldParts();
      renderWormhole();
      renderWorn();
      renderCrew();
      renderStandings();
      renderW8Menus();
      renderMotherShip();
      renderProbeMission();
      renderTestPlay();
      renderEditor();
      renderMissionEditor();
      renderCampaignEditor();
      renderLongCampaign();
      renderShipEditor();
      renderTeamEditor();
      renderMotherEditor();
      renderAtmosphereEditor();
      renderDecor();
      renderDecorEditor();
      renderBlockEditor();
      renderGhost();
      renderLooks();
      renderJoined();
      renderEightRings();
      Files.write(outputDir.resolve(LAYOUT_REPORT), layout);
      measureFullChain();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    } finally {
      Gdx.app.exit();
    }
  }

  private void renderImages() {
    FrameContext calm = new FrameContext(WIDTH, HEIGHT, List.of());
    FrameContext wave =
        new FrameContext(WIDTH, HEIGHT, List.of(new Ring(RING_X, RING_Y, RING_RADIUS, 18f, 14f)));

    save("world.png", calm, List.of(new WorldStage(new ProbeScene())));
    save("norings.png", calm, List.of(new WorldStage(new ProbeScene()), new DistortionStage()));
    save("distorted.png", wave, List.of(new WorldStage(new ProbeScene()), new DistortionStage()));
    save(
        "distorted-eight.png",
        new FrameContext(WIDTH, HEIGHT, EIGHT_RINGS),
        List.of(new WorldStage(new ProbeScene()), new DistortionStage()));
    // W9's light and glow (FX_R14.12), each stage alone on the fixed scene: one white light, and
    // the glow's tight step and its wide step each by itself.
    save(
        "lit.png",
        new FrameContext(WIDTH, HEIGHT, List.of(), LIGHTS, Glow.NONE),
        List.of(new WorldStage(new ProbeScene()), new LightStage()));
    save(
        "glow-tight.png",
        new FrameContext(WIDTH, HEIGHT, List.of(), List.of(), step(1f, 0f)),
        List.of(new WorldStage(new ProbeScene()), new GlowStage(WIDTH, HEIGHT)));
    save(
        "glow-wide.png",
        new FrameContext(WIDTH, HEIGHT, List.of(), List.of(), step(0f, 1f)),
        List.of(new WorldStage(new ProbeScene()), new GlowStage(WIDTH, HEIGHT)));
    // The colours for each colour vision (FX_R16.10): a filled disc of each player's colour and
    // the red, drawn by the program's painter in the colours the frame carries.
    for (ColourVision vision : ColourVision.values()) {
      DrawListPainter swatches = new DrawListPainter();
      DrawList list = new DrawList();
      for (int i = 0; i < SWATCHES.size(); i++) {
        list.add(new DrawList.Disc(swatchX(i), HEIGHT / 2f, 20f, true, SWATCHES.get(i), 1f));
      }
      swatches.show(list);
      save(
          "colours-" + vision.id() + ".png",
          new FrameContext(WIDTH, HEIGHT, List.of(), List.of(), Glow.NONE, vision),
          List.of(new WorldStage(swatches)));
    }
    renderFlash();
    renderInterfaceGlow();
    // The full chain as the game draws it (bildgranskare W9 A, D2): the front, the two lights of
    // lit.png with the shipped haze, and the shipped glow; and the same frame without each stage's
    // part, so that a test can see each stage act on its own.
    FrameContext full = chainFrame();
    RenderPipeline standard = RenderPipeline.standard(WIDTH, HEIGHT, new ProbeScene());
    try {
      standard.render(full);
      write("chain.png", standard.readPixels());
      write("screen.png", presented(standard));
      standard.render(
          new FrameContext(WIDTH, HEIGHT, List.of(), full.lights(), full.glow(), full.colours()));
      write("chain-flat.png", standard.readPixels());
      standard.render(
          new FrameContext(WIDTH, HEIGHT, full.rings(), List.of(), full.glow(), full.colours()));
      write("chain-unlit.png", standard.readPixels());
      Glow none = full.glow();
      standard.render(
          new FrameContext(
              WIDTH,
              HEIGHT,
              full.rings(),
              full.lights(),
              new Glow(0f, 0f, none.threshold(), none.tightSpread(), none.wideSpread()),
              full.colours()));
      write("chain-noglow.png", standard.readPixels());
    } finally {
      standard.dispose();
    }
  }

  /**
   * The frame of {@code chain.png} and {@code screen.png}: the front of {@code distorted.png}, the
   * lights of {@code lit.png} with the shipped haze, and the shipped glow.
   */
  private static FrameContext chainFrame() {
    ClientTuning tuning = shippedTuning();
    List<Light> lights = new ArrayList<>();
    for (Light light : LIGHTS) {
      lights.add(
          new Light(
              light.x(),
              light.y(),
              light.reach(),
              light.colour(),
              light.strength(),
              (float) tuning.lightHaze()));
    }
    return new FrameContext(
        WIDTH,
        HEIGHT,
        List.of(new Ring(RING_X, RING_Y, RING_RADIUS, 18f, 14f)),
        lights,
        Lights.glow(tuning));
  }

  /** The middle of the flash in {@code flash.png}, and of player 2's ship on it. */
  static final float FLASH_X = WIDTH / 2f;

  static final float FLASH_Y = HEIGHT / 2f;

  /**
   * The flash's radius in {@code flash.png}: larger than the 108 px of the flash that hid player 2
   * in W9's first {@code game-light.png} (bildgranskare W9 A, O1), so that the glow inside it is
   * all it can be.
   */
  static final float FLASH_RADIUS = 150f;

  /**
   * Player 2's ship in {@code flash.png}: a closed outline about the flash's middle, nose right.
   */
  static final float[] FLASH_SHIP = {
    FLASH_X + 18f,
    FLASH_Y,
    FLASH_X - 12f,
    FLASH_Y + 11f,
    FLASH_X - 6f,
    FLASH_Y,
    FLASH_X - 12f,
    FLASH_Y - 11f
  };

  /** Where the interface's glow probe draws its filled yellow disc, and how large. */
  static final float INTERFACE_X = 200f;

  static final float INTERFACE_Y = 150f;

  static final float INTERFACE_RADIUS = 40f;

  /**
   * A filled yellow disc, as large as the thick strokes of big text, drawn in the interface's layer
   * and laid over the ground with the glow as the game ships it (FX_R16.16, docs/adr/0103,
   * addendum).
   */
  private void renderInterfaceGlow() {
    ClientTuning tuning = shippedTuning();
    DrawList list = new DrawList(1.6f);
    list.add(
        new DrawList.Disc(INTERFACE_X, INTERFACE_Y, INTERFACE_RADIUS, true, Palette.YELLOW, 1f));
    net.force2dev.fysix2.client.gdx.render.OverlayPainter overlay =
        new net.force2dev.fysix2.client.gdx.render.OverlayPainter();
    net.force2dev.fysix2.client.gdx.render.InterfaceLayer layer =
        new net.force2dev.fysix2.client.gdx.render.InterfaceLayer(WIDTH, HEIGHT);
    FrameBuffer screen = new FrameBuffer(Pixmap.Format.RGBA8888, WIDTH, HEIGHT, false);
    try {
      layer.draw(
          new FrameContext(WIDTH, HEIGHT, List.of(), List.of(), Lights.glow(tuning)),
          (w, h) -> overlay.paint(list, w, h, ColourVision.NORMAL));
      screen.begin();
      Gdx.gl.glClearColor(
          Palette.BACKGROUND.red(), Palette.BACKGROUND.green(), Palette.BACKGROUND.blue(), 1f);
      Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
      layer.present(0, 0, WIDTH, HEIGHT);
      Pixmap pixels = Pixmap.createFromFrameBuffer(0, 0, WIDTH, HEIGHT);
      screen.end();
      write("interface-glow.png", pixels);
    } finally {
      screen.dispose();
      layer.dispose();
      overlay.dispose();
    }
  }

  /**
   * An explosion's flash at its first brightness, as the game draws it, a filled white disc, with
   * player 2's ship on its middle, its engine thrusting; through the standard chain with the
   * explosion's and the engine's light and the glow as the game ships them (FX_R14.17).
   */
  private void renderFlash() {
    ClientTuning tuning = shippedTuning();
    DrawListPainter painter = new DrawListPainter();
    DrawList list = new DrawList(1.6f);
    list.add(new DrawList.Disc(FLASH_X, FLASH_Y, FLASH_RADIUS, true, Palette.WHITE, 1f));
    list.add(new DrawList.Polyline(FLASH_SHIP, true, Palette.YELLOW, 1f));
    painter.show(list);
    List<Light> lights =
        List.of(
            new Light(
                FLASH_X,
                FLASH_Y,
                (float) (FLASH_RADIUS * tuning.lightExplosionReach()),
                Palette.YELLOW,
                (float) tuning.lightExplosion(),
                (float) tuning.lightHaze()),
            new Light(
                FLASH_X - 18f,
                FLASH_Y,
                (float) tuning.lightEngineReach(),
                Palette.YELLOW,
                (float) tuning.lightEngine(),
                (float) tuning.lightHaze()));
    RenderPipeline pipeline = RenderPipeline.standard(WIDTH, HEIGHT, painter);
    try {
      pipeline.render(new FrameContext(WIDTH, HEIGHT, List.of(), lights, Lights.glow(tuning)));
      write("flash.png", pipeline.readPixels());
    } finally {
      pipeline.dispose();
    }
  }

  /** The client's values as the game ships them. */
  private static ClientTuning shippedTuning() {
    return new ClientTuning(
        Formats.readTuning(
            new java.io.ByteArrayInputStream(asset("data/tuning.json")), "tuning.json"));
  }

  /**
   * The glow's steps by the given amounts, at the fixed scene's threshold and the shipped spreads.
   */
  private static Glow step(float tight, float wide) {
    Glow shipped = Lights.glow(shippedTuning());
    return new Glow(tight, wide, GLOW_THRESHOLD, shipped.tightSpread(), shipped.wideSpread());
  }

  /** The colours of the swatches in {@code colours-*.png}, left to right. */
  static final List<Palette> SWATCHES =
      List.of(Palette.MINT, Palette.YELLOW, Palette.ROSE, Palette.INDIGO, Palette.RED);

  /** Where the middle of a swatch is, from the left. */
  static float swatchX(int i) {
    return WIDTH * (i + 1) / (SWATCHES.size() + 1f);
  }

  /** The light of {@code lit.png}: between the lines of the fixed scene's grid, lower right. */
  static final int LIGHT_X = 520;

  static final int LIGHT_Y = 120;
  static final int LIGHT_REACH = 60;

  /**
   * The lights of {@code lit.png}: one among the grid's faint lines, and one on the bright nose of
   * the scene's ship, which it must not wash to white.
   */
  static final List<Light> LIGHTS =
      List.of(
          new Light(LIGHT_X, LIGHT_Y, LIGHT_REACH, Palette.WHITE, 1f),
          new Light(WIDTH / 2f + HEIGHT / 4f, HEIGHT / 2f, LIGHT_REACH, Palette.WHITE, 1f));

  /** How bright a part of the fixed scene must be to glow: the ship, not the dim grid. */
  static final float GLOW_THRESHOLD = 0.3f;

  /**
   * Centre of the shockwave front, above the middle of the image so that a front drawn at the wrong
   * height, or an image turned upside down, shows.
   */
  static final int RING_X = WIDTH / 2;

  static final int RING_Y = HEIGHT * 3 / 5;
  static final int RING_RADIUS = HEIGHT / 3;

  /**
   * The eight fronts of {@code distorted-eight.png}, the most the chain takes at once (FX_R14.04):
   * two rows of four over the fixed scene, none touching another, each over the grid's lines. Their
   * centres are given with the origin at the bottom left.
   */
  static final List<Ring> EIGHT_RINGS = eightRings(WIDTH, HEIGHT, 50f, 18f, 10f);

  /** The pane of {@code game-eight-rings.png}. */
  static final int GAME_WIDTH = 1280;

  static final int GAME_HEIGHT = 720;

  /**
   * The eight fronts of {@code game-eight-rings.png}, as {@link #EIGHT_RINGS} in a larger image.
   */
  static final List<Ring> GAME_RINGS = eightRings(GAME_WIDTH, GAME_HEIGHT, 100f, 24f, 16f);

  /** Eight fronts in two rows of four, each in the middle of its eighth of the image. */
  private static List<Ring> eightRings(
      int width, int height, float radius, float frontWidth, float strength) {
    List<Ring> rings = new ArrayList<>();
    for (int row = 0; row < 2; row++) {
      for (int column = 0; column < 4; column++) {
        rings.add(
            new Ring(
                width * (2 * column + 1) / 8f,
                height * (2 * row + 1) / 4f,
                radius,
                frontWidth,
                strength));
      }
    }
    return List.copyOf(rings);
  }

  /** Where the interface marker is drawn: on the shockwave front, where distortion is largest. */
  static final int MARKER_SIZE = 40;

  static final int MARKER_X = RING_X + RING_RADIUS - MARKER_SIZE / 2;
  static final int MARKER_Y = RING_Y - MARKER_SIZE / 2;

  /** Presents the frame into an off-screen stand-in for the screen and reads it back. */
  private static Pixmap presented(RenderPipeline pipeline) {
    ShapeRenderer shapes = new ShapeRenderer();
    try {
      return presented(
          pipeline,
          WIDTH,
          HEIGHT,
          (width, height) -> {
            shapes.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
            shapes.updateMatrices();
            shapes.begin(ShapeRenderer.ShapeType.Filled);
            shapes.setColor(Color.MAGENTA);
            shapes.rect(MARKER_X, MARKER_Y, MARKER_SIZE, MARKER_SIZE);
            shapes.end();
          });
    } finally {
      shapes.dispose();
    }
  }

  private static Pixmap presented(
      RenderPipeline pipeline, int width, int height, RenderPipeline.InterfacePainter ui) {
    FrameBuffer screen = new FrameBuffer(Pixmap.Format.RGBA8888, width, height, false);
    try {
      screen.begin();
      Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
      Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
      pipeline.present(width, height, ui);
      Pixmap pixels = Pixmap.createFromFrameBuffer(0, 0, width, height);
      screen.end();
      // What is on a screen has no transparency: blended text must not leave any in the file.
      ByteBuffer bytes = pixels.getPixels();
      for (int i = 3; i < bytes.limit(); i += 4) {
        bytes.put(i, (byte) 0xFF);
      }
      return pixels;
    } finally {
      screen.dispose();
    }
  }

  private void save(String name, FrameContext context, List<RenderStage> stages) {
    RenderPipeline pipeline = new RenderPipeline(context.width(), context.height(), stages);
    try {
      pipeline.render(context);
      write(name, pipeline.readPixels());
    } finally {
      pipeline.dispose();
    }
  }

  private void write(String name, Pixmap pixels) {
    try {
      PixmapIO.writePNG(
          Gdx.files.absolute(outputDir.resolve(name).toString()),
          pixels,
          Deflater.DEFAULT_COMPRESSION,
          true);
    } finally {
      pixels.dispose();
    }
  }

  /** Frames of a 120th of a second: one simulation step each. */
  private static final double FRAME = 1.0 / 120;

  /**
   * Reads the probe's own frozen copies of the level, the tuning values and the ship, so that the
   * images change only when the drawing does, not when a shipped value is tuned.
   */
  private static byte[] frozen(String path) {
    return frozen("probe", path);
  }

  /** The second frozen set: the level and values the game shipped with at the W1 gate. */
  private static byte[] frozenStart(String path) {
    return frozen("probe-start", path);
  }

  @SuppressWarnings("ReturnsNullCollection") // LabSession.Assets: null means no such file.
  private static byte[] frozen(String set, String path) {
    if (path.startsWith("text/")) {
      // The words on the screen are the shipped ones: the frozen sets hold what flies, not what
      // the interface says (FX_R16.09).
      return asset(path);
    }
    try (InputStream in = RenderProbe.class.getResourceAsStream("/" + set + "/" + path)) {
      return in == null ? null : in.readAllBytes();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** Opens the lab as the program does, with a clock that says every step takes 0.02 ms. */
  private static LabSession openLab(LabSession.Assets assets) {
    long[] nanos = {0};
    return LabSession.open(
        assets,
        new LabSession.Environment(
            "probe",
            () -> nanos[0] += 20_000,
            System.getLogger(RenderProbe.class.getName()),
            flight -> {},
            "sv"));
  }

  private static void frames(LabSession lab, int count) {
    for (int i = 0; i < count; i++) {
      lab.frame(FRAME);
    }
  }

  /** Flies for a second and a half: straight, then a quarter of a second of left turn, straight. */
  private static void fly(LabSession lab) {
    lab.controls().set(Control.THRUST, true);
    frames(lab, 60);
    lab.controls().set(Control.TURN_LEFT, true);
    frames(lab, 30);
    lab.controls().set(Control.TURN_LEFT, false);
    frames(lab, 90);
  }

  /**
   * The flight lab drawn by the program's own code: at the start zoom, on a screen twice as dense,
   * zoomed out with the zoom key, with the tuning panel open, and stopped on a missing level.
   */
  private void renderFlightLab() {
    LabSession lab = openLab(RenderProbe::frozen);
    fly(lab);
    lab.measured(60, 1.5);
    renderLab(lab, 1280, 720, "lab.png", false);
    renderLab(lab, 2560, 1440, "lab-dense.png", false);
    lab.controls().set(Control.THRUST, false);
    lab.controls().set(Control.PANEL_TOGGLE, true);
    lab.frame(0);
    renderLab(lab, 1280, 720, "lab-screen.png", true);

    LabSession wide = openLab(RenderProbe::frozen);
    wide.controls().set(Control.ZOOM_OUT, true);
    frames(wide, 216);
    wide.controls().set(Control.ZOOM_OUT, false);
    fly(wide);
    renderLab(wide, 1280, 720, "lab-wide.png", false);

    LabSession stopped = openLab(path -> path.equals(LabSession.LEVEL_FILE) ? null : frozen(path));
    renderLab(stopped, 1280, 720, "lab-failure.png", true);

    // What the player first sees: the ship standing on the home planet, and a second of lift-off.
    LabSession start = openLab(RenderProbe::frozenStart);
    start.frame(FRAME);
    start.measured(60, 1.5);
    renderLab(start, 1280, 720, "lab-start.png", true);
    renderLab(start, 2560, 1440, "lab-start-dense.png", true);
    start.controls().set(Control.THRUST, true);
    frames(start, 120);
    renderLab(start, 1280, 720, "lab-liftoff.png", true);

    // The sandbox. An object is put out in front of the ship: the frame before and the frame
    // after, so that a test can see that it is the object that came. Then an explosion a third of
    // a second old, drawn with its front and, the same moment, without.
    start.controls().set(Control.THRUST, false);
    frames(start, 20);
    renderLab(start, 1280, 720, "lab-object-before.png", false);
    start.controls().set(Control.SANDBOX_OBJECT, true);
    frames(start, 1);
    start.controls().set(Control.SANDBOX_OBJECT, false);
    frames(start, 1);
    renderLab(start, 1280, 720, "lab-object.png", false);
    start.controls().set(Control.SANDBOX_BLAST, true);
    frames(start, 2);
    start.controls().set(Control.SANDBOX_BLAST, false);
    frames(start, 38);
    renderLab(start, 1280, 720, "lab-blast.png", false);
    flat = true;
    renderLab(start, 1280, 720, "lab-blast-flat.png", false);
    flat = false;
  }

  /** When set, the fronts of explosions are left out, for a picture to compare with. */
  private boolean flat;

  private void renderLab(
      LabSession lab, int width, int height, String file, boolean withInterface) {
    DrawListPainter painter = new DrawListPainter();
    painter.show(lab.scene(width, height));
    RenderPipeline pipeline = RenderPipeline.standard(width, height, painter);
    TextPainter text = new TextPainter();
    try {
      FrameContext frame = lab.frame(width, height, ColourVision.NORMAL);
      pipeline.render(
          flat
              ? new FrameContext(
                  width, height, List.of(), frame.lights(), frame.glow(), frame.colours())
              : frame);
      if (!withInterface) {
        write(file, pipeline.readPixels());
      } else if (lab.stopped()) {
        write(
            file,
            presented(
                pipeline,
                width,
                height,
                (w, h) -> LabInterface.paintFailure(text, w, h, lab.failureLines())));
      } else {
        write(
            file,
            presented(
                pipeline,
                width,
                height,
                (w, h) ->
                    LabInterface.paint(
                        text,
                        w,
                        h,
                        lab.statusLines(),
                        lab.panelNames(),
                        lab.panelValues(),
                        lab.panelHelp(),
                        lab.help())));
      }
    } finally {
      text.dispose();
      pipeline.dispose();
    }
  }

  /** The editor's window, entered from the main menu, on Tvillingarna with its moon chosen. */
  private void renderEditor() {
    GameSession game = openGame();
    game.frame(1.0 / 60);
    select(game, "Editor");
    press(game, "Enter");
    EditorSession editor = game.editor();
    editor.open(editor.levels().indexOf("levels/tvillingarna.json"));
    editor.command(EditorSession.Command.FIELD);
    editor.search("lillm");
    editor.goTo(0);
    editor.search("");
    renderEditorScreen(editor, "editor.png");
  }

  /**
   * The mission tool on the shipped tutorial, its goal to hover in hand, whose zone a click chooses
   * (docs/adr/0071, docs/adr/0073).
   */
  private void renderMissionEditor() {
    GameSession game = openGame();
    game.frame(1.0 / 60);
    select(game, "Editor");
    press(game, "Enter");
    EditorSession editor = game.editor();
    editor.open(editor.levels().indexOf("missions/ovningen.json (uppdrag)"));
    for (EditorSession.PropertyRow row : editor.properties()) {
      if (row.path().equals("mission.part")) {
        editor.choose("mission.part", row.choices().indexOf("mål: sväva"));
      }
    }
    renderEditorScreen(editor, "editor-mission.png");
  }

  /** The campaign tool on the first campaign that ships with the game (docs/adr/0074). */
  private void renderCampaignEditor() {
    GameSession game = openGame();
    game.frame(1.0 / 60);
    select(game, "Editor");
    press(game, "Enter");
    EditorSession editor = game.editor();
    List<String> files = editor.levels();
    for (int i = files.size() - 1; i >= 0; i--) {
      if (files.get(i).endsWith(" (kampanj)")) {
        editor.open(i);
      }
    }
    renderEditorScreen(editor, "editor-campaign.png");
  }

  /**
   * The ship tool with a class started from the bomber, its nose drawn out (FX_R11.20,
   * docs/adr/0118).
   */
  private void renderShipEditor() {
    GameSession game = openGame();
    game.frame(1.0 / 60);
    select(game, "Editor");
    press(game, "Enter");
    EditorSession editor = game.editor();
    editor.tool(EditorSession.Tool.SHIP);
    List<String> from = null;
    for (EditorSession.PropertyRow row : editor.properties()) {
      if (row.path().equals("shipPage.from")) {
        from = row.choices();
      }
    }
    if (from == null || !from.contains("bombare")) {
      throw new IllegalStateException("the ship tool offers no bomber to start from: " + from);
    }
    editor.choose("shipPage.from", from.indexOf("bombare"));
    editor.enter("shape.0.x", "11");
    renderEditorScreen(editor, "editor-ship.png");
  }

  /** How many missions the long campaign has. */
  private static final int LONG_CAMPAIGN = 40;

  /**
   * The campaign tool on a campaign of the player's own that is far longer than the shipped one,
   * its forty missions named by long file names that are not there: what the page does with more
   * boxes and longer words than its panel holds (docs/adr/0074, addendum 2026-12-03).
   */
  private void renderLongCampaign() {
    StringBuilder campaign =
        new StringBuilder(
            "{ \"formatVersion\": 1, \"name\": \"En lång kampanj\", \"description\": \"\","
                + " \"missions\": [");
    for (int m = 0; m < LONG_CAMPAIGN; m++) {
      campaign
          .append(m == 0 ? "" : ",")
          .append("{ \"mission\": \"")
          .append(longMission(m))
          .append("\", \"after\": [")
          .append(m == 0 ? "" : "\"" + longMission(m - 1) + "\"")
          .append("] }");
    }
    campaign.append("] }");
    byte[] file = campaign.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    GameSession game =
        openGame(
            RenderProbe::asset,
            new NoFiles() {
              @Override
              @SuppressWarnings("ReturnsNullCollection") // HomeFiles: null means no such file.
              public byte[] read(String name) {
                return name.equals("kampanjer/lang.json") ? file : null;
              }

              @Override
              public List<String> list(String folder) {
                return folder.equals("kampanjer") ? List.of("lang.json") : List.of();
              }
            });
    game.frame(1.0 / 60);
    select(game, "Editor");
    press(game, "Enter");
    EditorSession editor = game.editor();
    List<String> files = editor.levels();
    editor.open(files.indexOf("kampanjer/lang.json (egen kampanj)"));
    renderEditorScreen(editor, "editor-campaign-long.png");
  }

  /** The editor, entered from the main menu, with a file of its list open. */
  private static EditorSession editorOn(String file) {
    GameSession game = openGame();
    game.frame(1.0 / 60);
    select(game, "Editor");
    press(game, "Enter");
    EditorSession editor = game.editor();
    int index = editor.levels().indexOf(file);
    if (index < 0) {
      throw new IllegalStateException("the editor has no file " + file);
    }
    editor.open(index);
    return editor;
  }

  /** Chooses the first object of the open level whose name holds a text, as its list finds it. */
  private static void choose(EditorSession editor, String name) {
    editor.search(name);
    if (editor.objects().isEmpty()) {
      throw new IllegalStateException("the editor finds no object " + name);
    }
    editor.goTo(0);
    editor.search("");
  }

  /**
   * W8's objects of the team modes in the editor (docs/adr/0081): Vågskålen, with its flags, bases
   * for each team and for every team, crystals and zone to hold, and a ball placed with the ball's
   * tool; the zone chosen, its panel showing its body and its inner and outer radius.
   */
  private void renderTeamEditor() {
    EditorSession editor = editorOn("levels/vagskalen.json");
    // The canvas as the editor first shows it, 1280 by 720 with the whole level: a click at a point
    // of the level, as the editor's own tests make one.
    editor.canvas(1280, 720);
    var level = editor.level();
    double zoom = 0.9 * Math.min(1280 / level.width(), 720 / level.height());
    float x = (float) ((1500 - level.width() / 2) * zoom + 640);
    float y = (float) ((1000 - level.height() / 2) * zoom + 360);
    editor.tool(EditorSession.Tool.BALL);
    editor.pointerMoved(x, y);
    editor.pointerDown(x, y, 0, false);
    editor.pointerUp(x, y, 0);
    if (editor.level().balls().size() != 1) {
      throw new IllegalStateException("the probe placed no ball: " + editor.status());
    }
    editor.tool(EditorSession.Tool.SELECT);
    choose(editor, "banan");
    renderEditorScreen(editor, "editor-team.png");
  }

  /**
   * W8's mother ship in the editor (docs/adr/0084): the mission Belägringen, whose level places the
   * shipped mother ship Härskaren; the mother ship chosen, its panel showing its class, team,
   * behaviour and path.
   */
  private void renderMotherEditor() {
    EditorSession editor = editorOn("missions/belagringen.json (uppdrag)");
    editor.tool(EditorSession.Tool.SELECT);
    choose(editor, "Härskaren");
    renderEditorScreen(editor, "editor-mother.png");
  }

  /**
   * W8's atmospheres in the editor (docs/adr/0086): Tvillingarna with its western planet chosen and
   * given air 320 e high, the canvas showing the shell and the panel the air's height and drag.
   */
  private void renderAtmosphereEditor() {
    EditorSession editor = editorOn("levels/tvillingarna.json");
    choose(editor, "väster");
    editor.choose("atmosphere", 1);
    // A shell of air as high as the planet is wide, so that it shows in the fitted canvas.
    editor.enter("atmosphere.height", "320");
    if (editor.level().bodies().stream()
        .noneMatch(body -> body.atmosphere() != null && body.atmosphere().height() == 320)) {
      throw new IllegalStateException("the probe gave no body air: " + editor.status());
    }
    renderEditorScreen(editor, "editor-atmosphere.png");
  }

  /** The probe's own levels in place of the first duel level, Tvillingarna. */
  private static LabSession.Assets replacing(String probe) {
    return path -> path.equals("levels/tvillingarna.json") ? asset("probe/" + probe) : asset(path);
  }

  /** A player's own files kept in memory, which the probe can write and read again. */
  private static class MemoryFiles implements HomeFiles {
    private final Map<String, byte[]> files = new java.util.LinkedHashMap<>();

    MemoryFiles with(String name, String content) {
      files.put(name, content.getBytes(StandardCharsets.UTF_8));
      return this;
    }

    @Override
    @SuppressWarnings("ReturnsNullCollection") // HomeFiles: null means no such file.
    public byte[] read(String name) {
      return files.get(name);
    }

    @Override
    public boolean write(String name, byte[] content) {
      files.put(name, content);
      return true;
    }

    @Override
    public List<String> list(String folder) {
      List<String> names = new ArrayList<>();
      for (String name : files.keySet()) {
        if (name.startsWith(folder + "/")) {
          names.add(name.substring(folder.length() + 1));
        }
      }
      return names;
    }

    @Override
    public String setAside(String name) {
      return name;
    }

    @Override
    public boolean delete(String name) {
      return files.remove(name) != null;
    }
  }

  /**
   * W9 part E's decor (docs/adr/0106): a probe level with a nebula and ridges behind the field, a
   * girder in front of it, a planet and a pillar; the two players fly up a little, so that the
   * layers have moved against the camera at their own speeds.
   */
  private void renderDecor() {
    GameSession decor = openGame(replacing("decor.json"));
    press(decor, "Enter");
    select(decor, "Starta");
    press(decor, "Enter");
    decor.input().keyDown("Up");
    decor.input().keyDown("W");
    for (int f = 0; f < 70; f++) {
      decor.frame(1.0 / 60);
    }
    decor.input().keyUp("Up");
    decor.input().keyUp("W");
    if (decor.view().shipCount() < 2) {
      throw new IllegalStateException("the decor probe has no duel");
    }
    renderGameScreen(decor, 1280, 720, "game-decor.png");
  }

  /** The decor probe's level in the editor, its nebula chosen with the tool Välj in hand. */
  private void renderDecorEditor() {
    GameSession game = openGame(replacing("decor.json"));
    game.frame(1.0 / 60);
    select(game, "Editor");
    press(game, "Enter");
    EditorSession editor = game.editor();
    editor.open(editor.levels().indexOf("levels/tvillingarna.json"));
    if (editor.level().decor().isEmpty()) {
      throw new IllegalStateException("the editor shows no decor: " + editor.status());
    }
    choose(editor, "nebulosa");
    renderEditorScreen(editor, "editor-decor.png");
  }

  /**
   * The building block tool (docs/adr/0106): the decor probe's pillar chosen and saved as a block
   * named Pelaren, the panel listing it, and the block taken in hand to be put in; it is not
   * placed.
   */
  private void renderBlockEditor() {
    MemoryFiles home = new MemoryFiles();
    GameSession game = openGame(replacing("decor.json"), home);
    game.frame(1.0 / 60);
    select(game, "Editor");
    press(game, "Enter");
    EditorSession editor = game.editor();
    editor.open(editor.levels().indexOf("levels/tvillingarna.json"));
    choose(editor, "pelare");
    editor.tool(EditorSession.Tool.BLOCK);
    editor.enter("blockName", "Pelaren");
    editor.choose("blockSave", 0);
    editor.choose("block", 0);
    if (home.list("byggblock").isEmpty()) {
      throw new IllegalStateException("the probe saved no block: " + editor.status());
    }
    renderEditorScreen(editor, "editor-block.png");
  }

  /**
   * The ghost of the best lap on Runt planeten flown without a profile (docs/adr/0107): it flies
   * ahead of player 1, who has just set off.
   */
  private static final String GHOST_RECORDS =
      "{ \"formatVersion\" : 2, \"records\" : [ { \"level\" : \"levels/runt-planeten.json\","
          + " \"mode\" : \"race\", \"rules\" : \"modern\", \"changedRules\" : false, \"seconds\" :"
          + " 61.5 } ], \"ghosts\" : [ { \"profile\" : \"\", \"level\" :"
          + " \"levels/runt-planeten.json\", \"mode\" : \"race\", \"rules\" : \"modern\","
          + " \"seconds\" : 61.5, \"lap\" : [ { \"t\" : 0.0, \"x\" : 1000.0, \"y\" : 2700.0, \"heading\" : 0.44 }, { \"t\" : 0.1, \"x\" : 1030.0, \"y\" : 2714.0, \"heading\" : 0.44 }, { \"t\" : 0.2, \"x\" : 1060.0, \"y\" : 2728.0, \"heading\" : 0.44 }, { \"t\" : 0.3, \"x\" : 1090.0, \"y\" : 2742.0, \"heading\" : 0.44 }, { \"t\" : 0.4, \"x\" : 1120.0, \"y\" : 2756.0, \"heading\" : 0.44 }, { \"t\" : 0.5, \"x\" : 1150.0, \"y\" : 2770.0, \"heading\" : 0.44 }, { \"t\" : 0.6, \"x\" : 1180.0, \"y\" : 2784.0, \"heading\" : 0.44 }, { \"t\" : 0.7, \"x\" : 1210.0, \"y\" : 2798.0, \"heading\" : 0.44 }, { \"t\" : 0.8, \"x\" : 1240.0, \"y\" : 2812.0, \"heading\" : 0.44 }, { \"t\" : 0.9, \"x\" : 1270.0, \"y\" : 2826.0, \"heading\" : 0.44 }, { \"t\" : 1.0, \"x\" : 1300.0, \"y\" : 2840.0, \"heading\" : 0.44 }, { \"t\" : 1.1, \"x\" : 1330.0, \"y\" : 2854.0, \"heading\" : 0.44 }, { \"t\" : 1.2, \"x\" : 1360.0, \"y\" : 2868.0, \"heading\" : 0.44 }, { \"t\" : 1.3, \"x\" : 1390.0, \"y\" : 2882.0, \"heading\" : 0.44 }, { \"t\" : 1.4, \"x\" : 1420.0, \"y\" : 2896.0, \"heading\" : 0.44 }, { \"t\" : 1.5, \"x\" : 1450.0, \"y\" : 2910.0, \"heading\" : 0.44 }, { \"t\" : 1.6, \"x\" : 1480.0, \"y\" : 2924.0, \"heading\" : 0.44 }, { \"t\" : 1.7, \"x\" : 1510.0, \"y\" : 2938.0, \"heading\" : 0.44 }, { \"t\" : 1.8, \"x\" : 1540.0, \"y\" : 2952.0, \"heading\" : 0.44 }, { \"t\" : 1.9, \"x\" : 1570.0, \"y\" : 2966.0, \"heading\" : 0.44 }, { \"t\" : 2.0, \"x\" : 1600.0, \"y\" : 2980.0, \"heading\" : 0.44 }, { \"t\" : 2.1, \"x\" : 1630.0, \"y\" : 2994.0, \"heading\" : 0.44 }, { \"t\" : 2.2, \"x\" : 1660.0, \"y\" : 3008.0, \"heading\" : 0.44 }, { \"t\" : 2.3, \"x\" : 1690.0, \"y\" : 3022.0, \"heading\" : 0.44 }, { \"t\" : 2.4, \"x\" : 1720.0, \"y\" : 3036.0, \"heading\" : 0.44 }, { \"t\" : 2.5, \"x\" : 1750.0, \"y\" : 3050.0, \"heading\" : 0.44 }, { \"t\" : 2.6, \"x\" : 1780.0, \"y\" : 3064.0, \"heading\" : 0.44 }, { \"t\" : 2.7, \"x\" : 1810.0, \"y\" : 3078.0, \"heading\" : 0.44 }, { \"t\" : 2.8, \"x\" : 1840.0, \"y\" : 3092.0, \"heading\" : 0.44 }, { \"t\" : 2.9, \"x\" : 1870.0, \"y\" : 3106.0, \"heading\" : 0.44 }, { \"t\" : 3.0, \"x\" : 1900.0, \"y\" : 3120.0, \"heading\" : 0.44 } ] } ] }";

  /**
   * W9 part E's ghost of the best lap (FX_R09.06): a race from the menu on a level whose best time
   * kept a ghost, the ghost faint in player 1's colour ahead of the players.
   */
  private void renderGhost() {
    MemoryFiles home = new MemoryFiles().with("rekord.json", GHOST_RECORDS);
    GameSession race = openGame(RenderProbe::asset, home);
    race.frame(1.0 / 60);
    press(race, "Enter");
    select(race, "Läge");
    press(race, "Right");
    select(race, "Starta");
    press(race, "Enter");
    for (int f = 0; f < 90; f++) {
      race.frame(1.0 / 60);
    }
    renderGameScreen(race, 1280, 720, "game-ghost.png");
  }

  /**
   * W9 part E's looks (FX_R13.12): a profile with six stars and 7000 points of aerobatics wears the
   * fins, the flame in its own colour and the ring explosion, on an open field of its own beside
   * player 2 in the standard looks; both burn their engines.
   */
  private void renderLooks() {
    String profiles =
        "{ \"formatVersion\" : 2, \"profiles\" : [ { \"name\" : \"Ada\", \"colour\" : \"green\","
            + " \"controls\" : { \"device\" : \"keyboard\", \"steering\" : \"turn\", \"keys\" : {"
            + " \"TURN_LEFT\" : \"Left\", \"TURN_RIGHT\" : \"Right\", \"THRUST\" : \"Up\", \"FIRE\" :"
            + " \".\" } }, \"stats\" : { \"matches\" : 9, \"wins\" : 4, \"shotsFired\" : 0, \"hits\" : 0,"
            + " \"kills\" : 0, \"losses\" : 0, \"ownCrashes\" : 0, \"flightSeconds\" : 900,"
            + " \"stuntPoints\" : 7000 }, \"look\" : { \"shape\" : \"fins\", \"flame\" : \"player\","
            + " \"explosion\" : \"ring\" } } ] }";
    String progress =
        "{ \"formatVersion\" : 1, \"won\" : [ { \"player\" : \"Ada\", \"mission\" :"
            + " \"missions/ovningen.json\", \"stars\" : 3 }, { \"player\" : \"Ada\", \"mission\" :"
            + " \"missions/slungan.json\", \"stars\" : 3 } ] }";
    MemoryFiles home =
        new MemoryFiles().with("profiler.json", profiles).with("framsteg.json", progress);
    GameSession game = openGame(replacing("looks.json"), home);
    game.frame(1.0 / 60);
    press(game, "Enter");
    selectNth(game, "Spelare 1", 1);
    press(game, "Right");
    select(game, "Starta");
    press(game, "Enter");
    // Both zoom in, so that the fins show at the ships' size.
    game.input().keyDown("L");
    game.input().keyDown("2");
    for (int f = 0; f < 60; f++) {
      game.frame(1.0 / 60);
    }
    game.input().keyUp("L");
    game.input().keyUp("2");
    game.input().keyDown("Up");
    game.input().keyDown("W");
    for (int f = 0; f < 40; f++) {
      game.frame(1.0 / 60);
    }
    renderGameScreen(game, 1280, 720, "game-looks.png");
  }

  /**
   * W9 part E's split screens that join (FX_R08.17): two players far apart on an open field fly
   * toward each other; their panes join into one when they are close enough for one view.
   */
  private void renderJoined() {
    GameSession game = openGame(replacing("join.json"));
    press(game, "Enter");
    select(game, "Starta");
    press(game, "Enter");
    game.frame(1.0 / 60);
    if (game.panes(1280, 720).size() < 2) {
      throw new IllegalStateException("the join probe does not start split");
    }
    game.input().keyDown("Up");
    game.input().keyDown("W");
    for (int f = 0; f < 60 * 60 && game.panes(1280, 720).size() > 1; f++) {
      game.frame(1.0 / 60);
    }
    game.input().keyUp("Up");
    game.input().keyUp("W");
    if (game.panes(1280, 720).size() > 1) {
      throw new IllegalStateException("the join probe's panes never joined");
    }
    for (int f = 0; f < 20; f++) {
      game.frame(1.0 / 60);
    }
    renderGameScreen(game, 1280, 720, "game-joined.png");
  }

  private static String longMission(int mission) {
    return "uppdrag/ett-uppdrag-med-ett-mycket-langt-filnamn-nummer-" + mission + ".json";
  }

  /** The file that says, for each editor window laid out, what of it was cut at an edge. */
  static final String LAYOUT_REPORT = "layout.txt";

  /** What ends the line of a window in which nothing was cut. */
  static final String NOTHING_CUT = ": nothing cut";

  /** The lines of {@link #LAYOUT_REPORT}. */
  private final List<String> layout = new ArrayList<>();

  /**
   * The editor's window as it is, drawn at 1280 by 720 and written to a file, and laid out once
   * more in the smallest window the interface is laid out for; what is cut at an edge in either is
   * noted for {@link #LAYOUT_REPORT}.
   */
  private void renderEditorScreen(EditorSession editor, String file) {
    renderEditorScreen(editor, ScreenLayout.REFERENCE_WIDTH, ScreenLayout.REFERENCE_HEIGHT, file);
    renderEditorScreen(editor, ScreenLayout.SMALLEST_WIDTH, ScreenLayout.SMALLEST_HEIGHT, null);
    layout.add("");
  }

  /** Lays the editor's window out in a window of a size and notes what is cut; draws to a file. */
  private void renderEditorScreen(EditorSession editor, int width, int height, String file) {
    EditorSkin.load();
    EditorScreen screen = new EditorScreen(editor, key -> false);
    FrameBuffer target = new FrameBuffer(Pixmap.Format.RGBA8888, width, height, false);
    try {
      target.begin();
      Gdx.gl.glViewport(0, 0, width, height);
      Gdx.gl.glClearColor(
          Palette.BACKGROUND.red(), Palette.BACKGROUND.green(), Palette.BACKGROUND.blue(), 1f);
      Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
      // The stage's viewport and the scroll pane's clipping count in the window's points; the
      // frame buffer has pixels, so they are taken as pixels while it is drawn.
      HdpiUtils.setMode(HdpiMode.Pixels);
      screen.resize(width, height);
      // The first frame lays the window out; then the whole level is shown, with the mouse on it.
      screen.render(0f);
      editor.command(EditorSession.Command.FIT);
      editor.pointerMoved(300, 300);
      Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
      screen.render(0f);
      Gdx.gl.glViewport(0, 0, width, height);
      Pixmap pixels = Pixmap.createFromFrameBuffer(0, 0, width, height);
      target.end();
      ByteBuffer bytes = pixels.getPixels();
      for (int i = 3; i < bytes.limit(); i += 4) {
        bytes.put(i, (byte) 0xFF);
      }
      if (file != null) {
        write(file, pixels);
      } else {
        pixels.dispose();
      }
      String window = editor.propertiesTitle() + " in " + width + " by " + height;
      List<String> cut = screen.cut();
      if (cut.isEmpty()) {
        layout.add(window + NOTHING_CUT);
      }
      for (String fault : cut) {
        layout.add(window + ": " + fault);
      }
    } finally {
      HdpiUtils.setMode(HdpiMode.Logical);
      screen.dispose();
      target.dispose();
      EditorSkin.dispose();
    }
  }

  /** Reads the game's files from the assets directory, as the program does. */
  @SuppressWarnings("ReturnsNullCollection") // LabSession.Assets: null means no such file.
  private static byte[] asset(String path) {
    com.badlogic.gdx.files.FileHandle file = Gdx.files.internal(path);
    return file.exists() ? file.readBytes() : null;
  }

  private static GameSession openGame() {
    return openGame(RenderProbe::asset);
  }

  private static GameSession openGame(LabSession.Assets assets) {
    return openGame(assets, new NoFiles());
  }

  private static GameSession openGame(LabSession.Assets assets, HomeFiles home) {
    return GameSession.open(
        assets,
        new GameSession.Environment(
            System.getLogger("probe"), AudioPort.SILENT, "probe", replay -> {}, home));
  }

  /** A player without files of their own, which nothing can be written for. */
  private static class NoFiles implements HomeFiles {
    @Override
    @SuppressWarnings("ReturnsNullCollection") // HomeFiles: null means no such file.
    public byte[] read(String name) {
      return null;
    }

    @Override
    public boolean write(String name, byte[] content) {
      return false;
    }

    @Override
    public List<String> list(String folder) {
      return List.of();
    }

    @Override
    public String setAside(String name) {
      return name;
    }

    @Override
    public boolean delete(String name) {
      return false;
    }
  }

  /**
   * W8's atmospheres (docs/adr/0086): a duel on a probe level in place of the first duel level, a
   * planet with a shell of air beside a moon without, one ship in the shell and one outside it, and
   * a stone in the air. The shell is drawn faint round the planet.
   */
  private void renderAtmosphere() {
    GameSession air =
        openGame(
            path ->
                path.equals("levels/tvillingarna.json")
                    ? asset("probe/atmosphere.json")
                    : asset(path));
    press(air, "Enter");
    select(air, "Starta");
    press(air, "Enter");
    for (int f = 0; f < 60; f++) {
      air.frame(1.0 / 60);
    }
    if (!air.view().body(0).atmosphere() || air.view().body(1).atmosphere()) {
      throw new IllegalStateException("the probe's planet has no air, or its moon has");
    }
    renderGameScreen(air, 1280, 720, "game-atmosphere.png");
  }

  /**
   * W9's light in a game (FX_R14.12): on a probe level of its own, player 1 lifts off a floor under
   * thrust, a mine has just gone off under player 2, and a sun shines beside a moon and a pillar.
   */
  private void renderLight() {
    GameSession light =
        openGame(
            path ->
                path.equals("levels/tvillingarna.json") ? asset("probe/light.json") : asset(path));
    press(light, "Enter");
    select(light, "Starta");
    press(light, "Enter");
    light.input().keyDown("Up");
    for (int f = 0; f < 6; f++) {
      light.frame(1.0 / 60);
    }
    if (light.panes(1280, 720).stream().allMatch(pane -> pane.lights().size() < 3)) {
      throw new IllegalStateException(
          "the probe's level shows too few lights: "
              + light.panes(1280, 720).stream().map(GamePane::lights).toList());
    }
    renderGameScreen(light, 1280, 720, "game-light.png");
    try {
      timeGame(light);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    light.input().keyUp("Up");
  }

  /**
   * W9's part C2 (docs/adr/0105): on a probe level of its own, a heavy planet in thick star dust,
   * with the bending grid and the stars bent round it, after six seconds of the dust's swirl
   * (game-dust.png); then, on the same level, player 1 started high above the planet's left side
   * and diving past it at full thrust until it flies over 700 e/s, well over the soft limit of
   * speed (game-speedlines.png). On the light's probe level a mine goes off under player 2, and its
   * wave ripples the grid (game-grid-wave.png).
   */
  private void renderEffects() {
    GameSession effects =
        openGame(
            path ->
                path.equals("levels/tvillingarna.json")
                    ? asset("probe/effects.json")
                    : asset(path));
    press(effects, "Enter");
    select(effects, "Starta");
    press(effects, "Enter");
    for (int f = 0; f < 360; f++) {
      effects.frame(1.0 / 60);
    }
    renderGameScreen(effects, 1280, 720, "game-dust.png");
    // Player 1 dives past the heavy planet at full thrust: near it the engine may push past the
    // soft limit, and the fall adds to it (FX_R04.15). The picture is taken once it flies well
    // over the limit.
    effects.input().keyDown("Up");
    double fastest = 0;
    for (int f = 0; f < 900; f++) {
      effects.frame(1.0 / 60);
      net.force2dev.fysix2.sim.api.ShipState ship = effects.view().ship(0);
      double speed = Math.hypot(ship.velocityX(), ship.velocityY());
      fastest = effects.view().status(0).destroyed() ? fastest : Math.max(fastest, speed);
      if (!effects.view().status(0).destroyed() && speed > 700) {
        break;
      }
    }
    if (fastest <= 700) {
      throw new IllegalStateException("player 1 never flew over 700 e/s: " + fastest);
    }
    renderGameScreen(effects, 1280, 720, "game-speedlines.png");
    effects.input().keyUp("Up");
    GameSession wave =
        openGame(
            path ->
                path.equals("levels/tvillingarna.json") ? asset("probe/light.json") : asset(path));
    press(wave, "Enter");
    select(wave, "Starta");
    press(wave, "Enter");
    for (int f = 0; f < 18; f++) {
      wave.frame(1.0 / 60);
    }
    if (wave.view().waveCount() == 0) {
      throw new IllegalStateException("the light's probe level has no wave under way");
    }
    renderGameScreen(wave, 1280, 720, "game-grid-wave.png");
  }

  /**
   * What a frame of a game costs at 1920x1080 on this computer: the scene of the light's probe
   * level, its lines drawn smooth by the program's painter, through the standard chain with its
   * lights and glow. The simulation and the building of the scene are not in it.
   */
  private void timeGame(GameSession game) throws IOException {
    int width = 1920;
    int height = 1080;
    GamePane pane = game.panes(width, height).get(0);
    DrawListPainter painter = new DrawListPainter();
    painter.show(pane.scene());
    RenderPipeline pipeline = RenderPipeline.standard(width, height, painter);
    try {
      for (int i = 0; i < 10; i++) {
        pipeline.render(pane.frame());
      }
      Gdx.gl.glFinish();
      long start = System.nanoTime();
      for (int i = 0; i < TIMED_FRAMES; i++) {
        pipeline.render(pane.frame());
      }
      Gdx.gl.glFinish();
      double meanMillis = (System.nanoTime() - start) / 1_000_000.0 / TIMED_FRAMES;
      Files.writeString(
          outputDir.resolve("timing-game.properties"),
          String.format(
              Locale.ROOT,
              "renderer=%s%nwidth=%d%nheight=%d%nshapes=%d%nlights=%d%nframes=%d%n"
                  + "meanFrameMillis=%.3f%n",
              Gdx.gl.glGetString(GL20.GL_RENDERER),
              width,
              height,
              pane.scene().shapes().size(),
              pane.lights().size(),
              TIMED_FRAMES,
              meanMillis));
    } finally {
      pipeline.dispose();
    }
  }

  /** The shipped missions but Samlaren, won, so that the campaign has Samlaren open. */
  private static final List<String> WON_BEFORE_SAMLAREN =
      List.of(
          "missions/ovningen.json",
          "missions/slungan.json",
          "missions/snalskjuts.json",
          "missions/budet.json",
          "missions/bogseringen.json",
          "missions/bargning.json",
          "missions/kometen.json",
          "missions/krokta-skott.json",
          "missions/rivningen.json",
          "missions/tjuven.json");

  /**
   * W8's missions for several players (docs/adr/0086): Samlaren flown by two people together, the
   * setup's row of players at two, the screen split from the start as the settings may ask, two
   * seconds in.
   */
  private void renderMissionTogether() {
    List<ProgressDef.Entry> won = new ArrayList<>();
    for (String mission : WON_BEFORE_SAMLAREN) {
      won.add(new ProgressDef.Entry("", mission, 1));
    }
    java.io.ByteArrayOutputStream progress = new java.io.ByteArrayOutputStream();
    Formats.writeProgress(new ProgressDef(FormatVersion.PROGRESS, won), progress);
    byte[] saved = progress.toByteArray();
    GameSession together =
        openGame(
            path ->
                path.equals("data/settings.json")
                    ? new String(asset(path), StandardCharsets.UTF_8)
                        .replace("\"splitScreen\" : false", "\"splitScreen\" : true")
                        .getBytes(StandardCharsets.UTF_8)
                    : asset(path),
            new NoFiles() {
              @Override
              @SuppressWarnings("ReturnsNullCollection") // HomeFiles: null means no such file.
              public byte[] read(String name) {
                return name.equals("framsteg.json") ? saved : super.read(name);
              }
            });
    press(together, "Enter");
    select(together, "Läge");
    for (int i = 0; i < 12 && !value(together, "Läge").equals("Uppdrag"); i++) {
      press(together, "Right");
    }
    select(together, "Uppdrag");
    for (int i = 0; i < 40 && !value(together, "Uppdrag").startsWith("Samlaren"); i++) {
      press(together, "Right");
    }
    select(together, "Antal spelare");
    press(together, "Right");
    select(together, "Starta");
    press(together, "Enter");
    press(together, "Enter");
    for (int f = 0; f < 120; f++) {
      together.frame(1.0 / 60);
    }
    if (together.view().mission().goals().isEmpty() || together.panes(1280, 720).size() != 2) {
      throw new IllegalStateException("Samlaren is not flown by two in a split screen");
    }
    renderGameScreen(together, 1280, 720, "game-mission-together.png");
  }

  /** The value of the menu's row of a label. */
  private static String value(GameSession game, String label) {
    for (var row : game.menu().rows()) {
      if (row.label().equals(label)) {
        return row.value();
      }
    }
    throw new IllegalStateException("no row " + label);
  }

  /** A match of a team mode on a level, a number of seconds in, rendered to a file. */
  private void teamProbe(String mode, String level, int seconds, String file) {
    GameSession game = openGame();
    press(game, "Enter");
    select(game, "Läge");
    for (int i = 0; i < 12; i++) {
      MenuScreen menu = game.menu();
      if (menu.rows().get(menu.selected()).value().equals(mode)) {
        break;
      }
      press(game, "Right");
    }
    select(game, "Bana");
    for (int i = 0; i < 6; i++) {
      MenuScreen menu = game.menu();
      if (menu.rows().get(menu.selected()).value().equals(level)) {
        break;
      }
      press(game, "Right");
    }
    select(game, "Starta");
    press(game, "Enter");
    for (int f = 0; f < 60 * seconds; f++) {
      game.frame(1.0 / 60);
    }
    renderGameScreen(game, 1280, 720, file);
  }

  private static void press(GameSession game, String key) {
    game.input().keyDown(key);
    game.frame(1.0 / 60);
    game.input().keyUp(key);
    game.frame(1.0 / 60);
  }

  private static void select(GameSession game, String label) {
    for (int i = 0; i < 40; i++) {
      MenuScreen menu = game.menu();
      if (menu.rows().get(menu.selected()).label().equals(label)) {
        return;
      }
      press(game, "Down");
    }
    throw new IllegalStateException("no row " + label);
  }

  /**
   * The game's screens: the main menu, the duel setup, a split duel, the pause, a shared duel, the
   * marks and W6's objects and enemies on probe levels, a race, and the mode Waves.
   */
  private void renderGame() {
    GameSession game = openGame();
    game.frame(1.0 / 60);
    renderGameScreen(game, 1280, 720, "game-menu.png");
    press(game, "Enter");
    renderGameScreen(game, 1280, 720, "game-setup.png");
    select(game, "Starta");
    press(game, "Enter");
    for (int f = 0; f < 90; f++) {
      game.frame(1.0 / 60);
    }
    renderGameScreen(game, 1280, 720, "game-split.png");
    press(game, "Escape");
    renderGameScreen(game, 1280, 720, "game-pause.png");

    GameSession cave = openGame();
    press(cave, "Enter");
    select(cave, "Bana");
    press(cave, "Right");
    select(cave, "Starta");
    press(cave, "Enter");
    for (int f = 0; f < 90; f++) {
      cave.frame(1.0 / 60);
    }
    renderGameScreen(cave, 1280, 720, "game-shared.png");

    // W5's objects in one picture: a probe level of its own in place of the first duel level,
    // with pads, zones, gravity points and walls of three materials round the two ships.
    GameSession marks =
        openGame(
            path ->
                path.equals("levels/tvillingarna.json")
                    ? asset("probe/markers.json")
                    : asset(path));
    press(marks, "Enter");
    select(marks, "Starta");
    press(marks, "Enter");
    for (int f = 0; f < 30; f++) {
      marks.frame(1.0 / 60);
    }
    renderGameScreen(marks, 1280, 720, "game-marks.png");

    // W6's objects in one picture: a star, two turrets, two pickups,
    // two containers and an anchored and a free mine round the two ships.
    GameSession objects =
        openGame(
            path ->
                path.equals("levels/tvillingarna.json")
                    ? asset("probe/objects.json")
                    : asset(path));
    press(objects, "Enter");
    select(objects, "Starta");
    press(objects, "Enter");
    for (int f = 0; f < 30; f++) {
      objects.frame(1.0 / 60);
    }
    renderGameScreen(objects, 1280, 720, "game-objects.png");

    // W6's enemies in one picture: a drone, a fighter, a bomber and a
    // minelayer of the computer's, each in its class's outline, beside the two players.
    GameSession enemies =
        openGame(
            path ->
                path.equals("levels/tvillingarna.json")
                    ? asset("probe/enemies.json")
                    : asset(path));
    press(enemies, "Enter");
    select(enemies, "Starta");
    press(enemies, "Enter");
    for (int f = 0; f < 30; f++) {
      enemies.frame(1.0 / 60);
    }
    renderGameScreen(enemies, 1280, 720, "game-enemies.png");

    // The same in the colours for red-green colour vision, chosen in the settings (FX_R16.10).
    GameSession redGreen =
        openGame(
            path ->
                path.equals("levels/tvillingarna.json")
                    ? asset("probe/enemies.json")
                    : asset(path));
    select(redGreen, "Inställningar");
    press(redGreen, "Enter");
    select(redGreen, "Färgseende");
    press(redGreen, "Right");
    press(redGreen, "Escape");
    select(redGreen, "Spela");
    press(redGreen, "Enter");
    select(redGreen, "Starta");
    press(redGreen, "Enter");
    for (int f = 0; f < 30; f++) {
      redGreen.frame(1.0 / 60);
    }
    if (redGreen.colours() != ColourVision.RED_GREEN) {
      throw new IllegalStateException("the probe did not choose the red-green colours");
    }
    renderGameScreen(redGreen, 1280, 720, "game-enemies-redGreen.png");

    // A race alone in the canal: gates, currents, the race display and the goal on the radar.
    GameSession race = openGame();
    press(race, "Enter");
    select(race, "Läge");
    press(race, "Right");
    select(race, "Bana");
    press(race, "Right");
    press(race, "Right");
    for (int i = 0; i < 40; i++) {
      MenuScreen menu = race.menu();
      if (menu.rows().get(menu.selected()).label().equals("Spelare 2")) {
        break;
      }
      press(race, "Down");
    }
    press(race, "Right");
    press(race, "Right");
    select(race, "Starta");
    press(race, "Enter");
    for (int f = 0; f < 90; f++) {
      race.frame(1.0 / 60);
    }
    renderGameScreen(race, 1280, 720, "game-race.png");

    // The mode Waves on Vågbrytaren, two players together, two seconds after the first wave came
    // in: the wave display, the computer ships on the radar and pointed out at the edge. Their
    // class outlines are game-enemies.png's.
    GameSession waves = openGame();
    press(waves, "Enter");
    select(waves, "Läge");
    for (int i = 0; i < 6; i++) {
      MenuScreen menu = waves.menu();
      if (menu.rows().get(menu.selected()).value().equals("Vågor")) {
        break;
      }
      press(waves, "Right");
    }
    select(waves, "Starta");
    press(waves, "Enter");
    for (int f = 0; f < 60 * 7; f++) {
      waves.frame(1.0 / 60);
    }
    renderGameScreen(waves, 1280, 720, "game-waves.png");

    // The team modes of W8 (docs/adr/0081), each on a shipped level of its own, the two seats and
    // bots in the free places, some seconds in: the points and the time on the display, the
    // bases, flags, ball, crystals and zones drawn and on the radar, and a ring of each ship's
    // team. Since the image review of W8's gate (D1, docs/adr/0089) the shared camera keeps the
    // people's ships and the mode's objects clear of the displays and the radar.
    teamProbe("Strid", "Fyrklövern", 25, "game-battle.png");
    teamProbe("Erövra flaggan", "Dubbelstjärnan", 25, "game-flag.png");
    teamProbe("Samlarkamp", "Månkarusellen", 12, "game-collect.png");
    teamProbe("Boll", "Brunnarna", 20, "game-ball.png");
    teamProbe("Håll zonen", "Vågskålen", 20, "game-hold.png");

    // The mode Mission on the tutorial, Övningen (docs/adr/0070, docs/adr/0073): the setup with
    // the campaign beside its rows; the briefing a second into being typed out on its board;
    // two seconds into the mission, the map of the whole level while player 1 holds the map key;
    // and four seconds later the tutorial's first step, its text typed out on the display.
    GameSession mission = openGame();
    press(mission, "Enter");
    select(mission, "Läge");
    for (int i = 0; i < 6; i++) {
      MenuScreen menu = mission.menu();
      if (menu.rows().get(menu.selected()).value().equals("Uppdrag")) {
        break;
      }
      press(mission, "Right");
    }
    renderGameScreen(mission, 1280, 720, "game-campaign.png");
    select(mission, "Starta");
    press(mission, "Enter");
    for (int f = 0; f < 60; f++) {
      mission.frame(1.0 / 60);
    }
    renderGameScreen(mission, 1280, 720, "game-briefing.png");
    press(mission, "Enter");
    for (int f = 0; f < 60 * 2; f++) {
      mission.frame(1.0 / 60);
    }
    mission.input().keyDown("N");
    mission.frame(1.0 / 60);
    renderGameScreen(mission, 1280, 720, "game-map.png");
    writeFilledBodies(mission, 1280, 720, "game-map-bodies.txt");
    mission.input().keyUp("N");
    for (int f = 0; f < 60 * 4; f++) {
      mission.frame(1.0 / 60);
    }
    renderGameScreen(mission, 1280, 720, "game-tutorial.png");
  }

  /**
   * W7's tether (docs/adr/0068): a duel on a probe level where each ship has a cargo within its
   * tether's reach. Both hook theirs; player 1 stays, so its tether hangs slack, and player 2
   * thrusts away from its cargo, so its tether is taut and the cargo carried.
   */
  private void renderTether() {
    GameSession tether =
        openGame(
            path ->
                path.equals("levels/tvillingarna.json") ? asset("probe/tether.json") : asset(path));
    press(tether, "Enter");
    select(tether, "Starta");
    press(tether, "Enter");
    press(tether, "Enter");
    press(tether, "F");
    tether.input().keyDown("W");
    for (int f = 0; f < 45; f++) {
      tether.frame(1.0 / 60);
    }
    // The taut tether swings a little as it takes up the slack: the picture is of a frame in
    // which it pulls.
    for (int f = 0; f < 60 && taut(tether) != 1; f++) {
      tether.frame(1.0 / 60);
    }
    if (tether.view().tethers().size() != 2 || taut(tether) != 1) {
      throw new IllegalStateException(
          "the probe's tethers are not one slack and one taut: " + tether.view().tethers());
    }
    renderGameScreen(tether, 1280, 720, "game-tether.png");
    tether.input().keyUp("W");
  }

  /**
   * W8's classes and weapons (docs/adr/0080): player 1 flies the defender, player 2 the scout, and
   * the bots in seats 3 and 4 the bomber and the fighter. Player 2 holds both its triggers from the
   * start; player 1 fires its laser, and the picture is of a frame while its beam still shows.
   */
  private void renderClasses() {
    GameSession classes = classesMatch(0);
    renderGameScreen(classes, 1280, 720, "game-classes.png");
    classes.input().keyUp(".");
    classes.input().keyUp("L-Shift");
    classes.input().keyUp("R");
  }

  /**
   * W9b's shield in directions (docs/adr/0114): the same match as {@link #renderClasses} under the
   * rule set Riktad sköld, chosen in the setup. At the same moment every ship's shield shows as
   * four arcs; two seconds later the defender's front and right are worn, and the camera has drawn
   * out so far that the ships are rings.
   */
  private void renderShieldParts() {
    GameSession shields = classesMatch(3);
    renderGameScreen(shields, 1280, 720, "game-shield.png");
    shields.input().keyUp(".");
    for (int f = 0; f < 120; f++) {
      shields.frame(1.0 / 60);
    }
    renderGameScreen(shields, 1280, 720, "game-shield-parts.png");
    shields.input().keyUp("L-Shift");
    shields.input().keyUp("R");
  }

  /**
   * W9b part D's wormhole (docs/adr/0115): a probe level with a mouth just above player 1 and its
   * pair off to the right; both players fly up, and the picture is taken a few frames after player
   * 1 came out at the pair, while both flashes still show.
   */
  private void renderWormhole() {
    GameSession hole = openGame(replacing("wormholes.json"));
    press(hole, "Enter");
    select(hole, "Starta");
    press(hole, "Enter");
    hole.input().keyDown("Up");
    hole.input().keyDown("W");
    int after = -1;
    for (int f = 0; f < 300 && after != 0; f++) {
      hole.frame(1.0 / 60);
      if (after < 0 && hole.view().ship(0).x() > 2600) {
        after = 4;
      } else if (after > 0) {
        after--;
      }
    }
    hole.input().keyUp("Up");
    hole.input().keyUp("W");
    if (after != 0) {
      throw new IllegalStateException("player 1 never went through the probe's wormhole");
    }
    renderGameScreen(hole, 1280, 720, "game-wormhole.png");
  }

  /**
   * Worn terrain (FX_R07.07, docs/adr/0116): the two players fire into a wall that wears between
   * them, each from its side; the picture a few frames after they stop, the dust still flying.
   * Above the wall, rock that does not wear.
   */
  private void renderWorn() {
    GameSession worn = openGame(replacing("worn.json"));
    press(worn, "Enter");
    select(worn, "Starta");
    press(worn, "Enter");
    worn.input().keyDown(".");
    worn.input().keyDown("L-Shift");
    for (int f = 0; f < 100; f++) {
      worn.frame(1.0 / 60);
    }
    worn.input().keyUp(".");
    worn.input().keyUp("L-Shift");
    for (int f = 0; f < 8; f++) {
      worn.frame(1.0 / 60);
    }
    if (worn.view().wornWalls().get(0).pieces().size() > 12 * 9 - 2) {
      throw new IllegalStateException("the players never wore the probe's wall");
    }
    renderGameScreen(worn, 1280, 720, "game-worn.png");
  }

  /**
   * A mother ship flown by two (FX_R03.13, docs/adr/0117): Strid on Moderskeppen with people in
   * seats 1 and 3 and a bot in seat 2. Player 1 at Västra's helm holds the engine and turns left;
   * player 3 at its guns points the stick up and holds fire. The picture two seconds in.
   */
  private void renderCrew() {
    GameSession crew = openGame(RenderProbe::asset);
    press(crew, "Enter");
    change(crew, "Läge", "Strid", 12);
    change(crew, "Bana", "Moderskeppen", 40);
    change(crew, "Spelare 2", "bot Bruno, lätt", 10);
    change(crew, "Spelare 3", "människa", 10);
    select(crew, "Starta");
    press(crew, "Enter");
    crew.input().keyDown("Up");
    crew.input().keyDown("Left");
    crew.input()
        .gamepad(
            1,
            new net.force2dev.fysix2.clientcore.api.GamepadState(
                0f,
                1f,
                0f,
                0f,
                java.util.EnumSet.of(net.force2dev.fysix2.clientcore.api.PadControl.A)));
    for (int f = 0; f < 120; f++) {
      crew.frame(1.0 / 60);
    }
    if (crew.view().motherShips().get(0).gunner() != 2) {
      throw new IllegalStateException("players 1 and 3 do not crew Västra");
    }
    renderGameScreen(crew, 1280, 720, "game-crew.png");
    crew.input().keyUp("Up");
    crew.input().keyUp("Left");
    crew.input().gamepad(1, net.force2dev.fysix2.clientcore.api.GamepadState.IDLE);
  }

  /**
   * The classes' probe match, under the rule set that many presses to the right of Modern, played
   * to the frame of the classes' picture: player 2's triggers and player 1's laser held.
   */
  private GameSession classesMatch(int rulePresses) {
    GameSession classes =
        openGame(
            path ->
                path.equals("levels/tvillingarna.json")
                    ? asset("probe/classes.json")
                    : asset(path));
    press(classes, "Enter");
    select(classes, "Regler");
    for (int press = 0; press < rulePresses; press++) {
      press(classes, "Right");
    }
    // The ship rows offer each class with five choices of equipment: fighter, scout, bomber,
    // defender.
    String[] seats = {"Spelare 3", "Spelare 4"};
    for (String seat : seats) {
      selectNth(classes, seat, 1);
      press(classes, "Left");
    }
    int[] rights = {15, 5, 10, 0};
    for (int player = 0; player < 4; player++) {
      selectNth(classes, "skepp", player + 1);
      for (int press = 0; press < rights[player]; press++) {
        press(classes, "Right");
      }
    }
    select(classes, "Starta");
    press(classes, "Enter");
    classes.input().keyDown("L-Shift");
    classes.input().keyDown("R");
    for (int f = 0; f < 20; f++) {
      classes.frame(1.0 / 60);
    }
    classes.input().keyDown(".");
    for (int f = 0; f < 4; f++) {
      classes.frame(1.0 / 60);
    }
    return classes;
  }

  /** A profile in the profiles' file, with the keys the settings fill in. */
  private static String profile(String name, String colour, int matches, int wins) {
    return "{ \"name\" : \""
        + name
        + "\", \"colour\" : \""
        + colour
        + "\", \"controls\" : { \"device\" : \"keyboard\", \"steering\" : \"turn\", \"keys\" : { } },"
        + " \"stats\" : { \"matches\" : "
        + matches
        + ", \"wins\" : "
        + wins
        + ", \"shotsFired\" : 0, \"hits\" : 0, \"kills\" : 0, \"losses\" : 0, \"ownCrashes\" : 0,"
        + " \"flightSeconds\" : 0 } }";
  }

  /** A profile's line on the ranking list. */
  private static String ranked(String name, int rating, int wins, int draws, int losses) {
    return "{ \"name\" : \""
        + name
        + "\", \"rating\" : "
        + rating
        + ", \"matches\" : "
        + (wins + draws + losses)
        + ", \"wins\" : "
        + wins
        + ", \"draws\" : "
        + draws
        + ", \"losses\" : "
        + losses
        + " }";
  }

  /**
   * W8's ranking list and tournament (docs/adr/0082): four profiles on the ranking's page, and the
   * table of a tournament of five after four matches, one of them a draw.
   */
  private void renderStandings() {
    Map<String, byte[]> files = new java.util.LinkedHashMap<>();
    files.put(
        "profiler.json",
        ("{ \"formatVersion\" : 1, \"profiles\" : [ "
                + String.join(
                    ", ",
                    profile("Anna", "yellow", 9, 5),
                    profile("Bertil", "red", 7, 2),
                    profile("Cecilia", "green", 6, 3),
                    profile("David", "white", 4, 1))
                + " ] }")
            .getBytes(StandardCharsets.UTF_8));
    files.put(
        "ranglista.json",
        ("{ \"formatVersion\" : 1, \"players\" : [ "
                + String.join(
                    ", ",
                    ranked("Anna", 1043, 5, 1, 2),
                    ranked("Bertil", 968, 2, 1, 4),
                    ranked("Cecilia", 1021, 3, 0, 2),
                    ranked("David", 968, 1, 0, 3))
                + " ] }")
            .getBytes(StandardCharsets.UTF_8));
    files.put(
        "turnering.json",
        ("{ \"formatVersion\" : 1, \"level\" : \"levels/tvillingarna.json\","
                + " \"rules\" : \"data/rules/klassisk.json\", \"botLevel\" : \"medium\","
                + " \"entrants\" : [ { \"kind\" : \"profile\", \"name\" : \"Anna\" },"
                + " { \"kind\" : \"guest\", \"name\" : \"\" }, { \"kind\" : \"bot\", \"name\" :"
                + " \"Ada\" }, { \"kind\" : \"guest\", \"name\" : \"\" }, { \"kind\" : \"bot\","
                + " \"name\" : \"Frej\" } ],"
                + " \"played\" : [ { \"first\" : 1, \"second\" : 4, \"winner\" : 4 },"
                + " { \"first\" : 2, \"second\" : 3, \"winner\" : -1 },"
                + " { \"first\" : 2, \"second\" : 0, \"winner\" : 0 },"
                + " { \"first\" : 3, \"second\" : 4, \"winner\" : 4 } ] }")
            .getBytes(StandardCharsets.UTF_8));
    GameSession game =
        openGame(
            RenderProbe::asset,
            new NoFiles() {
              @Override
              @SuppressWarnings("ReturnsNullCollection") // HomeFiles: null means no such file.
              public byte[] read(String name) {
                return files.get(name);
              }
            });
    game.frame(1.0 / 60);
    select(game, "Profiler");
    press(game, "Enter");
    select(game, "Ranglista");
    press(game, "Enter");
    renderGameScreen(game, 1280, 720, "game-ranking.png");
    press(game, "Escape");
    press(game, "Escape");
    select(game, "Turnering");
    press(game, "Enter");
    renderGameScreen(game, 1280, 720, "game-tournament.png");
  }

  /**
   * W8's mother ship (docs/adr/0084): a duel on a probe level with the shipped mother ship guarding
   * mid-field, player 1 800 e before its bow and player 2 within one turret's reach. A second in,
   * the camera frames the whole ship; then player 1 holds its fire at the bow for six seconds.
   */
  private void renderMotherShip() {
    GameSession mother =
        openGame(
            path ->
                path.equals("levels/tvillingarna.json") ? asset("probe/mother.json") : asset(path));
    press(mother, "Enter");
    select(mother, "Starta");
    press(mother, "Enter");
    for (int f = 0; f < 60; f++) {
      mother.frame(1.0 / 60);
    }
    if (mother.view().motherShips().size() != 1) {
      throw new IllegalStateException("the probe has no mother ship");
    }
    renderGameScreen(mother, 1280, 720, "game-mother.png");
    mother.input().keyDown(".");
    for (int f = 0; f < 60 * 6; f++) {
      mother.frame(1.0 / 60);
    }
    renderGameScreen(mother, 1280, 720, "game-mother-combat.png");
    mother.input().keyUp(".");
  }

  /** Changes a row of the menu, to the right, until it has a value. */
  private static void change(GameSession game, String label, String wanted, int most) {
    select(game, label);
    for (int i = 0; i < most && !value(game, label).equals(wanted); i++) {
      press(game, "Right");
    }
    if (!value(game, label).equals(wanted)) {
      throw new IllegalStateException(label + " is " + value(game, label) + ", not " + wanted);
    }
  }

  /** A tournament's file, of three entrants: a profile, a guest and a named bot. */
  private static String tournament(String played) {
    return "{ \"formatVersion\" : 1, \"level\" : \"levels/tvillingarna.json\","
        + " \"rules\" : \"data/rules/klassisk.json\", \"botLevel\" : \"medium\","
        + " \"entrants\" : [ { \"kind\" : \"profile\", \"name\" : \"Anna\" },"
        + " { \"kind\" : \"guest\", \"name\" : \"\" }, { \"kind\" : \"bot\", \"name\" :"
        + " \"Ada\" } ], \"played\" : [ "
        + played
        + " ] }";
  }

  /**
   * W8's menus (docs/adr/0080, 0081, 0082): the setup of a team mode, Strid on Fyrklövern with
   * sixteen ships; the duel's setup with player 1 in the bomber; the results of a match of Strid
   * played to its end, two people idle and two bots; and a new tournament's setup and one played to
   * its end.
   */
  private void renderW8Menus() {
    GameSession team = openGame();
    press(team, "Enter");
    change(team, "Läge", "Strid", 12);
    change(team, "Bana", "Fyrklövern", 6);
    change(team, "Skepp", "16", 16);
    renderGameScreen(team, 1280, 720, "game-team-setup.png");
    change(team, "Skepp", "4", 16);
    select(team, "Tid");
    for (int i = 0; i < 4 && !value(team, "Tid").equals("2 min"); i++) {
      press(team, "Left");
    }
    select(team, "Starta");
    press(team, "Enter");
    for (int f = 0; f < 60 * 130 && team.menu() == null; f++) {
      team.frame(1.0 / 60);
    }
    if (team.menu() == null || !team.menu().title().matches(".* \\d+ - \\d+")) {
      throw new IllegalStateException(
          "the match of Strid did not end with its points: "
              + (team.menu() == null ? "no results" : team.menu().title()));
    }
    renderGameScreen(team, 1280, 720, "game-team-results.png");

    // The duel's setup, player 1's ship row moved on from the fighter's five choices of equipment
    // and the scout's five to the bomber.
    GameSession bomber = openGame();
    press(bomber, "Enter");
    selectNth(bomber, "skepp", 1);
    for (int i = 0; i < 10; i++) {
      press(bomber, "Right");
    }
    renderGameScreen(bomber, 1280, 720, "game-setup-bomber.png");

    // A new tournament: two profiles and the named bots to choose from; its third entrant a bot.
    Map<String, byte[]> files = new java.util.LinkedHashMap<>();
    files.put(
        "profiler.json",
        ("{ \"formatVersion\" : 1, \"profiles\" : [ "
                + String.join(", ", profile("Anna", "yellow", 9, 5), profile("Bertil", "red", 7, 2))
                + " ] }")
            .getBytes(StandardCharsets.UTF_8));
    GameSession fresh = openGame(RenderProbe::asset, filesOf(files));
    fresh.frame(1.0 / 60);
    select(fresh, "Turnering");
    press(fresh, "Enter");
    selectNth(fresh, "Deltagare 1", 1);
    press(fresh, "Right");
    selectNth(fresh, "Deltagare 3", 1);
    for (int i = 0; i < 4; i++) {
      press(fresh, "Right");
    }
    renderGameScreen(fresh, 1280, 720, "game-tournament-setup.png");

    // A tournament of three played to its end, its matches in the order the game plays them: Ada
    // won both of hers, and Anna the one against the guest.
    files.put(
        "turnering.json",
        tournament(
                "{ \"first\" : 1, \"second\" : 2, \"winner\" : 2 },"
                    + " { \"first\" : 2, \"second\" : 0, \"winner\" : 2 },"
                    + " { \"first\" : 0, \"second\" : 1, \"winner\" : 0 }")
            .getBytes(StandardCharsets.UTF_8));
    GameSession ended = openGame(RenderProbe::asset, filesOf(files));
    ended.frame(1.0 / 60);
    select(ended, "Turnering");
    press(ended, "Enter");
    if (!ended.menu().title().equals("Turnering")
        || ended.menu().lines().stream()
            .noneMatch(line -> line.startsWith("Turneringen är slut."))) {
      throw new IllegalStateException(
          "the probe's tournament is not at its end: " + ended.menu().lines());
    }
    renderGameScreen(ended, 1280, 720, "game-tournament-end.png");
  }

  /** A player's own files, read from a map and none written. */
  private static HomeFiles filesOf(Map<String, byte[]> files) {
    return new NoFiles() {
      @Override
      @SuppressWarnings("ReturnsNullCollection") // HomeFiles: null means no such file.
      public byte[] read(String name) {
        return files.get(name);
      }
    };
  }

  /** Selects the n-th row with a label, counting from 1. */
  private static void selectNth(GameSession game, String label, int n) {
    for (int i = 0; i < 60; i++) {
      MenuScreen menu = game.menu();
      int seen = 0;
      for (int r = 0; r <= menu.selected(); r++) {
        seen += menu.rows().get(r).label().equals(label) ? 1 : 0;
      }
      if (menu.rows().get(menu.selected()).label().equals(label) && seen == n) {
        return;
      }
      press(game, "Down");
    }
    throw new IllegalStateException("no row " + n + " " + label);
  }

  /** How many of the tethers of a match pull now. */
  private static int taut(GameSession game) {
    int taut = 0;
    for (var tether : game.view().tethers()) {
      taut += tether.tension() > 0 ? 1 : 0;
    }
    return taut;
  }

  /** The files of the probe's own mission, under the names the game reads them by. */
  private static final String PROBE_MISSION = "missions/provflygningen.json";

  private static final String PROBE_LEVEL = "levels/provbanan.json";

  private static MissionDef.Goal goal(
      String id, String type, String text, boolean required, boolean hidden, String place) {
    double seconds = type.equals(MissionDef.Goal.SURVIVE) ? 60 : 0;
    return new MissionDef.Goal(
        id, type, text, required, hidden, 0, 0, place, List.of(), "", 0, 0, 0, false, 0, seconds,
        "", "", 0, 0, 0);
  }

  private static MissionDef.Action act(
      String type, String name, String object, String option, double value) {
    return new MissionDef.Action(type, name, object, option, 0, 0, value, 0);
  }

  private static MissionDef.Event event(
      String id,
      String trigger,
      String name,
      double value,
      boolean repeat,
      MissionDef.Action... actions) {
    return new MissionDef.Event(
        id,
        new MissionDef.Trigger(trigger, "", "", name, value, ""),
        List.of(),
        List.of(actions),
        repeat,
        0);
  }

  /**
   * The probe's own mission, on its own level ({@code probe/mission.json}): reach the zone straight
   * ahead. At its start an event closes one door and opens the other and starts a timer; an event
   * counts the seconds; one sets a flag after three; and one never comes by itself. It gives three
   * stars, the last for a win within a second, which the probe does not make.
   */
  private static byte[] probeMission() {
    MissionDef mission =
        new MissionDef(
            FormatVersion.MISSION,
            "Provflygningen",
            PROBE_LEVEL,
            "Flyg in i målrutan rakt fram. Luckorna sköter sig själva.",
            new MissionDef.Start("fighter", "", List.of(), 3),
            0,
            List.of("sekunder"),
            List.of("larm"),
            List.of("nedräkning"),
            List.of(new MissionDef.Text("start", "Flyg in i målrutan rakt fram.")),
            List.of(
                goal(
                    "målrutan",
                    MissionDef.Goal.REACH,
                    "Flyg in i målrutan",
                    true,
                    false,
                    "målrutan"),
                goal("uthållig", MissionDef.Goal.SURVIVE, "Håll ut en minut", false, false, ""),
                goal("hemlig", MissionDef.Goal.SURVIVE, "En sak till", false, true, "")),
            List.of(
                event(
                    "början",
                    MissionDef.Trigger.START,
                    "",
                    0,
                    false,
                    act(MissionDef.Action.TEXT, "start", "", "", 0),
                    act(MissionDef.Action.TIMER, "nedräkning", "", "", 30),
                    act(MissionDef.Action.DOOR, "", "stängs", "close", 0),
                    act(MissionDef.Action.DOOR, "", "öppnas", "open", 0)),
                event(
                    "varje-sekund",
                    MissionDef.Trigger.TIME,
                    "",
                    1,
                    true,
                    act(MissionDef.Action.COUNTER, "sekunder", "", "add", 1)),
                event(
                    "larmet",
                    MissionDef.Trigger.TIME,
                    "",
                    3,
                    false,
                    act(MissionDef.Action.FLAG, "larm", "", "set", 0)),
                event(
                    "aldrig-av-sig-själv",
                    MissionDef.Trigger.COUNTER,
                    "sekunder",
                    999,
                    false,
                    act(MissionDef.Action.FLAG, "larm", "", "clear", 0))),
            List.of(
                new MissionDef.Star(0, 0, 0),
                new MissionDef.Star(60, 0, 0),
                new MissionDef.Star(1, 0, 0)),
            "Målrutan är nådd och luckorna gick som de skulle. Basen tackar för provflygningen:"
                + " nästa gång blir det på riktigt, med last under skeppet och ont om tid.",
            "Provflygningen misslyckades.");
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    Formats.writeMission(mission, out);
    return out.toByteArray();
  }

  /** The game with the probe's own mission as its only campaign's only mission. */
  private static GameSession openProbeMission() {
    byte[] campaign =
        ("{ \"formatVersion\": 1, \"name\": \"Provkampanjen\", \"description\": \"\","
                + " \"missions\": [ { \"mission\": \""
                + PROBE_MISSION
                + "\", \"after\": [] } ] }")
            .getBytes(java.nio.charset.StandardCharsets.UTF_8);
    byte[] mission = probeMission();
    return openGame(
        path ->
            switch (path) {
              case "campaigns/stjarnvagen.json" -> campaign;
              case PROBE_MISSION -> mission;
              case PROBE_LEVEL -> asset("probe/mission.json");
              default -> asset(path);
            });
  }

  /**
   * The probe's own mission played from the menu (docs/adr/0068, docs/adr/0070): two seconds in,
   * with both doors half way and moving; the same moment on the map; and, after a flight straight
   * into the zone past the body the ship starts beside, the results with the summary typed out.
   */
  private void renderProbeMission() {
    GameSession mission = openProbeMission();
    press(mission, "Enter");
    select(mission, "Läge");
    for (int i = 0; i < 6; i++) {
      MenuScreen menu = mission.menu();
      if (menu.rows().get(menu.selected()).value().equals("Uppdrag")) {
        break;
      }
      press(mission, "Right");
    }
    select(mission, "Starta");
    press(mission, "Enter");
    press(mission, "Enter");
    while (mission.view().tick() < 240) {
      mission.frame(1.0 / 60);
    }
    for (int d = 0; d < mission.view().doorCount(); d++) {
      var door = mission.view().door(d);
      if (!door.moving() || door.out() < 0.4 || door.out() > 0.6) {
        throw new IllegalStateException("the probe's door is not half way and moving: " + door);
      }
    }
    renderGameScreen(mission, 1280, 720, "game-door.png");
    mission.input().keyDown("N");
    mission.frame(1.0 / 60);
    renderGameScreen(mission, 1280, 720, "game-door-map.png");
    mission.input().keyUp("N");
    // Straight ahead into the zone, and then until the results' board has typed the summary out.
    mission.input().keyDown("Up");
    for (int f = 0; f < 60 * 20 && mission.menu() == null; f++) {
      mission.frame(1.0 / 60);
    }
    mission.input().keyUp("Up");
    for (int f = 0; f < 60 * 12; f++) {
      mission.frame(1.0 / 60);
    }
    MenuScreen results = mission.menu(1280, 720);
    boolean stars = results != null && results.lines().stream().anyMatch(l -> l.contains("**·"));
    boolean stunts = results != null && results.lines().stream().anyMatch(l -> l.contains(" p"));
    if (!stars || !stunts) {
      throw new IllegalStateException(
          "the probe's mission did not end with two stars and aerobatics: "
              + (results == null ? "no results" : results.title() + " " + results.lines()));
    }
    renderGameScreen(mission, 1280, 720, "game-results.png");
  }

  /**
   * A test play of the probe's own mission from the editor (docs/adr/0071): three and a half
   * seconds in, with its fourth event chosen and set off by hand.
   */
  private void renderTestPlay() {
    GameSession game = openProbeMission();
    game.frame(1.0 / 60);
    select(game, "Editor");
    press(game, "Enter");
    EditorSession editor = game.editor();
    editor.open(editor.levels().indexOf(PROBE_MISSION + " (uppdrag)"));
    editor.command(EditorSession.Command.TEST_PLAY);
    game.frame(1.0 / 60);
    if (!game.matchVisible()) {
      throw new IllegalStateException("the probe's test play did not start: " + editor.status());
    }
    for (int f = 0; f < 210; f++) {
      game.frame(1.0 / 60);
    }
    for (int i = 0; i < 3; i++) {
      press(game, "F7");
    }
    press(game, "F8");
    game.frame(1.0 / 60);
    renderGameScreen(game, 1280, 720, "editor-testplay.png");
  }

  /**
   * Where the bodies filled in the solid blue lie in the screen a game shows, for a test of their
   * colour after the chain (bildgranskare W9 A, D1): a line "x y strength" for each, x from the
   * left and y from the top, as an image's rows run.
   */
  private void writeFilledBodies(GameSession game, int width, int height, String file) {
    StringBuilder lines = new StringBuilder();
    for (GamePane pane : game.panes(width, height)) {
      for (DrawList.Shape shape : pane.scene().shapes()) {
        if (shape instanceof DrawList.Disc disc
            && disc.filled()
            && disc.colour() == Palette.SOLID
            && disc.radius() >= 4f) {
          lines.append(
              String.format(
                  Locale.ROOT,
                  "%d %d %.3f%n",
                  Math.round(pane.x() + disc.x()),
                  Math.round(height - 1 - (pane.y() + disc.y())),
                  disc.strength()));
        }
      }
    }
    try {
      Files.writeString(outputDir.resolve(file), lines);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /**
   * A shared pane of a duel in Grottan with eight fronts in it, and the same pane without them,
   * each painted as the program paints a match: the pane goes to the painter, which hands its
   * frame, fronts and all, to the pane's image chain (FX_R14.04; the W4 requirement review's C8).
   */
  private void renderEightRings() {
    GameSession cave = openGame();
    press(cave, "Enter");
    select(cave, "Bana");
    press(cave, "Right");
    select(cave, "Starta");
    press(cave, "Enter");
    for (int f = 0; f < 90; f++) {
      cave.frame(1.0 / 60);
    }
    List<GamePane> panes = cave.panes(GAME_WIDTH, GAME_HEIGHT);
    if (panes.size() != 1) {
      throw new IllegalStateException("Grottan's duel is not one shared pane: " + panes.size());
    }
    GamePane pane = panes.get(0);
    renderPanes(List.of(withRings(pane, GAME_RINGS)), "game-eight-rings.png");
    renderPanes(List.of(withRings(pane, List.of())), "game-no-rings.png");
  }

  /** A pane as it is, with other fronts. */
  private static GamePane withRings(GamePane pane, List<Ring> rings) {
    return new GamePane(
        pane.x(),
        pane.y(),
        pane.width(),
        pane.height(),
        pane.scene(),
        rings,
        pane.lights(),
        pane.glow(),
        pane.colours(),
        pane.overlay(),
        pane.hud(),
        pane.display());
  }

  /** Paints panes of a match as the program does, through the painter's {@code paintMatch}. */
  private void renderPanes(List<GamePane> panes, String file) {
    ScreenPainter painter = new ScreenPainter();
    FrameBuffer screen = new FrameBuffer(Pixmap.Format.RGBA8888, GAME_WIDTH, GAME_HEIGHT, false);
    try {
      screen.bind();
      Gdx.gl.glViewport(0, 0, GAME_WIDTH, GAME_HEIGHT);
      Palette ground = Palette.BACKGROUND;
      Gdx.gl.glClearColor(ground.red(), ground.green(), ground.blue(), 1f);
      Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
      painter.paintMatch(panes, GAME_WIDTH, GAME_HEIGHT, screen::bind);
      screen.begin();
      Pixmap pixels = Pixmap.createFromFrameBuffer(0, 0, GAME_WIDTH, GAME_HEIGHT);
      screen.end();
      ByteBuffer bytes = pixels.getPixels();
      for (int i = 3; i < bytes.limit(); i += 4) {
        bytes.put(i, (byte) 0xFF);
      }
      write(file, pixels);
    } finally {
      screen.dispose();
      painter.dispose();
    }
  }

  private void renderGameScreen(GameSession game, int width, int height, String file) {
    // Drawn as the program draws it (docs/adr/0103).
    ScreenPainter painter = new ScreenPainter();
    FrameBuffer screen = new FrameBuffer(Pixmap.Format.RGBA8888, width, height, false);
    try {
      painter.paint(game, width, height, screen::bind);
      screen.begin();
      Pixmap pixels = Pixmap.createFromFrameBuffer(0, 0, width, height);
      screen.end();
      ByteBuffer bytes = pixels.getPixels();
      for (int i = 3; i < bytes.limit(); i += 4) {
        bytes.put(i, (byte) 0xFF);
      }
      write(file, pixels);
    } finally {
      screen.dispose();
      painter.dispose();
    }
  }

  /**
   * Technical spike S2: what the full chain costs with the largest number of fronts, and since W9
   * the largest number of lights and the glow as the game ships it (FX_R14.12).
   */
  private void measureFullChain() throws IOException {
    int width = 1920;
    int height = 1080;
    List<Ring> rings = new ArrayList<>();
    for (int i = 0; i < FrameContext.MAX_RINGS; i++) {
      rings.add(new Ring(width * (i + 1) / 9f, height / 2f, 120f + 40f * i, 24f, 16f));
    }
    List<Light> lights = new ArrayList<>();
    for (int i = 0; i < FrameContext.MAX_LIGHTS; i++) {
      lights.add(
          new Light(width * (i + 1) / 17f, height * (i % 4 + 1) / 5f, 300f, Palette.YELLOW, 1f));
    }
    Glow glow = Lights.glow(shippedTuning());
    FrameContext context = new FrameContext(width, height, rings, lights, glow);
    RenderPipeline pipeline = RenderPipeline.standard(width, height, new ProbeScene());
    try {
      for (int i = 0; i < 10; i++) {
        pipeline.render(context);
      }
      Gdx.gl.glFinish();
      long start = System.nanoTime();
      for (int i = 0; i < TIMED_FRAMES; i++) {
        pipeline.render(context);
      }
      Gdx.gl.glFinish();
      double meanMillis = (System.nanoTime() - start) / 1_000_000.0 / TIMED_FRAMES;
      String report =
          String.format(
              Locale.ROOT,
              "renderer=%s%nwidth=%d%nheight=%d%nrings=%d%nlights=%d%nglow=%s%nframes=%d%n"
                  + "meanFrameMillis=%.3f%n",
              Gdx.gl.glGetString(GL20.GL_RENDERER),
              width,
              height,
              rings.size(),
              lights.size(),
              glow,
              TIMED_FRAMES,
              meanMillis);
      Files.writeString(outputDir.resolve("timing.properties"), report);
    } finally {
      pipeline.dispose();
    }
  }
}
