package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.clientcore.api.TextMetrics;

/**
 * The backdrops under text drawn over the world (FX_R16.20, docs/adr/0103): a panel of the ground's
 * colour under a menu shown over a match, and under each player's display, laid where the painters
 * place the text ({@link ScreenLayout}, {@link TextMetrics}), so that the text reads whatever the
 * world draws under it.
 */
final class Backdrops {

  /** The room kept round the text, in pixels at the standard size. */
  private static final float PAD = 8f;

  /** How far above its top a line's letters may rise: the rings and dots of Å and Ö. */
  private static final float RISE = 4f;

  private Backdrops() {}

  /** The panel round a box, padded, as left, bottom, right and top. */
  private static DrawList.Panel panel(
      float left, float bottom, float right, float top, float pad, float strength) {
    return new DrawList.Panel(
        left - pad,
        bottom - pad,
        right - left + 2 * pad,
        top - bottom + 2 * pad,
        Palette.BACKGROUND,
        strength);
  }

  /**
   * The backdrop under a menu shown over a match: one panel round all of its text.
   *
   * @param menu the menu
   * @param at where its parts stand
   * @param strength how much of the ground the panel lays over the world: the tuning's {@code
   *     backdrop.strength}
   * @return the panel
   */
  static DrawList.Panel menu(MenuScreen menu, ScreenLayout.Menu at, float strength) {
    float scale = at.scale();
    float right = at.left() + TextMetrics.width(menu.title()) * at.titleScale();
    for (int r = 0; r < menu.rows().size(); r++) {
      right =
          Math.max(right, at.labelLeft() + TextMetrics.width(menu.rows().get(r).label()) * scale);
      right =
          Math.max(right, at.valueLeft() + TextMetrics.width(menu.rows().get(r).value()) * scale);
    }
    for (String line : menu.lines()) {
      right = Math.max(right, at.left() + TextMetrics.width(line) * scale);
    }
    for (String line : menu.side()) {
      right = Math.max(right, at.sideLeft() + TextMetrics.width(line) * scale);
    }
    right = Math.max(right, at.left() + TextMetrics.width(menu.help()) * scale);
    float top = at.titleTop() + RISE * at.titleScale();
    float bottom = at.helpTop() - at.lineHeight();
    return panel(at.left(), bottom, right, top, PAD * scale, strength);
  }

  /**
   * Lays a backdrop under each display of a pane, before the shapes given, so that those are drawn
   * over it.
   *
   * @param hud the displays
   * @param at where they stand in the pane
   * @param over the shapes drawn over the backdrops: the radar and the arrows
   * @param strength how much of the ground a panel lays over the world
   * @return the backdrops and then the shapes
   */
  static DrawList under(List<HudBlock> hud, ScreenLayout.Hud at, DrawList over, float strength) {
    DrawList list = new DrawList(over.lineWidth());
    float scale = at.scale();
    for (HudBlock block : hud) {
      float widest = 0;
      for (String line : block.lines()) {
        widest = Math.max(widest, TextMetrics.width(line) * scale);
      }
      if (widest == 0) {
        continue;
      }
      float left = at.left(block.corner());
      float top = at.top(block.corner(), block.lines().size());
      float bottom = top - block.lines().size() * at.lineHeight();
      list.add(panel(left, bottom, left + widest, top + RISE * scale, PAD / 2 * scale, strength));
    }
    over.shapes().forEach(list::add);
    return list;
  }
}
