package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** A match: ship classes per slot, the rule set, and the level's own pull (W3). */
class MatchTest {

  private static final Path ASSETS = Path.of("..", "assets");

  /** Empty space with start points side by side, 2000 e apart, all pointing right. */
  private static LevelDef space(int ships) {
    TestWorlds.Builder level = TestWorlds.level(100_000, 100_000);
    for (int i = 0; i < ships; i++) {
      level.spawn(10_000, 10_000 + 2000.0 * i, 0);
    }
    return level.build();
  }

  private static List<PlayerInput> all(int ships, PlayerInput input) {
    List<PlayerInput> inputs = new ArrayList<>();
    for (int i = 0; i < ships; i++) {
      inputs.add(input);
    }
    return inputs;
  }

  @Test
  @Krav({"FX_R03.02", "FX_R03.01"})
  void theAccelerationIsTheEngineForceOverTheTotalMassWithTheFuelInIt() {
    // The fighter weighs 10 and carries 100 units of fuel at 0.01: 11 in all, so its engine of
    // 2200 gives 200 e/s². A class of twice the mass with the same engine and tank gets 2200/21.
    ShipDef heavy = TestWorlds.shipClass("heavy", 6, 20, 2200, 300);
    Simulation sim =
        Simulations.create(
            TestWorlds.match(space(2), TestWorlds.modern(), TestWorlds.fighter(), heavy));
    TestWorlds.runAll(sim, 120, all(2, TestWorlds.thrust()));
    assertEquals(200.0, sim.view().ship(0).velocityX(), 1e-9);
    assertEquals(2200.0 / 21.0, sim.view().ship(1).velocityX(), 1e-9);
  }

  @Test
  @Krav({"FX_R03.01", "FX_R03.03"})
  void theShipClassDecidesHowFastTheShipTurnsAndHowBigItIs() {
    ShipDef slow = TestWorlds.shipClass("slow", 6, 10, 2200, 150);
    ShipDef big = TestWorlds.shipClass("big", 20, 10, 2200, 300);
    // Each ship has a wall straight ahead, 30 e from its centre.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .wall("a", 10_030, 9_900, 10_100, 9_900, 10_100, 10_100, 10_030, 10_100)
            .wall("b", 10_030, 11_900, 10_100, 11_900, 10_100, 12_100, 10_030, 12_100)
            .spawn(10_000, 10_000, 0)
            .spawn(10_000, 12_000, 0)
            .build();
    Simulation sim =
        Simulations.create(TestWorlds.match(level, TestWorlds.modern(), TestWorlds.fighter(), big));
    assertEquals(6.0, sim.view().ship(0).radius());
    assertEquals(20.0, sim.view().ship(1).radius());
    // Thrusting toward the wall, the big ship touches it first: it has 10 e to go, the fighter 24.
    long[] firstContact = {-1, -1};
    for (int t = 0; t < 240 && firstContact[0] < 0; t++) {
      for (SimEvent event : TestWorlds.runAll(sim, 1, all(2, TestWorlds.thrust()))) {
        if (event instanceof SimEvent.Collided hit && firstContact[hit.moverIndex()] < 0) {
          firstContact[hit.moverIndex()] = hit.tick();
        }
      }
    }
    assertTrue(firstContact[1] >= 0, "the big ship touched its wall");
    assertTrue(
        firstContact[1] < firstContact[0],
        "big first: " + List.of(firstContact[0], firstContact[1]));
    // Turning for a second, the slow class turns half as far, less what the ramp-up loses.
    Simulation turning =
        Simulations.create(
            TestWorlds.match(space(2), TestWorlds.modern(), TestWorlds.fighter(), slow));
    TestWorlds.runAll(turning, 120, all(2, TestWorlds.turn(-1f)));
    assertEquals(300 - 13.75, Math.toDegrees(turning.view().ship(0).heading()) + 360, 0.01);
    assertEquals(150 - 6.875, Math.toDegrees(turning.view().ship(1).heading()), 0.01);
  }

  @Test
  @Krav("FX_R04.10")
  void aLevelCanPullEverythingInOneFixedDirection() {
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .uniformGravity(0, -50)
            .free("stone", 20_000, 50_000, 0, 0, 5)
            .spawn(10_000, 50_000, 90)
            .build();
    Simulation sim =
        Simulations.create(TestWorlds.match(level, TestWorlds.modern(), TestWorlds.fighter()));
    assertEquals(new Vec2(0, -50), sim.view().gravityAt(60_000, 90_000));
    PredictedPath path = sim.view().predictPath(10_000, 50_000, 0, 0, 2, 10);
    Vec2 end = path.points().get(path.points().size() - 1);
    assertEquals(50_000 - 0.5 * 50 * 4, end.y(), 1.0, "two seconds of falling");
    TestWorlds.runAll(sim, 120, all(1, PlayerInput.NONE));
    assertEquals(-50.0, sim.view().ship(0).velocityY(), 1e-9);
    assertEquals(-50.0, sim.view().freeBody(0).velocityY(), 1e-9);
    assertEquals(0.0, sim.view().ship(0).velocityX(), 0.0);
    // Full thrust upward beats it: 200 e/s² against 50.
    TestWorlds.runAll(sim, 120, all(1, TestWorlds.thrust()));
    assertEquals(-50.0 + 150.0, sim.view().ship(0).velocityY(), 1e-6);
    // The flight lab flies under the same pull.
    Simulation lab = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.coast(lab, 120);
    assertEquals(-50.0, lab.view().ship(0).velocityY(), 1e-9);
  }

