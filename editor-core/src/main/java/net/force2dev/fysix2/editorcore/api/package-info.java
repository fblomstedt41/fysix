/**
 * Public API of the level editor's logic (docs/adr/0058). A {@link
 * net.force2dev.fysix2.editorcore.api.LevelDocument} holds the level being edited; every change is
 * an {@link net.force2dev.fysix2.editorcore.api.Edit} and can be undone. Beside it are the schema
 * of the level format for the property panel, the check that lists what is wrong with a level, the
 * mirror, the object list, and the physics aids, which ask the simulation what gravity does. The
 * editor's window, which draws all this, is in {@code client-gdx}.
 */
package net.force2dev.fysix2.editorcore.api;
