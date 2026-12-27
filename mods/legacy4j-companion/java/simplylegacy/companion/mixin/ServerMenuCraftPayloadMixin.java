package simplylegacy.companion.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import simplylegacy.companion.Players;
import wily.factoryapi.base.network.CommonNetwork;
import wily.legacy.network.ServerMenuCraftPayload;

/** Crafting in Legacy4J's own menus runs outside of the normal packet handling. */
@Mixin(value = ServerMenuCraftPayload.class, remap = false)
public class ServerMenuCraftPayloadMixin {
   @ModifyArg(method = "apply", at = @At(value = "INVOKE", target = "Lwily/factoryapi/base/network/SecureExecutor;execute(Ljava/lang/Runnable;)V"))
   private Runnable rememberPlayer(Runnable craft, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) CommonNetwork.Payload.Context context) {
      return () -> Players.runAs((ServerPlayer)context.player(), craft);
   }
}
