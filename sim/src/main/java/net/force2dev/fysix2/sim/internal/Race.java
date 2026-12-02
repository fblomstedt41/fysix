package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.sim.api.RaceStatus;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * The race (FX_R09.01.02, FX_R09.05): the gates are passed in the order of their numbers, each the
 * way it points. A destroyed ship comes back at the last gate it passed, and its race time gets a
 * penalty. The race is over when every ship has finished or the time is up, or, first to the
 * finish, when one ship has finished; the fastest finisher wins.
 */
final class Race {

  private static final double DT = SimConstants.TICK_SECONDS;

  /** A race has no lives to lose: a ship always comes back. */
  private static final int ENDLESS = 1_000_000;

  final boolean on;

  /** Whether the race ends when the first ship finishes, rather than when all have. */
  private final boolean firstPast;

  private final GateDef[] gates;
  private final Ships ships;
  private final Combat combat;
  private final Rules rules;
  private final Tuning tuning;
  private final int[] next;
  private final boolean[] finished;
  private final double[] finishSeconds;
  private final double[] penalty;
  boolean over;
  int winner = Duel.NO_TEAM;

  Race(
      List<GateDef> defs,
      Ships ships,
      Combat combat,
      Rules rules,
      Tuning tuning,
      boolean on,
      boolean firstPast,
      double width,
      double height,
      boolean wraps,
      int racers) {
    List<GateDef> sorted = new ArrayList<>(defs);
    sorted.sort(Comparator.comparingInt(GateDef::number));
    this.gates = sorted.toArray(new GateDef[0]);
    this.ships = ships;
    this.combat = combat;
    this.rules = rules;
    this.tuning = tuning;
    this.on = on;
    this.firstPast = firstPast;
    this.width = width;
    this.height = height;
    this.wraps = wraps;
    this.racers = racers;
    next = new int[ships.count];
    finished = new boolean[ships.count];
    finishSeconds = new double[ships.count];
    penalty = new double[ships.count];
    dryTicks = new int[ships.count];
    closest = new double[ships.count];
    java.util.Arrays.fill(closest, Double.MAX_VALUE);
    closestAcross = new double[ships.count];
    java.util.Arrays.fill(closestAcross, Double.MAX_VALUE);
    lostTicks = new int[ships.count];
    if (on) {
      for (int i = 0; i < racers; i++) {
        ships.lives[i] = ENDLESS;
      }
    }
  }

  /**
   * After the ships have moved: counts the gates passed and the ships destroyed in the step.
   *
   * @param now the step
   * @param out the step's events so far, and where the gates passed are told
   */
  void step(long now, List<SimEvent> out) {
    if (!on || over) {
      // Once the race is over, nothing more counts: no gate, no finish, no penalty.
      return;
    }
    for (SimEvent event : List.copyOf(out)) {
      if (event instanceof SimEvent.Destroyed destroyed
          && destroyed.slot() < racers
          && !finished[destroyed.slot()]) {
        penalty[destroyed.slot()] += tuning.raceRespawnPenalty;
        // It comes back at its last gate and starts nearing the next one afresh.
        closest[destroyed.slot()] = Double.MAX_VALUE;
        closestAcross[destroyed.slot()] = Double.MAX_VALUE;
        lostTicks[destroyed.slot()] = 0;
      }
    }
    for (int i = 0; i < racers; i++) {
      if (ships.destroyed[i] || finished[i]) {
        continue;
      }
      GateDef gate = gates[next[i]];
      double dirX = StrictMath.cos(StrictMath.toRadians(gate.directionDegrees()));
      double dirY = StrictMath.sin(StrictMath.toRadians(gate.directionDegrees()));
      double halfX = -dirY * gate.width() / 2;
      double halfY = dirX * gate.width() / 2;
      double px = combat.startX[i];
      double py = combat.startY[i];
      double dx = ships.x[i] - px;
      double dy = ships.y[i] - py;
      double crossing =
          Geometry.pathCrossesSegment(
              px,
              py,
              dx,
              dy,
              gate.x() - halfX,
              gate.y() - halfY,
              gate.x() + halfX,
              gate.y() + halfY);
      if (crossing > 1 || dx * dirX + dy * dirY <= 0) {
        continue;
      }
      next[i]++;
      closest[i] = Double.MAX_VALUE;
      closestAcross[i] = Double.MAX_VALUE;
      lostTicks[i] = 0;
      ships.placeAt(i, gate.x(), gate.y(), StrictMath.atan2(dirY, dirX));
      boolean last = next[i] == gates.length;
      if (last) {
        finished[i] = true;
        finishSeconds[i] = (now + 1) * DT + penalty[i];
      }
      out.add(new SimEvent.GatePassed(now, i, gate.number(), last, seconds(i, now + 1)));
    }
  }

  private double seconds(int i, long ticks) {
    // A racer still out when the race ended keeps the time it had then.
    long counted = endTicks >= 0 ? StrictMath.min(ticks, endTicks) : ticks;
    return finished[i] ? finishSeconds[i] : counted * DT + penalty[i];
  }

  /** How many steps in a row each racer's tank has been empty while it raced. */
  private final int[] dryTicks;

