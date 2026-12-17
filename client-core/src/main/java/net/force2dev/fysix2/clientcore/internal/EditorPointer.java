package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.EditorSession.Tool;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.LevelObject;
import net.force2dev.fysix2.editorcore.api.ListedObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.ObjectList;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.DecorDef;
import net.force2dev.fysix2.format.api.PathDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.ZoneDef;

/**
 * What the mouse does on the editor's canvas, by the tool in hand (FX_R11.03, FX_R11.04): choose,
 * move, turn and scale objects, move, add and remove a polygon's corners and a path's points, draw
 * walls, zones and paths point by point (FX_R11.23), place objects, put computer ships in a group
 * and take them out (FX_R11.22), choose objects and places for the mission's forms (FX_R11.11), let
 * go a probe body, and pan the view. A drag is shown while it goes on, and becomes one edit when
 * the button is let go, so that it is one step to undo.
 */
final class EditorPointer {

  /** How far, in pixels, the mouse must move before a press is a drag. */
  static final double DRAG = 4;

  /** What a press of the mouse is doing. */
  enum Drag {
    NONE,
    MOVE,
    CORNER,
    BOX,
    PAN,
    ROTATE,
    SCALE,
    PROBE
  }

  private final EditorModel m;
  Drag drag = Drag.NONE;

  /** Whether a press on the canvas is going on; a release or drag without one is ignored. */
  private boolean pressed;

  float downX;
  float downY;
  float nowX;
  float nowY;
  private boolean moved;
  private boolean additive;
  private int corner = -1;
  private double panX;
  private double panY;
  double pivotX;
  double pivotY;

  /** The corners of the wall or zone, or the points of the path, being drawn, in the world. */
  final List<Point> drawing = new ArrayList<>();

  EditorPointer(EditorModel model) {
    this.m = model;
  }

  void down(float x, float y, int button, boolean shift) {
    pressed = true;
    downX = x;
    downY = y;
    nowX = x;
    nowY = y;
    moved = false;
    additive = shift;
    drag = Drag.NONE;
    if (button == 2) {
      startPan();
      return;
    }
    if (m.tool == Tool.SELECT && button == 1) {
      if (!cornerClick(x, y)) {
        startPan();
      }
      return;
    }
    if (button != 0) {
      startPan();
      return;
    }
    switch (m.tool) {
      case SELECT -> {
        corner = corner(x, y);
        if (corner >= 0) {
          drag = Drag.CORNER;
          return;
        }
        ObjectId hit = hit(x, y);
        if (hit == null) {
          if (!shift) {
            m.selection.clear();
          }
          drag = Drag.BOX;
        } else if (shift) {
          if (!m.selection.remove(hit)) {
            m.selection.add(hit);
          }
        } else {
          if (!m.selection.contains(hit)) {
            m.selection.clear();
            m.selection.add(hit);
          }
          drag = Drag.MOVE;
        }
      }
      case ROTATE, SCALE -> {
        if (m.selection.isEmpty()) {
          m.status = m.texts.get("editor.nothingChosen");
          return;
        }
        Point middle = middle();
        pivotX = middle.x();
        pivotY = middle.y();
        drag = m.tool == Tool.ROTATE ? Drag.ROTATE : Drag.SCALE;
      }
      case PROBE -> {
        m.probeFrom = m.snapped(m.worldX(x), m.worldY(y));
        m.probeVelocity = new Point(0, 0);
        drag = Drag.PROBE;
      }
      default -> {
        // The other tools act when the button is let go.
      }
    }
  }

  private void startPan() {
    drag = Drag.PAN;
    panX = m.cameraX;
    panY = m.cameraY;
  }

  void dragged(float x, float y) {
    if (!pressed) {
      return;
    }
    nowX = x;
    nowY = y;
    moved |= Math.hypot(x - downX, y - downY) > DRAG;
    if (drag == Drag.PAN) {
      m.cameraX = panX - (x - downX) / m.zoom;
      m.cameraY = panY - (y - downY) / m.zoom;
    } else if (drag == Drag.PROBE) {
      // The drag is the velocity: as many e/s as e dragged.
      m.probeVelocity = new Point(m.worldX(x) - m.probeFrom.x(), m.worldY(y) - m.probeFrom.y());
    }
  }

