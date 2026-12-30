package com.carnaleffigy.eyeofender.content.widgets;

import com.carnaleffigy.eyeofender.content.label.PixelIcons;
import com.carnaleffigy.eyeofender.foundation.render.HudColors;
import net.minecraft.client.gui.GuiGraphics;

public final class WidgetIcons {
   static final String[] SUN = new String[]{"....#.....", ".#.....#..", "...###....", "..#####...", "#.#####.#.", "..#####...", "...###....", ".#.....#..", "....#....."};
   static final String[] PAW = new String[]{"..##.##...", "..##.##...", "#.......#.", "##.....##.", "...###....", "..#####...", ".#######..", ".###.###..", ".........."};
   static final String[] HORSE = new String[]{"...+#.....", "..####....", ".######...", "##.####...", "#######...", ".##.####..", "....####..", "....####..", "....####.."};
   static final String[] NO_SIGNAL = new String[]{"..####....", ".#....#...", "......#...", ".....#....", "....#.....", "....#.....", "..........", "....#.....", ".........."};

   private WidgetIcons() {
   }

   static void sprite(GuiGraphics var0, String[] var1, int var2, int var3, float var4) {
      PixelIcons.sprite(var0, var1, var2, var3, 16777215, var4);
   }

   static void moon(GuiGraphics var0, int var1, int var2, int var3, float var4) {
      float var5 = var3 <= 4 ? 1.0F - (float)var3 / 4.0F : (float)(var3 - 4) / 4.0F;
      boolean var6 = var3 >= 5;
      int var7 = HudColors.argb(16777215, var4);
      int var8 = HudColors.argb(16777215, var4 * 0.18F);

      for(int var9 = 0; var9 < 9; ++var9) {
         for(int var10 = 0; var10 < 9; ++var10) {
            float var11 = (float)var10 - 4.0F;
            float var12 = (float)var9 - 4.0F;
            if (!(var11 * var11 + var12 * var12 > 20.5F)) {
               float var13 = (float)Math.sqrt((double)Math.max(0.0F, 20.5F - var12 * var12));
               float var14 = var13 * (1.0F - 2.0F * var5);
               float var15 = var6 ? -var11 : var11;
               boolean var16 = var15 <= -var14 + 0.25F || var5 >= 0.999F;
               if (var5 <= 0.001F) {
                  var16 = false;
               }

               var0.fill(var1 + var10, var2 + var9, var1 + var10 + 1, var2 + var9 + 1, var16 ? var7 : var8);
            }
         }
      }

   }
}
