package com.carnaleffigy.eyeofender.content.label;

import com.carnaleffigy.eyeofender.content.widgets.HudWidget;
import com.carnaleffigy.eyeofender.foundation.render.HudColors;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;

public final class ContainerPreview {
   private static final int PLAYER_SLOTS = 36;
   private static final int MAX_ICONS = 8;
   private static final int FADE = 3;
   private static final float ICON = 12.0F;
   private static final int CELL = 13;
   private static final int ROW_H = 15;
   private static final Map<Object, Entry> CACHE = new HashMap();
   private static Object lookingAt;
   private static Object openPos;
   private static int ticks;
   private static int lastUseTick = -1000;
   private static boolean broken;

   private ContainerPreview() {
   }

   private static boolean enabled() {
      return !broken && (Boolean)WidgetConfig.CONTAINER_PREVIEW.get();
   }

   public static void tick(Minecraft var0) {
      if (var0.level != null && var0.player != null) {
         if (enabled()) {
            try {
               ++ticks;
               if (var0.options.keyUse.isDown()) {
                  lastUseTick = ticks;
               }

               if (var0.screen == null) {
                  openPos = null;
                  HitResult var10 = var0.hitResult;
                  if (var10 instanceof BlockHitResult) {
                     BlockHitResult var6 = (BlockHitResult)var10;
                     if (var0.hitResult.getType() == Type.BLOCK) {
                        lookingAt = var6.getBlockPos().immutable();
                        return;
                     }
                  }

                  Entity entity = EntityTargets.containerUnderCrosshair(var0);
                  lookingAt = entity != null ? entity.getUUID() : null;
                  return;
               }

               if (!(var0.screen instanceof AbstractContainerScreen) || var0.screen instanceof InventoryScreen || var0.screen instanceof CreativeModeInventoryScreen) {
                  return;
               }

               if (openPos == null) {
                  openPos = ticks - lastUseTick <= 10 ? lookingAt : null;
                  lookingAt = null;
               }

               if (openPos == null) {
                  return;
               }

               Object var2 = openPos;
               if (var2 instanceof BlockPos) {
                  BlockPos var1 = (BlockPos)var2;
                  BlockEntity var7 = var0.level.getBlockEntity(var1);
                  if (var7 == null || var7 instanceof EnchantingTableBlockEntity || var7 instanceof BeaconBlockEntity) {
                     return;
                  }
               }

               AbstractContainerMenu var5 = var0.player.containerMenu;
               if (var5 == null) {
                  return;
               }

               NonNullList var8 = var5.getItems();
               int var3 = var8.size() - 36;
               if (var3 <= 0) {
                  return;
               }

               CACHE.put(openPos, summarize(var8.subList(0, var3), var3));
            } catch (LinkageError var4) {
               broken = true;
            }
         }
      } else {
         CACHE.clear();
         openPos = null;
         lookingAt = null;
      }

   }

   private static Entry summarize(List<ItemStack> var0, int var1) {
      LinkedHashMap<Item, ItemStack> var2 = new LinkedHashMap();
      HashMap<Item, Integer> var3 = new HashMap();
      Iterator var4 = var0.iterator();

      while(var4.hasNext()) {
         ItemStack var5 = (ItemStack)var4.next();
         if (var5 != null && !var5.isEmpty()) {
            var2.putIfAbsent(var5.getItem(), var5.copy());
            var3.merge(var5.getItem(), var5.getCount(), Integer::sum);
         }
      }

      ArrayList<Item> var10 = new ArrayList(var2.keySet());
      var10.sort((var1x, var2x) -> {
         return Integer.compare((Integer)var3.get(var2x), (Integer)var3.get(var1x));
      });
      ArrayList<ItemStack> var11 = new ArrayList();
      int[] var6 = new int[var10.size()];

      for(int var7 = 0; var7 < var10.size(); ++var7) {
         var11.add((ItemStack)var2.get(var10.get(var7)));
         var6[var7] = (Integer)var3.get(var10.get(var7));
      }

      ArrayList var12 = new ArrayList(var0.size());
      Iterator var8 = var0.iterator();

      while(var8.hasNext()) {
         ItemStack var9 = (ItemStack)var8.next();
         var12.add(var9 == null ? null : var9.copy());
      }

      return new Entry(var11, var6, var10.size(), var1, var12);
   }

