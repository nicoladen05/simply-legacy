package creepereater.l4jaddons.client.features.twodheads;

import creepereater.l4jaddons.client.config.L4JAddonsConfig;
import creepereater.l4jaddons.config.Tweak;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

public final class TwoDHeads {
   private static final String ITEMS = "items";
   private static final String JSON = ".json";
   private static final String LEGACY_HEAD_MODEL = "l4jaddons:item/legacy_heads/";
   private static final Set<String> HEADS = Set.of("player_head", "creeper_head", "zombie_head", "skeleton_skull", "wither_skeleton_skull");

   private TwoDHeads() {
   }

   public static Map<Identifier, Resource> filter(String prefix, String extension, ResourceManager manager, Map<Identifier, Resource> resources) {
      if (!L4JAddonsConfig.isEnabled(Tweak.TWO_D_HEADS) && "items".equals(prefix) && ".json".equals(extension)) {
         Map<Identifier, Resource> changed = null;

         for (String head : HEADS) {
            Identifier file = Identifier.withDefaultNamespace("items/" + head + ".json");
            Resource current = resources.get(file);
            if (current != null && isOverride(current)) {
               Resource replacement = replacement(manager.getResourceStack(file));
               if (changed == null) {
                  changed = new TreeMap<>(resources);
               }

               if (replacement == null) {
                  changed.remove(file);
               } else {
                  changed.put(file, replacement);
               }
            }
         }

         return changed == null ? resources : changed;
      } else {
         return resources;
      }
   }

   private static Resource replacement(List<Resource> resources) {
      for (int i = resources.size() - 1; i >= 0; i--) {
         Resource resource = resources.get(i);
         if (!isOverride(resource)) {
            return resource;
         }
      }

      return null;
   }

   private static boolean isOverride(Resource resource) {
      if ("l4jaddons".equals(resource.sourcePackId())) {
         return true;
      } else {
         try {
            String line;
            try (BufferedReader reader = resource.openAsReader()) {
               while ((line = reader.readLine()) != null) {
                  if (line.contains("l4jaddons:item/legacy_heads/")) {
                     return true;
                  }
               }
            }

            return false;
         } catch (IOException var6) {
            return false;
         }
      }
   }
}
