package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Samlaren flown by two to four players from the game's menu, each seat with its own keys
 * (FX_R09.12, docs/adr/0091): what a ship carries and loses is that ship's own, as it is a lone
 * player's. An empty ship lost costs its own life, whatever another carries or wherever another
 * waits; a ship lost with crystals on board loses the mission, whatever another has done; and a
 * seat that never moves is not taken by the giant. Each test flies one of the W8 gate mission
 * review's flights (its D1, S1 to S4).
 */
class SamlarenTogetherTest {

  private static final String FILE = "missions/samlaren.json";

  /** The crystals the players have taken together: those gone from where the level put them. */
  private static int taken(WorldView view) {
    return MissionRun.level(FILE).pickups().size() - view.pickups().size();
  }

  /**
   * A pilot that waits, holding still where it is, until it is told to go, and then dives into the
   * giant once with nothing on board: to a place 2 500 e out between two crystals of the ring, to a
   * stop there, and straight in. After its loss it holds still where it comes back.
   */
  private static MissionPilot emptyDive(BooleanSupplier go) {
    BodyDef giant = MissionScripts.body(MissionRun.level(FILE), "Dimjätten");
    double gap = Math.toRadians(168.75);
    double fromX = giant.x() + Math.cos(gap) * 2500;
    double fromY = giant.y() + Math.sin(gap) * 2500;
    boolean[] state = new boolean[3];
    double[] still = new double[2];
    return flight -> {
      boolean there = state[0];
      boolean lost = state[1];
      if (!flight.flying()) {
        state[1] = there;
        state[2] = false;
        return;
      }
      if (!state[2]) {
        still[0] = flight.ship().x();
        still[1] = flight.ship().y();
        state[2] = true;
      }
      if (lost || !go.getAsBoolean()) {
        flight.flyTo(still[0], still[1], 150, 0);
        return;
      }
      state[0] |= flight.distanceTo(fromX, fromY) < 20 && flight.ship().speed() < 6;
      if (!state[0]) {
        flight.flyTo(fromX, fromY, 300, 0);
      } else {
        flight.push(giant.x() - flight.ship().x(), giant.y() - flight.ship().y(), Flight.EXACT);
      }
    };
  }

  /** A seat whose person never touches the keys. */
  private static MissionPilot idle() {
    return flight -> {};
  }

  @Test
  @Krav("FX_R09.12")
  void anEmptyTeammateLostCostsItsOwnLifeWhileAnotherCarriesCrystalsAndTheMissionGoesOn() {
    // S1: player 2 waits until player 1 holds a crystal, and then dives into the giant carrying
    // nothing. Before, that loss lost the mission for both (at 22.1 s).
    MissionPilot first = MissionRun.script(FILE);
    int[] heldAtTheLoss = {-1, -1};
    boolean[] down = {false};
    MissionRun.Together run =
        MissionRun.together(
            FILE,
            List.of(first, emptyDive(() -> heldAtTheLoss[1] < 0 && heldAtTheLoss[0] >= 0)),
            150,
            session -> {
              WorldView view = session.view();
              int held = view.mission().held().size();
              heldAtTheLoss[0] = held > 0 && heldAtTheLoss[0] < 0 ? held : heldAtTheLoss[0];
              boolean lost = view.status(1).destroyed();
              if (lost && !down[0] && heldAtTheLoss[1] < 0) {
                heldAtTheLoss[1] = held;
              }
              down[0] = lost;
            });
    assertTrue(heldAtTheLoss[1] > 0, "player 2 was lost while player 1 carried crystals");
    assertEquals(
        MissionRun.mission(FILE).start().lives() - 1,
        run.lives().get(1),
        "player 2 lost a life of its own: " + run.told());
    assertTrue(run.won(), "and the mission went on, and was won by player 1: " + run.told());
  }

