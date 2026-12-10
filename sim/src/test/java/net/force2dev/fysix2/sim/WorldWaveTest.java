package net.force2dev.fysix2.sim;

import static net.force2dev.fysix2.sim.MissionKit.coast;
import static net.force2dev.fysix2.sim.MissionKit.mission;
import static net.force2dev.fysix2.sim.MissionKit.on;
import static net.force2dev.fysix2.sim.MissionKit.only;
import static net.force2dev.fysix2.sim.MissionKit.play;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.MissionFields;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.WaveState;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The world wave (FX_R14.20, docs/adr/0104): a shockwave a mission sets off that reaches the whole
 * level, from its centre to the farthest corner of the field, and is otherwise a wave as the others
 * are: the same front, the same push falling to nothing at its reach, and hurt near its centre.
 */
class WorldWaveTest {

  /** A mission's event that sets off a world wave at a point, with an impulse. */
  private static MissionDef.Action world(double x, double y, double push) {
    return new MissionDef.Action(MissionDef.Action.EXPLODE, "", "", "world", x, y, push, 0);
  }

  private static MissionDef atStart(MissionDef.Action action) {
    return mission().event(on("go", MissionKit.start(), action)).build();
  }

  @Test
  @Krav("FX_R14.20")
  void aMissionSetsOffAWorldWaveThatReachesTheFarthestCornerOfTheLevel() {
    // A field of 6000 by 3000: from (1000, 500) the farthest corner is (6000, 3000).
    LevelDef level =
        TestWorlds.level(6000, 3000)
            .modes(LevelDef.MODE_MISSION)
            .spawn(300, 2700, 90)
            .free("near", 1400, 500, 0, 0, 5, 10)
            .free("far", 5800, 2800, 0, 0, 5, 10)
            .build();
    Simulation sim = play(level, atStart(world(1000, 500, 20_000)));
    double reach = Math.hypot(6000 - 1000, 3000 - 500);
    List<SimEvent> first = coast(sim, 1);
    assertEquals(1, only(first, SimEvent.Exploded.class).size(), "told as a wave begins");
    WaveState wave = sim.view().wave(0);
    assertEquals(1000, wave.x());
    assertEquals(500, wave.y());
    assertEquals(reach, wave.reach(), 1e-9, "the farthest corner of the field");
    // A wave as the others: the tuning's front speed and width.
    assertEquals(800, wave.frontSpeed());
    assertEquals(60, wave.frontWidth());
    // It sweeps the field: every loose object is pushed, the one by the far corner too, straight
    // out from the centre by the impulse falling evenly to nothing at the reach, over its mass.
    List<SimEvent> events = coast(sim, (int) Math.ceil(reach / 800 * 120) + 20);
    assertTrue(
        only(events, SimEvent.Exploded.class).stream()
            .noneMatch(e -> e.x() == 1000 && e.y() == 500),
        "set off once");
    double farOut = Math.hypot(4800, 2300);
    double expected = 20_000 * (1 - farOut / reach) / 10;
    double pushed =
        Math.hypot(sim.view().freeBody(1).velocityX(), sim.view().freeBody(1).velocityY());
    assertEquals(expected, pushed, expected * 0.05, "the object by the far corner");
    assertTrue(sim.view().freeBody(1).velocityX() > 0 && sim.view().freeBody(1).velocityY() > 0);
    assertEquals(0, sim.view().waveCount(), "gone once its front has passed the farthest corner");
  }

  @Test
  @Krav("FX_R14.20")
  void aWorldWaveHurtsNearItsCentreAsAnExplosionDoes() {
    // The ship starts 300 e from the centre; the wave's reach is the field's far corner, and it
    // hurts within the tuning's share of that reach, as an explosion of a mission does.
    LevelDef level =
        TestWorlds.level(8000, 4000).modes(LevelDef.MODE_MISSION).spawn(1300, 2000, 90).build();
    Simulation sim = play(level, atStart(world(1000, 2000, 2000)));
    List<SimEvent> events = coast(sim, 120);
    List<SimEvent.Damaged> hurt = only(events, SimEvent.Damaged.class);
    assertTrue(!hurt.isEmpty() && hurt.get(0).slot() == 0, "the ship is hurt: " + hurt);
    double reach = Math.hypot(7000, 2000);
    double within = 0.25 * reach;
    double expected = 2000 * 0.02 * (1 - 300 / within);
    double taken = hurt.stream().mapToDouble(d -> d.shieldLoss() + d.hullLoss()).sum();
    assertEquals(expected, taken, expected * 0.05, "the explosion's damage at 300 e");
  }

  @Test
  @Krav("FX_R14.20")
  void theMissionFormatOffersTheWorldWaveAndItsCheckIgnoresTheReach() {
    assertEquals(
        List.of("explosion", "wave", "world"),
        MissionFields.choices(MissionDef.Action.class, MissionDef.Action.EXPLODE, "option"));
    LevelDef level = MissionKit.level().build();
    assertEquals(
        List.of(),
        Simulations.check(MissionKit.setup(level, atStart(world(300, 100, 20_000)))),
        "a world wave's reach is the level's, and its own field is not asked for");
    // And the field is 0, free for a later meaning (the architecture review's N7, 0104, addendum).
    MissionDef withReach =
        atStart(
            new MissionDef.Action(MissionDef.Action.EXPLODE, "", "", "world", 300, 100, 2000, 500));
    assertTrue(
        Simulations.check(MissionKit.setup(level, withReach)).toString().contains("reach"),
        "a world wave with a reach of its own is refused");
  }

  @Test
  @Krav("FX_R14.20")
  void fromTheUpperRightQuarterAWorldWaveReachesTheLowerLeftCorner() {
    // The requirements audit's D1 (docs/adr/0104, addendum): a reach always to the upper right
    // corner passed every test whose centre lay low and left. From (5 000, 2 500) of a field of
    // 6 000 by 3 000 the farthest corner is (0, 0).
    LevelDef level =
        TestWorlds.level(6000, 3000)
            .modes(LevelDef.MODE_MISSION)
            .spawn(5800, 300, 90)
            .free("far", 200, 200, 0, 0, 5, 10)
            .build();
    Simulation sim = play(level, atStart(world(5000, 2500, 20_000)));
    coast(sim, 1);
    double reach = Math.hypot(5000, 2500);
    assertEquals(reach, sim.view().wave(0).reach(), 1e-9, "the lower left corner");
    coast(sim, (int) Math.ceil(reach / 800 * 120) + 20);
    double out = Math.hypot(4800, 2300);
    double expected = 20_000 * (1 - out / reach) / 10;
    var far = sim.view().freeBody(0);
    assertEquals(expected, Math.hypot(far.velocityX(), far.velocityY()), expected * 0.05);
    assertTrue(far.velocityX() < 0 && far.velocityY() < 0, "pushed toward the corner");
  }
}
