package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.editorcore.api.BodyPlace;
import net.force2dev.fysix2.editorcore.api.FieldSample;
import net.force2dev.fysix2.editorcore.api.GravitySource;
import net.force2dev.fysix2.editorcore.api.ListedObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.ObjectList;
import net.force2dev.fysix2.editorcore.api.PhysicsAids;
import net.force2dev.fysix2.editorcore.api.Symmetry;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.DecorDef;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PathDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.Vec2;

/**
 * The editor's canvas and overview map as shapes (docs/adr/0058): the level as the game draws it,
 * the bodies where they are at the time shown with the circles they follow (FX_R11.08), the gravity
 * field when it is shown (FX_R11.07), the probe's path (FX_R11.09), the mirror's lines (FX_R11.10),
 * the paths of computer ships with the way they are flown (FX_R11.23), the ships of the group in
 * hand (FX_R11.22), the chosen objects and what the mouse is doing.
 */
final class EditorCanvas {

  /** The smallest gap between the grid's lines that is drawn, in pixels. */
  private static final double GRID_GAP = 12;

  /** How many field arrows are drawn across the canvas. */
  private static final int FIELD_ARROWS = 24;

  /** Pixels of a field arrow per e/s² of pull. */
  private static final double ARROW_PER_PULL = 0.25;

  /** The size of a start point's mark and a corner's handle, in pixels at the reference height. */
  private static final double MARK = 9;

  /** How strongly a path is drawn: it is a plan, not a thing in the world. */
  private static final float PATH = 0.55f;

  /** How large a ship of the group in hand is ringed, in pixels at the reference height. */
  private static final double GROUP_RING = 20;

  /**
   * Rings, in the mission tool, what the field in hand names, and marks the place it holds, so that
   * what is chosen by clicking can be seen in the level (FX_R11.11).
   */
  private static void missionMarks(EditorModel m, CameraState camera, double scale, DrawList out) {
    List<String> named = MissionRows.ringed(m);
    if (!named.isEmpty()) {
      for (ListedObject listed : ObjectList.search(m.document, "")) {
        if (named.contains(listed.name())) {
          double size = Math.max(listed.width(), listed.height()) * m.zoom / 2;
          out.add(
              new DrawList.Disc(
                  camera.screenX(listed.x(), m.width),
                  camera.screenY(listed.y(), m.height),
                  (float) (size + GROUP_RING * scale),
                  false,
                  Palette.YELLOW,
                  0.9f));
        }
      }
    }
    Point place = MissionRows.place(m);
    if (place != null) {
      float x = camera.screenX(place.x(), m.width);
      float y = camera.screenY(place.y(), m.height);
      float arm = (float) (GROUP_RING * scale);
      out.add(
          new DrawList.Polyline(new float[] {x - arm, y, x + arm, y}, false, Palette.YELLOW, 1f));
      out.add(
          new DrawList.Polyline(new float[] {x, y - arm, x, y + arm}, false, Palette.YELLOW, 1f));
    }
  }

  private EditorCanvas() {}

