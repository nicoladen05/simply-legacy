package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import simplylegacy.companion.Players;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
   /** Legacy4J announces the death of a tamed horse to its owner. */
   @WrapWithCondition(
      method = "@companion:hook(die)",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;sendSystemMessage(Lnet/minecraft/network/chat/Component;)V")
   )
   private boolean announceHorseDeath(ServerPlayer owner, Component message) {
      return Players.hasLegacy(owner);
   }
}
