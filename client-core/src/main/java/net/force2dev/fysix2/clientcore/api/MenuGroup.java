package net.force2dev.fysix2.clientcore.api;

/**
 * A group of a menu's rows, drawn together in a panel of its own where the window has room
 * (docs/adr/0125): the match's choices, a player's card, the sound's settings.
 *
 * @param caption the group's name over its rows, or an empty text when its first row names it, as a
 *     player's row names the player's card
 * @param colour the colour of its frame: a player's colour, or {@link Palette#SOLID}
 */
public record MenuGroup(String caption, Palette colour) {}
