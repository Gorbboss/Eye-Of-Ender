package com.carnaleffigy.eyeofender.content.layout;

import com.carnaleffigy.eyeofender.content.widgets.HudWidget;
import com.carnaleffigy.eyeofender.content.widgets.Placeable;
import com.carnaleffigy.eyeofender.content.widgets.WidgetRenderer;
import com.carnaleffigy.eyeofender.foundation.anim.Motion;
import com.carnaleffigy.eyeofender.foundation.render.HudColors;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Iterator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class LayoutEditorScreen extends Screen {
   private static final float SNAP = 5.0F;
   private static final float EDGE = 6.0F;
   private static final int KEY_R = 82;
   private static final float HIDDEN_ALPHA = 0.32F;
   private final Screen parent;
   private final List<Placeable> items = WidgetRenderer.placeables();
   private final long openedAt = System.currentTimeMillis();
   private final Component heading = Component.translatable("eyeofender.editor.title");
   private Placeable dragging;
   private float grabX;
   private float grabY;
   private float guideX = 0.0F / 0.0F;
   private float guideY = 0.0F / 0.0F;
   private int lastMouseX;
   private int lastMouseY;

   public LayoutEditorScreen(Screen parent) {
      super(Component.translatable("eyeofender.editor.title"));
      this.parent = parent;
   }

   private static int sw() {
      return Minecraft.getInstance().getWindow().getGuiScaledWidth();
   }

   private static int sh() {
      return Minecraft.getInstance().getWindow().getGuiScaledHeight();
   }

   private static Font font() {
      return Minecraft.getInstance().font;
   }

   public boolean isPauseScreen() {
      return false;
   }

   private Placeable at(double mouseX, double mouseY) {
      Font font = font();
      int w = sw();
      int h = sh();

      for(int i = this.items.size() - 1; i >= 0; --i) {
         Placeable item = (Placeable)this.items.get(i);
         float[] f = item.frame(font, w, h);
         if (mouseX >= (double)f[0] && mouseX < (double)f[2] && mouseY >= (double)f[1] && mouseY < (double)f[3]) {
            return item;
         }
      }

      return null;
   }

   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      float t = Motion.progress(this.openedAt, 180.0F);
      g.pose().pushPose();
      g.pose().translate(0.0F, (1.0F - Motion.pop(t)) * 8.0F, 0.0F);
      RenderSystem.enableBlend();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, Math.max(0.02F, Motion.out(t)));

      try {
         this.renderContent(g, mouseX, mouseY, partialTick);
      } finally {
         g.flush();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         g.pose().popPose();
      }

   }

   private void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
      Minecraft mc = Minecraft.getInstance();
      Font font = font();
      int w = sw();
      int h = sh();
      this.lastMouseX = mouseX;
      this.lastMouseY = mouseY;
      Iterator var9 = this.items.iterator();

      Placeable focus;
      while(var9.hasNext()) {
         focus = (Placeable)var9.next();
         focus.prepare();
      }

      if (mc.player != null) {
         WidgetRenderer.COMPASS.frame(mc, partialTick);
      }

      g.fill(0, 0, w, h, mc.level == null ? -267645936 : 1426063360);
      int cross = HudColors.argb(16777215, 0.06F);
      g.fill(w / 2, 0, w / 2 + 1, h, cross);
      g.fill(0, h / 2, w, h / 2 + 1, cross);
      if (this.dragging != null) {
         this.moveDragged((double)mouseX, (double)mouseY, font, w, h);
      }

      int y;
      if (!Float.isNaN(this.guideX)) {
         y = Math.round(this.guideX);
         g.fill(y, 0, y + 1, h, HudColors.argb(16777215, 0.45F));
      }

      if (!Float.isNaN(this.guideY)) {
         y = Math.round(this.guideY);
         g.fill(0, y, w, y + 1, HudColors.argb(16777215, 0.45F));
      }

      focus = this.dragging != null ? this.dragging : this.at((double)mouseX, (double)mouseY);
      Iterator var11 = this.items.iterator();

      while(var11.hasNext()) {
         Placeable item = (Placeable)var11.next();
         item.preview(g, font, w, h, item.enabled() ? 1.0F : 0.32F);
         float[] f = item.frame(font, w, h);
         outline(g, f, HudColors.argb(16777215, item == focus ? 0.9F : 0.28F));
         MutableComponent name = (item.enabled() ? Component.empty().append(item.title()) : Component.translatable("eyeofender.editor.hidden", new Object[]{item.title()})).withStyle(ChatFormatting.ITALIC);
         int labelY = f[1] > 12.0F ? Math.round(f[1]) - 9 : Math.round(f[3]) + 2;
         HudWidget.small(g, font, name, Math.round(f[0]), labelY, EoeConfig.modNameRgb(), item == focus ? 1.0F : 0.6F);
      }

      int top = h - 64;
      g.drawString(font, this.heading, (w - font.width(this.heading)) / 2, top, HudColors.text(16777215, 1.0F), true);
      MutableComponent first = Component.translatable("eyeofender.editor.hint1");
      MutableComponent second = Component.translatable("eyeofender.editor.hint2");
      HudWidget.small(g, font, first, (w - HudWidget.smallWidth(font, first)) / 2, top + 11, 15263976, 0.8F);
      HudWidget.small(g, font, second, (w - HudWidget.smallWidth(font, second)) / 2, top + 19, 15263976, 0.8F);
   }

   private static void outline(GuiGraphics g, float[] f, int argb) {
      int x0 = Math.round(f[0]);
      int y0 = Math.round(f[1]);
      int x1 = Math.round(f[2]);
      int y1 = Math.round(f[3]);
      g.fill(x0, y0, x1, y0 + 1, argb);
      g.fill(x0, y1 - 1, x1, y1, argb);
      g.fill(x0, y0 + 1, x0 + 1, y1 - 1, argb);
      g.fill(x1 - 1, y0 + 1, x1, y1 - 1, argb);
   }

   private void moveDragged(double mouseX, double mouseY, Font font, int w, int h) {
      float[] b = this.dragging.box(font, w, h);
      float x = (float)mouseX - this.grabX;
      float y = (float)mouseY - this.grabY;
      this.guideX = 0.0F / 0.0F;
      this.guideY = 0.0F / 0.0F;
      if (!Screen.hasShiftDown()) {
         float[] snappedX = snap(x, b[2], this.targets(font, w, h, 0, w));
         x = snappedX[0];
         this.guideX = snappedX[1];
         float[] snappedY = snap(y, b[3], this.targets(font, w, h, 1, h));
         y = snappedY[0];
         this.guideY = snappedY[1];
      }

      x = WidgetRenderer.clamp(x, 6.0F, (float)w - b[2] - 6.0F);
      y = WidgetRenderer.clamp(y, 6.0F, (float)h - b[3] - 6.0F);
      this.dragging.moveTo(x, y, font, w, h);
   }

   private float[] targets(Font font, int w, int h, int axis, int span) {
      float[] out = new float[3 + 3 * (this.items.size() - 1)];
      int n = 0;
      out[n++] = 6.0F;
      out[n++] = (float)span / 2.0F;
      out[n++] = (float)span - 6.0F;
      Iterator var8 = this.items.iterator();

      while(var8.hasNext()) {
         Placeable item = (Placeable)var8.next();
         if (item != this.dragging) {
            float[] b = item.box(font, w, h);
            float start = b[axis];
            float size = b[axis + 2];
            out[n++] = start;
            out[n++] = start + size / 2.0F;
            out[n++] = start + size;
         }
      }

      return out;
   }

   private static float[] snap(float start, float size, float[] targets) {
      float best = 5.0F;
      float placed = start;
      float guide = 0.0F / 0.0F;
      float[] edges = new float[]{start, start + size / 2.0F, start + size};
      float[] var7 = edges;
      int var8 = edges.length;

      for(int var9 = 0; var9 < var8; ++var9) {
         float edge = var7[var9];
         float[] var11 = targets;
         int var12 = targets.length;

         for(int var13 = 0; var13 < var12; ++var13) {
            float target = var11[var13];
            float distance = Math.abs(edge - target);
            if (distance < best) {
               best = distance;
               placed = start + (target - edge);
               guide = target;
            }
         }
      }

      return new float[]{placed, guide};
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      Placeable item = this.at(mouseX, mouseY);
      if (item == null) {
         return super.mouseClicked(mouseX, mouseY, button);
      } else if (button == 1) {
         item.toggle();
         return true;
      } else if (button == 0) {
         float[] b = item.box(font(), sw(), sh());
         this.dragging = item;
         this.grabX = (float)mouseX - b[0];
         this.grabY = (float)mouseY - b[1];
         return true;
      } else {
         return false;
      }
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (button == 0 && this.dragging != null) {
         this.dragging = null;
         this.guideX = 0.0F / 0.0F;
         this.guideY = 0.0F / 0.0F;
         return true;
      } else {
         return super.mouseReleased(mouseX, mouseY, button);
      }
   }

   public boolean keyPressed(int key, int scanCode, int modifiers) {
      if (key == 82) {
         Placeable item = this.at((double)this.lastMouseX, (double)this.lastMouseY);
         if (item != null) {
            item.restore();
         }

         return true;
      } else {
         return super.keyPressed(key, scanCode, modifiers);
      }
   }

   public void onClose() {
      EoeConfig.SPEC.save();
      Minecraft.getInstance().setScreen(this.parent);
   }
}
