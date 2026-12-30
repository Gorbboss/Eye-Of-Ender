package com.carnaleffigy.eyeofender.compat.oculus.sway.nostalgia;

import com.carnaleffigy.eyeofender.compat.oculus.PackOptions;
import com.carnaleffigy.eyeofender.compat.oculus.sway.NoiseImage;
import com.carnaleffigy.eyeofender.compat.oculus.sway.PackSway;
import com.carnaleffigy.eyeofender.compat.oculus.sway.SwayFrame;
import javax.annotation.Nullable;

public final class NostalgiaSway implements PackSway {
   public static final String NOISE = "image/noise2D.png";
   private static final int LEAVES = 10021;
   private static final int PLANTS = 10022;
   private static final int TALL_LOWER = 10023;
   private static final int TALL_UPPER = 10024;
   private static final int KELP = 10027;
   private static final double REACH = 192.0;
   private static final float AMPLITUDE = 0.18F;
   private final boolean wind;
   private final boolean frozen;
   private final Wind field;

   public NostalgiaSway(PackOptions options, NoiseImage noise) {
      this.wind = options.flag("windEffectsEnabled", true) && noise != null;
      this.frozen = options.flag("freezeAtmosAnim", false);
      this.field = new Wind(noise, options.number("windIntensity", 1.0F));
   }

   public boolean moves(int id) {
      return this.wind && (id >= 10021 && id <= 10024 || id == 10027);
   }

   public void offset(SwayFrame frame, int id, int sky, double x, double y, double z, boolean top, float[] out) {
      if (!(frame.flatDistance(x, z) >= 192.0)) {
         double tick = this.frozen ? 0.0 : (double)frame.time() * 3.141592653589793;
         float[] w = this.field.at(x, y, z, tick, 0.18F);
         float light;
         if (id == 10027) {
            light = 1.0F + (float)Math.sqrt((double)(w[0] * w[0] + w[1] * w[1]));
            out[0] += w[0] * light;
            out[2] += w[1] * light;
         } else {
            light = ((float)sky * 16.0F + 8.0F) / 256.0F;
            float occlude = light * light * 0.9F + 0.1F;
            float wx = w[0] * occlude;
            float wz = w[1] * occlude;
            switch (id) {
               case 10021:
                  out[0] += wx * 0.4F;
                  out[1] += wz * 0.4F;
                  out[2] += wz * 0.4F;
                  break;
               case 10022:
                  if (top) {
                     out[0] += wx;
                     out[2] += wz;
                  }
                  break;
               case 10023:
                  if (top) {
                     out[0] += wx * 0.5F;
                     out[2] += wz * 0.5F;
                  }
                  break;
               case 10024:
                  float share = top ? 1.0F : 0.5F;
                  out[0] += wx * share;
                  out[2] += wz * share;
            }

         }
      }
   }
}
