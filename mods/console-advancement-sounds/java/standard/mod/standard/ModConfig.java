package standard.mod.standard;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class ModConfig {
   public Type type = Type.JAVA;
   public static final Codec<ModConfig> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(Type.CODEC.fieldOf("sound_platform").forGetter(a -> a.type)).apply(instance, f -> {
         ModConfig modConfig = new ModConfig();
         modConfig.type = f;
         return modConfig;
      })
   );

   public static ModConfig load() throws IOException {
      Path resolve = FabricLoader.getInstance().getConfigDir().resolve("jimmy-smiths.json");
      if (!resolve.toFile().exists()) {
         resolve.getParent().toFile().mkdirs();
         ModConfig modConfig = new ModConfig();
         modConfig.save();
         return modConfig;
      } else {
         String s = Files.readString(resolve, StandardCharsets.UTF_8);
         JsonElement json = (JsonElement)new Gson().fromJson(s, JsonElement.class);
         return (ModConfig)CODEC.parse(JsonOps.INSTANCE, json).resultOrPartial().orElseThrow();
      }
   }

   public void save() throws IOException {
      JsonElement jsonElement = (JsonElement)CODEC.encodeStart(JsonOps.INSTANCE, this).resultOrPartial().orElseThrow();
      String json = new GsonBuilder().setPrettyPrinting().create().toJson(jsonElement);
      Files.writeString(FabricLoader.getInstance().getConfigDir().resolve("jimmy-smiths.json"), json);
   }
}
