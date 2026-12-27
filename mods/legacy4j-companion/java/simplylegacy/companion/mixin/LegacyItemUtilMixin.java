package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import simplylegacy.companion.Players;
import wily.legacy.util.LegacyItemUtil;

@Mixin(value = LegacyItemUtil.class, remap = false)
public class LegacyItemUtilMixin {
   /** Bone meal, ink sacs, lapis lazuli and cocoa beans are only dyes for players with Legacy4J. */
   @ModifyReturnValue(method = "getDyeColorOrNull", at = @At("RETURN"))
   private static DyeColor dependOnPlayer(DyeColor color, Item item) {
      return color == null || Players.isLegacyAction() || LegacyItemUtil.getDyeItem(color) == item ? color : null;
   }
}
