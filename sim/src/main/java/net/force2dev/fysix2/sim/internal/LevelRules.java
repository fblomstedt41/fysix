package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.BallDef;
import net.force2dev.fysix2.format.api.BaseDef;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.format.api.ContainerDef;
import net.force2dev.fysix2.format.api.CrystalDef;
import net.force2dev.fysix2.format.api.DoorDef;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.FlagDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.HoldZoneDef;
import net.force2dev.fysix2.format.api.LevelChecks;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MineDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.MotherDef;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.format.api.PartDef;
import net.force2dev.fysix2.format.api.PathDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.TurretDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.WaveDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.format.api.WormholeDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.Crew;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.SimConstants;

/** Decides whether a level can be played with the given tuning (FX_R07.09). */
public final class LevelRules {

  private LevelRules() {}

  /**
   * Lists everything that makes the level unplayable.
   *
   * @param level the level
   * @param tuningSet the tuning values
   * @param players the number of player slots wanted
   * @return the problems; empty when the level can be played
   */
  public static List<String> problems(LevelDef level, TuningSet tuningSet, int players) {
    return problems(level, tuningSet, players, List.of(), List.of(), Rules.lab(level), List.of());
  }

  /**
   * Lists everything that makes a match unplayable, as {@link
   * net.force2dev.fysix2.sim.api.Simulations#check(MatchSetup)} says: first a weapon or a computer
   * ship class without a name, alone; then a level not for the mode, a race without a gate, the
   * Waves' players on more than one team, a turret's weapon the match lacks or that lays mines, a
   * pilot's class carrying a weapon the match lacks, and what makes the level unplayable for the
   * pilots' classes; and, when all that holds, the computer ships (FX_R12.06): their slots in level
   * A, their classes and weapons, their places, the room round them and their engines.
   *
   * @param setup the match
   * @return the problems; empty when the match can be played
   */
  public static List<String> problems(MatchSetup setup) {
    List<String> problems = missingTuning(setup.tuning());
    if (!problems.isEmpty()) {
      return problems;
    }
    for (int w = 0; w < setup.weapons().size(); w++) {
      String id = setup.weapons().get(w).id();
      if (id == null || id.isBlank()) {
        // Ships and turrets name their weapons; nothing more can be judged without the name. The
        // format refuses such a weapon in a file (architecture review W6, N5).
        problems.add("weapons[" + w + "].id: must not be empty");
      }
    }
    for (int s = 0; s < setup.ships().size(); s++) {
      String id = setup.ships().get(s).id();
      if (id == null || id.isBlank()) {
        // The level's computer ships name their classes, as ships name their weapons
        // (architecture review W6, round 2, D3).
        problems.add("ships[" + s + "].id: must not be empty");
      }
    }
    if (!problems.isEmpty()) {
      return problems;
    }
    if (!setup.level().modes().contains(MatchSetup.levelMode(setup.mode()))) {
      problems.add("the level is not for the mode '" + setup.mode() + "' (FX_R09.02)");
    }
    if (setup.race() && setup.level().gates().isEmpty()) {
      problems.add("a race needs at least one gate");
    }
    teamMode(setup, problems);
    if (setup.waves()) {
      for (int i = 1; i < setup.pilots().size(); i++) {
        if (setup.pilots().get(i).team() != setup.pilots().get(0).team()) {
          problems.add(
              "pilots["
                  + i
                  + "]: the players of the waves share one team, the first player's"
                  + " (FX_R09.01.04)");
        }
      }
    }
    List<String> weapons = new ArrayList<>();
    for (WeaponDef weapon : setup.weapons()) {
      weapons.add(weapon.id());
    }
    for (TurretDef turret : setup.level().turrets()) {
      if (!weapons.contains(turret.weapon())) {
        problems.add(
            "turrets["
                + turret.id()
                + "]: fires the weapon '"
                + turret.weapon()
                + "', which the match does not have");
      } else if (setup.weapons().get(weapons.indexOf(turret.weapon())).laysMines()) {
        // A turret fires shots; one of a weapon that lays mines would never go off, and the
        // field would have no effect (FX_R07.04; architecture review W6, N1).
        problems.add(
            "turrets["
                + turret.id()
                + "].weapon: '"
                + turret.weapon()
                + "' lays mines, and a turret fires shots");
      }
    }
    for (int i = 0; i < setup.pilots().size(); i++) {
      ShipDef ship = setup.pilots().get(i).ship();
      for (String weapon : ship.weapons()) {
        if (!weapons.contains(weapon)) {
          problems.add(
              "pilots["
                  + i
                  + "]: the ship class '"
                  + ship.id()
                  + "' carries the weapon '"
                  + weapon
                  + "', which the match does not have");
        }
      }
    }
    if (setup.rules() != null
        && setup.rules().onlyWeapon() != null
        && !weapons.contains(setup.rules().onlyWeapon())) {
      problems.add(
          "rules.onlyWeapon: '"
              + setup.rules().onlyWeapon()
              + "', which the match does not have (docs/adr/0113)");
    }
    List<String> missionProblems = new ArrayList<>();
    List<String> groups = List.of();
    if (!setup.isMission() && setup.mission() != null) {
      problems.add(
          "a mission is given, but the match is of the mode '"
              + setup.mode()
              + "'; it would not be played (FX_R09.01.03)");
    }
    if (setup.isMission()) {
      MissionRules.problems(setup, missionProblems);
      groups = missionProblems.isEmpty() ? Computers.groupsOf(setup.mission()) : List.of();
    }
    problems.addAll(missionProblems);
    problems.addAll(
        problems(
            setup.level(),
            setup.tuning(),
            setup.pilots().size(),
            setup.pilots(),
            setup.weapons(),
            Rules.of(setup.rules(), setup.level()),
            groups));
    if (problems.isEmpty()) {
      computerShips(setup, weapons, groups, problems);
    }
    if (problems.isEmpty()) {
      motherShips(setup, groups, problems);
    }
    if (problems.isEmpty()) {
      crews(setup, problems);
    }
    if (problems.isEmpty() && setup.isMission()) {
      MissionRules.places(setup, problems);
    }
    return problems;
  }