  void up(float x, float y, int button) {
    if (!pressed) {
      return;
    }
    pressed = false;
    nowX = x;
    nowY = y;
    Drag was = drag;
    drag = Drag.NONE;
    switch (was) {
      case MOVE -> {
        Point offset = moveOffset();
        if (moved && (offset.x() != 0 || offset.y() != 0)) {
          m.apply(new Edit.Move(List.copyOf(m.selection), offset.x(), offset.y()));
        }
      }
      case CORNER -> {
        if (moved && m.selection.size() == 1) {
          Point to = m.snapped(m.worldX(x), m.worldY(y));
          m.apply(new Edit.MovePoint(m.selection.get(0), corner, to));
        }
      }
      case BOX -> {
        if (moved) {
          box();
        }
      }
      case ROTATE -> {
        if (moved && angle() != 0) {
          m.apply(new Edit.Rotate(List.copyOf(m.selection), pivotX, pivotY, angle()));
        }
      }
      case SCALE -> {
        if (moved && factor() > 0 && factor() != 1) {
          m.apply(new Edit.Scale(List.copyOf(m.selection), pivotX, pivotY, factor()));
        }
      }
      case NONE -> {
        if (button == 0 && !moved) {
          click(x, y);
        }
      }
      case PAN, PROBE -> {
        // The view has moved, or the probe has been let go.
      }
    }
  }

  /** A click of the main button with a tool that places or draws. */
  private void click(float x, float y) {
    double wx = m.worldX(x);
    double wy = m.worldY(y);
    switch (m.tool) {
      case WALL, ZONE, PATH, DECOR_BACK, DECOR_FRONT -> {
        if (drawing.size() >= 3) {
          Point first = drawing.get(0);
          double fx = (first.x() - m.cameraX) * m.zoom + m.width / 2.0;
          double fy = (first.y() - m.cameraY) * m.zoom + m.height / 2.0;
          if (Math.hypot(fx - x, fy - y) <= EditorModel.HIT) {
            // Back at the first point: a polygon is closed, a path made a loop.
            finish(true);
            return;
          }
        }
        drawing.add(
            m.snappedCorner(drawing.isEmpty() ? null : drawing.get(drawing.size() - 1), wx, wy));
        drawingStatus();
      }
      case GROUP -> GroupRows.click(m, hit(x, y));
      case BLOCK -> BlockRows.click(m, m.snapped(wx, wy));
      case MISSION -> MissionRows.click(m, hit(x, y), m.snapped(wx, wy));
      case BODY -> place(ObjectKind.BODY, wx, wy);
      case FREE_BODY -> place(ObjectKind.FREE_BODY, wx, wy);
      case SPAWN -> place(ObjectKind.SPAWN, wx, wy);
      case GRAVITY_POINT -> place(ObjectKind.GRAVITY_POINT, wx, wy);
      case WORMHOLE -> place(ObjectKind.WORMHOLE, wx, wy);
      case PAD -> place(ObjectKind.PAD, wx, wy);
      case GATE -> place(ObjectKind.GATE, wx, wy);
      case TURRET -> place(ObjectKind.TURRET, wx, wy);
      case PICKUP -> place(ObjectKind.PICKUP, wx, wy);
      case CONTAINER -> place(ObjectKind.CONTAINER, wx, wy);
      case MINE -> place(ObjectKind.MINE, wx, wy);
      case ENEMY -> place(ObjectKind.ENEMY, wx, wy);
      case DOOR -> place(ObjectKind.DOOR, wx, wy);
      case CARGO -> place(ObjectKind.CARGO, wx, wy);
      case FLAG -> place(ObjectKind.FLAG, wx, wy);
      case BALL -> place(ObjectKind.BALL, wx, wy);
      case CRYSTAL -> place(ObjectKind.CRYSTAL, wx, wy);
      case BASE -> place(ObjectKind.BASE, wx, wy);
      case HOLD_ZONE -> place(ObjectKind.HOLD_ZONE, wx, wy);
      case MOTHER_SHIP -> place(ObjectKind.MOTHER_SHIP, wx, wy);
      case TEST -> m.testFrom(new Point(wx, wy));
      default -> {
        // Choosing and turning tools do nothing on a click.
      }
    }
  }

