package net.force2dev.fysix2.sim.api;

/**
 * A door of the level as it is after the latest step (FX_R07.03.06).
 *
 * @param id name of the door in the level
 * @param x x of its frame end, where it draws back to
 * @param y y of its frame end
 * @param toX x of its far end when it is closed
 * @param toY y of its far end when it is closed
 * @param width how thick the slab is, in e
 * @param out how much of its length stands out of its frame: 1 when it is closed, 0 when it is
 *     open, and between while it moves or is held
 * @param closing true when it is closing or closed; false when it is opening or open
 * @param moving true when it moved in the latest step; a closing door held by something in its way
 *     does not move
 */
public record DoorState(
    String id,
    double x,
    double y,
    double toX,
    double toY,
    double width,
    double out,
    boolean closing,
    boolean moving) {}
