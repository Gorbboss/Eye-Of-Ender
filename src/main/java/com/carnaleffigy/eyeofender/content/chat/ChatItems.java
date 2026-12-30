package com.carnaleffigy.eyeofender.content.chat;

import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.HoverEvent.Action;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;

public final class ChatItems {
   private static final String SLOT = "   ";

   private ChatItems() {
   }

   public static void onChat(ClientChatReceivedEvent event) {
      if (event instanceof ClientChatReceivedEvent.System sys) {
         if (sys.isOverlay()) {
            return;
         }
      }

      if ((Boolean)WidgetConfig.CHAT_ITEMS.get()) {
         try {
            Component message = event.getMessage();
            if (message != null && hasItem(message)) {
               event.setMessage(slotted(message, false));
            }
         } catch (Throwable var2) {
         }
      }

   }

   private static boolean isItem(Style style) {
      HoverEvent h = style.getHoverEvent();
      return h != null && h.getAction() == Action.SHOW_ITEM;
   }

   private static boolean hasItem(Component c) {
      if (isItem(c.getStyle())) {
         return true;
      } else {
         ComponentContents var2 = c.getContents();
         if (var2 instanceof TranslatableContents) {
            TranslatableContents t = (TranslatableContents)var2;
            Object[] var8 = t.getArgs();
            int var3 = var8.length;

            for(int var4 = 0; var4 < var3; ++var4) {
               Object arg = var8[var4];
               if (arg instanceof Component) {
                  Component ac = (Component)arg;
                  if (hasItem(ac)) {
                     return true;
                  }
               }
            }
         }

         Iterator var7 = c.getSiblings().iterator();

         Component s;
         do {
            if (!var7.hasNext()) {
               return false;
            }

            s = (Component)var7.next();
         } while(!hasItem(s));

         return true;
      }
   }

   private static MutableComponent slotted(Component c, boolean insideItem) {
      Style style = c.getStyle();
      boolean item = !insideItem && isItem(style);
      boolean inside = insideItem || item;
      ComponentContents contents = c.getContents();
      if (contents instanceof TranslatableContents t) {
         Object[] args = t.getArgs();
         Object[] copy = new Object[args.length];

         for(int i = 0; i < args.length; ++i) {
            Object var11 = args[i];
            Object var10002;
            if (var11 instanceof Component ac) {
               var10002 = slotted(ac, inside);
            } else {
               var10002 = args[i];
            }

            copy[i] = var10002;
         }

         contents = new TranslatableContents(t.getKey(), t.getFallback(), copy);
      }

      MutableComponent out = MutableComponent.create((ComponentContents)contents).setStyle(style);
      Iterator var13 = c.getSiblings().iterator();

      while(var13.hasNext()) {
         Component s = (Component)var13.next();
         out.append(slotted(s, inside));
      }

      return item && !c.getString().startsWith("   ") ? Component.literal("   ").setStyle(style).append(out) : out;
   }

   private static float timeFactor(int age) {
      double d = (double)age / 200.0;
      d = 1.0 - d;
      d *= 10.0;
      d = Math.max(0.0, Math.min(1.0, d));
      return (float)(d * d);
   }

   static void renderIcons(GuiGraphics g) {
      if ((Boolean)WidgetConfig.CHAT_ITEMS.get()) {
         Minecraft mc = Minecraft.getInstance();
         Options o = mc.options;

         try {
            if (o.chatVisibility().get() == ChatVisiblity.HIDDEN) {
               return;
            }

            ChatComponent chat = mc.gui.getChat();
            List<GuiMessage.Line> lines = ChatMotion.lines(chat);
            if (lines.isEmpty()) {
               return;
            }

            int scroll = ChatMotion.scroll(chat);
            int perPage = chat.getLinesPerPage();
            boolean focused = mc.screen instanceof ChatScreen;
            float f = (float)chat.getScale();
            double spacing = ((Number)o.chatLineSpacing().get()).doubleValue();
            int lineH = (int)(9.0 * (spacing + 1.0));
            int textOff = (int)Math.round(-8.0 * (spacing + 1.0) + 4.0 * spacing);
            double opacity = ((Number)o.chatOpacity().get()).doubleValue() * 0.9 + 0.1;
            int base = (int)Math.floor((double)((float)(g.guiHeight() - 40) / f));
            int tick = mc.gui.getGuiTicks();
            StringSplitter splitter = mc.font.getSplitter();
            g.pose().pushPose();
            g.pose().scale(f, f, 1.0F);
            g.pose().translate(4.0F, 0.0F, 0.0F);

            for(int j = 0; j + scroll < lines.size() && j < perPage; ++j) {
               GuiMessage.Line line = (GuiMessage.Line)lines.get(j + scroll);
               int age = tick - line.addedTime();
               if (age < 200 || focused) {
                  float a = (float)((focused ? 1.0 : (double)timeFactor(age)) * opacity);
                  if (a * 255.0F > 3.0F) {
                     drawLine(g, splitter, line.content(), base - j * lineH + textOff, a);
                  }
               }
            }

            g.pose().popPose();
         } catch (Throwable var22) {
         }
      }

   }

   private static void drawLine(GuiGraphics g, StringSplitter splitter, FormattedCharSequence content, int y, float a) {
      List<int[]> cps = new ArrayList();
      List<Style> styles = new ArrayList();
      content.accept((index, stylex, cpx) -> {
         cps.add(new int[]{cpx});
         styles.add(stylex);
         return true;
      });
      float x = 0.0F;
      HoverEvent last = null;

      for(int i = 0; i < cps.size(); ++i) {
         int cp = ((int[])cps.get(i))[0];
         Style style = (Style)styles.get(i);
         HoverEvent h = isItem(style) ? style.getHoverEvent() : null;
         if (h != null && h != last && cp == 32 && i + 2 < cps.size() && ((int[])cps.get(i + 1))[0] == 32 && ((int[])cps.get(i + 2))[0] == 32) {
            HoverEvent.ItemStackInfo info = (HoverEvent.ItemStackInfo)h.getValue(Action.SHOW_ITEM);
            ItemStack stack = info == null ? ItemStack.EMPTY : info.getItemStack();
            if (!stack.isEmpty()) {
               float slotW = splitter.stringWidth(FormattedCharSequence.forward("   ", style));
               g.pose().pushPose();
               g.pose().translate(x + (slotW - 8.0F) / 2.0F, (float)y - 0.5F, 0.0F);
               g.pose().scale(0.5F, 0.5F, 0.5F);
               RenderSystem.setShaderColor(a, a, a, 1.0F);
               g.renderItem(stack, 0, 0);
               g.flush();
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               g.pose().popPose();
            }
         }

         last = h;
         x += splitter.stringWidth(FormattedCharSequence.codepoint(cp, style));
      }

   }
}
