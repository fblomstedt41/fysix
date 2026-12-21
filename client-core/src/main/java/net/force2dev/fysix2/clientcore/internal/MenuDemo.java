package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.format.api.ProfilesDef;
import net.force2dev.fysix2.format.api.SettingsDef;

/**
 * A duel of two bots played behind the main menu (FX_R16.13, docs/adr/0133), on the shipped duel
 * levels in turn. It is the match the game plays for a tournament's two bots, made by the same
 * setup, but nothing of it leaves it: it makes no sound, its recording is never kept, and it writes
 * no best time, profile, ranking or progress, for only {@link GameFlow}'s end of a match does.
 */
final class MenuDemo {

  /** How long one level is shown at most before the next, in seconds. */
  static final double MOST_SECONDS = 60;

  /** How much of the ground is laid over the match, so that the menu stands out over it. */
  static final float DIM = 0.6f;

  /** The bots' level: the hardest, which flies the best show. */
  private static final int BOT_LEVEL = DuelSetup.BOT_LEVELS.indexOf("hard");

  private final GameData data;

  /** The shipped duel levels: the first of the duel's levels, before the player's own. */
  private final int shipped;

  /** The level the next match is played on, by its place among the duel's levels. */
  private int next;

  /** The level of the match played now. */
  private int level = -1;

  private GameMatch match;

  /** How long the match has been shown. */
  private double shown;

  MenuDemo(GameData data, int shipped) {
    this.data = data;
    this.shipped = shipped;
  }

  /**
   * Plays a frame of the match; starts one on the next level when none is played, or when the one
   * played has ended or been shown {@link #MOST_SECONDS}.
   *
   * @param seconds the frame's real time
   * @param settings the settings, for the picture
   * @param build the program's version, which the match's recording would name
   * @param texts the interface's texts
   */
  void frame(double seconds, SettingsDef settings, String build, Texts texts) {
    if (shipped == 0) {
      return;
    }
    if (match == null || match.finished() || shown >= MOST_SECONDS) {
      match = start(settings, build, texts);
      shown = 0;
      return;
    }
    match.frame(seconds);
    shown += seconds;
  }

  private GameMatch start(SettingsDef settings, String build, Texts texts) {
    level = next;
    next = (next + 1) % shipped;
    DuelSetup setup = GameFlow.makeSetup(data);
    setup.tournamentMatch(
        level,
        0,
        new DuelSetup.Seat[] {DuelSetup.Seat.BOT, DuelSetup.Seat.BOT},
        new int[] {-1, -1},
        new String[2],
        BOT_LEVEL);
    List<ProfilesDef.Profile> seated = Arrays.asList(new ProfilesDef.Profile[DuelSetup.SEATS]);
    // A mapper of its own, which no key reaches: the player's keys steer the menu.
    return new GameMatch(data, setup, new InputMapper(settings), settings, build, texts, seated);
  }

  /** Stops the match; the next frame starts one on the next level. */
  void stop() {
    match = null;
    level = -1;
  }

  /**
   * Whether a match is being played.
   *
   * @return true from the first frame after it started until it is stopped
   */
  boolean playing() {
    return match != null;
  }

  /**
   * The level of the match played now, by its place among the duel's levels.
   *
   * @return the place, or -1 when none is played
   */
  int level() {
    return level;
  }

  /**
   * The level's file of the match played now.
   *
   * @return its path among the game's files, or null when none is played
   */
  String levelPath() {
    return match == null ? null : match.levelPath;
  }

  /**
   * The panes of the match, without their displays and radar: behind the menu, only the world is
   * shown.
   *
   * @param width the window's width in pixels
   * @param height the window's height in pixels
   * @return the panes; empty when no match is played
   */
  List<GamePane> panes(int width, int height) {
    if (match == null) {
      return List.of();
    }
    List<GamePane> plain = new ArrayList<>();
    for (GamePane pane : match.panes(width, height)) {
      plain.add(
          new GamePane(
              pane.x(),
              pane.y(),
              pane.width(),
              pane.height(),
              pane.scene(),
              pane.rings(),
              pane.lights(),
              pane.glow(),
              pane.colours(),
              new DrawList(),
              List.of(),
              new InterfaceDrawing(List.of(), List.of())));
    }
    return plain;
  }
}
