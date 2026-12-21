package net.force2dev.fysix2.editorcore.internal;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.LevelObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.Symmetry;
import net.force2dev.fysix2.format.api.BlockDef;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.DecorDef;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WaveDef;
import net.force2dev.fysix2.format.api.WormholeDef;

/**
 * Carries out edits: each takes a state and gives a new one, or refuses with an {@link
 * IllegalArgumentException} and leaves nothing changed.
 */
public final class Editor {

  private final EditorDefaults defaults;
  private final MissionEditor missions;
  private long nextSerial;
  private Symmetry symmetry = Symmetry.NONE;

  /**
   * Creates the editor of one document.
   *
   * @param defaults what placed objects start as
   */
  public Editor(EditorDefaults defaults) {
    this.defaults = defaults;
    this.missions = new MissionEditor(defaults);
  }

  /**
   * Sets the mirror for the objects placed from now on (FX_R11.10).
   *
   * @param symmetry the symmetry, {@link Symmetry#NONE} for none
   */
  public void symmetry(Symmetry symmetry) {
    this.symmetry = symmetry;
  }

  /**
   * The mirror on.
   *
   * @return the symmetry objects are placed with
   */
  public Symmetry symmetry() {
    return symmetry;
  }

  /**
   * A new id, never given before by this editor.
   *
   * @param kind the kind of object
   * @return the id
   */
  public ObjectId newId(ObjectKind kind) {
    return new ObjectId(kind, nextSerial++);
  }

  /**
   * The state of a level as it is opened: each object with a new id.
   *
   * @param level the level
   * @return the state
   */
  public State open(LevelDef level) {
    List<LevelObject> objects = new ArrayList<>();
    for (Map.Entry<ObjectKind, Record> object : Levels.objects(level)) {
      objects.add(new LevelObject(newId(object.getKey()), object.getValue()));
    }
    return new State(Levels.settings(level), objects, List.of(), null);
  }

  /**
   * Carries out an edit.
   *
   * @param state the state before
   * @param edit the edit
   * @return the state after
   * @throws IllegalArgumentException when the edit cannot be carried out
   */
  public State apply(State state, Edit edit) {
    State next =
        switch (edit) {
          case Edit.SetLevelField set -> setLevelField(state, set);
          case Edit.SetField set -> setField(state, set);
          case Edit.Place place -> place(state, place);
          case Edit.AddPolygon polygon -> addPolygon(state, polygon);
          case Edit.AddPath path -> addPath(state, path);
          case Edit.AddDecor decor -> addDecor(state, decor);
          case Edit.PlaceBlock block -> placeBlock(state, block);
          case Edit.RenameGroup rename -> renameGroup(state, rename);
          case Edit.Move move -> {
            finite(move.dx(), move.dy());
            yield transform(state, move.targets(), Affine.translation(move.dx(), move.dy()));
          }
          case Edit.Rotate turn -> {
            finite(turn.centerX(), turn.centerY(), turn.radians());
            yield transform(
                state,
                turn.targets(),
                Affine.rotation(turn.centerX(), turn.centerY(), turn.radians()));
          }
          case Edit.Scale scale -> {
            finite(scale.centerX(), scale.centerY(), scale.factor());
            if (!(scale.factor() > 0)) {
              throw new IllegalArgumentException("a scale must be greater than zero: " + scale);
            }
            yield transform(
                state,
                scale.targets(),
                Affine.scaling(scale.centerX(), scale.centerY(), scale.factor()));
          }
          case Edit.Copy copy -> copy(state, copy);
          case Edit.Delete delete -> delete(state, delete);
          case Edit.AddPoint add -> corners(state, add.target(), add.index(), add.point(), 0);
          case Edit.MovePoint move -> corners(state, move.target(), move.index(), move.point(), 1);
          case Edit.RemovePoint remove -> corners(state, remove.target(), remove.index(), null, 2);
          case Edit.SetMission set -> missions.set(state, set);
          case Edit.SetMissionField set -> missions.setField(state, set);
          case Edit.AddMissionEntry add -> missions.add(state, add);
          case Edit.RemoveMissionEntry remove -> missions.remove(state, remove);
        };
    // A changed object's mirror images follow it; a removed one's go with it.
    return Mirrors.follow(state, next);
  }

  private static State setLevelField(State state, Edit.SetLevelField set) {
    String head = head(set.path());
    if (head.equals("formatVersion")) {
      throw new IllegalArgumentException("formatVersion: the editor writes the current version");
    }
    for (ObjectKind kind : ObjectKind.values()) {
      if (head.equals(kind.listName())) {
        throw new IllegalArgumentException(
            head + ": objects are placed, copied and removed, not set as a list");
      }
    }
    return state.withSettings(RecordFields.with(state.settings(), set.path(), set.value()));
  }

