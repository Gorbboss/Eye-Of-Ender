package com.carnaleffigy.eyeofender.content.label;

public enum Verb {
   PICKAXE(true),
   AXE(true),
   SHOVEL(true),
   HOE(true),
   SHEARS(true),
   HAND(true),
   CHEST(false),
   DOOR(false),
   BUTTON(false),
   LEVER(false),
   SLEEP(false),
   CRAFT(false),
   USE(false),
   PORTAL(false),
   EXTINGUISH(false),
   IGNITE(false),
   EYE(false),
   HARVEST(false),
   SPROUT(false),
   BONEMEAL(false),
   BERRIES(false),
   HONEY(false),
   COMPOST(false),
   POT(false),
   BRUSH(false),
   WARN(false),
   FURNACE(false),
   SMOKER(false),
   BLAST(false),
   BREW(false),
   ENCHANT(false),
   ANVIL(false),
   GRINDSTONE(false),
   SMITHING(false),
   LOOM(false),
   STONECUTTER(false),
   MAP(false),
   BEACON(false),
   BOOK(false),
   BUCKET(false),
   DYE(false),
   DISC(false),
   WAX(false),
   DESCEND(false),
   PLACE(false);

   public final boolean strike;

   private Verb(boolean strike) {
      this.strike = strike;
   }
}
