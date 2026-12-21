package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.TetherState;

/**
 * The ships' tethers (FX_R04.24, FX_R06.04.08). A press of the tether's button hooks the nearest
 * cargo, ball of Boll (FX_R09.01.08) or other ship whose centre is within the tether's length of
 * the ship's, with no wall or closed door between them, and the next press lets go. Once hooked,
 * the rope itself goes through walls. The tether is a rope: slack, it does nothing; stretched
 * beyond its length, it pulls both ends together in proportion to the stretch, with some damping,
 * so that a cargo swings under the ship and drags it, by the masses at the two ends. When the
 * stretch pulls harder than the limit, the tether breaks.
 *
 * <p>The pull is given as a change of velocity before anything moves in the step, velocity first
 * and place after (FX_R04.02). A ship that stands landed is held by what it stands on: the tether
 * moves only the other end. So that no stiffness and no mass makes the rope ring itself apart, its
 * stiffness is held below what the lighter end can follow in a step.
 */
final class Tethers {

  private static final double DT = SimConstants.TICK_SECONDS;

  private final Ships ships;
  private final FreeBodies free;
  private final Tuning tuning;
  private final Walls walls;
  private final int[] nearby;
  private final boolean wrap;
  private final double width;
  private final double height;

  /** The slot of the ship each ship tows; -1 for none. */
  private final int[] towing;

  /** Whether each ship's tether button was held in the step before. */
  private final boolean[] held;

  /** How hard each tether's stretch pulled in the step, as a share of the limit. */
  private final double[] tension;

  /** Whether a tether's button has been pressed in the match: only then is it in the state sum. */
  private boolean used;

  private final double[] other = new double[5];

  Tethers(Ships ships, FreeBodies free, Tuning tuning, Walls walls, LevelDef level) {
    this.ships = ships;
    this.free = free;
    this.tuning = tuning;
    this.walls = walls;
    this.nearby = new int[walls.edgeCount];
    this.wrap = LevelDef.EDGE_WRAP.equals(level.edge());
    this.width = level.width();
    this.height = level.height();
    this.towing = new int[ships.count];
    this.held = new boolean[ships.count];
    this.tension = new double[ships.count];
    java.util.Arrays.fill(towing, -1);
  }

  /** Lets what the tethers hold go when one end is gone, reads the buttons, then pulls. */
  void step(List<PlayerInput> inputs, long now, List<SimEvent> out) {
    for (int f = 0; f < free.count; f++) {
      int s = free.tetheredBy[f];
      if (s >= 0 && ships.destroyed[s]) {
        free.tetheredBy[f] = -1;
      }
    }
    for (int s = 0; s < ships.count; s++) {
      if (towing[s] >= 0 && (ships.destroyed[s] || ships.destroyed[towing[s]])) {
        towing[s] = -1;
      }
    }
    for (int s = 0; s < ships.count; s++) {
      boolean down = inputs.get(s).isHeld(PlayerInput.BUTTON_TETHER);
      used |= down;
      boolean press = down && !held[s];
      held[s] = down;
      if (press && !ships.destroyed[s] && ships.classes[s] != null) {
        if (holds(s)) {
          release(s, false, now, out);
        } else {
          hook(s);
        }
      }
    }
    for (int s = 0; s < ships.count; s++) {
      tension[s] = 0;
      if (holds(s)) {
        pull(s, now, out);
      }
    }
  }

  private boolean holds(int s) {
    return towing[s] >= 0 || cargoOf(s) >= 0;
  }

  /** The loose object a ship's tether holds; -1 for none. */
  private int cargoOf(int s) {
    for (int f = 0; f < free.count; f++) {
      if (free.tetheredBy[f] == s) {
        return f;
      }
    }
    return -1;
  }

