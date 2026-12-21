package net.force2dev.fysix2.ai.internal;

import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.RaceStatus;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * A bot that races (FX_R09.01.02): it heads for the next gate from the side the gate points away
 * from, passes through it the way it points, and makes up for gravity as it goes. It does not fire.
 * It is the W5 proof that every race level can be finished, not an opponent to fear.
 */
public final class RacingBot implements Bot {

  /** The speed it keeps toward its target, in e/s, so that it can still turn for the next. */
  private static final double CRUISE = 260;

  /** How hard it corrects its velocity: one second to make up the difference. */
  private static final double GAIN = 1.5;

  /** The engine's push it counts on, in e/s²: the fighter's. */
  private static final double ENGINE = 200;

  /** How far before and after a gate, along its direction, it aims. */
  private static final double LEAD = 250;

  /** Turned this far from where it wants to push, it waits before it gives gas, in radians. */
  private static final double ALIGNED = 0.5;

  /** Creates the bot. */
  public RacingBot() {}

  @Override
  public PlayerInput decide(WorldView view, int slot) {
    RaceStatus race = view.race(slot);
    if (race.gates() == 0 || race.finished() || view.status(slot).destroyed()) {
      return PlayerInput.NONE;
    }
    GateDef gate = null;
    for (GateDef g : view.gates()) {
      if (g.number() == race.nextGate()) {
        gate = g;
      }
    }
    if (gate == null) {
      return PlayerInput.NONE;
    }
    ShipState ship = view.ship(slot);
    double dirX = StrictMath.cos(StrictMath.toRadians(gate.directionDegrees()));
    double dirY = StrictMath.sin(StrictMath.toRadians(gate.directionDegrees()));
    // Which side of the gate's line the ship is on: behind it is where a pass begins.
    double along = (ship.x() - gate.x()) * dirX + (ship.y() - gate.y()) * dirY;
    double across = -(ship.x() - gate.x()) * dirY + (ship.y() - gate.y()) * dirX;
    double targetX;
    double targetY;
    if (along < -20 && StrictMath.abs(across) < gate.width() / 2 + StrictMath.abs(along)) {
      // Behind the gate and in its funnel: straight through and a little beyond.
      targetX = gate.x() + dirX * LEAD;
      targetY = gate.y() + dirY * LEAD;
    } else {
      // On the wrong side, or far off to the side: go round to a point behind the gate.
      targetX = gate.x() - dirX * LEAD;
      targetY = gate.y() - dirY * LEAD;
    }
    double dx = targetX - ship.x();
    double dy = targetY - ship.y();
    double distance = StrictMath.sqrt(dx * dx + dy * dy);
    double speed = StrictMath.min(CRUISE, distance * 1.2 + 60);
    double wantX = distance > 0 ? dx / distance * speed : 0;
    double wantY = distance > 0 ? dy / distance * speed : 0;
    Vec2 pull = view.gravityAt(ship.x(), ship.y());
    double ax = (wantX - ship.velocityX()) * GAIN - pull.x();
    double ay = (wantY - ship.velocityY()) * GAIN - pull.y();
    double push = StrictMath.sqrt(ax * ax + ay * ay);
    double aim = StrictMath.atan2(ay, ax);
    double off = StrictMath.abs(StrictMath.IEEEremainder(aim - ship.heading(), 2 * StrictMath.PI));
    float thrust = off < ALIGNED ? (float) StrictMath.min(1, push / ENGINE) : 0f;
    return new PlayerInput(0f, thrust, 0, (float) aim);
  }
}
