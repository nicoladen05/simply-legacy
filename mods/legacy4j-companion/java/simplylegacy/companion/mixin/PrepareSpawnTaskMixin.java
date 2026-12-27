package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import simplylegacy.companion.Players;

@Mixin(targets = "net.minecraft.server.network.config.PrepareSpawnTask$Ready")
public class PrepareSpawnTaskMixin {
   /** The map that Legacy4J gives to new players. */
   @Inject(method = "@companion:hook(spawn)", at = @At("HEAD"), cancellable = true)
   private void skipForVanillaPlayers(CallbackInfo info, @Local(argsOnly = true) Connection connection) {
      if (!Players.hasLegacy(connection)) {
         info.cancel();
      }
   }
}