  private static State setField(State state, Edit.SetField set) {
    int at = existing(state, set.target());
    LevelObject object = state.objects().get(at);
    Record changed = RecordFields.with(object.def(), set.path(), set.value());
    if (changed instanceof EnemyDef enemy && set.path().equals("behaviour")) {
      // A ship names an object only for the behaviour that uses it: the others are let go in the
      // same step (FX_R12.07).
      for (String field : EnemyDef.NAMING_FIELDS) {
        if (!field.equals(EnemyDef.uses(enemy.behaviour()))) {
          changed = RecordFields.with(changed, field, "");
        }
      }
    }
    if (changed instanceof MotherShipDef mother
        && set.path().equals("behaviour")
        && !MotherShipDef.PATH.equals(mother.behaviour())) {
      // A mother ship names a path only while it follows one (docs/adr/0084).
      changed = RecordFields.with(changed, "path", "");
    }
    List<LevelObject> objects = new ArrayList<>(state.objects());
    objects.set(at, new LevelObject(object.id(), changed));
    if (set.path().equals("id")) {
      String old = Levels.name(object.def());
      String now = Levels.name(changed);
      if (now.isBlank()) {
        throw new IllegalArgumentException("id: a name is needed");
      }
      if (!now.equals(old) && names(state).contains(now)) {
        throw new IllegalArgumentException("id: '" + now + "' is already the name of an object");
      }
      // What names the object goes on naming it: a moon its body, a computer ship its path, zone
      // or escorted ship.
      Map<String, String> renamed = new LinkedHashMap<>();
      renamed.put(old, now);
      for (int i = 0; i < objects.size(); i++) {
        LevelObject other = objects.get(i);
        objects.set(
            i,
            new LevelObject(other.id(), References.renamed(other.def(), object.kind(), renamed)));
      }
      // And the mission's goals and events that name it (FX_R10.12).
      return state
          .withObjects(objects)
          .withMission(MissionEditor.renamedObject(state.mission(), old, now));
    }
    return state.withObjects(objects);
  }

  /**
   * Renames a group of computer ships in every ship of it and every wave that sends it (FX_R11.22).
   */
  private static State renameGroup(State state, Edit.RenameGroup rename) {
    String from = rename.from();
    String to = rename.to() == null ? "" : rename.to().strip();
    if (to.isEmpty()) {
      throw new IllegalArgumentException("group: a name is needed");
    }
    List<String> groups = new ArrayList<>();
    for (LevelObject object : state.objects()) {
      if (object.def() instanceof EnemyDef enemy && !enemy.group().isEmpty()) {
        groups.add(enemy.group());
      }
    }
    for (WaveDef wave : state.settings().waves()) {
      groups.addAll(wave.groups());
    }
    if (!groups.contains(from)) {
      throw new IllegalArgumentException("group: no ship and no wave has the group '" + from + "'");
    }
    if (!to.equals(from) && groups.contains(to)) {
      throw new IllegalArgumentException("group: '" + to + "' is already the name of a group");
    }
    List<LevelObject> objects = new ArrayList<>();
    for (LevelObject object : state.objects()) {
      objects.add(
          object.def() instanceof EnemyDef enemy && enemy.group().equals(from)
              ? new LevelObject(object.id(), RecordFields.with(enemy, "group", to))
              : object);
    }
    List<WaveDef> waves = new ArrayList<>();
    for (WaveDef wave : state.settings().waves()) {
      List<String> sent = new ArrayList<>();
      for (String group : wave.groups()) {
        sent.add(group.equals(from) ? to : group);
      }
      waves.add(new WaveDef(sent, wave.pause()));
    }
    return state
        .withObjects(objects)
        .withSettings(RecordFields.with(state.settings(), "waves", waves))
        .withMission(MissionEditor.renamedGroup(state.mission(), from, to));
  }

  private State place(State state, Edit.Place place) {
    finite(place.x(), place.y());
    Record prototype = defaults.prototype(place.kind());
    Point middle = Shapes.middle(prototype);
    Record placed =
        transforms(state, List.of())
            .apply(prototype, Affine.translation(place.x() - middle.x(), place.y() - middle.y()));
    LevelObject made = named(state, place.kind(), placed, List.of());
    if (made.def() instanceof WormholeDef mouth) {
      return pairedMouth(state, made.id(), mouth);
    }
    return withImages(state, made);
  }

