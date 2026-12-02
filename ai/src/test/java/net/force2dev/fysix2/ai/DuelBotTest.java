package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.WallDef;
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
 * The duel bot at each difficulty level: what the simple bot of wave W3 did, it still does at every
 * level (FX_R12.13, FX_R12.01, FX_R12.10), and it keeps itself out of bodies and walls (FX_R12.03).
 */
class DuelBotTest {

  /** Steps a match where slot 0 is the bot and every other slot keeps its hands off. */
  static List<SimEvent> run(Simulation sim, Bot bot, int steps, List<List<PlayerInput>> record) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < steps && !sim.view().match().over(); t++) {
      List<PlayerInput> inputs = new ArrayList<>();
      inputs.add(bot.decide(sim.view(), 0));
      for (int i = 1; i < sim.view().shipCount(); i++) {
        inputs.add(PlayerInput.NONE);
      }
      if (record != null) {
        record.add(inputs);
      }
      sim.step(new TickInput(sim.tick(), inputs, List.of()), events::add);
    }
    return events;
  }

  static LevelDef open(double targetX, double targetY) {
    return BotWorlds.level(
        List.of(new SpawnDef(5000, 5000, 0), new SpawnDef(targetX, targetY, 0)),
        List.of(),
        List.of(),
        new Point(0, 0));
  }

  @Test
  @Krav({"FX_R12.13", "FX_R12.01"})
  void aBotOfEveryLevelHuntsDownAShipThatDoesNothing() {
    for (String level : BotWorlds.LEVELS) {
      Simulation sim = Simulations.create(BotWorlds.match(open(6200, 5900), 3, 3));
      List<SimEvent> events = run(sim, BotWorlds.bot(level, 0), 120 * 90, null);
      assertTrue(sim.view().match().over(), level + ": the duel ended");
      assertEquals(0, sim.view().match().winner(), level);
      long kills =
          events.stream()
              .filter(e -> e instanceof SimEvent.Destroyed d && d.slot() == 1 && d.by() == 0)
              .count();
      assertEquals(3, kills, level);
    }
  }

  @Test
  @Krav("FX_R12.13")
  void aBotOfEveryLevelFiresAtOnceAtAShipInFlightCloseInFront() {
    // The telemetry analyst's B4 at W3: a ship in flight 200 e straight ahead. The bot only needs
    // to keep its nose where it is; backing away first leaves two bots circling each other unhurt.
    for (String level : BotWorlds.LEVELS) {
      Simulation sim = Simulations.create(BotWorlds.match(open(5200, 5000), 3, 3));
      List<SimEvent> events = run(sim, BotWorlds.bot(level, 0), 60, null);
      assertTrue(
          events.stream().anyMatch(e -> e instanceof SimEvent.Fired f && f.slot() == 0),
          level + ": the bot fired within half a second");
    }
  }

  @Test
  @Krav("FX_R12.01")
  void theBotActsOnlyThroughTheControlsAPlayerHas() {
    // What the bot did, fed to a fresh simulation as plain controls, gives exactly the same world.
    Simulation played = Simulations.create(BotWorlds.match(open(6200, 5900), 3, 3));
    List<List<PlayerInput>> record = new ArrayList<>();
    run(played, BotWorlds.bot("medium", 7), 120 * 20, record);
    Simulation replayed = Simulations.create(BotWorlds.match(open(6200, 5900), 3, 3));
    for (List<PlayerInput> inputs : record) {
      replayed.step(new TickInput(replayed.tick(), inputs, List.of()), e -> {});
    }
    assertEquals(played.stateHash(), replayed.stateHash());
    // And the same world, with a bot of the same level and seed, always gives the same controls.
    Simulation again = Simulations.create(BotWorlds.match(open(6200, 5900), 3, 3));
    List<List<PlayerInput>> second = new ArrayList<>();
    run(again, BotWorlds.bot("medium", 7), 120 * 20, second);
    assertEquals(record, second);
  }

  @Test
  @Krav("FX_R12.10")
  void noBotFiresAtAShipThatIsProtectedAfterComingBack() {
    for (String level : BotWorlds.LEVELS) {
      Simulation sim = Simulations.create(BotWorlds.match(open(6200, 5900), 3, 3));
      Bot bot = BotWorlds.bot(level, 0);
      int protectedSteps = 0;
      int firedAfter = 0;
      for (int t = 0; t < 120 * 120 && !sim.view().match().over(); t++) {
        boolean protectedNow = sim.view().status(1).invulnerable() > 0;
        PlayerInput input = bot.decide(sim.view(), 0);
        if (protectedNow) {
          protectedSteps++;
          assertFalse(
              input.isHeld(PlayerInput.BUTTON_FIRE),
              level + ": fired at a protected ship, step " + t);
        } else if (input.isHeld(PlayerInput.BUTTON_FIRE)) {
          firedAfter++;
        }
        sim.step(new TickInput(sim.tick(), List.of(input, PlayerInput.NONE), List.of()), e -> {});
      }
      assertTrue(
          protectedSteps >= 2 * 240,
          level + ": the target came back protected twice: " + protectedSteps);
      assertTrue(firedAfter > 0, level);
    }
  }

  @Test
  @Krav({"FX_R12.03", "FX_R12.13"})
  void aBotOfEveryLevelKeepsClearOfAPlanetItIsFallingToward() {
    // Alone, 40 e above a planet that pulls 150 e/s² at its surface, with the nose sideways.
    LevelDef level =
        BotWorlds.level(
            List.of(new SpawnDef(10_000, 10_546, 0)),
            List.of(),
            List.of(new BodyDef("planet", 10_000, 10_000, 500, 150, 2, 6000, null, 0)),
            new Point(0, 0));
    for (String difficulty : BotWorlds.LEVELS) {
      Simulation sim = Simulations.create(BotWorlds.match(level, 3));
      List<SimEvent> events = run(sim, BotWorlds.bot(difficulty, 0), 120 * 30, null);
      assertEquals(
          List.of(),
          events.stream().filter(e -> e instanceof SimEvent.Collided).toList(),
          difficulty + ": it never touched the planet");
    }
    // Without the bot the ship falls onto it.
    Simulation idle = Simulations.create(BotWorlds.match(level, 3));
    List<SimEvent> fell = new ArrayList<>();
    for (int t = 0; t < 120 * 5; t++) {
      idle.step(new TickInput(idle.tick(), List.of(PlayerInput.NONE), List.of()), fell::add);
    }
    assertTrue(fell.stream().anyMatch(e -> e instanceof SimEvent.Collided));
  }

  @Test
  @Krav("FX_R12.03")
  void aBotCoastingTowardAWallWithItsTargetAlongsideBrakesBeforeItHitsIt() {
    // Both ships are driven east at full thrust for a second, 100 e apart, and then coast toward a
    // wall 1 400 e ahead at 200 e/s. The target, alongside and in range, keeps coasting, and its
    // hull is too thick to shoot through in the time: attacking it the bot would give no gas.
    // Nothing is near the bot but what lies along its coasting path.
    LevelDef level =
        BotWorlds.level(
            List.of(new SpawnDef(5000, 5000, 0), new SpawnDef(5000, 5100, 0)),
            List.of(
                new WallDef(
                    "muren",
                    List.of(
                        new Point(6500, 3000),
                        new Point(6700, 3000),
                        new Point(6700, 7000),
                        new Point(6500, 7000)))),
            List.of(),
            new Point(0, 0));
    PlayerInput east = new PlayerInput(0f, 1f, 0, 0f);
    ShipDef f = BotWorlds.fighter();
    ShipDef armoured =
        new ShipDef(
            f.formatVersion(),
            f.id(),
            f.shape(),
            f.radius(),
            f.mass(),
            f.engineForce(),
            f.turnRate(),
            1_000_000,
            f.shield(),
            f.shieldDelay(),
            f.shieldRate(),
            f.energy(),
            f.energyRate(),
            f.fuel(),
            f.fuelMass(),
            f.weapons(),
            f.equipment(),
            f.magazines());
    MatchSetup setup =
        new MatchSetup(
            level,
            BotWorlds.tuning(),
            BotWorlds.modern(),
            BotWorlds.weapons(),
            List.of(new Pilot(f, 0, 3), new Pilot(armoured, 1, 3)),
            0L);
    for (String difficulty : BotWorlds.LEVELS) {
      Simulation sim = Simulations.create(setup);
      Bot bot = BotWorlds.bot(difficulty, 0);
      List<SimEvent> events = new ArrayList<>();
      for (int t = 0; t < 120 * 15 && !sim.view().match().over(); t++) {
        PlayerInput input = t < 120 ? east : bot.decide(sim.view(), 0);
        PlayerInput other = t < 120 ? east : PlayerInput.NONE;
        sim.step(new TickInput(sim.tick(), List.of(input, other), List.of()), events::add);
      }
      assertEquals(
          List.of(),
          events.stream()
              .filter(
                  e ->
                      e instanceof SimEvent.Collided c
                          && c.mover() == SimEvent.Mover.SHIP
                          && c.moverIndex() == 0
                          && c.surface() == SimEvent.Surface.WALL)
              .toList(),
          difficulty + ": the bot never touched the wall");
    }
    // Left to coast after the first second, the bot's ship would have hit the wall.
    Simulation idle = Simulations.create(setup);
    List<SimEvent> coasted = new ArrayList<>();
    for (int t = 0; t < 120 * 15; t++) {
      PlayerInput input = t < 120 ? east : PlayerInput.NONE;
      idle.step(new TickInput(idle.tick(), List.of(input, input), List.of()), coasted::add);
    }
    assertTrue(
        coasted.stream()
            .anyMatch(
                e ->
                    e instanceof SimEvent.Collided c
                        && c.mover() == SimEvent.Mover.SHIP
                        && c.moverIndex() == 0
                        && c.surface() == SimEvent.Surface.WALL),
        "without the bot the ship hits the wall");
  }

  @Test
  @Krav("FX_R12.13")
  void aBotOfEveryLevelKeepsOffTheFloorOfACave() {
    // A cave that pulls down 60 e/s², with a floor 100 e below the start point.
    LevelDef level =
        BotWorlds.level(
            List.of(new SpawnDef(10_000, 10_100, 90)),
            List.of(
                new WallDef(
                    "golv",
                    List.of(
                        new Point(8000, 9800),
                        new Point(12_000, 9800),
                        new Point(12_000, 10_000),
                        new Point(8000, 10_000)))),
            List.of(),
            new Point(0, -60));
    for (String difficulty : BotWorlds.LEVELS) {
      Simulation sim = Simulations.create(BotWorlds.match(level, 3));
      List<SimEvent> events = run(sim, BotWorlds.bot(difficulty, 0), 120 * 30, null);
      assertEquals(
          List.of(),
          events.stream().filter(e -> e instanceof SimEvent.Collided).toList(),
          difficulty);
    }
  }

  @Test
  @Krav("FX_R12.13")
  void twoBotsOfEachLevelFightADuelToTheEnd() {
    LevelDef level =
        BotWorlds.level(
            List.of(new SpawnDef(6000, 10_000, 0), new SpawnDef(14_000, 10_000, 180)),
            List.of(),
            List.of(new BodyDef("planet", 10_000, 10_000, 800, 120, 2, 5000, null, 0.15)),
            new Point(0, 0));
    for (String difficulty : BotWorlds.LEVELS) {
      Simulation sim = Simulations.create(BotWorlds.match(level, 3, 3));
      Bot a = BotWorlds.bot(difficulty, 0);
      Bot b = BotWorlds.bot(difficulty, 1);
      for (int t = 0; t < 120 * 600 && !sim.view().match().over(); t++) {
        List<PlayerInput> inputs = List.of(a.decide(sim.view(), 0), b.decide(sim.view(), 1));
        sim.step(new TickInput(sim.tick(), inputs, List.of()), e -> {});
      }
      assertTrue(sim.view().match().over(), difficulty + ": decided within ten minutes");
    }
  }
}
