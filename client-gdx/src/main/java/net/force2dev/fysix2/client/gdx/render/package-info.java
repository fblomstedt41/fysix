/**
 * The render pipeline: the world is drawn to an off-screen image, which then passes through the
 * distortion and glow stages before it reaches the screen; the interface is drawn last and is never
 * distorted (FX_R18.06).
 */
package net.force2dev.fysix2.client.gdx.render;
