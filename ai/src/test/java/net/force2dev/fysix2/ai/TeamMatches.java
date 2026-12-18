package net.force2dev.fysix2.ai;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.function.Consumer;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.ai.api.Bots;
import net.force2dev.fysix2.ai.api.Rival;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.sim.api.ZoneStatus;

/** Bot matches of the team modes on the shipped levels made for them (docs/adr/0081). */
final class TeamMatches {

  private TeamMatches() {}

  /**
   * The shipped levels of the team modes, by file; {@code
   * TeamBotsTest.theSoakAndTheBalanceSeriesPlayEveryShippedTeamLevel} holds it to the shipped
   * levels.
   */
  static final List<String> LEVELS =
      List.of(
          "levels/dubbelstjarnan.json",
          "levels/mankarusellen.json",
          "levels/brunnarna.json",
          "levels/vagskalen.json",
          "levels/fyrklovern.json",
          "levels/moderskeppen.json");

  static LevelDef level(String path) {
    try (InputStream in = Files.newInputStream(Path.of("..", "assets").resolve(path))) {
      return Formats.readLevel(in, path);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /**
   * The computer's classes a level needs, as the game passes them (client-core's {@code
   * GameMatch}): the enemy types and each of its mother ships' classes; none for a level without
   * mother ships, so that the matches of the other levels play as before them.
   */
  static List<ShipDef> computerShips(LevelDef level) {
    if (level.motherShips().isEmpty()) {
      return List.of();
    }
    List<ShipDef> ships = new ArrayList<>(BotWorlds.enemyShips());
    for (MotherShipDef mother : level.motherShips()) {
      if (ships.stream().noneMatch(s -> s.id().equals(mother.ship()))) {
        ships.add(BotWorlds.ship(mother.ship()));
      }
    }
    return ships;
  }

  /** The weapons, with those of the computer's classes a level needs that they lack. */
  static List<WeaponDef> armed(List<WeaponDef> weapons, LevelDef level) {
    List<WeaponDef> all = new ArrayList<>(weapons);
    for (ShipDef ship : computerShips(level)) {
      for (String weapon : ship.weapons()) {
        if (all.stream().noneMatch(w -> w.id().equals(weapon))) {
          all.add(BotWorlds.weapon(weapon));
        }
      }
    }
    return all;
  }

  /**
   * The computer's pilots of a match's slots after the players' (docs/adr/0084): the fighters its
   * mother ships launch, as the game flies them (client-core's {@code GameMatch}), at medium.
   */
  static List<Bot> computers(
      Simulation sim, LevelDef level, List<WeaponDef> weapons, int players, long seed) {
    List<Bot> computers = new ArrayList<>();
    for (int slot = players; slot < sim.view().shipCount(); slot++) {
      computers.add(
          Bots.computer(
              BotWorlds.bots(),
              MissionDef.MEDIUM,
              level,
              computerShips(level),
              weapons,
              seed * 16 + slot));
    }
    return computers;
  }

  /** The shipped rule set Modern with a time limit, as the setup gives a team mode one. */
  static RuleSet modernFor(double seconds) {
    RuleSet m = BotWorlds.modern();
    return new RuleSet(
        m.formatVersion(),
        m.id(),
        m.name(),
        m.standardFor(),
        m.lives(),
        seconds,
        m.weapons(),
        m.damageFactor(),
        m.gravityFactor(),
        m.fuel(),
        m.deadlyWalls(),
        m.slingBonus(),
        m.softCap(),
        m.predictedPath(),
        m.autoZoom(),
        m.gameSpeed(),
        m.selfHit(),
        m.friendlyFire());
  }

  /** What a match came to, and the kinds of points scored in it, each once, in order. */
  record Result(
      int winner,
      List<Integer> scores,
      long ticks,
      boolean atLimit,
      int points,
      List<SimEvent.Score> kinds) {}

  /**
   * Plays a match of fighters flown by medium bots to its end: the given teams in slot order, a
   * second of controls drawn from the seed first so that no two matches play alike, as the soak
   * does.
   */
  static Result play(
      LevelDef level, String mode, double seconds, int limit, long seed, int... teams) {
    List<Pilot> pilots = new ArrayList<>();
    for (int team : teams) {
      pilots.add(new Pilot(BotWorlds.fighter(), team, 3));
    }
    List<WeaponDef> weapons = armed(BotWorlds.weapons(), level);
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                BotWorlds.tuning(),
                modernFor(seconds),
                weapons,
                pilots,
                seed,
                mode,
                computerShips(level),
                null,
                MissionDef.MEDIUM,
                limit));
    Bot[] bots = new Bot[teams.length];
    for (int i = 0; i < teams.length; i++) {
      bots[i] = BotWorlds.bot("medium", seed * 16 + i);
    }
    List<Bot> computers = computers(sim, level, weapons, teams.length, seed);
    SplittableRandom random = new SplittableRandom(seed);
    int points = 0;
    List<SimEvent.Score> kinds = new ArrayList<>();
    long most = (long) (seconds * 120) + 1;
    while (!sim.view().match().over()) {
      if (sim.tick() > most) {
        throw new AssertionError("the match did not end: seed " + seed);
      }
      List<PlayerInput> inputs = new ArrayList<>();
      for (int i = 0; i < teams.length; i++) {
        inputs.add(
            sim.tick() < 120
                ? new PlayerInput(
                    (float) random.nextDouble(-1, 1),
                    (float) random.nextDouble(),
                    random.nextBoolean() ? PlayerInput.BUTTON_FIRE : 0,
                    Float.NaN)
                : bots[i].decide(sim.view(), i));
      }
      for (int k = 0; k < computers.size(); k++) {
        inputs.add(computers.get(k).decide(sim.view(), teams.length + k));
      }
      List<SimEvent> events = new ArrayList<>();
      sim.step(new TickInput(sim.tick(), inputs, List.of()), events::add);
      for (SimEvent event : events) {
        if (event instanceof SimEvent.Scored s) {
          points += s.points();
          if (!kinds.contains(s.how())) {
            kinds.add(s.how());
          }
        }
      }
    }
    List<Integer> scores = sim.view().teams().scores();
    boolean atLimit = limit > 0 && scores.stream().anyMatch(s -> s >= limit);
    return new Result(sim.view().match().winner(), scores, sim.tick(), atLimit, points, kinds);
  }

