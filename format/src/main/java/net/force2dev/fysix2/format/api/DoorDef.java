package net.force2dev.fysix2.format.api;

/**
 * A door or a lock (FX_R07.03.06): a straight slab of wall that the events of a mission open and
 * close (FX_R10.04.24). It is fastened at its frame end; opening, it draws back into the frame at
 * its speed until nothing is left of it, and closing, it comes out again until it reaches its far
 * end. A door that closes stops while a ship or a loose object is in its way, and goes on when the
 * way is clear: it never closes on anything.
 *
 * @param id name of the door, unique within the level
 * @param x x of its frame end, where it draws back to
 * @param y y of its frame end
 * @param toX x of its far end, which it reaches when closed
 * @param toY y of its far end
 * @param width how thick the slab is, across its length, in e
 * @param open true when it is open at the start; false when it is closed
 * @param speed how fast its end moves as it opens or closes, in e/s
 */
public record DoorDef(
    String id,
    double x,
    double y,
    double toX,
    double toY,
    double width,
    boolean open,
    double speed) {}