  static DrawList draw(EditorModel m) {
    DrawList out = new DrawList();
    CameraState camera = new CameraState(m.cameraX, m.cameraY, m.zoom);
    int w = m.width;
    int h = m.height;
    double scale = Camera.screenScale(h);
    LevelDef level = m.document.level();
    PhysicsAids aids = m.aids();

    grid(m, level, camera, out);
    // The decor behind the field, where it stands with the camera at the field's middle, under
    // everything of the field (FX_R11.18, docs/adr/0106).
    DecorMarks.addPlaced(level.decor(), DecorDef.BACK, camera, w, h, out);
    out.add(rectangle(camera, w, h, 0, 0, level.width(), level.height(), Palette.WHITE, 0.5f));
    mirrorLines(m, level, camera, out);
    if (m.field && aids != null) {
      field(m, aids, camera, scale, out);
    }
    LevelMarks.addPlaced(level, m.turretRadius(), camera, w, h, out);
    MotherMarks.addPlaced(level.motherShips(), m.data.enemyShips, camera, w, h, out);
    for (PathDef path : level.paths()) {
      pathLine(path, camera, w, h, scale, out);
    }
    for (EnemyDef enemy : level.enemies()) {
      if (GroupRows.inHand(m, enemy)) {
        out.add(
            new DrawList.Disc(
                camera.screenX(enemy.x(), w),
                camera.screenY(enemy.y(), h),
                (float) (GROUP_RING * scale),
                false,
                Palette.YELLOW,
                0.9f));
      }
    }
    missionMarks(m, camera, scale, out);

    List<BodyPlace> places = aids == null ? null : aids.bodies(m.time);
    for (int i = 0; i < level.bodies().size(); i++) {
      BodyDef body = level.bodies().get(i);
      Point at = m.bodyAt(i, body);
      float x = camera.screenX(at.x(), w);
      float y = camera.screenY(at.y(), h);
      float radius = (float) (body.radius() * m.zoom);
      if (body.atmosphere() != null) {
        // Its shell of air, as the game draws it (FX_R04.30).
        SceneBuilder.addAir(
            x, y, (float) ((body.radius() + body.atmosphere().height()) * m.zoom), out);
      }
      out.add(new DrawList.Disc(x, y, radius, true, Palette.SOLID, 0.18f));
      out.add(new DrawList.Disc(x, y, radius, false, Palette.SOLID, 1f));
      out.add(new DrawList.Disc(x, y, (float) (body.range() * m.zoom), false, Palette.SOLID, 0.1f));
      BodyPlace.Circle orbit = places == null ? null : places.get(i).orbit();
      if (orbit != null) {
        out.add(
            new DrawList.Disc(
                camera.screenX(orbit.centerX(), w),
                camera.screenY(orbit.centerY(), h),
                (float) (orbit.radius() * m.zoom),
                false,
                Palette.SOLID,
                0.35f));
      }
    }
    for (WallDef wall : level.walls()) {
      // As the game draws walls: red when they hurt more, dotted when they bounce more.
      Palette colour = wall.material().damage() > 1 ? Palette.RED : Palette.SOLID;
      float[] xy = screen(wall.points(), camera, w, h);
      out.add(new DrawList.Polyline(xy, true, colour, 1f));
      if (wall.material().bounce() > 1) {
        SceneBuilder.addSpringDots(xy, scale, out);
      }
    }
    for (FreeBodyDef free : level.freeBodies()) {
      float x = camera.screenX(free.x(), w);
      float y = camera.screenY(free.y(), h);
      if (free.shape().isEmpty()) {
        out.add(
            new DrawList.Disc(
                x,
                y,
                (float) Math.max(2, free.radius() * m.zoom),
                false,
                Palette.WHITE,
                Palette.GREY));
      } else {
        float[] xy = new float[free.shape().size() * 2];
        for (int k = 0; k < free.shape().size(); k++) {
          xy[k * 2] = camera.screenX(free.x() + free.shape().get(k).x(), w);
          xy[k * 2 + 1] = camera.screenY(free.y() + free.shape().get(k).y(), h);
        }
        out.add(new DrawList.Polyline(xy, true, Palette.WHITE, Palette.GREY));
      }
    }
    for (SpawnDef spawn : level.spawns()) {
      spawnMark(spawn, camera, w, h, scale, out);
    }
    for (GateDef gate : level.gates()) {
      gateLine(gate, camera, w, h, out);
    }
    // The decor in front of the field, over everything of it.
    DecorMarks.addPlaced(level.decor(), DecorDef.FRONT, camera, w, h, out);
    probe(m, aids, camera, scale, out);
    chosen(m, camera, scale, out);
    pointer(m, camera, out);
    return out;
  }

