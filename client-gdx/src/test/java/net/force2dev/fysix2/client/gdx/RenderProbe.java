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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.zip.Deflater;
import net.force2dev.fysix2.client.gdx.editor.EditorScreen;
import net.force2dev.fysix2.client.gdx.editor.EditorSkin;
import net.force2dev.fysix2.client.gdx.render.DistortionStage;
import net.force2dev.fysix2.client.gdx.render.DrawListPainter;
import net.force2dev.fysix2.client.gdx.render.HudPainter;
import net.force2dev.fysix2.client.gdx.render.LabInterface;
import net.force2dev.fysix2.client.gdx.render.MenuPainter;
import net.force2dev.fysix2.client.gdx.render.OverlayPainter;
import net.force2dev.fysix2.client.gdx.render.PaneDividers;
import net.force2dev.fysix2.client.gdx.render.ProbeScene;
import net.force2dev.fysix2.client.gdx.render.RenderPipeline;
import net.force2dev.fysix2.client.gdx.render.RenderStage;
import net.force2dev.fysix2.client.gdx.render.TextPainter;
import net.force2dev.fysix2.client.gdx.render.WorldStage;
import net.force2dev.fysix2.clientcore.api.AudioPort;
import net.force2dev.fysix2.clientcore.api.Control;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.FrameContext;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.GameSession;
import net.force2dev.fysix2.clientcore.api.HomeFiles;
import net.force2dev.fysix2.clientcore.api.LabSession;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.api.Ring;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;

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
 *   <li>{@code chain.png}: the program's standard chain (world, distortion, glow) with one front
 *   <li>{@code screen.png}: the same frame presented at screen size with an interface marker drawn
 *       last, right on the shockwave front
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
 *   <li>{@code timing.properties}: mean frame time of the full chain with eight fronts at 1920x1080
 *   <li>{@code editor.png}: the level editor's window on Tvillingarna, with the gravity field shown
 *       and the moon chosen
 *   <li>{@code editor-mission.png}: the editor's mission tool on the shipped tutorial, its goal to
 *       hover in hand and the goal's zone, which a click chooses, ringed (no reference image yet:
 *       the image review judges it)
 *   <li>{@code editor-campaign.png}: the editor's campaign tool on the first shipped campaign, its
 *       missions in order, each with what opens it, as boxes on as many lines as the panel's width
 *       needs, and its buttons (docs/adr/0074; no reference image yet: the image review judges it)
 *   <li>{@code editor-campaign-long.png}: the campaign tool on a campaign of forty missions whose
 *       files have long names and are not there: a name broken onto lines, and boxes one to a line
 *       with their words cut (no reference image: the image review judges it)
 *   <li>{@code layout.txt}: for each editor window above, laid out at 1280 by 720 and at the
 *       smallest window the interface is laid out for, what of it was cut at the property panel's
 *       edge or the window's; a line per window that says nothing was, when nothing was
 *   <li>{@code game-menu.png}, {@code game-setup.png}, {@code game-split.png}, {@code
 *       game-pause.png}, {@code game-shared.png}: the main menu, the duel's setup, a split duel,
 *       the pause and a shared duel
 *   <li>{@code game-marks.png}, {@code game-objects.png}: W5's and W6's objects of a level round
 *       two ships, on probe levels of their own
 *   <li>{@code game-enemies.png}: one computer ship of each enemy class beside the two players, in
 *       their class outlines
 *   <li>{@code game-race.png}: a race alone in the canal
 *   <li>{@code game-waves.png}: the mode Waves on Vågbrytaren, two players together, two seconds
 *       into the first wave
 *   <li>{@code game-campaign.png}, {@code game-briefing.png}, {@code game-map.png}, {@code
 *       game-tutorial.png}: the tutorial's setup with the shipped campaign, its briefing a second
 *       into being typed out, the map of its level, and its first step six seconds in (no reference
 *       image yet: the image review judges them)
 * </ul>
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
      renderEditor();
      renderMissionEditor();
      renderCampaignEditor();
      renderLongCampaign();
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
    RenderPipeline standard = RenderPipeline.standard(WIDTH, HEIGHT, new ProbeScene());
    try {
      standard.render(wave);
      write("chain.png", standard.readPixels());
      write("screen.png", presented(standard));
    } finally {
      standard.dispose();
    }
  }

  /**
   * Centre of the shockwave front, above the middle of the image so that a front drawn at the wrong
   * height, or an image turned upside down, shows.
   */
  static final int RING_X = WIDTH / 2;

  static final int RING_Y = HEIGHT * 3 / 5;
  static final int RING_RADIUS = HEIGHT / 3;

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
      pipeline.render(new FrameContext(width, height, flat ? List.of() : lab.rings(width, height)));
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
              public byte[] read(String name) {
                return name.equals("campaigns/lang.json") ? file : null;
              }

              @Override
              public List<String> list(String folder) {
                return folder.equals("campaigns") ? List.of("lang.json") : List.of();
              }
            });
    game.frame(1.0 / 60);
    select(game, "Editor");
    press(game, "Enter");
    EditorSession editor = game.editor();
    List<String> files = editor.levels();
    editor.open(files.indexOf("campaigns/lang.json (egen kampanj)"));
    renderEditorScreen(editor, "editor-campaign-long.png");
  }

  private static String longMission(int mission) {
    return "missions/ett-uppdrag-med-ett-mycket-langt-filnamn-nummer-" + mission + ".json";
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
      Gdx.gl.glClearColor(0f, 0f, 0.02f, 1f);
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

    // The mode Mission on the tutorial, Övningen (docs/adr/0070, docs/adr/0073): the setup with
    // the campaign under the briefing; the briefing a second into being typed out on its board;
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
    mission.input().keyUp("N");
    for (int f = 0; f < 60 * 4; f++) {
      mission.frame(1.0 / 60);
    }
    renderGameScreen(mission, 1280, 720, "game-tutorial.png");
  }

  private void renderGameScreen(GameSession game, int width, int height, String file) {
    DrawListPainter painter = new DrawListPainter();
    TextPainter text = new TextPainter();
    FrameBuffer screen = new FrameBuffer(Pixmap.Format.RGBA8888, width, height, false);
    PaneDividers dividers = new PaneDividers();
    OverlayPainter overlay = new OverlayPainter();
    List<RenderPipeline> pipelines = new java.util.ArrayList<>();
    try {
      screen.begin();
      Gdx.gl.glClearColor(0f, 0f, 0.02f, 1f);
      Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
      screen.end();
      if (game.matchVisible()) {
        List<GamePane> panes = game.panes(width, height);
        for (GamePane pane : panes) {
          RenderPipeline pipeline = RenderPipeline.standard(pane.width(), pane.height(), painter);
          pipelines.add(pipeline);
          painter.show(pane.scene());
          pipeline.render(new FrameContext(pane.width(), pane.height(), pane.rings()));
          screen.begin();
          pipeline.present(
              pane.x(),
              pane.y(),
              pane.width(),
              pane.height(),
              (w, h) -> {
                overlay.paint(pane.overlay(), w, h);
                HudPainter.paint(text, w, h, pane.hud(), 1.0);
              });
          screen.end();
        }
        screen.begin();
        dividers.paint(width, height, panes);
        screen.end();
      }
      screen.begin();
      Gdx.gl.glViewport(0, 0, width, height);
      MenuScreen menu = game.menu(width, height);
      if (menu != null) {
        MenuPainter.paint(text, width, height, menu, 1.0);
      }
      Pixmap pixels = Pixmap.createFromFrameBuffer(0, 0, width, height);
      screen.end();
      ByteBuffer bytes = pixels.getPixels();
      for (int i = 3; i < bytes.limit(); i += 4) {
        bytes.put(i, (byte) 0xFF);
      }
      write(file, pixels);
    } finally {
      for (RenderPipeline pipeline : pipelines) {
        pipeline.dispose();
      }
      screen.dispose();
      dividers.dispose();
      overlay.dispose();
      text.dispose();
    }
  }

  /** Technical spike S2: what the full chain costs with the largest number of fronts. */
  private void measureFullChain() throws IOException {
    int width = 1920;
    int height = 1080;
    List<Ring> rings = new ArrayList<>();
    for (int i = 0; i < FrameContext.MAX_RINGS; i++) {
      rings.add(new Ring(width * (i + 1) / 9f, height / 2f, 120f + 40f * i, 24f, 16f));
    }
    FrameContext context = new FrameContext(width, height, rings);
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
              "renderer=%s%nwidth=%d%nheight=%d%nrings=%d%nframes=%d%nmeanFrameMillis=%.3f%n",
              Gdx.gl.glGetString(GL20.GL_RENDERER),
              width,
              height,
              rings.size(),
              TIMED_FRAMES,
              meanMillis);
      Files.writeString(outputDir.resolve("timing.properties"), report);
    } finally {
      pipeline.dispose();
    }
  }
}
