package net.force2dev.fysix2.clientcore.internal;

import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.MenuScreen;

/** Lets the tests outside the package compose a menu as the game draws it (docs/adr/0125). */
public final class MenuLooks {

  private MenuLooks() {}

  /**
   * A menu as the game draws it in a window.
   *
   * @param menu the menu
   * @param width the window's width in pixels
   * @param height the window's height in pixels
   * @param textScale the player's text size
   * @return the drawing
   */
  public static InterfaceDrawing draw(MenuScreen menu, int width, int height, double textScale) {
    return MenuLook.draw(menu, width, height, textScale);
  }

  /**
   * Whether a menu is drawn in panels side by side in a window.
   *
   * @param menu the menu
   * @param width the window's width in pixels
   * @param height the window's height in pixels
   * @param textScale the player's text size
   * @return true when it is
   */
  public static boolean inCards(MenuScreen menu, int width, int height, double textScale) {
    return MenuLook.inCards(menu, width, height, textScale);
  }
}
