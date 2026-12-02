package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.ai.internal.DuelBot;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The bot chooses what to do in priority order (FX_R12.02): keep out of a crash, dodge fire, refuel
 * or repair when it needs to, attack, and with no one to fight patrol. Each test sets up a moment
 * where a lower behaviour pulls the other way and shows that the higher one wins.
 */
class BotPriorityTest {

  @Test
  @Krav("FX_R12.02")
  void aBotFallingTowardAPlanetTurnsAwayEvenWithAnEnemyInItsSights() {
    // The enemy sits landed on the planet straight below the bot's nose, 400 e away: in range and
    // in its sights at every level. The bot falls toward the planet.
    LevelDef level =
        BotWorlds.level(
            List.of(new SpawnDef(10_000, 10_906, -90), new SpawnDef(10_000, 10_507, 90)),
            List.of(),
            List.of(new BodyDef("planet", 10_000, 10_000, 500, 150, 2, 6000, null, 0)),
            new Point(0, 0));
    for (String difficulty : BotWorlds.LEVELS) {
      Simulation sim = Simulations.create(BotWorlds.match(level, 3, 3));
      DuelBot bot = (DuelBot) BotWorlds.bot(difficulty, 0);
      List<SimEvent> events = new ArrayList<>();
      boolean turnedAwayWithTheEnemyInRange = false;
      // Steps the enemy has been in play: more than any reaction time, so that the choice seen was
      // made with the enemy there.
      int enemyInPlay = 0;
      for (int t = 0; t < 120 * 20 && !sim.view().match().over(); t++) {
        PlayerInput input = bot.decide(sim.view(), 0);
        ShipState me = sim.view().ship(0);
        ShipState enemy = sim.view().ship(1);
        double distance = StrictMath.hypot(enemy.x() - me.x(), enemy.y() - me.y());
        enemyInPlay = sim.view().status(1).destroyed() ? 0 : enemyInPlay + 1;
        if (bot.doing() == DuelBot.Doing.AVOID_CRASH
            && enemyInPlay > 60
            && distance < 500
            && StrictMath.sin(input.aimAngle()) > 0.5) {
          // Away from the planet, which lies below, though the enemy lies below too.
          turnedAwayWithTheEnemyInRange = true;
        }
        sim.step(
            new TickInput(sim.tick(), List.of(input, PlayerInput.NONE), List.of()), events::add);
      }
      assertTrue(turnedAwayWithTheEnemyInRange, difficulty + ": turned away from the planet");
      assertEquals(
          List.of(),
          events.stream().filter(e -> e instanceof SimEvent.Destroyed d && d.slot() == 0).toList(),
          difficulty + ": the bot was never destroyed");
    }
  }

  /** The bot in slot 0 and a turret in slot 1, out of the bot's firing range, firing at it. */
  private static Map<String, Integer> underFire(String difficulty) {
    LevelDef level =
        BotWorlds.level(
            List.of(new SpawnDef(5000, 5000, 0), new SpawnDef(6300, 5000, 180)),
            List.of(),
            List.of(),
            new Point(0, 0));
    Simulation sim = Simulations.create(BotWorlds.match(level, 3, 9));
    DuelBot bot = (DuelBot) BotWorlds.bot(difficulty, 0);
    List<SimEvent> events = new ArrayList<>();
    long shieldDown = -1;
    int dodged = 0;
    int dodgedWithShieldUp = 0;
    for (int t = 0; t < 120 * 6 && !sim.view().match().over(); t++) {
      PlayerInput input = bot.decide(sim.view(), 0);
      if (bot.doing() == DuelBot.Doing.AVOID_SHOT) {
        dodged++;
        // Until the shield first falls under half, every choice was made with it above half.
        dodgedWithShieldUp += shieldDown < 0 ? 1 : 0;
      }
      ShipState me = sim.view().ship(0);
      ShipState turret = sim.view().ship(1);
      // The turret points straight at the bot and fires whenever its nose is on it.
      float aim = (float) StrictMath.atan2(me.y() - turret.y(), me.x() - turret.x());
      double off =
          StrictMath.abs(StrictMath.IEEEremainder(aim - turret.heading(), 2 * StrictMath.PI));
      PlayerInput gun = new PlayerInput(0f, 0f, off < 0.02 ? PlayerInput.BUTTON_FIRE : 0, aim);
      sim.step(new TickInput(sim.tick(), List.of(input, gun), List.of()), events::add);
      if (shieldDown < 0 && sim.view().status(0).shield() < 25) {
        shieldDown = sim.tick();
      }
    }
    long down = shieldDown;
    Map<String, Integer> counts = new LinkedHashMap<>();
    counts.put(
        "fired after",
        (int)
            events.stream()
                .filter(e -> e instanceof SimEvent.Fired f && f.slot() == 1 && f.tick() > down)
                .count());
    counts.put(
        "hit after",
        (int)
            events.stream()
                .filter(
                    e ->
                        e instanceof SimEvent.Damaged d
                            && d.slot() == 0
                            && d.cause() == SimEvent.DamageCause.SHOT
                            && d.tick() > down + 120)
                .count());
    counts.put("dodged", dodged);
    counts.put("dodged with the shield up", dodgedWithShieldUp);
    counts.put("down", (int) down);
    return counts;
  }

