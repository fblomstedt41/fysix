package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.MusicDef;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Which layers of the music are heard (FX_R15.06, docs/adr/0101): the calm one always; the layer of
 * tension over it while an enemy ship is near a player's; the layer of battle over both while shots
 * fly, explosions go off or a player is hit near a player's ship. A layer comes in at once and goes
 * only when its situation has been gone for a while; each fades in and out. Time is the caller's:
 * the mood reads no clock.
 */
public final class MusicMood {

  /**
   * What the music answers to in a frame.
   *
   * @param enemyNear an enemy ship in play is near a player's ship
   * @param fight a shot, an explosion or a hit near a player's ship
   */
  public record Situation(boolean enemyNear, boolean fight) {}

  private final AudioValues values;

  /** Seconds since an enemy was last near, and since the last fight. */
  private double sinceEnemy = Double.MAX_VALUE;

  private double sinceFight = Double.MAX_VALUE;

  /** How loud the layers of tension and battle are now, 0 to 1. */
  private double tension;

  private double battle;

  /**
   * Creates a calm mood.
   *
   * @param values how near is near, how long a layer holds and fades
   */
  public MusicMood(AudioValues values) {
    this.values = values;
  }

  /**
   * Answers a frame's situation.
   *
   * @param now the situation
   * @param seconds the time since the previous frame
   */
  public void update(Situation now, double seconds) {
    sinceEnemy = now.enemyNear() || now.fight() ? 0 : grow(sinceEnemy, seconds);
    sinceFight = now.fight() ? 0 : grow(sinceFight, seconds);
    double step = seconds / values.musicFade();
    tension = toward(tension, sinceEnemy <= values.tensionHold() ? 1 : 0, step);
    battle = toward(battle, sinceFight <= values.battleHold() ? 1 : 0, step);
  }

  private static double grow(double since, double seconds) {
    return since == Double.MAX_VALUE ? since : since + seconds;
  }

  private static double toward(double value, double target, double step) {
    return value < target ? Math.min(target, value + step) : Math.max(target, value - step);
  }

  /**
   * The highest layer the situation asks for now.
   *
   * @return one of {@link MusicDef#LAYERS}
   */
  public String layer() {
    if (sinceFight <= values.battleHold()) {
      return MusicDef.BATTLE;
    }
    return sinceEnemy <= values.tensionHold() ? MusicDef.TENSION : MusicDef.CALM;
  }

  /**
   * How loud a layer is now.
   *
   * @param layer one of {@link MusicDef#LAYERS}
   * @return 0 to 1; 1 for the calm layer
   */
  public double volume(String layer) {
    return switch (layer) {
      case MusicDef.TENSION -> tension;
      case MusicDef.BATTLE -> battle;
      default -> 1;
    };
  }

  /**
   * Reads a frame's situation from the world.
   *
   * @param view the world
   * @param events the events of the frame's steps
   * @param players the players' ships, the first slots
   * @param values how near is near
   * @return the situation
   */
  public static Situation situation(
      WorldView view, List<SimEvent> events, int players, AudioValues values) {
    boolean enemy = false;
    for (int p = 0; p < Math.min(players, view.shipCount()) && !enemy; p++) {
      ShipStatus player = view.status(p);
      if (player.destroyed()) {
        continue;
      }
      ShipState ship = view.ship(p);
      for (int other = 0; other < view.shipCount(); other++) {
        ShipStatus them = view.status(other);
        if (other != p
            && !them.destroyed()
            && them.team() != player.team()
            && near(view.ship(other).x(), view.ship(other).y(), ship, values.enemyNear())) {
          enemy = true;
          break;
        }
      }
    }
    boolean fight = false;
    for (SimEvent event : events) {
      fight |=
          switch (event) {
            case SimEvent.Fired fired -> nearPlayer(view, players, fired.x(), fired.y(), values);
            case SimEvent.TurretFired fired ->
                nearPlayer(view, players, fired.x(), fired.y(), values);
            case SimEvent.Exploded blast -> nearPlayer(view, players, blast.x(), blast.y(), values);
            case SimEvent.Damaged hit -> hit.slot() < players;
            default -> false;
          };
    }
    return new Situation(enemy, fight);
  }

  private static boolean nearPlayer(
      WorldView view, int players, double x, double y, AudioValues values) {
    for (int p = 0; p < Math.min(players, view.shipCount()); p++) {
      if (!view.status(p).destroyed() && near(x, y, view.ship(p), values.fightNear())) {
        return true;
      }
    }
    return false;
  }

  private static boolean near(double x, double y, ShipState ship, double distance) {
    return Math.hypot(x - ship.x(), y - ship.y()) <= distance;
  }
}
