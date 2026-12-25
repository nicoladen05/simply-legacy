package stfu.mixin.UnfocusedVolumeReducer;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Window.class})
public class WindowActiveListenerMixin {
   @Inject(
      method = {"onFocus"},
      at = {@At("TAIL")}
   )
   private void onFocus(boolean focused, CallbackInfo ci) {
      Minecraft client = Minecraft.getInstance();
      // The window can gain focus before the sound manager exists.
      if (client != null && client.getSoundManager() != null) {
         client.getSoundManager().refreshCategoryVolume(SoundSource.MASTER);
      }
   }
}
