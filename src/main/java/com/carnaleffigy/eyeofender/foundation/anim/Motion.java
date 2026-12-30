package com.carnaleffigy.eyeofender.foundation.anim;

import java.util.function.DoubleSupplier;

public final class Motion {
   public static final float FAST = 140.0F;
   public static final float NORMAL = 180.0F;
   public static final float SLOW = 260.0F;
   private static final float BACK = 1.25F;
   private static DoubleSupplier speedSource = () -> {
      return 1.0;
   };

   private Motion() {
   }

   public static float clamp01(float t) {
      return t < 0.0F ? 0.0F : (t > 1.0F ? 1.0F : t);
   }

   public static float out(float t) {
      t = clamp01(t);
      float u = 1.0F - t;
      return 1.0F - u * u * u;
   }

   public static float in(float t) {
      t = clamp01(t);
      return t * t * t;
   }

   public static float inOut(float t) {
      t = clamp01(t);
      return t < 0.5F ? 4.0F * t * t * t : 1.0F - (float)Math.pow((double)(-2.0F * t + 2.0F), 3.0) / 2.0F;
   }

   public static float pop(float t) {
      t = clamp01(t);
      float u = t - 1.0F;
      return 1.0F + 2.25F * u * u * u + 1.25F * u * u;
   }

   public static void speedFrom(DoubleSupplier source) {
      speedSource = source;
   }

   public static float speed() {
      try {
         return (float)speedSource.getAsDouble();
      } catch (RuntimeException var1) {
         return 1.0F;
      }
   }

   public static float progress(long startMs, float durationMs) {
      return clamp01((float)(System.currentTimeMillis() - startMs) * speed() / Math.max(1.0F, durationMs));
   }

   public static float follow(float value, float target, float rate, float dt) {
      return value + (target - value) * (1.0F - (float)Math.exp((double)(-rate * dt * speed())));
   }

   public static final class Fade {
      private final float inMs;
      private final float outMs;
      private float level;
      private boolean target;
      private long last;

      public Fade(float inMs, float outMs) {
         this.inMs = inMs;
         this.outMs = outMs;
      }

      public Fade set(boolean on) {
         this.update();
         this.target = on;
         return this;
      }

      public Fade snap(boolean on) {
         this.target = on;
         this.level = on ? 1.0F : 0.0F;
         this.last = System.currentTimeMillis();
         return this;
      }

      private void update() {
         long now = System.currentTimeMillis();
         if (this.last != 0L) {
            float step = (float)(now - this.last) * Motion.speed();
            this.level = this.target ? Math.min(1.0F, this.level + step / this.inMs) : Math.max(0.0F, this.level - step / this.outMs);
         }

         this.last = now;
      }

      public float value() {
         this.update();
         return this.level;
      }

      public float eased() {
         float v = this.value();
         return this.target ? Motion.out(v) : 1.0F - Motion.in(1.0F - v);
      }

      public boolean visible() {
         return this.value() > 0.001F;
      }

      public boolean target() {
         return this.target;
      }
   }

   public static final class Clock {
      private long last;

      public float tick() {
         long now = System.nanoTime();
         float dt = this.last == 0L ? 0.0F : Math.min(0.1F, (float)(now - this.last) / 1.0E9F);
         this.last = now;
         return dt;
      }
   }
}
