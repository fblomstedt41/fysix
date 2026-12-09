package net.force2dev.fysix2.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.ai.api.Bots;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The team modes' bots with the classes' kit (docs/adr/0083): a bot plays its team mode's task in
 * whatever class it flies, and fights with all that class carries.
 */
class TeamKitTest {

  /** Plays a team match of bots at medium, each flying its class with all its kit. */
  private static List<SimEvent> play(
      String level, String mode, double seconds, List<String> classes, int... teams) {
    List<WeaponDef> weapons = ClassBalanceTest.weapons();
    List<Pilot> pilots = new ArrayList<>();
    List<Bot> bots = new ArrayList<>();
    for (int i = 0; i < teams.length; i++) {
      ShipDef ship = ClassBalanceTest.ship(classes.get(i));
      pilots.add(new Pilot(ship, teams[i], 3, ClassBalanceTest.firstEquipment(ship)));
      bots.add(Bots.duel(BotWorlds.bots(), "medium", ship, weapons, 7L + i));
    }
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                TeamMatches.level(level),
                BotWorlds.tuning(),
                TeamMatches.modernFor(seconds),
                weapons,
                pilots,
                3L,
                mode,
                List.of(),
                null,
                MissionDef.MEDIUM,
                0));
    List<SimEvent> events = new ArrayList<>();
    while (!sim.view().match().over()) {
      List<PlayerInput> inputs = new ArrayList<>();
      for (int i = 0; i < bots.size(); i++) {
        inputs.add(bots.get(i).decide(sim.view(), i));
      }
      sim.step(new TickInput(sim.tick(), inputs, List.of()), events::add);
    }
    return events;
  }

  @Test
  @Krav("FX_R09.09")
  void inATeamModeEachClassesBotFightsWithItsOwnWeapons() {
    List<String> classes =
        List.of("scout", "scout", "fighter", "fighter", "bomber", "bomber", "defender", "defender");
    List<SimEvent> events =
        play("levels/dubbelstjarnan.json", MatchSetup.BATTLE, 90, classes, 0, 1, 0, 1, 0, 1, 0, 1);
    Map<String, Set<String>> fired = new LinkedHashMap<>();
    int kills = 0;
    for (SimEvent event : events) {
      if (event instanceof SimEvent.Fired f) {
        fired.computeIfAbsent(classes.get(f.slot()), c -> new LinkedHashSet<>()).add(f.weaponId());
      }
      kills += event instanceof SimEvent.Scored s && s.how() == SimEvent.Score.KILL ? 1 : 0;
    }
    assertTrue(fired.get("scout").contains("spreader"), "the scout's fan: " + fired);
    assertTrue(fired.get("scout").contains("missile"), "the scout's missile: " + fired);
    assertTrue(fired.get("fighter").contains("cannon"), "the fighter's cannon: " + fired);
    assertTrue(fired.get("bomber").contains("rocket"), "the bomber's rocket: " + fired);
    assertTrue(fired.get("defender").contains("laser"), "the defender's laser: " + fired);
    for (Map.Entry<String, Set<String>> kit : fired.entrySet()) {
      assertTrue(
          ClassBalanceTest.ship(kit.getKey()).weapons().containsAll(kit.getValue()),
          "each fires only what its class carries: " + fired);
    }
    assertTrue(kills > 0, "and they score in Strid");
  }

  @Test
  @Krav("FX_R09.09")
  void botsOfMixedClassesTakeTheOtherTeamsFlag() {
    // A scout and a bomber on team 0 (red), a defender and a fighter on team 1 (blue).
    List<String> classes = List.of("scout", "defender", "bomber", "fighter");
    int[] teams = {0, 1, 0, 1};
    List<SimEvent> events = play("levels/dubbelstjarnan.json", MatchSetup.FLAG, 90, classes, teams);
    Map<String, Set<String>> takers = new LinkedHashMap<>();
    for (SimEvent event : events) {
      if (event instanceof SimEvent.ObjectTaken o) {
        takers.computeIfAbsent(o.id(), id -> new LinkedHashSet<>()).add(classes.get(o.slot()));
        int own = o.id().equals("röda-flaggan") ? 0 : 1;
        assertTrue(teams[o.slot()] != own, "a flag is taken by the other team: " + o);
      }
    }
    assertEquals(
        Set.of("röda-flaggan", "blå-flaggan"),
        takers.keySet(),
        "each team took the other's flag: " + takers);
  }
}
