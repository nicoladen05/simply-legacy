package claritymod.creepereater;

import claritymod.creepereater.server.ServerReadyNotifier;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Claritymod implements ModInitializer {
   public static final String MOD_ID = "claritymod";
   public static final Logger LOGGER = LoggerFactory.getLogger("claritymod");

   public void onInitialize() {
      initialize();
   }

   private static void initialize() {
      ServerReadyNotifier.register();
      LOGGER.info("Clarity Mod initialized");
   }
}
