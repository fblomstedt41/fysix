package net.force2dev.fysix2.archtest;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.AccessTarget;
import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaAccess;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * The architecture rules that Gradle's module dependencies cannot express.
 *
 * <p>Each rule takes the root package it applies to, so that the same rule can be run against the
 * real code and against deliberately broken fixture classes that prove the rule bites.
 *
 * <p>The determinism rules look at every access a class makes (calls, method references,
 * constructor calls, field accesses) and at every type it depends on. They cannot see behaviour: a
 * final static field of a mutable type, or floating point computed in a different order on two code
 * paths, passes. Those are for the reviewer.
 */
final class ArchitectureRules {

  private static final Set<String> HASH_ORDERED =
      Set.of(
          "java.util.HashMap",
          "java.util.HashSet",
          "java.util.IdentityHashMap",
          "java.util.Hashtable",
          "java.util.Properties",
          "java.util.WeakHashMap");

  private static final Set<String> UNORDERED_COLLECTORS =
      Set.of(
          "toSet",
          "toMap",
          "groupingBy",
          "groupingByConcurrent",
          "toConcurrentMap",
          "toUnmodifiableSet",
          "toUnmodifiableMap");

  private static final Set<String> NETWORK_CHANNELS =
      Set.of(
          "java.nio.channels.SocketChannel",
          "java.nio.channels.ServerSocketChannel",
          "java.nio.channels.DatagramChannel",
          "java.nio.channels.AsynchronousSocketChannel",
          "java.nio.channels.AsynchronousServerSocketChannel");

  private ArchitectureRules() {}

  /** No wall clock: the simulation's only time is its tick counter (FX_R04.03). */
  static ArchRule noWallClock(String root) {
    return rule(
        root,
        "read the clock (FX_R04.03)",
        access ->
            targets(access, "java.lang.System", "currentTimeMillis")
                || targets(access, "java.lang.System", "nanoTime")
                || targets(access, "java.io.File", "lastModified"),
        type ->
            type.getPackageName().startsWith("java.time")
                || type.getName().equals("java.util.Date")
                || type.isAssignableTo(java.util.Calendar.class)
                || type.getName().equals("java.util.Timer"));
  }

  /** {@code Math} may differ between platforms; {@code StrictMath} does not (FX_R18.05). */
  static ArchRule strictMathOnly(String root) {
    return rule(
        root,
        "use Math; use StrictMath (FX_R18.05)",
        access -> false,
        type -> type.getName().equals("java.lang.Math"));
  }

  /** Randomness must come from a {@code SplittableRandom} created with a seed (FX_R18.05). */
  static ArchRule seededRandomOnly(String root) {
    return rule(
        root,
        "use randomness without a given seed (FX_R18.05)",
        access ->
            (targets(access, "java.util.SplittableRandom", "<init>") && parameterCount(access) == 0)
                || (targets(access, "java.util.Collections", "shuffle")
                    && parameterCount(access) == 1)
                || targets(access, "java.util.UUID", "randomUUID"),
        type ->
            type.isAssignableTo(java.util.Random.class)
                || type.getPackageName().equals("java.util.random"));
  }

  /** Collections whose iteration order can differ between runs are banned (FX_R18.05). */
  static ArchRule stableIterationOrder(String root) {
    return rule(
        root,
        "use collections with unstable iteration order (FX_R18.05)",
        access ->
            (ownedBy(access, "java.util.Set") && isOneOf(access, "of", "copyOf"))
                || (ownedBy(access, "java.util.Map")
                    && isOneOf(access, "of", "ofEntries", "copyOf"))
                || (ownedBy(access, "java.util.stream.Collectors")
                    && UNORDERED_COLLECTORS.contains(access.getName()))
                || targets(access, "java.lang.System", "identityHashCode"),
        type -> HASH_ORDERED.contains(type.getName()));
  }

  /** One thread: scheduling must never decide an outcome (FX_R04.03). */
  static ArchRule singleThreaded(String root) {
    return rule(
        root,
        "use threads or concurrent utilities (FX_R04.03)",
        access ->
            isOneOf(access, "parallelStream", "parallel")
                || (ownedBy(access, "java.util.Arrays") && access.getName().startsWith("parallel")),
        type ->
            type.getName().equals("java.lang.Thread")
                || type.getPackageName().startsWith("java.util.concurrent"));
  }

