package net.force2dev.fysix2.ai.internal;

import java.util.List;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.format.api.BotsDef;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The pilot of a computer's slot (FX_R12.06, FX_R12.07). Each time a ship comes into play in the
 * slot it reads which of the level's computer ships it is, and flies it as a {@link DuelBot} of the
 * difficulty level with that ship's class and behaviour; a slot of the mode Waves gets a new ship,
 * perhaps of another class, with every wave.
 */
public final class ComputerBot implements Bot {

  /**
   * Spreads the seeds of the ships one slot flies, one after another: a large odd number, so that
   * no two lives of a slot draw the same aim errors.
   */
  private static final long LIFE_SEED = 0x9E3779B97F4A7C15L;

  private final BotsDef bots;
  private final BotsDef.Level level;
  private final LevelDef map;
  private final List<ShipDef> ships;
  private final List<WeaponDef> weapons;
  private final long seed;

  /** The pilot of the ship in play, or null while the slot has none. */
  private DuelBot pilot;

  /** How many ships the slot has had. */
  private long lives;

  /**
   * Creates the pilot of a slot.
   *
   * @param bots the bots' data
   * @param level the difficulty level
   * @param map the level played, for the paths and zones its ships name
   * @param ships the ship classes its ships may fly
   * @param weapons the match's weapons
   * @param seed the seed of its aim errors
   */
  public ComputerBot(
      BotsDef bots,
      BotsDef.Level level,
      LevelDef map,
      List<ShipDef> ships,
      List<WeaponDef> weapons,
      long seed) {
    this.bots = bots;
    this.level = level;
    this.map = map;
    this.ships = List.copyOf(ships);
    this.weapons = List.copyOf(weapons);
    this.seed = seed;
  }

  /**
   * The pilot of the ship in play, for the tests that ask what it is doing.
   *
   * @return the pilot, or null while the slot has no ship in play
   */
  public DuelBot pilot() {
    return pilot;
  }

  @Override
  public PlayerInput decide(WorldView view, int slot) {
    if (view.status(slot).destroyed()) {
      pilot = null;
      return PlayerInput.NONE;
    }
    if (pilot == null) {
      EnemyDef enemy = view.enemy(slot);
      ShipDef ship = classOf(enemy);
      pilot =
          new DuelBot(
              bots.behaviour(),
              level,
              ship,
              seed + LIFE_SEED * lives++,
              Orders.of(enemy, map, ship, weapons));
    }
    return pilot.decide(view, slot);
  }

  private ShipDef classOf(EnemyDef enemy) {
    if (enemy == null) {
      throw new IllegalStateException("a computer's pilot flies a slot of the players");
    }
    for (ShipDef ship : ships) {
      if (ship.id().equals(enemy.ship())) {
        return ship;
      }
    }
    throw new IllegalStateException("no ship class '" + enemy.ship() + "' for " + enemy.id());
  }
}