  /**
   * What a match of a team mode needs (docs/adr/0081): a time limit, so that it ends (FX_R09.03);
   * as many players as the mode is for; in Erövra flaggan and Boll two teams, 0 and 1; in two teams
   * enough start points of each team for its ships; in Samlarkamp a base for each team. A limit of
   * points is for a team mode only.
   */
  private static void teamMode(MatchSetup setup, List<String> problems) {
    if (!setup.teamMode()) {
      if (setup.scoreLimit() > 0) {
        problems.add("a limit of points is for the team modes, not '" + setup.mode() + "'");
      }
      return;
    }
    if (setup.rules() == null || !(setup.rules().timeLimit() > 0)) {
      problems.add("a match of the mode '" + setup.mode() + "' needs a time limit (FX_R09.03)");
    }
    int most =
        MatchSetup.COLLECT.equals(setup.mode()) || MatchSetup.HOLD.equals(setup.mode())
            ? MOST_IN_SMALL_MODES
            : LevelChecks.MAX_TEAMS;
    int n = setup.pilots().size();
    if (n < 2 || n > most) {
      problems.add("the mode '" + setup.mode() + "' is for 2 to " + most + " players, not " + n);
    }
    boolean two = true;
    boolean zero = false;
    boolean one = false;
    for (Pilot pilot : setup.pilots()) {
      two &= pilot.team() <= 1;
      zero |= pilot.team() == 0;
      one |= pilot.team() == 1;
    }
    two &= zero && one;
    if ((MatchSetup.FLAG.equals(setup.mode()) || MatchSetup.BALL.equals(setup.mode())) && !two) {
      problems.add("the mode '" + setup.mode() + "' is played by two teams, 0 and 1");
    }
    if (two) {
      int[] ships = new int[2];
      for (Pilot pilot : setup.pilots()) {
        ships[pilot.team()]++;
      }
      // Too few in all is told by the level's own check.
      if (n <= setup.level().spawns().size()
          && !TeamPlay.enoughStarts(setup.level().spawns(), ships)) {
        problems.add(
            "the level has too few start points for "
                + ships[0]
                + " ships of team 0 and "
                + ships[1]
                + " of team 1: each team's own, and those of every team (FX_R07.03.16)");
      }
    }
    if (MatchSetup.COLLECT.equals(setup.mode())) {
      for (int i = 0; i < n; i++) {
        int team = setup.pilots().get(i).team();
        boolean base = false;
        for (BaseDef b : setup.level().bases()) {
          base |= b.team() == team || b.team() == BaseDef.ANY_TEAM;
        }
        if (!base) {
          problems.add(
              "pilots["
                  + i
                  + "]: the level has no base of team "
                  + team
                  + " nor of every team to bring crystals to (FX_R09.01.07)");
        }
      }
    }
  }

  /** The most players of Samlarkamp and Håll zonen (FX_R09.01.07, FX_R09.01.09). */
  private static final int MOST_IN_SMALL_MODES = 8;

  /**
   * What the level's computer ships and waves name (FX_R12.07, FX_R09.01.04): a ship's path, zone
   * and escort must be there and be its behaviour's, and may be empty while none is chosen, when it
   * patrols, or hunts for want of a ship to escort; a ship's group must be sent in by a wave, or by
   * the mission played (FX_R10.04.23), and every group a wave sends must have ships. So every field
   * has an effect (FX_R07.04).
   *
   * @param alsoSent the groups the mission played sends in; empty when it is no mission
   */
  private static void references(LevelDef level, List<String> alsoSent, List<String> problems) {
    List<String> paths = new ArrayList<>();
    for (PathDef path : level.paths()) {
      paths.add(path.id());
    }
    List<String> zones = new ArrayList<>();
    for (ZoneDef zone : level.zones()) {
      zones.add(zone.id());
    }
    List<String> sent = new ArrayList<>();
    for (WaveDef wave : level.waves()) {
      sent.addAll(wave.groups());
    }
    for (EnemyDef enemy : level.enemies()) {
      String where = "enemies[" + enemy.id() + "].";
      String uses = EnemyDef.uses(enemy.behaviour());
      named(enemy.path(), uses.equals("path"), paths, where + "path", problems);
      named(enemy.zone(), uses.equals("zone"), zones, where + "zone", problems);
      List<String> others = new ArrayList<>();
      for (EnemyDef other : level.enemies()) {
        if (!other.id().equals(enemy.id())) {
          others.add(other.id());
        }
      }
      named(enemy.escort(), uses.equals("escort"), others, where + "escort", problems);
      if (!enemy.group().isEmpty()
          && !sent.contains(enemy.group())
          && !alsoSent.contains(enemy.group())) {
        problems.add(where + "group: no wave sends in the group '" + enemy.group() + "'");
      }
    }
    for (PathDef path : level.paths()) {
      // A ship told to fly to a point beyond the field flies into the edge (architecture review
      // W6, N3).
      for (int p = 0; p < path.points().size(); p++) {
        Point point = path.points().get(p);
        if (point.x() < 0
            || point.y() < 0
            || point.x() > level.width()
            || point.y() > level.height()) {
          problems.add("paths[" + path.id() + "].points[" + p + "]: outside the playing field");
        }
      }
    }
    // Each wormhole's mouth leads to another, which leads back to it (docs/adr/0115).
    for (WormholeDef mouth : level.wormholes()) {
      String where = "wormholes[" + mouth.id() + "].pair: ";
      WormholeDef other = null;
      for (WormholeDef candidate : level.wormholes()) {
        if (candidate.id().equals(mouth.pair())) {
          other = candidate;
        }
      }
      if (mouth.pair().equals(mouth.id())) {
        problems.add(where + "a mouth leads to another mouth, not to itself");
      } else if (other == null) {
        problems.add(where + "no mouth named '" + mouth.pair() + "'");
      } else if (!other.pair().equals(mouth.id())) {
        problems.add(where + "'" + mouth.pair() + "' leads to '" + other.pair() + "', not back");
      }
    }
    for (int w = 0; w < level.waves().size(); w++) {
      for (String group : level.waves().get(w).groups()) {
        if (level.enemies().stream().noneMatch(e -> e.group().equals(group))) {
          problems.add("waves[" + w + "].groups: no ship is of the group '" + group + "'");
        }
      }
    }
  }

