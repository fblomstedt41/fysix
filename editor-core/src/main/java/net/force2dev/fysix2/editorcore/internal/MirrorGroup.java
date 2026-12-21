package net.force2dev.fysix2.editorcore.internal;

import java.util.List;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.Symmetry;

/**
 * Objects that are each other's mirror images (FX_R11.10). Each member is the first member taken
 * through one of the symmetry's transforms; an image that would lie on its original, on the mirror
 * line, is left out.
 *
 * @param symmetry the symmetry they were made under
 * @param members the objects, the first being the one placed
 * @param transforms for each member, the number of its transform in {@link
 *     Mirrors#transforms(Symmetry, double, double)}; 0 for the first
 */
public record MirrorGroup(Symmetry symmetry, List<ObjectId> members, List<Integer> transforms) {

  /** Copies the lists. */
  public MirrorGroup {
    members = List.copyOf(members);
    transforms = List.copyOf(transforms);
  }
}
