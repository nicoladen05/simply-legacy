package stfu.mixin.rendering;

import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import stfu.config.Config;

/** Rain particles and sounds moved from WeatherEffectRenderer to ClientLevel in 26.3. */
@Mixin({ClientLevel.class})
public class DisableRainParticles {
   @Inject(
      method = {"tickWeatherEffects"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void addParticlesAndSound(CallbackInfo ci) {
      if (!Config.get().renderWeather) {
         ci.cancel();
      }
   }
}
