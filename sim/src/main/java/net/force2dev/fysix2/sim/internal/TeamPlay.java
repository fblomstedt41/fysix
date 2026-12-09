package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.BallDef;
import net.force2dev.fysix2.format.api.BaseDef;
import net.force2dev.fysix2.format.api.CrystalDef;
import net.force2dev.fysix2.format.api.FlagDef;
import net.force2dev.fysix2.format.api.HoldZoneDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.sim.api.FlagStatus;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.TeamStatus;
import net.force2dev.fysix2.sim.api.ZoneStatus;

/**
 * The team modes of W8 (docs/adr/0081): Strid, Erövra flaggan, Samlarkamp, Boll and Håll zonen. It
 * keeps the points, puts the mode's objects in the world and follows them, and ends the match when
 * a team reaches the limit of points or the time is out, the most points winning and even points a
 * draw. A ship never runs out of lives in these modes.
 *
 * <p>A flag or a crystal stands anchored at its home until a ship takes it by touching it, with no
 * wall between them (docs/adr/0090); then it is out of the world and its mass is its carrier's
 * (FX_R09.08). A carrier that is destroyed drops what it carries where it was, with the velocity it
 * had: a loose object that falls in gravity and can be pushed, until it is taken, returned, or
 * lost. The ball is a loose object from the start. What is lost, as a loose object or a container
 * is (caught inside a body, or gone beyond a soft edge), and what has scored, is put back at its
 * home as soon as the place is clear (FX_R07.13).
 *
 * <p>A ship on an empty tank is stranded: it comes back once it has sat landed so for the delay of
 * a destroyed ship, as in a race and the Waves, or once it has flown so for `mode.dryTime`; what it
 * carries it leaves where it was (flight-lab judge W8, H1; docs/adr/0090).
 */
final class TeamPlay {

  /** A ship never runs out of lives in a team mode. */
  private static final int ENDLESS = 1_000_000;

  /** Where one of the mode's objects is. */
  private enum Where {
    /** In the world at its home, anchored, or for the ball loose. */
    HOME,
    /** Carried by a ship, out of the world. */
    CARRIED,
    /** Dropped or pushed from home: loose in the world. */
    LOOSE,
    /** Out of the world, to be put back at home when its place is clear. */
    AWAY
  }

  /** One of the mode's objects: a flag, a crystal or the ball. */
  private static final class Item {
    final String id;
    final double homeX;
    final double homeY;
    final double radius;
    final double mass;
    final FreeBodyState.Kind kind;
    final int team;
    Where where = Where.HOME;
    int carrier = -1;

    Item(
        String id,
        double homeX,
        double homeY,
        double radius,
        double mass,
        FreeBodyState.Kind kind,
        int team) {
      this.id = id;
      this.homeX = homeX;
      this.homeY = homeY;
      this.radius = radius;
      this.mass = mass;
      this.kind = kind;
      this.team = team;
    }
  }

  final boolean on;
  private final String mode;
  private final Ships ships;
  private final FreeBodies free;
  private final Bodies bodies;
  private final Walls walls;
  private final int[] nearby;
  private final Waves waves;
  private final Tuning tuning;
  private final Rules rules;
  private final LevelDef level;
  private final int players;
  private final int scoreLimit;
  private final boolean soft;

  /** Whether the ships start and come back at their teams' start points: two teams, 0 and 1. */
  final boolean byTeam;

  private final List<Item> items = new ArrayList<>();
  private final List<BaseDef> bases;
  private final List<HoldZoneDef> zones;

  /** The points of each team, by its number. */
  private final int[] score;

  /** The steps each team has held a zone alone, counted toward its next point. */
  private final int[] held;

  /** Who holds each zone after the step: a team, or -1. */
  private final int[] holder;

  /** Where each zone's middle is after the step. */
  private final double[] zoneX;

  private final double[] zoneY;

  /** How long each ship has sat landed on an empty tank. */
  private final Stranded stranded;

  /** How many steps in a row each ship has had an empty tank, landed or not. */
  private final int[] dryFor;

  /** Each ship's velocity at the end of the step before: what a destroyed carrier drops with. */
  private final double[] lastVx;

