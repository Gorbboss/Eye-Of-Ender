package com.carnaleffigy.eyeofender.content.outline;

import com.carnaleffigy.eyeofender.content.label.Focus;
import com.carnaleffigy.eyeofender.content.label.Portals;
import com.carnaleffigy.eyeofender.content.requirements.HudElement;
import com.carnaleffigy.eyeofender.foundation.anim.Motion;
import com.carnaleffigy.eyeofender.foundation.render.EoeRenderTypes;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

public final class OutlineRenderer {
   private static final float OPACITY = 0.9F;
   private static final float LIFT = 0.0015F;
   private static final float FADE_IN_RATE = 5.0F;
   private static final float FADE_OUT_RATE = 7.0F;
   private static final float SWITCH_BELOW = 0.05F;
   private static final float GONE_BELOW = 0.002F;
   private static final Focus FOCUS = new Focus();
   private static final MultiBufferSource.BufferSource OWN_BUFFERS = MultiBufferSource.immediate(new com.mojang.blaze3d.vertex.ByteBufferBuilder(4096));
   private static OutlineSway sway;
   private static Target pending;
   private static Target shown;
   private static boolean live;
   private static float alpha;
   private static long lastNanos;

   private OutlineRenderer() {
   }

   public static void swayWith(OutlineSway follower) {
      sway = follower;
   }

   private static boolean enabled() {
      return (Boolean)EoeConfig.OUTLINE_ENABLED.get() && HudElement.OUTLINE.met();
   }

   public static void onHighlight(RenderHighlightEvent.Block event) {
      if (enabled()) {
         event.setCanceled(true);
         Minecraft mc = Minecraft.getInstance();
         ClientLevel level = mc.level;
         if (level != null) {
            pending = target(level, event.getTarget(), event.getCamera());
         }

      }
   }

   private static Target target(ClientLevel level, BlockHitResult hit, Camera camera) {
      BlockPos pos = hit.getBlockPos();
      BlockState state = level.getBlockState(pos);
      if (!state.isAir() && level.getWorldBorder().isWithinBounds(pos) && !Portals.isPortal(level, pos, state)) {
         VoxelShape shape = state.getShape(level, pos, CollisionContext.of(camera.getEntity()));
         if (shape.isEmpty()) {
            return null;
         } else {
            BlockPos partner = RealOutline.bedPartner(level, pos, state);
            if (partner != null) {
               return wholeBed(level, pos, state, shape, partner, camera);
            } else {
               AABB cube = RealOutline.cubeLike(shape);
               if (cube != null) {
                  return new Target(pos.immutable(), hit.getDirection(), face(cube, hit.getDirection()));
               } else {
                  float[] traced = (Boolean)EoeConfig.OUTLINE_REAL_SHAPE.get() ? RealOutline.of(state, pos) : ModelOutline.NONE;
                  if (traced.length <= 0) {
                     return new Target(pos.immutable(), (Direction)null, edgesOf(shape));
                  } else {
                     Vec3 offset = state.getOffset(level, pos);
                     float[] edges = (float[])traced.clone();

                     for(int i = 0; i + 5 < edges.length; i += 6) {
                        edges[i] += (float)offset.x;
                        edges[i + 1] += (float)offset.y;
                        edges[i + 2] += (float)offset.z;
                        edges[i + 3] += (float)offset.x;
                        edges[i + 4] += (float)offset.y;
                        edges[i + 5] += (float)offset.z;
                     }

                     return new Target(pos.immutable(), (Direction)null, edges);
                  }
               }
            }
         }
      } else {
         return null;
      }
   }

   private static Target wholeBed(ClientLevel level, BlockPos pos, BlockState state, VoxelShape shape, BlockPos partner, Camera camera) {
      BlockPos foot = RealOutline.isBedFoot(state) ? pos.immutable() : partner;
      VoxelShape own = shape.move((double)(pos.getX() - foot.getX()), 0.0, (double)(pos.getZ() - foot.getZ()));
      VoxelShape other = level.getBlockState(partner).getShape(level, partner, CollisionContext.of(camera.getEntity())).move((double)(partner.getX() - foot.getX()), 0.0, (double)(partner.getZ() - foot.getZ()));
      return new Target(foot, (Direction)null, edgesOf(Shapes.or(own, other)));
   }

   private static float[] edgesOf(VoxelShape shape) {
      List<float[]> found = new ArrayList();
      shape.forAllEdges((x1, y1, z1, x2, y2, z2) -> {
         found.add(new float[]{(float)x1, (float)y1, (float)z1, (float)x2, (float)y2, (float)z2});
      });
      float[] edges = new float[found.size() * 6];

      for(int i = 0; i < found.size(); ++i) {
         System.arraycopy(found.get(i), 0, edges, i * 6, 6);
      }

      return edges;
   }

   public static void onRenderLevel(RenderLevelStageEvent event) {
      long now = System.nanoTime();
      float dt = lastNanos == 0L ? 0.0F : Math.min(0.1F, (float)(now - lastNanos) / 1.0E9F);
      lastNanos = now;
      Target next = pending;
      pending = null;
      if (!enabled()) {
         shown = null;
         alpha = 0.0F;
      } else {
         follow(next, dt);
         if (shown != null) {
            draw(event, shown, Motion.inOut(alpha) * 0.9F);
         }

      }
   }

