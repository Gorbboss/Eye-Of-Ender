package com.carnaleffigy.eyeofender.content.label;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;

public final class TargetInfo {
   public final Object key;
   public final Component name;
   public final String modName;
   public final List<Action> actions;
   public final BoxSupplier box;

   public TargetInfo(Object key, Component name, String modName, List<Action> actions, BoxSupplier box) {
      this.key = key;
      this.name = name;
      this.modName = modName;
      this.actions = actions;
      this.box = box;
   }

   public boolean sameTarget(TargetInfo other) {
      return other != null && this.key.equals(other.key);
   }

   public interface BoxSupplier {
      AABB box(float var1);
   }
}
