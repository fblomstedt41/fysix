package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.RecordComponent;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.LevelCheck;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.PhysicsAids;
import net.force2dev.fysix2.editorcore.api.PlayData;
import net.force2dev.fysix2.editorcore.api.Schema;
import net.force2dev.fysix2.editorcore.api.SchemaField;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A number typed into a level in the editor is either refused or handled: the editor's check, its
 * physics aids and the simulation's check answer within a time limit and throw nothing they do not
 * promise. A number no double holds is refused when a file is read (the format's tests).
 */
class ExtremeNumbersTest {

  private static final EditorDefaults DEFAULTS = Shipped.defaults();
  private static final Schema SCHEMA = Schema.of(DEFAULTS);
  private static final PlayData PLAY = Shipped.play();

  private static final List<Double> DOUBLES = List.of(1e155, -1e155, 1e20, -1e20, 1e9, 0.0, -1.0);
  private static final List<Integer> INTS =
      List.of(Integer.MAX_VALUE, Integer.MIN_VALUE, 1_000_000_000, 0, -1);

  /** How long the checks and the aids may take for one level. */
  private static final Duration LIMIT = Duration.ofSeconds(3);

  /** One numeric field: of the level when {@code kind} is null, else of an object of the kind. */
  private record Field(ObjectKind kind, String path, Class<?> type) {
    @Override
    public String toString() {
      return (kind == null ? "level" : kind.listName()) + "." + path;
    }
  }

  @Test
  @Krav("FX_R11.12")
  void everyNumberOfALevelIsRefusedOrHandledWhateverItsSize() {
    long seed = Long.getLong("fysix2.seed", System.nanoTime());
    LevelDocument base = base();
    List<Field> fields = fields();
    assertTrue(fields.size() > 50, fields.size() + " numeric fields found");
    List<String> failures = new ArrayList<>();
    // Every field with every value; the order is shuffled by the seed, so that a run that breaks
    // off part way still tries different fields first.
    List<Object[]> cases = new ArrayList<>();
    for (Field field : fields) {
      for (Object value : field.type() == int.class ? INTS : DOUBLES) {
        cases.add(new Object[] {field, value});
      }
    }
    SplittableRandom random = new SplittableRandom(seed);
    for (int i = cases.size() - 1; i > 0; i--) {
      int j = random.nextInt(i + 1);
      Object[] swap = cases.get(i);
      cases.set(i, cases.get(j));
      cases.set(j, swap);
    }
    for (Object[] c : cases) {
      Field field = (Field) c[0];
      Object value = c[1];
      LevelDocument document = copy(base);
      try {
        set(document, field, value);
      } catch (IllegalArgumentException refused) {
        continue;
      }
      String failure = handled(document.level());
      if (failure != null) {
        failures.add(field + " = " + value + ": " + failure);
      }
    }
    assertTrue(failures.isEmpty(), "seed " + seed + "; " + String.join("\n", failures));
  }

  /**
   * Runs what the editor and the game run on a level, and says what went wrong: an exception other
   * than the aids' promised {@link IllegalArgumentException}, or too long a time.
   */
  private static String handled(LevelDef level) {
    String[] played = new String[1];
    try {
      assertTimeoutPreemptively(
          LIMIT,
          () -> {
            LevelCheck.check(level, PLAY);
            try {
              PhysicsAids.of(level, PLAY.tuning(), PLAY.fighter());
            } catch (IllegalArgumentException promised) {
              // The aids refuse a malformed level, as their contract says.
            }
            Simulations.check(level, PLAY.tuning(), PLAY.players());
            for (String mode : List.of(MatchSetup.DUEL, MatchSetup.RACE)) {
              List<Pilot> pilots = new ArrayList<>();
              for (int seat = 0; seat < PLAY.players(); seat++) {
                pilots.add(new Pilot(PLAY.fighter(), seat, 3));
              }
              MatchSetup setup =
                  new MatchSetup(
                      level,
                      PLAY.tuning(),
                      PLAY.ruleSets().get(0),
                      PLAY.weapons(),
                      pilots,
                      0L,
                      mode);
              if (Simulations.check(setup).isEmpty()) {
                played[0] = played(setup);
              }
            }
          });
      return played[0];
    } catch (RuntimeException | AssertionError | OutOfMemoryError e) {
      return e.toString();
    }
  }

  /**
   * Plays a level the checks accept for half a second, every ship at full gas and firing, and says
   * what went wrong: a ship that is no longer at a number (W5 architecture review, round 2, D3).
   */
  private static String played(MatchSetup setup) {
    Simulation sim = Simulations.create(setup);
    List<PlayerInput> inputs = new ArrayList<>();
    for (int seat = 0; seat < setup.pilots().size(); seat++) {
      inputs.add(new PlayerInput(0.3f, 1f, PlayerInput.BUTTON_FIRE, Float.NaN));
    }
    for (int t = 0; t < SimConstants.TICKS_PER_SECOND / 2; t++) {
      sim.step(new TickInput(sim.tick(), inputs, List.of()), event -> {});
    }
    for (int seat = 0; seat < setup.pilots().size(); seat++) {
      ShipState ship = sim.view().ship(seat);
      if (!Double.isFinite(ship.x()) || !Double.isFinite(ship.y())) {
        return "in a " + setup.mode() + ", ship " + seat + " is at " + ship.x() + ", " + ship.y();
      }
    }
    return null;
  }

  /** A level with one object of every kind, a moving body among them, for duels and races. */
  private static LevelDocument base() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    for (ObjectKind kind : ObjectKind.values()) {
      document.apply(new Edit.Place(kind, 1500, 1500));
    }
    document.apply(new Edit.Place(ObjectKind.BODY, 4000, 3000));
    ObjectId moving = last(document, ObjectKind.BODY);
    document.apply(new Edit.SetField(moving, "orbit", DEFAULTS.orbit()));
    document.apply(new Edit.SetLevelField("modes", List.of(MatchSetup.DUEL, MatchSetup.RACE)));
    return document;
  }

  private static LevelDocument copy(LevelDocument document) {
    return LevelDocument.open(document.file("prov.json"), "prov.json", DEFAULTS);
  }

  /** Every number of the level and of each kind of object, the corners of a shape among them. */
  private static List<Field> fields() {
    List<Field> fields = new ArrayList<>();
    numbers(null, LevelDef.class, "", fields);
    for (ObjectKind kind : ObjectKind.values()) {
      numbers(kind, kind.type(), "", fields);
    }
    return fields;
  }

  private static void numbers(
      ObjectKind kind, Class<? extends Record> owner, String prefix, List<Field> out) {
    Class<? extends Record> type = kind == null ? LevelDef.class : kind.type();
    for (SchemaField field : SCHEMA.fields(owner)) {
      String path = prefix + field.path();
      if (!SCHEMA.field(type, path).editable()) {
        continue;
      }
      Class<?> value = field.valueType();
      if (value == double.class || value == int.class) {
        out.add(new Field(kind, path, value));
      } else if (value.isRecord()) {
        numbers(kind, value.asSubclass(Record.class), path + ".", out);
      } else if (value == List.class && field.elementType() == Point.class) {
        out.add(new Field(kind, path + "[0].x", double.class));
        out.add(new Field(kind, path + "[0].y", double.class));
      }
    }
  }

  private static void set(LevelDocument document, Field field, Object value) {
    ObjectId id = field.kind() == null ? null : last(document, field.kind());
    String path = field.path();
    Object written = value;
    if (path.endsWith("[0].x") || path.endsWith("[0].y")) {
      path = path.substring(0, path.length() - "[0].x".length());
      @SuppressWarnings("unchecked")
      List<Point> points =
          new ArrayList<>(
              (List<Point>)
                  (id == null
                      ? read(document.level(), path)
                      : read(document.object(id).def(), path)));
      if (points.isEmpty()) {
        points.addAll(List.of(new Point(-5, -5), new Point(5, -5), new Point(0, 8)));
      }
      double v = ((Number) value).doubleValue();
      Point first = points.get(0);
      points.set(0, field.path().endsWith("x") ? new Point(v, first.y()) : new Point(first.x(), v));
      written = List.copyOf(points);
    }
    document.apply(
        id == null ? new Edit.SetLevelField(path, written) : new Edit.SetField(id, path, written));
  }

  private static ObjectId last(LevelDocument document, ObjectKind kind) {
    return document.objects().stream()
        .filter(o -> o.kind() == kind)
        .reduce((a, b) -> b)
        .orElseThrow()
        .id();
  }

  private static Object read(Record record, String path) {
    Object at = record;
    for (String name : path.split("\\.", -1)) {
      Object next = null;
      for (RecordComponent component : at.getClass().getRecordComponents()) {
        if (component.getName().equals(name)) {
          try {
            next = component.getAccessor().invoke(at);
          } catch (ReflectiveOperationException e) {
            throw new LinkageError(e.getMessage(), e);
          }
        }
      }
      at = next;
    }
    return at;
  }
}