  private final double[] lastVy;

  boolean over;
  int winner = Duel.NO_TEAM;

  TeamPlay(
      MatchSetup setup,
      LevelDef level,
      Ships ships,
      FreeBodies free,
      Bodies bodies,
      Walls walls,
      Waves waves,
      Tuning tuning,
      Rules rules) {
    this.on = setup != null && setup.teamMode();
    this.mode = on ? setup.mode() : "";
    this.ships = ships;
    this.free = free;
    this.bodies = bodies;
    this.walls = walls;
    this.nearby = new int[walls.edgeCount];
    this.waves = waves;
    this.tuning = tuning;
    this.rules = rules;
    this.level = level;
    this.players = setup == null ? 0 : setup.pilots().size();
    this.scoreLimit = on ? setup.scoreLimit() : 0;
    this.soft = LevelDef.EDGE_SOFT.equals(level.edge());
    this.byTeam = on && byTeam(setup.pilots());
    int teams = 0;
    if (on) {
      for (Pilot pilot : setup.pilots()) {
        teams = StrictMath.max(teams, pilot.team() + 1);
      }
    }
    this.score = new int[teams];
    this.held = new int[teams];
    boolean flags = on && MatchSetup.FLAG.equals(mode);
    boolean balls = on && MatchSetup.BALL.equals(mode);
    boolean crystals = on && MatchSetup.COLLECT.equals(mode);
    // A base of every team is for Samlarkamp: in Erövra flaggan and Boll it is no one's goal or
    // home.
    List<BaseDef> inPlay = new ArrayList<>();
    for (BaseDef base : level.bases()) {
      if (crystals || ((flags || balls) && base.team() >= 0)) {
        inPlay.add(base);
      }
    }
    this.bases = List.copyOf(inPlay);
    this.zones = on && MatchSetup.HOLD.equals(mode) ? level.holdZones() : List.of();
    this.holder = new int[zones.size()];
    java.util.Arrays.fill(holder, -1);
    this.zoneX = new double[zones.size()];
    this.zoneY = new double[zones.size()];
    this.lastVx = new double[ships.count];
    this.lastVy = new double[ships.count];
    this.stranded = new Stranded(ships.count, tuning);
    this.dryFor = new int[ships.count];
    if (flags) {
      for (FlagDef f : level.flags()) {
        items.add(
            new Item(
                f.id(), f.x(), f.y(), f.radius(), f.mass(), FreeBodyState.Kind.FLAG, f.team()));
      }
    }
    if (balls) {
      for (BallDef b : level.balls()) {
        items.add(
            new Item(b.id(), b.x(), b.y(), b.radius(), b.mass(), FreeBodyState.Kind.BALL, -1));
      }
    }
    if (crystals) {
      for (CrystalDef c : level.crystals()) {
        items.add(
            new Item(c.id(), c.x(), c.y(), c.radius(), c.mass(), FreeBodyState.Kind.CRYSTAL, -1));
      }
    }
    if (on) {
      for (int i = 0; i < players; i++) {
        ships.lives[i] = ENDLESS;
      }
      for (Item item : items) {
        putHome(item);
      }
      zones();
    }
  }

  /** Two teams, 0 and 1, each with a ship. */
  private static boolean byTeam(List<Pilot> pilots) {
    boolean zero = false;
    boolean one = false;
    for (Pilot pilot : pilots) {
      zero |= pilot.team() == 0;
      one |= pilot.team() == 1;
      if (pilot.team() > 1) {
        return false;
      }
    }
    return zero && one;
  }

  /**
   * Tells whether a start point serves a team: in a match of two teams, a point of every team or of
   * the ship's own; in any other match, every point.
   */
  boolean serves(SpawnDef spawn, int team) {
    return !byTeam || spawn.team() == SpawnDef.ANY_TEAM || spawn.team() == team;
  }

