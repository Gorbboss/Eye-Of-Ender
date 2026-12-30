package com.carnaleffigy.eyeofender.compat.oculus.sway;

public final class Glsl {
   public static final float PI = 3.1415927F;

   private Glsl() {
   }

   public static float fract(float x) {
      return x - (float)Math.floor((double)x);
   }

   public static double fract(double x) {
      return x - Math.floor(x);
   }

   public static float mix(float a, float b, float t) {
      return a + (b - a) * t;
   }

   public static float clamp(float x, float min, float max) {
      return Math.max(min, Math.min(max, x));
   }

   public static float smooth(float x) {
      return x * x * (3.0F - 2.0F * x);
   }

   public static float sin(double x) {
      return (float)Math.sin(x);
   }
}
