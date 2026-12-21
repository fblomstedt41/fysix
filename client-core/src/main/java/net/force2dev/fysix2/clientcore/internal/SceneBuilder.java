package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.TetherState;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Turns the state of the world into a list of shapes to draw. Pure: the same world, camera and
 * particles always give the same list, and nothing is drawn here.
 *
 * <p>Drawing order, back to front: stars, bodies, walls, loose objects, exhaust, ships. Ships are
 * last so that nothing drawn for effect can hide them (FX_R14.17).
 */
public final class SceneBuilder {

  /**
   * The ship is never drawn shorter than this, in pixels on the reference screen (FX_R08.10). The
   * game's panes use the same values.
   */
  static final double SMALLEST_SHIP = 6.0;

  /** Below this length a ring with a direction arrow is drawn around the ship (FX_R08.10). */
  static final double RING_BELOW = 12.0;

  static final double RING_RADIUS = 10.0;

  /** The width of the world's lines, in pixels at the reference height (docs/adr/0100). */
  static final double LINE = 1.6;

  static final double RING_ARROW = 9.0;

  /** The arrows of the flight aid: pixels on the reference screen per e/s and per e/s². */
  private static final double SPEED_ARROW = 0.2;

  private static final double GRAVITY_ARROW = 0.6;
  private static final double LONGEST_ARROW = 120.0;
  private static final double ARROW_HEAD = 7.0;

  /**
   * The flight aid drawn around the ship (FX_R02.15, FX_R16.02, FX_R16.03).
   *
   * @param arrows whether to draw the arrows for speed and gravity
   * @param path the predicted path to draw, or null for none
   */
  public record Aid(boolean arrows, PredictedPath path) {

    /** No flight aid. */
    public static final Aid NONE = new Aid(false, null);
  }

  private SceneBuilder() {}

  /**
   * Builds the draw list of one frame.
   *
   * @param view the world
   * @param alpha how far real time has come into the next step, 0 to 1; moving things are drawn
   *     that much further along their velocity, so motion is smooth between steps
   * @param camera where the camera looks; its zoom is in pixels of this screen
   * @param particles the exhaust particles
   * @param shipShape the outline of the ship
   * @param screenWidth width of the screen in pixels
   * @param screenHeight height of the screen in pixels
   * @return the shapes in drawing order
   */
  public static DrawList build(
      WorldView view,
      double alpha,
      CameraState camera,
      Particles particles,
      ShipDef shipShape,
      int screenWidth,
      int screenHeight) {
    return build(view, alpha, camera, particles, shipShape, screenWidth, screenHeight, Aid.NONE);
  }

