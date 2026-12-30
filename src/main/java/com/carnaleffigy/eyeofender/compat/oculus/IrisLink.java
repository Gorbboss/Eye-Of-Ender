package com.carnaleffigy.eyeofender.compat.oculus;

import com.mojang.logging.LogUtils;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

public final class IrisLink {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String[] ROOTS = new String[]{"net.irisshaders.iris.", "net.coderbot.iris."};
   private static final String[] SETTINGS = new String[]{"shaderpack.materialmap.WorldRenderingSettings", "block_rendering.BlockRenderingSettings"};
   private static final String API = "net.irisshaders.iris.api.v0.IrisApi";
   private static IrisLink instance;
   private static boolean looked;
   private final Object api;
   private final Method inUse;
   private final Method currentPack;
   private final Method packName;
   private final Method packsFolder;
   private final Object timer;
   private final Method frameTimeCounter;
   private final Method lastFrameTime;
   private final Object settings;
   private final Method blockStateIds;

   private IrisLink(String root) throws ReflectiveOperationException {
      Class<?> apiType = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
      this.api = apiType.getMethod("getInstance").invoke((Object)null);
      this.inUse = apiType.getMethod("isShaderPackInUse");
      Class<?> iris = Class.forName(root + "Iris");
      this.currentPack = iris.getMethod("getCurrentPack");
      this.packName = iris.getMethod("getCurrentPackName");
      this.packsFolder = iris.getMethod("getShaderpacksDirectory");
      Field timerField = Class.forName(root + "uniforms.SystemTimeUniforms").getField("TIMER");
      this.timer = timerField.get((Object)null);
      this.frameTimeCounter = publicMethod(this.timer.getClass(), "getFrameTimeCounter");
      this.lastFrameTime = publicMethod(this.timer.getClass(), "getLastFrameTime");
      Class<?> settingsType = settingsType(root);
      this.settings = settingsType.getField("INSTANCE").get((Object)null);
      this.blockStateIds = settingsType.getMethod("getBlockStateIds");
   }

   @Nullable
   public static IrisLink get() {
      if (!looked) {
         looked = true;
         instance = connect();
      }

      return instance;
   }

   @Nullable
   private static IrisLink connect() {
      String[] var0 = ROOTS;
      int var1 = var0.length;
      int var2 = 0;

      while(true) {
         if (var2 < var1) {
            String root = var0[var2];

            try {
               Class.forName(root + "Iris");
            } catch (ClassNotFoundException var6) {
               ++var2;
               continue;
            }

            try {
               return new IrisLink(root);
            } catch (RuntimeException | ReflectiveOperationException var5) {
               LOGGER.warn("Oculus found but its internals changed; outlines will not follow shader pack foliage", var5);
               return null;
            }
         }

         return null;
      }
   }

   private static Class<?> settingsType(String root) throws ClassNotFoundException {
      String[] var1 = SETTINGS;
      int var2 = var1.length;
      int var3 = 0;

      while(var3 < var2) {
         String name = var1[var3];

         try {
            return Class.forName(root + name);
         } catch (ClassNotFoundException var6) {
            LOGGER.debug("No {}{}", root, name);
            ++var3;
         }
      }

      throw new ClassNotFoundException("block rendering settings");
   }

   static Method publicMethod(Class<?> type, String name, Class<?>... params) throws NoSuchMethodException {
      for(Class<?> c = type; c != null; c = c.getSuperclass()) {
         if (Modifier.isPublic(c.getModifiers())) {
            try {
               return c.getMethod(name, params);
            } catch (NoSuchMethodException var10) {
               LOGGER.trace("{} lacks {}", c.getName(), name);
            }
         }

         Class[] var4 = c.getInterfaces();
         int var5 = var4.length;

         for(int var6 = 0; var6 < var5; ++var6) {
            Class<?> face = var4[var6];
            if (Modifier.isPublic(face.getModifiers())) {
               try {
                  return face.getMethod(name, params);
               } catch (NoSuchMethodException var9) {
                  LOGGER.trace("{} lacks {}", face.getName(), name);
               }
            }
         }
      }

      String var10002 = type.getName();
      throw new NoSuchMethodException(var10002 + "." + name);
   }

   public boolean shadersOn() {
      return (Boolean)this.call(this.inUse, this.api, false);
   }

   @Nullable
   public Object pack() {
      Object pack = this.call(this.currentPack, (Object)null, Optional.empty());
      Object var10000;
      if (pack instanceof Optional<?> present) {
         var10000 = present.orElse(null);
      } else {
         var10000 = null;
      }

      return var10000;
   }

   public String packName() {
      return String.valueOf(this.call(this.packName, (Object)null, ""));
   }

   @Nullable
   public Path packFile() {
      Object var2 = this.call(this.packsFolder, (Object)null, (Object)null);
      Path var10000;
      if (var2 instanceof Path folder) {
         var10000 = folder.resolve(this.packName());
      } else {
         var10000 = null;
      }

      return var10000;
   }

   public float frameTimeCounter() {
      return (Float)this.call(this.frameTimeCounter, this.timer, 0.0F);
   }

   public float lastFrameTime() {
      return (Float)this.call(this.lastFrameTime, this.timer, 0.0F);
   }

   @Nullable
   public Map<?, ?> blockIds() {
      Object var2 = this.call(this.blockStateIds, this.settings, (Object)null);
      Map var10000;
      if (var2 instanceof Map<?, ?> ids) {
         var10000 = ids;
      } else {
         var10000 = null;
      }

      return var10000;
   }

   public static int blockId(Map<?, ?> ids, BlockState state) {
      int var10000;
      if (ids != null) {
         Object var3 = ids.get(state);
         if (var3 instanceof Integer) {
            Integer id = (Integer)var3;
            var10000 = id;
            return var10000;
         }
      }

      var10000 = -1;
      return var10000;
   }

   private Object call(Method method, Object target, Object fallback) {
      try {
         Object value = method.invoke(target);
         return value == null ? fallback : value;
      } catch (RuntimeException | ReflectiveOperationException var5) {
         LOGGER.debug("Oculus call {} failed", method.getName(), var5);
         return fallback;
      }
   }
}
