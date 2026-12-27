package simplylegacy.companion.mixin;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import simplylegacy.companion.Players;

@Mixin(Player.class)
public class PlayerMixin {
   /**
    * Skips Legacy4J's hooks for players without the mod: elytras that close in water, silent falls in creative mode and shields that push
    * mobs away.
    */
   @Inject(
      method = {"@companion:hook(tick)", "@companion:hook(causeFallDamage)", "@companion:hook(blockUsingItem)"},
      at = @At("HEAD"), cancellable = true, require = 3
   )
   private void skipForVanillaPlayers(CallbackInfo info) {
      if (!Players.hasLegacy((Player)(Object)this)) {
         info.cancel();
      }
   }

   /** Legacy4J removes the slower mining in the air. */
   @Inject(method = "@companion:hook(getDestroySpeed)", at = @At("HEAD"), cancellable = true)
   private void mineSlowerInTheAir(boolean onGround, CallbackInfoReturnable<Boolean> info) {
      if (!Players.hasLegacy((Player)(Object)this)) {
         info.setReturnValue(onGround);
      }
   }
}
