package creepereater.l4jaddons.client.config;

import com.google.gson.JsonElement;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public interface ConfigOptionValue extends StringRepresentable {
   String translationPrefix();

   default Component label() {
      return Component.translatable(this.translationPrefix() + this.getSerializedName());
   }

   static <T extends Enum<T> & ConfigOptionValue> T fromJson(JsonElement element, T[] values) {
      if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
         String value = element.getAsString();

         for (T option : values) {
            if (option.getSerializedName().equals(value)) {
               return option;
            }
         }

         return null;
      } else {
         return null;
      }
   }
}
