package stfu.mixin;

import net.minecraft.client.telemetry.ClientTelemetryManager;
import net.minecraft.client.telemetry.TelemetryEventSender;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ClientTelemetryManager.class})
abstract class NoTelemetry {
   @Inject(
      method = {"getOutsideSessionSender"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void NoopSender(CallbackInfoReturnable<TelemetryEventSender> cir) {
      cir.setReturnValue(TelemetryEventSender.DISABLED);
   }
}
