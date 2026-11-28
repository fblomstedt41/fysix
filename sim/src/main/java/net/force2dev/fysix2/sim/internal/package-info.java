/**
 * The simulation's implementation. Nothing outside the {@code sim} module may use this package.
 *
 * <p>Everything here is computed per second of game time and advanced in steps of {@link
 * net.force2dev.fysix2.sim.api.SimConstants#TICK_SECONDS}; nothing is computed per rendered frame
 * (FX_R02.03). Only {@code StrictMath} is used, so results are identical on every platform.
 */
package net.force2dev.fysix2.sim.internal;
