package net.force2dev.fysix2.archtest.planted.sim;

import java.awt.Color;
import java.io.File;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.DoubleUnaryOperator;
import java.util.function.LongSupplier;
import java.util.random.RandomGenerator;
import java.util.stream.Collectors;

/**
 * Fixture: breaks every determinism, presentation and layout rule on purpose, one method per
 * violation. Never used by the game; {@code ArchitectureTest} requires each method to be reported
 * by name, which proves the rules detect what they claim to.
 */
@SuppressWarnings({"JavaUtilDate", "JavaTimeDefaultTimeZone", "UnusedVariable", "SystemOut"})
public final class Violations {

  static int counter;

  private Violations() {}

  static long callsNanoTime() {
    return System.nanoTime();
  }

  static long callsCurrentTimeMillis() {
    return System.currentTimeMillis();
  }

  static LongSupplier referencesNanoTime() {
    return System::nanoTime;
  }

  static long usesDate() {
    return new Date().getTime();
  }

  static long usesInstant() {
    return Instant.now().toEpochMilli();
  }

  static double callsMath(double x) {
    return Math.sin(x);
  }

  static DoubleUnaryOperator referencesMath() {
    return Math::cos;
  }

  static int usesRandom() {
    return new Random(1).nextInt();
  }

  static int usesUnseededSplittableRandom() {
    return new SplittableRandom().nextInt();
  }

  static void usesShuffleWithoutRandom(List<Integer> list) {
    Collections.shuffle(list);
  }

  static int usesHashMap() {
    Map<String, Integer> map = new HashMap<>();
    return map.size();
  }

  static Set<Integer> usesSetOf() {
    return Set.of(1, 2, 3);
  }

  static Map<String, Integer> usesMapOf() {
    return Map.of("a", 1);
  }

  static Set<Integer> usesCollectorsToSet() {
    return new ArrayList<Integer>().stream().collect(Collectors.toSet());
  }

  static Thread usesThread() {
    return new Thread(() -> {});
  }

  static Map<String, Integer> usesConcurrentMap() {
    return new ConcurrentHashMap<>();
  }

  static long usesGregorianCalendar() {
    return new GregorianCalendar().getTimeInMillis();
  }

  static long readsFileTime(File file) {
    return file.lastModified();
  }

  static int usesDefaultGenerator() {
    return RandomGenerator.getDefault().nextInt();
  }

  static String usesRandomUuid() {
    return UUID.randomUUID().toString();
  }

  static Properties usesProperties() {
    return new Properties();
  }

  static int usesIdentityHashCode(Object o) {
    return System.identityHashCode(o);
  }

  static long usesParallelStream(List<Integer> list) {
    return list.parallelStream().count();
  }

  static void usesParallelSort(int[] values) {
    Arrays.parallelSort(values);
  }

  static void printsToStandardOut() {
    System.out.println("planted");
  }

  static void printsToStandardError() {
    System.err.println("planted");
  }

  static void printsAStackTrace(RuntimeException e) {
    e.printStackTrace();
  }

  static Object asksForTheConsole() {
    return System.console();
  }

  static Object writesToTheOutputDescriptor() {
    return java.io.FileDescriptor.out;
  }

  static void dumpsTheStack() {
    Thread.dumpStack();
  }

  static void logsThroughTheWindowLibrary(com.badlogic.gdx.Application app) {
    app.log("planted", "planted");
  }

  static Object opensASocketChannel() throws java.io.IOException {
    return java.nio.channels.SocketChannel.open();
  }

  static Object usesSecureSockets() throws java.security.NoSuchAlgorithmException {
    return javax.net.ssl.SSLContext.getDefault();
  }

  static boolean usesTheWindowLibrarysNetwork(com.badlogic.gdx.Net net) {
    return net.openURI("http://localhost");
  }

  static Object usesALibraryFromOutside() {
    return org.junit.jupiter.api.Assertions.class;
  }

  static java.net.URI usesTheNetwork() {
    return java.net.URI.create("http://localhost");
  }

  static int usesPresentationCode() {
    return Color.RED.getRGB();
  }

  static int usesHashSet() {
    Set<Integer> set = new java.util.HashSet<>();
    set.add(1);
    return set.size();
  }

  static Object usesSwing() {
    return javax.swing.UIManager.getLookAndFeel();
  }

  static int usesJavaSound() {
    return javax.sound.sampled.AudioSystem.getMixerInfo().length;
  }

  static int usesImageIo() {
    return javax.imageio.ImageIO.getWriterFormatNames().length;
  }

  static int swallowsAnError(String text) {
    try {
      return Integer.parseInt(text);
    } catch (NumberFormatException e) {
      assert e != null;
      return 0;
    }
  }
}