  @Test
  @Krav("FX_R09.10")
  void theRuleSetsGravityFactorScalesAllGravity() {
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .uniformGravity(0, -50)
            .body("planet", 50_000, 20_000, 500, 100, 8000)
            .spawn(10_000, 50_000, 90)
            .spawn(50_000, 21_000, 90)
            .build();
    MatchSetup half =
        TestWorlds.match(
            level, TestWorlds.modernWithGravity(0.5), TestWorlds.fighter(), TestWorlds.fighter());
    MatchSetup full =
        TestWorlds.match(level, TestWorlds.modern(), TestWorlds.fighter(), TestWorlds.fighter());
    Vec2 halfPull = Simulations.create(half).view().gravityAt(50_000, 21_000);
    Vec2 fullPull = Simulations.create(full).view().gravityAt(50_000, 21_000);
    assertEquals(fullPull.y() / 2, halfPull.y(), 1e-9);
    Simulation sim = Simulations.create(half);
    TestWorlds.runAll(sim, 120, all(2, PlayerInput.NONE));
    assertEquals(-25.0, sim.view().ship(0).velocityY(), 1e-9);
  }

  @Test
  @Krav({"FX_R09.14", "FX_R04.15"})
  void underClassicRulesTheEngineIsNotHeldBackAtTheSoftCap() {
    Simulation modern =
        Simulations.create(TestWorlds.match(space(1), TestWorlds.modern(), TestWorlds.fighter()));
    Simulation classic =
        Simulations.create(TestWorlds.match(space(1), TestWorlds.classic(), TestWorlds.fighter()));
    TestWorlds.runAll(modern, 120 * 4, all(1, TestWorlds.thrust()));
    TestWorlds.runAll(classic, 120 * 4, all(1, TestWorlds.thrust()));
    assertEquals(450.0, modern.view().ship(0).speed(), 1e-9);
    assertEquals(800.0, classic.view().ship(0).speed(), 1e-6, "four seconds at 200 e/s²");
    // Nor does the speed fall back in open space: only the hard cap holds.
    TestWorlds.runAll(classic, 120 * 10, all(1, PlayerInput.NONE));
    assertEquals(800.0, classic.view().ship(0).speed(), 1e-6);
    TestWorlds.runAll(classic, 120 * 10, all(1, TestWorlds.thrust()));
    assertEquals(1500.0, classic.view().ship(0).speed(), 1e-6);
  }

  @Test
  @Krav({"FX_R09.14", "FX_R04.14"})
  void underClassicRulesNoBodyGivesASlingshotBonus() {
    // The passage of SlingBonusTest: 1.5 s of thrust, then past the giant 1250 e above its centre.
    LevelDef level =
        TestWorlds.level(40_000, 40_000)
            .body("giant", 20_000, 20_000, 500, 250, 4000, 0.15)
            .spawn(14_000, 21_250, 0)
            .build();
    // The soft cap would not change this passage: the engine stops at 300 e/s, below it.
    int modern =
        bonuses(
            Simulations.create(TestWorlds.match(level, TestWorlds.modern(), TestWorlds.fighter())));
    int classic =
        bonuses(
            Simulations.create(
                TestWorlds.match(level, TestWorlds.classic(), TestWorlds.fighter())));
    assertEquals(1, modern);
    assertEquals(0, classic);
  }

  private static int bonuses(Simulation sim) {
    List<SimEvent> events =
        new ArrayList<>(TestWorlds.runAll(sim, 180, all(1, TestWorlds.thrust())));
    events.addAll(TestWorlds.runAll(sim, 120 * 60, all(1, PlayerInput.NONE)));
    return (int) events.stream().filter(e -> e instanceof SimEvent.SlingBonus).count();
  }

