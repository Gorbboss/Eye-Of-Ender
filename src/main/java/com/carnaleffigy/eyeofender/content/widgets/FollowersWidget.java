package com.carnaleffigy.eyeofender.content.widgets;

import com.carnaleffigy.eyeofender.content.glass.Spatial;
import com.carnaleffigy.eyeofender.content.mobs.HealthTrail;
import com.carnaleffigy.eyeofender.content.requirements.HudElement;
import com.carnaleffigy.eyeofender.foundation.anim.Motion;
import com.carnaleffigy.eyeofender.foundation.render.HudColors;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class FollowersWidget extends HudWidget {
   private static final float LEAN = 0.45F;
   private static final int PORTRAIT = 22;
   private static final int GAP = 5;
   private static final int BAR_GAP = 2;
   private static final int CARD = 25;
   private static final int CARD_GAP = 6;
   private static final int MORE_ROW = 9;
   private static final double GONE_RADIUS = 24.0;
   private static final int GONE_TICKS = 100;
   private static final float DIM = 0.45F;
   private static final float LOW_HEALTH = 0.3F;
   private final Map<UUID, Known> known = new LinkedHashMap();
   private final List<Row> rows = new ArrayList();
   private final Motion.Clock clock = new Motion.Clock();
   private int hidden;
   @Nullable
   private UUID owner;

   public FollowersWidget() {
      super("companions");
   }

   public ModConfigSpec.BooleanValue enabledValue() {
      return WidgetConfig.FOLLOWERS_ENABLED;
   }

   public ModConfigSpec.DoubleValue xValue() {
      return WidgetConfig.FOLLOWERS_X;
   }

   public ModConfigSpec.DoubleValue yValue() {
      return WidgetConfig.FOLLOWERS_Y;
   }

   public HudElement requirement() {
      return HudElement.COMPANIONS;
   }

   public float lean() {
      return 0.45F;
   }

   public void tick(Minecraft minecraft) {
      LocalPlayer player = minecraft.player;
      if (player != null && minecraft.level != null) {
         UUID self = player.getUUID();
         if (!self.equals(this.owner)) {
            this.known.clear();
            this.owner = self;
         }

         String dimension = String.valueOf(minecraft.level.dimension());
         Set<UUID> seen = this.track(minecraft, self, dimension);
         Vec3 here = player.position();
         this.known.values().removeIf((companion) -> {
            return forget(companion, seen, dimension, here);
         });
         this.rebuild(dimension, here);
      } else {
         this.known.clear();
         this.rows.clear();
         this.hidden = 0;
         this.owner = null;
      }
   }

   private Set<UUID> track(Minecraft minecraft, UUID self, String dimension) {
      Set<UUID> seen = new HashSet();
      Iterator var5 = minecraft.level.entitiesForRendering().iterator();

      while(true) {
         while(true) {
            Entity entity;
            OwnableEntity ownable;
            do {
               do {
                  if (!var5.hasNext()) {
                     return seen;
                  }

                  entity = (Entity)var5.next();
               } while(!(entity instanceof OwnableEntity));

               ownable = (OwnableEntity)entity;
            } while(!(entity instanceof LivingEntity));

            LivingEntity living = (LivingEntity)entity;
            UUID id = entity.getUUID();
            if (self.equals(ownable.getOwnerUUID()) && entity.isAlive() && !(living.getHealth() <= 0.0F)) {
               Known companion;
               boolean var10001;
               label37: {
                  companion = (Known)this.known.computeIfAbsent(id, Known::new);
                  companion.name = entity.getName().getString();
                  companion.health = Motion.clamp01(living.getHealth() / Math.max(1.0F, living.getMaxHealth()));
                  if (entity instanceof TamableAnimal) {
                     TamableAnimal tamable = (TamableAnimal)entity;
                     if (tamable.isInSittingPose()) {
                        var10001 = true;
                        break label37;
                     }
                  }

                  var10001 = false;
               }

               companion.sitting = var10001;
               companion.horse = entity instanceof AbstractHorse;
               companion.lastPos = entity.position();
               companion.dimension = dimension;
               companion.entity = new WeakReference(living);
               companion.loaded = true;
               companion.missingTicks = 0;
               seen.add(id);
            } else {
               this.known.remove(id);
            }
         }
      }
   }

   private static boolean forget(Known companion, Set<UUID> seen, String dimension, Vec3 here) {
      if (seen.contains(companion.id)) {
         return false;
      } else {
         companion.loaded = false;
         companion.entity = null;
         boolean nearby = dimension.equals(companion.dimension) && companion.lastPos != null && here.distanceTo(companion.lastPos) < 24.0;
         companion.missingTicks = nearby ? companion.missingTicks + 1 : 0;
         return companion.missingTicks > 100;
      }
   }

   private void rebuild(String dimension, Vec3 here) {
      boolean sitting = (Boolean)WidgetConfig.FOLLOWERS_SITTING.get();
      List<Row> all = new ArrayList();
      Iterator var5 = this.known.values().iterator();

      while(true) {
         Known companion;
         do {
            if (!var5.hasNext()) {
               all.sort(Comparator.comparingInt(FollowersWidget::rank).thenComparingDouble((row) -> {
                  return row.distance() < 0.0F ? 1.7976931348623157E308 : (double)row.distance();
               }));
               int max = ((Double)WidgetConfig.FOLLOWERS_MAX_ROWS.get()).intValue();
               this.rows.clear();
               this.rows.addAll(all.subList(0, Math.min(max, all.size())));
               this.hidden = all.size() - this.rows.size();
               return;
            }

            companion = (Known)var5.next();
         } while(companion.sitting && !sitting);

         float distance = dimension.equals(companion.dimension) && companion.lastPos != null ? (float)here.distanceTo(companion.lastPos) : -1.0F;
         all.add(new Row(companion, distance));
      }
   }

   private static int rank(Row row) {
      if (!row.companion().loaded) {
         return 2;
      } else {
         return row.companion().sitting ? 1 : 0;
      }
   }

   public boolean hasContent() {
      return !this.rows.isEmpty();
   }

   public void loadSample() {
      this.rows.clear();
      this.rows.add(FollowersWidget.Row.sample("Thor", 1.0F, 3.2F, false, false, true));
      this.rows.add(FollowersWidget.Row.sample("Pipoca", 0.55F, 7.9F, false, true, true));
      this.rows.add(FollowersWidget.Row.sample("Luna", 0.25F, 21.0F, true, false, true));
      this.rows.add(FollowersWidget.Row.sample("Bolinha", 0.8F, 214.0F, false, false, false));
      this.hidden = 0;
   }

   private static String distance(Row row) {
      return row.distance() < 0.0F ? "?" : Math.round(row.distance()) + "m";
   }

   public void drawFrame(GuiGraphics g, int width, int height, float alpha) {
   }

   public int width(Font font) {
      int text = 0;

      Row row;
      for(Iterator var3 = this.rows.iterator(); var3.hasNext(); text = Math.max(text, Math.max(font.width(row.companion().name), smallWidth(font, Component.literal(distance(row)))))) {
         row = (Row)var3.next();
      }

      return 27 + text;
   }

   public int height(Font font) {
      int height = this.rows.size() * 25 + Math.max(0, this.rows.size() - 1) * 6;
      return this.hidden > 0 ? height + 6 + 9 : height;
   }

   public void draw(GuiGraphics g, Font font, float alpha) {
      float dt = this.clock.tick();
      long now = System.currentTimeMillis();
      int y = 0;

      for(Iterator var8 = this.rows.iterator(); var8.hasNext(); y += 31) {
         Row row = (Row)var8.next();
         card(g, font, row, y, alpha, dt, now);
      }

      if (this.hidden > 0) {
         Component more = Component.translatable("eyeofender.companions.more", new Object[]{this.hidden}).withStyle(ChatFormatting.ITALIC);
         small(g, font, more, 0, y + 1, EoeConfig.modNameRgb(), alpha);
      }

   }

   private static void card(GuiGraphics g, Font font, Row row, int top, float alpha, float dt, long now) {
      Known companion = row.companion();
      float shown = !companion.sitting && companion.loaded ? alpha : alpha * 0.45F;
      double backdrop = (Double)EoeConfig.BACKGROUND_OPACITY.get();
      Spatial.shadow(g, -1, top - 1, 23, top + 22 + 1, (float)backdrop * shown);
      g.fill(0, top, 22, top + 22, HudColors.argb(0, (float)backdrop * shown));
      LivingEntity entity = companion.entity == null ? null : (LivingEntity)companion.entity.get();
      g.pose().pushPose();
      Spatial.depth(g, 0.5F);
      if (entity != null && shown > 0.05F) {
         CompanionPortrait.draw(g, entity, 0, top, 22);
      } else {
         WidgetIcons.sprite(g, companion.horse ? WidgetIcons.HORSE : WidgetIcons.PAW, 6, top + 6, shown * 0.85F);
      }

      g.pose().popPose();
      healthLine(g, companion, top + 22 + 2, shown, dt, now);
      int textX = 27;
      text(g, font, companion.name, textX, top + 3, 15263976, shown);
      small(g, font, Component.literal(distance(row)), textX, top + 13, EoeConfig.modNameRgb(), shown);
   }

   private static void healthLine(GuiGraphics g, Known companion, int y, float alpha, float dt, long now) {
      companion.trail.update(companion.health, dt);
      boolean low = companion.health < 0.3F && companion.loaded;
      float pulse = low ? 0.55F + 0.45F * (float)Math.sin((double)now / 140.0) : 1.0F;
      int red = Math.round(22.0F * companion.trail.red());
      int white = Math.max(1, Math.round(22.0F * companion.trail.white()));
      g.fill(0, y, 22, y + 1, HudColors.argb(16777215, alpha * 0.2F));
      if (red > white) {
         g.fill(white, y, red, y + 1, HudColors.argb(14174015, alpha * 0.95F));
      }

      g.fill(0, y, white, y + 1, HudColors.argb(16777215, alpha * 0.9F * pulse));
   }

   private static final class Known {
      final UUID id;
      final HealthTrail trail = new HealthTrail();
      String name = "";
      float health;
      boolean sitting;
      boolean horse;
      @Nullable
      Vec3 lastPos;
      @Nullable
      String dimension;
      @Nullable
      WeakReference<LivingEntity> entity;
      boolean loaded;
      int missingTicks;

      Known(UUID id) {
         this.id = id;
      }
   }

   private static record Row(Known companion, float distance) {
      private Row(Known companion, float distance) {
         this.companion = companion;
         this.distance = distance;
      }

      static Row sample(String name, float health, float distance, boolean sitting, boolean horse, boolean loaded) {
         Known companion = new Known(UUID.randomUUID());
         companion.name = name;
         companion.health = health;
         companion.sitting = sitting;
         companion.horse = horse;
         companion.loaded = loaded;
         return new Row(companion, distance);
      }

      public Known companion() {
         return this.companion;
      }

      public float distance() {
         return this.distance;
      }
   }
}
