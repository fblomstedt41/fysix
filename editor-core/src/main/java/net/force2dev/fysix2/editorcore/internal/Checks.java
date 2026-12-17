package net.force2dev.fysix2.editorcore.internal;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.PlayData;
import net.force2dev.fysix2.editorcore.api.Problem;
import net.force2dev.fysix2.editorcore.api.Problem.Severity;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.LevelChecks;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionChecks;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.Simulations;

/** The editor's check of a level (FX_R11.12, FX_R11.27). */
public final class Checks {

  /** The source the format's check is told; its messages begin with it and a colon. */
  private static final String SOURCE = "level";

  /** Where a message of the format or the simulation says the problem is. */
  private static final Pattern WHERE = Pattern.compile("^(\\w+)\\[([^\\]]*)\\]");

  private Checks() {}

  /**
   * Lists a level's problems.
   *
   * @param level the level
   * @param play what it is played with
   * @return errors first, then warnings
   */
  public static List<Problem> problems(LevelDef level, PlayData play) {
    return problems(level, play, true);
  }

  /**
   * Lists a level's problems.
   *
   * @param alone whether no match of a mission judges the level's start point: then a level made
   *     for missions only is judged with one ship at its first start point
   */
  private static List<Problem> problems(LevelDef level, PlayData play, boolean alone) {
    List<Problem> errors = new ArrayList<>();
    List<String> messages = new ArrayList<>();
    boolean numbers = numbers(level, "", messages);
    modes(level, messages);
    boolean bodiesWhole = references(level, messages);
    zones(level, messages);
    boolean readable = numbers && bodiesWhole && readable(level, messages);
    if (readable) {
      matches(level, play, alone, messages);
    }
    for (String message : messages) {
      errors.add(problem(level, Severity.ERROR, message));
    }
    List<String> warnings = new ArrayList<>();
    paths(level, warnings);
    for (String message : warnings) {
      errors.add(problem(level, Severity.WARNING, message));
    }
    return errors;
  }

  /** The source the mission's checks are told: its messages begin with it and a colon. */
  private static final String MISSION = "mission";

  /**
   * Lists a level's problems with those of the mission it is edited with (FX_R10.12, FX_R11.12):
   * the format's check of the mission by itself, of which only the first is found; each name it
   * holds that the level lacks, or has of another kind; and the simulation's check of the mission
   * played on the level, as the game makes it, under each rule set. Every problem of the mission is
   * an error, since the mission cannot be played with it, and begins with {@code "mission: "}.
   *
   * <p>The mission's match judges the level's start point too, with the ship the mission starts the
   * player in. A mission that is not whole yet, names what the level lacks, or starts the player in
   * a ship the game has none of, has no match to judge: the start point of a level made for
   * missions only is then judged as without a mission, so that a start point in a wall is listed
   * while the mission is being built (FX_R11.12).
   *
   * @param level the level
   * @param mission the mission, or null for none
   * @param play what it is played with
   * @return errors first, then warnings
   */
  public static List<Problem> problems(LevelDef level, MissionDef mission, PlayData play) {
    if (mission == null) {
      return problems(level, play);
    }
    List<String> messages = new ArrayList<>();
    // A level the format refuses is told among the level's own problems.
    boolean whole = readable(level, new ArrayList<>());
    try {
      MissionChecks.structure(mission, MISSION);
    } catch (FormatException e) {
      failed(e, "", messages);
      whole = false;
    }
    if (whole) {
      for (String problem : MissionChecks.references(mission, level)) {
        messages.add(MISSION + ": " + problem);
      }
      whole = messages.isEmpty();
    }
    if (whole) {
      whole = missionMatches(level, mission, play, messages);
    }
    List<Problem> found = problems(level, play, !whole);
    List<Problem> all = new ArrayList<>();
    for (String message : messages) {
      all.add(problem(level, Severity.ERROR, message));
    }
    for (Problem problem : found) {
      if (problem.severity() == Severity.ERROR) {
        all.add(problem);
      }
    }
    for (Problem problem : found) {
      if (problem.severity() == Severity.WARNING) {
        all.add(problem);
      }
    }
    return all;
  }

