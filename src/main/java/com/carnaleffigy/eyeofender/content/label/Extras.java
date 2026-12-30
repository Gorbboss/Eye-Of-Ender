package com.carnaleffigy.eyeofender.content.label;

import com.carnaleffigy.eyeofender.content.widgets.HudWidget;
import com.carnaleffigy.eyeofender.foundation.render.HudColors;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.registries.BuiltInRegistries;

public final class Extras {
   private static TargetInfo lastInfo;
   private static long lastAt;
   private static List<Line> lastLines = List.of();

   static void item(GuiGraphics var0, ItemStack var1, int var2, int var3, float var4) {
      if (var1 != null && !var1.isEmpty() && !(var4 < 0.3F)) {
         var0.pose().pushPose();
         var0.pose().translate((float)var2, (float)var3, 0.0F);
         var0.pose().scale(0.75F, 0.75F, 0.75F);
         var0.renderItem(var1, 0, 0);
         var0.flush();
         var0.pose().popPose();
      }

   }

   static void count(GuiGraphics var0, Font var1, ItemStack var2, int var3, int var4, float var5) {
      int var6;
      try {
         var6 = var2.getCount();
      } catch (LinkageError var8) {
         return;
      }

      if (var6 > 1) {
         String var7 = Integer.toString(var6);
         var0.pose().pushPose();
         var0.pose().translate((float)var3 + 13.0F - (float)var1.width(var7) * 0.5F, (float)var4 + 8.5F, 200.0F);
         var0.pose().scale(0.5F, 0.5F, 1.0F);
         var0.drawString(var1, var7, 0, 0, HudColors.text(16777215, var5), true);
         var0.pose().popPose();
      }

   }

   static void arrow(GuiGraphics var0, int var1, int var2, float var3) {
      int var4 = HudColors.argb(16777215, var3 * 0.6F);
      var0.fill(var1, var2 + 2, var1 + 5, var2 + 3, var4);
      var0.fill(var1 + 3, var2, var1 + 4, var2 + 1, var4);
      var0.fill(var1 + 4, var2 + 1, var1 + 5, var2 + 2, var4);
      var0.fill(var1 + 5, var2 + 2, var1 + 6, var2 + 3, var4);
      var0.fill(var1 + 4, var2 + 3, var1 + 5, var2 + 4, var4);
      var0.fill(var1 + 3, var2 + 4, var1 + 4, var2 + 5, var4);
   }

   static List<Line> lines(TargetInfo var0) {
      if (var0 != null && (Boolean)WidgetConfig.EXTRAS.get()) {
         long var1 = System.nanoTime();
         if (var0 == lastInfo && var1 - lastAt < 100000000L) {
            return lastLines;
         } else {
            ArrayList var3 = new ArrayList(2);

            try {
               Object var5 = var0.key;
               if (var5 instanceof BlockPos) {
                  BlockPos var4 = (BlockPos)var5;
                  block(var4, var3);
               } else if (var0.key instanceof UUID) {
                  Entity var7 = EntityTargets.current;
                  if (var7 != null && var0.key.equals(var7.getUUID())) {
                     entity(var7, var3);
                  }
               }
            } catch (Throwable var6) {
            }

            lastInfo = var0;
            lastAt = var1;
            lastLines = var3;
            return var3;
         }
      } else {
         return List.of();
      }
   }

   static int height(List<Line> var0) {
      if (var0.isEmpty()) {
         return 0;
      } else {
         int var1 = 4;

         Line var3;
         for(Iterator var2 = var0.iterator(); var2.hasNext(); var1 += var3.height() + 1) {
            var3 = (Line)var2.next();
         }

         return var1;
      }
   }

   static int width(List<Line> var0, Font var1) {
      int var2 = 0;

      Line var4;
      for(Iterator var3 = var0.iterator(); var3.hasNext(); var2 = Math.max(var2, var4.width(var1))) {
         var4 = (Line)var3.next();
      }

      return var0.isEmpty() ? 0 : 5 + var2;
   }

