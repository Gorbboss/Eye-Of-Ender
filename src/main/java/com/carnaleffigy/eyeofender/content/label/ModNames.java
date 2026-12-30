package com.carnaleffigy.eyeofender.content.label;

import java.util.HashMap;
import java.util.Map;
import net.neoforged.fml.ModList;

public final class ModNames {
   private static final Map<String, String> CACHE = new HashMap();

   public static String of(String namespace) {
      return (String)CACHE.computeIfAbsent(namespace, (ns) -> {
         return (String)ModList.get().getModContainerById(ns).map((c) -> {
            return c.getModInfo().getDisplayName();
         }).orElseGet(() -> {
            return prettify(ns);
         });
      });
   }

   public static String prettify(String ns) {
      StringBuilder sb = new StringBuilder();
      String[] var2 = ns.split("[_\\-]");
      int var3 = var2.length;

      for(int var4 = 0; var4 < var3; ++var4) {
         String part = var2[var4];
         if (!part.isEmpty()) {
            if (sb.length() > 0) {
               sb.append(' ');
            }

            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
         }
      }

      return sb.length() == 0 ? ns : sb.toString();
   }

   private ModNames() {
   }
}