  /**
   * Places a wormhole's mouth paired with the first of the level's mouths that has no pair, which
   * is paired with it back; with none such, it names none and waits for the next mouth placed
   * (docs/adr/0115).
   */
  private State pairedMouth(State state, ObjectId id, WormholeDef mouth) {
    List<LevelObject> objects = new ArrayList<>(state.objects());
    String pair = "";
    for (int i = 0; i < objects.size(); i++) {
      if (objects.get(i).def() instanceof WormholeDef lone && !paired(objects, lone)) {
        objects.set(
            i, new LevelObject(objects.get(i).id(), RecordFields.with(lone, "pair", mouth.id())));
        pair = lone.id();
        break;
      }
    }
    return withImages(
        state.withObjects(objects), new LevelObject(id, RecordFields.with(mouth, "pair", pair)));
  }

  /** Whether a mouth names another mouth of the level that names it back. */
  private static boolean paired(List<LevelObject> objects, WormholeDef mouth) {
    for (LevelObject object : objects) {
      if (object.def() instanceof WormholeDef other
          && other.id().equals(mouth.pair())
          && other.pair().equals(mouth.id())
          && !other.id().equals(mouth.id())) {
        return true;
      }
    }
    return false;
  }

  private State addPolygon(State state, Edit.AddPolygon polygon) {
    if (!polygon.kind().polygon()) {
      throw new IllegalArgumentException("only walls and zones are drawn as polygons");
    }
    finite(polygon.points());
    Record drawn =
        RecordFields.with(defaults.prototype(polygon.kind()), "points", polygon.points());
    return withImages(state, named(state, polygon.kind(), drawn, List.of()));
  }

  private State addPath(State state, Edit.AddPath path) {
    finite(path.points());
    Record drawn =
        RecordFields.with(
            RecordFields.with(defaults.prototype(ObjectKind.PATH), "points", path.points()),
            "loop",
            path.loop());
    return withImages(state, named(state, ObjectKind.PATH, drawn, List.of()));
  }

  private State addDecor(State state, Edit.AddDecor decor) {
    if (!DecorDef.LAYERS.contains(decor.layer())) {
      throw new IllegalArgumentException("decor lies in one of " + DecorDef.LAYERS);
    }
    finite(decor.points());
    Record drawn =
        RecordFields.with(
            RecordFields.with(
                RecordFields.with(defaults.prototype(ObjectKind.DECOR), "points", decor.points()),
                "closed",
                decor.closed()),
            "layer",
            decor.layer());
    return withImages(state, named(state, ObjectKind.DECOR, drawn, List.of()));
  }

  private static void finite(List<Point> points) {
    for (Point point : points) {
      finite(point.x(), point.y());
    }
  }

  /** Puts a new object in the level, and with a mirror on, its images too. */
  private State withImages(State state, LevelObject made) {
    State placed = insert(state, List.of(made));
    LevelObject object = placed.objects().get(placed.find(made.id()));
    return Mirrors.images(
        placed,
        object,
        symmetry,
        new Mirrors.ImageMaker() {
          @Override
          public LevelObject make(State in, Record def) {
            return named(in, made.kind(), def, List.of());
          }

          @Override
          public State insert(State in, LevelObject image) {
            return Editor.insert(in, List.of(image));
          }
        });
  }

  private static State transform(State state, List<ObjectId> targets, Affine t) {
    Set<ObjectId> chosen = chosen(state, targets);
    Transforms transforms = transforms(state, chosen);
    List<LevelObject> objects = new ArrayList<>();
    for (LevelObject object : state.objects()) {
      objects.add(
          chosen.contains(object.id())
              ? new LevelObject(object.id(), transforms.apply(object.def(), t))
              : object);
    }
    return state.withObjects(objects);
  }