  /**
   * The start point of each player's ship in a match of two teams: the ships of a team take its own
   * points in slot order; those left over take the points of every team, a ship its slot's point
   * when that is one of them and free, else the first free one. Null in any other match, where slot
   * i starts at point i.
   */
  static int[] starts(List<SpawnDef> spawns, List<Pilot> pilots) {
    if (!byTeam(pilots)) {
      return null;
    }
    int[] start = new int[pilots.size()];
    boolean[] used = new boolean[spawns.size()];
    java.util.Arrays.fill(start, -1);
    for (int team = 0; team < 2; team++) {
      int next = 0;
      for (int i = 0; i < pilots.size(); i++) {
        if (pilots.get(i).team() != team) {
          continue;
        }
        while (next < spawns.size() && spawns.get(next).team() != team) {
          next++;
        }
        if (next < spawns.size()) {
          start[i] = next;
          used[next] = true;
          next++;
        }
      }
    }
    for (int i = 0; i < pilots.size(); i++) {
      if (start[i] >= 0) {
        continue;
      }
      int chosen = -1;
      if (i < spawns.size() && !used[i] && spawns.get(i).team() == SpawnDef.ANY_TEAM) {
        chosen = i;
      }
      for (int s = 0; s < spawns.size() && chosen < 0; s++) {
        if (!used[s] && spawns.get(s).team() == SpawnDef.ANY_TEAM) {
          chosen = s;
        }
      }
      // The match's check gives every ship a point; were none left, the slot's own is shared.
      start[i] = chosen >= 0 ? chosen : i % spawns.size();
      if (chosen >= 0) {
        used[chosen] = true;
      }
    }
    return start;
  }

  /**
   * Tells whether the start points hold every ship of a match of two teams: each team's ships
   * beyond its own points need points of every team, and those are shared.
   *
   * @param ships how many ships each team has, team 0 first
   */
  static boolean enoughStarts(List<SpawnDef> spawns, int[] ships) {
    int any = 0;
    int[] own = new int[2];
    for (SpawnDef spawn : spawns) {
      if (spawn.team() == SpawnDef.ANY_TEAM) {
        any++;
      } else if (spawn.team() < 2) {
        own[spawn.team()]++;
      }
    }
    return StrictMath.max(0, ships[0] - own[0]) + StrictMath.max(0, ships[1] - own[1]) <= any;
  }

  /** The mass each ship carries in the mode: its flag and its crystals (FX_R09.08). */
  private void weigh() {
    for (int i = 0; i < ships.count; i++) {
      ships.modeMass[i] = 0;
    }
    for (Item item : items) {
      if (item.where == Where.CARRIED) {
        ships.modeMass[item.carrier] += item.mass;
      }
    }
  }

  /**
   * After everything has moved: counts the kills of Strid, lets the destroyed drop what they
   * carried, puts back what waits, takes out what is lost, lets the ships take, return and bring
   * home, scores the ball and the zones, and weighs the carriers.
   */
  void step(long now, List<SimEvent> out) {
    if (!on || over) {
      return;
    }
    if (MatchSetup.BATTLE.equals(mode)) {
      kills(now, out);
    }
    drops(now, out);
    for (Item item : items) {
      if (item.where == Where.AWAY
          && free.room() > 0
          && Resets.placeClear(item.homeX, item.homeY, item.radius, bodies, ships, free, tuning)) {
        putHome(item);
        out.add(new SimEvent.ObjectReset(now, item.id, item.homeX, item.homeY));
      }
    }
    for (Item item : items) {
      if (item.where == Where.HOME || item.where == Where.LOOSE) {
        int f = find(item);
        if (f >= 0 && lost(f)) {
          free.remove(f);
          item.where = Where.AWAY;
        }
      }
    }
    for (int i = 0; i < players; i++) {
      if (!ships.destroyed[i] && ships.classes[i] != null) {
        touch(i, now, out);
      }
    }
    for (int i = 0; i < players; i++) {
      if (!ships.destroyed[i] && ships.classes[i] != null) {
        bringHome(i, now, out);
      }
    }
    goals(now, out);
    zones();
    hold(now, out);
    weigh();
    for (int i = 0; i < ships.count; i++) {
      lastVx[i] = ships.vx[i];
      lastVy[i] = ships.vy[i];
    }
  }

