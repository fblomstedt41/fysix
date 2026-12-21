package net.force2dev.fysix2.desktop;

import java.io.IOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.force2dev.fysix2.clientcore.api.HomeFiles;

/**
 * The player's own files in the user's directory, {@code ~/.fysix2}, beside the settings, where an
 * update of the game does not reach them (FX_R19.09). A file is written beside its place and then
 * moved there, so that a crash while writing leaves the old one whole.
 */
final class HomeDirectory implements HomeFiles {

  private static final Logger LOG = System.getLogger(HomeDirectory.class.getName());

  private final Path root;

  HomeDirectory(Path root) {
    this.root = root;
  }

  /** The directory of the user who runs the game. */
  static HomeDirectory ofUser() {
    return new HomeDirectory(userRoot());
  }

  /** The game's folder in the directory of the user who runs it, {@code ~/.fysix2}. */
  static Path userRoot() {
    return Path.of(System.getProperty("user.home"), ".fysix2");
  }

  @Override
  public byte[] read(String name) {
    Path file = root.resolve(name);
    if (!Files.exists(file)) {
      return null;
    }
    try {
      return Files.readAllBytes(file);
    } catch (IOException e) {
      LOG.log(Level.WARNING, "Filen gick inte att läsa: " + file, e);
      return new byte[0];
    }
  }

  @Override
  public boolean write(String name, byte[] content) {
    Path file = root.resolve(name);
    Path fresh = root.resolve(name + ".ny");
    try {
      Files.createDirectories(file.getParent());
      Files.write(fresh, content);
      Files.move(fresh, file, StandardCopyOption.REPLACE_EXISTING);
      return true;
    } catch (IOException e) {
      LOG.log(Level.ERROR, "Filen gick inte att spara: " + file, e);
      return false;
    }
  }

  @Override
  public List<String> list(String folder) {
    Path directory = root.resolve(folder);
    List<String> names = new ArrayList<>();
    if (!Files.isDirectory(directory)) {
      return names;
    }
    try (Stream<Path> files = Files.list(directory)) {
      files.filter(Files::isRegularFile).forEach(f -> names.add(f.getFileName().toString()));
    } catch (IOException e) {
      LOG.log(Level.WARNING, "Katalogen gick inte att läsa: " + directory, e);
    }
    names.sort(null);
    return names;
  }

  @Override
  public boolean delete(String name) {
    Path file = root.resolve(name);
    try {
      Files.deleteIfExists(file);
      return true;
    } catch (IOException e) {
      LOG.log(Level.ERROR, "Filen gick inte att ta bort: " + file, e);
      return false;
    }
  }

  @Override
  public String setAside(String name) {
    Path file = root.resolve(name);
    String aside = name + ".trasig";
    for (int n = 2; Files.exists(root.resolve(aside)); n++) {
      aside = name + ".trasig" + n;
    }
    try {
      Files.move(file, root.resolve(aside));
      return aside;
    } catch (IOException e) {
      // The file stays where it was, under its own name, and the caller is told so.
      LOG.log(Level.ERROR, "Filen gick inte att flytta undan: " + file, e);
      return name;
    }
  }
}
