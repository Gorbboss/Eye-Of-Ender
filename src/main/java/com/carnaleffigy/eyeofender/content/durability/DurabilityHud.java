package com.carnaleffigy.eyeofender.content.durability;

import com.carnaleffigy.eyeofender.content.mobs.HealthTrail;
import com.carnaleffigy.eyeofender.content.requirements.HudElement;
import com.carnaleffigy.eyeofender.content.widgets.PinnedElement;
import com.carnaleffigy.eyeofender.foundation.anim.Motion;
import com.carnaleffigy.eyeofender.foundation.render.HudColors;
import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.gui.Gui;

public final class DurabilityHud {
   private static final EquipmentSlot[] ARMOR;
   private static final int HOTBAR_HEIGHT = 22;
   private static final int LEVEL_NUMBER_TOP = 35;
   private static final int SPACING = 5;
   private static final int BAR_LENGTH = 13;
   private static final int BAR_THICKNESS = 1;
   private static final int BAR_BACKING = 2;
   private static final int BAR_GAP = 1;
   private static final int CROSSHAIR_SIZE = 15;
   private static final int WING_DROP = 9;
   private static final int WING_ROOT_GAP = 4;
   private static final int[] FEATHER_LENGTHS;
   private static final float[] FEATHER_ANGLES;
   private static final float FOLDED_ANGLE = 70.0F;
   private static final float FLAP_DEGREES = 5.0F;
   private static final float FLAP_PERIOD_MS = 1700.0F;
   private static final float WORN = 0.1F;
   private static final float LOW = 0.15F;
   private static final int GLINT_RGB = 13144319;
   private static final float GLINT_PERIOD_MS = 2600.0F;
   private static final float GLINT_SWEEP_MS = 900.0F;
   private static final long GLINT_STAGGER_MS = 350L;
   private static final long RISE_STAGGER_MS = 70L;
   private static final float HIT_MS = 420.0F;
   private static final int TRAIL_RGB = 14174015;
   private static final int ARMOR_HEIGHT;
   private static final int[] WING_BOUNDS;
   public static final PinnedElement ARMOR_PIN;
   public static final PinnedElement WINGS_PIN;
   private static final Gauge[] PIECES;
   private static final Gauge WINGS;
   private static final Motion.Clock CLOCK;
   private static int armorTop;

   private DurabilityHud() {
   }

   private static int crosshairX(int sw) {
      return (sw - 15) / 2 + 7;
   }

   private static int crosshairY(int sh) {
      return (sh - 15) / 2 + 7;
   }

   private static boolean experience() {
      Minecraft mc = Minecraft.getInstance();
      return mc.gameMode != null && mc.gameMode.hasExperience();
   }

   private static int[] armorOrigin(int sw, int sh, boolean experience) {
      int bottom = sh - (experience ? 35 : 22) - 5;
      return new int[]{crosshairX(sw) - 6, bottom - ARMOR_HEIGHT};
   }

   private static float wingAngle(int feather, float unfold, float flap) {
      return Mth.lerp(unfold, 70.0F, FEATHER_ANGLES[feather] + flap * (1.0F - (float)feather * 0.15F));
   }

   private static int[] wingBounds() {
      int minX = 0;
      int minY = 0;
      int maxX = 0;
      int maxY = 0;

      for(int i = 0; i < FEATHER_LENGTHS.length; ++i) {
         float[] var5 = new float[]{-5.0F, 0.0F, 5.0F};
         int var6 = var5.length;

         for(int var7 = 0; var7 < var6; ++var7) {
            float flap = var5[var7];
            float radians = wingAngle(i, 1.0F, flap) * 0.017453292F;
            float reach = Math.abs(Mth.cos(radians));
            float drop = Mth.sin(radians);

            for(int side = -1; side <= 1; side += 2) {
               for(int step = 0; step < FEATHER_LENGTHS[i]; ++step) {
                  int px = side * (4 + i / 2) + side * Math.round(reach * (float)step);
                  int py = i / 2 + Math.round(drop * (float)step);
                  minX = Math.min(minX, px);
                  maxX = Math.max(maxX, px);
                  minY = Math.min(minY, py);
                  maxY = Math.max(maxY, py + 1);
               }
            }
         }
      }

      return new int[]{minX, minY, maxX, maxY};
   }

