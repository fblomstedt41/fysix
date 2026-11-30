package net.force2dev.fysix2.clientcore.api;

/**
 * One row of a menu.
 *
 * @param label what the row is
 * @param value its current choice, or an empty text when it has none
 * @param enabled false when the row cannot be chosen now
 */
public record MenuRow(String label, String value, boolean enabled) {}
