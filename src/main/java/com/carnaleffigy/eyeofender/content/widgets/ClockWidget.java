package com.carnaleffigy.eyeofender.content.widgets;

import com.carnaleffigy.eyeofender.content.glass.Spatial;
import com.carnaleffigy.eyeofender.content.requirements.HudElement;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;
import java.time.LocalTime;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class ClockWidget extends HudWidget {
   private static final int RADIUS = 17;
   static final int ARCH_CLEARANCE = 22;
   private static final int ARCH = 35;
   private static final int DAY_ROW = 8;
   private static final int INSIDE_RISE = 11;
   private static final int TIME_TOP = 21;
   private static final int ROWS = 30;
   private static final long HALF_DAY = 12000L;
   private static final float PASSED = 0.9F;
   private static final float AHEAD = 0.25F;
   private static final float END_FADE = 0.18F;
   private boolean present;
   private boolean fixedTime;
   private long dayTime;

   public ClockWidget() {
      super("clock");
   }

   public ModConfigSpec.BooleanValue enabledValue() {
      return WidgetConfig.CLOCK_ENABLED;
   }

   public ModConfigSpec.DoubleValue xValue() {
      return WidgetConfig.CLOCK_X;
   }

   public ModConfigSpec.DoubleValue yValue() {
      return WidgetConfig.CLOCK_Y;
   }

   public void tick(Minecraft var1) {
      ClientLevel var2 = var1.level;
      this.present = var2 != null && var1.player != null;
      if (var2 != null) {
         this.dayTime = var2.getDayTime();
         this.fixedTime = !"minecraft:overworld".equals(String.valueOf(var2.dimensionType().effectsLocation()));
      }

   }

   public HudElement requirement() {
      return HudElement.CLOCK;
   }

   public boolean hasContent() {
      return this.present;
   }

   public void loadSample() {
      this.present = true;
      this.fixedTime = false;
      this.dayTime = 272500L;
   }

   private String gameTime() {
      if (this.fixedTime) {
         return "--:--";
      } else {
         long var1 = Math.floorMod(this.dayTime, 24000L);
         int var3 = (int)((var1 / 1000L + 6L) % 24L);
         int var4 = (int)(var1 % 1000L * 60L / 1000L);
         return format(var3, var4);
      }
   }

   private static String format(int var0, int var1) {
      if ((Boolean)WidgetConfig.CLOCK_24H.get()) {
         return String.format("%02d:%02d", var0, var1);
      } else {
         int var2 = var0 % 12 == 0 ? 12 : var0 % 12;
         return String.format("%d:%02d %s", var2, var1, var0 < 12 ? "AM" : "PM");
      }
   }

   private String realTime() {
      LocalTime var1 = LocalTime.now();
      return format(var1.getHour(), var1.getMinute());
   }

   private boolean night() {
      long var1 = Math.floorMod(this.dayTime, 24000L);
      return var1 >= 13000L && var1 < 23000L;
   }

   private int moonPhase() {
      return (int)Math.floorMod(this.dayTime / 24000L, 8L);
   }

   private MutableComponent dayLine() {
      MutableComponent day = Component.translatable("eyeofender.clock.day", new Object[]{this.dayTime / 24000L + 1L});
      if (!(Boolean)WidgetConfig.CLOCK_REAL_TIME.get()) {
         return day;
      } else {
         return this.showDay() ? Component.translatable("eyeofender.clock.day_moon", new Object[]{day, this.realTime()}) : Component.literal(this.realTime());
      }
   }

   private boolean showDay() {
      return (Boolean)WidgetConfig.CLOCK_DAY.get() && !this.fixedTime;
   }

   private boolean hasLine() {
      return this.showDay() || (Boolean)WidgetConfig.CLOCK_REAL_TIME.get();
   }

   public int width(Font var1) {
      int width = Math.max(37, var1.width(this.gameTime()) + 2);
      if (this.hasLine()) {
         width = Math.max(width, smallWidth(var1, this.dayLine()));
      }

      return width | 1;
   }

   public int height(Font var1) {
      return this.hasLine() ? 38 : 30;
   }

   public void drawFrame(GuiGraphics g, int width, int height, float alpha) {
   }

   public void draw(GuiGraphics var1, Font var2, float var3) {
      int cx = this.width(var2) / 2;
      this.drawArch(var1, cx, 18, var3);
      String time = this.gameTime();
      text(var1, var2, time, cx - var2.width(time) / 2 + 1, 21, 16777215, var3);
      if (this.hasLine()) {
         MutableComponent line = this.dayLine().withStyle(ChatFormatting.ITALIC);
         small(var1, var2, line, cx - smallWidth(var2, line) / 2, 30, EoeConfig.modNameRgb(), var3);
      }

   }

   void drawOnLine(GuiGraphics g, Font font, int cx, int lineY, float alpha) {
      this.drawArch(g, cx, lineY - 1, alpha);
      String time = this.gameTime();
      text(g, font, time, cx - font.width(time) / 2 + 1, lineY - 11, 16777215, alpha);
   }

   MutableComponent dayLabel() {
      return this.hasLine() ? this.dayLine() : null;
   }

   private void drawArch(GuiGraphics g, int cx, int base, float alpha) {
      float along = this.fixedTime ? 0.0F : (float)Math.floorMod(this.dayTime, 12000L) / 12000.0F;
      int lastX = -2147483648;
      int lastY = -2147483648;
      int steps = 102;

      int by;
      for(int i = 0; i <= steps; ++i) {
         double angle = 3.141592653589793 * (double)i / (double)steps;
         by = cx - (int)Math.round(Math.cos(angle) * 17.0);
         int y = base - (int)Math.round(Math.sin(angle) * 17.0);
         if (by != lastX || y != lastY) {
            float ends = Math.min(1.0F, (float)Math.min(i, steps - i) / ((float)steps * 0.18F));
            stroke(g, by, y, alpha * ends * (!this.fixedTime && (float)i / (float)steps <= along ? 0.9F : 0.25F));
            lastX = by;
            lastY = y;
         }
      }

      if (!this.fixedTime) {
         double angle = 3.141592653589793 * (double)along;
         int bx = cx - (int)Math.round(Math.cos(angle) * 17.0);
         by = base - (int)Math.round(Math.sin(angle) * 17.0);
         g.pose().pushPose();
         Spatial.depth(g, 0.5F);
         if (this.night()) {
            WidgetIcons.moon(g, bx - 4, by - 4, this.moonPhase(), alpha);
         } else {
            WidgetIcons.sprite(g, WidgetIcons.SUN, bx - 4, by - 4, alpha);
         }

         g.pose().popPose();
      }
   }
}
