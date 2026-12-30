package com.carnaleffigy.eyeofender.infrastructure.config;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;

public final class ConfigMigration {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String[] RETIRED = new String[]{"eye_of_ender-widgets.toml", "eye_of_ender-requirements.toml"};

   private ConfigMigration() {
   }

   public static void onLoading(ModConfigEvent.Loading event) {
      if (event.getConfig().getSpec() == EoeConfig.SPEC) {
         boolean adopted = false;
         String[] var2 = RETIRED;
         int var3 = var2.length;

         for(int var4 = 0; var4 < var3; ++var4) {
            String name = var2[var4];
            Path file = FMLPaths.CONFIGDIR.get().resolve(name);
            if (Files.isRegularFile(file, new LinkOption[0])) {
               adopted |= adopt(file);
            }
         }

         if (adopted) {
            EoeConfig.SPEC.save();
         }

      }
   }

   private static boolean adopt(Path file) {
      try {
         CommentedFileConfig old = CommentedFileConfig.of(file);

         try {
            old.load();
            copy(old, new ArrayList());
         } catch (Throwable var6) {
            if (old != null) {
               try {
                  old.close();
               } catch (Throwable var4) {
                  var6.addSuppressed(var4);
               }
            }

            throw var6;
         }

         if (old != null) {
            old.close();
         }
      } catch (RuntimeException var7) {
         LOGGER.warn("Eye of Ender could not read {}; those settings start from their defaults", file, var7);
         return false;
      }

      try {
         Files.move(file, file.resolveSibling(String.valueOf(file.getFileName()) + ".migrated"), StandardCopyOption.REPLACE_EXISTING);
      } catch (IOException var5) {
         LOGGER.warn("Eye of Ender moved the settings of {} into eye_of_ender-client.toml but could not rename the old file", file, var5);
      }

      LOGGER.info("Eye of Ender moved the settings of {} into eye_of_ender-client.toml", file.getFileName());
      return true;
   }

   private static void copy(UnmodifiableConfig config, List<String> path) {
      Iterator var2 = config.entrySet().iterator();

      while(var2.hasNext()) {
         UnmodifiableConfig.Entry entry = (UnmodifiableConfig.Entry)var2.next();
         List<String> at = new ArrayList(path);
         at.add(entry.getKey());
         Object value = entry.getValue();
         if (value instanceof UnmodifiableConfig section) {
            copy(section, at);
         } else {
            apply(at, value);
         }
      }

   }

   private static void apply(List<String> path, Object raw) {
      Object target = EoeConfig.SPEC.getValues().get(path);
      Object rule = EoeConfig.SPEC.getSpec().get(path);
      if (target instanceof ModConfigSpec.ConfigValue value) {
         if (rule instanceof ModConfigSpec.ValueSpec spec) {
            Object converted = convert(value, raw);
            if (converted != null && spec.test(converted)) {
               value.set(converted);
            }
         }
      }

   }

   private static Object convert(ModConfigSpec.ConfigValue<?> value, Object raw) {
      if (value instanceof ModConfigSpec.DoubleValue && raw instanceof Number) {
         Number number = (Number)raw;
         return number.doubleValue();
      } else if (value instanceof ModConfigSpec.IntValue && raw instanceof Number) {
         Number number = (Number)raw;
         return number.intValue();
      } else {
         if (value instanceof ModConfigSpec.EnumValue) {
            ModConfigSpec.EnumValue<?> choice = (ModConfigSpec.EnumValue)value;
            if (raw instanceof String) {
               String name = (String)raw;
               Class type = ((Enum)choice.getDefault()).getDeclaringClass();

               try {
                  return Enum.valueOf(type, name);
               } catch (IllegalArgumentException var8) {
                  return null;
               }
            }
         }

         return raw;
      }
   }
}
