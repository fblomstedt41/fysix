package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The duel bot plays each team mode by its priorities (docs/adr/0063, 0081): on a shipped level of
 * each, two bots against two score what the mode scores, and nothing else, and the match ends.
 */
class TeamBotsTest {

  /** For each mode a shipped level of it, and what the mode scores. */
  private static final Object[][] MODES = {
    {MatchSetup.BATTLE, "levels/dubbelstjarnan.json", SimEvent.Score.KILL},
    {MatchSetup.FLAG, "levels/dubbelstjarnan.json", SimEvent.Score.CAPTURE},
    {MatchSetup.COLLECT, "levels/vagskalen.json", SimEvent.Score.CRYSTAL},
    {MatchSetup.BALL, "levels/fyrklovern.json", SimEvent.Score.GOAL},
    {MatchSetup.HOLD, "levels/fyrklovern.json", SimEvent.Score.HOLD},
  };

  @Test
  @Krav({"FX_R09.01.05", "FX_R09.01.06", "FX_R09.01.07", "FX_R09.01.08", "FX_R09.01.09"})
  void botsScoreInEveryTeamModeAndEveryMatchEnds() {
    for (Object[] mode : MODES) {
      LevelDef level = TeamMatches.level((String) mode[1]);
      int points = 0;
      List<SimEvent.Score> kinds = new ArrayList<>();
      for (long seed = 1; seed <= 4 && points == 0; seed++) {
        TeamMatches.Result result =
            TeamMatches.play(level, (String) mode[0], 120, 3, seed, 0, 0, 1, 1);
        assertTrue(result.ticks() <= 120 * 120, mode[0] + " ended");
        points += result.points();
        for (SimEvent.Score kind : result.kinds()) {
          if (!kinds.contains(kind)) {
            kinds.add(kind);
          }
        }
      }
      assertTrue(points > 0, mode[0] + ": the bots scored in four matches of two minutes");
      assertEquals(List.of(mode[2]), kinds, mode[0] + " scores its own kind of points only");
    }
  }

  @Test
  @Krav("FX_R09.09")
  void inHoldTheZoneOnTheMoonCarouselTheGamesBotsKeepPaceWithTheMoonsAndHoldTheirZones() {
    // Each zone to hold on Månkarusellen is a ring round a moon that goes round the planet, so a
    // bot must keep pace with the moon to stay in it (docs/adr/0081, 0092). Four of the game's
    // bots, as the four seats name them, two against two, for a minute with no limit of points.
    LevelDef level = TeamMatches.level("levels/mankarusellen.json");
    List<PersonalitiesDef.Personality> who = new ArrayList<>();
    for (String name : List.of("Ada", "Bruno", "Cleo", "Dag")) {
      who.add(GameBots.named(name));
    }
    for (long seed = 1; seed <= 2; seed++) {
      TeamMatches.Played match =
          TeamMatches.playGame(
              level,
              MatchSetup.HOLD,
              60,
              0,
              seed,
              "medium",
              Collections.nCopies(4, BotWorlds.fighter()),
              new int[] {0, 1, 0, 1},
              who);
      String where = String.format(Locale.ROOT, "seed %d: %s", seed, match);
      assertTrue(match.inZone() > 0.5, "most of the ships' time in a zone, " + where);
      assertTrue(
          match.pointsByKind().getOrDefault(SimEvent.Score.HOLD, 0) > 60,
          "a team holds a zone for more than a minute of the two teams' minutes, " + where);
    }
  }

  @Test
  @Krav({"FX_R09.07", "FX_R09.01.06"})
  void aBotGoesForTheShipThatCarriesItsTeamsFlagAndOneOfTheOtherTeamFetchesIt() {
    LevelDef level = TeamMatches.level("levels/dubbelstjarnan.json");
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                BotWorlds.tuning(),
                TeamMatches.modernFor(120),
                BotWorlds.weapons(),
                List.of(new Pilot(BotWorlds.fighter(), 0, 3), new Pilot(BotWorlds.fighter(), 1, 3)),
                1L,
                MatchSetup.FLAG,
                List.of(),
                null,
                MissionDef.MEDIUM,
                0));
    Bot fetcher = BotWorlds.bot("medium", 1);
    boolean taken = false;
    for (int t = 0; t < 120 * 60 && !taken; t++) {
      List<SimEvent> events = new ArrayList<>();
      sim.step(
          new TickInput(
              sim.tick(), List.of(fetcher.decide(sim.view(), 0), PlayerInput.NONE), List.of()),
          events::add);
      taken |=
          events.stream()
              .anyMatch(e -> e instanceof SimEvent.ObjectTaken o && o.id().equals("blå-flaggan"));
    }
    assertTrue(taken, "the bot of team 0 flew to the other team's flag and took it");
    // Now the carrier is the one a bot of team 1 goes for, whoever is nearer.
    Bot guard = BotWorlds.bot("medium", 2);
    double before =
        StrictMath.hypot(
            sim.view().ship(1).x() - sim.view().ship(0).x(),
            sim.view().ship(1).y() - sim.view().ship(0).y());
    int fired = 0;
    for (int t = 0; t < 120 * 10; t++) {
      List<SimEvent> events = new ArrayList<>();
      sim.step(
          new TickInput(
              sim.tick(), List.of(PlayerInput.NONE, guard.decide(sim.view(), 1)), List.of()),
          events::add);
      fired +=
          (int) events.stream().filter(e -> e instanceof SimEvent.Fired f && f.slot() == 1).count();
      if (sim.view().status(0).destroyed()) {
        break;
      }
    }
    double after =
        StrictMath.hypot(
            sim.view().ship(1).x() - sim.view().ship(0).x(),
            sim.view().ship(1).y() - sim.view().ship(0).y());
    assertTrue(
        sim.view().status(0).destroyed() || after < before,
        "team 1's bot closes on the carrier: " + before + " to " + after);
    assertTrue(fired > 0, "and fires at it");
    assertEquals(1, sim.view().status(1).team());
  }
}
