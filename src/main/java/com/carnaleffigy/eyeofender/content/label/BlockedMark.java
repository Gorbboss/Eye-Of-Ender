package com.carnaleffigy.eyeofender.content.label;

import com.carnaleffigy.eyeofender.foundation.render.HudColors;
import net.minecraft.client.gui.GuiGraphics;

public final class BlockedMark {
   private BlockedMark() {
   }

   public static void draw(GuiGraphics var0, int var1, int var2, float var3) {
      int var4 = var1 + 5;
      int var5 = var2 + 4;
      int var6 = HudColors.argb(0, var3 * 0.6F);
      int var7 = HudColors.argb(16777215, var3);

      int var9;
      for(var9 = 0; var9 < 5; ++var9) {
         var0.fill(var4 + var9 + 1, var5 + var9 + 1, var4 + var9 + 2, var5 + var9 + 2, var6);
         var0.fill(var4 + 4 - var9 + 1, var5 + var9 + 1, var4 + 4 - var9 + 2, var5 + var9 + 2, var6);
      }

      for(var9 = 0; var9 < 5; ++var9) {
         var0.fill(var4 + var9, var5 + var9, var4 + var9 + 1, var5 + var9 + 1, var7);
         var0.fill(var4 + 4 - var9, var5 + var9, var4 + 4 - var9 + 1, var5 + var9 + 1, var7);
      }

   }
}
