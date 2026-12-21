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

  static int usesTimer() {
    return new java.util.Timer(true).purge();
  }

  static Set<Integer> usesSetCopyOf() {
    return Set.copyOf(List.of(1));
  }

  static Map<String, Integer> usesMapOfEntries() {
    return Map.ofEntries(Map.entry("a", 1));
  }

  static Map<String, Integer> usesMapCopyOf() {
    return Map.copyOf(new java.util.TreeMap<String, Integer>());
  }

  static Object usesCollectorsToMap() {
    return List.of("a").stream().collect(Collectors.toMap(s -> s, s -> 1));
  }

  static Object usesCollectorsGroupingBy() {
    return List.of("a").stream().collect(Collectors.groupingBy(String::length));
  }

  static Object usesCollectorsGroupingByConcurrent() {
    return List.of("a").stream().collect(Collectors.groupingByConcurrent(String::length));
  }

  static Object usesCollectorsToConcurrentMap() {
    return List.of("a").stream().collect(Collectors.toConcurrentMap(s -> s, s -> 1));
  }

  static Object usesCollectorsToUnmodifiableSet() {
    return List.of("a").stream().collect(Collectors.toUnmodifiableSet());
  }

  static Object usesCollectorsToUnmodifiableMap() {
    return List.of("a").stream().collect(Collectors.toUnmodifiableMap(s -> s, s -> 1));
  }

  static int usesIdentityHashMap() {
    return new java.util.IdentityHashMap<String, Integer>().size();
  }

  static int usesHashtable(java.util.Hashtable<String, Integer> table) {
    return table.size();
  }

  static int usesWeakHashMap() {
    return new java.util.WeakHashMap<String, Integer>().size();
  }

  static long usesStreamParallel() {
    return List.of(1, 2).stream().parallel().count();
  }

  static Object writesToTheErrorDescriptor() {
    return java.io.FileDescriptor.err;
  }

  static boolean usesTheWindowLibrarysNetPackage(com.badlogic.gdx.net.Socket socket) {
    return socket.isConnected();
  }

  static Object opensAServerSocketChannel() throws java.io.IOException {
    return java.nio.channels.ServerSocketChannel.open();
  }

  static Object opensADatagramChannel() throws java.io.IOException {
    return java.nio.channels.DatagramChannel.open();
  }

  static Object opensAnAsynchronousSocketChannel() throws java.io.IOException {
    return java.nio.channels.AsynchronousSocketChannel.open();
  }

  static Object opensAnAsynchronousServerSocketChannel() throws java.io.IOException {
    return java.nio.channels.AsynchronousServerSocketChannel.open();
  }

  static float usesTheWindowLibrarysGraphics(com.badlogic.gdx.graphics.Color colour) {
    return colour.r;
  }

  static String usesLwjgl() {
    return org.lwjgl.Version.getVersion();
  }

  static int logsAnErrorWhereNoOneLooks(String text) {
    try {
      return Integer.parseInt(text);
    } catch (NumberFormatException e) {
      System.getLogger("planted").log(System.Logger.Level.TRACE, "not a number");
      return 0;
    }
  }

  static int onlySaysItWouldThrow(String text) {
    try {
      return Integer.parseInt(text);
    } catch (NumberFormatException e) {
      // No throw here: the caller does not mind.
      assert e != null;
      return 0;
    }
  }
}
