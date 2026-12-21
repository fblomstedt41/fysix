package net.force2dev.fysix2.ai.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.BaseDef;
import net.force2dev.fysix2.format.api.BotsDef;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.FlagStatus;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.TeamStatus;
import net.force2dev.fysix2.sim.api.TetherState;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.sim.api.ZoneStatus;

/**
 * The duel bot's tasks in the team modes (FX_R09.01.05–.09, docs/adr/0081), in the place of its
 * hunt: the fourth of its priorities, "do the task or attack" (FX_R12.02, docs/adr/0063). The first
 * three, keeping out of a crash, dodging fire and refuelling, stay the bot's own and come first. It
 * flies by the bot's own ways of flying ({@link Flier}).
 */
final class TeamTasks {

  private TeamTasks() {}

  /** What the team tasks ask of the bot that flies: its values, its target and how it flies. */
  interface Flier {

    /** How every bot flies. */
    BotsDef.Behaviour values();

    /** The slot it means to shoot at, or -1. */
    int target();

    /**
     * The personality of the bot of each slot of the match, by slot, null where none is known;
     * empty when none is known (docs/adr/0109).
     */
    List<PersonalitiesDef.Personality> crew();

    /** Notes that it does its task. */
    void onTask();

    /**
     * Notes the place its task takes it to touch, as an object lying on a surface: within the reach
     * of it, it may come as near that surface as its contact gap.
     */
    void touch(double x, double y, double reach);

    /** Attacks its target. */
    PlayerInput attacking(WorldView view, ShipState ship, ShipStatus me, double aim);

    /** Flies toward a place at the cruise speed, round a wall in the way. */
    PlayerInput cruise(WorldView view, ShipState ship, ShipStatus me, double goalX, double goalY);

    /** Flies to a place and stops there, making up for gravity. */
    PlayerInput steer(ShipState ship, ShipStatus me, double goalX, double goalY, Vec2 pull);

    /** Keeps by another ship. */
    PlayerInput keepBy(WorldView view, ShipState ship, ShipStatus me, ShipState other);

    /** Points the nose where it wants to push, and pushes. */
    PlayerInput push(ShipState ship, ShipStatus me, double ax, double ay, double aim);
  }

  private static double distance(ShipState a, ShipState b) {
    return StrictMath.hypot(a.x() - b.x(), a.y() - b.y());
  }

  private static double[] unit(double x, double y) {
    double length = StrictMath.sqrt(x * x + y * y);
    return length > 0 ? new double[] {x / length, y / length} : new double[] {0, 0};
  }

  /**
   * The ship of another team that the bot goes for first in a team mode: one that carries its
   * team's flag, holds the ball on its tether, or carries crystals within notice; -1 for none.
   */
  static int priorityTarget(
      WorldView view, int slot, ShipState ship, TeamStatus teams, BotsDef.Behaviour values) {
    int team = view.status(slot).team();
    for (FlagStatus flag : teams.flags()) {
      if (flag.team() == team && flag.carrier() >= 0 && open(view, flag.carrier())) {
        return flag.carrier();
      }
    }
    for (TetherState tether : view.tethers()) {
      if (isBall(view, tether.cargo())
          && view.status(tether.slot()).team() != team
          && open(view, tether.slot())) {
        return tether.slot();
      }
    }
    int best = -1;
    double bestDistance = values.notice();
    for (int i = 0; i < teams.crystals().size(); i++) {
      if (teams.crystals().get(i) > 0 && view.status(i).team() != team && open(view, i)) {
        double d = distance(ship, view.ship(i));
        if (d < bestDistance) {
          bestDistance = d;
          best = i;
        }
      }
    }
    return best;
  }

  /**
   * Tells whether a ship carries a flag in Erövra flaggan: it then dodges fire whatever its shield,
   * for its team scores only if it comes home (docs/adr/0092). Not the ball, whose weight on the
   * tether swings a dodging ship into the scenery.
   */
  static boolean carriesFlag(WorldView view, int slot) {
    TeamStatus teams = view.teams();
    if (!teams.on()) {
      return false;
    }
    for (FlagStatus flag : teams.flags()) {
      if (flag.carrier() == slot) {
        return true;
      }
    }
    return false;
  }

