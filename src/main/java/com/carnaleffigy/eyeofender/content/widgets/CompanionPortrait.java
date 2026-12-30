package com.carnaleffigy.eyeofender.content.widgets;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class CompanionPortrait {
   private static final float TURN = 25.0F;
   private static final float TILT = 8.0F;
   private static final float HEAD_SHARE = 0.85F;

   private CompanionPortrait() {
   }

   static void draw(GuiGraphics g, LivingEntity entity, int left, int top, int size) {
      g.flush();
      enableScissor(g, left, top, size);
      float head = Mth.clamp(entity.getBbWidth() * 0.9F, 0.35F, 1.2F);
      int scale = Math.max(1, Math.round((float)size * 0.85F / head));
      int footX = left + size / 2;
      int footY = top + size / 2 + Math.round(entity.getEyeHeight() * (float)scale);
      Quaternionf pose = (new Quaternionf()).rotateZ(3.1415927F);
      Quaternionf camera = (new Quaternionf()).rotateX(0.13962634F);
      pose.mul(camera);
      float bodyRot = entity.yBodyRot;
      float yRot = entity.getYRot();
      float xRot = entity.getXRot();
      float headRotO = entity.yHeadRotO;
      float headRot = entity.yHeadRot;
      entity.yBodyRot = 205.0F;
      entity.setYRot(205.0F);
      entity.setXRot(0.0F);
      entity.yHeadRot = entity.getYRot();
      entity.yHeadRotO = entity.getYRot();

      try {
         InventoryScreen.renderEntityInInventory(g, footX, footY, scale, new org.joml.Vector3f(), pose, camera, entity);
      } finally {
         entity.yBodyRot = bodyRot;
         entity.setYRot(yRot);
         entity.setXRot(xRot);
         entity.yHeadRotO = headRotO;
         entity.yHeadRot = headRot;
         g.disableScissor();
      }

   }

   private static void enableScissor(GuiGraphics g, int left, int top, int size) {
      Matrix4f matrix = g.pose().last().pose();
      Vector3f from = matrix.transformPosition(new Vector3f((float)left, (float)top, 0.0F));
      Vector3f to = matrix.transformPosition(new Vector3f((float)(left + size), (float)(top + size), 0.0F));
      g.enableScissor(Mth.floor(Math.min(from.x, to.x)), Mth.floor(Math.min(from.y, to.y)), Mth.ceil(Math.max(from.x, to.x)), Mth.ceil(Math.max(from.y, to.y)));
   }
}
