package com.carnaleffigy.eyeofender.content.label;

import com.carnaleffigy.eyeofender.content.requirements.HudElement;
import com.carnaleffigy.eyeofender.foundation.anim.Motion;
import com.carnaleffigy.eyeofender.foundation.render.HudColors;
import com.carnaleffigy.eyeofender.foundation.render.Projection;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.math.Axis;
import java.util.Iterator;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;

public final class EyeHud {
   private static final int PAD = 5;
   private static final int GAP = 9;
   private static final int ROW_H = 11;
   private static final float MOD_SCALE = 0.75F;
   private static final float FADE_IN_RATE = 5.0F;
   private static final float FADE_OUT_RATE = 7.0F;
   private static final float FADE_DRIFT = 3.0F;
   private static final Focus FOCUS = new Focus();
   private static TargetInfo info;
   private static boolean live;
   private static float alpha;
   private static float pop = 1.0F;
   private static float sx;
   private static float sy;
   private static boolean placed;
   private static long lastNanos;
   private static final float[] P = new float[2];
   private static boolean reserveGlyph = true;
   private static BlockPos minePos;
   private static float mineProgress;
   private static float minePrev;

   public static void tick() {
      Minecraft mc = Minecraft.getInstance();
      tickMining(mc);
      TargetInfo next = null;
      if ((Boolean)EoeConfig.HUD_ENABLED.get() && HudElement.LABEL.met() && mc.player != null && mc.level != null && mc.screen == null && !mc.options.hideGui) {
         next = EntityTargets.resolve(mc);
      }

      boolean settled = FOCUS.settledOn(next == null ? null : next.key);
      if (next == null) {
         live = false;
      } else if (next.sameTarget(info)) {
         info = next;
         live = true;
      } else if (!settled) {
         live = false;
      } else {
         info = next;
         pop = 0.0F;
         placed = false;
         live = true;
      }

   }

   private static void tickMining(Minecraft mc) {
      boolean var10000;
      label33: {
         minePrev = mineProgress;
         if (mc.gameMode != null && mc.player != null && mc.level != null && !mc.player.getAbilities().instabuild && mc.gameMode.isDestroying() && mc.options.keyAttack.isDown()) {
            HitResult var3 = mc.hitResult;
            if (var3 instanceof BlockHitResult) {
               BlockHitResult bhr = (BlockHitResult)var3;
               if (mc.hitResult.getType() == Type.BLOCK) {
                  var10000 = true;
                  break label33;
               }
            }
         }

         var10000 = false;
      }

      boolean digging = var10000;
      if (!digging) {
         minePos = null;
         minePrev = 0.0F;
         mineProgress = 0.0F;
      } else {
         BlockPos pos = ((BlockHitResult)mc.hitResult).getBlockPos();
         if (!pos.equals(minePos)) {
            minePos = pos.immutable();
            minePrev = 0.0F;
            mineProgress = 0.0F;
         }

         BlockState state = mc.level.getBlockState(pos);
         mineProgress = Math.min(1.0F, mineProgress + state.getDestroyProgress(mc.player, mc.level, pos));
      }

   }

