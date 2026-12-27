package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import simplylegacy.companion.Sounds;

@Mixin(Villager.class)
public abstract class VillagerMixin {
   @Shadow
   protected abstract void updateTrades(ServerLevel level);

   /**
    * Legacy4J only adds the trades of the level after the new one, because its own villagers already have the others. Villagers from before
    * Legacy4J was installed would skip a level.
    */
   @Inject(
      method = "increaseMerchantCareer",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/npc/villager/Villager;setVillagerData(Lnet/minecraft/world/entity/npc/villager/VillagerData;)V",
         shift = At.Shift.AFTER
      )
   )
   private void addMissingTrades(ServerLevel level, CallbackInfo info) {
      this.updateTrades(level);
   }

   @WrapMethod(method = "legacy$playSound")
   private void playExtraSound(SoundEvent sound, float volume, float pitch, Operation<Void> original) {
      Sounds.playFor(true, () -> original.call(sound, volume, pitch));
   }
}
