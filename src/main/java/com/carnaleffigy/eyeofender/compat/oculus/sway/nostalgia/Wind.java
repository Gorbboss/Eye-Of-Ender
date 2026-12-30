package com.carnaleffigy.eyeofender.compat.oculus.sway.nostalgia;

import com.carnaleffigy.eyeofender.compat.oculus.sway.Glsl;
import com.carnaleffigy.eyeofender.compat.oculus.sway.NoiseImage;
import javax.annotation.Nullable;

final class Wind {
   private static final double ANGLE = 1.0471975511965976;
   private static final double COS = Math.cos(1.0471975511965976);
   private static final double SIN = Math.sin(1.0471975511965976);
   @Nullable
   private final NoiseImage noise;
   private final float intensity;

   Wind(NoiseImage noise, float intensity) {
      this.noise = noise;
      this.intensity = intensity;
   }

   float[] at(double x, double y, double z, double tick, float amp) {
      double px = COS * x + SIN * z;
      double pz = COS * z - SIN * x;
      float gust = macroGust(px, y, pz, tick);
      float wave = wave(px, pz, tick, 1.2);
      float macroX = gust + wave;
      float macroY = gust * 0.1F - wave * 0.1F;
      float a = this.value(px * 2.8 + tick * 0.6, y * 2.8 + tick * 0.3, pz * 2.8 + tick * 0.48);
      float b = this.value(px * 3.9 + tick * 0.364, y * 3.9 + tick * 0.364, pz * 3.9 + tick * 0.52);
      float c = this.value(px * 4.3 + tick * 0.45, y * 4.3 + tick * 0.36, pz * 4.3 + tick * 0.405);
      float microX = a - b + c + 0.2F;
      float microY = a * 0.7F + b * 0.5F + c * 0.8F;
      float calm = Math.max(wave(px * 0.05, pz * 0.05, tick, 0.1) + 0.6F, 0.0F) * 0.5F + 0.2F;
      float scale = 0.75F * amp * this.intensity;
      return new float[]{-(macroX * 0.33F + microX * calm * 1.1F) * scale, (macroY * 0.33F + microY * calm * 1.1F) * scale};
   }

   private static float macroGust(double x, double y, double z, double tick) {
      double p = x + z + y * 0.2;
      return Glsl.sin(tick + p) * 0.7F + 0.2F + (float)Math.cos(tick * 0.655 + p) * 0.7F + 0.2F;
   }

   private static float wave(double x, double z, double tick, double speed) {
      return Glsl.sin(tick * speed + (x + z) * 0.5) * 0.68F + 0.2F;
   }

   private float value(double x, double y, double z) {
      if (this.noise == null) {
         return 0.0F;
      } else {
         double fx = Math.floor(x);
         double fy = Math.floor(y);
         double fz = Math.floor(z);
         double u = fx - 97.0 * fz + (x - fx);
         double v = fy - 97.0 * fz + (y - fy);
         float r = this.noise.red(u / 256.0, v / 256.0);
         float g = this.noise.green(u / 256.0, v / 256.0);
         return Glsl.smooth(Glsl.mix(r, g, (float)(z - fz)));
      }
   }
}
