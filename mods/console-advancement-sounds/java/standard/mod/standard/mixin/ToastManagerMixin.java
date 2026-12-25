package standard.mod.standard.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.sounds.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import standard.mod.standard.DutchWindmills;
import standard.mod.standard.Type;

@Mixin({ToastManager.class})
public class ToastManagerMixin {
   @WrapOperation(
      method = {"lambda$update$1(Lnet/minecraft/client/gui/components/toasts/Toast;)Z"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/components/toasts/Toast;getSoundEvent()Lnet/minecraft/sounds/SoundEvent;"
      )}
   )
   SoundEvent update(Toast instance, Operation<SoundEvent> original) {
      return instance instanceof AdvancementToast toast && DutchWindmills.config.type != Type.JAVA
         ? (toast.getSoundEvent() != null ? DutchWindmills.T2 : DutchWindmills.T).get(DutchWindmills.config.type)
         : (SoundEvent)original.call(new Object[]{instance});
   }
}
