package com.carnaleffigy.eyeofender.content.requirements;

import java.util.List;

public enum HudElement {
   LABEL("label", "The label beside the block, item or mob you look at.", new String[0]),
   OUTLINE("outline", "The white outline around the block you look at.", new String[0]),
   MOB_ACTIONS("mobActions", "What you can do with the mob you aim at (trade, tame, mount...).", new String[0]),
   MOB_HEALTH("mobHealth", "The health lines above mobs.", new String[0]),
   HELD_ITEM("heldItem", "The held item name above the hotbar. While unmet, the vanilla name shows instead.", new String[0]),
   ARMOR("armorDurability", "The four armor durability lines.", new String[0]),
   ELYTRA("elytraWings", "The elytra wings under the crosshair.", new String[0]),
   PICKUPS("pickups", "What you just picked up.", new String[0]),
   HEADING("compassHeading", "The heading bar.", new String[]{"*:*compass"}),
   COORDINATES("coordinates", "X / Y / Z under the heading bar.", new String[]{"*:*compass"}),
   CLOCK("clock", "The sun and moon arch with time and day.", new String[]{"*:*clock"}),
   COMPANIONS("companions", "Your tamed animals.", new String[0]),
   TREASURE("treasureMap", "The treasure map guide (it also needs an explorer or treasure map in hand).", new String[0]);

   final String key;
   final String description;
   final List<String> defaults;

   private HudElement(String key, String description, String... defaults) {
      this.key = key;
      this.description = description;
      this.defaults = List.of(defaults);
   }

   public boolean met() {
      return HudRequirements.met(this);
   }
}
