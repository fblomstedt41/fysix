package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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
import net.force2dev.fysix2.format.api.AtmosphereDef;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The editor gives a body an atmosphere, changes its height and drag, takes it away again, and a
 * level it saves reads back the same (FX_R04.30, docs/adr/0086).
 */
class AtmosphereEditorTest {

  private static final EditorDefaults DEFAULTS = Shipped.defaults();

  private static ObjectId lastBody(LevelDocument document) {
    List<LevelObject> objects = document.objects();
    for (int i = objects.size() - 1; ; i--) {
      if (objects.get(i).kind() == ObjectKind.BODY) {
        return objects.get(i).id();
      }
    }
  }

  private static LevelDef reopened(LevelDocument document) {
    return LevelDocument.open(document.file("luft.json"), "luft.json", DEFAULTS).level();
  }

  private static List<String> errors(LevelDocument document) {
    return LevelCheck.check(document.level(), document.mission(), Shipped.play()).stream()
        .filter(problem -> problem.severity() == Problem.Severity.ERROR)
        .map(Problem::message)
        .toList();
  }

  @Test
  @Krav({"FX_R04.30", "FX_R07.04"})
  void aBodyIsGivenAirItsFieldsAreChangedAndTheLevelSavesAsItIs() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.apply(new Edit.Place(ObjectKind.BODY, 3000, 2000));
    ObjectId planet = lastBody(document);
    assertNull(((BodyDef) document.object(planet).def()).atmosphere(), "a new body has no air");
    document.apply(new Edit.SetField(planet, "atmosphere", DEFAULTS.atmosphere()));
    assertEquals(DEFAULTS.atmosphere(), ((BodyDef) document.object(planet).def()).atmosphere());
    document.apply(new Edit.SetField(planet, "atmosphere.height", 150.0));
    document.apply(new Edit.SetField(planet, "atmosphere.drag", 1.5));
    LevelDef saved = reopened(document);
    assertEquals(document.level(), saved, "as saved");
    assertEquals(new AtmosphereDef(150, 1.5), saved.bodies().get(0).atmosphere());
    assertEquals(List.of(), errors(document));
    // The check names a drag beyond the bound, as the format does.
    document.apply(new Edit.SetField(planet, "atmosphere.drag", 20.0));
    assertTrue(
        errors(document).stream().anyMatch(e -> e.contains("atmosphere.drag")),
        "named: " + errors(document));
    // Taken away again.
    document.apply(new Edit.SetField(planet, "atmosphere", null));
    assertNull(reopened(document).bodies().get(0).atmosphere());
  }
}
