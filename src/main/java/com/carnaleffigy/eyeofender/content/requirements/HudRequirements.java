package com.carnaleffigy.eyeofender.content.requirements;

import com.carnaleffigy.eyeofender.compat.curios.CuriosSlots;
import com.carnaleffigy.eyeofender.infrastructure.config.EoeConfig;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class HudRequirements {
   private static ModConfigSpec.BooleanValue ENABLED;
   private static final Map<HudElement, ModConfigSpec.ConfigValue<List<? extends String>>> ITEMS = new EnumMap(HudElement.class);
   private static final Map<HudElement, ModConfigSpec.EnumValue<Scope>> SCOPES = new EnumMap(HudElement.class);
   private static final Map<HudElement, Requirement> PARSED = new EnumMap(HudElement.class);
   private static final Map<HudElement, Boolean> MET = new EnumMap(HudElement.class);

   private HudRequirements() {
   }

   private static String listed(List<String> items) {
      return items.isEmpty() ? "[]" : "[\"" + String.join("\", \"", items) + "\"]";
   }

   static boolean met(HudElement element) {
      return (Boolean)MET.getOrDefault(element, true);
   }

   public static void tick(Minecraft minecraft) {
      Player player = minecraft.player;
      List<ItemStack> curios = player == null ? List.of() : CuriosSlots.of(player);
      HudElement[] var3 = HudElement.values();
      int var4 = var3.length;

      for(int var5 = 0; var5 < var4; ++var5) {
         HudElement element = var3[var5];
         MET.put(element, player == null || check(element, player, curios));
      }

   }

   private static boolean check(HudElement element, Player player, List<ItemStack> curios) {
      try {
         if (!(Boolean)ENABLED.get()) {
            return true;
         } else {
            List<? extends String> items = (List)((ModConfigSpec.ConfigValue)ITEMS.get(element)).get();
            Requirement requirement = (Requirement)PARSED.get(element);
            if (requirement == null || !requirement.readFrom(items)) {
               requirement = new Requirement(items);
               PARSED.put(element, requirement);
            }

            return requirement.metBy(((Scope)((ModConfigSpec.EnumValue)SCOPES.get(element)).get()).stacks(player, curios));
         }
      } catch (Throwable var5) {
         return true;
      }
   }

   public static void define(ModConfigSpec.Builder builder) {
      builder.comment(new String[]{"Item requirements", "", "Ties each HUD element to items the player carries, so a modpack can make the HUD something you craft.", "Each section below is one HUD element and has two settings: items and where.", "Works with items from any mod. Changes apply while the game is running.", "An element turned off in the sections above stays off whatever is set here.", "", "items: the element shows when ANY entry of the list is found. [] means always shown.", "  \"minecraft:compass\"                   an item id; without a namespace, minecraft: is assumed", "  \"#forge:gems\"                         an item tag (only tags the world or server knows)", "  \"@create\"                             any item from that mod", "  \"*:*compass\"                          a pattern, * matches anything: every compass from every mod", "  \"minecraft:compass+minecraft:clock\"   + joins several that must ALL be found", "  Invalid entries are ignored and logged.", "", "where: the slots that are searched.", "  INVENTORY   inventory, hotbar, armor, offhand and Curios slots", "  HOTBAR      hotbar and offhand", "  HANDS       main hand and offhand", "  WORN        armor and Curios slots", "  CURIOS      Curios slots only", "  Curios slots count only when Curios is installed.", "", "Examples:", "  Coordinates only with a compass AND a map:      items = [\"minecraft:compass+minecraft:filled_map\"]", "  Labels only while wearing Create's goggles:     items = [\"create:goggles\"]  where = \"WORN\"", "  Mob health lines only with a spyglass in hand:  items = [\"minecraft:spyglass\"]  where = \"HANDS\"", "  Back to the default of a section: delete the section; it is written again on the next start."}).push("requirements");
      ENABLED = builder.comment("false ignores every requirement below: each element shows as if its items list were [].").define("enabled", true);
      HudElement[] var1 = HudElement.values();
      int var2 = var1.length;

      for(int var3 = 0; var3 < var2; ++var3) {
         HudElement element = var1[var3];
         builder.comment(element.description).push(element.key);
         ITEMS.put(element, builder.comment("Any one of these must be found. [] = always shown. Default: " + listed(element.defaults)).defineListAllowEmpty(List.of("items"), () -> {
            return element.defaults;
         }, (entry) -> {
            return entry instanceof String;
         }));
         SCOPES.put(element, builder.comment("Where to look. Default: INVENTORY").defineEnum("where", Scope.INVENTORY));
         builder.pop();
      }

      builder.pop();
   }

   static {
      EoeConfig.load();
   }
}