  /** Tells whether a ship is in play and not protected after coming back (FX_R12.10). */
  private static boolean open(WorldView view, int slot) {
    ShipStatus status = view.status(slot);
    return !status.destroyed() && status.invulnerable() <= 0;
  }

  private static boolean isBall(WorldView view, String id) {
    if (id.isEmpty()) {
      return false;
    }
    for (int k = 0; k < view.freeBodyCount(); k++) {
      FreeBodyState body = view.freeBody(k);
      if (body.kind() == FreeBodyState.Kind.BALL && body.id().equals(id)) {
        return true;
      }
    }
    return false;
  }

  /**
   * The task of a team mode, by priority, or an attack; null when it patrols. Strid is attacking
   * the nearest ship of another team. In Erövra flaggan a team of three or more keeps every third
   * ship, by slot, at home to defend; the others go for the objective.
   */
  static PlayerInput task(
      Flier f, WorldView view, int slot, ShipState ship, ShipStatus me, double aim, double near) {
    TeamStatus teams = view.teams();
    return switch (teams.mode()) {
      case "flag" -> flagTask(f, view, slot, ship, me, aim, near, teams);
      case "collect" -> collectTask(f, view, slot, ship, me, aim, near, teams);
      case "ball" -> ballTask(f, view, slot, ship, me, aim, near, teams);
      case "hold" -> holdTask(f, view, slot, ship, me, aim, near, teams);
      default -> f.target() >= 0 ? f.attacking(view, ship, me, aim) : null;
    };
  }

  /**
   * Whether it is a defender: of a team of the bots' {@code defendEvery} ships or more, the last of
   * each so many by slot, so with three the third, sixth and so on.
   */
  private static boolean defends(WorldView view, int slot, BotsDef.Behaviour values) {
    int every = (int) values.defendEvery();
    int team = view.status(slot).team();
    int size = 0;
    for (int i = 0; i < view.shipCount(); i++) {
      size += view.status(i).team() == team && view.enemy(i) == null ? 1 : 0;
    }
    return size >= every && rank(view, slot) % every == every - 1;
  }

  /** Its place among the ships of its team, by slot: 0 for the first. */
  private static int rank(WorldView view, int slot) {
    int team = view.status(slot).team();
    int rank = 0;
    for (int i = 0; i < slot; i++) {
      rank += view.status(i).team() == team && view.enemy(i) == null ? 1 : 0;
    }
    return rank;
  }

  /** Tells whether no ship of its team in play is nearer a place than it is. */
  private static boolean nearestOfTeam(WorldView view, int slot, double x, double y) {
    int team = view.status(slot).team();
    ShipState ship = view.ship(slot);
    double mine = StrictMath.hypot(ship.x() - x, ship.y() - y);
    for (int i = 0; i < view.shipCount(); i++) {
      if (i != slot && view.status(i).team() == team && !view.status(i).destroyed()) {
        ShipState other = view.ship(i);
        if (StrictMath.hypot(other.x() - x, other.y() - y) < mine) {
          return false;
        }
      }
    }
    return true;
  }

  /** The nearest base of a team, or of every team when those count; null for none. */
  private static BaseDef base(WorldView view, ShipState ship, int team, boolean anyTeam) {
    BaseDef best = null;
    double bestDistance = Double.MAX_VALUE;
    for (BaseDef base : view.bases()) {
      if (base.team() == team || (anyTeam && base.team() == BaseDef.ANY_TEAM)) {
        double d = StrictMath.hypot(base.x() - ship.x(), base.y() - ship.y());
        if (d < bestDistance) {
          bestDistance = d;
          best = base;
        }
      }
    }
    return best;
  }

  /**
   * A place inside a base, toward the middle of the field from its middle, where a ship waits
   * without bumping what stands at the middle.
   */
  private static double[] inside(WorldView view, BaseDef base) {
    double[] in = unit(view.width() / 2 - base.x(), view.height() / 2 - base.y());
    if (in[0] == 0 && in[1] == 0) {
      in = new double[] {0, 1};
    }
    return new double[] {
      base.x() + in[0] * base.radius() / 2, base.y() + in[1] * base.radius() / 2
    };
  }

