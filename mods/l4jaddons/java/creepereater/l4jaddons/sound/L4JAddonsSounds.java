package creepereater.l4jaddons.sound;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class L4JAddonsSounds {
   public static final SoundEvent KEYBOARD_FOCUS = register("keyboard.focus");
   public static final SoundEvent KEYBOARD_SELECT = register("keyboard.select");
   public static final SoundEvent KEYBOARD_BACK = register("keyboard.back");
   public static final SoundEvent KEYBOARD_TOGGLE = register("keyboard.toggle");
   public static final SoundEvent PS3_KEYBOARD_FOCUS = register("keyboard.ps3.focus");
   public static final SoundEvent PS3_KEYBOARD_SELECT = register("keyboard.ps3.select");
   public static final SoundEvent PS3_KEYBOARD_BACK = register("keyboard.ps3.back");
   public static final SoundEvent PS3_KEYBOARD_TOGGLE = register("keyboard.ps3.toggle");
   public static final SoundEvent XBOX360_KEYBOARD_FOCUS = register("keyboard.xbox360.focus");
   public static final SoundEvent XBOX360_KEYBOARD_SELECT = register("keyboard.xbox360.select");
   public static final SoundEvent XBOX360_KEYBOARD_BACK = register("keyboard.xbox360.back");
   public static final SoundEvent XBOX360_KEYBOARD_TOGGLE = register("keyboard.xbox360.toggle");
   public static final SoundEvent ACHIEVEMENT_UNLOCKED = register("achievement.unlocked");
   public static final SoundEvent TROPHY_UNLOCKED = register("trophy.unlocked");

   private L4JAddonsSounds() {
   }

   public static void init() {
   }

   private static SoundEvent register(String path) {
      Identifier id = Identifier.fromNamespaceAndPath("l4jaddons", path);
      return (SoundEvent)Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
   }
}
