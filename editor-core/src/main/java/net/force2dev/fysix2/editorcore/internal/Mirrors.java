package net.force2dev.fysix2.editorcore.internal;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.editorcore.api.LevelObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.Symmetry;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;

/**
 * The mirror (FX_R11.10): an object placed with a symmetry on gets its images, and when one of a
 * group is changed, the others are made its images again; when one is removed, all go.
 */
public final class Mirrors {

  /**
   * The fields each image keeps of its own when it is made again from another: its name, and a
   * gate's place in the race, which must differ.
   */
  private static final List<String> OWN = List.of("id", "number");

  private Mirrors() {}

  /**
   * The transforms of a symmetry, the identity first.
   *
   * @param symmetry the symmetry
   * @param width the field's width
   * @param height the field's height
   * @return the transforms
   */
  public static List<Affine> transforms(Symmetry symmetry, double width, double height) {
    Affine leftRight = Affine.mirrorX(width / 2);
    Affine topBottom = Affine.mirrorY(height / 2);
    return switch (symmetry) {
      case NONE -> List.of(Affine.IDENTITY);
      case LEFT_RIGHT -> List.of(Affine.IDENTITY, leftRight);
      case TOP_BOTTOM -> List.of(Affine.IDENTITY, topBottom);
      case HALF_TURN ->
          List.of(Affine.IDENTITY, Affine.rotation(width / 2, height / 2, StrictMath.PI));
      case QUARTERS -> List.of(Affine.IDENTITY, leftRight, topBottom, leftRight.then(topBottom));
    };
  }

  /**
   * Gives a newly made object its images.
   *
   * @param state the state with the object in it
   * @param placed the object
   * @param symmetry the symmetry on
   * @param maker gives each image an id and a name, and puts it in the state
   * @return the state with the images and their group
   */
  public static State images(State state, LevelObject placed, Symmetry symmetry, ImageMaker maker) {
    if (symmetry == Symmetry.NONE) {
      return state;
    }
    LevelDef settings = state.settings();
    List<Affine> transforms = transforms(symmetry, settings.width(), settings.height());
    List<ObjectId> members = new ArrayList<>(List.of(placed.id()));
    List<Integer> numbers = new ArrayList<>(List.of(0));
    List<Point> places = new ArrayList<>(List.of(Shapes.middle(placed.def())));
    State next = state;
    for (int k = 1; k < transforms.size(); k++) {
      Record image = image(next, placed.def(), transforms.get(k));
      Point place = Shapes.middle(image);
      if (onePlace(places, place)) {
        // On the mirror line: the image would lie on an object already there.
        continue;
      }
      places.add(place);
      LevelObject made = maker.make(next, image);
      next = maker.insert(next, made);
      members.add(made.id());
      numbers.add(k);
    }
    if (members.size() == 1) {
      return next;
    }
    List<MirrorGroup> groups = new ArrayList<>(next.mirrors());
    groups.add(new MirrorGroup(symmetry, members, numbers));
    return new State(next.settings(), next.objects(), groups);
  }

  /**
   * Keeps the groups whole after an edit: when one of a group has changed, the others are made its
   * images again; when one has been removed, the others go with it.
   *
   * @param before the state before the edit
   * @param after the state after it
   * @return the state with the groups whole
   */
  public static State follow(State before, State after) {
    List<LevelObject> objects = new ArrayList<>(after.objects());
    List<MirrorGroup> groups = new ArrayList<>();
    for (MirrorGroup group : after.mirrors()) {
      boolean whole = true;
      for (ObjectId member : group.members()) {
        whole &= after.find(member) >= 0;
      }
      if (!whole) {
        objects.removeIf(object -> group.members().contains(object.id()));
        continue;
      }
      groups.add(group);
    }
    State next = new State(after.settings(), objects, groups);
    boolean resized =
        before.settings().width() != after.settings().width()
            || before.settings().height() != after.settings().height();
    for (MirrorGroup group : groups) {
      int driver = -1;
      for (int i = 0; i < group.members().size() && driver < 0; i++) {
        Record was = before.def(group.members().get(i));
        if (was != null && !was.equals(next.def(group.members().get(i)))) {
          driver = i;
        }
      }
      if (driver < 0 && resized) {
        // The lines go through the field's middle, which has moved.
        driver = 0;
      }
      if (driver >= 0) {
        next = redraw(next, group, driver);
      }
    }
    return next;
  }

