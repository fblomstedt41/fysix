package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.clientcore.internal.AutoZoom;
import net.force2dev.fysix2.clientcore.internal.ClientTuning;
import net.force2dev.fysix2.clientcore.internal.GameView;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.MotherShipState;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The camera before a mother ship (FX_R08.04, docs/adr/0084): when an enemy ship at least five
 * times longer than one's own is within fighting distance, the camera zooms out so that the whole
 * of it is seen. The plan's proof for W8: the camera frames a mother ship within fighting distance.
 */
class MotherShipCameraTest {

  private static final double ASPECT = 16.0 / 9.0;
  private static final ClientTuning TUNING = ClientFixtures.clientTuning();

  /** The shipped mother ship, its fighters' class and the weapons, read from the game's files. */
  private static <T> T read(
      String path, java.util.function.BiFunction<java.io.InputStream, String, T> reader) {
    return reader.apply(new ByteArrayInputStream(ClientFixtures.asset(path)), path);
  }

  /** The shipped mother ship guarding at (10 000, 10 000), nose along x, of team 1. */
  private static WorldView carrierWorld() {
    return Simulations.create(
            carrierMatch(new SpawnDef(2000, 2000, 0), new SpawnDef(18_000, 18_000, 0)))
        .view();
  }

  /** A match of two fighters of team 0 at the start points, with that mother ship. */
  private static MatchSetup carrierMatch(SpawnDef first, SpawnDef second) {
    LevelDef bare =
        new LevelDef(
            FormatVersion.LEVEL,
            "moder",
            20_000,
            20_000,
            List.of(),
            List.of(),
            List.of(),
            List.of(first, second),
            new Point(0, 0),
            false);
    LevelDef level =
        withMother(
            bare, new MotherShipDef("moder", "enemy-carrier", 10_000, 10_000, 0, 1, "guard", ""));
    ShipDef fighter = read("data/ships/fighter.json", Formats::readShip);
    List<WeaponDef> weapons =
        List.of(
            read("data/weapons/cannon.json", Formats::readWeapon),
            read("data/weapons/bomb.json", Formats::readWeapon),
            read("data/weapons/spreader.json", Formats::readWeapon));
    RuleSet rules = read("data/rules/modern.json", Formats::readRules);
    return new MatchSetup(
        level,
        ClientFixtures.tuning(),
        rules,
        weapons,
        List.of(new Pilot(fighter, 0, 3), new Pilot(fighter, 0, 3)),
        0L,
        MatchSetup.DUEL,
        List.of(
            read("data/ships/enemy-carrier.json", Formats::readShip),
            read("data/ships/enemy-drone.json", Formats::readShip)));
  }

  /** The level with a mother ship. */
  static LevelDef withMother(LevelDef level, MotherShipDef mother) {
    return new LevelDef(
        level.formatVersion(),
        level.name(),
        level.width(),
        level.height(),
        level.walls(),
        level.bodies(),
        level.freeBodies(),
        level.spawns(),
        level.uniformGravity(),
        level.deadlyWalls(),
        level.description(),
        level.builder(),
        level.edge(),
        level.drag(),
        level.fuel(),
        level.modes(),
        level.gravityRole(),
        level.minView(),
        level.maxView(),
        level.gravityPoints(),
        level.pads(),
        level.zones(),
        level.gates(),
        level.turrets(),
        level.pickups(),
        level.containers(),
        level.mines(),
        level.enemies(),
        level.paths(),
        level.waves(),
        level.doors(),
        level.cargo(),
        level.flags(),
        level.balls(),
        level.crystals(),
        level.bases(),
        level.holdZones(),
        List.of(mother));
  }

  private static ShipState at(double x, double y, double radius) {
    return new ShipState(x, y, 0, 0, 0, 0, 0, radius);
  }

  /** Tells whether a circle lies wholly in a view of a half height round a ship. */
  private static boolean framed(ShipState ship, double half, double x, double y, double r) {
    return Math.abs(y - ship.y()) + r <= half && Math.abs(x - ship.x()) + r <= half * ASPECT;
  }

  /** The open view, far from everything and still, with its margin: what no large ship asks. */
  private static final double OPEN = 480 * 1.15;

