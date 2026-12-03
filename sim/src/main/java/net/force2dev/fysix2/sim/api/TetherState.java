package net.force2dev.fysix2.sim.api;

/**
 * A ship's tether as it is after the latest step (FX_R04.24, FX_R06.04.08): what it holds, where
 * that is, and how hard it pulls.
 *
 * @param slot the slot of the ship whose tether it is
 * @param cargo the name of the cargo it holds; empty when it tows a ship
 * @param towed the slot of the ship it tows; -1 when it holds a cargo
 * @param x x of the centre of what it holds; across a wrapping edge, where it is the shorter way
 *     round from the ship, which may be outside the field
 * @param y y of the centre of what it holds, as x
 * @param length how long it is unstretched, in e
 * @param tension how hard its stretch pulled in the latest step, as a share of the pull that breaks
 *     it: 0 while it hangs slack, 1 when it breaks
 */
public record TetherState(
    int slot, String cargo, int towed, double x, double y, double length, double tension) {}
