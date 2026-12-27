package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import simplylegacy.companion.VanillaContent;

@Mixin(DataComponentPatch.class)
public class DataComponentPatchMixin {
   @Shadow
   @Final
   @Mutable
   public static Codec<DataComponentPatch> CODEC;

   @ModifyReturnValue(method = "createStreamCodec", at = @At("RETURN"))
   private static StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch> leaveOutModded(StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch> codec) {
      return VanillaContent.withoutModdedData(codec);
   }

   @Inject(method = "<clinit>", at = @At("TAIL"))
   private static void leaveOutModded(CallbackInfo info) {
      CODEC = Codec.of(CODEC.comap(VanillaContent::withoutModdedData), CODEC);
   }
}
