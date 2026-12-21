package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.EditorSession.Tool;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PathDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WaveDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The editor's window for the computer's ships, worked with the mouse and the keys: paths drawn
 * point by point (FX_R11.23), a ship's behaviour and what it names chosen among the level's objects
 * (FX_R12.07), groups composed by clicking ships, and the level's waves (FX_R11.22).
 */
class EditorShipsTest {

  private static EditorSession.PropertyRow row(EditorSession editor, String path) {
    return EditorSessionTest.row(editor, path);
  }

  private static EditorSession.Button tool(EditorSession editor, Tool tool) {
    return editor.tools().get(List.of(Tool.values()).indexOf(tool));
  }

  private static boolean hasRow(EditorSession editor, String path) {
    return editor.properties().stream().anyMatch(r -> r.path().equals(path));
  }

  /** Chooses in the panel by the word of the choice. */
  private static void choose(EditorSession editor, String path, String word) {
    List<String> choices = row(editor, path).choices();
    assertTrue(choices.contains(word), word + " among " + choices);
    editor.choose(path, choices.indexOf(word));
  }

  private static int objectNamed(EditorSession editor, String text) {
    List<EditorSession.ListRow> rows = editor.objects();
    for (int i = 0; i < rows.size(); i++) {
      if (rows.get(i).text().equals(text)) {
        return i;
      }
    }
    throw new AssertionError("no " + text + " in " + rows);
  }

  /** Whether the canvas has a line in a colour through the given points of the level. */
  private static boolean drawn(
      EditorSession editor, EditorHand hand, Palette colour, boolean closed, List<Point> points) {
    for (DrawList.Shape shape : editor.canvas(EditorHand.WIDTH, EditorHand.HEIGHT).shapes()) {
      if (shape instanceof DrawList.Polyline line
          && line.colour() == colour
          && line.closed() == closed
          && line.size() == points.size()) {
        boolean same = true;
        for (int i = 0; i < points.size(); i++) {
          same &= Math.abs(line.x(i) - hand.x(points.get(i).x())) < 0.5;
          same &= Math.abs(line.y(i) - hand.y(points.get(i).y())) < 0.5;
        }
        if (same) {
          return true;
        }
      }
    }
    return false;
  }

