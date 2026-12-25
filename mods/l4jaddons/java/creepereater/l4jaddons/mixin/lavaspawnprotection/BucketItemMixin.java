package creepereater.l4jaddons.mixin.lavaspawnprotection;

import creepereater.l4jaddons.features.lavaspawnprotection.LavaSpawnProtectionFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({BucketItem.class})
abstract class BucketItemMixin {
   @Shadow
   public abstract Fluid getContent();

   @Inject(
      method = {"emptyContents"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void l4jaddons$blockLavaNearSpawn(LivingEntity entity, Level level, BlockPos pos, BlockHitResult hit, CallbackInfoReturnable<Boolean> cir) {
      if (this.getContent() == Fluids.LAVA && entity instanceof ServerPlayer player && level instanceof ServerLevel serverLevel) {
         if (LavaSpawnProtectionFeature.block(player, serverLevel, pos)) {
            cir.setReturnValue(false);
         }
      }
   }
}
