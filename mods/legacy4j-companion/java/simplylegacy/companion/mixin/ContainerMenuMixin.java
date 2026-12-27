package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import simplylegacy.companion.Players;

@Mixin(AbstractContainerMenu.class)
public class ContainerMenuMixin {
   /** Repairing and dyeing items by clicking them together. */
   @Inject(method = "@companion:hook(doClick)", at = @At("HEAD"), cancellable = true)
   private void skipForVanillaPlayers(CallbackInfo info, @Local(argsOnly = true) Player player) {
      if (!Players.hasLegacy(player)) {
         info.cancel();
      }
   }
}
