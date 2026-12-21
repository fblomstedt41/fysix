package net.force2dev.fysix2.clientcore;

import java.io.ByteArrayInputStream;
import java.util.List;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.ai.api.Bots;
import net.force2dev.fysix2.clientcore.internal.ShippedMatches;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MotherShipState;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The scripted pilot of Belägringen (docs/adr/0084): a mother ship knocked out part by part. A
 * fighter the mother ship has launched that comes near is shot first. Otherwise the pilot keeps
 * station with the mother ship at a stand on the side its target part is open to, out of every
 * turret's reach, and fires at the part, leading it by the mother ship's motion: the nose section
 * and then the shield generator behind it from ahead, the port stern turret from above and astern,
 * the engine from astern, and the core from astern, through the gap the engine leaves
 * (docs/adr/0091). A test's pilot may instead follow a plan of its own: parts, each from a side of
 * its own.
 */
final class Siege implements MissionPilot {

  /** How far from its target part the pilot keeps its stand, in e: beyond a turret's 450 e. */
  static final double STAND = 700;

  /** How near a fighter must come for the pilot to turn on it, in e. */
  private static final double FIGHTERS = 650;

  /** How near the part's middle a shot must pass for the pilot to fire, at most, in e. */
  private static final double AIMED = 6;

  /** How fast the pilot may drift from its stand, in e/s, and still turn to fire. */
  private static final double DRIFT = 25;

  /** How near the stand the pilot must be to fire at the part, in e. */
  private static final double THERE = 120;

  /** What a test's part ends with to be fired at from astern. */
  static final String ASTERN = "-astern";

  private final WeaponDef cannon;

  /** The part the pilot fires at in a test of a shortcut, by its own name; empty for the goals'. */
  private final String only;

  /** A test's plan: the parts in their order, by their own names; empty for the goals'. */
  private final List<String> plan;

  /** The side each part of the plan is fired at from, in degrees from the mother ship's nose. */
  private final List<Double> sides;

  Siege(WeaponDef cannon) {
    this(cannon, "");
  }

  /**
   * A pilot that fires only at one part, from ahead, whatever the goals say: the shortcut a test
   * shows is not enough.
   */
  Siege(WeaponDef cannon, String only) {
    this(cannon, only, List.of(), List.of());
  }

  /**
   * A pilot that knocks out the parts of a plan in its order, each fired at from its own side, the
   * hangar first while it stands, whatever the goals say: a test's way through the mission.
   *
   * @param cannon the weapon fired
   * @param plan the parts, by their own names, in the order they are fired at
   * @param sides the side each is fired at from, in degrees from the mother ship's nose
   */
  Siege(WeaponDef cannon, List<String> plan, List<Double> sides) {
    this(cannon, "", plan, sides);
  }

  private Siege(WeaponDef cannon, String only, List<String> plan, List<Double> sides) {
    this.cannon = cannon;
    this.only = only;
    this.plan = List.copyOf(plan);
    this.sides = List.copyOf(sides);
    this.dogfighter =
        Bots.duel(
            Formats.readBots(
                new ByteArrayInputStream(MissionRun.bytes("data/bots.json")), "data/bots.json"),
            "hard",
            ShippedMatches.fighter(MissionRun.shipped()),
            cannon,
            1L);
  }

  /**
   * The game's own duel bot at its hardest, which flies the dogfights: a fighter is no part, and a
   * scripted stand is no way to meet one. Its controls are given as the keys the pilot holds: the
   * nose turned to its aim, the engine on when it burns, and its fire.
   */
  private final Bot dogfighter;

