package com.carnaleffigy.eyeofender.content.outline;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

@FunctionalInterface
public interface OutlineSway {
   OutlineSway NONE = (pos, face, edges) -> {
      return edges;
   };

   float[] apply(BlockPos var1, Direction var2, float[] var3);
}
