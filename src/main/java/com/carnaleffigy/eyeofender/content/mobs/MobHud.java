package com.carnaleffigy.eyeofender.content.mobs;

import com.carnaleffigy.eyeofender.content.glass.Spatial;
import com.carnaleffigy.eyeofender.content.label.Action;
import com.carnaleffigy.eyeofender.content.label.ActionIcons;
import com.carnaleffigy.eyeofender.content.label.EntityTargets;
import com.carnaleffigy.eyeofender.content.label.EyeHud;
import com.carnaleffigy.eyeofender.content.label.Focus;
import com.carnaleffigy.eyeofender.content.label.ModNames;
import com.carnaleffigy.eyeofender.content.label.PixelIcons;
import com.carnaleffigy.eyeofender.content.label.Verb;
import com.carnaleffigy.eyeofender.content.requirements.HudElement;
import com.carnaleffigy.eyeofender.content.widgets.HudWidget;
import com.carnaleffigy.eyeofender.content.widgets.WidgetRenderer;
import com.carnaleffigy.eyeofender.foundation.anim.Motion;
import com.carnaleffigy.eyeofender.foundation.render.HudColors;
import com.carnaleffigy.eyeofender.foundation.render.Projection;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.npc.Npc;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.common.IShearable;
import net.minecraft.core.registries.BuiltInRegistries;

public final class MobHud {
   private static final double RANGE = 32.0;
   private static final int ROW_H = 11;
   private static final float PANE_SCALE = 0.68F;
   private static final float PANE_SCALE_SMALL = 0.6F;
   private static final float SMALL_MOB_WIDTH = 28.0F;
   private static final float PANE_GAP = 5.0F;
   private static final int BADGE_STEP = 11;
   private static final float JOB_SCALE = 0.75F;
   private static final int ATTACK_QUIET_TICKS = 60;
   private static Entity target;
   private static Info info;
   private static boolean live;
   private static float alpha;
   private static float pop;
   private static float cx;
   private static float cy;
   private static float boxW;
   private static float boxH;
   private static boolean placed;
   private static long lastNanos;
   private static final float[] P = new float[2];
   private static Method drawRow;
   private static boolean rowBroken;
   private static UUID attacked;
   private static int sinceAttack = 60;
   private static final Map<Action, ActionIcons.Kind> ICONS = new HashMap();
   private static final Focus FOCUS = new Focus();

   private MobHud() {
   }

   public static void tick(Minecraft var0) {
      live = false;
      if ((Boolean)WidgetConfig.MOBS.get() && HudElement.MOB_ACTIONS.met() && var0.player != null && var0.level != null && var0.screen == null && !var0.options.hideGui) {
         try {
            LivingEntity var1 = aimed(var0);
            boolean settled = FOCUS.settledOn(var1);
            if (var1 == null) {
               return;
            }

            if (var1 != target) {
               if (!settled || target != null && alpha > 0.05F) {
                  return;
               }

               target = var1;
               pop = 0.0F;
               placed = false;
            }

            if (var0.options.keyAttack.isDown()) {
               attacked = var1.getUUID();
               sinceAttack = 0;
            } else if (sinceAttack < 60) {
               ++sinceAttack;
            }

            if (sinceAttack < 60 && var1.getUUID().equals(attacked)) {
               return;
            }

            info = describe(var0, var1);
            live = true;
         } catch (Throwable var3) {
         }
      }

   }

   private static LivingEntity aimed(Minecraft var0) {
      LocalPlayer var1 = var0.player;
      Vec3 var2 = var1.position();
      double var3 = var2.x;
      double var5 = var2.y + (double)var1.getEyeHeight();
      double var7 = var2.z;
      double var9 = Math.toRadians((double)var1.getViewYRot(1.0F));
      double var11 = Math.toRadians((double)var1.getXRot());
      double var13 = -Math.sin(var9) * Math.cos(var11);
      double var15 = -Math.sin(var11);
      double var17 = Math.cos(var9) * Math.cos(var11);
      double var19 = 32.0;
      Vec3 var21 = new Vec3(var3, var5, var7);
      Vec3 var22 = new Vec3(var3 + var13 * 32.0, var5 + var15 * 32.0, var7 + var17 * 32.0);
      BlockHitResult var23 = var0.level.clip(new ClipContext(var21, var22, Block.COLLIDER, Fluid.NONE, var1));
      if (var23 != null && var23.getType() != Type.MISS) {
         var19 = var23.getLocation().distanceTo(var21);
      }

      LivingEntity var24 = null;
      double var25 = var19;
      Iterator var27 = var0.level.entitiesForRendering().iterator();

      while(var27.hasNext()) {
         Entity var28 = (Entity)var27.next();
         if (var28 instanceof LivingEntity var29) {
            if (var28 != var1 && !(var28 instanceof ArmorStand) && var28.isAlive()) {
               AABB var30 = box(var28);
               double var31 = EntityTargets.rayBox(var3, var5, var7, var13, var15, var17, var30.minX - 0.1, var30.minY - 0.1, var30.minZ - 0.1, var30.maxX + 0.1, var30.maxY + 0.1, var30.maxZ + 0.1);
               if (var31 >= 0.0 && var31 < var25) {
                  var25 = var31;
                  var24 = var29;
               }
            }
         }
      }

      return var24;
   }

