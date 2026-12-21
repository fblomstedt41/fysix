package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.TreeMap;
import net.force2dev.fysix2.clientcore.internal.GameData;
import net.force2dev.fysix2.clientcore.internal.ShippedMatches;
import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.MissionStatus;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import net.force2dev.fysix2.testkit.Props;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * The chaos run of W7's plan over every shipped mission (docs/adr/0073, 0077; the mission system's
 * own chaos run is {@code MissionChaosTest} in the simulation): each mission is played with random
 * controls for a while, the tether's key among them, while explosions near the ship push everything
 * about and stones are thrown in; and then the mission's own scripted pilot takes over from
 * wherever that left things. A mission is locked when it can then be neither won nor lost: it must
 * come to its end within its own time, or, for a mission without a clock, be won by the script. A
 * failure names the mission and the seed that plays it again.
 *
 * <p>After every frame the mission must not stand still either: not go on with a required goal
 * failed, with every required goal reached, or with the player out of lives; a cargo it needs must
 * not be gone for longer than any wait for its place could last; and the ship must not stand
 * landed, for longer than a ground that takes a ship needs, on a body that pulls harder than
 * anything it carries can lift it against.
 *
 * <p>A win counts as the script's only when the mission was still going on when the script took
 * over: the harness's own explosions win some missions during the chaos, and those wins say nothing
 * of the script. The slow run's counts, mission by mission, are written to the file the property
 * {@code fysix.chaos.report} names.
 */
class ShippedMissionChaosTest {

  /** The longest a cargo may be gone before it is back where it started, in frames. */
  private static final int LONGEST_GONE = 30 * 60;

  /** The longest a script may take to win a mission that has no clock, in seconds. */
  private static final int LONGEST_SCRIPT = 600;

  /** The longest a ship may stand on a body it cannot lift from, in frames. */
  private static final int LONGEST_STRANDED = 8 * 60;

  /** What the afterburner multiplies the engine's push by: read from the tuning in force. */
  private static double burst() {
    return ShippedMatches.tuning(MissionRun.shipped()).value("afterburner.factor");
  }

  @Test
  @Krav({"FX_R10.03", "FX_R09.16"})
  void everyShippedMissionPushedAboutAtRandomCanStillBeFinished() {
    String report = chaos(3, 2026_12_03L, 20);
    assertTrue(report.contains("| ovningen |"), report);
  }

  @Test
  @Tag("slow")
  @Krav({"FX_R10.03", "FX_R09.16"})
  void everyShippedMissionPushedAboutAtRandomForLongCanStillBeFinished() {
    // A short push, after which the script must win every mission but the one that random thrust
    // loses by its fuel; and a long one, after which every mission must still come to its end.
    String shortly = chaos(40, 5_000L, 5);
    String long60 = chaos(100, 9_000L, 60);
    String to = System.getProperty("fysix.chaos.report");
    if (to != null) {
      try {
        Files.createDirectories(Path.of(to).getParent());
        Files.writeString(Path.of(to), long60 + "\n" + shortly, StandardCharsets.UTF_8);
      } catch (IOException e) {
        throw new UncheckedIOException(e);
      }
    }
  }