  private State copy(State state, Edit.Copy copy) {
    finite(copy.dx(), copy.dy());
    Set<ObjectId> chosen = chosen(state, copy.targets());
    // First the copies, each with a name of its own; a copy names the copies of what its original
    // names among those copied: a moon circles the copy of its body, a computer ship follows,
    // guards or escorts the copy of its path, zone or ship.
    Map<ObjectKind, Map<String, String>> renamed = new LinkedHashMap<>();
    List<LevelObject> copies = new ArrayList<>();
    List<String> taken = new ArrayList<>();
    for (LevelObject object : state.objects()) {
      if (chosen.contains(object.id())) {
        LevelObject twin = named(state, object.kind(), object.def(), taken);
        String name = Levels.name(object.def());
        if (name != null) {
          renamed
              .computeIfAbsent(object.kind(), k -> new LinkedHashMap<>())
              .put(name, Levels.name(twin.def()));
          taken.add(Levels.name(twin.def()));
        }
        copies.add(twin);
      }
    }
    List<LevelObject> pointed = new ArrayList<>();
    for (LevelObject twin : copies) {
      Record def = twin.def();
      for (Map.Entry<ObjectKind, Map<String, String>> kind : renamed.entrySet()) {
        def = References.renamed(def, kind.getKey(), kind.getValue());
      }
      pointed.add(new LevelObject(twin.id(), def));
    }
    State withCopies = insert(state, pointed);
    List<ObjectId> ids = new ArrayList<>();
    for (LevelObject twin : pointed) {
      ids.add(twin.id());
    }
    return transform(withCopies, ids, Affine.translation(copy.dx(), copy.dy()));
  }

  /**
   * The chosen objects as a building block (FX_R11.13, docs/adr/0106): moved together so that the
   * box round them begins at (0, 0), in a level of the current format whose field is that box and
   * whose other fields are a new level's.
   *
   * @param state the state
   * @param targets the objects
   * @param name the block's name
   * @return the block
   * @throws IllegalArgumentException when no object is chosen
   */
  public BlockDef block(State state, List<ObjectId> targets, String name) {
    Set<ObjectId> chosen = chosen(state, targets);
    if (chosen.isEmpty()) {
      throw new IllegalArgumentException("a block needs at least one object");
    }
    double left = Double.POSITIVE_INFINITY;
    double bottom = Double.POSITIVE_INFINITY;
    double right = Double.NEGATIVE_INFINITY;
    double top = Double.NEGATIVE_INFINITY;
    for (LevelObject object : state.objects()) {
      if (chosen.contains(object.id())) {
        double[] box = Shapes.box(object.def());
        left = StrictMath.min(left, box[0]);
        bottom = StrictMath.min(bottom, box[1]);
        right = StrictMath.max(right, box[2]);
        top = StrictMath.max(top, box[3]);
      }
    }
    State moved = transform(state, targets, Affine.translation(-left, -bottom));
    List<LevelObject> parts = new ArrayList<>();
    for (LevelObject object : moved.objects()) {
      if (chosen.contains(object.id())) {
        parts.add(object);
      }
    }
    Map<String, Object> field = new LinkedHashMap<>();
    field.put("formatVersion", FormatVersion.LEVEL);
    field.put("name", name);
    field.put("width", right - left);
    field.put("height", top - bottom);
    return new BlockDef(
        FormatVersion.BLOCK,
        name,
        // Only what a block needs: its objects and their box. The level's own fields are a new
        // level's, so that the source level's description, music or waves are not kept in it.
        Levels.assemble(RecordFields.copy(Levels.settings(defaults.newLevel()), field), parts));
  }

  private State placeBlock(State state, Edit.PlaceBlock place) {
    finite(place.x(), place.y());
    LevelDef parts = place.block().parts();
    // Each object named as a copy is, and what it names among the block's own named anew.
    Map<ObjectKind, Map<String, String>> renamed = new LinkedHashMap<>();
    List<LevelObject> twins = new ArrayList<>();
    List<String> taken = new ArrayList<>();
    for (Map.Entry<ObjectKind, Record> object : Levels.objects(parts)) {
      LevelObject twin = named(state, object.getKey(), object.getValue(), taken);
      String name = Levels.name(object.getValue());
      if (name != null) {
        renamed
            .computeIfAbsent(object.getKey(), k -> new LinkedHashMap<>())
            .put(name, Levels.name(twin.def()));
        taken.add(Levels.name(twin.def()));
      }
      twins.add(twin);
    }
    List<LevelObject> pointed = new ArrayList<>();
    List<ObjectId> ids = new ArrayList<>();
    for (LevelObject twin : twins) {
      Record def = twin.def();
      for (Map.Entry<ObjectKind, Map<String, String>> kind : renamed.entrySet()) {
        def = References.renamed(def, kind.getKey(), kind.getValue());
      }
      pointed.add(new LevelObject(twin.id(), def));
      ids.add(twin.id());
    }
    if (pointed.isEmpty()) {
      throw new IllegalArgumentException("the block has no object");
    }
    return transform(
        insert(state, pointed),
        ids,
        Affine.translation(place.x() - parts.width() / 2, place.y() - parts.height() / 2));
  }