   public static void render(GuiGraphics g, float partialTick, int screenW, int screenH) {
      long now = System.nanoTime();
      float dt = lastNanos == 0L ? 0.0F : Math.min(0.1F, (float)(now - lastNanos) / 1.0E9F);
      lastNanos = now;
      if (info != null) {
         Minecraft mc = Minecraft.getInstance();
         float speed = (float)(double)EoeConfig.ANIMATION_SPEED.get();
         alpha = approach(alpha, live ? 1.0F : 0.0F, dt * (live ? 5.0F : 7.0F) * speed);
         pop = Math.min(1.0F, pop + dt * 4.5F * speed);
         if (!live && alpha <= 0.002F) {
            info = null;
            placed = false;
         } else if (!mc.options.hideGui && mc.level != null) {
            AABB box = info.box.box(partialTick);
            float minX = 3.4028235E38F;
            float maxX = -3.4028235E38F;
            float sumY = 0.0F;
            int seen = 0;
            double[][] corners = new double[][]{{box.minX, box.maxY, box.minZ}, {box.maxX, box.maxY, box.minZ}, {box.maxX, box.maxY, box.maxZ}, {box.minX, box.maxY, box.maxZ}};
            double[][] var15 = corners;
            int var16 = corners.length;

            for(int var17 = 0; var17 < var16; ++var17) {
               double[] c = var15[var17];
               if (Projection.project(c[0], c[1], c[2], (float)screenW, (float)screenH, P)) {
                  minX = Math.min(minX, P[0]);
                  maxX = Math.max(maxX, P[0]);
                  sumY += P[1];
                  ++seen;
               }
            }

            if (seen < 4 || minX > screenW || maxX < 0 || sumY < 0 || sumY > screenH * seen) {
               // The top of a close target may be behind the near plane.
               var hit = mc.hitResult;
               var point = hit == null ? box.getCenter() : hit.getLocation();
               if (!Projection.project(point.x, point.y, point.z, screenW, screenH, P)
                     || P[0] < 0 || P[0] > screenW || P[1] < 0 || P[1] > screenH) {
                  P[0] = screenW * 0.5F;
                  P[1] = screenH * 0.5F;
               }

               minX = maxX = P[0];
               sumY = P[1];
               seen = 1;
            }

            float anchorY = sumY / (float)seen;
            Font font = mc.font;
            float scale = (float)(double)EoeConfig.HUD_SCALE.get();
            int w = measureWidth(font);
            int h = measureHeight();
            scale = Math.min(scale, Math.min((screenW - 4f) / (w + 8f), (screenH - 4f) / (h + 6f)));
            float W = (float)w * scale;
            float H = (float)h * scale;
            boolean right = true;
            float tx = maxX + 9.0F;
            if (tx + W > (float)(screenW - 4)) {
               right = false;
               tx = minX - 9.0F - W;
            }

            tx = clamp(tx, 4.0F, (float)screenW - W - 4.0F);
            float ty = clamp(anchorY - 4.0F * scale, 4.0F, (float)screenH - H - 4.0F);
            float ease;
            if (!placed) {
               sx = tx;
               sy = ty;
               placed = true;
            } else {
               ease = 1.0F - (float)Math.exp((double)(-dt * 16.0F * speed));
               sx += (tx - sx) * ease;
               sy += (ty - sy) * ease;
            }

            ease = Motion.out(pop);
            float slide = (1.0F - Motion.pop(pop)) * 6.0F * (right ? -1.0F : 1.0F);
            float a = Motion.inOut(alpha) * (0.15F + 0.85F * ease);
            if (!(a < 0.02F)) {
               float drawX = clamp(sx + slide, 2 + 3 * scale, screenW - W - 2 - 4 * scale);
               float drawY = sy + (live ? 0.0F : (1.0F - alpha) * 3.0F * scale);
               drawY = clamp(drawY, 2 + 3 * scale, screenH - H - 2 - 3 * scale);
               if ((Boolean)EoeConfig.SHOW_CONNECTOR.get()) {
                  int ax = Math.round(clamp(right ? maxX : minX, 1.0F, (float)(screenW - 2)));
                  int ay = Math.round(clamp(anchorY, 1.0F, (float)(screenH - 2)));
                  int bx = Math.round(right ? drawX - 2.0F : drawX + W + 1.0F);
                  int by = Math.round(drawY + 4.0F * scale);
                  g.fill(ax - 1, ay - 1, ax + 1, ay + 1, HudColors.argb(16777215, a * 0.9F));
                  line(g, ax, ay, bx, by, HudColors.argb(16777215, a * 0.35F));
               }

               g.pose().pushPose();
               g.pose().translate(drawX, drawY, 0.0F);
               g.pose().scale(scale, scale, 1.0F);
               drawLabel(g, font, w, h, a, partialTick);
               g.pose().popPose();
            }
         }
      }

   }

