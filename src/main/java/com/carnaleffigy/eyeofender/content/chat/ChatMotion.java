package com.carnaleffigy.eyeofender.content.chat;

import com.carnaleffigy.eyeofender.content.durability.DurabilityHud;
import com.carnaleffigy.eyeofender.foundation.anim.Motion;
import com.carnaleffigy.eyeofender.infrastructure.config.WidgetConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.minecraft.client.gui.Gui;

public final class ChatMotion {
   private static Field linesField;
   private static Field scrollField;
   private static boolean broken;
   private static Object lastHead;
   private static long messageAt;
   private static boolean panelPushed;
   private static Screen barScreen;
   private static long barOpenedAt;
   private static long barClosingAt;
   private static boolean barPushed;
   private static final float OPEN_MS = 260.0F;
   private static final float CLOSE_MS = 180.0F;
   private static boolean panelSlides;
   private static float liftNow = -1.0F;
   private static final Motion.Clock LIFT_CLOCK = new Motion.Clock();

   private ChatMotion() {
   }

   static List<GuiMessage.Line> lines(ChatComponent chat) throws ReflectiveOperationException {
      if (linesField == null) {
         linesField = Reflect.field(ChatComponent.class, "trimmedMessages", "trimmedMessages");
      }

      return (List)linesField.get(chat);
   }

   static int scroll(ChatComponent chat) throws ReflectiveOperationException {
      if (scrollField == null) {
         scrollField = Reflect.field(ChatComponent.class, "chatScrollbarPos", "chatScrollbarPos");
      }

      return scrollField.getInt(chat);
   }

   private static void update(Minecraft mc) {
      if (!broken) {
         try {
            ChatComponent chat = mc.gui.getChat();
            List<GuiMessage.Line> lines = lines(chat);
            if (!lines.isEmpty()) {
               GuiMessage.Line head = (GuiMessage.Line)lines.get(0);
               if (head != lastHead) {
                  if (lastHead != null && head.addedTime() >= mc.gui.getGuiTicks() - 1 && scroll(chat) == 0) {
                     messageAt = System.currentTimeMillis();
                  }

                  lastHead = head;
               }

               if ((Boolean)WidgetConfig.CHAT_NO_INDICATOR.get()) {
                  for(int i = 0; i < lines.size(); ++i) {
                     GuiMessage.Line l = (GuiMessage.Line)lines.get(i);
                     if (l.tag() != null) {
                        GuiMessage.Line plain = new GuiMessage.Line(l.addedTime(), l.content(), (GuiMessageTag)null, l.endOfEntry());
                        lines.set(i, plain);
                        if (l == lastHead) {
                           lastHead = plain;
                        }
                     }
                  }
               }
            } else {
               lastHead = null;
            }
         } catch (Throwable var7) {
            broken = true;
         }
      }

   }

   static float messageOffset(Minecraft mc) {
      if ((Boolean)WidgetConfig.CHAT_MESSAGES.get() && messageAt != 0L) {
         float t = Motion.progress(messageAt, 180.0F);
         if (t >= 1.0F) {
            return 0.0F;
         } else {
            ChatComponent chat = mc.gui.getChat();
            double spacing = ((Number)mc.options.chatLineSpacing().get()).doubleValue();
            float line = (float)(9.0 * (spacing + 1.0)) * (float)chat.getScale();
            return line * 0.85F * (1.0F - Motion.out(t));
         }
      } else {
         return 0.0F;
      }
   }

   public static void panelBegin(Gui gui, GuiGraphics g, float partialTick, int sw, int sh) {
      Minecraft mc = Minecraft.getInstance();
      update(mc);
      updateLift(gui);
      g.pose().pushPose();
      panelPushed = true;
      float off = messageOffset(mc) - lift();
      float slide = 0.0F;
      if (animatesBar(mc.screen)) {
         track(mc.screen);
         if (panelSlides) {
            slide = slideX(mc.screen, sw);
         }
      }

      if (off != 0.0F || slide != 0.0F) {
         g.pose().translate(slide, off, 0.0F);
      }

   }

   public static void panelEnd(Gui gui, GuiGraphics g, float partialTick, int sw, int sh) {
      try {
         ChatItems.renderIcons(g);
      } finally {
         if (panelPushed) {
            g.pose().popPose();
            panelPushed = false;
         }

      }

   }

   static boolean animatesBar(Screen screen) {
      return screen instanceof ChatScreen && !(screen instanceof InBedChatScreen) && (Boolean)WidgetConfig.CHAT_BAR.get();
   }

   static boolean closing(Screen screen) {
      return barClosingAt != 0L && screen == barScreen;
   }

   public static float lift() {
      return (Boolean)WidgetConfig.CHAT_RAISE.get() ? Math.max(0.0F, liftNow) : 0.0F;
   }

   private static int hudHeight(Minecraft mc) {
      int left = 39;
      int right = 39;
      LocalPlayer p = mc.player;
      if (p != null && mc.gameMode != null && mc.gameMode.canHurtPlayer()) {
         int absorb = (int)Math.ceil((double)p.getAbsorptionAmount());
         int rows = (int)Math.ceil((double)((p.getMaxHealth() + (float)absorb) / 2.0F / 10.0F));
         int rowH = Math.max(10 - (rows - 2), 3);
         left += rows * rowH;
         if (rowH != 10) {
            left += 10 - rowH;
         }

         if (p.getArmorValue() > 0) {
            left += 10;
         }

         right += 10;
         if (p.getAirSupply() < p.getMaxAirSupply()) {
            right += 10;
         }
      }

      return Math.max(left, right);
   }

