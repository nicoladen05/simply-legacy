package simplylegacy.companion.mixin;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import simplylegacy.companion.VanillaContent;
import simplylegacy.companion.VanillaText;

@Mixin(TranslatableContents.class)
public class TranslatableContentsMixin {
   @Inject(method = "codec", at = @At("HEAD"), cancellable = true)
   private void sendEnglishText(CallbackInfoReturnable<MapCodec<TranslatableContents>> result) {
      if (VanillaContent.isActive() && VanillaText.needsFallback((TranslatableContents)(Object)this)) {
         result.setReturnValue(VanillaText.CODEC);
      }
   }
}
