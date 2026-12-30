package com.carnaleffigy.eyeofender.content.label;

import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.fluids.FluidType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class FluidTargets {
   private static final double FALLBACK_REACH = 4.5;
   private static final int HOT = 1000;

   private FluidTargets() {
   }

   static TargetInfo resolve(Minecraft var0) {
      if (!(Boolean)WidgetConfig.FLUIDS.get()) {
         return null;
      } else {
         LocalPlayer var1 = var0.player;
         ClientLevel var2 = var0.level;
         if (var1 != null && var2 != null) {
            Vec3 var3 = var1.position();
            Vec3 var4 = new Vec3(var3.x, var3.y + (double)var1.getEyeHeight(), var3.z);
            if (!var2.getFluidState(new BlockPos(floor(var4.x), floor(var4.y), floor(var4.z))).isEmpty()) {
               return null;
            } else {
               double var5 = Math.toRadians((double)var1.getViewYRot(1.0F));
               double var7 = Math.toRadians((double)var1.getXRot());
               double var9 = reach(var1);
               Vec3 var11 = new Vec3(var4.x - Math.sin(var5) * Math.cos(var7) * var9, var4.y - Math.sin(var7) * var9, var4.z + Math.cos(var5) * Math.cos(var7) * var9);
               BlockHitResult var12 = var2.clip(new ClipContext(var4, var11, Block.OUTLINE, Fluid.ANY, var1));
               if (var12 != null && var12.getType() == Type.BLOCK) {
                  BlockPos var13 = var12.getBlockPos();
                  FluidState var14 = var2.getFluidState(var13);
                  if (var14.isEmpty()) {
                     return null;
                  } else {
                     HitResult var15 = var0.hitResult;
                     if (var15 != null && var15.getType() != Type.MISS) {
                        if (var15 instanceof BlockHitResult) {
                           BlockHitResult var16 = (BlockHitResult)var15;
                           if (var16.getBlockPos().equals(var13)) {
                              return null;
                           }
                        }

                        if (var15.getLocation().distanceTo(var4) <= var12.getLocation().distanceTo(var4) + 0.001) {
                           return null;
                        }
                     }

                     net.minecraft.world.level.material.Fluid var24 = var14.getType();
                     FluidType var17 = var24.getFluidType();
                     ResourceLocation var18 = BuiltInRegistries.FLUID.getKey(var24);
                     String var19 = var18 == null ? "minecraft" : var18.getNamespace();
                     String var20 = var18 == null ? "" : var18.toString();
                     boolean var21 = var14.isSource();
                     ArrayList var22 = new ArrayList(3);
                     if (var21 && "bucket".equals(var1.getMainHandItem().getItem().toString())) {
                        String var23 = var20.endsWith("water") ? "take_water" : (var20.endsWith("lava") ? "take_lava" : "take_fluid");
                        var22.add(Action.use(Verb.BUCKET, var23));
                     }

                     var22.add(var21 ? Action.info(Verb.BUCKET, "fluid_source") : Action.info(Verb.BUCKET, "fluid_flowing"));
                     AABB var25 = new AABB(var13);
                     return new TargetInfo(List.of("fluid", var13.immutable(), var24), var17.getDescription(), ModNames.of(var19), var22, (var1x) -> {
                        return var25;
                     });
                  }
               } else {
                  return null;
               }
            }
         } else {
            return null;
         }
      }
   }

   private static double reach(LocalPlayer var0) {
      try {
         return var0.blockInteractionRange();
      } catch (LinkageError var2) {
         return 4.5;
      }
   }

   private static int floor(double var0) {
      return (int)Math.floor(var0);
   }
}
