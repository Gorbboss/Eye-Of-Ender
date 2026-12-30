package com.carnaleffigy.eyeofender.content.mobs;

import com.carnaleffigy.eyeofender.content.requirements.HudElement;
import com.carnaleffigy.eyeofender.foundation.anim.Motion;
import com.carnaleffigy.eyeofender.foundation.render.EoeRenderTypes;
import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.Tags.EntityTypes;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;

public final class MobBars {
   private static final float SCALE = 0.025F;
   private static final float LIFT = 0.38F;
   private static final float NAMED_LIFT = 0.2F;
   private static final Map<Integer, Bar> BARS = new HashMap();
   private static final Map<Integer, Long> STRUCK = new HashMap();
   private static final Set<String> BOSS_NAMES = new HashSet();
   private static long bossNamesAt;
   private static long purgeAt;
   private static Field bossEvents;
   private static boolean bossBroken;

   private MobBars() {
   }

   public static void onRenderLevel(RenderLevelStageEvent event) {
      try {
         Minecraft mc = Minecraft.getInstance();
         if ((Boolean)WidgetConfig.MOB_BARS.get() && HudElement.MOB_HEALTH.met() && !mc.options.hideGui && mc.player != null && mc.level != null) {
            Vec3 cam = event.getCamera().getPosition();
            MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
            VertexConsumer vc = buffers.getBuffer(EoeRenderTypes.bar());
            Iterator var5 = mc.level.entitiesForRendering().iterator();

            while(true) {
               if (!var5.hasNext()) {
                  buffers.endBatch(EoeRenderTypes.bar());
                  break;
               }

               Entity entity = (Entity)var5.next();
               if (entity instanceof LivingEntity) {
                  LivingEntity e = (LivingEntity)entity;
                  if (isRendered(mc, e, event.getFrustum(), cam)) {
                     drawFor(event.getPoseStack(), vc, mc, e, cam, event.getPartialTick().getGameTimeDeltaPartialTick(false));
                  }
               }
            }
         }

         purge();
      } catch (Throwable var8) {
      }

   }

   public static void onAttack(AttackEntityEvent event) {
      Minecraft mc = Minecraft.getInstance();
      if (event.getEntity() == mc.player && event.getTarget() instanceof LivingEntity) {
         long linger = Math.round((Double)WidgetConfig.MOB_BAR_LINGER.get() * 1000.0);
         STRUCK.put(event.getTarget().getId(), System.currentTimeMillis() + linger);
      }

   }

   private static boolean wanted(Minecraft mc, LivingEntity e) {
      if (!(Boolean)WidgetConfig.MOB_BAR_ON_AIM.get()) {
         return true;
      } else {
         HitResult var3 = mc.hitResult;
         if (var3 instanceof EntityHitResult) {
            EntityHitResult hit = (EntityHitResult)var3;
            if (hit.getType() == Type.ENTITY && hit.getEntity() == e) {
               return true;
            }
         }

         Long until = (Long)STRUCK.get(e.getId());
         return until != null && until > System.currentTimeMillis();
      }
   }

   private static boolean isRendered(Minecraft mc, LivingEntity e, Frustum frustum, Vec3 cam) {
      return shows(mc, e) && mc.getEntityRenderDispatcher().shouldRender(e, frustum, cam.x, cam.y, cam.z);
   }

   private static void drawFor(PoseStack pose, VertexConsumer vc, Minecraft mc, LivingEntity e, Vec3 cam, float partialTick) {
      Entity viewer = mc.getCameraEntity() == null ? mc.player : mc.getCameraEntity();
      double range = (Double)WidgetConfig.MOB_BAR_RANGE.get();
      double d = Math.sqrt(e.distanceToSqr((Entity)viewer));
      if (!(d > range)) {
         Bar bar = (Bar)BARS.computeIfAbsent(e.getId(), (id) -> {
            return new Bar();
         });
         float dt = bar.clock.tick();
         bar.seenAt = System.currentTimeMillis();
         bar.trail.update(e.getHealth() / Math.max(1.0F, e.getMaxHealth()), dt);
         boolean hurt = e.getHealth() < e.getMaxHealth();
         bar.fade.set(e.isAlive() && wanted(mc, e) && (hurt || !(Boolean)WidgetConfig.MOB_BAR_ONLY_DAMAGED.get()));
         float edge = Motion.clamp01((float)((range - d) / 6.0));
         float a = bar.fade.eased() * Motion.out(edge);
         if (!(a <= 0.01F)) {
            pose.pushPose();
            pose.translate(Mth.lerp((double)partialTick, e.xo, e.getX()) - cam.x, Mth.lerp((double)partialTick, e.yo, e.getY()) - cam.y, Mth.lerp((double)partialTick, e.zo, e.getZ()) - cam.z);
            draw(pose, vc, mc, e, bar, a, partialTick);
            pose.popPose();
         }
      }
   }

