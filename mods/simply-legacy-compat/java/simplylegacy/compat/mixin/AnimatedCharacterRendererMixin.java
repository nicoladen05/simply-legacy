package simplylegacy.compat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import wily.legacy.client.AnimatedCharacterRenderer;

/**
 * Legacy4J pops up the armored player figure for 1500 ms when armor changes, like the Battle mini game did.
 * Sprinting, sneaking, swimming and flying ask for 450 ms, so the usual figure still shows.
 */
@Mixin(AnimatedCharacterRenderer.class)
abstract class AnimatedCharacterRendererMixin {
   private static final long MOVEMENT_TIME = 450L;

   @Inject(method = "updateTime", at = @At("HEAD"), cancellable = true)
   private static void simplylegacy$noArmorPopup(long remainingTime, CallbackInfo ci) {
      if (remainingTime > MOVEMENT_TIME) {
         ci.cancel();
      }
   }
}
