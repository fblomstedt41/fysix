package net.force2dev.fysix2.editorcore.internal;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.editorcore.api.Snapping;
import net.force2dev.fysix2.format.api.AtmosphereDef;
import net.force2dev.fysix2.format.api.BallDef;
import net.force2dev.fysix2.format.api.BaseDef;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.format.api.ContainerDef;
import net.force2dev.fysix2.format.api.CrystalDef;
import net.force2dev.fysix2.format.api.DecorDef;
import net.force2dev.fysix2.format.api.DoorDef;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.FlagDef;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.GravityPointDef;
import net.force2dev.fysix2.format.api.HoldZoneDef;
import net.force2dev.fysix2.format.api.MineDef;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.PathDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.StarDef;
import net.force2dev.fysix2.format.api.TurretDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.WormholeDef;
import net.force2dev.fysix2.format.api.ZoneDef;

/**
 * Moves, turns, scales and mirrors the objects of a level (FX_R11.04, FX_R11.10). Places and
 * corners follow the transform; directions are turned or mirrored; sizes are scaled; strengths and
 * masses are kept. A body's orbit follows its body.
 */
public final class Transforms {

  private final Map<String, BodyDef> bodies = new LinkedHashMap<>();
  private final Collection<String> moving;

  /**
   * Prepares to transform some of a level's objects.
   *
   * @param allBodies every body of the level, before the transform
   * @param moving the names of the bodies transformed together; a moon whose body is among them
   *     keeps its place relative to it
   */
  public Transforms(List<BodyDef> allBodies, Collection<String> moving) {
    for (BodyDef body : allBodies) {
      bodies.putIfAbsent(body.id(), body);
    }
    this.moving = moving;
  }