  /** Strid: a point for each ship destroyed by a ship of another team (FX_R09.01.05). */
  private void kills(long now, List<SimEvent> out) {
    for (SimEvent event : List.copyOf(out)) {
      if (event instanceof SimEvent.Destroyed d
          && d.slot() < players
          && d.by() >= 0
          && d.by() < players
          && ships.team[d.by()] != ships.team[d.slot()]) {
        add(ships.team[d.by()], d.by(), 1, SimEvent.Score.KILL, now, out);
      }
    }
  }

  /** A destroyed carrier drops what it carries where it was, with the velocity it had. */
  private void drops(long now, List<SimEvent> out) {
    for (int i = 0; i < players; i++) {
      if (ships.destroyed[i]) {
        drop(i, lastVx[i], lastVy[i], now, out);
      }
    }
  }

  /** A ship lets go of what it carries where it is, with a velocity. */
  private void drop(int i, double vx, double vy, long now, List<SimEvent> out) {
    List<Item> carried = new ArrayList<>();
    for (Item item : items) {
      if (item.where == Where.CARRIED && item.carrier == i) {
        carried.add(item);
      }
    }
    for (int k = 0; k < carried.size(); k++) {
      Item item = carried.get(k);
      // Several are spread round where the ship was, within its circle, so that they do not lie
      // one in another.
      double angle = carried.size() == 1 ? 0 : 2 * StrictMath.PI * k / carried.size();
      double spread = carried.size() == 1 ? 0 : ships.radius(i, tuning) * 0.5;
      double x = ships.x[i] + StrictMath.cos(angle) * spread;
      double y = ships.y[i] + StrictMath.sin(angle) * spread;
      item.carrier = -1;
      if (free.room() <= 0) {
        item.where = Where.AWAY;
        continue;
      }
      free.addModeObject(
          item.id, x, y, vx, vy, item.radius, item.mass, item.kind, item.team, false);
      // It was inside the ship: the fronts that passed the ship, and the ship's own explosion,
      // have pushed it already as part of the ship.
      free.waved[free.count - 1] = waves.liveBits();
      item.where = Where.LOOSE;
      out.add(new SimEvent.ObjectDropped(now, i, item.id, x, y));
    }
  }

  /**
   * Counts one step of a ship toward being stranded on an empty tank, in a match where fuel is
   * burnt (flight-lab judge W8, H1; docs/adr/0090). A ship that has sat landed so for as long as a
   * destroyed ship waits (`respawn.delay`), as in a race and the Waves, or that has had an empty
   * tank for `mode.dryTime`, landed or not, leaves what it carries where it is, with its velocity,
   * and is to be brought back. A ship gliding on an empty tank is given the longer time, to reach
   * its base or a pad.
   *
   * @param dry whether its tank is empty
   * @return whether it is to be brought back now
   */
  boolean stillDry(int i, boolean dry, long now, List<SimEvent> out) {
    if (!on || over || i >= players) {
      stranded.reset(i);
      dryFor[i] = 0;
      return false;
    }
    boolean sat = stranded.count(i, dry && ships.landed(i));
    dryFor[i] = dry ? dryFor[i] + 1 : 0;
    long flown =
        StrictMath.max(1, StrictMath.round(tuning.modeDryTime * SimConstants.TICKS_PER_SECOND));
    if (!sat && dryFor[i] < flown) {
      return false;
    }
    stranded.reset(i);
    dryFor[i] = 0;
    drop(i, ships.vx[i], ships.vy[i], now, out);
    weigh();
    return true;
  }

