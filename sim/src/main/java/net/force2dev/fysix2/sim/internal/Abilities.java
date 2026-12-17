package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * The ability button: the afterburner gives a short burst at a multiple of the engine's force and
 * draws fuel while it burns (FX_R06.04.09); the brake pushes against the direction of travel
 * without turning the ship (FX_R06.04.10); the jump moves the ship a short way along its nose and
 * then charges (FX_R06.04.11); the shield pulse empties the shield in a small wave round the ship
 * (FX_R06.04.12).
 */
final class Abilities {

  private static final double DT = SimConstants.TICK_SECONDS;

  private final Ships ships;
  private final Tuning tuning;

  /**
   * Whether the engine and the afterburner burn fuel: when the rules use fuel and the level's fuel
   * is not unlimited (FX_R03.09, FX_R03.15).
   */
  private final boolean burns;

  private final Rules rules;

  /** What a jump must stay clear of, and the wave a pulse sends; set once the world has them. */
  private Walls walls;

  private Bodies bodies;
  private FreeBodies free;
  private Waves waves;
  private Combat combat;

  Abilities(Ships ships, Rules rules, Tuning tuning, boolean unlimitedFuel) {
    this.ships = ships;
    this.tuning = tuning;
    this.rules = rules;
    this.burns = rules.fuel && !unlimitedFuel;
  }

  /** Gives the abilities what a jump must stay clear of, and the waves and combat of a pulse. */
  void reachWith(Walls walls, Bodies bodies, FreeBodies free, Waves waves, Combat combat) {
    this.walls = walls;
    this.bodies = bodies;
    this.free = free;
    this.waves = waves;
    this.combat = combat;
  }

  /** Tells whether a ship's tank is empty in a match where fuel is burnt: its engine is dead. */
  boolean dry(int i) {
    return burns && ships.fuel[i] <= 0;
  }

  /**
   * Reads the button for this step. A burst starts on a new press, when none is burning and there
   * is fuel; it then burns for its time whatever the button does, and draws its fuel.
   */
  void use(int i, PlayerInput input, long now, List<SimEvent> out) {
    boolean held = input.isHeld(PlayerInput.BUTTON_ABILITY);
    boolean pressed = held && !ships.abilityHeld[i];
    ships.abilityHeld[i] = held;
    ships.braking[i] = false;
    if (ships.charge[i] > 0) {
      ships.charge[i]--;
    }
    switch (ships.ability[i]) {
      case AFTERBURNER -> {
        if (pressed && ships.burst[i] == 0 && !dry(i)) {
          ships.burst[i] =
              (int) StrictMath.round(tuning.afterburnerTime * SimConstants.TICKS_PER_SECOND);
        }
        if (ships.burst[i] > 0 && burns) {
          ships.fuel[i] = StrictMath.max(0, ships.fuel[i] - tuning.afterburnerFuelRate * DT);
        }
      }
      case BRAKE -> ships.braking[i] = held && !dry(i);
      case JUMP -> {
        if (pressed && ships.charge[i] == 0) {
          jump(i, now, out);
        }
      }
      case SHIELD_PULSE -> {
        if (pressed) {
          pulse(i, now, out);
        }
      }
      case NONE -> {}
    }
    if (dry(i)) {
      // A dead engine gives no gas, and its exhaust is gone too; nor do the side thrusters push.
      ships.thrust[i] = 0;
      ships.side[i] = 0;
    }
    // The engine burns fuel by its push, and the brake is the engine pushing the other way; in a
    // burst the afterburner's rate stands in for both. The side thrusters burn by their force's
    // share of the engine's, in a burst too (docs/adr/0112).
    if (burns) {
      double share = ships.burst[i] == 0 ? ships.thrust[i] + (ships.braking[i] ? 1 : 0) : 0;
      if (ships.side[i] != 0) {
        share += ships.classes[i].sideThrusters().force() / ships.classes[i].engineForce();
      }
      if (share > 0) {
        ships.fuel[i] = StrictMath.max(0, ships.fuel[i] - tuning.fuelEngineRate * share * DT);
      }
    }
  }

  /** The engine's push this step as a share of its full force: the burst's multiple, or the gas. */
  double thrustShare(int i) {
    if (ships.burst[i] > 0) {
      return tuning.afterburnerFactor;
    }
    return dry(i) ? 0 : ships.thrust[i];
  }

  /** Counts the burst down after the step it burned in; an empty tank ends it. */
  void afterStep(int i) {
    if (ships.burst[i] > 0) {
      ships.burst[i]--;
      if (dry(i)) {
        ships.burst[i] = 0;
      }
    }
  }