   private static void drawLabel(GuiGraphics g, Font font, int w, int h, float a, float partialTick) {
      double bg = (Double)EoeConfig.BACKGROUND_OPACITY.get();
      if (bg > 0.001) {
         g.fill(-3, -3, w + 4, h + 3, HudColors.argb(0, (float)bg * a));
      }

      g.fill(0, -1, 1, h + 1, HudColors.argb(16777215, a * 0.9F));
      int y = 0;
      g.drawString(font, info.name, 5, y, HudColors.text(16777215, a), true);
      y += 10;
      if ((Boolean)EoeConfig.SHOW_MOD_NAME.get()) {
         g.pose().pushPose();
         g.pose().translate(5.0F, (float)y, 0.0F);
         g.pose().scale(0.75F, 0.75F, 1.0F);
         g.drawString(font, modComponent(), 0, 0, HudColors.text(EoeConfig.modNameRgb(), a), true);
         g.pose().popPose();
         y += 8;
      }

      if (showActions()) {
         ++y;
         int dividerW = Math.min(w - 5, 36);
         g.fill(5, y, 5 + dividerW, y + 1, HudColors.argb(16777215, a * 0.35F));
         y += 3;
         long t = System.currentTimeMillis();

         for(Iterator var12 = info.actions.iterator(); var12.hasNext(); y += 11) {
            Action action = (Action)var12.next();
            drawRow(g, font, action, 5, y, t, a, partialTick);
         }
      }

      ContainerPreview.draw(g, font, w, h, a, info);
   }

   private static void drawRow(GuiGraphics g, Font font, Action action, int x, int y, long t, float a, float partialTick) {
      boolean active = action.verb().strike ? t % 500L >= 250L : t % 900L >= 450L;
      boolean inputPressed = action.hold() || active;
      int glyphW = inputGlyph(g, font, action, x, y, inputPressed, a);
      int ix = glyphW > 0 ? x + glyphW + 3 : x;
      int i;
      if (action.blocked()) {
         PixelIcons.verb(g, action.verb(), ix, y, active, t, 16777215, a * 0.35F);
         BlockedMark.draw(g, ix, y, a);

         for(i = 0; i < 0; ++i) {
            g.fill(ix + i + 1, y + 8 - i + 1, ix + i + 2, y + 8 - i + 2, HudColors.argb(0, a * 0.6F));
            g.fill(ix + i, y + 8 - i, ix + i + 1, y + 9 - i, HudColors.argb(16777215, a));
         }
      } else {
         PixelIcons.verb(g, action.verb(), ix, y, active, t, 16777215, a);
      }

      i = ix + 10 + 2;
      g.drawString(font, action.label(), i, y + 1, HudColors.text(15263976, a), true);
      if (action.isMining() && minePos != null && minePos.equals(info.key) && mineProgress > 0.0F) {
         float p = Math.min(1.0F, minePrev + (mineProgress - minePrev) * partialTick);
         int bw = Math.max(16, font.width(action.label()));
         g.fill(i, y + 10, i + bw, y + 11, HudColors.argb(16777215, a * 0.2F));
         g.fill(i, y + 10, i + Math.round((float)bw * p), y + 11, HudColors.argb(16777215, a * 0.9F));
      }

   }

   private static int inputGlyph(GuiGraphics g, Font font, Action action, int x, int y, boolean pressed, float a) {
      Minecraft mc = Minecraft.getInstance();
      int w = 0;
      if (action.sneak()) {
         w += key(g, font, mc.options.keyShift, x, y, pressed, a) + 2;
      }

      if (action.input() == Action.Input.NONE) {
         return reserveGlyph ? Math.max(w, 7) : w;
      } else {
         return w + key(g, font, binding(action), x + w, y, pressed, a);
      }
   }

