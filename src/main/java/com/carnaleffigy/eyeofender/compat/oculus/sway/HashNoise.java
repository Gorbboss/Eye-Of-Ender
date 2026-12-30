package com.carnaleffigy.eyeofender.compat.oculus.sway;

import java.util.Locale;

public final class HashNoise {
   private static final float TURN = 0.15915494F;
   private final Gpu gpu;

   private HashNoise(Gpu gpu) {
      this.gpu = gpu;
   }

   public static HashNoise forVendor(String vendor) {
      String name = vendor.toLowerCase(Locale.ROOT);
      return name.contains("nvidia") ? new HashNoise(HashNoise.Gpu.NVIDIA) : new HashNoise(!name.contains("amd") && !name.contains("ati ") ? HashNoise.Gpu.OTHER : HashNoise.Gpu.AMD);
   }

   public float noise(float x, float y) {
      float fx = (float)Math.floor((double)x);
      float fy = (float)Math.floor((double)y);
      float tx = Glsl.smooth(x - fx);
      float ty = Glsl.smooth(y - fy);
      float n0 = Glsl.mix(this.hash(fx, fy), this.hash(fx, fy + 1.0F), ty);
      float n1 = Glsl.mix(this.hash(fx + 1.0F, fy), this.hash(fx + 1.0F, fy + 1.0F), ty);
      return Glsl.mix(n0, n1, tx) - 0.5F;
   }

   private float hash(float x, float y) {
      float dot = this.gpu == HashNoise.Gpu.NVIDIA ? Math.fma(y, 4.1414F, x * 12.9898F) : x * 12.9898F + y * 4.1414F;
      return Glsl.fract(this.sin(dot) * 43758.547F);
   }

   private float sin(float x) {
      if (this.gpu == HashNoise.Gpu.OTHER) {
         return (float)Math.sin((double)x);
      } else {
         double exact = (double)x * 0.15915493667125702;
         float turns = (float)exact;
         if (this.gpu == HashNoise.Gpu.NVIDIA && (double)Math.abs(turns) > Math.abs(exact)) {
            turns = Math.nextAfter(turns, 0.0);
         }

         return (float)Math.sin(((double)turns - Math.rint((double)turns)) * 3.141592653589793 * 2.0);
      }
   }

   private static enum Gpu {
      NVIDIA,
      AMD,
      OTHER;
   }
}