  private void place(ObjectKind kind, double wx, double wy) {
    List<ObjectId> before = new ArrayList<>();
    m.document.objects().forEach(object -> before.add(object.id()));
    Point at = m.snapped(wx, wy);
    if (m.apply(new Edit.Place(kind, at.x(), at.y()))) {
      m.selection.clear();
      for (LevelObject object : m.document.objects()) {
        if (!before.contains(object.id()) && m.selection.isEmpty()) {
          m.selection.add(object.id());
        }
      }
    }
  }

  /** What the status line says while a wall, zone or path is drawn. */
  private void drawingStatus() {
    m.status =
        switch (m.tool) {
          case PATH -> m.texts.format("editor.drawingPath", drawing.size());
          case DECOR_BACK, DECOR_FRONT -> m.texts.format("editor.drawingDecor", drawing.size());
          default -> m.texts.format("editor.drawing", drawing.size());
        };
  }

  /** Finishes the wall or zone being drawn, or the path, open: Enter's. */
  void finishPolygon() {
    finish(false);
  }

  /**
   * Finishes what is being drawn: a wall or zone, or a path, a loop when it is closed.
   *
   * @param closed whether it was closed at its first point
   */
  private void finish(boolean closed) {
    if (drawing.isEmpty()) {
      return;
    }
    ObjectKind kind =
        switch (m.tool) {
          case ZONE -> ObjectKind.ZONE;
          case PATH -> ObjectKind.PATH;
          case DECOR_BACK, DECOR_FRONT -> ObjectKind.DECOR;
          default -> ObjectKind.WALL;
        };
    if (drawing.size() < kind.fewestPoints()) {
      m.status =
          m.texts.get(
              switch (kind) {
                case PATH -> "editor.pathShort";
                case DECOR -> "editor.decorShort";
                default -> "editor.polygonShort";
              });
      return;
    }
    List<Point> corners = List.copyOf(drawing);
    drawing.clear();
    List<ObjectId> before = new ArrayList<>();
    m.document.objects().forEach(object -> before.add(object.id()));
    Edit drawn =
        switch (kind) {
          case PATH -> new Edit.AddPath(corners, closed);
          case DECOR ->
              new Edit.AddDecor(
                  m.tool == Tool.DECOR_FRONT ? DecorDef.FRONT : DecorDef.BACK, corners, closed);
          default -> new Edit.AddPolygon(kind, corners);
        };
    if (m.apply(drawn)) {
      m.selection.clear();
      for (LevelObject object : m.document.objects()) {
        if (!before.contains(object.id()) && m.selection.isEmpty()) {
          m.selection.add(object.id());
        }
      }
    }
  }

  /**
   * Takes back the last corner of a wall being drawn.
   *
   * @return whether there was one
   */
  boolean removeLastCorner() {
    if (drawing.isEmpty()) {
      return false;
    }
    drawing.remove(drawing.size() - 1);
    drawingStatus();
    return true;
  }

  /**
   * Lets go of what the mouse was doing: a drag, or a wall being drawn.
   *
   * @return whether there was something to let go
   */
  boolean cancel() {
    boolean busy = drag != Drag.NONE || !drawing.isEmpty();
    drag = Drag.NONE;
    pressed = false;
    drawing.clear();
    return busy;
  }

