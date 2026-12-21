package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.ai.internal.ComputerBot;
import net.force2dev.fysix2.ai.internal.DuelBot;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.PathDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TurretDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The ships the computer flies (FX_R12.06, FX_R12.07): each enemy type fights with what its class
 * carries, and each behaviour a level gives a ship is its task in the priority order (FX_R12.02).
 * The player's ship sits still unless a test flies it.
 */
class ComputerShipsTest {

  /** A match being played: the players' ships by the test's hand, the computer's by its bots. */
  static final class Run {
    final Simulation sim;
    final List<Bot> bots = new ArrayList<>();
    final List<SimEvent> events = new ArrayList<>();
    private final int players;

    /** The controls of every slot in the latest step. */
    List<PlayerInput> last = List.of();

    Run(LevelDef level, String mode, String difficulty, int... lives) {
      sim = Simulations.create(BotWorlds.computerMatch(level, mode, lives));
      players = lives.length;
      for (int slot = players; slot < sim.view().shipCount(); slot++) {
        bots.add(BotWorlds.computer(level, difficulty, slot));
      }
    }

    /** One step, the players' ships with the given controls and the rest by their bots. */
    void step(PlayerInput... controls) {
      step(List.of(), controls);
    }

    /** One step with commands, as {@link #step(PlayerInput...)}. */
    void step(List<Command> commands, PlayerInput... controls) {
      List<PlayerInput> inputs = new ArrayList<>();
      for (int slot = 0; slot < sim.view().shipCount(); slot++) {
        inputs.add(
            slot < players
                ? (slot < controls.length ? controls[slot] : PlayerInput.NONE)
                : bots.get(slot - players).decide(sim.view(), slot));
      }
      last = inputs;
      sim.step(new TickInput(sim.tick(), inputs, commands), events::add);
    }

    /** What the pilot of a computer's slot chose last, or null while the slot has no ship. */
    DuelBot.Doing doing(int slot) {
      DuelBot pilot = ((ComputerBot) bots.get(slot - players)).pilot();
      return pilot == null ? null : pilot.doing();
    }

    long count(java.util.function.Predicate<SimEvent> which) {
      return events.stream().filter(which).count();
    }
  }

  private static EnemyDef ship(String id, String type, double x, double y, String behaviour) {
    return new EnemyDef(id, type, x, y, 180, 1, behaviour, "", "", "", "");
  }

  private static EnemyDef with(EnemyDef e, String path, String zone, String escort) {
    return new EnemyDef(
        e.id(),
        e.ship(),
        e.x(),
        e.y(),
        e.headingDegrees(),
        e.team(),
        e.behaviour(),
        path,
        zone,
        escort,
        e.group());
  }

  /**
   * An empty field with the player's start points, bodies and zones, and the given computer ships
   * and paths.
   */
  static LevelDef level(
      List<SpawnDef> spawns,
      List<BodyDef> bodies,
      List<ZoneDef> zones,
      List<TurretDef> turrets,
      List<EnemyDef> enemies,
      List<PathDef> paths) {
    LevelDef base = BotWorlds.level(spawns, List.of(), bodies, new Point(0, 0));
    return new LevelDef(
        base.formatVersion(),
        base.name(),
        base.width(),
        base.height(),
        base.walls(),
        base.bodies(),
        base.freeBodies(),
        base.spawns(),
        base.uniformGravity(),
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
        List.of(),
        zones,
        List.of(),
        turrets,
        List.of(),
        List.of(),
        List.of(),
        enemies,
        paths,
        List.of());
  }

  private static LevelDef open(List<EnemyDef> enemies, List<PathDef> paths, double px, double py) {
    return level(List.of(new SpawnDef(px, py, 0)), List.of(), List.of(), List.of(), enemies, paths);
  }

  private static boolean firedBy(SimEvent e, int slot, String weapon) {
    return e instanceof SimEvent.Fired f && f.slot() == slot && f.weaponId().equals(weapon);
  }

