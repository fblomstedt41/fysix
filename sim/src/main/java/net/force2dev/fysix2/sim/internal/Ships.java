package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimConstants;

/** The ships of the player slots: where they are, how they move and turn, and what they sit on. */
final class Ships {

  /** A ship in flight. */
  static final int NOT_LANDED = -1;

  /** A ship landed on a wall. Otherwise {@link #landedOn} is the index of a body. */
  static final int ON_WALL = -2;

  private static final double DT = SimConstants.TICK_SECONDS;

  final int count;
  final double[] x;
  final double[] y;
  final double[] vx;
  final double[] vy;
  final double[] heading;
  final double[] turnRate;
  final double[] thrust;

  /** What each ship sits landed on: {@link #NOT_LANDED}, {@link #ON_WALL}, or a body's index. */
  final int[] landedOn;

  /** A landed ship's place relative to the body it sits on, or its fixed place on a wall. */
  final double[] restX;

  final double[] restY;

  /** Whether each ship was left inside a body at the end of the latest step. */
  final boolean[] crushed;

  Ships(List<SpawnDef> spawns, int players) {
    count = players;
    x = new double[players];
    y = new double[players];
    vx = new double[players];
    vy = new double[players];
    heading = new double[players];
    turnRate = new double[players];
    thrust = new double[players];
    landedOn = new int[players];
    restX = new double[players];
    restY = new double[players];
    crushed = new boolean[players];
    for (int i = 0; i < players; i++) {
      landedOn[i] = NOT_LANDED;
      SpawnDef spawn = spawns.get(i);
      x[i] = spawn.x();
      y[i] = spawn.y();
      heading[i] = StrictMath.toRadians(spawn.headingDegrees());
    }
  }

  /** Turns the ship: the turn rate ramps quickly to its maximum and stops quickly (FX_R02.01). */
  void steer(int i, PlayerInput input, Tuning tuning) {
    double target;
    double seconds;
    if (input.hasAim()) {
      // "Point there": turn the short way, as fast as allowed, but never faster than the ship
      // can brake before it reaches the aim, so that it settles without swinging past.
      double difference =
          StrictMath.IEEEremainder(input.aimAngle() - heading[i], 2.0 * StrictMath.PI);
      double distance = StrictMath.abs(difference);
      double braking =
          tuning.shipTurnRamp > 0 ? tuning.shipTurnRate / tuning.shipTurnRamp : Double.MAX_VALUE;
      double wanted =
          StrictMath.min(
              tuning.shipTurnRate,
              StrictMath.min(StrictMath.sqrt(2.0 * braking * distance) * 0.9, distance / DT));
      target = StrictMath.signum(difference) * wanted;
      seconds = tuning.shipTurnRamp;
    } else {
      // A positive command turns right, which is clockwise: a decreasing angle.
      target = -input.turn() * tuning.shipTurnRate;
      seconds = input.turn() != 0 ? tuning.shipTurnRamp : tuning.shipTurnStop;
    }
    double maxChange = seconds > 0 ? tuning.shipTurnRate / seconds * DT : Double.MAX_VALUE;
    double change = target - turnRate[i];
    turnRate[i] += StrictMath.max(-maxChange, StrictMath.min(maxChange, change));
    heading[i] = StrictMath.IEEEremainder(heading[i] + turnRate[i] * DT, 2.0 * StrictMath.PI);
    thrust[i] = input.thrust();
  }

  boolean landed(int i) {
    return landedOn[i] != NOT_LANDED;
  }

  ShipState state(int i, double radius) {
    return new ShipState(
        x[i], y[i], vx[i], vy[i], heading[i], turnRate[i], thrust[i], radius, landed(i));
  }

  /** Adds one ship's state to a state sum, in a fixed order. */
  long hash(long hash, int i) {
    long h = hash;
    h = StateHash.mix(h, Double.doubleToLongBits(x[i]));
    h = StateHash.mix(h, Double.doubleToLongBits(y[i]));
    h = StateHash.mix(h, Double.doubleToLongBits(vx[i]));
    h = StateHash.mix(h, Double.doubleToLongBits(vy[i]));
    h = StateHash.mix(h, Double.doubleToLongBits(heading[i]));
    h = StateHash.mix(h, Double.doubleToLongBits(turnRate[i]));
    h = StateHash.mix(h, landedOn[i]);
    h = StateHash.mix(h, Double.doubleToLongBits(restX[i]));
    h = StateHash.mix(h, Double.doubleToLongBits(restY[i]));
    h = StateHash.mix(h, crushed[i] ? 1 : 0);
    return h;
  }
}
