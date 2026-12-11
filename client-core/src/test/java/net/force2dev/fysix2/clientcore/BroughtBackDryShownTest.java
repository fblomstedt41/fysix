package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import org.junit.jupiter.api.Test;

/**
 * A ship of a team match brought back to its start for running dry is told why (the customer's
 * answer 12 of 2026-12-11, docs/adr/0107; the rule is docs/adr/0090's).
 */
class BroughtBackDryShownTest {

  private static final String TOLD = "Tom tank, tillbaka till start";

  /** Strid in open space, ship 0 of team 0 against ship 1 of team 1, with a fast-burning engine. */
  private static MatchSetup battle() {
    LevelDef level =
        new LevelDef(
            FormatVersion.LEVEL,
            "Öppet",
            4000,
            4000,
            List.of(),
            List.of(),
            List.of(),
            List.of(new SpawnDef(1000, 2000, 0, 0), new SpawnDef(700, 2000, 0, 1)),
            new Point(0, 0),
            false,
            "",
            "",
            LevelDef.EDGE_WALL,
            0,
            LevelDef.FUEL_PLENTY,
            List.of(LevelDef.MODE_BATTLE),
            "none",
            LevelDef.DEFAULT_MIN_VIEW,
            LevelDef.DEFAULT_MAX_VIEW,
            List.of(),
            List.of(),
            List.of(),
            List.of());
    ShipDef fighter = GameViewTest.read("data/ships/fighter.json", Formats::readShip);
    TuningSet tuning =
        GameViewTest.read("data/tuning.json", Formats::readTuning).with("fuel.engineRate", 1000);
    return new MatchSetup(
        level,
        tuning,
        net.force2dev.fysix2.clientcore.internal.ShippedMatches.timed(
            GameSessionTest.data(java.util.Map.of()), 300),
        List.of(
            GameViewTest.read("data/weapons/cannon.json", Formats::readWeapon),
            GameViewTest.read("data/weapons/bomb.json", Formats::readWeapon)),
        List.of(new Pilot(fighter, 0, 3), new Pilot(fighter, 1, 3)),
        0L,
        MatchSetup.BATTLE,
        List.of(),
        null,
        "medium",
        0);
  }

  private static boolean told(GameViewTest.Duel duel) {
    return String.join("\n", duel.panes().get(0).hud().get(0).lines()).contains(TOLD);
  }

  @Test
  void aShipBroughtBackForRunningDryIsToldWhyForAFewSeconds() {
    GameViewTest.Duel duel = new GameViewTest.Duel(battle());
    // Full gas until the tank is empty, then the ship drifts on, dry, until it is brought back.
    duel.controls.set(0, new PlayerInput(0f, 1f, 0, Float.NaN));
    int frames = 0;
    while (duel.sim.view().status(0).fuel() > 0 && frames < 300) {
      duel.frames(1);
      frames++;
    }
    assertEquals(0, duel.sim.view().status(0).fuel(), "an empty tank");
    duel.controls.set(0, PlayerInput.NONE);
    List<Boolean> seen = new ArrayList<>();
    int back = -1;
    for (int f = 0; f < 60 * 14 && back < 0; f++) {
      duel.frames(1);
      seen.add(told(duel));
      if (duel.sim.view().status(0).fuel() > 0) {
        back = f;
      }
    }
    assertTrue(back > 0, "brought back with a full tank");
    assertFalse(seen.subList(0, back).contains(true), "not told before it happens");
    assertTrue(told(duel), "told when it happens");
    assertEquals(1000, duel.sim.view().ship(0).x(), 1, "at its start");
    double seconds =
        GameViewTest.read("data/tuning.json", Formats::readTuning).value("dry.noticeSeconds");
    duel.frames((int) Math.round(seconds * 60) - 2);
    assertTrue(told(duel), "still told a moment before dry.noticeSeconds");
    duel.frames(4);
    assertFalse(told(duel), "gone after dry.noticeSeconds");
  }

  @Test
  void aShipDestroyedAndBackIsNotToldItRanDry() {
    GameViewTest.Duel duel = new GameViewTest.Duel(battle());
    duel.frames(2);
    // A blast beside ship 0 destroys it; it comes back after the respawn delay.
    List<net.force2dev.fysix2.sim.api.SimEvent> events = new ArrayList<>();
    duel.sim.step(
        new net.force2dev.fysix2.sim.api.TickInput(
            duel.sim.tick(),
            duel.controls,
            List.of(
                new net.force2dev.fysix2.sim.api.Command.Explode(
                    duel.sim.view().ship(0).x() + 5, duel.sim.view().ship(0).y(), 200_000, 100))),
        events::add);
    duel.view.update(duel.sim.view(), duel.input, events, 1.0 / 60);
    boolean destroyed = false;
    for (int f = 0; f < 60 * 10; f++) {
      duel.frames(1);
      destroyed |= duel.sim.view().status(0).destroyed();
      assertFalse(told(duel), "frame " + f);
    }
    assertTrue(destroyed, "it was destroyed");
    assertFalse(duel.sim.view().status(0).destroyed(), "and came back");
  }
}
