package com.carnaleffigy.eyeofender.content.pickups;

import com.carnaleffigy.eyeofender.content.glass.Spatial;
import com.carnaleffigy.eyeofender.content.layout.LayoutEditorScreen;
import com.carnaleffigy.eyeofender.content.requirements.HudElement;
import com.carnaleffigy.eyeofender.content.widgets.HudWidget;
import com.carnaleffigy.eyeofender.foundation.anim.Motion;
import com.carnaleffigy.eyeofender.foundation.render.HudColors;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class PickupsWidget extends HudWidget {
   private static final int ROW_H = 12;
   private static final int ICON_X = 5;
   private static final int TEXT_X = 19;
   private static final int MATCH_TICKS = 12;
   private static final double NEAR_SQ = 36.0;
   private final List<Row> rows = new ArrayList();
   private final Map<Integer, Snap> near = new HashMap();
   private final List<Pool> losses = new ArrayList();
   private final List<Pool> gains = new ArrayList();
   private List<Tally> lastInventory;
   private int lastXp = -1;
   private Object lastLevel;
   private boolean sample;

   public PickupsWidget() {
      super("pickups");
   }

   public ModConfigSpec.BooleanValue enabledValue() {
      return WidgetConfig.PICKUPS_ENABLED;
   }

   public ModConfigSpec.DoubleValue xValue() {
      return WidgetConfig.PICKUPS_X;
   }

   public ModConfigSpec.DoubleValue yValue() {
      return WidgetConfig.PICKUPS_Y;
   }

   private void reset() {
      this.rows.clear();
      this.near.clear();
      this.losses.clear();
      this.gains.clear();
      this.lastInventory = null;
      this.lastXp = -1;
   }

   public void tick(Minecraft mc) {
      if (!(mc.screen instanceof LayoutEditorScreen)) {
         if (this.sample) {
            this.rows.clear();
            this.sample = false;
         }

         LocalPlayer player = mc.player;
         if (player != null && mc.level != null) {
            if (this.lastLevel != mc.level) {
               this.reset();
               this.lastLevel = mc.level;
            }

            try {
               this.age();
               this.detect(mc, player);
            } catch (Throwable var4) {
               this.reset();
            }
         } else {
            this.reset();
            this.lastLevel = null;
         }
      }

   }

   private void age() {
      int life = life();
      Iterator<Row> it = this.rows.iterator();

      while(it.hasNext()) {
         Row r = (Row)it.next();
         ++r.age;
         r.bump *= 0.6F;
         if (r.age > life) {
            it.remove();
         }
      }

      this.losses.removeIf((p) -> {
         return --p.ttl <= 0;
      });
      this.gains.removeIf((p) -> {
         return --p.ttl <= 0;
      });
   }

   private static int life() {
      return (int)Math.round((Double)WidgetConfig.PICKUPS_SECONDS.get() * 20.0);
   }

   private void detect(Minecraft mc, LocalPlayer player) {
      Iterator var3 = this.near.entrySet().iterator();

      while(var3.hasNext()) {
         Map.Entry<Integer, Snap> e = (Map.Entry)var3.next();
         Snap s = (Snap)e.getValue();
         Entity now = mc.level.getEntity((Integer)e.getKey());
         int left = 0;
         if (now != null && !now.isRemoved()) {
            int var10000;
            if (now instanceof ItemEntity) {
               ItemEntity ie = (ItemEntity)now;
               var10000 = ie.getItem().getCount();
            } else {
               var10000 = s.amount;
            }

            left = var10000;
         }

         if (s.amount - left > 0) {
            this.losses.add(new Pool(s.stack, s.kind, s.amount - left));
         }
      }

      this.near.clear();
      var3 = mc.level.entitiesForRendering().iterator();

      while(var3.hasNext()) {
         Entity e = (Entity)var3.next();
         if (e != player && !(e.distanceToSqr(player) > 36.0)) {
            if (e instanceof ItemEntity) {
               ItemEntity ie = (ItemEntity)e;
               ItemStack st = ie.getItem();
               if (!st.isEmpty()) {
                  this.near.put(e.getId(), new Snap(st.copy(), 0, st.getCount()));
               }
            } else if (e instanceof ExperienceOrb) {
               ExperienceOrb orb = (ExperienceOrb)e;
               this.near.put(e.getId(), new Snap(ItemStack.EMPTY, 1, orb.getValue()));
            } else if (e instanceof AbstractArrow) {
               this.near.put(e.getId(), new Snap(ItemStack.EMPTY, 2, 1));
            }
         }
      }

      List<Tally> inv = tally(player.getInventory());
      if (this.lastInventory != null) {
         Iterator var11 = inv.iterator();

         while(var11.hasNext()) {
            Tally t = (Tally)var11.next();
            int gain = t.count - count(this.lastInventory, t.key);
            if (gain > 0) {
               this.gains.add(new Pool(t.key, 0, gain));
            }
         }
      }

      this.lastInventory = inv;
      int xp = player.totalExperience;
      if (this.lastXp >= 0 && xp > this.lastXp) {
         this.gains.add(new Pool(ItemStack.EMPTY, 1, xp - this.lastXp));
      }

      this.lastXp = xp;
      this.match();
   }

   private void match() {
      Iterator var1 = this.gains.iterator();

      while(var1.hasNext()) {
         Pool g = (Pool)var1.next();
         Iterator var3 = this.losses.iterator();

         while(var3.hasNext()) {
            Pool l = (Pool)var3.next();
            if (g.amount <= 0) {
               break;
            }

            if (l.amount > 0 && same(g, l)) {
               int n = Math.min(g.amount, l.amount);
               g.amount -= n;
               l.amount -= n;
               this.add(g.kind == 1 ? ItemStack.EMPTY : g.stack, n);
            }
         }
      }

      this.gains.removeIf((p) -> {
         return p.amount <= 0;
      });
      this.losses.removeIf((p) -> {
         return p.amount <= 0;
      });
   }

   private static boolean same(Pool gain, Pool loss) {
      if (gain.kind != 1 && loss.kind != 1) {
         return loss.kind == 2 ? gain.stack.is(ItemTags.ARROWS) : ItemStack.isSameItemSameComponents(gain.stack, loss.stack);
      } else {
         return gain.kind == loss.kind;
      }
   }

   private void add(ItemStack stack, int n) {
      Iterator var3 = this.rows.iterator();

      Row r;
      do {
         do {
            if (!var3.hasNext()) {
               Row row = new Row(stack.isEmpty() ? ItemStack.EMPTY : stack.copy(), n);
               this.rows.add(row);
               int max = ((Double)WidgetConfig.PICKUPS_ROWS.get()).intValue();

               while(this.rows.size() > max) {
                  this.rows.remove(0);
               }

               return;
            }

            r = (Row)var3.next();
         } while(r.stack.isEmpty() != stack.isEmpty());
      } while(!stack.isEmpty() && !ItemStack.isSameItemSameComponents(r.stack, stack));

      r.count += n;
      r.age = Math.min(r.age, 4);
      r.bump = 1.0F;
      this.rows.remove(r);
      this.rows.add(r);
   }

   private static List<Tally> tally(Inventory inv) {
      List<Tally> out = new ArrayList();
      tally(out, inv.items);
      tally(out, inv.armor);
      tally(out, inv.offhand);
      return out;
   }

   private static void tally(List<Tally> out, NonNullList<ItemStack> list) {
      for(int i = 0; i < list.size(); ++i) {
         ItemStack st = (ItemStack)list.get(i);
         if (!st.isEmpty()) {
            boolean found = false;
            Iterator var5 = out.iterator();

            while(var5.hasNext()) {
               Tally t = (Tally)var5.next();
               if (ItemStack.isSameItemSameComponents(t.key, st)) {
                  t.count += st.getCount();
                  found = true;
                  break;
               }
            }

            if (!found) {
               ItemStack key = st.copy();
               key.setCount(1);
               out.add(new Tally(key, st.getCount()));
            }
         }
      }

   }

   private static int count(List<Tally> list, ItemStack key) {
      Iterator var2 = list.iterator();

      Tally t;
      do {
         if (!var2.hasNext()) {
            return 0;
         }

         t = (Tally)var2.next();
      } while(!ItemStack.isSameItemSameComponents(t.key, key));

      return t.count;
   }

   public HudElement requirement() {
      return HudElement.PICKUPS;
   }

   public boolean hasContent() {
      return !this.rows.isEmpty();
   }

   public void loadSample() {
      this.rows.clear();
      this.rows.add(new Row(new ItemStack(Items.OAK_LOG), 4));
      this.rows.add(new Row(new ItemStack(Items.COBBLESTONE), 23));
      this.rows.add(new Row(ItemStack.EMPTY, 7));
      this.sample = true;
   }

   private static Component label(Row r) {
      return r.stack.isEmpty() ? Component.translatable("eyeofender.pickups.xp") : Component.empty().append(r.stack.getHoverName()).withStyle(r.stack.getRarity().color());
   }

   private static String amount(Row r) {
      return "+" + r.count;
   }

   public int width(Font font) {
      int w = 40;

      Row r;
      for(Iterator var3 = this.rows.iterator(); var3.hasNext(); w = Math.max(w, 19 + font.width(label(r)) + 6 + font.width(amount(r)))) {
         r = (Row)var3.next();
      }

      return w;
   }

   public int height(Font font) {
      return Math.max(9, this.rows.size() * 12 - 3);
   }

   public void draw(GuiGraphics g, Font font, float alpha) {
      Minecraft mc = Minecraft.getInstance();
      float pt = this.sample ? 1.0F : mc.getTimer().getGameTimeDeltaPartialTick(false);
      int life = life();
      int w = this.width(font);
      int y = 0;

      for(Iterator var9 = this.rows.iterator(); var9.hasNext(); y += 12) {
         Row r = (Row)var9.next();
         float t = (float)r.age + pt;
         float in = this.sample ? 1.0F : Math.min(1.0F, t / 4.0F);
         float out = this.sample ? 1.0F : Math.max(0.0F, Math.min(1.0F, ((float)life - t) / 12.0F));
         float ease = Motion.out(in);
         float a = alpha * ease * Motion.out(out);
         if (!(a <= 0.01F)) {
            float slide = (1.0F - Motion.pop(in)) * 8.0F;
            g.pose().pushPose();
            g.pose().translate(slide, 0.0F, 0.0F);
            ItemStack icon = r.stack.isEmpty() ? new ItemStack(Items.EXPERIENCE_BOTTLE) : r.stack;
            g.pose().pushPose();
            Spatial.depth(g, 0.5F);
            g.pose().translate(5.0F, (float)y - 1.5F, 0.0F);
            g.pose().scale(0.75F, 0.75F, 0.75F);
            g.pose().translate(0.0F, 0.0F, -150.0F);
            RenderSystem.setShaderColor(a, a, a, 1.0F);
            g.renderItem(icon, 0, 0);
            g.flush();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            g.pose().popPose();
            g.drawString(font, label(r), 19, y + 1, HudColors.text(15263976, a), true);
            String n = amount(r);
            float bump = 1.0F + 0.35F * r.bump;
            int nw = font.width(n);
            g.pose().pushPose();
            g.pose().translate((float)(w - nw) + (float)nw * (1.0F - bump) / 2.0F, (float)(y + 1) + 4.0F * (1.0F - bump), 0.0F);
            g.pose().scale(bump, bump, 1.0F);
            g.drawString(font, n, 0, 0, HudColors.text(EoeConfig.modNameRgb(), a), true);
            g.pose().popPose();
            g.pose().popPose();
         }
      }

   }

   private static final class Row {
      final ItemStack stack;
      int count;
      int age;
      float bump;

      Row(ItemStack stack, int count) {
         this.stack = stack;
         this.count = count;
      }
   }

   private static final class Snap {
      final ItemStack stack;
      final int kind;
      final int amount;

      Snap(ItemStack stack, int kind, int amount) {
         this.stack = stack;
         this.kind = kind;
         this.amount = amount;
      }
   }

   private static final class Pool {
      final ItemStack stack;
      final int kind;
      int amount;
      int ttl = 12;

      Pool(ItemStack stack, int kind, int amount) {
         this.stack = stack;
         this.kind = kind;
         this.amount = amount;
      }
   }

   private static final class Tally {
      final ItemStack key;
      int count;

      Tally(ItemStack key, int count) {
         this.key = key;
         this.count = count;
      }
   }
}
