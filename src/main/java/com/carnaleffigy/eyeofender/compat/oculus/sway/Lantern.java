package com.carnaleffigy.eyeofender.compat.oculus.sway;

public final class Lantern {
   private static final float RANGE = 0.050265487F;

   private Lantern() {
   }

   public static void swing(float x, float y, float z, float t, float[] out) {
      float fx = Glsl.fract(x) - 0.5F;
      float fy = Glsl.fract(Glsl.fract(y) - 0.001F) - 1.0F;
      float fz = Glsl.fract(z) - 0.5F;
      float offset = (x - fx) * 2.4F + (y - fy) * 2.7F + (z - fz) * 2.2F;
      float rx = Glsl.sin((double)(t + offset)) * 0.050265487F;
      float ry = Glsl.sin((double)(t * 1.7F + offset)) * 0.050265487F;
      float rz = Glsl.sin((double)(t * 1.4F + offset)) * 0.050265487F;
      float cz = (float)Math.cos((double)rz);
      float sz = (float)Math.sin((double)rz);
      float ax = cz * fx + sz * fy;
      float ay = -sz * fx + cz * fy;
      float cy = (float)Math.cos((double)ry);
      float sy = (float)Math.sin((double)ry);
      float bx = cy * ax - sy * fz;
      float bz = sy * ax + cy * fz;
      float cx = (float)Math.cos((double)rx);
      float sx = (float)Math.sin((double)rx);
      float ny = cx * ay + sx * bz;
      float nz = -sx * ay + cx * bz;
      out[0] += bx - fx;
      out[1] += ny - fy;
      out[2] += nz - fz;
   }
}