  /**
   * The simulation's check of the mission played on the level under each rule set, with the player
   * in what the mission starts it with: a checkpoint in a wall, a start point in a body, a ship
   * class the game does not have.
   *
   * @return whether the mission's match was made: false when the player cannot be seated in the
   *     ship the mission names, so that no match judges the level's start point (round 2's note 8)
   */
  private static boolean missionMatches(
      LevelDef level, MissionDef mission, PlayData play, List<String> out) {
    Pilot pilot;
    try {
      pilot = Pilot.forMission(mission, play.fighter(), 0);
    } catch (IllegalArgumentException e) {
      failed(e, MISSION + ": start: ", out);
      return false;
    }
    for (RuleSet rules : play.ruleSets()) {
      MatchSetup setup =
          MatchSetup.mission(
              level,
              play.tuning(),
              rules,
              play.weapons(),
              pilot,
              0L,
              play.ships(),
              mission,
              MissionDef.MEDIUM);
      // The simulation's messages about the mission begin with "mission:"; the others name the
      // level's object, as a start point in a body.
      for (String problem : Simulations.check(setup)) {
        if (!out.contains(problem)) {
          out.add(problem);
        }
      }
    }
    return true;
  }

  /**
   * The format's check of what would make the file unreadable. It stops at the first problem.
   *
   * @return whether the format accepts the level
   */
  private static boolean readable(LevelDef level, List<String> out) {
    try {
      LevelChecks.structure(level, SOURCE);
      return true;
    } catch (FormatException e) {
      failed(e, out);
      return false;
    }
  }

  /**
   * Passes an error of the mission on to the list the editor shows the builder (FX_R18.10), after
   * words that say where it is.
   */
  private static void failed(RuntimeException e, String before, List<String> out) {
    String message = before + e.getMessage();
    if (!out.contains(message)) {
      out.add(message);
    }
  }

  /**
   * Passes the format's error on to the list the editor shows the builder (FX_R18.10), unless the
   * editor's own checks already say the same.
   */
  private static void failed(FormatException e, List<String> out) {
    String message = e.getMessage().substring(SOURCE.length() + 2);
    if (!out.contains(message)) {
      out.add(message);
    }
  }

  /**
   * The simulation's own check of every match the level can be played in, as the game makes it: as
   * many Fighters as the game seats, under each rule set, in each mode the level names (FX_R07.09);
   * a level with too few start points for them is told so here. A problem found under some rule
   * sets only says which.
   *
   * <p>A mission's match is made with its mission, which the level alone does not have. A level
   * made for missions only would so have its start point judged by nothing: unless a mission's
   * match judges it, it is judged with one ship at its first start point, as the simulation checks
   * a level by itself ({@code Simulations.check(level, tuning, 1)}), with the engine of the tuning
   * values, since the mission that names the level decides the ship (FX_R11.12).
   */
  private static void matches(LevelDef level, PlayData play, boolean alone, List<String> out) {
    Map<String, List<String>> found = new LinkedHashMap<>();
    boolean judged = false;
    for (RuleSet rules : play.ruleSets()) {
      for (String mode : level.modes()) {
        boolean team = LevelDef.TEAM_MODES.contains(mode);
        if (!MatchSetup.DUEL.equals(mode)
            && !MatchSetup.RACE.equals(mode)
            && !MatchSetup.WAVES.equals(mode)
            && !team) {
          continue;
        }
        judged = true;
        // Each with the heaviest load a player may choose: full magazines and the heaviest
        // equipment, the weakest the engine can be at a start point (FX_R07.09, FX_R03.06). In
        // the mode Waves the players fly together, on one team (FX_R09.01.04); in a team mode
        // they fly in two teams, as the seats take turns (docs/adr/0081).
        List<Pilot> pilots = new ArrayList<>();
        for (int seat = 0; seat < play.players(); seat++) {
          int side = MatchSetup.WAVES.equals(mode) ? 0 : team ? seat % 2 : seat;
          pilots.add(new Pilot(play.fighter(), side, rules.lives(), heaviest(play.fighter())));
        }
        MatchSetup setup =
            new MatchSetup(
                level,
                play.tuning(),
                team ? timed(rules) : rules,
                play.weapons(),
                pilots,
                0L,
                mode,
                play.ships());
        for (String problem : Simulations.check(setup)) {
          List<String> sets = found.computeIfAbsent(problem, p -> new ArrayList<>());
          if (!sets.contains(rules.name())) {
            sets.add(rules.name());
          }
        }
      }
    }
    if (alone && !judged && level.modes().contains(LevelDef.MODE_MISSION)) {
      for (String problem : Simulations.check(level, play.tuning(), 1)) {
        if (!out.contains(problem)) {
          out.add(problem);
        }
      }
    }
    for (Map.Entry<String, List<String>> problem : found.entrySet()) {
      boolean everywhere = problem.getValue().size() == play.ruleSets().size();
      String message =
          everywhere
              ? problem.getKey()
              : problem.getKey() + " (under " + String.join(", ", problem.getValue()) + ")";
      if (!out.contains(message)) {
        out.add(message);
      }
    }
  }