   private static Entry entryFor(TargetInfo var0) {
      if (var0 != null && enabled()) {
         Object var3 = var0.key;
         if (var3 instanceof UUID) {
            UUID var13 = (UUID)var3;
            return (Entry)CACHE.get(var13);
         } else {
            var3 = var0.key;
            if (var3 instanceof BlockPos) {
               BlockPos var1 = (BlockPos)var3;
               Minecraft var15 = Minecraft.getInstance();
               if (var15.level == null) {
                  return null;
               } else {
                  try {
                     BlockEntity targetBlock = var15.level.getBlockEntity(var1);
                     if (targetBlock == null) {
                        CACHE.remove(var1);
                        return null;
                     }

                     if (Extras.ownLayout(targetBlock)) {
                        return null;
                     }
                  } catch (LinkageError var13) {
                     broken = true;
                     return null;
                  }

                  Entry var16 = (Entry)CACHE.get(var1);
                  if (var16 == null) {
                     int var4 = var1.getX();
                     int var5 = var1.getY();
                     int var6 = var1.getZ();
                     BlockPos[] var8 = new BlockPos[]{new BlockPos(var4, var5, var6 - 1), new BlockPos(var4, var5, var6 + 1), new BlockPos(var4 + 1, var5, var6), new BlockPos(var4 - 1, var5, var6)};
                     int var9 = var8.length;

                     for(int neighborIndex = 0; neighborIndex < var9; ++neighborIndex) {
                        BlockPos var10 = var8[neighborIndex];
                        Entry var11 = (Entry)CACHE.get(var10);
                        if (var11 != null && var11.size() >= 54) {
                           return var11;
                        }
                     }
                  }

                  return var16;
               }
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   public static void remember(Object var0, List<ItemStack> var1) {
      CACHE.put(var0, summarize(var1, var1.size()));
   }

   static List<ItemStack> rawSlots(Object var0) {
      Entry var1 = enabled() ? (Entry)CACHE.get(var0) : null;
      return var1 == null ? null : var1.raw();
   }

   public static int height(int var0, TargetInfo var1) {
      Entry var2 = entryFor(var1);
      int var3 = var2 == null ? 0 : 4 + rowH(var2);
      return var0 + var3 + FluidPreview.height(FluidPreview.rows(var1)) + Extras.height(Extras.lines(var1));
   }

   public static int width(int var0, Font var1, TargetInfo var2) {
      var0 = Math.max(var0, Extras.width(Extras.lines(var2), var1));
      List var3 = FluidPreview.rows(var2);
      if (!var3.isEmpty()) {
         var0 = Math.max(var0, FluidPreview.width(FluidPreview.rows(var2), var1));
      }

      Entry var4 = entryFor(var2);
      if (var4 == null) {
         return var0;
      } else {
         int var5 = var4.kinds() == 0 ? HudWidget.smallWidth(var1, empty()) : rowWidth(var4, var1);
         return Math.max(var0, 5 + var5);
      }
   }

   private static int rowH(Entry var0) {
      return var0.kinds() == 0 ? 8 : 15;
   }

   private static Component empty() {
      return Component.translatable("eyeofender.container.empty").withStyle(ChatFormatting.ITALIC);
   }

   private static int shown(Entry var0) {
      return Math.min(8, var0.kinds());
   }

   private static int rowWidth(Entry var0, Font var1) {
      int var2 = shown(var0) * 13;
      int var3 = var0.kinds() - shown(var0);
      if (var3 > 0) {
         var2 += 2 + HudWidget.smallWidth(var1, Component.literal("+" + var3));
      }

      return var2;
   }

   public static void draw(GuiGraphics var0, Font var1, int var2, int var3, float var4, TargetInfo var5) {
      if (!(var4 < 0.05F)) {
         List var6 = Extras.lines(var5);
         int var7 = Extras.height(var6);
         if (var7 > 0) {
            Extras.draw(var0, var1, var2, var3 - var7, var4, var6);
            var3 -= var7;
         }

         List var8 = FluidPreview.rows(var5);
         int var9 = FluidPreview.height(var8);
         if (var9 > 0) {
            FluidPreview.draw(var0, var1, var2, var3 - var9, var4, var8);
            var3 -= var9;
         }

         Entry var10 = entryFor(var5);
         if (var10 != null) {
            int var11 = 5;
            int var12 = var3 - rowH(var10) - 1;
            HudWidget.divider(var0, var11, var12 - 3, Math.min(var2 - var11, 36), var4);
            if (var10.kinds() == 0) {
               HudWidget.small(var0, var1, empty(), var11, var12 + 1, EoeConfig.modNameRgb(), var4);
            } else {
               int var13 = shown(var10);
               boolean var14 = var10.kinds() > var13;

               for(int var15 = 0; var15 < var13; ++var15) {
                  int var16 = var13 - 1 - var15;
                  float var17 = var14 && var16 < 3 ? ((float)var16 + 1.0F) / 4.0F : 1.0F;
                  float var18 = (0.25F + 0.75F * var17) * var4;
                  float var19 = 0.75F * (0.7F + 0.3F * var17);
                  float var20 = (float)(var11 + var15 * 13) + 6.5F;
                  float var21 = (float)var12 + 7.5F;
                  var0.pose().pushPose();
                  var0.pose().translate(var20 - 8.0F * var19, var21 - 8.0F * var19, 0.0F);
                  var0.pose().scale(var19, var19, var19);
                  RenderSystem.setShaderColor(var18, var18, var18, 1.0F);
                  var0.renderItem((ItemStack)var10.stacks().get(var15), 0, 0);
                  var0.flush();
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                  var0.pose().popPose();
                  if (var17 > 0.99F) {
                     String var22 = count(var10.counts()[var15]);
                     var0.pose().pushPose();
                     var0.pose().translate(var20 + 7.0F - (float)var1.width(var22) * 0.5F, var21 + 2.0F, 200.0F);
                     var0.pose().scale(0.5F, 0.5F, 1.0F);
                     var0.drawString(var1, var22, 0, 0, HudColors.text(16777215, var4), true);
                     var0.pose().popPose();
                  }
               }

               if (var14) {
                  MutableComponent var23 = Component.literal("+" + (var10.kinds() - var13));
                  HudWidget.small(var0, var1, var23, var11 + var13 * 13 + 2, var12 + 5, EoeConfig.modNameRgb(), var4);
               }
            }
         }
      }

   }

   private static String count(int var0) {
      if (var0 < 1000) {
         return Integer.toString(var0);
      } else {
         return var0 < 10000 ? String.format("%.1fk", (float)var0 / 1000.0F).replace(".0k", "k") : var0 / 1000 + "k";
      }
   }

   private static record Entry(List<ItemStack> stacks, int[] counts, int kinds, int size, List<ItemStack> raw) {
      private Entry(List<ItemStack> stacks, int[] counts, int kinds, int size, List<ItemStack> raw) {
         this.stacks = stacks;
         this.counts = counts;
         this.kinds = kinds;
         this.size = size;
         this.raw = raw;
      }

      public List<ItemStack> stacks() {
         return this.stacks;
      }

      public int[] counts() {
         return this.counts;
      }

      public int kinds() {
         return this.kinds;
      }

      public int size() {
         return this.size;
      }

      public List<ItemStack> raw() {
         return this.raw;
      }
   }
}
