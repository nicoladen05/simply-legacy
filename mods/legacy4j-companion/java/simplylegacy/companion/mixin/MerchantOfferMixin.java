package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import simplylegacy.companion.VanillaContent;

@Mixin(MerchantOffer.class)
public class MerchantOfferMixin {
   /** Legacy4J hides the villager level in the sold item, which would show up as extra data on it. */
   @Inject(method = "@companion:hook(writeFromStream)", at = @At("HEAD"), cancellable = true)
   private static void sendPlainItem(CallbackInfo info, @Local(argsOnly = true) RegistryFriendlyByteBuf buffer, @Local(argsOnly = true) MerchantOffer offer) {
      if (VanillaContent.isActive()) {
         ItemStack.STREAM_CODEC.encode(buffer, offer.getResult());
         info.cancel();
      }
   }
}
