package com.carnaleffigy.eyeofender.content.label;

import com.carnaleffigy.eyeofender.content.widgets.HudWidget;
import com.carnaleffigy.eyeofender.foundation.render.HudColors;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.minecraft.core.registries.BuiltInRegistries;

public final class FluidPreview {
   private static final int ROW_H = 14;
   private static final int MAX_ROWS = 3;
   private static final int SEG_W = 10;
   private static final int BAR_W = 48;
   private static boolean broken;

   private FluidPreview() {
   }

   static List<Row> rows(TargetInfo var0) {
      if (!broken && var0 != null) {
         Object var2 = var0.key;
         if (var2 instanceof BlockPos) {
            BlockPos var1 = (BlockPos)var2;
            if ((Boolean)WidgetConfig.CONTAINER_PREVIEW.get()) {
               Minecraft var8 = Minecraft.getInstance();
               if (var8.level == null) {
                  return List.of();
               }

               try {
                  BlockState var3 = var8.level.getBlockState(var1);
                  Block var4 = var3.getBlock();
                  ResourceLocation var5 = BuiltInRegistries.BLOCK.getKey(var4);
                  if (var4 instanceof AbstractCauldronBlock && var5 != null && "minecraft".equals(var5.getNamespace())) {
                     return List.of(vanillaCauldron(var5.toString(), var3));
                  }

                  BlockEntity var6 = var8.level.getBlockEntity(var1);
                  if (var6 != null) {
                     return tanks(var6);
                  }
               } catch (Throwable var7) {
                  if (var7 instanceof LinkageError) {
                     broken = true;
                  }
               }

               return List.of();
            }
         }
      }

      return List.of();
   }

   private static Row vanillaCauldron(String var0, BlockState var1) {
      int[] var2 = level(var1);
      switch (var0) {
         case "minecraft:water_cauldron":
            return fluidRow("minecraft:water", var2[0], var2[1]);
         case "minecraft:lava_cauldron":
            return fluidRow("minecraft:lava", 1, 1);
         case "minecraft:powder_snow_cauldron":
            return new Row(item("minecraft:powder_snow_bucket"), Component.translatable("block.minecraft.powder_snow"), var2[0], var2[1], var2[1]);
         default:
            return new Row(item("minecraft:bucket"), empty(), 0, 3, 3);
      }
   }

   private static Row fluidRow(String var0, int var1, int var2) {
      Fluid var3 = (Fluid)BuiltInRegistries.FLUID.get(ResourceLocation.parse(var0));
      FluidStack var4 = new FluidStack(var3, 1000);
      return new Row(FluidUtil.getFilledBucket(var4), var4.getDisplayName(), var1, var2, var2);
   }