  /**
   * Goes to touch an object, as a flag: at the cruise speed, round a wall in the way; but where the
   * object lies on a surface, within its margin of a wall, the edge or a body, it comes in slowly
   * and stops there, and may come as near that surface as its contact gap (docs/adr/0092).
   */
  private static PlayerInput toTouch(
      Flier f, WorldView view, ShipState ship, ShipStatus me, double x, double y) {
    double reach = ship.radius() + f.values().margin();
    if (!onSurface(view, x, y, reach) || !Walls.clearLine(view.walls(), ship.x(), ship.y(), x, y)) {
      return f.cruise(view, ship, me, x, y);
    }
    f.touch(x, y, reach);
    return f.steer(ship, me, x, y, view.gravityAt(ship.x(), ship.y()));
  }

  /** Tells whether a place lies within a distance of a wall, the edge or a body's surface. */
  private static boolean onSurface(WorldView view, double x, double y, double reach) {
    double[] wall = Walls.nearestPoint(view.walls(), x, y);
    if (wall != null && wall[2] < reach) {
      return true;
    }
    if (x < reach || y < reach || x > view.width() - reach || y > view.height() - reach) {
      return true;
    }
    for (int b = 0; b < view.bodyCount(); b++) {
      BodyState body = view.body(b);
      if (StrictMath.hypot(x - body.x(), y - body.y()) < body.radius() + reach) {
        return true;
      }
    }
    return false;
  }

  /** Goes into a base and waits there. */
  private static PlayerInput toBase(
      Flier f, WorldView view, ShipState ship, ShipStatus me, BaseDef base) {
    f.onTask();
    double[] at = inside(view, base);
    double d = StrictMath.hypot(at[0] - ship.x(), at[1] - ship.y());
    if (d > base.radius()) {
      return f.cruise(view, ship, me, at[0], at[1]);
    }
    return f.steer(ship, me, at[0], at[1], view.gravityAt(ship.x(), ship.y()));
  }

  /**
   * Erövra flaggan (FX_R09.07): carrying the other team's flag it brings it home; its own flag
   * dropped, the nearest of the team returns it; its own flag carried, it attacks the carrier (the
   * priority target); the team's carrier it escorts; a first ship fetches the other's flag, a
   * second guards the base.
   */
  private static PlayerInput flagTask(
      Flier f,
      WorldView view,
      int slot,
      ShipState ship,
      ShipStatus me,
      double aim,
      double near,
      TeamStatus teams) {
    int team = me.team();
    FlagStatus own = null;
    FlagStatus theirs = null;
    for (FlagStatus flag : teams.flags()) {
      if (flag.team() == team) {
        own = flag;
      } else {
        theirs = flag;
      }
    }
    BaseDef home = base(view, ship, team, false);
    if (theirs != null && theirs.carrier() == slot && home != null) {
      return toBase(f, view, ship, me, home);
    }
    if (own != null
        && own.where() == FlagStatus.Where.DROPPED
        && nearestOfTeam(view, slot, own.x(), own.y())) {
      f.onTask();
      return toTouch(f, view, ship, me, own.x(), own.y());
    }
    if (own != null && own.carrier() >= 0 && f.target() == own.carrier()) {
      return f.attacking(view, ship, me, aim);
    }
    if (theirs != null && theirs.carrier() >= 0) {
      if (f.target() >= 0 && near < f.values().notice()) {
        return f.attacking(view, ship, me, aim);
      }
      f.onTask();
      return f.keepBy(view, ship, me, view.ship(theirs.carrier()));
    }
    if (!defends(view, slot, f.values()) && theirs != null) {
      if (f.target() >= 0 && near < f.values().notice() / 2) {
        return f.attacking(view, ship, me, aim);
      }
      f.onTask();
      return toTouch(f, view, ship, me, theirs.x(), theirs.y());
    }
    if (home == null) {
      return f.target() >= 0 ? f.attacking(view, ship, me, aim) : null;
    }
    if (f.target() >= 0
        && StrictMath.hypot(
                view.ship(f.target()).x() - home.x(), view.ship(f.target()).y() - home.y())
            < f.values().notice()) {
      return f.attacking(view, ship, me, aim);
    }
    return toBase(f, view, ship, me, home);
  }

