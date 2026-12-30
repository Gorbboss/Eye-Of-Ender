package com.carnaleffigy.eyeofender.content.mobs;

import com.carnaleffigy.eyeofender.foundation.anim.Motion;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;

final class BarArt {
   static final float HALF = 12.0F;
   private static final float SHADOW = 0.22F;

   private BarArt() {
   }

   static void draw(VertexConsumer vc, Matrix4f m, HealthTrail trail, float grow, float alpha, Style style) {
      float half = 12.0F * style.width() * (0.6F + 0.4F * grow);
      float thick = style.thickness();
      quad(vc, m, -half - 0.5F, -0.5F, half + 0.5F, thick + 0.5F, 0, alpha * 0.22F);
      quad(vc, m, -half, 0.0F, half, thick, 255, alpha * 0.12F);
      float length = half * 2.0F;
      float red = trail.red() * length;
      float white = trail.white() * length;
      if (style.trail() && red > white + 0.01F) {
         quad(vc, m, -half + white, 0.0F, -half + red, thick, 216, 71, 63, alpha * 0.95F);
      }

      if (white > 0.01F) {
         quad(vc, m, -half, 0.0F, -half + white, thick, 255, alpha);
      }

   }

   private static void quad(VertexConsumer vc, Matrix4f m, float x0, float y0, float x1, float y1, int grey, float a) {
      quad(vc, m, x0, y0, x1, y1, grey, grey, grey, a);
   }

   private static void quad(VertexConsumer vc, Matrix4f m, float x0, float y0, float x1, float y1, int r, int g, int b, float a) {
      int al = Math.round(Motion.clamp01(a) * 255.0F);
      vc.addVertex(m, x0, y0, 0.0F).setColor(r, g, b, al);
      vc.addVertex(m, x0, y1, 0.0F).setColor(r, g, b, al);
      vc.addVertex(m, x1, y1, 0.0F).setColor(r, g, b, al);
      vc.addVertex(m, x1, y0, 0.0F).setColor(r, g, b, al);
   }

   static record Style(float width, float thickness, boolean trail) {
      Style(float width, float thickness, boolean trail) {
         this.width = width;
         this.thickness = thickness;
         this.trail = trail;
      }

      public float width() {
         return this.width;
      }

      public float thickness() {
         return this.thickness;
      }

      public boolean trail() {
         return this.trail;
      }
   }
}