  @Test
  @Krav({"FX_R07.09", "FX_R03.03"})
  void aMatchIsCheckedForEveryShipClassBeforeItStarts() {
    // A wall 15 e from the second start point: room for the fighter, not for a ship of radius 20.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .wall("close", 10_015, 11_900, 10_100, 11_900, 10_100, 12_100, 10_015, 12_100)
            .body("heavy", 30_000, 30_000, 1000, 150, 5000)
            .spawn(10_000, 10_000, 0)
            .spawn(10_000, 12_000, 0)
            .spawn(30_000, 31_010, 90)
            .build();
    ShipDef fighter = TestWorlds.fighter();
    assertEquals(
        List.of(),
        Simulations.check(TestWorlds.match(level, TestWorlds.modern(), fighter, fighter)));
    ShipDef big = TestWorlds.shipClass("big", 20, 10, 2200, 300);
    List<String> tooBig =
        Simulations.check(TestWorlds.match(level, TestWorlds.modern(), fighter, big));
    assertTrue(tooBig.stream().anyMatch(p -> p.startsWith("spawns[1]")), tooBig.toString());
    // A class whose engine cannot lift it off the start point by the heavy body: 1100/11 = 100.
    ShipDef weak = TestWorlds.shipClass("weak", 6, 10, 1100, 300);
    List<String> tooWeak =
        Simulations.check(TestWorlds.match(level, TestWorlds.modern(), fighter, weak));
    assertTrue(
        tooWeak.stream().anyMatch(p -> p.startsWith("spawns[2]") && p.contains("100 e/s²")),
        tooWeak.toString());
    // A class with a weapon the match does not have.
    ShipDef armed =
        new ShipDef(
            fighter.formatVersion(),
            "armed",
            fighter.shape(),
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
            List.of("laser"));
    MatchSetup unarmed =
        new MatchSetup(
            level,
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.<WeaponDef>of(TestWorlds.cannon()),
            List.of(new Pilot(fighter, 0, 3), new Pilot(armed, 1, 3)),
            0L);
    List<String> noLaser = Simulations.check(unarmed);
    assertTrue(
        noLaser.stream().anyMatch(p -> p.contains("pilots[1]") && p.contains("laser")),
        noLaser.toString());
    IllegalArgumentException refused =
        assertThrows(IllegalArgumentException.class, () -> Simulations.create(unarmed));
    assertTrue(refused.getMessage().contains("laser"), refused.getMessage());
  }

  /**
   * The same level with fuel that never runs out: the lab's ship burns none, so the fighter flies
   * like it only while its tank stays full.
   */
  private static LevelDef unlimited(LevelDef l) {
    return new LevelDef(
        l.formatVersion(),
        l.name(),
        l.width(),
        l.height(),
        l.walls(),
        l.bodies(),
        l.freeBodies(),
        l.spawns(),
        l.uniformGravity(),
        l.deadlyWalls(),
        l.description(),
        l.builder(),
        l.edge(),
        l.drag(),
        LevelDef.FUEL_UNLIMITED,
        l.modes(),
        l.gravityRole(),
        l.minView(),
        l.maxView(),
        l.gravityPoints(),
        l.pads(),
        l.zones(),
        l.gates());
  }

  @Test
  @Krav("FX_R03.01")
  void theShippedFighterFliesLikeTheShipOfTheShippedTuningValues() throws IOException {
    // The flight lab flies a ship made of the tuning values; a match flies the fighter. With a full
    // tank and nothing else on board they must be the same ship, or what is tuned in the lab is not
    // what is played.
    TuningSet tuning;
    ShipDef fighter;
    RuleSet modern;
    LevelDef level;
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/tuning.json"))) {
      tuning = Formats.readTuning(in, "tuning.json");
    }
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/ships/fighter.json"))) {
      fighter = Formats.readShip(in, "fighter.json");
    }
    try (InputStream in = Files.newInputStream(ASSETS.resolve("data/rules/modern.json"))) {
      modern = Formats.readRules(in, "modern.json");
    }
    try (InputStream in = Files.newInputStream(ASSETS.resolve("levels/flyglabb.json"))) {
      level = unlimited(Formats.readLevel(in, "flyglabb.json"));
    }
    assertEquals(tuning.value("ship.radius"), fighter.radius());
    assertEquals(tuning.value("ship.turnRate"), fighter.turnRate());
    assertEquals(
        tuning.value("ship.thrustAccel"),
        fighter.engineForce() / fighter.totalMass(fighter.fuel()));
    Simulation lab = Simulations.create(level, tuning, 1);
    Simulation match =
        Simulations.create(
            new MatchSetup(
                level,
                tuning,
                modern,
                // The shipped fighter carries the cannon and the bomb.
                List.of(TestWorlds.cannon(), TestWorlds.bomb()),
                // Bare: no equipment and no rounds, which weigh (FX_R03.06).
                List.of(new Pilot(fighter, 0, 3, Ability.NONE, List.of(0, 0))),
                0L));
    PlayerInput[] flight = {
      TestWorlds.thrust(), new PlayerInput(-0.5f, 1f, 0, Float.NaN), PlayerInput.NONE
    };
    for (PlayerInput input : flight) {
      for (int t = 0; t < 240; t++) {
        lab.step(new TickInput(lab.tick(), List.of(input), List.of()), e -> {});
        match.step(new TickInput(match.tick(), List.of(input), List.of()), e -> {});
      }
      ShipState a = lab.view().ship(0);
      ShipState b = match.view().ship(0);
      assertEquals(a, b);
    }
  }
}
