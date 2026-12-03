package net.force2dev.fysix2.clientcore;

import java.util.LinkedHashMap;
import java.util.Map;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The scripted pilots of the shipped missions (docs/adr/0073): one for each file under {@code
 * assets/missions}. A mission without a script here fails {@code
 * ShippedMissionsTest.everyShippedMissionHasAScriptThatPlaysItThrough}, so a new mission cannot
 * ship unplayed.
 *
 * <p>A script chooses its manoeuvre from the goal the player is shown next and from the world, and
 * each manoeuvre flies from wherever the ship is. So a script wins from the start, and goes on from
 * wherever a test leaves the ship.
 */
final class MissionScripts {

  private MissionScripts() {}

  /** Makes a mission's pilot, anew for each run: a pilot remembers what it is doing. */
  @FunctionalInterface
  interface Script {
    MissionPilot pilot(MissionDef mission, LevelDef level);
  }

  /** Each shipped mission's script, by the mission's file. */
  static final Map<String, Script> SCRIPTS = scripts();

  private static Map<String, Script> scripts() {
    Map<String, Script> scripts = new LinkedHashMap<>();
    scripts.put("missions/ovningen.json", MissionScripts::ovningen);
    return scripts;
  }

  /**
   * Övningen: the six steps in the order the mission shows them. Shoot the target, fly into the
   * ring, stop in the square, hover over the pad, a lap round Klotet, and the sling past Järnklotet
   * through the speed gate.
   */
  static MissionPilot ovningen(MissionDef mission, LevelDef level) {
    Point ring = middle(level, "ringen");
    Point stop = middle(level, "stopprutan");
    Point hover = middle(level, "svävrutan");
    GateDef gate = gate(level, "fartporten");
    SpawnDef start = level.spawns().get(0);
    BodyDef iron = body(level, "Järnklotet");
    // The run starts just outside the body's pull, straight across it from the gate.
    double far = Math.hypot(gate.x() - iron.x(), gate.y() - iron.y());
    double out = iron.range() + 150;
    Sling sling =
        new Sling(
            iron.id(),
            new Point(
                iron.x() - (gate.x() - iron.x()) / far * out,
                iron.y() - (gate.y() - iron.y()) / far * out),
            new Point(gate.x(), gate.y()),
            iron.radius() * 1.6,
            null);
    return flight -> {
      if (!flight.flying()) {
        return;
      }
      switch (flight.goal()) {
        case "vrid" -> {
          FreeBodyState target = object(flight.view(), "måltavlan");
          if (target == null) {
            break;
          }
          // From where the mission starts the ship, or back there first: a shot does not reach
          // across the level.
          boolean near = flight.distanceTo(start.x(), start.y()) < 150;
          if (!near || flight.ship().speed() > 20) {
            flight.flyTo(start.x(), start.y(), 300, 0);
            break;
          }
          double aim = Math.atan2(target.y() - flight.ship().y(), target.x() - flight.ship().x());
          if (flight.turnTo(aim) < Math.toRadians(2)) {
            flight.fire();
          }
        }
        case "gasa" -> flight.flyTo(ring.x(), ring.y(), 300, 150);
        case "bromsa" -> flight.flyTo(stop.x(), stop.y(), 300, 0);
        case "sväva" -> flight.flyTo(hover.x(), hover.y(), 250, 0);
        case "bana" -> flight.orbit("Klotet", 400);
        case "slunga" -> sling.fly(flight);
        default -> {}
      }
    };
  }

  /** The middle of a zone of the level: the mean of its corners. */
  static Point middle(LevelDef level, String name) {
    ZoneDef zone = zone(level, name);
    double x = 0;
    double y = 0;
    for (Point point : zone.points()) {
      x += point.x() / zone.points().size();
      y += point.y() / zone.points().size();
    }
    return new Point(x, y);
  }

  static ZoneDef zone(LevelDef level, String name) {
    for (ZoneDef zone : level.zones()) {
      if (zone.id().equals(name)) {
        return zone;
      }
    }
    throw new AssertionError("the level has no zone " + name);
  }

  static GateDef gate(LevelDef level, String name) {
    for (GateDef gate : level.gates()) {
      if (gate.id().equals(name)) {
        return gate;
      }
    }
    throw new AssertionError("the level has no gate " + name);
  }

  static BodyDef body(LevelDef level, String name) {
    for (BodyDef body : level.bodies()) {
      if (body.id().equals(name)) {
        return body;
      }
    }
    throw new AssertionError("the level has no body " + name);
  }

  static MissionDef.Goal goal(MissionDef mission, String name) {
    for (MissionDef.Goal goal : mission.goals()) {
      if (goal.id().equals(name)) {
        return goal;
      }
    }
    throw new AssertionError("the mission has no goal " + name);
  }

  /** A loose object in the world by its name; null when it is not there. */
  static FreeBodyState object(WorldView view, String name) {
    for (int f = 0; f < view.freeBodyCount(); f++) {
      if (view.freeBody(f).id().equals(name)) {
        return view.freeBody(f);
      }
    }
    return null;
  }
}
