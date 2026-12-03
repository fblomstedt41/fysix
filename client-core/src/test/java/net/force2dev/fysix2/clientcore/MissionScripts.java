package net.force2dev.fysix2.clientcore;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The scripted pilots of the shipped missions (docs/adr/0073): one for each file under {@code
 * assets/missions}. A mission without a script here fails {@code
 * ShippedMissionsTest.everyShippedMissionHasAScriptThatPlaysItThrough}, so a new mission cannot
 * ship unplayed.
 *
 * <p>A script chooses its manoeuvre from the goal the player is shown next and from the world, and
 * each manoeuvre flies from wherever the ship is. So a script wins from the start, and goes on from
 * wherever the chaos run leaves the ship.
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
    scripts.put("missions/slungan.json", MissionScripts::slungan);
    scripts.put("missions/snalskjuts.json", MissionScripts::snalskjuts);
    scripts.put("missions/budet.json", MissionScripts::budet);
    scripts.put("missions/bogseringen.json", MissionScripts::bogseringen);
    scripts.put("missions/bargning.json", MissionScripts::bargning);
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

  /**
   * Slungan: wait at the start until the moon is on its way past the gate, pass close behind it
   * with the engine on, and go on through the gate.
   */
  static MissionPilot slungan(MissionDef mission, LevelDef level) {
    GateDef gate = gate(level, "fartporten");
    BodyDef moon = body(level, "Månen");
    BodyDef hub = body(level, moon.orbit().around());
    Sling sling =
        new Sling(
            moon.id(),
            new Point(level.spawns().get(0).x(), level.spawns().get(0).y()),
            new Point(gate.x(), gate.y()),
            moon.radius() * 1.8,
            new Point(hub.x(), hub.y()));
    return flight -> {
      if (flight.flying()) {
        sling.fly(flight);
      }
    };
  }

  /**
   * Snålskjuts: a push sideways until the path ahead clears the giant, then nothing until the ship
   * is nearest it, and there the rest of what the goal lets it burn, the way it flies.
   */
  static MissionPilot snalskjuts(MissionDef mission, LevelDef level) {
    double budget = goal(mission, "leden").fuelLimit();
    int[] frame = {0};
    double[] nearest = {0, 0};
    return flight -> {
      if (!flight.flying()) {
        return;
      }
      ShipState ship = flight.ship();
      BodyState giant = flight.body("Jätten");
      double rx = ship.x() - giant.x();
      double ry = ship.y() - giant.y();
      double r = Math.hypot(rx, ry);
      double burnt = flight.view().mission().fuel();
      if (frame[0]++ % 6 == 0) {
        // Where the path ahead comes nearest the giant, and when, with the engine off.
        PredictedPath path =
            flight
                .view()
                .predictPath(ship.x(), ship.y(), ship.velocityX(), ship.velocityY(), 45, 450);
        nearest[0] = path.endsOn().isEmpty() ? r : 0;
        nearest[1] = 0;
        for (int p = 0; p < path.points().size() && path.endsOn().isEmpty(); p++) {
          Vec2 point = path.points().get(p);
          double d = Math.hypot(point.x() - giant.x(), point.y() - giant.y());
          if (d < nearest[0]) {
            nearest[0] = d;
            nearest[1] = (p + 1) * path.secondsBetween();
          }
        }
      }
      boolean falling = rx * ship.velocityX() + ry * ship.velocityY() <= 0;
      double left = budget - 0.1 - burnt;
      if (falling && nearest[0] < giant.radius() * 1.3 && burnt < budget * 0.45) {
        // The push sideways: the way it already goes round, counter-clockwise from rest.
        double way = rx * ship.velocityY() - ry * ship.velocityX() < -r ? -1 : 1;
        flight.push(way * -ry / r * flight.engine(), way * rx / r * flight.engine(), Flight.EXACT);
      } else if (ship.speed() > 1) {
        // The nose the way it flies; the rest is burnt about the nearest point.
        double off = flight.turnTo(Math.atan2(ship.velocityY(), ship.velocityX()));
        boolean near = !falling || nearest[1] <= left / 2;
        if (near && left > 0 && off < Flight.EXACT && r < giant.range()) {
          flight.push(ship.velocityX(), ship.velocityY(), Flight.EXACT);
        }
      }
    };
  }

  /**
   * Budet: to the box and hook it, round the planet to the drop at a gentle speed, stop there, and
   * let go when the box hangs over the drop.
   */
  static MissionPilot budet(MissionDef mission, LevelDef level) {
    ZoneDef drop = zone(level, "lossplatsen");
    Point over = middle(level, "lossplatsen");
    return flight -> {
      FreeBodyState box = object(flight.view(), "lådan");
      if (!flight.flying() || box == null) {
        return;
      }
      boolean held =
          flight.view().tethers().stream().anyMatch(tether -> tether.cargo().equals(box.id()));
      if (!held) {
        // Beside the box, above it, at rest: within the tether's reach.
        flight.flyTo(box.x(), box.y() + 50, 200, 0);
        if (flight.distanceTo(box.x(), box.y()) < 65 && flight.ship().speed() < 15) {
          flight.tether();
        }
        return;
      }
      flight.flyTo(over.x(), over.y(), 150, 0);
      if (inside(drop, box.x(), box.y())
          && flight.ship().speed() < 15
          && Math.hypot(box.velocityX(), box.velocityY()) < 40) {
        flight.tether();
      }
    };
  }

  /**
   * Bärgning: the capsule nearest the star first. Beside it on the side away from the star, at its
   * own speed, hook it, haul it out to the sick bay and let go of it there; then the next.
   */
  static MissionPilot bargning(MissionDef mission, LevelDef level) {
    BodyDef star = body(level, "Härden");
    int[] turn = {0};
    return flight -> {
      if (flight.flying()) {
        fetch(flight, level, "lasarettet", "kapslarna", star.x(), star.y(), 300, true, turn);
      }
    };
  }

  /**
   * Bogseringen: to the wreck, beside it on the side away from the planet, hook it, and haul it to
   * the yard with the rope minded: the wreck is heavier than the ship.
   */
  static MissionPilot bogseringen(MissionDef mission, LevelDef level) {
    BodyDef planet = body(level, "Blyklotet");
    int[] turn = {0};
    return flight -> {
      if (flight.flying()) {
        fetch(flight, level, "varvet", "vraket", planet.x(), planet.y(), 160, true, turn);
      }
    };
  }

  /**
   * Fetches the level's cargo to a zone, one at a time, the one nearest a body first: beside it on
   * the side away from the body, at its own velocity, hooked, hauled to the zone with the rope
   * minded, and let go of once it is well inside. A cargo that lies in the zone without having been
   * left there is hooked and left; which of those in the zone it is cannot be seen, so they are
   * tried in turn.
   *
   * @param nearestFirst true for the script's order; false for the cargo farthest from the body
   *     first, which a test flies to show that the order matters
   * @param turn what the pilot remembers between frames: how many cargo it has let go of in the
   *     zone
   */
  static void fetch(
      Flight flight,
      LevelDef level,
      String zoneName,
      String goalName,
      double bodyX,
      double bodyY,
      double cruise,
      boolean nearestFirst,
      int[] turn) {
    ZoneDef zone = zone(level, zoneName);
    Point over = middle(level, zoneName);
    FreeBodyState held = null;
    FreeBodyState next = null;
    List<FreeBodyState> lying = new ArrayList<>();
    for (CargoDef cargo : level.cargo()) {
      FreeBodyState thing = object(flight.view(), cargo.id());
      if (thing == null) {
        continue;
      }
      if (flight.holds(cargo.id())) {
        held = thing;
      } else if (inside(zone, thing.x(), thing.y())) {
        lying.add(thing);
      } else if (next == null
          || nearestFirst
              == Math.hypot(thing.x() - bodyX, thing.y() - bodyY)
                  < Math.hypot(next.x() - bodyX, next.y() - bodyY)) {
        next = thing;
      }
    }
    if (held != null) {
      flight.mind(held);
      // No braking on the way in: the zone's own drag stops what is left there.
      flight.flyTo(over.x(), over.y(), cruise, cruise);
      if (deepInside(zone, held.x(), held.y(), 120) && flight.tether()) {
        turn[0]++;
      }
      return;
    }
    int left = 0;
    for (GoalStatus goal : flight.view().mission().goals()) {
      if (goal.id().equals(goalName)) {
        left = (int) Math.rint(goal.amount());
      }
    }
    if (next == null && lying.size() > left) {
      // One in the zone was not left there: thrown in, or let go of by a rope that broke.
      next = lying.get(turn[0] % lying.size());
    }
    if (next == null) {
      flight.flyTo(over.x(), over.y(), 200, 0);
      return;
    }
    double far = Math.max(1, Math.hypot(next.x() - bodyX, next.y() - bodyY));
    flight.hook(next, (next.x() - bodyX) / far, (next.y() - bodyY) / far);
  }

  /** Tells whether a point is inside a zone whose sides lie along the axes, by a margin. */
  static boolean deepInside(ZoneDef zone, double x, double y, double margin) {
    return inside(zone, x - margin, y - margin)
        && inside(zone, x + margin, y - margin)
        && inside(zone, x - margin, y + margin)
        && inside(zone, x + margin, y + margin);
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

  /** Tells whether a point is inside a zone whose sides lie along the axes. */
  static boolean inside(ZoneDef zone, double x, double y) {
    double x0 = Double.MAX_VALUE;
    double y0 = Double.MAX_VALUE;
    double x1 = -Double.MAX_VALUE;
    double y1 = -Double.MAX_VALUE;
    for (Point point : zone.points()) {
      x0 = Math.min(x0, point.x());
      y0 = Math.min(y0, point.y());
      x1 = Math.max(x1, point.x());
      y1 = Math.max(y1, point.y());
    }
    return x > x0 && x < x1 && y > y0 && y < y1;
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
