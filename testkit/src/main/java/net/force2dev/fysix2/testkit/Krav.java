package net.force2dev.fysix2.testkit;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Ties a test to the requirement(s) it demonstrates, by ID from {@code docs/krav/krav.yaml}.
 *
 * <p>The {@code kravCheck} task reads these annotations from the test sources. It fails the build
 * when an ID does not exist, and when a requirement marked {@code klar} has no test (FX_R18.21).
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface Krav {

  /**
   * The requirement IDs, for example {@code "FX_R04.13"}.
   *
   * @return one or more IDs
   */
  String[] value();
}
