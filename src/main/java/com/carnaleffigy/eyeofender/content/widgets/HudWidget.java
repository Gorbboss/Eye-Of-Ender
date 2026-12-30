package com.carnaleffigy.eyeofender.content.widgets;

import com.carnaleffigy.eyeofender.content.glass.Spatial;
import com.carnaleffigy.eyeofender.content.requirements.HudElement;
import com.carnaleffigy.eyeofender.foundation.render.HudColors;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.neoforge.common.ModConfigSpec;

public abstract class HudWidget implements Placeable {
   public static final int RAIL = 5;
   final String id;
   float alpha;

   protected HudWidget(String var1) {
      this.id = var1;
   }

   public MutableComponent title() {
      return Component.translatable("eyeofender.widget." + this.id);
   }

   public void toggle() {
      this.enabledValue().set(!this.enabled());
   }

   public float[] box(Font font, int screenW, int screenH) {
      return WidgetRenderer.box(this, font, screenW, screenH);
   }

   public float[] frame(Font font, int screenW, int screenH) {
      float[] b = this.box(font, screenW, screenH);
      float s = WidgetRenderer.scale();
      return new float[]{b[0] - 3.0F * s, b[1] - 3.0F * s, b[0] + b[2] + 4.0F * s, b[1] + b[3] + 3.0F * s};
   }

   public void moveTo(float x, float y, Font font, int screenW, int screenH) {
      float[] b = this.box(font, screenW, screenH);
      this.xValue().set(WidgetRenderer.fraction(x, b[2], screenW));
      this.yValue().set(WidgetRenderer.fraction(y, b[3], screenH));
   }

   public void restore() {
      this.xValue().set((Double)this.xValue().getDefault());
      this.yValue().set((Double)this.yValue().getDefault());
   }

   public void preview(GuiGraphics g, Font font, int screenW, int screenH, float alpha) {
      WidgetRenderer.draw(g, font, this, alpha, screenW, screenH, false);
   }

   public void prepare() {
      if (!this.hasContent()) {
         this.loadSample();
      }

   }

   public abstract ModConfigSpec.BooleanValue enabledValue();

   public abstract ModConfigSpec.DoubleValue xValue();

   public abstract ModConfigSpec.DoubleValue yValue();

   public float lean() {
      return 1.0F;
   }

   public boolean enabled() {
      return (Boolean)this.enabledValue().get();
   }

   public HudElement requirement() {
      return null;
   }

   public boolean unlocked() {
      HudElement requirement = this.requirement();
      return requirement == null || requirement.met();
   }

   public abstract void tick(Minecraft var1);

   public abstract boolean hasContent();

   public abstract void loadSample();

   public abstract int width(Font var1);

   public abstract int height(Font var1);

   public abstract void draw(GuiGraphics var1, Font var2, float var3);

   public void drawFrame(GuiGraphics var1, int var2, int var3, float var4) {
      double var5 = (Double)EoeConfig.BACKGROUND_OPACITY.get();
      if (var5 > 0.001) {
         Spatial.shadow(var1, -3, -3, var2 + 4, var3 + 3, (float)var5 * var4);
         var1.pose().pushPose();
         Spatial.depth(var1, -1.0F);
         var1.fill(-3, -3, var2 + 4, var3 + 3, HudColors.argb(0, (float)var5 * var4));
         var1.pose().popPose();
      }

   }

   static void centredFrame(GuiGraphics g, int width, int height, float alpha) {
      centredFrame(g, width, height, alpha, true);
   }

   static void centredFrame(GuiGraphics g, int width, int height, float alpha, boolean accent) {
      double opacity = (Double)EoeConfig.BACKGROUND_OPACITY.get();
      if (opacity > 0.001) {
         Spatial.shadow(g, -4, -3, width + 4, height + 3, (float)opacity * alpha);
         g.pose().pushPose();
         Spatial.depth(g, -1.0F);
         g.fill(-4, -3, width + 4, height + 3, HudColors.argb(0, (float)opacity * alpha));
         g.pose().popPose();
      }

      if (accent) {
         int mark = Math.min(9, width);
         int from = (width - mark) / 2;
         g.fill(from, -3, from + mark, -2, HudColors.argb(16777215, alpha * 0.9F));
      }

   }

   static void stroke(GuiGraphics g, int x, int y, float alpha) {
      g.fill(x + 1, y + 1, x + 2, y + 2, HudColors.argb(0, alpha * 0.45F));
      g.fill(x, y, x + 1, y + 1, HudColors.argb(16777215, alpha));
   }

   static void text(GuiGraphics var0, Font var1, String var2, int var3, int var4, int var5, float var6) {
      var0.drawString(var1, var2, var3, var4, HudColors.text(var5, var6), true);
   }

   public static void small(GuiGraphics var0, Font var1, Component var2, int var3, int var4, int var5, float var6) {
      var0.pose().pushPose();
      var0.pose().translate((float)var3, (float)var4, 0.0F);
      var0.pose().scale(0.75F, 0.75F, 1.0F);
      var0.drawString(var1, var2, 0, 0, HudColors.text(var5, var6), true);
      var0.pose().popPose();
   }

   public static int smallWidth(Font var0, Component var1) {
      return (int)Math.ceil((double)((float)var0.width(var1) * 0.75F));
   }

   public static void divider(GuiGraphics var0, int var1, int var2, int var3, float var4) {
      var0.fill(var1, var2, var1 + var3, var2 + 1, HudColors.argb(16777215, var4 * 0.35F));
   }

   public static float approach(float var0, float var1, float var2) {
      return var0 < var1 ? Math.min(var1, var0 + var2) : Math.max(var1, var0 - var2);
   }
}