  /**
   * The other button on a corner of the one chosen wall or zone, or a point of the one chosen path,
   * removes it; on a side, adds one there.
   */
  private boolean cornerClick(float x, float y) {
    List<Point> corners = chosenCorners();
    if (corners == null) {
      return false;
    }
    int at = corner(x, y);
    if (at >= 0) {
      m.apply(new Edit.RemovePoint(m.selection.get(0), at));
      return true;
    }
    for (int i = 0; i < sides(m.document.object(m.selection.get(0)).def(), corners); i++) {
      Point a = screen(corners.get(i));
      Point b = screen(corners.get((i + 1) % corners.size()));
      if (distanceToSegment(x, y, a, b) <= EditorModel.HIT) {
        Point to = m.snapped(m.worldX(x), m.worldY(y));
        m.apply(new Edit.AddPoint(m.selection.get(0), i + 1, to));
        return true;
      }
    }
    return false;
  }

  /** The corner of the one chosen wall or zone under the mouse, or -1. */
  private int corner(float x, float y) {
    List<Point> corners = chosenCorners();
    if (corners == null) {
      return -1;
    }
    for (int i = 0; i < corners.size(); i++) {
      Point p = screen(corners.get(i));
      if (Math.hypot(p.x() - x, p.y() - y) <= EditorModel.HIT) {
        return i;
      }
    }
    return -1;
  }

  /**
   * The corners of the chosen object when one wall or zone is chosen, or the points of one chosen
   * path; otherwise null.
   */
  List<Point> chosenCorners() {
    if (m.selection.size() != 1) {
      return null;
    }
    Record def = m.document.object(m.selection.get(0)).def();
    if (def instanceof WallDef wall) {
      return wall.points();
    }
    if (def instanceof ZoneDef zone) {
      return zone.points();
    }
    if (def instanceof PathDef path) {
      return path.points();
    }
    if (def instanceof DecorDef decor) {
      return decor.points();
    }
    return null;
  }

  /**
   * How many sides an object drawn point by point has: one from each point to the next, and from
   * the last back to the first but for a path that is no loop.
   */
  private static int sides(Record def, List<Point> points) {
    boolean open =
        (def instanceof PathDef path && !path.loop())
            || (def instanceof DecorDef decor && !decor.closed());
    return open ? Math.max(0, points.size() - 1) : points.size();
  }

  /** The object under the mouse, the one drawn last first, or null. */
  ObjectId hit(float x, float y) {
    List<LevelObject> objects = m.document.objects();
    int bodies = m.document.level().bodies().size();
    int body = bodies;
    for (int i = objects.size() - 1; i >= 0; i--) {
      LevelObject object = objects.get(i);
      Record def = object.def();
      boolean under =
          switch (def) {
            case BodyDef shape -> {
              body--;
              Point centre = screen(m.bodyAt(body, shape));
              yield Math.hypot(centre.x() - x, centre.y() - y)
                  <= shape.radius() * m.zoom + EditorModel.HIT;
            }
            case WallDef wall -> onPolygon(wall.points(), x, y);
            case ZoneDef zone -> onPolygon(zone.points(), x, y);
            case PathDef path -> onLine(path, path.points(), x, y);
            case DecorDef decor -> onLine(decor, decor.points(), x, y);
            default -> {
              ListedObject listed = ObjectList.locate(m.document, object.id());
              Point centre = screen(new Point(listed.x(), listed.y()));
              double halfWidth = listed.width() * m.zoom / 2 + EditorModel.HIT;
              double halfHeight = listed.height() * m.zoom / 2 + EditorModel.HIT;
              yield Math.abs(centre.x() - x) <= halfWidth && Math.abs(centre.y() - y) <= halfHeight;
            }
          };
      if (under) {
        return object.id();
      }
    }
    return null;
  }

  private boolean onPolygon(List<Point> corners, float x, float y) {
    boolean inside = false;
    for (int i = 0, j = corners.size() - 1; i < corners.size(); j = i++) {
      Point a = screen(corners.get(i));
      Point b = screen(corners.get(j));
      if (distanceToSegment(x, y, a, b) <= EditorModel.HIT) {
        return true;
      }
      if ((a.y() > y) != (b.y() > y)
          && x < (b.x() - a.x()) * (y - a.y()) / (b.y() - a.y()) + a.x()) {
        inside = !inside;
      }
    }
    return inside;
  }

