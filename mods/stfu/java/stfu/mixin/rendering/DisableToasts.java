package stfu.mixin.rendering;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;
import net.minecraft.network.protocol.game.ClientboundRecipeBookAddPacket.Entry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import stfu.config.Config;

@Mixin({ClientPacketListener.class})
abstract class DisableToasts {
   @Redirect(
      method = {"handleLogin"},
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;seenInsecureChatWarning:Z",
         opcode = 180
      )
   )
   private boolean onGameJoin(ClientPacketListener instance) {
      return true;
   }

   @Redirect(
      method = {"handleRecipeBookAdd"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/protocol/game/ClientboundRecipeBookAddPacket$Entry;notification()Z"
      )
   )
   private boolean disableRecipeToasts(Entry instance) {
      return Config.get().recipeToasts && instance.notification();
   }

   @Inject(
      method = {"handleUpdateAdvancementsPacket"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void disableAdvancementToasts(ClientboundUpdateAdvancementsPacket packet, CallbackInfo ci) {
      if (!Config.get().advancementToasts) {
         ci.cancel();
      }
   }
}
