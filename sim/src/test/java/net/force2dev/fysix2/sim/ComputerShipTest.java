package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.Point;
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
import net.force2dev.fysix2.sim.api.WavesStatus;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Ships the computer flies, in the simulation (FX_R12.06, FX_R12.07): they have slots after the
 * players', fly by the controls given for their slots, are part of the level and not of the duel,
 * and in the mode Waves come in wave after wave (FX_R09.01.04).
 */
class ComputerShipTest {

  /** A small class of the computer's, with the cannon. */
  private static final ShipDef DRONE = TestWorlds.shipClass("enemy-drone", 4, 4, 1000, 400);

  private static EnemyDef enemy(String id, double x, double y, String group) {
    return new EnemyDef(id, "enemy-drone", x, y, 90, 1, EnemyDef.HUNT, "", "", "", group);
  }

  private static MatchSetup match(LevelDef level, RuleSet rules, String mode, int players) {
    List<Pilot> pilots = new ArrayList<>();
    for (int i = 0; i < players; i++) {
      pilots.add(new Pilot(TestWorlds.fighter(), MatchSetup.WAVES.equals(mode) ? 0 : i, 1));
    }
    return new MatchSetup(
        level,
        TestWorlds.tuning(),
        rules,
        List.of(TestWorlds.cannon()),
        pilots,
        0L,
        mode,
        List.of(DRONE));
  }

