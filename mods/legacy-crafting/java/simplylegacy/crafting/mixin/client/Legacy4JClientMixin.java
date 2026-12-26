package simplylegacy.crafting.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import simplylegacy.crafting.client.LegacyCraftingClient;
import wily.legacy.Legacy4JClient;

/** The crafting key asks the server for the menu, as it does on a server with Legacy4J. */
@Mixin(value = Legacy4JClient.class, remap = false)
public class Legacy4JClientMixin {
    @ModifyExpressionValue(method = "preTick", at = @At(value = "INVOKE", target = "Lwily/legacy/client/LegacyOptions;hasMixedCrafting()Z"))
    private static boolean skipMixedCrafting(boolean mixed) {
        return mixed && !LegacyCraftingClient.isActive();
    }

    @ModifyExpressionValue(method = "preTick", at = @At(value = "INVOKE", target = "Lwily/legacy/Legacy4JClient;hasModOnServer()Z"))
    private static boolean useServerCrafting(boolean hasMod) {
        return hasMod || LegacyCraftingClient.isActive();
    }
}
