package com.carnaleffigy.eyeofender.compat.oculus;

import java.lang.reflect.Method;

public final class ShaderPacks {
   private static final String IRIS_API = "net.irisshaders.iris.api.v0.IrisApi";
   private static Object api;
   private static Method shadowPass;
   private static boolean looked;

   private ShaderPacks() {
   }

   public static boolean renderingShadows() {
      if (!looked) {
         looked = true;

         try {
            Class<?> type = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            api = type.getMethod("getInstance").invoke((Object)null);
            shadowPass = type.getMethod("isRenderingShadowPass");
         } catch (Throwable var2) {
            api = null;
            shadowPass = null;
         }
      }

      if (shadowPass == null) {
         return false;
      } else {
         try {
            return (Boolean)shadowPass.invoke(api);
         } catch (Throwable var1) {
            shadowPass = null;
            return false;
         }
      }
   }
}
