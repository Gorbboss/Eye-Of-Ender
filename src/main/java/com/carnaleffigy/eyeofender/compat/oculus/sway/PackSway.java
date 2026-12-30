package com.carnaleffigy.eyeofender.compat.oculus.sway;

public interface PackSway {
   boolean moves(int var1);

   default boolean rigid(int id) {
      return false;
   }

   void offset(SwayFrame var1, int var2, int var3, double var4, double var6, double var8, boolean var10, float[] var11);
}