  private static State delete(State state, Edit.Delete delete) {
    Set<ObjectId> chosen = chosen(state, delete.targets());
    List<LevelObject> objects = new ArrayList<>();
    for (LevelObject object : state.objects()) {
      if (!chosen.contains(object.id())) {
        objects.add(object);
      }
    }
    return state.withObjects(objects);
  }

  /** Adds (0), moves (1) or removes (2) a corner of a wall or zone, or a point of a path. */
  private static State corners(State state, ObjectId target, int index, Point point, int how) {
    int at = existing(state, target);
    LevelObject object = state.objects().get(at);
    if (!object.kind().drawn()) {
      throw new IllegalArgumentException(object.kind() + " has no corners to edit");
    }
    @SuppressWarnings("unchecked")
    List<Point> points = new ArrayList<>((List<Point>) RecordFields.get(object.def(), "points"));
    int last = how == 0 ? points.size() : points.size() - 1;
    if (index < 0 || index > last) {
      throw new IllegalArgumentException("corner " + index + " of " + points.size());
    }
    if (point != null) {
      finite(point.x(), point.y());
    }
    switch (how) {
      case 0 -> points.add(index, point);
      case 1 -> points.set(index, point);
      default -> points.remove(index);
    }
    List<LevelObject> objects = new ArrayList<>(state.objects());
    objects.set(
        at, new LevelObject(object.id(), RecordFields.with(object.def(), "points", points)));
    return state.withObjects(objects);
  }

  /** A new object with a new id and, when its kind is named, a name no other object has. */
  private LevelObject named(State state, ObjectKind kind, Record def, List<String> alsoTaken) {
    Record result = def;
    String name = Levels.name(def);
    if (name != null) {
      List<String> taken = names(state);
      taken.addAll(alsoTaken);
      String base = name.replaceFirst("-\\d+$", "");
      int n = 1;
      while (taken.contains(base + "-" + n)) {
        n++;
      }
      result = RecordFields.with(def, "id", base + "-" + n);
    }
    return new LevelObject(newId(kind), result);
  }

  /**
   * Puts new objects after the last of their kind, so that the file's order is kept. A new gate is
   * the last of the race: its number is one more than the highest.
   */
  private static State insert(State state, List<LevelObject> added) {
    List<LevelObject> objects = new ArrayList<>(state.objects());
    for (LevelObject given : added) {
      LevelObject object = given;
      if (object.def() instanceof GateDef gate) {
        int highest = 0;
        for (LevelObject other : objects) {
          if (other.def() instanceof GateDef taken) {
            highest = StrictMath.max(highest, taken.number());
          }
        }
        object = new LevelObject(object.id(), RecordFields.with(gate, "number", highest + 1));
      }
      // The objects are in the order of their kinds, so this is just after the last of its kind.
      int at = 0;
      for (LevelObject other : objects) {
        if (other.kind().compareTo(object.kind()) <= 0) {
          at++;
        }
      }
      objects.add(at, object);
    }
    return state.withObjects(objects);
  }

  private static Transforms transforms(State state, Set<ObjectId> chosen) {
    List<BodyDef> bodies = new ArrayList<>();
    List<String> moving = new ArrayList<>();
    for (LevelObject object : state.objects()) {
      if (object.def() instanceof BodyDef body) {
        bodies.add(body);
        if (chosen.contains(object.id())) {
          moving.add(body.id());
        }
      }
    }
    return new Transforms(bodies, moving);
  }

  private static Transforms transforms(State state, List<ObjectId> chosen) {
    return transforms(state, new LinkedHashSet<>(chosen));
  }

  private static Set<ObjectId> chosen(State state, List<ObjectId> targets) {
    if (targets.isEmpty()) {
      throw new IllegalArgumentException("no object is chosen");
    }
    Set<ObjectId> chosen = new LinkedHashSet<>();
    for (ObjectId id : targets) {
      existing(state, id);
      chosen.add(id);
    }
    return chosen;
  }

  private static int existing(State state, ObjectId id) {
    int at = state.find(id);
    if (at < 0) {
      throw new IllegalArgumentException("the level has no object " + id);
    }
    return at;
  }

  private static List<String> names(State state) {
    List<String> names = new ArrayList<>();
    for (LevelObject object : state.objects()) {
      String name = Levels.name(object.def());
      if (name != null) {
        names.add(name);
      }
    }
    return names;
  }

  private static String head(String path) {
    int dot = path.indexOf('.');
    return dot < 0 ? path : path.substring(0, dot);
  }

  private static void finite(double... values) {
    for (double value : values) {
      if (!Double.isFinite(value)) {
        throw new IllegalArgumentException("a number is needed, not " + value);
      }
    }
  }
}
