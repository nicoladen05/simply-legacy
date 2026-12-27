package simplylegacy.companion.mixin;

import net.minecraft.world.level.block.EndPortalBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import simplylegacy.companion.Players;

@Mixin(EndPortalBlock.class)
public class EndPortalBlockMixin {
   /** Legacy4J shows the end poem every time. */
   @Inject(method = "@companion:hook(showEndPoemEveryTime)", at = @At("HEAD"), cancellable = true)
   private void showEndPoemOnce(boolean seen, CallbackInfoReturnable<Boolean> info) {
      if (!Players.isLegacyAction()) {
         info.setReturnValue(seen);
      }
   }
}
