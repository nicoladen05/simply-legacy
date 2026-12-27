package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gamerules.GameRule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import simplylegacy.companion.Players;
import wily.legacy.init.LegacyGameRules;

/** Swimming, flying, shield and offhand rules. */
@Mixin(value = LegacyGameRules.class, remap = false)
public class LegacyGameRulesMixin {
   @ModifyReturnValue(
      method = "getSidedBooleanGamerule(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/gamerules/GameRule;)Z", at = @At("RETURN")
   )
   private static boolean dependOnPlayer(boolean enabled, Entity entity, GameRule<Boolean> rule) {
      return enabled && Players.hasLegacy(entity);
   }
}