  /**
   * Every number of the level must be a number: the format's check lets through an infinity or a
   * NaN, which the simulation cannot use.
   *
   * @return whether every number is finite
   */
  private static boolean numbers(Object value, String where, List<String> out) {
    boolean finite = true;
    if (value instanceof Double number) {
      if (!Double.isFinite(number)) {
        out.add(where + ": must be a number, not " + number);
        return false;
      }
    } else if (value instanceof Record record) {
      for (var component : record.getClass().getRecordComponents()) {
        Object inner = RecordFields.get(record, component.getName());
        String path = where.isEmpty() ? component.getName() : where + "." + component.getName();
        finite &= numbers(inner, path, out);
      }
    } else if (value instanceof List<?> list) {
      for (int i = 0; i < list.size(); i++) {
        Object item = list.get(i);
        String name = item instanceof Record record ? Levels.name(record) : null;
        finite &= numbers(item, where + "[" + (name != null ? name : String.valueOf(i)) + "]", out);
      }
    }
    return finite;
  }

  /**
   * A rule set as the game plays a team mode with it: with a time limit, which the setup always
   * gives such a match (FX_R09.03). How long does not change what the check finds.
   */
  private static RuleSet timed(RuleSet rules) {
    if (rules.timeLimit() > 0) {
      return rules;
    }
    return new RuleSet(
        rules.formatVersion(),
        rules.id(),
        rules.name(),
        rules.standardFor(),
        rules.lives(),
        ANY_TIME,
        rules.weapons(),
        rules.damageFactor(),
        rules.gravityFactor(),
        rules.fuel(),
        rules.deadlyWalls(),
        rules.slingBonus(),
        rules.softCap(),
        rules.predictedPath(),
        rules.autoZoom(),
        rules.gameSpeed(),
        rules.selfHit(),
        rules.friendlyFire(),
        rules.onlyWeapon(),
        rules.oneHit());
  }

  /** A time limit for the check's match of a team mode, in seconds: any will do. */
  private static final double ANY_TIME = 1;

  /** The ability whose equipment weighs the most of what the class can carry; none if nothing. */
  private static Ability heaviest(ShipDef ship) {
    Ability heaviest = Ability.NONE;
    double most = 0;
    for (Ability ability : Ability.values()) {
      if (ability != Ability.NONE && ship.equipment().containsKey(ability.item())) {
        double mass = ship.equipment().get(ability.item());
        if (mass > most) {
          most = mass;
          heaviest = ability;
        }
      }
    }
    return heaviest;
  }

  /** Each mode the level names needs its objects. */
  private static void modes(LevelDef level, List<String> out) {
    if (level.spawns().isEmpty()) {
      out.add("spawns: a level needs at least one start point");
    }
    if (level.modes().contains("race") && level.gates().isEmpty()) {
      out.add("gates: a level for races needs at least one");
    }
  }

