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

  @Override
  public byte[] read(String name) {
    return files.get(name);
  }

  @Override
  public void write(String name, byte[] content) {
    files.put(name, content.clone());
    written.add(name);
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
  public String setAside(String name) {
    String aside = name + ".trasig";
    files.put(aside, files.remove(name));
    return aside;
  }
}