  @Test
  @Krav({"FX_R12.06", "FX_R12.01"})
  void theDroneAndTheFighterHuntWithTheirGuns() {
    for (String type : List.of("enemy-drone", "enemy-fighter")) {
      Run run =
          new Run(
              open(List.of(ship("jakt", type, 10_600, 10_000, "hunt")), List.of(), 10_000, 10_000),
              MatchSetup.DUEL,
              "medium",
              3);
      for (int t = 0; t < 120 * 60 && !run.sim.view().match().over(); t++) {
        run.step();
      }
      assertTrue(run.count(e -> firedBy(e, 1, "cannon")) > 0, type + " fired its cannon");
      assertTrue(
          run.count(e -> e instanceof SimEvent.Destroyed d && d.slot() == 0 && d.by() == 1) > 0,
          type + " shot the player down");
    }
  }

  @Test
  @Krav("FX_R12.06")
  void aDroneFarAboveALandedShipComesWithinReachOfItsGun() {
    // The player stands on a planet; the drone is 2 500 e straight above it, beyond the planet's
    // pull. Above a landed target a ship holds still and aims, so that its shots fall on it; it
    // held at any distance, out of its cannon's reach of 1 800 e, and hung there for good (level
    // review W6, B2; telemetry W6, D2).
    BodyDef planet = new BodyDef("klot", 10_000, 10_000, 300, 100, 2, 1500, null, 0);
    for (String difficulty : BotWorlds.LEVELS) {
      LevelDef level =
          level(
              List.of(new SpawnDef(10_000, 10_307, 90)),
              List.of(planet),
              List.of(),
              List.of(),
              List.of(ship("jakt", "enemy-drone", 10_000, 12_800, "hunt")),
              List.of());
      Run run = new Run(level, MatchSetup.DUEL, difficulty, 3);
      double nearest = Double.MAX_VALUE;
      for (int t = 0; t < 120 * 30 && !run.sim.view().match().over(); t++) {
        run.step();
        if (!run.sim.view().status(1).destroyed() && run.sim.view().ship(0).landed()) {
          nearest =
              StrictMath.min(nearest, distance(run.sim.view().ship(0), run.sim.view().ship(1)));
        }
      }
      double reach = 600 * 3;
      assertTrue(nearest < reach, difficulty + ": came no nearer than " + nearest);
    }
  }

  @Test
  @Krav({"FX_R12.10", "FX_R12.06"})
  void noComputerShipFiresOrBombsAtAShipThatIsProtectedAfterComingBack() {
    for (String difficulty : BotWorlds.LEVELS) {
      List<LevelDef> levels =
          List.of(
              open(
                  List.of(ship("jakt", "enemy-drone", 10_600, 10_000, "hunt")),
                  List.of(),
                  10_000,
                  10_000),
              open(
                  List.of(ship("jakt", "enemy-fighter", 10_600, 10_000, "hunt")),
                  List.of(),
                  10_000,
                  10_000));
      for (LevelDef level : levels) {
        String what = difficulty + ", " + level.enemies().get(0).ship();
        Run run = new Run(level, MatchSetup.DUEL, difficulty, 9);
        int protectedSteps = 0;
        int firedOpen = 0;
        for (int t = 0; t < 120 * 120 && protectedSteps < 2 * 240; t++) {
          boolean protectedNow = run.sim.view().status(0).invulnerable() > 0;
          run.step();
          PlayerInput input = run.last.get(1);
          boolean firing =
              input.isHeld(PlayerInput.BUTTON_FIRE) || input.isHeld(PlayerInput.BUTTON_SECONDARY);
          if (protectedNow) {
            protectedSteps++;
            assertFalse(firing, what + ": fired at a protected ship, step " + t);
          } else if (firing) {
            firedOpen++;
          }
        }
        assertTrue(protectedSteps >= 2 * 240, what + ": the target came back protected twice");
        assertTrue(firedOpen > 0, what + ": it fired at the target in between");
      }
    }
  }

