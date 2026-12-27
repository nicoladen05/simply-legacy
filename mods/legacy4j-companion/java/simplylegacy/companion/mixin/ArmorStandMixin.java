package simplylegacy.companion.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import simplylegacy.companion.Players;
import wily.legacy.util.ArmorStandPose;

@Mixin(ArmorStand.class)
public class ArmorStandMixin {
   @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
   private void changePose(Player player, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> result) {
      if (player.isShiftKeyDown() && Players.hasLegacy(player)) {
         ArmorStand stand = (ArmorStand)(Object)this;
         ArmorStandPose.getNextPose(stand).applyPose(stand);
         result.setReturnValue(InteractionResult.SUCCESS);
      }
   }
}