  /**
   * Transforms one object.
   *
   * @param def the object, a record of the level format
   * @param t the transform
   * @return the transformed object; its name is kept
   */
  public Record apply(Record def, Affine t) {
    double s = t.scale();
    return switch (def) {
      case WallDef wall -> RecordFields.copy(wall, changes("points", polygon(wall.points(), t)));
      case ZoneDef zone ->
          RecordFields.copy(
              zone,
              changes(
                  "points",
                  polygon(zone.points(), t),
                  "gravity",
                  t.direction(zone.gravity()),
                  "current",
                  t.direction(zone.current())));
      case BodyDef body -> body(body, t);
      case FreeBodyDef free -> {
        Point velocity = t.direction(new Point(free.velocityX(), free.velocityY()));
        List<Point> shape = new ArrayList<>();
        for (Point p : free.shape()) {
          shape.add(t.shape(p));
        }
        yield RecordFields.copy(
            free,
            changes(
                "x",
                t.x(free.x(), free.y()),
                "y",
                t.y(free.x(), free.y()),
                "velocityX",
                velocity.x(),
                "velocityY",
                velocity.y(),
                "radius",
                free.radius() * s,
                "shape",
                ordered(shape, t)));
      }
      case SpawnDef spawn ->
          RecordFields.copy(
              spawn,
              changes(
                  "x",
                  t.x(spawn.x(), spawn.y()),
                  "y",
                  t.y(spawn.x(), spawn.y()),
                  "headingDegrees",
                  t.angle(spawn.headingDegrees())));
      case GravityPointDef point ->
          RecordFields.copy(
              point,
              changes(
                  "x",
                  t.x(point.x(), point.y()),
                  "y",
                  t.y(point.x(), point.y()),
                  "coreRadius",
                  point.coreRadius() * s,
                  "range",
                  point.range() * s));
      case WormholeDef mouth ->
          RecordFields.copy(
              mouth,
              changes(
                  "x",
                  t.x(mouth.x(), mouth.y()),
                  "y",
                  t.y(mouth.x(), mouth.y()),
                  "radius",
                  mouth.radius() * s));
      case PadDef pad ->
          RecordFields.copy(
              pad,
              changes(
                  "x",
                  t.x(pad.x(), pad.y()),
                  "y",
                  t.y(pad.x(), pad.y()),
                  "width",
                  pad.width() * s));
      case GateDef gate ->
          RecordFields.copy(
              gate,
              changes(
                  "x",
                  t.x(gate.x(), gate.y()),
                  "y",
                  t.y(gate.x(), gate.y()),
                  "directionDegrees",
                  t.angle(gate.directionDegrees()),
                  "width",
                  gate.width() * s));
      case TurretDef turret ->
          RecordFields.copy(
              turret,
              changes(
                  "x",
                  t.x(turret.x(), turret.y()),
                  "y",
                  t.y(turret.x(), turret.y()),
                  "directionDegrees",
                  t.angle(turret.directionDegrees())));
      case PickupDef pickup ->
          RecordFields.copy(
              pickup, changes("x", t.x(pickup.x(), pickup.y()), "y", t.y(pickup.x(), pickup.y())));
      case ContainerDef container ->
          RecordFields.copy(
              container,
              changes(
                  "x",
                  t.x(container.x(), container.y()),
                  "y",
                  t.y(container.x(), container.y()),
                  "radius",
                  container.radius() * s));
      case MineDef mine ->
          RecordFields.copy(
              mine,
              changes(
                  "x",
                  t.x(mine.x(), mine.y()),
                  "y",
                  t.y(mine.x(), mine.y()),
                  "trigger",
                  mine.trigger() * s));
      case EnemyDef enemy ->
          RecordFields.copy(
              enemy,
              changes(
                  "x",
                  t.x(enemy.x(), enemy.y()),
                  "y",
                  t.y(enemy.x(), enemy.y()),
                  "headingDegrees",
                  t.angle(enemy.headingDegrees())));
      case MotherShipDef mother ->
          RecordFields.copy(
              mother,
              changes(
                  "x",
                  t.x(mother.x(), mother.y()),
                  "y",
                  t.y(mother.x(), mother.y()),
                  "headingDegrees",
                  t.angle(mother.headingDegrees())));
      // A door's ends follow the transform; it keeps its width, so that a door scaled up is a
      // longer slab of the same wall.
      case DoorDef door ->
          RecordFields.copy(
              door,
              changes(
                  "x",
                  t.x(door.x(), door.y()),
                  "y",
                  t.y(door.x(), door.y()),
                  "toX",
                  t.x(door.toX(), door.toY()),
                  "toY",
                  t.y(door.toX(), door.toY())));
      case CargoDef cargo ->
          RecordFields.copy(
              cargo,
              changes(
                  "x",
                  t.x(cargo.x(), cargo.y()),
                  "y",
                  t.y(cargo.x(), cargo.y()),
                  "radius",
                  cargo.radius() * s));
      case FlagDef flag ->
          RecordFields.copy(
              flag,
              changes(
                  "x",
                  t.x(flag.x(), flag.y()),
                  "y",
                  t.y(flag.x(), flag.y()),
                  "radius",
                  flag.radius() * s));
      case BallDef ball ->
          RecordFields.copy(
              ball,
              changes(
                  "x",
                  t.x(ball.x(), ball.y()),
                  "y",
                  t.y(ball.x(), ball.y()),
                  "radius",
                  ball.radius() * s));
      case CrystalDef crystal ->
          RecordFields.copy(
              crystal,
              changes(
                  "x",
                  t.x(crystal.x(), crystal.y()),
                  "y",
                  t.y(crystal.x(), crystal.y()),
                  "radius",
                  crystal.radius() * s));
      case BaseDef base ->
          RecordFields.copy(
              base,
              changes(
                  "x",
                  t.x(base.x(), base.y()),
                  "y",
                  t.y(base.x(), base.y()),
                  "radius",
                  base.radius() * s));
      case HoldZoneDef zone ->
          RecordFields.copy(
              zone,
              changes(
                  "x",
                  t.x(zone.x(), zone.y()),
                  "y",
                  t.y(zone.x(), zone.y()),
                  "inner",
                  zone.inner() * s,
                  "outer",
                  zone.outer() * s));
      case PathDef path -> {
        // A path keeps its order when it is mirrored: its image is flown the mirrored way.
        List<Point> points = new ArrayList<>();
        for (Point p : path.points()) {
          points.add(t.apply(p));
        }
        yield RecordFields.copy(path, changes("points", points));
      }
      case DecorDef decor -> {
        // Decor is its points; its depth, colour and strength are kept (docs/adr/0106).
        List<Point> points = new ArrayList<>();
        for (Point p : decor.points()) {
          points.add(t.apply(p));
        }
        yield RecordFields.copy(decor, changes("points", points));
      }
      default -> throw new IllegalArgumentException("not an object of a level: " + def.getClass());
    };
  }