  /**
   * How long a ship in play must stay within {@link #IDLE_REACH} of one place for a spell of it to
   * count as idle.
   */
  static final double IDLE_SECONDS = 10;

  /** How near one place a ship must stay to be idle. */
  static final double IDLE_REACH = 25;

  /**
   * What a match of the game's bots came to, with what happened in it (docs/adr/0092): the points
   * of each kind; each ship's deaths by cause; the objects taken, dropped and returned; the bombs
   * and mines let go and the afterburner's bursts; the idle spells, when a ship in play stayed
   * within {@link #IDLE_REACH} of one place for {@link #IDLE_SECONDS}; when the first point came
   * and the longest spell without one; the share of the ships' time in play spent inside a zone to
   * hold; and how near two ships of different teams in play came, after the first second
   * (docs/adr/0096), or infinity when they never were in play together.
   */
  record Played(
      int winner,
      List<Integer> scores,
      long ticks,
      boolean atLimit,
      Map<SimEvent.Score, Integer> pointsByKind,
      Map<SimEvent.DamageCause, Integer> deathsByCause,
      int taken,
      int dropped,
      int returned,
      int bombs,
      int mines,
      int bursts,
      int idleSpells,
      double firstPoint,
      double longestWithoutPoint,
      double inZone,
      double closest) {

    /** The points scored in all. */
    int points() {
      int n = 0;
      for (int p : pointsByKind.values()) {
        n += p;
      }
      return n;
    }

    /** The deaths of a cause. */
    int deaths(SimEvent.DamageCause cause) {
      return deathsByCause.getOrDefault(cause, 0);
    }
  }

  /**
   * Plays a match of the game's bots ({@link GameBots}) to its end: each slot's class, team and
   * named personality given, at a difficulty level, a second of controls drawn from the seed first.
   * A slot whose personality is null stands for a person: a neutral bot flies it, and the other
   * bots know no personality for it, as in the game (docs/adr/0109). As the soak does, it fails
   * when a ship in play is not at a number or lies inside a wall.
   */
  static Played playGame(
      LevelDef level,
      String mode,
      double seconds,
      int limit,
      long seed,
      String difficulty,
      List<ShipDef> classes,
      int[] teams,
      List<PersonalitiesDef.Personality> who) {
    return playGame(level, mode, seconds, limit, seed, difficulty, classes, teams, who, v -> {});
  }