  private static void grid(EditorModel m, LevelDef level, CameraState camera, DrawList out) {
    if (!m.snapping() || EditorModel.GRID * m.zoom < GRID_GAP) {
      return;
    }
    double left = Math.max(0, m.worldX(0));
    double right = Math.min(level.width(), m.worldX(m.width));
    double bottom = Math.max(0, m.worldY(0));
    double top = Math.min(level.height(), m.worldY(m.height));
    for (double x = Math.ceil(left / EditorModel.GRID) * EditorModel.GRID;
        x <= right;
        x += EditorModel.GRID) {
      out.add(
          line(camera, m.width, m.height, x, bottom, x, top, Palette.WHITE, 0.12f * Palette.GREY));
    }
    for (double y = Math.ceil(bottom / EditorModel.GRID) * EditorModel.GRID;
        y <= top;
        y += EditorModel.GRID) {
      out.add(
          line(camera, m.width, m.height, left, y, right, y, Palette.WHITE, 0.12f * Palette.GREY));
    }
  }

  private static void mirrorLines(EditorModel m, LevelDef level, CameraState camera, DrawList out) {
    Symmetry symmetry = m.document.symmetry();
    double cx = level.width() / 2;
    double cy = level.height() / 2;
    if (symmetry == Symmetry.LEFT_RIGHT || symmetry == Symmetry.QUARTERS) {
      out.add(line(camera, m.width, m.height, cx, 0, cx, level.height(), Palette.YELLOW, 0.4f));
    }
    if (symmetry == Symmetry.TOP_BOTTOM || symmetry == Symmetry.QUARTERS) {
      out.add(line(camera, m.width, m.height, 0, cy, level.width(), cy, Palette.YELLOW, 0.4f));
    }
    if (symmetry == Symmetry.HALF_TURN) {
      out.add(
          new DrawList.Disc(
              camera.screenX(cx, m.width),
              camera.screenY(cy, m.height),
              (float) MARK,
              false,
              Palette.YELLOW,
              0.6f));
    }
  }

  /** The field's arrows, each source's reach and the circle where its pull beats the engine. */
  private static void field(
      EditorModel m, PhysicsAids aids, CameraState camera, double scale, DrawList out) {
    int rows = Math.max(1, FIELD_ARROWS * m.height / m.width);
    List<FieldSample> samples =
        aids.field(
            m.time,
            m.worldX(0),
            m.worldY(0),
            m.worldX(m.width),
            m.worldY(m.height),
            FIELD_ARROWS,
            rows);
    for (FieldSample sample : samples) {
      SceneBuilder.addArrow(
          camera.screenX(sample.x(), m.width),
          camera.screenY(sample.y(), m.height),
          sample.pullX(),
          sample.pullY(),
          ARROW_PER_PULL,
          scale,
          sample.beyondEngine() ? Palette.RED : Palette.SOLID,
          out);
    }
    for (GravitySource source : aids.sources(m.time)) {
      float x = camera.screenX(source.x(), m.width);
      float y = camera.screenY(source.y(), m.height);
      out.add(
          new DrawList.Disc(x, y, (float) (source.range() * m.zoom), false, Palette.WHITE, 0.3f));
      if (source.engineBoundary() > 0) {
        out.add(
            new DrawList.Disc(
                x, y, (float) (source.engineBoundary() * m.zoom), false, Palette.RED, 0.8f));
      }
    }
  }

