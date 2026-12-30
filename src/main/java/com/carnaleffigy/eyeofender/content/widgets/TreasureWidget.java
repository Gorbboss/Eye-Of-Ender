package com.carnaleffigy.eyeofender.content.widgets;

import com.carnaleffigy.eyeofender.content.layout.LayoutEditorScreen;
import com.carnaleffigy.eyeofender.content.requirements.HudElement;
import com.carnaleffigy.eyeofender.foundation.render.HudColors;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class TreasureWidget extends HudWidget {
   private static final String TARGETS = "Decorations";
   private static final int ARROW_BOX = 11;
   private static final int TEXT_X = 15;
   private static final int LINE_H = 10;
   private static final double DIG_RADIUS = 2.5;
   private static final double STRUCTURE_RADIUS = 48.0;
   private static final int[][] ARROW = new int[][]{{0, -4}, {-1, -3}, {0, -3}, {1, -3}, {-2, -2}, {-1, -2}, {0, -2}, {1, -2}, {2, -2}, {-3, -1}, {-2, -1}, {-1, -1}, {0, -1}, {1, -1}, {2, -1}, {3, -1}, {-1, 0}, {0, 0}, {1, 0}, {-1, 1}, {0, 1}, {1, 1}, {-1, 2}, {0, 2}, {1, 2}, {-1, 3}, {0, 3}, {1, 3}};
   private static final int[][] CROSS = new int[][]{{-3, -3}, {-2, -2}, {-1, -1}, {0, 0}, {1, 1}, {2, 2}, {3, 3}, {3, -3}, {2, -2}, {1, -1}, {-1, 1}, {-2, 2}, {-3, 3}, {-2, -3}, {-3, -2}, {2, 3}, {3, 2}, {2, -3}, {3, -2}, {-2, 3}, {-3, 2}};
   private boolean present;
   private boolean sample;
   private Component title = Component.empty();
   private net.minecraft.core.Holder<net.minecraft.world.level.saveddata.maps.MapDecorationType> type;
   private double targetX;
   private double targetZ;
   private boolean elsewhere;

   public TreasureWidget() {
      super("treasure");
      this.type = MapDecorationTypes.RED_X;
   }

   public ModConfigSpec.BooleanValue enabledValue() {
      return WidgetConfig.TREASURE_ENABLED;
   }

   public ModConfigSpec.DoubleValue xValue() {
      return WidgetConfig.TREASURE_X;
   }

   public ModConfigSpec.DoubleValue yValue() {
      return WidgetConfig.TREASURE_Y;
   }

   public void tick(Minecraft mc) {
      if (!(mc.screen instanceof LayoutEditorScreen)) {
         this.sample = false;
         LocalPlayer player = mc.player;
         this.present = player != null && (this.read(player.getMainHandItem(), player.level()) || this.read(player.getOffhandItem(), player.level()));
      }
   }

   private boolean read(ItemStack stack, Level level) {
      if (!(stack.getItem() instanceof MapItem)) return false;
      var markers = stack.get(net.minecraft.core.component.DataComponents.MAP_DECORATIONS);
      if (markers == null || markers.decorations().isEmpty()) return false;
      var target = markers.decorations().values().iterator().next();
      this.type = target.type();
      this.targetX = target.x();
      this.targetZ = target.z();
      this.title = stack.getHoverName();
      this.elsewhere = this.isVanillaTarget() && level.dimension() != Level.OVERWORLD;
      return true;
   }

   private boolean isVanillaTarget() {
      return this.type == MapDecorationTypes.RED_X || this.type == MapDecorationTypes.WOODLAND_MANSION || this.type == MapDecorationTypes.OCEAN_MONUMENT;
   }

   public HudElement requirement() {
      return HudElement.TREASURE;
   }

   public boolean hasContent() {
      return this.present;
   }

   public void loadSample() {
      this.sample = true;
      this.present = true;
      this.elsewhere = false;
      this.type = MapDecorationTypes.RED_X;
      this.title = Component.translatable("eyeofender.treasure.sample");
   }

   public int width(Font font) {
      int text = Math.max(font.width(this.title), smallWidth(font, this.hint()));
      return 15 + text;
   }

   public int height(Font font) {
      return 18;
   }

   public void draw(GuiGraphics g, Font font, float alpha) {
      float bearing = this.bearing();
      double distance = this.distance();
      int cx = 8;
      int cy = 8;
      if (this.elsewhere) {
         this.shape(g, CROSS, cx, cy, 0.0F, alpha * 0.45F);
      } else if (this.arrived(distance)) {
         float pulse = 0.65F + 0.35F * Mth.sin((float)(System.currentTimeMillis() % 1200L) / 1200.0F * 6.2831855F);
         this.shape(g, CROSS, cx, cy, 0.0F, alpha * pulse);
      } else {
         this.shape(g, ARROW, cx, cy, bearing, alpha);
      }

      text(g, font, this.title.getString(), 15, 0, 16777215, alpha);
      small(g, font, this.hint(), 15, 11, this.elsewhere ? 11053224 : EoeConfig.modNameRgb(), alpha * 0.9F);
   }

   private Component hint() {
      if (this.elsewhere) {
         return Component.translatable("eyeofender.treasure.overworld");
      } else {
         double distance = this.distance();
         return this.arrived(distance) ? Component.translatable(this.type == MapDecorationTypes.RED_X ? "eyeofender.treasure.dig" : "eyeofender.treasure.arrived") : Component.translatable("eyeofender.treasure.distance", new Object[]{rounded(distance), Component.translatable("eyeofender.treasure." + side(this.bearing()))});
      }
   }

   private boolean arrived(double distance) {
      return distance <= (this.type == MapDecorationTypes.RED_X ? 2.5 : 48.0);
   }

   private double distance() {
      if (this.sample) {
         return 120.0;
      } else {
         Entity camera = Minecraft.getInstance().getCameraEntity();
         if (camera == null) {
            return 0.0;
         } else {
            double dx = this.targetX - camera.getX();
            double dz = this.targetZ - camera.getZ();
            return Math.sqrt(dx * dx + dz * dz);
         }
      }
   }

   private float bearing() {
      if (this.sample) {
         return 35.0F;
      } else {
         Minecraft mc = Minecraft.getInstance();
         Entity camera = mc.getCameraEntity();
         if (camera == null) {
            return 0.0F;
         } else {
            double dx = this.targetX - camera.getX();
            double dz = this.targetZ - camera.getZ();
            float towards = (float)Math.toDegrees(Math.atan2(-dx, dz));
            return Mth.wrapDegrees(towards - camera.getViewYRot(mc.getTimer().getGameTimeDeltaPartialTick(false)));
         }
      }
   }

   private static String side(float bearing) {
      float turn = Math.abs(bearing);
      if (turn <= 45.0F) {
         return "ahead";
      } else if (turn >= 135.0F) {
         return "behind";
      } else {
         return bearing > 0.0F ? "right" : "left";
      }
   }

   private static String rounded(double distance) {
      long blocks = Math.round(distance);
      long step = blocks >= 2000L ? 100L : (blocks >= 200L ? 10L : (blocks >= 50L ? 5L : 1L));
      return String.valueOf(Math.max(1L, Math.round((double)blocks / (double)step) * step));
   }

   private void shape(GuiGraphics g, int[][] pixels, int cx, int cy, float degrees, float alpha) {
      g.pose().pushPose();
      g.pose().translate((float)cx + 0.5F, (float)cy + 0.5F, 0.0F);
      g.pose().mulPose(Axis.ZP.rotationDegrees(degrees));
      int[][] var7 = pixels;
      int var8 = pixels.length;

      int var9;
      int[] pixel;
      for(var9 = 0; var9 < var8; ++var9) {
         pixel = var7[var9];
         g.fill(pixel[0], pixel[1] + 1, pixel[0] + 1, pixel[1] + 2, HudColors.argb(0, alpha * 0.45F));
      }

      var7 = pixels;
      var8 = pixels.length;

      for(var9 = 0; var9 < var8; ++var9) {
         pixel = var7[var9];
         g.fill(pixel[0], pixel[1], pixel[0] + 1, pixel[1] + 1, HudColors.argb(16777215, alpha));
      }

      g.pose().popPose();
   }
}