   private static void previewArmor(GuiGraphics g, int left, int top, float alpha) {
      for(int i = 0; i < ARMOR.length; ++i) {
         int y = top + i * 3;
         g.fill(left, y, left + 13, y + 2, HudColors.argb(0, alpha * 0.85F));
         g.fill(left, y, left + 13, y + 1, HudColors.argb(16777215, alpha * 0.9F));
      }

   }

   private static void previewWings(GuiGraphics g, int centerX, int y, float alpha) {
      for(int i = 0; i < FEATHER_LENGTHS.length; ++i) {
         for(int side = -1; side <= 1; side += 2) {
            DurabilityHud.Gauge.drawFeather(g, centerX + side * (4 + i / 2), y + i / 2, side, wingAngle(i, 1.0F, 0.0F), FEATHER_LENGTHS[i], 1.0F, 1.0F, alpha, 1.0F);
         }
      }

   }

   public static void render(Gui gui, GuiGraphics g, float partialTick, int sw, int sh) {
      Minecraft mc = Minecraft.getInstance();
      float dt = CLOCK.tick();
      Player player = mc.player;
      armorTop = 2147483647;
      if (!mc.options.hideGui && player != null && !player.isSpectator()) {
         if ((Boolean)WidgetConfig.ARMOR_DURABILITY.get() && HudElement.ARMOR.met()) {
            renderArmor(g, player, sw, sh, dt, mc.gameMode != null && mc.gameMode.hasExperience());
         }

         if ((Boolean)WidgetConfig.ELYTRA_DURABILITY.get() && HudElement.ELYTRA.met()) {
            renderWings(g, player, sw, sh, dt);
         }

      } else {
         Gauge[] var8 = PIECES;
         int var9 = var8.length;

         for(int var10 = 0; var10 < var9; ++var10) {
            Gauge piece = var8[var10];
            piece.hide();
         }

         WINGS.hide();
      }
   }

   private static void renderArmor(GuiGraphics g, Player player, int sw, int sh, float dt, boolean experience) {
      int[] origin = armorOrigin(sw, sh, experience);
      int[] shift = ARMOR_PIN.shift(Minecraft.getInstance().font, sw, sh);
      int left = origin[0] + shift[0];
      int top = origin[1] + shift[1];
      boolean any = false;

      for(int i = 0; i < ARMOR.length; ++i) {
         ItemStack stack = player.getItemBySlot(ARMOR[i]);
         boolean wears = wears(stack);
         any |= wears;
         PIECES[i].follow(stack.getItem(), wears, wears ? remaining(stack) : 0.0F, wears && stack.hasFoil(), dt);
         PIECES[i].drawBar(g, left, top + i * 3, i);
      }

      if (any && !ARMOR_PIN.moved()) {
         armorTop = top;
      }

   }

   private static void dot(GuiGraphics g, int x, int y, int argb) {
      g.fill(x, y, x + 1, y + 1, argb);
   }

   public static int armorTop() {
      return armorTop;
   }

   private static void renderWings(GuiGraphics g, Player player, int sw, int sh, float dt) {
      ItemStack stack = player.getItemBySlot(EquipmentSlot.CHEST);
      boolean flying = player.isFallFlying() && wears(stack);
      WINGS.follow(stack.getItem(), flying, flying ? flightLeft(stack) : 0.0F, false, dt);
      int[] shift = WINGS_PIN.shift(Minecraft.getInstance().font, sw, sh);
      WINGS.drawWings(g, crosshairX(sw) + shift[0], crosshairY(sh) + 9 + shift[1]);
   }

   private static boolean wears(ItemStack stack) {
      return !stack.isEmpty() && stack.isDamageableItem() && stack.getMaxDamage() > 0;
   }

   private static float remaining(ItemStack stack) {
      return 1.0F - (float)stack.getDamageValue() / (float)stack.getMaxDamage();
   }

   private static float flightLeft(ItemStack stack) {
      int usable = stack.getMaxDamage() - 1;
      return usable <= 0 ? 0.0F : (float)(usable - stack.getDamageValue()) / (float)usable;
   }

