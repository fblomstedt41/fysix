package net.force2dev.fysix2.editorcore.api;

/**
 * Names an object of a document for as long as the document is open, whatever is done to it: it
 * stays the same when the object is moved, renamed or edited, and when an edit is undone and done
 * again. It is not saved; the next time the level is opened, its objects get new ones.
 *
 * @param kind the kind of object
 * @param serial a number given by the document, never given twice in one document
 */
public record ObjectId(ObjectKind kind, long serial) {

  /** Rejects an id without a kind. */
  public ObjectId {
    if (kind == null) {
      throw new IllegalArgumentException("an object id needs a kind");
    }
  }
}