   private static AABB box(Entity var0) {
      try {
         return var0.getBoundingBox();
      } catch (LinkageError var3) {
         Vec3 var2 = var0.position();
         return new AABB(var2.x - 0.4, var2.y, var2.z - 0.4, var2.x + 0.4, var2.y + 1.8, var2.z + 0.4);
      }
   }

   private static Action iconed(Action var0, ActionIcons.Kind var1) {
      ICONS.put(var0, var1);
      return var0;
   }

   private static Info describe(Minecraft var0, LivingEntity var1) {
      ICONS.clear();
      ArrayList var2 = new ArrayList(3);
      ArrayList var3 = new ArrayList(3);
      ResourceLocation var4 = BuiltInRegistries.ENTITY_TYPE.getKey(var1.getType());
      String var5 = var4 == null ? "" : var4.toString();
      MutableComponent var6 = Component.literal(ModNames.of(var4 == null ? "minecraft" : var4.getNamespace())).withStyle(ChatFormatting.ITALIC);
      ItemStack var7 = var0.player.getMainHandItem();
      String var8 = var7.isEmpty() ? "" : var7.getItem().toString();
      UUID var16 = var0.player.getUUID();
      if (var1 instanceof TamableAnimal var19) {
         if (var19.isTame()) {
            if (var16.equals(var19.getOwnerUUID())) {
               var3.add(Action.use(Verb.USE, var19.isInSittingPose() ? "stand" : "sit"));
            }
         } else if (!var7.isEmpty()) {
            var3.add(iconed(Action.use(Verb.USE, "tame"), ActionIcons.Kind.TAME));
         }
      } else if (var1 instanceof AbstractHorse var12) {
         if (!var1.isBaby()) {
            var3.add(var12.isTamed() ? Action.use(Verb.USE, "mount") : iconed(Action.use(Verb.USE, "tame_ride"), ActionIcons.Kind.TAME));
            if (var12.isTamed()) {
               var3.add(Action.sneakUse(Verb.CHEST, "open_inventory"));
            }
         }
      }

      
      boolean var18;
      if (var1 instanceof Villager var20) {
         ResourceLocation var14 = BuiltInRegistries.VILLAGER_PROFESSION.getKey(var20.getVillagerData().getProfession());
         String var15 = var14 == null ? "none" : var14.toString();
         var18 = !var15.endsWith(":none") && !var15.endsWith(":nitwit") && !var1.isBaby();
      } else {
         var18 = var1 instanceof Merchant || var1 instanceof Npc || var5.contains("trader") || var5.contains("merchant") || var5.contains("vendor");
      }

      if (var18) {
         var3.add(0, iconed(Action.use(Verb.USE, "trade"), ActionIcons.Kind.TRADE));
      }

      if (var1 instanceof IShearable var21) {
         if (var8.endsWith("shears") && var21.isShearable(var0.player, var7, var0.level, var1.blockPosition())) {
            var3.add(0, Action.use(Verb.SHEARS, "shear"));
         }
      }

      return new Info(speciesName(var1, var4), var6, var2, var3, null);
   }

   private static Component speciesName(LivingEntity var0, ResourceLocation var1) {
      if (var0 instanceof Player) {
         return var0.getName();
      } else if (var1 != null) {
         String var10000 = var1.getNamespace();
         String var2 = "entity." + var10000 + "." + var1.toString().substring(var1.toString().indexOf(58) + 1).replace('/', '.');
         MutableComponent var3 = Component.translatable(var2);
         return !var3.getString().equals(var2) ? var3 : Component.literal(ModNames.prettify(var1.toString().substring(var1.toString().indexOf(58) + 1)));
      } else {
         return var0.getName();
      }
   }

