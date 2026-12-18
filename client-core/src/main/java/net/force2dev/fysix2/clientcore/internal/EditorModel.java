package net.force2dev.fysix2.clientcore.internal;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.EditorSession.Button;
import net.force2dev.fysix2.clientcore.api.EditorSession.Command;
import net.force2dev.fysix2.clientcore.api.EditorSession.Heading;
import net.force2dev.fysix2.clientcore.api.EditorSession.ListRow;
import net.force2dev.fysix2.clientcore.api.EditorSession.Tool;
import net.force2dev.fysix2.clientcore.api.HomeFiles;
import net.force2dev.fysix2.clientcore.api.LabSession;
import net.force2dev.fysix2.editorcore.api.BodyPlace;
import net.force2dev.fysix2.editorcore.api.CursorReading;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.LevelCheck;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.LevelObject;
import net.force2dev.fysix2.editorcore.api.ListedObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.ObjectList;
import net.force2dev.fysix2.editorcore.api.PhysicsAids;
import net.force2dev.fysix2.editorcore.api.Problem;
import net.force2dev.fysix2.editorcore.api.Schema;
import net.force2dev.fysix2.editorcore.api.Snapping;
import net.force2dev.fysix2.editorcore.api.Symmetry;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WaveDef;

/**
 * The editor's window as logic (docs/adr/0058): the level being edited, the chosen objects, the
 * tool in hand, the view of the canvas, what the panels show, and what the buttons and keys do.
 * Every change of the level goes through the document's edits, so every change can be undone
 * (FX_R11.05). The mouse is {@link EditorPointer}'s, the picture {@link EditorCanvas}'s.
 */
public final class EditorModel {

  /** The grid corners and places are fastened to, in e (FX_R11.03). */
  static final double GRID = 50;

  /** The step of angle a wall's sides and a turn are fastened to. */
  static final double ANGLE_STEP = Math.toRadians(15);

  /** How far, in pixels, the mouse may be from an object or a corner and still hit it. */
  static final double HIT = 8;

  /** How much one click of the mouse wheel or one press of a zoom key zooms. */
  static final double ZOOM_STEP = 1.25;

  /** The share of the canvas a fitted level fills. */
  static final double FIT = 0.9;

  /** The share of the view one press of an arrow key moves it. */
  static final double PAN = 0.1;

  /** How far a copy lies from its original, in e, right and down. */
  static final double COPY_OFFSET = 100;

  /** How far ahead a probe's path is drawn, in seconds (FX_R11.09). */
  static final double PROBE_SECONDS = 20;

  /** How many points of a probe's path are drawn. */
  static final int PROBE_POINTS = 400;

  /** How long before and after the cursor a pass is followed, in seconds (FX_R11.25). */
  static final double PASS_SECONDS = 60;

  /** The speed of a pass when the player has given none, in e/s. */
  static final double PASS_SPEED = 300;

  /** The time slider's span when no body goes round, in seconds. */
  static final double TIME_SPAN = 60;

  /** The keys of the tools (FX_R11.17). */
  static final Map<Tool, String> TOOL_KEYS =
      keys(Tool.class, "VREWZYBASGPOKLCIHDX23456789.0UJ1QT,".split(""));

  /** The keys of the commands. */
  static final Map<Command, String> COMMAND_KEYS =
      keys(
          Command.class,
          "Ctrl+N",
          "Ctrl+S",
          "Ctrl+Z",
          "Ctrl+Y",
          "Ctrl+D",
          "Delete",
          "N",
          "M",
          "F",
          "Home",
          "F5",
          "Escape");

  /** The keys of an enum's values, given in the order the enum lists them. */
  private static <E extends Enum<E>> Map<E, String> keys(Class<E> type, String... keys) {
    Map<E, String> map = new EnumMap<>(type);
    E[] values = type.getEnumConstants();
    for (int i = 0; i < values.length; i++) {
      map.put(values[i], keys[i]);
    }
    return Collections.unmodifiableMap(map);
  }

  final GameData data;
  final Texts texts;
  final HomeFiles home;
  final System.Logger logger;
  private final Schema schema;
  LevelDocument document;
  private boolean own;
  final List<ObjectId> selection = new ArrayList<>();
  Tool tool = Tool.SELECT;
  private boolean snap = true;
  boolean field;
  double time;
  private double passSpeed = PASS_SPEED;
  private String query = "";
  String status = "";
  private boolean leave;

  /** Whether the level's changes not saved have been warned of since its latest change. */
  private boolean warned;

  /** The same for the campaign's: a warning of the one never lets the other go. */
  private boolean campaignWarned;

  /** The same for the ship class's (FX_R11.20). */
  private boolean shipWarned;

  /** Whether an own ship class was saved since last asked (FX_R11.20). */
  private boolean savedShip;

  /** The class a test play asked for with the ship tool in hand flies; null for the fighter. */
  private ShipDef testShip;

  private boolean savedOwn;
  private Point testFrom;

  /**
   * The group the group tool composes (FX_R11.22): a group of the level's computer ships, or the
   * name a new group will have once a ship is put in it.
   */
  String group = "";

  /** The name the block tool saves the chosen objects under (FX_R11.13). */
  String blockName;

  /** The file of the building block in hand, among the player's own; null when none is. */
  String blockInHand;

  /** The building blocks among the player's files, as last read (BlockRows.read). */
  List<net.force2dev.fysix2.format.api.BlockDef> blocks = List.of();

  /** The file of each of {@link #blocks}. */
  List<String> blockPaths = List.of();

  /**
   * The part of the mission the mission tool's panel shows (FX_R11.11): empty for the mission
   * itself, {@code "goals.N"}, {@code "events.N"}, or the texts and names.
   */
  String missionPart = "";

  /** The field a click of the mission tool fills in, by its path; empty for the part's first. */
  String missionPick = "";

  /**
   * The level of difficulty a test play of the mission is played at, which its conditions ask for
   * and its computer ships fly at (docs/adr/0071).
   */
  String testDifficulty = MissionDef.MEDIUM;

  /** The latest checkpoint a test play saved, to start a test play from (FX_R11.28). */
  GameMatch.Checkpoint checkpoint;

  /** Whether the test play asked for starts from {@link #checkpoint}. */
  private boolean fromCheckpoint;

  /** The view: the world point in the middle of the canvas, and pixels per e. */
  double cameraX;

  double cameraY;
  double zoom = 1;
  int width = 1280;
  int height = 720;
  private boolean fitted;

  /** Where the mouse is on the canvas, in pixels; negative when it is not on it. */
  float cursorX = -1;

  float cursorY = -1;

  /** The probe body let go: where, and with what velocity; null before one is. */
  Point probeFrom;

  Point probeVelocity;

  final EditorPointer pointer = new EditorPointer(this);

  /** The campaign tool, with the campaign it puts together (FX_R11.19, docs/adr/0074). */
  final CampaignTool campaigns = new CampaignTool(this);

  /** The ship tool, with the ship class it builds (FX_R11.20, docs/adr/0118). */
  final ShipTool ships = new ShipTool(this);

  private LevelDef aidsLevel;
  private PhysicsAids aids;
  private String aidsProblem = "";
  private LevelDef checkedLevel;
  private List<Problem> checked = List.of();

  /**
   * Opens the editor on a new level.
   *
   * @param data the game's files
   * @param texts the interface's words in the language in force
   * @param home the player's own files, where own levels are saved
   * @param logger where a level that cannot be opened for a reason other than its form is logged
   */
  public EditorModel(GameData data, Texts texts, HomeFiles home, System.Logger logger) {
    this.data = data;
    this.texts = texts;
    this.blockName = texts.get("editor.blockBase");
    this.home = home;
    this.logger = logger;
    this.schema = Schema.of(data.editorDefaults);
    this.document = LevelDocument.create(data.editorDefaults);
  }

