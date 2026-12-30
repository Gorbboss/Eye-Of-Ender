package com.carnaleffigy.eyeofender.compat.oculus.sway;

final class Smoothed {
   private static final double LN_2 = Math.log(2.0);
   private final float up;
   private final float down;
   private float value;
   private boolean set;

   Smoothed(float halfLifeUp, float halfLifeDown) {
      this.up = (float)(LN_2 / (double)(halfLifeUp * 0.1F));
      this.down = (float)(LN_2 / (double)(halfLifeDown * 0.1F));
   }

   float update(float target, float seconds) {
      if (!this.set) {
         this.set = true;
         this.value = target;
         return this.value;
      } else {
         float decay = target > this.value ? this.up : this.down;
         float factor = 1.0F - (float)Math.exp((double)(-decay * seconds));
         this.value += (target - this.value) * factor;
         return this.value;
      }
   }
}