   static {
      ARMOR = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
      FEATHER_LENGTHS = new int[]{17, 15, 13, 10, 7};
      FEATHER_ANGLES = new float[]{-20.0F, -5.0F, 10.0F, 26.0F, 43.0F};
      ARMOR_HEIGHT = ARMOR.length * 2 + (ARMOR.length - 1) * 1;
      WING_BOUNDS = wingBounds();
      ARMOR_PIN = new PinnedElement("armor", WidgetConfig.ARMOR_DURABILITY, WidgetConfig.ARMOR_X, WidgetConfig.ARMOR_Y) {
         protected float[] home(Font font, int screenW, int screenH) {
            int[] origin = DurabilityHud.armorOrigin(screenW, screenH, DurabilityHud.experience());
            return new float[]{(float)(origin[0] - 1), (float)(origin[1] - 1), 15.0F, (float)(DurabilityHud.ARMOR_HEIGHT + 2)};
         }

         public void preview(GuiGraphics g, Font font, int screenW, int screenH, float alpha) {
            float[] b = this.box(font, screenW, screenH);
            DurabilityHud.previewArmor(g, Math.round(b[0]) + 1, Math.round(b[1]) + 1, alpha);
         }
      };
      WINGS_PIN = new PinnedElement("elytra", WidgetConfig.ELYTRA_DURABILITY, WidgetConfig.ELYTRA_X, WidgetConfig.ELYTRA_Y) {
         protected float[] home(Font font, int screenW, int screenH) {
            int centerX = DurabilityHud.crosshairX(screenW);
            int y = DurabilityHud.crosshairY(screenH) + 9;
            return new float[]{(float)(centerX + DurabilityHud.WING_BOUNDS[0]), (float)(y + DurabilityHud.WING_BOUNDS[1]), (float)(DurabilityHud.WING_BOUNDS[2] - DurabilityHud.WING_BOUNDS[0] + 1), (float)(DurabilityHud.WING_BOUNDS[3] - DurabilityHud.WING_BOUNDS[1] + 1)};
         }

         public void preview(GuiGraphics g, Font font, int screenW, int screenH, float alpha) {
            float[] b = this.box(font, screenW, screenH);
            DurabilityHud.previewWings(g, Math.round(b[0]) - DurabilityHud.WING_BOUNDS[0], Math.round(b[1]) - DurabilityHud.WING_BOUNDS[1], alpha);
         }
      };
      PIECES = new Gauge[]{new Gauge(), new Gauge(), new Gauge(), new Gauge()};
      WINGS = new Gauge();
      CLOCK = new Motion.Clock();
      armorTop = 2147483647;
   }

   private static final class Gauge {
      private final Motion.Fade fade = new Motion.Fade(180.0F, 260.0F);
      private HealthTrail trail = new HealthTrail();
      private Item item;
      private boolean enchanted;
      private boolean wasShown;
      private float lastLevel = -1.0F;
      private long shownAt;
      private long hitAt;

      void follow(Item current, boolean shown, float level, boolean foil, float dt) {
         long now = System.currentTimeMillis();
         if (shown) {
            if (current != this.item || !this.wasShown) {
               this.trail = new HealthTrail();
               this.item = current;
               this.lastLevel = -1.0F;
               this.shownAt = now;
            }

            if (this.lastLevel >= 0.0F && level < this.lastLevel - 1.0E-4F) {
               this.hitAt = now;
            }

            this.lastLevel = level;
            this.enchanted = foil;
            this.trail.update(level, dt);
         }

         this.wasShown = shown;
         this.fade.set(shown);
      }

      void hide() {
         this.fade.snap(false);
         this.item = null;
         this.wasShown = false;
      }

      float alpha() {
         return this.fade.visible() ? this.fade.eased() : 0.0F;
      }

      float white() {
         return this.trail.white();
      }

      float red() {
         return this.trail.red();
      }

      float rise(int index, long now) {
         return Mth.clamp(Motion.out(Motion.progress(this.shownAt + (long)index * 70L, 260.0F)), 0.0F, 1.0F);
      }

      float hit(long now) {
         return this.hitAt == 0L ? 0.0F : 1.0F - Motion.progress(this.hitAt, 420.0F);
      }

