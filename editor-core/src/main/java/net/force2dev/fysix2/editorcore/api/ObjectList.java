package net.force2dev.fysix2.editorcore.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.editorcore.internal.Levels;
import net.force2dev.fysix2.editorcore.internal.Shapes;
import net.force2dev.fysix2.editorcore.internal.Transforms;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.GravityPointDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WormholeDef;

/**
 * The list of a level's objects, with search by name and the place to go to for each (FX_R11.24).
 */
public final class ObjectList {

  private ObjectList() {}

  /**
   * The objects whose names hold a text.
   *
   * @param document the level
   * @param query the text, matched anywhere in the name without regard to case; empty for all
   * @return the objects found, in the order of the file
   */
  public static List<ListedObject> search(LevelDocument document, String query) {
    String wanted = query.strip().toLowerCase(Locale.ROOT);
    List<ListedObject> found = new ArrayList<>();
    for (ListedObject listed : all(document)) {
      if (listed.name().toLowerCase(Locale.ROOT).contains(wanted)) {
        found.add(listed);
      }
    }
    return found;
  }

  /**
   * Where to go to see an object.
   *
   * @param document the level
   * @param id the object
   * @return its line of the list
   * @throws IllegalArgumentException when the level has no such object
   */
  public static ListedObject locate(LevelDocument document, ObjectId id) {
    for (ListedObject listed : all(document)) {
      if (listed.id().equals(id)) {
        return listed;
      }
    }
    throw new IllegalArgumentException("the level has no object " + id);
  }

  private static List<ListedObject> all(LevelDocument document) {
    List<BodyDef> bodies = document.level().bodies();
    Transforms orbits = new Transforms(bodies, List.of());
    List<ListedObject> listed = new ArrayList<>();
    int spawns = 0;
    for (LevelObject object : document.objects()) {
      Record def = object.def();
      String name = Levels.name(def);
      if (name == null) {
        name = object.kind().listName() + "[" + spawns++ + "]";
      }
      double[] box = Shapes.box(def);
      Point middle = new Point((box[0] + box[2]) / 2, (box[1] + box[3]) / 2);
      double width = box[2] - box[0];
      double height = box[3] - box[1];
      switch (def) {
        case BodyDef body -> {
          middle = orbits.atTimeZero(body.id());
          width = 2 * body.radius();
          height = width;
        }
        case FreeBodyDef free -> {
          width = 2 * free.radius();
          height = width;
        }
        case GravityPointDef point -> {
          width = 2 * point.coreRadius();
          height = width;
        }
        case WormholeDef mouth -> {
          width = 2 * mouth.radius();
          height = width;
        }
        case PadDef pad -> width = pad.width();
        case GateDef gate -> {
          double across = StrictMath.toRadians(gate.directionDegrees());
          width = StrictMath.abs(gate.width() * StrictMath.sin(across));
          height = StrictMath.abs(gate.width() * StrictMath.cos(across));
        }
        default -> {}
      }
      listed.add(new ListedObject(object.id(), name, middle.x(), middle.y(), width, height));
    }
    return listed;
  }
}
