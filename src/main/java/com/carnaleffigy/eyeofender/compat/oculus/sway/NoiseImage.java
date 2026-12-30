package com.carnaleffigy.eyeofender.compat.oculus.sway;

import com.carnaleffigy.eyeofender.compat.oculus.PackFiles;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Path;
import javax.annotation.Nullable;
import org.slf4j.Logger;

public final class NoiseImage {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final int width;
   private final int height;
   private final float[] red;
   private final float[] green;

   private NoiseImage(int width, int height, float[] red, float[] green) {
      this.width = width;
      this.height = height;
      this.red = red;
      this.green = green;
   }

   @Nullable
   public static NoiseImage load(Path pack, String inShaders) {
      byte[] bytes = PackFiles.read(pack, inShaders);
      if (bytes == null) {
         return null;
      } else {
         try {
            NativeImage image = NativeImage.read(new ByteArrayInputStream(bytes));

            NoiseImage var14;
            try {
               int w = image.getWidth();
               int h = image.getHeight();
               float[] red = new float[w * h];
               float[] green = new float[w * h];
               int y = 0;

               while(true) {
                  if (y >= h) {
                     var14 = new NoiseImage(w, h, red, green);
                     break;
                  }

                  for(int x = 0; x < w; ++x) {
                     int abgr = image.getPixelRGBA(x, y);
                     red[y * w + x] = (float)(abgr & 255) / 255.0F;
                     green[y * w + x] = (float)(abgr >> 8 & 255) / 255.0F;
                  }

                  ++y;
               }
            } catch (Throwable var12) {
               if (image != null) {
                  try {
                     image.close();
                  } catch (Throwable var11) {
                     var12.addSuppressed(var11);
                  }
               }

               throw var12;
            }

            if (image != null) {
               image.close();
            }

            return var14;
         } catch (RuntimeException | IOException var13) {
            LOGGER.warn("Could not decode {} from the shader pack", inShaders, var13);
            return null;
         }
      }
   }

   public float red(double u, double v) {
      return this.sample(this.red, u, v);
   }

   public float green(double u, double v) {
      return this.sample(this.green, u, v);
   }

   private float sample(float[] channel, double u, double v) {
      double x = u * (double)this.width - 0.5;
      double y = v * (double)this.height - 0.5;
      double fx = Math.floor(x);
      double fy = Math.floor(y);
      float tx = (float)(x - fx);
      float ty = (float)(y - fy);
      int x0 = Math.floorMod((long)fx, this.width);
      int y0 = Math.floorMod((long)fy, this.height);
      int x1 = (x0 + 1) % this.width;
      int y1 = (y0 + 1) % this.height;
      float top = Glsl.mix(channel[y0 * this.width + x0], channel[y0 * this.width + x1], tx);
      float bottom = Glsl.mix(channel[y1 * this.width + x0], channel[y1 * this.width + x1], tx);
      return Glsl.mix(top, bottom, ty);
   }
}
