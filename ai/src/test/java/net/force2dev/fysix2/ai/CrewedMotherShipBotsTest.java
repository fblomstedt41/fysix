package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.SplittableRandom;
import net.force2dev.fysix2.ai.api.Rival;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Crew;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.MotherShipState;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import org.junit.jupiter.api.Test;

/**
 * The game's bots and a mother ship that people crew (docs/adr/0117, addendum of the W9b gate):
 * with no ship of the people in play to hunt, the other team's bots go after the mother ship's
 * parts, so that the crew has someone to fight; they fire from outside its reach and keep out of
 * the way of its parts, and with its turrets gone they break its shield generator before its core,
 * which takes no damage while a generator stands.
 */
class CrewedMotherShipBotsTest {

  /** How long the enemy bots may take to reach the crewed mother ship and hurt it, in seconds. */
  private static final double WITHIN = 30;

  /** How long a match is played at most, in seconds: until Västra is broken up, or this. */
  private static final double LONGEST = 60;

  /**
   * How near Västra's centre a bot may fire from, in e: the shipped carrier's reach, 178 e from its
   * centre to the far side of its bow, and a fighter's radius beyond it.
   */
  private static final double OUTSIDE = 190;

  /** The seeds played. */
  private static final int SEEDS = 2;

  /**
   * What the match came to: the shots of the bots of team 1 and the least distance from Västra's
   * centre they fired from while it stood, when it was first hurt, the bots' deaths by flying into
   * an object, when Västra broke up (NaN for never), the longest spell after its first harm in
   * which it lost nothing, how long the match was played, and the scores.
   */
  private record Played(
      int botShots,
      double firedFrom,
      double firstHarm,
      int crashes,
      double broken,
      double still,
      double seconds,
      List<Integer> scores) {}

  /** Each seed's match, played once for all the tests. */
  private static final Played[] PLAYED = new Played[SEEDS + 1];

  private static synchronized Played played(int seed) {
    if (PLAYED[seed] == null) {
      PLAYED[seed] = idleCrew(seed);
    }
    return PLAYED[seed];
  }