  @Test
  @Krav({"FX_R12.10", "FX_R12.06"})
  void noBomberDropsABombOnAShipThatIsProtectedAfterComingBack() {
    // In a cave, the bomber hovers 300 e above the player's start point on the floor, from where
    // its bombs fall on it. A blast of the test's own destroys the player at the start, so that it
    // comes back protected, landed right under the bomber.
    WallDef floor =
        new WallDef(
            "golv",
            List.of(
                new Point(6000, 9800),
                new Point(14_000, 9800),
                new Point(14_000, 10_000),
                new Point(6000, 10_000)));
    LevelDef base =
        BotWorlds.level(
            List.of(new SpawnDef(10_000, 10_007, 90)),
            List.of(floor),
            List.of(),
            new Point(0, -40));
    LevelDef cave =
        new LevelDef(
            base.formatVersion(),
            base.name(),
            base.width(),
            base.height(),
            base.walls(),
            base.bodies(),
            base.freeBodies(),
            base.spawns(),
            base.uniformGravity(),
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
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(
                new EnemyDef(
                    "bombare", "enemy-bomber", 10_000, 10_300, -90, 1, "hunt", "", "", "", "")),
            List.of(),
            List.of());
    for (String difficulty : BotWorlds.LEVELS) {
      Run run = new Run(cave, MatchSetup.DUEL, difficulty, 9);
      int protectedSteps = 0;
      int bombedOpen = 0;
      for (int t = 0; t < 120 * 12; t++) {
        boolean protectedNow = run.sim.view().status(0).invulnerable() > 0;
        ShipState target = run.sim.view().ship(0);
        run.step(
            t == 0
                ? List.of(new Command.Explode(target.x() + 3, target.y(), 30_000, 20))
                : List.of());
        boolean bombing = run.last.get(1).isHeld(PlayerInput.BUTTON_SECONDARY);
        if (protectedNow) {
          protectedSteps++;
          assertFalse(bombing, difficulty + ": bombed a protected ship, step " + t);
        } else if (bombing && !run.sim.view().status(0).destroyed()) {
          bombedOpen++;
        }
      }
      assertTrue(protectedSteps >= 200, difficulty + ": " + protectedSteps + " steps protected");
      assertTrue(bombedOpen > 0, difficulty + ": it bombed the player once it was no longer");
    }
  }

  @Test
  @Krav("FX_R12.06")
  void theBomberDropsItsBombsOnAShipLandedBelow() {
    // The player sits landed on top of a planet; the bomber comes in from above.
    LevelDef level =
        level(
            List.of(new SpawnDef(10_000, 10_507, 90)),
            List.of(new BodyDef("planet", 10_000, 10_000, 500, 100, 2, 6000, null, 0)),
            List.of(),
            List.of(),
            List.of(ship("bombare", "enemy-bomber", 10_300, 11_300, "hunt")),
            List.of());
    Run run = new Run(level, MatchSetup.DUEL, "medium", 3);
    for (int t = 0; t < 120 * 60 && !run.sim.view().match().over(); t++) {
      run.step();
    }
    assertTrue(run.count(e -> firedBy(e, 1, "bomb")) > 0, "dropped a bomb: " + summary(run));
    assertTrue(
        run.count(
                e ->
                    e instanceof SimEvent.Damaged d
                        && d.slot() == 0
                        && d.by() == 1
                        && d.cause() == SimEvent.DamageCause.WAVE)
            > 0,
        "a bomb's blast hurt the player: " + summary(run));
    assertTrue(
        run.count(e -> e instanceof SimEvent.Destroyed d && d.slot() == 1) == 0,
        "the bomber kept alive");
  }

  private static String summary(Run run) {
    return run.count(SimEvent.Fired.class::isInstance)
        + " fired, "
        + run.count(e -> e instanceof SimEvent.Damaged d && d.slot() == 0)
        + " hits on the player";
  }

  @Test
  @Krav({"FX_R12.06", "FX_R06.04.06"})
  void theMinelayerLaysItsMinesApartAlongItsPath() {
    PathDef square =
        new PathDef(
            "runda",
            List.of(
                new Point(9000, 9000),
                new Point(11_000, 9000),
                new Point(11_000, 11_000),
                new Point(9000, 11_000)),
            true);
    EnemyDef layer = with(ship("lager", "enemy-minelayer", 9000, 9000, "path"), "runda", "", "");
    Run run = new Run(open(List.of(layer), List.of(square), 3000, 3000), "duel", "medium", 3);
    for (int t = 0; t < 120 * 20; t++) {
      run.step();
    }
    List<FreeBodyState> mines = new ArrayList<>();
    for (int f = 0; f < run.sim.view().freeBodyCount(); f++) {
      if (run.sim.view().freeBody(f).kind() == FreeBodyState.Kind.MINE) {
        mines.add(run.sim.view().freeBody(f));
      }
    }
    assertTrue(mines.size() >= 3, "laid mines: " + mines.size());
    double spacing = BotWorlds.bots().behaviour().mineSpacing();
    for (int i = 0; i < mines.size(); i++) {
      assertEquals(1, mines.get(i).team(), "its own team passes");
      for (int j = i + 1; j < mines.size(); j++) {
        double apart =
            StrictMath.hypot(
                mines.get(i).x() - mines.get(j).x(), mines.get(i).y() - mines.get(j).y());
        assertTrue(apart > spacing * 0.8, "mines " + i + " and " + j + " " + apart + " apart");
      }
    }
  }