   private static void updateLift(Gui gui) {
      float dt = LIFT_CLOCK.tick();
      Minecraft mc = Minecraft.getInstance();
      int stack = Math.max(Math.max(gui.leftHeight, gui.rightHeight), hudHeight(mc));
      int screenHeight = mc.getWindow().getGuiScaledHeight();
      int armorTop = DurabilityHud.armorTop();
      if (armorTop != 2147483647) {
         stack = Math.max(stack, screenHeight - armorTop);
      }

      float target = Math.max(0.0F, (float)(stack - 10 + 2));
      liftNow = liftNow < 0.0F ? target : Motion.follow(liftNow, target, 14.0F, dt);
   }

   private static void track(Screen screen) {
      if (screen != barScreen) {
         barScreen = screen;
         barOpenedAt = System.currentTimeMillis();
         barClosingAt = 0L;
         panelSlides = !messagesShowing(Minecraft.getInstance());
      }

   }

   private static boolean messagesShowing(Minecraft mc) {
      try {
         ChatComponent chat = mc.gui.getChat();
         List<GuiMessage.Line> lines = lines(chat);
         int tick = mc.gui.getGuiTicks();
         int scroll = scroll(chat);
         int perPage = chat.getLinesPerPage();

         for(int j = 0; j + scroll < lines.size() && j < perPage; ++j) {
            if (tick - ((GuiMessage.Line)lines.get(j + scroll)).addedTime() < 200) {
               return true;
            }
         }

         return false;
      } catch (Throwable var7) {
         return true;
      }
   }

   private static float presence(Screen screen) {
      return closing(screen) ? 1.0F - Motion.progress(barClosingAt, 180.0F) : Motion.progress(barOpenedAt, 260.0F);
   }

   static float slideX(Screen screen, int screenWidth) {
      float p = presence(screen);
      float eased = closing(screen) ? 1.0F - Motion.in(1.0F - p) : Motion.out(p);
      return -((float)screenWidth) * (1.0F - eased);
   }

   static void renderPre(ScreenEvent.Render.Pre event) {
      Screen screen = event.getScreen();
      boolean anim = animatesBar(screen);
      float lift = screen instanceof ChatScreen ? lift() : 0.0F;
      if (anim || lift != 0.0F) {
         GuiGraphics g = event.getGuiGraphics();
         float slide = 0.0F;
         float alpha = 1.0F;
         if (anim) {
            track(screen);
            slide = slideX(screen, g.guiWidth());
            alpha = closing(screen) ? Motion.out(presence(screen)) : Motion.out(presence(screen) * 1.6F);
         }

         event.setCanceled(true);
         g.pose().pushPose();
         g.pose().translate(slide, -lift, 0.0F);
         RenderSystem.enableBlend();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, Math.max(0.02F, alpha));
         barPushed = true;
         screen.renderWithTooltip(g, event.getMouseX() - Math.round(slide), event.getMouseY() + Math.round(lift), event.getPartialTick());
      }

   }

   static void mousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
      Screen var2 = event.getScreen();
      if (var2 instanceof ChatScreen screen) {
         if (!event.isCanceled()) {
            float lift = lift();
            if (lift != 0.0F) {
               event.setCanceled(true);
               screen.mouseClicked(event.getMouseX(), event.getMouseY() + (double)lift, event.getButton());
            }
         }
      }

   }

   static void mouseReleased(ScreenEvent.MouseButtonReleased.Pre event) {
      Screen var2 = event.getScreen();
      if (var2 instanceof ChatScreen screen) {
         float lift = lift();
         if (lift != 0.0F) {
            event.setCanceled(true);
            screen.mouseReleased(event.getMouseX(), event.getMouseY() + (double)lift, event.getButton());
         }
      }

   }

   static void mouseDragged(ScreenEvent.MouseDragged.Pre event) {
      Screen var2 = event.getScreen();
      if (var2 instanceof ChatScreen screen) {
         float lift = lift();
         if (lift != 0.0F) {
            event.setCanceled(true);
            screen.mouseDragged(event.getMouseX(), event.getMouseY() + (double)lift, event.getMouseButton(), event.getDragX(), event.getDragY());
         }
      }

   }

   static void renderPost(ScreenEvent.Render.Post event) {
      if (barPushed) {
         barPushed = false;
         event.getGuiGraphics().flush();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         event.getGuiGraphics().pose().popPose();
         Screen screen = event.getScreen();
         if (closing(screen) && Motion.progress(barClosingAt, 180.0F) >= 1.0F) {
            barClosingAt = 0L;
            barScreen = null;
            screen.onClose();
         }
      }

   }

   static void keyPressed(ScreenEvent.KeyPressed.Pre event) {
      Screen screen = event.getScreen();
      if (animatesBar(screen)) {
         if (closing(screen)) {
            event.setCanceled(true);
         } else if (event.getKeyCode() == 256) {
            event.setCanceled(true);
            barClosingAt = System.currentTimeMillis();
         }
      }

   }

   static void charTyped(ScreenEvent.CharacterTyped.Pre event) {
      if (closing(event.getScreen())) {
         event.setCanceled(true);
      }

   }
}