  // ---- What the window shows

  /**
   * The editor's title.
   *
   * @return the level's file, or that it is new, and whether it has changes not saved
   */
  public String title() {
    if (tool == Tool.CAMPAIGN && campaigns.inHand()) {
      // The campaign is what is being built: the title names it, not the level behind it.
      return campaigns.windowTitle();
    }
    if (tool == Tool.SHIP && ships.inHand()) {
      // The ship class is what is being built: the title names it (FX_R11.20).
      return ships.windowTitle();
    }
    String name = document.fileName() == null ? texts.get("editor.newLevel") : document.fileName();
    if (document.missionFileName() != null) {
      // A mission opened or saved: its file beside its level's.
      name = name + ", " + document.missionFileName();
    }
    return texts.format(document.modified() ? "editor.titleModified" : "editor.title", name);
  }

  /** The file last asked to be opened, as {@link #levels()} names it; empty before any. */
  private String asked = "";

  /**
   * The file last asked to be opened.
   *
   * @return its line of {@link #levels()}; empty before any is asked for
   */
  public String askedFor() {
    return asked;
  }

  /**
   * What the editor last has to say.
   *
   * @return the line
   */
  public String status() {
    return status;
  }

  /**
   * The keys of the editor.
   *
   * @return the help line
   */
  public String help() {
    return texts.get("editor.help");
  }

  /**
   * A heading of a panel.
   *
   * @param heading which
   * @return its words
   */
  public String heading(Heading heading) {
    return switch (heading) {
      case OPEN -> texts.get("editor.open");
      case SAVE_AS_OWN -> texts.get("editor.saveAsOwn");
      case OBJECTS -> texts.get("editor.objects");
      case SEARCH -> texts.get("editor.search");
      case PROBLEMS -> texts.get("editor.problems");
      case READING -> texts.get("editor.reading");
      case PASS_SPEED -> texts.get("editor.passSpeed");
      case TIME -> texts.get("editor.time");
    };
  }

  /**
   * The command buttons.
   *
   * @return in the order of {@link Command}
   */
  public List<Button> buttons() {
    boolean chosen = !selection.isEmpty();
    // With the campaign tool in hand, Undo and Redo are the campaign's (docs/adr/0074).
    // With the ship tool in hand, the ship class's (docs/adr/0118).
    boolean canUndo =
        tool == Tool.CAMPAIGN
            ? campaigns.canUndo()
            : tool == Tool.SHIP ? ships.canUndo() : document.canUndo();
    boolean canRedo =
        tool == Tool.CAMPAIGN
            ? campaigns.canRedo()
            : tool == Tool.SHIP ? ships.canRedo() : document.canRedo();
    List<Button> buttons = new ArrayList<>();
    for (Command command : Command.values()) {
      String key = COMMAND_KEYS.get(command);
      buttons.add(
          switch (command) {
            case NEW -> new Button(texts.get("editor.new"), key, false, true);
            case SAVE -> new Button(texts.get("editor.save"), key, false, own);
            case UNDO -> new Button(texts.get("editor.undo"), key, false, canUndo);
            case REDO -> new Button(texts.get("editor.redo"), key, false, canRedo);
            case COPY -> new Button(texts.get("editor.copy"), key, false, chosen);
            case DELETE -> new Button(texts.get("editor.delete"), key, false, chosen);
            case SNAP -> new Button(texts.get("editor.snap"), key, snap, true);
            case MIRROR ->
                new Button(
                    texts.format("editor.mirror", symmetryWord(document.symmetry())),
                    key,
                    document.symmetry() != Symmetry.NONE,
                    true);
            case FIELD -> new Button(texts.get("editor.field"), key, field, true);
            case FIT -> new Button(texts.get("editor.fit"), key, false, true);
            case TEST_PLAY -> new Button(texts.get("editor.testPlay"), key, false, true);
            case LEAVE -> new Button(texts.get("editor.leave"), key, false, true);
          });
    }
    return buttons;
  }

  /**
   * The tool buttons.
   *
   * @return in the order of {@link Tool}
   */
  public List<Button> tools() {
    List<Button> buttons = new ArrayList<>();
    for (Tool each : Tool.values()) {
      buttons.add(new Button(toolWord(each), TOOL_KEYS.get(each), each == tool, true));
    }
    return buttons;
  }

  private String toolWord(Tool each) {
    return switch (each) {
      case SELECT -> texts.get("tool.select");
      case ROTATE -> texts.get("tool.rotate");
      case SCALE -> texts.get("tool.scale");
      case WALL -> texts.get("tool.wall");
      case ZONE -> texts.get("tool.zone");
      case PATH -> texts.get("tool.path");
      case BODY -> texts.get("tool.body");
      case FREE_BODY -> texts.get("tool.freeBody");
      case SPAWN -> texts.get("tool.spawn");
      case GRAVITY_POINT -> texts.get("tool.gravityPoint");
      case PAD -> texts.get("tool.pad");
      case GATE -> texts.get("tool.gate");
      case TURRET -> texts.get("tool.turret");
      case PICKUP -> texts.get("tool.pickup");
      case CONTAINER -> texts.get("tool.container");
      case MINE -> texts.get("tool.mine");
      case ENEMY -> texts.get("tool.enemy");
      case DOOR -> texts.get("tool.door");
      case CARGO -> texts.get("tool.cargo");
      case FLAG -> texts.get("tool.flag");
      case BALL -> texts.get("tool.ball");
      case CRYSTAL -> texts.get("tool.crystal");
      case BASE -> texts.get("tool.base");
      case HOLD_ZONE -> texts.get("tool.holdZone");
      case MOTHER_SHIP -> texts.get("tool.motherShip");
      case DECOR_BACK -> texts.get("tool.decorBack");
      case DECOR_FRONT -> texts.get("tool.decorFront");
      case WORMHOLE -> texts.get("tool.wormhole");
      case BLOCK -> texts.get("tool.block");
      case GROUP -> texts.get("tool.group");
      case MISSION -> texts.get("tool.mission");
      case CAMPAIGN -> texts.get("tool.campaign");
      case PROBE -> texts.get("tool.probe");
      case TEST -> texts.get("tool.test");
      case SHIP -> texts.get("tool.ship");
    };
  }

  String symmetryWord(Symmetry symmetry) {
    return switch (symmetry) {
      case NONE -> texts.get("symmetry.none");
      case LEFT_RIGHT -> texts.get("symmetry.leftRight");
      case TOP_BOTTOM -> texts.get("symmetry.topBottom");
      case HALF_TURN -> texts.get("symmetry.halfTurn");
      case QUARTERS -> texts.get("symmetry.quarters");
    };
  }

  /** The radius a turret is made with, so that the canvas draws it at its size in play. */
  double turretRadius() {
    return data.tuning.value("turret.radius");
  }

  String kindWord(ObjectKind kind) {
    return switch (kind) {
      case WALL -> texts.get("kind.wall");
      case BODY -> texts.get("kind.body");
      case FREE_BODY -> texts.get("kind.freeBody");
      case SPAWN -> texts.get("kind.spawn");
      case GRAVITY_POINT -> texts.get("kind.gravityPoint");
      case PAD -> texts.get("kind.pad");
      case ZONE -> texts.get("kind.zone");
      case GATE -> texts.get("kind.gate");
      case TURRET -> texts.get("kind.turret");
      case PICKUP -> texts.get("kind.pickup");
      case CONTAINER -> texts.get("kind.container");
      case MINE -> texts.get("kind.mine");
      case ENEMY -> texts.get("kind.enemy");
      case PATH -> texts.get("kind.path");
      case DOOR -> texts.get("kind.door");
      case CARGO -> texts.get("kind.cargo");
      case FLAG -> texts.get("kind.flag");
      case BALL -> texts.get("kind.ball");
      case CRYSTAL -> texts.get("kind.crystal");
      case BASE -> texts.get("kind.base");
      case HOLD_ZONE -> texts.get("kind.holdZone");
      case MOTHER_SHIP -> texts.get("kind.motherShip");
      case DECOR -> texts.get("kind.decor");
      case WORMHOLE -> texts.get("kind.wormhole");
    };
  }

