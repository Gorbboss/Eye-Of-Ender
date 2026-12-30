package com.carnaleffigy.eyeofender.content.mobs;

import com.carnaleffigy.eyeofender.foundation.anim.Motion;

public final class HealthTrail {
   private float white = -1.0F;
   private float red;
   private float hold;

   public void update(float target, float dt) {
      target = Motion.clamp01(target);
      if (this.white < 0.0F) {
         this.white = target;
         this.red = target;
      } else {
         if (target < this.white - 1.0E-4F) {
            this.white = target;
            this.hold = 0.45F;
         } else if (target > this.red + 1.0E-4F) {
            this.red = target;
            this.hold = 0.3F;
         }

         if (this.hold > 0.0F) {
            this.hold -= dt * Motion.speed();
         } else {
            this.red = settle(Motion.follow(this.red, target, 5.0F, dt), target, dt);
            this.white = settle(Motion.follow(this.white, target, 5.0F, dt), target, dt);
         }
      }

   }

   private static float settle(float v, float target, float dt) {
      float min = dt * 0.08F;
      return Math.abs(target - v) <= min ? target : v;
   }

   public float white() {
      return Math.min(this.white, this.red);
   }

   public float red() {
      return Math.max(this.white, this.red);
   }
}
