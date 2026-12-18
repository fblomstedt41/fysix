package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.Action;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.EditorSession.Command;
import net.force2dev.fysix2.clientcore.api.EditorSession.Kind;
import net.force2dev.fysix2.clientcore.api.EditorSession.Tool;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The editor's ship tool (FX_R11.20, docs/adr/0118): a ship class started from one of the game's,
 * its outline and values changed in the panel, drawn large on the canvas, checked by the format,
 * saved among the player's own files, flown in a test play, and offered in the setup beside the
 * game's classes; and the player's own class files the game cannot take, named in the main menu.
 */
class EditorShipTest {

  private static final String PIL = "skepp/pil.json";

  private static EditorSession.PropertyRow row(EditorSession editor, String path) {
    return EditorSessionTest.row(editor, path);
  }

  private static boolean has(EditorSession editor, String path) {
    return editor.properties().stream().anyMatch(row -> row.path().equals(path));
  }

  private static void press(EditorSession editor, String path) {
    EditorMissionTest.press(editor, path);
  }

  private static EditorSession.Button tool(EditorSession editor, Tool tool) {
    return editor.tools().get(List.of(Tool.values()).indexOf(tool));
  }

  private static List<String> problems(EditorSession editor) {
    List<String> lines = new ArrayList<>();
    editor.problems().forEach(line -> lines.add(line.text()));
    return lines;
  }

  /** Chooses the class to start from by the word the page shows it by. */
  private static void startFrom(EditorSession editor, String word) {
    List<String> choices = row(editor, "shipPage.from").choices();
    assertTrue(choices.contains(word), word + " among " + choices);
    editor.choose("shipPage.from", choices.indexOf(word));
  }

  /** The corners of the class as the page shows them. */
  private static List<Point> corners(EditorSession editor) {
    List<Point> corners = new ArrayList<>();
    for (int c = 0; has(editor, "shape." + c + ".x"); c++) {
      corners.add(
          new Point(
              Double.parseDouble(row(editor, "shape." + c + ".x").value()),
              Double.parseDouble(row(editor, "shape." + c + ".y").value())));
    }
    return corners;
  }

  private static ShipDef saved(MemoryHome home, String path) {
    byte[] file = home.files.get(path);
    assertNotNull(file, path + " among " + home.files.keySet());
    return Formats.readShip(new ByteArrayInputStream(file), path);
  }

  private static ShipDef shipped(String id) {
    String path = "data/ships/" + id + ".json";
    return Formats.readShip(new ByteArrayInputStream(GameSessionTest.file(Map.of(), path)), path);
  }

  /**
   * The arrow: Pil, built from the bomber in the panel, its nose drawn out, a corner added and
   * moved, and some values changed; not saved.
   */
  private static EditorSession buildPil(GameSessionTest.Game game) {
    EditorSession editor = game.session.editor();
    new EditorHand(editor).key(",");
    startFrom(editor, "bombare");
    editor.enter("id", "pil");
    editor.enter("radius", "9");
    editor.enter("engineForce", "3500");
    editor.enter("turnRate", "250");
    editor.enter("shape.0.x", "13");
    press(editor, "shape.0.add");
    editor.enter("shape.1.x", "9");
    return editor;
  }

