package com.carnaleffigy.eyeofender.content.requirements;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.item.ItemStack;

final class Requirement {
   private final List<? extends String> source;
   private final List<List<Predicate<ItemStack>>> alternatives = new ArrayList();

   Requirement(List<? extends String> source) {
      this.source = List.copyOf(source);
      Iterator var2 = source.iterator();

      while(var2.hasNext()) {
         String entry = (String)var2.next();
         List<Predicate<ItemStack>> terms = new ArrayList();
         String[] var5 = entry.split("\\+");
         int var6 = var5.length;

         for(int var7 = 0; var7 < var6; ++var7) {
            String term = var5[var7];
            Predicate<ItemStack> matcher = ItemMatcher.parse(term);
            if (matcher == null) {
               LogUtils.getLogger().warn("Eye of Ender: ignoring invalid HUD requirement '{}'", entry);
               terms.clear();
               break;
            }

            terms.add(matcher);
         }

         if (!terms.isEmpty()) {
            this.alternatives.add(terms);
         }
      }

   }

   boolean readFrom(List<? extends String> config) {
      return this.source.equals(config);
   }

   boolean metBy(List<ItemStack> stacks) {
      if (this.source.isEmpty()) {
         return true;
      } else {
         Iterator var2 = this.alternatives.iterator();

         List<Predicate<ItemStack>> terms;
         do {
            if (!var2.hasNext()) {
               return false;
            }

            terms = (List)var2.next();
         } while(!terms.stream().allMatch((term) -> {
            return stacks.stream().anyMatch(term);
         }));

         return true;
      }
   }
}