  private static void probe(
      EditorModel m, PhysicsAids aids, CameraState camera, double scale, DrawList out) {
    if (m.probeFrom == null) {
      return;
    }
    float x = camera.screenX(m.probeFrom.x(), m.width);
    float y = camera.screenY(m.probeFrom.y(), m.height);
    out.add(new DrawList.Disc(x, y, (float) (3 * scale), true, Palette.YELLOW, 1f));
    Point velocity = m.probeVelocity;
    if (velocity.x() != 0 || velocity.y() != 0) {
      SceneBuilder.addHeadedLine(
          x,
          y,
          camera.screenX(m.probeFrom.x() + velocity.x(), m.width),
          camera.screenY(m.probeFrom.y() + velocity.y(), m.height),
          scale,
          Palette.YELLOW,
          0.6f,
          out);
    }
    if (aids == null) {
      return;
    }
    PredictedPath path =
        aids.probe(
            m.time,
            m.probeFrom.x(),
            m.probeFrom.y(),
            velocity.x(),
            velocity.y(),
            EditorModel.PROBE_SECONDS,
            EditorModel.PROBE_POINTS);
    double[] xs = new double[path.points().size() + 1];
    double[] ys = new double[path.points().size() + 1];
    xs[0] = m.probeFrom.x();
    ys[0] = m.probeFrom.y();
    for (int i = 0; i < path.points().size(); i++) {
      Vec2 p = path.points().get(i);
      xs[i + 1] = p.x();
      ys[i + 1] = p.y();
    }
    LevelDef level = m.document.level();
    SceneBuilder.addLine(
        xs,
        ys,
        level.width(),
        level.height(),
        camera,
        m.width,
        m.height,
        Palette.YELLOW,
        0.8f,
        out);
  }

  /** The chosen objects: a box round each, and the corners of one chosen wall, zone or path. */
  private static void chosen(EditorModel m, CameraState camera, double scale, DrawList out) {
    for (ObjectId id : m.selection) {
      ListedObject listed = ObjectList.locate(m.document, id);
      double halfWidth = listed.width() / 2 + EditorModel.HIT / m.zoom;
      double halfHeight = listed.height() / 2 + EditorModel.HIT / m.zoom;
      Point centre = new Point(listed.x(), listed.y());
      if (id.kind() == ObjectKind.BODY) {
        BodyDef body = (BodyDef) m.document.object(id).def();
        centre = m.bodyAt(m.document.level().bodies().indexOf(body), body);
      }
      out.add(
          rectangle(
              camera,
              m.width,
              m.height,
              centre.x() - halfWidth,
              centre.y() - halfHeight,
              centre.x() + halfWidth,
              centre.y() + halfHeight,
              Palette.YELLOW,
              0.9f));
    }
    List<Point> corners = m.pointer.chosenCorners();
    if (corners != null) {
      for (Point corner : corners) {
        out.add(
            new DrawList.Dot(
                camera.screenX(corner.x(), m.width),
                camera.screenY(corner.y(), m.height),
                (float) (MARK * scale * 0.7),
                Palette.YELLOW,
                1f));
      }
    }
  }

  /**
   * What the mouse is doing: a wall, zone or path being drawn, a box, a move, a turn or a scale.
   */
  private static void pointer(EditorModel m, CameraState camera, DrawList out) {
    EditorPointer p = m.pointer;
    if (!p.drawing.isEmpty()) {
      float[] xy = new float[(p.drawing.size() + 1) * 2];
      for (int i = 0; i < p.drawing.size(); i++) {
        xy[i * 2] = camera.screenX(p.drawing.get(i).x(), m.width);
        xy[i * 2 + 1] = camera.screenY(p.drawing.get(i).y(), m.height);
      }
      Point next =
          m.snappedCorner(
              p.drawing.get(p.drawing.size() - 1), m.worldX(m.cursorX), m.worldY(m.cursorY));
      xy[p.drawing.size() * 2] = camera.screenX(next.x(), m.width);
      xy[p.drawing.size() * 2 + 1] = camera.screenY(next.y(), m.height);
      out.add(new DrawList.Polyline(xy, false, Palette.YELLOW, 1f));
    }
    switch (p.drag) {
      case BOX ->
          out.add(
              new DrawList.Polyline(
                  new float[] {p.downX, p.downY, p.nowX, p.downY, p.nowX, p.nowY, p.downX, p.nowY},
                  true,
                  Palette.WHITE,
                  0.6f));
      case MOVE -> {
        Point offset = p.moveOffset();
        for (ObjectId id : m.selection) {
          ListedObject listed = ObjectList.locate(m.document, id);
          double x = listed.x() + offset.x();
          double y = listed.y() + offset.y();
          double half = Math.max(listed.width(), listed.height()) / 2 + EditorModel.HIT / m.zoom;
          out.add(
              rectangle(
                  camera,
                  m.width,
                  m.height,
                  x - half,
                  y - half,
                  x + half,
                  y + half,
                  Palette.YELLOW,
                  0.5f));
        }
      }
      case ROTATE, SCALE -> {
        float cx = camera.screenX(p.pivotX, m.width);
        float cy = camera.screenY(p.pivotY, m.height);
        out.add(
            new DrawList.Polyline(
                new float[] {cx, cy, p.nowX, p.nowY}, false, Palette.YELLOW, 0.7f));
        out.add(
            new DrawList.Disc(
                cx, cy, (float) Math.hypot(p.nowX - cx, p.nowY - cy), false, Palette.YELLOW, 0.3f));
      }
      default -> {
        // Nothing is being dragged.
      }
    }
  }

