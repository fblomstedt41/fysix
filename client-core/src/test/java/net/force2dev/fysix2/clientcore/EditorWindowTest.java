package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.EditorSession.Command;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** The editor's window, worked with the mouse and the keys as a player works it (FX_R11). */
class EditorWindowTest {

  private static final double FRAME = 1.0 / 60;

  /** The line of the object list of the object whose name begins so. */
  private static int objectNamed(EditorSession editor, String text) {
    List<EditorSession.ListRow> rows = editor.objects();
    for (int i = 0; i < rows.size(); i++) {
      if (rows.get(i).text().startsWith(text)) {
        return i;
      }
    }
    throw new AssertionError("no " + text + " in " + rows);
  }

  @Test
  @Krav({"FX_R01.05", "FX_R11.02", "FX_R11.03", "FX_R11.04", "FX_R11.06"})
  void aLevelBuiltWithTheMouseAndKeysIsSavedAsOwnAndPlayedFromTheGamesMenu() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorSession editor = game.session.editor();
    EditorHand hand = new EditorHand(editor);
    // A planet in the middle, made larger in the panel.
    hand.key("B");
    hand.click(3000, 2000);
    editor.enter("radius", "250");
    editor.enter("slingBonus", "0,2");
    // A wall, drawn corner by corner and finished with Enter.
    hand.key("W");
    hand.click(500, 3500);
    hand.click(1500, 3500);
    hand.click(1000, 3900);
    hand.key("Enter");
    hand.key("Escape");
    hand.key("Escape");
    assertEquals("Egenskaper: Banan", editor.propertiesTitle(), "nothing chosen: the level");
    editor.enter("name", "Min bana");
    editor.enter("builder", "Fredrik");
    assertEquals(List.of("Inga fel."), editor.problems().stream().map(r -> r.text()).toList());
    editor.saveAsOwn("Min bana");
    assertTrue(
        game.home.files.containsKey("banor/min-bana.json"), game.home.files.keySet().toString());
    assertEquals("Sparad som banor/min-bana.json. Spelet erbjuder den nu.", editor.status());
    LevelDef built = editor.level();
    assertEquals(1, built.walls().size());
    assertEquals(250, built.bodies().get(0).radius());

