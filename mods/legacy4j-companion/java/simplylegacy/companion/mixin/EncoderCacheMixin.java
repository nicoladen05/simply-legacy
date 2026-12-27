package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.serialization.Codec;
import net.minecraft.util.EncoderCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import simplylegacy.companion.VanillaContent;

@Mixin(EncoderCache.class)
public class EncoderCacheMixin {
   /** Minecraft reuses encoded item data, also when it saves the world. Data with replaced content must not end up there. */
   @ModifyReturnValue(method = "wrap", at = @At("RETURN"))
   private <A> Codec<A> skipForVanillaPlayers(Codec<A> cached, @Local(argsOnly = true) Codec<A> codec) {
      return VanillaContent.uncached(cached, codec);
   }
}
