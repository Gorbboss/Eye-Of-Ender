package com.carnaleffigy.eyeofender.foundation.render;

import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class Projection {
   private static final Matrix4f PROJECTION = new Matrix4f();
   private static final Matrix4f VIEW = new Matrix4f();
   private static final Vector4f TMP = new Vector4f();
   private static Vec3 camera;
   private static boolean valid;

   public static void capture(Matrix4f projection, Matrix4f view, Vec3 cameraPos) {
      PROJECTION.set(projection);
      VIEW.set(view);
      camera = cameraPos;
      valid = true;
   }

   public static boolean project(double x, double y, double z, float guiWidth, float guiHeight, float[] out) {
      if (!valid) {
         return false;
      } else {
         TMP.set((float)(x - camera.x), (float)(y - camera.y), (float)(z - camera.z), 1.0F);
         VIEW.transform(TMP);
         PROJECTION.transform(TMP);
         if (!TMP.isFinite() || TMP.w <= 0.05F) {
            return false;
         } else {
            float nx = TMP.x / TMP.w;
            float ny = TMP.y / TMP.w;
            if (!Float.isFinite(nx) || !Float.isFinite(ny)) return false;
            out[0] = (nx * 0.5F + 0.5F) * guiWidth;
            out[1] = (0.5F - ny * 0.5F) * guiHeight;
            return true;
         }
      }
   }

   private Projection() {
   }

   static {
      camera = Vec3.ZERO;
   }
}
