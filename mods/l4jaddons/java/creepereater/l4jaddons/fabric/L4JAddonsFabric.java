package creepereater.l4jaddons.fabric;

import creepereater.l4jaddons.L4JAddons;
import net.fabricmc.api.ModInitializer;

public final class L4JAddonsFabric implements ModInitializer {
   public void onInitialize() {
      L4JAddons.init();
   }
}