  /**
   * The players aboard the mother ships (FX_R03.13, docs/adr/0117): each crew names a mother ship
   * of the level, no ship twice; each post a player's slot or none, at least one taken, not the
   * same slot at both; no slot in two crews; and each player aboard on the ship's team.
   */
  private static void crews(MatchSetup setup, List<String> problems) {
    List<Integer> ships = new ArrayList<>();
    List<Integer> aboard = new ArrayList<>();
    for (int k = 0; k < setup.crews().size(); k++) {
      Crew crew = setup.crews().get(k);
      String where = "crews[" + k + "]";
      int m = crew.motherShip();
      if (m < 0 || m >= setup.level().motherShips().size()) {
        problems.add(where + ": the level has no mother ship " + m);
        continue;
      }
      if (ships.contains(m)) {
        problems.add(where + ": the mother ship " + m + " has another crew");
      }
      ships.add(m);
      if (crew.helm() == Crew.NONE && crew.gunner() == Crew.NONE) {
        problems.add(where + ": no one is aboard");
      }
      if (crew.helm() != Crew.NONE && crew.helm() == crew.gunner()) {
        problems.add(where + ": one player at both the helm and the guns");
      }
      // A player at both posts is judged once.
      int[] posts =
          crew.helm() == crew.gunner()
              ? new int[] {crew.helm()}
              : new int[] {crew.helm(), crew.gunner()};
      for (int slot : posts) {
        if (slot == Crew.NONE) {
          continue;
        }
        if (slot < 0 || slot >= setup.pilots().size()) {
          problems.add(where + ": no player's slot " + slot);
          continue;
        }
        if (aboard.contains(slot)) {
          problems.add(where + ": the player " + slot + " is aboard another mother ship");
        }
        aboard.add(slot);
        int team = setup.level().motherShips().get(m).team();
        if (setup.pilots().get(slot).team() != team) {
          problems.add(
              where + ": the player " + slot + " is not on the mother ship's team " + team);
        }
      }
    }
  }

