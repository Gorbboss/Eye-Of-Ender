package com.carnaleffigy.eyeofender.compat.oculus.sway;

import com.carnaleffigy.eyeofender.compat.oculus.IrisLink;
import com.carnaleffigy.eyeofender.compat.oculus.PackOptions;
import com.carnaleffigy.eyeofender.content.outline.OutlineSway;
import com.mojang.logging.LogUtils;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import org.slf4j.Logger;

public final class FoliageSway implements OutlineSway {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final float NUDGE = 0.01F;
   private final FrameClock clock = new FrameClock();
   private final float[] low = new float[3];
   private final float[] high = new float[3];
   @Nullable
   private IrisLink iris;
   private boolean linked;
   @Nullable
   private Object pack;
   @Nullable
   private PackSway sway;

   public float[] apply(BlockPos pos, Direction face, float[] edges) {
      Minecraft mc = Minecraft.getInstance();
      ClientLevel level = mc.level;
      IrisLink link = this.link();
      if (level != null && link != null && link.shadersOn()) {
         PackSway active = this.active(link);
         if (active == null) {
            return edges;
         } else {
            SwayFrame frame = this.clock.frame(mc, level, link);
            double shiftX = FrameClock.shift(mc.gameRenderer.getMainCamera().getPosition().x);
            double shiftZ = FrameClock.shift(mc.gameRenderer.getMainCamera().getPosition().z);
            Map<?, ?> ids = link.blockIds();
            Map<Long, Cell> cells = new HashMap();
            float[] out = (float[])edges.clone();

            for(int i = 0; i + 2 < edges.length; i += 3) {
               BlockPos at = pos.offset(cell(edges[i]), cell(edges[i + 1]), cell(edges[i + 2]));
               Cell c = (Cell)cells.computeIfAbsent(at.asLong(), (key) -> {
                  return read(level, at, face, ids);
               });
               if (active.moves(c.id())) {
                  double x = (double)((float)pos.getX() + edges[i]) + shiftX;
                  double y = (double)((float)pos.getY() + edges[i + 1]);
                  double z = (double)((float)pos.getZ() + edges[i + 2]) + shiftZ;
                  this.displace(active, frame, c, at.getY(), x, y, z);
                  float t = active.rigid(c.id()) ? 0.0F : Mth.clamp((float)(y - (double)at.getY()), 0.0F, 1.0F);
                  out[i] += Mth.lerp(t, this.low[0], this.high[0]);
                  out[i + 1] += Mth.lerp(t, this.low[1], this.high[1]);
                  out[i + 2] += Mth.lerp(t, this.low[2], this.high[2]);
               }
            }

            return out;
         }
      } else {
         return edges;
      }
   }

   private void displace(PackSway active, SwayFrame frame, Cell c, int floor, double x, double y, double z) {
      Arrays.fill(this.low, 0.0F);
      Arrays.fill(this.high, 0.0F);
      if (active.rigid(c.id())) {
         active.offset(frame, c.id(), c.sky(), x, y, z, false, this.low);
      } else {
         active.offset(frame, c.id(), c.sky(), x, (double)floor, z, false, this.low);
         active.offset(frame, c.id(), c.sky(), x, (double)floor + 1.0, z, true, this.high);
      }
   }

   private static int cell(float local) {
      return Mth.floor(local + (0.5F - local) * 0.01F);
   }

   private static Cell read(ClientLevel level, BlockPos at, Direction face, Map<?, ?> ids) {
      int sky = level.getBrightness(LightLayer.SKY, at);
      if (face != null) {
         sky = Math.max(sky, level.getBrightness(LightLayer.SKY, at.relative(face)));
      }

      return new Cell(IrisLink.blockId(ids, level.getBlockState(at)), sky);
   }

   @Nullable
   private IrisLink link() {
      if (!this.linked) {
         this.linked = true;
         this.iris = IrisLink.get();
      }

      return this.iris;
   }

   @Nullable
   private PackSway active(IrisLink link) {
      Object current = link.pack();
      if (current != this.pack) {
         this.pack = current;
         String name = link.packName();
         this.sway = current == null ? null : SupportedPacks.of(name, new PackOptions(current), link.packFile());
         if (current != null) {
            LOGGER.info("Outline foliage sway for shader pack {}: {}", name, this.sway == null ? "unsupported" : "on");
         }
      }

      return this.sway;
   }

   private static record Cell(int id, int sky) {
      private Cell(int id, int sky) {
         this.id = id;
         this.sky = sky;
      }

      public int id() {
         return this.id;
      }

      public int sky() {
         return this.sky;
      }
   }
}
