package com.carnaleffigy.eyeofender.content.settings;

import com.carnaleffigy.eyeofender.content.layout.LayoutEditorScreen;
import com.carnaleffigy.eyeofender.content.widgets.HudWidget;
import com.carnaleffigy.eyeofender.content.widgets.WidgetRenderer;
import com.carnaleffigy.eyeofender.foundation.anim.Motion;
import com.carnaleffigy.eyeofender.foundation.render.HudColors;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class EoeOptionsScreen extends Screen {
   private static final int ROW_H = 14;
   private static final int COL_W = 220;
   private static final int TOP = 34;
   private static final int BOTTOM = 40;
   private static final double[] LEVELS = new double[]{0.0, 0.5, 1.0, 1.5, 2.0};
   private static final String[] LEVEL_KEYS = new String[]{"off", "subtle", "medium", "strong", "max"};
   private static final double[] SCALES = new double[]{0.75, 1.0, 1.25, 1.5};
   private static final String[] SCALE_KEYS = new String[]{"75", "100", "125", "150"};
   private static final double[] DELAYS = new double[]{0.0, 0.2, 0.35, 0.5, 0.75, 1.0};
   private static final String[] DELAY_KEYS = new String[]{"0", "200", "350", "500", "750", "1000"};
   private static final double[] BAR_WIDTHS = new double[]{0.75, 1.0, 1.5, 2.0};
   private static final String[] BAR_WIDTH_KEYS = new String[]{"75", "100", "150", "200"};
   private static final double[] BAR_THICKNESSES = new double[]{1.0, 2.0, 3.0};
   private static final String[] BAR_THICKNESS_KEYS = new String[]{"1", "2", "3"};
   private static final double[] BAR_RANGES = new double[]{12.0, 24.0, 32.0, 48.0, 64.0};
   private static final String[] BAR_RANGE_KEYS = new String[]{"12", "24", "32", "48", "64"};
   private final Screen parent;
   private final List<Entry> entries = new ArrayList();
   private final Component heading = Component.translatable("eyeofender.options.title");
   private float scroll;
   private int mouseX;
   private int mouseY;
   private final long openedAt = System.currentTimeMillis();

   public EoeOptionsScreen(Screen var1) {
      super(Component.translatable("eyeofender.options.title"));
      this.parent = var1;
      this.entries.add(new Section("label"));
      this.entries.add(new Toggle("hud", EoeConfig.HUD_ENABLED));
      this.entries.add(new Toggle("label_blocks", EoeConfig.LABEL_BLOCKS));
      this.entries.add(new Toggle("label_items", EoeConfig.LABEL_ITEMS));
      this.entries.add(new Toggle("label_entities", EoeConfig.LABEL_ENTITIES));
      this.entries.add(new Cycle("focus_delay", EoeConfig.HUD_DELAY, DELAYS, "delay.", DELAY_KEYS));
      this.entries.add(new Toggle("mod_name", EoeConfig.SHOW_MOD_NAME));
      this.entries.add(new Toggle("actions", EoeConfig.SHOW_ACTIONS));
      this.entries.add(new Toggle("connector", EoeConfig.SHOW_CONNECTOR));
      this.entries.add(new Toggle("container_preview", WidgetConfig.CONTAINER_PREVIEW));
      this.entries.add(new Toggle("fluids", WidgetConfig.FLUIDS));
      this.entries.add(new Toggle("extras", WidgetConfig.EXTRAS));
      this.entries.add(new Toggle("mobs", WidgetConfig.MOBS));
      this.entries.add(new Toggle("mob_bars", WidgetConfig.MOB_BARS));
      this.entries.add(new Toggle("held_item", WidgetConfig.HELD_ITEM));
      this.entries.add(new Toggle("armor_durability", WidgetConfig.ARMOR_DURABILITY));
      this.entries.add(new Toggle("elytra_durability", WidgetConfig.ELYTRA_DURABILITY));
      this.entries.add(new Toggle("outline", EoeConfig.OUTLINE_ENABLED));
      this.entries.add(new Toggle("outline_foliage", EoeConfig.OUTLINE_FOLLOW_FOLIAGE));
      this.entries.add(new Cycle("scale", EoeConfig.HUD_SCALE, SCALES, "scale.", SCALE_KEYS));
      this.entries.add(new Section("health_bars"));
      this.entries.add(new Toggle("bar_on_aim", WidgetConfig.MOB_BAR_ON_AIM));
      this.entries.add(new Toggle("bar_trail", WidgetConfig.MOB_BAR_TRAIL));
      this.entries.add(new Toggle("bar_only_damaged", WidgetConfig.MOB_BAR_ONLY_DAMAGED));
      this.entries.add(new Toggle("bar_hostile", WidgetConfig.MOB_BAR_HOSTILE));
      this.entries.add(new Toggle("bar_passive", WidgetConfig.MOB_BAR_PASSIVE));
      this.entries.add(new Toggle("bar_players", WidgetConfig.MOB_BAR_PLAYERS));
      this.entries.add(new Cycle("bar_width", WidgetConfig.MOB_BAR_WIDTH, BAR_WIDTHS, "scale.", BAR_WIDTH_KEYS));
      this.entries.add(new Cycle("bar_thickness", WidgetConfig.MOB_BAR_THICKNESS, BAR_THICKNESSES, "thickness.", BAR_THICKNESS_KEYS));
      this.entries.add(new Cycle("bar_range", WidgetConfig.MOB_BAR_RANGE, BAR_RANGES, "range.", BAR_RANGE_KEYS));
      this.entries.add(new Section("nameplates"));
      this.entries.add(new Toggle("nameplate_clean", WidgetConfig.NAMEPLATE_CLEAN));
      this.entries.add(new Toggle("nameplate_shadow", WidgetConfig.NAMEPLATE_SHADOW));
      this.entries.add(new Section("widgets"));
      this.entries.add(new Toggle("compass", WidgetConfig.COMPASS_ENABLED));
      this.entries.add(new Toggle("clock", WidgetConfig.CLOCK_ENABLED));
      this.entries.add(new Toggle("companions", WidgetConfig.FOLLOWERS_ENABLED));
      this.entries.add(new Toggle("pickups", WidgetConfig.PICKUPS_ENABLED));
      this.entries.add(new Toggle("treasure", WidgetConfig.TREASURE_ENABLED));
      this.entries.add(new Section("spatial"));
      this.entries.add(new Toggle("spatial", WidgetConfig.SPATIAL_ENABLED));
      this.entries.add(new Cycle("curve", WidgetConfig.SPATIAL_CURVE, LEVELS, "level.", LEVEL_KEYS));
      this.entries.add(new Cycle("sway", WidgetConfig.SPATIAL_SWAY, LEVELS, "level.", LEVEL_KEYS));
      this.entries.add(new Cycle("depth", WidgetConfig.SPATIAL_DEPTH, LEVELS, "level.", LEVEL_KEYS));
      this.entries.add(new Section("chat"));
      this.entries.add(new Toggle("chat_messages", WidgetConfig.CHAT_MESSAGES));
      this.entries.add(new Toggle("chat_bar", WidgetConfig.CHAT_BAR));
      this.entries.add(new Toggle("chat_raise", WidgetConfig.CHAT_RAISE));
      this.entries.add(new Toggle("chat_indicator", WidgetConfig.CHAT_NO_INDICATOR));
      this.entries.add(new Toggle("chat_items", WidgetConfig.CHAT_ITEMS));
      this.entries.add(new Toggle("typing", WidgetConfig.TYPING));
      this.entries.add(new Section("compass"));
      this.entries.add(new Toggle("compass_tape", WidgetConfig.COMPASS_TAPE));
      this.entries.add(new Toggle("compass_coords", WidgetConfig.COMPASS_COORDS));
      this.entries.add(new Section("clock"));
      this.entries.add(new Toggle("clock_24h", WidgetConfig.CLOCK_24H));
      this.entries.add(new Toggle("clock_real", WidgetConfig.CLOCK_REAL_TIME));
      this.entries.add(new Toggle("clock_day", WidgetConfig.CLOCK_DAY));
      this.entries.add(new Section("companions"));
      this.entries.add(new Toggle("companions_sitting", WidgetConfig.FOLLOWERS_SITTING));
   }

   private static int sw() {
      return Minecraft.getInstance().getWindow().getGuiScaledWidth();
   }

   private static int sh() {
      return Minecraft.getInstance().getWindow().getGuiScaledHeight();
   }

   private static MutableComponent label(String var0) {
      return Component.translatable("eyeofender.options." + var0);
   }

   private int listHeight() {
      return this.entries.size() * 14;
   }

   private float maxScroll() {
      return (float)Math.max(0, this.listHeight() - (sh() - 34 - 40));
   }

   private int[] editButton() {
      int var1 = 150;
      int var2 = sw() / 2 - var1 - 4;
      return new int[]{var2, sh() - 30, var2 + var1, sh() - 14};
   }

   private int[] doneButton() {
      int var1 = sw() / 2 + 4;
      return new int[]{var1, sh() - 30, var1 + 100, sh() - 14};
   }

   private static boolean inside(int[] var0, double var1, double var3) {
      return var1 >= (double)var0[0] && var1 < (double)var0[2] && var3 >= (double)var0[1] && var3 < (double)var0[3];
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      float t = Motion.progress(this.openedAt, 180.0F);
      var1.pose().pushPose();
      var1.pose().translate(0.0F, (1.0F - Motion.pop(t)) * 8.0F, 0.0F);
      RenderSystem.enableBlend();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, Math.max(0.02F, Motion.out(t)));

      try {
         this.renderContent(var1, var2, var3, var4);
      } finally {
         var1.flush();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         var1.pose().popPose();
      }

   }

   private void renderContent(GuiGraphics var1, int var2, int var3, float var4) {
      Minecraft var5 = Minecraft.getInstance();
      Font var6 = var5.font;
      int var7 = sw();
      int var8 = sh();
      this.mouseX = var2;
      this.mouseY = var3;
      this.scroll = WidgetRenderer.clamp(this.scroll, 0.0F, this.maxScroll());
      var1.fill(0, 0, var7, var8, var5.level == null ? -267645936 : -1342177280);
      int var9 = var7 / 2 - 110;
      var1.fill(var9, 10, var9 + 1, 21, HudColors.argb(16777215, 0.9F));
      var1.drawString(var6, this.heading, var9 + 5, 12, HudColors.text(16777215, 1.0F), true);
      HudWidget.divider(var1, var9 + 5, 24, 36, 1.0F);
      int var10 = 34 - Math.round(this.scroll);

      for(int var11 = 0; var11 < this.entries.size(); ++var11) {
         int var12 = var10 + var11 * 14;
         if (var12 >= 32 && var12 + 14 <= var8 - 40 + 2) {
            Entry var13 = (Entry)this.entries.get(var11);
            boolean var14 = !(var13 instanceof Section) && var2 >= var9 && var2 < var9 + 220 && var3 >= var12 && var3 < var12 + 14;
            if (var14) {
               var1.fill(var9, var12, var9 + 220, var12 + 14, HudColors.argb(16777215, 0.07F));
               var1.fill(var9, var12, var9 + 1, var12 + 14, HudColors.argb(16777215, 0.9F));
            }

            MutableComponent var25;
            if (var13 instanceof Section) {
               Section var15 = (Section)var13;
               var25 = label("section." + var15.key()).withStyle(ChatFormatting.ITALIC);
               HudWidget.small(var1, var6, var25, var9 + 5, var12 + 5, EoeConfig.modNameRgb(), 1.0F);
               var1.fill(var9 + 5, var12 + 14 - 2, var9 + 220, var12 + 14 - 1, HudColors.argb(16777215, 0.12F));
            } else if (var13 instanceof Toggle) {
               Toggle var16 = (Toggle)var13;
               var1.drawString(var6, label(var16.key()), var9 + 9, var12 + 3, HudColors.text(15263976, var14 ? 1.0F : 0.85F), true);
               pill(var1, var9 + 220 - 18, var12 + 3, (Boolean)var16.value().get());
            } else if (var13 instanceof Cycle) {
               Cycle var17 = (Cycle)var13;
               var1.drawString(var6, label(var17.key()), var9 + 9, var12 + 3, HudColors.text(15263976, var14 ? 1.0F : 0.85F), true);
               String var10000 = var17.prefix();
               var25 = label(var10000 + var17.names()[nearest(var17)]);
               int var19 = var6.width(var25);
               var1.drawString(var6, var25, var9 + 220 - 4 - var19, var12 + 3, HudColors.text(16777215, 1.0F), true);
               dots(var1, var9 + 220 - 4 - var19 - 4 - var17.steps().length * 3, var12 + 6, var17.steps().length, nearest(var17));
            }
         }
      }

      if (this.maxScroll() > 0.0F) {
         float var20 = this.scroll / this.maxScroll();
         int var21 = 34;
         int var22 = var8 - 34 - 40;
         int var23 = Math.max(10, var22 * var22 / this.listHeight());
         int var24 = var21 + Math.round((float)(var22 - var23) * var20);
         var1.fill(var9 + 220 + 6, var21, var9 + 220 + 7, var21 + var22, HudColors.argb(16777215, 0.12F));
         var1.fill(var9 + 220 + 6, var24, var9 + 220 + 7, var24 + var23, HudColors.argb(16777215, 0.7F));
      }

      button(var1, var6, this.editButton(), Component.translatable("eyeofender.options.edit_layout"), var2, var3);
      button(var1, var6, this.doneButton(), Component.translatable("eyeofender.options.done"), var2, var3);
   }

   private static void pill(GuiGraphics var0, int var1, int var2, boolean var3) {
      int var4 = 14;
      int var5 = 7;
      if (var3) {
         var0.fill(var1, var2, var1 + var4, var2 + var5, HudColors.argb(16777215, 0.9F));
         var0.fill(var1 + var4 - 6, var2 + 1, var1 + var4 - 1, var2 + var5 - 1, HudColors.argb(0, 0.85F));
      } else {
         int var6 = HudColors.argb(16777215, 0.4F);
         var0.fill(var1, var2, var1 + var4, var2 + 1, var6);
         var0.fill(var1, var2 + var5 - 1, var1 + var4, var2 + var5, var6);
         var0.fill(var1, var2 + 1, var1 + 1, var2 + var5 - 1, var6);
         var0.fill(var1 + var4 - 1, var2 + 1, var1 + var4, var2 + var5 - 1, var6);
         var0.fill(var1 + 1, var2 + 1, var1 + 6, var2 + var5 - 1, HudColors.argb(16777215, 0.4F));
      }

   }

   private static void dots(GuiGraphics var0, int var1, int var2, int var3, int var4) {
      for(int var5 = 0; var5 < var3; ++var5) {
         var0.fill(var1 + var5 * 3, var2, var1 + var5 * 3 + 2, var2 + 2, HudColors.argb(16777215, var5 == var4 ? 1.0F : 0.25F));
      }

   }

   private static void button(GuiGraphics var0, Font var1, int[] var2, Component var3, int var4, int var5) {
      boolean var6 = inside(var2, (double)var4, (double)var5);
      var0.fill(var2[0], var2[1], var2[2], var2[3], HudColors.argb(16777215, var6 ? 0.16F : 0.06F));
      var0.fill(var2[0], var2[1], var2[0] + 1, var2[3], HudColors.argb(16777215, 0.9F));
      int var7 = var1.width(var3);
      var0.drawString(var1, var3, (var2[0] + var2[2] - var7) / 2, var2[1] + 4, HudColors.text(16777215, var6 ? 1.0F : 0.85F), true);
   }

   private static int nearest(Cycle var0) {
      double var1 = (Double)var0.value().get();
      int var3 = 0;

      for(int var4 = 1; var4 < var0.steps().length; ++var4) {
         if (Math.abs(var0.steps()[var4] - var1) < Math.abs(var0.steps()[var3] - var1)) {
            var3 = var4;
         }
      }

      return var3;
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      if (var5 == 0 && inside(this.editButton(), var1, var3)) {
         save();
         Minecraft.getInstance().setScreen(new LayoutEditorScreen(this));
         return true;
      } else if (var5 == 0 && inside(this.doneButton(), var1, var3)) {
         this.onClose();
         return true;
      } else {
         int var6 = sw() / 2 - 110;
         if (var1 >= (double)var6 && var1 < (double)(var6 + 220) && var3 >= 34.0 && var3 < (double)(sh() - 40)) {
            int var7 = (int)Math.floor((var3 - 34.0 + (double)this.scroll) / 14.0);
            if (var7 >= 0 && var7 < this.entries.size()) {
               Entry var8 = (Entry)this.entries.get(var7);
               if (var8 instanceof Toggle) {
                  Toggle var12 = (Toggle)var8;
                  var12.value().set(!(Boolean)var12.value().get());
                  return true;
               }

               if (var8 instanceof Cycle) {
                  Cycle var9 = (Cycle)var8;
                  int var10 = var9.steps().length;
                  int var11 = Math.floorMod(nearest(var9) + (var5 == 1 ? -1 : 1), var10);
                  var9.value().set(var9.steps()[var11]);
                  return true;
               }
            }
         }

         return super.mouseClicked(var1, var3, var5);
      }
   }

   public boolean mouseScrolled(double var1, double var3, double var5) {
      this.scroll = WidgetRenderer.clamp(this.scroll - (float)var5 * 14.0F * 2.0F, 0.0F, this.maxScroll());
      return true;
   }

   private static void save() {
      EoeConfig.SPEC.save();
   }

   public void onClose() {
      save();
      Minecraft.getInstance().setScreen(this.parent);
   }

   private static record Section(String key) implements Entry {
      private Section(String key) {
         this.key = key;
      }

      public String key() {
         return this.key;
      }
   }

   private static record Toggle(String key, ModConfigSpec.BooleanValue value) implements Entry {
      private Toggle(String key, ModConfigSpec.BooleanValue value) {
         this.key = key;
         this.value = value;
      }

      public String key() {
         return this.key;
      }

      public ModConfigSpec.BooleanValue value() {
         return this.value;
      }
   }

   private static record Cycle(String key, ModConfigSpec.DoubleValue value, double[] steps, String prefix, String[] names) implements Entry {
      private Cycle(String key, ModConfigSpec.DoubleValue value, double[] steps, String prefix, String[] names) {
         this.key = key;
         this.value = value;
         this.steps = steps;
         this.prefix = prefix;
         this.names = names;
      }

      public String key() {
         return this.key;
      }

      public ModConfigSpec.DoubleValue value() {
         return this.value;
      }

      public double[] steps() {
         return this.steps;
      }

      public String prefix() {
         return this.prefix;
      }

      public String[] names() {
         return this.names;
      }
   }

   private interface Entry {
   }
}