  /**
   * Samlarkamp (FX_R09.01.07): full, or nearer a base than any crystal, it brings what it carries
   * home; otherwise it goes for the nearest crystal; a carrier of another team within notice it
   * attacks (the priority target). A ship that {@link #contests} and carries nothing contests the
   * crystals (docs/adr/0109): it goes after the nearest carrier of another team in play, wherever
   * it is, and attacks it once within notice; with none, it collects as the others do.
   */
  private static PlayerInput collectTask(
      Flier f,
      WorldView view,
      int slot,
      ShipState ship,
      ShipStatus me,
      double aim,
      double near,
      TeamStatus teams) {
    if (f.target() >= 0 && teams.crystals().get(f.target()) > 0 && near < f.values().notice()) {
      return f.attacking(view, ship, me, aim);
    }
    int carrying = teams.crystals().get(slot);
    if (carrying == 0 && contests(view, slot, f.values(), f.crew())) {
      int carrier = carrierOfAnother(view, ship, me.team(), teams);
      if (carrier >= 0) {
        f.onTask();
        return f.cruise(view, ship, me, view.ship(carrier).x(), view.ship(carrier).y());
      }
    }
    BaseDef home = base(view, ship, me.team(), true);
    FreeBodyState crystal = null;
    double crystalDistance = Double.MAX_VALUE;
    for (int k = 0; k < view.freeBodyCount(); k++) {
      FreeBodyState body = view.freeBody(k);
      if (body.kind() == FreeBodyState.Kind.CRYSTAL) {
        double d = StrictMath.hypot(body.x() - ship.x(), body.y() - ship.y());
        if (d < crystalDistance) {
          crystalDistance = d;
          crystal = body;
        }
      }
    }
    double homeDistance =
        home == null
            ? Double.MAX_VALUE
            : StrictMath.hypot(home.x() - ship.x(), home.y() - ship.y());
    // Home when full, or when the next crystal lies farther from home than it is: it brings what
    // it picks up on the way out, and does not carry it deeper into the field.
    if (home != null
        && carrying > 0
        && (carrying >= teams.carry()
            || crystal == null
            || homeDistance < crystalDistance
            || StrictMath.hypot(crystal.x() - home.x(), crystal.y() - home.y()) > homeDistance)) {
      return toBase(f, view, ship, me, home);
    }
    if (crystal != null) {
      f.onTask();
      return f.cruise(view, ship, me, crystal.x(), crystal.y());
    }
    return f.target() >= 0 ? f.attacking(view, ship, me, aim) : null;
  }

  /** The nearest carrier of crystals of another team in play, wherever it is; -1 for none. */
  private static int carrierOfAnother(WorldView view, ShipState ship, int team, TeamStatus teams) {
    int best = -1;
    double bestDistance = Double.MAX_VALUE;
    for (int i = 0; i < view.shipCount(); i++) {
      if (teams.crystals().get(i) > 0 && view.status(i).team() != team && open(view, i)) {
        double d = distance(ship, view.ship(i));
        if (d < bestDistance) {
          bestDistance = d;
          best = i;
        }
      }
    }
    return best;
  }