      void drawBar(GuiGraphics g, int left, int top, int index) {
         float a = this.alpha();
         if (!(a <= 0.01F)) {
            long now = System.currentTimeMillis();
            float hit = this.hit(now);
            int y = top - (hit > 0.65F ? 1 : 0);
            int right = left + 13;
            float white = this.trail.white();
            int redLength;
            if (white < 0.15F) {
               float breath = 0.5F + 0.5F * Mth.sin((float)now / 180.0F);
               redLength = HudColors.argb(14174015, a * 0.6F * breath);
               g.fill(left - 1, y - 1, right + 1, y, redLength);
               g.fill(left - 1, y + 2, right + 1, y + 2 + 1, redLength);
               g.fill(left - 1, y, left, y + 2, redLength);
               g.fill(right, y, right + 1, y + 2, redLength);
            }

            g.fill(left, y, right, y + 2, HudColors.argb(0, a * 0.85F));
            int span = Math.round(13.0F * this.rise(index, now));
            redLength = Math.round(this.trail.red() * (float)span);
            int whiteLength = Math.round(white * (float)span);
            int lineBottom = y + 1;
            if (redLength > whiteLength) {
               g.fill(left + whiteLength, y, left + redLength, lineBottom, HudColors.argb(14174015, a * 0.95F));
            }

            if (whiteLength > 0) {
               int capX = left + whiteLength - 1;
               g.fill(left, y, capX, lineBottom, HudColors.argb(16777215, a * 0.9F));
               g.fill(capX, y, capX + 1, lineBottom, HudColors.argb(16777215, a * (0.85F + 0.15F * Mth.sin((float)now / 260.0F + (float)index))));
               if (this.enchanted) {
                  this.glint(g, left, y, lineBottom, whiteLength, now, index, a);
               }

               if (hit > 0.0F) {
                  g.fill(left, y, left + whiteLength, lineBottom, HudColors.argb(14174015, a * 0.8F * hit));
               }
            }

         }
      }

      private void glint(GuiGraphics g, int left, int y, int bottom, int filled, long now, int index, float a) {
         float phase = (float)((now + (long)index * 350L) % 2600L);
         if (!(phase > 900.0F)) {
            int bandX = left - 2 + Math.round(Motion.inOut(phase / 900.0F) * (float)(filled + 2));

            for(int column = 0; column < 3; ++column) {
               int x = bandX + column;
               if (x >= left && x < left + filled) {
                  g.fill(x, y, x + 1, bottom, HudColors.argb(13144319, a * (column == 1 ? 0.95F : 0.5F)));
               }
            }

         }
      }

      void drawWings(GuiGraphics g, int centerX, int y) {
         float a = this.alpha();
         if (!(a <= 0.01F)) {
            float unfold = Motion.pop(this.fade.value());
            float flap = Mth.sin((float)(System.currentTimeMillis() % 1700L) / 1700.0F * 6.2831855F) * 5.0F;
            float white = this.trail.white();
            float red = this.trail.red();
            float glow = white < 0.1F ? 0.55F + 0.45F * Mth.sin((float)System.currentTimeMillis() / 90.0F) : 1.0F;
            int feathers = DurabilityHud.FEATHER_LENGTHS.length;
            float share = 1.0F / (float)feathers;

            for(int i = 0; i < feathers; ++i) {
               float from = (float)(feathers - 1 - i) * share;
               float whitePart = Mth.clamp((white - from) / share, 0.0F, 1.0F);
               float redPart = Mth.clamp((red - from) / share, 0.0F, 1.0F);
               float angle = DurabilityHud.wingAngle(i, unfold, flap);

               for(int side = -1; side <= 1; side += 2) {
                  drawFeather(g, centerX + side * (4 + i / 2), y + i / 2, side, angle, DurabilityHud.FEATHER_LENGTHS[i], whitePart, redPart, a, glow);
               }
            }

         }
      }

      private static void drawFeather(GuiGraphics g, int rootX, int rootY, int side, float degrees, int length, float whitePart, float redPart, float a, float glow) {
         float radians = degrees * 0.017453292F;
         float reach = Math.abs(Mth.cos(radians));
         float drop = Mth.sin(radians);
         int whiteLength = Math.round((float)length * whitePart);
         int redLength = Math.round((float)length * redPart);

         for(int step = 0; step < length; ++step) {
            int px = rootX + side * Math.round(reach * (float)step);
            int py = rootY + Math.round(drop * (float)step);
            int colour;
            if (step < whiteLength) {
               colour = HudColors.argb(16777215, a * glow * (1.0F - 0.35F * (float)step / (float)length));
            } else if (step < redLength) {
               colour = HudColors.argb(14174015, a * 0.95F);
            } else {
               colour = HudColors.argb(16777215, a * 0.12F);
            }

            DurabilityHud.dot(g, px, py + 1, HudColors.argb(0, a * 0.35F));
            DurabilityHud.dot(g, px, py, colour);
         }

      }
   }
}
