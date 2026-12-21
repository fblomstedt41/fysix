package net.force2dev.fysix2.sim;

import static net.force2dev.fysix2.sim.MissionKit.coast;
import static net.force2dev.fysix2.sim.MissionKit.counter;
import static net.force2dev.fysix2.sim.MissionKit.goal;
import static net.force2dev.fysix2.sim.MissionKit.mission;
import static net.force2dev.fysix2.sim.MissionKit.on;
import static net.force2dev.fysix2.sim.MissionKit.play;
import static net.force2dev.fysix2.sim.MissionKit.state;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * What a mission does with cargo (docs/adr/0068): the goal Deliver (FX_R10.02.04), the trigger "a
 * cargo is left" (FX_R10.04.06), the cargo half of the condition "the player has" (FX_R10.04.17),
 * and a cargo the mission needs that is lost (FX_R10.04.37).
 */
class MissionCargoTest {

  private static final PlayerInput TETHER =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_TETHER, Float.NaN);

  private static final PlayerInput UP = TestWorlds.thrust();

  private static final Point NONE = new Point(0, 0);

  /**
   * The mission level with a cargo 60 e to the left of the start, and two zones above: the base,
   * from 450 to 800 up, and a field to its right.
   */
  private static TestWorlds.Builder level() {
    return MissionKit.level()
        .cargo("låda", 240, 100, 6, 5, 1)
        .cargo("kista", 1700, 1700, 6, 5, 1)
        .zone("basen", 100, 450, 500, 800, NONE, 0, NONE, 0, false)
        .zone("fältet", 600, 450, 1000, 800, NONE, 0, NONE, 0, false);
  }

  private static FreeBodyState cargo(Simulation sim) {
    for (int i = 0; i < sim.view().freeBodyCount(); i++) {
      if (sim.view().freeBody(i).id().equals("låda")) {
        return sim.view().freeBody(i);
      }
    }
    throw new AssertionError("no cargo");
  }

  /**
   * Hooks the cargo, flies up with it until it is above a height, and lets go of it there; then
   * coasts a step.
   */
  private static List<SimEvent> carryUpTo(Simulation sim, double height) {
    List<SimEvent> events = new ArrayList<>(MissionKit.run(sim, 1, TETHER));
    events.addAll(MissionKit.run(sim, 1, PlayerInput.NONE));
    for (int t = 0; t < 1200 && cargo(sim).y() < height; t++) {
      events.addAll(MissionKit.run(sim, 1, t < 60 ? UP : PlayerInput.NONE));
    }
    assertTrue(cargo(sim).y() >= height, "carried up: " + cargo(sim));
    events.addAll(MissionKit.run(sim, 1, TETHER));
    events.addAll(MissionKit.run(sim, 1, PlayerInput.NONE));
    return events;
  }

  @Test
  @Krav({"FX_R10.02.04", "FX_R10.02", "FX_R07.03.12"})
  void deliverIsReachedWhenTheCargoIsLeftInItsZone() {
    MissionDef mission =
        mission()
            .goal(goal("leverera", MissionDef.Goal.DELIVER).objects("låda").place("basen"))
            .goal(
                goal("inte där", MissionDef.Goal.DELIVER)
                    .objects("låda")
                    .place("fältet")
                    .optional())
            .build();
    Simulation sim = play(level().build(), mission);
    MissionKit.run(sim, 1, TETHER);
    MissionKit.run(sim, 1, PlayerInput.NONE);
    // Carried through the base without being let go: not delivered.
    for (int t = 0; t < 1200 && cargo(sim).y() < 500; t++) {
      MissionKit.run(sim, 1, t < 60 ? UP : PlayerInput.NONE);
    }
    assertEquals(GoalStatus.State.PENDING, state(sim, "leverera"), "carried, not left");
    MissionKit.run(sim, 1, TETHER);
    MissionKit.run(sim, 1, PlayerInput.NONE);
    assertEquals(GoalStatus.State.DONE, state(sim, "leverera"), "left in the base");
    assertEquals(1.0, MissionKit.status(sim, "leverera").amount());
    assertEquals(GoalStatus.State.PENDING, state(sim, "inte där"), "not left in the field");
    assertTrue(sim.view().mission().won(), "its only required goal is reached");
  }

  @Test
  @Krav("FX_R10.02.04")
  void deliverFailsWhenTheCargoHasTakenMoreDamageThanItAllows() {
    // An explosion 10 e from the cargo, hurting out to a quarter of its reach of 100, hurts it by
    // 2 000 × 0.02 × (1 − 10 / 25) = 24, which is more than 20.
    MissionDef mission =
        mission()
            .goal(
                goal("leverera", MissionDef.Goal.DELIVER)
                    .objects("låda")
                    .place("basen")
                    .maxDamage(20))
            .event(on("smäll", MissionKit.start(), MissionKit.explode(true, 250, 100, 2000, 100)))
            .build();
    Simulation sim = play(level().build(), mission);
    coast(sim, 30);
    assertTrue(cargo(sim).hull() < 100 - 20, "damaged: " + cargo(sim).hull());
    assertEquals(GoalStatus.State.FAILED, state(sim, "leverera"));
    assertTrue(sim.view().mission().over(), "a required goal failed");
    MissionDef lenient =
        mission()
            .goal(
                goal("leverera", MissionDef.Goal.DELIVER)
                    .objects("låda")
                    .place("basen")
                    .maxDamage(60))
            .event(on("smäll", MissionKit.start(), MissionKit.explode(true, 250, 100, 2000, 100)))
            .build();
    Simulation allowed = play(level().build(), lenient);
    coast(allowed, 30);
    assertEquals(GoalStatus.State.PENDING, state(allowed, "leverera"), "24 of 60 allowed");
    MissionDef any =
        mission()
            .goal(goal("leverera", MissionDef.Goal.DELIVER).objects("låda").place("basen"))
            .event(on("smäll", MissionKit.start(), MissionKit.explode(true, 250, 100, 2000, 100)))
            .build();
    Simulation anyDamage = play(level().build(), any);
    coast(anyDamage, 30);
    assertTrue(cargo(anyDamage).hull() < 100 - 20, "as damaged");
    assertEquals(GoalStatus.State.PENDING, state(anyDamage, "leverera"), "a limit of 0 is none");
  }

  @Test
  @Krav({"FX_R10.02.04", "FX_R10.02"})
  void deliverAsksForTheCargoItNamesAndEachOfThem() {
    MissionDef mission =
        mission()
            .goal(goal("kistan", MissionDef.Goal.DELIVER).objects("kista").place("basen"))
            .goal(
                goal("båda", MissionDef.Goal.DELIVER)
                    .objects("låda", "kista")
                    .place("basen")
                    .optional())
            .build();
    Simulation sim = play(level().build(), mission);
    carryUpTo(sim, 500);
    assertEquals(GoalStatus.State.PENDING, state(sim, "kistan"), "another cargo was left");
    assertEquals(0.0, MissionKit.status(sim, "kistan").amount());
    assertEquals(GoalStatus.State.PENDING, state(sim, "båda"), "one of the two left");
    assertEquals(1.0, MissionKit.status(sim, "båda").amount());
    assertEquals(2.0, MissionKit.status(sim, "båda").needed());
  }

  @Test
  @Krav("FX_R10.04.06")
  void aCargoLeftSetsAnEventOffWhereTheEventAsksAndNotWhenItBreaks() {
    MissionDef mission =
        mission()
            .counters("i basen", "var som helst", "i fältet", "kistan")
            .event(on("basen", MissionKit.delivered("låda", "basen"), counter("i basen", "add", 1)))
            .event(on("någon", MissionKit.delivered("", ""), counter("var som helst", "add", 1)))
            .event(
                on("fältet", MissionKit.delivered("låda", "fältet"), counter("i fältet", "add", 1)))
            .event(on("kistan", MissionKit.delivered("kista", ""), counter("kistan", "add", 1)))
            .build();
    Simulation sim = play(level().build(), mission);
    List<SimEvent> events = carryUpTo(sim, 500);
    assertEquals(
        List.of(1, 1, 0, 0),
        sim.view().mission().counters(),
        "in the base, anywhere, not in the field, not the other cargo");
    assertTrue(events.stream().anyMatch(e -> e instanceof SimEvent.TetherReleased));
    // A tether that breaks has not left its cargo: a cargo of 20 yanked from 15 e off.
    Simulation yank =
        play(
            MissionKit.level()
                .cargo("låda", 285, 100, 6, 20, 1)
                .zone("basen", 100, 40, 500, 800, NONE, 0, NONE, 0, false)
                .zone("fältet", 600, 450, 1000, 800, NONE, 0, NONE, 0, false)
                .cargo("kista", 1700, 1700, 6, 5, 1)
                .build(),
            mission);
    MissionKit.run(yank, 1, TETHER);
    MissionKit.run(yank, 1, PlayerInput.NONE);
    List<SimEvent> broke = MissionKit.run(yank, 120, UP);
    assertTrue(
        broke.stream().anyMatch(e -> e instanceof SimEvent.TetherReleased r && r.broke()),
        "it broke");
    assertEquals(List.of(0, 0, 0, 0), yank.view().mission().counters());
  }

  @Test
  @Krav({"FX_R10.04.17", "FX_R10.04"})
  void thePlayerHasACargoWhileItsTetherHoldsIt() {
    MissionDef mission =
        mission()
            .counters("n")
            .event(
                on(
                    "har",
                    MissionKit.every(0.5),
                    List.of(MissionKit.has("låda")),
                    true,
                    0,
                    counter("n", "add", 1)))
            .build();
    Simulation sim = play(level().build(), mission);
    coast(sim, 60);
    assertEquals(0, sim.view().mission().counters().get(0), "not yet hooked");
    MissionKit.run(sim, 1, TETHER);
    MissionKit.run(sim, 119, PlayerInput.NONE);
    assertEquals(2, sim.view().mission().counters().get(0), "held at 1 s and 1.5 s");
    MissionKit.run(sim, 1, TETHER);
    MissionKit.run(sim, 120, PlayerInput.NONE);
    assertEquals(2, sim.view().mission().counters().get(0), "let go: no longer held");
  }

  @Test
  @Krav("FX_R10.04.17")
  void thePlayerHasOnlyTheCargoAndThePickupNamed() {
    MissionDef mission =
        mission()
            .counters("kistan", "nyckel", "lampa")
            .event(on("ge", MissionKit.start(), MissionKit.give("nyckel")))
            .event(
                on(
                    "kistan",
                    MissionKit.every(0.5),
                    List.of(MissionKit.has("kista")),
                    true,
                    0,
                    counter("kistan", "add", 1)))
            .event(
                on(
                    "nyckel",
                    MissionKit.every(0.5),
                    List.of(MissionKit.has("nyckel")),
                    true,
                    0,
                    counter("nyckel", "add", 1)))
            .event(
                on(
                    "lampa",
                    MissionKit.every(0.5),
                    List.of(MissionKit.has("lampa")),
                    true,
                    0,
                    counter("lampa", "add", 1)))
            .build();
    Simulation sim =
        play(
            level()
                .pickup(new PickupDef("nyckel", 1500, 1500, 5, 0, "", 0, 1, 1))
                .pickup(new PickupDef("lampa", 1600, 1500, 5, 0, "", 0, 1, 1))
                .build(),
            mission);
    MissionKit.run(sim, 1, TETHER);
    MissionKit.run(sim, 119, PlayerInput.NONE);
    assertEquals("låda", sim.view().tethers().get(0).cargo());
    assertEquals(
        List.of(0, 2, 0),
        sim.view().mission().counters(),
        "holding the box and the key: not the chest, nor the lamp");
  }

  @Test
  @Krav({"FX_R10.04.37", "FX_R07.13"})
  void aCargoTheMissionNeedsLostSetsTheTriggerOffAndComesBack() {
    LevelDef soft =
        MissionKit.level()
            .edge(LevelDef.EDGE_SOFT)
            .cargo("låda", 60, 1000, 6, 5, 0)
            .zone("basen", 100, 450, 500, 800, NONE, 0, NONE, 0, false)
            .build();
    MissionDef mission =
        mission()
            .counters("n")
            .goal(goal("leverera", MissionDef.Goal.DELIVER).objects("låda").place("basen"))
            .event(on("ut", MissionKit.start(), MissionKit.explode(false, 140, 1000, 6000, 300)))
            .event(on("förlorad", MissionKit.lost(""), counter("n", "add", 1)))
            .build();
    Simulation sim = play(soft, mission);
    List<SimEvent> events = coast(sim, 240);
    assertEquals(1, sim.view().mission().counters().get(0), "a cargo the mission needs, lost");
    assertTrue(events.stream().anyMatch(e -> e instanceof SimEvent.ObjectReset));
    assertEquals(60, cargo(sim).x(), 1e-9, "back where it started");
    assertEquals(GoalStatus.State.PENDING, state(sim, "leverera"), "and still to deliver");
  }
}