  /** The overview map's view: the whole level, as large as the map lets it be. */
  private static CameraState overviewCamera(LevelDef level, int width, int height) {
    double zoom = Math.min(width / level.width(), height / level.height());
    return new CameraState(level.width() / 2, level.height() / 2, zoom);
  }

  /** The point of the level drawn at a pixel of the overview map. */
  static Point fromOverview(LevelDef level, float x, float y, int width, int height) {
    CameraState camera = overviewCamera(level, width, height);
    return new Point(
        camera.x() + (x - width / 2.0) / camera.zoom(),
        camera.y() + (y - height / 2.0) / camera.zoom());
  }

  /** The overview map: the field, the walls and bodies, and the part the canvas shows. */
  static DrawList overview(EditorModel m, int width, int height) {
    DrawList out = new DrawList();
    // An opaque background of its own, in squares across the map, so that the canvas does not
    // show through it (bildgranskare W5 gate, B1); then a frame round it.
    for (float x = 0; x < width; x += height) {
      float side = Math.min(height, width - x);
      out.add(
          new DrawList.Dot(
              x + side / 2, height / 2f, Math.max(side, height), Palette.BACKGROUND, 1f));
    }
    out.add(
        new DrawList.Polyline(
            new float[] {0, 0, width, 0, width, height, 0, height},
            true,
            Palette.WHITE,
            Palette.GREY));
    LevelDef level = m.document.level();
    CameraState camera = overviewCamera(level, width, height);
    double zoom = camera.zoom();
    out.add(
        rectangle(camera, width, height, 0, 0, level.width(), level.height(), Palette.WHITE, 0.6f));
    for (WallDef wall : level.walls()) {
      out.add(
          new DrawList.Polyline(
              screen(wall.points(), camera, width, height), true, Palette.SOLID, 0.8f));
    }
    for (int i = 0; i < level.bodies().size(); i++) {
      BodyDef body = level.bodies().get(i);
      Point at = m.bodyAt(i, body);
      out.add(
          new DrawList.Disc(
              camera.screenX(at.x(), width),
              camera.screenY(at.y(), height),
              (float) Math.max(1.5, body.radius() * zoom),
              true,
              Palette.SOLID,
              0.8f));
    }
    for (SpawnDef spawn : level.spawns()) {
      out.add(
          new DrawList.Dot(
              camera.screenX(spawn.x(), width),
              camera.screenY(spawn.y(), height),
              3f,
              Palette.MINT,
              1f));
    }
    out.add(
        rectangle(
            camera,
            width,
            height,
            m.worldX(0),
            m.worldY(0),
            m.worldX(m.width),
            m.worldY(m.height),
            Palette.YELLOW,
            0.9f));
    return out;
  }