  /**
   * Builds the draw list of one frame, with the flight aid.
   *
   * @param view the world
   * @param alpha how far real time has come into the next step, 0 to 1
   * @param camera where the camera looks; its zoom is in pixels of this screen
   * @param particles the exhaust particles
   * @param shipShape the outline of the ship
   * @param screenWidth width of the screen in pixels
   * @param screenHeight height of the screen in pixels
   * @param aid what to draw of the flight aid
   * @return the shapes in drawing order
   */
  public static DrawList build(
      WorldView view,
      double alpha,
      CameraState camera,
      Particles particles,
      ShipDef shipShape,
      int screenWidth,
      int screenHeight,
      Aid aid) {
    // Sizes given in pixels are meant for the reference screen and grow with the screen.
    double scale = Camera.screenScale(screenHeight);
    DrawList out = new DrawList(lineWidth(scale));
    double ahead = alpha * SimConstants.TICK_SECONDS;
    addWorld(view, ahead, camera, screenWidth, screenHeight, scale, out);

    if (aid.path() != null && !aid.path().points().isEmpty()) {
      addPath(
          aid.path(),
          view.ship(0),
          ahead,
          view.width(),
          view.height(),
          camera,
          screenWidth,
          screenHeight,
          scale,
          Palette.WHITE,
          out);
    }

    addParticles(particles, camera, screenWidth, screenHeight, scale, out);

    for (int slot = 0; slot < view.shipCount(); slot++) {
      ShipState ship = view.ship(slot);
      float x = camera.screenX(ship.x() + ship.velocityX() * ahead, screenWidth);
      float y = camera.screenY(ship.y() + ship.velocityY() * ahead, screenHeight);
      if (aid.arrows() && slot == 0) {
        Vec2 pull = view.gravityAt(ship.x(), ship.y());
        addArrow(x, y, pull.x(), pull.y(), GRAVITY_ARROW, scale, Palette.SOLID, out);
        addArrow(x, y, ship.velocityX(), ship.velocityY(), SPEED_ARROW, scale, Palette.WHITE, out);
      }
      double length = ship.radius() * 2 * camera.zoom();
      double heading = ship.heading() + ship.turnRate() * ahead;
      if (length < RING_BELOW * scale) {
        // Too small to read: a ring shows where the ship is and an arrow which way it points.
        float ring = (float) (RING_RADIUS * scale);
        out.add(new DrawList.Disc(x, y, ring, false, Palette.MINT, 0.6f));
        float cos = (float) Math.cos(heading);
        float sin = (float) Math.sin(heading);
        float tip = ring + (float) (RING_ARROW * scale);
        addHeadedLine(
            x + cos * ring,
            y + sin * ring,
            x + cos * tip,
            y + sin * tip,
            scale,
            Palette.MINT,
            0.9f,
            out);
      }
      // The outline itself is never drawn shorter than the smallest size.
      double enlarge = Math.max(1.0, SMALLEST_SHIP * scale / length);
      out.add(shipOutline(ship, ahead, camera, shipShape, screenWidth, screenHeight, enlarge));
    }
    return out;
  }

  /**
   * The width of the world's lines on a screen: a little heavier than a pixel, so that the glow has
   * something to bloom from (docs/adr/0100), and never thinner than that on a small screen.
   *
   * @param scale the screen's size against the reference screen
   * @return pixels
   */
  static float lineWidth(double scale) {
    return (float) (LINE * Math.max(1.0, scale));
  }

  /**
   * Adds the exhaust and the sparks, each in the colour and strength of its age (FX_R14.07). The
   * flight lab and the game's panes both draw them here. A particle outside the pane is left out,
   * since drawing it would cost a shape for nothing (docs/adr/0105).
   */
  static void addParticles(
      Particles particles,
      CameraState camera,
      int screenWidth,
      int screenHeight,
      double scale,
      DrawList out) {
    float spark = (float) Math.max(scale, 2.0 * camera.zoom());
    float puff = (float) Math.max(scale, 6.0 * camera.zoom());
    for (int i = 0; i < particles.count(); i++) {
      boolean smoke = particles.smoke(i);
      float size = smoke ? puff : spark;
      float x = camera.screenX(particles.x(i), screenWidth);
      float y = camera.screenY(particles.y(i), screenHeight);
      if (x < -size || y < -size || x > screenWidth + size || y > screenHeight + size) {
        continue;
      }
      out.add(new DrawList.Dot(x, y, size, particles.colour(i), particles.strength(i)));
    }
  }

