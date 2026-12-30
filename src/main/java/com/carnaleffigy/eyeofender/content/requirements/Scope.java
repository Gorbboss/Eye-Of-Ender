package com.carnaleffigy.eyeofender.content.requirements;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public enum Scope {
   INVENTORY,
   HOTBAR,
   HANDS,
   WORN,
   CURIOS;

   private static final int HOTBAR_SIZE = 9;

   List<ItemStack> stacks(Player player, List<ItemStack> curios) {
      Inventory inventory = player.getInventory();
      List<ItemStack> stacks = new ArrayList();
      switch (this) {
         case INVENTORY:
            stacks.addAll(inventory.items);
            stacks.addAll(inventory.armor);
            stacks.addAll(inventory.offhand);
            stacks.addAll(curios);
            break;
         case HOTBAR:
            stacks.addAll(inventory.items.subList(0, 9));
            stacks.addAll(inventory.offhand);
            break;
         case HANDS:
            stacks.add(player.getMainHandItem());
            stacks.add(player.getOffhandItem());
            break;
         case WORN:
            stacks.addAll(inventory.armor);
            stacks.addAll(curios);
            break;
         case CURIOS:
            stacks.addAll(curios);
      }

      stacks.removeIf(ItemStack::isEmpty);
      return stacks;
   }
}
