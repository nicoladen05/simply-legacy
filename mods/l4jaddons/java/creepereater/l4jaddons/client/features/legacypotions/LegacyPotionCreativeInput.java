package creepereater.l4jaddons.client.features.legacypotions;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.client.input.KeyEvent;
import wily.legacy.client.control.BindingState;
import wily.legacy.client.control.ControllerBinding;
import wily.legacy.client.control.LegacyKeyMapping;

public final class LegacyPotionCreativeInput {
   public static final KeyMapping CYCLE_POTION_LEVEL = new KeyMapping("key.l4jaddons.cycle_potion_level", InputConstants.KEY_V, Category.CREATIVE);

   private LegacyPotionCreativeInput() {
   }

   public static void init() {
      LegacyKeyMapping keyMapping = LegacyKeyMapping.of(CYCLE_POTION_LEVEL);
      keyMapping.setDefaultBinding(ControllerBinding.LEFT_TRIGGER);
      if (keyMapping.getBinding() == null) {
         keyMapping.setBinding(ControllerBinding.LEFT_TRIGGER);
      }
   }

   public static boolean matches(KeyEvent event) {
      return CYCLE_POTION_LEVEL.matches(event);
   }

   public static boolean matches(BindingState state) {
      return state.matches(CYCLE_POTION_LEVEL);
   }
}
