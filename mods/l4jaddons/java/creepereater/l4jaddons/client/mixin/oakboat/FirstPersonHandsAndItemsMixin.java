package creepereater.l4jaddons.client.mixin.oakboat;

import creepereater.l4jaddons.features.oakboat.OakBoatFeature;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({FirstPersonHandsAndItems.class})
public abstract class FirstPersonHandsAndItemsMixin {
   @Redirect(
      method = {"tick"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/player/LocalPlayer;isHandsBusy()Z"
      )
   )
   private boolean l4jaddons$keepHandsVisibleInOakBoat(LocalPlayer player) {
      return (!OakBoatFeature.isEnabled() || !OakBoatFeature.isOakBoat(player.getVehicle())) && player.isHandsBusy();
   }
}
