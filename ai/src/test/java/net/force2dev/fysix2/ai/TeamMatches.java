package net.force2dev.fysix2.ai;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;

/** Bot matches of the team modes on the shipped levels made for them (docs/adr/0081). */
final class TeamMatches {

  private TeamMatches() {}

  /** The shipped levels of the team modes, by file. */
  static final List<String> LEVELS =
      List.of(
          "levels/dubbelstjarnan.json",
          "levels/mankarusellen.json",
          "levels/brunnarna.json",
          "levels/vagskalen.json",
          "levels/fyrklovern.json");

  static LevelDef level(String path) {
    try (InputStream in = Files.newInputStream(Path.of("..", "assets").resolve(path))) {
      return Formats.readLevel(in, path);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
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
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                BotWorlds.tuning(),
                modernFor(seconds),
                BotWorlds.weapons(),
                pilots,
                seed,
                mode,
                List.of(),
                null,
                MissionDef.MEDIUM,
                limit));
    Bot[] bots = new Bot[teams.length];
    for (int i = 0; i < teams.length; i++) {
      bots[i] = BotWorlds.bot("medium", seed * 16 + i);
    }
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
}
