package com.carnaleffigy.eyeofender.compat.oculus;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Iterator;
import javax.annotation.Nullable;
import org.slf4j.Logger;

public final class PackFiles {
   private static final Logger LOGGER = LogUtils.getLogger();

   private PackFiles() {
   }

   @Nullable
   public static byte[] read(Path pack, String inShaders) {
      if (pack == null) {
         return null;
      } else {
         try {
            if (Files.isDirectory(pack, new LinkOption[0])) {
               return Files.readAllBytes(pack.resolve("shaders").resolve(inShaders));
            } else {
               FileSystem zip = FileSystems.newFileSystem(pack);

               byte[] var4;
               try {
                  Path shaders = shadersIn(zip.getPath("/"));
                  var4 = shaders == null ? null : Files.readAllBytes(shaders.resolve(inShaders));
               } catch (Throwable var6) {
                  if (zip != null) {
                     try {
                        zip.close();
                     } catch (Throwable var5) {
                        var6.addSuppressed(var5);
                     }
                  }

                  throw var6;
               }

               if (zip != null) {
                  zip.close();
               }

               return var4;
            }
         } catch (RuntimeException | IOException var7) {
            LOGGER.warn("Could not read {} from shader pack {}", new Object[]{inShaders, pack.getFileName(), var7});
            return null;
         }
      }
   }

   @Nullable
   private static Path shadersIn(Path root) throws IOException {
      Path direct = root.resolve("shaders");
      if (Files.isDirectory(direct, new LinkOption[0])) {
         return direct;
      } else {
         DirectoryStream<Path> children = Files.newDirectoryStream(root, (x$0) -> {
            return Files.isDirectory(x$0, new LinkOption[0]);
         });

         Path var6;
         label50: {
            try {
               Iterator var3 = children.iterator();

               while(var3.hasNext()) {
                  Path child = (Path)var3.next();
                  Path nested = child.resolve("shaders");
                  if (Files.isDirectory(nested, new LinkOption[0])) {
                     var6 = nested;
                     break label50;
                  }
               }
            } catch (Throwable var8) {
               if (children != null) {
                  try {
                     children.close();
                  } catch (Throwable var7) {
                     var8.addSuppressed(var7);
                  }
               }

               throw var8;
            }

            if (children != null) {
               children.close();
            }

            return null;
         }

         if (children != null) {
            children.close();
         }

         return var6;
      }
   }
}