   private static void follow(Target next, float dt) {
      boolean settled = FOCUS.settledOn(next == null ? null : next.pos());
      if (next == null) {
         live = false;
      } else if (shown != null && next.pos().equals(shown.pos())) {
         shown = next;
         live = true;
      } else if (!settled || shown != null && !(alpha < 0.05F)) {
         live = false;
      } else {
         shown = next;
         live = true;
      }

      float rate = live ? 5.0F : 7.0F;
      alpha = Motion.clamp01(alpha + (live ? 1.0F : -1.0F) * dt * rate * Motion.speed());
      if (!live && alpha <= 0.002F) {
         shown = null;
      }

   }

   private static void draw(RenderLevelStageEvent event, Target target, float opacity) {
      if (!(opacity < 0.01F)) {
         Minecraft mc = Minecraft.getInstance();
         Vec3 cam = event.getCamera().getPosition();
         float ox = (float)((double)target.pos().getX() - cam.x);
         float oy = (float)((double)target.pos().getY() - cam.y);
         float oz = (float)((double)target.pos().getZ() - cam.z);
         float thickness = ((Double)EoeConfig.OUTLINE_THICKNESS.get()).floatValue();
         float width = Math.max(thickness, (float)mc.getWindow().getWidth() / 1920.0F * thickness);
         RenderType type = EoeRenderTypes.outline(width);
         VertexConsumer vc = OWN_BUFFERS.getBuffer(type);
         PoseStack.Pose pose = event.getPoseStack().last();
         float[] e = (Boolean)EoeConfig.OUTLINE_FOLLOW_FOLIAGE.get() ? sway.apply(target.pos(), target.face(), target.edges()) : target.edges();

         for(int i = 0; i + 5 < e.length; i += 6) {
            line(vc, pose, ox + e[i], oy + e[i + 1], oz + e[i + 2], ox + e[i + 3], oy + e[i + 4], oz + e[i + 5], opacity);
         }

         OWN_BUFFERS.endBatch(type);
      }
   }

   private static float[] face(AABB b, Direction dir) {
      float x0 = (float)b.minX;
      float x1 = (float)b.maxX;
      float y0 = (float)b.minY;
      float y1 = (float)b.maxY;
      float z0 = (float)b.minZ;
      float z1 = (float)b.maxZ;
      float[][] var10000;
      switch (dir) {
         case UP:
            var10000 = new float[][]{{x0, y1 + 0.0015F, z0}, {x1, y1 + 0.0015F, z0}, {x1, y1 + 0.0015F, z1}, {x0, y1 + 0.0015F, z1}};
            break;
         case DOWN:
            var10000 = new float[][]{{x0, y0 - 0.0015F, z0}, {x1, y0 - 0.0015F, z0}, {x1, y0 - 0.0015F, z1}, {x0, y0 - 0.0015F, z1}};
            break;
         case NORTH:
            var10000 = new float[][]{{x0, y0, z0 - 0.0015F}, {x1, y0, z0 - 0.0015F}, {x1, y1, z0 - 0.0015F}, {x0, y1, z0 - 0.0015F}};
            break;
         case SOUTH:
            var10000 = new float[][]{{x0, y0, z1 + 0.0015F}, {x1, y0, z1 + 0.0015F}, {x1, y1, z1 + 0.0015F}, {x0, y1, z1 + 0.0015F}};
            break;
         case WEST:
            var10000 = new float[][]{{x0 - 0.0015F, y0, z0}, {x0 - 0.0015F, y0, z1}, {x0 - 0.0015F, y1, z1}, {x0 - 0.0015F, y1, z0}};
            break;
         case EAST:
            var10000 = new float[][]{{x1 + 0.0015F, y0, z0}, {x1 + 0.0015F, y0, z1}, {x1 + 0.0015F, y1, z1}, {x1 + 0.0015F, y1, z0}};
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      float[][] c = var10000;
      float[] edges = new float[24];

      for(int i = 0; i < 4; ++i) {
         float[] a = c[i];
         float[] n = c[(i + 1) % 4];
         System.arraycopy(new float[]{a[0], a[1], a[2], n[0], n[1], n[2]}, 0, edges, i * 6, 6);
      }

      return edges;
   }

   private static void line(VertexConsumer vc, PoseStack.Pose pose, float ax, float ay, float az, float bx, float by, float bz, float opacity) {
      float dx = bx - ax;
      float dy = by - ay;
      float dz = bz - az;
      float len = (float)Math.sqrt((double)(dx * dx + dy * dy + dz * dz));
      if (!(len < 1.0E-6F)) {
         dx /= len;
         dy /= len;
         dz /= len;
         vc.addVertex(pose.pose(), ax, ay, az).setColor(1.0F, 1.0F, 1.0F, opacity).setNormal(pose, dx, dy, dz);
         vc.addVertex(pose.pose(), bx, by, bz).setColor(1.0F, 1.0F, 1.0F, opacity).setNormal(pose, dx, dy, dz);
      }

   }

   static {
      sway = OutlineSway.NONE;
   }

   private static record Target(BlockPos pos, Direction face, float[] edges) {
      private Target(BlockPos pos, Direction face, float[] edges) {
         this.pos = pos;
         this.face = face;
         this.edges = edges;
      }

      public BlockPos pos() {
         return this.pos;
      }

      @Nullable
      public Direction face() {
         return this.face;
      }

      public float[] edges() {
         return this.edges;
      }
   }
}
