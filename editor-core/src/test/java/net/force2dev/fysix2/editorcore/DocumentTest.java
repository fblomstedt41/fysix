package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class DocumentTest {

  private static final EditorDefaults DEFAULTS = Shipped.defaults();

  @Test
  @Krav("FX_R11.02")
  void aNewLevelHasTheDefaultsOwnFieldsAndStartPointsAndNothingElse() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    LevelDef level = document.level();
    assertEquals(DEFAULTS.newLevel(), level);
    assertEquals(4, level.spawns().size(), "the game seats four");
    assertTrue(level.walls().isEmpty() && level.bodies().isEmpty() && level.gates().isEmpty());
    assertNull(document.fileName(), "not yet saved");
    assertFalse(document.modified());
  }

  @Test
  void defaultsWithoutAnObjectOfEachKindAreRefused() {
    LevelDef shipped = LevelDocument.create(DEFAULTS).level();
    IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> EditorDefaults.of(shipped));
    assertTrue(error.getMessage().contains(EditorDefaults.FILE), error.getMessage());
  }

  @Test
  @Krav({"FX_R11.02", "FX_R11.26"})
  void savingAndOpeningEveryShippedLevelGivesTheSameLevel() {
    for (String path : Shipped.levels()) {
      byte[] file = Shipped.bytes(path);
      LevelDocument document = LevelDocument.open(file, path, DEFAULTS);
      LevelDef read = Formats.readLevel(new ByteArrayInputStream(file), path);
      assertEquals(read, document.level(), path + " opened");
      byte[] saved = document.file(path);
      LevelDocument again = LevelDocument.open(saved, path, DEFAULTS);
      assertEquals(read, again.level(), path + " saved and opened again");
      assertArrayEquals(saved, again.file(path), path + ": saving again gives the same bytes");
    }
  }

  @Test
  @Krav("FX_R11.26")
  void aShippedLevelCanBeSavedAsOnesOwnAndOpenedFromThere() {
    for (String path : Shipped.levels()) {
      LevelDocument document = LevelDocument.open(Shipped.bytes(path), path, DEFAULTS);
      document.apply(new Edit.SetLevelField("builder", "Me"));
      assertTrue(document.modified());
      byte[] own = document.file("own/" + path);
      assertTrue(document.modified(), "not saved until the file is written");
      document.saved("own/" + path);
      assertEquals("own/" + path, document.fileName());
      assertFalse(document.modified(), "saved");
      LevelDocument mine = LevelDocument.open(own, "own/" + path, DEFAULTS);
      assertEquals(document.level(), mine.level(), path);
      assertEquals("Me", mine.level().builder());
    }
  }

  @Test
  @Krav({"FX_R11.02", "FX_R11.15"})
  void aLevelBuiltInTheEditorIsOneFileThatAnotherDocumentOpensAsTheSameLevel() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.apply(new Edit.Place(ObjectKind.BODY, 3000, 2000));
    document.apply(
        new Edit.AddPolygon(
            ObjectKind.WALL,
            List.of(new Point(100, 100), new Point(600, 100), new Point(350, 500))));
    document.apply(new Edit.Place(ObjectKind.GATE, 3000, 3500));
    document.apply(new Edit.SetLevelField("modes", List.of("duel", "race")));
    document.apply(new Edit.SetLevelField("name", "Mine"));
    byte[] file = document.file("mine.json");
    // The file is readable JSON holding the whole level: nothing in it points to another file.
    String text = new String(file, StandardCharsets.UTF_8);
    assertTrue(text.contains("\"name\" : \"Mine\""), text);
    LevelDocument elsewhere = LevelDocument.open(file, "received.json", Shipped.defaults());
    assertEquals(document.level(), elsewhere.level());
  }

  @Test
  @Krav("FX_R11.02")
  void theLevelsNameBuilderDescriptionModesAndSettingsCanBeSet() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.apply(new Edit.Place(ObjectKind.GATE, 3000, 3500));
    document.apply(
        List.of(
            new Edit.SetLevelField("name", "Slungan"),
            new Edit.SetLevelField("builder", "Fredrik"),
            new Edit.SetLevelField("description", "Gravity is a sling here."),
            new Edit.SetLevelField("modes", List.of("race")),
            new Edit.SetLevelField("width", 12000),
            new Edit.SetLevelField("height", 9000.5),
            new Edit.SetLevelField("edge", LevelDef.EDGE_WRAP),
            new Edit.SetLevelField("uniformGravity", new Point(0, -20)),
            new Edit.SetLevelField("uniformGravity.x", 5),
            new Edit.SetLevelField("drag", 0.1),
            new Edit.SetLevelField("fuel", LevelDef.FUEL_SCARCE),
            new Edit.SetLevelField("gravityRole", "sling"),
            new Edit.SetLevelField("deadlyWalls", true),
            new Edit.SetLevelField("minView", 200),
            new Edit.SetLevelField("maxView", 3000)));
    LevelDef level =
        LevelDocument.open(document.file("slungan.json"), "slungan.json", DEFAULTS).level();
    assertEquals("Slungan", level.name());
    assertEquals("Fredrik", level.builder());
    assertEquals("Gravity is a sling here.", level.description());
    assertEquals(List.of("race"), level.modes());
    assertEquals(12000, level.width());
    assertEquals(9000.5, level.height());
    assertEquals(LevelDef.EDGE_WRAP, level.edge());
    assertEquals(new Point(5, -20), level.uniformGravity());
    assertEquals(0.1, level.drag());
    assertEquals(LevelDef.FUEL_SCARCE, level.fuel());
    assertEquals("sling", level.gravityRole());
    assertTrue(level.deadlyWalls());
    assertEquals(200, level.minView());
    assertEquals(3000, level.maxView());
  }

  @Test
  void theFormatVersionAndTheListsOfObjectsAreNotSetAsFields() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    assertThrows(
        IllegalArgumentException.class,
        () -> document.apply(new Edit.SetLevelField("formatVersion", 4)));
    assertThrows(
        IllegalArgumentException.class,
        () -> document.apply(new Edit.SetLevelField("walls", List.of())));
    assertThrows(
        IllegalArgumentException.class,
        () -> document.apply(new Edit.SetLevelField("width", "wide")));
    assertFalse(document.canUndo(), "nothing was changed");
  }

  @Test
  @Krav("FX_R11.02")
  void aLevelThatCouldNotBeReadBackIsNotSaved() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.apply(new Edit.SetLevelField("modes", List.of("race")));
    FormatException error = assertThrows(FormatException.class, () -> document.file("x.json"));
    assertTrue(error.getMessage().contains("gates"), error.getMessage());
    assertNull(document.fileName(), "the name is kept only when the level is saved");
    assertTrue(document.modified());
  }

  @Test
  @Krav("FX_R11.02")
  void aFileThatCannotBeReadIsAnErrorNamingTheFileAndTheField() {
    byte[] broken =
        new String(Shipped.bytes("levels/grottan.json"), StandardCharsets.UTF_8)
            .replace("\"width\"", "\"wide\"")
            .getBytes(StandardCharsets.UTF_8);
    FormatException error =
        assertThrows(
            FormatException.class, () -> LevelDocument.open(broken, "grottan.json", DEFAULTS));
    assertTrue(error.getMessage().contains("grottan.json"), error.getMessage());
    assertTrue(error.getMessage().contains("width"), error.getMessage());
  }

  @Test
  @Krav("FX_R11.05")
  void theDocumentIsModifiedUntilSavedOrUndoneBackToTheSavedLevel() {
    LevelDocument document =
        LevelDocument.open(Shipped.bytes("levels/grottan.json"), "grottan.json", DEFAULTS);
    assertFalse(document.modified());
    document.apply(new Edit.SetLevelField("name", "Grottan 2"));
    assertTrue(document.modified());
    document.undo();
    assertFalse(document.modified());
    document.redo();
    document.saved("grottan.json");
    assertFalse(document.modified());
  }
}
