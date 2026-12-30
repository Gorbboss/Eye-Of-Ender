package com.carnaleffigy.eyeofender.content.layout;

import javax.annotation.Nullable;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

public final class LayoutKey {
   @Nullable
   private static KeyMapping editLayout;

   private LayoutKey() {
   }

   public static void register(RegisterKeyMappingsEvent event) {
      editLayout = new KeyMapping("key.eyeofender.edit_layout", -1, "key.categories.eyeofender");
      event.register(editLayout);
   }

   public static void tick(Minecraft minecraft) {
      if (editLayout != null) {
         while(editLayout.consumeClick()) {
            if (minecraft.screen == null) {
               minecraft.setScreen(new LayoutEditorScreen((Screen)null));
            }
         }

      }
   }
}
