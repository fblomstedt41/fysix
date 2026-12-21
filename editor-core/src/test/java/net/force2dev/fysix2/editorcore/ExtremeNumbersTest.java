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
import net.force2dev.fysix2.editorcore.api.Problem;
import net.force2dev.fysix2.editorcore.api.Schema;
import net.force2dev.fysix2.editorcore.api.SchemaField;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WaveDef;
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

  /**
   * How much processor time the checks and the aids may take for one level. Measured on the thread
   * that runs them, so that a machine busy with other builds does not count (docs/adr/0088).
   */
  private static final Duration LIMIT = Duration.ofSeconds(3);

  /**
   * How long one level may take on the clock before it counts as never ending: far beyond what
   * {@link #LIMIT} of work takes even on a loaded machine.
   */
  private static final Duration HANG = Duration.ofSeconds(60);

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
    // The base level is playable, so that a value its check accepts is played (architecture
    // review W6, D2: with every object on one spot, nothing ever got past the check).
    List<Problem> errors =
        LevelCheck.check(base.level(), PLAY).stream()
            .filter(p -> p.severity() == Problem.Severity.ERROR)
            .toList();
    assertTrue(errors.isEmpty(), "the base level: " + errors);
    for (int mode = 0; mode < MODES.size(); mode++) {
      PLAYS.set(mode, 0);
    }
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
    int played = 0;
    for (int mode = 0; mode < MODES.size(); mode++) {
      played += PLAYS.get(mode);
      // Each mode on its own, so that one whose matches all stop at the check fails the test
      // (architecture review W6, round 2, N2).
      assertTrue(
          PLAYS.get(mode) > cases.size() / 10,
          MODES.get(mode) + ": " + PLAYS.get(mode) + " of " + cases.size() + " played");
    }
    assertTrue(played > cases.size() / 4, played + " of " + cases.size() + " played");
  }

  /** The modes the sweep plays each level in. */
  private static final List<String> MODES =
      List.of(MatchSetup.DUEL, MatchSetup.RACE, MatchSetup.WAVES);

  /** How many matches the sweep played, by mode, in the order of {@link #MODES}. */
  private static final java.util.concurrent.atomic.AtomicIntegerArray PLAYS =
      new java.util.concurrent.atomic.AtomicIntegerArray(MODES.size());

  /**
   * Runs what the editor and the game run on a level, and says what went wrong: an exception other
   * than the aids' promised {@link IllegalArgumentException}, or too long a time.
   */
  private static String handled(LevelDef level) {
    String[] played = new String[1];
    long[] used = new long[1];
    java.lang.management.ThreadMXBean threads =
        java.lang.management.ManagementFactory.getThreadMXBean();
    try {
      assertTimeoutPreemptively(
          HANG,
          () -> {
            long start = threads.getCurrentThreadCpuTime();
            LevelCheck.check(level, PLAY);
            try {
              PhysicsAids.of(level, PLAY.tuning(), PLAY.fighter());
            } catch (IllegalArgumentException promised) {
              // The aids refuse a malformed level, as their contract says.
            }
            Simulations.check(level, PLAY.tuning(), PLAY.players());
            for (String mode : MODES) {
              List<Pilot> pilots = new ArrayList<>();
              for (int seat = 0; seat < PLAY.players(); seat++) {
                // In the waves the players are one team.
                pilots.add(new Pilot(PLAY.fighter(), MatchSetup.WAVES.equals(mode) ? 0 : seat, 3));
              }
              MatchSetup setup =
                  new MatchSetup(
                      level,
                      PLAY.tuning(),
                      PLAY.ruleSets().get(0),
                      PLAY.weapons(),
                      pilots,
                      0L,
                      mode,
                      PLAY.ships());
              if (Simulations.check(setup).isEmpty()) {
                PLAYS.incrementAndGet(MODES.indexOf(mode));
                String failure = played(setup);
                played[0] = played[0] != null ? played[0] : failure;
              }
            }
            used[0] = threads.getCurrentThreadCpuTime() - start;
          });
      if (used[0] > LIMIT.toNanos()) {
        return "took " + used[0] / 1e9 + " s of processor time, more than " + LIMIT;
      }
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
    // Every slot, the computer's ships' too, at full gas and firing.
    List<PlayerInput> inputs = new ArrayList<>();
    for (int slot = 0; slot < sim.view().shipCount(); slot++) {
      inputs.add(new PlayerInput(0.3f, 1f, PlayerInput.BUTTON_FIRE, Float.NaN));
    }
    for (int t = 0; t < SimConstants.TICKS_PER_SECOND / 2; t++) {
      sim.step(new TickInput(sim.tick(), inputs, List.of()), event -> {});
    }
    for (int slot = 0; slot < sim.view().shipCount(); slot++) {
      ShipState ship = sim.view().ship(slot);
      if (!Double.isFinite(ship.x()) || !Double.isFinite(ship.y())) {
        return "in a " + setup.mode() + ", ship " + slot + " is at " + ship.x() + ", " + ship.y();
      }
    }
    return null;
  }

  /**
   * A playable level with one object of every kind, each at a place of its own clear of the start
   * points and the others: a star, a moving body, a computer ship sent in by a wave, and W7's door
   * and cargo; for duels, races and the waves.
   */
  private static LevelDocument base() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    java.util.Map<ObjectKind, double[]> places = new java.util.EnumMap<>(ObjectKind.class);
    places.put(ObjectKind.WALL, new double[] {5000, 3500});
    places.put(ObjectKind.BODY, new double[] {3000, 2000});
    places.put(ObjectKind.FREE_BODY, new double[] {4500, 2800});
    places.put(ObjectKind.SPAWN, new double[] {2000, 2600});
    places.put(ObjectKind.GRAVITY_POINT, new double[] {1500, 3200});
    places.put(ObjectKind.PAD, new double[] {4500, 600});
    places.put(ObjectKind.ZONE, new double[] {1500, 800});
    places.put(ObjectKind.GATE, new double[] {4500, 3200});
    places.put(ObjectKind.TURRET, new double[] {2000, 3600});
    places.put(ObjectKind.PICKUP, new double[] {2000, 3000});
    places.put(ObjectKind.CONTAINER, new double[] {4000, 3200});
    places.put(ObjectKind.MINE, new double[] {2000, 1200});
    places.put(ObjectKind.ENEMY, new double[] {1000, 3500});
    places.put(ObjectKind.PATH, new double[] {1000, 3700});
    // W7's: a door, closed, running up from its frame end, and a cargo.
    places.put(ObjectKind.DOOR, new double[] {5500, 1500});
    places.put(ObjectKind.CARGO, new double[] {5500, 2400});
    // W8's: a base of team 0 with its flag, the ball, a crystal and a zone to hold; a base and a
    // flag of team 1 come after.
    places.put(ObjectKind.FLAG, new double[] {600, 600});
    places.put(ObjectKind.BALL, new double[] {3500, 1000});
    places.put(ObjectKind.CRYSTAL, new double[] {1000, 1000});
    places.put(ObjectKind.BASE, new double[] {600, 600});
    places.put(ObjectKind.HOLD_ZONE, new double[] {2500, 3500});
    // A mother ship, clear of the moon's path and every other object (docs/adr/0084).
    places.put(ObjectKind.MOTHER_SHIP, new double[] {3500, 400});
    // W9's decor, which nothing touches (docs/adr/0106).
    places.put(ObjectKind.DECOR, new double[] {3000, 2000});
    // W9b's wormhole: a mouth here, and its pair after (docs/adr/0115).
    places.put(ObjectKind.WORMHOLE, new double[] {300, 2000});
    for (ObjectKind kind : ObjectKind.values()) {
      double[] at = places.get(kind);
      assertTrue(at != null, "a place for " + kind);
      document.apply(new Edit.Place(kind, at[0], at[1]));
    }
    document.apply(new Edit.Place(ObjectKind.WORMHOLE, 300, 3000));
    document.apply(new Edit.Place(ObjectKind.BASE, 5600, 1000));
    document.apply(new Edit.SetField(last(document, ObjectKind.BASE), "team", 1));
    document.apply(new Edit.Place(ObjectKind.FLAG, 5600, 1000));
    document.apply(new Edit.SetField(last(document, ObjectKind.FLAG), "team", 1));
    // The planet is a star (W6), and a moon goes round.
    document.apply(new Edit.SetField(last(document, ObjectKind.BODY), "star", DEFAULTS.star()));
    document.apply(new Edit.Place(ObjectKind.BODY, 4000, 1200));
    ObjectId moving = last(document, ObjectKind.BODY);
    document.apply(new Edit.SetField(moving, "orbit", DEFAULTS.orbit()));
    // The computer's ship comes in with a wave.
    document.apply(new Edit.SetField(last(document, ObjectKind.ENEMY), "group", "grupp"));
    document.apply(new Edit.SetLevelField("waves", List.of(new WaveDef(List.of("grupp"), 2))));
    document.apply(
        new Edit.SetLevelField(
            "modes",
            List.of(
                MatchSetup.DUEL,
                MatchSetup.RACE,
                MatchSetup.WAVES,
                MatchSetup.BATTLE,
                MatchSetup.FLAG,
                MatchSetup.COLLECT,
                MatchSetup.BALL,
                MatchSetup.HOLD)));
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
