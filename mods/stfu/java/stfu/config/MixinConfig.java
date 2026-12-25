package stfu.config;

import com.google.common.io.Files;
import java.io.BufferedReader;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import net.fabricmc.loader.api.FabricLoader;

public class MixinConfig {
   private static boolean loaded = false;
   public static final ArrayList<String> DISABLED = new ArrayList<>();

   private static void load() {
      File file = FabricLoader.getInstance().getConfigDir().resolve("stfu-disable.txt").toFile();
      if (file.exists()) {
         try (BufferedReader reader = Files.newReader(file, StandardCharsets.UTF_8)) {
            reader.lines().forEach(line -> {
               if (!line.startsWith("#")) {
                  DISABLED.add(line);
               }
            });
         } catch (Exception var6) {
            throw new RuntimeException(var6);
         }
      }

      loaded = true;
   }

   public static boolean get(String name) {
      if (!loaded) {
         load();
      }

      return DISABLED.stream().anyMatch(name::contains);
   }
}
