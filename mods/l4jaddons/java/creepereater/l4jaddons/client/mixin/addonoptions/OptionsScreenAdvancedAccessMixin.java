package creepereater.l4jaddons.client.mixin.addonoptions;

import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import wily.legacy.client.screen.OptionsScreen;
import wily.legacy.client.screen.OptionsScreen.Section;

@Mixin({OptionsScreen.class})
abstract class OptionsScreenAdvancedAccessMixin {
   @Shadow
   public Screen advancedOptionsScreen;

   @Inject(
      method = {"<init>(Lnet/minecraft/client/gui/screens/Screen;Lwily/legacy/client/screen/OptionsScreen$Section;)V"},
      at = {@At("TAIL")}
   )
   private void l4jaddons$keepAdvancedShortcut(Screen parent, Section section, CallbackInfo ci) {
      if (this.advancedOptionsScreen == null && section.advancedSection().isPresent()) {
         this.advancedOptionsScreen = ((Section)section.advancedSection().get()).build((Screen)(Object)this);
      }
   }
}
