package net.force2dev.fysix2.clientcore;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.HomeFiles;

/** The player's own files kept in memory, for tests; a file set aside gets the suffix ".trasig". */
public final class MemoryHome implements HomeFiles {

  /** The files by name. */
  public final Map<String, byte[]> files = new LinkedHashMap<>();

  /** The name of every file written, in order. */
  public final List<String> written = new ArrayList<>();

  /**
   * The names of files whose reading throws, as a store of another program's might: the game must
   * go on without them.
   */
  public final List<String> unreadable = new ArrayList<>();

  /** The name of every file read, in order, for tests that count reads. */
  public final List<String> read = new ArrayList<>();

  @Override
  public byte[] read(String name) {
    read.add(name);
    if (unreadable.contains(name)) {
      throw new java.io.UncheckedIOException(new java.io.IOException("the disk failed: " + name));
    }
    return files.get(name);
  }

  /** The names of files that cannot be written, as on a full or locked disk. */
  public final List<String> refused = new ArrayList<>();

  @Override
  public boolean write(String name, byte[] content) {
    if (refused.contains(name)) {
      return false;
    }
    files.put(name, content.clone());
    written.add(name);
    return true;
  }

  @Override
  public List<String> list(String folder) {
    List<String> names = new ArrayList<>();
    for (String name : files.keySet()) {
      if (name.startsWith(folder + "/")) {
        names.add(name.substring(folder.length() + 1));
      }
    }
    names.sort(null);
    return names;
  }

  @Override
  public boolean delete(String name) {
    files.remove(name);
    return true;
  }

  @Override
  public String setAside(String name) {
    String aside = name + ".trasig";
    files.put(aside, files.remove(name));
    return aside;
  }
}