  // ---- Buttons and keys

  /**
   * Does what a button does.
   *
   * @param command the command
   */
  public void command(Command command) {
    switch (command) {
      case NEW -> {
        if (mayDiscard()) {
          document = LevelDocument.create(data.editorDefaults);
          own = false;
          opened();
        }
      }
      case SAVE -> save();
      case UNDO -> {
        if (tool == Tool.CAMPAIGN) {
          campaigns.undo();
        } else if (tool == Tool.SHIP) {
          ships.undo();
        } else if (document.canUndo()) {
          document.undo();
          afterChange();
        } else {
          status = texts.get("editor.nothingToUndo");
        }
      }
      case REDO -> {
        if (tool == Tool.CAMPAIGN) {
          campaigns.redo();
        } else if (tool == Tool.SHIP) {
          ships.redo();
        } else if (document.canRedo()) {
          document.redo();
          afterChange();
        } else {
          status = texts.get("editor.nothingToRedo");
        }
      }
      case COPY -> copy();
      case DELETE -> {
        if (selection.isEmpty()) {
          status = texts.get("editor.nothingChosen");
        } else {
          List<String> names = new ArrayList<>();
          for (ObjectId id : selection) {
            names.add(ObjectList.locate(document, id).name());
          }
          if (apply(new Edit.Delete(List.copyOf(selection)))) {
            selection.clear();
            warnMissionNames(names);
          }
        }
      }
      case SNAP -> {
        snap = !snap;
        status = texts.get(snap ? "editor.snapOn" : "editor.snapOff");
      }
      case MIRROR -> {
        List<Symmetry> all = List.of(Symmetry.values());
        Symmetry next = all.get((all.indexOf(document.symmetry()) + 1) % all.size());
        document.setSymmetry(next);
        status = texts.format("editor.mirror", symmetryWord(next));
      }
      case FIELD -> field = !field;
      case FIT -> fit();
      case TEST_PLAY -> {
        testShip = null;
        if (tool == Tool.SHIP) {
          // The class in hand flies the test play, unless the format refuses it (FX_R11.20).
          List<String> refused = ships.problems();
          if (!refused.isEmpty()) {
            status = texts.format("editor.shipTestRefused", String.join("; ", refused));
            return;
          }
          testShip = ships.ship();
        }
        List<Point> starts = new ArrayList<>();
        document.level().spawns().forEach(s -> starts.add(new Point(s.x(), s.y())));
        testFrom = starts.isEmpty() ? new Point(cameraX, cameraY) : starts.get(0);
      }
      case LEAVE -> {
        if (mayDiscard(true, true, true)) {
          leave = true;
        }
      }
    }
  }

  /**
   * Takes a tool in hand; a wall being drawn is let go.
   *
   * @param next the tool
   */
  public void tool(Tool next) {
    pointer.cancel();
    tool = next;
    status = "";
    if (next == Tool.CAMPAIGN) {
      // The missions a campaign can name are looked for each time the tool is taken.
      campaigns.lookForMissions();
    }
    if (next == Tool.SHIP) {
      // A class to build is in hand from the first time the tool is taken (FX_R11.20).
      ships.taken();
    }
    if (next == Tool.BLOCK) {
      // The blocks are read when the tool is taken, not each time the panel is shown.
      BlockRows.read(this);
    }
    if (next == Tool.GROUP) {
      // The group of a chosen ship in one; else the group last in hand; else the level's first,
      // or a new one.
      String chosen = "";
      for (ObjectId id : selection) {
        if (chosen.isEmpty() && document.object(id).def() instanceof EnemyDef enemy) {
          chosen = enemy.group();
        }
      }
      List<String> groups = groups(document.level());
      group =
          !chosen.isEmpty()
              ? chosen
              : !group.isEmpty() ? group : groups.isEmpty() ? newGroup() : groups.get(0);
    }
  }

  /**
   * A key pressed while the editor has the keyboard (FX_R11.17).
   *
   * @param key the key's name, as libGDX names it
   * @param control whether Ctrl or Cmd is held
   * @param shift whether Shift is held
   * @return whether the key did something
   */
  public boolean key(String key, boolean control, boolean shift) {
    if (control) {
      Command command =
          switch (key) {
            case "Z" -> shift ? Command.REDO : Command.UNDO;
            case "Y" -> Command.REDO;
            case "N" -> Command.NEW;
            case "S" -> Command.SAVE;
            case "D" -> Command.COPY;
            default -> null;
          };
      if (command != null) {
        command(command);
      }
      return command != null;
    }
    for (Map.Entry<Tool, String> toolKey : TOOL_KEYS.entrySet()) {
      if (toolKey.getValue().equals(key)) {
        tool(toolKey.getKey());
        return true;
      }
    }
    switch (key) {
      case "Escape" -> {
        if (!pointer.cancel()) {
          if (tool != Tool.SELECT) {
            tool(Tool.SELECT);
          } else if (!selection.isEmpty()) {
            selection.clear();
          } else {
            command(Command.LEAVE);
          }
        }
      }
      case "Enter" -> pointer.finishPolygon();
      case "Delete", "Forward Delete" -> {
        if (!pointer.removeLastCorner()) {
          command(Command.DELETE);
        }
      }
      case "N" -> command(Command.SNAP);
      case "M" -> command(Command.MIRROR);
      case "F" -> command(Command.FIELD);
      case "Home" -> command(Command.FIT);
      case "F5" -> command(Command.TEST_PLAY);
      case "Left" -> cameraX -= PAN * width / zoom;
      case "Right" -> cameraX += PAN * width / zoom;
      case "Up" -> cameraY += PAN * height / zoom;
      case "Down" -> cameraY -= PAN * height / zoom;
      case "Plus", "=" -> zoomAbout(width / 2f, height / 2f, ZOOM_STEP);
      case "Minus", "-" -> zoomAbout(width / 2f, height / 2f, 1 / ZOOM_STEP);
      default -> {
        return false;
      }
    }
    return true;
  }

  // ---- The mouse, through the pointer

  /**
   * A button pressed on the canvas.
   *
   * @param x pixels from the left
   * @param y pixels from the bottom
   * @param button 0 main, 1 other, 2 middle
   * @param shift whether Shift is held
   */
  public void pointerDown(float x, float y, int button, boolean shift) {
    cursorX = x;
    cursorY = y;
    pointer.down(x, y, button, shift);
  }

  /**
   * The mouse moved with a button held.
   *
   * @param x pixels from the left
   * @param y pixels from the bottom
   */
  public void pointerDragged(float x, float y) {
    cursorX = x;
    cursorY = y;
    pointer.dragged(x, y);
  }

  /**
   * A button let go.
   *
   * @param x pixels from the left
   * @param y pixels from the bottom
   * @param button the button
   */
  public void pointerUp(float x, float y, int button) {
    pointer.up(x, y, button);
  }

  /**
   * The mouse moved with no button held.
   *
   * @param x pixels from the left
   * @param y pixels from the bottom
   */
  public void pointerMoved(float x, float y) {
    cursorX = x;
    cursorY = y;
  }

