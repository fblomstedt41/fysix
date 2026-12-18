package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.GamepadState;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.PadControl;
import net.force2dev.fysix2.clientcore.internal.DuelRecording;
import net.force2dev.fysix2.session.api.Replay;
import net.force2dev.fysix2.sim.api.Crew;
import net.force2dev.fysix2.sim.api.MotherShipState;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A mother ship flown by two in the game (FX_R03.13, docs/adr/0117): in a team match on a level
 * with mother ships, the first two people of a mother ship's team crew it, one at the helm by the
 * keys of their own ship and one at the guns by the stick of theirs; the display names each one's
 * post, and the match plays back from its recording.
 */
class CrewedMotherShipGameTest {

  /** Goes to a row's value by name, to the right. */
  private static void choose(GameSessionTest.Game game, String label, String value) {
    game.select(label);
    for (int i = 0; i < 40 && !value.equals(game.value(label)); i++) {
      game.press("Right");
    }
    assertEquals(value, game.value(label));
  }

  /** A battle on Moderskeppen with seats 1 and 2 as given and seat 3 the one given. */
  private static GameSessionTest.Game battle(String seat2, String seat3) {
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), null, System.getLogger("test"), new MemoryHome());
    game.press("Enter");
    choose(game, "Läge", "Strid");
    choose(game, "Bana", "Moderskeppen");
    assertEquals("två lag", game.value("Lag"));
    // The places alternate between the teams: seats 1 and 3 are the first team's.
    game.selectNth("Spelare 2", 1);
    for (int i = 0; i < 10 && !game.value("Spelare 2").equals(seat2); i++) {
      game.press("Right");
    }
    assertEquals(seat2, game.value("Spelare 2"));
    game.selectNth("Spelare 3", 1);
    for (int i = 0; i < 10 && !game.value("Spelare 3").equals(seat3); i++) {
      game.press("Right");
    }
    assertEquals(seat3, game.value("Spelare 3"));
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    return game;
  }

  @Test
  @Krav("FX_R03.13")
  void twoPeopleOfATeamCrewItsMotherShipOneSteersOneAimsAndFiresAndItPlaysBack() {
    GameSessionTest.Game game = battle("bot Bruno, lätt", "människa");
    MotherShipState west = game.session.view().motherShips().get(0);
    assertEquals("Västra", west.id());
    assertEquals(0, west.team());
    assertEquals(0, west.helm(), "the first person of the team at the helm");
    assertEquals(2, west.gunner(), "the second at the guns");
    assertEquals(Crew.NONE, game.session.view().motherShips().get(1).helm(), "no one of team 1");
    assertTrue(game.session.view().status(0).destroyed(), "the crew fly no ships of their own");
    assertTrue(game.session.view().status(2).destroyed());
    double startX = west.x();
    double startHeading = west.heading();
    // Player 1 holds the engine and turns left; player 3 points the stick up and holds fire.
    game.session.input().keyDown("Up");
    game.session.input().keyDown("Left");
    game.session
        .input()
        .gamepad(1, new GamepadState(0f, 1f, 0f, 0f, java.util.EnumSet.of(PadControl.A)));
    boolean turretShot = false;
    List<String> shown = new ArrayList<>();
    for (int f = 0; f < 60 * 3; f++) {
      game.session.frame(GameSessionTest.FRAME);
      var view = game.session.view();
      // A turret's shot has no ship for owner; one by the mother ship is one of its turrets'.
      MotherShipState now = view.motherShips().get(0);
      for (int s = 0; s < view.shotCount(); s++) {
        var shot = view.shot(s);
        turretShot |=
            shot.owner() == -1
                && Math.hypot(shot.x() - now.x(), shot.y() - now.y()) < now.radius() + 150;
      }
      if (f % 30 == 0) {
        for (GamePane pane : game.session.panes(1280, 720)) {
          for (HudBlock block : pane.hud()) {
            shown.addAll(block.lines());
          }
        }
      }
    }
    west = game.session.view().motherShips().get(0);
    assertTrue(west.x() > startX + 1, "it moved under its engine: " + startX + " -> " + west.x());
    assertTrue(west.heading() > startHeading + 0.01, "turned left: " + west.heading());
    assertEquals(StrictMath.PI / 2, west.aim(), 1e-6, "the guns aim where the stick points");
    boolean bears = false;
    for (MotherShipState.Part part : west.parts()) {
      if (part.kind().equals("turret") && !part.destroyed()) {
        bears |= Math.abs(StrictMath.IEEEremainder(part.barrel() - west.aim(), 2 * Math.PI)) < 1e-3;
      }
    }
    assertTrue(bears, "a turret points its barrel at the aim");
    assertTrue(turretShot, "and fires as the gunner holds fire");
    assertTrue(shown.stream().anyMatch(l -> l.startsWith("Rorsman på Västra, fart ")), "" + shown);
    assertTrue(shown.contains("Skytt på Västra"), shown.toString());
    game.session.input().keyUp("Up");
    game.session.input().keyUp("Left");
    game.session.input().gamepad(1, GamepadState.IDLE);
    game.press("Escape");
    game.select("Avbryt matchen");
    game.press("Enter");
    Replay recorded = game.recordings.get(0);
    assertEquals(
        recorded.endHash(),
        DuelRecording.play(GameSessionTest.data(Map.of()), "test-build", recorded),
        "it plays back");
  }

  @Test
  @Krav("FX_R03.13")
  void theGunnersStatsCountTheTurretsShotsAsTheirs() {
    var data = GameSessionTest.data(Map.of());
    var level =
        net.force2dev.fysix2.clientcore.internal.ShippedMatches.shippedLevel(
            data, "levels/moderskeppen.json");
    var fighter = net.force2dev.fysix2.clientcore.internal.ShippedMatches.fighter(data);
    List<net.force2dev.fysix2.sim.api.Pilot> pilots = new ArrayList<>();
    for (int slot = 0; slot < 4; slot++) {
      pilots.add(new net.force2dev.fysix2.sim.api.Pilot(fighter, slot % 2, 3));
    }
    var sim =
        net.force2dev.fysix2.sim.api.Simulations.create(
            new net.force2dev.fysix2.sim.api.MatchSetup(
                    level,
                    net.force2dev.fysix2.clientcore.internal.ShippedMatches.tuning(data),
                    net.force2dev.fysix2.clientcore.internal.ShippedMatches.timed(data, 300),
                    net.force2dev.fysix2.clientcore.internal.ShippedMatches.weapons(data),
                    pilots,
                    0L,
                    "battle",
                    net.force2dev.fysix2.clientcore.internal.ShippedMatches.enemyShips(data),
                    null,
                    "medium",
                    3)
                .withCrews(List.of(new Crew(0, 0, 2))));
    var stats = new net.force2dev.fysix2.session.api.MatchStats(sim.view());
    var idle = net.force2dev.fysix2.sim.api.PlayerInput.NONE;
    var up =
        new net.force2dev.fysix2.sim.api.PlayerInput(
            0f, 0f, net.force2dev.fysix2.sim.api.PlayerInput.BUTTON_FIRE, (float) (Math.PI / 2));
    // An input for every slot the match has, the mother ships' fighters' among them.
    List<net.force2dev.fysix2.sim.api.PlayerInput> inputs = new ArrayList<>();
    for (int slot = 0; slot < sim.view().shipCount(); slot++) {
      inputs.add(slot == 2 ? up : idle);
    }
    int fired = 0;
    for (int t = 0; t < 120 * 3; t++) {
      List<net.force2dev.fysix2.sim.api.SimEvent> events = new ArrayList<>();
      var input = new net.force2dev.fysix2.sim.api.TickInput(sim.tick(), inputs, List.of());
      sim.step(input, events::add);
      for (var event : events) {
        stats.accept(event);
        fired +=
            event instanceof net.force2dev.fysix2.sim.api.SimEvent.TurretFired f
                    && f.turret().startsWith("Västra.")
                ? 1
                : 0;
      }
      stats.stepped(input);
    }
    assertTrue(fired > 0, "Västra's turrets fired");
    assertEquals(fired, stats.players().get(2).shotsFired(), "each a shot of the gunner's");
    assertEquals(0, stats.players().get(0).shotsFired(), "none of the helm's");
  }

  @Test
  @Krav("FX_R03.13")
  void botsNeverCrewAMotherShipAndOnePersonTakesTheHelmAlone() {
    GameSessionTest.Game game = battle("bot Bruno, lätt", "bot Cleo, lätt");
    MotherShipState west = game.session.view().motherShips().get(0);
    assertEquals(0, west.helm(), "the one person at the helm");
    assertEquals(Crew.NONE, west.gunner(), "no bot at the guns: they aim themselves");
    assertTrue(Double.isNaN(west.aim()));
    assertTrue(!game.session.view().status(2).destroyed(), "the bot of seat 3 flies its own ship");
  }
}