  private BodyDef body(BodyDef body, Affine t) {
    double s = t.scale();
    OrbitDef orbit = body.orbit();
    OrbitDef moved = orbit;
    if (orbit != null) {
      double period = t.flips() ? -orbit.periodSeconds() : orbit.periodSeconds();
      if (orbit.around() == null) {
        moved =
            new OrbitDef(
                null,
                t.x(orbit.centerX(), orbit.centerY()),
                t.y(orbit.centerX(), orbit.centerY()),
                orbit.radius() * s,
                period,
                t.angle(orbit.phaseDegrees()));
      } else if (moving.contains(orbit.around())) {
        moved =
            new OrbitDef(
                orbit.around(),
                orbit.centerX(),
                orbit.centerY(),
                orbit.radius() * s,
                period,
                t.angle(orbit.phaseDegrees()));
      } else if (bodies.containsKey(orbit.around())) {
        // The body it circles stays: it goes on circling it from its new place.
        Point centre = atTimeZero(orbit.around());
        Point now = t.apply(atTimeZero(body.id()));
        double dx = now.x() - centre.x();
        double dy = now.y() - centre.y();
        moved =
            new OrbitDef(
                orbit.around(),
                orbit.centerX(),
                orbit.centerY(),
                StrictMath.sqrt(dx * dx + dy * dy),
                period,
                StrictMath.toDegrees(StrictMath.atan2(dy, dx)));
      }
    }
    return RecordFields.copy(
        body,
        changes(
            "x",
            t.x(body.x(), body.y()),
            "y",
            t.y(body.x(), body.y()),
            "radius",
            body.radius() * s,
            "range",
            body.range() * s,
            "orbit",
            moved,
            "star",
            body.star() == null ? null : new StarDef(body.star().heat(), body.star().reach() * s),
            "atmosphere",
            body.atmosphere() == null
                ? null
                : new AtmosphereDef(body.atmosphere().height() * s, body.atmosphere().drag())));
  }

  /**
   * Where a body is at game time zero, as its orbit says: its centre when it stands still, a point
   * on its circle when it moves. A body that circles a missing body, or circles in a ring of
   * bodies, is taken to be at its own x and y.
   *
   * @param name the body's name
   * @return its centre at time zero
   */
  public Point atTimeZero(String name) {
    BodyDef body = bodies.get(name);
    double x = 0;
    double y = 0;
    for (int depth = 0; depth <= bodies.size(); depth++) {
      OrbitDef orbit = body.orbit();
      if (orbit == null) {
        return new Point(Snapping.tidy(x + body.x()), Snapping.tidy(y + body.y()));
      }
      double phase = StrictMath.toRadians(orbit.phaseDegrees());
      x += orbit.radius() * StrictMath.cos(phase);
      y += orbit.radius() * StrictMath.sin(phase);
      if (orbit.around() == null) {
        return new Point(Snapping.tidy(x + orbit.centerX()), Snapping.tidy(y + orbit.centerY()));
      }
      body = bodies.get(orbit.around());
      if (body == null) {
        break;
      }
    }
    BodyDef own = bodies.get(name);
    return new Point(own.x(), own.y());
  }

  private static List<Point> polygon(List<Point> points, Affine t) {
    List<Point> moved = new ArrayList<>();
    for (Point p : points) {
      moved.add(t.apply(p));
    }
    return ordered(moved, t);
  }

  /** A mirrored polygon is listed backwards, so that it goes round the same way as before. */
  private static List<Point> ordered(List<Point> points, Affine t) {
    if (t.flips()) {
      List<Point> reversed = new ArrayList<>(points);
      Collections.reverse(reversed);
      return reversed;
    }
    return points;
  }

  private static Map<String, Object> changes(Object... pairs) {
    Map<String, Object> changes = new LinkedHashMap<>();
    for (int i = 0; i < pairs.length; i += 2) {
      changes.put((String) pairs[i], pairs[i + 1]);
    }
    return changes;
  }
}