  @Test
  @Krav("FX_R09.12")
  void aTeammateWaitingInTheBaseLeavesAnotherShipThatBroughtItsCrystalsHomeOneLifeToLoseEmpty() {
    // S3: player 2 holds its ship still in the base all along. Player 1 brings three crystals
    // home, and then dives into the giant with nothing on board. Before, player 2 being in the
    // base kept the three counted as on board, and the empty loss lost the mission (at 36.4 s).
    LevelDef level = MissionRun.level(FILE);
    Point home = MissionScripts.middle(level, "basen");
    MissionPilot script = MissionRun.script(FILE);
    int[] stage = {0};
    MissionPilot dive = emptyDive(() -> true);
    MissionPilot first =
        flight -> {
          if (stage[0] == 0 && taken(flight.view()) >= 3) {
            stage[0] = 1;
          }
          if (stage[0] == 1
              && flight.flying()
              && flight.distanceTo(home.x(), home.y()) < 250
              && flight.view().mission().goals().get(0).amount() >= 3) {
            stage[0] = 2;
          }
          if (stage[0] == 2 && !flight.flying()) {
            stage[0] = 3;
          }
          if (stage[0] == 1) {
            homeFromTheRing(flight, home);
          } else if (stage[0] == 2) {
            dive.fly(flight);
          } else {
            script.fly(flight);
          }
        };
    MissionRun.Together run =
        MissionRun.together(FILE, List.of(first, holdStill()), 150, session -> {});
    assertEquals(3, stage[0], "player 1 brought three home and was lost after that: " + run.told());
    assertEquals(MissionRun.mission(FILE).start().lives() - 1, run.lives().get(0), run.told());
    assertTrue(run.won(), "an empty ship lost is a life, not the mission: " + run.told());
  }

  /** Holds the ship still where it first is. */
  private static MissionPilot holdStill() {
    double[] at = {Double.NaN, Double.NaN};
    return flight -> {
      if (!flight.flying()) {
        return;
      }
      if (Double.isNaN(at[0])) {
        at[0] = flight.ship().x();
        at[1] = flight.ship().y();
      }
      flight.flyTo(at[0], at[1], 150, 0);
    };
  }

  /** The script's way home from the ring: round until the orbit points home, and then out. */
  private static void homeFromTheRing(Flight flight, Point home) {
    if (!flight.flying()) {
      return;
    }
    BodyState giant = flight.body("Dimjätten");
    double pull =
        flight.view().pullFrom(flight.bodyIndex(giant.id()), flight.ship().x(), flight.ship().y());
    if (pull <= 0.5 * flight.engine()) {
      flight.flyTo(home.x(), home.y(), flight.softCap(), flight.softCap());
      return;
    }
    double hx = home.x() - flight.ship().x();
    double hy = home.y() - flight.ship().y();
    double far = Math.max(1, Math.hypot(hx, hy));
    double speed = Math.max(1, flight.ship().speed());
    double along =
        (flight.ship().velocityX() * hx + flight.ship().velocityY() * hy) / (far * speed);
    if (along > 0.9) {
      flight.steer(hx / far * (speed + 200), hy / far * (speed + 200), 0.5, false);
    } else {
      flight.orbit(giant.id(), flight.distanceTo(giant.x(), giant.y()));
    }
  }