  /**
   * An orbit must circle a body the level has, and bodies must not circle each other. The messages
   * are the format's own, so that its check does not say the same again.
   *
   * @return whether every orbit is whole
   */
  private static boolean references(LevelDef level, List<String> out) {
    boolean whole = true;
    Paths paths = new Paths(level.bodies());
    for (int i = 0; i < level.bodies().size(); i++) {
      BodyDef body = level.bodies().get(i);
      if (body.orbit() == null || body.orbit().around() == null) {
        continue;
      }
      String where = "bodies[" + body.id() + "].orbit.around: ";
      if (paths.parent(i) < 0) {
        out.add(where + "no body named '" + body.orbit().around() + "'");
        whole = false;
      } else if (paths.ring(i) == null) {
        out.add(where + "the bodies circle each other");
        whole = false;
      }
    }
    return whole;
  }

  /** A zone wholly inside walls has no effect: nothing can be in it. */
  private static void zones(LevelDef level, List<String> out) {
    for (ZoneDef zone : level.zones()) {
      if (zone.points().size() < 3) {
        continue;
      }
      boolean free = false;
      for (Point p : Polygons.inside(zone.points())) {
        boolean walled = false;
        for (WallDef wall : level.walls()) {
          walled |= wall.points().size() >= 3 && Polygons.contains(wall.points(), p.x(), p.y());
        }
        free |= !walled;
      }
      if (!free && !level.walls().isEmpty()) {
        out.add("zones[" + zone.id() + "]: lies wholly inside walls, so nothing can come into it");
      }
    }
  }

  /** A body's path that crosses a wall or another body's path (FX_R11.27). */
  private static void paths(LevelDef level, List<String> out) {
    Paths paths = new Paths(level.bodies());
    List<BodyDef> bodies = level.bodies();
    for (int i = 0; i < bodies.size(); i++) {
      Paths.Ring ring = paths.still(i) ? null : paths.ring(i);
      if (ring == null) {
        continue;
      }
      String where = "bodies[" + bodies.get(i).id() + "]: ";
      for (WallDef wall : level.walls()) {
        if (wall.points().size() >= 3
            && Polygons.meetsRing(
                wall.points(), ring.cx(), ring.cy(), ring.inner(), ring.outer())) {
          out.add(where + "its path crosses the wall '" + wall.id() + "'");
        }
      }
      for (int j = 0; j < bodies.size(); j++) {
        Paths.Ring other = paths.ring(j);
        if (j == i || other == null || (!paths.still(j) && j < i)) {
          continue;
        }
        String them = "'" + bodies.get(j).id() + "'";
        double touch = bodies.get(i).radius() + bodies.get(j).radius();
        if (paths.parent(i) == j) {
          if (bodies.get(i).orbit().radius() < touch) {
            out.add(where + "it touches the body " + them + " it circles");
          }
        } else if (paths.parent(j) == i) {
          if (bodies.get(j).orbit().radius() < touch) {
            out.add(where + "the body " + them + " that circles it touches it");
          }
        } else if (paths.turnTogether(i, j)) {
          if (paths.apartWhenTurningTogether(i, j) < touch) {
            out.add(where + "it overlaps the body " + them + ", which goes round with it");
          }
        } else if (ring.meets(other)) {
          out.add(
              where
                  + (paths.still(j)
                      ? "its path runs through the body " + them
                      : "its path crosses the path of the body " + them));
        }
      }
    }
  }

  /** A problem, with the object its message begins with. */
  private static Problem problem(LevelDef level, Severity severity, String message) {
    Matcher where = WHERE.matcher(message);
    if (where.find()) {
      for (ObjectKind kind : ObjectKind.values()) {
        if (kind.listName().equals(where.group(1))) {
          int index = index(level, kind, where.group(2));
          if (index >= 0) {
            return new Problem(severity, kind, index, message);
          }
        }
      }
    }
    return new Problem(severity, null, -1, message);
  }

  /** The place of an object in its list, by its name, or by its number for a start point. */
  private static int index(LevelDef level, ObjectKind kind, String name) {
    List<?> list = (List<?>) RecordFields.get(level, kind.listName());
    if (!kind.named()) {
      try {
        int index = Integer.parseInt(name);
        return index < list.size() ? index : -1;
      } catch (NumberFormatException e) {
        throw new IllegalStateException("a start point named by '" + name + "'", e);
      }
    }
    for (int i = 0; i < list.size(); i++) {
      if (name.equals(Levels.name((Record) list.get(i)))) {
        return i;
      }
    }
    return -1;
  }
}
