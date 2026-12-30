package com.carnaleffigy.eyeofender.compat.oculus.sway.insanity;

import com.carnaleffigy.eyeofender.compat.oculus.PackOptions;
import com.carnaleffigy.eyeofender.compat.oculus.sway.Glsl;
import com.carnaleffigy.eyeofender.compat.oculus.sway.HashNoise;
import com.carnaleffigy.eyeofender.compat.oculus.sway.Lantern;
import com.carnaleffigy.eyeofender.compat.oculus.sway.PackSway;
import com.carnaleffigy.eyeofender.compat.oculus.sway.SwayFrame;

public final class InsanitySway implements PackSway {
   private static final int GRASS = 10100;
   private static final int PLANT = 10101;
   private static final int TALL_LOWER = 10102;
   private static final int TALL_UPPER = 10103;
   private static final int CROP = 10104;
   private static final int LEAF = 10105;
   private static final int VINE = 10106;
   private static final int SEAGRASS = 10107;
   private static final int LILY_PAD = 10108;
   private static final int FIRE = 10204;
   private static final int LANTERN = 10206;
   private static final int KELP = 10207;
   private final boolean plant;
   private final boolean leaf;
   private final boolean extra;
   private final boolean worldTime;
   private final float speed;
   private final HashNoise noise;

   public InsanitySway(PackOptions options, HashNoise noise) {
      this.noise = noise;
      this.plant = options.flag("WAVING_PLANT", true);
      this.leaf = options.flag("WAVING_LEAF", true);
      this.extra = options.flag("WAVING_EXTRA", true);
      this.worldTime = options.flag("WORLD_TIME_ANIMATION", false);
      this.speed = options.number("ANIMATION_SPEED", 0.25F);
   }

   public boolean moves(int id) {
      boolean var10000;
      switch (id) {
         case 10100:
         case 10101:
         case 10102:
         case 10103:
         case 10104:
         case 10106:
         case 10107:
         case 10108:
         case 10207:
            var10000 = this.plant;
            break;
         case 10105:
            var10000 = this.leaf;
            break;
         case 10204:
         case 10206:
            var10000 = this.extra;
            break;
         default:
            var10000 = false;
      }

      return var10000;
   }

   public boolean rigid(int id) {
      return id == 10206;
   }

   public void offset(SwayFrame frame, int id, int sky, double x, double y, double z, boolean top, float[] out) {
      float t = this.worldTime ? (float)frame.worldTime() * 0.05F * this.speed : frame.time() * this.speed;
      float px = (float)x;
      float py = (float)y;
      float pz = (float)z;
      boolean lifted = top || Glsl.fract(py + 0.005F) > 0.01F;
      switch (id) {
         case 10100:
            if (top) {
               this.move(px, py, pz, t, 1.35F, 1.0F, 0.25F, 0.06F, out);
            }
            break;
         case 10101:
            if (lifted) {
               this.move(px, py, pz, t, 1.7F, 1.35F, 0.12F, 0.06F, out);
            }
            break;
         case 10102:
            if (lifted) {
               this.move(px, py, pz, t, 1.35F, 1.15F, 0.15F, 0.06F, out);
            }
            break;
         case 10103:
            this.move(px, py, pz, t, 1.35F, 1.15F, 0.15F, 0.06F, out);
            break;
         case 10104:
            if (top || Glsl.fract(py + 0.0675F) > 0.01F) {
               this.move(px, py, pz, t, 1.35F, 1.0F, 0.15F, 0.06F, out);
            }
            break;
         case 10105:
            this.move(px, py, pz, t, 0.25F, 1.0F, 0.28F, 0.18F, out);
            break;
         case 10106:
            this.move(px, py, pz, t, 1.35F, 1.25F, 0.06F, 0.06F, out);
            break;
         case 10107:
         case 10207:
            this.move(px, py, pz, t, 0.5F, 1.25F, 0.06F, 0.0F, out);
            break;
         case 10108:
            out[1] += lilyPad(px, pz - 0.125F, t);
            break;
         case 10204:
            if (top) {
               this.move(px, py, pz, t, 1.0F, 1.5F, 0.0F, 0.37F, out);
            }
            break;
         case 10206:
            Lantern.swing(px, py, pz, t, out);
      }

   }

   private void move(float x, float y, float z, float t, float density, float speed, float side, float up, float[] out) {
      float mx = x * density;
      float my = y * density + t * speed * 6.0F;
      float mz = z * density;
      out[0] += this.noise.noise(my + 0.667F, mz + 0.667F) * side;
      out[1] += this.noise.noise(mx - 0.633F, mz - 0.633F) * up;
      out[2] += this.noise.noise(mx, my) * side;
   }

   private static float lilyPad(float x, float z, float t) {
      float tau = 6.2831855F;
      float first = Glsl.sin((double)(tau * (t * 0.7F + x * 0.14F + z * 0.07F)));
      float second = Glsl.sin((double)(tau * (t * 0.5F + x * 0.1F + z * 0.2F)));
      float wave = first + second;
      return wave * 0.0125F;
   }
}