   static void draw(GuiGraphics var0, Font var1, int var2, int var3, float var4, List<Line> var5) {
      int var6 = 5;
      HudWidget.divider(var0, var6, var3 + 1, Math.min(var2 - var6, 36), var4);
      int var7 = var3 + 4;

      Line var9;
      for(Iterator var8 = var5.iterator(); var8.hasNext(); var7 += var9.height() + 1) {
         var9 = (Line)var8.next();
         var9.draw(var0, var1, var6, var7, var4);
      }

   }

   static boolean ownLayout(BlockEntity var0) {
      return var0 instanceof BrewingStandBlockEntity || var0 instanceof AbstractFurnaceBlockEntity;
   }

   private static Component tr(String var0, Object... var1) {
      return Component.translatable("eyeofender.extras." + var0, var1);
   }

   private static MutableComponent dim(String var0, Object... var1) {
      return Component.translatable("eyeofender.extras." + var0, var1).withStyle(ChatFormatting.ITALIC);
   }

   private static void block(BlockPos var0, List<Line> var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.level != null) {
         BlockState var3 = var2.level.getBlockState(var0);
         ResourceLocation var4 = BuiltInRegistries.BLOCK.getKey(var3.getBlock());
         String var5 = var4 == null ? "" : var4.toString();
         HashMap var6 = new HashMap();
         HashMap<String, Integer> var7 = new HashMap();
         Iterator var8 = var3.getProperties().iterator();

         while(true) {
            Property var9;
            int var32;
            do {
               if (!var8.hasNext()) {
                  BlockEntity var14 = var2.level.getBlockEntity(var0);
                  if (var14 instanceof BrewingStandBlockEntity) {
                     brewing(var0, var6, var1);
                  } else if (var14 instanceof AbstractFurnaceBlockEntity) {
                     furnace(var0, var6, var1);
                  } else if (var14 instanceof CampfireBlockEntity) {
                     CampfireBlockEntity var15 = (CampfireBlockEntity)var14;
                     safe(() -> {
                        campfire(var15, var1);
                     });
                  } else if (var14 instanceof JukeboxBlockEntity) {
                     safe(() -> {
                        jukebox(var14, var6, var1);
                     });
                  } else if (var14 instanceof SpawnerBlockEntity) {
                     safe(() -> {
                        spawner(var14, var1);
                     });
                  }

                  Object var18 = var6.get("honey_level");
                  Integer var22;
                  int var29;
                  if (var18 instanceof Integer) {
                     var22 = (Integer)var18;
                     var29 = (Integer)var7.getOrDefault("honey_level", 5);
                     var1.add(new Meter(tr("honey"), var22, var29, var29, var22 >= var29 ? dim("ready") : null));
                  }

                  if (var6.containsKey("slot_0_occupied")) {
                     boolean[] var17 = new boolean[6];
                     var29 = 0;

                     for(var32 = 0; var32 < 6; ++var32) {
                        var17[var32] = Boolean.TRUE.equals(var6.get("slot_" + var32 + "_occupied"));
                        var29 += var17[var32] ? 1 : 0;
                     }

                     var1.add(new Slots(var17, 3, dim("books", var29)));
                  }

                  if (var5.equals("minecraft:composter")) {
                     var18 = var6.get("level");
                     if (var18 instanceof Integer) {
                        var22 = (Integer)var18;
                        var1.add(new Meter(tr("compost"), Math.min(var22, 7), 7, 7, var22 >= 8 ? dim("ready") : null));
                     }
                  }

                  var18 = var6.get("charges");
                  if (var18 instanceof Integer) {
                     var22 = (Integer)var18;
                     var1.add(new Meter(tr("charges"), var22, (Integer)var7.getOrDefault("charges", 4), (Integer)var7.getOrDefault("charges", 4), (Component)null));
                  }

                  var18 = var6.get("bites");
                  if (var18 instanceof Integer) {
                     var22 = (Integer)var18;
                     var29 = (Integer)var7.getOrDefault("bites", 6) + 1;
                     var1.add(new Meter(tr("slices"), var29 - var22, var29, var29, (Component)null));
                  }

                  if (var5.equals("minecraft:redstone_wire")) {
                     var18 = var6.get("power");
                     if (var18 instanceof Integer) {
                        var22 = (Integer)var18;
                        var1.add(new Meter(tr("signal"), var22, 15, 0, (Component)null));
                     }
                  }

                  Object var20 = var6.get("note");
                  if (var20 instanceof Integer) {
                     var22 = (Integer)var20;
                     var20 = var6.get("instrument");
                     if (var20 instanceof Enum) {
                        Enum var31 = (Enum)var20;
                        int var10003 = var22;
                        var1.add(new Text(Component.translatable("eyeofender.note." + var10003 % 12), Component.translatable("eyeofender.instrument." + var31.name().toLowerCase())));
                        return;
                     }
                  }

                  return;
               }

               var9 = (Property)var8.next();
               var6.put(var9.getName(), var3.getValue(var9));
            } while(!(var9 instanceof IntegerProperty));

            IntegerProperty var10 = (IntegerProperty)var9;
            var32 = 0;

            Integer var13;
            for(Iterator var12 = var10.getPossibleValues().iterator(); var12.hasNext(); var32 = Math.max(var32, var13)) {
               var13 = (Integer)var12.next();
            }

            var7.put(var9.getName(), var32);
         }
      }
   }

   private static void brewing(BlockPos var0, Map<String, Comparable<?>> var1, List<Line> var2) {
      boolean[] var3 = new boolean[3];
      int var4 = 0;

      for(int var5 = 0; var5 < 3; ++var5) {
         var3[var5] = Boolean.TRUE.equals(var1.get("has_bottle_" + var5));
         var4 += var3[var5] ? 1 : 0;
      }

      List var8 = ContainerPreview.rawSlots(var0);
      if (var8 != null && var8.size() >= 5) {
         ArrayList var6 = new ArrayList(5);
         var6.add((ItemStack)var8.get(3));

         for(int var7 = 0; var7 < 3; ++var7) {
            var6.add(var3[var7] ? (ItemStack)var8.get(var7) : null);
         }

         var6.add((ItemStack)var8.get(4));
         var2.add(new Items(var6, 0, 4, (Component)null));
      } else {
         var2.add(new Slots(var3, 3, dim("bottles", var4)));
         var2.add(new Text(dim("open_once"), (Component)null));
      }

   }

   private static void furnace(BlockPos var0, Map<String, Comparable<?>> var1, List<Line> var2) {
      boolean var3 = Boolean.TRUE.equals(var1.get("lit"));
      MutableComponent var4 = dim(var3 ? "lit" : "unlit");
      List var5 = ContainerPreview.rawSlots(var0);
      if (var5 != null && var5.size() >= 3) {
         ArrayList var6 = new ArrayList(3);
         var6.add((ItemStack)var5.get(0));
         var6.add((ItemStack)var5.get(2));
         var6.add((ItemStack)var5.get(1));
         var2.add(new Items(var6, 0, 2, var4));
      } else {
         var2.add(new Text(dim(var3 ? "lit" : "unlit"), dim("open_once")));
      }

   }

   private static void campfire(CampfireBlockEntity var0, List<Line> var1) {
      ArrayList var2 = new ArrayList(4);
      boolean var3 = false;

      ItemStack var5;
      for(Iterator var4 = var0.getItems().iterator(); var4.hasNext(); var3 |= var5 != null && !var5.isEmpty()) {
         var5 = (ItemStack)var4.next();
         var2.add(var5);
      }

      if (var3) {
         var1.add(new Items(var2, -1, -1, dim("cooking")));
      }

   }

   private static void jukebox(BlockEntity var0, Map<String, Comparable<?>> var1, List<Line> var2) {
      ItemStack var10000;
      if (var0 instanceof Container var4) {
         var10000 = var4.getItem(0);
      } else {
         var10000 = null;
      }

      ItemStack var3 = var10000;
      if (var3 != null && !var3.isEmpty()) {
         var2.add(new IconText(var3, discName(var3), (Component)null));
      } else if (Boolean.TRUE.equals(var1.get("has_record"))) {
         var2.add(new Text(dim("has_disc"), (Component)null));
      }

   }

   static Component discName(ItemStack var0) {
      ResourceLocation var1 = BuiltInRegistries.ITEM.getKey(var0.getItem());
      if (var1 != null) {
         String var10000 = var1.toString();
         String var2 = "item." + var10000.replace(':', '.') + ".desc";
         MutableComponent var3 = Component.translatable(var2);
         if (!var3.getString().equals(var2)) {
            return var3;
         }
      }

      return var0.getHoverName();
   }

   private static void spawner(BlockEntity var0, List<Line> var1) {
      CompoundTag var2 = var0.getUpdateTag(var0.getLevel().registryAccess());
      String var3 = var2.getCompound("SpawnData").getCompound("entity").getString("id");
      if (!var3.isEmpty() && var3.contains(":")) {
         MutableComponent var4 = Component.translatable("entity." + var3.replace(':', '.'));
         var1.add(new Text(tr("spawns", var4), (Component)null));
      }

   }

   private static void entity(Entity var0, List<Line> var1) {
      ItemStack var5;
      if (var0 instanceof ItemFrame var2) {
         var5 = var2.getItem();
         if (var5.isEmpty()) {
            var1.add(new Text(dim("frame_empty"), (Component)null));
            return;
         }

         Object[] var10001 = new Object[1];
         Objects.requireNonNull(var2);
         var10001[0] = safeInt(var2::getRotation) + 1;
         MutableComponent var6 = dim("rotation", var10001);
         var mapId = var5.get(net.minecraft.core.component.DataComponents.MAP_ID);
            if (mapId != null) var6 = dim("map", mapId.id());

            var1.add(new IconText(var5, var5.getHoverName(), var6));
      } else if (var0 instanceof ArmorStand var3) {
         ArrayList var11 = new ArrayList(6);
         EquipmentSlot[] var12 = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};
         int var13 = var12.length;

         for(int var8 = 0; var8 < var13; ++var8) {
            EquipmentSlot var9 = var12[var8];
            ItemStack var10 = var3.getItemBySlot(var9);
            if (var10 != null && !var10.isEmpty()) {
               var11.add(var10);
            }
         }

         var1.add(var11.isEmpty() ? new Text(dim("stand_empty"), (Component)null) : new Items(var11, -1, -1, (Component)null));
      } else if (var0 instanceof ItemEntity var4) {
         var5 = var4.getItem();
         Objects.requireNonNull(var5);
         var1.add(new IconText(var5, Component.literal("×" + safeInt(var5::getCount)), (Component)null));
      }

   }

   private static int safeInt(IntSource var0) {
      try {
         return var0.get();
      } catch (LinkageError var2) {
         return 0;
      }
   }

   private static boolean safeHas(CompoundTag var0, String var1) {
      try {
         return var0.contains(var1);
      } catch (LinkageError var3) {
         return false;
      }
   }

   private static void safe(Unsafe var0) {
      try {
         var0.run();
      } catch (Throwable var2) {
      }

   }

   private Extras() {
   }

   interface Line {
      int height();

      int width(Font var1);

      void draw(GuiGraphics var1, Font var2, int var3, int var4, float var5);
   }

   private interface Unsafe {
      void run() throws Exception;
   }

   static record Meter(Component label, int value, int max, int segments, Component note) implements Line {
      Meter(Component label, int value, int max, int segments, Component note) {
         this.label = label;
         this.value = value;
         this.max = max;
         this.segments = segments;
         this.note = note;
      }

      public int height() {
         return 13;
      }

      String amount() {
         return this.value + "/" + this.max;
      }

      public int width(Font var1) {
         int var2 = var1.width(this.label) + 5 + HudWidget.smallWidth(var1, Component.literal(this.amount())) + (this.note == null ? 0 : 5 + HudWidget.smallWidth(var1, this.note));
         int var3 = this.segments > 0 ? this.segments * (this.seg() + 1) - 1 : 48;
         return Math.max(var2, var3);
      }

      int seg() {
         return this.segments > 6 ? 5 : 9;
      }

      public void draw(GuiGraphics var1, Font var2, int var3, int var4, float var5) {
         var1.drawString(var2, this.label, var3, var4 + 1, HudColors.text(15263976, var5), true);
         int var6 = var3 + var2.width(this.label) + 5;
         HudWidget.small(var1, var2, Component.literal(this.amount()), var6, var4 + 2, EoeConfig.modNameRgb(), var5);
         if (this.note != null) {
            HudWidget.small(var1, var2, this.note, var6 + HudWidget.smallWidth(var2, Component.literal(this.amount())) + 5, var4 + 2, 16777215, var5);
         }

         int var7 = var4 + 11;
         if (this.segments > 0) {
            int var8 = this.seg();

            for(int var9 = 0; var9 < this.segments; ++var9) {
               int var10 = var3 + var9 * (var8 + 1);
               var1.fill(var10, var7, var10 + var8, var7 + 1, HudColors.argb(16777215, var5 * (var9 < this.value ? 0.9F : 0.2F)));
            }
         } else {
            float var11 = this.max <= 0 ? 0.0F : Math.min(1.0F, (float)this.value / (float)this.max);
            var1.fill(var3, var7, var3 + 48, var7 + 1, HudColors.argb(16777215, var5 * 0.2F));
            var1.fill(var3, var7, var3 + Math.round(48.0F * var11), var7 + 1, HudColors.argb(16777215, var5 * 0.9F));
         }

      }

      public Component label() {
         return this.label;
      }

      public int value() {
         return this.value;
      }

      public int max() {
         return this.max;
      }

      public int segments() {
         return this.segments;
      }

      public Component note() {
         return this.note;
      }
   }

   static record Slots(boolean[] filled, int cols, Component caption) implements Line {
      Slots(boolean[] filled, int cols, Component caption) {
         this.filled = filled;
         this.cols = cols;
         this.caption = caption;
      }

      public int height() {
         return Math.max(10, this.rows() * 5 + 1);
      }

      int rows() {
         return (this.filled.length + this.cols - 1) / this.cols;
      }

      public int width(Font var1) {
         return this.cols * 7 + (this.caption == null ? 0 : 4 + HudWidget.smallWidth(var1, this.caption));
      }

      public void draw(GuiGraphics var1, Font var2, int var3, int var4, float var5) {
         for(int var6 = 0; var6 < this.filled.length; ++var6) {
            int var7 = var3 + var6 % this.cols * 7;
            int var8 = var4 + 1 + var6 / this.cols * 5;
            var1.fill(var7, var8, var7 + 6, var8 + 4, HudColors.argb(16777215, var5 * (this.filled[var6] ? 0.9F : 0.2F)));
         }

         if (this.caption != null) {
            HudWidget.small(var1, var2, this.caption, var3 + this.cols * 7 + 4, var4 + 2, EoeConfig.modNameRgb(), var5);
         }

      }

      public boolean[] filled() {
         return this.filled;
      }

      public int cols() {
         return this.cols;
      }

      public Component caption() {
         return this.caption;
      }
   }

   static record Text(Component main, Component dim) implements Line {
      Text(Component main, Component dim) {
         this.main = main;
         this.dim = dim;
      }

      public int height() {
         return 10;
      }

      public int width(Font var1) {
         return var1.width(this.main) + (this.dim == null ? 0 : 5 + HudWidget.smallWidth(var1, this.dim));
      }

      public void draw(GuiGraphics var1, Font var2, int var3, int var4, float var5) {
         var1.drawString(var2, this.main, var3, var4 + 1, HudColors.text(15263976, var5), true);
         if (this.dim != null) {
            HudWidget.small(var1, var2, this.dim, var3 + var2.width(this.main) + 5, var4 + 2, EoeConfig.modNameRgb(), var5);
         }

      }

      public Component main() {
         return this.main;
      }

      public Component dim() {
         return this.dim;
      }
   }

   static record Items(List<ItemStack> stacks, int arrowAfter, int dotBefore, Component tail) implements Line {
      static final int CELL = 13;

      Items(List<ItemStack> stacks, int arrowAfter, int dotBefore, Component tail) {
         this.stacks = stacks;
         this.arrowAfter = arrowAfter;
         this.dotBefore = dotBefore;
         this.tail = tail;
      }

      public int height() {
         return 14;
      }

      public int width(Font var1) {
         int var2 = this.stacks.size() * 13;
         if (this.arrowAfter >= 0) {
            var2 += 9;
         }

         if (this.dotBefore >= 0) {
            var2 += 6;
         }

         if (this.tail != null) {
            var2 += 3 + HudWidget.smallWidth(var1, this.tail);
         }

         return var2;
      }

      public void draw(GuiGraphics var1, Font var2, int var3, int var4, float var5) {
         int var6 = var3;

         for(int var7 = 0; var7 < this.stacks.size(); ++var7) {
            if (var7 == this.dotBefore) {
               var1.fill(var6 + 1, var4 + 6, var6 + 3, var4 + 8, HudColors.argb(16777215, var5 * 0.45F));
               var6 += 6;
            }

            ItemStack var8 = (ItemStack)this.stacks.get(var7);
            if (var8 != null && !var8.isEmpty()) {
               Extras.item(var1, var8, var6, var4, var5);
               Extras.count(var1, var2, var8, var6, var4, var5);
            } else {
               int var9 = HudColors.argb(16777215, var5 * 0.22F);
               var1.fill(var6 + 1, var4 + 1, var6 + 11, var4 + 2, var9);
               var1.fill(var6 + 1, var4 + 10, var6 + 11, var4 + 11, var9);
               var1.fill(var6 + 1, var4 + 2, var6 + 2, var4 + 10, var9);
               var1.fill(var6 + 10, var4 + 2, var6 + 11, var4 + 10, var9);
            }

            var6 += 13;
            if (var7 == this.arrowAfter) {
               Extras.arrow(var1, var6 + 1, var4 + 4, var5);
               var6 += 9;
            }
         }

         if (this.tail != null) {
            HudWidget.small(var1, var2, this.tail, var6 + 3, var4 + 4, EoeConfig.modNameRgb(), var5);
         }

      }

      public List<ItemStack> stacks() {
         return this.stacks;
      }

      public int arrowAfter() {
         return this.arrowAfter;
      }

      public int dotBefore() {
         return this.dotBefore;
      }

      public Component tail() {
         return this.tail;
      }
   }

   static record IconText(ItemStack icon, Component main, Component dim) implements Line {
      IconText(ItemStack icon, Component main, Component dim) {
         this.icon = icon;
         this.main = main;
         this.dim = dim;
      }

      public int height() {
         return 13;
      }

      public int width(Font var1) {
         return 15 + var1.width(this.main) + (this.dim == null ? 0 : 5 + HudWidget.smallWidth(var1, this.dim));
      }

      public void draw(GuiGraphics var1, Font var2, int var3, int var4, float var5) {
         Extras.item(var1, this.icon, var3, var4, var5);
         int var6 = var3 + 15;
         var1.drawString(var2, this.main, var6, var4 + 2, HudColors.text(15263976, var5), true);
         if (this.dim != null) {
            HudWidget.small(var1, var2, this.dim, var6 + var2.width(this.main) + 5, var4 + 3, EoeConfig.modNameRgb(), var5);
         }

      }

      public ItemStack icon() {
         return this.icon;
      }

      public Component main() {
         return this.main;
      }

      public Component dim() {
         return this.dim;
      }
   }

   private interface IntSource {
      int get();
   }
}