  /**
   * Adds the brake's push to a push for the step: the engine's force straight against the velocity,
   * never more than it takes to stop.
   */
  void brake(int i, double[] velocity, double[] push) {
    if (!ships.braking[i]) {
      return;
    }
    double speed = StrictMath.sqrt(velocity[0] * velocity[0] + velocity[1] * velocity[1]);
    if (speed == 0) {
      return;
    }
    double change = StrictMath.min(ships.acceleration(i, tuning) * DT, speed);
    push[0] -= velocity[0] / speed * change;
    push[1] -= velocity[1] / speed * change;
  }

  /**
   * Jumps: moves the ship along its nose by the jump's distance, or as far as it fits short of a
   * wall, a body, a loose object or another ship on the way; it keeps its velocity, and lets go of
   * what it sat on (FX_R06.04.11). The way is tried in steps of half the ship's radius, so that no
   * wall is passed. A jump that finds no room moves nothing and spends no charge. The shots and
   * collisions of the step are measured from where the ship lands, not along the jump.
   */
  private void jump(int i, long now, List<SimEvent> out) {
    double cos = StrictMath.cos(ships.heading[i]);
    double sin = StrictMath.sin(ships.heading[i]);
    double radius = ships.radius(i, tuning);
    double step = radius / 2;
    double most = tuning.jumpDistance;
    double reached = 0;
    int steps = (int) StrictMath.ceil(most / step);
    for (int k = 1; k <= steps; k++) {
      double d = StrictMath.min(most, k * step);
      if (!clear(i, ships.x[i] + cos * d, ships.y[i] + sin * d, radius)) {
        break;
      }
      reached = d;
    }
    if (reached <= 0) {
      return;
    }
    double fromX = ships.x[i];
    double fromY = ships.y[i];
    ships.x[i] = fromX + cos * reached;
    ships.y[i] = fromY + sin * reached;
    ships.landedOn[i] = Ships.NOT_LANDED;
    ships.charge[i] = (int) StrictMath.round(tuning.jumpCharge * SimConstants.TICKS_PER_SECOND);
    combat.startX[i] = ships.x[i];
    combat.startY[i] = ships.y[i];
    out.add(new SimEvent.Jumped(now, i, fromX, fromY, ships.x[i], ships.y[i]));
  }

  /** Tells whether a ship's circle fits at a place: in no wall, touching nothing else. */
  private boolean clear(int i, double x, double y, double radius) {
    if (walls.contains(x, y) || walls.distanceToNearestEdge(x, y) < radius) {
      return false;
    }
    for (int b = 0; b < bodies.count; b++) {
      if (overlaps(x, y, radius, bodies.x[b], bodies.y[b], bodies.defs[b].radius())) {
        return false;
      }
    }
    for (int f = 0; f < free.count; f++) {
      if (overlaps(x, y, radius, free.x[f], free.y[f], free.defs[f].radius())) {
        return false;
      }
    }
    for (int j = 0; j < ships.count; j++) {
      if (j != i
          && ships.classes[j] != null
          && !ships.destroyed[j]
          && overlaps(x, y, radius, ships.x[j], ships.y[j], ships.radius(j, tuning))) {
        return false;
      }
    }
    return true;
  }

  private static boolean overlaps(
      double x, double y, double radius, double ox, double oy, double otherRadius) {
    double dx = x - ox;
    double dy = y - oy;
    double reach = radius + otherRadius;
    return dx * dx + dy * dy < reach * reach;
  }

  /**
   * Sends a shield pulse: the whole shield goes into a wave round the ship, of the pulse's impulse
   * per point of shield and its reach, which pushes and hurts others but never the ship itself
   * (FX_R06.04.12). The shield recharges after its pause, as after a hit. Only where the rules let
   * weapons fire and not inside a zone that forbids firing, as a weapon (docs/adr/0090), and only
   * with a shield to empty; like firing, it ends the protection of a ship that came back.
   */
  private void pulse(int i, long now, List<SimEvent> out) {
    if (!rules.weapons || combat.fireForbidden(i) || ships.shield[i] <= 0) {
      return;
    }
    // A shield in directions holds the class's shield four times over; its pulse counts it once,
    // so that a full defender pulses as hard as before it had parts (docs/adr/0114).
    double shield = ships.directional(i) ? ships.shield[i] / Ships.SECTORS : ships.shield[i];
    double impulse = shield * tuning.pulseImpulsePerShield;
    int w =
        waves.start(
            ships.x[i],
            ships.y[i],
            impulse,
            tuning.pulseReach,
            tuning.pulseDamagePerImpulse,
            i,
            now,
            out);
    waves.spare(w, i);
    ships.emptyShield(i);
    ships.sinceHurt[i] = 0;
    ships.invulnerable[i] = 0;
    out.add(new SimEvent.ShieldPulsed(now, i, ships.x[i], ships.y[i], impulse));
  }
}
