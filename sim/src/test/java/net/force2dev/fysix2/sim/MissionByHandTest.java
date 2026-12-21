package net.force2dev.fysix2.sim;

import static net.force2dev.fysix2.sim.MissionKit.coast;
import static net.force2dev.fysix2.sim.MissionKit.counter;
import static net.force2dev.fysix2.sim.MissionKit.counterReaches;
import static net.force2dev.fysix2.sim.MissionKit.fired;
import static net.force2dev.fysix2.sim.MissionKit.flagIs;
import static net.force2dev.fysix2.sim.MissionKit.mission;
import static net.force2dev.fysix2.sim.MissionKit.on;
import static net.force2dev.fysix2.sim.MissionKit.play;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * An event of a mission set off by hand, as the editor's test play does (FX_R11.21, docs/adr/0071):
 * the command stands in for the event's trigger and conditions.
 */
class MissionByHandTest {

  /** One step with a command, the computer's ships idle. */
  private static List<SimEvent> step(Simulation sim, Command command) {
    List<SimEvent> events = new ArrayList<>();
    List<PlayerInput> inputs = new ArrayList<>();
    while (inputs.size() < sim.view().shipCount()) {
      inputs.add(PlayerInput.NONE);
    }
    sim.step(new TickInput(sim.tick(), inputs, List.of(command)), events::add);
    return events;
  }

  @Test
  @Krav({"FX_R11.21", "FX_R18.20"})
  void anEventSetOffByHandHappensWithoutItsTriggerOrConditionsAndIsSpentLikeAnyOther() {
    MissionDef mission =
        mission()
            .counters("n")
            .flags("f")
            .event(
                on(
                    "rare",
                    counterReaches("n", 99),
                    List.of(flagIs("f", true)),
                    false,
                    0,
                    counter("n", "add", 1)))
            .event(
                on("later", counterReaches("n", 99), List.of(), true, 1, counter("n", "add", 10)))
            .event(on("each", MissionKit.every(2), List.of(), false, 0, counter("n", "add", 100)))
            .build();
    Simulation sim = play(MissionKit.level().build(), mission);
    coast(sim, 10);
    long tick = sim.tick();
    List<SimEvent> events = step(sim, new Command.SetOffEvent("rare"));
    assertEquals(List.of("rare"), fired(events), "its trigger never came, its flag is not set");
    assertEquals(tick, MissionKit.only(events, SimEvent.EventFired.class).get(0).tick());
    assertEquals(List.of(1), sim.view().mission().counters());
    // Set off by hand again: by hand it happens whenever it is asked to.
    step(sim, new Command.SetOffEvent("rare"));
    assertEquals(List.of(2), sim.view().mission().counters());
    // With a delay, it is told now and its actions are done after it.
    assertEquals(List.of("later"), fired(step(sim, new Command.SetOffEvent("later"))));
    coast(sim, 100);
    assertEquals(List.of(2), sim.view().mission().counters());
    coast(sim, 30);
    assertEquals(List.of(12), sim.view().mission().counters());
    // One that happens once, set off by hand, is spent: its trigger does not set it off again.
    step(sim, new Command.SetOffEvent("each"));
    assertEquals(List.of(112), sim.view().mission().counters());
    List<SimEvent> after = coast(sim, 240);
    assertEquals(List.of(), fired(after), "spent, it waits no more for its trigger");
    assertEquals(List.of(112), sim.view().mission().counters());
  }

  @Test
  @Krav("FX_R11.21")
  void anEventTheMissionLacksOrAMatchWithoutAMissionRefusesTheCommand() {
    Simulation sim = play(MissionKit.level().build(), mission().counters("n").build());
    long tick = sim.tick();
    IllegalArgumentException refused =
        assertThrows(
            IllegalArgumentException.class, () -> step(sim, new Command.SetOffEvent("none")));
    assertEquals("the mission has no event named 'none'", refused.getMessage());
    assertEquals(tick, sim.tick(), "a refused step leaves the world as it was");
    Simulation duel =
        Simulations.create(
            new net.force2dev.fysix2.sim.api.MatchSetup(
                TestWorlds.level(2000, 2000)
                    .box("floor", 0, 0, 2000, 40)
                    .spawn(300, 100, 90)
                    .spawn(1700, 100, 90)
                    .build(),
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(TestWorlds.cannon()),
                List.of(
                    new net.force2dev.fysix2.sim.api.Pilot(TestWorlds.fighter(), 0, 3),
                    new net.force2dev.fysix2.sim.api.Pilot(TestWorlds.fighter(), 1, 3)),
                1L));
    assertThrows(IllegalArgumentException.class, () -> step(duel, new Command.SetOffEvent("rare")));
  }
}
