package net.force2dev.fysix2.sim;

import static net.force2dev.fysix2.sim.MissionKit.coast;
import static net.force2dev.fysix2.sim.MissionKit.door;
import static net.force2dev.fysix2.sim.MissionKit.mission;
import static net.force2dev.fysix2.sim.MissionKit.on;
import static net.force2dev.fysix2.sim.MissionKit.play;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.sim.api.DoorState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Doors and locks (FX_R07.03.06): a slab of wall with a state, open or closed, that a mission's
 * event opens and closes (FX_R10.04.24) at its speed; it never closes on anything.
 */
class DoorTest {

  /** A field with a door across it from bottom to top, closed or open, and a ship to its left. */
  private static Simulation across(boolean open) {
    LevelDef level =
        TestWorlds.level(2000, 1000)
            .door("sluss", 1000, 0, 1000, 1000, 20, open, 100)
            .spawn(500, 500, 0)
            .build();
    return Simulations.create(level, TestWorlds.tuning(), 1);
  }

  private static DoorState state(Simulation sim) {
    return sim.view().door(0);
  }

  @Test
  @Krav("FX_R07.03.06")
  void aClosedDoorIsAWallAndAnOpenOneLetsAShipThrough() {
    Simulation closed = across(false);
    Simulation open = across(true);
    double farthest = 0;
    for (int t = 0; t < 360; t++) {
      TestWorlds.run(closed, 1, TestWorlds.thrust());
      farthest = StrictMath.max(farthest, closed.view().ship(0).x());
    }
    TestWorlds.run(open, 360, TestWorlds.thrust());
    assertTrue(farthest < 990, "the closed door stopped the ship: " + farthest);
    assertTrue(open.view().ship(0).x() > 1100, "through the open door");
    assertEquals(1, state(closed).out());
    assertEquals(0, state(open).out());
    assertTrue(state(closed).closing());
    assertFalse(state(open).closing());
    assertEquals(
        List.of(),
        closed.view().walls().stream().filter(w -> w.id().equals("sluss")).toList(),
        "a door is told of as a door, not among the walls that do not move");
  }

  @Test
  @Krav({"FX_R07.03.06", "FX_R10.04.24"})
  void anEventOpensAndClosesADoorAtItsSpeed() {
    // 400 e long at 100 e/s: four seconds each way; the other, at 50 e/s, eight.
    LevelDef level =
        MissionKit.level()
            .door("sluss", 1000, 40, 1000, 440, 20, false, 100)
            .door("långsam", 1200, 40, 1200, 440, 20, false, 50)
            .build();
    MissionDef mission =
        mission()
            .event(on("open", MissionKit.every(1), door("sluss", true), door("långsam", true)))
            .event(on("close", MissionKit.every(7), door("sluss", false)))
            .build();
    Simulation sim = play(level, mission);
    coast(sim, 119);
    assertEquals(1, state(sim).out(), "closed until the event");
    assertTrue(state(sim).closing());
    coast(sim, 241);
    assertEquals(0.5, state(sim).out(), 0.01, "half open after two seconds");
    assertEquals(0.75, sim.view().door(1).out(), 0.01, "at half the speed, a quarter open");
    assertTrue(state(sim).moving());
    assertFalse(state(sim).closing());
    coast(sim, 360);
    assertEquals(0, state(sim).out(), "open after four");
    assertFalse(state(sim).moving());
    coast(sim, 360);
    assertEquals(0.5, state(sim).out(), 0.01, "half closed two seconds after the second event");
    assertTrue(state(sim).closing());
    coast(sim, 360);
    assertEquals(1, state(sim).out(), "closed again");
    assertFalse(state(sim).moving());
  }

  @Test
  @Krav("FX_R07.03.06")
  void aClosingDoorWaitsForWhatIsInItsWayAndNeverClosesOnIt() {
    LevelDef level =
        MissionKit.level()
            .door("sluss", 1000, 40, 1000, 440, 20, true, 100)
            .free("sten", 300, 600, 0, 0, 10, 50)
            .build();
    MissionDef mission =
        mission()
            .event(
                on(
                    "in the way",
                    MissionKit.start(),
                    MissionKit.move("sten", 1000, 300),
                    door("sluss", false)))
            .event(on("gone", MissionKit.every(3), MissionKit.move("sten", 300, 600)))
            .build();
    Simulation sim = play(level, mission);
    // Unheld, it would be out 2.8 s × 100 e/s = 280 e, past the stone, by now.
    coast(sim, 336);
    // Its end stops where it touches the stone, 10 e below its centre at 300.
    assertEquals((290.0 - 40) / 400, state(sim).out(), 0.01);
    assertFalse(state(sim).moving(), "held");
    assertTrue(state(sim).closing());
    assertEquals(1000, sim.view().freeBody(0).x(), 1e-9, "not pushed aside");
    assertEquals(300, sim.view().freeBody(0).y(), 1e-9);
    coast(sim, 300);
    assertEquals(1, state(sim).out(), "closed once the way was clear");
  }

