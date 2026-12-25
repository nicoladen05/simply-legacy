package creepereater.l4jaddons.client.mixin.keyboard;

import creepereater.l4jaddons.client.config.L4JAddonsConfig;
import creepereater.l4jaddons.client.features.ps3keyboard.Ps3KeyboardScreen;
import creepereater.l4jaddons.client.features.xbox360keyboard.Xbox360KeyboardScreen;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import wily.legacy.client.screen.KeyboardScreen;

@Mixin({Gui.class})
abstract class GuiMixin {
   @ModifyVariable(
      method = {"setScreen"},
      at = @At("HEAD"),
      argsOnly = true
   )
   private Screen l4jaddons$swapKeyboard(Screen screen) {
      if (screen instanceof KeyboardScreen keyboard) {
         Screen parent = ((Gui)(Object)this).screen();
         KeyboardScreenAccessor accessor = (KeyboardScreenAccessor)keyboard;

         return (Screen)(switch (L4JAddonsConfig.controllerKeyboard()) {
            case XBOX_360 -> Xbox360KeyboardScreen.create(parent, accessor.l4jaddons$getListenerSupplier());
            case PS3 -> Ps3KeyboardScreen.create(parent, accessor.l4jaddons$getListenerSupplier());
            case L4JS -> screen;
         });
      } else {
         return screen;
      }
   }
}
