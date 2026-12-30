package com.carnaleffigy.eyeofender.compat.oculus.sway.bsl;

import com.carnaleffigy.eyeofender.compat.oculus.PackOptions;
import com.carnaleffigy.eyeofender.compat.oculus.sway.Glsl;
import com.carnaleffigy.eyeofender.compat.oculus.sway.HashNoise;
import com.carnaleffigy.eyeofender.compat.oculus.sway.Lantern;
import com.carnaleffigy.eyeofender.compat.oculus.sway.PackSway;
import com.carnaleffigy.eyeofender.compat.oculus.sway.SwayFrame;

public final class BslSway implements PackSway {
   private static final int GRASS = 100;
   private static final int PLANT = 101;
   private static final int TALL_LOWER = 102;
   private static final int TALL_UPPER = 103;
   private static final int CROP = 104;
   private static final int LEAF = 105;
   private static final int VINE = 106;
   private static final int SEAGRASS = 107;
   private static final int LILY_PAD = 108;
   private static final int FIRE = 204;
   private static final int LANTERN = 206;
   private static final int KELP = 207;
   private final boolean grass;
   private final boolean crop;
   private final boolean plant;
   private final boolean tallPlant;
   private final boolean leaf;
   private final boolean vine;
   private final boolean fire;
   private final boolean lantern;
   private final boolean worldTime;
   private final float speed;
   private final HashNoise noise;

   public BslSway(PackOptions options, HashNoise noise) {
      this.noise = noise;
      this.grass = options.flag("WAVING_GRASS", true);
      this.crop = options.flag("WAVING_CROP", true);
      this.plant = options.flag("WAVING_PLANT", true);
      this.tallPlant = options.flag("WAVING_TALL_PLANT", true);
      this.leaf = options.flag("WAVING_LEAF", true);
      this.vine = options.flag("WAVING_VINE", true);
      this.fire = options.flag("WAVING_FIRE", true);
      this.lantern = options.flag("WAVING_LANTERN", true);
      this.worldTime = options.flag("WORLD_TIME_ANIMATION", false);
      this.speed = options.number("ANIMATION_SPEED", 1.0F);
   }

   private static int block(int id) {
      return Math.floorMod(Math.max(id - 10000, 0), 10000);
   }

   public boolean moves(int id) {
      boolean var10000;
      switch (block(id) + 0) {
         case 100:
            var10000 = this.grass;
            break;
         case 101:
         case 107:
         case 108:
         case 207:
            var10000 = this.plant;
            break;
         case 102:
         case 103:
            var10000 = this.tallPlant;
            break;
         case 104:
            var10000 = this.crop;
            break;
         case 105:
            var10000 = this.leaf;
            break;
         case 106:
            var10000 = this.vine;
            break;
         case 204:
            var10000 = this.fire;
            break;
         case 206:
            var10000 = this.lantern;
            break;
         default:
            var10000 = false;
      }

      return var10000;
   }

   public boolean rigid(int id) {
      return block(id) == 206;
   }

   public void offset(SwayFrame frame, int id, int sky, double x, double y, double z, boolean top, float[] out) {
      float t = this.worldTime ? (float)frame.worldTime() * 0.05F * this.speed : frame.time() * this.speed;
      float px = (float)x;
      float py = (float)y;
      float pz = (float)z;
      boolean lifted = top || Glsl.fract(py + 0.005F) > 0.01F;
      switch (block(id) + 0) {
         case 100:
            if (top) {
               this.move(px, py, pz, t, 0.35F, 1.0F, 0.25F, 0.06F, out);
            }
            break;
         case 101:
            if (lifted) {
               this.move(px, py, pz, t, 0.7F, 1.35F, 0.12F, 0.0F, out);
            }
            break;
         case 102:
            if (lifted) {
               this.move(px, py, pz, t, 0.35F, 1.15F, 0.15F, 0.06F, out);
            }
            break;
         case 103:
            this.move(px, py, pz, t, 0.35F, 1.15F, 0.15F, 0.06F, out);
            break;
         case 104:
            if (top || Glsl.fract(py + 0.0675F) > 0.01F) {
               this.move(px, py, pz, t, 0.35F, 1.0F, 0.15F, 0.06F, out);
            }
            break;
         case 105:
            this.move(px, py, pz, t, 0.25F, 1.0F, 0.08F, 0.08F, out);
            break;
         case 106:
            this.move(px, py, pz, t, 0.35F, 1.25F, 0.06F, 0.06F, out);
            break;
         case 107:
         case 207:
            this.move(px, py, pz, t, 0.5F, 1.25F, 0.06F, 0.0F, out);
            break;
         case 108:
            out[1] += lilyPad(px, pz, t);
            break;
         case 204:
            if (top) {
               this.move(px, py, pz, t, 1.0F, 1.5F, 0.0F, 0.37F, out);
            }
            break;
         case 206:
            Lantern.swing(px, py, pz, t, out);
      }

   }

   private void move(float x, float y, float z, float t, float density, float speed, float side, float up, float[] out) {
      float drift = t * speed;
      float mx = x * density + drift;
      float my = y * density + drift;
      float mz = z * density + drift;
      out[0] += this.noise.noise(my, mz) * side;
      out[1] += this.noise.noise(mx + 0.333F, mz + 0.333F) * up;
      out[2] += this.noise.noise(mx + 0.667F, my + 0.667F) * side;
   }

   private static float lilyPad(float x, float z, float t) {
      float tau = 6.2831855F;
      float first = Glsl.sin((double)(tau * (t * 0.7F + x * 0.14F + z * 0.07F)));
      float second = Glsl.sin((double)(tau * (t * 0.5F + x * 0.1F + z * 0.2F)));
      float wave = first + second;
      return wave * 0.0125F;
   }
}