   private static List<Row> tanks(BlockEntity var0) {
      IFluidHandler var1 = (IFluidHandler)var0.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, var0.getBlockPos(), null);
      if (var1 != null && var1.getTanks() > 0) {
         ArrayList var2 = new ArrayList();

         for(int var3 = 0; var3 < var1.getTanks() && var2.size() < 3; ++var3) {
            FluidStack var4 = var1.getFluidInTank(var3);
            if (var4 != null && !var4.isEmpty()) {
               ItemStack var5 = FluidUtil.getFilledBucket(var4);
               var2.add(new Row(var5, var4.getDisplayName(), var4.getAmount(), Math.max(var4.getAmount(), var1.getTankCapacity(var3)), 0));
            }
         }

         if (var2.isEmpty()) {
            var2.add(new Row(item("minecraft:bucket"), empty(), 0, Math.max(1, var1.getTankCapacity(0)), 0));
         }

         return var2;
      } else {
         return List.of();
      }
   }

   private static int[] level(BlockState var0) {
      Iterator var1 = var0.getProperties().iterator();

      while(var1.hasNext()) {
         Property var2 = (Property)var1.next();
         if (var2 instanceof IntegerProperty var3) {
            if ("level".equals(var2.getName())) {
               int var4 = 0;

               Integer var6;
               for(Iterator var5 = var3.getPossibleValues().iterator(); var5.hasNext(); var4 = Math.max(var4, var6)) {
                  var6 = (Integer)var5.next();
               }

               return new int[]{(Integer)var0.getValue(var3), var4};
            }
         }
      }

      return new int[]{0, 3};
   }

   private static ItemStack item(String var0) {
      Item var1 = (Item)BuiltInRegistries.ITEM.get(ResourceLocation.parse(var0));
      return new ItemStack(var1);
   }

   private static Component empty() {
      return Component.translatable("eyeofender.container.empty");
   }

   private static String amount(Row var0) {
      if (var0.amount() <= 0) {
         return "";
      } else {
         return var0.segments() > 0 ? var0.amount() + "/" + var0.capacity() : mb(var0.amount()) + " / " + mb(var0.capacity());
      }
   }

   private static String mb(int var0) {
      if (var0 < 1000) {
         return "" + var0 + " mB";
      } else {
         float var1 = (float)var0 / 1000.0F;
         String var10000 = var1 == (float)Math.round(var1) ? Integer.toString(Math.round(var1)) : String.format("%.1f", var1);
         return var10000 + " B";
      }
   }

   static int height(List<Row> var0) {
      return var0.isEmpty() ? 0 : 4 + var0.size() * 14;
   }

   static int width(List<Row> var0, Font var1) {
      int var2 = 0;

      int var5;
      int var7;
      for(Iterator var3 = var0.iterator(); var3.hasNext(); var2 = Math.max(var2, 15 + Math.max(var5, var7))) {
         Row var4 = (Row)var3.next();
         var5 = var4.segments() > 0 ? var4.segments() * 11 - 1 : 48;
         String var6 = amount(var4);
         var7 = var1.width(var4.name()) + (var6.isEmpty() ? 0 : 6 + HudWidget.smallWidth(var1, Component.literal(var6)));
      }

      return 5 + var2;
   }

   static void draw(GuiGraphics var0, Font var1, int var2, int var3, float var4, List<Row> var5) {
      int var6 = 5;
      HudWidget.divider(var0, var6, var3 + 1, Math.min(var2 - var6, 36), var4);
      int var7 = var3 + 4;

      for(Iterator var8 = var5.iterator(); var8.hasNext(); var7 += 14) {
         Row var9 = (Row)var8.next();
         if (!var9.icon().isEmpty() && var4 > 0.3F) {
            var0.pose().pushPose();
            var0.pose().translate((float)var6, (float)var7, 0.0F);
            var0.pose().scale(0.75F, 0.75F, 0.75F);
            var0.renderItem(var9.icon(), 0, 0);
            var0.flush();
            var0.pose().popPose();
         }

         int var10 = var6 + 15;
         var0.drawString(var1, var9.name(), var10, var7 + 1, HudColors.text(var9.amount() > 0 ? 15263976 : EoeConfig.modNameRgb(), var4), true);
         MutableComponent var11 = Component.literal(amount(var9));
         HudWidget.small(var0, var1, var11, var10 + var1.width(var9.name()) + 6, var7 + 2, EoeConfig.modNameRgb(), var4);
         int var12 = var7 + 11;
         if (var9.segments() > 0) {
            for(int var16 = 0; var16 < var9.segments(); ++var16) {
               int var14 = var10 + var16 * 11;
               boolean var15 = var16 < var9.amount();
               var0.fill(var14, var12, var14 + 10, var12 + 1, HudColors.argb(16777215, var4 * (var15 ? 0.9F : 0.2F)));
            }
         } else {
            float var13 = var9.capacity() <= 0 ? 0.0F : Math.min(1.0F, (float)var9.amount() / (float)var9.capacity());
            var0.fill(var10, var12, var10 + 48, var12 + 1, HudColors.argb(16777215, var4 * 0.2F));
            var0.fill(var10, var12, var10 + Math.round(48.0F * var13), var12 + 1, HudColors.argb(16777215, var4 * 0.9F));
         }
      }

   }

   private static record Row(ItemStack icon, Component name, int amount, int capacity, int segments) {
      private Row(ItemStack icon, Component name, int amount, int capacity, int segments) {
         this.icon = icon;
         this.name = name;
         this.amount = amount;
         this.capacity = capacity;
         this.segments = segments;
      }

      public ItemStack icon() {
         return this.icon;
      }

      public Component name() {
         return this.name;
      }

      public int amount() {
         return this.amount;
      }

      public int capacity() {
         return this.capacity;
      }

      public int segments() {
         return this.segments;
      }
   }
}
