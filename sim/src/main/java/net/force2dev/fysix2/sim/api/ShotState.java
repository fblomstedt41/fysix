package net.force2dev.fysix2.sim.api;

/**
 * A shot in flight, as it is after the latest step.
 *
 * @param x x of the centre
 * @param y y of the centre
 * @param velocityX velocity to the right, in e/s
 * @param velocityY velocity upward, in e/s
 * @param radius radius of the shot
 * @param owner the slot of the ship that fired it; -1 for shrapnel and a turret's shots
 * @param weaponId the weapon that fired it
 * @param age seconds since it was fired
 */
public record ShotState(
    double x,
    double y,
    double velocityX,
    double velocityY,
    double radius,
    int owner,
    String weaponId,
    double age) {}
