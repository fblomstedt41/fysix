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
import net.force2dev.fysix2.format.api.BaseDef;
import net.force2dev.fysix2.format.api.FlagDef;
import net.force2dev.fysix2.format.api.HoldZoneDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The editor places the team modes' objects, changes each of their fields, sets the modes and the
 * start points' teams, and a level it saves reads back the same (docs/adr/0081).
 */
class TeamObjectsEditorTest {

  /** The kinds of object of the team modes, which a level holds only for their modes. */
  static final List<ObjectKind> TEAM_KINDS =
      List.of(
          ObjectKind.FLAG,
          ObjectKind.BALL,
          ObjectKind.CRYSTAL,
          ObjectKind.BASE,
          ObjectKind.HOLD_ZONE);

  private static final EditorDefaults DEFAULTS = Shipped.defaults();

  private static ObjectId place(LevelDocument document, ObjectKind kind, double x, double y) {
    document.apply(new Edit.Place(kind, x, y));
    List<LevelObject> objects = document.objects();
    for (int i = objects.size() - 1; ; i--) {
      if (objects.get(i).kind() == kind) {
        return objects.get(i).id();
      }
    }
  }

  private static LevelDef reopened(LevelDocument document) {
    return LevelDocument.open(document.file("lag.json"), "lag.json", DEFAULTS).level();
  }

  private static List<String> errors(LevelDocument document) {
    return LevelCheck.check(document.level(), document.mission(), Shipped.play()).stream()
        .filter(problem -> problem.severity() == Problem.Severity.ERROR)
        .map(Problem::message)
        .toList();
  }

  @Test
  @Krav({"FX_R11.04", "FX_R07.03.13"})
  void theTeamModesObjectsArePlacedChangedAndSavedAsTheyAre() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    ObjectId base0 = place(document, ObjectKind.BASE, 1000, 1000);
    ObjectId base1 = place(document, ObjectKind.BASE, 5000, 1000);
    document.apply(new Edit.SetField(base1, "team", 1));
    ObjectId flag0 = place(document, ObjectKind.FLAG, 1000, 1000);
    ObjectId flag1 = place(document, ObjectKind.FLAG, 5000, 1000);
    document.apply(new Edit.SetField(flag1, "team", 1));
    ObjectId ball = place(document, ObjectKind.BALL, 3000, 600);
    ObjectId crystal = place(document, ObjectKind.CRYSTAL, 2000, 3200);
    ObjectId zone = place(document, ObjectKind.HOLD_ZONE, 4500, 3200);
    ObjectId moon = place(document, ObjectKind.BODY, 3000, 2000);
    document.apply(
        new Edit.SetLevelField(
            "modes",
            List.of(
                "duel",
                LevelDef.MODE_BATTLE,
                LevelDef.MODE_FLAG,
                LevelDef.MODE_COLLECT,
                LevelDef.MODE_BALL,
                LevelDef.MODE_HOLD)));
    assertEquals(document.level(), reopened(document), "placed, as saved");
    assertEquals(List.of(), errors(document), "a level for every team mode");
    // Each field changed.
    document.apply(new Edit.SetField(flag0, "x", 1050.0));
    document.apply(new Edit.SetField(flag0, "y", 980.0));
    document.apply(new Edit.SetField(flag0, "radius", 8.0));
    document.apply(new Edit.SetField(flag0, "mass", 5.0));
    document.apply(new Edit.SetField(flag0, "id", "röd"));
    // The teams change places: bases and flags together, as a mode needs them.
    document.apply(new Edit.SetField(base0, "team", 1));
    document.apply(new Edit.SetField(base1, "team", 0));
    document.apply(new Edit.SetField(flag0, "team", 1));
    document.apply(new Edit.SetField(flag1, "team", 0));
    document.apply(new Edit.SetField(base0, "radius", 200.0));
    document.apply(new Edit.SetField(base1, "x", 4900.0));
    document.apply(new Edit.SetField(base1, "y", 1100.0));
    document.apply(new Edit.SetField(flag1, "x", 4900.0));
    document.apply(new Edit.SetField(flag1, "y", 1100.0));
    ObjectId every = place(document, ObjectKind.BASE, 3000, 3500);
    document.apply(new Edit.SetField(every, "team", BaseDef.ANY_TEAM));
    document.apply(new Edit.SetField(ball, "mass", 60.0));
    document.apply(new Edit.SetField(ball, "radius", 14.0));
    document.apply(new Edit.SetField(ball, "x", 3100.0));
    document.apply(new Edit.SetField(crystal, "mass", 3.0));
    document.apply(new Edit.SetField(crystal, "radius", 4.0));
    document.apply(new Edit.SetField(crystal, "y", 3100.0));
    String moonName = document.level().bodies().get(0).id();
    document.apply(new Edit.SetField(zone, "body", moonName));
    document.apply(new Edit.SetField(zone, "inner", 260.0));
    document.apply(new Edit.SetField(zone, "outer", 400.0));
    document.apply(new Edit.SetField(document.idOf(ObjectKind.SPAWN, 0), "team", 0));
    document.apply(new Edit.SetField(document.idOf(ObjectKind.SPAWN, 1), "team", 1));
    LevelDef saved = reopened(document);
    assertEquals(document.level(), saved, "changed, as saved");
    FlagDef red = saved.flags().get(0);
    assertEquals(new FlagDef("röd", 1050, 980, 8, 5, 1), red);
    assertEquals(
        new HoldZoneDef(saved.holdZones().get(0).id(), 4500, 3200, moonName, 260, 400),
        saved.holdZones().get(0));
    assertEquals(0, saved.spawns().get(0).team());
    assertEquals(SpawnDef.ANY_TEAM, saved.spawns().get(2).team());
    assertTrue(saved.bases().stream().anyMatch(b -> b.team() == BaseDef.ANY_TEAM));
    assertEquals(60, saved.balls().get(0).mass());
    assertEquals(3, saved.crystals().get(0).mass());
    assertTrue(moon != null);
  }

  @Test
  @Krav({"FX_R11.12", "FX_R07.03.13"})
  void aFlagOutsideItsTeamsBaseIsAnErrorTheEditorNames() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    place(document, ObjectKind.BASE, 1000, 1000);
    ObjectId base1 = place(document, ObjectKind.BASE, 5000, 1000);
    document.apply(new Edit.SetField(base1, "team", 1));
    ObjectId flag0 = place(document, ObjectKind.FLAG, 1000, 1000);
    ObjectId flag1 = place(document, ObjectKind.FLAG, 5000, 1000);
    document.apply(new Edit.SetField(flag1, "team", 1));
    document.apply(new Edit.SetLevelField("modes", List.of(LevelDef.MODE_FLAG)));
    assertEquals(List.of(), errors(document));
    document.apply(new Edit.SetField(flag0, "x", 3000.0));
    List<String> errors = errors(document);
    assertEquals(1, errors.size(), errors.toString());
    assertTrue(errors.get(0).contains("must stand in a base of its team"), errors.toString());
  }
}
