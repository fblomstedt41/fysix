package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.lang.reflect.RecordComponent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.ai.api.Bots;
import net.force2dev.fysix2.ai.api.Rival;
import net.force2dev.fysix2.ai.internal.DuelBot;
import net.force2dev.fysix2.ai.internal.Personalities;
import net.force2dev.fysix2.ai.internal.RivalBot;
import net.force2dev.fysix2.format.api.BotsDef;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.sim.api.EventSink;
import net.force2dev.fysix2.sim.api.FlagStatus;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TeamStatus;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Named computer opponents with a personality, aggression and caution, that remember who last shot
 * them down (FX_R12.09, docs/adr/0082).
 */
class PersonalityTest {

  static PersonalitiesDef personalities() {
    try (InputStream in =
        Files.newInputStream(Path.of("..", "assets", "data", "personalities.json"))) {
      return Formats.readPersonalities(in, "data/personalities.json");
    } catch (IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  private static final PersonalitiesDef DATA = personalities();

  private static Rival rival(String level, PersonalitiesDef.Personality who, long seed) {
    return Bots.rival(
        BotWorlds.bots(), level, BotWorlds.fighter(), BotWorlds.weapons(), seed, DATA, who);
  }

  @Test
  @Krav("FX_R12.09")
  void aNeutralPersonalityFliesAsTheBotsDataSaysAndATraitScalesOnlyTheValuesItNames() {
    BotsDef bots = BotWorlds.bots();
    BotsDef.Behaviour values = bots.behaviour();
    BotsDef.Level medium = bots.level("medium");
    PersonalitiesDef.Personality neutral = PersonalitiesDef.NEUTRAL;
    assertEquals(values, Personalities.behaviour(values, DATA.effects(), neutral));
    assertEquals(medium, Personalities.level(medium, DATA.effects(), neutral));
    // Aggression at its most: eagerness up by its factor, closing in and dodging down by theirs.
    PersonalitiesDef.Personality fierce = new PersonalitiesDef.Personality("F", 1, 0.5);
    BotsDef.Behaviour f = Personalities.behaviour(values, DATA.effects(), fierce);
    assertEquals(values.closeIn() * 0.6, f.closeIn(), 1e-12);
    assertEquals(values.dodgeBelow() * 0.4, f.dodgeBelow(), 1e-12);
    assertEquals(values.margin(), f.margin(), "caution's own value is left alone");
    assertEquals(
        medium.eagerness() * 1.6,
        Personalities.level(medium, DATA.effects(), fierce).eagerness(),
        1e-12);
    // Caution at its most keeps farther from walls and turns back to repair sooner.
    PersonalitiesDef.Personality careful = new PersonalitiesDef.Personality("C", 0.5, 1);
    BotsDef.Behaviour c = Personalities.behaviour(values, DATA.effects(), careful);
    assertEquals(values.margin() * 1.6, c.margin(), 1e-12);
    assertEquals(values.repairBelow() * 1.5, c.repairBelow(), 1e-12);
    assertEquals(values.closeIn() * 1.2, c.closeIn(), 1e-12);
    assertEquals(medium, Personalities.level(medium, DATA.effects(), careful));
    // A neutral rival flies step for step as the duel bot with all its kit.
    Simulation a = Simulations.create(BotWorlds.match(DuelBotTest.open(6200, 5900), 3, 3));
    Simulation b = Simulations.create(BotWorlds.match(DuelBotTest.open(6200, 5900), 3, 3));
    Bot plain = Bots.duel(bots, "medium", BotWorlds.fighter(), BotWorlds.weapons(), 7);
    Rival same = rival("medium", neutral, 7);
    for (int t = 0; t < 120 * 20; t++) {
      PlayerInput first = plain.decide(a.view(), 0);
      assertEquals(first, same.decide(b.view(), 0), "step " + t);
      a.step(new TickInput(a.tick(), List.of(first, PlayerInput.NONE), List.of()), e -> {});
      b.step(new TickInput(b.tick(), List.of(first, PlayerInput.NONE), List.of()), same);
    }
    assertEquals("", same.name());
    assertEquals("Ada", rival("medium", DATA.bot("Ada"), 1).name());
  }

  /**
   * The shipped personalities scale the bots' data to values the bot can fly by: each a number,
   * above nothing where the data's is (the hard level's aim error stays 0), and a whole number
   * untouched. A share may pass 1, as Cleo's {@code dodgeBelow} does, and keeps its meaning
   * (docs/adr/0092, addendum of 2026-12-10).
   */
  @Test
  void everyNamedOpponentFliesByFiniteValuesAboveNothingAndTheWholeNumbersAsTheDataHasThem()
      throws ReflectiveOperationException {
    BotsDef bots = BotWorlds.bots();
    List<PersonalitiesDef.Effect> effects = DATA.effects();
    for (PersonalitiesDef.Personality who : DATA.bots()) {
      assertScaled(
          who.name(), bots.behaviour(), Personalities.behaviour(bots.behaviour(), effects, who));
      for (BotsDef.Level level : bots.levels()) {
        assertScaled(
            who.name() + " at " + level.id(), level, Personalities.level(level, effects, who));
      }
    }
  }

  private static void assertScaled(String who, Record data, Record scaled)
      throws ReflectiveOperationException {
    for (RecordComponent component : data.getClass().getRecordComponents()) {
      if (component.getType() != double.class) {
        continue;
      }
      double from = (Double) component.getAccessor().invoke(data);
      double to = (Double) component.getAccessor().invoke(scaled);
      String what = who + ", " + component.getName() + ": " + from + " becomes " + to;
      assertTrue(Double.isFinite(to), what);
      if (from > 0) {
        assertTrue(to > 0, what);
      } else {
        assertEquals(from, to, what);
      }
      if (BotsDef.WHOLE_VALUES.contains(component.getName())) {
        assertEquals(from, to, what + ", a whole number");
      }
    }
  }

  /**
   * An effect on a whole number of the data, given without the file that would refuse it, leaves
   * the number as it is, while the same effect on a fraction scales it (docs/adr/0119).
   */
  @Test
  void anEffectOnAWholeNumberLeavesItAsTheDataHasIt() {
    BotsDef.Behaviour data = BotWorlds.bots().behaviour();
    PersonalitiesDef.Personality bold = new PersonalitiesDef.Personality("Bold", 1, 0.5);
    List<PersonalitiesDef.Effect> effects =
        List.of(
            new PersonalitiesDef.Effect(PersonalitiesDef.AGGRESSION, "curveHeadings", 20),
            new PersonalitiesDef.Effect(PersonalitiesDef.AGGRESSION, "curveSpan", 2));
    BotsDef.Behaviour scaled = Personalities.behaviour(data, effects, bold);
    assertEquals(data.curveHeadings(), scaled.curveHeadings(), "a whole number");
    assertEquals(2 * data.curveSpan(), scaled.curveSpan(), 1e-12, "a fraction");
  }

  /** Slot 0 the bot, slot 1 a ship 700 e east, slot 2 a ship 300 e north: nearer. */
  private static Simulation threeShips() {
    return Simulations.create(
        BotWorlds.match(
            BotWorlds.level(
                List.of(
                    new SpawnDef(5000, 5000, 0),
                    new SpawnDef(5700, 5000, 0),
                    new SpawnDef(5000, 5300, 0)),
                List.of(),
                List.of(),
                new Point(0, 0)),
            3,
            3,
            3));
  }

  /** Runs until a ship other than the bot is destroyed by it; gives the slot, or -1 for none. */
  private static int firstShotDown(Simulation sim, Rival bot, int seconds) {
    for (int t = 0; t < 120 * seconds; t++) {
      List<SimEvent> events = new ArrayList<>();
      sim.step(
          new TickInput(
              sim.tick(),
              List.of(bot.decide(sim.view(), 0), PlayerInput.NONE, PlayerInput.NONE),
              List.of()),
          e -> {
            events.add(e);
            bot.accept(e);
          });
      for (SimEvent e : events) {
        if (e instanceof SimEvent.Destroyed d && d.by() == 0 && d.slot() != 0) {
          return d.slot();
        }
      }
    }
    return -1;
  }

  @Test
  @Krav("FX_R12.09")
  void aBotPrefersTheShipThatLastShotItDownToANearerOneUntilItHasShotThatOneDown() {
    for (String level : BotWorlds.LEVELS) {
      // With nothing remembered it takes the nearer ship.
      Rival fresh = rival(level, DATA.bot("Dag"), 3);
      assertEquals(2, firstShotDown(threeShips(), fresh, 60), level + ": the nearest first");
      assertEquals(-1, fresh.shotDownBy(), "no one has shot it down");
      // Shot down by the ship farther off, as the match's events tell it, it goes for that one.
      Rival grudge = rival(level, DATA.bot("Dag"), 3);
      Simulation sim = threeShips();
      grudge.decide(sim.view(), 0);
      grudge.accept(new SimEvent.Destroyed(0, 0, 1, SimEvent.DamageCause.SHOT, 5000, 5000));
      assertEquals(1, grudge.shotDownBy());
      assertEquals(1, firstShotDown(sim, grudge, 60), level + ": the one that shot it down");
      // Avenged, it takes the nearest again, and still remembers who shot it down.
      assertEquals(1, grudge.shotDownBy());
      int next = firstShotDown(sim, grudge, 60);
      assertNotEquals(-1, next, level);
      // A ship shot down by itself, or by no ship, is no one to remember.
      grudge.accept(new SimEvent.Destroyed(0, 0, 0, SimEvent.DamageCause.WALL, 0, 0));
      grudge.accept(new SimEvent.Destroyed(0, 0, -1, SimEvent.DamageCause.BODY, 0, 0));
      assertEquals(1, grudge.shotDownBy());
      grudge.accept(new SimEvent.Destroyed(0, 0, 2, SimEvent.DamageCause.SHOT, 0, 0));
      assertEquals(2, grudge.shotDownBy(), "the last one to shoot it down");
    }
  }

  /**
   * A Strid in two teams: slot 0 the bot, of team 0; slot 1 a ship of team 1 700 e east, slot 2 a
   * ship of team 1 300 e north: nearer.
   */
  private static Simulation threeShipsInTeams() {
    LevelDef level =
        battle(
            BotWorlds.level(
                List.of(
                    new SpawnDef(5000, 5000, 0),
                    new SpawnDef(5700, 5000, 0),
                    new SpawnDef(5000, 5300, 0)),
                List.of(),
                List.of(),
                new Point(0, 0)));
    return Simulations.create(
        new MatchSetup(
            level,
            BotWorlds.tuning(),
            TeamMatches.modernFor(120),
            BotWorlds.weapons(),
            List.of(
                new Pilot(BotWorlds.fighter(), 0, 3),
                new Pilot(BotWorlds.fighter(), 1, 3),
                new Pilot(BotWorlds.fighter(), 1, 3)),
            0L,
            MatchSetup.BATTLE,
            List.of(),
            null,
            MissionDef.MEDIUM,
            0));
  }

  /**
   * The level made for Strid alone, and otherwise as it is: every part of the record copied, its
   * modes replaced, so that the test does not repeat the level format's long list.
   */
  private static LevelDef battle(LevelDef level) {
    try {
      RecordComponent[] parts = LevelDef.class.getRecordComponents();
      Object[] values = new Object[parts.length];
      Class<?>[] types = new Class<?>[parts.length];
      for (int i = 0; i < parts.length; i++) {
        types[i] = parts[i].getType();
        values[i] =
            parts[i].getName().equals("modes")
                ? List.of(LevelDef.MODE_BATTLE)
                : parts[i].getAccessor().invoke(level);
      }
      return LevelDef.class.getDeclaredConstructor(types).newInstance(values);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }

  /**
   * The world as it is, but that team 0's flag is carried by a ship: what a bot of team 0 sees when
   * a ship of the other team has taken its flag.
   */
  private static WorldView flagCarriedBy(WorldView world, int carrier) {
    return (WorldView)
        Proxy.newProxyInstance(
            WorldView.class.getClassLoader(),
            new Class<?>[] {WorldView.class},
            (proxy, method, args) -> {
              if (!method.getName().equals("teams")) {
                try {
                  return method.invoke(world, args);
                } catch (InvocationTargetException e) {
                  throw e.getCause();
                }
              }
              TeamStatus t = world.teams();
              FlagStatus flag =
                  new FlagStatus(
                      "röda-flaggan",
                      0,
                      FlagStatus.Where.CARRIED,
                      carrier,
                      world.ship(carrier).x(),
                      world.ship(carrier).y());
              return new TeamStatus(
                  t.on(),
                  t.mode(),
                  t.scores(),
                  t.scoreLimit(),
                  List.of(flag),
                  t.crystals(),
                  t.zones(),
                  t.byTeam(),
                  t.carry(),
                  t.tether());
            });
  }

  /**
   * Runs a team match until the bot in slot 0 destroys another ship, the bot seeing team 0's flag
   * carried by a ship when one is given; gives the slot, or -1 for none.
   */
  private static int firstShotDownInTeams(Simulation sim, Rival bot, int carrier, int seconds) {
    for (int t = 0; t < 120 * seconds; t++) {
      WorldView seen = carrier < 0 ? sim.view() : flagCarriedBy(sim.view(), carrier);
      List<SimEvent> events = new ArrayList<>();
      sim.step(
          new TickInput(
              sim.tick(),
              List.of(bot.decide(seen, 0), PlayerInput.NONE, PlayerInput.NONE),
              List.of()),
          e -> {
            events.add(e);
            bot.accept(e);
          });
      for (SimEvent e : events) {
        if (e instanceof SimEvent.Destroyed d && d.by() == 0 && d.slot() != 0) {
          return d.slot();
        }
      }
    }
    return -1;
  }

  @Test
  @Krav("FX_R12.09")
  void inATeamModeABotKeepsItsGrudgeButTheShipCarryingItsTeamsFlagComesFirst() {
    for (String level : BotWorlds.LEVELS) {
      // In a team mode as in a duel, the ship that shot it down before a nearer one.
      Rival grudge = rival(level, DATA.bot("Dag"), 3);
      Simulation sim = threeShipsInTeams();
      grudge.decide(sim.view(), 0);
      grudge.accept(new SimEvent.Destroyed(0, 0, 1, SimEvent.DamageCause.SHOT, 5000, 5000));
      assertEquals(1, firstShotDownInTeams(sim, grudge, -1, 60), level + ": the grudge");
      // A grudge against the nearer ship, but the farther carries its team's flag: the carrier
      // first, before both the grudge and the nearest (docs/adr/0085).
      Rival torn = rival(level, DATA.bot("Dag"), 3);
      Simulation flag = threeShipsInTeams();
      torn.decide(flag.view(), 0);
      torn.accept(new SimEvent.Destroyed(0, 0, 2, SimEvent.DamageCause.SHOT, 5000, 5000));
      assertEquals(2, torn.shotDownBy());
      assertEquals(1, firstShotDownInTeams(flag, torn, 1, 60), level + ": the flag's carrier");
      assertEquals(2, torn.shotDownBy(), "it still remembers who shot it down");
    }
  }

  /**
   * A duel of the game's kit on an empty field: slot 0 at 5 000, 5 000, heading east, and a fighter
   * that does nothing a gap east of it. Both are pilots as the setup gives them by default.
   */
  private static Simulation stillTarget(double gap) {
    return Simulations.create(
        new MatchSetup(
            DuelBotTest.open(5000 + gap, 5000),
            BotWorlds.tuning(),
            BotWorlds.modern(),
            GameBots.weapons(),
            List.of(
                GameBots.pilot(BotWorlds.fighter(), 0, 3),
                GameBots.pilot(BotWorlds.fighter(), 1, 3)),
            0L));
  }

  /** The game's named opponent, as {@code GameMatch} makes one. */
  private static Rival gameRival(String level, PersonalitiesDef.Personality who, long seed) {
    return Bots.rival(
        BotWorlds.bots(), level, BotWorlds.fighter(), GameBots.weapons(), seed, DATA, who);
  }

  /** Where a bot learns the match's events, as the game tells a named opponent them. */
  private static EventSink told(Bot bot) {
    return bot instanceof EventSink sink ? sink : e -> {};
  }

  /** Each step's controls of a bot in slot 0 of {@link #stillTarget}, for some seconds. */
  private static List<PlayerInput> flown(Bot bot, double gap, int seconds) {
    Simulation sim = stillTarget(gap);
    List<PlayerInput> controls = new ArrayList<>();
    for (int t = 0; t < 120 * seconds; t++) {
      PlayerInput input = bot.decide(sim.view(), 0);
      controls.add(input);
      sim.step(new TickInput(sim.tick(), List.of(input, PlayerInput.NONE), List.of()), told(bot));
    }
    return controls;
  }

  /**
   * The game's bot flies the values its personality gives it (FX_R12.09, docs/adr/0082, 0092 N1):
   * {@code Bots.rival} of each named opponent, at each difficulty level, flies step for step as the
   * duel bot with all its kit made from {@code Personalities}' values of that personality and level
   * and its caution's keep-away; and every named opponent but the neutral Dag flies otherwise than
   * the neutral bot at some level, so that the scene tells the values apart.
   */
  @Test
  @Krav("FX_R12.09")
  void theGamesNamedOpponentFliesTheValuesItsPersonalityGivesItAtItsLevel() {
    BotsDef bots = BotWorlds.bots();
    for (PersonalitiesDef.Personality who : DATA.bots()) {
      boolean differs = false;
      for (String level : BotWorlds.LEVELS) {
        Bot expected =
            new RivalBot(
                who,
                DATA.keepAway(who),
                new DuelBot(
                    Personalities.behaviour(bots.behaviour(), DATA.effects(), who),
                    Personalities.level(bots.level(level), DATA.effects(), who),
                    BotWorlds.fighter(),
                    GameBots.weapons(),
                    5));
        List<PlayerInput> game = flown(gameRival(level, who, 5), 1200, 4);
        assertEquals(flown(expected, 1200, 4), game, who.name() + " at " + level);
        Bot neutral = Bots.duel(bots, level, BotWorlds.fighter(), GameBots.weapons(), 5);
        differs |= !flown(neutral, 1200, 4).equals(game);
      }
      assertEquals(
          who.aggression() != 0.5 || who.caution() != 0.5,
          differs,
          who.name() + " flies otherwise than the neutral bot exactly when it has a trait");
    }
  }

  /** Where slot 0 is along x after some seconds of a bot in {@link #stillTarget}, from 5 000. */
  private static double movedAlong(Bot bot, double gap, int seconds) {
    Simulation sim = stillTarget(gap);
    for (int t = 0; t < 120 * seconds; t++) {
      sim.step(
          new TickInput(
              sim.tick(), List.of(bot.decide(sim.view(), 0), PlayerInput.NONE), List.of()),
          told(bot));
    }
    return sim.view().ship(0).x() - 5000;
  }

  /**
   * Caution makes the game's bot keep its distance (FX_R12.09, docs/adr/0092 item 4): from a target
   * standing 350 e off, nearer than a bot of the most caution lets one come, it backs away, more
   * than 100 e in three seconds and 50 e farther than a neutral bot, which holds its ground and
   * fires, drifting back only by its shots' recoil. At the medium and hard levels; at the easy one
   * the cautious bot keeps 360 e, too little to tell from the drift.
   */
  @Test
  @Krav("FX_R12.09")
  void aCautiousBotBacksAwayFromATargetTooNearWhereANeutralOneHoldsItsGround() {
    PersonalitiesDef.Personality cautious = new PersonalitiesDef.Personality("cautious", 0.5, 1);
    for (String level : List.of("medium", "hard")) {
      double careful = movedAlong(gameRival(level, cautious, 1), 350, 3);
      double neutral = movedAlong(gameRival(level, PersonalitiesDef.NEUTRAL, 1), 350, 3);
      String what = level + ": the cautious bot moved " + careful + ", the neutral " + neutral;
      assertTrue(careful < -100 && careful < neutral - 50, what);
    }
  }

  /** The step slot 0 first fires in {@link #stillTarget}, or -1 when it does not in the time. */
  private static int firstShot(Bot bot, double gap, int seconds) {
    Simulation sim = stillTarget(gap);
    for (int t = 0; t < 120 * seconds; t++) {
      List<SimEvent> events = new ArrayList<>();
      sim.step(
          new TickInput(
              sim.tick(), List.of(bot.decide(sim.view(), 0), PlayerInput.NONE), List.of()),
          e -> {
            events.add(e);
            told(bot).accept(e);
          });
      for (SimEvent e : events) {
        if (e instanceof SimEvent.Fired f && f.slot() == 0) {
          return t;
        }
      }
    }
    return -1;
  }

  /**
   * Aggression makes the game's bot attack sooner (FX_R12.09): at each level, against a target
   * standing 1 200 e off, a bot of the most aggression opens fire within three seconds, and before
   * the neutral bot does, if that one does at all.
   */
  @Test
  @Krav("FX_R12.09")
  void anAggressiveBotOpensFireOnAFarTargetSoonerThanANeutralOne() {
    PersonalitiesDef.Personality aggressive =
        new PersonalitiesDef.Personality("aggressive", 1, 0.5);
    for (String level : BotWorlds.LEVELS) {
      int eager = firstShot(gameRival(level, aggressive, 1), 1200, 3);
      int neutral = firstShot(gameRival(level, PersonalitiesDef.NEUTRAL, 1), 1200, 3);
      String what = level + ": first shots at steps " + eager + " and " + neutral;
      assertTrue(eager >= 0, what);
      assertTrue(neutral < 0 || eager < neutral, what);
    }
  }

  /** Nearer than this, in e, two ships are at close quarters: inside the neutral bot's close-in. */
  private static final double CLOSE = 400;

  /** What the duels of one pairing came to, added up. */
  private static final class Tally {
    final String name;
    int together;
    int close;
    int shots;
    double shotDistance;
    int matches;

    Tally(String name) {
      this.name = name;
    }

    double closeShare() {
      return together == 0 ? 0 : close / (double) together;
    }

    double meanShotDistance() {
      return shots == 0 ? 0 : shotDistance / shots;
    }

    double shotsPerMatch() {
      return matches == 0 ? 0 : shots / (double) matches;
    }
  }

  private static double apart(Simulation sim) {
    return StrictMath.hypot(
        sim.view().ship(0).x() - sim.view().ship(1).x(),
        sim.view().ship(0).y() - sim.view().ship(1).y());
  }

  /**
   * A duel on a shipped level between a bot of one personality in slot 0 and one of another in slot
   * 1, both medium, for 40 s at most; the first second on controls drawn from the seed, as in the
   * soak, so that no two duels play alike. Counts the steps both are in play and those of them at
   * close quarters, and the shots slot 0 fired with the distance to the other at each.
   */
  private static void duel(
      String path,
      PersonalitiesDef.Personality first,
      PersonalitiesDef.Personality second,
      long seed,
      Tally tally)
      throws IOException {
    Simulation sim =
        Simulations.create(
            DuelLevelsTest.setup(
                DuelLevelsTest.level(path), SoakTest.limited(BotWorlds.modern(), 40), 2));
    Rival[] bots = {rival("medium", first, seed * 2), rival("medium", second, seed * 2 + 1)};
    SplittableRandom random = new SplittableRandom(seed);
    while (!sim.view().match().over()) {
      List<PlayerInput> inputs = new ArrayList<>();
      for (int k = 0; k < 2; k++) {
        PlayerInput bot = bots[k].decide(sim.view(), k);
        inputs.add(
            sim.tick() < 120
                ? new PlayerInput(
                    (float) random.nextDouble(-1, 1), (float) random.nextDouble(), 0, Float.NaN)
                : bot);
      }
      sim.step(
          new TickInput(sim.tick(), inputs, List.of()),
          e -> {
            bots[0].accept(e);
            bots[1].accept(e);
            if (e instanceof SimEvent.Fired f && f.slot() == 0) {
              tally.shots++;
              tally.shotDistance += apart(sim);
            }
          });
      if (!sim.view().status(0).destroyed() && !sim.view().status(1).destroyed()) {
        tally.together++;
        tally.close += apart(sim) < CLOSE ? 1 : 0;
      }
    }
    tally.matches++;
  }

  @Test
  @Tag("slow")
  @Krav("FX_R12.09")
  void overSeededDuelsACautiousBotKeepsMoreDistanceAndAnAggressiveOneAttacksMore()
      throws IOException {
    PersonalitiesDef.Personality neutral = PersonalitiesDef.NEUTRAL;
    PersonalitiesDef.Personality cautious = new PersonalitiesDef.Personality("cautious", 0.5, 1);
    PersonalitiesDef.Personality aggressive =
        new PersonalitiesDef.Personality("aggressive", 1, 0.5);
    List<PersonalitiesDef.Personality[]> pairings =
        List.of(
            new PersonalitiesDef.Personality[] {neutral, neutral},
            new PersonalitiesDef.Personality[] {cautious, neutral},
            new PersonalitiesDef.Personality[] {cautious, cautious},
            new PersonalitiesDef.Personality[] {aggressive, neutral});
    List<Tally> tallies = new ArrayList<>();
    for (PersonalitiesDef.Personality[] pair : pairings) {
      tallies.add(new Tally(name(pair[0]) + " against " + name(pair[1])));
    }
    for (String path : DuelLevelsTest.DUEL_LEVELS) {
      for (long seed = 1; seed <= 2; seed++) {
        for (int p = 0; p < pairings.size(); p++) {
          duel(path, pairings.get(p)[0], pairings.get(p)[1], seed, tallies.get(p));
        }
      }
    }
    StringBuilder report =
        new StringBuilder(
            "# Personalities\n\nDuels of a bot of one personality in slot 0 against one of"
                + " another, both medium, for 40 s at most, on the five duel levels with seeds 1"
                + " and 2 (`PersonalityTest`). Cautious: aggression 0.5, caution 1; aggressive:"
                + " aggression 1, caution 0.5. Close quarters: nearer than "
                + (int) CLOSE
                + " e, as a share of the steps both are in play.\n\n"
                + "| Duel | Duels | At close quarters | Distance at slot 0's shots (e) |"
                + " Slot 0's shots a duel |\n"
                + "|---|---|---|---|---|\n");
    for (Tally t : tallies) {
      report.append(
          String.format(
              Locale.ROOT,
              "| %s | %d | %.1f %% | %.0f | %.1f |%n",
              t.name,
              t.matches,
              100 * t.closeShare(),
              t.meanShotDistance(),
              t.shotsPerMatch()));
    }
    Path out = Path.of("build", "bots", "personalities.md");
    Files.createDirectories(out.getParent());
    Files.writeString(out, report);
    Tally neutrals = tallies.get(0);
    assertTrue(
        tallies.get(1).meanShotDistance() > neutrals.meanShotDistance() * 1.1
            && tallies.get(2).closeShare() < neutrals.closeShare() * 0.6,
        "a cautious bot keeps more distance:\n" + report);
    assertTrue(
        tallies.get(3).shotsPerMatch() > neutrals.shotsPerMatch() * 1.3
            && tallies.get(3).closeShare() > neutrals.closeShare(),
        "an aggressive bot attacks more:\n" + report);
  }

  private static String name(PersonalitiesDef.Personality who) {
    return who.name().isEmpty() ? "neutral" : who.name();
  }
}