  /**
   * Adds the star dust (FX_R14.08): small faint white grains, each fading in as it comes. A grain
   * that moves is drawn as a short streak back along its way, so that the dust's fall and swirl
   * show, and it is told from the still stars. A grain outside the pane is left out. Its size,
   * strength and streak are the tuning's ({@code dust.*}).
   */
  static void addDust(
      Dust dust,
      CameraState camera,
      int screenWidth,
      int screenHeight,
      double scale,
      ClientTuning tuning,
      DrawList out) {
    float size = (float) (tuning.dustSize() * scale);
    double longest = tuning.dustLongestStreak() * scale;
    double streak = tuning.dustStreak();
    for (int i = 0; i < dust.count(); i++) {
      float x = camera.screenX(dust.x(i), screenWidth);
      float y = camera.screenY(dust.y(i), screenHeight);
      if (x < -longest || y < -longest || x > screenWidth + longest || y > screenHeight + longest) {
        continue;
      }
      float strength = (float) (tuning.dustStrength() * dust.seen(i));
      double tailX = -dust.velocityX(i) * streak * camera.zoom();
      double tailY = -dust.velocityY(i) * streak * camera.zoom();
      double tail = Math.sqrt(tailX * tailX + tailY * tailY);
      if (tail <= size) {
        out.add(new DrawList.Dot(x, y, size, Palette.WHITE, strength));
        continue;
      }
      if (tail > longest) {
        tailX *= longest / tail;
        tailY *= longest / tail;
      }
      out.add(
          new DrawList.Polyline(
              new float[] {x, y, (float) (x + tailX), (float) (y + tailY)},
              false,
              Palette.WHITE,
              strength));
    }
  }

  /** How strongly a body's shell of air is filled: faint, so the stars shine through it. */
  static final float AIR_FILL = 0.07f;

  /** How strongly the top of a body's shell of air is drawn. */
  static final float AIR_EDGE = 0.22f;

  /**
   * Draws a body's shell of air (FX_R04.30): a faint pale disc to the shell's top, with its edge a
   * little stronger, under the body, which hides the disc's middle.
   *
   * @param x the body's centre on the screen
   * @param y the body's centre on the screen
   * @param top the shell's top, from the centre, on the screen
   * @param out receives the shapes
   */
  static void addAir(float x, float y, float top, DrawList out) {
    out.add(new DrawList.Disc(x, y, top, true, Palette.WHITE, AIR_FILL));
    out.add(new DrawList.Disc(x, y, top, false, Palette.WHITE, AIR_EDGE));
  }

  /**
   * Draws what every scene has, in this order: the stars, the bodies with their air and the edge of
   * their pull, the walls, and the loose objects.
   *
   * @param view the world
   * @param ahead seconds of motion to draw moving things ahead by
   * @param camera where the camera looks
   * @param screenWidth width of the screen in pixels
   * @param screenHeight height of the screen in pixels
   * @param scale the screen's size against the reference screen
   * @param out receives the shapes
   */
  static void addWorld(
      WorldView view,
      double ahead,
      CameraState camera,
      int screenWidth,
      int screenHeight,
      double scale,
      DrawList out) {
    addWorld(view, ahead, camera, screenWidth, screenHeight, scale, 0, back -> {}, out);
  }

