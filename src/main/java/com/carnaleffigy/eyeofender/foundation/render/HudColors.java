package com.carnaleffigy.eyeofender.foundation.render;

public final class HudColors {
   public static final int WHITE = 16777215;
   public static final int SOFT_WHITE = 15263976;

   public static int argb(int rgb, float alpha) {
      int a = Math.round(Math.max(0.0F, Math.min(1.0F, alpha)) * 255.0F);
      return a << 24 | rgb & 16777215;
   }

   public static int text(int rgb, float alpha) {
      int a = Math.max(5, Math.round(Math.max(0.0F, Math.min(1.0F, alpha)) * 255.0F));
      return a << 24 | rgb & 16777215;
   }

   private HudColors() {
   }
}