  /**
   * The wheel turned: zooms about the mouse.
   *
   * @param amount clicks; positive zooms out
   */
  public void scrolled(float amount) {
    float x = cursorX >= 0 ? cursorX : width / 2f;
    float y = cursorY >= 0 ? cursorY : height / 2f;
    zoomAbout(x, y, Math.pow(ZOOM_STEP, -amount));
  }

  void zoomAbout(float x, float y, double factor) {
    double wx = worldX(x);
    double wy = worldY(y);
    zoom *= factor;
    cameraX = wx - (x - width / 2.0) / zoom;
    cameraY = wy - (y - height / 2.0) / zoom;
  }

  double worldX(float x) {
    return cameraX + (x - width / 2.0) / zoom;
  }

  double worldY(float y) {
    return cameraY + (y - height / 2.0) / zoom;
  }

  /** A world point fastened to the grid when fastening is on. */
  Point snapped(double x, double y) {
    Point p = new Point(x, y);
    return snap ? Snapping.toGrid(p, GRID) : p;
  }

  /** A corner of a wall being drawn, fastened to the grid and to angles from the last one. */
  Point snappedCorner(Point last, double x, double y) {
    Point p = snapped(x, y);
    return snap && last != null ? Snapping.toAngle(last, p, ANGLE_STEP) : p;
  }

  boolean snapping() {
    return snap;
  }

  // ---- The picture

  /**
   * The canvas.
   *
   * @param canvasWidth width in pixels
   * @param canvasHeight height in pixels
   * @return what to draw
   */
  public DrawList canvas(int canvasWidth, int canvasHeight) {
    width = Math.max(1, canvasWidth);
    height = Math.max(1, canvasHeight);
    if (!fitted) {
      fit();
    }
    if (tool == Tool.SHIP && ships.inHand()) {
      // The ship class being built, large, in place of the level (FX_R11.20).
      return ships.draw(width, height);
    }
    return EditorCanvas.draw(this);
  }

  /**
   * The overview map.
   *
   * @param mapWidth width in pixels
   * @param mapHeight height in pixels
   * @return what to draw
   */
  public DrawList overview(int mapWidth, int mapHeight) {
    this.mapHeight = mapHeight;
    return EditorCanvas.overview(this, mapWidth, mapHeight);
  }

  /**
   * The overview map clicked: the view moves to the point of the level drawn there.
   *
   * @param x pixels from the map's left edge
   * @param y pixels from its lower edge
   * @param width the map's width in pixels
   * @param height its height
   */
  public void overviewClicked(float x, float y, int width, int height) {
    Point at = EditorCanvas.fromOverview(document.level(), x, y, width, height);
    cameraX = at.x();
    cameraY = at.y();
  }

  /** Shows the whole level. */
  void fit() {
    LevelDef level = document.level();
    // The level is fitted into the canvas above the overview map's band in the lower left corner,
    // so that nothing of it lies under the map, where a click goes to the map (bildgranskare W5
    // gate, B1).
    double room = Math.max(1, height - mapHeight);
    zoom = FIT * Math.min(width / level.width(), room / level.height());
    cameraX = level.width() / 2;
    cameraY = level.height() / 2 - mapHeight / 2.0 / zoom;
    fitted = true;
  }

  /** The overview map's height in pixels, as last drawn; 0 before it is. */
  private int mapHeight;

  /** Moves the view to an object, zoomed so that it fills about a third of the canvas. */
  private void show(ObjectId id) {
    ListedObject listed = ObjectList.locate(document, id);
    cameraX = listed.x();
    cameraY = listed.y();
    double size = Math.max(listed.width(), listed.height());
    if (size > 0) {
      zoom = Math.min(width, height) / 3.0 / size;
    }
    fitted = true;
  }

  // ---- The property panel

  /**
   * The heading of the property panel.
   *
   * @return what it shows the properties of
   */
  public String propertiesTitle() {
    if (tool == Tool.CAMPAIGN) {
      return campaigns.title();
    }
    if (tool == Tool.SHIP) {
      return ships.title();
    }
    if (tool == Tool.MISSION) {
      return texts.format(
          "editor.missionTitle",
          document.mission() == null ? texts.get("editor.missionNone") : document.mission().name());
    }
    if (tool == Tool.GROUP) {
      return texts.format("editor.groupTitle", group);
    }
    if (tool == Tool.BLOCK) {
      return texts.format("editor.blockTitle", selection.size());
    }
    if (selection.size() > 1) {
      return texts.format("editor.chosenMany", selection.size());
    }
    if (selection.size() == 1) {
      ListedObject listed = ObjectList.locate(document, selection.get(0));
      return texts.format(
          "editor.propertiesOf",
          texts.format("editor.objectLine", listed.name(), kindWord(selection.get(0).kind())));
    }
    return texts.format("editor.propertiesOf", texts.get("editor.theLevel"));
  }

  /**
   * The rows of the property panel.
   *
   * @return the chosen object's fields, the level's when nothing is chosen, none for several
   */
  public List<EditorSession.PropertyRow> properties() {
    List<EditorSession.PropertyRow> shown = new ArrayList<>();
    for (PropertyRows.Row row : rows()) {
      shown.add(row.shown());
    }
    return shown;
  }

  private List<PropertyRows.Row> rows() {
    LevelDef level = document.level();
    if (tool == Tool.GROUP) {
      return GroupRows.of(this);
    }
    if (tool == Tool.BLOCK) {
      return BlockRows.of(this);
    }
    if (tool == Tool.MISSION) {
      return MissionRows.of(this);
    }
    if (tool == Tool.CAMPAIGN) {
      return campaigns.rows();
    }
    if (tool == Tool.SHIP) {
      return ships.rows();
    }
    PropertyRows maker = new PropertyRows(schema, texts, names());
    if (selection.isEmpty()) {
      List<PropertyRows.Row> rows = new ArrayList<>(maker.of(level));
      if (!level.modes().contains(LevelDef.MODE_WAVES) && level.waves().isEmpty()) {
        // Waves are for the mode Waves; a level not made for it is not offered them.
        rows.removeIf(row -> row.shown().path().equals(WAVES));
      }
      return rows;
    }
    if (selection.size() == 1) {
      return maker.of(document.object(selection.get(0)).def());
    }
    return List.of();
  }

  /** The level's list of waves, and the row of how many there are. */
  static final String WAVES = "waves";

  /**
   * What the fields that name something can name: the level's objects of each kind but the one
   * chosen, its groups, and the classes the game's computer ships fly.
   */
  private PropertyRows.Names names() {
    ObjectId self = selection.size() == 1 ? selection.get(0) : null;
    Map<ObjectKind, List<String>> objects = new EnumMap<>(ObjectKind.class);
    for (ListedObject listed : ObjectList.search(document, "")) {
      if (listed.id().kind().named() && !listed.id().equals(self)) {
        objects.computeIfAbsent(listed.id().kind(), k -> new ArrayList<>()).add(listed.name());
      }
    }
    List<String> ships = new ArrayList<>();
    List<String> motherClasses = new ArrayList<>();
    data.enemyShips.forEach(ship -> (ship.mother() == null ? ships : motherClasses).add(ship.id()));
    return new PropertyRows.Names(objects, groups(document.level()), ships, motherClasses);
  }

  /**
   * The groups of a level's computer ships (FX_R11.22): the names its ships carry, in the order
   * they first come, then any a wave sends that no ship carries.
   *
   * @param level the level
   * @return the names
   */
  static List<String> groups(LevelDef level) {
    List<String> groups = new ArrayList<>();
    for (EnemyDef enemy : level.enemies()) {
      if (!enemy.group().isEmpty() && !groups.contains(enemy.group())) {
        groups.add(enemy.group());
      }
    }
    for (WaveDef wave : level.waves()) {
      for (String name : wave.groups()) {
        if (!groups.contains(name)) {
          groups.add(name);
        }
      }
    }
    return groups;
  }