  @Test
  @Krav("FX_R08.04")
  void theCameraFramesAMotherShipWithinFightingDistance() {
    WorldView world = carrierWorld();
    MotherShipState mother = world.motherShips().get(0);
    assertTrue(mother.length() >= 5 * 12, "the mother ship is five times a fighter's length");
    // A fighter of team 0 above the ship, 1000 e from its nearest part: within the fighting
    // distance of 1200 e. The whole ship is in its view: every part, and the circle of its radius.
    for (double[] place :
        new double[][] {
          {10_000, 10_000 + 76 + 1000}, {10_000 + 176 + 1000, 10_000}, {9000, 9200}
        }) {
      ShipState fighter = at(place[0], place[1], 6);
      double half = new AutoZoom().wanted(world, fighter, 0, TUNING, ASPECT);
      assertTrue(half > OPEN, "zoomed out at " + place[0] + ", " + place[1]);
      assertTrue(
          framed(fighter, half, mother.x(), mother.y(), mother.radius()),
          "the whole of it is seen from " + place[0] + ", " + place[1] + ": " + half);
      for (MotherShipState.Part part : mother.parts()) {
        assertTrue(framed(fighter, half, part.x(), part.y(), part.radius()), part.id());
      }
    }
  }

  @Test
  @Krav({"FX_R08.04", "FX_R03.03", "FX_R08.02"})
  void onlyALargeEnemyShipWithinFightingDistanceCounts() {
    WorldView world = carrierWorld();
    // Beyond the fighting distance: the open view.
    ShipState far = at(10_000, 10_000 + 76 + 1300, 6);
    assertEquals(OPEN, new AutoZoom().wanted(world, far, 0, TUNING, ASPECT), 1e-9);
    // Of the ship's own team: no enemy.
    ShipState near = at(10_000, 10_000 + 76 + 1000, 6);
    assertEquals(OPEN, new AutoZoom().wanted(world, near, 1, TUNING, ASPECT), 1e-9);
    // Not five times longer than a ship of radius 40 (length 80): 349 e is less than 400.
    assertEquals(
        OPEN, new AutoZoom().wanted(world, at(near.x(), near.y(), 40), 0, TUNING, ASPECT), 1e-9);
    // Once counting, it goes on a quarter farther out, so that the view does not swing at the
    // limit: at 1300 e it still frames the ship, at 1600 e no longer.
    AutoZoom zoom = new AutoZoom();
    assertTrue(zoom.wanted(world, near, 0, TUNING, ASPECT) > OPEN);
    assertTrue(zoom.wanted(world, far, 0, TUNING, ASPECT) > OPEN, "held a quarter farther out");
    ShipState farther = at(10_000, 10_000 + 76 + 1600, 6);
    assertEquals(OPEN, zoom.wanted(world, farther, 0, TUNING, ASPECT), 1e-9);
  }

  @Test
  @Krav("FX_R08.04")
  void theGamesCameraFramesTheMotherShipForASecondPlayerByThatPlayersTeam() {
    // Player 2 flies slot 1, of team 0, within fighting distance of the mother ship of team 1;
    // player 1 is far away. The game's camera asks the zoom by the slot's team, not its number:
    // slot 1 taken for team 1 would see the mother ship as its own and keep the open view.
    MatchSetup setup =
        carrierMatch(new SpawnDef(2000, 2000, 0), new SpawnDef(10_000, 10_000 + 76 + 1000, 0));
    Simulation sim = Simulations.create(setup);
    SettingsDef settings = InputMapperTest.shipped();
    GameView picture =
        new GameView(
            setup.level(),
            setup.tuning(),
            setup.pilots().get(0).ship(),
            setup.weapons(),
            setup.rules(),
            settings,
            List.of(0, 1),
            List.of(false, false),
            ClientFixtures.texts("sv"));
    InputMapper input = new InputMapper(settings);
    // Every slot idle, the fighters the mother ship may launch included.
    List<PlayerInput> idle =
        java.util.Collections.nCopies(sim.view().shipCount(), PlayerInput.NONE);
    for (int frame = 0; frame < 4 * 60; frame++) {
      List<SimEvent> events = new ArrayList<>();
      for (int s = 0; s < 2; s++) {
        sim.step(new TickInput(sim.tick(), idle, List.of()), events::add);
      }
      picture.update(sim.view(), input, events, 1.0 / 60);
    }
    MotherShipState mother = sim.view().motherShips().get(0);
    ShipState second = sim.view().ship(1);
    assertEquals(0, sim.view().status(1).team());
    assertTrue(
        framed(second, picture.half(1), mother.x(), mother.y(), mother.radius()),
        "player 2 sees the whole mother ship: " + picture.half(1));
    assertEquals(OPEN, picture.half(0), 1, "player 1, far away, keeps the open view");
  }
}