  /**
   * Counts the steps a racer has sat landed with an empty tank in a race that burns fuel. When it
   * has done so as long as a destroyed ship waits to come back, it gets the race's penalty, as a
   * destroyed racer does, and the caller brings it back at its last gate: a dry racer must never be
   * stuck for good (docs/waves/W5/banor.md, H2).
   *
   * @param i the racer
   * @param dry whether it is landed with its tank empty, in a match where fuel is burnt
   * @return true when it is to be brought back now
   */
  boolean stillDry(int i, boolean dry) {
    if (!on || over || i >= racers || finished[i]) {
      dryTicks[i] = 0;
      lostTicks[i] = 0;
      return false;
    }
    boolean back = false;
    if (!dry) {
      dryTicks[i] = 0;
    } else if (++dryTicks[i] >= StrictMath.max(1, StrictMath.round(tuning.respawnDelay / DT))) {
      back = true;
    }
    // A racer that has come no nearer its next gate for race.lostTime is brought back too: swept
    // past a gate by a wind or a current, it would otherwise never finish (banor-runda-2.md, H3).
    // Nearer either way counts: straight, or across a wrapping edge where that is shorter, so
    // that both the long climb and the short fall through the edge are progress.
    double straight = distanceToNext(i, false);
    double across = wraps ? distanceToNext(i, true) : Double.MAX_VALUE;
    boolean nearer = false;
    if (straight < closest[i] - 1) {
      closest[i] = straight;
      nearer = true;
    }
    if (across < closestAcross[i] - 1) {
      closestAcross[i] = across;
      nearer = true;
    }
    if (nearer) {
      lostTicks[i] = 0;
    } else if (++lostTicks[i] >= StrictMath.max(1, StrictMath.round(tuning.raceLostTime / DT))) {
      back = true;
    }
    if (back) {
      dryTicks[i] = 0;
      lostTicks[i] = 0;
      closest[i] = Double.MAX_VALUE;
      closestAcross[i] = Double.MAX_VALUE;
      penalty[i] += tuning.raceRespawnPenalty;
    }
    return back;
  }

  /** How far a racer is from its next gate's middle: straight, or across a wrapping edge. */
  private double distanceToNext(int i, boolean acrossEdge) {
    GateDef gate = gates[next[i]];
    double dx = gate.x() - ships.x[i];
    double dy = gate.y() - ships.y[i];
    if (acrossEdge) {
      dx = StrictMath.IEEEremainder(dx, width);
      dy = StrictMath.IEEEremainder(dy, height);
    }
    return StrictMath.sqrt(dx * dx + dy * dy);
  }

  /** Each racer's closest distance to its next gate since it last passed one or came back. */
  private final double[] closest;

  /** The same, measured across a wrapping edge. */
  private final double[] closestAcross;

  /** How many steps each racer has gone without coming nearer its next gate. */
  private final int[] lostTicks;

  private final double width;
  private final double height;
  private final boolean wraps;

  /** The players' slots, which race: the first ones. A ship the computer flies does not race. */
  private final int racers;

  /** The steps done when the race ended; -1 while it runs. */
  private long endTicks = -1;

  /** Decides, after a step, whether the race is over and who won. */
  void check(long now, long ticksDone, List<SimEvent> out) {
    if (!on || over) {
      return;
    }
    boolean all = true;
    boolean any = false;
    for (int i = 0; i < racers; i++) {
      all &= finished[i];
      any |= finished[i];
    }
    boolean timeUp = rules.timeLimitSteps > 0 && ticksDone >= rules.timeLimitSteps;
    if (all || timeUp || (firstPast && any)) {
      over = true;
      endTicks = ticksDone;
      int best = -1;
      for (int i = 0; i < racers; i++) {
        if (finished[i] && (best < 0 || finishSeconds[i] < finishSeconds[best])) {
          best = i;
        }
      }
      winner = best < 0 ? Duel.NO_TEAM : ships.team[best];
      out.add(new SimEvent.MatchOver(now, winner));
    }
  }

  RaceStatus status(int slot, long ticks) {
    if (!on) {
      return new RaceStatus(0, 0, false, 0);
    }
    int number = finished[slot] ? 0 : gates[next[slot]].number();
    return new RaceStatus(number, gates.length, finished[slot], seconds(slot, ticks));
  }

  long hash(long hash) {
    if (!on) {
      return hash;
    }
    long h = StateHash.mix(StateHash.mix(hash, over ? 1 : 0), winner);
    for (int i = 0; i < racers; i++) {
      h = StateHash.mix(h, next[i]);
      h = StateHash.mix(h, finished[i] ? 1 : 0);
      h = StateHash.mix(h, Double.doubleToLongBits(finishSeconds[i]));
      h = StateHash.mix(h, Double.doubleToLongBits(penalty[i]));
      h = StateHash.mix(h, dryTicks[i]);
      h = StateHash.mix(h, Double.doubleToLongBits(closest[i]));
      h = StateHash.mix(h, Double.doubleToLongBits(closestAcross[i]));
      h = StateHash.mix(h, lostTicks[i]);
    }
    return h;
  }
}