   private static boolean shows(Minecraft mc, LivingEntity e) {
      if (!(e instanceof ArmorStand) && e != mc.getCameraEntity() && e != mc.player) {
         if (e instanceof Player) {
            return (Boolean)WidgetConfig.MOB_BAR_PLAYERS.get();
         } else if (e.isInvisibleTo(mc.player) || e.isPassenger() && e.getVehicle() == mc.player) {
            return false;
         } else if (!(e instanceof EnderDragon) && !(e instanceof WitherBoss) && !e.getType().is(EntityTypes.BOSSES)) {
            if (!(e instanceof Enemy ? (Boolean)WidgetConfig.MOB_BAR_HOSTILE.get() : (Boolean)WidgetConfig.MOB_BAR_PASSIVE.get())) {
               return false;
            } else {
               return !bossNames(mc).contains(e.getDisplayName().getString());
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static Set<String> bossNames(Minecraft mc) {
      long now = System.currentTimeMillis();
      if (now - bossNamesAt > 250L && !bossBroken) {
         bossNamesAt = now;
         BOSS_NAMES.clear();

         try {
            if (bossEvents == null) {
               try {
                  bossEvents = BossHealthOverlay.class.getDeclaredField("events");
               } catch (NoSuchFieldException var6) {
                  bossEvents = BossHealthOverlay.class.getDeclaredField("events");
               }

               bossEvents.setAccessible(true);
            }

            Iterator var3 = ((Map)bossEvents.get(mc.gui.getBossOverlay())).values().iterator();

            while(var3.hasNext()) {
               Object o = var3.next();
               if (o instanceof BossEvent) {
                  BossEvent b = (BossEvent)o;
                  BOSS_NAMES.add(b.getName().getString());
               }
            }
         } catch (Throwable var7) {
            bossBroken = true;
         }
      }

      return BOSS_NAMES;
   }

   private static void draw(PoseStack pose, VertexConsumer vc, Minecraft mc, LivingEntity e, Bar bar, float a, float partialTick) {
      float lift = (!e.hasCustomName() && !(e instanceof Player) ? 0.38F : 0.2F) + ((Double)WidgetConfig.MOB_BAR_LIFT.get()).floatValue();
      BarArt.Style style = new BarArt.Style(((Double)WidgetConfig.MOB_BAR_WIDTH.get()).floatValue(), ((Double)WidgetConfig.MOB_BAR_THICKNESS.get()).floatValue(), (Boolean)WidgetConfig.MOB_BAR_TRAIL.get());
      pose.pushPose();
      pose.translate(0.0F, e.getBbHeight() + lift, 0.0F);
      pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
      pose.scale(-0.025F, -0.025F, 0.025F);
      BarArt.draw(vc, pose.last().pose(), bar.trail, Motion.out(bar.fade.value()), a, style);
      pose.popPose();
   }

   private static void purge() {
      long now = System.currentTimeMillis();
      if (now - purgeAt > 1000L) {
         purgeAt = now;
         Iterator<Bar> it = BARS.values().iterator();

         while(it.hasNext()) {
            if (now - ((Bar)it.next()).seenAt > 3000L) {
               it.remove();
            }
         }

         STRUCK.values().removeIf((until) -> {
            return until < now;
         });
      }

   }

   private static final class Bar {
      final HealthTrail trail = new HealthTrail();
      final Motion.Fade fade = new Motion.Fade(260.0F, 260.0F);
      final Motion.Clock clock = new Motion.Clock();
      long seenAt;
   }
}