  @Test
  @Krav("FX_R11.23")
  void aPathIsDrawnWithTheMouseOpenOrAsALoopShownAndListedAndItsPointsEdited() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    hand.key("Y");
    assertTrue(tool(editor, Tool.PATH).active(), "Y takes the path tool");
    assertEquals("Väg", tool(editor, Tool.PATH).label());
    hand.click(1000, 1000);
    hand.key("Enter");
    assertEquals("En väg behöver minst två punkter.", editor.status());
    hand.click(2000, 1000);
    hand.click(2000, 2000);
    assertTrue(editor.status().startsWith("3 punkter. Enter avslutar vägen öppen"));
    hand.key("Enter");
    PathDef open = editor.level().paths().get(0);
    assertEquals(
        List.of(new Point(1000, 1000), new Point(2000, 1000), new Point(2000, 2000)),
        open.points());
    assertFalse(open.loop());
    assertEquals("Egenskaper: path-1 (väg)", editor.propertiesTitle(), "the new path is chosen");
    // A loop: back at the first point.
    hand.click(3000, 3000);
    hand.click(4000, 3000);
    hand.click(4000, 3500);
    hand.click(3000, 3000);
    PathDef loop = editor.level().paths().get(1);
    assertTrue(loop.loop());
    assertEquals(3, loop.points().size());
    assertEquals(EditorSession.Kind.FLAG, row(editor, "loop").kind());
    assertEquals("3 punkter", row(editor, "points").value());
    // Both drawn in the computer's colour: the open one as a line, the loop closed.
    assertTrue(drawn(editor, hand, Palette.RED, false, open.points()), "the open path");
    assertTrue(drawn(editor, hand, Palette.RED, true, loop.points()), "the loop");
    assertFalse(drawn(editor, hand, Palette.RED, true, open.points()), "the open one is open");
    // In the object list; chosen from it, its points are edited as a wall's corners.
    hand.key("Escape");
    editor.goTo(objectNamed(editor, "path-1 (väg)"));
    editor.command(EditorSession.Command.FIT);
    hand.drag(2000, 1000, 2500, 500);
    assertEquals(new Point(2500, 500), editor.level().paths().get(0).points().get(1));
    hand.rightClick(1750, 750);
    assertEquals(
        new Point(1750, 750),
        editor.level().paths().get(0).points().get(1),
        "a point added on a side");
    hand.rightClick(1500, 1500);
    assertEquals(4, editor.level().paths().get(0).points().size(), "no side back to the first");
    hand.rightClick(2000, 2000);
    assertEquals(
        List.of(new Point(1000, 1000), new Point(1750, 750), new Point(2500, 500)),
        editor.level().paths().get(0).points(),
        "the last point removed");
    editor.command(EditorSession.Command.UNDO);
    assertEquals(4, editor.level().paths().get(0).points().size(), "undone");
  }

  @Test
  @Krav({"FX_R11.23", "FX_R12.07"})
  void aShipGivenAPathDrawnInTheEditorFollowsItRoundInATestPlay() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorSession editor = game.session.editor();
    EditorHand hand = new EditorHand(editor);
    List<Point> square =
        List.of(
            new Point(1000, 1000),
            new Point(2000, 1000),
            new Point(2000, 2000),
            new Point(1000, 2000));
    editor.tool(Tool.PATH);
    square.forEach(p -> hand.click(p.x(), p.y()));
    hand.click(1000, 1000);
    editor.tool(Tool.ENEMY);
    hand.click(1500, 1500);
    choose(editor, "behaviour", "följ väg");
    choose(editor, "path", "path-1");
    // The player far from the path, where the ship on it leaves it alone.
    editor.tool(Tool.TEST);
    hand.click(5500, 3500);
    game.session.frame(GameSessionTest.FRAME);
    assertTrue(game.session.matchVisible(), editor.status());
    List<Integer> visits = new ArrayList<>();
    for (int f = 0; f < 60 * 45; f++) {
      game.session.frame(GameSessionTest.FRAME);
      net.force2dev.fysix2.sim.api.ShipState ship = game.session.view().ship(1);
      for (int k = 0; k < square.size(); k++) {
        double apart = Math.hypot(ship.x() - square.get(k).x(), ship.y() - square.get(k).y());
        if (apart < 100 && (visits.isEmpty() || visits.get(visits.size() - 1) != k)) {
          visits.add(k);
        }
      }
    }
    assertTrue(visits.size() > square.size(), "round the loop and on: " + visits);
    for (int i = 1; i < visits.size(); i++) {
      assertEquals((visits.get(i - 1) + 1) % square.size(), visits.get(i), "in order: " + visits);
    }
  }

  @Test
  @Krav("FX_R12.07")
  void aShipsBehaviourIsChosenWithWhatItNamesAmongTheLevelsObjects() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorSession editor = game.session.editor();
    EditorHand hand = new EditorHand(editor);
    editor.tool(Tool.PATH);
    hand.click(500, 500);
    hand.click(1500, 500);
    hand.key("Enter");
    editor.tool(Tool.ZONE);
    hand.click(4000, 500);
    hand.click(5000, 500);
    hand.click(5000, 1500);
    hand.key("Enter");
    editor.tool(Tool.ENEMY);
    hand.click(3000, 3500);
    hand.click(2000, 3500);
    assertEquals("Egenskaper: enemy-2 (fiende)", editor.propertiesTitle());
    // Hunting, it names nothing: no row of a path, zone or ship to escort.
    assertEquals("jaga", row(editor, "behaviour").value());
    assertFalse(hasRow(editor, "path") || hasRow(editor, "zone") || hasRow(editor, "escort"));
    assertEquals(EditorSession.Kind.CHOICE, row(editor, "ship").kind(), "its class is chosen");
    assertEquals(
        List.of("enemy-drone", "enemy-fighter", "enemy-bomber", "enemy-minelayer"),
        row(editor, "ship").choices());
    choose(editor, "ship", "enemy-drone");
    assertEquals("enemy-drone", editor.level().enemies().get(1).ship());

    choose(editor, "behaviour", "följ väg");
    assertEquals(List.of("ingen", "path-1"), row(editor, "path").choices());
    choose(editor, "path", "path-1");
    assertEquals("path-1", editor.level().enemies().get(1).path());

    choose(editor, "behaviour", "vakta zon");
    EnemyDef guard = editor.level().enemies().get(1);
    assertEquals("", guard.path(), "the path is let go with the behaviour that used it");
    assertFalse(hasRow(editor, "path"));
    assertEquals(List.of("ingen", "zone-1"), row(editor, "zone").choices());
    choose(editor, "zone", "zone-1");

    choose(editor, "behaviour", "eskortera");
    assertEquals(
        List.of("ingen", "enemy-1"), row(editor, "escort").choices(), "any ship but itself");
    choose(editor, "escort", "enemy-1");
    assertEquals("", editor.level().enemies().get(1).zone());
    assertEquals("enemy-1", editor.level().enemies().get(1).escort());
    editor.command(EditorSession.Command.UNDO);
    editor.command(EditorSession.Command.UNDO);
    assertEquals("zone-1", editor.level().enemies().get(1).zone(), "the change of behaviour and");
    assertEquals(EnemyDef.GUARD, editor.level().enemies().get(1).behaviour(), "one step back");
    editor.command(EditorSession.Command.REDO);
    editor.command(EditorSession.Command.REDO);

    choose(editor, "behaviour", "fly");
    assertEquals(EnemyDef.FLEE, editor.level().enemies().get(1).behaviour());
    assertEquals("", editor.level().enemies().get(1).escort());
    choose(editor, "behaviour", "följ väg");
    choose(editor, "path", "path-1");

    // The check lists a behaviour that names what is gone, and goes to the ship.
    hand.key("Escape");
    editor.goTo(objectNamed(editor, "path-1 (väg)"));
    editor.command(EditorSession.Command.DELETE);
    List<String> problems = editor.problems().stream().map(EditorSession.ListRow::text).toList();
    int at = -1;
    for (int i = 0; i < problems.size(); i++) {
      if (problems.get(i).contains("enemies[enemy-2].path: there is none named 'path-1'")) {
        at = i;
      }
    }
    assertTrue(at >= 0, problems.toString());
    editor.showProblem(at);
    assertEquals("Egenskaper: enemy-2 (fiende)", editor.propertiesTitle(), "the ship is shown");
    assertEquals(List.of("ingen", "path-1"), row(editor, "path").choices(), "the name it holds");
  }

  @Test
  @Krav({"FX_R11.22", "FX_R09.01.04"})
  void groupsAreComposedByClickingShipsAndTheWavesSendThem() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorSession editor = game.session.editor();
    EditorHand hand = new EditorHand(editor);
    assertFalse(hasRow(editor, "waves"), "a level not for the waves is offered none");
    choose(editor, "modes", "vågor");
    choose(editor, "modes", "duell");
    assertEquals(List.of(LevelDef.MODE_WAVES), editor.level().modes());
    editor.enter("waves", "1");
    assertEquals(
        "Banan har inga grupper att skicka. Lägg datorstyrda skepp i en grupp med verktyget Grupp"
            + " först.",
        editor.status());
    editor.tool(Tool.ENEMY);
    hand.click(1000, 3500);
    hand.click(1500, 3500);
    hand.click(2000, 3500);

    hand.key("U");
    assertTrue(tool(editor, Tool.GROUP).active(), "U takes the group tool");
    assertEquals("Grupp: grupp-1", editor.propertiesTitle());
    assertEquals("inga skepp än", row(editor, "groupShips").value());
    hand.click(1000, 3500);
    hand.click(1500, 3500);
    assertEquals("enemy-2 är med i gruppen grupp-1.", editor.status());
    assertEquals("2 × enemy-fighter", row(editor, "groupShips").value());
    hand.click(1000, 3500);
    assertEquals(
        "enemy-1 är inte längre med i gruppen grupp-1; det är med från start.", editor.status());
    hand.click(3000, 2000);
    assertEquals("Klicka på ett datorstyrt skepp för att lägga det i gruppen.", editor.status());
    // The group in hand is ringed on the canvas.
    long rings =
        editor.canvas(EditorHand.WIDTH, EditorHand.HEIGHT).shapes().stream()
            .filter(
                s -> s instanceof DrawList.Disc d && d.colour() == Palette.YELLOW && !d.filled())
            .count();
    assertEquals(1, rings, "the one ship of the group");
    // Renamed, and a second group.
    editor.enter("groupName", "jakt");
    assertEquals("Grupp: jakt", editor.propertiesTitle());
    choose(editor, "group", "Ny grupp");
    assertEquals("Grupp: grupp-1", editor.propertiesTitle());
    hand.click(2000, 3500);
    hand.click(1000, 3500);
    List<String> groups = editor.level().enemies().stream().map(EnemyDef::group).toList();
    assertEquals(List.of("grupp-1", "jakt", "grupp-1"), groups);
    assertEquals(EditorSession.Kind.INFO, row(editor, "groupWaves").kind(), "no waves yet");

    // The waves, in the level's panel: two, each sending every group; then the second only one.
    editor.tool(Tool.SELECT);
    hand.key("Escape");
    editor.enter("waves", "2");
    assertEquals(
        List.of(
            new WaveDef(List.of("grupp-1", "jakt"), 0), new WaveDef(List.of("grupp-1", "jakt"), 0)),
        editor.level().waves());
    assertEquals("Våg 2: Grupper", row(editor, "waves.1.groups").label());
    assertEquals(List.of("grupp-1", "jakt"), row(editor, "waves.1.groups").choices());
    editor.choose("waves.1.groups", 1);
    editor.enter("waves.1.pause", "8");
    assertEquals("Våg 2: Paus", row(editor, "waves.1.pause").label());
    assertEquals(new WaveDef(List.of("grupp-1"), 8), editor.level().waves().get(1));
    editor.enter("waves.0.pause", "3");
    // The group's own panel says which waves send it, and turns one on.
    editor.tool(Tool.GROUP);
    choose(editor, "group", "jakt");
    assertEquals(List.of("1", "2"), row(editor, "groupWaves").choices());
    assertEquals(List.of(true, false), row(editor, "groupWaves").chosen());
    editor.choose("groupWaves", 1);
    assertEquals(new WaveDef(List.of("grupp-1", "jakt"), 8), editor.level().waves().get(1));
    // A group turned off and on again in the level's panel is sent last: the order is kept.
    editor.tool(Tool.SELECT);
    editor.choose("waves.1.groups", 0);
    editor.choose("waves.1.groups", 0);
    assertEquals(List.of("jakt", "grupp-1"), editor.level().waves().get(1).groups());
    editor.tool(Tool.GROUP);
    // Three waves: the third a copy of the second; then two again.
    editor.tool(Tool.SELECT);
    editor.enter("waves", "3");
    assertEquals(editor.level().waves().get(1), editor.level().waves().get(2));
    editor.enter("waves", "2");
    assertEquals(2, editor.level().waves().size());
    // A renamed group is renamed in the waves too, and nothing in the check is about groups.
    editor.tool(Tool.GROUP);
    editor.enter("groupName", "jägare");
    assertEquals(List.of("grupp-1", "jägare"), editor.level().waves().get(0).groups());
    assertTrue(
        editor.problems().stream().noneMatch(p -> p.text().contains("group")),
        editor.problems().toString());
  }

  @Test
  @Krav({"FX_R11.22", "FX_R09.01.04"})
  void aGroupComposedInTheEditorComesInWithItsWaveInATestPlay() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorSession editor = game.session.editor();
    EditorHand hand = new EditorHand(editor);
    choose(editor, "modes", "vågor");
    choose(editor, "modes", "duell");
    editor.tool(Tool.ENEMY);
    hand.click(1000, 3500);
    hand.click(1500, 3500);
    hand.click(2000, 3500);
    editor.tool(Tool.GROUP);
    hand.click(1000, 3500);
    hand.click(2000, 3500);
    editor.tool(Tool.SELECT);
    hand.key("Escape");
    editor.enter("waves", "1");
    editor.enter("waves.0.pause", "2");
    editor.tool(Tool.TEST);
    hand.click(5500, 500);
    game.session.frame(GameSessionTest.FRAME);
    assertTrue(game.session.matchVisible(), editor.status());
    net.force2dev.fysix2.sim.api.WorldView view = game.session.view();
    assertEquals(
        4, view.shipCount(), "the player, the ship in play from the start, the group's two");
    assertTrue(!view.status(1).destroyed(), "enemy-2 is in play from the start");
    assertTrue(view.status(2).destroyed() && view.status(3).destroyed(), "the group waits");
    for (int f = 0; f < 60 * 3; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    view = game.session.view();
    assertTrue(!view.status(2).destroyed() && !view.status(3).destroyed(), "the wave sent it in");
    List<String> came = new ArrayList<>();
    for (int slot = 2; slot < 4; slot++) {
      came.add(view.enemy(slot).id());
    }
    assertEquals(List.of("enemy-1", "enemy-3"), came, "the ships of the group");
  }
}
