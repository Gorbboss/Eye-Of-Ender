package com.carnaleffigy.eyeofender.content.typing;

import com.carnaleffigy.eyeofender.content.chat.Reflect;
import com.carnaleffigy.eyeofender.foundation.anim.Motion;
import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiFunction;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

public final class TypingMotion {
   private static final int GHOST = 67108864;
   private static final float RISE = 3.0F;
   private static final BiFunction<String, Integer, FormattedCharSequence> PLAIN = (s, i) -> {
      return FormattedCharSequence.forward(s, Style.EMPTY);
   };
   private static final Map<EditBox, State> STATES = new WeakHashMap();
   private static Field displayPos;
   private static Field frame;
   private static Field textColor;
   private static Field formatter;
   private static Field hint;
   private static Field editable;
   private static Field font;
   private static Field bordered;
   private static boolean broken;

   private TypingMotion() {
   }

   private static void fields() throws ReflectiveOperationException {
      if (displayPos == null) {
         displayPos = Reflect.field(EditBox.class, "displayPos", "displayPos");
         frame = Reflect.field(EditBox.class, "frame", "frame");
         textColor = Reflect.field(EditBox.class, "textColor", "textColor");
         formatter = Reflect.field(EditBox.class, "formatter", "formatter");
         hint = Reflect.field(EditBox.class, "hint", "hint");
         editable = Reflect.field(EditBox.class, "isEditable", "isEditable");
         font = Reflect.field(EditBox.class, "font", "font");
         bordered = Reflect.field(EditBox.class, "bordered", "bordered");
      }

   }

   private static List<EditBox> boxes(Screen screen) {
      List<EditBox> out = new ArrayList(2);
      Iterator var2 = screen.children().iterator();

      while(var2.hasNext()) {
         GuiEventListener l = (GuiEventListener)var2.next();
         if (l instanceof EditBox && plain(l.getClass())) {
            out.add((EditBox)l);
         }
      }

      return out;
   }

   private static boolean plain(Class<?> c) {
      return c == EditBox.class || c.getSuperclass() == EditBox.class && c.isAnonymousClass() && c.getName().startsWith("net.minecraft.");
   }

   private static void restore(EditBox box, State st) throws ReflectiveOperationException {
      if (textColor.getInt(box) == 67108864) {
         textColor.setInt(box, st.color);
      }

      if (formatter.get(box) == PLAIN) {
         box.setFormatter(st.formatter);
      }

   }

   private static void restoreAll() {
      Iterator var0 = STATES.entrySet().iterator();

      while(var0.hasNext()) {
         Map.Entry<EditBox, State> e = (Map.Entry)var0.next();

         try {
            restore((EditBox)e.getKey(), (State)e.getValue());
         } catch (Throwable var3) {
         }
      }

   }

   public static void renderPre(Screen screen) {
      if (!broken) {
         try {
            fields();
            boolean on = (Boolean)WidgetConfig.TYPING.get();
            Iterator var2 = boxes(screen).iterator();

            while(var2.hasNext()) {
               EditBox box = (EditBox)var2.next();
               State st = (State)STATES.get(box);
               boolean animate = on && box.isVisible() && editable.getBoolean(box);
               if (!animate) {
                  if (st != null) {
                     restore(box, st);
                     st.active = false;
                  }
               } else {
                  if (st == null) {
                     st = new State();
                     STATES.put(box, st);
                  }

                  int color = textColor.getInt(box);
                  if (color != 67108864) {
                     st.color = color;
                     textColor.setInt(box, 67108864);
                  }

                  Object f = formatter.get(box);
                  if (f != PLAIN) {
                     st.formatter = (BiFunction)f;
                     box.setFormatter(PLAIN);
                  }

                  frame.setInt(box, 6);
                  st.active = true;
               }
            }
         } catch (Throwable var8) {
            broken = true;
            restoreAll();
         }
      }

   }

   public static void renderPost(Screen screen, GuiGraphics g) {
      if (!broken) {
         try {
            Iterator var2 = boxes(screen).iterator();

            while(var2.hasNext()) {
               EditBox box = (EditBox)var2.next();
               State st = (State)STATES.get(box);
               if (st != null && st.active) {
                  draw(g, box, st);
               }
            }
         } catch (Throwable var5) {
            broken = true;
            restoreAll();
         }
      }

   }

