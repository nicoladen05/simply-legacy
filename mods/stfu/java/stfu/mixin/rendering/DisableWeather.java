package stfu.mixin.rendering;

import net.minecraft.client.renderer.WeatherEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import stfu.config.Config;

@Mixin({WeatherEffectRenderer.class})
public class DisableWeather {
   @Inject(
      method = {"render(Lnet/minecraft/client/renderer/state/level/WeatherRenderState;Lcom/mojang/renderpearl/api/commands/RenderPass;)V", "renderOit"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void renderPrecipitation(CallbackInfo ci) {
      if (!Config.get().renderWeather) {
         ci.cancel();
      }
   }
}
