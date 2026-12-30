package com.carnaleffigy.eyeofender.content.widgets;

import com.carnaleffigy.eyeofender.content.glass.Spatial;
import com.carnaleffigy.eyeofender.content.layout.LayoutEditorScreen;
import com.carnaleffigy.eyeofender.content.requirements.HudElement;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class CompassWidget extends HudWidget {
   private static final int BAR = 160;
   private static final float SPAN = 180.0F;
   private static final int STEP = 15;
   private static final int LINE_Y = 10;
   private static final int LETTER_RISE = 10;
   private static final int BAR_ROWS = 22;
   private static final int COORD_ROW = 8;
   private static final int FADE = 22;
   private static final float FADE_DEGREES = 24.0F;
   private static final float EDGE_DEGREES = 6.0F;
   private static final float LINE_LIGHT = 0.55F;
   private static final int ARCH_FADE = 6;
   private boolean present;
   private boolean headingShown;
   private boolean coordinatesShown;
   private float heading;
   private int bx;
   private int by;
   private int bz;

   public CompassWidget() {
      super("compass");
   }

   public ModConfigSpec.BooleanValue enabledValue() {
      return WidgetConfig.COMPASS_ENABLED;
   }

   public ModConfigSpec.DoubleValue xValue() {
      return WidgetConfig.COMPASS_X;
   }

   public ModConfigSpec.DoubleValue yValue() {
      return WidgetConfig.COMPASS_Y;
   }

   public void tick(Minecraft var1) {
      LocalPlayer var2 = var1.player;
      boolean editing = var1.screen instanceof LayoutEditorScreen;
      this.present = var2 != null;
      this.headingShown = editing || HudElement.HEADING.met();
      this.coordinatesShown = editing || HudElement.COORDINATES.met();
      Entity var3 = var1.getCameraEntity();
      if (var3 != null) {
         this.bx = var3.blockPosition().getX();
         this.by = var3.blockPosition().getY();
         this.bz = var3.blockPosition().getZ();
      }

   }

   public void frame(Minecraft var1, float var2) {
      Entity var3 = var1.getCameraEntity();
      if (var3 != null) {
         this.heading = norm(var3.getViewYRot(var2) + 180.0F);
      }

   }

   public boolean hasContent() {
      return this.present && (this.showsTape() || this.showsCoordinates());
   }

   boolean showsTape() {
      return (Boolean)WidgetConfig.COMPASS_TAPE.get() && this.headingShown;
   }

   private boolean showsCoordinates() {
      return (Boolean)WidgetConfig.COMPASS_COORDS.get() && this.coordinatesShown;
   }

   public void loadSample() {
      this.present = true;
      this.headingShown = true;
      this.coordinatesShown = true;
      this.heading = 32.0F;
      this.bx = -128;
      this.by = 64;
      this.bz = 305;
   }

   public int width(Font var1) {
      int width = this.showsTape() ? 160 : 0;
      if (this.showsCoordinates()) {
         width = Math.max(width, smallWidth(var1, this.coords()));
      }

      return width | 1;
   }

   private int lift() {
      return this.showsTape() && WidgetRenderer.docked() ? Math.round((float)Math.max(0, 12) * WidgetRenderer.shown(WidgetRenderer.CLOCK)) : 0;
   }

   public int height(Font var1) {
      int height = this.showsTape() ? 22 + this.lift() : 0;
      if (this.showsCoordinates()) {
         height += 8;
      }

      return height;
   }

   public void drawFrame(GuiGraphics g, int width, int height, float alpha) {
   }

   public void draw(GuiGraphics var1, Font var2, float var3) {
      int width = this.width(var2);
      int centre = width / 2;
      int y = 0;
      if (this.showsTape()) {
         int lift = this.lift();
         var1.pose().pushPose();
         var1.pose().translate(0.0F, (float)lift, 0.0F);
         this.drawBar(var1, var2, centre, var3);
         var1.pose().popPose();
         if (lift > 0 && WidgetRenderer.drawingLive()) {
            WidgetRenderer.CLOCK.drawOnLine(var1, var2, centre, 10 + lift, var3 * WidgetRenderer.shown(WidgetRenderer.CLOCK));
         }

         y = 22 + lift;
      }

      if (this.showsCoordinates()) {
         MutableComponent coords = this.coords();
         small(var1, var2, coords, centre - smallWidth(var2, coords) / 2, y, 15263976, var3 * 0.9F);
      }

   }

   private void drawBar(GuiGraphics g, Font font, int centre, float alpha) {
      int left = centre - 80;

      int first;
      for(int i = 0; i < 160; ++i) {
         first = Math.min(i, 159 - i);
         stroke(g, left + i, 10, alpha * 0.55F * Math.min(1.0F, (float)first / 22.0F));
      }

      float perDegree = 0.8888889F;
      first = (int)Math.floor((double)((this.heading - 90.0F) / 15.0F)) * 15;

      int row;
      for(row = first; (float)row <= this.heading + 90.0F; row += 15) {
         float offset = (float)row - this.heading;
         float room = 90.0F - Math.abs(offset);
         if (!(room < 6.0F)) {
            int x = Math.round((float)centre + offset * perDegree);
            float fade = Math.min(1.0F, room / 24.0F) * this.underArch(x - centre);
            int direction = Math.floorMod(row, 360);
            if (direction % 90 == 0) {
               String letter = cardinal(direction / 90);
               g.pose().pushPose();
               Spatial.depth(g, 0.4F);
               text(g, font, letter, x - font.width(letter) / 2 + 1, 0, 16777215, alpha * fade);
               g.pose().popPose();
               stroke(g, x, 9, alpha * fade);
               stroke(g, x, 11, alpha * fade);
            } else {
               stroke(g, x, 9, alpha * fade * (direction % 45 == 0 ? 0.6F : 0.3F));
            }
         }
      }

      g.pose().pushPose();
      Spatial.depth(g, 0.6F);

      for(row = 0; row < 3; ++row) {
         for(int dx = -(2 - row); dx <= 2 - row; ++dx) {
            stroke(g, centre + dx, 12 + row, alpha);
         }
      }

      g.pose().popPose();
      int var10000 = Math.round(this.heading);
      MutableComponent degrees = Component.literal(var10000 % 360 + "°");
      MutableComponent day = this.lift() > 0 ? WidgetRenderer.CLOCK.dayLabel() : null;
      if (day != null) {
         degrees = Component.translatable("eyeofender.clock.day_moon", new Object[]{degrees, day});
      }

      small(g, font, degrees, centre - smallWidth(font, degrees) / 2 + 1, 16, EoeConfig.modNameRgb(), alpha * 0.9F);
   }

   private float underArch(int fromCentre) {
      if (this.lift() == 0) {
         return 1.0F;
      } else {
         float clear = (float)(Math.abs(fromCentre) - 21) / 6.0F;
         float hidden = Math.max(0.0F, Math.min(1.0F, clear));
         return Math.max(hidden, 1.0F - WidgetRenderer.shown(WidgetRenderer.CLOCK));
      }
   }

   private MutableComponent coords() {
      return Component.literal("X " + this.bx + "  Y " + this.by + "  Z " + this.bz);
   }

   private static String cardinal(int var0) {
      return Component.translatable("eyeofender.compass." + (new String[]{"n", "e", "s", "w"})[var0 & 3]).getString();
   }

   private static float norm(float var0) {
      float var1 = var0 % 360.0F;
      return var1 < 0.0F ? var1 + 360.0F : var1;
   }
}