  /** A name for a new group that no group of the level has. */
  String newGroup() {
    List<String> taken = groups(document.level());
    String base = texts.get("editor.groupBase");
    int n = 1;
    while (taken.contains(base + "-" + n) || (base + "-" + n).equals(group)) {
      n++;
    }
    return base + "-" + n;
  }

  private PropertyRows.Row row(String path) {
    for (PropertyRows.Row row : rows()) {
      if (row.shown().path().equals(path)) {
        return row;
      }
    }
    throw new IllegalArgumentException("the panel has no row " + path);
  }

  /**
   * Sets a number or a text typed in the panel.
   *
   * @param path the row's path
   * @param text what was typed
   */
  public void enter(String path, String text) {
    PropertyRows.Row row = row(path);
    if (tool == Tool.GROUP) {
      GroupRows.enter(this, path, text);
      return;
    }
    if (tool == Tool.BLOCK) {
      BlockRows.enter(this, path, text);
      return;
    }
    if (tool == Tool.MISSION) {
      MissionRows.enter(this, row, text);
      return;
    }
    if (tool == Tool.CAMPAIGN) {
      campaigns.enter(row, text);
      return;
    }
    if (tool == Tool.SHIP) {
      ships.enter(row, text);
      return;
    }
    if (path.equals(WAVES)) {
      waves(row, text);
      return;
    }
    if (row.shown().kind() == EditorSession.Kind.NUMBER) {
      Double number = PropertyRows.parse(text);
      if (number == null) {
        status = texts.format("editor.notANumber", row.shown().label(), text);
        return;
      }
      set(path, number);
    } else if (row.shown().kind() == EditorSession.Kind.TEXT) {
      set(path, text);
    } else {
      throw new IllegalArgumentException("the row " + path + " is chosen, not typed");
    }
  }

  /**
   * Chooses in the panel.
   *
   * @param path the row's path
   * @param index the choice; for yes or no, 1 is yes
   */
  public void choose(String path, int index) {
    PropertyRows.Row row = row(path);
    if (tool == Tool.MISSION) {
      MissionRows.choose(this, row, index);
      return;
    }
    if (tool == Tool.CAMPAIGN) {
      campaigns.choose(row, index);
      return;
    }
    if (tool == Tool.SHIP) {
      ships.choose(row, index);
      return;
    }
    Object value = row.values().get(index);
    if (tool == Tool.GROUP) {
      GroupRows.choose(this, path, value);
      return;
    }
    if (tool == Tool.BLOCK) {
      BlockRows.choose(this, path, value);
      return;
    }
    Matcher waveGroups = WAVE_GROUPS.matcher(path);
    if (waveGroups.matches()) {
      // A wave's groups keep their order: a group turned on is sent last, one turned off goes.
      int wave = Integer.parseInt(waveGroups.group(1));
      List<String> sent = new ArrayList<>(document.level().waves().get(wave).groups());
      if (sent.contains((String) value)) {
        sent.removeIf(value::equals);
      } else {
        sent.add((String) value);
      }
      set(path, sent);
      return;
    }
    if (row.shown().kind() == EditorSession.Kind.CHOICES) {
      List<Object> chosen = new ArrayList<>();
      for (int i = 0; i < row.values().size(); i++) {
        boolean on = row.shown().chosen().get(i);
        if (i == index ? !on : on) {
          chosen.add(row.values().get(i));
        }
      }
      value = chosen;
    } else if (row.shown().kind() == EditorSession.Kind.FLAG && path.equals("orbit")) {
      // An orbit set going circles a point beside the body, as the defaults' orbit does.
      value = (boolean) value ? orbitHere() : null;
    } else if (row.shown().kind() == EditorSession.Kind.FLAG && path.equals("star")) {
      // A body made a star gets the defaults' heat and reach (FX_R07.03.02).
      value = (boolean) value ? data.editorDefaults.star() : null;
    } else if (row.shown().kind() == EditorSession.Kind.FLAG && path.equals("atmosphere")) {
      // A body given air gets the defaults' shell (FX_R04.30, docs/adr/0086).
      value = (boolean) value ? data.editorDefaults.atmosphere() : null;
    }
    set(path, value);
  }

  /** The path of a wave's groups in the panel, such as {@code "waves.2.groups"}. */
  private static final Pattern WAVE_GROUPS = Pattern.compile("waves\\.(\\d+)\\.groups");

  /**
   * Sets how many waves the level has (FX_R11.22): fewer drops the last ones; more adds copies of
   * the last, or a first that sends every group of the level after no pause.
   */
  private void waves(PropertyRows.Row row, String text) {
    Double number = PropertyRows.parse(text);
    if (number == null || number < 0 || number != Math.rint(number)) {
      status = texts.format("editor.notANumber", row.shown().label(), text);
      return;
    }
    LevelDef level = document.level();
    List<WaveDef> waves = new ArrayList<>(level.waves());
    int wanted = (int) Math.min(number, waves.size() + MOST_NEW_WAVES);
    while (waves.size() > wanted) {
      waves.remove(waves.size() - 1);
    }
    while (waves.size() < wanted) {
      if (waves.isEmpty() && groups(level).isEmpty()) {
        status = texts.get("editor.noGroups");
        return;
      }
      waves.add(waves.isEmpty() ? new WaveDef(groups(level), 0) : waves.get(waves.size() - 1));
    }
    apply(new Edit.SetLevelField(WAVES, waves));
  }

  /** How many waves one number typed adds at most, so that a slip of the keys adds no thousands. */
  private static final int MOST_NEW_WAVES = 20;

  private OrbitDef orbitHere() {
    OrbitDef orbit = data.editorDefaults.orbit();
    ListedObject listed = ObjectList.locate(document, selection.get(0));
    // What is saved is reckoned with StrictMath, the same on every platform (docs/adr/0058).
    double phase = StrictMath.toRadians(orbit.phaseDegrees());
    return new OrbitDef(
        null,
        Snapping.tidy(listed.x() - orbit.radius() * StrictMath.cos(phase)),
        Snapping.tidy(listed.y() - orbit.radius() * StrictMath.sin(phase)),
        orbit.radius(),
        orbit.periodSeconds(),
        orbit.phaseDegrees());
  }

  private void set(String path, Object value) {
    if (selection.isEmpty()) {
      apply(new Edit.SetLevelField(path, value));
    } else {
      apply(new Edit.SetField(selection.get(0), path, value));
    }
  }

  /**
   * Carries out an edit as one step; a refused one is told in the status line.
   *
   * @param edit the edit
   * @return whether it was carried out
   */
  boolean apply(Edit edit) {
    return apply(List.of(edit));
  }

  /**
   * Carries out edits as one step; when one is refused, none is, and the status says why.
   *
   * @param edits the edits
   * @return whether they were carried out
   */
  boolean apply(List<Edit> edits) {
    try {
      document.apply(edits);
      afterChange();
      return true;
    } catch (IllegalArgumentException e) {
      status = failed("editor.refused", e);
      return false;
    }
  }

  /**
   * Passes an error on to the player, who reads it in the status line or the readings: why an edit
   * was refused, a file could not be opened or saved, or gravity cannot be shown (FX_R18.10).
   *
   * @param key the text that says what could not be done
   * @param e what went wrong
   * @return the line
   */
  String failed(String key, RuntimeException e) {
    return texts.format(key, e.getMessage());
  }

  /**
   * Passes an error on to the player as words for a line that says more around it.
   *
   * @param e what went wrong
   * @return its words
   */
  private static String failed(RuntimeException e) {
    return e.getMessage();
  }