  /**
   * Draws what every scene has, with the stars' light bent near heavy bodies (FX_R14.11) and what
   * lies between the stars and the bodies: the level's decor behind the play field (docs/adr/0106)
   * and the background grid (FX_R14.10), in that order, as the caller draws them.
   *
   * @param view the world
   * @param ahead seconds of motion to draw moving things ahead by
   * @param camera where the camera looks
   * @param screenWidth width of the screen in pixels
   * @param screenHeight height of the screen in pixels
   * @param scale the screen's size against the reference screen
   * @param lens how strongly the bodies bend the stars' light, {@code lens.strength}; 0 for not
   * @param background draws what lies over the stars and under the bodies
   * @param out receives the shapes
   */
  static void addWorld(
      WorldView view,
      double ahead,
      CameraState camera,
      int screenWidth,
      int screenHeight,
      double scale,
      double lens,
      java.util.function.Consumer<DrawList> background,
      DrawList out) {
    Starfield.draw(
        camera,
        screenWidth,
        screenHeight,
        Starfield.lenses(view, ahead, camera, screenWidth, screenHeight, lens),
        out);
    background.accept(out);
    for (int i = 0; i < view.bodyCount(); i++) {
      BodyState body = view.body(i);
      float x = camera.screenX(body.x() + body.velocityX() * ahead, screenWidth);
      float y = camera.screenY(body.y() + body.velocityY() * ahead, screenHeight);
      float radius = (float) (body.radius() * camera.zoom());
      if (body.atmosphere()) {
        addAir(x, y, (float) (body.atmosphereReach() * camera.zoom()), out);
      }
      // A body is solid: it hides the stars behind it before it is tinted.
      out.add(new DrawList.Disc(x, y, radius, true, Palette.BACKGROUND, 1f));
      if (body.star()) {
        addStar(body, x, y, radius, camera, scale, out);
        continue;
      }
      out.add(new DrawList.Disc(x, y, radius, true, Palette.SOLID, BODY_FILL));
      out.add(new DrawList.Disc(x, y, radius, false, Palette.SOLID, 1f));
      addRim(x, y, radius, scale, out);
      // The edge of the body's pull, faint and broken, so the field can be read.
      addReach(x, y, (float) (body.range() * camera.zoom()), scale, out);
    }

    // A wall that wears is drawn as it stands (FX_R07.07).
    boolean[] worn = WornMarks.wornAt(view);
    WornMarks.add(view, camera, screenWidth, screenHeight, scale, out);
    for (int w = 0; w < view.walls().size(); w++) {
      if (worn[w]) {
        continue;
      }
      WallDef wall = view.walls().get(w);
      List<Point> points = wall.points();
      float[] xy = new float[points.size() * 2];
      for (int i = 0; i < points.size(); i++) {
        xy[i * 2] = camera.screenX(points.get(i).x(), screenWidth);
        xy[i * 2 + 1] = camera.screenY(points.get(i).y(), screenHeight);
      }
      // A wall that hurts more than the standard is red; one that bounces more is dotted along its
      // edges, so that rubber and spikes can be told from rock (FX_R07.06).
      WallDef.Material material = wall.material();
      out.add(new DrawList.Polyline(xy, true, wallColour(material), 1f));
      if (material.bounce() > 1) {
        addSpringDots(xy, scale, out);
      }
    }

    for (int i = 0; i < view.freeBodyCount(); i++) {
      FreeBodyState free = view.freeBody(i);
      double fx = free.x() + free.velocityX() * ahead;
      double fy = free.y() + free.velocityY() * ahead;
      if (free.kind() == FreeBodyState.Kind.TURRET || free.kind() == FreeBodyState.Kind.PART) {
        // Drawn with the level's marks, barrel and team (LevelMarks), or with its mother ship
        // (MotherMarks).
        continue;
      }
      if (free.kind() == FreeBodyState.Kind.FLAG
          || free.kind() == FreeBodyState.Kind.BALL
          || free.kind() == FreeBodyState.Kind.CRYSTAL) {
        // The team modes' objects (docs/adr/0081).
        TeamMarks.addObject(
            free,
            camera.screenX(fx, screenWidth),
            camera.screenY(fy, screenHeight),
            camera,
            scale,
            out);
        continue;
      }
      if (free.kind() == FreeBodyState.Kind.CARGO) {
        CargoMarks.addCargo(
            free,
            camera.screenX(fx, screenWidth),
            camera.screenY(fy, screenHeight),
            camera,
            scale,
            out);
        continue;
      }
      if (free.kind() != FreeBodyState.Kind.LOOSE) {
        addExplosive(
            free,
            camera.screenX(fx, screenWidth),
            camera.screenY(fy, screenHeight),
            camera,
            scale,
            out);
      } else if (free.shape().isEmpty()) {
        out.add(
            new DrawList.Disc(
                camera.screenX(fx, screenWidth),
                camera.screenY(fy, screenHeight),
                (float) Math.max(1.5 * scale, free.radius() * camera.zoom()),
                false,
                Palette.WHITE,
                Palette.GREY));
      } else {
        // An asteroid is drawn as its outline (FX_R07.03.04), turned as far as it has turned
        // (FX_R04.25, docs/adr/0104).
        double turn = free.angle() + free.spin() * ahead;
        double cos = Math.cos(turn);
        double sin = Math.sin(turn);
        float[] xy = new float[free.shape().size() * 2];
        for (int k = 0; k < free.shape().size(); k++) {
          Point p = free.shape().get(k);
          xy[k * 2] = camera.screenX(fx + p.x() * cos - p.y() * sin, screenWidth);
          xy[k * 2 + 1] = camera.screenY(fy + p.x() * sin + p.y() * cos, screenHeight);
        }
        out.add(new DrawList.Polyline(xy, true, Palette.WHITE, Palette.GREY));
      }
    }
    for (TetherState tether : view.tethers()) {
      CargoMarks.addTether(tether, view, ahead, camera, screenWidth, screenHeight, out);
    }
  }

