package com.carnaleffigy.eyeofender.compat.curios;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.items.IItemHandler;

public final class CuriosSlots {
   private static final String MOD_ID = "curios";
   private static final String API = "top.theillusivec4.curios.api.CuriosApi";
   private static final String HANDLER = "top.theillusivec4.curios.api.type.capability.ICuriosItemHandler";
   private static Method inventory;
   private static Method equipped;
   private static boolean resolved;
   private static boolean available;

   private CuriosSlots() {
   }

   public static List<ItemStack> of(Player player) {
      List<ItemStack> stacks = new ArrayList();
      if (!available()) {
         return stacks;
      } else {
         try {
            Object handler = present(inventory.invoke((Object)null, player));
            if (handler != null) {
               Object var4 = equipped.invoke(handler);
               if (var4 instanceof IItemHandler) {
                  IItemHandler items = (IItemHandler)var4;

                  for(int slot = 0; slot < items.getSlots(); ++slot) {
                     ItemStack stack = items.getStackInSlot(slot);
                     if (!stack.isEmpty()) {
                        stacks.add(stack);
                     }
                  }
               }
            }
         } catch (RuntimeException | ReflectiveOperationException var6) {
            available = false;
         }

         return stacks;
      }
   }

   private static Object present(Object optional) {
      {
         Object var10000;
         if (optional instanceof Optional<?> plain) {
            var10000 = plain.orElse(null);
         } else {
            var10000 = null;
         }

         return var10000;
      }
   }

   private static boolean available() {
      if (!resolved) {
         resolved = true;

         try {
            if (ModList.get().isLoaded("curios")) {
               inventory = Class.forName("top.theillusivec4.curios.api.CuriosApi").getMethod("getCuriosInventory", LivingEntity.class);
               equipped = Class.forName("top.theillusivec4.curios.api.type.capability.ICuriosItemHandler").getMethod("getEquippedCurios");
               available = true;
            }
         } catch (RuntimeException | ReflectiveOperationException var1) {
            available = false;
         }
      }

      return available;
   }
}