  /**
   * Strid on Moderskeppen with four seats, teams 0, 1, 0 and 1, as the setup gives them: the two
   * people of team 0, seats 1 and 3, aboard Västra at its helm and its guns, touching nothing; the
   * game's bots of team 1, at medium, in seats 2 and 4. The carriers' launched fighters hold still,
   * and Östra's turrets do not reach Västra, so that only the bots can hurt it. Played until Västra
   * is broken up, or {@link #LONGEST} seconds.
   */
  private static Played idleCrew(long seed) {
    LevelDef level = TeamMatches.level("levels/moderskeppen.json");
    ShipDef fighter = BotWorlds.fighter();
    List<WeaponDef> weapons = TeamMatches.armed(GameBots.weapons(), level);
    int[] teams = {0, 1, 0, 1};
    List<net.force2dev.fysix2.sim.api.Pilot> pilots = new ArrayList<>();
    for (int team : teams) {
      pilots.add(GameBots.pilot(fighter, team, 3));
    }
    MatchSetup setup =
        new MatchSetup(
                level,
                BotWorlds.tuning(),
                TeamMatches.modernFor(300),
                weapons,
                pilots,
                seed,
                MatchSetup.BATTLE,
                TeamMatches.computerShips(level),
                null,
                MissionDef.MEDIUM,
                0)
            .withCrews(List.of(new Crew(0, 0, 2)));
    assertEquals(List.of(), Simulations.check(setup));
    Simulation sim = Simulations.create(setup);
    PersonalitiesDef.Personality one = GameBots.named().get(0);
    PersonalitiesDef.Personality two = GameBots.named().get(1);
    // The people's seats have no personality the bots know (docs/adr/0109).
    List<PersonalitiesDef.Personality> who = Arrays.asList(null, one, null, two);
    Rival[] bots = {
      null,
      GameBots.bot("medium", fighter, one, seed * 4 + 1, who),
      null,
      GameBots.bot("medium", fighter, two, seed * 4 + 3, who)
    };
    SplittableRandom random = new SplittableRandom(seed);
    double was = intact(sim.view().motherShips().get(0));
    int[] shots = {0};
    int[] crashes = {0};
    double[] firedFrom = {Double.MAX_VALUE};
    double firstHarm = Double.NaN;
    double lastHarm = 0;
    double still = 0;
    while (sim.tick() < LONGEST * 120
        && !sim.view().motherShips().get(0).destroyed()
        && !sim.view().match().over()) {
      List<PlayerInput> inputs = new ArrayList<>();
      for (int k = 0; k < 4; k++) {
        if (bots[k] == null) {
          inputs.add(PlayerInput.NONE);
        } else if (sim.tick() < 120) {
          // A second of drawn controls, as the soak plays, so that the seeds play apart.
          inputs.add(
              new PlayerInput(
                  (float) random.nextDouble(-1, 1), (float) random.nextDouble(), 0, Float.NaN));
        } else {
          inputs.add(bots[k].decide(sim.view(), k));
        }
      }
      // The carriers' launched fighters hold still, so that what hurts Västra is the bots'.
      for (int k = 4; k < sim.view().shipCount(); k++) {
        inputs.add(PlayerInput.NONE);
      }
      MotherShipState vastra = sim.view().motherShips().get(0);
      sim.step(
          new TickInput(sim.tick(), inputs, List.of()),
          event -> {
            for (Rival bot : bots) {
              if (bot != null) {
                bot.accept(event);
              }
            }
            if (event instanceof SimEvent.Fired f && (f.slot() == 1 || f.slot() == 3)) {
              shots[0]++;
              ShipState from = sim.view().ship(f.slot());
              firedFrom[0] =
                  Math.min(firedFrom[0], Math.hypot(from.x() - vastra.x(), from.y() - vastra.y()));
            }
            if (event instanceof SimEvent.Destroyed d
                && (d.slot() == 1 || d.slot() == 3)
                && d.cause() == SimEvent.DamageCause.OBJECT) {
              crashes[0]++;
            }
          });
      double now = sim.tick() / 120.0;
      double left = intact(sim.view().motherShips().get(0));
      if (left < was) {
        if (Double.isNaN(firstHarm)) {
          firstHarm = now;
        }
        still = Math.max(still, now - lastHarm);
        lastHarm = now;
      }
      was = left;
    }
    double seconds = sim.tick() / 120.0;
    boolean broken = sim.view().motherShips().get(0).destroyed();
    if (!broken && !Double.isNaN(firstHarm)) {
      still = Math.max(still, seconds - lastHarm);
    }
    return new Played(
        shots[0],
        firedFrom[0],
        Double.isNaN(firstHarm) ? Double.MAX_VALUE : firstHarm,
        crashes[0],
        broken ? seconds : Double.NaN,
        still,
        seconds,
        sim.view().teams().scores());
  }

  /** What a mother ship has left: its shield and its parts' hulls. */
  private static double intact(MotherShipState mother) {
    double left = mother.shield();
    for (MotherShipState.Part part : mother.parts()) {
      left += part.hull();
    }
    return left;
  }

  @Test
  void theOtherTeamsBotsGoAfterAMotherShipThatPeopleCrewAndHurtIt() {
    for (int seed = 1; seed <= SEEDS; seed++) {
      Played played = played(seed);
      assertTrue(
          played.botShots() > 0 && played.firstHarm() <= WITHIN,
          "seed "
              + seed
              + ": the bots of team 1 fired "
              + played.botShots()
              + " shots, and Västra was first hurt at "
              + played.firstHarm()
              + " s of "
              + played.seconds()
              + " s; scores "
              + played.scores());
    }
  }

  @Test
  void theBotsFireAtItFromOutsideItsReachAndDoNotFlyIntoIt() {
    // At the gate's second round they came at a part as at a ship, coasting in, and flew into the
    // hull from 9.6 s on (gate review W9b, round 2).
    for (int seed = 1; seed <= SEEDS; seed++) {
      Played played = played(seed);
      assertEquals(
          0,
          played.crashes(),
          "seed " + seed + ": the bots flew into an object in " + played.seconds() + " s");
      assertTrue(
          played.firedFrom() >= OUTSIDE,
          "seed " + seed + ": a bot fired from " + played.firedFrom() + " e of Västra's centre");
    }
  }

  @Test
  void theBotsBreakItsShieldGeneratorBeforeItsCoreAndBreakItUp() {
    // While a shield generator stands the core takes no damage. Aimed at the core once the
    // turrets were gone, the bots at the gate's second round could fire at it for minutes to no
    // effect (gate review W9b, round 2).
    for (int seed = 1; seed <= SEEDS; seed++) {
      Played played = played(seed);
      assertTrue(
          played.broken() <= LONGEST && played.still() < 10,
          "seed "
              + seed
              + ": Västra broken up at "
              + played.broken()
              + " s, its longest spell losing nothing "
              + played.still()
              + " s");
    }
  }