  /** After a change: what is chosen and no longer there is let go. */
  private void afterChange() {
    status = "";
    warned = false;
    List<ObjectId> gone = new ArrayList<>();
    for (ObjectId id : selection) {
      boolean there = false;
      for (LevelObject object : document.objects()) {
        there |= object.id().equals(id);
      }
      if (!there) {
        gone.add(id);
      }
    }
    selection.removeAll(gone);
  }

  private void copy() {
    if (selection.isEmpty()) {
      status = texts.get("editor.nothingChosen");
      return;
    }
    List<ObjectId> before = new ArrayList<>();
    document.objects().forEach(object -> before.add(object.id()));
    if (apply(new Edit.Copy(List.copyOf(selection), COPY_OFFSET, -COPY_OFFSET))) {
      selection.clear();
      for (LevelObject object : document.objects()) {
        if (!before.contains(object.id())) {
          selection.add(object.id());
        }
      }
    }
  }

  // ---- Files

  /**
   * The levels that can be opened: the shipped ones, the flight lab's among them, then the player's
   * own.
   *
   * @return their names
   */
  public List<String> levels() {
    List<String> names = new ArrayList<>(shipped());
    for (String path : ownLevels()) {
      names.add(texts.format("editor.ownFile", path));
    }
    // The missions, each opened with its level (docs/adr/0071).
    for (String path : data.missionPaths) {
      names.add(texts.format("editor.missionFile", path));
    }
    for (String path : ownMissions()) {
      names.add(texts.format("editor.ownMissionFile", path));
    }
    // The campaigns, each opened in the campaign tool (docs/adr/0074).
    names.addAll(campaigns.files());
    return names;
  }

  List<String> ownMissions() {
    List<String> paths = new ArrayList<>();
    for (String name : home.list(GameFlow.OWN_MISSIONS)) {
      if (name.endsWith(".json")) {
        paths.add(GameFlow.OWN_MISSIONS + "/" + name);
      }
    }
    return paths;
  }

  private static List<String> shipped() {
    List<String> paths = new ArrayList<>(GameData.LEVELS);
    paths.add(LabSession.LEVEL_FILE);
    return paths;
  }

  private List<String> ownLevels() {
    List<String> paths = new ArrayList<>();
    for (String name : home.list(GameFlow.OWN_LEVELS)) {
      if (name.endsWith(".json")) {
        paths.add(GameFlow.OWN_LEVELS + "/" + name);
      }
    }
    return paths;
  }