  /** How strongly a planet or a moon is filled: faint, so that its outline carries it. */
  static final float BODY_FILL = 0.07f;

  /** How many rings a body's soft rim has, and their gap in pixels at the reference height. */
  static final int RIM_RINGS = 3;

  private static final double RIM_STEP = 2.5;

  /** How strongly the innermost ring of the rim is drawn; each further one is fainter. */
  private static final float RIM_STRENGTH = 0.4f;

  /**
   * A body's soft rim (docs/adr/0100, style B's "atmosphere"): three rings just outside the
   * outline, each fainter than the one inside it, which the glow softens into a haze. It is drawn
   * on every planet and moon and lies close to the outline, so that it is not taken for the air
   * that some bodies have (FX_R04.30), whose shell is drawn in white to its top.
   */
  static void addRim(float x, float y, float radius, double scale, DrawList out) {
    for (int k = 1; k <= RIM_RINGS; k++) {
      float ring = radius + k * (float) (RIM_STEP * scale + radius * 0.012);
      out.add(new DrawList.Disc(x, y, ring, false, Palette.SOLID, RIM_STRENGTH / k));
    }
  }

  /** The length of a dash of a body's reach, in pixels at the reference height. */
  private static final double DASH = 10;

  /** How strongly the edge of a body's pull is drawn. */
  static final float REACH = 0.22f;

  /** The most dashes a body's reach is drawn with, however large it is on the screen. */
  private static final int MOST_DASHES = 400;

  /**
   * Where a body's pull ends (FX_R04.08): a faint circle of dashes, as long as the gaps between
   * them, in the colour of what is solid.
   */
  static void addReach(float x, float y, float radius, double scale, DrawList out) {
    int dashes =
        (int) Math.max(12, Math.min(MOST_DASHES, 2 * Math.PI * radius / (2 * DASH * scale)));
    int points = 4;
    for (int d = 0; d < dashes; d++) {
      double a0 = 2 * Math.PI * d / dashes;
      double a1 = a0 + Math.PI / dashes;
      float[] xy = new float[points * 2];
      for (int i = 0; i < points; i++) {
        double a = a0 + (a1 - a0) * i / (points - 1);
        xy[i * 2] = x + (float) (Math.cos(a) * radius);
        xy[i * 2 + 1] = y + (float) (Math.sin(a) * radius);
      }
      out.add(new DrawList.Polyline(xy, false, Palette.SOLID, REACH));
    }
  }

  /** The fewest pixels a container's or a mine's body is drawn across, at the reference height. */
  private static final double SMALLEST_EXPLOSIVE = 3;

  /** How many spikes a mine has. */
  private static final int MINE_SPIKES = 6;