  @Test
  @Krav("FX_R12.06")
  void everyEnemyTypeIsAShipClassOfTheGameAndTheTurretFiresByItself() {
    assertEquals(BotWorlds.ENEMY_TYPES, BotWorlds.enemyShips().stream().map(s -> s.id()).toList());
    LevelDef level =
        level(
            List.of(new SpawnDef(10_000, 10_000, 0)),
            List.of(),
            List.of(),
            List.of(new TurretDef("torn", 10_400, 10_000, 1, "cannon", 180, 360, 180, 50)),
            List.of(),
            List.of());
    Run run = new Run(level, MatchSetup.DUEL, "medium", 3);
    for (int t = 0; t < 120 * 5; t++) {
      run.step();
    }
    assertTrue(run.count(SimEvent.TurretFired.class::isInstance) > 0, "the cannon turret fired");
  }

  @Test
  @Krav({"FX_R12.07", "FX_R12.02"})
  void aShipOnALoopedPathFliesItsPointsInOrderAndRoundAgainWithNoOneNear() {
    PathDef square =
        new PathDef(
            "runda",
            List.of(
                new Point(9000, 9000),
                new Point(11_000, 9000),
                new Point(11_000, 11_000),
                new Point(9000, 11_000)),
            true);
    EnemyDef patrol = with(ship("vakt", "enemy-fighter", 9000, 9000, "path"), "runda", "", "");
    for (String difficulty : BotWorlds.LEVELS) {
      Run run = new Run(open(List.of(patrol), List.of(square), 3000, 3000), "duel", difficulty, 3);
      List<Integer> visits = visits(run, square, 120 * 60);
      assertTrue(
          visits.size() >= 5 && visits.subList(0, 5).equals(List.of(0, 1, 2, 3, 0)),
          difficulty + ": " + visits);
    }
  }

  /** The points of a path a computer ship came within 100 e of, in order, each visit once. */
  private static List<Integer> visits(Run run, PathDef path, int steps) {
    List<Integer> visits = new ArrayList<>();
    boolean patrolled = false;
    for (int t = 0; t < steps; t++) {
      run.step();
      ShipState ship = run.sim.view().ship(1);
      for (int k = 0; k < path.points().size(); k++) {
        Point p = path.points().get(k);
        if (StrictMath.hypot(p.x() - ship.x(), p.y() - ship.y()) < 100
            && (visits.isEmpty() || visits.get(visits.size() - 1) != k)) {
          visits.add(k);
        }
      }
      patrolled |= run.doing(1) == DuelBot.Doing.PATROL;
    }
    assertFalse(patrolled, "with its task to do it never patrolled");
    return visits;
  }

  @Test
  @Krav("FX_R12.07")
  void aShipOnAPathThatIsNoLoopTurnsAtEachEnd() {
    PathDef line =
        new PathDef(
            "linje",
            List.of(new Point(9000, 10_000), new Point(10_500, 10_000), new Point(12_000, 10_000)),
            false);
    EnemyDef patrol = with(ship("vakt", "enemy-fighter", 9000, 10_000, "path"), "linje", "", "");
    Run run = new Run(open(List.of(patrol), List.of(line), 3000, 3000), "duel", "medium", 3);
    List<Integer> visits = visits(run, line, 120 * 50);
    assertTrue(
        visits.size() >= 5 && visits.subList(0, 5).equals(List.of(0, 1, 2, 1, 0)),
        visits.toString());
  }

