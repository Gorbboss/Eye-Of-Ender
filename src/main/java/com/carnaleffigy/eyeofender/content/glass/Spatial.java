package com.carnaleffigy.eyeofender.content.glass;

import com.carnaleffigy.eyeofender.foundation.render.HudColors;
import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;

public final class Spatial {
   private static final float MAX_YAW_CURVE = 22.0F;
   private static final float MAX_PITCH_CURVE = 12.0F;
   private static final float SPRING_K = 140.0F;
   private static final float SPRING_C = 15.0F;
   private static boolean init;
   private static float lastYaw;
   private static float lastPitch;
   private static float swayYaw;
   private static float swayPitch;
   private static float velYaw;
   private static float velPitch;
   private static boolean pushed;
   private static boolean flat;
   private static float lean = 1.0F;

   private Spatial() {
   }

   public static boolean isFlat() {
      return flat;
   }

   public static void flatten(boolean value) {
      flat = value;
   }

   public static void lean(float value) {
      lean = value;
   }

   public static boolean on() {
      return !flat && (Boolean)WidgetConfig.SPATIAL_ENABLED.get();
   }

   private static float depthPx() {
      return on() ? 7.0F * ((Double)WidgetConfig.SPATIAL_DEPTH.get()).floatValue() : 0.0F;
   }

   public static void depth(GuiGraphics var0, float var1) {
      float var2 = depthPx();
      if (var2 != 0.0F) {
         var0.pose().translate(0.0F, 0.0F, var1 * var2);
      }

   }

   public static void shadow(GuiGraphics var0, int var1, int var2, int var3, int var4, float var5) {
      if (on() && !(var5 <= 0.002F)) {
         var0.pose().pushPose();
         depth(var0, -2.4F);
         var0.fill(var1 + 1, var2 + 1, var3 + 1, var4 + 1, HudColors.argb(0, Math.min(1.0F, var5 * 0.55F)));
         var0.pose().popPose();
      }

   }

   public static void update(Minecraft var0, float var1, float var2) {
      Entity var3 = var0.getCameraEntity();
      if (var3 != null && !(var1 <= 0.0F)) {
         float var4 = var3.getViewYRot(var2);
         float var5 = var3.getXRot();
         if (!init) {
            lastYaw = var4;
            lastPitch = var5;
            init = true;
         }

         float var6 = wrap(var4 - lastYaw);
         float var7 = var5 - lastPitch;
         lastYaw = var4;
         lastPitch = var5;
         float var8 = ((Double)WidgetConfig.SPATIAL_SWAY.get()).floatValue();
         float var9 = clamp(-var6 / var1 * 0.02F * var8, -9.0F, 9.0F);
         float var10 = clamp(var7 / var1 * 0.02F * var8, -6.0F, 6.0F);
         int var11 = Math.max(1, (int)Math.ceil((double)(var1 * 240.0F)));
         float var12 = var1 / (float)var11;

         for(int var13 = 0; var13 < var11; ++var13) {
            velYaw += (140.0F * (var9 - swayYaw) - 15.0F * velYaw) * var12;
            swayYaw += velYaw * var12;
            velPitch += (140.0F * (var10 - swayPitch) - 15.0F * velPitch) * var12;
            swayPitch += velPitch * var12;
         }
      }

   }

   public static void begin(GuiGraphics var0, float var1, float var2, float var3, float var4, int var5, int var6) {
      begin(var0, var1, var2, var3, var4, var5, var6, false);
   }

   public static void begin(GuiGraphics var0, float var1, float var2, float var3, float var4, int var5, int var6, boolean keepDepth) {
      var0.flush();
      pushed = false;
      if (on()) {
         float var7 = ((Double)WidgetConfig.SPATIAL_CURVE.get()).floatValue() * lean;
         float var8 = var1 + var3 / 2.0F;
         float var9 = var2 + var4 / 2.0F;
         float var10 = clamp((var8 - (float)var5 / 2.0F) / ((float)var5 / 2.0F), -1.0F, 1.0F) * 22.0F * var7 + swayYaw;
         float var11 = clamp(((float)var6 / 2.0F - var9) / ((float)var6 / 2.0F), -1.0F, 1.0F) * 12.0F * var7 + swayPitch;
         float var12 = swayYaw * 1.2F;
         float var13 = -swayPitch * 1.2F;
         float var14 = (float)Math.max(var5, var6) * 0.85F;
         float[] var15 = paneMatrix(var8, var9, var12, var13, (float)Math.toRadians((double)var10), (float)Math.toRadians((double)var11), var14);
         if (keepDepth) {
            var15[2] = 0.0F;
            var15[6] = 0.0F;
            var15[8] = 0.0F;
            var15[9] = 0.0F;
            var15[10] = 1.0F;
            var15[11] = 0.0F;
            var15[14] = 0.0F;
         }

         Matrix4f var16 = new Matrix4f(var15[0], var15[4], var15[8], var15[12], var15[1], var15[5], var15[9], var15[13], var15[2], var15[6], var15[10], var15[14], var15[3], var15[7], var15[11], var15[15]);
         var var17 = RenderSystem.getModelViewStack();
         var17.pushMatrix();
         var17.mul(var16);
         RenderSystem.applyModelViewMatrix();
         pushed = true;
      }

   }

   public static void end(GuiGraphics var0) {
      var0.flush();
      if (pushed) {
         RenderSystem.getModelViewStack().popMatrix();
         RenderSystem.applyModelViewMatrix();
         pushed = false;
      }

   }

   static float[] paneMatrix(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      float var7 = (float)Math.cos((double)var4);
      float var8 = (float)Math.sin((double)var4);
      float var9 = (float)Math.cos((double)var5);
      float var10 = (float)Math.sin((double)var5);
      float[] var11 = new float[]{1.0F, 0.0F, 0.0F, -var0, 0.0F, 1.0F, 0.0F, -var1, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F};
      float[] var12 = new float[]{var7, 0.0F, -var8, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, var8, 0.0F, var7, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F};
      float[] var13 = new float[]{1.0F, 0.0F, 0.0F, 0.0F, 0.0F, var9, var10, 0.0F, 0.0F, -var10, var9, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F};
      float[] var14 = new float[]{1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, -1.0F / var6, 1.0F};
      float[] var15 = new float[]{1.0F, 0.0F, 0.0F, var0 + var2, 0.0F, 1.0F, 0.0F, var1 + var3, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F};
      return mul(var15, mul(var14, mul(var13, mul(var12, var11))));
   }

   static float[] mul(float[] var0, float[] var1) {
      float[] var2 = new float[16];

      for(int var3 = 0; var3 < 4; ++var3) {
         for(int var4 = 0; var4 < 4; ++var4) {
            float var5 = 0.0F;

            for(int var6 = 0; var6 < 4; ++var6) {
               var5 += var0[var3 * 4 + var6] * var1[var6 * 4 + var4];
            }

            var2[var3 * 4 + var4] = var5;
         }
      }

      return var2;
   }

   private static float wrap(float var0) {
      float var1 = var0 % 360.0F;
      if (var1 >= 180.0F) {
         var1 -= 360.0F;
      }

      if (var1 < -180.0F) {
         var1 += 360.0F;
      }

      return var1;
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }
}