  /**
   * Boll (FX_R09.01.08): holding the ball it pulls it past the other team's goal; a teammate
   * holding it, it keeps by it; the ball free, the nearest of the team comes within the tether's
   * reach of it and hooks it, and the others hold between the ball and their own goal; a ship of
   * another team holding it it attacks (the priority target).
   */
  private static PlayerInput ballTask(
      Flier f,
      WorldView view,
      int slot,
      ShipState ship,
      ShipStatus me,
      double aim,
      double near,
      TeamStatus teams) {
    FreeBodyState ball = ball(view);
    if (ball == null) {
      return f.target() >= 0 ? f.attacking(view, ship, me, aim) : null;
    }
    int holder = -1;
    for (TetherState tether : view.tethers()) {
      if (tether.cargo().equals(ball.id())) {
        holder = tether.slot();
      }
    }
    BaseDef goal = null;
    for (BaseDef base : view.bases()) {
      if (base.team() >= 0 && base.team() != me.team()) {
        goal = base;
      }
    }
    BaseDef own = base(view, ship, me.team(), false);
    if (holder == slot && goal != null) {
      // Past the goal, so that the ball it pulls behind it comes into it.
      double[] on = unit(goal.x() - ball.x(), goal.y() - ball.y());
      f.onTask();
      return f.cruise(
          view, ship, me, goal.x() + on[0] * teams.tether(), goal.y() + on[1] * teams.tether());
    }
    if (holder >= 0 && view.status(holder).team() != me.team()) {
      return f.target() >= 0 ? f.attacking(view, ship, me, aim) : null;
    }
    if (holder >= 0) {
      if (f.target() >= 0 && near < f.values().notice()) {
        return f.attacking(view, ship, me, aim);
      }
      f.onTask();
      return f.keepBy(view, ship, me, view.ship(holder));
    }
    if (nearestOfTeam(view, slot, ball.x(), ball.y())) {
      // To a place within the tether's reach of the ball, above it where something pulls, else on
      // its own side of it, and there it waits.
      Vec2 down = view.gravityAt(ball.x(), ball.y());
      double[] back =
          StrictMath.hypot(down.x(), down.y()) > f.values().orbitPull()
              ? unit(-down.x(), -down.y())
              : unit(ship.x() - ball.x(), ship.y() - ball.y());
      double reach = teams.tether() * f.values().ballWait();
      double px = ball.x() + back[0] * reach;
      double py = ball.y() + back[1] * reach;
      f.onTask();
      // The ball may lie on the floor: it waits within the tether's reach all the same.
      f.touch(px, py, ship.radius() + f.values().margin());
      if (StrictMath.hypot(px - ship.x(), py - ship.y()) > teams.tether()) {
        return f.cruise(view, ship, me, px, py);
      }
      return f.steer(ship, me, px, py, view.gravityAt(ship.x(), ship.y()));
    }
    if (f.target() >= 0 && near < f.values().notice()) {
      return f.attacking(view, ship, me, aim);
    }
    if (own == null) {
      return null;
    }
    f.onTask();
    double px = own.x() + (ball.x() - own.x()) * f.values().ballGuard();
    double py = own.y() + (ball.y() - own.y()) * f.values().ballGuard();
    return f.steer(ship, me, px, py, view.gravityAt(ship.x(), ship.y()));
  }

  private static FreeBodyState ball(WorldView view) {
    for (int k = 0; k < view.freeBodyCount(); k++) {
      if (view.freeBody(k).kind() == FreeBodyState.Kind.BALL) {
        return view.freeBody(k);
      }
    }
    return null;
  }

  /**
   * Whether to press the tether's button this step: in Boll to hook the ball when it is within
   * reach and nothing is held, and to let go of a ship it hooked by mistake. Every second step,
   * since a press is the button going down.
   */
  static boolean tetherPress(WorldView view, int slot, BotsDef.Behaviour values) {
    TeamStatus teams = view.teams();
    if (!teams.on() || !"ball".equals(teams.mode()) || (view.tick() & 1) != 0) {
      return false;
    }
    for (TetherState tether : view.tethers()) {
      if (tether.slot() == slot) {
        // It holds the ball, and keeps it; or a ship, which it lets go.
        return tether.towed() >= 0;
      }
    }
    FreeBodyState ball = ball(view);
    if (ball == null) {
      return false;
    }
    ShipState ship = view.ship(slot);
    double d = StrictMath.hypot(ball.x() - ship.x(), ball.y() - ship.y());
    for (TetherState tether : view.tethers()) {
      if (tether.cargo().equals(ball.id())) {
        return false;
      }
    }
    return d < teams.tether() * values.hookReach();
  }