  /**
   * The level's mother ships in a match (FX_R07.03.17, docs/adr/0084): each is of a class of the
   * match with parts, whose turrets fire weapons the match has that fire shots, and whose fighters
   * are of a class of the match of one piece; its path is one of the level's, for the behaviour
   * that follows one; every part starts in the field, clear of the walls, the bodies and the paths
   * of bodies circling a still centre, as an anchored object must, and of where a body whose centre
   * moves can come; no two mother ships overlap where they start; no part's name is another
   * object's; a mission names only parts its class has; and the parts and the fighters' slots fit
   * level A with the rest.
   */
  private static void motherShips(MatchSetup setup, List<String> groups, List<String> problems) {
    LevelDef level = setup.level();
    if (level.motherShips().isEmpty()) {
      return;
    }
    List<String> names = new ArrayList<>();
    List<String> parts = new ArrayList<>();
    // Each part where it starts: the index of its mother ship, x, y and radius.
    List<double[]> placed = new ArrayList<>();
    Walls walls = wallsInPlay(level);
    Bodies bodies = new Bodies(level.bodies());
    bodies.update(0);
    for (MotherShipDef mother : level.motherShips()) {
      String where = "motherShips[" + mother.id() + "]";
      ShipDef ship = null;
      for (ShipDef each : setup.ships()) {
        if (each.id().equals(mother.ship())) {
          ship = each;
        }
      }
      if (ship == null || ship.mother() == null) {
        problems.add(where + ".ship: the match has no mother ship class '" + mother.ship() + "'");
        continue;
      }
      MotherDef kind = ship.mother();
      named(
          mother.path(),
          MotherShipDef.PATH.equals(mother.behaviour()),
          level.paths().stream().map(PathDef::id).toList(),
          where + ".path",
          problems);
      for (PartDef part : kind.parts()) {
        if (PartDef.TURRET.equals(part.kind())) {
          WeaponDef weapon = null;
          for (WeaponDef each : setup.weapons()) {
            if (each.id().equals(part.weapon())) {
              weapon = each;
            }
          }
          if (weapon == null || weapon.laysMines()) {
            problems.add(
                where
                    + ": its turret '"
                    + part.id()
                    + "' fires the weapon '"
                    + part.weapon()
                    + "', which the match does not have, or which lays mines");
          }
        }
        String name = MotherShipDef.partName(mother.id(), part.id());
        parts.add(name);
        double cos = StrictMath.cos(StrictMath.toRadians(mother.headingDegrees()));
        double sin = StrictMath.sin(StrictMath.toRadians(mother.headingDegrees()));
        double px = mother.x() + cos * part.x() - sin * part.y();
        double py = mother.y() + sin * part.x() + cos * part.y();
        placement(
            level, walls, bodies, px, py, part.radius(), true, where + "." + part.id(), problems);
        for (int b = 0; b < bodies.count; b++) {
          // Nothing pushes a mother ship aside: a moon whose centre moves must not come where it
          // starts (flight lab of the W9b gate, R5-N2).
          if (bodies.inSweepOf(b, px, py, part.radius())) {
            problems.add(
                where
                    + "."
                    + part.id()
                    + ": in the sweep of the body '"
                    + bodies.defs[b].id()
                    + "'");
          }
        }
        placed.add(new double[] {names.size(), px, py, part.radius()});
      }
      if (!kind.launchShip().isEmpty()) {
        ShipDef fighter = null;
        for (ShipDef each : setup.ships()) {
          if (each.id().equals(kind.launchShip())) {
            fighter = each;
          }
        }
        if (fighter == null || fighter.mother() != null) {
          problems.add(
              where
                  + ": its fighters are of the class '"
                  + kind.launchShip()
                  + "', which the match does not have as a ship of one piece");
        } else {
          for (String weapon : fighter.weapons()) {
            if (setup.weapons().stream().noneMatch(w -> w.id().equals(weapon))) {
              problems.add(
                  where
                      + ": its fighters carry the weapon '"
                      + weapon
                      + "', which the match does not have");
            }
          }
        }
      }
      names.add(mother.id());
    }
    overlaps(placed, names, problems);
    if (!problems.isEmpty()) {
      return;
    }
    for (String part : parts) {
      if (objectNames(level).contains(part)) {
        problems.add("motherShips: the part '" + part + "' has the name of another object");
      }
    }
    if (setup.isMission()) {
      for (String name : missionNames(setup.mission())) {
        for (String mother : names) {
          String prefix = MotherShipDef.partName(mother, "");
          if (name.startsWith(prefix)
              && !parts.contains(name)
              && !objectNames(level).contains(name)) {
            problems.add(
                "the mission names '"
                    + name
                    + "', which is no part of the mother ship '"
                    + mother
                    + "'");
          }
        }
      }
    }
    int slots = Computers.slots(level, setup.waves(), groups, setup.ships());
    int loose =
        level.freeBodies().size()
            + level.containers().size()
            + level.mines().size()
            + level.turrets().size()
            + level.cargo().size()
            + parts.size();
    if (loose + setup.pilots().size() + slots > SimConstants.MAX_LEVEL_A) {
      problems.add(
          "the level's mother ships have "
              + parts.size()
              + " parts; with the other loose objects, the players' ships and "
              + slots
              + " slots of computer ships that is more than the "
              + SimConstants.MAX_LEVEL_A
              + " a world holds (FX_R05.01.01)");
    }
  }

  /** The names of every object of a level that a mission may name. */
  private static List<String> objectNames(LevelDef level) {
    List<String> names = new ArrayList<>();
    level.walls().forEach(o -> names.add(o.id()));
    level.bodies().forEach(o -> names.add(o.id()));
    level.freeBodies().forEach(o -> names.add(o.id()));
    level.gravityPoints().forEach(o -> names.add(o.id()));
    level.pads().forEach(o -> names.add(o.id()));
    level.zones().forEach(o -> names.add(o.id()));
    level.gates().forEach(o -> names.add(o.id()));
    level.turrets().forEach(o -> names.add(o.id()));
    level.pickups().forEach(o -> names.add(o.id()));
    level.containers().forEach(o -> names.add(o.id()));
    level.mines().forEach(o -> names.add(o.id()));
    level.enemies().forEach(o -> names.add(o.id()));
    level.paths().forEach(o -> names.add(o.id()));
    level.doors().forEach(o -> names.add(o.id()));
    level.cargo().forEach(o -> names.add(o.id()));
    level.motherShips().forEach(o -> names.add(o.id()));
    return names;
  }

  /** Every object's name a mission's goals, triggers, conditions and actions hold. */
  private static List<String> missionNames(MissionDef mission) {
    List<String> names = new ArrayList<>();
    for (MissionDef.Goal goal : mission.goals()) {
      names.addAll(goal.objects());
    }
    for (MissionDef.Event event : mission.events()) {
      names.add(event.when().object());
      for (MissionDef.Condition condition : event.conditions()) {
        names.add(condition.object());
      }
      for (MissionDef.Action action : event.actions()) {
        names.add(action.object());
      }
    }
    return names;
  }

  /**
   * A field that names another entry: when not empty, it must name one of the given, and only for
   * the behaviour that uses it.
   */
  private static void named(
      String name, boolean used, List<String> among, String where, List<String> problems) {
    if (name.isEmpty()) {
      return;
    }
    if (!used) {
      problems.add(where + ": only for the behaviour that uses it; empty");
    } else if (!among.contains(name)) {
      problems.add(where + ": there is none named '" + name + "'");
    }
  }

