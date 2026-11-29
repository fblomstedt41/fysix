package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;

/** The sandbox's commands: putting out loose objects and setting off explosions (FX_R09.13). */
final class Sandbox {

  private final LevelDef level;
  private final Walls walls;
  private final Bodies bodies;
  private final Ships ships;
  private final FreeBodies free;

  Sandbox(LevelDef level, Walls walls, Bodies bodies, Ships ships, FreeBodies free) {
    this.level = level;
    this.walls = walls;
    this.bodies = bodies;
    this.ships = ships;
    this.free = free;
  }

  /** Says why a loose object cannot be put at a point, or an empty text when it can. */
  String placementProblem(double x, double y, double radius) {
    if (free.full()) {
      return "the world already holds " + free.count + " loose objects";
    }
    if (!Double.isFinite(x) || !Double.isFinite(y) || !(radius > 0)) {
      return "a loose object needs a place and a radius greater than zero";
    }
    if (x < 0 || y < 0 || x > level.width() || y > level.height()) {
      return "outside the playing field";
    }
    if (walls.contains(x, y) || walls.distanceToNearestEdge(x, y) < radius) {
      return "in or touching a wall";
    }
    for (int b = 0; b < bodies.count; b++) {
      double dx = bodies.x[b] - x;
      double dy = bodies.y[b] - y;
      double reach = bodies.defs[b].radius() + radius;
      if (dx * dx + dy * dy < reach * reach) {
        return "inside the body '" + bodies.defs[b].id() + "'";
      }
    }
    return "";
  }

  /**
   * Says what is wrong with a sandbox command, given how many objects earlier commands of the same
   * step will have put out; an empty text when it can be carried out.
   */
  String spawnProblem(Command.SpawnFreeBody spawn, int spawnsBefore) {
    if (free.count + spawnsBefore >= SimConstants.MAX_FREE_BODIES) {
      return "the world already holds " + SimConstants.MAX_FREE_BODIES + " loose objects";
    }
    if (!Double.isFinite(spawn.velocityX())
        || !Double.isFinite(spawn.velocityY())
        || !(spawn.mass() > 0)
        || !Double.isFinite(spawn.mass())) {
      return "a loose object needs a finite velocity and a mass greater than zero";
    }
    String place = placementProblem(spawn.x(), spawn.y(), spawn.radius());
    return place.isEmpty() ? "" : "cannot put an object there: " + place;
  }

  static String explodeProblem(Command.Explode blast) {
    boolean sound =
        Double.isFinite(blast.x())
            && Double.isFinite(blast.y())
            && Double.isFinite(blast.push())
            && blast.push() >= 0
            && Double.isFinite(blast.radius())
            && blast.radius() > 0;
    return sound ? "" : "an explosion needs a place, a push that is not negative and a reach";
  }

  void spawn(Command.SpawnFreeBody spawn) {
    free.make(
        spawn.x(), spawn.y(), spawn.velocityX(), spawn.velocityY(), spawn.radius(), spawn.mass());
  }

  /** Pushes every ship and loose object within reach straight away from the centre. */
  void explode(Command.Explode blast, long now, List<SimEvent> out) {
    for (int i = 0; i < ships.count; i++) {
      double dx = ships.x[i] - blast.x();
      double dy = ships.y[i] - blast.y();
      double distance = StrictMath.sqrt(dx * dx + dy * dy);
      if (distance < blast.radius() && distance > 0) {
        double push = blast.push() * (1 - distance / blast.radius());
        // A landed ship is blown off what it sat on, keeping that surface's velocity.
        ships.landedOn[i] = Ships.NOT_LANDED;
        ships.vx[i] += dx / distance * push;
        ships.vy[i] += dy / distance * push;
      }
    }
    for (int i = 0; i < free.count; i++) {
      double dx = free.x[i] - blast.x();
      double dy = free.y[i] - blast.y();
      double distance = StrictMath.sqrt(dx * dx + dy * dy);
      if (distance < blast.radius() && distance > 0) {
        double push = blast.push() * (1 - distance / blast.radius());
        free.vx[i] += dx / distance * push;
        free.vy[i] += dy / distance * push;
      }
    }
    out.add(new SimEvent.Exploded(now, blast.x(), blast.y(), blast.radius(), blast.push()));
  }
}