   private static void draw(GuiGraphics g, EditBox box, State st) throws ReflectiveOperationException {
      Font f = (Font)font.get(box);
      StringSplitter splitter = f.getSplitter();
      float dt = st.clock.tick();
      long now = System.currentTimeMillis();
      String value = box.getValue();
      st.sync(value, now);
      int display = Math.max(0, Math.min(value.length(), displayPos.getInt(box)));
      String visible = f.plainSubstrByWidth(value.substring(display), box.getInnerWidth());
      boolean framed = bordered.getBoolean(box);
      int tx = framed ? box.getX() + 4 : box.getX();
      int ty = framed ? box.getY() + (box.getHeight() - 8) / 2 : box.getY();
      int rgb = st.color & 16777215;
      if (value.isEmpty() && !box.isFocused()) {
         Component h = (Component)hint.get(box);
         if (h != null) {
            g.drawString(f, h, tx, ty, st.color, true);
         }
      }

      for(int i = 0; i < st.glyphs.size(); ++i) {
         if (i < display || i >= display + visible.length()) {
            ((Glyph)st.glyphs.get(i)).x = 0.0F / 0.0F;
         }
      }

      FormattedCharSequence styled = st.formatter == null ? FormattedCharSequence.forward(visible, Style.EMPTY) : (FormattedCharSequence)st.formatter.apply(visible, display);
      List<int[]> cps = new ArrayList();
      List<Style> styles = new ArrayList();
      styled.accept((index, stylex, cpx) -> {
         cps.add(new int[]{cpx});
         styles.add(stylex);
         return true;
      });
      float x = (float)tx;
      int idx = display;
      float cursorTarget = 0.0F / 0.0F;
      int cursor = box.getCursorPosition();

      for(int k = 0; k < cps.size() && idx < value.length(); ++k) {
         if (idx == cursor) {
            cursorTarget = x;
         }

         int cp = ((int[])cps.get(k))[0];
         Style style = (Style)styles.get(k);
         FormattedCharSequence one = FormattedCharSequence.codepoint(cp, style);
         float w = splitter.stringWidth(one);
         Glyph gl = (Glyph)st.glyphs.get(idx);
         gl.x = Float.isNaN(gl.x) ? x : Motion.follow(gl.x, x, 26.0F, dt);
         gl.cp = cp;
         gl.style = style;
         float in = gl.born == 0L ? 1.0F : Motion.progress(gl.born, 140.0F);
         float a = Motion.out(in);
         float y = (float)ty + (1.0F - Motion.out(in)) * 3.0F;
         glyph(g, f, one, gl.x, y, rgb, a);
         x += w;
         idx += Character.charCount(cp);
      }

      if (cursor == idx) {
         cursorTarget = x;
      }

      Iterator<Ghost> it = st.ghosts.iterator();

      float blink;
      while(it.hasNext()) {
         Ghost gh = (Ghost)it.next();
         blink = Motion.progress(gh.died, 180.0F);
         if (blink >= 1.0F) {
            it.remove();
         } else {
            glyph(g, f, FormattedCharSequence.codepoint(gh.cp, gh.style), gh.x, (float)ty + Motion.in(blink) * 3.0F, rgb, 1.0F - Motion.out(blink));
         }
      }

      if (box.isFocused() && !Float.isNaN(cursorTarget)) {
         if (cursor != st.lastCursor) {
            st.lastCursor = cursor;
            st.cursorMovedAt = now;
         }

         st.cursorX = Float.isNaN(st.cursorX) ? cursorTarget : Motion.follow(st.cursorX, cursorTarget, 30.0F, dt);
         float since = (float)(now - st.cursorMovedAt);
         blink = since < 600.0F ? 1.0F : 0.6F + 0.4F * (float)Math.cos((double)(since - 600.0F) / 1100.0 * 3.141592653589793 * 2.0);
         int ca = Math.round(Motion.clamp01(blink) * 255.0F);
         if (ca > 4) {
            g.pose().pushPose();
            g.pose().translate(st.cursorX - 0.5F, 0.0F, 0.0F);
            g.fill(0, ty - 1, 1, ty + 9, ca << 24 | 13684944);
            g.pose().popPose();
         }
      } else {
         st.cursorX = 0.0F / 0.0F;
      }

   }

   private static void glyph(GuiGraphics g, Font f, FormattedCharSequence one, float x, float y, int rgb, float a) {
      int al = Math.round(Motion.clamp01(a) * 255.0F);
      if (al > 4) {
         g.pose().pushPose();
         g.pose().translate(x, y, 0.0F);
         g.drawString(f, one, 0, 0, al << 24 | rgb, true);
         g.pose().popPose();
      }

   }

   private static final class State {
      final List<Glyph> glyphs = new ArrayList();
      final List<Ghost> ghosts = new ArrayList();
      final Motion.Clock clock = new Motion.Clock();
      String value;
      int color = 14737632;
      BiFunction<String, Integer, FormattedCharSequence> formatter;
      boolean active;
      float cursorX = 0.0F / 0.0F;
      int lastCursor = -1;
      long cursorMovedAt;

      void sync(String now, long time) {
         if (this.value == null) {
            this.value = now;
            this.glyphs.clear();

            for(int i = 0; i < now.length(); ++i) {
               this.glyphs.add(new Glyph(0L));
            }
         } else if (!now.equals(this.value)) {
            String old = this.value;
            int p = 0;

            int max;
            for(max = Math.min(old.length(), now.length()); p < max && old.charAt(p) == now.charAt(p); ++p) {
            }

            int s;
            for(s = 0; s < max - p && old.charAt(old.length() - 1 - s) == now.charAt(now.length() - 1 - s); ++s) {
            }

            List<Glyph> next = new ArrayList(now.length());

            int i;
            for(i = 0; i < p; ++i) {
               next.add((Glyph)this.glyphs.get(i));
            }

            for(i = p; i < old.length() - s; ++i) {
               Glyph gone = (Glyph)this.glyphs.get(i);
               if (!Float.isNaN(gone.x) && gone.style != null) {
                  this.ghosts.add(new Ghost(gone.cp, gone.style, gone.x, time));
               }
            }

            for(i = p; i < now.length() - s; ++i) {
               next.add(new Glyph(time));
            }

            for(i = old.length() - s; i < old.length(); ++i) {
               next.add((Glyph)this.glyphs.get(i));
            }

            this.glyphs.clear();
            this.glyphs.addAll(next);
            this.value = now;
            this.cursorMovedAt = time;
         }

         while(this.glyphs.size() < now.length()) {
            this.glyphs.add(new Glyph(0L));
         }

         if (this.ghosts.size() > 64) {
            this.ghosts.subList(0, this.ghosts.size() - 64).clear();
         }

      }
   }

   private static final class Glyph {
      final long born;
      float x = 0.0F / 0.0F;
      int cp;
      Style style;

      Glyph(long born) {
         this.born = born;
      }
   }

   private static final class Ghost {
      final int cp;
      final Style style;
      final float x;
      final long died;

      Ghost(int cp, Style style, float x, long died) {
         this.cp = cp;
         this.style = style;
         this.x = x;
         this.died = died;
      }
   }
}
