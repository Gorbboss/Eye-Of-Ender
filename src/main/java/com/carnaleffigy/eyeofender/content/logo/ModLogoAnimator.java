package com.carnaleffigy.eyeofender.content.logo;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.ModListScreen;
import net.neoforged.neoforge.client.gui.widget.ModListWidget;


public final class ModLogoAnimator {
   private static final ResourceLocation FRAMES = ResourceLocation.fromNamespaceAndPath("eye_of_ender", "textures/gui/logo_anim.png");
   private static final int FRAME_MILLIS = 100;
   private static boolean broken;
   private static NativeImage strip;
   private static Field selectedField;
   private static Field infoField;
   private static Field logoPathField;
   private static DynamicTexture lastTexture;
   private static int lastFrame = -1;

   private ModLogoAnimator() {
   }

   public static void onRender(ScreenEvent.Render.Pre event) {
      if (!broken) {
         Screen var2 = event.getScreen();
         if (var2 instanceof ModListScreen) {
            ModListScreen screen = (ModListScreen)var2;

            try {
               DynamicTexture logo = ourLogo(screen);
               if (logo != null && logo.getPixels() != null) {
                  NativeImage frames = frames();
                  NativeImage pixels = logo.getPixels();
                  int size = frames.getWidth();
                  if (pixels.getWidth() == size && pixels.getHeight() == size && frames.getHeight() % size == 0) {
                     int count = frames.getHeight() / size;
                     int frame = (int)(System.currentTimeMillis() / 100L % (long)count);
                     if (frame == lastFrame && logo == lastTexture) {
                        return;
                     }

                     for(int y = 0; y < size; ++y) {
                        for(int x = 0; x < size; ++x) {
                           pixels.setPixelRGBA(x, y, frames.getPixelRGBA(x, frame * size + y));
                        }
                     }

                     logo.upload();
                     lastFrame = frame;
                     lastTexture = logo;
                     return;
                  }

                  return;
               }

               return;
            } catch (Exception | LinkageError var10) {
               broken = true;
            }
         }
      }

   }

   private static DynamicTexture ourLogo(ModListScreen screen) throws ReflectiveOperationException {
      if (selectedField == null) {
         selectedField = ModListScreen.class.getDeclaredField("selected");
         selectedField.setAccessible(true);
         infoField = ModListScreen.class.getDeclaredField("modInfo");
         infoField.setAccessible(true);
      }

      Object info = selectedField.get(screen);
      if (info instanceof ModListWidget.ModEntry entry) {
         if ("eye_of_ender".equals(entry.getInfo().getModId())) {
            info = infoField.get(screen);
            if (info == null) {
               return null;
            }

            if (logoPathField == null) {
               logoPathField = info.getClass().getDeclaredField("logoPath");
               logoPathField.setAccessible(true);
            }

            Object var4 = logoPathField.get(info);
            if (var4 instanceof ResourceLocation) {
               ResourceLocation location = (ResourceLocation)var4;
               AbstractTexture var5 = Minecraft.getInstance().getTextureManager().getTexture(location, (AbstractTexture)null);
               DynamicTexture var10000;
               if (var5 instanceof DynamicTexture) {
                  DynamicTexture dynamic = (DynamicTexture)var5;
                  var10000 = dynamic;
               } else {
                  var10000 = null;
               }

               return var10000;
            }

            return null;
         }
      }

      return null;
   }

   private static NativeImage frames() throws Exception {
      if (strip == null) {
         Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(FRAMES);
         if (resource.isEmpty()) {
            throw new IllegalStateException("missing " + String.valueOf(FRAMES));
         }

         InputStream in = ((Resource)resource.get()).open();

         try {
            strip = NativeImage.read(in);
         } catch (Throwable var5) {
            if (in != null) {
               try {
                  in.close();
               } catch (Throwable var4) {
                  var5.addSuppressed(var4);
               }
            }

            throw var5;
         }

         if (in != null) {
            in.close();
         }
      }

      return strip;
   }
}
