package net.force2dev.fysix2.ai;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.force2dev.fysix2.ai.api.Bots;
import net.force2dev.fysix2.ai.api.Rival;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;

/**
 * The bots the game fields, made as the game makes them (client-core's {@code GameMatch},
 * docs/adr/0092): a named opponent of {@link Bots#rival}, with the shipped bots' data and the
 * personality of a named bot from the shipped personalities, flying its class with all the game's
 * weapons, and a pilot of that class with the setup's default equipment, the afterburner, and full
 * magazines. The game seeds a bot by its slot; these are seeded by the match, so that no two
 * matches fly alike. The proofs of the bots fly these, so that a change to the game's bot moves
 * them.
 */
final class GameBots {

  private GameBots() {}

  private static final PersonalitiesDef PERSONALITIES = read();

  private static PersonalitiesDef read() {
    try (InputStream in =
        Files.newInputStream(Path.of("..", "assets", "data", "personalities.json"))) {
      return Formats.readPersonalities(in, "data/personalities.json");
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** The shipped named opponents' data. */
  static PersonalitiesDef personalities() {
    return PERSONALITIES;
  }

  /** The named opponents, in the data's order. */
  static List<PersonalitiesDef.Personality> named() {
    return PERSONALITIES.bots();
  }

  /** The named opponent of a name. */
  static PersonalitiesDef.Personality named(String name) {
    return PERSONALITIES.bot(name);
  }

  /**
   * The game's weapons, in the order the game lists them: the cannon, the bomb, the mine, shrapnel,
   * the spreader, the rocket, the missile and the laser.
   */
  static List<WeaponDef> weapons() {
    return ClassBalanceTest.weapons();
  }

  /** The setup's default equipment of every place (FX_R03.07): the afterburner. */
  static final Ability EQUIPMENT = Ability.AFTERBURNER;

  /** A pilot of a class as the setup gives one by default: the afterburner, full magazines. */
  static Pilot pilot(ShipDef ship, int team, int lives) {
    return new Pilot(ship, team, lives, EQUIPMENT);
  }

  /** A bot of the game: a named opponent at a difficulty level, flying a class. */
  static Rival bot(String level, ShipDef ship, PersonalitiesDef.Personality who, long seed) {
    return Bots.rival(BotWorlds.bots(), level, ship, weapons(), seed, PERSONALITIES, who);
  }

  /**
   * A bot of the game in a team mode, as the game makes it: knowing the personality of the bot of
   * each slot, null for a person's (docs/adr/0109).
   */
  static Rival bot(
      String level,
      ShipDef ship,
      PersonalitiesDef.Personality who,
      long seed,
      List<PersonalitiesDef.Personality> crew) {
    return Bots.rival(BotWorlds.bots(), level, ship, weapons(), seed, PERSONALITIES, who, crew);
  }

  /** What a duel came to: the winner or -1, whether on the clock, and each slot's crashes. */
  record Duel(int winner, boolean timeUp, List<Integer> crashes, long ticks) {}

  /**
   * A duel of two of the game's bots on a level, each with its personality, level and class: a
   * second of controls drawn from the seed first, as in the soak, so that no two duels play alike.
   * A crash is a death against a planet or a wall, whoever pushed the ship there.
   */
  static Duel duel(
      LevelDef level,
      RuleSet rules,
      ShipDef[] ships,
      String[] levels,
      PersonalitiesDef.Personality[] who,
      long seed) {
    List<WeaponDef> weapons = weapons();
    List<Pilot> pilots = new ArrayList<>();
    for (int k = 0; k < 2; k++) {
      pilots.add(pilot(ships[k], k, rules.lives()));
    }
    Simulation sim =
        Simulations.create(new MatchSetup(level, BotWorlds.tuning(), rules, weapons, pilots, 0L));
    Rival[] bots = {
      bot(levels[0], ships[0], who[0], seed * 2), bot(levels[1], ships[1], who[1], seed * 2 + 1)
    };
    SplittableRandom random = new SplittableRandom(seed);
    int[] crashes = new int[2];
    while (!sim.view().match().over()) {
      List<PlayerInput> inputs = new ArrayList<>();
      for (int k = 0; k < 2; k++) {
        inputs.add(
            sim.tick() < 120
                ? new PlayerInput(
                    (float) random.nextDouble(-1, 1),
                    (float) random.nextDouble(),
                    random.nextBoolean() ? PlayerInput.BUTTON_FIRE : 0,
                    Float.NaN)
                : bots[k].decide(sim.view(), k));
      }
      sim.step(
          new TickInput(sim.tick(), inputs, List.of()),
          event -> {
            // A named opponent learns who shot it down from the match's events, as in the game.
            bots[0].accept(event);
            bots[1].accept(event);
            if (event instanceof SimEvent.Destroyed d
                && d.slot() < 2
                && (d.cause() == SimEvent.DamageCause.BODY
                    || d.cause() == SimEvent.DamageCause.WALL)) {
              crashes[d.slot()]++;
            }
          });
    }
    return new Duel(
        sim.view().match().winner(),
        sim.tick() >= rules.timeLimit() * 120,
        List.of(crashes[0], crashes[1]),
        sim.tick());
  }
}
