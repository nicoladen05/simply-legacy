package standard.mod.standard;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DutchWindmills implements ModInitializer {
   public static final String MOD_ID = "console_advancement_sounds";
   public static final Logger LOGGER = LoggerFactory.getLogger("console_advancement_sounds");
   public static ModConfig config;
   public static final Map<Type, SoundEvent> T = new HashMap<>();
   public static final Map<Type, SoundEvent> T2 = new HashMap<>();

   public void onInitialize() {
      for (Type value : Type.values()) {
         T.put(value, SoundEvent.createVariableRangeEvent(Identifier.parse("console_advancement_sounds:advancement-sound." + value.getSerializedName())));
         T2.put(value, SoundEvent.createVariableRangeEvent(Identifier.parse("console_advancement_sounds:advancement-sound-rare." + value.getSerializedName())));
      }

      LOGGER.info("Hello NeoForge world!");

      try {
         config = ModConfig.load();
      } catch (IOException var5) {
         throw new RuntimeException(var5);
      }
   }
}