    hand.key("Escape");
    game.session.frame(FRAME);
    assertNull(game.session.editor(), "the editor is left");
    game.press("Enter");
    game.select("Bana");
    for (int i = 0; i < 20 && !game.value("Bana").startsWith("Min bana"); i++) {
      game.press("Right");
    }
    assertEquals("Min bana (egen)", game.value("Bana"), "the game offers the level at once");
    game.select("Starta");
    game.press("Enter");
    for (int f = 0; f < 120; f++) {
      game.session.frame(FRAME);
    }
    assertTrue(game.session.matchVisible());
    assertEquals(1, game.session.view().bodyCount());
    assertEquals(250, game.session.view().body(0).radius());
  }

  @Test
  @Krav({"FX_R11.26", "FX_R11.02", "FX_R11.15", "FX_R09.11"})
  void everyShippedLevelOpensInTheEditorAndIsSavedAsOwn() throws java.io.IOException {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorSession editor = game.session.editor();
    List<String> shipped = editor.levels();
    assertEquals(
        21,
        shipped.size(),
        "seventeen for the menu, the flight lab's, the test campaign's two missions, and the"
            + " campaign");
    assertEquals("missions/prov.json (uppdrag)", shipped.get(18));
    assertEquals("missions/provflygning.json (uppdrag)", shipped.get(19));
    for (int i = 0; i < 18; i++) {
      editor.open(i);
      String path = shipped.get(i);
      LevelDef file = Formats.readLevel(new ByteArrayInputStream(ClientFixtures.asset(path)), path);
      assertEquals(file, editor.level(), path);
      editor.saveAsOwn("kopia " + i);
      assertTrue(
          editor.status().startsWith("Sparad som banor/kopia-" + i + ".json"), editor.status());
    }
    List<String> all = editor.levels();
    assertEquals(39, all.size());
    // The tests' game has the test campaign under the shipped campaign's path (docs/adr/0073).
    assertEquals(
        GameSessionTest.SHIPPED_CAMPAIGN + " (kampanj)",
        all.get(38),
        "the campaigns after the missions");
    assertEquals("banor/kopia-0.json (egen)", all.get(18));
    assertEquals("missions/prov.json (uppdrag)", all.get(36), "the missions after the levels");
    editor.open(18);
    LevelDef first =
        Formats.readLevel(new ByteArrayInputStream(ClientFixtures.asset(shipped.get(0))), "x");
    assertEquals(first, editor.level(), "one's own copy is the same level");
  }

  @Test
  @Krav({"FX_R11.04", "FX_R11.05", "FX_R11.06"})
  void objectsArePlacedMovedTurnedScaledCopiedAndDeletedWithTheMouseAndUndoneByKey() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    LevelDef fresh = editor.level();
    hand.key("S");
    hand.click(2000, 1000);
    SpawnDef placed = editor.level().spawns().get(4);
    assertEquals(new SpawnDef(2000, 1000, 0), placed);
    hand.key("V");
    hand.drag(2000, 1000, 2400, 1200);
    assertEquals(
        new Point(2400, 1200),
        new Point(editor.level().spawns().get(4).x(), editor.level().spawns().get(4).y()));
    hand.key("R");
    hand.drag(2600, 1200, 2400, 1400);
    assertEquals(90, editor.level().spawns().get(4).headingDegrees(), 1e-9, "a quarter turn");
    hand.key("B");
    hand.click(4000, 3000);
    hand.key("E");
    hand.drag(4100, 3000, 4200, 3000);
    assertEquals(400, editor.level().bodies().get(0).radius(), 1e-9, "twice as large");
    hand.control("D");
    assertEquals(2, editor.level().bodies().size(), "Ctrl+D copied the planet");
    hand.key("Delete");
    assertEquals(1, editor.level().bodies().size(), "Delete removed the copy");
    // Several at once: a box round two start points, then both moved.
    hand.key("V");
    hand.key("Escape");
    hand.drag(2800, 500, 5200, 2200);
    assertEquals(2, editor.objects().stream().filter(EditorSession.ListRow::selected).count());
    assertEquals("2 föremål valda", editor.propertiesTitle());
    hand.drag(5000, 2000, 5000, 2100);
    assertEquals(2100, editor.level().spawns().get(1).y(), 1e-9);
    assertEquals(800, editor.level().spawns().get(2).y(), 1e-9, "the other moved along");
    // Every one of these was a step, and Ctrl+Z takes them all back.
    for (int i = 0; i < 8; i++) {
      hand.control("Z");
    }
    assertEquals(fresh, editor.level());
    assertFalse(EditorSessionTest.button(editor, Command.UNDO).enabled());
  }

  @Test
  @Krav("FX_R11.03")
  void aWallsCornersAreDrawnOnTheGridAndMovedAddedAndRemovedWithTheMouse() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    hand.key("W");
    hand.click(512, 488);
    hand.click(1490, 520);
    hand.key("Enter");
    assertEquals("En polygon behöver minst tre hörn.", editor.status());
    hand.click(1000, 1100);
    hand.key("Enter");
    WallDef wall = editor.level().walls().get(0);
    assertEquals(new Point(500, 500), wall.points().get(0), "fastened to the grid");
    assertEquals(new Point(1500, 500), wall.points().get(1), "and the side to a step of angle");
    hand.key("V");
    hand.drag(500, 500, 600, 400);
    assertEquals(new Point(600, 400), editor.level().walls().get(0).points().get(0));
    hand.rightClick(1050, 450);
    assertEquals(4, editor.level().walls().get(0).points().size(), "a corner added on a side");
    hand.rightClick(600, 400);
    assertEquals(3, editor.level().walls().get(0).points().size(), "a corner removed");
    // The material is chosen in the panel.
    editor.enter("material.damage", "3");
    assertEquals(3, editor.level().walls().get(0).material().damage());
    assertEquals("gånger", EditorSessionTest.row(editor, "material.damage").unit());
    // Without fastening, a corner goes where it is put.
    hand.key("N");
    hand.key("W");
    hand.click(3012, 3012);
    hand.click(3512, 3020);
    hand.click(3300, 3400);
    hand.key("Enter");
    assertEquals(3012, editor.level().walls().get(1).points().get(0).x(), 0.5);
  }

  @Test
  @Krav("FX_R11.02")
  void aNewLevelSavedAsOwnTakesTheNameTypedAndTheSetupKeepsItsChoices() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.press("Enter");
    game.select("Regler");
    game.press("Right");
    assertEquals("Klassisk", game.value("Regler"));
    game.press("Escape");
    game.select("Editor");
    game.press("Enter");
    EditorSession editor = game.session.editor();
    editor.saveAsOwn("Min första");
    assertEquals("Min första", editor.level().name(), "not \"New level\"");
    new EditorHand(editor).key("Escape");
    game.session.frame(FRAME);
    game.press("Enter");
    assertEquals("Klassisk", game.value("Regler"), "saving a level kept the setup's choices");
  }

  @Test
  @Krav("FX_R11.17")
  void theOverviewMapHasABackgroundOfItsOwnAndAFittedLevelLiesClearOfIt() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    var map = editor.overview(200, 130).shapes();
    assertTrue(
        map.get(0) instanceof DrawList.Dot d
            && d.colour() == Palette.BACKGROUND
            && d.strength() == 1f,
        "the map hides the canvas under it");
    new EditorHand(editor).key("Home");
    // The fitted level's lower left corner, and so all of it, lies above the map's band.
    float[] corner = fieldCorner(editor);
    assertTrue(corner[1] >= 130 - 1e-3, "the level's lower edge clear of the map: " + corner[1]);
  }

  @Test
  @Krav({"FX_R11.17", "FX_R11.10"})
  void theViewPansZoomsAndFollowsTheOverviewAndTheShortcutsChooseTools() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    // The window draws the overview map before the canvas, and the level is fitted clear of it.
    editor.overview(200, 130);
    hand.key("Home");
    float[] start = fieldCorner(editor);
    hand.key("Right");
    float[] panned = fieldCorner(editor);
    assertTrue(panned[0] < start[0], "the view moved right, the level left");
    editor.pointerMoved(640, 360);
    editor.scrolled(-1);
    float[] zoomed = fieldCorner(editor);
    assertTrue(Math.abs(zoomed[0] - 640) > Math.abs(panned[0] - 640), "zoomed in about the mouse");
    // The level lies in the map's middle, as large as the map lets it be.
    LevelDef level = editor.level();
    double map = Math.min(200 / level.width(), 130 / level.height());
    float left = (float) (100 - level.width() / 2 * map);
    float right = (float) (100 + level.width() / 2 * map);
    float bottom = (float) (65 - level.height() / 2 * map);
    editor.overviewClicked(left, bottom, 200, 130);
    float[] corner = fieldCorner(editor);
    assertEquals(640, corner[0], 1, "the overview put the level's corner in the middle");
    editor.overviewClicked(right, bottom, 200, 130);
    float[] across = fieldCorner(editor);
    assertEquals(360, across[1], 1, "the map's lower right: the level's lower edge in the middle");
    assertTrue(across[0] < 0, "and its left edge far to the left: " + across[0]);
    assertFalse(editor.overview(200, 130).shapes().isEmpty());
    hand.key("Home");
    assertEquals(start[0], fieldCorner(editor)[0], 1e-3);
    // Every tool has its key.
    for (EditorSession.Tool tool : EditorSession.Tool.values()) {
      EditorSession.Button button =
          editor.tools().get(List.of(EditorSession.Tool.values()).indexOf(tool));
      editor.key(button.shortcut(), false, false);
      assertTrue(
          editor.tools().get(List.of(EditorSession.Tool.values()).indexOf(tool)).active(),
          tool.toString());
    }
    // The mirror: M steps to left and right, and a start point placed gets its image.
    hand.key("Escape");
    hand.key("M");
    assertEquals("Spegel: vänster och höger", editor.status());
    hand.key("S");
    int before = editor.level().spawns().size();
    hand.click(1000, 400);
    List<SpawnDef> spawns = editor.level().spawns();
    assertEquals(before + 2, spawns.size(), "the start point and its image");
    SpawnDef placed = spawns.get(spawns.size() - 2);
    SpawnDef image = spawns.get(spawns.size() - 1);
    assertEquals(editor.level().width() - placed.x(), image.x(), 1e-6, "mirrored across");
    assertEquals(placed.y(), image.y(), 1e-6);
  }

  /** Where the level's lower left corner is drawn: the first point of the field's outline. */
  private static float[] fieldCorner(EditorSession editor) {
    for (DrawList.Shape shape : editor.canvas(1280, 720).shapes()) {
      if (shape instanceof DrawList.Polyline line
          && line.colour() == Palette.WHITE
          && line.strength() == 0.5f
          && line.size() == 4) {
        return new float[] {line.x(0), line.y(0)};
      }
    }
    throw new AssertionError("no outline of the field");
  }

  @Test
  @Krav({"FX_R11.24", "FX_R11.12", "FX_R11.27", "FX_R11.06"})
  void theObjectListFindsAndGoesToObjectsAndTheProblemsNameTheirObject() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    hand.key("B");
    hand.click(3000, 2000);
    hand.key("G");
    hand.click(1500, 3200);
    editor.search("PLAN");
    assertEquals(
        List.of("planet-1 (kropp)"), editor.objects().stream().map(r -> r.text()).toList());
    editor.search("");
    editor.goTo(objectNamed(editor, "point-1"));
    assertEquals("Egenskaper: point-1 (gravitationspunkt)", editor.propertiesTitle());
    assertEquals("e/s2", EditorSessionTest.row(editor, "strength").unit().replace('²', '2'));
    // A start point in a wall is an error that names it; a moon through a wall is a warning.
    // Going to an object moved the view; Home shows the whole level again.
    hand.key("Home");
    hand.key("W");
    hand.click(900, 1900);
    hand.click(1100, 1900);
    hand.click(1000, 2100);
    hand.key("Enter");
    List<EditorSession.ListRow> problems = editor.problems();
    assertTrue(
        problems.get(0).text().startsWith("Fel: spawns[0]: inside or touching a wall"),
        problems.toString());
    editor.showProblem(0);
    assertEquals("Egenskaper: spawns[0] (startpunkt)", editor.propertiesTitle());
    hand.control("Z");
    editor.goTo(objectNamed(editor, "planet-1"));
    editor.choose("orbit", 1);
    OrbitDef orbit = editor.level().bodies().get(0).orbit();
    assertNotNull(orbit);
    assertEquals(
        new Point(3000, 1300),
        new Point(orbit.centerX(), orbit.centerY()),
        "round a point beside it");
    hand.key("Home");
    hand.key("W");
    hand.click(3000, 1900);
    hand.click(3200, 1900);
    hand.click(3100, 2100);
    hand.key("Enter");
    assertTrue(
        editor.problems().stream().anyMatch(r -> r.text().startsWith("Varning: bodies[planet-1]")),
        editor.problems().toString());
  }

  @Test
  @Krav({"FX_R11.07", "FX_R11.08", "FX_R11.09", "FX_R11.25"})
  void theAidsAreDrawnOnTheCanvasAndReadAtTheCursor() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    hand.key("B");
    hand.click(3000, 2000);
    editor.enter("surfaceGravity", "400");
    // The field: arrows and each source's circle where its pull beats the Fighter's engine.
    int plain = editor.canvas(1280, 720).shapes().size();
    hand.key("F");
    List<DrawList.Shape> withField = editor.canvas(1280, 720).shapes();
    assertTrue(withField.size() > plain + 30, "the field's arrows, within the planet's reach");
    assertTrue(
        withField.stream().anyMatch(s -> s instanceof DrawList.Disc d && d.colour() == Palette.RED),
        "the engine's boundary");
    hand.key("F");
    // A moon, and the time slider moving it round its orbit.
    hand.key("B");
    hand.click(3000, 3000);
    editor.enter("radius", "60");
    editor.choose("orbit", 1);
    editor.choose("orbit.around", 1);
    editor.enter("orbit.radius", "900");
    float[] atStart = moon(editor);
    editor.time(15);
    float[] later = moon(editor);
    assertNotEquals(atStart[0], later[0], "the moon has gone a quarter round");
    assertTrue(
        editor.canvas(1280, 720).shapes().stream()
            .anyMatch(
                s ->
                    s instanceof DrawList.Disc d
                        && d.colour() == Palette.SOLID
                        && d.strength() == 0.35f),
        "its orbit is drawn");
    // A probe body let go with a drag, and its path drawn.
    hand.key("Q");
    hand.drag(1500, 2000, 1500, 2200);
    assertTrue(
        editor.canvas(1280, 720).shapes().stream()
            .anyMatch(
                s ->
                    s instanceof DrawList.Polyline l
                        && l.colour() == Palette.YELLOW
                        && l.strength() == 0.8f
                        && l.size() > 50),
        "the probe's path");
    // The readings at the cursor, beside the planet.
    editor.pointerMoved(hand.x(3000), hand.y(2600));
    List<String> reading = editor.reading();
    assertEquals(3, reading.size(), reading.toString());
    assertTrue(reading.get(0).startsWith("Flykthastighet: "), reading.toString());
    assertTrue(reading.get(1).startsWith("Cirkelbana: "), reading.toString());
    assertTrue(reading.get(2).startsWith("En passage i 300 e/s"), reading.toString());
    editor.passSpeed("2000");
    assertTrue(
        editor.reading().get(2).startsWith("En passage i 2000 e/s svänger"),
        editor.reading().toString());
  }

  private static float[] moon(EditorSession editor) {
    for (DrawList.Shape shape : editor.canvas(1280, 720).shapes()) {
      if (shape instanceof DrawList.Disc disc
          && disc.colour() == Palette.SOLID
          && disc.strength() == 1f
          && disc.radius() < 15) {
        return new float[] {disc.x(), disc.y()};
      }
    }
    throw new AssertionError("no moon on the canvas");
  }

  @Test
  @Tag("timed")
  @Krav("FX_R11.01")
  void testPlayStartsWithinTwoSecondsWhereChosenAndGoesBackToTheEditor() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorSession editor = game.session.editor();
    EditorHand hand = new EditorHand(editor);
    hand.key("B");
    hand.click(3000, 2000);
    LevelDef edited = editor.level();
    long start = System.nanoTime();
    hand.key("T");
    hand.click(1500, 3000);
    game.session.frame(FRAME);
    double toPlay = (System.nanoTime() - start) / 1e9;
    assertTrue(game.session.matchVisible(), "the test play is on");
    assertNull(game.session.editor());
    assertEquals(1500, game.session.view().ship(0).x(), 5, "the ship starts where chosen");
    assertEquals(3000, game.session.view().ship(0).y(), 5);
    for (int f = 0; f < 60; f++) {
      game.session.frame(FRAME);
    }
    long back = System.nanoTime();
    game.press("Escape");
    double toEditor = (System.nanoTime() - back) / 1e9;
    EditorSession again = game.session.editor();
    assertNotNull(again, "back in the editor");
    assertEquals(edited, again.level(), "with the level as it was");
    assertTrue(toPlay < 2, "to the test play in " + toPlay + " s");
    assertTrue(toEditor < 2, "back in " + toEditor + " s");
    // The button starts at the level's first start point.
    again.command(Command.TEST_PLAY);
    game.session.frame(FRAME);
    assertEquals(1000, game.session.view().ship(0).x(), 5);
    game.press("Escape");
    // A start inside a body cannot be played, and the editor says why.
    hand.key("T");
    hand.click(3000, 2000);
    game.session.frame(FRAME);
    assertNotNull(game.session.editor());
    assertTrue(
        game.session.editor().status().startsWith("Provspelet kan inte börja: "),
        game.session.editor().status());
  }

  @Test
  @Krav("FX_R11.02")
  void openingSavingAndNamingSayWhatTheyDid() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorSession editor = game.session.editor();
    editor.command(Command.SAVE);
    assertEquals("Ge banan ett namn och spara den som egen.", editor.status());
    editor.saveAsOwn("!!!");
    assertEquals("Namnet behöver en bokstav eller siffra.", editor.status());
    editor.enter("name", "Ändrad");
    editor.command(Command.NEW);
    assertTrue(editor.status().startsWith("Banan har ändringar"), editor.status());
    editor.command(Command.NEW);
    assertEquals("New level", editor.level().name(), "the second choice lets the changes go");
    editor.choose("modes", 1);
    editor.saveAsOwn("lopp utan port");
    assertTrue(editor.status().startsWith("Banan kan inte sparas: "), editor.status());
    assertFalse(game.home.files.containsKey("banor/lopp-utan-port.json"));
    game.home.files.put("banor/trasig.json", "{".getBytes(java.nio.charset.StandardCharsets.UTF_8));
    editor.command(Command.UNDO);
    editor.open(editor.levels().indexOf("banor/trasig.json (egen)"));
    editor.open(editor.levels().indexOf("banor/trasig.json (egen)"));
    assertTrue(editor.status().startsWith("Banan gick inte att öppna: "), editor.status());
  }

  @Test
  @Krav("FX_R19.05")
  void anOwnLevelWithANullEdgeOrThatCannotBeReadIsNamedWhenOpenedAndTheEditorGoesOn()
      throws java.io.IOException {
    // Opening an own level with "edge": null threw (architecture review W6, round 2, D3).
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorSession editor = game.session.editor();
    String text =
        java.nio.file.Files.readString(
            java.nio.file.Path.of(
                System.getProperty("fysix.assets"), "levels", "tvillingarna.json"));
    game.home.files.put(
        "banor/nollkant.json",
        text.replaceFirst("\"edge\"\\s*:\\s*\"[a-z]*\"", "\"edge\" : null")
            .getBytes(java.nio.charset.StandardCharsets.UTF_8));
    game.home.files.put("banor/disk.json", text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    game.home.unreadable.add("banor/disk.json");
    String title = editor.title();
    editor.open(editor.levels().indexOf("banor/nollkant.json (egen)"));
    assertEquals(
        "Banan gick inte att öppna: banor/nollkant.json: edge: must not be null", editor.status());
    editor.open(editor.levels().indexOf("banor/disk.json (egen)"));
    assertTrue(
        editor.status().startsWith("Banan gick inte att öppna: banor/disk.json: "),
        editor.status());
    assertEquals(title, editor.title(), "the level open before is still open");
  }

  @Test
  @Krav("FX_R19.05")
  void anOwnMissionOrItsOwnLevelThatCannotBeReadIsNamedWhenOpenedAndTheEditorGoesOn()
      throws java.io.IOException {
    // W6's rule for a file that fails to read (4493923) holds for the missions of W7's part B.
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorSession editor = game.session.editor();
    java.nio.charset.Charset utf8 = java.nio.charset.StandardCharsets.UTF_8;
    String mission =
        new String(net.force2dev.fysix2.testkit.TestFiles.bytes("missions/prov.json"), utf8);
    byte[] level = net.force2dev.fysix2.testkit.TestFiles.bytes("levels/uppdragsprov.json");
    game.home.files.put("uppdrag/disk.json", mission.getBytes(utf8));
    game.home.unreadable.add("uppdrag/disk.json");
    game.home.files.put("banor/disk.json", level);
    game.home.unreadable.add("banor/disk.json");
    game.home.files.put(
        "uppdrag/egen.json",
        mission.replace("\"levels/uppdragsprov.json\"", "\"banor/disk.json\"").getBytes(utf8));
    String title = editor.title();
    editor.open(editor.levels().indexOf("uppdrag/disk.json (eget uppdrag)"));
    assertTrue(
        editor.status().startsWith("Uppdraget gick inte att öppna: uppdrag/disk.json: "),
        editor.status());
    editor.open(editor.levels().indexOf("uppdrag/egen.json (eget uppdrag)"));
    assertTrue(
        editor.status().startsWith("Uppdraget gick inte att öppna: uppdrag/egen.json: ")
            && editor.status().contains("banor/disk.json"),
        editor.status());
    assertEquals(title, editor.title(), "the level open before is still open");
  }
}
