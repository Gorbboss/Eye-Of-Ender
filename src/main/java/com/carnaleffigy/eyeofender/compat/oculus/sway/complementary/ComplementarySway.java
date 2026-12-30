package com.carnaleffigy.eyeofender.compat.oculus.sway.complementary;

import com.carnaleffigy.eyeofender.compat.oculus.PackOptions;
import com.carnaleffigy.eyeofender.compat.oculus.sway.Glsl;
import com.carnaleffigy.eyeofender.compat.oculus.sway.PackSway;
import com.carnaleffigy.eyeofender.compat.oculus.sway.SwayFrame;

public final class ComplementarySway implements PackSway {
   private static final int GROUNDED_FOLIAGE = 10005;
   private static final int LEAVES = 10009;
   private static final int UPPER_FOLIAGE = 10021;
   private static final int TORCHFLOWER = 10769;
   private static final int WEEPING_VINES = 10884;
   private static final int TWISTING_VINES = 10885;
   private static final int FIREFLY_BUSH = 10972;
   private static final int OPEN_EYEBLOSSOM = 10976;
   private static final int VINES = 11009;
   private static final float WAVE_SPEED = 170.0F;
   private final boolean foliage;
   private final boolean leaves;
   private final boolean indoorsStill;
   private final boolean moreFoliage;
   private final float speed;
   private final float intensity;
   private final float rainMult;

   public ComplementarySway(PackOptions options) {
      this.foliage = options.flag("WAVING_FOLIAGE", true);
      this.leaves = options.flag("WAVING_LEAVES", true);
      this.indoorsStill = options.flag("NO_WAVING_INDOORS", true);
      this.moreFoliage = options.number("DETAIL_QUALITY", 2.0F) >= 3.0F;
      this.speed = options.number("WAVING_SPEED", 1.0F);
      this.intensity = options.number("WAVING_I", 1.0F);
      this.rainMult = options.number("WAVING_I_RAIN_MULT", 100.0F) * 0.01F;
   }

   public boolean moves(int id) {
      boolean var10000;
      switch (id) {
         case 10005:
         case 10021:
            var10000 = this.foliage;
            break;
         case 10009:
         case 11009:
            var10000 = this.leaves;
            break;
         case 10769:
         case 10972:
         case 10976:
            var10000 = this.foliage && this.moreFoliage;
            break;
         case 10884:
         case 10885:
            var10000 = this.leaves;
            break;
         default:
            var10000 = false;
      }

      return var10000;
   }

   public void offset(SwayFrame frame, int id, int sky, double x, double y, double z, boolean top, float[] out) {
      boolean lifted = top || Glsl.fract(y + 0.21) > 0.26;
      float shelter = this.shelter(frame, sky);
      switch (id) {
         case 10005:
         case 10769:
         case 10976:
            if (lifted) {
               this.foliage(frame, x, y, z, shelter, 1.0F, out);
            }
            break;
         case 10009:
            this.leaves(frame, x, y, z, shelter, 1.0F, out);
            break;
         case 10021:
            this.foliage(frame, x, y, z, shelter, 1.0F, out);
            break;
         case 10884:
         case 10885:
            if (frame.nether() || this.moreFoliage) {
               this.foliage(frame, x, y, z, shelter, 1.0F, out);
            }
            break;
         case 10972:
            if (lifted) {
               this.fireflyBush(frame, x, y, z, out);
            }
            break;
         case 11009:
            this.leaves(frame, x, y, z, shelter, 0.75F, out);
      }

   }

   private float shelter(SwayFrame frame, int sky) {
      if (this.indoorsStill && !frame.nether()) {
         float light = Glsl.clamp((((float)sky * 16.0F + 8.0F) / 256.0F - 0.03125F) * 1.06667F, 0.0F, 1.0F);
         return Glsl.clamp(light - 0.87F, 0.0F, 0.1F);
      } else {
         return 0.1F;
      }
   }

   private void foliage(SwayFrame frame, double x, double y, double z, float shelter, float mult, float[] out) {
      float[] wave = this.wave(frame, x, y * 0.5, z);
      out[0] += wave[0] * 3.0F * shelter * mult;
      out[2] += wave[2] * 8.0F * shelter * mult;
   }

   private void leaves(SwayFrame frame, double x, double y, double z, float shelter, float mult, float[] out) {
      float[] wave = this.wave(frame, x * 0.75, y * 0.375, z * 0.75);
      float snow = 1.0F - frame.snowy();
      out[0] += wave[0] * 4.0F * snow * shelter * mult;
      out[1] += wave[1] * 3.0F * snow * shelter * mult;
      out[2] += wave[2] * 8.0F * snow * shelter * mult;
   }

   private void fireflyBush(SwayFrame frame, double x, double y, double z, float[] out) {
      float[] wave = this.wave(frame, x, y, z);
      float scale = 0.1F * frame.eyeLight();
      out[0] += (wave[0] * 8.0F + wave[1] * 4.0F) * scale;
      out[2] += wave[2] * 3.0F * scale;
   }

   private float[] wave(SwayFrame frame, double x, double y, double z) {
      float wind = frame.time() * 170.0F * this.speed;
      float[] wave = raw(x, y, z, (double)wind);
      float rain = frame.rainFactor();
      int i;
      if (this.rainMult > 1.0F) {
         float[] stormy = raw(x, y, z, (double)(frame.time() * 170.0F * this.rainMult * this.speed));

         for(i = 0; i < 3; ++i) {
            wave[i] = Glsl.mix(wave[i], stormy[i], rain);
         }
      }

      float strength = this.intensity * Glsl.mix(1.0F, this.rainMult, rain);

      for(i = 0; i < 3; ++i) {
         wave[i] *= strength;
      }

      return wave;
   }

   private static float[] raw(double x, double y, double z, double wind) {
      float magnitude = Glsl.sin(wind * 0.0027 + x + y) * 0.04F + 0.04F;
      double d0 = Math.sin(wind * 0.0127);
      double d1 = Math.sin(wind * 0.0089);
      double d2 = Math.sin(wind * 0.0114);
      return new float[]{magnitude * Glsl.sin(wind * 0.0224 + d1 + d2 + x - z + y), magnitude * Glsl.sin(wind * 0.0015 + d2 + d0 + x), magnitude * Glsl.sin(wind * 0.0063 + d0 + d1 - x + z + y)};
   }
}