  @Test
  @Krav("FX_R09.12")
  void aShipTheGiantTakesWithCrystalsOnBoardLosesTheMissionWhateverItsTeammateDid() {
    // S2: once the players hold three crystals, player 2 steps out of the base and back in, and
    // then player 1, carrying them, flies into the giant. Before, player 2's homecoming set the
    // count on board to nothing, player 1 came back at the base with its crystals, and the
    // mission was won (at 30.2 s): the mission review's W7 shortcut B2 again.
    LevelDef level = MissionRun.level(FILE);
    Point home = MissionScripts.middle(level, "basen");
    MissionPilot script = MissionRun.script(FILE);
    int[] phase = {0};
    int[] carried = {0};
    MissionPilot first =
        flight -> {
          if (!flight.flying()) {
            // Once, and then the script again with the next ship.
            phase[0] = phase[0] == 3 ? 4 : phase[0];
            return;
          }
          if (phase[0] == 3) {
            carried[0] = Math.max(carried[0], flight.view().mission().held().size());
            BodyState giant = flight.body("Dimjätten");
            flight.flyTo(giant.x(), giant.y(), 450, 450);
          } else {
            script.fly(flight);
          }
        };
    MissionPilot second =
        flight -> {
          if (!flight.flying()) {
            return;
          }
          double x = flight.ship().x();
          double y = flight.ship().y();
          boolean in = MissionScripts.inside(MissionScripts.zone(level, "basen"), x, y);
          if (phase[0] == 0 && taken(flight.view()) >= 3) {
            phase[0] = 1;
          }
          if (phase[0] == 1) {
            flight.flyTo(home.x() - 800, home.y(), 200, 0);
            phase[0] = in ? 1 : 2;
          } else if (phase[0] == 2) {
            flight.flyTo(home.x(), home.y(), 200, 0);
            phase[0] = in ? 3 : 2;
          } else {
            flight.flyTo(home.x(), home.y(), 150, 0);
          }
        };
    MissionRun.Together run = MissionRun.together(FILE, List.of(first, second), 150, session -> {});
    assertTrue(phase[0] >= 3, "player 2 stepped out of the base and in again: " + run.told());
    assertTrue(carried[0] >= 3, "player 1 dived with " + carried[0] + " crystals: " + run.told());
    assertFalse(run.won(), "the giant brought no crystals home: " + run.told());
    assertTrue(run.lives().get(0) > 0, "lost by the crystals, not by the lives: " + run.told());
  }

  @Test
  @Krav("FX_R09.12")
  void aSeatThatNeverMovesIsNotTakenByTheGiantAndTheOthersWin() {
    // S4: three and four players, the first two flown by the script and the rest by nobody, as a
    // seat on a gamepad no one has touched yet. Before, an idle ship fell into the giant from its
    // start point within 14 s, and the second fall lost the mission for all (at 29.2 s with three
    // players, at 24.0 s with four).
    for (int players = 3; players <= 4; players++) {
      List<MissionPilot> seats = new ArrayList<>();
      seats.add(MissionRun.script(FILE));
      seats.add(MissionRun.script(FILE));
      while (seats.size() < players) {
        seats.add(idle());
      }
      int[] losses = new int[players];
      boolean[] down = new boolean[players];
      MissionRun.Together run =
          MissionRun.together(
              FILE,
              seats,
              150,
              session -> {
                for (int slot = 2; slot < down.length; slot++) {
                  boolean lost = session.view().status(slot).destroyed();
                  losses[slot] += lost && !down[slot] ? 1 : 0;
                  down[slot] = lost;
                }
              });
      for (int slot = 2; slot < players; slot++) {
        assertEquals(
            0, losses[slot], "player " + (slot + 1) + " of " + players + ": " + run.told());
      }
      assertTrue(run.won(), players + " players: " + run.told());
      assertEquals(3, run.stars(), players + " players: " + run.told());
    }
    // Each start point lies where the giant does not pull at all.
    LevelDef level = MissionRun.level(FILE);
    MissionRun.Match match = new MissionRun.Match(MissionRun.shipped(), FILE);
    for (SpawnDef start : level.spawns()) {
      assertEquals(
          0,
          match.view().pullFrom(0, start.x(), start.y()),
          "the giant pulls at the start point " + start.x() + ", " + start.y());
    }
    // The text told when the players have taken six together says nothing of what is on board
    // one ship (the review's N7): two ships may hold three each.
    MissionDef mission = MissionRun.mission(FILE);
    String full =
        mission.texts().stream()
            .filter(text -> text.id().equals("fullt"))
            .findFirst()
            .orElseThrow()
            .text();
    assertFalse(full.contains("ombord"), full);
  }
}
