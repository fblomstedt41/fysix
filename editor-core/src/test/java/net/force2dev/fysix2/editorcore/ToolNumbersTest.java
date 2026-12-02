package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.Snapping;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * What the editor's tools compute is rounded where it lies within rounding of zero, so that the
 * level format's smallest number does not refuse it and the level can be saved (architecture review
 * W5, round 4, D8).
 */
class ToolNumbersTest {

  private static final EditorDefaults DEFAULTS = Shipped.defaults();

  @Test
  @Krav({"FX_R11.03", "FX_R11.04"})
  void aSnappedWallATurnedVelocityAndATurnedCornerComeOutAsZeroWhereZeroIsMeant() {
    // A wall drawn straight up from (0, 0) with snapping on: cos of a quarter turn is 6e-17.
    Point up = Snapping.toAngle(new Point(0, 0), new Point(0.3, 500), Math.toRadians(15));
    assertEquals(0.0, up.x(), 0.0, "straight up from 0 is at 0");
    assertEquals(Math.hypot(0.3, 500), up.y(), 1e-9, "the line keeps its length");

    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.apply(
        new Edit.AddPolygon(
            ObjectKind.WALL,
            List.of(new Point(0, 0), new Point(100, 0), new Point(100, 100), new Point(0, 100))));
    document.apply(new Edit.Place(ObjectKind.FREE_BODY, 2000, 2000));
    ObjectId wall = last(document, ObjectKind.WALL);
    ObjectId stone = last(document, ObjectKind.FREE_BODY);
    document.apply(new Edit.SetField(stone, "velocityX", 0.0));
    document.apply(new Edit.SetField(stone, "velocityY", 10.0));

    // A quarter turn of each about the field's corner and the stone.
    document.apply(new Edit.Rotate(List.of(wall), 0, 0, Math.PI / 2));
    document.apply(new Edit.Rotate(List.of(stone), 2000, 2000, Math.PI / 2));

    for (Point corner : document.level().walls().get(0).points()) {
      assertTrue(corner.x() == 0 || Math.abs(corner.x()) >= 1e-6, "a corner's x is " + corner.x());
      assertTrue(corner.y() == 0 || Math.abs(corner.y()) >= 1e-6, "a corner's y is " + corner.y());
    }
    FreeBodyDef turned = document.level().freeBodies().get(0);
    assertEquals(-10.0, turned.velocityX(), 1e-9);
    assertEquals(0.0, turned.velocityY(), 0.0, "upward turned to the left, nothing left upward");

    // And the level, its numbers within the format's bounds, is saved.
    byte[] file = document.file("verktyg.json");
    assertTrue(file.length > 0);
  }

  private static ObjectId last(LevelDocument document, ObjectKind kind) {
    return document.objects().stream()
        .filter(o -> o.kind() == kind)
        .reduce((a, b) -> b)
        .orElseThrow()
        .id();
  }
}