  /**
   * What a ship touches: a flag it takes or returns, crystals it takes (FX_R09.07, FX_R09.01.07).
   * Touching takes no wall between the ship's centre and the object's, nor a closed door's: within
   * reach through a thin wall is not touching (flight-lab judge W8, N6; docs/adr/0090).
   */
  private void touch(int i, long now, List<SimEvent> out) {
    double reach = ships.radius(i, tuning) + tuning.modeReach;
    int carrying = 0;
    boolean hasFlag = false;
    for (Item item : items) {
      if (item.where == Where.CARRIED && item.carrier == i) {
        carrying++;
        hasFlag |= item.kind == FreeBodyState.Kind.FLAG;
      }
    }
    for (Item item : items) {
      if (item.kind == FreeBodyState.Kind.BALL
          || (item.where != Where.HOME && item.where != Where.LOOSE)) {
        continue;
      }
      int f = find(item);
      if (f < 0) {
        continue;
      }
      double dx = free.x[f] - ships.x[i];
      double dy = free.y[f] - ships.y[i];
      double touchAt = reach + item.radius;
      if (dx * dx + dy * dy > touchAt * touchAt
          || walls.edgeCrosses(ships.x[i], ships.y[i], free.x[f], free.y[f], nearby)) {
        continue;
      }
      if (item.kind == FreeBodyState.Kind.FLAG) {
        if (item.team == ships.team[i]) {
          if (item.where == Where.LOOSE) {
            // Its own team's ship returns a dropped flag (FX_R09.07).
            free.remove(f);
            item.where = Where.AWAY;
            out.add(new SimEvent.FlagReturned(now, i, item.id));
          }
        } else if (!hasFlag) {
          take(i, item, f, now, out);
          hasFlag = true;
        }
      } else if (carrying < tuning.collectCarry) {
        take(i, item, f, now, out);
        carrying++;
      }
    }
  }

  private void take(int i, Item item, int f, long now, List<SimEvent> out) {
    free.remove(f);
    item.where = Where.CARRIED;
    item.carrier = i;
    out.add(new SimEvent.ObjectTaken(now, i, item.id));
  }

  /**
   * A carrier in a base of its team: the other team's flag scores while its own flag stands at home
   * (FX_R09.07), and its crystals score a point each, also in a base of every team (FX_R09.01.07).
   * What scored is put back at home.
   */
  private void bringHome(int i, long now, List<SimEvent> out) {
    int team = ships.team[i];
    if (!inBase(ships.x[i], ships.y[i], team, MatchSetup.COLLECT.equals(mode))) {
      return;
    }
    int points = 0;
    for (Item item : items) {
      if (item.where != Where.CARRIED || item.carrier != i) {
        continue;
      }
      if (item.kind == FreeBodyState.Kind.FLAG) {
        if (ownFlagHome(team)) {
          item.where = Where.AWAY;
          item.carrier = -1;
          add(team, i, 1, SimEvent.Score.CAPTURE, now, out);
        }
      } else {
        item.where = Where.AWAY;
        item.carrier = -1;
        points++;
      }
    }
    if (points > 0) {
      add(team, i, points, SimEvent.Score.CRYSTAL, now, out);
    }
  }

  private boolean ownFlagHome(int team) {
    for (Item item : items) {
      if (item.kind == FreeBodyState.Kind.FLAG && item.team == team && item.where != Where.HOME) {
        return false;
      }
    }
    return true;
  }

  /** Boll: the ball's centre in a team's goal scores for the other team (FX_R09.01.08). */
  private void goals(long now, List<SimEvent> out) {
    for (Item item : items) {
      if (item.kind != FreeBodyState.Kind.BALL || item.where == Where.AWAY) {
        continue;
      }
      int f = find(item);
      if (f < 0) {
        continue;
      }
      for (BaseDef goal : bases) {
        if (goal.team() < 0 || !within(free.x[f], free.y[f], goal)) {
          continue;
        }
        int by = free.tetheredBy[f];
        free.remove(f);
        item.where = Where.AWAY;
        for (int team = 0; team < score.length; team++) {
          if (team != goal.team()) {
            add(
                team,
                by >= 0 && ships.team[by] == team ? by : -1,
                1,
                SimEvent.Score.GOAL,
                now,
                out);
          }
        }
        break;
      }
    }
  }

  /** Where each zone's middle is: its place, or the middle of the body it goes round with. */
  private void zones() {
    for (int z = 0; z < zones.size(); z++) {
      HoldZoneDef zone = zones.get(z);
      zoneX[z] = zone.x();
      zoneY[z] = zone.y();
      if (!zone.body().isEmpty()) {
        for (int b = 0; b < bodies.count; b++) {
          if (bodies.defs[b].id().equals(zone.body())) {
            zoneX[z] = bodies.x[b];
            zoneY[z] = bodies.y[b];
          }
        }
      }
    }
  }

