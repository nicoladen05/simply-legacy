package simplylegacy.crafting.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import simplylegacy.crafting.client.LegacyCraftingClient;
import wily.factoryapi.base.network.CommonNetwork;

@Mixin(value = CommonNetwork.class, remap = false)
public interface CommonNetworkMixin {
    @Inject(method = "sendToServer(Lwily/factoryapi/base/network/CommonNetwork$Payload;Z)V", at = @At("HEAD"), cancellable = true)
    private static void translateCrafting(CommonNetwork.Payload payload, boolean bypassCheck, CallbackInfo info) {
        if (LegacyCraftingClient.send(payload)) {
            info.cancel();
        }
    }
}
