package com.carnaleffigy.eyeofender.content.label;

import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.core.registries.BuiltInRegistries;

public final class EntityTargets {
   static Entity current;

   private EntityTargets() {
   }

   public static TargetInfo resolve(Minecraft var0) {
      TargetInfo var1 = null;
      current = null;

      try {
         if ((Boolean)EoeConfig.LABEL_ENTITIES.get()) {
            var1 = entity(var0);
         }

         if (var1 == null && (Boolean)EoeConfig.LABEL_ITEMS.get()) {
            var1 = droppedItem(var0);
         }

         if (var1 == null) {
            var1 = FluidTargets.resolve(var0);
         }
      } catch (Throwable var3) {
      }

      return var1 != null ? var1 : TargetResolver.resolve(var0);
   }

   static Entity containerUnderCrosshair(Minecraft var0) {
      Entity var1 = underCrosshair(var0);
      return var1 instanceof Container ? var1 : null;
   }

   private static Entity underCrosshair(Minecraft var0) {
      if (var0.hitResult != null && var0.hitResult.getType() == Type.ENTITY) {
         Entity var1 = var0.crosshairPickEntity;
         if (var1 != null && var1.isAlive()) {
            return var1;
         } else if (var0.level == null) {
            return null;
         } else {
            Vec3 var2 = var0.hitResult.getLocation();
            Entity var3 = null;
            double var4 = 1.7976931348623157E308;
            Iterator var6 = var0.level.entitiesForRendering().iterator();

            while(var6.hasNext()) {
               Entity var7 = (Entity)var6.next();
               if (var7 != var0.player && var7.isAlive()) {
                  AABB var8 = box(var7);
                  double var9 = 0.35;
                  if (!(var2.x < var8.minX - var9) && !(var2.x > var8.maxX + var9) && !(var2.y < var8.minY - var9) && !(var2.y > var8.maxY + var9) && !(var2.z < var8.minZ - var9) && !(var2.z > var8.maxZ + var9)) {
                     double var11 = (var8.minX + var8.maxX) / 2.0 - var2.x;
                     double var13 = (var8.minY + var8.maxY) / 2.0 - var2.y;
                     double var15 = (var8.minZ + var8.maxZ) / 2.0 - var2.z;
                     double var17 = var11 * var11 + var13 * var13 + var15 * var15;
                     if (var17 < var4) {
                        var4 = var17;
                        var3 = var7;
                     }
                  }
               }
            }

            return var3;
         }
      } else {
         return null;
      }
   }

   private static String modOf(Entity var0) {
      ResourceLocation var1 = BuiltInRegistries.ENTITY_TYPE.getKey(var0.getType());
      return ModNames.of(var1 == null ? "minecraft" : var1.getNamespace());
   }

   private static TargetInfo entity(Minecraft var0) {
      Entity var1 = underCrosshair(var0);
      if (var1 != null && var0.player != null) {
         ArrayList var2 = new ArrayList(3);
         if (var1 instanceof Container) {
            if (var1 instanceof ChestBoat) {
               var2.add(Action.use(Verb.USE, "ride"));
               var2.add(Action.sneakUse(Verb.CHEST, "open"));
            } else {
               var2.add(Action.use(Verb.CHEST, "open"));
            }

            var2.add(Action.click(Verb.HAND, "break"));
         } else if (var1 instanceof ItemFrame) {
            ItemFrame var3 = (ItemFrame)var1;
            if (var3.getItem().isEmpty()) {
               if (!var0.player.getMainHandItem().isEmpty()) {
                  var2.add(Action.use(Verb.PLACE, "place_item"));
               }

               var2.add(Action.click(Verb.HAND, "break"));
            } else {
               var2.add(Action.use(Verb.USE, "rotate"));
               var2.add(Action.click(Verb.HAND, "remove_item"));
            }
         } else {
            if (!(var1 instanceof ArmorStand)) {
               return null;
            }

            var2.add(Action.click(Verb.HAND, "break"));
         }

         current = var1;
         return new TargetInfo(var1.getUUID(), var1.getName(), modOf(var1), var2, (var1x) -> {
            return box(var1);
         });
      } else {
         return null;
      }
   }

