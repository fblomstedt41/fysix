package net.force2dev.fysix2.session.api;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.sim.api.EventSink;
import net.force2dev.fysix2.sim.api.MotherShipState;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Counts, per player, what happened in a match (FX_R13.01), and books every shot, hit and destroyed
 * ship on the right player (FX_R06.09), a crewed mother ship's turrets' on its gunner (FX_R03.13).
 * Everything is counted from the simulation's events and its view after each step, so the same
 * recording always gives the same numbers. In a mission, flight time, fuel used and top speed are
 * counted up to and with the step that ends it; shots, hits, kills, losses, crashes and sling
 * bonuses are counted from the events until the match ends (docs/adr/0078).
 *
 * <p>Register it with {@link Match#addEventListener} and {@link Match#addInputListener}.
 */
public final class MatchStats implements EventSink, Match.InputListener {

  private final WorldView view;
  private final int[] shots;
  private final int[] hits;
  private final int[] kills;
  private final int[] losses;
  private final int[] crashes;
  private final int[] slings;
  private final long[] flightSteps;
  private final double[] fuelUsed;
  private final double[] topSpeed;
  private final double[] lastFuel;
  private boolean missionOver;

  /**
   * Starts counting at the start of a match.
   *
   * @param view the match's world
   */
  public MatchStats(WorldView view) {
    this.view = view;
    int n = view.shipCount();
    shots = new int[n];
    hits = new int[n];
    kills = new int[n];
    losses = new int[n];
    crashes = new int[n];
    slings = new int[n];
    flightSteps = new long[n];
    fuelUsed = new double[n];
    topSpeed = new double[n];
    lastFuel = new double[n];
    for (int i = 0; i < n; i++) {
      lastFuel[i] = view.status(i).fuel();
    }
  }

  @Override
  public void accept(SimEvent event) {
    switch (event) {
      case SimEvent.Fired fired -> shots[fired.slot()]++;
      case SimEvent.TurretFired fired -> {
        // A crewed mother ship's turret fires for its gunner (FX_R03.13, docs/adr/0117).
        int gunner = gunnerOf(fired.turret());
        if (gunner >= 0) {
          shots[gunner]++;
        }
      }
      case SimEvent.Damaged damaged -> {
        if (damaged.cause() == SimEvent.DamageCause.SHOT
            && damaged.by() >= 0
            && damaged.by() != damaged.slot()) {
          hits[damaged.by()]++;
        }
      }
      case SimEvent.Destroyed destroyed -> {
        losses[destroyed.slot()]++;
        if (destroyed.by() >= 0 && destroyed.by() != destroyed.slot()) {
          kills[destroyed.by()]++;
        } else {
          crashes[destroyed.slot()]++;
        }
      }
      case SimEvent.SlingBonus bonus -> slings[bonus.slot()]++;
      default -> {}
    }
  }

  /** The gunner of the crewed mother ship a turret is a part of, or -1. */
  private int gunnerOf(String turret) {
    for (MotherShipState mother : view.motherShips()) {
      if (mother.gunner() >= 0) {
        for (MotherShipState.Part part : mother.parts()) {
          if (part.id().equals(turret)) {
            return mother.gunner();
          }
        }
      }
    }
    return -1;
  }

  @Override
  public void stepped(TickInput input) {
    // A mission that is over is no longer flown, though the match goes on a moment before its
    // results: its flight time, fuel and top speed are those up to the step that ended it, as the
    // mission's own time and fuel are (docs/adr/0078).
    if (missionOver) {
      return;
    }
    missionOver = view.mission().over();
    for (int i = 0; i < shots.length; i++) {
      ShipState ship = view.ship(i);
      ShipStatus status = view.status(i);
      if (!status.destroyed() && !ship.landed()) {
        flightSteps[i]++;
      }
      topSpeed[i] = StrictMath.max(topSpeed[i], ship.speed());
      // Fuel only goes down in a match, but comes back full with a new ship.
      if (status.fuel() < lastFuel[i]) {
        fuelUsed[i] += lastFuel[i] - status.fuel();
      }
      lastFuel[i] = status.fuel();
    }
  }

  /**
   * What each player did so far.
   *
   * @return one entry per slot, in slot order; the computer's ships' slots come after the players'
   *     (docs/adr/0065)
   */
  public List<PlayerStats> players() {
    List<PlayerStats> all = new ArrayList<>();
    for (int i = 0; i < shots.length; i++) {
      all.add(
          new PlayerStats(
              shots[i],
              hits[i],
              kills[i],
              losses[i],
              crashes[i],
              flightSteps[i] * SimConstants.TICK_SECONDS,
              fuelUsed[i],
              topSpeed[i],
              slings[i]));
    }
    return all;
  }
}
