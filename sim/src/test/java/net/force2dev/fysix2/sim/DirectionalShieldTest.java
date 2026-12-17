package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A shield in directions: under rules that say so, four parts, to the front, the left, the back and
 * the right, each taking what hits its side and knocked out on its own (FX_R06.11, docs/adr/0114).
 */
class DirectionalShieldTest {

  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);
  private static final PlayerInput IDLE = PlayerInput.NONE;

  /** The laser's fire rate, one shot each two seconds, in steps. */
  private static final int RELOAD = 240;

  /** The fighter (hull 100, shield 50, energy 100) with the laser. */
  private static ShipDef fighter() {
    ShipDef f = TestWorlds.fighter();
    return f.withWeapons(List.of("laser"), f.magazines());
  }

  /** Modern, with every ship's shield in four parts. */
  static RuleSet inParts() {
    RuleSet m = TestWorlds.modern();
    return new RuleSet(
        m.formatVersion(),
        "riktad-skold",
        "Riktad sköld",
        List.of(),
        m.lives(),
        m.timeLimit(),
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
        m.friendlyFire(),
        null,
        false,
        true);
  }

  /**
   * A shooter pointing along x, and 300 e ahead of it a target whose shield is in directions,
   * pointing as given: 180 turns its front to the shooter.
   */
  private static Simulation target(double heading) {
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(10_300, 50_000, heading)
            .build();
    return Simulations.create(
        new MatchSetup(
            level,
            TestWorlds.tuning(),
            inParts(),
            List.of(TestWorlds.cannon(), TestWorlds.laser()),
            List.of(new Pilot(fighter(), 0, 3), new Pilot(fighter(), 1, 3)),
            0L));
  }

  private static void shoot(Simulation sim) {
    TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE));
    TestWorlds.runAll(sim, RELOAD - 1, List.of(IDLE, IDLE));
  }

  @Test
  @Krav("FX_R06.11")
  void eachPartOfTheShieldTakesWhatHitsItsSideAndTheOthersKeepTheirs() {
    // Front, left, back, right: the side the target turns to the shooter.
    double[] headings = {180, 90, 0, -90};
    for (int part = 0; part < 4; part++) {
      Simulation sim = target(headings[part]);
      ShipStatus whole = sim.view().status(1);
      assertEquals(List.of(50.0, 50.0, 50.0, 50.0), whole.sectors(), "full to begin with");
      assertEquals(200, whole.shield(), "the shield is the sum of its parts");
      TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE));
      ShipStatus hit = sim.view().status(1);
      for (int s = 0; s < 4; s++) {
        assertEquals(
            s == part ? 10.0 : 50.0, hit.sectors().get(s), 1e-9, "part " + part + ", side " + s);
      }
      assertEquals(160, hit.shield(), 1e-9);
      assertEquals(100, hit.hull(), "the hull is untouched");
    }
  }

  @Test
  @Krav("FX_R06.11")
  void aPartKnockedOutLetsItsSidesHitsThroughWhileTheOtherPartsStillHold() {
    Simulation front = target(180);
    shoot(front);
    shoot(front);
    ShipStatus out = front.view().status(1);
    assertEquals(0, out.sectors().get(0), 1e-9, "the front is knocked out");
    assertEquals(70, out.hull(), 1e-9, "and the hit went 30 into the hull");
    assertEquals(List.of(50.0, 50.0, 50.0), out.sectors().subList(1, 4), "the others hold");
    // A third shot at the open front goes whole into the hull; no other part covers it.
    shoot(front);
    ShipStatus open = front.view().status(1);
    assertEquals(30, open.hull(), 1e-9, "all 40 into the hull");
    assertEquals(List.of(0.0, 50.0, 50.0, 50.0), open.sectors(), "the others still hold theirs");

    // Knocked out at the front, the ship turns its back to the shooter: the back takes the hit.
    Simulation turned = target(180);
    shoot(turned);
    shoot(turned);
    double hull = turned.view().status(1).hull();
    // The shooter fires before the shield can recharge; the target turns half round meanwhile.
    TestWorlds.runAll(turned, 120, List.of(IDLE, new PlayerInput(0f, 0f, 0, 0f)));
    assertEquals(0, turned.view().ship(1).heading(), 0.05, "its back to the shooter");
    TestWorlds.runAll(turned, 1, List.of(FIRE, IDLE));
    ShipStatus back = turned.view().status(1);
    assertEquals(hull, back.hull(), 1e-9, "the back took it all");
    assertEquals(10, back.sectors().get(2), 1e-9, "the back: " + back.sectors());
  }

  @Test
  void damageFromNoSideIsSharedByTheFourParts() {
    // A zone that hurts ten a second, around a ship whose shield is in directions.
    Point none = new Point(0, 0);
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 10_000, 0)
            .zone("syra", 9_000, 9_000, 11_000, 11_000, none, 0, none, 10, false)
            .build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                inParts(),
                List.of(TestWorlds.cannon(), TestWorlds.laser()),
                List.of(new Pilot(fighter(), 0, 3)),
                0L));
    TestWorlds.run(sim, 120, IDLE);
    ShipStatus status = sim.view().status(0);
    for (int s = 0; s < 4; s++) {
      assertEquals(47.5, status.sectors().get(s), 1e-6, "part " + s + ": " + status.sectors());
    }
    assertEquals(100, status.hull(), 1e-9, "the hull is untouched");
  }

  @Test
  void aFullShieldInDirectionsPulsesAsHardAsTheClassesShieldAndEmptiesEveryPart() {
    ShipDef pulsing = JumpAndPulseTest.equipped();
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(90_000, 90_000, 180)
            .build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                inParts(),
                List.of(TestWorlds.cannon()),
                List.of(
                    new Pilot(pulsing, 0, 3, Ability.SHIELD_PULSE),
                    new Pilot(TestWorlds.fighter(), 1, 3)),
                0L));
    List<SimEvent> events =
        TestWorlds.runAll(
            sim, 1, List.of(new PlayerInput(0f, 0f, PlayerInput.BUTTON_ABILITY, Float.NaN), IDLE));
    SimEvent.ShieldPulsed pulse =
        events.stream()
            .filter(SimEvent.ShieldPulsed.class::isInstance)
            .map(SimEvent.ShieldPulsed.class::cast)
            .findFirst()
            .orElseThrow();
    assertEquals(50 * 15, pulse.impulse(), 1e-9, "the class's shield, not the sum of its parts");
    assertEquals(List.of(0.0, 0.0, 0.0, 0.0), sim.view().status(0).sectors(), "every part empty");
  }

  @Test
  @Krav("FX_R06.11")
  void aWallIsTakenByThePartThatStruckItNotByThePartAheadOfTheFlight() {
    // Nose 60 degrees from the wall's normal: the ship flies at the wall nose first, but the wall
    // lies on its right. About 100 e/s toward the wall, 20 over the threshold: 10 of damage.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .wall("wall", 11_000, 9_000, 11_100, 9_000, 11_100, 14_000, 11_000, 14_000)
            .spawn(10_000, 10_000, 60)
            .build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                inParts(),
                List.of(TestWorlds.cannon(), TestWorlds.laser()),
                List.of(new Pilot(fighter(), 0, 3)),
                0L));
    List<SimEvent> events = new ArrayList<>(TestWorlds.run(sim, 120, TestWorlds.thrust()));
    for (int t = 0;
        t < 120 * 20 && events.stream().noneMatch(SimEvent.Damaged.class::isInstance);
        t++) {
      events.addAll(TestWorlds.run(sim, 1, IDLE));
    }
    SimEvent.Damaged hurt =
        events.stream()
            .filter(SimEvent.Damaged.class::isInstance)
            .map(SimEvent.Damaged.class::cast)
            .findFirst()
            .orElseThrow();
    assertEquals(SimEvent.DamageCause.WALL, hurt.cause());
    List<Double> parts = sim.view().status(0).sectors();
    assertEquals(50 - hurt.shieldLoss(), parts.get(3), 1e-9, "the right took it: " + parts);
    assertTrue(hurt.shieldLoss() > 5, "a real blow: " + hurt.shieldLoss());
    assertEquals(List.of(50.0, 50.0, 50.0), parts.subList(0, 3), "the others hold");
  }

  @Test
  void aShipDestroyedThroughOnePartKeepsNoShieldInTheOthers() {
    Simulation sim = target(180);
    for (int shot = 0; shot < 20 && !sim.view().status(1).destroyed(); shot++) {
      TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE));
      if (!sim.view().status(1).destroyed()) {
        TestWorlds.runAll(sim, RELOAD - 1, List.of(IDLE, IDLE));
      }
    }
    ShipStatus gone = sim.view().status(1);
    assertTrue(gone.destroyed(), "shot down through its front");
    assertEquals(0, gone.shield(), 1e-9);
    assertEquals(List.of(0.0, 0.0, 0.0, 0.0), gone.sectors());
    // It comes back with every part full.
    for (int t = 0; t < 120 * 10 && sim.view().status(1).destroyed(); t++) {
      TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE));
    }
    ShipStatus back = sim.view().status(1);
    assertTrue(!back.destroyed(), "back again");
    assertEquals(List.of(50.0, 50.0, 50.0, 50.0), back.sectors());
    assertEquals(200, back.shield(), 1e-9);
  }

  @Test
  @Krav("FX_R06.11")
  void aCannonShotIsTakenByThePartOnTheSideItStrikes() {
    // The target turns its left to the shooter, which fires a cannon shot.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(10_300, 50_000, 90)
            .build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                inParts(),
                List.of(TestWorlds.cannon(), TestWorlds.laser()),
                List.of(new Pilot(TestWorlds.fighter(), 0, 3), new Pilot(fighter(), 1, 3)),
                0L));
    List<SimEvent> events = new ArrayList<>(TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE)));
    for (int t = 0; t < 240 && events.stream().noneMatch(SimEvent.Damaged.class::isInstance); t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE)));
    }
    SimEvent.Damaged hit =
        events.stream()
            .filter(SimEvent.Damaged.class::isInstance)
            .map(SimEvent.Damaged.class::cast)
            .findFirst()
            .orElseThrow();
    assertEquals(SimEvent.DamageCause.SHOT, hit.cause());
    List<Double> parts = sim.view().status(1).sectors();
    assertEquals(50 - hit.shieldLoss(), parts.get(1), 1e-9, "the left took it: " + parts);
    assertTrue(hit.shieldLoss() > 0);
    assertEquals(50, parts.get(0), 1e-9);
    assertEquals(50, parts.get(2), 1e-9);
    assertEquals(50, parts.get(3), 1e-9);
  }

  @Test
  @Krav("FX_R06.11")
  void aBlastStrikesThePartThatFacesIt() {
    // A fighter pulses its shield 30 e behind a ship whose shield is in directions.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(10_030, 50_000, 0)
            .build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                inParts(),
                List.of(TestWorlds.cannon(), TestWorlds.laser()),
                List.of(
                    new Pilot(JumpAndPulseTest.equipped(), 0, 3, Ability.SHIELD_PULSE),
                    new Pilot(fighter(), 1, 3)),
                0L));
    List<SimEvent> events =
        TestWorlds.runAll(
            sim, 1, List.of(new PlayerInput(0f, 0f, PlayerInput.BUTTON_ABILITY, Float.NaN), IDLE));
    events = new ArrayList<>(events);
    events.addAll(TestWorlds.runAll(sim, 30, List.of(IDLE, IDLE)));
    assertTrue(
        events.stream()
            .anyMatch(
                e ->
                    e instanceof SimEvent.Damaged d
                        && d.slot() == 1
                        && d.cause() == SimEvent.DamageCause.WAVE),
        "the wave hurt it");
    List<Double> parts = sim.view().status(1).sectors();
    assertTrue(parts.get(2) < 50, "the back took it: " + parts);
    assertEquals(List.of(50.0, 50.0), parts.subList(0, 2), "front and left hold: " + parts);
    assertEquals(50, parts.get(3), 1e-9, "the right holds: " + parts);
  }

  @Test
  @Krav("FX_R06.11")
  void aRammingIsTakenByThePartOfEachShipThatFacedTheOther() {
    // Slot 0 flies nose first into slot 1, which turns its left to it.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(10_300, 50_000, 90)
            .build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                inParts(),
                List.of(TestWorlds.cannon(), TestWorlds.laser()),
                List.of(new Pilot(fighter(), 0, 3), new Pilot(fighter(), 1, 3)),
                0L));
    List<SimEvent> events =
        new ArrayList<>(TestWorlds.runAll(sim, 120, List.of(TestWorlds.thrust(), IDLE)));
    for (int t = 0; t < 600 && events.stream().noneMatch(SimEvent.Damaged.class::isInstance); t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE)));
    }
    assertTrue(
        events.stream()
            .anyMatch(
                e -> e instanceof SimEvent.Damaged d && d.cause() == SimEvent.DamageCause.SHIP),
        "they rammed hard enough to hurt");
    List<Double> rammer = sim.view().status(0).sectors();
    List<Double> rammed = sim.view().status(1).sectors();
    assertTrue(rammer.get(0) < 50, "the rammer's front: " + rammer);
    assertEquals(List.of(50.0, 50.0, 50.0), rammer.subList(1, 4), "its other parts: " + rammer);
    assertTrue(rammed.get(1) < 50, "the rammed one's left: " + rammed);
    assertEquals(50, rammed.get(0), 1e-9, "its front: " + rammed);
    assertEquals(List.of(50.0, 50.0), rammed.subList(2, 4), "its back and right: " + rammed);
  }

  @Test
  @Krav("FX_R06.11")
  void theComputersShipsHaveTheirShieldInPartsUnderTheRulesToo() {
    ShipDef drone = TestWorlds.shipClass("enemy-drone", 4, 4, 1000, 400);
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .spawn(500, 500, 0)
            .spawn(3500, 500, 0)
            .enemy(
                new EnemyDef(
                    "vakt", "enemy-drone", 2000, 2000, 90, 1, EnemyDef.HUNT, "", "", "", ""))
            .build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                inParts(),
                List.of(TestWorlds.cannon(), TestWorlds.laser()),
                List.of(new Pilot(fighter(), 0, 1), new Pilot(fighter(), 1, 1)),
                0L,
                MatchSetup.DUEL,
                List.of(drone)));
    assertEquals(3, sim.view().shipCount());
    assertEquals(List.of(50.0, 50.0, 50.0, 50.0), sim.view().status(2).sectors(), "the drone");
    assertEquals(200, sim.view().status(2).shield(), 1e-9);
  }

  @Test
  void aKnockedOutPartComesBackFirstOnceTheShieldRecharges() {
    Simulation sim = target(180);
    shoot(sim);
    shoot(sim);
    assertEquals(0, sim.view().status(1).sectors().get(0), 1e-9);
    TestWorlds.runAll(sim, 120 * 4, List.of(IDLE, IDLE));
    List<Double> parts = sim.view().status(1).sectors();
    assertTrue(parts.get(0) > 0, "the front comes back: " + parts);
    assertEquals(List.of(50.0, 50.0, 50.0), parts.subList(1, 4), "the others were full");
    assertEquals(
        parts.stream().mapToDouble(Double::doubleValue).sum(), sim.view().status(1).shield(), 1e-9);
  }

  @Test
  void aShieldThatIsOneWholeHasNoPartsAndTakesAHitFromAnySide() {
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(10_300, 50_000, 0)
            .build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(TestWorlds.cannon(), TestWorlds.laser()),
                List.of(new Pilot(fighter(), 0, 3), new Pilot(fighter(), 1, 3)),
                0L));
    assertEquals(List.of(), sim.view().status(1).sectors());
    TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE));
    assertEquals(10, sim.view().status(1).shield(), 1e-9);
  }
}
