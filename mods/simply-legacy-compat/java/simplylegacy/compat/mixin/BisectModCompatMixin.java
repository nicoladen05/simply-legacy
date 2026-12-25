package simplylegacy.compat.mixin;

import com.bisecthosting.mods.bhmenu.ModRoot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import wily.legacy.client.screen.compat.BisectModCompat;

/** Legacy4J reads ModRoot.INSTANCE, which BHMenu 3 made private. That broke the whole Play Game screen. */
@Mixin(BisectModCompat.class)
abstract class BisectModCompatMixin {
   @Redirect(
      method = "createButton",
      at = @At(value = "FIELD", target = "Lcom/bisecthosting/mods/bhmenu/ModRoot;INSTANCE:Lcom/bisecthosting/mods/bhmenu/ModRoot;")
   )
   private static ModRoot simplylegacy$useGetter() {
      return ModRoot.get();
   }
}
