package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import simplylegacy.companion.Players;
import simplylegacy.companion.Sounds;

@Mixin(CampfireBlock.class)
public class CampfireBlockMixin {
   @WrapOperation(
      method = "@companion:hook(legacy$playFoodPlacementSound)",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"
      )
   )
   private void playFoodSound(
      Level level, Entity except, BlockPos pos, SoundEvent sound, SoundSource source, float volume, float pitch, Operation<Void> original
   ) {
      Sounds.playFor(true, () -> original.call(level, except, pos, sound, source, volume, pitch));
   }

   /** Burning mobs don't light campfires in vanilla. */
   @Inject(method = "@companion:hook(entityInside)", at = @At("HEAD"), cancellable = true)
   private void onlyForLegacyPlayers(CallbackInfo info, @Local(argsOnly = true) Entity entity) {
      if (!Players.hasLegacy(entity)) {
         info.cancel();
      }
   }
}
