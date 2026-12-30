package com.carnaleffigy.eyeofender.content.label;

import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;

public final class Focus {
   private Object candidate;
   private long since;

   public boolean settledOn(Object target) {
      long now = System.currentTimeMillis();
      if (target == null) {
         this.candidate = null;
         return false;
      } else {
         if (!target.equals(this.candidate)) {
            this.candidate = target;
            this.since = now;
         }

         return now - this.since >= delayMillis();
      }
   }

   private static long delayMillis() {
      try {
         return Math.round((Double)EoeConfig.HUD_DELAY.get() * 1000.0);
      } catch (Throwable var1) {
         return 0L;
      }
   }
}