  /** As {@link #playGame}, showing the world after every step to a watcher. */
  static Played playGame(
      LevelDef level,
      String mode,
      double seconds,
      int limit,
      long seed,
      String difficulty,
      List<ShipDef> classes,
      int[] teams,
      List<PersonalitiesDef.Personality> who,
      Consumer<WorldView> watcher) {
    List<Pilot> pilots = new ArrayList<>();
    for (int i = 0; i < teams.length; i++) {
      pilots.add(GameBots.pilot(classes.get(i), teams[i], 3));
    }
    List<WeaponDef> weapons = armed(GameBots.weapons(), level);
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                BotWorlds.tuning(),
                modernFor(seconds),
                weapons,
                pilots,
                seed,
                mode,
                computerShips(level),
                null,
                MissionDef.MEDIUM,
                limit));
    List<Bot> computers = computers(sim, level, weapons, teams.length, seed);
    Rival[] bots = new Rival[teams.length];
    List<PersonalitiesDef.Personality> crew = new ArrayList<>(who);
    for (int i = 0; i < teams.length; i++) {
      PersonalitiesDef.Personality p = who.get(i) == null ? PersonalitiesDef.NEUTRAL : who.get(i);
      bots[i] = GameBots.bot(difficulty, classes.get(i), p, seed * 16 + i, crew);
    }
    SplittableRandom random = new SplittableRandom(seed);
    Map<SimEvent.Score, Integer> byKind = new EnumMap<>(SimEvent.Score.class);
    Map<SimEvent.DamageCause, Integer> byCause = new EnumMap<>(SimEvent.DamageCause.class);
    int[] counts = new int[6];
    long[] firstAndLast = {-1, 0};
    long[] longest = {0};
    long most = (long) (seconds * 120) + 1;
    int n = teams.length;
    double[][] anchor = new double[n][3];
    boolean[] burning = new boolean[n];
    int idle = 0;
    long inPlay = 0;
    long inZone = 0;
    double closest = Double.POSITIVE_INFINITY;
    while (!sim.view().match().over()) {
      if (sim.tick() > most) {
        throw new AssertionError("the match did not end: seed " + seed);
      }
      List<PlayerInput> inputs = new ArrayList<>();
      for (int i = 0; i < n; i++) {
        inputs.add(
            sim.tick() < 120
                ? new PlayerInput(
                    (float) random.nextDouble(-1, 1),
                    (float) random.nextDouble(),
                    random.nextBoolean() ? PlayerInput.BUTTON_FIRE : 0,
                    Float.NaN)
                : bots[i].decide(sim.view(), i));
      }
      for (int k = 0; k < computers.size(); k++) {
        inputs.add(computers.get(k).decide(sim.view(), n + k));
      }
      long tick = sim.tick();
      sim.step(
          new TickInput(tick, inputs, List.of()),
          event -> {
            for (Rival bot : bots) {
              bot.accept(event);
            }
            switch (event) {
              case SimEvent.Scored s -> {
                byKind.merge(s.how(), s.points(), Integer::sum);
                longest[0] = StrictMath.max(longest[0], tick - firstAndLast[1]);
                firstAndLast[0] = firstAndLast[0] < 0 ? tick : firstAndLast[0];
                firstAndLast[1] = tick;
              }
              case SimEvent.Destroyed d -> byCause.merge(d.cause(), 1, Integer::sum);
              case SimEvent.ObjectTaken t -> counts[0]++;
              case SimEvent.ObjectDropped d -> counts[1]++;
              case SimEvent.FlagReturned r -> counts[2]++;
              case SimEvent.Fired f when "bomb".equals(f.weaponId()) -> counts[3]++;
              case SimEvent.Fired f when "mine".equals(f.weaponId()) -> counts[4]++;
              default -> {}
            }
          });
      watcher.accept(sim.view());
      for (int i = 0; i < n; i++) {
        boolean burns = !sim.view().status(i).destroyed() && sim.view().status(i).afterburner();
        counts[5] += burns && !burning[i] ? 1 : 0;
        burning[i] = burns;
        if (sim.view().status(i).destroyed()) {
          anchor[i][2] = -1;
          continue;
        }
        ShipState ship = sim.view().ship(i);
        if (!Double.isFinite(ship.x() + ship.y() + ship.velocityX() + ship.velocityY())) {
          throw new IllegalStateException("ship " + i + " is not at a number: " + ship);
        }
        if (SoakTest.insideWall(level.walls(), ship.x(), ship.y())) {
          throw new IllegalStateException(
              "ship " + i + " is inside a wall at step " + sim.tick() + ": " + ship);
        }
        inPlay++;
        for (int j = i + 1; j < n && tick >= 120; j++) {
          if (teams[j] != teams[i] && !sim.view().status(j).destroyed()) {
            ShipState other = sim.view().ship(j);
            closest =
                StrictMath.min(
                    closest, StrictMath.hypot(ship.x() - other.x(), ship.y() - other.y()));
          }
        }
        for (ZoneStatus zone : sim.view().teams().zones()) {
          double d = StrictMath.hypot(ship.x() - zone.x(), ship.y() - zone.y());
          if (d >= zone.inner() && d <= zone.outer()) {
            inZone++;
            break;
          }
        }
        if (anchor[i][2] < 0
            || StrictMath.hypot(ship.x() - anchor[i][0], ship.y() - anchor[i][1]) > IDLE_REACH) {
          anchor[i][0] = ship.x();
          anchor[i][1] = ship.y();
          anchor[i][2] = tick;
        } else if (tick - anchor[i][2] == (long) (IDLE_SECONDS * 120)) {
          // Counted once a spell, as it reaches its length.
          idle++;
        }
      }
    }
    longest[0] = StrictMath.max(longest[0], sim.tick() - firstAndLast[1]);
    List<Integer> scores = sim.view().teams().scores();
    boolean atLimit = limit > 0 && scores.stream().anyMatch(sc -> sc >= limit);
    return new Played(
        sim.view().match().winner(),
        scores,
        sim.tick(),
        atLimit,
        byKind,
        byCause,
        counts[0],
        counts[1],
        counts[2],
        counts[3],
        counts[4],
        counts[5],
        idle,
        firstAndLast[0] < 0 ? -1 : firstAndLast[0] / 120.0,
        longest[0] / 120.0,
        inPlay == 0 ? 0 : inZone / (double) inPlay,
        closest);
  }
}