  @Override
  public void fly(Flight flight) {
    if (!flight.flying()) {
      return;
    }
    WorldView view = flight.view();
    if (view.motherShips().isEmpty()) {
      return;
    }
    MotherShipState mother = view.motherShips().get(0);
    if (mother.destroyed()) {
      return;
    }
    if (clear(flight, mother) || fighters(flight, view)) {
      return;
    }
    // The hangar first, so that no fighters come; then the goals' parts in their order, or the
    // one part a test's pilot names.
    String target =
        standing(mother, "hangar")
            ? "hangar"
            : !plan.isEmpty()
                ? planned(mother)
                : only.isEmpty() ? target(flight.goal(), mother) : only.replace(ASTERN, "");
    MotherShipState.Part part = part(mother, target);
    if (part == null || part.destroyed()) {
      flight.meet(
          mother.x() + Math.cos(mother.heading()) * 900,
          mother.y() + Math.sin(mother.heading()) * 900,
          mother.velocityX(),
          mother.velocityY(),
          250,
          0);
      return;
    }
    double side =
        mother.heading()
            + (plan.contains(target)
                ? Math.toRadians(sides.get(plan.indexOf(target)))
                : only.endsWith(ASTERN) && !target.equals("hangar") ? Math.PI : side(target));
    double standX = part.x() + Math.cos(side) * STAND;
    double standY = part.y() + Math.sin(side) * STAND;
    ShipState ship = flight.ship();
    double drift =
        Math.hypot(ship.velocityX() - mother.velocityX(), ship.velocityY() - mother.velocityY());
    if (Math.hypot(ship.x() - standX, ship.y() - standY) > THERE || drift > DRIFT) {
      // To the stand, keeping pace with the mother ship there; the nose is the engine's.
      flight.meet(standX, standY, mother.velocityX(), mother.velocityY(), 250, 0);
      return;
    }
    // Lead the part by the mother ship's motion over the shot's way: the shot is followed in the
    // world, with the ship's own velocity, to where the part will be.
    double away = Math.hypot(part.x() - ship.x(), part.y() - ship.y());
    double t = away / cannon.muzzleSpeed();
    double aimX = part.x() + mother.velocityX() * t;
    double aimY = part.y() + mother.velocityY() * t;
    // Within the gap between the hull sections that the core is seen through from astern.
    if (flight.aim(aimX, aimY, cannon) < Math.min(part.radius() * 0.4, AIMED)) {
      flight.fire();
    }
  }

  /**
   * Keeps out of the turrets' reach: a pilot within it of a standing turret flies straight away
   * from the mother ship; tells whether it did.
   */
  private static boolean clear(Flight flight, MotherShipState mother) {
    ShipState ship = flight.ship();
    for (MotherShipState.Part part : mother.parts()) {
      if (part.kind().equals("turret")
          && !part.destroyed()
          && Math.hypot(part.x() - ship.x(), part.y() - ship.y()) < REACH) {
        double dx = ship.x() - mother.x();
        double dy = ship.y() - mother.y();
        double away = Math.max(1, Math.hypot(dx, dy));
        flight.meet(
            mother.x() + dx / away * (STAND + 200),
            mother.y() + dy / away * (STAND + 200),
            mother.velocityX(),
            mother.velocityY(),
            300,
            0);
        return true;
      }
    }
    return false;
  }

  /** How near a turret the pilot comes at most, in e: its spreader reaches 450. */
  private static final double REACH = 520;

  /** Turns on the nearest fighter within reach and fires at it; tells whether there was one. */
  private boolean fighters(Flight flight, WorldView view) {
    ShipState ship = flight.ship();
    int foe = -1;
    double nearest = FIGHTERS;
    for (int slot = 1; slot < view.shipCount(); slot++) {
      if (view.status(slot).destroyed() || view.status(slot).team() == view.status(0).team()) {
        continue;
      }
      ShipState other = view.ship(slot);
      double d = Math.hypot(other.x() - ship.x(), other.y() - ship.y());
      if (d < nearest) {
        nearest = d;
        foe = slot;
      }
    }
    if (foe < 0) {
      return false;
    }
    PlayerInput fight = dogfighter.decide(view, 0);
    if (fight.hasAim()) {
      flight.turnTo(fight.aimAngle());
    }
    if (fight.thrust() > 0.5f) {
      flight.thrust();
    }
    if (fight.isHeld(PlayerInput.BUTTON_FIRE)) {
      flight.fire();
    }
    return true;
  }

  /** The first part of the plan still standing; empty when every one is down. */
  private String planned(MotherShipState mother) {
    for (String part : plan) {
      if (standing(mother, part)) {
        return part;
      }
    }
    return "";
  }

  /** The part a goal asks for: the nose section first, which covers the shield generator. */
  static String target(String goal, MotherShipState mother) {
    return switch (goal) {
      case "skölden" -> standing(mother, "bog") ? "bog" : "sköld";
      case "tornet" -> "aktertorn-babord";
      case "motorn" -> "motor";
      case "kärnan", "hangaren" ->
          standing(mother, "bog") ? "bog" : goal.equals("kärnan") ? "kärna" : "hangar";
      default -> "";
    };
  }

  /** The side a part is fired at from, in radians from the mother ship's nose. */
  private static double side(String part) {
    return switch (part) {
      case "aktertorn-babord" -> Math.toRadians(120);
      case "motor", "kärna" -> Math.PI;
      case "hangar" -> Math.toRadians(-100);
      default -> 0;
    };
  }

  static boolean standing(MotherShipState mother, String part) {
    MotherShipState.Part found = part(mother, part);
    return found != null && !found.destroyed();
  }

  static MotherShipState.Part part(MotherShipState mother, String part) {
    for (MotherShipState.Part each : mother.parts()) {
      if (each.id().equals(mother.id() + "." + part)) {
        return each;
      }
    }
    return null;
  }
}
