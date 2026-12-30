package com.carnaleffigy.eyeofender.content.chat;

import java.lang.reflect.Field;

public final class Reflect {
   private Reflect() {
   }

   public static Field field(Class<?> owner, String srg, String name) throws NoSuchFieldException {
      Field f;
      try {
         f = owner.getDeclaredField(srg);
      } catch (NoSuchFieldException var5) {
         f = owner.getDeclaredField(name);
      }

      f.setAccessible(true);
      return f;
   }
}
