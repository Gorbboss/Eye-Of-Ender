package com.carnaleffigy.eyeofender.content.widgets;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public interface Placeable {
   Component title();

   boolean enabled();

   void toggle();

   float[] box(Font var1, int var2, int var3);

   float[] frame(Font var1, int var2, int var3);

   void moveTo(float var1, float var2, Font var3, int var4, int var5);

   void restore();

   void preview(GuiGraphics var1, Font var2, int var3, int var4, float var5);

   default void prepare() {
   }
}
