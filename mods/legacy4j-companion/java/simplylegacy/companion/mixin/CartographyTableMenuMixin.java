package simplylegacy.companion.mixin;

import net.minecraft.world.inventory.CartographyTableMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import simplylegacy.companion.Players;

@Mixin(CartographyTableMenu.class)
public class CartographyTableMenuMixin {
   /** Legacy4J copies or renames a map that lies here alone, and removes the names of other maps. */
   @Inject(method = "@companion:hook(setupResultSlot)", at = @At("HEAD"), cancellable = true)
   private void skipForVanillaPlayers(CallbackInfo info) {
      if (!Players.isLegacyAction()) {
         info.cancel();
      }
   }
}
