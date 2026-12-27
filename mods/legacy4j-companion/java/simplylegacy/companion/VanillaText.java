package simplylegacy.companion;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.MapCodec;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.contents.TranslatableContents;

/** Sends English text along with Legacy4J's translation keys, since clients without the mod would show the bare key. */
public final class VanillaText {
   private static final Map<String, String> ENGLISH = new HashMap<>();
   public static final MapCodec<TranslatableContents> CODEC = MapCodec.of(
      TranslatableContents.MAP_CODEC.comap(VanillaText::withFallback), TranslatableContents.MAP_CODEC
   );

   private VanillaText() {
   }

   static void load() {
      for (String mod : new String[]{"legacy", "factory_api"}) {
         FabricLoader.getInstance().getModContainer(mod).flatMap(m -> m.findPath("assets/" + mod + "/lang/en_us.json")).ifPresent(VanillaText::load);
      }
   }

   private static void load(Path file) {
      try {
         JsonObject json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
         json.entrySet().forEach(entry -> ENGLISH.put(entry.getKey(), entry.getValue().getAsString()));
      } catch (IOException | RuntimeException error) {
         Companion.LOGGER.warn("Could not read {}, some messages will show as keys to players without Legacy4J", file, error);
      }
   }

   public static boolean needsFallback(TranslatableContents contents) {
      return contents.getFallback() == null && ENGLISH.containsKey(contents.getKey());
   }

   private static TranslatableContents withFallback(TranslatableContents contents) {
      return needsFallback(contents) ? new TranslatableContents(contents.getKey(), ENGLISH.get(contents.getKey()), contents.getArgs()) : contents;
   }
}