   public static void render(GuiGraphics var0, float var1, int var2, int var3) {
      long var4 = System.nanoTime();
      float var6 = lastNanos == 0L ? 0.0F : Math.min(0.1F, (float)(var4 - lastNanos) / 1.0E9F);
      lastNanos = var4;
      Minecraft var7 = Minecraft.getInstance();
      if (target != null && info != null && var7.level != null && !var7.options.hideGui) {
         float var8 = ((Double)EoeConfig.ANIMATION_SPEED.get()).floatValue();
         alpha = HudWidget.approach(alpha, live && target.isAlive() ? 1.0F : 0.0F, var6 * 7.0F * var8);
         pop = Math.min(1.0F, pop + var6 * 4.5F * var8);
         if (alpha <= 0.01F) {
            target = null;
            info = null;
         } else {
            try {
               draw(var0, var7.font, target, var1, var2, var3, var6 * var8);
            } catch (Throwable var10) {
               target = null;
            }
         }
      }

   }

   private static void draw(GuiGraphics var0, Font var1, Entity var2, float var3, int var4, int var5, float var6) {
      AABB var7 = box(var2);
      double var8 = var2.xOld + (var2.getX() - var2.xOld) * (double)var3 - var2.getX();
      double var10 = var2.yOld + (var2.getY() - var2.yOld) * (double)var3 - var2.getY();
      double var12 = var2.zOld + (var2.getZ() - var2.zOld) * (double)var3 - var2.getZ();
      float var14 = 3.4028235E38F;
      float var15 = 3.4028235E38F;
      float var16 = -3.4028235E38F;
      float var17 = -3.4028235E38F;
      int var18 = 0;

      for(int var19 = 0; var19 < 8; ++var19) {
         double var20 = ((var19 & 1) == 0 ? var7.minX : var7.maxX) + var8;
         double var22 = ((var19 & 2) == 0 ? var7.minY : var7.maxY) + var10;
         double var24 = ((var19 & 4) == 0 ? var7.minZ : var7.maxZ) + var12;
         if (Projection.project(var20, var22, var24, (float)var4, (float)var5, P)) {
            var14 = Math.min(var14, P[0]);
            var16 = Math.max(var16, P[0]);
            var15 = Math.min(var15, P[1]);
            var17 = Math.max(var17, P[1]);
            ++var18;
         }
      }

      if (var18 < 2 || var14 > var4 || var16 < 0 || var15 > var5 || var17 < 0) {
         var14 = var4 / 2f - 8;
         var16 = var4 / 2f + 8;
         var15 = var5 / 2f - 8;
         var17 = var5 / 2f + 8;
      }
      {
         float width = var16 - var14;
         float height = var17 - var15;
         float centreX = (var14 + var16) / 2.0F;
         float centreY = (var15 + var17) / 2.0F;
         float arrive;
         if (!placed) {
            boxW = width;
            boxH = height;
            cx = centreX;
            cy = centreY;
            placed = true;
         } else {
            arrive = 1.0F - (float)Math.exp((double)(-var6 * 18.0F));
            boxW += (width - boxW) * arrive;
            boxH += (height - boxH) * arrive;
            cx += (centreX - cx) * arrive;
            cy += (centreY - cy) * arrive;
         }

         arrive = Motion.pop(pop);
         float shown = Motion.inOut(alpha) * (0.15F + 0.85F * Motion.out(pop));
         float hudScale = ((Double)EoeConfig.HUD_SCALE.get()).floatValue();
         actionPane(var0, var1, var4, var5, shown, arrive, hudScale);
      }

   }

   private static void open(GuiGraphics var0, float var1, float var2, float var3, float var4, int var5, int var6, float var7) {
      Spatial.begin(var0, var1 - 4.0F * var7, var2 - 3.0F * var7, var3 + 8.0F * var7, var4 + 6.0F * var7, var5, var6);
      var0.pose().pushPose();
      var0.pose().translate(var1, var2, 0.0F);
      var0.pose().scale(var7, var7, 1.0F);
   }

   private static void close(GuiGraphics var0) {
      var0.pose().popPose();
      Spatial.end(var0);
   }

   private static void backdrop(GuiGraphics var0, int var1, int var2, int var3, int var4, float var5) {
      double var6 = (Double)EoeConfig.BACKGROUND_OPACITY.get();
      if (!(var6 <= 0.001)) {
         Spatial.shadow(var0, var1, var2, var3, var4, (float)var6 * var5);
         var0.pose().pushPose();
         Spatial.depth(var0, -1.0F);
         var0.fill(var1, var2, var3, var4, HudColors.argb(0, (float)var6 * var5));
         var0.pose().popPose();
      }

   }

