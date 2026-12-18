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
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The game's bots and a mother ship that people crew (FX_R03.13, docs/adr/0117, addendum of the W9b
 * gate): with no ship of the people in play to hunt, the other team's bots go after the mother
 * ship's parts, so that the crew has someone to fight.
 */
class CrewedMotherShipBotsTest {

  /** How long the enemy bots may take to reach the crewed mother ship and hurt it, in seconds. */
  private static final double WITHIN = 30;

  /** What the match came to: the shots of the bots of team 1, and what Västra lost. */
  private record Played(int botShots, double lost, double seconds, List<Integer> scores) {}

  /**
   * Strid on Moderskeppen with four seats, teams 0, 1, 0 and 1, as the setup gives them: the two
   * people of team 0, seats 1 and 3, aboard Västra at its helm and its guns, touching nothing; the
   * game's bots of team 1, at medium, in seats 2 and 4. The carriers' launched fighters hold still,
   * and Östra's turrets do not reach Västra, so that only the bots can hurt it. Played until Västra
   * has lost something, or {@link #WITHIN} seconds.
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
    double whole = intact(sim.view().motherShips().get(0));
    int[] shots = {0};
    while (sim.tick() < WITHIN * 120
        && intact(sim.view().motherShips().get(0)) == whole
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
            }
          });
    }
    return new Played(
        shots[0],
        whole - intact(sim.view().motherShips().get(0)),
        sim.tick() / 120.0,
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
  @Krav("FX_R03.13")
  void theOtherTeamsBotsGoAfterAMotherShipThatPeopleCrewAndHurtIt() {
    for (long seed = 1; seed <= 2; seed++) {
      Played played = idleCrew(seed);
      assertTrue(
          played.botShots() > 0 && played.lost() > 0,
          "seed "
              + seed
              + ": the bots of team 1 fired "
              + played.botShots()
              + " shots, and Västra lost "
              + played.lost()
              + " in "
              + played.seconds()
              + " s; scores "
              + played.scores());
    }
  }
}
