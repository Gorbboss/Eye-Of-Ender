package com.carnaleffigy.eyeofender.content.widgets;

import com.carnaleffigy.eyeofender.content.durability.DurabilityHud;
import com.carnaleffigy.eyeofender.content.glass.Spatial;
import com.carnaleffigy.eyeofender.content.helditem.HeldItemHud;
import com.carnaleffigy.eyeofender.content.layout.LayoutEditorScreen;
import com.carnaleffigy.eyeofender.content.pickups.PickupsWidget;
import com.carnaleffigy.eyeofender.foundation.anim.Motion;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;

public final class WidgetRenderer {
   public static final CompassWidget COMPASS = new CompassWidget();
   static final ClockWidget CLOCK = new ClockWidget();
   static final FollowersWidget FOLLOWERS = new FollowersWidget();
   static final PickupsWidget PICKUPS = new PickupsWidget();
   static final TreasureWidget TREASURE = new TreasureWidget();
   static final List<HudWidget> ALL;
   static final int MARGIN = 6;
   private static final int BOSS_STEP = 19;
   private static final int BOSS_CLEARANCE = 2;
   private static final int BOSS_HALF_WIDTH = 91;
   private static final double[][][] OLD_SPOTS;
   private static final double[][] HOMES;
   private static final double DIAL_PICKUPS_Y = 0.62;
   private static Field bossEvents;
   private static final float DOCK_SNAP = 0.03F;
   private static boolean migrated;
   private static boolean live;
   private static long lastNanos;

   public static List<Placeable> placeables() {
      List<Placeable> all = new ArrayList(ALL);
      all.add(HeldItemHud.PIN);
      all.add(DurabilityHud.ARMOR_PIN);
      all.add(DurabilityHud.WINGS_PIN);
      return all;
   }

   private WidgetRenderer() {
   }

   public static void tick() {
      Minecraft var0 = Minecraft.getInstance();
      if (!migrated) {
         migrated = true;
         migrate();
      }

      Iterator var1 = ALL.iterator();

      while(var1.hasNext()) {
         HudWidget var2 = (HudWidget)var1.next();
         if (var2.enabled()) {
            var2.tick(var0);
         }
      }

   }

   public static void render(GuiGraphics var0, float var1, int var2, int var3) {
      long var4 = System.nanoTime();
      float var6 = lastNanos == 0L ? 0.0F : Math.min(0.1F, (float)(var4 - lastNanos) / 1.0E9F);
      lastNanos = var4;
      Minecraft var7 = Minecraft.getInstance();
      if (var7.player != null && !var7.options.hideGui && !var7.getDebugOverlay().showDebugScreen() && !(var7.screen instanceof LayoutEditorScreen)) {
         Spatial.update(var7, var6, var1);
         COMPASS.frame(var7, var1);
         float var8 = ((Double)EoeConfig.ANIMATION_SPEED.get()).floatValue();
         Font var9 = var7.font;

         Iterator var10;
         HudWidget var11;
         boolean var12;
         for(var10 = ALL.iterator(); var10.hasNext(); var11.alpha = HudWidget.approach(var11.alpha, var12 ? 1.0F : 0.0F, var6 * 6.0F * var8)) {
            var11 = (HudWidget)var10.next();
            var12 = var11.enabled() && var11.hasContent() && var11.unlocked();
         }

         var10 = ALL.iterator();

         while(true) {
            do {
               if (!var10.hasNext()) {
                  return;
               }

               var11 = (HudWidget)var10.next();
            } while(var11 == CLOCK && docked() && COMPASS.alpha >= 0.01F && COMPASS.showsTape());

            if (!(var11.alpha < 0.01F)) {
               float var13 = Motion.out(var11.alpha);
               draw(var0, var9, var11, var13, var2, var3, true);
            }
         }
      }
   }

   static float scale() {
      return ((Double)EoeConfig.HUD_SCALE.get()).floatValue();
   }

   private static void migrate() {
      HudWidget[] moved = new HudWidget[]{COMPASS, CLOCK};
      boolean changed = false;

      for(int i = 0; i < moved.length; ++i) {
         double[][] var3 = OLD_SPOTS[i];
         int var4 = var3.length;

         for(int var5 = 0; var5 < var4; ++var5) {
            double[] spot = var3[var5];
            if (at(moved[i], spot[0], spot[1])) {
               moved[i].xValue().set(HOMES[i][0]);
               moved[i].yValue().set(HOMES[i][1]);
               changed = true;
               break;
            }
         }
      }

      if (at(PICKUPS, (Double)WidgetConfig.PICKUPS_X.getDefault(), 0.62)) {
         PICKUPS.yValue().set((Double)WidgetConfig.PICKUPS_Y.getDefault());
         changed = true;
      }

      if (changed) {
         EoeConfig.SPEC.save();
      }

   }

   static boolean docked() {
      return COMPASS.enabled() && CLOCK.enabled() && Math.abs((Double)CLOCK.xValue().get() - (Double)COMPASS.xValue().get()) < 0.029999999329447746 && Math.abs((Double)CLOCK.yValue().get() - (Double)COMPASS.yValue().get()) < 0.029999999329447746;
   }

