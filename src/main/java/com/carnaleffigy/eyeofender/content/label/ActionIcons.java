package com.carnaleffigy.eyeofender.content.label;

import com.carnaleffigy.eyeofender.foundation.render.HudColors;
import net.minecraft.client.gui.GuiGraphics;

public final class ActionIcons {
   private static Kind override;
   static final String[] SWORD = new String[]{".............###", "............####", "...........#####", "..........#####.", ".........#####..", "........#####...", "..##...#####....", "..###.#####.....", "...#######......", "...######.......", "....####........", "...++####.......", "..+++.####......", "##++....##......", "###.............", "###............."};
   static final String[] PET_0 = new String[]{"................", "................", "................", "....######......", "...########.....", "..##########....", "..#.#.#.#.##....", "..#.#.#.#...+...", "...........++...", "..+++++++++++...", ".+++++++++++++..", ".++.+++++++.++..", ".+++++++++++++..", "..+++++#+++++...", "...+++#.#+++....", "....+++++++....."};
   static final String[] PET_1 = new String[]{"................", "................", "................", ".....######.....", "....########....", "...##########...", "...#.#.#.#.##...", "..+#.#.#.#..+...", "..+.........+...", "..+++++++++++...", ".++.+++++++.++..", ".+++++++++++++..", ".+++++++++++++..", "..+++++#+++++...", "...+++#.#+++....", "....+++++++....."};
   static final String[] PET_2 = new String[]{"................", "................", "................", "......######....", ".....########...", "....##########..", "....#.#.#.#.##..", "..+.#.#.#.#.....", "..++............", "..+++++++++++...", ".+++++++++++++..", ".++.+++++++.++..", ".+++++++++++++..", "..+++++#+++++...", "...+++#.#+++....", "....+++++++....."};
   static final String[][] BUCKET = new String[][]{{"..####..", ".#....#.", "#......#", "########", "#+#++++#", ".#++++#.", ".#++++#.", "..####.."}, {"..####..", ".#....#.", "#......#", "########", "#++++#+#", ".#++++#.", ".#++++#.", "..####.."}};

   public static void override(Kind kind) {
      override = kind;
   }

   private ActionIcons() {
   }

   public static boolean draw(GuiGraphics var0, Verb var1, int var2, int var3, boolean var4, long var5, int var7, float var8) {
      try {
         Kind var9 = override;
         if (var9 != null) {
            switch (var9) {
               case SWORD:
                  sword(var0, var2, var3, var4, var7, var8);
                  break;
               case TRADE:
                  sprite16(var0, MobIcons.TRADE, (float)var2, (float)var3, var7, var8);
                  break;
               case TAME:
                  int var10 = (int)(var5 / 260L % 4L);
                  sprite16(var0, var10 == 3 ? PET_1 : (var10 == 0 ? PET_0 : (var10 == 1 ? PET_1 : PET_2)), (float)(var2 + 1), (float)var3, var7, var8);
            }

            return true;
         }

         if (var1 == Verb.BUCKET) {
            PixelIcons.sprite(var0, BUCKET[var4 ? 1 : 0], var2 + 1, var3, var7, var8);
            return true;
         }
      } catch (Throwable var11) {
      }

      return false;
   }

   private static void sword(GuiGraphics var0, int var1, int var2, boolean var3, int var4, float var5) {
      if (!var3) {
         sprite16(var0, SWORD, (float)(var1 - 1), (float)(var2 - 1), var4, var5);
      } else {
         sprite16(var0, SWORD, (float)var1, (float)var2, var4, var5);
         int var6 = HudColors.argb(var4, var5 * 0.85F);
         int var7 = HudColors.argb(var4, var5 * 0.6F);
         var0.fill(var1 + 9, var2 + 3, var1 + 10, var2 + 5, var6);
         var0.fill(var1 + 8, var2 + 6, var1 + 9, var2 + 7, var7);
         var0.fill(var1 + 9, var2 + 1, var1 + 10, var2 + 2, var7);
      }

   }

   static void sprite16(GuiGraphics var0, String[] var1, float var2, float var3, int var4, float var5) {
      var0.pose().pushPose();
      var0.pose().translate(var2, var3, 0.0F);
      var0.pose().scale(0.5F, 0.5F, 1.0F);
      PixelIcons.sprite(var0, var1, 0, 0, var4, var5);
      var0.pose().popPose();
   }

   public static enum Kind {
      SWORD,
      TRADE,
      TAME;
   }
}
