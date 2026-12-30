package com.carnaleffigy.eyeofender.foundation.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalDouble;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderType.CompositeState;

public final class EoeRenderTypes extends RenderType {
   private static final Map<Integer, RenderType> OUTLINES = new HashMap();
   private static final RenderType BAR;

   public static RenderType bar() {
      return BAR;
   }

   private EoeRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, Runnable setup, Runnable clear) {
      super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setup, clear);
      throw new UnsupportedOperationException("holder class");
   }

   public static RenderType outline(float width) {
      int key = Math.max(1, Math.round(width * 4.0F));
      return (RenderType)OUTLINES.computeIfAbsent(key, (k) -> {
         return create("eyeofender_outline_" + k, DefaultVertexFormat.POSITION_COLOR_NORMAL, Mode.LINES, 256, false, false, CompositeState.builder().setShaderState(RENDERTYPE_LINES_SHADER).setLineState(new RenderStateShard.LineStateShard(OptionalDouble.of((double)k / 4.0))).setLayeringState(VIEW_OFFSET_Z_LAYERING).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setOutputState(ITEM_ENTITY_TARGET).setWriteMaskState(COLOR_DEPTH_WRITE).setCullState(NO_CULL).createCompositeState(false));
      });
   }

   static {
      BAR = create("eyeofender_bar", DefaultVertexFormat.POSITION_COLOR, Mode.QUADS, 256, false, true, CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
   }
}
