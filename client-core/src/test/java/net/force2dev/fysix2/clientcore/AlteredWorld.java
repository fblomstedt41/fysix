package net.force2dev.fysix2.clientcore;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * A world as a real one is, but for the answers a test gives: a ship moved, a wave under way. What
 * is heard can then be tried against a situation set up exactly.
 */
final class AlteredWorld {

  private final WorldView base;
  private final Map<String, Function<Object[], Object>> answers = new LinkedHashMap<>();

  AlteredWorld(WorldView base) {
    this.base = base;
  }

  /** Answers a method of the world, by name, with the test's answer from now on. */
  AlteredWorld answer(String method, Function<Object[], Object> answer) {
    answers.put(method, answer);
    return this;
  }

  /** The world with the test's answers. */
  WorldView view() {
    return (WorldView)
        Proxy.newProxyInstance(
            WorldView.class.getClassLoader(),
            new Class<?>[] {WorldView.class},
            (proxy, method, args) -> {
              Function<Object[], Object> answer = answers.get(method.getName());
              if (answer != null) {
                return answer.apply(args);
              }
              try {
                return method.invoke(base, args);
              } catch (InvocationTargetException e) {
                throw e.getCause();
              }
            });
  }
}