   private static int key(GuiGraphics g, Font font, KeyMapping km, int x, int y, boolean pressed, float a) {
      InputConstants.Key key = km.getKey();
      if (key.getType() == com.mojang.blaze3d.platform.InputConstants.Type.MOUSE) {
         if (g != null) {
            PixelIcons.mouse(g, x, y + 1, key.getValue(), pressed, 16777215, a);
         }

         return 7;
      } else {
         String label = keyLabel(km);
         if (g != null) {
            PixelIcons.keycap(g, font, x, y, label, pressed, 16777215, a);
         }

         return PixelIcons.keycapWidth(font, label);
      }
   }

   private static int measureWidth(Font font) {
      reserveGlyph = false;
      Iterator var1 = info.actions.iterator();

      while(true) {
         Action action;
         do {
            if (!var1.hasNext()) {
               int w = font.width(info.name);
               if ((Boolean)EoeConfig.SHOW_MOD_NAME.get()) {
                  w = Math.max(w, (int)Math.ceil((double)((float)font.width(modComponent()) * 0.75F)));
               }

               Action actionx;
               int glyph;
               if (showActions()) {
                  for(Iterator var6 = info.actions.iterator(); var6.hasNext(); w = Math.max(w, (glyph > 0 ? glyph + 3 : 0) + 10 + 2 + font.width(actionx.label()))) {
                     actionx = (Action)var6.next();
                     glyph = inputGlyph((GuiGraphics)null, font, actionx, 0, 0, false, 1.0F);
                  }
               }

               return ContainerPreview.width(5 + w, font, info);
            }

            action = (Action)var1.next();
         } while(action.input() == Action.Input.NONE && !action.sneak());

         reserveGlyph = true;
      }
   }

   private static int measureHeight() {
      int h = 9;
      if ((Boolean)EoeConfig.SHOW_MOD_NAME.get()) {
         h += 9;
      }

      if (showActions()) {
         h += 4 + info.actions.size() * 11;
      }

      return ContainerPreview.height(h, info);
   }

   private static boolean showActions() {
      return (Boolean)EoeConfig.SHOW_ACTIONS.get() && !info.actions.isEmpty();
   }

   private static Component modComponent() {
      return Component.literal(info.modName).withStyle(ChatFormatting.ITALIC);
   }

   private static KeyMapping binding(Action action) {
      Minecraft mc = Minecraft.getInstance();
      KeyMapping var10000;
      switch (action.input()) {
         case USE:
            var10000 = mc.options.keyUse;
            break;
         case ATTACK:
            var10000 = mc.options.keyAttack;
            break;
         case SNEAK:
         case NONE:
            var10000 = mc.options.keyShift;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   private static String keyLabel(KeyMapping km) {
      String s = km.getTranslatedKeyMessage().getString();
      return s.length() > 6 ? s.substring(0, 6) : s;
   }

   private static void line(GuiGraphics g, int x0, int y0, int x1, int y1, int color) {
      float dx = (float)(x1 - x0);
      float dy = (float)(y1 - y0);
      float len = (float)Math.sqrt((double)(dx * dx + dy * dy));
      if (!(len < 2.0F)) {
         g.pose().pushPose();
         g.pose().translate((float)x0, (float)y0, 0.0F);
         g.pose().mulPose(Axis.ZP.rotation((float)Math.atan2((double)dy, (double)dx)));
         g.fill(0, 0, Math.round(len), 1, color);
         g.pose().popPose();
      }

   }

   private static float approach(float value, float target, float step) {
      return value < target ? Math.min(target, value + step) : Math.max(target, value - step);
   }

   private static float clamp(float v, float min, float max) {
      return max < min ? min : Math.max(min, Math.min(max, v));
   }

   private static float easeOutCubic(float t) {
      float u = 1.0F - t;
      return 1.0F - u * u * u;
   }

   private EyeHud() {
   }
}
