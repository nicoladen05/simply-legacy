package creepereater.l4jaddons.client.mixin.addonoptions;

import com.mojang.blaze3d.platform.InputConstants;
import creepereater.l4jaddons.client.features.addonoptions.LegacyUiProfileWarning;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import wily.legacy.client.screen.OptionsScreen;

@Mixin({OptionsScreen.class})
abstract class OptionsScreenMixin {
   @Inject(
      method = {"keyPressed"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void l4jaddons$warnBeforeClose(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
      if (event.key() == InputConstants.KEY_ESCAPE && LegacyUiProfileWarning.tryShowBeforeClose((Screen)(Object)this)) {
         cir.setReturnValue(true);
      }
   }
}
