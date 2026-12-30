package com.carnaleffigy.eyeofender.compat.oculus;

import com.mojang.logging.LogUtils;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import org.slf4j.Logger;

public final class PackOptions {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Map<String, Object> cache = new HashMap();
   @Nullable
   private final Object values;
   @Nullable
   private final Method booleanValue;
   @Nullable
   private final Method stringValue;

   public PackOptions(Object pack) {
      Object found = null;
      Method bool = null;
      Method string = null;
      if (pack != null) {
         try {
            Object options = IrisLink.publicMethod(pack.getClass(), "getShaderPackOptions").invoke(pack);
            found = IrisLink.publicMethod(options.getClass(), "getOptionValues").invoke(options);
            bool = IrisLink.publicMethod(found.getClass(), "getBooleanValue", String.class);
            string = IrisLink.publicMethod(found.getClass(), "getStringValue", String.class);
         } catch (RuntimeException | ReflectiveOperationException var6) {
            LOGGER.warn("Could not read the shader pack options; using the pack defaults", var6);
            found = null;
         }
      }

      this.values = found;
      this.booleanValue = bool;
      this.stringValue = string;
   }

   public boolean flag(String name, boolean fallback) {
      return (Boolean)this.cache.computeIfAbsent(name, (key) -> {
         return this.readFlag(key, fallback);
      });
   }

   public float number(String name, float fallback) {
      return (Float)this.cache.computeIfAbsent(name, (key) -> {
         return this.readNumber(key, fallback);
      });
   }

   private boolean readFlag(String name, boolean fallback) {
      if (this.values != null && this.booleanValue != null) {
         try {
            Object result = this.booleanValue.invoke(this.values, name);
            String state = String.valueOf(result);
            if (state.endsWith("TRUE")) {
               return true;
            } else {
               return state.endsWith("FALSE") ? false : fallback;
            }
         } catch (RuntimeException | ReflectiveOperationException var5) {
            LOGGER.debug("Option {} unreadable", name, var5);
            return fallback;
         }
      } else {
         return fallback;
      }
   }

   private float readNumber(String name, float fallback) {
      if (this.values != null && this.stringValue != null) {
         try {
            Object var4 = this.stringValue.invoke(this.values, name);
            if (var4 instanceof Optional) {
               Optional<?> value = (Optional)var4;
               if (value.isPresent()) {
                  return Float.parseFloat(String.valueOf(value.get()).trim());
               }
            }
         } catch (RuntimeException | ReflectiveOperationException var5) {
            LOGGER.debug("Option {} unreadable", name, var5);
         }

         return fallback;
      } else {
         return fallback;
      }
   }
}
