package net.force2dev.fysix2.clientcore;

/**
 * How far apart two colours look, for normal vision and as the three common kinds of colour
 * blindness see them: the simulation of Machado, Oliveira and Fernandes (2009) at full strength,
 * applied to linear sRGB, and the CIEDE2000 colour difference in CIE Lab with the D65 white. About
 * 2 to 5 means "looks the same"; above about 20, "clearly different".
 */
final class ColourDifference {

  /** A kind of colour vision. */
  @SuppressWarnings("ImmutableEnumChecker") // The matrices are never changed.
  enum Vision {
    NORMAL(null),
    PROTAN(
        new double[][] {
          {0.152286, 1.052583, -0.204868},
          {0.114503, 0.786281, 0.099216},
          {-0.003882, -0.048116, 1.051998}
        }),
    DEUTAN(
        new double[][] {
          {0.367322, 0.860646, -0.227968},
          {0.280085, 0.672501, 0.047413},
          {-0.011820, 0.042940, 0.968881}
        }),
    TRITAN(
        new double[][] {
          {1.255528, -0.076749, -0.178779},
          {-0.078411, 0.930809, 0.147602},
          {0.004733, 0.691367, 0.303900}
        });

    private final double[][] matrix;

    Vision(double[][] matrix) {
      this.matrix = matrix;
    }
  }

  private ColourDifference() {}

  /** The CIEDE2000 difference of two colours, 0xRRGGBB, as a kind of vision sees them. */
  static double between(int a, int b, Vision vision) {
    return ciede2000(lab(seen(a, vision)), lab(seen(b, vision)));
  }

  private static double linear(double c) {
    return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
  }

  private static double gamma(double c) {
    double clamped = Math.max(0, Math.min(1, c));
    return clamped <= 0.0031308 ? 12.92 * clamped : 1.055 * Math.pow(clamped, 1 / 2.4) - 0.055;
  }

  /** The colour as the vision sees it, in sRGB from 0 to 1. */
  static double[] seen(int rgb, Vision vision) {
    double[] c = {((rgb >> 16) & 0xFF) / 255.0, ((rgb >> 8) & 0xFF) / 255.0, (rgb & 0xFF) / 255.0};
    if (vision.matrix == null) {
      return c;
    }
    double[] l = {linear(c[0]), linear(c[1]), linear(c[2])};
    double[] out = new double[3];
    for (int i = 0; i < 3; i++) {
      double sum = 0;
      for (int j = 0; j < 3; j++) {
        sum += vision.matrix[i][j] * l[j];
      }
      out[i] = gamma(sum);
    }
    return out;
  }

  /** CIE Lab of an sRGB colour, D65 white. */
  static double[] lab(double[] srgb) {
    double r = linear(srgb[0]);
    double g = linear(srgb[1]);
    double b = linear(srgb[2]);
    double x = (0.4124564 * r + 0.3575761 * g + 0.1804375 * b) / 0.95047;
    double y = 0.2126729 * r + 0.7151522 * g + 0.0721750 * b;
    double z = (0.0193339 * r + 0.1191920 * g + 0.9503041 * b) / 1.08883;
    double fx = f(x);
    double fy = f(y);
    double fz = f(z);
    return new double[] {116 * fy - 16, 500 * (fx - fy), 200 * (fy - fz)};
  }

  private static double f(double t) {
    return t > 216.0 / 24389 ? Math.cbrt(t) : (24389.0 / 27 * t + 16) / 116;
  }

  /** The CIEDE2000 difference of two Lab colours (Sharma, Wu and Dalal 2005). */
  static double ciede2000(double[] lab1, double[] lab2) {
    double c1 = Math.hypot(lab1[1], lab1[2]);
    double c2 = Math.hypot(lab2[1], lab2[2]);
    double cMean = (c1 + c2) / 2;
    double g = 0.5 * (1 - Math.sqrt(Math.pow(cMean, 7) / (Math.pow(cMean, 7) + Math.pow(25, 7))));
    double a1 = (1 + g) * lab1[1];
    double a2 = (1 + g) * lab2[1];
    double c1p = Math.hypot(a1, lab1[2]);
    double c2p = Math.hypot(a2, lab2[2]);
    double h1 = c1p == 0 ? 0 : (Math.toDegrees(Math.atan2(lab1[2], a1)) + 360) % 360;
    double h2 = c2p == 0 ? 0 : (Math.toDegrees(Math.atan2(lab2[2], a2)) + 360) % 360;
    double dL = lab2[0] - lab1[0];
    double dC = c2p - c1p;
    double dh = 0;
    if (c1p * c2p != 0) {
      dh = h2 - h1;
      if (dh > 180) {
        dh -= 360;
      } else if (dh < -180) {
        dh += 360;
      }
    }
    double dH = 2 * Math.sqrt(c1p * c2p) * Math.sin(Math.toRadians(dh / 2));
    double lMean = (lab1[0] + lab2[0]) / 2;
    double cMeanP = (c1p + c2p) / 2;
    double hMean;
    if (c1p * c2p == 0) {
      hMean = h1 + h2;
    } else if (Math.abs(h1 - h2) <= 180) {
      hMean = (h1 + h2) / 2;
    } else if (h1 + h2 < 360) {
      hMean = (h1 + h2 + 360) / 2;
    } else {
      hMean = (h1 + h2 - 360) / 2;
    }
    double t =
        1
            - 0.17 * Math.cos(Math.toRadians(hMean - 30))
            + 0.24 * Math.cos(Math.toRadians(2 * hMean))
            + 0.32 * Math.cos(Math.toRadians(3 * hMean + 6))
            - 0.20 * Math.cos(Math.toRadians(4 * hMean - 63));
    double dTheta = 30 * Math.exp(-Math.pow((hMean - 275) / 25, 2));
    double rc = 2 * Math.sqrt(Math.pow(cMeanP, 7) / (Math.pow(cMeanP, 7) + Math.pow(25, 7)));
    double sl = 1 + 0.015 * Math.pow(lMean - 50, 2) / Math.sqrt(20 + Math.pow(lMean - 50, 2));
    double sc = 1 + 0.045 * cMeanP;
    double sh = 1 + 0.015 * cMeanP * t;
    double rt = -Math.sin(Math.toRadians(2 * dTheta)) * rc;
    return Math.sqrt(
        Math.pow(dL / sl, 2)
            + Math.pow(dC / sc, 2)
            + Math.pow(dH / sh, 2)
            + rt * (dC / sc) * (dH / sh));
  }

  /** The hue angle of a colour in Lab, in degrees, 0 to 360. */
  static double hue(int rgb) {
    double[] lab = lab(seen(rgb, Vision.NORMAL));
    double degrees = Math.toDegrees(Math.atan2(lab[2], lab[1]));
    return degrees < 0 ? degrees + 360 : degrees;
  }
}