  /**
   * Håll zonen (FX_R09.01.09): to the zone it holds or contests ({@link #zoneFor}), to a place
   * midway between its radii; there it holds, and attacks a ship of another team within notice with
   * a line of fire clear of the bodies. A ship of another team in the zone that it cannot shoot at
   * so, beyond notice or behind a body, it contests: it goes round the zone toward that ship rather
   * than sitting where it is, so that a shared zone, which scores for nobody, is fought over
   * (docs/adr/0096). A zone that goes round with its moon it holds in the moon's frame: it matches
   * the moon's velocity and closes on its place in the zone at most at the cruise speed, so it
   * leads the zone rather than trailing it (docs/adr/0092).
   */
  private static PlayerInput holdTask(
      Flier f,
      WorldView view,
      int slot,
      ShipState ship,
      ShipStatus me,
      double aim,
      double near,
      TeamStatus teams) {
    ZoneStatus best = zoneFor(view, slot, ship, me.team(), teams, f.values(), f.crew());
    if (best == null) {
      return f.target() >= 0 ? f.attacking(view, ship, me, aim) : null;
    }
    double d = StrictMath.hypot(ship.x() - best.x(), ship.y() - best.y());
    boolean inside = d >= best.inner() && d <= best.outer();
    int rival = inside ? rivalIn(view, me.team(), ship, best) : -1;
    if (inside
        && f.target() >= 0
        && near < f.values().notice()
        && (rival < 0 || clearOfBodies(view, ship, view.ship(f.target())))) {
      return f.attacking(view, ship, me, aim);
    }
    // Contesting, its place in the zone is on the side of the ship it contests; else on its own.
    double[] out =
        rival >= 0
            ? unit(view.ship(rival).x() - best.x(), view.ship(rival).y() - best.y())
            : unit(ship.x() - best.x(), ship.y() - best.y());
    if (out[0] == 0 && out[1] == 0) {
      out = new double[] {0, 1};
    }
    double middle = (best.inner() + best.outer()) / 2;
    double px = best.x() + out[0] * middle;
    double py = best.y() + out[1] * middle;
    f.onTask();
    BodyState carrier = moving(view, best.x(), best.y());
    if (carrier != null) {
      return follow(f, view, ship, me, carrier, px, py);
    }
    if (!inside && StrictMath.hypot(px - ship.x(), py - ship.y()) > best.outer() - best.inner()) {
      return f.cruise(view, ship, me, px, py);
    }
    Vec2 pullThere = view.gravityAt(px, py);
    double inward = -(pullThere.x() * out[0] + pullThere.y() * out[1]);
    if (inward > f.values().orbitPull() && still(view, best.x(), best.y())) {
      // A zone round what pulls hard is held in an orbit: standing still there, it would fall. To
      // contest it goes round the way that is shorter to the ship it contests.
      double sense = 0;
      if (rival >= 0) {
        ShipState other = view.ship(rival);
        double rx = ship.x() - best.x();
        double ry = ship.y() - best.y();
        sense = rx * (other.y() - best.y()) - ry * (other.x() - best.x()) < 0 ? -1 : 1;
      }
      return orbit(f, view, ship, me, best.x(), best.y(), middle, sense);
    }
    return f.steer(ship, me, px, py, view.gravityAt(ship.x(), ship.y()));
  }