  @Test
  @Krav({"FX_R12.07", "FX_R12.02"})
  void aShipOnAPathTakesOnAShipThatComesNearAndOnlyThen() {
    PathDef square =
        new PathDef(
            "runda",
            List.of(
                new Point(9000, 9000),
                new Point(11_000, 9000),
                new Point(11_000, 11_000),
                new Point(9000, 11_000)),
            true);
    EnemyDef patrol = with(ship("vakt", "enemy-fighter", 9000, 9000, "path"), "runda", "", "");
    // The player waits by the path's second point.
    Run run = new Run(open(List.of(patrol), List.of(square), 11_200, 9000), "duel", "medium", 3);
    boolean attackedFar = false;
    boolean attackedNear = false;
    for (int t = 0; t < 120 * 40; t++) {
      run.step();
      double apart = distance(run.sim.view().ship(0), run.sim.view().ship(1));
      boolean attacking = run.doing(1) == DuelBot.Doing.ATTACK;
      attackedFar |= attacking && apart > 700 && !run.sim.view().status(0).destroyed();
      attackedNear |= attacking && apart < 600;
    }
    assertFalse(attackedFar, "it kept to its path while the player was far");
    assertTrue(attackedNear, "it took the player on when it came near");
    assertTrue(run.count(e -> e instanceof SimEvent.Destroyed d && d.slot() == 0) > 0);
  }

  private static double distance(ShipState a, ShipState b) {
    return StrictMath.hypot(a.x() - b.x(), a.y() - b.y());
  }

  private static ZoneDef area(String id, double x0, double y0, double x1, double y1) {
    return new ZoneDef(
        id,
        List.of(new Point(x0, y0), new Point(x1, y0), new Point(x1, y1), new Point(x0, y1)),
        new Point(0, 0),
        0,
        new Point(0, 0),
        0,
        false);
  }

  @Test
  @Krav({"FX_R12.07", "FX_R12.02"})
  void aGuardGoesIntoItsZoneAndTakesOnOnlyAShipInsideIt() {
    ZoneDef zone = area("gard", 9500, 9500, 10_500, 10_500);
    EnemyDef guard = with(ship("vakt", "enemy-fighter", 11_500, 10_000, "guard"), "", "gard", "");
    // The player hovers outside the zone, 350 e from the guard's way in: well within the
    // distance at which a ship on a path or an escort would take it on.
    Run outside =
        new Run(
            level(
                List.of(new SpawnDef(11_000, 10_350, 0)),
                List.of(),
                List.of(zone),
                List.of(),
                List.of(guard),
                List.of()),
            "duel",
            "medium",
            3);
    boolean attacked = false;
    for (int t = 0; t < 120 * 20; t++) {
      outside.step();
      attacked |= outside.doing(1) == DuelBot.Doing.ATTACK;
    }
    ShipState at = outside.sim.view().ship(1);
    assertTrue(
        at.x() > 9500 && at.x() < 10_500 && at.y() > 9500 && at.y() < 10_500,
        "in its zone: " + at.x() + ", " + at.y());
    assertFalse(attacked, "it left the player outside its zone alone");
    assertEquals(DuelBot.Doing.PATROL, outside.doing(1), "with no one inside, it patrols there");
    // The player inside the zone: the guard takes it on.
    Run inside =
        new Run(
            level(
                List.of(new SpawnDef(10_000, 10_200, 0)),
                List.of(),
                List.of(zone),
                List.of(),
                List.of(guard),
                List.of()),
            "duel",
            "medium",
            3);
    for (int t = 0; t < 120 * 40 && !inside.sim.view().match().over(); t++) {
      inside.step();
    }
    assertTrue(
        inside.count(e -> e instanceof SimEvent.Destroyed d && d.slot() == 0 && d.by() == 1) > 0,
        "it shot down the intruder");
  }