  @Test
  @Krav({"FX_R07.03.06", "FX_R10.04.34"})
  void nothingIsMovedIntoAClosedDoorButItsPlaceOpenIsFree() {
    // A thick door: its middle lies farther from its edges than the stone's radius.
    LevelDef level =
        MissionKit.level()
            .door("tjock", 1000, 40, 1000, 640, 300, false, 50)
            .free("sten", 300, 1200, 0, 0, 10, 50)
            .build();
    MissionDef mission =
        mission()
            .event(on("in", MissionKit.every(1), MissionKit.move("sten", 1000, 300)))
            .event(on("open", MissionKit.every(2), door("tjock", true)))
            .event(on("again", MissionKit.every(16), MissionKit.move("sten", 1000, 300)))
            .build();
    Simulation sim = play(level, mission);
    coast(sim, 130);
    assertEquals(300, sim.view().freeBody(0).x(), 1e-9, "not into the closed door");
    coast(sim, 1900);
    assertEquals(0, state(sim).out(), "open after twelve seconds");
    assertEquals(1000, sim.view().freeBody(0).x(), 1e-9, "into its place once it is open");
  }

  @Test
  @Krav("FX_R07.03.06")
  void aShipLandedBesideADoorThatOpensStaysLanded() {
    LevelDef level =
        TestWorlds.level(2000, 2000)
            .modes(LevelDef.MODE_MISSION)
            .box("floor", 0, 0, 2000, 40)
            .door("port", 1000, 40, 1000, 440, 20, false, 50)
            .uniformGravity(0, -40)
            .spawn(1016.5, 47, 90)
            .build();
    MissionDef mission =
        mission().event(on("open", MissionKit.every(2), door("port", true))).build();
    Simulation sim = play(level, mission);
    coast(sim, 240);
    List<SimEvent> after = coast(sim, 480);
    assertTrue(state(sim).out() < 1, "the door opened beside it");
    assertEquals(
        0,
        after.stream().filter(e -> e instanceof SimEvent.Landed).count(),
        "the ship on the floor never let go, so never landed again");
  }

  @Test
  @Krav("FX_R07.03.06")
  void aShipLandedOnADoorThatOpensFalls() {
    LevelDef level =
        TestWorlds.level(2000, 2000)
            .modes(LevelDef.MODE_MISSION)
            .box("floor", 0, 0, 2000, 40)
            .door("lucka", 900, 400, 1300, 400, 20, false, 200)
            .uniformGravity(0, -40)
            .spawn(1250, 440, 90)
            .build();
    MissionDef mission =
        mission().event(on("open", MissionKit.every(3), door("lucka", true))).build();
    Simulation sim = play(level, mission);
    coast(sim, 300);
    double resting = sim.view().ship(0).y();
    assertTrue(resting > 410 && resting < 420, "landed on the door: " + resting);
    coast(sim, 360);
    assertTrue(sim.view().ship(0).y() < 350, "fell once the door drew back from under it");
  }

  @Test
  @Krav("FX_R07.03.06")
  void nothingMayStartWhereADoorCanComeAndADoorLiesInTheField() {
    LevelDef inTheWay =
        TestWorlds.level(2000, 1000)
            .door("sluss", 1000, 0, 1000, 1000, 20, true, 100)
            .spawn(1000, 500, 0)
            .build();
    List<String> problems = Simulations.check(inTheWay, TestWorlds.tuning(), 1);
    assertTrue(
        problems.stream().anyMatch(p -> p.startsWith("spawns[0]") && p.contains("wall")),
        problems.toString());
    LevelDef outside =
        TestWorlds.level(2000, 1000)
            .door("sluss", 1000, 0, 1000, 1200, 20, true, 100)
            .spawn(500, 500, 0)
            .build();
    assertEquals(
        List.of("doors[sluss]: outside the playing field"),
        Simulations.check(outside, TestWorlds.tuning(), 1));
    LevelDef thick =
        TestWorlds.level(4000, 4000)
            .door("vall", 1000, 0, 1000, 1000, 1001, true, 100)
            .spawn(3000, 3000, 0)
            .build();
    List<String> tooThick = Simulations.check(thick, TestWorlds.tuning(), 1);
    assertTrue(
        tooThick.size() == 1 && tooThick.get(0).contains("doors[vall].width"),
        "a door is a slab, at most 1 000 e thick: " + tooThick);
    // A mission's checkpoint where the door comes when it closes, though it starts open.
    LevelDef open = MissionKit.level().door("sluss", 1000, 40, 1000, 440, 20, true, 100).build();
    MissionDef checkpoint =
        mission()
            .event(on("spara", MissionKit.start(), MissionKit.checkpoint(1000, 300, 90)))
            .build();
    List<String> refused = Simulations.check(MissionKit.setup(open, checkpoint));
    assertTrue(
        refused.stream().anyMatch(p -> p.contains("checkpoint") || p.contains("actions[0]")),
        refused.toString());
  }

