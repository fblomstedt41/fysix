package net.force2dev.fysix2.clientcore;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.internal.ShippedMatches;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.TurretState;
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
    scripts.put("missions/samlaren.json", MissionScripts::samlaren);
    scripts.put("missions/bargning.json", MissionScripts::bargning);
    scripts.put("missions/kometen.json", MissionScripts::kometen);
    scripts.put("missions/krokta-skott.json", MissionScripts::kroktaSkott);
    scripts.put("missions/rivningen.json", MissionScripts::rivningen);
    scripts.put("missions/tjuven.json", MissionScripts::tjuven);
    scripts.put("missions/belagringen.json", MissionScripts::belagringen);
    scripts.put("missions/flykten.json", MissionScripts::flykten);
    return scripts;
  }

  /**
   * Övningen: the six steps in the order the mission shows them. Shoot the target, fly into the
   * ring, stop in the square with the brake, hover over the pad, a lap round Klotet, and the sling
   * past Järnklotet through the speed gate.
   */
  static MissionPilot ovningen(MissionDef mission, LevelDef level) {
    Point ring = middle(level, "ringen");
    Point stop = middle(level, "stopprutan");
    ZoneDef square = zone(level, "stopprutan");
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
        case "bromsa" -> {
          // Into the square nose first at speed, and there the brake's key and nothing else: the
          // step's text says to use the brake, and the script does not turn round to stop.
          ShipState ship = flight.ship();
          double dx = stop.x() - ship.x();
          double dy = stop.y() - ship.y();
          double away = Math.hypot(dx, dy);
          double closing = (ship.velocityX() * dx + ship.velocityY() * dy) / away;
          double across = (ship.velocityX() * dy - ship.velocityY() * dx) / away;
          if (inside(square, ship.x() - 20, ship.y() - 20)
              && inside(square, ship.x() + 20, ship.y() + 20)) {
            flight.brake();
          } else if (away > 700) {
            flight.flyTo(stop.x(), stop.y(), 300, 250);
          } else if (closing < -20 || Math.abs(across) > 40) {
            // Going another way than to the square: the brake takes that off first.
            flight.brake();
          } else if (closing < 250) {
            flight.push(dx / away * flight.engine(), dy / away * flight.engine(), Flight.EXACT);
          } else {
            flight.turnTo(Math.atan2(dy, dx));
          }
        }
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
   * Flykten (docs/adr/0104, addendum): from wherever the ship is, full throttle with the nose at a
   * point beside the star's flank on the ship's side, 1.75 times the heat's reach from its centre,
   * until the ship is past the star; then at the middle of the system's edge. The star's pull bends
   * the run round its flank, and its sling bonus and the engine's higher limit near it carry the
   * ship out ahead of the world wave.
   */
  static MissionPilot flykten(MissionDef mission, LevelDef level) {
    BodyDef star = body(level, "Novan");
    Point edge = middle(level, "systemgränsen");
    double out = star.star().reach() * 1.75;
    return flight -> {
      if (!flight.flying()) {
        return;
      }
      ShipState ship = flight.ship();
      Point to = edge;
      if (ship.x() < star.x()) {
        to = new Point(star.x(), star.y() + (ship.y() >= star.y() ? out : -out));
      }
      flight.turnTo(Math.atan2(to.y() - ship.y(), to.x() - ship.x()));
      flight.thrust();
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
    // The frames the box has hung over the drop with the ship at rest: in open space a box can
    // swing round a ship that stands still for good, and a person lets go of it all the same.
    int[] hung = {0};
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
      boolean hanging = inside(drop, box.x(), box.y()) && flight.ship().speed() < 15;
      hung[0] = hanging ? hung[0] + 1 : 0;
      if (hanging && (Math.hypot(box.velocityX(), box.velocityY()) < 40 || hung[0] > 90)) {
        flight.tether();
      }
    };
  }

  /**
   * Samlaren: into an orbit through the ring of crystals, round until the ship holds what the goal
   * asks for and the lap is flown, then a wider and wider orbit until the giant's pull is weak, and
   * home.
   */
  static MissionPilot samlaren(MissionDef mission, LevelDef level) {
    BodyDef giant = body(level, "Dimjätten");
    Point home = middle(level, "basen");
    int asked = goal(mission, "kristallerna").count();
    // The ring is where most crystals lie: the radius most of them share.
    double ring = 0;
    int most = 0;
    for (PickupDef one : level.pickups()) {
      double radius = Math.rint(Math.hypot(one.x() - giant.x(), one.y() - giant.y()));
      int same = 0;
      for (PickupDef other : level.pickups()) {
        same +=
            Math.abs(Math.hypot(other.x() - giant.x(), other.y() - giant.y()) - radius) < 2 ? 1 : 0;
      }
      if (same > most) {
        most = same;
        ring = radius;
      }
    }
    double radius = ring;
    return flight -> {
      if (!flight.flying()) {
        return;
      }
      int held = level.pickups().size() - flight.view().pickups().size();
      boolean lap = flight.goal("varvet") != GoalStatus.State.PENDING;
      if (held < asked || !lap) {
        flight.orbit(giant.id(), radius);
        return;
      }
      ShipState ship = flight.ship();
      int index = flight.bodyIndex(giant.id());
      double pull = flight.view().pullFrom(index, ship.x(), ship.y());
      if (pull <= 0.5 * flight.engine()) {
        flight.flyTo(home.x(), home.y(), flight.softCap(), flight.softCap());
        return;
      }
      // Deep in the pull: on round the orbit until it points home, and then the engine that way,
      // so that the orbit opens toward the base.
      double hx = home.x() - ship.x();
      double hy = home.y() - ship.y();
      double far = Math.max(1, Math.hypot(hx, hy));
      double speed = Math.max(1, ship.speed());
      if ((ship.velocityX() * hx + ship.velocityY() * hy) / (far * speed) > 0.9) {
        flight.steer(hx / far * (speed + 200), hy / far * (speed + 200), 0.5, false);
      } else {
        flight.orbit(giant.id(), flight.distanceTo(giant.x(), giant.y()));
      }
    };
  }

  /**
   * Kometen: land on the comet beside the probe, hook the probe, lift, and carry it home to the
   * drop as Budet's box is carried. A probe that is not on the comet is fetched where it is.
   */
  static MissionPilot kometen(MissionDef mission, LevelDef level) {
    ZoneDef drop = zone(level, "lossplatsen");
    Point over = middle(level, "lossplatsen");
    return flight -> {
      FreeBodyState probe = object(flight.view(), "sonden");
      if (!flight.flying() || probe == null) {
        return;
      }
      ShipState ship = flight.ship();
      BodyState comet = flight.body("Kometen");
      double out = Math.atan2(ship.y() - comet.y(), ship.x() - comet.x());
      if (flight.goal("landa") == GoalStatus.State.PENDING) {
        // The spot: beside the probe where it lies on the comet, on the ship's side of it.
        double spot = out;
        if (Math.hypot(probe.x() - comet.x(), probe.y() - comet.y()) < comet.radius() + 40) {
          double lies = Math.atan2(probe.y() - comet.y(), probe.x() - comet.x());
          spot = lies + (Flight.wrap(out - lies) < 0 ? -1 : 1) * Math.toRadians(35);
        }
        flight.land(comet.id(), spot);
        return;
      }
      if (flight.holds(probe.id())) {
        if (ship.landed()) {
          flight.push(Math.cos(out), Math.sin(out), Flight.ROUGH);
          return;
        }
        flight.flyTo(over.x(), over.y(), 150, 0);
        if (inside(drop, probe.x(), probe.y())
            && ship.speed() < 15
            && Math.hypot(probe.velocityX(), probe.velocityY()) < 40) {
          flight.tether();
        }
        return;
      }
      if (ship.landed() && flight.distanceTo(probe.x(), probe.y()) < 70) {
        flight.tether();
      } else if (ship.landed()) {
        flight.push(Math.cos(out), Math.sin(out), Flight.ROUGH);
      } else {
        // From the side away from whatever pulls at it.
        double far = Math.hypot(probe.x() - comet.x(), probe.y() - comet.y());
        boolean onComet = far < comet.radius() + 60;
        double sx = onComet ? (probe.x() - comet.x()) / far : 0;
        double sy = onComet ? (probe.y() - comet.y()) / far : 1;
        flight.hook(probe, sx, sy);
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

  /**
   * Krökta skott: from a stand in the planet's shadow, shots bent round the planet onto the turret
   * behind it; its radar mast first, since the mission is over when the turret falls.
   */
  static MissionPilot kroktaSkott(MissionDef mission, LevelDef level) {
    CurvedFire fire =
        new CurvedFire(level, body(level, "Svartklotet"), MissionRun.weapon("cannon"));
    return flight -> {
      if (!flight.flying()) {
        return;
      }
      for (String name : List.of("radarmasten", "tornet")) {
        FreeBodyState target = object(flight.view(), name);
        if (target != null) {
          fire.fly(flight, target.x(), target.y());
          return;
        }
      }
    };
  }

  /**
   * Rivningen: first the guard turret, fired at from beside its field of view, on a way there that
   * keeps out of its fire; then a bomb at the wall the first barrel stands behind, from as far as a
   * bomb flies; and away from the blast, on the afterburner.
   */
  static MissionPilot rivningen(MissionDef mission, LevelDef level) {
    WeaponDef cannon = MissionRun.weapon("cannon");
    WeaponDef bomb = MissionRun.weapon("bomb");
    // How near a bomb's blast sets an explosive off: where its wave still has the impulse.
    double trigger =
        bomb.blastReach()
            * (1
                - ShippedMatches.tuning(MissionRun.shipped()).value("explosive.waveTrigger")
                    / bomb.blastImpulse());
    SpawnDef start = level.spawns().get(0);
    FireStand fire = new FireStand();
    Point[] blind = {null};
    Point[] stand = {null};
    Point[] next = {null};
    int[] frame = {0};
    int[] away = {0};
    return flight -> {
      FreeBodyState fuse = object(flight.view(), "tunna-1");
      if (!flight.flying() || fuse == null) {
        return;
      }
      if (away[0] > 0) {
        // The bomb is on its way: back from the blast that follows, and, once the nose points
        // away, on the afterburner until the ship flies as fast as the engine takes it.
        away[0]--;
        flight.flyTo(start.x(), start.y(), flight.softCap(), 0);
        ShipState ship = flight.ship();
        double back = Math.atan2(start.y() - ship.y(), start.x() - ship.x());
        boolean nose = Math.abs(Flight.wrap(back - ship.heading())) < Flight.ROUGH;
        if (nose && ship.speed() < flight.softCap() - 60) {
          flight.afterburner();
        }
        return;
      }
      TurretState turret = null;
      for (int t = 0; t < flight.view().turretCount(); t++) {
        if (!flight.view().turret(t).destroyed()) {
          turret = flight.view().turret(t);
        }
      }
      if (turret != null && blind[0] == null) {
        blind[0] = Sights.blindStand(flight, level, cannon, turret);
      }
      boolean gunnery = turret != null && blind[0] != null;
      Point goal = gunnery ? blind[0] : stand[0];
      if (goal == null) {
        stand[0] = bombStand(flight, fuse, bomb, trigger);
        goal = stand[0];
      }
      if (goal == null) {
        return;
      }
      if (frame[0]++ % 20 == 0 || next[0] == null) {
        next[0] = Sights.wayTo(flight, level, cannon, goal.x(), goal.y());
      }
      if (!next[0].equals(goal)) {
        flight.flyTo(next[0].x(), next[0].y(), 400, 250);
      } else if (gunnery) {
        fire.fly(flight, goal, turret.x(), turret.y(), cannon, 5);
      } else if (flight.distanceTo(goal.x(), goal.y()) > 8 || flight.ship().speed() > 4) {
        flight.flyTo(goal.x(), goal.y(), 300, 0);
      } else if (flight.rounds(1) > 0
          && flight.turnTo(Math.atan2(fuse.y() - goal.y(), fuse.x() - goal.x()))
              < Math.toRadians(1.5)) {
        flight.fireSecond();
        away[0] = 300;
      }
    };
  }

  /**
   * Belägringen: the mother ship part by part (docs/adr/0084), from stands out of its turrets'
   * reach; the fighters it launches are shot first ({@link Siege}).
   */
  static MissionPilot belagringen(MissionDef mission, LevelDef level) {
    return new Siege(MissionRun.weapon("cannon"));
  }

  /**
   * Tjuven: a run-up where no guard hears the engine, let go so that the path ahead, bent by the
   * planet, ends in the vault; and then nothing, all the way in.
   */
  static MissionPilot tjuven(MissionDef mission, LevelDef level) {
    Glide glide = new Glide(level, goal(mission, "ohörd"), zone(level, "valvet"));
    return glide::fly;
  }

  /**
   * Where to let a bomb go at an explosive behind a wall, so that it bursts on the wall within the
   * reach at which its blast sets the explosive off: straight out through the wall from the
   * explosive, three quarters of a bomb's flight from the wall's far side; the nearest to the ship
   * of such places. Null when no wall is thin and near enough.
   */
  static Point bombStand(Flight flight, FreeBodyState explosive, WeaponDef bomb, double trigger) {
    Point best = null;
    double least = Double.MAX_VALUE;
    for (int k = 0; k < 24; k++) {
      double ux = Math.cos(Math.toRadians(k * 15));
      double uy = Math.sin(Math.toRadians(k * 15));
      boolean crossed = false;
      double out = -1;
      for (double d = 5; d <= trigger * 0.85 && out < 0; d += 5) {
        if (Sights.inWall(flight.view(), explosive.x() + ux * d, explosive.y() + uy * d)) {
          crossed = true;
        } else if (crossed) {
          out = d;
        }
      }
      double far = out + bomb.muzzleSpeed() * bomb.life() * 0.75;
      double x = explosive.x() + ux * far;
      double y = explosive.y() + uy * far;
      if (out > 0
          && flight.distanceTo(x, y) < least
          && Sights.open(
              flight.view(),
              x,
              y,
              explosive.x() + ux * (out + 2),
              explosive.y() + uy * (out + 2))) {
        least = flight.distanceTo(x, y);
        best = new Point(x, y);
      }
    }
    return best;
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

  /** Tells whether a point is inside a zone of any shape: its outline is crossed an odd time. */
  static boolean within(ZoneDef zone, double x, double y) {
    boolean inside = false;
    List<Point> points = zone.points();
    for (int a = 0, b = points.size() - 1; a < points.size(); b = a++) {
      Point p = points.get(a);
      Point q = points.get(b);
      if ((p.y() > y) != (q.y() > y)
          && x < (q.x() - p.x()) * (y - p.y()) / (q.y() - p.y()) + p.x()) {
        inside = !inside;
      }
    }
    return inside;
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