  /**
   * The level's computer ships in a match (FX_R12.06): each flies a class the match has, whose
   * weapons it has; each starts or comes in where a ship may start, of its class's size and with
   * its engine; and the ships and the loose objects fit level A together.
   */
  private static void computerShips(
      MatchSetup setup, List<String> weapons, List<String> groups, List<String> problems) {
    LevelDef level = setup.level();
    int slots = Computers.slots(level, setup.waves(), groups);
    int loose =
        level.freeBodies().size()
            + level.containers().size()
            + level.mines().size()
            + level.turrets().size()
            + level.cargo().size();
    if (slots > 0 && loose + setup.pilots().size() + slots > SimConstants.MAX_LEVEL_A) {
      problems.add(
          "the level has "
              + slots
              + " slots of computer ships; with the players' ships and "
              + loose
              + " loose objects that is more than the "
              + SimConstants.MAX_LEVEL_A
              + " a world holds (FX_R05.01.01)");
    }
    Tuning tuning = new Tuning(setup.tuning());
    Walls walls = wallsInPlay(level);
    Bodies bodies = new Bodies(level.bodies());
    bodies.update(0);
    Gravity pullAt =
        new Gravity(
            bodies,
            new GravityPoints(level.gravityPoints()),
            new Zones(level.zones()),
            Rules.of(setup.rules(), level));
    double[] gravity = new double[2];
    // The largest ship that may stand on a computer ship's place when it comes in: a player's, or
    // another computer ship's.
    double largest = 0;
    for (Pilot pilot : setup.pilots()) {
      largest = StrictMath.max(largest, pilot.ship().radius());
    }
    for (EnemyDef enemy : level.enemies()) {
      ShipDef ship = Computers.classOf(enemy, setup.ships());
      if (ship != null) {
        largest = StrictMath.max(largest, ship.radius());
      }
    }
    for (EnemyDef enemy : level.enemies()) {
      String where = "enemies[" + enemy.id() + "]";
      ShipDef ship = Computers.classOf(enemy, setup.ships());
      if (ship == null) {
        problems.add(
            where + ".ship: the match has no ship class '" + enemy.ship() + "' (FX_R12.06)");
        continue;
      }
      for (String weapon : ship.weapons()) {
        if (!weapons.contains(weapon)) {
          problems.add(
              where
                  + ": the ship class '"
                  + ship.id()
                  + "' carries the weapon '"
                  + weapon
                  + "', which the match does not have");
        }
      }
      int before = problems.size();
      placement(level, walls, bodies, enemy.x(), enemy.y(), ship.radius(), true, where, problems);
      if (problems.size() == before) {
        // A ship already there is pushed aside, its radius and the incoming one's away, and must
        // have room there too, as at a race's gate (flight lab W6, H1).
        placement(
            level,
            walls,
            bodies,
            enemy.x(),
            enemy.y(),
            ship.radius() + 2 * largest + Respawns.GAP,
            false,
            where + " (room for a ship pushed aside)",
            problems);
      }
      pullAt.at(enemy.x(), enemy.y(), gravity);
      double pull =
          StrictMath.sqrt(gravity[0] * gravity[0] + gravity[1] * gravity[1])
              * tuning.gravityShipFactor;
      double engine = ship.engineForce() / laden(new Pilot(ship, 0, 1), setup.weapons());
      if (pull > engine) {
        problems.add(
            where
                + ": gravity here is "
                + StrictMath.round(pull)
                + " e/s², stronger than the engine of the class '"
                + ship.id()
                + "' ("
                + StrictMath.round(engine)
                + " e/s²)");
      }
    }
  }

  /** How many squares a wall that wears may cover in all, over the level's walls. */
  static final long MAX_WEAR_SQUARES = 16_384;

  /** The squares of {@link Walls#WEAR_CELL} that a wall's box covers. */
  private static long wearSquares(WallDef wall) {
    double minX = Double.POSITIVE_INFINITY;
    double minY = Double.POSITIVE_INFINITY;
    double maxX = Double.NEGATIVE_INFINITY;
    double maxY = Double.NEGATIVE_INFINITY;
    for (Point p : wall.points()) {
      minX = StrictMath.min(minX, p.x());
      minY = StrictMath.min(minY, p.y());
      maxX = StrictMath.max(maxX, p.x());
      maxY = StrictMath.max(maxY, p.y());
    }
    long columns =
        (long) StrictMath.floor(maxX / Walls.WEAR_CELL)
            - (long) StrictMath.floor(minX / Walls.WEAR_CELL)
            + 1;
    long rows =
        (long) StrictMath.floor(maxY / Walls.WEAR_CELL)
            - (long) StrictMath.floor(minY / Walls.WEAR_CELL)
            + 1;
    return columns * rows;
  }