  /**
   * Håll zonen: a team that alone has ships in a zone holds it, and scores a point for each whole
   * second it has held a zone so (FX_R09.01.09).
   */
  private void hold(long now, List<SimEvent> out) {
    for (int z = 0; z < zones.size(); z++) {
      HoldZoneDef zone = zones.get(z);
      int team = -1;
      boolean shared = false;
      for (int i = 0; i < players; i++) {
        if (ships.destroyed[i] || ships.classes[i] == null) {
          continue;
        }
        double d = StrictMath.hypot(ships.x[i] - zoneX[z], ships.y[i] - zoneY[z]);
        if (d >= zone.inner() && d <= zone.outer()) {
          if (team < 0) {
            team = ships.team[i];
          } else if (team != ships.team[i]) {
            shared = true;
          }
        }
      }
      holder[z] = shared ? -1 : team;
      if (holder[z] >= 0 && ++held[holder[z]] >= SimConstants.TICKS_PER_SECOND) {
        held[holder[z]] = 0;
        add(holder[z], -1, 1, SimEvent.Score.HOLD, now, out);
      }
    }
  }

  private void add(
      int team, int slot, int points, SimEvent.Score how, long now, List<SimEvent> out) {
    if (team < 0 || team >= score.length) {
      return;
    }
    score[team] += points;
    out.add(new SimEvent.Scored(now, team, slot, points, how));
  }

  /** Tells whether a place is in a base of a team, or, where every team's counts, of every team. */
  private boolean inBase(double x, double y, int team, boolean anyTeams) {
    for (BaseDef base : bases) {
      if ((base.team() == team || (anyTeams && base.team() == BaseDef.ANY_TEAM))
          && within(x, y, base)) {
        return true;
      }
    }
    return false;
  }

  private static boolean within(double x, double y, BaseDef base) {
    double dx = x - base.x();
    double dy = y - base.y();
    return dx * dx + dy * dy <= base.radius() * base.radius();
  }

  /** Caught inside a body, or, on a level with a soft edge, beyond the field. */
  private boolean lost(int f) {
    boolean outside =
        soft
            && (free.x[f] < 0
                || free.y[f] < 0
                || free.x[f] > level.width()
                || free.y[f] > level.height());
    return free.crushed[f] || outside;
  }

  /** Puts an object at its home: a flag or a crystal anchored, the ball loose and at rest. */
  private void putHome(Item item) {
    free.addModeObject(
        item.id,
        item.homeX,
        item.homeY,
        0,
        0,
        item.radius,
        item.mass,
        item.kind,
        item.team,
        item.kind != FreeBodyState.Kind.BALL);
    item.where = Where.HOME;
    item.carrier = -1;
  }

  /** The index of an object among the loose objects, or -1 when it is not in the world. */
  private int find(Item item) {
    for (int f = 0; f < free.count; f++) {
      if (free.kind[f] == item.kind && free.defs[f].id().equals(item.id)) {
        return f;
      }
    }
    return -1;
  }

  /**
   * Decides, after a step, whether the match is over: a team at the limit of points wins at once;
   * when the time is out the most points win, and even points are a draw.
   */
  void check(long now, long ticksDone, List<SimEvent> out) {
    if (!on || over) {
      return;
    }
    boolean atLimit = false;
    for (int team = 0; team < score.length && scoreLimit > 0; team++) {
      atLimit |= score[team] >= scoreLimit;
    }
    // At the limit the most points win: two teams may reach it in one step, and then even points
    // are a draw, as when the time is out.
    if (atLimit || (rules.timeLimitSteps > 0 && ticksDone >= rules.timeLimitSteps)) {
      int best = Duel.NO_TEAM;
      int most = -1;
      boolean tied = false;
      for (int team = 0; team < score.length; team++) {
        if (!inMatch(team)) {
          continue;
        }
        if (score[team] > most) {
          best = team;
          most = score[team];
          tied = false;
        } else if (score[team] == most) {
          tied = true;
        }
      }
      end(now, tied ? Duel.NO_TEAM : best, out);
    }
  }

