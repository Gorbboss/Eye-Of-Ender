package com.carnaleffigy.eyeofender.content.nameplates;

import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;

public final class Nameplates {
   private Nameplates() {
   }

   public static int background(int vanilla) {
      return (Boolean)WidgetConfig.NAMEPLATE_CLEAN.get() ? 0 : vanilla;
   }

   public static int light(int vanilla) {
      return (Boolean)WidgetConfig.NAMEPLATE_CLEAN.get() ? 15728880 : vanilla;
   }

   public static boolean shadow(boolean vanilla) {
      return vanilla || (Boolean)WidgetConfig.NAMEPLATE_CLEAN.get() && (Boolean)WidgetConfig.NAMEPLATE_SHADOW.get();
   }
}