  private static List<String> problems(
      LevelDef level,
      TuningSet tuningSet,
      int players,
      List<Pilot> pilots,
      List<WeaponDef> weapons,
      Rules rules,
      List<String> groups) {
    List<String> problems = missingTuning(tuningSet);
    if (!problems.isEmpty()) {
      return problems;
    }
    for (String name : Tuning.NAMES) {
      String problem = Tuning.problem(name, tuningSet.value(name));
      if (problem != null) {
        problems.add(problem);
      }
    }
    if (!problems.isEmpty()) {
      // Nothing more can be judged with values the simulation has no meaning for.
      return problems;
    }
    try {
      LevelChecks.structure(level, "the level");
    } catch (FormatException e) {
      // A malformed level cannot be built: its field may not fit in memory, or a body's reach be
      // negative. The format's own words say what is wrong.
      return failed(e, problems);
    }
    references(level, groups, problems);
    Tuning tuning = new Tuning(tuningSet);
    Walls walls = wallsInPlay(level);
    Bodies bodies = new Bodies(level.bodies());
    bodies.update(0);
    if (players < 1) {
      problems.add("at least one player slot is needed");
    }
    int loose =
        level.freeBodies().size()
            + level.containers().size()
            + level.mines().size()
            + level.turrets().size()
            + level.cargo().size()
            + level.flags().size()
            + level.balls().size()
            + level.crystals().size();
    if (loose + players > SimConstants.MAX_LEVEL_A) {
      problems.add(
          "the level has "
              + loose
              + " loose objects, containers, mines, turrets, cargo, flags, balls and crystals; with "
              + players
              + " ships that is more than the "
              + SimConstants.MAX_LEVEL_A
              + " a world holds (FX_R05.01.01)");
    }
    if (players > level.spawns().size()) {
      problems.add(
          "the level has "
              + level.spawns().size()
              + " start points but "
              + players
              + " are needed");
    }
    // A ship may come back at any start point, so every one must fit the largest ship and let the
    // weakest engine lift off.
    double radius = tuning.shipRadius;
    double engine = tuning.shipThrustAccel;
    if (!pilots.isEmpty()) {
      radius = 0;
      engine = Double.MAX_VALUE;
      for (Pilot pilot : pilots) {
        ShipDef ship = pilot.ship();
        radius = StrictMath.max(radius, ship.radius());
        // As laden as the pilot starts: the equipment and the rounds weigh (FX_R03.06).
        engine = StrictMath.min(engine, ship.engineForce() / laden(pilot, weapons));
      }
    }
    Gravity pullAt =
        new Gravity(
            bodies, new GravityPoints(level.gravityPoints()), new Zones(level.zones()), rules);
    double[] gravity = new double[2];
    for (int i = 0; i < level.spawns().size(); i++) {
      SpawnDef spawn = level.spawns().get(i);
      String where = "spawns[" + i + "]";
      placement(level, walls, bodies, spawn.x(), spawn.y(), radius, true, where, problems);
      liftOff(pullAt, spawn.x(), spawn.y(), engine, tuning, gravity, where, problems);
    }
    if (level.modes().contains(MatchSetup.RACE)) {
      // A racer that runs dry or is lost comes back at its last gate's centre (FX_R09.05).
      for (GateDef gate : level.gates()) {
        String where = "gates[" + gate.id() + "] (where a racer comes back)";
        // A racer already there is pushed two radii aside, and must have room there too; and the
        // one who comes back must be able to leave (flight lab W5, round 2, D2 and D3).
        placement(
            level,
            walls,
            bodies,
            gate.x(),
            gate.y(),
            3 * radius + Respawns.GAP,
            false,
            where,
            problems);
        liftOff(pullAt, gate.x(), gate.y(), engine, tuning, gravity, where, problems);
      }
    }
    if (LevelDef.EDGE_WRAP.equals(level.edge())) {
      seams(level, walls, radius, "a ship", problems);
      List<Double> radii = new ArrayList<>();
      for (FreeBodyDef free : level.freeBodies()) {
        if (!radii.contains(free.radius())) {
          radii.add(free.radius());
          seams(level, walls, free.radius(), "freeBodies[" + free.id() + "]", problems);
        }
      }
    }
    for (DoorDef door : level.doors()) {
      if (!inField(level, door.x(), door.y()) || !inField(level, door.toX(), door.toY())) {
        problems.add("doors[" + door.id() + "]: outside the playing field");
      }
    }
    // A wall that wears is cut into squares, each of whose pieces is followed through play: their
    // number is bounded, as the loose objects' is (FX_R07.07, docs/adr/0116).
    long squares = 0;
    for (WallDef wall : level.walls()) {
      if (wall.material().wears()) {
        squares += wearSquares(wall);
      }
    }
    if (squares > MAX_WEAR_SQUARES) {
      problems.add(
          "the walls that wear cover "
              + squares
              + " squares of "
              + (long) Walls.WEAR_CELL
              + " e; at most "
              + MAX_WEAR_SQUARES
              + " are followed: make them smaller or give fewer of them a toughness");
    }
    // What goes through a wormhole comes out at its pair's rim: a ship must have room round each
    // mouth, clear of walls and of any body's path (FX_R07.03.15, docs/adr/0115).
    // In a wrapping field an object is judged before it wraps: what comes over the seam in a step
    // must not land inside a mouth, where it would never pass (flight-lab review of part D, round
    // 2, R2-B1). The longest step is a shot's at the hard cap plus its muzzle speed.
    double muzzle = 0;
    for (WeaponDef weapon : weapons) {
      muzzle = StrictMath.max(muzzle, weapon.muzzleSpeed());
    }
    double seam =
        LevelDef.EDGE_WRAP.equals(level.edge())
            ? (tuning.hardSpeedCap + muzzle) * SimConstants.TICK_SECONDS
            : 0;
    for (WormholeDef mouth : level.wormholes()) {
      double room = mouth.radius() + radius + seam;
      if (mouth.x() - room < 0
          || mouth.y() - room < 0
          || mouth.x() + room > level.width()
          || mouth.y() + room > level.height()) {
        // What comes out at its rim would be over the edge, or across a wrapping field's seam.
        problems.add("wormholes[" + mouth.id() + "]: reaches over the field's edge");
      }
      placement(
          level,
          walls,
          bodies,
          mouth.x(),
          mouth.y(),
          mouth.radius() + radius,
          true,
          "wormholes[" + mouth.id() + "]",
          problems);
    }
    for (FreeBodyDef free : level.freeBodies()) {
      if (free.anchored() && (free.velocityX() != 0 || free.velocityY() != 0)) {
        // Nothing moves it: a velocity it starts with would never have an effect (FX_R07.04).
        problems.add(
            "freeBodies["
                + free.id()
                + "].anchored: an anchored object starts at rest; its velocity must be 0");
      }
      placement(
          level,
          walls,
          bodies,
          free.x(),
          free.y(),
          free.radius(),
          free.anchored(),
          "freeBodies[" + free.id() + "]",
          problems);
    }
    // The team modes' objects (FX_R07.03.13): a flag and a crystal stand anchored at home, the ball
    // lies there; nothing in a wall or a body, a flag and a crystal nowhere a body passes.
    for (FlagDef flag : level.flags()) {
      placement(
          level,
          walls,
          bodies,
          flag.x(),
          flag.y(),
          flag.radius(),
          true,
          "flags[" + flag.id() + "]",
          problems);
    }
    for (CrystalDef crystal : level.crystals()) {
      placement(
          level,
          walls,
          bodies,
          crystal.x(),
          crystal.y(),
          crystal.radius(),
          true,
          "crystals[" + crystal.id() + "]",
          problems);
    }
    for (BallDef ball : level.balls()) {
      placement(
          level,
          walls,
          bodies,
          ball.x(),
          ball.y(),
          ball.radius(),
          false,
          "balls[" + ball.id() + "]",
          problems);
    }
    for (BaseDef base : level.bases()) {
      if (!inField(level, base.x(), base.y())) {
        problems.add("bases[" + base.id() + "]: outside the playing field");
      }
    }
    for (HoldZoneDef zone : level.holdZones()) {
      if (zone.body().isEmpty() && !inField(level, zone.x(), zone.y())) {
        problems.add("holdZones[" + zone.id() + "]: outside the playing field");
      }
    }
    for (CargoDef cargo : level.cargo()) {
      placement(
          level,
          walls,
          bodies,
          cargo.x(),
          cargo.y(),
          cargo.radius(),
          false,
          "cargo[" + cargo.id() + "]",
          problems);
    }
    for (ContainerDef container : level.containers()) {
      placement(
          level,
          walls,
          bodies,
          container.x(),
          container.y(),
          container.radius(),
          container.anchored(),
          "containers[" + container.id() + "]",
          problems);
    }
    for (TurretDef turret : level.turrets()) {
      placement(
          level,
          walls,
          bodies,
          turret.x(),
          turret.y(),
          tuning.turretRadius,
          true,
          "turrets[" + turret.id() + "]",
          problems);
    }
    for (PickupDef pickup : level.pickups()) {
      // A pickup has no circle of its own to collide with: its middle must be where a ship can go.
      placement(
          level,
          walls,
          bodies,
          pickup.x(),
          pickup.y(),
          0,
          false,
          "pickups[" + pickup.id() + "]",
          problems);
    }
    for (MineDef mine : level.mines()) {
      placement(
          level,
          walls,
          bodies,
          mine.x(),
          mine.y(),
          tuning.mineRadius,
          mine.anchored(),
          "mines[" + mine.id() + "]",
          problems);
      if (mine.trigger() < tuning.mineRadius + radius) {
        // A ship would bounce off the mine before it came near enough to set it off.
        problems.add(
            "mines["
                + mine.id()
                + "].trigger: shorter than a ship's reach to touch it, "
                + StrictMath.round(tuning.mineRadius + radius)
                + " e");
      }
    }
    return problems;
  }

