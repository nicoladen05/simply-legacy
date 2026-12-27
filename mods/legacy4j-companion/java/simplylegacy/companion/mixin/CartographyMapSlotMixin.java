package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import simplylegacy.companion.Players;

/** Players with Legacy4J make empty maps out of paper here. */
@Mixin(targets = "net.minecraft.world.inventory.CartographyTableMenu$3")
public class CartographyMapSlotMixin {
   @ModifyReturnValue(method = "mayPlace", at = @At("RETURN"))
   private boolean allowPaper(boolean allowed, ItemStack stack) {
      return allowed || stack.is(Items.PAPER) && Players.isLegacyAction();
   }
}
