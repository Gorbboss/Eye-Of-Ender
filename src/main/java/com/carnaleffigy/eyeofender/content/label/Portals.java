package com.carnaleffigy.eyeofender.content.label;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EndGatewayBlock;
import net.minecraft.world.level.block.EndPortalBlock;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.registries.BuiltInRegistries;

public final class Portals {
   private static final int MAX_BLOCKS = 4096;
   private static final long REFRESH_TICKS = 10L;
   private static Portal cached;
   private static long cachedAt;
   private static Level cachedLevel;

   public static boolean isPortal(Level level, BlockPos pos, BlockState state) {
      Block block = state.getBlock();
      if (!(block instanceof NetherPortalBlock) && !(block instanceof EndPortalBlock) && !(block instanceof EndGatewayBlock)) {
         ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
         String path = id == null ? "" : id.getPath().toLowerCase(Locale.ROOT);
         String cls = block.getClass().getSimpleName().toLowerCase(Locale.ROOT);
         boolean named = path.contains("portal") && !path.contains("frame") || cls.contains("portal") && !cls.contains("frame");
         if (!named) {
            return false;
         } else {
            try {
               return state.getCollisionShape(level, pos).isEmpty();
            } catch (Throwable var9) {
               return false;
            }
         }
      } else {
         return true;
      }
   }

   public static Portal find(Level level, BlockPos pos, BlockState state) {
      if (!isPortal(level, pos, state)) {
         return null;
      } else {
         long now = level.getGameTime();
         if (cached != null && cachedLevel == level && cached.block() == state.getBlock() && cached.boxes().containsKey(pos) && now >= cachedAt && now - cachedAt < 10L) {
            return cached;
         } else {
            cached = flood(level, pos.immutable(), state);
            cachedAt = now;
            cachedLevel = level;
            return cached;
         }
      }
   }

   private static Portal flood(Level level, BlockPos origin, BlockState originState) {
      Block block = originState.getBlock();
      Direction[] dirs = directions(originState);
      Map<BlockPos, AABB> boxes = new LinkedHashMap();
      ArrayDeque<BlockPos> queue = new ArrayDeque();
      queue.add(origin);
      boxes.put(origin, box(level, origin, originState));

      while(!queue.isEmpty() && boxes.size() < 4096) {
         BlockPos p = (BlockPos)queue.poll();
         Direction[] var8 = dirs;
         int var9 = dirs.length;

         for(int var10 = 0; var10 < var9; ++var10) {
            Direction d = var8[var10];
            BlockPos n = p.relative(d);
            if (!boxes.containsKey(n) && level.isLoaded(n)) {
               BlockState ns = level.getBlockState(n);
               if (ns.getBlock() == block && samePlane(originState, ns)) {
                  boxes.put(n, box(level, n, ns));
                  queue.add(n);
               }
            }
         }
      }

      AABB bounds = null;

      AABB b;
      for(Iterator var15 = boxes.values().iterator(); var15.hasNext(); bounds = bounds == null ? b : bounds.minmax(b)) {
         b = (AABB)var15.next();
      }

      return new Portal(block, boxes, bounds);
   }

   private static AABB box(Level level, BlockPos pos, BlockState state) {
      VoxelShape shape = state.getShape(level, pos);
      AABB local = shape.isEmpty() ? new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0) : shape.bounds();
      return local.move((double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
   }

   private static Direction[] directions(BlockState state) {
      Direction.Axis axis = null;
      if (state.hasProperty(BlockStateProperties.HORIZONTAL_AXIS)) {
         axis = (Direction.Axis)state.getValue(BlockStateProperties.HORIZONTAL_AXIS);
      } else if (state.hasProperty(BlockStateProperties.AXIS)) {
         axis = (Direction.Axis)state.getValue(BlockStateProperties.AXIS);
      }

      List<Direction> out = new ArrayList(6);
      Direction[] var3 = Direction.values();
      int var4 = var3.length;

      for(int var5 = 0; var5 < var4; ++var5) {
         Direction d = var3[var5];
         if (axis == null) {
            out.add(d);
         } else if (axis == Axis.Y) {
            if (d.getAxis() != Axis.Y) {
               out.add(d);
            }
         } else if (d.getAxis() == axis || d.getAxis() == Axis.Y) {
            out.add(d);
         }
      }

      return (Direction[])out.toArray(new Direction[0]);
   }

   private static boolean samePlane(BlockState a, BlockState b) {
      if (a.hasProperty(BlockStateProperties.HORIZONTAL_AXIS) && b.hasProperty(BlockStateProperties.HORIZONTAL_AXIS)) {
         return a.getValue(BlockStateProperties.HORIZONTAL_AXIS) == b.getValue(BlockStateProperties.HORIZONTAL_AXIS);
      } else {
         return a.hasProperty(BlockStateProperties.AXIS) && b.hasProperty(BlockStateProperties.AXIS) ? a.getValue(BlockStateProperties.AXIS) == b.getValue(BlockStateProperties.AXIS) : true;
      }
   }

   private Portals() {
   }

   public static record Portal(Block block, Map<BlockPos, AABB> boxes, AABB bounds) {
      public Portal(Block block, Map<BlockPos, AABB> boxes, AABB bounds) {
         this.block = block;
         this.boxes = boxes;
         this.bounds = bounds;
      }

      public Block block() {
         return this.block;
      }

      public Map<BlockPos, AABB> boxes() {
         return this.boxes;
      }

      public AABB bounds() {
         return this.bounds;
      }
   }
}