  /**
   * Where the edge wraps, what leaves the field on one side comes in on the other at the same place
   * along the edge. It must not come in inside a wall, which it could not leave (FX_R04.19): each
   * place along a seam must be as open on one side as on the other, for an object of the radius.
   * Places are tried at half the radius apart, and the first of each side is named.
   */
  private static void seams(
      LevelDef level, Walls walls, double radius, String what, List<String> problems) {
    double step = StrictMath.max(radius / 2, 1);
    double w = level.width();
    double h = level.height();
    seam(
        walls,
        radius,
        step,
        w,
        (t, d) -> new double[] {t, h - d},
        (t, d) -> new double[] {t, d},
        what + ": what leaves through the top at x = %d comes in inside a wall at the bottom",
        what + ": what leaves through the bottom at x = %d comes in inside a wall at the top",
        problems);
    seam(
        walls,
        radius,
        step,
        h,
        (t, d) -> new double[] {w - d, t},
        (t, d) -> new double[] {d, t},
        what + ": what leaves through the right at y = %d comes in inside a wall at the left",
        what + ": what leaves through the left at y = %d comes in inside a wall at the right",
        problems);
  }

  /** One seam: the side a place is on, and the side it comes in on across the seam. */
  private static void seam(
      Walls walls,
      double radius,
      double step,
      double length,
      java.util.function.BiFunction<Double, Double, double[]> high,
      java.util.function.BiFunction<Double, Double, double[]> low,
      String outHigh,
      String outLow,
      List<String> problems) {
    Probe highSide = new Probe(walls, radius);
    Probe lowSide = new Probe(walls, radius);
    boolean highNamed = false;
    boolean lowNamed = false;
    for (double t = 0; t <= length && !(highNamed && lowNamed); t += step) {
      boolean highOpen = highSide.open(high.apply(t, radius));
      boolean lowOpen = lowSide.open(low.apply(t, radius));
      if (highOpen && !lowOpen && !highNamed) {
        problems.add(String.format(java.util.Locale.ROOT, outHigh, StrictMath.round(t)));
        highNamed = true;
      } else if (lowOpen && !highOpen && !lowNamed) {
        problems.add(String.format(java.util.Locale.ROOT, outLow, StrictMath.round(t)));
        lowNamed = true;
      }
    }
  }

  /**
   * Whether an object of a radius can be at the places along one side of a seam, tried in order.
   * The grid tells whether an edge is near. Whether the place is inside a wall is asked of every
   * wall only at the first place, and after a step that a wall edge crosses: with no edge across
   * the step, two places are both inside or both outside (architecture review W5, rounds 2 and 3,
   * D4). This holds however far apart the places are, so a small object costs no more than a large
   * one.
   */
  private static final class Probe {
    private final Walls walls;
    private final double radius;
    private final int[] near;
    private boolean known;
    private boolean inside;
    private double lastX;
    private double lastY;

