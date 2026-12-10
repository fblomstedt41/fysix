package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.DoorDef;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A door drawn so that its state can be read (FX_R07.03.06): closed, a wall with stripes across it;
 * open, only the faint place it can come; moving, a chevron at its end the way it goes.
 */
class DoorDrawingTest {

  /** How faint the place a door can come is drawn. */
  private static final float TRACK = 0.25f;

  /** Three doors beside the player: one closed, one open, and one a start event opens slowly. */
  private static GameViewTest.Duel mission() {
    LevelDef level =
        new LevelDef(
            FormatVersion.LEVEL,
            "dörrar",
            3_000,
            2_000,
            List.of(
                new WallDef(
                    "golv",
                    List.of(
                        new Point(0, 0),
                        new Point(3_000, 0),
                        new Point(3_000, 40),
                        new Point(0, 40)))),
            List.of(),
            List.of(),
            List.of(new SpawnDef(600, 300, 90)),
            new Point(0, 0),
            false,
            "",
            "",
            LevelDef.EDGE_WALL,
            0,
            LevelDef.FUEL_UNLIMITED,
            List.of(LevelDef.MODE_MISSION),
            "none",
            160,
            2_400,
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(
                new DoorDef("stängd", 700, 40, 700, 340, 20, false, 100),
                new DoorDef("öppen", 800, 40, 800, 340, 20, true, 100),
                new DoorDef("rör", 900, 40, 900, 340, 20, false, 30)),
            List.of());
    MissionDef.Event open =
        new MissionDef.Event(
            "öppna",
            new MissionDef.Trigger(MissionDef.Trigger.START, "", "", "", 0, ""),
            List.of(),
            List.of(new MissionDef.Action(MissionDef.Action.DOOR, "", "rör", "open", 0, 0, 0, 0)),
            false,
            0);
    MissionDef mission =
        new MissionDef(
            FormatVersion.MISSION,
            "dörrprov",
            "levels/dorrar.json",
            "",
            new MissionDef.Start("fighter", "", List.of(), 3),
            3600,
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(open),
            List.of(),
            "",
            "");
    TuningSet tuning = GameViewTest.read("data/tuning.json", Formats::readTuning);
    ShipDef fighter = GameViewTest.read("data/ships/fighter.json", Formats::readShip);
    RuleSet rules = GameViewTest.read("data/rules/modern.json", Formats::readRules);
    List<WeaponDef> weapons =
        List.of(
            GameViewTest.read("data/weapons/cannon.json", Formats::readWeapon),
            GameViewTest.read("data/weapons/bomb.json", Formats::readWeapon),
            GameViewTest.read("data/weapons/shrapnel.json", Formats::readWeapon));
    return new GameViewTest.Duel(
        MatchSetup.mission(
            level,
            tuning,
            rules,
            weapons,
            Pilot.forMission(mission, fighter, 0),
            1L,
            List.of(fighter),
            mission,
            MissionDef.MEDIUM));
  }

  private static List<DrawList.Shape> scene(GameViewTest.Duel game) {
    return game.panes().get(0).scene().shapes();
  }

  private static long count(
      List<DrawList.Shape> scene, Palette colour, int points, boolean closed, float strength) {
    return scene.stream()
        .filter(
            s ->
                s instanceof DrawList.Polyline l
                    && l.colour() == colour
                    && l.size() == points
                    && l.closed() == closed
                    && l.strength() == strength)
        .count();
  }

  @Test
  @Krav("FX_R07.03.06")
  void aDoorIsDrawnClosedOpenAndMovingSoThatItsStateCanBeRead() {
    GameViewTest.Duel game = mission();
    game.frames(30);
    List<DrawList.Shape> moving = scene(game);
    assertEquals(3, count(moving, Palette.SOLID, 4, true, TRACK), "where each door can come");
    assertEquals(1, count(moving, Palette.YELLOW, 3, false, 1f), "the moving door's chevron");
    long stripes = count(moving, Palette.YELLOW, 2, false, 0.8f);
    assertTrue(stripes >= 2, "stripes across the closed door and the moving one: " + stripes);
    // At 30 e/s the third door is open after ten seconds: no chevron, no stripes but the closed
    // door's.
    game.frames(600);
    List<DrawList.Shape> still = scene(game);
    assertEquals(0, count(still, Palette.YELLOW, 3, false, 1f), "nothing moves");
    assertEquals(3, count(still, Palette.SOLID, 4, true, TRACK));
    long closedStripes = count(still, Palette.YELLOW, 2, false, 0.8f);
    assertTrue(
        closedStripes > 0 && closedStripes < stripes,
        "only the closed door is striped: " + closedStripes + " of " + stripes);
  }
}
