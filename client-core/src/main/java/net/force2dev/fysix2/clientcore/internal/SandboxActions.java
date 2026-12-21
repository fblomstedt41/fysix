package net.force2dev.fysix2.clientcore.internal;

import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * What the sandbox's two keys ask the simulation for: both act a set distance in front of the
 * ship's nose (FX_R09.13).
 */
public final class SandboxActions {

  private SandboxActions() {}

  private static double[] inFront(ShipState ship, ClientTuning tuning) {
    double distance = tuning.sandboxDistance();
    return new double[] {
      ship.x() + Math.cos(ship.heading()) * distance, ship.y() + Math.sin(ship.heading()) * distance
    };
  }

  /**
   * Why no object can be put in front of the ship: in a wall, in a body, or the world is full.
   *
   * @param view the world
   * @param tuning the client's values
   * @return the reason, or an empty text when one can
   */
  public static String objectProblem(WorldView view, ClientTuning tuning) {
    double[] at = inFront(view.ship(0), tuning);
    return view.placementProblem(at[0], at[1], tuning.sandboxObjectRadius());
  }

  /**
   * A loose object in front of the ship, moving as the ship does.
   *
   * @param view the world
   * @param tuning the client's values
   * @return the command
   */
  public static Command.SpawnFreeBody objectInFront(WorldView view, ClientTuning tuning) {
    ShipState ship = view.ship(0);
    double[] at = inFront(ship, tuning);
    return new Command.SpawnFreeBody(
        at[0],
        at[1],
        ship.velocityX(),
        ship.velocityY(),
        tuning.sandboxObjectRadius(),
        tuning.sandboxObjectMass());
  }

  /**
   * An explosion in front of the ship.
   *
   * @param view the world
   * @param tuning the client's values
   * @return the command
   */
  public static Command.Explode blastInFront(WorldView view, ClientTuning tuning) {
    double[] at = inFront(view.ship(0), tuning);
    return new Command.Explode(at[0], at[1], tuning.blastPush(), tuning.blastRadius());
  }
}