  /**
   * An explosive container or a mine, by its shape (FX_R07.03.14, FX_R06.04.06). A container is a
   * yellow crate: a square with a cross. A mine is a red ball with spikes, with a faint ring where
   * a ship sets it off; an anchored mine stands on a short foot, so that it can be told from one
   * that falls.
   */
  private static void addExplosive(
      FreeBodyState free, float x, float y, CameraState camera, double scale, DrawList out) {
    float r = (float) Math.max(SMALLEST_EXPLOSIVE * scale, free.radius() * camera.zoom());
    if (free.kind() == FreeBodyState.Kind.CONTAINER) {
      float h = r * 0.8f;
      out.add(
          new DrawList.Polyline(
              new float[] {x - h, y - h, x + h, y - h, x + h, y + h, x - h, y + h},
              true,
              Palette.YELLOW,
              1f));
      out.add(
          new DrawList.Polyline(
              new float[] {x - h, y - h, x + h, y + h}, false, Palette.YELLOW, 0.7f));
      out.add(
          new DrawList.Polyline(
              new float[] {x - h, y + h, x + h, y - h}, false, Palette.YELLOW, 0.7f));
      return;
    }
    out.add(new DrawList.Disc(x, y, r, false, Palette.RED, 1f));
    for (int k = 0; k < MINE_SPIKES; k++) {
      double angle = 2 * Math.PI * k / MINE_SPIKES;
      float cos = (float) Math.cos(angle);
      float sin = (float) Math.sin(angle);
      out.add(
          new DrawList.Polyline(
              new float[] {x + cos * r, y + sin * r, x + cos * r * 1.7f, y + sin * r * 1.7f},
              false,
              Palette.RED,
              1f));
    }
    if (free.anchored()) {
      // A foot: a line down from the mine and a bar across its end; screen y grows upward.
      float foot = y - r * 2.6f;
      out.add(
          new DrawList.Polyline(
              new float[] {x, y - r * 1.7f, x, foot, x - r, foot, x + r, foot},
              false,
              Palette.RED,
              0.8f));
    }
    out.add(
        new DrawList.Disc(
            x, y, (float) (free.trigger() * camera.zoom()), false, Palette.RED, 0.15f));
  }

  /** How many rays a star has round its rim. */
  private static final int STAR_RAYS = 12;

  /** How long a star's rays are: a share of its radius, and at least these pixels. */
  private static final double RAY_SHARE = 0.35;

  private static final double SHORTEST_RAY = 4;

  /**
   * A star shines (FX_R07.03.02): it is filled bright, with rays round its rim, so that its shape
   * and not only its colour tells it from a planet; a faint ring shows where its heat ends, and the
   * edge of its pull is drawn as a planet's is.
   */
  private static void addStar(
      BodyState body,
      float x,
      float y,
      float radius,
      CameraState camera,
      double scale,
      DrawList out) {
    out.add(new DrawList.Disc(x, y, radius, true, Palette.YELLOW, 0.45f));
    out.add(new DrawList.Disc(x, y, radius, false, Palette.YELLOW, 1f));
    double ray = Math.max(SHORTEST_RAY * scale, radius * RAY_SHARE);
    for (int k = 0; k < STAR_RAYS; k++) {
      double angle = 2 * Math.PI * k / STAR_RAYS;
      float cos = (float) Math.cos(angle);
      float sin = (float) Math.sin(angle);
      float from = radius + (float) (scale * 2);
      float to = from + (float) ray;
      out.add(
          new DrawList.Polyline(
              new float[] {x + cos * from, y + sin * from, x + cos * to, y + sin * to},
              false,
              Palette.YELLOW,
              0.8f));
    }
    out.add(
        new DrawList.Disc(
            x, y, (float) (body.heatReach() * camera.zoom()), false, Palette.RED, 0.3f));
    addReach(x, y, (float) (body.range() * camera.zoom()), scale, out);
  }

  /** The predicted path: a faint line from the ship, with a mark where it runs into a body. */
  static void addPath(
      PredictedPath path,
      ShipState ship,
      double ahead,
      double fieldWidth,
      double fieldHeight,
      CameraState camera,
      int screenWidth,
      int screenHeight,
      double scale,
      Palette colour,
      DrawList out) {
    List<Vec2> points = path.points();
    double[] xs = new double[points.size() + 1];
    double[] ys = new double[points.size() + 1];
    xs[0] = ship.x() + ship.velocityX() * ahead;
    ys[0] = ship.y() + ship.velocityY() * ahead;
    for (int i = 0; i < points.size(); i++) {
      xs[i + 1] = points.get(i).x();
      ys[i + 1] = points.get(i).y();
    }
    addLine(xs, ys, fieldWidth, fieldHeight, camera, screenWidth, screenHeight, colour, 0.35f, out);
    if (!path.endsOn().isEmpty()) {
      out.add(
          new DrawList.Disc(
              camera.screenX(xs[xs.length - 1], screenWidth),
              camera.screenY(ys[ys.length - 1], screenHeight),
              (float) (5 * scale),
              false,
              Palette.RED,
              0.9f));
    }
  }

