package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.force2dev.fysix2.clientcore.api.Action;
import net.force2dev.fysix2.clientcore.internal.DuelRecording;
import net.force2dev.fysix2.clientcore.internal.GameData;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The four ship classes in the game (docs/adr/0080): each is offered from the start with all its
 * equipment, flown with its own weapons and display, and recorded.
 */
class ClassesGameTest {

  private static final Path ASSETS = Path.of("..", "assets");

  private static ShipDef ship(String path) throws IOException {
    try (InputStream in = Files.newInputStream(ASSETS.resolve(path))) {
      return Formats.readShip(in, path);
    }
  }

  private static List<String> hud(GameSessionTest.Game game) {
    List<String> shown = new ArrayList<>();
    for (var pane : game.session.panes(1280, 720)) {
      for (var block : pane.hud()) {
        shown.addAll(block.lines());
      }
    }
    return shown;
  }

  @Test
  @Krav({"FX_R13.10", "FX_R03.04", "FX_R06.04"})
  void everyClassWithEveryPieceOfEquipmentAndEveryWeaponIsOfferedFromTheStart() throws IOException {
    // A game with no profile and no progress: what the setup offers is open to anyone.
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.press("Enter");
    game.selectNth("   skepp och utrustning", 1);
    assertEquals("jagare, efterbrännare", game.menu().rows().get(game.menu().selected()).value());
    Set<String> offered = new LinkedHashSet<>();
    Set<String> rounds = new LinkedHashSet<>();
    for (int press = 0; press < 20; press++) {
      offered.add(game.menu().rows().get(game.menu().selected()).value());
      rounds.add(game.menu().rows().get(game.menu().selected() + 1).label().trim());
      game.press("Right");
    }
    assertEquals("jagare, efterbrännare", game.menu().rows().get(game.menu().selected()).value());
    List<String> expected = new ArrayList<>();
    for (String ship : List.of("jagare", "spanare", "bombare", "försvarare")) {
      for (String item :
          List.of("efterbrännare", "broms", "hopp", "sköldstöt", "ingen utrustning")) {
        expected.add(ship + ", " + item);
      }
    }
    assertEquals(expected, List.copyOf(offered), "four classes, each with all its equipment");
    assertEquals(List.of("bomber", "missiler", "minor"), List.copyOf(rounds));
    // The classes offered carry every weapon the game has, but the shrapnel of an explosion.
    Set<String> carried = new LinkedHashSet<>();
    for (String path : GameData.CLASSES) {
      carried.addAll(ship(path).weapons());
    }
    Set<String> weapons = new LinkedHashSet<>();
    try (var files = Files.list(ASSETS.resolve("data/weapons"))) {
      for (Path file : files.sorted().toList()) {
        String id = file.getFileName().toString().replace(".json", "");
        if (!id.equals("shrapnel")) {
          weapons.add(id);
        }
      }
    }
    assertEquals(weapons, Set.copyOf(carried));
    // The race offers the same classes (FX_R09.01.02).
    game.select("Läge");
    game.press("Right");
    assertEquals("Lopp", game.value("Läge"));
    game.selectNth("   skepp och utrustning", 1);
    for (int press = 0; press < 5; press++) {
      game.press("Right");
    }
    assertEquals("spanare, efterbrännare", game.menu().rows().get(game.menu().selected()).value());
  }

  @Test
  @Krav("FX_R03.04")
  void eachClassStartsADuelWithItsOwnOutlineAndWeaponsInTheDisplay() throws IOException {
    String[] names = {"jagare", "spanare", "bombare", "försvarare"};
    String[] guns = {"Kanon (energi)", "Spridare (energi)", "Raket (energi)", "Laser (energi)"};
    String[] seconds = {"Bomber 4", "Missiler 6", "Minor 2", "Bomber 4"};
    for (int c = 0; c < 4; c++) {
      GameSessionTest.Game game = new GameSessionTest.Game();
      game.press("Enter");
      game.selectNth("   skepp och utrustning", 1);
      for (int press = 0; press < 5 * c; press++) {
        game.press("Right");
      }
      assertEquals(
          names[c] + ", efterbrännare", game.menu().rows().get(game.menu().selected()).value());
      game.select("Starta");
      game.press("Enter");
      ShipDef ship = ship(GameData.CLASSES.get(c));
      assertEquals(ship.radius(), game.session.view().ship(0).radius(), 1e-9, names[c]);
      List<String> shown = hud(game);
      final int k = c;
      assertTrue(shown.stream().anyMatch(l -> l.endsWith(guns[k])), shown.toString());
      assertTrue(shown.contains("Efterbrännare   " + seconds[c]), shown.toString());
    }
  }

  @Test
  @Krav("FX_R03.04")
  void aBomberIsFlownWithItsOwnWeaponsAndDisplayAndRecordedAsABomber() throws IOException {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.press("Enter");
    game.selectNth("Spelare 2", 1);
    game.press("Right");
    game.selectNth("   liv", 1);
    game.press("Left");
    game.press("Left");
    game.selectNth("   skepp och utrustning", 1);
    for (int press = 0; press < 10; press++) {
      game.press("Right");
    }
    assertEquals("bombare, efterbrännare", game.menu().rows().get(game.menu().selected()).value());
    game.select("Starta");
    game.press("Enter");
    ShipDef bomber = ship("data/ships/bomber.json");
    assertEquals(bomber.radius(), game.session.view().ship(0).radius(), 1e-9);
    List<String> shown = hud(game);
    assertTrue(shown.stream().anyMatch(l -> l.endsWith("Raket (energi)")), shown.toString());
    assertTrue(shown.contains("Efterbrännare   Minor 2"), shown.toString());
    // The bot in seat 2 flies the fighter with its cannon and bombs.
    assertTrue(shown.contains("Efterbrännare   Bomber 4"), shown.toString());
    // The fire button sends a rocket.
    String fire = game.session.input().keyFor(0, Action.FIRE);
    game.session.input().keyDown(fire);
    game.session.frame(GameSessionTest.FRAME);
    game.session.input().keyUp(fire);
    boolean rocket = false;
    for (int s = 0; s < game.session.view().shotCount(); s++) {
      rocket |= game.session.view().shot(s).weaponId().equals("rocket");
    }
    assertTrue(rocket, "a rocket in flight");
    game.playUntilResults(300);
    var recorded = game.recordings.get(0);
    assertTrue(recorded.header().setup().contains(":person:bomber "), recorded.header().setup());
    assertTrue(recorded.header().setup().endsWith(":easy:fighter"), recorded.header().setup());
    assertEquals(
        recorded.endHash(),
        DuelRecording.play(GameSessionTest.data(java.util.Map.of()), "test-build", recorded),
        "it plays back as a bomber");
  }
}