  @Test
  @Krav({"FX_R12.07", "FX_R12.02"})
  void anEscortKeepsByTheShipItEscortsAndTakesOnAShipNearIt() {
    PathDef square =
        new PathDef(
            "runda",
            List.of(
                new Point(9000, 9000),
                new Point(11_000, 9000),
                new Point(11_000, 11_000),
                new Point(9000, 11_000)),
            true);
    EnemyDef lead = with(ship("ledare", "enemy-bomber", 9000, 9000, "path"), "runda", "", "");
    EnemyDef escort = with(ship("eskort", "enemy-drone", 8900, 8900, "escort"), "", "", "ledare");
    Run run =
        new Run(open(List.of(lead, escort), List.of(square), 3000, 3000), "duel", "medium", 3);
    int near = 0;
    int counted = 0;
    for (int t = 0; t < 120 * 40; t++) {
      run.step();
      if (t > 120 * 5) {
        counted++;
        near += distance(run.sim.view().ship(1), run.sim.view().ship(2)) < 250 ? 1 : 0;
      }
    }
    assertTrue(near > counted * 9 / 10, "kept by its ship: " + near + " of " + counted);
    // A player waiting by the path is taken on by the escort as its ship comes by.
    Run met =
        new Run(open(List.of(lead, escort), List.of(square), 11_000, 9300), "duel", "medium", 3);
    boolean attacked = false;
    for (int t = 0; t < 120 * 30; t++) {
      met.step();
      attacked |= met.doing(2) == DuelBot.Doing.ATTACK;
    }
    assertTrue(attacked, "the escort took on the ship near the one it escorts");
  }

  @Test
  @Krav("FX_R12.07")
  void aShipThatFleesKeepsAwayFromAShipThatComesNear() {
    // A fighter that flees, 300 e from the player: it never comes nearer, and is soon beyond
    // notice.
    EnemyDef runner = ship("flykt", "enemy-fighter", 10_000, 10_000, "flee");
    for (String difficulty : BotWorlds.LEVELS) {
      Run run = new Run(open(List.of(runner), List.of(), 10_300, 10_000), "duel", difficulty, 3);
      boolean fled = false;
      double nearest = Double.MAX_VALUE;
      for (int t = 0; t < 120 * 10; t++) {
        run.step();
        fled |= run.doing(1) == DuelBot.Doing.TASK;
        nearest = StrictMath.min(nearest, distance(run.sim.view().ship(0), run.sim.view().ship(1)));
      }
      assertTrue(fled, difficulty + ": it fled");
      assertTrue(nearest > 280, difficulty + ": it never came nearer: " + nearest);
      double apart = distance(run.sim.view().ship(0), run.sim.view().ship(1));
      assertTrue(
          apart > BotWorlds.bots().behaviour().notice(), difficulty + ": now " + apart + " away");
    }
  }

  @Test
  @Krav({"FX_R12.02", "FX_R12.03"})
  void aShipWhosePathCrossesAPlanetKeepsClearOfIt() {
    // Its path runs straight through the planet: its task would fly it in.
    PathDef through =
        new PathDef("genom", List.of(new Point(8000, 10_000), new Point(12_000, 10_000)), true);
    EnemyDef patrol = with(ship("vakt", "enemy-fighter", 8000, 10_000, "path"), "genom", "", "");
    LevelDef level =
        level(
            List.of(new SpawnDef(3000, 3000, 0)),
            List.of(new BodyDef("planet", 10_000, 10_000, 500, 150, 2, 6000, null, 0)),
            List.of(),
            List.of(),
            List.of(patrol),
            List.of(through));
    for (String difficulty : BotWorlds.LEVELS) {
      Run run = new Run(level, "duel", difficulty, 3);
      boolean avoided = false;
      for (int t = 0; t < 120 * 40; t++) {
        run.step();
        avoided |= run.doing(1) == DuelBot.Doing.AVOID_CRASH;
      }
      assertTrue(avoided, difficulty + ": it turned from the planet");
      assertEquals(
          0,
          run.count(e -> e instanceof SimEvent.Destroyed d && d.slot() == 1),
          difficulty + ": it never crashed");
    }
  }

  @Test
  @Krav("FX_R12.02")
  void aShipOnItsPathDodgesFireAndGoesForRepairBeforeGoingOn() {
    // A fighter flies a loop above a cave floor with a repair pad; the player is far away. At each
    // step a pilot thinking afresh is shown the world as it is, where it follows its path; the
    // same world with its shield gone and a shot coming down on it, where it dodges first; and the
    // world with its hull low, where it goes for the pad first (krav-verktyg.md W6, B1).
    EnemyDef flier =
        with(ship("flygare", "enemy-fighter", 8000, 11_000, "path"), "slingan", "", "");
    beforeTheTask(List.of(flier), List.of(), 1);
  }

