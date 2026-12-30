package com.carnaleffigy.eyeofender.content.helditem;

import com.carnaleffigy.eyeofender.content.durability.DurabilityHud;
import com.carnaleffigy.eyeofender.content.requirements.HudElement;
import com.carnaleffigy.eyeofender.content.widgets.PinnedElement;
import com.carnaleffigy.eyeofender.foundation.anim.Motion;
import com.carnaleffigy.eyeofender.foundation.render.HudColors;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.minecraft.client.gui.Gui;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

public final class HeldItemHud {
   private static final int ARMOR_CLEARANCE = 4;
   private static ItemStack shown;
   private static int timer;
   private static Component name;
   private static final Motion.Fade FADE;
   private static final int DEFAULT_LIFT = 59;
   private static int homeY;
   public static final PinnedElement PIN;

   private HeldItemHud() {
   }

   public static boolean active() {
      return (Boolean)WidgetConfig.HELD_ITEM.get() && HudElement.HELD_ITEM.met();
   }

   public static void onOverlayPre(RenderGuiLayerEvent.Pre event) {
      if (active() && event.getName().equals(VanillaGuiLayers.SELECTED_ITEM_NAME)) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null && !mc.player.isSpectator()) {
            event.setCanceled(true);
         }
      }

   }

   public static void tick(Minecraft mc) {
      if (mc.player == null) {
         shown = ItemStack.EMPTY;
         timer = 0;
      } else {
         ItemStack stack = mc.player.getInventory().getSelected();
         boolean same = !shown.isEmpty() && !stack.isEmpty() && ItemStack.isSameItem(stack, shown) && stack.getHoverName().equals(shown.getHoverName());
         shown = stack;
         if (!same) {
            if (stack.isEmpty()) {
               timer = 0;
            } else {
               MutableComponent n = Component.empty().append(stack.getHoverName()).withStyle(stack.getRarity().color());
               if (stack.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)) {
                  n.withStyle(ChatFormatting.ITALIC);
               }

               name = n;
               timer = displayTicks(mc);
               FADE.snap(false).set(true);
            }
         } else if (timer > 0) {
            --timer;
         }
      }

   }

   private static int displayTicks(Minecraft mc) {
      double scale = 1.0;

      try {
         scale = ((Number)mc.options.notificationDisplayTime().get()).doubleValue();
      } catch (Throwable var4) {
      }

      return (int)Math.round(40.0 * scale);
   }

   public static void render(Gui gui, GuiGraphics g, float partialTick, int sw, int sh) {
      Minecraft mc = Minecraft.getInstance();
      FADE.set(timer > 0 && !shown.isEmpty());
      if (active() && !mc.options.hideGui && mc.player != null && mc.gameMode != null && !mc.player.isSpectator() && FADE.visible()) {
         float a = FADE.eased();
         if (!(a <= 0.01F)) {
            Font font = mc.font;
            int w = font.width(name);
            int y = sh - Math.max(Math.max(gui.leftHeight, gui.rightHeight), 59);
            if (!mc.gameMode.canHurtPlayer()) {
               y += 14;
            }

            y = Math.min(y, DurabilityHud.armorTop() - 4 - 11);
            homeY = y;
            int[] shift = PIN.shift(font, sw, sh);
            drawPane(g, font, name, (sw - w) / 2 + shift[0], y + shift[1], a);
         }
      }

   }

   private static Component label() {
      return name.getString().isEmpty() ? Items.DIAMOND_SWORD.getDescription() : name;
   }

   private static void drawPane(GuiGraphics g, Font font, Component text, int x, int y, float a) {
      int w = font.width(text);
      double bg = (Double)EoeConfig.BACKGROUND_OPACITY.get();
      if (bg > 0.001) {
         g.fill(x - 2, y - 1, x + w + 4, y + 11, HudColors.argb(0, Math.min(1.0F, (float)bg * a * 0.55F)));
         g.fill(x - 3, y - 2, x + w + 3, y + 10, HudColors.argb(0, (float)bg * a));
      }

      g.drawString(font, text, x, y, HudColors.text(16777215, a), true);
   }

   static {
      shown = ItemStack.EMPTY;
      name = Component.empty();
      FADE = new Motion.Fade(140.0F, 260.0F);
      homeY = -2147483648;
      PIN = new PinnedElement("held_item", WidgetConfig.HELD_ITEM, WidgetConfig.HELD_ITEM_X, WidgetConfig.HELD_ITEM_Y) {
         protected float[] home(Font font, int screenW, int screenH) {
            int w = font.width(HeldItemHud.label());
            int y = HeldItemHud.homeY == -2147483648 ? screenH - 59 : HeldItemHud.homeY;
            return new float[]{(float)((screenW - w) / 2 - 3), (float)(y - 2), (float)(w + 6), 12.0F};
         }

         public void preview(GuiGraphics g, Font font, int screenW, int screenH, float alpha) {
            float[] b = this.box(font, screenW, screenH);
            HeldItemHud.drawPane(g, font, HeldItemHud.label(), Math.round(b[0]) + 3, Math.round(b[1]) + 2, alpha);
         }
      };
   }
}
