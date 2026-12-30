package com.carnaleffigy.eyeofender.mixin.nameplates;

import com.carnaleffigy.eyeofender.content.nameplates.Nameplates;
import net.minecraft.client.renderer.entity.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(
   value = {EntityRenderer.class},
   priority = 2000
)
public abstract class EntityRendererMixin {
   @ModifyArg(
      method = {"renderNameTag"},
      index = 8,
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/gui/Font;drawInBatch(Lnet/minecraft/network/chat/Component;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I"
)
   )
   private int eye_of_ender$noBackground(int background) {
      return Nameplates.background(background);
   }

   @ModifyArg(
      method = {"renderNameTag"},
      index = 9,
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/gui/Font;drawInBatch(Lnet/minecraft/network/chat/Component;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I"
)
   )
   private int eye_of_ender$fullBright(int light) {
      return Nameplates.light(light);
   }

   @ModifyArg(
      method = {"renderNameTag"},
      index = 4,
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/gui/Font;drawInBatch(Lnet/minecraft/network/chat/Component;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I"
)
   )
   private boolean eye_of_ender$shadow(boolean shadow) {
      return Nameplates.shadow(shadow);
   }
}
