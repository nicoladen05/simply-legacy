package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import simplylegacy.companion.Sounds;

@Mixin(Entity.class)
public class EntityMixin {
   /** In vanilla, only name tags keep a mob from despawning. */
   @Inject(method = "@companion:hook(setCustomName)", at = @At("HEAD"), cancellable = true)
   private void keepVanillaDespawning(CallbackInfo info) {
      info.cancel();
   }

   /** The arguments are Legacy4J's: an old sound at a higher volume. */
   @WrapOperation(
      method = "doWaterSplashEffect",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V")
   )
   private void playSplash(Entity entity, SoundEvent sound, float volume, float pitch, Operation<Void> original, @Local(ordinal = 1) float speed) {
      Sounds.playFor(true, () -> original.call(entity, sound, volume, pitch));
      SoundEvent vanilla = speed < 0.25F ? entity.getSwimSplashSound() : entity.getSwimHighSpeedSplashSound();
      Sounds.playFor(false, () -> original.call(entity, vanilla, speed, pitch));
   }
}
