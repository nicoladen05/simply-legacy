package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ServerExplosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import simplylegacy.companion.Players;

@Mixin(ServerExplosion.class)
public class ServerExplosionMixin {
   /** Legacy4J spares everything that doesn't touch a destroyed block. Vanilla has no such rule. */
   @Inject(method = "legacy$intersectsBlast", at = @At("HEAD"), cancellable = true)
   private void keepVanillaDamage(CallbackInfoReturnable<Boolean> result) {
      result.setReturnValue(true);
   }

   @WrapOperation(
      method = "@companion:hook(explode)",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/level/ServerLevel;sendParticles(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/core/particles/ParticleOptions;ZZDDDIDDDD)Z"
      )
   )
   private boolean sendExtraParticles(
      ServerLevel level, ServerPlayer player, ParticleOptions particle, boolean override, boolean always, double x, double y, double z, int count,
      double xDistance, double yDistance, double zDistance, double speed, Operation<Boolean> original
   ) {
      return Players.hasLegacy(player) && original.call(level, player, particle, override, always, x, y, z, count, xDistance, yDistance, zDistance, speed);
   }
}