  @Test
  @Krav("FX_R12.02")
  void aGuardAndAnEscortDodgeFireAndGoForRepairBeforeTheirTask() {
    // The same moments for the two other tasks a ship can be given: guarding a zone, and escorting
    // another ship of the computer's (krav.md W6, N1).
    EnemyDef guard =
        with(ship("vakt", "enemy-fighter", 10_000, 11_000, "guard"), "", "vaktzonen", "");
    beforeTheTask(List.of(guard), List.of(area("vaktzonen", 8000, 10_500, 12_000, 11_500)), 1);
    EnemyDef leader =
        with(ship("flygare", "enemy-fighter", 8000, 11_000, "path"), "slingan", "", "");
    EnemyDef escort =
        with(ship("följare", "enemy-fighter", 8300, 11_200, "escort"), "", "", "flygare");
    beforeTheTask(List.of(leader, escort), List.of(), 2);
  }

  /**
   * Above a cave floor with a repair pad, with the player far away: at each step, the computer's
   * ship in a slot does its task in the world as it is (a guard in its empty zone keeps watch,
   * patrolling), dodges first with its shield gone and a shot coming down on it, and goes for the
   * pad first with its hull low; at every difficulty.
   */
  private static void beforeTheTask(List<EnemyDef> enemies, List<ZoneDef> zones, int slot) {
    PathDef loop =
        new PathDef("slingan", List.of(new Point(8000, 11_000), new Point(12_000, 11_000)), true);
    LevelDef base =
        level(
            List.of(new SpawnDef(16_000, 16_000, 0)),
            List.of(),
            zones,
            List.of(),
            enemies,
            List.of(loop));
    WallDef floor =
        new WallDef(
            "golv",
            List.of(
                new Point(6000, 9800),
                new Point(14_000, 9800),
                new Point(14_000, 10_000),
                new Point(6000, 10_000)));
    LevelDef level =
        new LevelDef(
            base.formatVersion(),
            base.name(),
            base.width(),
            base.height(),
            List.of(floor),
            base.bodies(),
            base.freeBodies(),
            base.spawns(),
            new Point(0, -40),
            false,
            "",
            "",
            base.edge(),
            base.drag(),
            base.fuel(),
            base.modes(),
            base.gravityRole(),
            base.minView(),
            base.maxView(),
            List.of(),
            List.of(new PadDef("platta", 9000, 10_020, 300, -1, List.of(PadDef.REPAIR))),
            base.zones(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            base.enemies(),
            base.paths(),
            List.of());
    String task = enemies.get(slot - 1).behaviour();
    for (String difficulty : BotWorlds.LEVELS) {
      Run run = new Run(level, MatchSetup.DUEL, difficulty, 3);
      double low = BotWorlds.fighter().hull() / 10;
      int compared = 0;
      for (int t = 0; t < 120 * 3; t++) {
        run.step();
        WorldView view = run.sim.view();
        if (run.doing(slot) == null || view.status(slot).destroyed()) {
          continue;
        }
        ShipState me = view.ship(slot);
        ShotState shot =
            new ShotState(
                me.x(), me.y() + 140, me.velocityX(), me.velocityY() - 700, 2, 0, "cannon", 0);
        String where = task + ", " + difficulty + " at " + t;
        // Left alone it does its task; a guard in its empty zone keeps watch there, patrolling.
        DuelBot.Doing alone = fresh(level, difficulty, view, slot);
        assertTrue(
            alone == DuelBot.Doing.TASK
                || (EnemyDef.GUARD.equals(task) && alone == DuelBot.Doing.PATROL),
            where + ": " + alone);
        assertEquals(
            DuelBot.Doing.AVOID_SHOT,
            fresh(
                level, difficulty, new AlteredView(view, List.of(shot), slot, Double.NaN, 0), slot),
            "fire before the task: " + where);
        assertEquals(
            DuelBot.Doing.SERVICE,
            fresh(level, difficulty, new AlteredView(view, List.of(), slot, low, Double.NaN), slot),
            "repair before the task: " + where);
        compared++;
      }
      assertTrue(compared > 100, task + ", " + difficulty + ": compared at " + compared + " steps");
    }
  }

  /** What the pilot of the computer's ship in a slot chooses when it thinks for the first time. */
  private static DuelBot.Doing fresh(LevelDef level, String difficulty, WorldView view, int slot) {
    ComputerBot bot = (ComputerBot) BotWorlds.computer(level, difficulty, slot);
    bot.decide(view, slot);
    return bot.pilot().doing();
  }
}