  /**
   * The zone a ship of Håll zonen goes to (docs/adr/0096, 0109). One in a zone its team holds, with
   * no other ship of its team there, keeps it. One that {@link #contests} goes to contest the
   * nearest zone that another team holds alone, when there is one, so that a team does not sit on
   * its zone while the other team sits on another. Otherwise the nearest zone, which the boldest of
   * a team hold.
   */
  private static ZoneStatus zoneFor(
      WorldView view,
      int slot,
      ShipState ship,
      int team,
      TeamStatus teams,
      BotsDef.Behaviour values,
      List<PersonalitiesDef.Personality> crew) {
    ZoneStatus nearest = null;
    double nearestOff = Double.MAX_VALUE;
    ZoneStatus theirs = null;
    double theirsDistance = Double.MAX_VALUE;
    for (ZoneStatus zone : teams.zones()) {
      double d = StrictMath.hypot(ship.x() - zone.x(), ship.y() - zone.y());
      if (zone.holder() == team && d >= zone.inner() && d <= zone.outer()) {
        if (aloneOfTeamIn(view, slot, team, zone)) {
          return zone;
        }
      }
      double off = StrictMath.abs(d - (zone.inner() + zone.outer()) / 2);
      if (off < nearestOff) {
        nearestOff = off;
        nearest = zone;
      }
      if (zone.holder() >= 0 && zone.holder() != team && d < theirsDistance) {
        theirsDistance = d;
        theirs = zone;
      }
    }
    return theirs != null && contests(view, slot, values, crew) ? theirs : nearest;
  }

  /**
   * Whether a ship contests: in Håll zonen it goes to contest a zone another team holds, in
   * Samlarkamp the other team's crystals (docs/adr/0096, 0109). Of a team of n ships, the {@code
   * ceil(n / defendEvery)} first by {@link #boldRank} keep to their own task, and the others
   * contest; so a team of one never contests, and of two the second does.
   */
  private static boolean contests(
      WorldView view, int slot, BotsDef.Behaviour values, List<PersonalitiesDef.Personality> crew) {
    int every = (int) values.defendEvery();
    int team = view.status(slot).team();
    int size = 0;
    for (int i = 0; i < view.shipCount(); i++) {
      size += view.status(i).team() == team && view.enemy(i) == null ? 1 : 0;
    }
    return boldRank(view, slot, crew) >= (size + every - 1) / every;
  }

  /**
   * Its place among the ships of its team by how boldly their bots fly (docs/adr/0109): first the
   * ships whose personality is not known, as a person's, by slot; then the bots, the least cautious
   * first, of the same caution the more aggressive first, and then by slot. With no personality
   * known, this is the place by slot.
   */
  private static int boldRank(WorldView view, int slot, List<PersonalitiesDef.Personality> crew) {
    int team = view.status(slot).team();
    int rank = 0;
    for (int i = 0; i < view.shipCount(); i++) {
      if (i != slot
          && view.status(i).team() == team
          && view.enemy(i) == null
          && bolder(crew, i, slot)) {
        rank++;
      }
    }
    return rank;
  }

  /** Tells whether the ship of one slot comes before another's in {@link #boldRank}. */
  private static boolean bolder(List<PersonalitiesDef.Personality> crew, int i, int j) {
    PersonalitiesDef.Personality a = i < crew.size() ? crew.get(i) : null;
    PersonalitiesDef.Personality b = j < crew.size() ? crew.get(j) : null;
    if (a == null || b == null) {
      return a == null && (b != null || i < j);
    }
    if (a.caution() != b.caution()) {
      return a.caution() < b.caution();
    }
    if (a.aggression() != b.aggression()) {
      return a.aggression() > b.aggression();
    }
    return i < j;
  }

  /** Tells whether no other ship of a team in play is inside a zone. */
  private static boolean aloneOfTeamIn(WorldView view, int slot, int team, ZoneStatus zone) {
    for (int i = 0; i < view.shipCount(); i++) {
      if (i != slot && view.status(i).team() == team && inside(view, i, zone)) {
        return false;
      }
    }
    return true;
  }

  /** Tells whether a ship in play is inside a zone. */
  private static boolean inside(WorldView view, int i, ZoneStatus zone) {
    if (view.status(i).destroyed()) {
      return false;
    }
    ShipState other = view.ship(i);
    double d = StrictMath.hypot(other.x() - zone.x(), other.y() - zone.y());
    return d >= zone.inner() && d <= zone.outer();
  }

  /** The nearest ship of another team in play inside a zone; -1 for none. */
  private static int rivalIn(WorldView view, int team, ShipState ship, ZoneStatus zone) {
    int best = -1;
    double bestDistance = Double.MAX_VALUE;
    for (int i = 0; i < view.shipCount(); i++) {
      if (view.status(i).team() != team && inside(view, i, zone)) {
        double d = distance(ship, view.ship(i));
        if (d < bestDistance) {
          bestDistance = d;
          best = i;
        }
      }
    }
    return best;
  }