  /**
   * A line through points of the world, broken where it crosses a wrapping edge: a step longer than
   * half the field is the wrap, not a flight across the field, and is not drawn (flight lab W5,
   * round 2, D4).
   */
  static void addLine(
      double[] xs,
      double[] ys,
      double fieldWidth,
      double fieldHeight,
      CameraState camera,
      int screenWidth,
      int screenHeight,
      Palette colour,
      float strength,
      DrawList out) {
    int start = 0;
    for (int i = 1; i <= xs.length; i++) {
      boolean wraps =
          i < xs.length
              && (Math.abs(xs[i] - xs[i - 1]) > fieldWidth / 2
                  || Math.abs(ys[i] - ys[i - 1]) > fieldHeight / 2);
      if (i == xs.length || wraps) {
        if (i - start >= 2) {
          float[] xy = new float[(i - start) * 2];
          for (int k = start; k < i; k++) {
            xy[(k - start) * 2] = camera.screenX(xs[k], screenWidth);
            xy[(k - start) * 2 + 1] = camera.screenY(ys[k], screenHeight);
          }
          out.add(new DrawList.Polyline(xy, false, colour, strength));
        }
        start = i;
      }
    }
  }

  /**
   * The seam of a level whose edge wraps (FX_R07.05): the field's four sides as faint broken lines,
   * dashes as long as the gaps between them, in the colour and strength of a body's reach, so that
   * the player sees where the world goes round. Only the dashes on the screen are drawn.
   *
   * @param fieldWidth the field's width, in e
   * @param fieldHeight the field's height, in e
   * @param camera where the camera looks
   * @param screenWidth width of the screen in pixels
   * @param screenHeight height of the screen in pixels
   * @param scale the screen's size against the reference screen
   * @param out receives the dashes
   */
  static void addSeam(
      double fieldWidth,
      double fieldHeight,
      CameraState camera,
      int screenWidth,
      int screenHeight,
      double scale,
      DrawList out) {
    float left = camera.screenX(0, screenWidth);
    float right = camera.screenX(fieldWidth, screenWidth);
    float bottom = camera.screenY(0, screenHeight);
    float top = camera.screenY(fieldHeight, screenHeight);
    float dash = (float) (DASH * scale);
    for (float x : new float[] {left, right}) {
      if (x >= 0 && x <= screenWidth) {
        addDashes(true, x, bottom, top, screenHeight, dash, out);
      }
    }
    for (float y : new float[] {bottom, top}) {
      if (y >= 0 && y <= screenHeight) {
        addDashes(false, y, left, right, screenWidth, dash, out);
      }
    }
  }

  /**
   * Dashes along a straight line of the screen, upright or level, from one end to the other, those
   * between 0 and the screen's size.
   */
  private static void addDashes(
      boolean upright, float at, float from, float to, int size, float dash, DrawList out) {
    float step = 2 * dash;
    // The first dash on the screen, counted from the line's start so that the dashes stay put on
    // the field as the camera moves.
    float first = from + Math.max(0, (float) Math.floor((0 - dash - from) / step)) * step;
    for (float start = first; start < to && start <= size; start += step) {
      float a = Math.max(start, 0);
      float b = Math.min(Math.min(start + dash, to), size);
      if (b > a) {
        out.add(
            new DrawList.Polyline(
                upright ? new float[] {at, a, at, b} : new float[] {a, at, b, at},
                false,
                Palette.SOLID,
                REACH));
      }
    }
  }