    Probe(Walls walls, double radius) {
      this.walls = walls;
      this.radius = radius;
      this.near = new int[walls.edgeCount];
    }

    boolean open(double[] place) {
      double x = place[0];
      double y = place[1];
      if (!known || walls.edgeCrosses(lastX, lastY, x, y, near)) {
        inside = walls.contains(x, y);
        known = true;
      }
      lastX = x;
      lastY = y;
      return !inside && !walls.edgeWithin(x, y, radius, near);
    }
  }

  /** The mass a pilot's ship starts with: hull, a full tank, its equipment and its rounds. */
  static double laden(Pilot pilot, List<WeaponDef> weapons) {
    ShipDef ship = pilot.ship();
    double mass = ship.totalMass(ship.fuel());
    if (pilot.ability() != Ability.NONE) {
      mass += ship.equipment().get(pilot.ability().item());
    }
    for (int w = 0; w < pilot.rounds().size(); w++) {
      mass += pilot.rounds().get(w) * Ships.shotMass(weapons, ship.weapons().get(w));
    }
    return mass;
  }

  /** A place where gravity is stronger than the weakest engine is a problem (FX_R07.09). */
  static void liftOff(
      Gravity pullAt,
      double x,
      double y,
      double engine,
      Tuning tuning,
      double[] gravity,
      String where,
      List<String> problems) {
    pullAt.at(x, y, gravity);
    double pull =
        StrictMath.sqrt(gravity[0] * gravity[0] + gravity[1] * gravity[1])
            * tuning.gravityShipFactor;
    if (pull > engine) {
      problems.add(
          where
              + ": gravity here is "
              + StrictMath.round(pull)
              + " e/s² with the tuning value gravity.shipFactor at "
              + tuning.gravityShipFactor
              + ", stronger than the ship's engine ("
              + StrictMath.round(engine)
              + " e/s²)");
    }
  }

  /** Hands the format's refusal on to the caller as the one problem that can be judged. */
  private static List<String> failed(FormatException e, List<String> problems) {
    problems.add(e.getMessage());
    return problems;
  }

  static void placement(
      LevelDef level,
      Walls walls,
      Bodies bodies,
      double x,
      double y,
      double radius,
      boolean fixed,
      String where,
      List<String> problems) {
    if (x < 0 || y < 0 || x > level.width() || y > level.height()) {
      // Outside a field whose edge is a wall is inside the wall round it too; one problem says it.
      problems.add(where + ": outside the playing field");
    } else if (walls.contains(x, y) || walls.distanceToNearestEdge(x, y) < radius) {
      problems.add(where + ": inside or touching a wall");
    }
    for (int b = 0; b < bodies.count; b++) {
      BodyDef body = bodies.defs[b];
      double reach = body.radius() + radius;
      if (body.orbit() == null) {
        if (distance(x, y, body.x(), body.y()) < reach) {
          problems.add(where + ": inside the body '" + body.id() + "'");
        }
      } else if (fixed && bodies.circlesStillCentre(b)) {
        // A ship must not start where a body will run it over, nor stand there anchored, as a
        // turret or an anchored mine does: nothing pushes it aside. A loose object may lie in a
        // body's path, as long as it does not start inside the body.
        if (bodies.inPathOf(b, x, y, radius)) {
          problems.add(where + ": in the path of the body '" + body.id() + "'");
        }
      } else if (distance(x, y, bodies.x[b], bodies.y[b]) < reach) {
        // Checked where the body is at the start.
        problems.add(where + ": inside the body '" + body.id() + "'");
      }
    }
  }

  /**
   * Names each pair of mother ships whose parts overlap where they start: neither could move
   * (levels review of the W9b gate, R4-N4). The parts of one ship may overlap each other.
   */
  private static void overlaps(List<double[]> placed, List<String> names, List<String> problems) {
    for (int i = 0; i < placed.size(); i++) {
      for (int j = i + 1; j < placed.size(); j++) {
        double[] a = placed.get(i);
        double[] b = placed.get(j);
        int first = (int) a[0];
        int second = (int) b[0];
        String pair = "motherShips[" + names.get(second) + "]";
        if (first != second
            && distance(a[1], a[2], b[1], b[2]) < a[3] + b[3]
            && problems.stream().noneMatch(p -> p.startsWith(pair + ": overlaps"))) {
          problems.add(pair + ": overlaps the mother ship '" + names.get(first) + "'");
        }
      }
    }
  }

  private static boolean inField(LevelDef level, double x, double y) {
    return x >= 0 && y >= 0 && x <= level.width() && y <= level.height();
  }

  /**
   * The walls a ship meets in play, as the world builds them ({@link Edges#inPlay}), every door
   * among them closed: nothing may start where a door can come. A place, a start point or the room
   * round them is judged against all of them (FX_R04.19; flight lab W6, round 2, B4), here and for
   * a mission's places ({@link MissionRules}).
   */
  static Walls wallsInPlay(LevelDef level) {
    return new Walls(Edges.inPlay(level), level.width(), level.height());
  }

  /**
   * Names each value the simulation uses that a tuning set lacks or holds no number for. Nothing
   * else can be judged without them, so they are reported alone, and the check does not throw
   * (architecture review W6, round 3, N7).
   */
  private static List<String> missingTuning(TuningSet tuningSet) {
    List<String> missing = new ArrayList<>();
    for (String name : Tuning.NAMES) {
      if (tuningSet == null || tuningSet.values().get(name) == null) {
        missing.add("tuning: missing value '" + name + "'");
      }
    }
    return missing;
  }

  private static double distance(double ax, double ay, double bx, double by) {
    double dx = ax - bx;
    double dy = ay - by;
    return StrictMath.sqrt(dx * dx + dy * dy);
  }
}
