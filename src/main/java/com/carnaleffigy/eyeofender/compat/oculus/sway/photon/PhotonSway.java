package com.carnaleffigy.eyeofender.compat.oculus.sway.photon;

import com.carnaleffigy.eyeofender.compat.oculus.PackOptions;
import com.carnaleffigy.eyeofender.compat.oculus.sway.Glsl;
import com.carnaleffigy.eyeofender.compat.oculus.sway.NoiseImage;
import com.carnaleffigy.eyeofender.compat.oculus.sway.PackSway;
import com.carnaleffigy.eyeofender.compat.oculus.sway.SwayFrame;
import javax.annotation.Nullable;

public final class PhotonSway implements PackSway {
   public static final String NOISE = "image/noise.png";
   private static final int SMALL_PLANTS = 10002;
   private static final int TALL_LOWER = 10003;
   private static final int TALL_UPPER = 10004;
   private static final int LEAVES = 10005;
   private static final int OPEN_EYEBLOSSOM = 10059;
   private static final float WIND_SPEED = 0.3F;
   private static final double GOLDEN_RATIO = 0.5 + 0.5 * Math.sqrt(5.0);
   private static final double GOLDEN_ANGLE;
   private static final double DIR_X;
   private static final double DIR_Z;
   private final boolean plants;
   private final boolean leaves;
   private final Weather weather;
   @Nullable
   private final NoiseImage noise;

   public PhotonSway(PackOptions options, NoiseImage noise) {
      this.plants = options.flag("WAVING_PLANTS", true) && noise != null;
      this.leaves = options.flag("WAVING_LEAVES", true) && noise != null;
      this.weather = new Weather(options);
      this.noise = noise;
   }

   public boolean moves(int id) {
      boolean var10000;
      switch (id) {
         case 10002:
         case 10003:
         case 10004:
         case 10059:
            var10000 = this.plants;
            break;
         case 10005:
            var10000 = this.leaves;
            break;
         default:
            var10000 = false;
      }

      return var10000;
   }

   public void offset(SwayFrame frame, int id, int sky, double x, double y, double z, boolean top, float[] out) {
      float light = (float)sky * 16.0F / 240.0F;
      float strength = light * light * (0.25F + 0.66F * frame.rain());
      switch (id) {
         case 10002:
         case 10003:
         case 10059:
            if (top) {
               this.wind(frame, x, y, z, strength, false, out);
               push(frame, x, y, z, out);
            }
            break;
         case 10004:
            this.wind(frame, x, y, z, strength, top, out);
            push(frame, x, y, z, out);
            break;
         case 10005:
            this.wind(frame, x, y, z, strength * 0.5F, false, out);
      }

   }

   private void wind(SwayFrame frame, double x, double y, double z, float strength, boolean tallTop, float[] out) {
      if (frame.overworld()) {
         strength *= 0.5F + this.weather.wind(frame);
      }

      double t = (double)(0.3F * frame.time());
      float gust = this.noise == null ? 0.0F : this.noise.green(0.05 * (x + DIR_X * t), 0.05 * (z + DIR_Z * t));
      gust *= gust;
      float gx = (float)DIR_X * gust;
      float gy = 0.1F * gust;
      float gz = (float)DIR_Z * gust;
      float wx = wobble(32.0 * x + 3.0 * t);
      float wy = wobble(32.0 * y + 3.0 * t + GOLDEN_ANGLE);
      float wz = wobble(32.0 * z + 3.0 * t + 2.0 * GOLDEN_ANGLE);
      float gustScale = tallTop ? 2.0F : 1.0F;
      float wobbleScale = tallTop ? 0.05F : 0.1F;
      out[0] += strength * (gx * gustScale + wx * wobbleScale);
      out[1] += strength * (gy * gustScale + wy * wobbleScale);
      out[2] += strength * (gz * gustScale + wz * wobbleScale);
   }

   private static float wobble(double p) {
      return Glsl.sin(p) + 0.5F * Glsl.sin(2.0 * p) + 0.25F * Glsl.sin(4.0 * p);
   }

   private static void push(SwayFrame frame, double x, double y, double z, float[] out) {
      double tx = frame.eyeX() - x;
      double ty = frame.eyeY() - y;
      double tz = frame.eyeZ() - z;
      double falloff = Math.pow(2.0, -Math.sqrt(36.0 * tx * tx + 4.0 * ty * ty + 36.0 * tz * tz));
      out[0] += (float)(-6.0 * tx * falloff);
      out[2] += (float)(-6.0 * tz * falloff);
   }

   static {
      GOLDEN_ANGLE = 6.283185307179586 / GOLDEN_RATIO / GOLDEN_RATIO;
      DIR_X = Math.cos(Math.toRadians(30.0));
      DIR_Z = Math.sin(Math.toRadians(30.0));
   }
}