  /** The speed along its nose a test play's ship has after thrust is held, from rest. */
  private static double speedAfterThrust(GameSessionTest.Game game) {
    String thrust = game.session.input().keyFor(0, Action.THRUST);
    double before = game.session.view().ship(0).velocityX();
    game.session.input().keyDown(thrust);
    for (int f = 0; f < 30; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    game.session.input().keyUp(thrust);
    return game.session.view().ship(0).velocityX() - before;
  }

  @Test
  @Krav("FX_R11.20")
  void aShipIsBuiltInThePanelSavedAmongTheOwnFilesAndFlownInATestPlay() {
    GameSessionTest.Game game = EditorCampaignTest.inEditor(new MemoryHome());
    EditorSession editor = game.session.editor();
    new EditorHand(editor).key(",");
    assertTrue(tool(editor, Tool.SHIP).active(), "the key , takes the ship tool");
    assertEquals("Skepp", tool(editor, Tool.SHIP).label());
    assertEquals(",", tool(editor, Tool.SHIP).shortcut());

    // A class to build is in hand: the fighter's, under a name of its own.
    assertEquals("Skepp: mitt-skepp", editor.propertiesTitle());
    assertEquals("Editor: skeppet mitt-skepp, inte sparat", editor.title());
    EditorSession.PropertyRow from = row(editor, "shipPage.from");
    assertEquals(Kind.CHOICE, from.kind());
    assertEquals("jagare", from.value());
    assertEquals(List.of(false, true, false, false, false), from.chosen(), "the list shows it");
    assertEquals(
        List.of("välj klass", "jagare", "spanare", "bombare", "försvarare"), from.choices());
    assertEquals(shipped("fighter").shape(), corners(editor));

    // Started from the bomber: its outline and values.
    startFrom(editor, "bombare");
    ShipDef bomber = shipped("bomber");
    assertEquals("bombare", row(editor, "shipPage.from").value());
    assertTrue(row(editor, "shipPage.from").chosen().get(3));
    assertEquals(bomber.shape(), corners(editor));
    assertEquals(Kind.TEXT, row(editor, "id").kind());
    assertEquals("Namn", row(editor, "id").label());
    EditorSession.PropertyRow radius = row(editor, "radius");
    assertEquals(Kind.NUMBER, radius.kind());
    assertEquals("Radie", radius.label());
    assertEquals("8", radius.value());
    assertEquals("e", radius.unit());
    assertEquals("Massa", row(editor, "mass").label());
    assertEquals("massenheter", row(editor, "mass").unit());
    assertEquals("Motorkraft", row(editor, "engineForce").label());
    assertEquals("massa·e/s²", row(editor, "engineForce").unit());
    assertEquals("Svängfart", row(editor, "turnRate").label());
    assertEquals("°/s", row(editor, "turnRate").unit());
    assertEquals("Skrov", row(editor, "hull").label());
    assertEquals("poäng", row(editor, "hull").unit());
    assertEquals("Sköld", row(editor, "shield").label());
    assertEquals("s", row(editor, "shieldDelay").unit());
    assertEquals("poäng/s", row(editor, "shieldRate").unit());
    assertEquals("Hörn 1: x", row(editor, "shape.0.x").label());
    assertEquals("e", row(editor, "shape.0.y").unit());
    assertEquals("Hörn 1: Lägg till hörn efter", row(editor, "shape.0.add").label());
    assertEquals("Hörn 8: Ta bort", row(editor, "shape.7.remove").label());

    // Built: named, its nose drawn out, a corner added after the first and moved, values set.
    editor.enter("id", "pil");
    editor.enter("radius", "9");
    editor.enter("engineForce", "3500");
    editor.enter("turnRate", "250");
    editor.enter("shape.0.x", "13");
    press(editor, "shape.0.add");
    assertEquals(new Point(8, 1.5), corners(editor).get(1), "halfway along the side");
    editor.enter("shape.1.y", "1,5");
    editor.enter("shape.1.x", "9");
    assertEquals(9, corners(editor).size());
    assertEquals(new Point(9, 1.5), corners(editor).get(1));
    // One more, removed again.
    press(editor, "shape.4.add");
    press(editor, "shape.5.remove");
    assertEquals(9, corners(editor).size());
    assertEquals("Skepp: pil", editor.propertiesTitle());
    assertEquals("Editor: skeppet pil, inte sparat (ändrat)", editor.title());
    assertEquals(List.of("Inga fel."), problems(editor));

    // The canvas shows the ship, not the level: its outline, corner by corner.
    DrawList canvas = editor.canvas(800, 600);
    List<DrawList.Polyline> outlines = new ArrayList<>();
    List<DrawList.Disc> circles = new ArrayList<>();
    for (DrawList.Shape shape : canvas.shapes()) {
      if (shape instanceof DrawList.Polyline line && line.closed()) {
        outlines.add(line);
      }
      if (shape instanceof DrawList.Disc disc && !disc.filled()) {
        circles.add(disc);
      }
    }
    assertEquals(1, outlines.size(), "one outline and no wall of the level");
    assertEquals(9, outlines.get(0).size());
    assertEquals(2, circles.size(), "the radius and the reach");
    assertEquals(1.5, circles.get(0).radius() / circles.get(1).radius(), 1e-6);
    float perE = circles.get(1).radius() / 9;
    assertEquals(400 + 13 * perE, outlines.get(0).x(0), 1e-3, "the nose along +x from the middle");
    assertEquals(300, outlines.get(0).y(0), 1e-3);

    // Saved among the player's own files under its name, through the format.
    press(editor, "shipPage.save");
    assertEquals("Skeppet är sparat som " + PIL + ".", editor.status());
    assertEquals(PIL, row(editor, "shipPage.file").value());
    assertEquals("Editor: skeppet pil, " + PIL, editor.title());
    ShipDef pil = saved(game.home, PIL);
    assertEquals("pil", pil.id());
    assertEquals(FormatVersion.SHIP, pil.formatVersion());
    assertEquals(9, pil.radius());
    assertEquals(3500, pil.engineForce());
    assertEquals(250, pil.turnRate());
    assertEquals(new Point(13, 0), pil.shape().get(0));
    assertEquals(new Point(9, 1.5), pil.shape().get(1));
    assertEquals(bomber.weapons(), pil.weapons(), "the bomber's weapons kept");
    assertEquals(bomber.mass(), pil.mass());

    // F5 flies it on the level in hand: its radius, its weapons, its engine.
    new EditorHand(editor).key("F5");
    game.session.frame(GameSessionTest.FRAME);
    assertNull(game.session.editor(), "in the test play");
    assertEquals(9, game.session.view().ship(0).radius(), 1e-9);
    assertTrue(
        ClassesGameTest.hud(game).stream().anyMatch(l -> l.endsWith("Raket (energi)")),
        ClassesGameTest.hud(game).toString());
    double slow = speedAfterThrust(game);
    game.press("Escape");
    editor = game.session.editor();
    assertNotNull(editor, "back in the editor");
    assertTrue(tool(editor, Tool.SHIP).active(), "with the ship tool in hand");
    // Twice the engine: twice the speed from rest, in the empty space by the first start point.
    editor.enter("engineForce", "7000");
    editor.command(Command.TEST_PLAY);
    game.session.frame(GameSessionTest.FRAME);
    double fast = speedAfterThrust(game);
    assertTrue(slow > 10, "it moves: " + slow);
    assertEquals(2, fast / slow, 0.01, slow + " and " + fast);
    game.press("Escape");
  }

  @Test
  @Krav("FX_R11.20")
  void undoNewAndLeavingAreTheShipsWhileTheToolIsInHand() {
    GameSessionTest.Game game = EditorCampaignTest.inEditor(new MemoryHome());
    EditorSession editor = buildPil(game);
    assertTrue(EditorSessionTest.button(editor, Command.UNDO).enabled(), "the ship's steps");
    // Undo takes the ship's steps back, one by one; the level is not touched.
    var level = editor.level();
    editor.command(Command.UNDO);
    assertEquals(new Point(8, 1.5), corners(editor).get(1));
    editor.command(Command.UNDO);
    assertEquals(8, corners(editor).size());
    editor.command(Command.REDO);
    assertEquals(9, corners(editor).size());
    assertEquals(level, editor.level());
    // The level's Undo with another tool in hand: the level has nothing to undo.
    editor.tool(Tool.SELECT);
    assertFalse(EditorSessionTest.button(editor, Command.UNDO).enabled());
    editor.tool(Tool.SHIP);
    assertEquals("Skepp: pil", editor.propertiesTitle(), "the class stays in hand");

    // A new ship over one with changes: warned once, then let go.
    press(editor, "shipPage.new");
    assertEquals(
        "Skeppet har ändringar som inte är sparade. Välj igen för att släppa dem.",
        editor.status());
    assertEquals("Skepp: pil", editor.propertiesTitle());
    press(editor, "shipPage.new");
    assertEquals("Skepp: mitt-skepp", editor.propertiesTitle());
    assertEquals("jagare", row(editor, "shipPage.from").value());

    // Leaving the editor with changes not saved: warned once.
    editor.enter("hull", "200");
    editor.command(Command.LEAVE);
    assertEquals(
        "Skeppet har ändringar som inte är sparade. Välj igen för att släppa dem.",
        editor.status());
    game.session.frame(GameSessionTest.FRAME);
    assertNotNull(game.session.editor());
    editor.command(Command.LEAVE);
    game.session.frame(GameSessionTest.FRAME);
    assertNull(game.session.editor(), "the second time it leaves");
    assertFalse(game.home.files.keySet().stream().anyMatch(f -> f.startsWith("skepp/")));
  }

  @Test
  @Krav("FX_R11.20")
  void aFaultyOutlineIsListedInTheFormatsWordsAndIsNeitherSavedNorFlown() {
    GameSessionTest.Game game = EditorCampaignTest.inEditor(new MemoryHome());
    EditorSession editor = buildPil(game);
    // A corner beyond one and a half radii.
    editor.enter("shape.0.x", "20");
    String reach = "shape[0]: 20.0 e from the centre, more than 1.5 times the radius 9.0 e";
    assertEquals("Fel: " + reach, problems(editor).get(0));
    press(editor, "shipPage.save");
    assertEquals("Skeppet kan inte sparas: " + reach, editor.status());
    assertFalse(game.home.files.containsKey(PIL), "nothing written");
    editor.command(Command.TEST_PLAY);
    game.session.frame(GameSessionTest.FRAME);
    assertNotNull(game.session.editor(), "no test play");
    assertEquals("Skeppet kan inte provflygas: " + reach, editor.status());
    // The corner beyond the reach is marked red on the canvas.
    assertTrue(
        editor.canvas(800, 600).shapes().stream()
            .anyMatch(
                s -> s instanceof DrawList.Disc d && d.filled() && d.colour() == Palette.RED));

    // Two sides that cross: the nose drawn back through the ship.
    editor.enter("shape.0.x", "-12");
    assertEquals(List.of("Fel: shape: sides 0 and 4 cross"), problems(editor).subList(0, 1));
    press(editor, "shipPage.save");
    assertFalse(game.home.files.containsKey(PIL), "nothing written");
    // A name that makes no file, and one of the game's classes' names.
    editor.command(Command.UNDO);
    editor.command(Command.UNDO);
    assertEquals(List.of("Inga fel."), problems(editor));
    editor.enter("id", "");
    assertEquals(List.of("Fel: id: must not be empty"), problems(editor).subList(0, 1));
    editor.enter("id", "!?");
    press(editor, "shipPage.save");
    assertEquals(
        "Ge skeppet ett namn med en bokstav eller siffra; det ger filens namn.", editor.status());
    editor.enter("id", "bomber");
    press(editor, "shipPage.save");
    assertEquals("En av spelets klasser heter bomber. Ge skeppet ett annat namn.", editor.status());
    assertFalse(game.home.files.keySet().stream().anyMatch(f -> f.startsWith("skepp/")));
  }

  @Test
  @Krav("FX_R11.20")
  void anOwnShipIsOfferedInTheSetupChosenAndFlownInADuelAndInTheNextGame() {
    MemoryHome home = new MemoryHome();
    GameSessionTest.Game game = EditorCampaignTest.inEditor(home);
    EditorSession editor = buildPil(game);
    press(editor, "shipPage.save");
    assertTrue(home.files.containsKey(PIL));
    editor.command(Command.LEAVE);
    game.session.frame(GameSessionTest.FRAME);
    assertNull(game.session.editor());
    flyPil(game);

    // A game opened again on the same files offers it too.
    GameSessionTest.Game next =
        new GameSessionTest.Game(
            Map.of(), InputMapperTest.shipped(), System.getLogger("test"), home);
    assertEquals(List.of(), next.menu().lines(), "nothing to tell of the player's files");
    flyPil(next);
  }

  /** Chooses Pil for player 1 in the duel's setup after the game's classes, and flies it. */
  private static void flyPil(GameSessionTest.Game game) {
    game.select("Spela");
    game.press("Enter");
    game.selectNth("   skepp och utrustning", 1);
    // Four classes of the game's, each with its four pieces of equipment and none.
    for (int press = 0; press < 20; press++) {
      game.press("Right");
    }
    assertEquals(
        "pil (egen), efterbrännare", game.menu().rows().get(game.menu().selected()).value());
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    assertEquals(9, game.session.view().ship(0).radius(), 1e-9);
    List<String> shown = ClassesGameTest.hud(game);
    assertTrue(shown.stream().anyMatch(l -> l.endsWith("Raket (energi)")), shown.toString());
    double x = game.session.view().ship(0).x();
    double y = game.session.view().ship(0).y();
    String thrust = game.session.input().keyFor(0, Action.THRUST);
    game.session.input().keyDown(thrust);
    for (int f = 0; f < 60; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    game.session.input().keyUp(thrust);
    assertTrue(
        Math.hypot(game.session.view().ship(0).x() - x, game.session.view().ship(0).y() - y) > 10,
        "it flies");
  }

  /** A ship file as the editor would save it: a game's class under another name. */
  private static byte[] shipFile(String from, String id) {
    ShipDef ship = shipped(from);
    ShipDef renamed =
        new ShipDef(
            FormatVersion.SHIP,
            id,
            ship.shape(),
            ship.radius(),
            ship.mass(),
            ship.engineForce(),
            ship.turnRate(),
            ship.hull(),
            ship.shield(),
            ship.shieldDelay(),
            ship.shieldRate(),
            ship.energy(),
            ship.energyRate(),
            ship.fuel(),
            ship.fuelMass(),
            ship.weapons(),
            ship.equipment(),
            ship.magazines(),
            ship.mother(),
            ship.sideThrusters());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    if (ship.mother() == null) {
      Formats.writeShip(renamed, out);
      return out.toByteArray();
    }
    // A mother ship: its file as the game ships it, under the other name.
    String text =
        new String(
            GameSessionTest.file(Map.of(), "data/ships/" + from + ".json"), StandardCharsets.UTF_8);
    return text.replaceFirst("\"id\"\\s*:\\s*\"[^\"]*\"", "\"id\" : \"" + id + "\"")
        .getBytes(StandardCharsets.UTF_8);
  }

  @Test
  @Krav({"FX_R11.20", "FX_R19.10"})
  void ownShipFilesTheGameCannotTakeAreNamedInTheMainMenuAndTheGameGoesOn() {
    MemoryHome home = new MemoryHome();
    home.files.put("skepp/a-trasig.json", "{".getBytes(StandardCharsets.UTF_8));
    home.files.put("skepp/b-jagare.json", shipFile("scout", "fighter"));
    home.files.put("skepp/c-moder.json", shipFile("enemy-carrier", "moder"));
    home.files.put("skepp/d-pil.json", shipFile("bomber", "pil"));
    home.files.put("skepp/e-pil.json", shipFile("scout", "pil"));
    home.files.put("skepp/f-anteckning.txt", new byte[] {1});
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    GameSessionTest.Game game = new GameSessionTest.Game(Map.of(), null, log, home);
    assertEquals("Fysix 2", game.menu().title(), "the game opens");
    String notices = String.join(" ", game.menu().lines());
    for (String expected :
        List.of(
            "Ett eget skepp gick inte att läsa: skepp/a-trasig.json",
            "Ett eget skepp gick inte att läsa: skepp/b-jagare.json: id: 'fighter' is the name of"
                + " a class of the game's",
            "Ett eget skepp gick inte att läsa: skepp/c-moder.json: mother: a mother ship is not"
                + " flown by a player",
            "Ett eget skepp gick inte att läsa: skepp/e-pil.json: id: 'pil' is the name of another"
                + " class of your own")) {
      assertTrue(notices.contains(expected), expected + " in " + notices);
    }
    assertEquals(4, log.count("WARNING ett eget skepp gick inte att läsa"), log.lines.toString());
    assertTrue(home.files.containsKey("skepp/a-trasig.json"), "the player's file is left alone");
    // The whole one is offered after the game's, and no other.
    game.press("Enter");
    game.selectNth("   skepp och utrustning", 1);
    for (int press = 0; press < 20; press++) {
      game.press("Right");
    }
    assertEquals(
        "pil (egen), efterbrännare", game.menu().rows().get(game.menu().selected()).value());
    for (int press = 0; press < 5; press++) {
      game.press("Right");
    }
    assertEquals("jagare, efterbrännare", game.menu().rows().get(game.menu().selected()).value());
  }
}
