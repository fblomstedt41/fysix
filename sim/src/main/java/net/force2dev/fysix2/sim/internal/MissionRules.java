package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionChecks;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;

/**
 * Decides whether a mission can be played on its level (docs/adr/0067): what the mission names is
 * in the level (FX_R10.12), the player flies what the mission starts it with, and its checkpoints
 * are places a ship can come back at. Like the rest of the check it never throws.
 */
final class MissionRules {

  private MissionRules() {}

  /**
   * Lists what makes a mission's match unplayable before the level itself is judged: no mission, a
   * level of difficulty the game lacks, more or fewer than one player, a name the level lacks, and
   * a player that does not fly what the mission starts it with.
   */
  static void problems(MatchSetup setup, List<String> problems) {
    MissionDef mission = setup.mission();
    if (mission == null) {
      problems.add("a match of the mode mission needs its mission (FX_R09.01.03)");
      return;
    }
    if (setup.difficulty() == null || !MissionDef.DIFFICULTIES.contains(setup.difficulty())) {
      problems.add(
          "difficulty: '" + setup.difficulty() + "' is not one of " + MissionDef.DIFFICULTIES);
    }
    if (setup.pilots().size() != 1) {
      problems.add(
          "a mission is flown by one player; 2–4 together come later (FX_R09.01.03, FX_R09.12)");
    }
    List<String> named = MissionChecks.references(mission, setup.level());
    for (String problem : named) {
      problems.add("mission: " + problem);
    }
    if (!named.isEmpty() || setup.pilots().isEmpty()) {
      return;
    }
    Pilot pilot = setup.pilots().get(0);
    MissionDef.Start start = mission.start();
    if (!pilot.ship().id().equals(start.ship())) {
      problems.add(
          "pilots[0]: flies the class '"
              + pilot.ship().id()
              + "', but the mission starts the player in '"
              + start.ship()
              + "'");
    }
    if (pilot.lives() != start.lives()) {
      problems.add(
          "pilots[0]: has "
              + pilot.lives()
              + " lives, but the mission starts the player with "
              + start.lives());
    }
    if (!pilot.ability().item().equals(start.ability())) {
      problems.add(
          "pilots[0]: carries '"
              + pilot.ability().item()
              + "', but the mission starts the player with '"
              + start.ability()
              + "'");
    }
    if (!start.rounds().isEmpty() && !start.rounds().equals(pilot.rounds())) {
      problems.add(
          "pilots[0]: carries the rounds "
              + pilot.rounds()
              + ", but the mission starts the player with "
              + start.rounds());
    }
  }

  /**
   * Lists the mission's places that cannot be used: a checkpoint where a ship cannot come back, as
   * a start point cannot be (FX_R07.09), and an explosion, a place for the camera or a place to
   * move an object to outside the field. Judged once the level and the ships are found playable.
   */
  static void places(MatchSetup setup, List<String> problems) {
    LevelDef level = setup.level();
    Tuning tuning = new Tuning(setup.tuning());
    // As a start point is judged: against the level's own walls.
    Walls walls = new Walls(level.walls(), level.width(), level.height());
    Bodies bodies = new Bodies(level.bodies());
    bodies.update(0);
    Gravity pullAt =
        new Gravity(
            bodies,
            new GravityPoints(level.gravityPoints()),
            new Zones(level.zones()),
            Rules.of(setup.rules(), level));
    Pilot pilot = setup.pilots().get(0);
    double radius = pilot.ship().radius();
    double engine = pilot.ship().engineForce() / LevelRules.laden(pilot, setup.weapons());
    double[] gravity = new double[2];
    for (MissionDef.Event event : setup.mission().events()) {
      for (int a = 0; a < event.actions().size(); a++) {
        MissionDef.Action action = event.actions().get(a);
        String where = "mission: events[" + event.id() + "].actions[" + a + "]";
        switch (action.type()) {
          case MissionDef.Action.CHECKPOINT -> {
            LevelRules.placement(
                level, walls, bodies, action.x(), action.y(), radius, true, where, problems);
            LevelRules.liftOff(
                pullAt, action.x(), action.y(), engine, tuning, gravity, where, problems);
          }
          case MissionDef.Action.EXPLODE, MissionDef.Action.CAMERA, MissionDef.Action.MOVE -> {
            if (action.x() < 0
                || action.y() < 0
                || action.x() > level.width()
                || action.y() > level.height()) {
              problems.add(where + ": outside the playing field");
            }
          }
          default -> {
            // The other actions name no place.
          }
        }
      }
    }
  }
}