   static float shown(HudWidget widget) {
      return Minecraft.getInstance().screen instanceof LayoutEditorScreen ? 1.0F : Motion.out(widget.alpha);
   }

   static boolean drawingLive() {
      return live;
   }

   private static boolean at(HudWidget widget, double x, double y) {
      return Math.abs((Double)widget.xValue().get() - x) < 1.0E-4 && Math.abs((Double)widget.yValue().get() - y) < 1.0E-4;
   }

   private static int bossBars() {
      try {
         BossHealthOverlay overlay = Minecraft.getInstance().gui.getBossOverlay();
         if (bossEvents == null) {
            Field[] var1 = BossHealthOverlay.class.getDeclaredFields();
            int var2 = var1.length;

            for(int var3 = 0; var3 < var2; ++var3) {
               Field field = var1[var3];
               if (Map.class.isAssignableFrom(field.getType())) {
                  field.setAccessible(true);
                  bossEvents = field;
                  break;
               }
            }
         }

         return bossEvents == null ? 0 : ((Map)bossEvents.get(overlay)).size();
      } catch (RuntimeException | ReflectiveOperationException var5) {
         return 0;
      }
   }

   static float[] box(HudWidget var0, Font var1, int var2, int var3) {
      float var5;
      if (var0 == CLOCK && docked() && COMPASS.showsTape()) {
         float[] compass = box(COMPASS, var1, var2, var3);
         var5 = (float)CLOCK.width(var1) * scale();
         return new float[]{compass[0] + (compass[2] - var5) / 2.0F, compass[1], var5, 22.0F * scale()};
      } else {
         float var4 = scale();
         var5 = (float)var0.width(var1) * var4;
         float var6 = (float)var0.height(var1) * var4;
         float var7 = anchor(((Double)var0.xValue().get()).floatValue(), var5, var2);
         float var8 = anchor(((Double)var0.yValue().get()).floatValue(), var6, var3);
         float var9 = 6.0F + (Spatial.on() ? var5 * 0.06F + 3.0F : 0.0F);
         float var10 = 6.0F + (Spatial.on() ? var6 * 0.05F + 2.0F : 0.0F);
         float x = clamp(var7, var9, (float)var2 - var5 - var9);
         float y = clamp(var8, var10, (float)var3 - var6 - var10);
         int bosses = bossBars();
         if (bosses > 0 && ((Double)var0.yValue().get()).floatValue() < 0.33333334F && x < (float)var2 / 2.0F + 91.0F && x + var5 > (float)var2 / 2.0F - 91.0F) {
            y = Math.max(y, (float)(bosses * 19 + 2));
         }

         return new float[]{x, y, var5, var6};
      }
   }

   static float anchor(float var0, float var1, int var2) {
      if (var0 < 0.33333334F) {
         return var0 * (float)var2;
      } else {
         return var0 > 0.6666667F ? var0 * (float)var2 - var1 : var0 * (float)var2 - var1 / 2.0F;
      }
   }

   static double fraction(float var0, float var1, int var2) {
      float var3 = (var0 + var1 / 2.0F) / (float)var2;
      if (var3 < 0.33333334F) {
         return (double)clamp(var0 / (float)var2, 0.0F, 1.0F);
      } else {
         return var3 > 0.6666667F ? (double)clamp((var0 + var1) / (float)var2, 0.0F, 1.0F) : (double)clamp(var3, 0.0F, 1.0F);
      }
   }

   static void draw(GuiGraphics var0, Font var1, HudWidget var2, float var3, int var4, int var5, boolean var6) {
      float[] var7 = box(var2, var1, var4, var5);
      float var8 = scale();
      int var9 = var2.width(var1);
      int var10 = var2.height(var1);
      boolean var11 = Spatial.isFlat();
      Spatial.flatten(var11 || !var6);
      Spatial.lean(var2.lean());
      Spatial.begin(var0, var7[0] - 3.0F * var8, var7[1] - 3.0F * var8, var7[2] + 7.0F * var8, var7[3] + 6.0F * var8, var4, var5);
      Spatial.lean(1.0F);
      var0.pose().pushPose();
      var0.pose().translate(var7[0], var7[1], 0.0F);
      var0.pose().scale(var8, var8, 1.0F);
      var2.drawFrame(var0, var9, var10, var3);
      live = var6;
      var2.draw(var0, var1, var3);
      live = false;
      var0.pose().popPose();
      Spatial.end(var0);
      Spatial.flatten(var11);
   }

   public static float clamp(float var0, float var1, float var2) {
      return var2 < var1 ? var1 : Math.max(var1, Math.min(var2, var0));
   }

   static {
      ALL = List.of(COMPASS, CLOCK, FOLLOWERS, PICKUPS, TREASURE);
      OLD_SPOTS = new double[][][]{{{0.992, 0.012}, {0.0, 1.0}}, {{0.008, 0.012}, {1.0, 1.0}}};
      HOMES = new double[][]{{0.5, 0.012}, {0.5, 0.012}};
   }
}