  /** Makes every member of a group but one that one's image again. */
  private static State redraw(State state, MirrorGroup group, int driver) {
    LevelDef settings = state.settings();
    List<Affine> transforms = transforms(group.symmetry(), settings.width(), settings.height());
    Affine from = transforms.get(group.transforms().get(driver)).inverse();
    Record source = state.def(group.members().get(driver));
    List<LevelObject> objects = new ArrayList<>(state.objects());
    for (int i = 0; i < group.members().size(); i++) {
      if (i == driver) {
        continue;
      }
      ObjectId member = group.members().get(i);
      Affine to = from.then(transforms.get(group.transforms().get(i)));
      Record image = mapped(state, source, to, group.symmetry());
      Map<String, Object> own = new LinkedHashMap<>();
      Record current = state.def(member);
      for (String field : OWN) {
        if (RecordFields.names(current.getClass()).contains(field)) {
          own.put(field, RecordFields.get(current, field));
        }
      }
      int at = state.find(member);
      objects.set(at, new LevelObject(member, RecordFields.copy(image, own)));
    }
    return state.withObjects(objects);
  }

  /** An object taken through a transform, its orbit round the image of the body it circles. */
  private static Record mapped(State state, Record def, Affine to, Symmetry symmetry) {
    Record image = image(state, def, to);
    if (image instanceof BodyDef body && body.orbit() != null && body.orbit().around() != null) {
      String parent = imageOf(state, body.orbit().around(), to, symmetry);
      return RecordFields.with(body, "orbit.around", parent);
    }
    return image;
  }

  /**
   * An object taken through a transform. A moon keeps its orbit relative to the body it circles,
   * mirrored or turned with the rest.
   */
  private static Record image(State state, Record def, Affine to) {
    List<BodyDef> bodies = new ArrayList<>();
    List<String> names = new ArrayList<>();
    for (LevelObject object : state.objects()) {
      if (object.def() instanceof BodyDef body) {
        bodies.add(body);
        names.add(body.id());
      }
    }
    return new Transforms(bodies, names).apply(def, to);
  }

  /**
   * The name of the body that is a body's image under a transform: its mirror image in its own
   * group, or the body itself when it has none, as a body on the mirror line.
   */
  private static String imageOf(State state, String name, Affine to, Symmetry symmetry) {
    for (MirrorGroup group : state.mirrors()) {
      if (group.symmetry() != symmetry) {
        continue;
      }
      LevelDef settings = state.settings();
      List<Affine> transforms = transforms(symmetry, settings.width(), settings.height());
      for (int p = 0; p < group.members().size(); p++) {
        Record member = state.def(group.members().get(p));
        if (member instanceof BodyDef body && body.id().equals(name)) {
          Affine wanted = transforms.get(group.transforms().get(p)).then(to);
          for (int q = 0; q < group.members().size(); q++) {
            if (transforms.get(group.transforms().get(q)).near(wanted)) {
              return ((BodyDef) state.def(group.members().get(q))).id();
            }
          }
        }
      }
    }
    return name;
  }

  private static boolean onePlace(List<Point> places, Point place) {
    for (Point p : places) {
      if (StrictMath.abs(p.x() - place.x()) < 1e-6 && StrictMath.abs(p.y() - place.y()) < 1e-6) {
        return true;
      }
    }
    return false;
  }

  /** Gives a new image an id and a name, and puts it in a state. */
  public interface ImageMaker {

    /**
     * Gives an image an id and a name of its own.
     *
     * @param state the state it is to go in
     * @param def the image
     * @return the object
     */
    LevelObject make(State state, Record def);

    /**
     * Puts an object in a state where the level file has its kind.
     *
     * @param state the state
     * @param object the object
     * @return the state with it
     */
    State insert(State state, LevelObject object);
  }
}