  /**
   * Hooks the nearest cargo or other ship within the tether's length, in sight: no wall or closed
   * door between their centres (flight-lab review W7, tether, finding 1). Nothing when none is.
   */
  private void hook(int s) {
    double best = tuning.tetherLength;
    int cargo = -1;
    int ship = -1;
    for (int f = 0; f < free.count; f++) {
      if ((free.kind[f] == FreeBodyState.Kind.CARGO || free.kind[f] == FreeBodyState.Kind.BALL)
          && free.tetheredBy[f] < 0) {
        double d = distance(s, free.x[f], free.y[f]);
        if (d <= best && inSight(s, free.x[f], free.y[f])) {
          best = d;
          cargo = f;
          ship = -1;
        }
      }
    }
    for (int o = 0; o < ships.count; o++) {
      if (o != s
          && !ships.destroyed[o]
          && ships.classes[o] != null
          && towing[o] != s
          && towedBy(o) < 0) {
        double d = distance(s, ships.x[o], ships.y[o]);
        if ((d < best || (d == best && cargo < 0 && ship < 0))
            && inSight(s, ships.x[o], ships.y[o])) {
          best = d;
          ship = o;
          cargo = -1;
        }
      }
    }
    if (cargo >= 0) {
      free.tetheredBy[cargo] = s;
    } else if (ship >= 0) {
      towing[s] = ship;
    }
  }

  private int towedBy(int o) {
    for (int s = 0; s < ships.count; s++) {
      if (towing[s] == o) {
        return s;
      }
    }
    return -1;
  }

  /** Tells whether no wall edge, nor a closed door's, crosses the way from a ship to a place. */
  private boolean inSight(int s, double x, double y) {
    double toX = ships.x[s] + shortest(x - ships.x[s], width);
    double toY = ships.y[s] + shortest(y - ships.y[s], height);
    return !walls.edgeCrosses(ships.x[s], ships.y[s], toX, toY, nearby);
  }

  private double distance(int s, double x, double y) {
    double dx = shortest(x - ships.x[s], width);
    double dy = shortest(y - ships.y[s], height);
    return StrictMath.sqrt(dx * dx + dy * dy);
  }

  /** Across a wrapping edge the two ends are as near as the shorter way round says. */
  private double shortest(double d, double size) {
    if (!wrap) {
      return d;
    }
    return d - size * StrictMath.rint(d / size);
  }

  /** Where the other end is, how fast it goes and how much it gives way: x, y, vx, vy, 1/mass. */
  private void otherEnd(int s) {
    int f = cargoOf(s);
    if (f >= 0) {
      other[0] = free.x[f];
      other[1] = free.y[f];
      other[2] = free.vx[f];
      other[3] = free.vy[f];
      other[4] = 1 / free.defs[f].mass();
    } else {
      int o = towing[s];
      other[0] = ships.x[o];
      other[1] = ships.y[o];
      other[2] = ships.vx[o];
      other[3] = ships.vy[o];
      other[4] = ships.landed(o) ? 0 : 1 / ships.mass(o, tuning);
    }
  }

  /** The tether's pull for a step, given to both ends; or its break. */
  private void pull(int s, long now, List<SimEvent> out) {
    otherEnd(s);
    double dx = shortest(other[0] - ships.x[s], width);
    double dy = shortest(other[1] - ships.y[s], height);
    double length = StrictMath.sqrt(dx * dx + dy * dy);
    double stretch = length - tuning.tetherLength;
    if (stretch <= 0) {
      return;
    }
    double inverseShip = ships.landed(s) ? 0 : 1 / ships.mass(s, tuning);
    double inverseOther = other[4];
    if (inverseShip + inverseOther == 0) {
      return;
    }
    double reduced = 1 / (inverseShip + inverseOther);
    // No stiffer than the lighter end can follow in a step, nor damped beyond stopping in one.
    double stiffness = StrictMath.min(tuning.tetherStiffness, reduced / (DT * DT));
    double damping =
        StrictMath.min(
            2 * tuning.tetherDamping * StrictMath.sqrt(stiffness * reduced), reduced / DT);
    double spring = stiffness * stretch;
    tension[s] = spring / tuning.tetherBreakForce;
    if (spring > tuning.tetherBreakForce) {
      release(s, true, now, out);
      return;
    }
    double nx = dx / length;
    double ny = dy / length;
    double apart = (other[2] - ships.vx[s]) * nx + (other[3] - ships.vy[s]) * ny;
    // A rope pulls; it never pushes.
    double force = StrictMath.max(0, spring + damping * apart);
    double impulse = force * DT;
    ships.vx[s] += nx * impulse * inverseShip;
    ships.vy[s] += ny * impulse * inverseShip;
    int f = cargoOf(s);
    if (f >= 0) {
      free.vx[f] -= nx * impulse * inverseOther;
      free.vy[f] -= ny * impulse * inverseOther;
    } else {
      int o = towing[s];
      ships.vx[o] -= nx * impulse * inverseOther;
      ships.vy[o] -= ny * impulse * inverseOther;
    }
  }