   private static TargetInfo droppedItem(Minecraft var0) {
      LocalPlayer var1 = var0.player;
      if (var1 != null && var0.level != null) {
         Vec3 var2 = var1.position();
         double var3 = var2.x;
         double var5 = var2.y + (double)var1.getEyeHeight();
         double var7 = var2.z;
         double var9 = Math.toRadians((double)var1.getViewYRot(1.0F));
         double var11 = Math.toRadians((double)var1.getXRot());
         double var13 = -Math.sin(var9) * Math.cos(var11);
         double var15 = -Math.sin(var11);
         double var17 = Math.cos(var9) * Math.cos(var11);
         double var19 = 4.5;

         try {
            var19 = var1.blockInteractionRange();
         } catch (LinkageError var32) {
         }

         double var21 = var19;
         if (var0.hitResult != null && var0.hitResult.getType() != Type.MISS) {
            Vec3 var23 = var0.hitResult.getLocation();
            var21 = Math.min(var19, Math.sqrt((var23.x - var3) * (var23.x - var3) + (var23.y - var5) * (var23.y - var5) + (var23.z - var7) * (var23.z - var7)));
         }

         ItemEntity var33 = null;
         double var24 = var21;
         Iterator var26 = var0.level.entitiesForRendering().iterator();

         while(var26.hasNext()) {
            Entity var27 = (Entity)var26.next();
            if (var27 instanceof ItemEntity) {
               ItemEntity var28 = (ItemEntity)var27;
               if (var27.isAlive()) {
                  AABB var29 = box(var27);
                  double var30 = rayBox(var3, var5, var7, var13, var15, var17, var29.minX - 0.1, var29.minY - 0.05, var29.minZ - 0.1, var29.maxX + 0.1, var29.maxY + 0.1, var29.maxZ + 0.1);
                  if (var30 >= 0.0 && var30 < var24) {
                     var24 = var30;
                     var33 = var28;
                  }
               }
            }
         }

         if (var33 == null) {
            return null;
         } else {
            ItemStack var34 = var33.getItem();
            ResourceLocation var35 = BuiltInRegistries.ITEM.getKey(var34.getItem());
            String var36 = ModNames.of(var35 == null ? "minecraft" : var35.getNamespace());
            current = var33;
               final var captured = var33;
            return new TargetInfo(var33.getUUID(), var34.getHoverName(), var36, List.of(), (var1x) -> {
               return box(captured);
            });
         }
      } else {
         return null;
      }
   }

   public static double rayBox(double var0, double var2, double var4, double var6, double var8, double var10, double var12, double var14, double var16, double var18, double var20, double var22) {
      double var24 = 0.0;
      double var26 = 1.7976931348623157E308;
      double[] var28 = new double[]{var0, var2, var4};
      double[] var29 = new double[]{var6, var8, var10};
      double[] var30 = new double[]{var12, var14, var16};
      double[] var31 = new double[]{var18, var20, var22};

      for(int var32 = 0; var32 < 3; ++var32) {
         if (Math.abs(var29[var32]) < 1.0E-9) {
            if (var28[var32] < var30[var32] || var28[var32] > var31[var32]) {
               return -1.0;
            }
         } else {
            double var33 = (var30[var32] - var28[var32]) / var29[var32];
            double var35 = (var31[var32] - var28[var32]) / var29[var32];
            if (var33 > var35) {
               double var37 = var33;
               var33 = var35;
               var35 = var37;
            }

            var24 = Math.max(var24, var33);
            var26 = Math.min(var26, var35);
            if (var24 > var26) {
               return -1.0;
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
         return new AABB(var2.x - 0.5, var2.y, var2.z - 0.5, var2.x + 0.5, var2.y + 0.9, var2.z + 0.5);
      }
   }
}
