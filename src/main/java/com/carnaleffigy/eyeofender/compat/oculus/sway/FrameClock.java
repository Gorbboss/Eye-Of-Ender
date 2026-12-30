package com.carnaleffigy.eyeofender.compat.oculus.sway;

import com.carnaleffigy.eyeofender.compat.oculus.IrisLink;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

final class FrameClock {
   private static final double WALK_RANGE = 30000.0;
   private final Smoothed wetness = new Smoothed(600.0F, 200.0F);
   private final Smoothed rainFactor = new Smoothed(3.0F, 3.0F);
   private final Smoothed snowy = new Smoothed(20.0F, 10.0F);
   private final Smoothed eyeLight = new Smoothed(5.0F, 5.0F);
   private long lastNanos;

   static double shift(double value) {
      return Math.abs(value) > 30000.0 ? -(value - value % 30000.0) : 0.0;
   }

   SwayFrame frame(Minecraft mc, ClientLevel level, IrisLink iris) {
      long now = System.nanoTime();
      float seconds = this.lastNanos == 0L ? 0.0F : Math.min(1.0F, (float)(now - this.lastNanos) / 1.0E9F);
      this.lastNanos = now;
      float partial = mc.getTimer().getGameTimeDeltaPartialTick(false);
      Camera camera = mc.gameRenderer.getMainCamera();
      Vec3 cam = camera.getPosition();
      Vector3f look = camera.getLookVector();
      Entity viewer = mc.getCameraEntity() == null ? mc.player : mc.getCameraEntity();
      Vec3 eye = viewer == null ? cam : ((Entity)viewer).getEyePosition(partial);
      BlockPos eyeBlock = BlockPos.containing(eye);
      BlockPos feet = viewer == null ? eyeBlock : ((Entity)viewer).blockPosition();
      float rain = Math.max(0.0F, Math.min(1.0F, level.getRainLevel(partial)));
      boolean snowing = ((Biome)level.getBiome(feet).value()).getPrecipitationAt(feet) == Precipitation.SNOW;
      long dayTime = level.getDayTime();
      return new SwayFrame(iris.frameTimeCounter(), (int)(dayTime % 24000L), dayTime / 24000L, rain, this.wetness.update(rain, seconds), this.rainFactor.update(rain, seconds), this.snowy.update(snowing ? 1.0F : 0.0F, seconds), this.eyeLight.update((float)level.getBrightness(LightLayer.SKY, eyeBlock) * 16.0F / 240.0F, seconds), level.dimension() == Level.OVERWORLD, level.dimension() == Level.NETHER, cam.x + shift(cam.x), cam.y, cam.z + shift(cam.z), (double)look.x(), (double)look.y(), (double)look.z(), eye.x, eye.y, eye.z);
   }
}