  /**
   * The run's third exception, shown on planted variants of Flykten: it holds for a mission that
   * sets off its own world wave at a time and is lost when a wave comes to a zone, and for nothing
   * less. Not tagged with a requirement: it shows what the harness spares.
   */
  @Test
  void theRunsExceptionForAWaveIsOnlyForAMissionsOwnWorldWaveSetOffAtATime() {
    String file = "missions/flykten.json";
    String text = new String(MissionRun.bytes(file), StandardCharsets.UTF_8);
    assertTrue(ownWorldWave(MissionRun.mission(file)), "Flykten as it ships");
    int novan = text.indexOf("\"id\" : \"novan\"");
    int when = text.indexOf("\"type\" : \"time\"", novan);
    int value = text.indexOf("\"value\" : 6.5", when);
    String atStart =
        text.substring(0, when)
            + "\"type\" : \"start\""
            + text.substring(when + 15, value)
            + "\"value\" : 0.0"
            + text.substring(value + 13);
    assertFalse(ownWorldWave(read(atStart, file)), "a world wave set off at the start");
    int world = text.indexOf("\"option\" : \"world\"");
    int reach = text.indexOf("\"reach\" : 0.0", world);
    String noWave =
        text.substring(0, world)
            + "\"option\" : \"explosion\""
            + text.substring(world + 18, reach)
            + "\"reach\" : 500.0"
            + text.substring(reach + 13);
    assertFalse(ownWorldWave(read(noWave, file)), "an explosion, not a world wave");
    String noLoss = text.replace("\"option\" : \"lost\"", "\"option\" : \"won\"");
    assertFalse(ownWorldWave(read(noLoss, file)), "a wave at the edge that does not lose it");
  }