  /** Whether a team has a ship in the match. */
  private boolean inMatch(int team) {
    for (int i = 0; i < players; i++) {
      if (ships.team[i] == team) {
        return true;
      }
    }
    return false;
  }

  private void end(long now, int team, List<SimEvent> out) {
    over = true;
    winner = team;
    out.add(new SimEvent.MatchOver(now, team));
  }

  /** The state for the view. */
  TeamStatus status() {
    if (!on) {
      return TeamStatus.NONE;
    }
    List<Integer> scores = new ArrayList<>();
    for (int s : score) {
      scores.add(s);
    }
    List<FlagStatus> flags = new ArrayList<>();
    List<Integer> crystals = new ArrayList<>();
    for (int i = 0; i < ships.count; i++) {
      crystals.add(0);
    }
    for (Item item : items) {
      if (item.kind == FreeBodyState.Kind.CRYSTAL && item.where == Where.CARRIED) {
        crystals.set(item.carrier, crystals.get(item.carrier) + 1);
      }
      if (item.kind != FreeBodyState.Kind.FLAG) {
        continue;
      }
      double x = item.homeX;
      double y = item.homeY;
      FlagStatus.Where where = FlagStatus.Where.AWAY;
      switch (item.where) {
        case HOME -> where = FlagStatus.Where.HOME;
        case CARRIED -> {
          where = FlagStatus.Where.CARRIED;
          x = ships.x[item.carrier];
          y = ships.y[item.carrier];
        }
        case LOOSE -> {
          where = FlagStatus.Where.DROPPED;
          int f = find(item);
          x = free.x[f];
          y = free.y[f];
        }
        case AWAY -> where = FlagStatus.Where.AWAY;
      }
      flags.add(new FlagStatus(item.id, item.team, where, item.carrier, x, y));
    }
    // Where the zones are now: the bodies have moved on since the step held them.
    zones();
    List<ZoneStatus> zoneStates = new ArrayList<>();
    for (int z = 0; z < zones.size(); z++) {
      HoldZoneDef zone = zones.get(z);
      zoneStates.add(
          new ZoneStatus(zone.id(), zoneX[z], zoneY[z], zone.inner(), zone.outer(), holder[z]));
    }
    return new TeamStatus(
        true,
        mode,
        scores,
        scoreLimit,
        flags,
        crystals,
        zoneStates,
        byTeam,
        MatchSetup.COLLECT.equals(mode) ? (int) tuning.collectCarry : 0,
        MatchSetup.BALL.equals(mode) ? tuning.tetherLength : 0);
  }

  /** The bases in play. */
  List<BaseDef> bases() {
    return bases;
  }

  /** Adds the mode's state to a state sum; nothing for a match of any other mode. */
  long hash(long hash) {
    if (!on) {
      return hash;
    }
    long h = StateHash.mix(hash, over ? 1 : 0);
    h = StateHash.mix(h, winner);
    for (int t = 0; t < score.length; t++) {
      h = StateHash.mix(h, score[t]);
      h = StateHash.mix(h, held[t]);
    }
    for (Item item : items) {
      // A fixed number per place, so that the sum does not follow the enum's order.
      h =
          StateHash.mix(
              h,
              switch (item.where) {
                case HOME -> 0;
                case CARRIED -> 1;
                case LOOSE -> 2;
                case AWAY -> 3;
              });
      h = StateHash.mix(h, item.carrier);
    }
    for (int z = 0; z < holder.length; z++) {
      h = StateHash.mix(h, holder[z]);
    }
    for (int i = 0; i < ships.count; i++) {
      h = StateHash.mix(h, stranded.ticks(i));
      h = StateHash.mix(h, dryFor[i]);
    }
    for (int i = 0; i < ships.count; i++) {
      h = StateHash.mix(h, Double.doubleToLongBits(lastVx[i]));
      h = StateHash.mix(h, Double.doubleToLongBits(lastVy[i]));
    }
    return h;
  }
}
