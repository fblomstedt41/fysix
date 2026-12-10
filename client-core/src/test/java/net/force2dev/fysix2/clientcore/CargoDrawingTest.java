package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A cargo and the tether drawn so that they can be read (FX_R07.03.12, FX_R04.24): a sand crate
 * with a band and a ring; a tether that sags while slack and is a straight line once it pulls.
 */
class CargoDrawingTest {

  private static GameViewTest.Duel duel() {
    LevelDef level =
        new LevelDef(
            FormatVersion.LEVEL,
            "last",
            3_000,
            2_000,
            List.of(),
            List.of(),
            List.of(),
            List.of(new SpawnDef(1000, 1000, 90), new SpawnDef(2500, 1500, 0)),
            new Point(0, 0),
            false,
            "",
            "",
            LevelDef.EDGE_WALL,
            0,
            LevelDef.FUEL_UNLIMITED,
            List.of("duel"),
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
            List.of(),
            List.of(new CargoDef("låda", 1000, 950, 8, 5, 1)));
    TuningSet tuning = GameViewTest.read("data/tuning.json", Formats::readTuning);
    ShipDef fighter = GameViewTest.read("data/ships/fighter.json", Formats::readShip);
    RuleSet rules = GameViewTest.read("data/rules/modern.json", Formats::readRules);
    List<WeaponDef> weapons =
        List.of(
            GameViewTest.read("data/weapons/cannon.json", Formats::readWeapon),
            GameViewTest.read("data/weapons/bomb.json", Formats::readWeapon),
            GameViewTest.read("data/weapons/shrapnel.json", Formats::readWeapon));
    return new GameViewTest.Duel(
        new MatchSetup(
            level,
            tuning,
            rules,
            weapons,
            List.of(
                new Pilot(fighter, 0, 3, Ability.AFTERBURNER),
                new Pilot(fighter, 1, 3, Ability.AFTERBURNER)),
            0L));
  }

  private static long count(List<DrawList.Shape> scene, Palette colour, int points) {
    return scene.stream()
        .filter(
            s ->
                s instanceof DrawList.Polyline l
                    && l.colour() == colour
                    && l.size() == points
                    && !l.closed())
        .count();
  }

  private static List<DrawList.Shape> scene(GameViewTest.Duel game) {
    return game.panes().get(0).scene().shapes();
  }

  @Test
  @Krav({"FX_R07.03.12", "FX_R04.24"})
  void aCargoIsACrateAndTheTetherSagsSlackAndIsStraightOnceItPulls() {
    GameViewTest.Duel game = duel();
    game.frames(1);
    List<DrawList.Shape> before = scene(game);
    // The crate is white, as shared things are since style B (docs/adr/0100).
    assertTrue(
        before.stream()
            .anyMatch(
                s ->
                    s instanceof DrawList.Polyline l
                        && l.colour() == Palette.WHITE
                        && l.size() == 4
                        && l.closed()),
        "the crate");
    assertTrue(
        before.stream()
            .anyMatch(
                s -> s instanceof DrawList.Disc d && d.colour() == Palette.WHITE && !d.filled()),
        "its ring");
    long slackBefore = count(before, Palette.WHITE, 9);
    long straightBefore =
        count(before, Palette.WHITE, 2)
            + count(before, Palette.YELLOW, 2)
            + count(before, Palette.RED, 2);
    game.controls.set(0, new PlayerInput(0f, 0f, PlayerInput.BUTTON_TETHER, Float.NaN));
    game.frames(1);
    game.controls.set(0, PlayerInput.NONE);
    game.frames(1);
    List<DrawList.Shape> slack = scene(game);
    assertEquals(slackBefore + 1, count(slack, Palette.WHITE, 9), "hooked 50 e off: it sags");
    game.controls.set(0, new PlayerInput(0f, 1f, 0, Float.NaN));
    game.frames(40);
    List<DrawList.Shape> taut = scene(game);
    long straight =
        count(taut, Palette.WHITE, 2)
            + count(taut, Palette.YELLOW, 2)
            + count(taut, Palette.RED, 2);
    assertEquals(straightBefore + 1, straight, "pulling, it is a straight line");
    assertEquals(slackBefore, count(taut, Palette.WHITE, 9), "and no longer sags");
  }
}
