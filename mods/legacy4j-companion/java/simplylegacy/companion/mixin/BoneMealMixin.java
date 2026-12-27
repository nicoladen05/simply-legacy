package simplylegacy.companion.mixin;

import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import simplylegacy.companion.Players;

/** Legacy4J adds this method, so that bone meal works on small flowers and sugar cane. */
@Mixin({FlowerBlock.class, SugarCaneBlock.class})
public class BoneMealMixin {
   @Inject(method = "isValidBonemealTarget", at = @At("HEAD"), cancellable = true)
   private void dependOnPlayer(CallbackInfoReturnable<Boolean> result) {
      if (!Players.isLegacyAction()) {
         result.setReturnValue(false);
      }
   }
}