  @Test
  void aBotKeepsOutOfTheWayOfEveryCrewedMotherShipNotOnlyTheOneItAttacks() {
    // Both carriers crewed by people, seats 1 to 4, and a medium bot for each team in seats 5 and
    // 6: each bot attacks the other team's carrier, and passes its own. When the crash check saw
    // only the carrier the bot attacked, seed 3's bots flew into their own carrier once and seed
    // 4's twice, and 51 times in 20 such matches of two or four bots (gate review W9b, round 3,
    // flight-lab judge R3-N1).
    for (long seed = 3; seed <= 4; seed++) {
      List<String> hit = bothCrewed(seed);
      assertEquals(List.of(), hit, "seed " + seed + ": the bots flew into a carrier's parts");
    }
  }

  /**
   * Strid on Moderskeppen with six seats, teams 0, 1, 0, 1, 0 and 1: Västra crewed by seats 1 and
   * 3, Östra by seats 2 and 4, at their helms and guns and touching nothing; the game's first two
   * named bots, at medium, in seats 5 and 6. The carriers' launched fighters hold still. Played for
   * 120 s. Returns each bot's contact with a carrier's part, as "slot: part".
   */
  private static List<String> bothCrewed(long seed) {
    LevelDef level = TeamMatches.level("levels/moderskeppen.json");
    ShipDef fighter = BotWorlds.fighter();
    List<WeaponDef> weapons = TeamMatches.armed(GameBots.weapons(), level);
    List<net.force2dev.fysix2.sim.api.Pilot> pilots = new ArrayList<>();
    for (int k = 0; k < 6; k++) {
      pilots.add(GameBots.pilot(fighter, k % 2, 3));
    }
    MatchSetup setup =
        new MatchSetup(
                level,
                BotWorlds.tuning(),
                TeamMatches.modernFor(300),
                weapons,
                pilots,
                seed,
                MatchSetup.BATTLE,
                TeamMatches.computerShips(level),
                null,
                MissionDef.MEDIUM,
                0)
            .withCrews(List.of(new Crew(0, 0, 2), new Crew(1, 1, 3)));
    assertEquals(List.of(), Simulations.check(setup));
    Simulation sim = Simulations.create(setup);
    PersonalitiesDef.Personality one = GameBots.named().get(0);
    PersonalitiesDef.Personality two = GameBots.named().get(1);
    List<PersonalitiesDef.Personality> who = Arrays.asList(null, null, null, null, one, two);
    Rival[] bots = {
      null,
      null,
      null,
      null,
      GameBots.bot("medium", fighter, one, seed * 8 + 4, who),
      GameBots.bot("medium", fighter, two, seed * 8 + 5, who)
    };
    SplittableRandom random = new SplittableRandom(seed);
    List<String> hit = new ArrayList<>();
    while (sim.tick() < 120 * 120 && !sim.view().match().over()) {
      List<PlayerInput> inputs = new ArrayList<>();
      for (int k = 0; k < 6; k++) {
        if (bots[k] == null) {
          inputs.add(PlayerInput.NONE);
        } else if (sim.tick() < 120) {
          // A second of drawn controls, as the soak plays, so that the seeds play apart.
          inputs.add(
              new PlayerInput(
                  (float) random.nextDouble(-1, 1), (float) random.nextDouble(), 0, Float.NaN));
        } else {
          inputs.add(bots[k].decide(sim.view(), k));
        }
      }
      for (int k = 6; k < sim.view().shipCount(); k++) {
        inputs.add(PlayerInput.NONE);
      }
      sim.step(
          new TickInput(sim.tick(), inputs, List.of()),
          event -> {
            for (Rival bot : bots) {
              if (bot != null) {
                bot.accept(event);
              }
            }
            if (event instanceof SimEvent.Collided c
                && c.mover() == SimEvent.Mover.SHIP
                && c.moverIndex() >= 4
                && c.moverIndex() < 6
                && (c.surfaceId().startsWith("Västra.") || c.surfaceId().startsWith("Östra."))) {
              hit.add(c.moverIndex() + ": " + c.surfaceId());
            }
          });
    }
    return hit;
  }
}