  /** An arrow from a point, as long as a quantity is large, up to a longest length. */
  static void addArrow(
      float x,
      float y,
      double quantityX,
      double quantityY,
      double pixelsPerUnit,
      double scale,
      Palette colour,
      DrawList out) {
    double size = Math.hypot(quantityX, quantityY);
    double length = Math.min(size * pixelsPerUnit, LONGEST_ARROW) * scale;
    if (length < 2 * scale) {
      return;
    }
    float toX = x + (float) (quantityX / size * length);
    float toY = y + (float) (quantityY / size * length);
    addHeadedLine(x, y, toX, toY, scale, colour, 0.7f, out);
  }

  /** The gap between the dots along a springy wall's edges, in pixels at the reference height. */
  static final double SPRING_GAP = 10;

  /** Dots along every edge of a closed outline, a fixed gap apart on screen. */
  static void addSpringDots(float[] xy, double scale, DrawList out) {
    double gap = SPRING_GAP * scale;
    int corners = xy.length / 2;
    for (int i = 0; i < corners; i++) {
      float x0 = xy[i * 2];
      float y0 = xy[i * 2 + 1];
      float x1 = xy[(i + 1) % corners * 2];
      float y1 = xy[(i + 1) % corners * 2 + 1];
      double length = Math.hypot(x1 - x0, y1 - y0);
      int dots = (int) Math.min(400, length / gap);
      for (int d = 1; d < dots; d++) {
        double t = d / (double) dots;
        out.add(springDot((float) (x0 + (x1 - x0) * t), (float) (y0 + (y1 - y0) * t), scale));
      }
    }
  }

  /** One dot along a springy wall's edge (FX_R07.06). */
  static DrawList.Dot springDot(float x, float y, double scale) {
    return new DrawList.Dot(x, y, (float) (2 * scale), Palette.SOLID, 0.8f);
  }

  /**
   * The colour a wall's material is drawn in, in the world's picture: red for a wall that hurts
   * more than the standard (FX_R07.06).
   */
  static Palette wallColour(WallDef.Material material) {
    return material.damage() > 1 ? Palette.RED : Palette.SOLID;
  }

  static void addHeadedLine(
      float fromX,
      float fromY,
      float toX,
      float toY,
      double scale,
      Palette colour,
      float strength,
      DrawList out) {
    double angle = Math.atan2(toY - fromY, toX - fromX);
    double head = Math.min(ARROW_HEAD * scale, Math.hypot(toX - fromX, toY - fromY));
    float leftX = toX - (float) (Math.cos(angle - 0.5) * head);
    float leftY = toY - (float) (Math.sin(angle - 0.5) * head);
    float rightX = toX - (float) (Math.cos(angle + 0.5) * head);
    float rightY = toY - (float) (Math.sin(angle + 0.5) * head);
    out.add(
        new DrawList.Polyline(
            new float[] {fromX, fromY, toX, toY, leftX, leftY, toX, toY, rightX, rightY},
            false,
            colour,
            strength));
  }

  private static DrawList.Polyline shipOutline(
      ShipState ship,
      double ahead,
      CameraState camera,
      ShipDef shape,
      int screenWidth,
      int screenHeight,
      double enlarge) {
    double heading = ship.heading() + ship.turnRate() * ahead;
    double cos = Math.cos(heading);
    double sin = Math.sin(heading);
    double shipX = ship.x() + ship.velocityX() * ahead;
    double shipY = ship.y() + ship.velocityY() * ahead;
    List<Point> points = shape.shape();
    float[] xy = new float[points.size() * 2];
    for (int i = 0; i < points.size(); i++) {
      Point p = points.get(i);
      double px = p.x() * enlarge;
      double py = p.y() * enlarge;
      xy[i * 2] = camera.screenX(shipX + px * cos - py * sin, screenWidth);
      xy[i * 2 + 1] = camera.screenY(shipY + px * sin + py * cos, screenHeight);
    }
    return new DrawList.Polyline(xy, true, Palette.MINT, 1f);
  }
}