  /** Tells whether the line between two ships passes clear of every body. */
  private static boolean clearOfBodies(WorldView view, ShipState a, ShipState b) {
    double dx = b.x() - a.x();
    double dy = b.y() - a.y();
    double length2 = dx * dx + dy * dy;
    for (int k = 0; k < view.bodyCount(); k++) {
      BodyState body = view.body(k);
      double t =
          length2 > 0
              ? StrictMath.max(
                  0,
                  StrictMath.min(1, ((body.x() - a.x()) * dx + (body.y() - a.y()) * dy) / length2))
              : 0;
      double cx = a.x() + dx * t - body.x();
      double cy = a.y() + dy * t - body.y();
      if (cx * cx + cy * cy < body.radius() * body.radius()) {
        return false;
      }
    }
    return true;
  }

  /** Tells whether no moving body has its middle at a place. */
  private static boolean still(WorldView view, double x, double y) {
    return moving(view, x, y) == null;
  }

  /** The moving body whose middle is at a place, as a zone that goes round with a moon; null. */
  private static BodyState moving(WorldView view, double x, double y) {
    for (int b = 0; b < view.bodyCount(); b++) {
      BodyState body = view.body(b);
      if (body.x() == x && body.y() == y && (body.velocityX() != 0 || body.velocityY() != 0)) {
        return body;
      }
    }
    return null;
  }

  /**
   * Keeps to a place that moves with a body: its velocity is the body's, and it closes on the place
   * at most at the cruise speed, making up for gravity, as it keeps by a ship.
   */
  private static PlayerInput follow(
      Flier f,
      WorldView view,
      ShipState ship,
      ShipStatus me,
      BodyState body,
      double px,
      double py) {
    double cx = (px - ship.x()) * f.values().placeGain();
    double cy = (py - ship.y()) * f.values().placeGain();
    double closing = StrictMath.hypot(cx, cy);
    if (closing > f.values().cruiseSpeed()) {
      cx *= f.values().cruiseSpeed() / closing;
      cy *= f.values().cruiseSpeed() / closing;
    }
    Vec2 pull = view.gravityAt(ship.x(), ship.y());
    double ax = (body.velocityX() + cx - ship.velocityX()) * f.values().steerGain() - pull.x();
    double ay = (body.velocityY() + cy - ship.velocityY()) * f.values().steerGain() - pull.y();
    return f.push(ship, me, ax, ay, StrictMath.atan2(ay, ax));
  }

  /**
   * Holds a circular orbit of a radius round a place that stands still: the way it turns now for a
   * sense of 0, else counterclockwise for 1 and clockwise for -1.
   */
  private static PlayerInput orbit(
      Flier f,
      WorldView view,
      ShipState ship,
      ShipStatus me,
      double cx,
      double cy,
      double radius,
      double turn) {
    Vec2 pull = view.gravityAt(ship.x(), ship.y());
    double rx = ship.x() - cx;
    double ry = ship.y() - cy;
    double r = StrictMath.max(1, StrictMath.sqrt(rx * rx + ry * ry));
    double ux = rx / r;
    double uy = ry / r;
    double sense = turn != 0 ? turn : rx * ship.velocityY() - ry * ship.velocityX() < 0 ? -1 : 1;
    double inward = -(pull.x() * ux + pull.y() * uy);
    double circular = StrictMath.sqrt(StrictMath.max(0, inward * r));
    double outward = (radius - r) * f.values().placeGain();
    double wantX = -uy * sense * circular + ux * outward;
    double wantY = ux * sense * circular + uy * outward;
    double ax = (wantX - ship.velocityX()) * f.values().steerGain() - pull.x();
    double ay = (wantY - ship.velocityY()) * f.values().steerGain() - pull.y();
    return f.push(ship, me, ax, ay, StrictMath.atan2(ay, ax));
  }
}