  /**
   * Opens a level of {@link #levels()}; with changes not saved, the first time only warns. A level
   * that cannot be opened, for whatever reason, is named with the reason, and the level open before
   * stays open.
   *
   * @param index its place
   */
  public void open(int index) {
    asked = levels().get(index);
    List<String> shipped = shipped();
    List<String> ownLevels = ownLevels();
    int missions = shipped.size() + ownLevels.size();
    int campaignFiles = missions + data.missionPaths.size() + ownMissions().size();
    if (index >= campaignFiles) {
      // A campaign is no part of the level: the level stays, and the campaign in hand is let go.
      if (mayDiscard(false, true)) {
        campaigns.open(index - campaignFiles);
      }
      return;
    }
    if (!mayDiscard()) {
      return;
    }
    if (index >= missions) {
      openMission(index - missions);
      return;
    }
    boolean isOwn = index >= shipped.size();
    String path = isOwn ? ownLevels.get(index - shipped.size()) : shipped.get(index);
    try {
      byte[] bytes = isOwn ? home.read(path) : data.read.apply(path);
      document = LevelDocument.open(bytes == null ? new byte[0] : bytes, path, data.editorDefaults);
      own = isOwn;
      opened();
      status = texts.format("editor.opened", path);
    } catch (FormatException e) {
      status = failed("editor.cannotOpen", e);
    } catch (RuntimeException e) {
      // Whatever else goes wrong with a file, the editor goes on, naming it, as the game does with
      // an own level it cannot read; the log keeps the cause (FX_R19.05; architecture review W6,
      // round 2, D3).
      logger.log(System.Logger.Level.WARNING, "en bana gick inte att öppna i editorn: " + path, e);
      status =
          texts.format(
              "editor.cannotOpen",
              path
                  + ": "
                  + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
    }
  }

  /**
   * Opens a mission with its level (docs/adr/0071): a shipped one, or one of the player's own,
   * whose level may be one of the player's own too. A mission or level that cannot be opened, for
   * whatever reason, is named with the reason, and what was open before stays open, as for a level
   * (W6's gate, 4493923).
   */
  private void openMission(int index) {
    int shippedMissions = data.missionPaths.size();
    boolean isOwn = index >= shippedMissions;
    String path = isOwn ? ownMissions().get(index - shippedMissions) : data.missionPaths.get(index);
    try {
      byte[] bytes = isOwn ? home.read(path) : data.read.apply(path);
      byte[] file = bytes == null ? new byte[0] : bytes;
      String levelPath = Formats.readMission(new java.io.ByteArrayInputStream(file), path).level();
      byte[] level =
          levelPath.startsWith(GameFlow.OWN_LEVELS + "/")
              ? home.read(levelPath)
              : data.read.apply(levelPath);
      document =
          LevelDocument.open(
              file, path, level == null ? new byte[0] : level, levelPath, data.editorDefaults);
      own = isOwn;
      opened();
      tool = Tool.MISSION;
      status = texts.format("editor.opened", path);
    } catch (FormatException e) {
      status = failed("editor.cannotOpenMission", e);
    } catch (RuntimeException e) {
      logger.log(
          System.Logger.Level.WARNING, "ett uppdrag gick inte att öppna i editorn: " + path, e);
      status =
          texts.format(
              "editor.cannotOpenMission",
              path
                  + ": "
                  + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
    }
  }

  private void opened() {
    selection.clear();
    pointer.cancel();
    tool = Tool.SELECT;
    group = "";
    missionPart = "";
    missionPick = "";
    time = 0;
    probeFrom = null;
    fitted = false;
    warned = false;
    status = "";
    // The latest test play's checkpoint was of what was open before (FX_R11.28).
    forgetCheckpoint();
  }

  /**
   * Lets go of the latest test play's checkpoint: another level or mission is open, or a new one is
   * made, and the checkpoint is not theirs (docs/adr/0071, addendum on the playtest's P13).
   */
  void forgetCheckpoint() {
    checkpoint = null;
    fromCheckpoint = false;
  }

  /** Saves an own level under its name; another level is to be saved as own first. */
  private void save() {
    if (!own) {
      status = texts.get("editor.saveAsFirst");
      return;
    }
    write(document.fileName());
  }

  /**
   * Saves the level as one of the player's own.
   *
   * @param name the name typed
   */
  public void saveAsOwn(String name) {
    String path = ownPath(name);
    if (path == null) {
      status = texts.get("editor.badName");
      return;
    }
    if (document.level().name().equals(data.editorDefaults.newLevel().name())) {
      // A level still called by the new level's name takes the name typed, so that the setup
      // offers it as the player called it (spelprov W5, F3).
      document.apply(new Edit.SetLevelField("name", name.strip()));
    }
    write(path);
  }

  /**
   * The file among the player's own levels a name makes: letters, digits and dashes.
   *
   * @param name the name typed
   * @return the path, or null when the name has no letter or digit
   */
  static String ownPath(String name) {
    String file = ownFile(name);
    return file == null ? null : GameFlow.OWN_LEVELS + "/" + file + ".json";
  }

  /**
   * The file name a name makes, without its folder and ending: letters, digits and dashes.
   *
   * @param name the name typed
   * @return the file name, or null when the name has no letter or digit
   */
  static String ownFile(String name) {
    String file =
        name.strip()
            .toLowerCase(Locale.ROOT)
            .replaceAll("\\s+", "-")
            .replaceAll("[^\\p{L}\\p{N}_-]", "");
    return file.matches(".*[\\p{L}\\p{N}].*") ? file : null;
  }

  /**
   * Writes the level to an own file; only a file written marks the level saved. A mission edited
   * with it is written beside it, among the player's own missions, naming the level's file; one the
   * format refuses is not written, and the status says why (docs/adr/0071).
   */
  private void write(String path) {
    try {
      byte[] bytes = document.file(path);
      String missionPath = null;
      byte[] mission = null;
      String refused = "";
      if (document.mission() != null) {
        missionPath = GameFlow.OWN_MISSIONS + "/" + path.substring(path.lastIndexOf('/') + 1);
        if (!document.mission().level().equals(path)) {
          document.apply(new Edit.SetMissionField("level", path));
        }
        try {
          mission = document.missionFile(missionPath);
        } catch (FormatException e) {
          refused = failed(e);
        }
      }
      if (!home.write(path, bytes)) {
        status = texts.format("editor.cannotWrite", path);
        return;
      }
      if (mission != null && !home.write(missionPath, mission)) {
        document.saved(path);
        status = texts.format("editor.cannotWrite", missionPath);
        return;
      }
      own = true;
      savedOwn = true;
      if (mission != null) {
        document.saved(path, missionPath);
        status = texts.format("editor.missionSaved", path, missionPath);
        return;
      }
      document.saved(path);
      if (document.mission() != null) {
        status = texts.format("editor.missionNotSaved", path, refused);
        return;
      }
      boolean errors = false;
      for (Problem problem : problems(document.level())) {
        errors |= problem.severity() == Problem.Severity.ERROR;
      }
      status = texts.format(errors ? "editor.savedNotOffered" : "editor.saved", path);
    } catch (FormatException e) {
      status = failed("editor.cannotSave", e);
    }
  }

  /** Whether the level being edited may be let go: unchanged, or warned of once already. */
  private boolean mayDiscard() {
    return mayDiscard(true, false, false);
  }

  /**
   * Whether the level or the campaign being edited may be let go, as {@link #mayDiscard(boolean,
   * boolean, boolean)} tells; the ship class is kept.
   *
   * @param level whether the level is let go
   * @param campaign whether the campaign is
   * @return whether to go on
   */
  boolean mayDiscard(boolean level, boolean campaign) {
    return mayDiscard(level, campaign, false);
  }

  /**
   * Whether what is being edited may be let go: unchanged, or warned of once already. The level and
   * the campaign, and the ship class (FX_R11.20), are each asked about only when it is the one let
   * go; leaving the editor lets go all three. Each is warned of by itself: a warning of the level's
   * changes does not let the campaign's go, nor the other way round.
   *
   * @param level whether the level is let go
   * @param campaign whether the campaign is
   * @param ship whether the ship class is
   * @return whether to go on
   */
  boolean mayDiscard(boolean level, boolean campaign, boolean ship) {
    boolean unsavedLevel = level && document.modified() && !warned;
    boolean unsavedCampaign = campaign && campaigns.modified() && !campaignWarned;
    boolean unsavedShip = ship && ships.modified() && !shipWarned;
    if (unsavedLevel || unsavedCampaign || unsavedShip) {
      List<String> said = new ArrayList<>();
      if (unsavedLevel) {
        warned = true;
        said.add(texts.get("editor.unsavedDiscard"));
      }
      if (unsavedCampaign) {
        campaignWarned = true;
        said.add(texts.get("editor.campaignUnsaved"));
      }
      if (unsavedShip) {
        shipWarned = true;
        said.add(texts.get("editor.shipUnsaved"));
      }
      status = String.join(" ", said);
      return false;
    }
    if (level) {
      warned = false;
    }
    if (campaign) {
      campaignWarned = false;
    }
    if (ship) {
      shipWarned = false;
    }
    return true;
  }

  /** After a change of the ship class: nothing left to say, and nothing of it warned of. */
  void shipChanged() {
    status = "";
    shipWarned = false;
  }

  /** After the ship class was written among the player's own files. */
  void shipSaved() {
    savedShip = true;
  }

  /**
   * Whether an own ship class was saved since last asked, so that the game reads the player's
   * classes again (FX_R11.20); asking clears it.
   *
   * @return true once per saving
   */
  public boolean takeSavedShip() {
    boolean saved = savedShip;
    savedShip = false;
    return saved;
  }

  /**
   * The ship class the test play asked for flies: the class being built, when the test play was
   * asked for with the ship tool in hand (FX_R11.20); asking clears it.
   *
   * @return the class, or null for the game's fighter
   */
  public ShipDef takeTestShip() {
    ShipDef ship = testShip;
    testShip = null;
    return ship;
  }

  /** After a change of the campaign: nothing left to say, and nothing of it warned of. */
  void campaignChanged() {
    status = "";
    campaignWarned = false;
  }

  /**
   * Whether the editor is to be left; asking clears it.
   *
   * @return true once per leaving
   */
  public boolean takeLeave() {
    boolean asked = leave;
    leave = false;
    return asked;
  }

  /**
   * Whether an own level was saved since last asked; asking clears it.
   *
   * @return true once per saving
   */
  public boolean takeSavedOwn() {
    boolean saved = savedOwn;
    savedOwn = false;
    return saved;
  }

  /**
   * Where a test play is asked to start; asking clears it.
   *
   * @return the world point, or null when none is asked for
   */
  public Point takeTestPlay() {
    Point from = testFrom;
    testFrom = null;
    return from;
  }

  /**
   * The level to test play: as it is, with its first start point moved to where the play starts.
   *
   * @param from the world point
   * @return the level
   * @throws FormatException when the level's file could not be read back
   */
  public LevelDef testLevel(Point from) {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    Formats.writeLevel(document.level(), bytes);
    LevelDocument copy = LevelDocument.open(bytes.toByteArray(), "test play", data.editorDefaults);
    if (copy.level().spawns().isEmpty()) {
      copy.apply(new Edit.Place(ObjectKind.SPAWN, from.x(), from.y()));
    } else {
      ObjectId first = copy.idOf(ObjectKind.SPAWN, 0);
      copy.apply(
          List.of(
              new Edit.SetField(first, "x", from.x()), new Edit.SetField(first, "y", from.y())));
    }
    return copy.level();
  }

  /** Asks for a test play from a world point: the test tool's click. */
  void testFrom(Point from) {
    testFrom = from;
  }

  /**
   * Asks for a test play from the latest checkpoint a test play saved (FX_R11.28): from where that
   * play started, wound forward to the checkpoint.
   */
  void testFromCheckpoint() {
    if (checkpoint == null) {
      status = texts.get("editor.missionNoCheckpoint");
      return;
    }
    testFrom = checkpoint.from();
    fromCheckpoint = true;
  }

  /**
   * The checkpoint the test play asked for starts from; asking clears it.
   *
   * @return the checkpoint, or null for a test play from the beginning
   */
  GameMatch.Checkpoint takeCheckpointPlay() {
    GameMatch.Checkpoint resume = fromCheckpoint ? checkpoint : null;
    fromCheckpoint = false;
    return resume;
  }

  /**
   * A test play ended: the checkpoint it saved, if any, is the one a test play can start from.
   *
   * @param saved the latest checkpoint it saved, or null for none
   */
  void testEnded(GameMatch.Checkpoint saved) {
    if (saved != null) {
      checkpoint = saved;
    }
  }

  /**
   * The level of difficulty a test play of the mission is played at.
   *
   * @return one of the mission format's levels of difficulty
   */
  public String testDifficulty() {
    return testDifficulty;
  }

  /**
   * Says why a test play could not start.
   *
   * @param problems what the simulation found
   */
  public void testRefused(List<String> problems) {
    status = texts.format("editor.testRefused", String.join("; ", problems));
  }

  // ---- The object list and the problems

  /**
   * Finds objects by name.
   *
   * @param text any part of a name
   */
  public void search(String text) {
    query = text;
  }

  /**
   * The object list.
   *
   * @return the lines
   */
  public List<ListRow> objects() {
    List<ListRow> rows = new ArrayList<>();
    for (ListedObject listed : ObjectList.search(document, query)) {
      rows.add(
          new ListRow(
              texts.format("editor.objectLine", listed.name(), kindWord(listed.id().kind())),
              selection.contains(listed.id())));
    }
    return rows;
  }

  /**
   * Chooses an object of the list and shows it.
   *
   * @param row its line
   */
  public void goTo(int row) {
    List<ListedObject> found = ObjectList.search(document, query);
    if (row < 0 || row >= found.size()) {
      return;
    }
    ObjectId id = found.get(row).id();
    selection.clear();
    selection.add(id);
    show(id);
  }

  /**
   * The check's problems.
   *
   * @return the lines; one saying there are none, when there are none
   */
  public List<ListRow> problems() {
    List<ListRow> rows = new ArrayList<>();
    if (tool == Tool.CAMPAIGN) {
      // With the campaign tool in hand, the campaign's problems first (docs/adr/0074).
      for (Problem problem : campaigns.problems()) {
        rows.add(new ListRow(texts.format("problem.error", problem.message()), false));
      }
    }
    if (tool == Tool.SHIP) {
      // With the ship tool in hand, what the format refuses in the class first (docs/adr/0118).
      for (String problem : ships.problems()) {
        rows.add(new ListRow(texts.format("problem.error", problem), false));
      }
    }
    for (Problem problem : problems(document.level())) {
      String key =
          problem.severity() == Problem.Severity.ERROR ? "problem.error" : "problem.warning";
      ObjectId about =
          problem.kind() == null ? null : document.idOf(problem.kind(), problem.index());
      rows.add(
          new ListRow(
              texts.format(key, problem.message()), about != null && selection.contains(about)));
    }
    if (rows.isEmpty()) {
      rows.add(new ListRow(texts.get("editor.noProblems"), false));
    }
    return rows;
  }

  List<Problem> problems(LevelDef level) {
    MissionDef mission = document.mission();
    if (!level.equals(checkedLevel) || !java.util.Objects.equals(mission, checkedMission)) {
      // With a mission, the check is the level's and the mission's (FX_R10.12, docs/adr/0071).
      checked = LevelCheck.check(level, mission, data.play());
      checkedLevel = level;
      checkedMission = mission;
    }
    return checked;
  }

  private MissionDef checkedMission;

  /**
   * Says at once when the mission names objects just removed from the level (FX_R10.12); the check
   * goes on listing them.
   */
  private void warnMissionNames(List<String> removed) {
    MissionDef mission = document.mission();
    if (mission == null) {
      return;
    }
    List<String> named = new ArrayList<>();
    for (String name : removed) {
      if (name != null && MissionRows.names(mission).contains(name) && !named.contains(name)) {
        named.add(name);
      }
    }
    if (!named.isEmpty()) {
      status = texts.format("editor.missionNamesRemoved", String.join(", ", named));
    }
  }

  /**
   * Chooses the object a problem is about and shows it.
   *
   * @param line its line
   */
  public void showProblem(int line) {
    // A problem of the campaign's is about no object of the level, and its page is in hand.
    // Nor is one of the ship class's.
    int campaignLines =
        tool == Tool.CAMPAIGN
            ? campaigns.problems().size()
            : tool == Tool.SHIP ? ships.problems().size() : 0;
    if (line < campaignLines) {
      return;
    }
    int row = line - campaignLines;
    List<Problem> found = problems(document.level());
    if (row >= 0 && row < found.size() && found.get(row).kind() == null) {
      // A problem of the mission's: the mission tool, with the goal or event it is about.
      String part = MissionRows.partOf(document.mission(), found.get(row).message());
      if (part != null) {
        tool(Tool.MISSION);
        missionPart = part;
        missionPick = "";
      }
      return;
    }
    if (row < 0 || row >= found.size()) {
      return;
    }
    ObjectId id = document.idOf(found.get(row).kind(), found.get(row).index());
    selection.clear();
    selection.add(id);
    show(id);
  }

  // ---- The aids

  /** The physics aids of the level as it is, or null when its gravity cannot be shown. */
  PhysicsAids aids() {
    LevelDef level = document.level();
    if (!level.equals(aidsLevel)) {
      aidsLevel = level;
      try {
        aids = PhysicsAids.of(level, data.tuning, data.fighter);
        aidsProblem = "";
      } catch (IllegalArgumentException e) {
        aids = null;
        aidsProblem = failed("editor.aidsUnavailable", e);
      }
    }
    return aids;
  }

  /**
   * Where a body is at the time shown: from the aids, or its own place when gravity cannot be
   * shown.
   */
  Point bodyAt(int index, BodyDef body) {
    PhysicsAids now = aids();
    if (now != null) {
      BodyPlace place = now.bodies(time).get(index);
      return new Point(place.x(), place.y());
    }
    return new Point(body.x(), body.y());
  }

  /**
   * The readings at the mouse.
   *
   * @return the lines
   */
  public List<String> reading() {
    if (cursorX < 0) {
      return List.of();
    }
    PhysicsAids now = aids();
    if (now == null) {
      return List.of(aidsProblem);
    }
    CursorReading reading =
        now.reading(time, worldX(cursorX), worldY(cursorY), passSpeed, PASS_SECONDS);
    if (reading.around().isEmpty()) {
      return List.of(texts.get("reading.noPull"));
    }
    String speed = Texts.number(passSpeed, 0);
    CursorReading.Pass pass = reading.pass();
    return List.of(
        texts.format("reading.escape", Texts.number(reading.escapeSpeed(), 0)),
        texts.format(
            "reading.circular", Texts.number(reading.circularSpeed(), 0), reading.around()),
        switch (pass.outcome()) {
          case LEAVES -> texts.format("reading.turns", speed, Texts.number(pass.turnDegrees(), 0));
          case BOUND -> texts.format("reading.bound", speed);
          case HITS -> texts.format("reading.hits", speed, pass.body());
        });
  }

  /**
   * The speed of a pass.
   *
   * @return in e/s, as text
   */
  public String passSpeed() {
    return Texts.number(passSpeed, 0);
  }

  /**
   * Sets the speed of a pass.
   *
   * @param text the speed typed
   */
  public void passSpeed(String text) {
    Double number = PropertyRows.parse(text);
    if (number == null || !(number > 0)) {
      status = texts.format("editor.notANumber", texts.get("editor.passSpeed"), text);
      return;
    }
    passSpeed = number;
  }

  /**
   * The game time the bodies are shown at.
   *
   * @return seconds
   */
  public double time() {
    return time;
  }

  /**
   * The time slider's span.
   *
   * @return the longest lap of a body, or a minute
   */
  public double timeSpan() {
    double longest = 0;
    for (BodyDef body : document.level().bodies()) {
      if (body.orbit() != null) {
        longest = Math.max(longest, Math.abs(body.orbit().periodSeconds()));
      }
    }
    return longest > 0 ? longest : TIME_SPAN;
  }

  /**
   * Moves the time slider.
   *
   * @param seconds the game time
   */
  public void time(double seconds) {
    time = Math.max(0, Math.min(timeSpan(), seconds));
  }

  /**
   * The level as it is now.
   *
   * @return the level
   */
  public LevelDef level() {
    return document.level();
  }

  /**
   * The mission edited with the level.
   *
   * @return the mission, or null for none
   */
  public MissionDef mission() {
    return document.mission();
  }
}
