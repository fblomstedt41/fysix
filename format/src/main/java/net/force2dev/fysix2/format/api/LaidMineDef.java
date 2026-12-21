package net.force2dev.fysix2.format.api;

/**
 * The mine a weapon lays instead of firing a shot, as the minelayer's does (FX_R06.04.06). The mine
 * is laid just behind the ship and is a mine as a level's are: its size, mass and hull are the
 * tuning values of every mine, and it blows up with the weapon's blast. It lets the ships of the
 * layer's team pass.
 *
 * @param trigger how near the centre of a ship of another team must come to the mine's to set it
 *     off, in e
 * @param anchored true when it stays where it is laid; false when it leaves the ship backward at
 *     the weapon's muzzle speed and then falls in gravity and can be pushed
 * @param arming seconds after it is laid before a ship coming near sets it off
 */
public record LaidMineDef(double trigger, boolean anchored, double arming) {}
