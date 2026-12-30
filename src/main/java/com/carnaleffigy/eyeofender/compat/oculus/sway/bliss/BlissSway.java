package com.carnaleffigy.eyeofender.compat.oculus.sway.bliss;

import com.carnaleffigy.eyeofender.compat.oculus.PackOptions;
import com.carnaleffigy.eyeofender.compat.oculus.sway.Glsl;
import com.carnaleffigy.eyeofender.compat.oculus.sway.PackSway;
import com.carnaleffigy.eyeofender.compat.oculus.sway.SwayFrame;

public final class BlissSway implements PackSway {
   private static final int GRASS_SHORT = 12;
   private static final int GRASS_TALL_LOWER = 13;
   private static final int GRASS_TALL_UPPER = 14;
   private static final int SAPLING = 15;
   private static final int HANGING = 17;
   private static final int GROUND_WAVING = 54;
   private static final int GROUND_WAVING_VERTICAL = 55;
   private static final int AIR_WAVING = 56;
   private static final double REACH = 64.0;
   private static final double TURN = 150.796447372;
   private final boolean wavy;
   private final float strength;
   private final float speed;

   public BlissSway(PackOptions options) {
      this.wavy = options.flag("WAVY_PLANTS", true);
      this.strength = options.number("WAVY_STRENGTH", 1.0F);
      this.speed = options.number("WAVY_SPEED", 1.0F);
   }

   public boolean moves(int id) {
      boolean var10000;
      if (this.wavy) {
         switch (id) {
            case 12:
            case 13:
            case 14:
            case 15:
            case 17:
            case 54:
            case 55:
            case 56:
               var10000 = true;
               return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   public void offset(SwayFrame frame, int id, int sky, double x, double y, double z, boolean top, float[] out) {
      if (this.anchoredFree(id, top) && !(Math.abs(frame.depth(x, y, z)) >= 64.0)) {
         float light = (float)sky * 16.0F / 240.0F;
         double t = (double)frame.time();
         double spin = 150.796447372 * (double)this.speed * t;
         float magnitude = Math.abs(Glsl.sin(t + 0.005 * (x + y + z)) * 0.5F + 0.72F) * 0.013F;
         float wx = (Glsl.sin(spin * 0.0063 * 4.0 - x + y * 0.05) + 0.1F) * magnitude;
         float wz = (Glsl.sin(spin * 0.0015 * 4.0 - z + y * 0.05) + 0.1F) * magnitude;
         float reach = 5.0F * this.strength;
         float plants = Math.max(light, 0.5F);
         float dx = wx * reach * plants;
         float dy = -((float)Math.sqrt((double)(wx * wx + wz * wz))) * reach * plants;
         float dz = wz * reach * plants;
         if (id != 56) {
            out[0] += dx;
            out[1] += dy;
            out[2] += dz;
         } else {
            double lx = x + (double)dx;
            double ly = y + (double)dy;
            double lz = z + (double)dz;
            float leafMagnitude = Math.abs(Glsl.sin(t + 0.005 * (lx + ly + lz)) * 0.5F + 0.72F) * 0.013F;
            out[0] += Glsl.sin(spin * 0.0063 * 1.5 - lx) * leafMagnitude * reach * light;
            out[1] += Glsl.sin(spin * 0.0224 * 1.5 - ly) * leafMagnitude * 0.2F * reach * light;
            out[2] += Glsl.sin(spin * 0.0015 * 1.5 - lz) * leafMagnitude * reach * light;
         }
      }
   }

   private boolean anchoredFree(int id, boolean top) {
      boolean var10000;
      switch (id) {
         case 14:
         case 56:
            var10000 = true;
            break;
         case 17:
            var10000 = !top;
            break;
         default:
            var10000 = top;
      }

      return var10000;
   }
}
