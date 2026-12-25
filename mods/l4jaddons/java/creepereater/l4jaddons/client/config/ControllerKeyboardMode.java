package creepereater.l4jaddons.client.config;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum ControllerKeyboardMode implements ConfigOptionValue {
   L4JS("l4js"),
   XBOX_360("xbox_360"),
   PS3("ps3");

   public static final Codec<ControllerKeyboardMode> CODEC = StringRepresentable.fromEnum(ControllerKeyboardMode::values);
   private final String key;

   private ControllerKeyboardMode(String key) {
      this.key = key;
   }

   @Override
   public String translationPrefix() {
      return "l4jaddons.options.controller_keyboard.";
   }

   public String getSerializedName() {
      return this.key;
   }

   public static ControllerKeyboardMode fromJson(JsonElement element) {
      return ConfigOptionValue.fromJson(element, values());
   }
}
