package net.force2dev.fysix2.archtest.planted.gdx;

/**
 * Fixture: a libGDX module that reaches the platform past libGDX, once for each way the rule bans
 * (FX_R18.02).
 */
public final class PlatformBypass {

  private PlatformBypass() {}

  static Object usesAwt() {
    return java.awt.Toolkit.getDefaultToolkit();
  }

  static Object usesSwing() {
    return javax.swing.UIManager.getLookAndFeel();
  }

  static boolean usesJavaFx() {
    return javafx.application.Platform.isFxApplicationThread();
  }

  static String usesLwjgl() {
    return org.lwjgl.Version.getVersion();
  }

  static int usesJavaSound() {
    return javax.sound.sampled.AudioSystem.getMixerInfo().length;
  }

  static int usesImageIo() {
    return javax.imageio.ImageIO.getReaderFormatNames().length;
  }
}
