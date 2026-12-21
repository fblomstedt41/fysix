package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The editor's window as logic, reached from the game's main menu (docs/adr/0058). */
class EditorSessionTest {

  /** The game at its main menu, with the editor chosen. */
  static GameSessionTest.Game inEditor() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.select("Editor");
    game.press("Enter");
    assertNotNull(game.session.editor(), "the main menu's editor row opens the editor");
    assertNull(game.menu(), "no menu is shown over the editor");
    return game;
  }

  static EditorSession.Button button(EditorSession editor, EditorSession.Command command) {
    return editor.buttons().get(List.of(EditorSession.Command.values()).indexOf(command));
  }

  static EditorSession.PropertyRow row(EditorSession editor, String path) {
    for (EditorSession.PropertyRow row : editor.properties()) {
      if (row.path().equals(path)) {
        return row;
      }
    }
    throw new AssertionError("no row " + path + " in " + editor.properties());
  }

  @Test
  void theHelpLineNamesTheKeyOfEveryToolInBothLanguages() {
    for (String language : List.of("sv", "en")) {
      GameSessionTest.Game game =
          new GameSessionTest.Game(
              java.util.Map.of(), LanguageTest.speaking(language), System.getLogger("test"));
      game.select("Editor");
      game.press("Enter");
      EditorSession editor = game.session.editor();
      // The help gives each key and what it does, two spaces apart: "V välj  R vrid  ...".
      List<String> told = List.of(editor.help().split("  "));
      for (EditorSession.Button tool : editor.tools()) {
        assertTrue(
            told.stream().anyMatch(said -> said.startsWith(tool.shortcut() + " ")),
            language + ": " + tool.shortcut() + " (" + tool.label() + ") in " + editor.help());
      }
    }
  }

  @Test
  @Krav({"FX_R11.06", "FX_R11.02"})
  void thePropertyPanelShowsTheLevelsFieldsWithLabelHelpUnitAndValue() {
    EditorSession editor = inEditor().session.editor();
    assertEquals("Egenskaper: Banan", editor.propertiesTitle());
    EditorSession.PropertyRow width = row(editor, "width");
    assertEquals("Bredd", width.label());
    assertEquals("6000", width.value());
    assertEquals("e", width.unit());
    assertTrue(width.help().startsWith("Spelplanens bredd"), width.help());
    assertEquals(EditorSession.Kind.NUMBER, width.kind());
    EditorSession.PropertyRow gravity = row(editor, "uniformGravity.y");
    assertEquals("Jämn gravitation y", gravity.label());
    assertEquals("e/s²", gravity.unit());
    EditorSession.PropertyRow edge = row(editor, "edge");
    assertEquals(EditorSession.Kind.CHOICE, edge.kind());
    assertEquals(List.of("vägg", "runtgång", "mjuk gräns"), edge.choices());
    assertEquals("vägg", edge.value());
    EditorSession.PropertyRow modes = row(editor, "modes");
    assertEquals(EditorSession.Kind.CHOICES, modes.kind());
    assertEquals(
        List.of(true, false, false, false, false, false, false, false, false), modes.chosen());
    // Every field of the level the panel edits is there: the format's own, by the schema.
    assertEquals(
        List.of(
            "name",
            "width",
            "height",
            "uniformGravity.x",
            "uniformGravity.y",
            "deadlyWalls",
            "description",
            "builder",
            "edge",
            "drag",
            "fuel",
            "modes",
            "gravityRole",
            "minView",
            "maxView",
            "music",
            "dust"),
        editor.properties().stream().map(EditorSession.PropertyRow::path).toList());
  }

  @Test
  @Krav("FX_R15.06")
  void theLevelsMusicIsChosenAmongTheGamesPiecesInThePropertyPanel() {
    EditorSession editor = inEditor().session.editor();
    assertEquals("Omlopp", row(editor, "music").value(), "a new level is played to Orbit");
    assertEquals("Förval: Omlopp", row(editor, "music").preset());
    editor.choose("music", 1);
    assertEquals("Drift", row(editor, "music").value());
    editor.choose("music", 0);
    assertEquals("ingen", row(editor, "music").value(), "or to no music");
  }

  @Test
  @Krav("FX_R11.06")
  void everyRowShowsItsFieldsDefaultAsANewLevelOrPlacedObjectHasIt() {
    EditorSession editor = inEditor().session.editor();
    assertEquals("Förval: 6000", row(editor, "width").preset());
    assertEquals("Förval: duell", row(editor, "modes").preset());
    assertEquals("Förval: vägg", row(editor, "edge").preset());
    assertEquals("Förval: 0", row(editor, "uniformGravity.y").preset());
    editor.tool(EditorSession.Tool.BODY);
    EditorHand hand = new EditorHand(editor);
    hand.click(3000, 2000);
    editor.enter("radius", "333");
    assertEquals("333", row(editor, "radius").value());
    assertEquals("Förval: 200", row(editor, "radius").preset(), "the default, not the value");
    assertEquals("Förval: nej", row(editor, "orbit").preset(), "a placed body stands still");
    editor.choose("orbit", 1);
    assertEquals("Förval: 700", row(editor, "orbit.radius").preset());
    assertEquals("Förval: ingen", row(editor, "orbit.around").preset());
    editor.tool(EditorSession.Tool.WALL);
    hand.click(500, 500);
    hand.click(1000, 500);
    hand.click(750, 900);
    hand.key("Enter");
    assertEquals("Förval: 1", row(editor, "material.bounce").preset());
    assertEquals("Förval: 4 hörn", row(editor, "points").preset());
  }

  @Test
  @Krav({"FX_R11.02", "FX_R11.05", "FX_R11.06"})
  void aChangeInThePanelGoesThroughTheDocumentAndIsUndoneAndRedoneByKey() {
    EditorSession editor = inEditor().session.editor();
    LevelDef before = editor.level();
    editor.enter("name", "Slungan");
    editor.enter("width", "12000,5");
    editor.choose("edge", 1);
    editor.choose("modes", 1);
    editor.choose("deadlyWalls", 1);
    LevelDef after = editor.level();
    assertEquals("Slungan", after.name());
    assertEquals(12000.5, after.width());
    assertEquals(LevelDef.EDGE_WRAP, after.edge());
    assertEquals(List.of("duel", "race"), after.modes());
    assertTrue(after.deadlyWalls());
    assertTrue(editor.title().endsWith("(ändrad)"), editor.title());

    assertTrue(editor.key("Z", true, false));
    assertFalse(editor.level().deadlyWalls(), "Ctrl+Z undid the last change");
    for (int i = 0; i < 4; i++) {
      editor.key("Z", true, false);
    }
    assertEquals(before, editor.level());
    assertFalse(button(editor, EditorSession.Command.UNDO).enabled(), "nothing more to undo");
    editor.key("Z", true, false);
    assertEquals("Det finns inget att ångra.", editor.status());
    editor.key("Y", true, false);
    editor.key("Z", true, true);
    assertEquals(12000.5, editor.level().width(), "Ctrl+Y and Ctrl+Shift+Z did two again");
    editor.command(EditorSession.Command.REDO);
    assertEquals(LevelDef.EDGE_WRAP, editor.level().edge(), "and the button a third");
  }

  @Test
  @Krav("FX_R11.06")
  void whatCannotBeSetIsNotSetAndTheStatusSaysWhy() {
    EditorSession editor = inEditor().session.editor();
    LevelDef before = editor.level();
    editor.enter("width", "wide");
    assertEquals("Bredd: ett tal behövs, inte 'wide'", editor.status());
    editor.enter("drag", "1e400");
    assertTrue(editor.status().startsWith("Motstånd: ett tal behövs"), editor.status());
    assertEquals(before, editor.level());
    assertFalse(
        button(editor, EditorSession.Command.UNDO).enabled(), "a refused change is no step");
  }

  @Test
  @Krav("FX_R11.01")
  void leavingWithChangesNotSavedWarnsFirstAndThenGoesBackToTheMainMenu() {
    GameSessionTest.Game game = inEditor();
    EditorSession editor = game.session.editor();
    editor.enter("name", "Halv");
    editor.key("Escape", false, false);
    game.session.frame(1.0 / 60);
    assertNotNull(game.session.editor(), "still in the editor");
    assertTrue(editor.status().startsWith("Banan har ändringar"), editor.status());
    editor.key("Escape", false, false);
    game.session.frame(1.0 / 60);
    assertNull(game.session.editor());
    assertEquals("Fysix 2", game.menu().title());
    // A new visit starts on a new level.
    game.select("Editor");
    game.press("Enter");
    assertEquals("New level", game.session.editor().level().name());
  }
}
