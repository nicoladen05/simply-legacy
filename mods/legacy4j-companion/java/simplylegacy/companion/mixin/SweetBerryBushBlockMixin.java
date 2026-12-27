package simplylegacy.companion.mixin;

import net.minecraft.world.level.block.SweetBerryBushBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import simplylegacy.companion.Players;

@Mixin(SweetBerryBushBlock.class)
public class SweetBerryBushBlockMixin {
   @Inject(method = "@companion:hook(useWithoutItem)", at = @At("HEAD"), cancellable = true)
   private void skipForVanillaPlayers(CallbackInfo info) {
      if (!Players.isLegacyAction()) {
         info.cancel();
      }
   }
}