  @Test
  @Krav("FX_R12.02")
  void aBotWithItsShieldDownDodgesTheShotsItWouldOtherwiseTake() {
    // The turret is out of the bot's range, so the bot closes in on it straight down the turret's
    // line of fire, and lets its shield take the hits while the shield is above half. Once it is
    // under half, the bot dodges instead: of the shots fired from then on, few hit after the first
    // second, which the shots already on their way take.
    for (String difficulty : BotWorlds.LEVELS) {
      Map<String, Integer> counts = underFire(difficulty);
      assertTrue(counts.get("down") > 0, difficulty + ": the shield went down " + counts);
      assertEquals(
          0,
          counts.get("dodged with the shield up"),
          difficulty + ": no dodging while the shield takes it " + counts);
      assertTrue(counts.get("dodged") > 0, difficulty + ": it dodged " + counts);
      assertTrue(
          counts.get("hit after") * 4 < counts.get("fired after"),
          difficulty + ": fewer than a quarter of the shots hit " + counts);
    }
  }

  /** A cave with a pad that serves every team, and a landed enemy in range of the bot. */
  static Simulation padWorld(List<String> services) {
    WallDef floor =
        new WallDef(
            "golv",
            List.of(
                new Point(6000, 9800),
                new Point(14_000, 9800),
                new Point(14_000, 10_000),
                new Point(6000, 10_000)));
    LevelDef cave =
        BotWorlds.level(
            List.of(new SpawnDef(10_000, 10_300, 90), new SpawnDef(10_350, 10_007, 90)),
            List.of(floor),
            List.of(),
            new Point(0, -40));
    LevelDef level =
        new LevelDef(
            FormatVersion.LEVEL,
            cave.name(),
            cave.width(),
            cave.height(),
            cave.walls(),
            cave.bodies(),
            cave.freeBodies(),
            cave.spawns(),
            cave.uniformGravity(),
            false,
            "",
            "",
            LevelDef.EDGE_WALL,
            0,
            LevelDef.FUEL_PLENTY,
            List.of(MatchSetup.DUEL),
            "none",
            LevelDef.DEFAULT_MIN_VIEW,
            LevelDef.DEFAULT_MAX_VIEW,
            List.of(),
            List.of(new PadDef("platta", 9000, 10_020, 300, -1, services)),
            List.of(),
            List.of());
    List<Pilot> pilots =
        List.of(new Pilot(BotWorlds.fighter(), 0, 3), new Pilot(BotWorlds.fighter(), 1, 3));
    return Simulations.create(
        new MatchSetup(
            level, BotWorlds.tuning(), BotWorlds.modern(), BotWorlds.weapons(), pilots, 0L));
  }

  /**
   * Runs the bot until it sits on the pad with at least nine tenths of a tank and a hull, or the
   * time is up, and says whether it chose to attack after it came to be in need. The first half
   * second of need is not counted: the slowest level keeps to a plan for 0.3 s.
   */
  private static String service(
      Simulation sim, Bot bot, java.util.function.Function<Simulation, List<Command>> commands) {
    DuelBot duel = (DuelBot) bot;
    boolean attackedInNeed = false;
    long needSince = -1;
    for (int t = 0; t < 120 * 40 && !sim.view().match().over(); t++) {
      PlayerInput input = bot.decide(sim.view(), 0);
      boolean inNeed = sim.view().status(0).fuel() < 25 || sim.view().status(0).hull() < 40;
      if (inNeed && needSince < 0) {
        needSince = t;
      }
      attackedInNeed |= inNeed && t > needSince + 60 && duel.doing() == DuelBot.Doing.ATTACK;
      sim.step(
          new TickInput(sim.tick(), List.of(input, PlayerInput.NONE), commands.apply(sim)),
          e -> {});
      ShipState me = sim.view().ship(0);
      if (me.landed()
          && StrictMath.abs(me.x() - 9000) < 150
          && sim.view().status(0).fuel() >= 90
          && sim.view().status(0).hull() >= 90) {
        return "served"
            + (needSince < 0 ? " though it never was in need" : "")
            + (attackedInNeed ? " after attacking first" : "");
      }
    }
    return "not served in 40 s";
  }

  @Test
  @Krav("FX_R12.02")
  void aBotLowOnFuelLandsOnAFuelPadAndFillsUpBeforeItAttacks() {
    // The engine burns fifty times as fast until the tank is under a fifth, then as shipped. The
    // enemy sits landed 460 e away, in the bot's sights.
    for (String difficulty : BotWorlds.LEVELS) {
      Simulation sim = padWorld(List.of(PadDef.FUEL));
      boolean[] drained = {false};
      String outcome =
          service(
              sim,
              BotWorlds.bot(difficulty, 0),
              world -> {
                if (world.tick() == 0) {
                  return List.of(new Command.SetTuning("fuel.engineRate", 50));
                }
                if (!drained[0] && world.view().status(0).fuel() < 20) {
                  drained[0] = true;
                  return List.of(new Command.SetTuning("fuel.engineRate", 1));
                }
                return List.of();
              });
      assertTrue(drained[0], difficulty + ": the tank ran low");
      assertEquals("served", outcome, difficulty);
    }
  }

  @Test
  @Krav("FX_R12.02")
  void aBotWithItsHullLowLandsOnARepairPadAndIsMendedBeforeItAttacks() {
    // Two equal blasts on either side of the bot take its shield and most of its hull, and push it
    // nowhere. Its tank is full.
    for (String difficulty : BotWorlds.LEVELS) {
      Simulation sim = padWorld(List.of(PadDef.REPAIR));
      List<Command> blasts =
          List.of(
              new Command.Explode(9_990, 10_300, 3500, 400),
              new Command.Explode(10_010, 10_300, 3500, 400));
      String outcome =
          service(
              sim, BotWorlds.bot(difficulty, 0), world -> world.tick() == 0 ? blasts : List.of());
      assertEquals("served", outcome, difficulty);
    }
  }
}