  /** State that outlives a simulation instance makes two runs differ (FX_R04.03). */
  static ArchRule noMutableStaticState(String root) {
    return fields()
        .that()
        .areDeclaredInClassesThat()
        .resideInAPackage(root + "..")
        .and()
        .areStatic()
        .should()
        .beFinal()
        .as("static fields in " + root + " must be final (FX_R04.03)");
  }

  /** A game module shows an {@code api} package; everything else is {@code internal}. */
  static ArchRule onlyApiAndInternalPackages(String moduleRoot) {
    return classes()
        .that()
        .resideInAPackage(moduleRoot + "..")
        .should()
        .resideInAnyPackage(moduleRoot + ".api..", moduleRoot + ".internal..")
        .as("classes in " + moduleRoot + " must be in its api or internal package (FX_R18.03)");
  }

  /** Only a module's {@code api} package is visible to other modules (FX_R18.03). */
  static ArchRule internalsStayInside(String moduleRoot, String allRoot) {
    return noClasses()
        .that()
        .resideInAPackage(allRoot + "..")
        .and()
        .resideOutsideOfPackage(moduleRoot + "..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage(moduleRoot + ".internal..")
        .as("only " + moduleRoot + " itself may use " + moduleRoot + ".internal (FX_R18.03)");
  }

  /**
   * Messages go through a logger, never straight to the console, and an exception is never just
   * printed and forgotten (FX_R18.10). The window library's own log calls write to the console too
   * and are banned with the rest. Calls are recognised by name, because the window library's types
   * are not on this module's class path.
   */
  static ArchRule noConsoleOutput(String root) {
    return rule(
        root,
        "write to the console; use a logger (FX_R18.10)",
        access ->
            targets(access, "java.lang.System", "out")
                || targets(access, "java.lang.System", "err")
                || targets(access, "java.lang.System", "console")
                || targets(access, "java.io.FileDescriptor", "out")
                || targets(access, "java.io.FileDescriptor", "err")
                || targets(access, "java.lang.Thread", "dumpStack")
                || access.getName().equals("printStackTrace")
                || (ownedBy(access, "com.badlogic.gdx.Application")
                    && isOneOf(access, "log", "error", "debug")),
        type -> false);
  }

  /**
   * The physics is the game's own code: the simulation uses the Java library and the game's own
   * modules, and no library from outside (FX_R18.04).
   */
  static ArchRule ownCodeOnly(String root, String allRoot) {
    return ownCodeOnly(root, allRoot, List.of());
  }

  /**
   * As {@link #ownCodeOnly(String, String)}, but for one or more libraries a module is built on.
   */
  static ArchRule ownCodeOnly(String root, String allRoot, List<String> allowed) {
    return rule(
        root,
        "use a library from outside the game (FX_R18.04)",
        access -> false,
        type -> {
          String name = type.getBaseComponentType().getPackageName();
          return !name.isEmpty()
              && !name.startsWith("java.")
              && !name.startsWith(allRoot)
              && !startsWithAny(name, allowed);
        });
  }

  /** Through wave W9 the game has no network code, so it plays without a connection (FX_R19.07). */
  static ArchRule noNetwork(String root) {
    return rule(
        root,
        "use the network (FX_R19.07)",
        access -> false,
        type ->
            startsWithAny(
                    type.getPackageName(), List.of("java.net", "javax.net", "com.badlogic.gdx.net"))
                || type.getName().equals("com.badlogic.gdx.Net")
                || NETWORK_CHANNELS.contains(type.getName()));
  }

  /** The pure modules must not touch graphics, audio or windowing (FX_R18.03). */
  static ArchRule noPresentationLibraries(String root) {
    return rule(
        root,
        "use graphics, audio or windowing (FX_R18.03)",
        access -> false,
        type ->
            startsWithAny(
                type.getPackageName(),
                List.of(
                    "com.badlogic",
                    "org.lwjgl",
                    "java.awt",
                    "javax.swing",
                    "javax.sound",
                    "javax.imageio")));
  }

  /**
   * The libGDX modules reach the platform only through libGDX (FX_R18.02): graphics, sound, input
   * and the window go through its classes, never straight to AWT, Swing, JavaFX, LWJGL, Java Sound
   * or ImageIO. LWJGL's backend is reached through libGDX's own classes for it ({@code
   * com.badlogic.gdx.backends.lwjgl3}), which this rule allows; nothing in the game is exempt.
   */
  static ArchRule platformOnlyThroughLibGdx(String root) {
    return rule(
        root,
        "reach the platform past libGDX (FX_R18.02)",
        access -> false,
        type ->
            startsWithAny(
                type.getBaseComponentType().getPackageName(),
                List.of(
                    "java.awt",
                    "javax.swing",
                    "javafx",
                    "org.lwjgl",
                    "javax.sound",
                    "javax.imageio")));
  }

  /**
   * The editor's interface is built with libGDX's scene2d.ui and VisUI (FX_R18.15): its widgets are
   * VisUI's, so no widget of scene2d.ui's own is made in it; the skin is scene2d.ui's, which VisUI
   * loads.
   */
  static ArchRule editorWidgetsFromVisUi(String root) {
    return rule(
        root,
        "make a scene2d.ui widget that is not VisUI's (FX_R18.15)",
        access ->
            access.getName().equals("<init>")
                && access.getTargetOwner().getPackageName().equals(SCENE2D_UI)
                && !access.getTargetOwner().getName().equals(SCENE2D_UI + ".Skin"),
        type -> false);
  }

  private static final String SCENE2D_UI = "com.badlogic.gdx.scenes.scene2d.ui";

  /**
   * Which of the libraries the editor's interface is built with (FX_R18.15) the classes under a
   * root do not use: VisUI, and scene2d, whose stage holds the widgets.
   *
   * @return the packages of the libraries not used, empty when both are
   */
  static List<String> uiLibrariesMissing(JavaClasses classes, String root) {
    List<String> missing = new java.util.ArrayList<>();
    for (String library : List.of("com.kotcrab.vis.ui", "com.badlogic.gdx.scenes.scene2d")) {
      boolean used = false;
      for (JavaClass type : classes) {
        if (!type.getPackageName().startsWith(root)) {
          continue;
        }
        for (Dependency dependency : type.getDirectDependenciesFromSelf()) {
          used |= dependency.getTargetClass().getPackageName().startsWith(library);
        }
      }
      if (!used) {
        missing.add(library);
      }
    }
    return missing;
  }

  private static ArchRule rule(
      String root,
      String ban,
      Predicate<JavaAccess<?>> bannedAccess,
      Predicate<JavaClass> bannedType) {
    ArchCondition<JavaClass> condition =
        new ArchCondition<>("not " + ban) {
          @Override
          public void check(JavaClass item, ConditionEvents events) {
            for (JavaAccess<?> access : item.getAccessesFromSelf()) {
              if (bannedAccess.test(access)) {
                events.add(SimpleConditionEvent.violated(access, access.getDescription()));
              }
            }
            for (Dependency dependency : item.getDirectDependenciesFromSelf()) {
              if (bannedType.test(dependency.getTargetClass())) {
                events.add(SimpleConditionEvent.violated(dependency, dependency.getDescription()));
              }
            }
          }
        };
    return classes()
        .that()
        .resideInAPackage(root + "..")
        .should(condition)
        .as("code in " + root + " must not " + ban);
  }

  private static boolean ownedBy(JavaAccess<?> access, String owner) {
    return access.getTargetOwner().getName().equals(owner);
  }

  private static boolean targets(JavaAccess<?> access, String owner, String name) {
    return ownedBy(access, owner) && access.getName().equals(name);
  }

  private static boolean isOneOf(JavaAccess<?> access, String... names) {
    return List.of(names).contains(access.getName());
  }

  private static int parameterCount(JavaAccess<?> access) {
    if (access.getTarget() instanceof AccessTarget.CodeUnitAccessTarget target) {
      return target.getRawParameterTypes().size();
    }
    return -1;
  }

  private static boolean startsWithAny(String value, List<String> prefixes) {
    for (String prefix : prefixes) {
      if (value.startsWith(prefix)) {
        return true;
      }
    }
    return false;
  }
}
