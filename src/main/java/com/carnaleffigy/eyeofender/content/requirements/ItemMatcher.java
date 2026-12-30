package com.carnaleffigy.eyeofender.content.requirements;

import java.util.function.Predicate;
import java.util.regex.Pattern;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

final class ItemMatcher {
   private static final String DEFAULT_NAMESPACE = "minecraft:";

   private ItemMatcher() {
   }

   static Predicate<ItemStack> parse(String term) {
      String trimmed = term.trim();
      if (trimmed.startsWith("#")) {
         ResourceLocation tag = ResourceLocation.tryParse(qualified(trimmed.substring(1)));
         if (tag == null) {
            return null;
         } else {
            TagKey<Item> key = TagKey.create(Registries.ITEM, tag);
            return (stack) -> {
               return stack.is(key);
            };
         }
      } else {
         String qualified;
         if (trimmed.startsWith("@")) {
            qualified = trimmed.substring(1);
            return qualified.isEmpty() ? null : (stack) -> {
               return id(stack).getNamespace().equals(qualified);
            };
         } else {
            qualified = qualified(trimmed);
            if (qualified.contains("*")) {
               Pattern pattern = glob(qualified);
               return (stack) -> {
                  return pattern.matcher(id(stack).toString()).matches();
               };
            } else {
               ResourceLocation item = ResourceLocation.tryParse(qualified);
               return item == null ? null : (stack) -> {
                  return id(stack).equals(item);
               };
            }
         }
      }
   }

   private static String qualified(String id) {
      return id.contains(":") ? id : "minecraft:" + id;
   }

   private static Pattern glob(String text) {
      String[] parts = text.split("\\*", -1);
      StringBuilder regex = new StringBuilder(Pattern.quote(parts[0]));

      for(int i = 1; i < parts.length; ++i) {
         regex.append(".*").append(Pattern.quote(parts[i]));
      }

      return Pattern.compile(regex.toString());
   }

   private static ResourceLocation id(ItemStack stack) {
      return BuiltInRegistries.ITEM.getKey(stack.getItem());
   }
}
