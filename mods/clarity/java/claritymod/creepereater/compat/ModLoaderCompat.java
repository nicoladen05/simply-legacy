package claritymod.creepereater.compat;

import net.fabricmc.loader.api.FabricLoader;

public final class ModLoaderCompat {
   private ModLoaderCompat() {
   }

   public static boolean isModLoaded(String modId) {
      return FabricLoader.getInstance().isModLoaded(modId);
   }
}
