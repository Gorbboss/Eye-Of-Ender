package com.carnaleffigy.eyeofender.content.chat;

import com.carnaleffigy.eyeofender.content.typing.TypingMotion;
import net.neoforged.neoforge.client.event.ScreenEvent;

public final class ScreenHooks {
   private ScreenHooks() {
   }

   public static void renderPre(ScreenEvent.Render.Pre event) {
      TypingMotion.renderPre(event.getScreen());
      ChatMotion.renderPre(event);
   }

   public static void renderPost(ScreenEvent.Render.Post event) {
      try {
         TypingMotion.renderPost(event.getScreen(), event.getGuiGraphics());
      } finally {
         ChatMotion.renderPost(event);
      }

   }

   public static void mousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
      ChatMotion.mousePressed(event);
   }

   public static void mouseReleased(ScreenEvent.MouseButtonReleased.Pre event) {
      ChatMotion.mouseReleased(event);
   }

   public static void mouseDragged(ScreenEvent.MouseDragged.Pre event) {
      ChatMotion.mouseDragged(event);
   }

   public static void keyPressed(ScreenEvent.KeyPressed.Pre event) {
      ChatMotion.keyPressed(event);
   }

   public static void charTyped(ScreenEvent.CharacterTyped.Pre event) {
      ChatMotion.charTyped(event);
   }
}
