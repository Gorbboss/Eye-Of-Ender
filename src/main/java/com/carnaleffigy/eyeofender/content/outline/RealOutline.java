package com.carnaleffigy.eyeofender.content.outline;

import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class RealOutline {
   private static final float SEAM_EPS = 0.02F;
   private static final float LINE_EPS = 0.02F;
   private static boolean broken;

   private RealOutline() {
   }

   public static AABB cubeLike(VoxelShape var0) {
      if (!broken) {
         try {
            if ((Boolean)EoeConfig.OUTLINE_REAL_SHAPE.get()) {
               BlockState var1 = targetState();
               if (var1 != null && (var1.getBlock() instanceof BushBlock || half(var1) != 0)) {
                  return null;
               }
            }
         } catch (Throwable var4) {
            broken = true;
         }
      }

      List var5 = var0.toAabbs();
      if (var5.size() != 1) {
         return null;
      } else {
         AABB var2 = (AABB)var5.get(0);
         boolean var3 = var2.minX <= 1.0E-4 && var2.minZ <= 1.0E-4 && var2.maxX >= 0.9999 && var2.maxZ >= 0.9999;
         return var3 ? var2 : null;
      }
   }

   public static float[] of(BlockState var0, BlockPos var1) {
      float[] var2 = ModelOutline.of(var0, var1);
      if (broken) {
         return var2;
      } else {
         try {
            int var3 = half(var0);
            if (var3 == 0) {
               return var2;
            } else {
               Minecraft var4 = Minecraft.getInstance();
               if (var4.level == null) {
                  return var2;
               } else {
                  BlockPos var5 = new BlockPos(var1.getX(), var1.getY() + (var3 < 0 ? 1 : -1), var1.getZ());
                  BlockState var6 = var4.level.getBlockState(var5);
                  if (var6.getBlock() == var0.getBlock() && half(var6) == -var3) {
                     BlockState lower = var3 < 0 ? var0 : var6;
                     BlockState upper = var3 < 0 ? var6 : var0;
                     float[] whole = ModelOutline.ofPair(lower, upper, var3 < 0 ? var1 : var5);
                     if (whole.length > 0) {
                        return var3 < 0 ? whole : shift(whole, -1.0F);
                     } else {
                        float[] var7 = ModelOutline.of(var6, var5);
                        if (var2.length != 0 && var7.length != 0) {
                           float[] var8 = var3 < 0 ? var2 : var7;
                           float[] var9 = shift(var3 < 0 ? var7 : var2, 1.0F);
                           float[] var10 = join(var8, var9);
                           return var3 < 0 ? var10 : shift(var10, -1.0F);
                        } else {
                           return var2;
                        }
                     }
                  } else {
                     return var2;
                  }
               }
            }
         } catch (Throwable var14) {
            return var2;
         }
      }
   }

   private static BlockState targetState() {
      Minecraft var0 = Minecraft.getInstance();
      BlockState var10000;
      if (var0.level != null) {
         HitResult var2 = var0.hitResult;
         if (var2 instanceof BlockHitResult) {
            BlockHitResult var1 = (BlockHitResult)var2;
            if (var0.hitResult.getType() == Type.BLOCK) {
               var10000 = var0.level.getBlockState(var1.getBlockPos());
               return var10000;
            }
         }
      }

      var10000 = null;
      return var10000;
   }

   public static BlockPos bedPartner(BlockGetter level, BlockPos pos, BlockState state) {
      if (state.getBlock() instanceof BedBlock && state.hasProperty(BedBlock.PART) && state.hasProperty(BedBlock.FACING)) {
         BlockPos other = pos.relative(BedBlock.getConnectedDirection(state));
         BlockState partner = level.getBlockState(other);
         return partner.getBlock() == state.getBlock() && partner.hasProperty(BedBlock.PART) && partner.getValue(BedBlock.PART) != state.getValue(BedBlock.PART) ? other.immutable() : null;
      } else {
         return null;
      }
   }

   public static boolean isBedFoot(BlockState state) {
      return state.getValue(BedBlock.PART) == BedPart.FOOT;
   }

   public static int half(BlockState var0) {
      Iterator var1 = var0.getProperties().iterator();

      while(var1.hasNext()) {
         Property var2 = (Property)var1.next();
         if ("half".equals(var2.getName())) {
            String var3 = String.valueOf(var0.getValue(var2));
            if ("lower".equalsIgnoreCase(var3)) {
               return -1;
            }

            if ("upper".equalsIgnoreCase(var3)) {
               return 1;
            }
         }
      }

      return 0;
   }

   private static float[] shift(float[] var0, float var1) {
      float[] var2 = (float[])var0.clone();

      for(int var3 = 0; var3 + 5 < var2.length; var3 += 6) {
         var2[var3 + 1] += var1;
         var2[var3 + 4] += var1;
      }

      return var2;
   }

   static float[] join(float[] var0, float[] var1) {
      ArrayList<float[]> var2 = new ArrayList();
      ArrayList<float[]> var3 = new ArrayList();
      ArrayList<float[]> var4 = new ArrayList();
      split(var0, var2, var3);
      split(var1, var2, var4);
      Iterator var5 = var3.iterator();

      float[] var9;
      while(var5.hasNext()) {
         var9 = (float[])var5.next();
         var2.addAll(uncovered(var9, var4));
      }

      var5 = var4.iterator();

      while(var5.hasNext()) {
         var9 = (float[])var5.next();
         var2.addAll(uncovered(var9, var3));
      }

      float[] var8 = new float[var2.size() * 6];

      for(int var10 = 0; var10 < var2.size(); ++var10) {
         System.arraycopy(var2.get(var10), 0, var8, var10 * 6, 6);
      }

      return var8;
   }

   private static void split(float[] var0, List<float[]> var1, List<float[]> var2) {
      for(int var3 = 0; var3 + 5 < var0.length; var3 += 6) {
         float[] var4 = Arrays.copyOfRange(var0, var3, var3 + 6);
         if (Math.abs(var4[1] - 1.0F) < 0.02F && Math.abs(var4[4] - 1.0F) < 0.02F) {
            var4[1] = 1.0F;
            var4[4] = 1.0F;
            var2.add(var4);
         } else {
            var1.add(var4);
         }
      }

   }

   private static List<float[]> uncovered(float[] var0, List<float[]> var1) {
      float var2 = var0[3] - var0[0];
      float var3 = var0[5] - var0[2];
      float var4 = (float)Math.sqrt((double)(var2 * var2 + var3 * var3));
      ArrayList<float[]> var5 = new ArrayList();
      if (var4 < 1.0E-4F) {
         return var5;
      } else {
         float var6 = var2 / var4;
         float var7 = var3 / var4;
         ArrayList<float[]> var8 = new ArrayList();
         Iterator var9 = var1.iterator();

         while(var9.hasNext()) {
            float[] var10 = (float[])var9.next();
            float var11 = Math.abs((var10[0] - var0[0]) * var7 - (var10[2] - var0[2]) * var6);
            float var12 = Math.abs((var10[3] - var0[0]) * var7 - (var10[5] - var0[2]) * var6);
            if (!(var11 > 0.02F) && !(var12 > 0.02F)) {
               float var13 = (var10[0] - var0[0]) * var6 + (var10[2] - var0[2]) * var7;
               float var14 = (var10[3] - var0[0]) * var6 + (var10[5] - var0[2]) * var7;
               var8.add(new float[]{Math.min(var13, var14) - 0.002F, Math.max(var13, var14) + 0.002F});
            }
         }

         var8.sort((var0x, var1x) -> {
            return Float.compare(var0x[0], var1x[0]);
         });
         float var15 = 0.0F;
         Iterator var16 = var8.iterator();

         while(var16.hasNext()) {
            float[] var17 = (float[])var16.next();
            if (!(var17[1] <= var15)) {
               if (var17[0] > var15 + 0.001F) {
                  var5.add(piece(var0, var6, var7, var15, Math.min(var17[0], var4)));
               }

               var15 = Math.max(var15, var17[1]);
               if (var15 >= var4) {
                  break;
               }
            }
         }

         if (var15 < var4 - 0.001F) {
            var5.add(piece(var0, var6, var7, var15, var4));
         }

         return var5;
      }
   }

   private static float[] piece(float[] var0, float var1, float var2, float var3, float var4) {
      return new float[]{var0[0] + var1 * var3, 1.0F, var0[2] + var2 * var3, var0[0] + var1 * var4, 1.0F, var0[2] + var2 * var4};
   }
}
