package simplylegacy.companion.mixin;

import net.minecraft.core.IdMapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import simplylegacy.companion.VanillaContent;

/** Block states are numbered separately from the registries. */
@Mixin(IdMapper.class)
public class IdMapperMixin implements VanillaContent.Numbered {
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
}
