package net.force2dev.fysix2.session;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.session.api.InputSource;
import net.force2dev.fysix2.session.api.Match;
import net.force2dev.fysix2.session.api.MatchStats;
import net.force2dev.fysix2.session.api.Playback;
import net.force2dev.fysix2.session.api.PlayerStats;
import net.force2dev.fysix2.session.api.Recorder;
import net.force2dev.fysix2.session.api.Replay;
import net.force2dev.fysix2.session.api.ReplayHeader;
import net.force2dev.fysix2.session.api.Series;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** Pause, game speed, statistics and series of duels (W3). */
class DuelSessionTest {

  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);

  private static ShipDef fighter() {
    return new ShipDef(
        FormatVersion.SHIP,
        "fighter",
        List.of(new Point(7, 0), new Point(-5, 4.5), new Point(-3, 0), new Point(-5, -4.5)),
        6,
        10,
        2200,
        300,
        100,
        50,
        3,
        10,
        100,
        20,
        100,
        0.01,
        List.of("cannon"));
  }

  private static RuleSet modern() {
    return new RuleSet(
        FormatVersion.RULES,
        "modern",
        "Modern",
        List.of("duel"),
        3,
        0,
        true,
        1,
        1,
        true,
        false,
        true,
        true,
        true,
        true,
        1,
        true,
        false);
  }

  /** Two fighters 300 e apart facing each other, and a wall far to the left of the first. */
  static Simulation duel(Ability ability) {
    return duel(ability, 3);
  }

  /** The same duel, each fighter with so many lives. */
  private static Simulation duel(Ability ability, int lives) {
    LevelDef level =
        new LevelDef(
            FormatVersion.LEVEL,
            "duel",
            100_000,
            100_000,
            List.of(
                new WallDef(
                    "wall",
                    List.of(
                        new Point(5000, 9000),
                        new Point(5100, 9000),
                        new Point(5100, 11_000),
                        new Point(5000, 11_000)))),
            List.of(),
            List.of(),
            List.of(new SpawnDef(10_000, 10_000, 0), new SpawnDef(10_300, 10_000, 180)),
            new Point(0, 0),
            false);
    return match(level, ability, lives);
  }

  private static Simulation match(LevelDef level, Ability ability) {
    return match(level, ability, 3);
  }

  private static Simulation match(LevelDef level, Ability ability, int lives) {
    WeaponDef cannon =
        new WeaponDef(
            FormatVersion.WEAPON, "cannon", 600, 6, 0.05, 1.5, 10, 0.0005, 3, 1, 4, 0, 12);
    return Simulations.create(
        new MatchSetup(
            level,
            Fixtures.tuning(),
            modern(),
            List.of(cannon),
            List.of(new Pilot(fighter(), 0, lives, ability), new Pilot(fighter(), 1, lives)),
            0L));
  }

  /** Controls that can be changed while the match runs. */
  private static final class Hand implements InputSource {
    PlayerInput now = PlayerInput.NONE;

    @Override
    public PlayerInput inputFor(long tick, net.force2dev.fysix2.sim.api.WorldView view) {
      return now;
    }
  }

  @Test
  @Krav("FX_R02.13")
  void whilePausedNoGameTimePassesAndNoneIsSavedUp() {
    Hand shooter = new Hand();
    Match match = new Match(duel(Ability.NONE), List.of(shooter, new Hand()));
    List<SimEvent> events = new ArrayList<>();
    shooter.now = FIRE;
    while (events.stream().noneMatch(SimEvent.Destroyed.class::isInstance)) {
      match.step(events::add);
    }
    shooter.now = PlayerInput.NONE;
    long destroyedAt = match.tick();
    match.setPaused(true);
    assertTrue(match.paused());
    for (int frame = 0; frame < 600; frame++) {
      assertEquals(0, match.advance(1.0 / 60, events::add));
    }
    assertEquals(destroyedAt, match.tick(), "ten seconds of pause and not a step");
    match.setPaused(false);
    assertEquals(1, match.advance(1.0 / 120, events::add), "nothing was saved up");
    // The ship comes back two seconds of game time after it was destroyed, pause or not.
    while (events.stream().noneMatch(SimEvent.Respawned.class::isInstance)) {
      match.advance(1.0 / 60, events::add);
    }
    long back =
        events.stream()
            .filter(SimEvent.Respawned.class::isInstance)
            .findFirst()
            .orElseThrow()
            .tick();
    assertEquals(destroyedAt - 1 + 240, back);
  }

  @Test
  @Krav("FX_R09.15")
  void theGameSpeedChangesHowManyStepsASecondHoldsButNotTheCourseOfTheGame() {
    Match slow = new Match(duel(Ability.NONE), List.of(new Hand(), new Hand()));
    Match fast = new Match(duel(Ability.NONE), List.of(new Hand(), new Hand()));
    slow.setSpeed(0.5);
    fast.setSpeed(1.5);
    for (int frame = 0; frame < 60; frame++) {
      slow.advance(1.0 / 60, e -> {});
      fast.advance(1.0 / 60, e -> {});
    }
    assertEquals(60, slow.tick());
    assertEquals(180, fast.tick());
    while (slow.tick() < fast.tick()) {
      slow.step(e -> {});
    }
    assertEquals(fast.stateHash(), slow.stateHash());
    assertThrows(IllegalArgumentException.class, () -> slow.setSpeed(0.4));
    assertThrows(IllegalArgumentException.class, () -> slow.setSpeed(1.6));
  }

  @Test
  @Krav("FX_R14.18")
  void aShortSlowdownTakesFewerStepsASecondAndARecordingOfItPlaysBackTheSame() {
    // A match slowed to 0.35 for half a second and one at full speed, with the same controls.
    Match slowed = new Match(duel(Ability.NONE), List.of(new Hand(), new Hand()));
    Match steady = new Match(duel(Ability.NONE), List.of(new Hand(), new Hand()));
    Recorder recorder =
        new Recorder(
            new ReplayHeader(
                "slowdown",
                Replay.checksum(new byte[] {1}),
                Replay.checksum(new byte[] {2}),
                2,
                0L));
    slowed.addInputListener(recorder);
    for (int frame = 0; frame < 30; frame++) {
      slowed.setSlowdown(0.35);
      slowed.advance(1.0 / 60, e -> {});
    }
    slowed.setSlowdown(1);
    assertTrue(slowed.tick() < 25, "about 0.35 of 60 steps: " + slowed.tick());
    for (int frame = 0; frame < 30; frame++) {
      slowed.advance(1.0 / 60, e -> {});
    }
    while (steady.tick() < slowed.tick()) {
      steady.step(e -> {});
    }
    assertEquals(steady.stateHash(), slowed.stateHash(), "the same course, only slower");
    // Its recording holds the steps, not the slowdown: it plays back to the same state.
    Replay replay = recorder.finish(slowed.stateHash());
    Simulation fresh = duel(Ability.NONE);
    Playback.run(replay, replay.header(), fresh, e -> {});
    assertEquals(slowed.stateHash(), fresh.stateHash());
    assertThrows(IllegalArgumentException.class, () -> slowed.setSlowdown(0.05));
    assertThrows(IllegalArgumentException.class, () -> slowed.setSlowdown(1.2));
  }

  @Test
  @Krav({"FX_R13.01", "FX_R06.09"})
  void everyShotHitAndKillIsBookedOnThePlayerWhoMadeIt() {
    Hand shooter = new Hand();
    Hand target = new Hand();
    Match match = new Match(duel(Ability.AFTERBURNER), List.of(shooter, target));
    MatchStats stats = new MatchStats(match.view());
    match.addEventListener(stats);
    match.addInputListener(stats);
    List<SimEvent> events = new ArrayList<>();
    shooter.now = FIRE;
    while (events.stream().noneMatch(SimEvent.Destroyed.class::isInstance)) {
      match.step(events::add);
    }
    long fired = events.stream().filter(SimEvent.Fired.class::isInstance).count();
    long hits = events.stream().filter(SimEvent.Damaged.class::isInstance).count();
    PlayerStats a = stats.players().get(0);
    PlayerStats b = stats.players().get(1);
    assertEquals(fired, a.shotsFired());
    assertEquals(hits, a.hits());
    assertEquals(1, a.kills());
    assertEquals(0, a.losses());
    assertEquals(1, b.losses());
    assertEquals(0, b.ownCrashes());
    assertEquals(0, b.shotsFired());
    // The shooter lights its afterburner away from the target, into the wall far behind it.
    shooter.now = new PlayerInput(0f, 0f, 0, (float) Math.PI);
    for (int t = 0; t < 120; t++) {
      match.step(events::add);
    }
    shooter.now = new PlayerInput(0f, 1f, PlayerInput.BUTTON_ABILITY, (float) Math.PI);
    double tank = match.view().status(0).fuel();
    double left = tank;
    while (stats.players().get(0).losses() == 0 && match.tick() < 120 * 120) {
      match.step(events::add);
      // Also in the step it is destroyed in: its engine burnt fuel in that step too.
      left = match.view().status(0).fuel();
    }
    a = stats.players().get(0);
    assertEquals(1, a.losses(), "it hit the wall hard enough at last");
    assertEquals(1, a.ownCrashes());
    assertEquals(0, stats.players().get(1).kills(), "a crash is no one else's kill");
    // One burst of the afterburner, and the engine at full gas all the way to the wall.
    assertEquals(tank - left, a.fuelUsed(), 1e-9, "all the fuel that left the tank");
    assertTrue(a.fuelUsed() > 10, "more than the burst: " + a.fuelUsed());
    assertTrue(a.topSpeed() >= 400, "top speed " + a.topSpeed());
    assertTrue(a.flightSeconds() > 2, "flight " + a.flightSeconds());
    assertEquals(0, a.slings());
  }

  @Test
  @Krav("FX_R13.01")
  void slingshotBonusesAreCounted() {
    Simulation sim = duel(Ability.NONE);
    MatchStats stats = new MatchStats(sim.view());
    stats.accept(new SimEvent.SlingBonus(5, 1, "giant", 30, 90));
    stats.accept(new SimEvent.SlingBonus(9, 1, "giant", 30, 90));
    assertEquals(2, stats.players().get(1).slings());
    assertEquals(0, stats.players().get(0).slings());
  }

  @Test
  @Krav("FX_R13.03")
  void aSeriesIsWonByTheFirstToTheWinsNeededAndDrawsCountForNoOne() {
    Series series = new Series(2);
    series.matchEnded(0);
    series.matchEnded(-1);
    series.matchEnded(1);
    assertEquals(-1, series.winner());
    assertEquals(3, series.played());
    assertEquals(1, series.wins(0));
    series.matchEnded(1);
    assertEquals(1, series.winner());
    assertEquals(2, series.wins(1));
    assertThrows(IllegalStateException.class, () -> series.matchEnded(0));
    assertThrows(IllegalArgumentException.class, () -> new Series(0));
    assertFalse(new Series(1).winner() >= 0);
  }

  @Test
  @Krav({"FX_R06.09", "FX_R13.01"})
  void whenTheSecondPlayerShootsItsHitsAndKillAreItsOwnAndFlightTimeLeavesOutTheTimeDestroyed() {
    Hand first = new Hand();
    Hand second = new Hand();
    Match match = new Match(duel(Ability.NONE), List.of(first, second));
    MatchStats stats = new MatchStats(match.view());
    match.addEventListener(stats);
    match.addInputListener(stats);
    second.now = FIRE;
    long destroyedSteps = 0;
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120 * 10; t++) {
      match.step(events::add);
      destroyedSteps += match.view().status(0).destroyed() ? 1 : 0;
    }
    PlayerStats a = stats.players().get(0);
    PlayerStats b = stats.players().get(1);
    // A hit is a shot of the second player's; an explosion's wave hurts too, and is no hit.
    long hits =
        events.stream()
            .filter(
                e ->
                    e instanceof SimEvent.Damaged d
                        && d.cause() == SimEvent.DamageCause.SHOT
                        && d.by() == 1)
            .count();
    assertTrue(b.kills() >= 1, "the second player destroyed the first");
    assertEquals(hits, b.hits());
    assertEquals(0, a.hits());
    assertEquals(0, a.kills());
    assertEquals(b.kills(), a.losses());
    assertEquals(0, a.ownCrashes());
    assertTrue(destroyedSteps > 0);
    assertEquals((120 * 10 - destroyedSteps) / 120.0, a.flightSeconds(), 1e-9);
    assertEquals(10.0, b.flightSeconds(), 1e-9);
    // Every shot is booked on the one who fired it (the requirements auditor's P24).
    long firedBySecond =
        events.stream().filter(e -> e instanceof SimEvent.Fired f && f.slot() == 1).count();
    assertTrue(firedBySecond > 0);
    assertEquals(firedBySecond, b.shotsFired());
    assertEquals(0, a.shotsFired());
  }

  @Test
  @Krav("FX_R13.01")
  void flightTimeLeavesOutTheTimeLanded() {
    // The requirements auditor's P13: two fighters stand on a floor with a pull down. The first
    // sits for five seconds and then lifts off for two; only the two count as flight.
    LevelDef level =
        new LevelDef(
            FormatVersion.LEVEL,
            "floor",
            100_000,
            100_000,
            List.of(
                new WallDef(
                    "floor",
                    List.of(
                        new Point(5000, 9900),
                        new Point(15_000, 9900),
                        new Point(15_000, 10_000),
                        new Point(5000, 10_000)))),
            List.of(),
            List.of(),
            List.of(new SpawnDef(8000, 10_006, 90), new SpawnDef(12_000, 10_006, 90)),
            new Point(0, -40),
            false);
    Hand first = new Hand();
    Match match = new Match(match(level, Ability.NONE), List.of(first, new Hand()));
    MatchStats stats = new MatchStats(match.view());
    match.addInputListener(stats);
    long landedSteps = 0;
    for (int t = 0; t < 120 * 7; t++) {
      first.now = t < 120 * 5 ? PlayerInput.NONE : new PlayerInput(0f, 1f, 0, Float.NaN);
      match.step(e -> {});
      landedSteps += match.view().ship(0).landed() ? 1 : 0;
    }
    assertTrue(landedSteps > 120 * 4, "it sat landed: " + landedSteps + " steps");
    assertEquals((120 * 7 - landedSteps) / 120.0, stats.players().get(0).flightSeconds(), 1e-9);
  }

  @Test
  @Krav("FX_R13.01")
  void topSpeedIsTheSpeedInAnyDirectionAndFuelUsedSurvivesTheFullTankOfANewShip() {
    Hand flier = new Hand();
    Match match = new Match(duel(Ability.AFTERBURNER), List.of(flier, new Hand()));
    MatchStats stats = new MatchStats(match.view());
    match.addEventListener(stats);
    match.addInputListener(stats);
    // Aimed at the wall's face a little above its middle, so the motion is not along an axis.
    float aim = (float) (Math.PI - Math.atan2(500, 4900));
    flier.now = new PlayerInput(0f, 0f, 0, aim);
    for (int t = 0; t < 120; t++) {
      match.step(e -> {});
    }
    flier.now = new PlayerInput(0f, 1f, PlayerInput.BUTTON_ABILITY, aim);
    double fastest = 0;
    double tank = match.view().status(0).fuel();
    double left = tank;
    while (stats.players().get(0).losses() == 0 && match.tick() < 120 * 120) {
      match.step(e -> {});
      if (!match.view().status(0).destroyed()) {
        fastest = Math.max(fastest, match.view().ship(0).speed());
      }
      left = match.view().status(0).fuel();
    }
    PlayerStats a = stats.players().get(0);
    assertEquals(1, a.losses(), "it hit the wall");
    assertEquals(fastest, a.topSpeed(), 1e-9, "the speed, not one of its parts");
    double first = tank - left;
    assertEquals(first, a.fuelUsed(), 1e-9, "all the fuel that left the tank");
    // The ship comes back with a full tank; that is no fuel given back.
    flier.now = PlayerInput.NONE;
    while (match.view().status(0).destroyed() && match.tick() < 120 * 240) {
      match.step(e -> {});
    }
    match.step(e -> {});
    assertEquals(100.0, match.view().status(0).fuel(), 1e-9, "a new ship, a full tank");
    assertEquals(first, stats.players().get(0).fuelUsed(), 1e-9, "still what the first ship burnt");
    // A burst from the new ship's full tank counts too.
    flier.now = new PlayerInput(0f, 1f, PlayerInput.BUTTON_ABILITY, aim);
    // A burst burns for half a second: 60 steps.
    for (int t = 0; t < 70; t++) {
      match.step(e -> {});
    }
    double second = 100.0 - match.view().status(0).fuel();
    assertTrue(second > 10, "a burst and the engine: " + second);
    assertEquals(
        first + second, stats.players().get(0).fuelUsed(), 1e-9, "the new ship's fuel counts too");
  }

  @Test
  @Krav("FX_R13.01")
  void aDuelThatIsOverGoesOnCountingFlightTimeFuelAndTopSpeedUntilItsResultsUnlikeAMission() {
    // Only a mission that is over stops the count (docs/adr/0078, the fourth audit's note 6). A
    // duel of one life each: the second player shoots the first down and the duel is over; the
    // game shows its end for two seconds before the results, and the winner flies on through them.
    Hand first = new Hand();
    Hand second = new Hand();
    Match match = new Match(duel(Ability.NONE, 1), List.of(first, second));
    MatchStats stats = new MatchStats(match.view());
    match.addEventListener(stats);
    match.addInputListener(stats);
    second.now = FIRE;
    long steps = 0;
    while (!match.view().match().over() && steps < 120 * 60) {
      match.step(e -> {});
      steps++;
    }
    assertTrue(match.view().match().over(), "the duel is over");
    assertFalse(match.view().mission().over(), "and it is no mission");
    PlayerStats atTheEnd = stats.players().get(1);
    assertEquals(steps / 120.0, atTheEnd.flightSeconds(), 1e-9, "the winner flew all along");
    second.now = new PlayerInput(0f, 1f, 0, Float.NaN);
    for (int t = 0; t < 240; t++) {
      match.step(e -> {});
      steps++;
    }
    PlayerStats b = stats.players().get(1);
    assertEquals(steps / 120.0, b.flightSeconds(), 1e-9, "flight time to the results");
    assertTrue(b.fuelUsed() > atTheEnd.fuelUsed() + 1, "fuel: " + atTheEnd + ", then " + b);
    assertTrue(b.topSpeed() > atTheEnd.topSpeed() + 100, "top speed: " + atTheEnd + ", then " + b);
  }

  @Test
  @Krav("FX_R13.01")
  void aRamIsNoHitAndAShipThatDestroysItselfMakesNoKill() {
    Match match = new Match(duel(Ability.AFTERBURNER), List.of(new Hand(), new Hand()));
    MatchStats stats = new MatchStats(match.view());
    // Ship 1 rams ship 0: damage by another ship, but not a hit.
    stats.accept(new SimEvent.Damaged(1, 0, 1, SimEvent.DamageCause.SHIP, 5, 0, 0, 0));
    // Ship 0 is destroyed by its own shot: a loss and an own crash, and no one's kill.
    stats.accept(new SimEvent.Destroyed(2, 0, 0, SimEvent.DamageCause.SHOT, 0, 0));
    PlayerStats a = stats.players().get(0);
    PlayerStats b = stats.players().get(1);
    assertEquals(0, b.hits(), "a ram is not a hit");
    assertEquals(0, a.kills(), "destroying itself is no kill");
    assertEquals(1, a.losses());
    assertEquals(1, a.ownCrashes());
    // A shot from the other ship is a hit, and its kill.
    stats.accept(new SimEvent.Damaged(3, 0, 1, SimEvent.DamageCause.SHOT, 5, 0, 0, 0));
    stats.accept(new SimEvent.Destroyed(4, 0, 1, SimEvent.DamageCause.SHOT, 0, 0));
    assertEquals(1, stats.players().get(1).hits());
    assertEquals(1, stats.players().get(1).kills());
  }
}
