package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.ai.api.Bots;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Ability;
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
 * The duel bot with all its class carries (docs/adr/0080): each weapon and each piece of equipment
 * is used where it does something.
 */
class DuelBotKitTest {

  /** A duel on an empty field: slot 0 flies a class with its equipment, slot 1 a fighter. */
  private static Simulation duel(String ship, Ability ability, double ox, double oy, double turn) {
    LevelDef level =
        BotWorlds.level(
            List.of(new SpawnDef(5000, 5000, 0), new SpawnDef(5000 + ox, 5000 + oy, turn)),
            List.of(),
            List.of(),
            new Point(0, 0));
    ShipDef flies = ClassBalanceTest.ship(ship);
    return Simulations.create(
        new MatchSetup(
            level,
            BotWorlds.tuning(),
            BotWorlds.modern(),
            ClassBalanceTest.weapons(),
            List.of(
                new Pilot(flies, 0, 3, ability),
                new Pilot(ClassBalanceTest.ship("fighter"), 1, 3, Ability.NONE)),
            0L));
  }

  private static Bot bot(String ship) {
    return Bots.duel(
        BotWorlds.bots(), "hard", ClassBalanceTest.ship(ship), ClassBalanceTest.weapons(), 0);
  }

  /** Steps the duel with the bot in slot 0; slot 1 does what it is given. */
  private static List<SimEvent> run(Simulation sim, Bot bot, int steps, PlayerInput other) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < steps && !sim.view().match().over(); t++) {
      List<PlayerInput> inputs = List.of(bot.decide(sim.view(), 0), other);
      sim.step(new TickInput(sim.tick(), inputs, List.of()), events::add);
    }
    return events;
  }

  private static long fired(List<SimEvent> events, String weapon) {
    return events.stream()
        .filter(e -> e instanceof SimEvent.Fired f && f.slot() == 0 && f.weaponId().equals(weapon))
        .count();
  }

  @Test
  @Krav("FX_R06.04.02")
  void aScoutFiresItsSpreaderOnlyWithinTheFansShortReach() {
    WeaponDef spreader =
        ClassBalanceTest.weapons().stream()
            .filter(w -> w.id().equals("spreader"))
            .findFirst()
            .get();
    double reach = spreader.muzzleSpeed() * spreader.life();
    // Beyond the fan's reach but within the firing range of a gun: it closes in before firing.
    Simulation far = duel("scout", Ability.NONE, reach + 300, 0, 180);
    List<SimEvent> events = new ArrayList<>();
    Bot bot = bot("scout");
    double before = far.view().ship(0).x();
    for (int t = 0; t < 30; t++) {
      events.addAll(run(far, bot, 1, PlayerInput.NONE));
    }
    assertEquals(0, fired(events, "spreader"), "not beyond its reach");
    events.addAll(run(far, bot, 120 * 4, PlayerInput.NONE));
    assertTrue(far.view().ship(0).x() > before + 100, "it closed in");
    assertTrue(fired(events, "spreader") > 0, "and then fired");
    // Within the reach it fires at once.
    Simulation near = duel("scout", Ability.NONE, reach / 2, 0, 180);
    assertTrue(fired(run(near, bot("scout"), 30, PlayerInput.NONE), "spreader") > 0);
  }

  @Test
  @Krav("FX_R06.04.04")
  void aScoutFiresItsMissileAtATargetAheadWithinItsSight() {
    List<SimEvent> events =
        run(duel("scout", Ability.NONE, 600, 200, 180), bot("scout"), 60, PlayerInput.NONE);
    assertTrue(fired(events, "missile") > 0, "a missile at a target ahead");
    List<SimEvent> behind =
        run(duel("scout", Ability.NONE, -600, 0, 180), bot("scout"), 2, PlayerInput.NONE);
    assertEquals(0, fired(behind, "missile"), "not at one behind it");
  }

  @Test
  @Krav("FX_R06.04.05")
  void aDefenderFiresItsLaserOnlyWhenTheBeamWouldHit() {
    Simulation sim = duel("defender", Ability.NONE, 700, 300, 180);
    Bot bot = bot("defender");
    List<SimEvent> events = run(sim, bot, 120 * 3, PlayerInput.NONE);
    List<SimEvent.Beamed> beams =
        events.stream()
            .filter(SimEvent.Beamed.class::isInstance)
            .map(SimEvent.Beamed.class::cast)
            .toList();
    assertFalse(beams.isEmpty(), "it fired");
    for (SimEvent.Beamed beam : beams) {
      assertEquals(1, beam.hit(), "every beam hit: " + beam);
    }
  }

  @Test
  @Krav("FX_R06.04.03")
  void aBomberFiresItsRocketsAndLaysAMineWhereItsTargetFollowsIt() {
    List<SimEvent> ahead =
        run(duel("bomber", Ability.NONE, 500, 0, 180), bot("bomber"), 120, PlayerInput.NONE);
    assertTrue(fired(ahead, "rocket") > 0, "rockets at a target ahead");
    assertEquals(0, fired(ahead, "mine"), "no mine while the target is ahead");
    // The target 300 e behind, coming on: a mine is laid in its way.
    PlayerInput chase = new PlayerInput(0f, 1f, 0, 0f);
    List<SimEvent> followed =
        run(duel("bomber", Ability.NONE, -300, 0, 0), bot("bomber"), 6, chase);
    assertTrue(fired(followed, "mine") > 0, "a mine for the follower");
  }

  @Test
  @Krav("FX_R06.04.07")
  void aFighterFlyingWithAllItsKitDropsABombThatWouldMeetItsTarget() {
    List<SimEvent> events =
        run(duel("fighter", Ability.NONE, 250, 0, 180), bot("fighter"), 120 * 3, PlayerInput.NONE);
    assertTrue(fired(events, "bomb") > 0, "a bomb at a target in its path");
  }

  @Test
  @Krav("FX_R06.04.11")
  void aBotJumpsTowardAFarTargetItsNoseIsOn() {
    List<SimEvent> events =
        run(duel("fighter", Ability.JUMP, 2500, 0, 180), bot("fighter"), 30, PlayerInput.NONE);
    assertTrue(
        events.stream().anyMatch(e -> e instanceof SimEvent.Jumped j && j.slot() == 0),
        "it jumped toward the target");
  }

  @Test
  @Krav("FX_R06.04.12")
  void aBotSendsItsShieldPulseAtATargetCloseBy() {
    Simulation sim = duel("fighter", Ability.SHIELD_PULSE, 60, 40, 180);
    List<SimEvent> events = run(sim, bot("fighter"), 30, PlayerInput.NONE);
    assertTrue(
        events.stream().anyMatch(e -> e instanceof SimEvent.ShieldPulsed p && p.slot() == 0),
        "it pulsed");
    // Far off, it keeps its shield.
    List<SimEvent> far =
        run(
            duel("fighter", Ability.SHIELD_PULSE, 900, 0, 180),
            bot("fighter"),
            30,
            PlayerInput.NONE);
    assertFalse(far.stream().anyMatch(SimEvent.ShieldPulsed.class::isInstance));
  }

  @Test
  @Krav("FX_R06.04.09")
  void aBotLightsItsAfterburnerToCloseInOnAFarTarget() {
    Simulation sim = duel("fighter", Ability.AFTERBURNER, 3000, 0, 180);
    Bot bot = bot("fighter");
    boolean burned = false;
    for (int t = 0; t < 60 && !burned; t++) {
      run(sim, bot, 1, PlayerInput.NONE);
      burned = sim.view().status(0).afterburner();
    }
    assertTrue(burned, "it lit the afterburner");
  }

  @Test
  @Krav("FX_R06.04.10")
  void aBotBrakesWhileItKeepsOutOfACrashAtSpeed() {
    // Coasting at 400 e/s toward the field's right edge, the nose the other way: it brakes.
    LevelDef level =
        BotWorlds.level(
            List.of(new SpawnDef(18_500, 10_000, 0), new SpawnDef(1000, 1000, 0)),
            List.of(),
            List.of(),
            new Point(0, 0));
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                BotWorlds.tuning(),
                BotWorlds.modern(),
                ClassBalanceTest.weapons(),
                List.of(
                    new Pilot(ClassBalanceTest.ship("fighter"), 0, 3, Ability.BRAKE),
                    new Pilot(ClassBalanceTest.ship("fighter"), 1, 3, Ability.NONE)),
                0L));
    // Two seconds of full engine to the right first, nose to the right.
    for (int t = 0; t < 120 * 2; t++) {
      sim.step(
          new TickInput(
              sim.tick(), List.of(new PlayerInput(0f, 1f, 0, 0f), PlayerInput.NONE), List.of()),
          e -> {});
    }
    Bot bot = bot("fighter");
    boolean braked = false;
    for (int t = 0; t < 120 && !braked; t++) {
      run(sim, bot, 1, PlayerInput.NONE);
      braked = sim.view().status(0).braking();
    }
    assertTrue(braked, "it braked");
  }
}
