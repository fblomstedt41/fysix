package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.WaveDef;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WavesStatus;

/**
 * The mode Waves (FX_R09.01.04): the players together against the level's waves of computer ships,
 * one after another. Each wave comes after its pause, counted from the start or from when the wave
 * before it was beaten: when none of its ships is left. A wave after another comes at least a step
 * after that one was beaten, whatever its pause, so that the slots are seen empty in between. The
 * players win when the last wave is beaten, or when the time is up with one of them still in the
 * match; they lose when none of them is left. Not to be confused with {@link Waves}, the
 * shockwaves.
 */
final class EnemyWaves {

  private static final double DT = SimConstants.TICK_SECONDS;

  /** Whether the match is of the mode. */
  final boolean on;

  private final List<WaveDef> waves;
  private final Computers computers;
  private final Ships ships;
  private final Rules rules;

  /** The players' slots: the first ones. */
  private final int players;

  /** How long each player's ship has sat landed with its tank empty. */
  private final Stranded stranded;

  /** The wave under way or coming, from 0. */
  private int wave;

  /** Whether that wave has been sent in. */
  private boolean sent;

  /** How many ships it sent in. */
  private int sentShips;

  /** Steps until it is sent in. */
  private int countdown;

  /** How many waves have been beaten. */
  private int beaten;

  boolean over;
  int winner = Duel.NO_TEAM;

  EnemyWaves(
      boolean on,
      List<WaveDef> waves,
      Computers computers,
      Ships ships,
      Rules rules,
      int players,
      Tuning tuning) {
    this.on = on && !waves.isEmpty();
    this.waves = waves;
    this.computers = computers;
    this.ships = ships;
    this.rules = rules;
    this.players = players;
    this.stranded = new Stranded(players, tuning);
    this.countdown = this.on ? steps(waves.get(0).pause()) : 0;
  }

  private static int steps(double seconds) {
    return (int) StrictMath.round(seconds * SimConstants.TICKS_PER_SECOND);
  }

  /** Counts down to the next wave and sends it in; notes a wave beaten. */
  void step(long now, List<SimEvent> out) {
    if (!on || over) {
      return;
    }
    if (sent && computers.left(sentShips) == 0) {
      beaten++;
      if (beaten == waves.size()) {
        return;
      }
      wave++;
      sent = false;
      // At least one step with the waves' slots empty, so that whoever flies a slot sees its ship
      // gone before the next comes in it, even after a pause of 0.
      countdown = StrictMath.max(1, steps(waves.get(wave).pause()));
    }
    if (!sent) {
      if (countdown > 0) {
        countdown--;
      } else {
        sentShips = computers.send(waves.get(wave));
        sent = true;
        out.add(new SimEvent.WaveBegan(now, wave + 1, sentShips));
      }
    }
  }

  /**
   * Counts the steps a player's ship has sat landed with its tank empty, in a match of the Waves
   * where fuel is burnt. When it has done so as long as a destroyed ship waits to come back, the
   * caller brings it back, at its start point and with its lives: with no time limit, a player that
   * could neither lift off nor be reached would otherwise keep the match from ending (level review
   * W6, H1). The computer's ships are not brought back.
   *
   * @param i the slot
   * @param dry whether its ship is landed with the tank empty, in a match where fuel is burnt
   * @return true when it is to be brought back now
   */
  boolean stillDry(int i, boolean dry) {
    if (i >= players) {
      return false;
    }
    if (!on || over) {
      stranded.reset(i);
      return false;
    }
    if (!stranded.count(i, dry)) {
      return false;
    }
    stranded.reset(i);
    return true;
  }

  /** Decides, after a step, whether the match is over and whether the players won. */
  void check(long now, long ticksDone, List<SimEvent> out) {
    if (!on || over) {
      return;
    }
    if (!anyPlayerLeft()) {
      end(now, Duel.NO_TEAM, out);
    } else if (beaten == waves.size()) {
      end(now, ships.team[0], out);
    } else if (rules.timeLimitSteps > 0 && ticksDone >= rules.timeLimitSteps) {
      // Survived until the time was up.
      end(now, ships.team[0], out);
    }
  }

  private boolean anyPlayerLeft() {
    for (int i = 0; i < players; i++) {
      if (ships.inMatch(i)) {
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

  WavesStatus status() {
    if (!on) {
      return new WavesStatus(0, 0, 0, 0, 0);
    }
    return new WavesStatus(
        StrictMath.min(wave + 1, waves.size()),
        waves.size(),
        sent ? 0 : countdown * DT,
        sent ? computers.left(sentShips) : 0,
        beaten);
  }

  long hash(long hash) {
    if (!on) {
      return hash;
    }
    long h = StateHash.mix(hash, wave);
    h = StateHash.mix(h, sent ? 1 : 0);
    h = StateHash.mix(h, sentShips);
    h = StateHash.mix(h, countdown);
    h = StateHash.mix(h, beaten);
    h = StateHash.mix(h, over ? 1 : 0);
    h = StateHash.mix(h, winner);
    for (int i = 0; i < players; i++) {
      h = StateHash.mix(h, stranded.ticks(i));
    }
    return h;
  }
}
