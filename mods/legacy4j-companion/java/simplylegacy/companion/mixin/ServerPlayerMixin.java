package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import simplylegacy.companion.Players;
import simplylegacy.companion.Sounds;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {
   @WrapMethod(method = {"tick", "doTick"})
   private void rememberPlayer(Operation<Void> original) {
      Players.runAs((ServerPlayer)(Object)this, original::call);
   }

   /** Legacy4J warns about nearby monsters even when it is too early to sleep. */
   @Inject(method = "@companion:hook(startSleepInBed)", at = @At("HEAD"), cancellable = true)
   private void keepSleepMessage(CallbackInfo info) {
      if (!Players.hasLegacy((ServerPlayer)(Object)this)) {
         info.cancel();
      }
   }

   @WrapOperation(
      method = "@companion:hook(drop)",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/level/ServerLevel;playSound(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"
      )
   )
   private void playDropSound(
      ServerLevel level, Entity except, double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch, Operation<Void> original
   ) {
      Sounds.playFor(true, () -> original.call(level, except, x, y, z, sound, source, volume, pitch));
   }
}