  private static List<SimEvent> run(Simulation sim, int ticks, Map<Integer, PlayerInput> held) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < ticks && !sim.view().match().over(); t++) {
      List<PlayerInput> inputs = new ArrayList<>();
      for (int i = 0; i < sim.view().shipCount(); i++) {
        inputs.add(held.getOrDefault(i, PlayerInput.NONE));
      }
      sim.step(new TickInput(sim.tick(), inputs, List.of()), events::add);
    }
    return events;
  }

  /** A zone that burns 500 hull and shield a second. */
  private static TestWorlds.Builder fire(TestWorlds.Builder level, double x0, double y0) {
    return level.zone(
        "fire", x0, y0, x0 + 1000, y0 + 1000, new Point(0, 0), 0, new Point(0, 0), 500, false);
  }

  @Test
  @Krav({"FX_R12.06", "FX_R12.07"})
  void aComputerShipOfTheLevelIsInPlayFromTheStartInASlotAfterThePlayers() {
    EnemyDef vakt = enemy("vakt", 2000, 2000, "");
    LevelDef level =
        TestWorlds.level(4000, 4000).spawn(500, 500, 0).spawn(3500, 500, 0).enemy(vakt).build();
    Simulation sim = Simulations.create(match(level, TestWorlds.modern(), MatchSetup.DUEL, 2));
    assertEquals(3, sim.view().shipCount(), "two players and the computer's ship");
    assertNull(sim.view().enemy(0));
    assertNull(sim.view().enemy(1));
    assertEquals(vakt, sim.view().enemy(2));
    ShipState ship = sim.view().ship(2);
    assertEquals(2000, ship.x());
    assertEquals(2000, ship.y());
    assertEquals(StrictMath.PI / 2, ship.heading(), 1e-12);
    assertEquals(4, ship.radius(), "of its class");
    assertEquals(1, sim.view().status(2).team());
    assertEquals(1, sim.view().status(2).lives(), "one life");
    assertEquals(DRONE.hull(), sim.view().status(2).hull());
    assertEquals(
        0, sim.view().status(2).invulnerable(), "unprotected, as the players at the start");
    // It flies by the controls given for its slot, as a player's ship does.
    run(sim, 120, Map.of(2, new PlayerInput(0f, 1f, 0, (float) (StrictMath.PI / 2))));
    assertTrue(sim.view().ship(2).y() > 2050, "climbed: " + sim.view().ship(2).y());
  }

  @Test
  @Krav("FX_R12.06")
  void aComputerShipNeitherWinsNorLosesTheDuel() {
    LevelDef level =
        fire(TestWorlds.level(4000, 4000), 3000, 0)
            .spawn(500, 500, 0)
            .spawn(3500, 500, 0)
            .enemy(enemy("vakt", 2000, 2000, ""))
            .build();
    Simulation sim = Simulations.create(match(level, TestWorlds.modern(), MatchSetup.DUEL, 2));
    run(sim, 120 * 3, Map.of());
    // Player 2 burned in the zone; the computer's ship still flies, and player 1 has won.
    assertTrue(sim.view().match().over());
    assertEquals(0, sim.view().match().winner());
    assertFalse(sim.view().status(2).destroyed());
  }

  @Test
  @Krav({"FX_R12.06", "FX_R19.05"})
  void aMatchIsRefusedWhenAComputerShipCannotFlyThere() {
    TestWorlds.Builder level =
        TestWorlds.level(4000, 4000)
            .spawn(500, 500, 0)
            .spawn(3500, 500, 0)
            .box("block", 1900, 1900, 2100, 2100);
    MatchSetup inWall =
        match(
            level.enemy(enemy("vakt", 2000, 2000, "")).build(),
            TestWorlds.modern(),
            MatchSetup.DUEL,
            2);
    assertTrue(
        Simulations.check(inWall).stream().anyMatch(p -> p.startsWith("enemies[vakt]: inside")),
        Simulations.check(inWall).toString());
    LevelDef open =
        TestWorlds.level(4000, 4000)
            .spawn(500, 500, 0)
            .spawn(3500, 500, 0)
            .enemy(new EnemyDef("vakt", "enemy-ghost", 2000, 2000, 0, 1, "hunt", "", "", "", ""))
            .build();
    List<String> problems = Simulations.check(match(open, TestWorlds.modern(), "duel", 2));
    assertTrue(
        problems.stream().anyMatch(p -> p.contains("enemies[vakt].ship") && p.contains("ghost")),
        problems.toString());
    ShipDef bomber =
        new ShipDef(
            FormatVersion.SHIP,
            "enemy-drone",
            DRONE.shape(),
            4,
            4,
            1000,
            400,
            100,
            50,
            3,
            10,
            100,
            20,
            100,
            0.01,
            List.of("cannon", "bomb"));
    MatchSetup unarmed =
        new MatchSetup(
            TestWorlds.level(4000, 4000)
                .spawn(500, 500, 0)
                .spawn(3500, 500, 0)
                .enemy(enemy("vakt", 2000, 2000, ""))
                .build(),
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon()),
            List.of(new Pilot(TestWorlds.fighter(), 0, 1), new Pilot(TestWorlds.fighter(), 1, 1)),
            0L,
            MatchSetup.DUEL,
            List.of(bomber));
    assertTrue(
        Simulations.check(unarmed).stream()
            .anyMatch(p -> p.startsWith("enemies[vakt]") && p.contains("'bomb'")),
        Simulations.check(unarmed).toString());
  }

  @Test
  @Krav({"FX_R12.07", "FX_R07.04", "FX_R19.05"})
  void whatAComputerShipOrAWaveNamesMustBeThereAndBeItsBehavioursOwn() {
    TestWorlds.Builder base =
        TestWorlds.level(4000, 4000)
            .spawn(500, 500, 0)
            .zone("gard", 1000, 1000, 2000, 2000, new Point(0, 0), 0, new Point(0, 0), 0, false)
            .path(
                new net.force2dev.fysix2.format.api.PathDef(
                    "runda", List.of(new Point(1000, 3000), new Point(3000, 3000)), true));
    java.util.function.Function<EnemyDef, List<String>> problems =
        e -> Simulations.check(base.enemy(e).build(), TestWorlds.tuning(), 1);
    EnemyDef walker =
        new EnemyDef("a", "enemy-drone", 2500, 2500, 0, 1, "path", "runda", "", "", "");
    assertEquals(List.of(), problems.apply(walker));
    // A new builder each time: the ships of one case are not the next one's.
    assertEquals(
        List.of("enemies[a].path: there is none named 'nowhere'"),
        check(new EnemyDef("a", "enemy-drone", 2500, 2500, 0, 1, "path", "nowhere", "", "", "")));
    assertEquals(
        List.of("enemies[a].path: only for the behaviour that uses it; empty"),
        check(new EnemyDef("a", "enemy-drone", 2500, 2500, 0, 1, "hunt", "runda", "", "", "")));
    assertEquals(
        List.of("enemies[a].zone: there is none named 'ute'"),
        check(new EnemyDef("a", "enemy-drone", 2500, 2500, 0, 1, "guard", "", "ute", "", "")));
    assertEquals(
        List.of("enemies[a].escort: there is none named 'a'"),
        check(new EnemyDef("a", "enemy-drone", 2500, 2500, 0, 1, "escort", "", "", "a", "")),
        "a ship escorts another, not itself");
    assertEquals(
        List.of(),
        check(new EnemyDef("a", "enemy-drone", 2500, 2500, 0, 1, "path", "", "", "", "")),
        "a ship given no path yet patrols where it is");
    LevelDef stray =
        TestWorlds.level(4000, 4000)
            .spawn(500, 500, 0)
            .modes("waves")
            .enemy(new EnemyDef("a", "enemy-drone", 2500, 2500, 0, 1, "hunt", "", "", "", "x"))
            .wave(1, "y")
            .build();
    assertEquals(
        List.of(
            "enemies[a].group: no wave sends in the group 'x'",
            "waves[0].groups: no ship is of the group 'y'"),
        Simulations.check(stray, TestWorlds.tuning(), 1));
  }

  @Test
  @Krav("FX_R12.07")
  void aPathsPointOutsideThePlayingFieldIsAProblem() {
    // A ship sent there would fly into the edge (architecture review W6, N3).
    for (Point outside :
        new Point[] {new Point(-1, 2000), new Point(4001, 2000), new Point(2000, 1_000_000)}) {
      LevelDef level =
          TestWorlds.level(4000, 4000)
              .spawn(500, 500, 0)
              .path(
                  new net.force2dev.fysix2.format.api.PathDef(
                      "runda", List.of(new Point(1000, 3000), outside), false))
              .build();
      assertEquals(
          List.of("paths[runda].points[1]: outside the playing field"),
          Simulations.check(level, TestWorlds.tuning(), 1),
          outside.toString());
    }
    LevelDef edge =
        TestWorlds.level(4000, 4000)
            .spawn(500, 500, 0)
            .path(
                new net.force2dev.fysix2.format.api.PathDef(
                    "runda", List.of(new Point(0, 0), new Point(4000, 4000)), false))
            .build();
    assertEquals(List.of(), Simulations.check(edge, TestWorlds.tuning(), 1), "on the edge");
  }

  @Test
  @Krav({"FX_R19.05", "FX_R12.07"})
  void aComputerShipWithoutABehaviourIsNamedAndTheCheckDoesNotThrow() {
    List<String> problems =
        check(new EnemyDef("a", "enemy-drone", 2500, 2500, 0, 1, null, "", "", "", ""));
    assertEquals(1, problems.size(), problems.toString());
    assertTrue(problems.get(0).contains("enemies[a].behaviour"), problems.toString());
  }

  @Test
  @Krav("FX_R09.01.04")
  void theNextWaveComesAStepAfterTheOneBeforeIsBeatenThoughItsPauseIsNone() {
    // So that whoever flies a slot sees its ship gone before the next comes in it.
    LevelDef level =
        fire(TestWorlds.level(6000, 3000), 4000, 1000)
            .spawn(500, 500, 0)
            .modes("waves")
            .enemy(enemy("a1", 4500, 1500, "a"))
            .wave(0, "a")
            .wave(0, "a")
            .build();
    Simulation sim = Simulations.create(match(level, TestWorlds.modern(), MatchSetup.WAVES, 1));
    List<SimEvent> events = run(sim, 120 * 10, Map.of());
    List<Long> began =
        events.stream().filter(SimEvent.WaveBegan.class::isInstance).map(SimEvent::tick).toList();
    long beaten =
        events.stream()
            .filter(e -> e instanceof SimEvent.Destroyed d && d.slot() == 1)
            .findFirst()
            .orElseThrow()
            .tick();
    assertEquals(List.of(0L, beaten + 1), began);
  }

  @Test
  @Krav({"FX_R09.01.04", "FX_R19.05"})
  void aMatchOfTheWavesWhosePlayersAreOnDifferentTeamsIsRefused() {
    MatchSetup apart =
        new MatchSetup(
            twoWaves(500, 500),
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon()),
            List.of(new Pilot(TestWorlds.fighter(), 0, 1), new Pilot(TestWorlds.fighter(), 1, 1)),
            0L,
            MatchSetup.WAVES,
            List.of(DRONE));
    assertTrue(
        Simulations.check(apart).stream().anyMatch(p -> p.startsWith("pilots[1]: the players")),
        Simulations.check(apart).toString());
  }

  /** What the simulation finds wrong with a level that has the zone, the path and one ship. */
  private static List<String> check(EnemyDef enemy) {
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .spawn(500, 500, 0)
            .zone("gard", 1000, 1000, 2000, 2000, new Point(0, 0), 0, new Point(0, 0), 0, false)
            .path(
                new net.force2dev.fysix2.format.api.PathDef(
                    "runda", List.of(new Point(1000, 3000), new Point(3000, 3000)), true))
            .enemy(enemy)
            .build();
    return Simulations.check(level, TestWorlds.tuning(), 1);
  }

  /** A level of the mode Waves: two waves into a burning zone, the second of three ships. */
  private static LevelDef twoWaves(double playerX, double playerY) {
    return fire(TestWorlds.level(6000, 3000), 4000, 1000)
        .spawn(playerX, playerY, 0)
        .modes("waves")
        .enemy(enemy("a1", 4500, 1500, "a"))
        .enemy(enemy("b1", 4300, 1500, "b"))
        .enemy(enemy("b2", 4700, 1500, "b"))
        .wave(1.0, "a")
        .wave(2.0, "b", "a")
        .build();
  }

  @Test
  @Krav("FX_R09.01.04")
  void wavesComeOneAfterAnotherAndThePlayersWinWhenTheLastIsBeaten() {
    Simulation sim =
        Simulations.create(match(twoWaves(500, 500), TestWorlds.modern(), MatchSetup.WAVES, 1));
    assertEquals(4, sim.view().shipCount(), "a player, and the largest wave's three slots");
    assertEquals(new WavesStatus(1, 2, 1.0, 0, 0), sim.view().waves());
    for (int slot = 1; slot < 4; slot++) {
      assertTrue(sim.view().status(slot).destroyed(), "no ship before the first wave");
    }
    List<SimEvent> events = run(sim, 120 * 30, Map.of());
    List<SimEvent.WaveBegan> began =
        events.stream()
            .filter(SimEvent.WaveBegan.class::isInstance)
            .map(SimEvent.WaveBegan.class::cast)
            .toList();
    assertEquals(2, began.size(), events.toString());
    assertEquals(new SimEvent.WaveBegan(120, 1, 1), began.get(0), "after its pause of a second");
    assertEquals(2, began.get(1).wave());
    assertEquals(3, began.get(1).ships());
    // Each wave's ships came in protected, burned when the protection ended, and the next wave
    // came two seconds after the first was beaten.
    long firstBeaten =
        events.stream()
            .filter(e -> e instanceof SimEvent.Destroyed d && d.slot() == 1)
            .findFirst()
            .orElseThrow()
            .tick();
    assertTrue(firstBeaten >= 120 + 240, "protected for its first two seconds: " + firstBeaten);
    assertEquals(firstBeaten + 240, began.get(1).tick(), "two seconds after the first fell");
    assertTrue(sim.view().match().over());
    assertEquals(0, sim.view().match().winner(), "the players' team");
    assertEquals(2, sim.view().waves().beaten());
    assertEquals(
        List.of("b1", "b2", "a1"),
        List.of(sim.view().enemy(1).id(), sim.view().enemy(2).id(), sim.view().enemy(3).id()),
        "the second wave flew group b, then a, in the waves' slots");
  }

  @Test
  @Krav("FX_R09.01.04")
  void fourPlayersFlyTogetherAndTheMatchGoesOnWhileOneOfThemIsLeft() {
    // Three of the four start in the burning zone; the fourth is safe and sees the waves out.
    LevelDef level =
        fire(TestWorlds.level(6000, 3000), 4000, 1000)
            .spawn(4200, 1200, 0)
            .spawn(4400, 1200, 0)
            .spawn(4600, 1200, 0)
            .spawn(500, 500, 0)
            .modes("waves")
            .enemy(enemy("a1", 4500, 1500, "a"))
            .wave(1.0, "a")
            .build();
    Simulation sim = Simulations.create(match(level, TestWorlds.modern(), MatchSetup.WAVES, 4));
    for (int slot = 0; slot < 4; slot++) {
      assertEquals(0, sim.view().status(slot).team(), "one team");
    }
    List<SimEvent> events = run(sim, 120 * 2, Map.of());
    assertEquals(
        3,
        events.stream().filter(e -> e instanceof SimEvent.Destroyed d && d.slot() < 3).count(),
        "three burned");
    assertFalse(sim.view().match().over(), "one is left");
    run(sim, 120 * 10, Map.of());
    assertTrue(sim.view().match().over());
    assertEquals(0, sim.view().match().winner(), "the four won together");
  }

  @Test
  @Krav("FX_R09.01.04")
  void aPlayerLandedWithAnEmptyTankInTheWavesComesBackAtItsStartWithItsLives() {
    // The player burns its tank in a short hop and settles back on the floor, far from the one
    // enemy left, which never comes near. With no time limit nothing would end the match: the
    // player could neither lift off nor be reached (level review W6, H1). After the delay of a
    // destroyed ship it comes back at its start point, fuelled, with its life kept.
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .box("golv", 0, 0, 4000, 100)
            .uniformGravity(0, -50)
            .fuel(LevelDef.FUEL_PLENTY)
            .spawn(1000, 107, 90)
            .modes("waves")
            .enemy(enemy("e", 3000, 3800, "g"))
            .wave(0.5, "g")
            .build();
    MatchSetup plain = match(level, TestWorlds.modern(), MatchSetup.WAVES, 1);
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning().with("fuel.engineRate", 1000),
                plain.rules(),
                plain.weapons(),
                plain.pilots(),
                plain.seed(),
                plain.mode(),
                plain.ships()));
    run(sim, 13, Map.of(0, TestWorlds.thrust()));
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 240 && !sim.view().ship(0).landed(); t++) {
      events.addAll(run(sim, 1, Map.of()));
    }
    assertTrue(sim.view().ship(0).landed(), "back on the floor");
    assertEquals(0, sim.view().status(0).fuel(), "with an empty tank");
    double full = TestWorlds.fighter().fuel();
    events.addAll(run(sim, 120 * 2 + 2, Map.of()));
    SimEvent.Respawned back =
        events.stream()
            .filter(e -> e instanceof SimEvent.Respawned r && r.slot() == 0)
            .map(SimEvent.Respawned.class::cast)
            .findFirst()
            .orElseThrow(() -> new AssertionError("never came back"));
    assertEquals(0, back.spawn(), "at its own start point");
    assertTrue(events.stream().noneMatch(SimEvent.Destroyed.class::isInstance), "not destroyed");
    assertEquals(1, sim.view().status(0).lives(), "its life kept");
    assertTrue(sim.view().status(0).fuel() > 0.5 * full, "fuelled: " + sim.view().status(0).fuel());
    assertFalse(sim.view().match().over(), "the match goes on");
  }

  @Test
  @Krav("FX_R09.01.04")
  void thePlayersLoseWhenNoneOfThemIsLeft() {
    Simulation sim =
        Simulations.create(match(twoWaves(4200, 1200), TestWorlds.modern(), MatchSetup.WAVES, 1));
    run(sim, 120 * 10, Map.of());
    assertTrue(sim.view().match().over());
    assertEquals(-1, sim.view().match().winner(), "the computer's attacks won");
    assertEquals(0, sim.view().waves().beaten());
  }

  @Test
  @Krav({"FX_R09.01.04", "FX_R09.03"})
  void thePlayersWinWhenTheyAreStillInTheMatchWhenTheTimeIsUp() {
    RuleSet m = TestWorlds.modern();
    RuleSet limited =
        new RuleSet(
            m.formatVersion(),
            "short",
            "Short",
            List.of(),
            m.lives(),
            2,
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
    Simulation sim = Simulations.create(match(twoWaves(500, 500), limited, MatchSetup.WAVES, 1));
    run(sim, 120 * 10, Map.of());
    assertTrue(sim.view().match().over());
    assertEquals(0, sim.view().match().winner());
    assertEquals(240, sim.view().tick(), "over when the time was up");
  }

  @Test
  @Krav({"FX_R09.01.04", "FX_R04.19"})
  void whatLiesWhereAShipOfAWaveComesInIsPushedAsideIntoRoomNeverIntoAWall() {
    // A stone of radius 20 lies 4 e from where a drone comes in, beside a wall's face at x 1000.
    // Pushed straight away from the drone's place it would end with its middle on the face (flight
    // lab W6, H1).
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .box("vägg", 1000, 1000, 1100, 3000)
            .free("sten", 979, 2000, 0, 0, 20)
            .spawn(3000, 2000, 90)
            .modes("waves")
            .enemy(enemy("e", 975, 2000, "g"))
            .wave(1.0, "g")
            .build();
    Simulation sim = Simulations.create(match(level, TestWorlds.modern(), MatchSetup.WAVES, 1));
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120 * 3; t++) {
      events.addAll(run(sim, 1, Map.of()));
      double x = sim.view().freeBody(0).x();
      assertTrue(x <= 1000 - 20 + 1e-6, "the stone touches the wall at x " + x);
    }
    assertTrue(events.stream().anyMatch(SimEvent.WaveBegan.class::isInstance), "the wave came");
    double dx = sim.view().freeBody(0).x() - 975;
    double dy = sim.view().freeBody(0).y() - 2000;
    assertTrue(StrictMath.hypot(dx, dy) >= 4 + 20, "pushed clear of the drone");
  }

  @Test
  void aComputerShipPlacedWhereGravityBeatsItsEngineIsAProblem() {
    // A gravity point pulls hard round the place of a drone (250 e/s² of engine), far from the
    // players' start points; it could never lift off there (requirements review W6 round 2, N3).
    java.util.function.DoubleFunction<List<String>> problems =
        strength ->
            Simulations.check(
                match(
                    TestWorlds.level(4000, 4000)
                        .spawn(500, 500, 0)
                        .spawn(3500, 500, 0)
                        .point("brunn", 2000, 2000, 100, strength, 400)
                        .enemy(enemy("vakt", 2000, 2050, ""))
                        .build(),
                    TestWorlds.modern(),
                    MatchSetup.DUEL,
                    2));
    List<String> strong = problems.apply(1000);
    assertTrue(
        strong.stream()
            .anyMatch(
                p ->
                    p.startsWith("enemies[vakt]: gravity here is")
                        && p.contains("stronger than the engine of the class 'enemy-drone'")),
        strong.toString());
    List<String> weak = problems.apply(1);
    assertTrue(weak.stream().noneMatch(p -> p.contains("gravity here")), "a weak pull: " + weak);
  }

  @Test
  @Krav("FX_R19.05")
  void aComputerShipsPlaceNeedsRoomForAShipItPushesAsideWhenItComesIn() {
    // A drone (4 e) among Fighters (6 e) pushes a Fighter on its place 11 e aside, so it needs 17 e
    // to a wall, as a race's gate does for its racers (flight lab W6, H1).
    java.util.function.BiFunction<Double, EnemyDef, List<String>> problems =
        (x, other) -> {
          TestWorlds.Builder level =
              TestWorlds.level(4000, 4000)
                  .box("vägg", 1000, 1000, 1100, 3000)
                  .spawn(3000, 2000, 90)
                  .modes("waves")
                  .enemy(enemy("e", x, 2000, "g"))
                  .wave(1.0, "g");
          if (other != null) {
            level.enemy(other);
          }
          MatchSetup setup = match(level.build(), TestWorlds.modern(), MatchSetup.WAVES, 1);
          ShipDef big = TestWorlds.shipClass("enemy-big", 10, 10, 2200, 300);
          return Simulations.check(
              new MatchSetup(
                  setup.level(),
                  setup.tuning(),
                  setup.rules(),
                  setup.weapons(),
                  setup.pilots(),
                  setup.seed(),
                  setup.mode(),
                  List.of(DRONE, big)));
        };
    assertEquals(
        List.of("enemies[e] (room for a ship pushed aside): inside or touching a wall"),
        problems.apply(985.0, null));
    assertEquals(List.of(), problems.apply(983.0, null));
    // A larger class among the computer's ships may stand there too: 4 + 2 × 10 + 1 e.
    EnemyDef big = new EnemyDef("b", "enemy-big", 3000, 3000, 0, 1, EnemyDef.HUNT, "", "", "", "g");
    assertEquals(
        List.of("enemies[e] (room for a ship pushed aside): inside or touching a wall"),
        problems.apply(983.0, big));
    assertEquals(List.of(), problems.apply(975.0, big));
  }

  @Test
  @Krav("FX_R04.19")
  void aComputerShipsPlaceInTheWallRoundTheFieldOrInAPadIsAProblem() {
    // The game puts a wall round a field whose edge is a wall, and a slab 20 e deep under each pad;
    // a bomber placed in either started inside a wall, and the check did not see them (flight lab
    // W6, round 2, B4).
    ShipDef bomber = TestWorlds.shipClass("enemy-bomber", 9, 10, 2200, 300);
    java.util.function.BiFunction<Double, Double, List<String>> problems =
        (x, y) -> {
          LevelDef level =
              TestWorlds.level(4000, 4000)
                  .pad("plattan", 2000, 1000, 200, -1, PadDef.FUEL)
                  .spawn(3000, 3000, 90)
                  .modes("waves")
                  .enemy(
                      new EnemyDef(
                          "b", "enemy-bomber", x, y, 90, 1, EnemyDef.HUNT, "", "", "", "g"))
                  .wave(1.0, "g")
                  .build();
          MatchSetup setup = match(level, TestWorlds.modern(), MatchSetup.WAVES, 1);
          return Simulations.check(
              new MatchSetup(
                  level,
                  setup.tuning(),
                  setup.rules(),
                  setup.weapons(),
                  setup.pilots(),
                  0L,
                  MatchSetup.WAVES,
                  List.of(bomber)));
        };
    String inside = "enemies[b]: inside or touching a wall";
    String room = "enemies[b] (room for a ship pushed aside): inside or touching a wall";
    // 4 e into the wall round the field, and clear of it but without room for a ship pushed aside:
    // 9 + 2 × 9 + 1 e.
    assertEquals(List.of(inside), problems.apply(5.0, 2000.0));
    assertEquals(List.of(room), problems.apply(20.0, 2000.0));
    assertEquals(List.of(), problems.apply(28.0, 2000.0));
    // 4 e into the pad, with its middle 10 e down in the slab, and above it without room.
    assertEquals(List.of(inside), problems.apply(2000.0, 1005.0));
    assertEquals(List.of(inside), problems.apply(2000.0, 990.0));
    assertEquals(List.of(room), problems.apply(2000.0, 1020.0));
    assertEquals(List.of(), problems.apply(2000.0, 1028.0));
  }

  @Test
  void aShipOnAComputerShipsPlaceAsNearAWallAsTheCheckAllowsIsPushedStraightAway() {
    // The check's room round a place and the push's gap are one rule: on a level the check passes,
    // what is pushed aside goes straight away (architecture review W6, round 2, N3).
    java.util.function.DoubleFunction<LevelDef> levelAt =
        x ->
            TestWorlds.level(4000, 4000)
                .box("vägg", 1000, 1000, 1100, 3000)
                .spawn(x + 1, 2000, 90)
                .modes("waves")
                .enemy(enemy("e", x, 2000, "g"))
                .wave(1.0, "g")
                .build();
    double nearest = 900;
    for (double x = 900; x < 1000; x += 0.25) {
      if (Simulations.check(match(levelAt.apply(x), TestWorlds.modern(), MatchSetup.WAVES, 1))
          .isEmpty()) {
        nearest = x;
      }
    }
    // The drone (4 e) pushes a Fighter (6 e) 4 + 6 + 1 e from its place, which must then not touch
    // the wall's face at x 1000.
    assertEquals(983, nearest, "the nearest place the check allows");
    Simulation sim =
        Simulations.create(match(levelAt.apply(nearest), TestWorlds.modern(), MatchSetup.WAVES, 1));
    for (int t = 0; t < 120 * 2; t++) {
      if (run(sim, 1, Map.of()).stream().anyMatch(SimEvent.WaveBegan.class::isInstance)) {
        assertEquals(nearest + 11, sim.view().ship(0).x(), 1e-9, "pushed straight away in x");
        assertEquals(2000, sim.view().ship(0).y(), 1e-9, "and not to a side");
        return;
      }
    }
    throw new AssertionError("the wave never came");
  }

  /** The minelayer's weapon as it ships, with a time to lie and an anchor of the test's own. */
  private static WeaponDef mines(double life, boolean anchored, int maxLive, double rate) {
    return new WeaponDef(
        FormatVersion.WEAPON,
        "mine",
        40,
        rate,
        2,
        5,
        0,
        0,
        life,
        1,
        0,
        1,
        maxLive,
        1200,
        200,
        0.03,
        new net.force2dev.fysix2.format.api.LaidMineDef(40, anchored, 1));
  }

  private static ShipDef minelayer() {
    Map<String, Double> equipment = new LinkedHashMap<>();
    Map<String, Integer> magazines = new LinkedHashMap<>();
    magazines.put("mine", 8);
    return new ShipDef(
        FormatVersion.SHIP,
        "enemy-minelayer",
        DRONE.shape(),
        8,
        16,
        6000,
        200,
        120,
        40,
        3,
        10,
        100,
        20,
        100,
        0.01,
        List.of("mine"),
        equipment,
        magazines);
  }

  /** The minelayer at (1000, 2000) facing right; a ship of its team and one of another nearby. */
  private static Simulation mineField(
      WeaponDef weapon, double friendY, double foeY, Point gravity) {
    TestWorlds.Builder level =
        TestWorlds.level(4000, 4000)
            .spawn(1000, 2000, 0)
            .spawn(986, friendY, 0)
            .spawn(986, foeY, 0)
            .uniformGravity(gravity.x(), gravity.y());
    List<Pilot> pilots =
        List.of(
            new Pilot(minelayer(), 0, 1),
            new Pilot(TestWorlds.fighter(), 0, 1),
            new Pilot(TestWorlds.fighter(), 1, 1));
    return Simulations.create(
        new MatchSetup(
            level.build(),
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon(), weapon),
            pilots,
            0L));
  }

  private static final PlayerInput LAY =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);

  /** The minelayer at a place facing right, and a ship of another team at another. */
  private static Simulation layerAndFoe(
      WeaponDef weapon, double layerX, double foeX, double foeY, Point gravity) {
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .spawn(layerX, 2000, 0)
            .spawn(foeX, foeY, 0)
            .uniformGravity(gravity.x(), gravity.y())
            .build();
    return Simulations.create(
        new MatchSetup(
            level,
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon(), weapon),
            List.of(new Pilot(minelayer(), 0, 1), new Pilot(TestWorlds.fighter(), 1, 1)),
            0L));
  }

  @Test
  @Krav("FX_R06.04.06")
  void aShipMovingBackwardLaysItsAnchoredMineBehindItsMotionAndDoesNotRunIntoIt() {
    // A pull to the left carries the minelayer backward, its nose to the right. Laid behind its
    // nose, the mine would lie in its way: it ran into it (flight lab W6, B1).
    Simulation sim = layerAndFoe(mines(45, true, 6, 1), 2000, 3000, 3500, new Point(-100, 0));
    run(sim, 180, Map.of());
    double x = sim.view().ship(0).x();
    double vx = sim.view().ship(0).velocityX();
    assertTrue(vx < -140, "falling backward: " + vx);
    run(sim, 1, Map.of(0, LAY));
    assertEquals(1, sim.view().freeBodyCount(), "laid");
    var mine = sim.view().freeBody(0);
    assertTrue(mine.x() > sim.view().ship(0).x(), "behind its motion: " + mine.x() + " at " + x);
    assertEquals(2000, mine.y(), 1e-6);
    List<SimEvent> after = run(sim, 240, Map.of());
    assertTrue(
        after.stream().noneMatch(SimEvent.ObjectDestroyed.class::isInstance), after.toString());
    assertTrue(
        after.stream().noneMatch(e -> e instanceof SimEvent.Damaged d && d.slot() == 0),
        after.toString());
    assertEquals(1, sim.view().freeBodyCount(), "the mine still lies");
  }

  @Test
  @Krav({"FX_R06.04.06", "FX_R04.18"})
  void anAnchoredMineIsNotLaidWhereAMovingBodyWouldPassThroughIt() {
    // A moon of radius 50 circles (2000, 2000) at 600 e. The minelayer, still, 660 e from the
    // centre and clear of the moon's way, lays its mine 14 e behind its nose: facing out, that is
    // 646 e from the centre, where the moon would pass through it, as nothing moves an anchored
    // mine (flight lab W6, B3); facing in, 674 e, clear of the moon.
    for (double heading : new double[] {180, 0}) {
      LevelDef level =
          TestWorlds.level(4000, 4000)
              .orbiting("måne", 50, 10, 100, 2000, 2000, 600, 20, 0)
              .spawn(2000 - 660, 2000, heading)
              .spawn(3500, 3500, 0)
              .build();
      Simulation sim =
          Simulations.create(
              new MatchSetup(
                  level,
                  TestWorlds.tuning(),
                  TestWorlds.modern(),
                  List.of(TestWorlds.cannon(), mines(45, true, 6, 1)),
                  List.of(new Pilot(minelayer(), 0, 1), new Pilot(TestWorlds.fighter(), 1, 1)),
                  0L));
      run(sim, 1, Map.of(0, LAY));
      if (heading == 180) {
        assertEquals(0, sim.view().freeBodyCount(), "not laid in the moon's way");
        assertEquals(List.of(8), sim.view().status(0).rounds(), "and it took nothing");
      } else {
        assertEquals(1, sim.view().freeBodyCount(), "laid clear of the moon's way");
        assertEquals(2000 - 674, sim.view().freeBody(0).x(), 1e-9);
      }
    }
  }

  @Test
  @Krav("FX_R06.04.06")
  void aMineNotYetArmedTakesNoHarmFromWhatRunsIntoItAndGoesOffOnceArmed() {
    // The minelayer at rest lays its mine 14 e behind it; a ship of another team flies into the
    // mine at about 130 e/s before it is armed. It bounces off; the mine lies on, and goes off for
    // the ship's nearness once armed.
    Simulation sim = layerAndFoe(mines(45, true, 6, 1), 1000, 930, 2000, new Point(0, 0));
    run(sim, 1, Map.of(0, LAY));
    assertEquals(986, sim.view().freeBody(0).x(), 1e-9);
    List<SimEvent> unarmed = run(sim, 118, Map.of(1, TestWorlds.thrust()));
    assertTrue(
        unarmed.stream()
            .anyMatch(
                e ->
                    e instanceof SimEvent.Collided c
                        && c.moverIndex() == 1
                        && c.surface() == SimEvent.Surface.OBJECT
                        && c.impactSpeed() > 100),
        "ran into it: " + unarmed);
    assertTrue(
        unarmed.stream().noneMatch(SimEvent.ObjectDestroyed.class::isInstance),
        "not set off before it is armed: " + unarmed);
    List<SimEvent> armed = run(sim, 4, Map.of());
    assertTrue(armed.stream().anyMatch(SimEvent.ObjectDestroyed.class::isInstance), "armed");
  }

  @Test
  @Krav("FX_R06.04.06")
  void aShipLaysAMineBehindItThatArmsAndGoesOffForAnotherTeamOnly() {
    Simulation sim = mineField(mines(45, true, 6, 1), 2030, 1965, new Point(0, 0));
    List<SimEvent> events = run(sim, 1, Map.of(0, LAY));
    assertTrue(
        events.stream().anyMatch(e -> e instanceof SimEvent.Fired f && f.weaponId().equals("mine")),
        events.toString());
    assertEquals(1, sim.view().freeBodyCount());
    var mine = sim.view().freeBody(0);
    assertEquals(net.force2dev.fysix2.sim.api.FreeBodyState.Kind.MINE, mine.kind());
    assertEquals(1000 - (8 + 5 + 1), mine.x(), 1e-9, "just behind the ship");
    assertEquals(2000, mine.y(), 1e-9);
    assertTrue(mine.anchored());
    assertEquals(0, mine.team(), "the layer's team passes");
    assertEquals(40, mine.trigger());
    assertEquals(List.of(7), sim.view().status(0).rounds(), "a round of the magazine laid");
    // The foe sits 35 e from it, within the trigger, but it is not armed for a second.
    List<SimEvent> waiting = run(sim, 118, Map.of());
    assertTrue(
        waiting.stream().noneMatch(SimEvent.ObjectDestroyed.class::isInstance), "not yet armed");
    List<SimEvent> armed = run(sim, 4, Map.of());
    SimEvent.ObjectDestroyed blast =
        armed.stream()
            .filter(SimEvent.ObjectDestroyed.class::isInstance)
            .map(SimEvent.ObjectDestroyed.class::cast)
            .findFirst()
            .orElseThrow(() -> new AssertionError("the armed mine went off: " + armed));
    assertEquals(0, blast.by(), "booked on the ship that laid it");
    assertTrue(armed.stream().anyMatch(SimEvent.Exploded.class::isInstance));
  }

  @Test
  @Krav("FX_R06.04.06")
  void aShipOfTheLayersTeamPassesAndALaidMineIsGoneWhenItsTimeIsOver() {
    // The foe far away; the friend 30 e from the mine for its whole life of two seconds.
    Simulation sim = mineField(mines(2, true, 6, 1), 2030, 3500, new Point(0, 0));
    run(sim, 1, Map.of(0, LAY));
    assertEquals(1, sim.view().freeBodyCount());
    List<SimEvent> events = run(sim, 238, Map.of());
    assertEquals(1, sim.view().freeBodyCount(), "still lying, its own team beside it");
    events.addAll(run(sim, 2, Map.of()));
    assertEquals(0, sim.view().freeBodyCount(), "gone after two seconds");
    assertTrue(events.stream().noneMatch(SimEvent.Exploded.class::isInstance), "without a blast");
  }

  @Test
  @Krav("FX_R06.04.06")
  void aMineThatIsNotAnchoredLeavesBackwardAndFallsAndNoMoreLieThanTheWeaponAllows() {
    Simulation sim = mineField(mines(45, false, 2, 10), 3800, 3500, new Point(0, -50));
    run(sim, 1, Map.of(0, LAY));
    var mine = sim.view().freeBody(0);
    assertFalse(mine.anchored());
    assertTrue(mine.velocityX() < -39, "backward at the muzzle speed: " + mine.velocityX());
    run(sim, 120, Map.of());
    assertTrue(sim.view().freeBody(0).y() < 1990, "fell: " + sim.view().freeBody(0).y());
    // Flying up and laying all the while: never more than two of its mines lie at once.
    PlayerInput climbAndLay =
        new PlayerInput(0f, 1f, PlayerInput.BUTTON_FIRE, (float) (StrictMath.PI / 2));
    int most = 0;
    int laid = 0;
    for (int t = 0; t < 240; t++) {
      List<SimEvent> events = run(sim, 1, Map.of(0, climbAndLay));
      laid += (int) events.stream().filter(SimEvent.Fired.class::isInstance).count();
      most = StrictMath.max(most, sim.view().freeBodyCount());
    }
    assertEquals(2, most, "at most the weapon's two");
    assertTrue(laid >= 1, "a mine laid in these steps: " + laid);
  }
}