  private static MissionDef read(String text, String file) {
    return net.force2dev.fysix2.format.api.Formats.readMission(
        new java.io.ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)), file);
  }

  /**
   * The rule for a ship held down, shown on a planted fault: the random flight of the runs above
   * does not often set a ship down and leave it there, so the rule is flown here by hand. Not
   * tagged with a requirement: it shows that the harness sees what it says it sees.
   */
  @Test
  void theRunsRuleSeesAShipLeftStandingOnAPlanetWhoseGroundDoesItNoHarm() {
    String file = "missions/krokta-skott.json";
    String levelFile = MissionRun.mission(file).level();
    String level = new String(MissionRun.bytes(levelFile), StandardCharsets.UTF_8);
    int zone = level.indexOf("\"id\" : \"svartklotets yta\"");
    int damage = level.indexOf("\"damage\" : 60.0", zone);
    assertTrue(zone > 0 && damage > zone, "the planet's ground is a zone that damages");
    String harmless =
        level.substring(0, damage) + "\"damage\" : 0.0" + level.substring(damage + 15);
    Map<String, byte[]> files = new LinkedHashMap<>(GameSessionTest.shipped());
    files.put(levelFile, harmless.getBytes(StandardCharsets.UTF_8));
    // The mission review's probe: at rest a little west of the planet, and then no key. Let fall
    // from there, the ship came down at 350 e/s and, since the wall damage begins at the landing's
    // limit of 60 e/s (FX_R02.11), broke up on the second bounce; so it comes down nose away and
    // engine on, held to 30 e/s as long as the engine can, and stands on the ground before the
    // hands go off.
    for (boolean planted : new boolean[] {false, true}) {
      GameData data = planted ? GameSessionTest.data(files) : MissionRun.shipped();
      MissionRun.Match match = new MissionRun.Match(data, file);
      MissionDef mission = MissionRun.mission(file);
      LevelDef shipped = MissionRun.level(file);
      BodyState planet = match.view().body(0);
      double x = planet.x() - 400;
      match.fly(
          flight -> flight.flyTo(x, planet.y(), 300, 0),
          30,
          () -> Math.abs(match.view().ship(0).x() - x) < 12 && match.view().ship(0).speed() < 6);
      match.fly(
          flight -> {
            flight.turnTo(Math.PI);
            if (flight.ship().velocityX() > 30) {
              flight.thrust();
            }
          },
          30,
          () -> match.view().ship(0).landed() || match.view().status(0).destroyed());
      int[] gone = new int[shipped.cargo().size()];
      int[] stranded = new int[1];
      String found = null;
      for (int f = 0; f < 30 * 60 && found == null && !match.mission().over(); f++) {
        match.frame(flight -> {}, List.of());
        try {
          check(match, mission, shipped, gone, stranded);
        } catch (AssertionError e) {
          found = e.getMessage();
        }
      }
      if (planted) {
        assertTrue(found != null && found.startsWith("stranded"), "the rule's word: " + found);
        assertTrue(found.contains(planet.id()), found);
      } else {
        assertEquals(null, found, "on the shipped level the ground takes the ship");
        assertTrue(match.view().status(0).lives() < mission.start().lives(), "a life was lost");
      }
    }
  }

  @Test
  @Krav("FX_R09.16")
  void theScriptWinsTheRunsTheMissionReviewFoundItWaitingInForTheClock() {
    // The second mission review's M12 (docs/adr/0077, addendum): after the short push, the
    // script waited for the clock in Kometen's seed 5003 (the ship set down on the station, and
    // taken by the script for landed on the comet) and Budet's 5009 and 5032 (the box swinging
    // over the drop for good, and the script waiting for it to slow).
    GameData data = MissionRun.shipped();
    long[] pushed = new long[1];
    for (Object[] run :
        new Object[][] {
          {"missions/kometen.json", 5003L},
          {"missions/budet.json", 5009L},
          {"missions/budet.json", 5032L}
        }) {
      String file = (String) run[0];
      long seed = (Long) run[1];
      Counts counts = new Counts();
      play(
          data,
          file,
          MissionRun.mission(file),
          MissionRun.level(file),
          new SplittableRandom(seed),
          seed,
          5,
          pushed,
          counts);
      assertEquals(
          1,
          counts.wonByScript,
          file + ", seed " + seed + ": " + counts.lostAfter + " " + counts.onTheClock);
    }
  }

  @Test
  @Krav("FX_R09.16")
  void noTryOfSnalskjutsLeftByTheShortPushWaitsForTheClock() {
    // The third mission review's D6 and its task 4 (docs/adr/0077, third addendum): after the
    // short push these six seeds of Snålskjuts waited for the clock, the allowance spent and the
    // lane out of reach; seed 5019 on a closed orbit that never left the giant's pull. Each now
    // ends six seconds after the board has said why.
    String file = "missions/snalskjuts.json";
    long[] pushed = new long[1];
    Counts counts = new Counts();
    for (long seed : new long[] {5001, 5009, 5019, 5020, 5031, 5039}) {
      play(
          MissionRun.shipped(),
          file,
          MissionRun.mission(file),
          MissionRun.level(file),
          new SplittableRandom(seed),
          seed,
          5,
          pushed,
          counts);
    }
    assertEquals(6, counts.handed, "each handed to the script: " + counts.duringChaos);
    assertEquals(List.of(), counts.onTheClock, "lost on the clock");
    assertEquals(Map.of("lost: the event slut", 6), counts.lostAfter);
  }

  /** How one mission's runs went. */
  private static final class Counts {
    /** Runs over before the script took over, by how they ended. */
    final Map<String, Integer> duringChaos = new TreeMap<>();

    /** Runs still going on when the script took over. */
    int handed;

    /** Of those, the runs whose tank was empty then. */
    int dry;

    /** Of those, the runs the script won. */
    int wonByScript;

    /** Of those, the runs lost, by how. */
    final Map<String, Integer> lostAfter = new TreeMap<>();

    /** The seconds from the script taking over to the end, for the runs lost on the clock. */
    final List<Double> waits = new ArrayList<>();

    /** The same for the runs lost on the clock with an empty tank at the end. */
    final List<Double> dryWaits = new ArrayList<>();

    /**
     * The runs lost on the clock after the script took over, each by its seed and how the ship
     * stood at the end: a failure of the script, or a state of the mission, to be looked at.
     */
    final List<String> onTheClock = new ArrayList<>();
  }

  /**
   * Plays every mission with a number of seeds, and tells how it went.
   *
   * @return the run's counts as a table
   */
  private static String chaos(int seeds, long base, int seconds) {
    GameData data = MissionRun.shipped();
    Map<String, Counts> all = new LinkedHashMap<>();
    long[] pushed = new long[1];
    for (String file : MissionRun.missionFiles()) {
      Counts counts = new Counts();
      all.put(file, counts);
      MissionDef mission = MissionRun.mission(file);
      LevelDef level = MissionRun.level(file);
      long[] seed = {base};
      try {
        Props.forAll(
            seeds,
            base,
            random -> play(data, file, mission, level, random, seed[0]++, seconds, pushed, counts));
      } catch (AssertionError e) {
        String why = e.getCause() == null ? "" : ": " + e.getCause().getMessage();
        throw new AssertionError(file + ": " + e.getMessage() + why, e);
      }
    }
    String report = report(all, seeds, base, seconds);
    assertTrue(pushed[0] > 0 || seconds < 10, "the explosions never moved or hurt the ship");
    for (Map.Entry<String, Counts> entry : all.entrySet()) {
      // The script does take over: of the runs handed to it still going on, it wins at least
      // one in each mission. A mission that random thrust loses by its own rule is the
      // exception, since that is an end and no lock: one that limits the fuel, whatever the
      // chaos; one that its own world wave, set off at a time, ends lost when the wave comes to a
      // zone, so that random flight while it comes loses it (Flykten, docs/adr/0104 and its
      // addendum); and, after more than a short push, one in which the engine must not be heard.
      MissionDef mission = MissionRun.mission(entry.getKey());
      List<MissionDef.Goal> goals = mission.goals();
      boolean limited = goals.stream().anyMatch(goal -> goal.required() && goal.fuelLimit() > 0);
      boolean waved = ownWorldWave(mission);
      boolean heard =
          seconds >= 30
              && goals.stream()
                  .anyMatch(goal -> goal.required() && goal.type().equals(MissionDef.Goal.UNSEEN));
      assertTrue(
          limited || waved || heard || entry.getValue().wonByScript > 0,
          entry.getKey()
              + " was never won by its script after the chaos, in "
              + seeds
              + " seeds:\n"
              + report);
    }
    return report;
  }

  /**
   * Tells whether a mission sets off a world wave of its own at a time, and is lost when a wave
   * comes to a zone: the clock of such a mission runs whatever the player does (docs/adr/0104,
   * addendum; the reviews' N1 and N3 asked that the rule say no more than this).
   */
  static boolean ownWorldWave(MissionDef mission) {
    boolean setOff =
        mission.events().stream()
            .anyMatch(
                event ->
                    event.when().type().equals(MissionDef.Trigger.TIME)
                        && event.actions().stream()
                            .anyMatch(
                                a ->
                                    a.type().equals(MissionDef.Action.EXPLODE)
                                        && a.option().equals(MissionDef.Action.WORLD_WAVE)));
    boolean endsIt =
        mission.events().stream()
            .anyMatch(
                event ->
                    event.when().type().equals(MissionDef.Trigger.SHOCKWAVE)
                        && event.actions().stream()
                            .anyMatch(
                                a ->
                                    a.type().equals(MissionDef.Action.END)
                                        && a.option().equals("lost")));
    return setOff && endsIt;
  }

  /** The run's counts as a table, for the file and for a failure's message. */
  private static String report(Map<String, Counts> all, int seeds, long base, int seconds) {
    StringBuilder text = new StringBuilder();
    text.append("# The chaos run over the shipped missions\n\n");
    text.append(
        String.format(
            Locale.ROOT,
            "%d seeds from %d, %d s of chaos each, and then the mission's own script"
                + " (`ShippedMissionChaosTest`).\n\n",
            seeds,
            base,
            seconds));
    text.append(
        "| Mission | Over during the chaos | Handed to the script | Tank empty then |"
            + " Won by the script | Lost after | Wait for the clock, median | The same, tank empty"
            + " at the end |\n");
    text.append("|---|---|---|---|---|---|---|---|\n");
    for (Map.Entry<String, Counts> entry : all.entrySet()) {
      Counts c = entry.getValue();
      text.append(
          String.format(
              Locale.ROOT,
              "| %s | %s | %d | %d | %d | %s | %s | %s |\n",
              entry.getKey().replace("missions/", "").replace(".json", ""),
              told(c.duringChaos),
              c.handed,
              c.dry,
              c.wonByScript,
              told(c.lostAfter),
              median(c.waits),
              median(c.dryWaits)));
    }
    text.append(
        "\nThe runs lost on the clock after the script took over, by seed, with the fuel in the"
            + " tank and the lives left at the end:\n\n");
    for (Map.Entry<String, Counts> entry : all.entrySet()) {
      List<String> lost = entry.getValue().onTheClock;
      text.append(
          String.format(
              Locale.ROOT,
              "- %s: %s\n",
              entry.getKey().replace("missions/", "").replace(".json", ""),
              lost.isEmpty() ? "none" : String.join("; ", lost)));
    }
    return text.toString();
  }

  private static String told(Map<String, Integer> ways) {
    if (ways.isEmpty()) {
      return "none";
    }
    List<String> parts = new ArrayList<>();
    int sum = 0;
    for (Map.Entry<String, Integer> way : ways.entrySet()) {
      parts.add(way.getValue() + " " + way.getKey());
      sum += way.getValue();
    }
    return sum + ": " + String.join(", ", parts);
  }

  private static String median(List<Double> values) {
    if (values.isEmpty()) {
      return "none";
    }
    List<Double> sorted = values.stream().sorted().toList();
    return String.format(
        Locale.ROOT, "%.0f s (%d runs)", sorted.get(sorted.size() / 2), sorted.size());
  }

  /** Plays one mission with one seed, and counts how it went. */
  private static void play(
      GameData data,
      String file,
      MissionDef mission,
      LevelDef level,
      SplittableRandom random,
      long seed,
      int seconds,
      long[] pushed,
      Counts counts) {
    MissionRun.Match match = new MissionRun.Match(data, file);
    int[] gone = new int[level.cargo().size()];
    int[] stranded = new int[1];
    PlayerInput player = PlayerInput.NONE;
    for (int f = 0; f < seconds * 60 && !match.mission().over(); f++) {
      WorldView view = match.view();
      ShipState ship = view.ship(0);
      if (f % 15 == 0) {
        player =
            new PlayerInput(
                (float) random.nextDouble(-1, 1),
                random.nextInt(3) == 0 ? 1f : 0f,
                (random.nextInt(3) == 0 ? PlayerInput.BUTTON_FIRE : 0)
                    | (random.nextInt(4) == 0 ? PlayerInput.BUTTON_TETHER : 0)
                    | (random.nextInt(6) == 0 ? PlayerInput.BUTTON_ABILITY : 0),
                Float.NaN);
      }
      List<Command> commands = new ArrayList<>();
      if (f % 120 == 60) {
        // An explosion somewhere near the ship: it pushes, and close by it hurts.
        commands.add(
            new Command.Explode(
                clamp(ship.x() + random.nextDouble(-700, 700), level.width()),
                clamp(ship.y() + random.nextDouble(-700, 700), level.height()),
                random.nextDouble(300, 2500),
                random.nextDouble(200, 900)));
      }
      if (f % 240 == 180) {
        // A stone thrown past the ship.
        double x = clamp(ship.x() + random.nextDouble(-500, 500), level.width());
        double y = clamp(ship.y() + random.nextDouble(-500, 500), level.height());
        if (view.placementProblem(x, y, 8).isEmpty()) {
          commands.add(
              new Command.SpawnFreeBody(
                  x, y, random.nextDouble(-200, 200), random.nextDouble(-200, 200), 8, 40));
        }
      }
      double before = match.mission().damage();
      match.frame(player, commands);
      pushed[0] += match.mission().damage() > before ? 1 : 0;
      check(match, mission, level, gone, stranded);
    }
    if (match.mission().over()) {
      // Over before the script flew a frame: whatever won or lost it, it was not the script.
      counts.duringChaos.merge(how(match, mission), 1, Integer::sum);
      return;
    }
    // The script takes over, from wherever the chaos left things.
    counts.handed++;
    counts.dry += dry(match.view()) ? 1 : 0;
    double handedAt = match.mission().seconds();
    MissionPilot script = MissionRun.script(file);
    int most = mission.timeLimit() > 0 ? (int) mission.timeLimit() + 5 : LONGEST_SCRIPT;
    for (int f = 0; f < most * 60 && !match.mission().over(); f++) {
      match.frame(script, List.of());
      check(match, mission, level, gone, stranded);
    }
    MissionStatus end = match.mission();
    if (!end.over()) {
      throw new AssertionError(
          "locked: not over "
              + most
              + " s after the chaos, with the script flying; its goals: "
              + end.goals()
              + ", the ship: "
              + match.view().ship(0)
              + ", lives "
              + match.view().status(0).lives());
    }
    // A mission with no clock and lives enough cannot be lost: it must be won.
    if (mission.timeLimit() == 0 && !end.won() && match.view().status(0).lives() > 0) {
      throw new AssertionError("lost without a clock and with lives left: " + end.goals());
    }
    if (end.won()) {
      counts.wonByScript++;
      return;
    }
    String how = how(match, mission);
    counts.lostAfter.merge(how, 1, Integer::sum);
    if (how.equals("lost: clock")) {
      counts.onTheClock.add(
          String.format(
              Locale.ROOT,
              "%d (fuel %.0f, lives %d)",
              seed,
              match.view().status(0).fuel(),
              match.view().status(0).lives()));
      counts.waits.add(end.seconds() - handedAt);
      if (dry(match.view())) {
        counts.dryWaits.add(end.seconds() - handedAt);
      }
    }
  }

  /** Tells whether the player's ship is in play with an empty tank: its engine is dead. */
  private static boolean dry(WorldView view) {
    return !view.status(0).destroyed() && view.status(0).fuel() <= 0;
  }

  /** How a mission that is over ended, in a word or two. */
  private static String how(MissionRun.Match match, MissionDef mission) {
    MissionStatus end = match.mission();
    if (end.won()) {
      return "won";
    }
    for (int g = 0; g < mission.goals().size(); g++) {
      MissionDef.Goal goal = mission.goals().get(g);
      if (goal.required() && end.goals().get(g).state() == GoalStatus.State.FAILED) {
        if (goal.type().equals(MissionDef.Goal.UNSEEN)) {
          return "lost: seen";
        }
        if (goal.type().equals(MissionDef.Goal.DELIVER)) {
          return "lost: cargo";
        }
        return goal.fuelLimit() > 0 ? "lost: fuel goal" : "lost: goal " + goal.id();
      }
    }
    if (match.view().status(0).lives() <= 0) {
      return "lost: lives";
    }
    // An event that ends the mission: the last one told of that has such an action.
    List<SimEvent.EventFired> fired = match.told(SimEvent.EventFired.class);
    if (!fired.isEmpty() && fired.getLast().tick() >= match.simulation.tick() - 1) {
      for (MissionDef.Event event : mission.events()) {
        boolean ends =
            event.actions().stream().anyMatch(a -> a.type().equals(MissionDef.Action.END));
        if (ends && event.id().equals(fired.getLast().event())) {
          return "lost: the event " + event.id();
        }
      }
    }
    return mission.timeLimit() > 0 && end.seconds() >= mission.timeLimit() - 0.1
        ? "lost: clock"
        : "lost: otherwise";
  }

  private static double clamp(double at, double size) {
    return Math.max(50, Math.min(size - 50, at));
  }

  /** Fails when the mission stands still after a frame. */
  private static void check(
      MissionRun.Match match, MissionDef mission, LevelDef level, int[] gone, int[] stranded) {
    String lock = lock(mission, match.view());
    if (lock != null) {
      throw new AssertionError("locked after " + match.simulation.tick() + " steps: " + lock);
    }
    for (int c = 0; c < gone.length; c++) {
      CargoDef cargo = level.cargo().get(c);
      gone[c] = MissionScripts.object(match.view(), cargo.id()) != null ? 0 : gone[c] + 1;
      if (gone[c] > LONGEST_GONE) {
        throw new AssertionError(
            "locked after "
                + match.simulation.tick()
                + " steps: the cargo "
                + cargo.id()
                + " never came back");
      }
    }
    // A ship that stands on a body it cannot lift from is as good as locked until the clock is
    // out (the mission review's B1, docs/adr/0077): the ground of such a body takes the ship.
    String ground = match.mission().over() ? null : heldDown(match.view());
    stranded[0] = ground == null ? 0 : stranded[0] + 1;
    if (stranded[0] > LONGEST_STRANDED) {
      throw new AssertionError(
          "stranded after "
              + match.simulation.tick()
              + " steps: the ship has stood on "
              + ground
              + " for "
              + stranded[0] / 60
              + " s, and nothing it carries lifts it from there; the mission goes on, with "
              + match.mission().seconds()
              + " s gone of "
              + mission.timeLimit());
    }
  }

  /**
   * The body the player's ship stands landed on and cannot lift from, with fuel in its tank: one
   * that pulls harder there than the engine pushes, the afterburner's burst counted for a ship that
   * carries it. Null when the ship flies, stands where it can lift, or has an empty tank, which is
   * a dead engine anywhere and is counted, not failed.
   */
  private static String heldDown(WorldView view) {
    ShipState ship = view.ship(0);
    ShipStatus status = view.status(0);
    if (status.destroyed() || !ship.landed() || status.fuel() <= 0) {
      return null;
    }
    double lift = status.acceleration() * (status.ability() == Ability.AFTERBURNER ? burst() : 1);
    for (int b = 0; b < view.bodyCount(); b++) {
      BodyState body = view.body(b);
      boolean on =
          Math.hypot(ship.x() - body.x(), ship.y() - body.y()) < body.radius() + ship.radius() + 3;
      if (on && view.pullFrom(b, ship.x(), ship.y()) > lift) {
        return body.id();
      }
    }
    return null;
  }

  /**
   * What locks the mission now, in words; null when nothing does. The rules are those of the
   * mission system's own chaos run.
   */
  private static String lock(MissionDef mission, WorldView view) {
    MissionStatus status = view.mission();
    if (status.over()) {
      return null;
    }
    if (view.status(0).destroyed() && view.status(0).lives() <= 0) {
      return "the player is out of the match, and the mission goes on";
    }
    boolean reached = false;
    boolean open = false;
    for (int g = 0; g < mission.goals().size(); g++) {
      MissionDef.Goal goal = mission.goals().get(g);
      GoalStatus goalStatus = status.goals().get(g);
      if (!goal.required()) {
        continue;
      }
      if (goalStatus.state() == GoalStatus.State.FAILED) {
        return "the required goal " + goal.id() + " failed, and the mission goes on";
      }
      if (goalStatus.state() == GoalStatus.State.DONE) {
        reached = true;
      } else {
        open = true;
        if (goal.type().equals(MissionDef.Goal.DESTROY) && goal.group().isEmpty()) {
          int there = 0;
          for (String name : goal.objects()) {
            there += MissionScripts.object(view, name) != null ? 1 : 0;
          }
          if (goalStatus.needed() - goalStatus.amount() > there) {
            return "the required goal " + goal.id() + " has more to destroy than is there";
          }
        }
      }
    }
    return reached && !open ? "every required goal is reached, and the mission goes on" : null;
  }
}