  /** Lets go of what a ship's tether holds, and tells of it. */
  private void release(int s, boolean broke, long now, List<SimEvent> out) {
    otherEnd(s);
    int f = cargoOf(s);
    String cargo = f >= 0 ? free.defs[f].id() : "";
    int towed = f >= 0 ? -1 : towing[s];
    if (f >= 0) {
      free.tetheredBy[f] = -1;
    }
    towing[s] = -1;
    out.add(new SimEvent.TetherReleased(now, s, cargo, towed, other[0], other[1], broke));
  }

  /**
   * Snaps a ship's tether and any tether that tows it, each with its event: the ship has gone
   * through a wormhole, and a tether does not reach through one (docs/adr/0115).
   */
  void snap(int s, long now, List<SimEvent> out) {
    if (holds(s)) {
      release(s, true, now, out);
    }
    for (int o = 0; o < ships.count; o++) {
      if (towing[o] == s) {
        release(o, true, now, out);
      }
    }
  }

  /**
   * Lets go of what a ship's tether holds, and of the tether that tows it, with no event: the ship
   * is brought back on an empty tank, put at its start point without flying there, and its {@link
   * SimEvent.Respawned} tells of it, as the destruction tells of a destroyed ship's
   * (docs/adr/0090).
   */
  void letGo(int s) {
    for (int f = 0; f < free.count; f++) {
      if (free.tetheredBy[f] == s) {
        free.tetheredBy[f] = -1;
      }
    }
    towing[s] = -1;
    for (int o = 0; o < ships.count; o++) {
      if (towing[o] == s) {
        towing[o] = -1;
      }
    }
  }

  /** The name of the cargo a ship's tether holds; empty for none. */
  String cargoName(int s) {
    int f = cargoOf(s);
    return f >= 0 ? free.defs[f].id() : "";
  }

  /**
   * The tethers that hold something, in slot order. Across a wrapping edge the other end is given
   * where it is the shorter way round from the ship, which may be outside the field.
   */
  List<TetherState> states() {
    List<TetherState> states = new ArrayList<>();
    for (int s = 0; s < ships.count; s++) {
      if (holds(s)) {
        otherEnd(s);
        states.add(
            new TetherState(
                s,
                cargoName(s),
                towing[s],
                ships.x[s] + shortest(other[0] - ships.x[s], width),
                ships.y[s] + shortest(other[1] - ships.y[s], height),
                tuning.tetherLength,
                StrictMath.min(1, tension[s])));
      }
    }
    return List.copyOf(states);
  }

  /** Adds the tethers to a state sum; nothing until a tether's button has been pressed. */
  long hash(long hash) {
    if (!used) {
      return hash;
    }
    long h = hash;
    for (int s = 0; s < ships.count; s++) {
      h = StateHash.mix(h, towing[s]);
      h = StateHash.mix(h, held[s] ? 1 : 0);
    }
    for (int f = 0; f < free.count; f++) {
      h = StateHash.mix(h, free.tetheredBy[f]);
    }
    return h;
  }
}