  /**
   * A path of computer ships (FX_R11.23): its line, closed when it is a loop, a dot at each point,
   * and an arrow along its first side the way it is flown.
   */
  private static void pathLine(
      PathDef path, CameraState camera, int w, int h, double scale, DrawList out) {
    float[] xy = screen(path.points(), camera, w, h);
    out.add(new DrawList.Polyline(xy, path.loop(), GameScene.COMPUTER, PATH));
    for (int i = 0; i < xy.length; i += 2) {
      out.add(
          new DrawList.Dot(
              xy[i], xy[i + 1], (float) (MARK * scale * 0.5), GameScene.COMPUTER, PATH));
    }
    if (xy.length >= 4) {
      float dx = xy[2] - xy[0];
      float dy = xy[3] - xy[1];
      SceneBuilder.addHeadedLine(
          xy[0] + dx * 0.4f,
          xy[1] + dy * 0.4f,
          xy[0] + dx * 0.6f,
          xy[1] + dy * 0.6f,
          scale,
          GameScene.COMPUTER,
          PATH,
          out);
    }
  }

  /** A start point: a ship's nose pointing the way it starts. */
  private static void spawnMark(
      SpawnDef spawn, CameraState camera, int w, int h, double scale, DrawList out) {
    float x = camera.screenX(spawn.x(), w);
    float y = camera.screenY(spawn.y(), h);
    double heading = Math.toRadians(spawn.headingDegrees());
    double size = MARK * scale;
    float[] xy = new float[6];
    double[] angles = {0, 2.5, -2.5};
    double[] lengths = {size, size * 0.7, size * 0.7};
    for (int i = 0; i < 3; i++) {
      xy[i * 2] = x + (float) (Math.cos(heading + angles[i]) * lengths[i]);
      xy[i * 2 + 1] = y + (float) (Math.sin(heading + angles[i]) * lengths[i]);
    }
    out.add(new DrawList.Polyline(xy, true, Palette.MINT, 1f));
  }

  /** A gate: a line across its direction, with a chevron the way it is passed. */
  private static void gateLine(GateDef gate, CameraState camera, int w, int h, DrawList out) {
    double dirX = Math.cos(Math.toRadians(gate.directionDegrees()));
    double dirY = Math.sin(Math.toRadians(gate.directionDegrees()));
    double hx = -dirY * gate.width() / 2;
    double hy = dirX * gate.width() / 2;
    out.add(
        line(
            camera,
            w,
            h,
            gate.x() - hx,
            gate.y() - hy,
            gate.x() + hx,
            gate.y() + hy,
            Palette.WHITE,
            1f));
    double size = gate.width() / 8;
    out.add(
        new DrawList.Polyline(
            new float[] {
              camera.screenX(gate.x() - dirX * size + hx / 4, w),
              camera.screenY(gate.y() - dirY * size + hy / 4, h),
              camera.screenX(gate.x(), w),
              camera.screenY(gate.y(), h),
              camera.screenX(gate.x() - dirX * size - hx / 4, w),
              camera.screenY(gate.y() - dirY * size - hy / 4, h)
            },
            false,
            Palette.WHITE,
            1f));
  }

  private static float[] screen(List<Point> points, CameraState camera, int w, int h) {
    float[] xy = new float[points.size() * 2];
    for (int i = 0; i < points.size(); i++) {
      xy[i * 2] = camera.screenX(points.get(i).x(), w);
      xy[i * 2 + 1] = camera.screenY(points.get(i).y(), h);
    }
    return xy;
  }

  private static DrawList.Polyline line(
      CameraState camera,
      int w,
      int h,
      double x1,
      double y1,
      double x2,
      double y2,
      Palette colour,
      float strength) {
    return new DrawList.Polyline(
        new float[] {
          camera.screenX(x1, w), camera.screenY(y1, h), camera.screenX(x2, w), camera.screenY(y2, h)
        },
        false,
        colour,
        strength);
  }

  private static DrawList.Polyline rectangle(
      CameraState camera,
      int w,
      int h,
      double left,
      double bottom,
      double right,
      double top,
      Palette colour,
      float strength) {
    float x1 = camera.screenX(left, w);
    float y1 = camera.screenY(bottom, h);
    float x2 = camera.screenX(right, w);
    float y2 = camera.screenY(top, h);
    return new DrawList.Polyline(
        new float[] {x1, y1, x2, y1, x2, y2, x1, y2}, true, colour, strength);
  }
}
