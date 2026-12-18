package net.force2dev.fysix2.ai;

import static java.lang.Double.NaN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.ai.api.Bots;
import net.force2dev.fysix2.ai.internal.DuelBot;
import net.force2dev.fysix2.format.api.BaseDef;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.FlagDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TetherState;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.WorldView;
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
  void theSoakAndTheBalanceSeriesPlayEveryShippedTeamLevel() throws java.io.IOException {
    // A team level added to the game but not to TeamMatches.LEVELS would never meet the soak or
    // the balance series (telemetry review, W9b gate, B1: Moderskeppen was left out).
    List<String> team =
        List.of(
            MatchSetup.BATTLE,
            MatchSetup.FLAG,
            MatchSetup.COLLECT,
            MatchSetup.BALL,
            MatchSetup.HOLD);
    List<String> shipped = new ArrayList<>();
    try (java.util.stream.Stream<java.nio.file.Path> files =
        java.nio.file.Files.list(java.nio.file.Path.of("..", "assets", "levels"))) {
      for (java.nio.file.Path file : files.sorted().toList()) {
        String path = "levels/" + file.getFileName();
        if (TeamMatches.level(path).modes().stream().anyMatch(team::contains)) {
          shipped.add(path);
        }
      }
    }
    assertEquals(shipped, TeamMatches.LEVELS.stream().sorted().toList());
  }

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
    // bot must keep pace with the moon to stay in it (docs/adr/0081, 0092). Two of the game's
    // bots, as the first two seats name them, one against one, for a minute with no limit of
    // points: a team of one has no ship to send to the other moon, so each holds the zone nearest
    // it (docs/adr/0096; a team of two contests, as the next test shows).
    LevelDef level = TeamMatches.level("levels/mankarusellen.json");
    List<PersonalitiesDef.Personality> who =
        List.of(GameBots.named("Ada"), GameBots.named("Bruno"));
    for (long seed = 1; seed <= 2; seed++) {
      TeamMatches.Played match =
          TeamMatches.playGame(
              level,
              MatchSetup.HOLD,
              60,
              0,
              seed,
              "medium",
              Collections.nCopies(2, BotWorlds.fighter()),
              new int[] {0, 1},
              who);
      String where = String.format(Locale.ROOT, "seed %d: %s", seed, match);
      assertTrue(match.inZone() > 0.5, "most of the ships' time in a zone, " + where);
      assertTrue(
          match.pointsByKind().getOrDefault(SimEvent.Score.HOLD, 0) > 60,
          "a team holds a zone for more than a minute of the two teams' minutes, " + where);
    }
  }

  @Test
  @Krav("FX_R09.09")
  void inHoldTheZoneOnTheMoonCarouselABotOfEachTeamGoesToContestTheZoneTheOtherTeamHolds() {
    // Each team holds the moon nearest it; with nothing sending a ship to the other moon, the teams
    // never met (telemetry W8 round 2, D2: never within 1,530 e). Of a team of two, one goes to
    // contest the zone the other team holds alone, the other holds (docs/adr/0096); the more
    // cautious contests (docs/adr/0109: Cleo and Bruno here). Four of the game's bots, as the four
    // seats name them, two against two, for 45 s.
    LevelDef level = TeamMatches.level("levels/mankarusellen.json");
    List<PersonalitiesDef.Personality> who = new ArrayList<>();
    for (String name : List.of("Ada", "Bruno", "Cleo", "Dag")) {
      who.add(GameBots.named(name));
    }
    double notice = BotWorlds.bots().behaviour().notice();
    for (long seed = 1; seed <= 2; seed++) {
      TeamMatches.Played match =
          TeamMatches.playGame(
              level,
              MatchSetup.HOLD,
              45,
              0,
              seed,
              "medium",
              Collections.nCopies(4, BotWorlds.fighter()),
              new int[] {0, 1, 0, 1},
              who);
      assertTrue(
          match.closest() < notice,
          String.format(
              Locale.ROOT,
              "seed %d: ships of the two teams came within notice, %.0f e, of each other in 45"
                  + " s; nearest %.0f e",
              seed,
              notice,
              match.closest()));
    }
  }

  @Test
  @Krav({"FX_R09.09", "FX_R12.09"})
  void inHoldTheZoneTheBoldestBotOfATeamHoldsAndTheMoreCautiousGoesToContest() {
    // A cautious bot that holds loses its zone, and the team order put the cautious Gry first, so
    // that she held for the other team in every match with one person (telemetry W8 round 3, D1).
    // Which bot of a team holds is chosen by personality, not by slot: the least cautious holds
    // (docs/adr/0109). Two against two on Månkarusellen, no limit: Gry, first by slot of her team
    // and the most cautious of it, goes to contest the zone Ada holds for the other team, and
    // Holger, the boldest, holds the zone that Cleo comes to contest.
    LevelDef level = TeamMatches.level("levels/mankarusellen.json");
    List<String> names = List.of("Gry", "Ada", "Holger", "Cleo");
    List<PersonalitiesDef.Personality> who = new ArrayList<>();
    for (String name : names) {
      who.add(GameBots.named(name));
    }
    for (long seed = 1; seed <= 2; seed++) {
      String[] most = mostTimeInZone(level, seed, who, 45);
      String where = String.format(Locale.ROOT, "seed %d: %s in %s", seed, names, List.of(most));
      assertEquals(most[1], most[0], "Gry contests the zone Ada holds, " + where);
      assertEquals(most[3], most[2], "Cleo contests the zone Holger holds, " + where);
      assertTrue(!most[0].equals(most[2]), "Gry and Holger keep apart, " + where);
    }
  }

  /**
   * Plays Håll zonen of the game's bots, two teams alternating by slot, and gives the zone each
   * slot spent most of its time in play inside, after the first second; "none" for none.
   */
  private static String[] mostTimeInZone(
      LevelDef level, long seed, List<PersonalitiesDef.Personality> who, double seconds) {
    int n = who.size();
    List<java.util.Map<String, Integer>> ticks = new ArrayList<>();
    for (int i = 0; i < n; i++) {
      ticks.add(new java.util.LinkedHashMap<>());
    }
    int[] teams = new int[n];
    for (int i = 0; i < n; i++) {
      teams[i] = i % 2;
    }
    TeamMatches.playGame(
        level,
        MatchSetup.HOLD,
        seconds,
        0,
        seed,
        "medium",
        Collections.nCopies(n, BotWorlds.fighter()),
        teams,
        who,
        view -> {
          if (view.tick() < 120) {
            return;
          }
          for (int i = 0; i < n; i++) {
            if (view.status(i).destroyed()) {
              continue;
            }
            ShipState ship = view.ship(i);
            for (var zone : view.teams().zones()) {
              double d = StrictMath.hypot(ship.x() - zone.x(), ship.y() - zone.y());
              if (d >= zone.inner() && d <= zone.outer()) {
                ticks.get(i).merge(zone.id(), 1, Integer::sum);
              }
            }
          }
        });
    String[] most = new String[n];
    for (int i = 0; i < n; i++) {
      most[i] = "none";
      int best = 0;
      for (var e : ticks.get(i).entrySet()) {
        if (e.getValue() > best) {
          best = e.getValue();
          most[i] = e.getKey();
        }
      }
    }
    return most;
  }

  @Test
  @Krav("FX_R09.09")
  void inCollectOnTheMoonCarouselABotOfEachTeamContestsTheOtherTeamsCrystals() {
    // Two against two on Månkarusellen, each team collected on its own side and brought its
    // crystals to a base the other team did not use: a race with the teams never nearer than
    // 2,443 e (median; telemetry W8 round 3, D3). Of a team of two, the more cautious bot, carrying
    // nothing, goes after a carrier of the other team wherever it is (docs/adr/0109). Four of the
    // game's bots, as the four seats name them, for a minute.
    LevelDef level = TeamMatches.level("levels/mankarusellen.json");
    List<PersonalitiesDef.Personality> who = new ArrayList<>();
    for (String name : List.of("Ada", "Bruno", "Cleo", "Dag")) {
      who.add(GameBots.named(name));
    }
    double notice = BotWorlds.bots().behaviour().notice();
    for (long seed = 1; seed <= 2; seed++) {
      TeamMatches.Played match =
          TeamMatches.playGame(
              level,
              MatchSetup.COLLECT,
              60,
              0,
              seed,
              "medium",
              Collections.nCopies(4, BotWorlds.fighter()),
              new int[] {0, 1, 0, 1},
              who);
      assertTrue(
          match.closest() < notice,
          String.format(
              Locale.ROOT,
              "seed %d: ships of the two teams came within notice, %.0f e, of each other in a"
                  + " minute; nearest %.0f e",
              seed,
              notice,
              match.closest()));
    }
  }

  @Test
  @Krav("FX_R09.09")
  void inHoldTheZoneTwoBotsSharingTheRingRoundVagskalensPlanetGoRoundItToEachOther() {
    // Vågskålen's one zone is a ring round its planet. A shared zone scores for nobody, and two
    // bots that each held the ring on its own side sat 1,075 e apart across the planet for the
    // whole match (telemetry W8 round 2, D1). A bot that shares its zone with a ship it cannot
    // shoot at goes round the zone toward it (docs/adr/0096). One against one, so that no bot
    // goes to contest a zone: it is the shared zone that brings them together. The pairs and
    // seeds are those the soak seats that sat apart before.
    LevelDef level = TeamMatches.level("levels/vagskalen.json");
    double notice = BotWorlds.bots().behaviour().notice();
    long[] seeds = {3, 5};
    String[][] pairs = {{"Dag", "Esme"}, {"Frej", "Gry"}};
    for (int k = 0; k < seeds.length; k++) {
      TeamMatches.Played match =
          TeamMatches.playGame(
              level,
              MatchSetup.HOLD,
              60,
              0,
              seeds[k],
              "medium",
              Collections.nCopies(2, BotWorlds.fighter()),
              new int[] {0, 1},
              List.of(GameBots.named(pairs[k][0]), GameBots.named(pairs[k][1])));
      assertTrue(
          match.closest() < notice,
          String.format(
              Locale.ROOT,
              "seed %d, %s against %s: the two came within notice, %.0f e, of each other in a"
                  + " minute; nearest %.0f e",
              seeds[k],
              pairs[k][0],
              pairs[k][1],
              notice,
              match.closest()));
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

  /**
   * A team match of the game's kit on a level: slot 0 of team 0 and slot 1 of team 1, both pilots
   * as the setup gives them by default.
   */
  private static Simulation twoTeams(LevelDef level, String mode) {
    return Simulations.create(
        new MatchSetup(
            level,
            BotWorlds.tuning(),
            TeamMatches.modernFor(120),
            GameBots.weapons(),
            List.of(
                GameBots.pilot(BotWorlds.fighter(), 0, 3),
                GameBots.pilot(BotWorlds.fighter(), 1, 3)),
            1L,
            mode,
            List.of(),
            null,
            MissionDef.MEDIUM,
            0));
  }

  /** Steps a match with a bot in slot 0 and slot 1 still, until a step's events say so. */
  private static int stepUntil(
      Simulation sim, Bot bot, int seconds, java.util.function.Predicate<SimEvent> what) {
    for (int t = 0; t < 120 * seconds; t++) {
      List<SimEvent> events = new ArrayList<>();
      sim.step(
          new TickInput(
              sim.tick(), List.of(bot.decide(sim.view(), 0), PlayerInput.NONE), List.of()),
          events::add);
      if (events.stream().anyMatch(what)) {
        return t;
      }
    }
    return -1;
  }

  /**
   * In Boll on Brunnarna the ball lies on the floor, and the hook reaches it only from nearer the
   * floor than a cautious bot's margin and the path it would coast in the pull: the game's bot
   * comes that near to hook it (docs/adr/0092 D5, item 1). Cleo, the named opponent of most caution
   * and so the widest margin, hooks it within a minute at each level; without that rule she hovers
   * over the ball out of reach (seen for 90 s at each level).
   */
  @Test
  void aCautiousBotComesDownNearTheFloorToHookTheBallLyingThere() {
    LevelDef level = TeamMatches.level("levels/brunnarna.json");
    for (String difficulty : BotWorlds.LEVELS) {
      Simulation sim = twoTeams(level, MatchSetup.BALL);
      Bot bot = GameBots.bot(difficulty, BotWorlds.fighter(), GameBots.named("Cleo"), 1);
      int hooked = -1;
      double lowest = Double.MAX_VALUE;
      for (int t = 0; t < 120 * 60 && hooked < 0; t++) {
        sim.step(
            new TickInput(
                sim.tick(), List.of(bot.decide(sim.view(), 0), PlayerInput.NONE), List.of()),
            e -> {});
        lowest = StrictMath.min(lowest, sim.view().ship(0).y());
        for (TetherState tether : sim.view().tethers()) {
          if (tether.slot() == 0 && tether.cargo().equals("bollen")) {
            hooked = t;
          }
        }
      }
      assertTrue(
          hooked >= 0,
          difficulty
              + ": Cleo hooked the ball within a minute; the ball at y "
              + sim.view().freeBody(0).y()
              + ", the ship's lowest "
              + lowest);
    }
  }

  /**
   * Vågskålen with team 1's flag, and its base, moved onto the planet's surface, on the side that
   * faces team 0: a flag that lies within the bot's margin of a body. Every other part of the level
   * is copied as it is, so that the test does not repeat the level format's long list.
   */
  private static LevelDef flagOnThePlanet() {
    LevelDef level = TeamMatches.level("levels/vagskalen.json");
    BodyDef planet = level.bodies().get(0);
    double x = planet.x() - planet.radius() - 8;
    List<FlagDef> flags =
        List.of(level.flags().get(0), new FlagDef("blå-flaggan", x, planet.y(), 7, 4, 1));
    List<BaseDef> bases =
        List.of(level.bases().get(0), new BaseDef("blå-basen", x - 130, planet.y(), 200, 1));
    try {
      RecordComponent[] parts = LevelDef.class.getRecordComponents();
      Object[] values = new Object[parts.length];
      Class<?>[] types = new Class<?>[parts.length];
      for (int i = 0; i < parts.length; i++) {
        types[i] = parts[i].getType();
        String name = parts[i].getName();
        values[i] =
            name.equals("flags")
                ? flags
                : name.equals("bases") ? bases : parts[i].getAccessor().invoke(level);
      }
      return LevelDef.class.getDeclaredConstructor(types).newInstance(values);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }

  /**
   * A flag lying on a planet's surface the game's bot comes in to and touches, though the surface
   * lies within its margin (docs/adr/0092 D5, item 1). Without that rule it cruises at it and its
   * crash avoidance holds it off.
   */
  @Test
  void aBotTouchesAFlagLyingOnAPlanetsSurfaceAndTakesIt() {
    Simulation sim = twoTeams(flagOnThePlanet(), MatchSetup.FLAG);
    Bot bot = GameBots.bot("medium", BotWorlds.fighter(), GameBots.named("Dag"), 1);
    int taken =
        stepUntil(
            sim,
            bot,
            30,
            e ->
                e instanceof SimEvent.ObjectTaken o
                    && o.slot() == 0
                    && o.id().equals("blå-flaggan"));
    assertTrue(taken >= 0, "the bot took the flag on the planet within half a minute");
  }

  /** What a bot that thinks for the first time chooses in a world. */
  private static DuelBot.Doing fresh(WorldView view) {
    DuelBot bot =
        (DuelBot) Bots.duel(BotWorlds.bots(), "medium", BotWorlds.fighter(), GameBots.weapons(), 0);
    bot.decide(view, 0);
    return bot.doing();
  }

  /** A shot of slot 1 coming down on slot 0 from 140 e above, at 700 e/s. */
  private static ShotState shotFromAbove(WorldView view) {
    ShipState me = view.ship(0);
    return new ShotState(
        me.x(), me.y() + 140, me.velocityX(), me.velocityY() - 700, 2, 1, "cannon", 0);
  }

  /**
   * A flag's carrier dodges fire whatever its shield, for its team scores only if it comes home
   * (docs/adr/0092 D5, item 2): on its way to the flag, with its shield full, the bot takes a shot
   * from above on its shield and flies on; carrying the flag home it dodges the same shot. Looked
   * at every fourth step of five seconds each way, where it is not keeping out of a crash.
   */
  @Test
  void aBotCarryingAFlagDodgesFireWithItsShieldFullWhereWithoutTheFlagItTakesTheShot() {
    Simulation sim = twoTeams(flagOnThePlanet(), MatchSetup.FLAG);
    Bot bot = GameBots.bot("medium", BotWorlds.fighter(), GameBots.named("Dag"), 1);
    double full = BotWorlds.fighter().shield();
    int compared = 0;
    for (int t = 0; t < 120 * 5; t++) {
      WorldView view = sim.view();
      assertEquals(full, view.status(0).shield());
      if (t % 4 == 0 && fresh(view) != DuelBot.Doing.AVOID_CRASH) {
        WorldView underFire = new AlteredView(view, List.of(shotFromAbove(view)), 0, NaN, NaN);
        assertTrue(fresh(underFire) != DuelBot.Doing.AVOID_SHOT, "without the flag, step " + t);
        compared++;
      }
      sim.step(
          new TickInput(
              sim.tick(), List.of(bot.decide(sim.view(), 0), PlayerInput.NONE), List.of()),
          e -> {});
    }
    assertTrue(
        stepUntil(sim, bot, 30, e -> e instanceof SimEvent.ObjectTaken o && o.slot() == 0) >= 0,
        "it took the flag");
    int dodged = 0;
    for (int t = 0; t < 120 * 5; t++) {
      WorldView view = sim.view();
      assertEquals(full, view.status(0).shield());
      assertEquals(0, view.teams().flags().get(1).carrier(), "it carries the flag");
      if (t % 4 == 0 && fresh(view) != DuelBot.Doing.AVOID_CRASH) {
        WorldView underFire = new AlteredView(view, List.of(shotFromAbove(view)), 0, NaN, NaN);
        assertEquals(DuelBot.Doing.AVOID_SHOT, fresh(underFire), "with the flag, step " + t);
        dodged++;
      }
      sim.step(
          new TickInput(
              sim.tick(), List.of(bot.decide(sim.view(), 0), PlayerInput.NONE), List.of()),
          e -> {});
    }
    assertTrue(compared > 60 && dodged > 60, compared + " steps without, " + dodged + " with");
  }
}
