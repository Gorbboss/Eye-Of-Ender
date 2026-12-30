package com.carnaleffigy.eyeofender.content.widgets;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;

public abstract class PinnedElement implements Placeable {
   private static final int EDGE = 2;
   private static final int FRAME = 2;
   private final String id;
   private final ModConfigSpec.BooleanValue enabled;
   private final ModConfigSpec.DoubleValue offsetX;
   private final ModConfigSpec.DoubleValue offsetY;

   protected PinnedElement(String id, ModConfigSpec.BooleanValue enabled, ModConfigSpec.DoubleValue offsetX, ModConfigSpec.DoubleValue offsetY) {
      this.id = id;
      this.enabled = enabled;
      this.offsetX = offsetX;
      this.offsetY = offsetY;
   }

   protected abstract float[] home(Font var1, int var2, int var3);

   public Component title() {
      return Component.translatable("eyeofender.widget." + this.id);
   }

   public boolean enabled() {
      return (Boolean)this.enabled.get();
   }

   public void toggle() {
      this.enabled.set(!this.enabled());
   }

   public boolean moved() {
      return Math.round((Double)this.offsetX.get()) != 0L || Math.round((Double)this.offsetY.get()) != 0L;
   }

   public int[] shift(Font font, int screenW, int screenH) {
      float[] home = this.home(font, screenW, screenH);
      float[] placed = this.box(font, screenW, screenH);
      return new int[]{Math.round(placed[0] - home[0]), Math.round(placed[1] - home[1])};
   }

   public float[] box(Font font, int screenW, int screenH) {
      float[] home = this.home(font, screenW, screenH);
      float x = WidgetRenderer.clamp(home[0] + (float)Math.round((Double)this.offsetX.get()), 2.0F, (float)screenW - home[2] - 2.0F);
      float y = WidgetRenderer.clamp(home[1] + (float)Math.round((Double)this.offsetY.get()), 2.0F, (float)screenH - home[3] - 2.0F);
      return new float[]{x, y, home[2], home[3]};
   }

   public float[] frame(Font font, int screenW, int screenH) {
      float[] b = this.box(font, screenW, screenH);
      return new float[]{b[0] - 2.0F, b[1] - 2.0F, b[0] + b[2] + 2.0F, b[1] + b[3] + 2.0F};
   }

   public void moveTo(float x, float y, Font font, int screenW, int screenH) {
      float[] home = this.home(font, screenW, screenH);
      this.offsetX.set((double)Math.round(x - home[0]));
      this.offsetY.set((double)Math.round(y - home[1]));
   }

   public void restore() {
      this.offsetX.set(0.0);
      this.offsetY.set(0.0);
   }
}