  /**
   * Whether the mouse lies on one of the sides of a path or of decor: each is a line, with no
   * inside.
   */
  private boolean onLine(Record def, List<Point> points, float x, float y) {
    for (int i = 0; i < sides(def, points); i++) {
      Point a = screen(points.get(i));
      Point b = screen(points.get((i + 1) % points.size()));
      if (distanceToSegment(x, y, a, b) <= EditorModel.HIT) {
        return true;
      }
    }
    return false;
  }

  private void box() {
    double left = Math.min(m.worldX(downX), m.worldX(nowX));
    double right = Math.max(m.worldX(downX), m.worldX(nowX));
    double bottom = Math.min(m.worldY(downY), m.worldY(nowY));
    double top = Math.max(m.worldY(downY), m.worldY(nowY));
    if (!additive) {
      m.selection.clear();
    }
    for (LevelObject object : m.document.objects()) {
      ListedObject listed = ObjectList.locate(m.document, object.id());
      boolean inside =
          listed.x() >= left && listed.x() <= right && listed.y() >= bottom && listed.y() <= top;
      if (inside && !m.selection.contains(object.id())) {
        m.selection.add(object.id());
      }
    }
  }

  /** The middle of the chosen objects, in the world. */
  Point middle() {
    double x = 0;
    double y = 0;
    for (ObjectId id : m.selection) {
      ListedObject listed = ObjectList.locate(m.document, id);
      x += listed.x() / m.selection.size();
      y += listed.y() / m.selection.size();
    }
    return new Point(x, y);
  }

  /** How far a move drag has gone in the world, fastened to the grid when fastening is on. */
  Point moveOffset() {
    double dx = (nowX - downX) / m.zoom;
    double dy = (nowY - downY) / m.zoom;
    if (m.snapping()) {
      dx = Math.rint(dx / EditorModel.GRID) * EditorModel.GRID;
      dy = Math.rint(dy / EditorModel.GRID) * EditorModel.GRID;
    }
    return new Point(dx, dy);
  }

  /** How far a turn drag has turned, in radians, fastened to the step of angle. */
  double angle() {
    double cx = (pivotX - m.cameraX) * m.zoom + m.width / 2.0;
    double cy = (pivotY - m.cameraY) * m.zoom + m.height / 2.0;
    double angle = Math.atan2(nowY - cy, nowX - cx) - Math.atan2(downY - cy, downX - cx);
    angle = Math.IEEEremainder(angle, 2 * Math.PI);
    return m.snapping()
        ? Math.rint(angle / EditorModel.ANGLE_STEP) * EditorModel.ANGLE_STEP
        : angle;
  }

  /** How much a scale drag has scaled: the distance from the middle now against at the press. */
  double factor() {
    double cx = (pivotX - m.cameraX) * m.zoom + m.width / 2.0;
    double cy = (pivotY - m.cameraY) * m.zoom + m.height / 2.0;
    double from = Math.hypot(downX - cx, downY - cy);
    return from == 0 ? 1 : Math.hypot(nowX - cx, nowY - cy) / from;
  }

  Point screen(Point world) {
    return new Point(
        (world.x() - m.cameraX) * m.zoom + m.width / 2.0,
        (world.y() - m.cameraY) * m.zoom + m.height / 2.0);
  }

  private static double distanceToSegment(double px, double py, Point a, Point b) {
    double dx = b.x() - a.x();
    double dy = b.y() - a.y();
    double length2 = dx * dx + dy * dy;
    double t = length2 == 0 ? 0 : ((px - a.x()) * dx + (py - a.y()) * dy) / length2;
    t = Math.max(0, Math.min(1, t));
    return Math.hypot(a.x() + t * dx - px, a.y() + t * dy - py);
  }
}
