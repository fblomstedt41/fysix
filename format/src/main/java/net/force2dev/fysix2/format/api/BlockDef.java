package net.force2dev.fysix2.format.api;

/**
 * A building block: objects of a level saved together, to be put in other levels as they are
 * (FX_R11.13, docs/adr/0106). Block format 1. The objects are a level of the current level format,
 * {@code parts}, whose field is the box round them, from (0, 0) to its width and height; its own
 * fields beside the objects mean nothing to a level the block is put in. A block lies in the
 * player's own files, one per file.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param name the block's name, as the editor lists it: 1 to {@link #LONGEST_NAME} characters
 * @param parts the objects, in a level of the current level format
 */
public record BlockDef(int formatVersion, String name, LevelDef parts) {

  /** The longest name a block has. */
  public static final int LONGEST_NAME = 32;
}