   private static void actionPane(GuiGraphics g, Font font, int screenW, int screenH, float alpha, float arrive, float hudScale) {
      if (!info.actions().isEmpty()) {
         long now = System.currentTimeMillis();
         int width = 0;

         Action action;
         for(Iterator var10 = info.actions().iterator(); var10.hasNext(); width = Math.max(width, rowWidth(font, action))) {
            action = (Action)var10.next();
         }

         int height = info.actions().size() * 11 - 2;
         float scale = hudScale * (boxW < 28.0F ? 0.6F : 0.68F);
         scale = Math.min(scale, Math.min((screenW - 8f) / (width + 8f), (screenH - 8f) / (height + 6f)));
         float paneW = (float)width * scale;
         float paneH = (float)height * scale;
         boolean beside = boxW < paneW * 1.4F || boxH < paneH * 2.2F;
         float x;
         float y;
         if (beside) {
            x = cx + boxW / 2.0F + 5.0F;
            if (x + paneW > (float)screenW - 4.0F) {
               x = cx - boxW / 2.0F - 5.0F - paneW;
            }

            y = cy - paneH / 2.0F;
         } else {
            x = cx - paneW / 2.0F;
            y = cy - paneH / 2.0F;
         }

         x = WidgetRenderer.clamp(x, 4.0F, (float)screenW - paneW - 4.0F);
         y = WidgetRenderer.clamp(y + (1.0F - arrive) * 3.0F, 4.0F, (float)screenH - paneH - 4.0F);
         open(g, x, y, paneW, paneH, screenW, screenH, scale);
         backdrop(g, -2, -1, width + 2, height + 1, alpha);
         int rowY = 0;

         for(Iterator var18 = info.actions().iterator(); var18.hasNext(); rowY += 11) {
            Action currentAction = (Action)var18.next();
            row(g, font, currentAction, 0, rowY, now, alpha);
         }

         close(g);
      }

   }

   private static KeyMapping binding(Action var0) {
      Minecraft var1 = Minecraft.getInstance();
      KeyMapping var10000;
      switch (var0.input()) {
         case USE:
            var10000 = var1.options.keyUse;
            break;
         case ATTACK:
            var10000 = var1.options.keyAttack;
            break;
         default:
            var10000 = var1.options.keyShift;
      }

      return var10000;
   }

   private static int keyWidth(Font var0, KeyMapping var1) {
      if (var1.getKey().getType() == com.mojang.blaze3d.platform.InputConstants.Type.MOUSE) {
         return 7;
      } else {
         String var2 = var1.getTranslatedKeyMessage().getString();
         return PixelIcons.keycapWidth(var0, var2.length() > 6 ? var2.substring(0, 6) : var2);
      }
   }

   private static int rowWidth(Font var0, Action var1) {
      int var2 = 0;
      if (var1.sneak()) {
         var2 += keyWidth(var0, Minecraft.getInstance().options.keyShift) + 2;
      }

      if (var1.input() != Action.Input.NONE) {
         var2 += keyWidth(var0, binding(var1));
      }

      return (var2 > 0 ? var2 + 3 : 0) + 10 + 2 + var0.width(var1.label());
   }

   private static void row(GuiGraphics var0, Font var1, Action var2, int var3, int var4, long var5, float var7) {
      ActionIcons.override((ActionIcons.Kind)ICONS.get(var2));

      try {
         rowInner(var0, var1, var2, var3, var4, var5, var7);
      } finally {
         ActionIcons.override((ActionIcons.Kind)null);
      }

   }

   private static void rowInner(GuiGraphics var0, Font var1, Action var2, int var3, int var4, long var5, float var7) {
      if (!rowBroken) {
         try {
            if (drawRow == null) {
               drawRow = EyeHud.class.getDeclaredMethod("drawRow", GuiGraphics.class, Font.class, Action.class, Integer.TYPE, Integer.TYPE, Long.TYPE, Float.TYPE, Float.TYPE);
               drawRow.setAccessible(true);
            }

            drawRow.invoke((Object)null, var0, var1, var2, var3, var4, var5, var7, 0.0F);
            return;
         } catch (Throwable var9) {
            rowBroken = true;
         }
      }

      PixelIcons.verb(var0, var2.verb(), var3, var4, false, var5, 16777215, var7);
      var0.drawString(var1, var2.label(), var3 + 12, var4 + 1, HudColors.text(15263976, var7), true);
   }

   private static record Info(Component name, Component mod, List<String[]> badges, List<Action> actions, Component job) {
      private Info(Component name, Component mod, List<String[]> badges, List<Action> actions, Component job) {
         this.name = name;
         this.mod = mod;
         this.badges = badges;
         this.actions = actions;
         this.job = job;
      }

      public Component name() {
         return this.name;
      }

      public Component mod() {
         return this.mod;
      }

      public List<String[]> badges() {
         return this.badges;
      }

      public List<Action> actions() {
         return this.actions;
      }

      public Component job() {
         return this.job;
      }
   }
}
