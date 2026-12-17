package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.WormholeDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The editor places a wormhole's mouths, each new mouth paired with the one that has no pair, and a
 * level it saves reads back the same (FX_R07.03.15, docs/adr/0115). Its check names a mouth that
 * leads nowhere.
 */
class WormholeEditorTest {

  private static final EditorDefaults DEFAULTS = Shipped.defaults();

  private static ObjectId place(LevelDocument document, double x, double y) {
    document.apply(new Edit.Place(ObjectKind.WORMHOLE, x, y));
    List<LevelObject> objects = document.objects();
    for (int i = objects.size() - 1; ; i--) {
      if (objects.get(i).kind() == ObjectKind.WORMHOLE) {
        return objects.get(i).id();
      }
    }
  }

  private static LevelDef reopened(LevelDocument document) {
    return LevelDocument.open(document.file("maskhal.json"), "maskhal.json", DEFAULTS).level();
  }

  private static List<String> errors(LevelDocument document) {
    return LevelCheck.check(document.level(), document.mission(), Shipped.play()).stream()
        .filter(problem -> problem.severity() == Problem.Severity.ERROR)
        .map(Problem::message)
        .toList();
  }

  @Test
  @Krav({"FX_R07.03.15", "FX_R11.04"})
  void theSecondMouthPlacedIsPairedWithTheFirstAndTheLevelIsSavedAsItIs() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    place(document, 1000, 1000);
    WormholeDef first = document.level().wormholes().get(0);
    assertEquals("", first.pair(), "alone, it leads nowhere yet");
    assertEquals(document.level(), reopened(document), "a mouth not yet paired is saved");
    assertTrue(
        errors(document).stream().anyMatch(e -> e.contains(first.id())),
        "the check names it: " + errors(document));
    ObjectId second = place(document, 4000, 3000);
    List<WormholeDef> mouths = document.level().wormholes();
    assertEquals(2, mouths.size());
    assertEquals(mouths.get(1).id(), mouths.get(0).pair());
    assertEquals(mouths.get(0).id(), mouths.get(1).pair());
    assertEquals(List.of(), errors(document), "a pair the game plays");
    assertEquals(document.level(), reopened(document), "paired, as saved");
    // Its radius and its place changed in the panel, and a third mouth waits for a fourth.
    document.apply(new Edit.SetField(second, "radius", 60.0));
    document.apply(new Edit.SetField(second, "x", 4200.0));
    assertEquals(
        new WormholeDef(mouths.get(1).id(), 4200, 3000, 60, mouths.get(0).id()),
        document.level().wormholes().get(1));
    place(document, 2500, 3500);
    assertEquals("", document.level().wormholes().get(2).pair());
    place(document, 2500, 600);
    assertEquals(
        document.level().wormholes().get(3).id(), document.level().wormholes().get(2).pair());
    assertEquals(List.of(), errors(document));
    assertEquals(document.level(), reopened(document));
  }

  @Test
  @Krav({"FX_R07.03.15", "FX_R11.04"})
  void aMouthRenamedIsRenamedInItsPair() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    ObjectId first = place(document, 1000, 1000);
    place(document, 4000, 3000);
    document.apply(new Edit.SetField(first, "id", "Porten"));
    assertEquals("Porten", document.level().wormholes().get(1).pair());
    assertEquals(List.of(), errors(document));
  }
}
