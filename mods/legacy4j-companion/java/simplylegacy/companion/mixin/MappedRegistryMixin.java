package simplylegacy.companion.mixin;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.WritableRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import simplylegacy.companion.VanillaContent;

@Mixin(MappedRegistry.class)
public abstract class MappedRegistryMixin<T> implements WritableRegistry<T>, VanillaContent.Numbered {
   @Unique
   private int companion$first = Integer.MAX_VALUE;
   @Unique
   private int[] companion$replacements;

   @Override
   public void companion$replaceFrom(int first, int[] replacements) {
      this.companion$replacements = replacements;
      this.companion$first = first;
   }

   @Inject(method = "getId(Ljava/lang/Object;)I", at = @At("RETURN"), cancellable = true)
   private void replaceModded(CallbackInfoReturnable<Integer> result) {
      int id = result.getReturnValueI();
      if (id >= this.companion$first && VanillaContent.isActive()) {
         result.setReturnValue(this.companion$replacements[id - this.companion$first]);
      }
   }

   @Override
   public Codec<T> byNameCodec() {
      return VanillaContent.byName(this, WritableRegistry.super.byNameCodec());
   }

   @Override
   public Codec<Holder<T>> holderByNameCodec() {
      return VanillaContent.holderByName(this, WritableRegistry.super.holderByNameCodec());
   }
}
