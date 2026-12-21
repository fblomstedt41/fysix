package net.force2dev.fysix2.session.api;

/**
 * What one player did in a match (FX_R13.01). In a mission, the flight time, fuel used and top
 * speed are those up to and with the step that ends it (docs/adr/0078).
 *
 * @param shotsFired shots fired
 * @param hits hits on other ships with the player's shots
 * @param kills other ships the player destroyed
 * @param losses times the player's ship was destroyed
 * @param ownCrashes times the player's ship was destroyed by itself: by a wall, a body, a crash
 *     with no one to blame or its own shot
 * @param flightSeconds seconds in flight: in play and not landed
 * @param fuelUsed fuel used
 * @param topSpeed the highest speed, in e/s
 * @param slings slingshot bonuses received
 */
public record PlayerStats(
    int shotsFired,
    int hits,
    int kills,
    int losses,
    int ownCrashes,
    double flightSeconds,
    double fuelUsed,
    double topSpeed,
    int slings) {}