  @Test
  @Krav({"FX_R07.03.06", "FX_R07.09"})
  void everyCheckJudgesAPlaceAgainstTheWallsOfPlayWithEveryDoorClosedAmongThem() {
    // The world and the checks take one list of walls (Edges.inPlay): the level's own, the pads'
    // slabs, the wall round the field and the doors, closed. Before the merge of W6's gate into W7
    // the match's check left out the doors, and the mission's the pads and the frame.
    java.util.function.BiFunction<Double, Double, List<String>> enemyAt =
        (x, y) ->
            Simulations.check(
                MissionKit.setup(
                    MissionKit.level()
                        .door("sluss", 1000, 40, 1000, 440, 20, true, 100)
                        .enemy(MissionKit.enemy("b", x, y, ""))
                        .build(),
                    mission().build()));
    // The door starts open; closed, its side is at x = 1010. A fighter is 6 e in radius, and the
    // room round a computer ship's place is its radius, twice the largest ship's and 1 e: 19 e.
    String inside = "enemies[b]: inside or touching a wall";
    String room = "enemies[b] (room for a ship pushed aside): inside or touching a wall";
    assertEquals(List.of(inside), enemyAt.apply(1012.0, 300.0));
    assertEquals(List.of(room), enemyAt.apply(1025.0, 300.0));
    assertEquals(List.of(), enemyAt.apply(1030.0, 300.0));
    // A mission's checkpoint in the wall round the field, or in a pad's slab, 20 e deep under it.
    java.util.function.BiFunction<Double, Double, List<String>> checkpointAt =
        (x, y) ->
            Simulations.check(
                MissionKit.setup(
                    MissionKit.level()
                        .pad(
                            "plattan",
                            1500,
                            1000,
                            200,
                            -1,
                            net.force2dev.fysix2.format.api.PadDef.FUEL)
                        .build(),
                    mission()
                        .event(on("spara", MissionKit.start(), MissionKit.checkpoint(x, y, 90)))
                        .build()));
    String checkpoint = "mission: events[spara].actions[0]: inside or touching a wall";
    assertEquals(List.of(checkpoint), checkpointAt.apply(3.0, 1000.0));
    assertEquals(List.of(checkpoint), checkpointAt.apply(1500.0, 995.0));
    assertEquals(List.of(), checkpointAt.apply(1500.0, 1010.0));
  }

  @Test
  @Krav("FX_R07.03.06")
  void evenFieldWideSlantingDoorsCostTheGridOnlyTheCellsTheyCover() {
    TestWorlds.Builder level = TestWorlds.level(200_000, 200_000).spawn(100, 100, 0);
    for (int d = 0; d < 24; d++) {
      level.door("d" + d, 500 + d * 2000, 1000, 199_000, 198_000 - d * 2000, 1000, true, 100);
    }
    LevelDef wide = level.build();
    assertEquals(List.of(), Simulations.check(wide, TestWorlds.tuning(), 1));
    Simulation sim = Simulations.create(wide, TestWorlds.tuning(), 1);
    TestWorlds.coast(sim, 2);
    assertEquals(24, sim.view().doorCount());
  }

  @Test
  @Krav({"FX_R07.03.06", "FX_R04.03"})
  void aDoorsStateIsPartOfTheStateSum() {
    assertNotEquals(across(false).stateHash(), across(true).stateHash());
    Simulation a = across(false);
    Simulation b = across(false);
    TestWorlds.run(a, 200, TestWorlds.thrust());
    TestWorlds.run(b, 200, TestWorlds.thrust());
    assertEquals(a.stateHash(), b.stateHash());
  }
}
