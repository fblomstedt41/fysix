package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.LevelCheck;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.LevelObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.Problem;
import net.force2dev.fysix2.editorcore.api.Schema;
import net.force2dev.fysix2.editorcore.api.SchemaField;
import net.force2dev.fysix2.editorcore.api.Symmetry;
import net.force2dev.fysix2.format.api.DecorDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Decor drawn in the editor in layers behind and in front of the play field (FX_R11.18,
 * docs/adr/0106): line by line as a path is, its fields in the usual forms, every change undone,
 * and a decor the format refuses listed by the check.
 */
class DecorEditingTest {

  private static final EditorDefaults DEFAULTS = Shipped.defaults();

  private static ObjectId last(LevelDocument document) {
    List<LevelObject> objects = document.objects();
    for (int i = objects.size() - 1; i >= 0; i--) {
      if (objects.get(i).kind() == ObjectKind.DECOR) {
        return objects.get(i).id();
      }
    }
    throw new AssertionError("no decor");
  }

  private static DecorDef decor(LevelDocument document, ObjectId id) {
    return (DecorDef) document.object(id).def();
  }

  @Test
  @Krav("FX_R11.18")
  void decorIsDrawnBehindOrInFrontOfTheFieldEditedSavedAndUndone() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    LevelDef empty = document.level();
    document.apply(
        new Edit.AddDecor(
            DecorDef.BACK,
            List.of(new Point(100, 100), new Point(900, 300), new Point(500, 700)),
            true));
    ObjectId nebula = last(document);
    document.apply(
        new Edit.AddDecor(DecorDef.FRONT, List.of(new Point(0, 50), new Point(2000, 80)), false));
    ObjectId girder = last(document);
    assertEquals(DecorDef.BACK, decor(document, nebula).layer());
    assertTrue(decor(document, nebula).closed());
    assertEquals(DecorDef.FRONT, decor(document, girder).layer());
    assertFalse(decor(document, girder).closed());
    assertEquals(
        List.of("dekor-1", "dekor-2"),
        document.level().decor().stream().map(DecorDef::id).toList());
    // The defaults give what a drawn decor does not: how far, in which colour and how strong.
    DecorDef prototype = (DecorDef) DEFAULTS.prototype(ObjectKind.DECOR);
    assertEquals(prototype.parallax(), decor(document, girder).parallax());
    assertEquals(prototype.strength(), decor(document, girder).strength());
    // The usual forms: every field is the schema's, set by its path.
    document.apply(new Edit.SetField(girder, "parallax", 0.4));
    document.apply(new Edit.SetField(girder, "colour", DecorDef.SOLID));
    document.apply(new Edit.SetField(nebula, "layer", DecorDef.FRONT));
    document.apply(new Edit.MovePoint(girder, 1, new Point(2100, 90)));
    document.apply(new Edit.AddPoint(girder, 1, new Point(1000, 200)));
    DecorDef changed = decor(document, girder);
    assertEquals(0.4, changed.parallax());
    assertEquals(DecorDef.SOLID, changed.colour());
    assertEquals(
        List.of(new Point(0, 50), new Point(1000, 200), new Point(2100, 90)), changed.points());
    assertEquals(DecorDef.FRONT, decor(document, nebula).layer());
    // Saved and opened again, the same.
    LevelDocument reopened =
        LevelDocument.open(document.file("dekor.json"), "dekor.json", DEFAULTS);
    assertEquals(document.level().decor(), reopened.level().decor());
    // Undone step by step, back to the empty level.
    while (document.canUndo()) {
      document.undo();
    }
    assertEquals(empty, document.level());
  }

  @Test
  @Krav("FX_R11.18")
  void theSchemaOffersTheLayersAndColoursTheFormatTakesAndDescribesEveryField() {
    Schema schema = Schema.of(DEFAULTS);
    SchemaField layer = schema.field(DecorDef.class, "layer");
    assertEquals(DecorDef.LAYERS, layer.choices());
    assertEquals(DecorDef.COLOURS, schema.field(DecorDef.class, "colour").choices());
    for (SchemaField field : schema.fields(DecorDef.class)) {
      assertFalse(field.description().isBlank(), field.path());
    }
  }

  @Test
  @Krav("FX_R11.18")
  void decorMovesTurnsAndMirrorsAsItsPointsAndKeepsItsDepthAndStrength() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.setSymmetry(Symmetry.LEFT_RIGHT);
    double width = document.level().width();
    document.apply(
        new Edit.AddDecor(DecorDef.BACK, List.of(new Point(100, 100), new Point(300, 200)), false));
    List<DecorDef> both = document.level().decor();
    assertEquals(2, both.size(), "the decor and its image");
    assertEquals(new Point(width - 100, 100), both.get(1).points().get(0));
    ObjectId id = document.idOf(ObjectKind.DECOR, 0);
    document.apply(new Edit.Scale(List.of(id), 200, 150, 2));
    DecorDef scaled = decor(document, id);
    assertEquals(new Point(0, 50), scaled.points().get(0));
    assertEquals(both.get(0).parallax(), scaled.parallax());
    assertEquals(both.get(0).strength(), scaled.strength());
  }

  @Test
  @Krav("FX_R11.18")
  void decorTheFormatRefusesIsListedByTheCheckAndALayerTheFormatLacksIsRefused() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.apply(
        new Edit.AddDecor(DecorDef.BACK, List.of(new Point(100, 100), new Point(300, 200)), false));
    ObjectId id = last(document);
    document.apply(new Edit.SetField(id, "strength", 0.9));
    List<Problem> found = LevelCheck.check(document.level(), Shipped.play());
    assertTrue(
        found.stream().anyMatch(p -> p.message().contains("decor[dekor-1].strength")),
        found.toString());
    document.apply(new Edit.AddDecor(DecorDef.FRONT, List.of(new Point(1, 1)), false));
    assertThrows(
        net.force2dev.fysix2.format.api.FormatException.class,
        () -> document.file("en-punkt.json"),
        "one point is too few to save");
    assertThrows(
        IllegalArgumentException.class,
        () ->
            document.apply(
                new Edit.AddDecor("middle", List.of(new Point(1, 1), new Point(2, 2)), false)));
  }
}
