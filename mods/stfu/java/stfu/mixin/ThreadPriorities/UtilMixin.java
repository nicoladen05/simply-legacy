package stfu.mixin.ThreadPriorities;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import stfu.config.Config;

@Mixin({Util.class})
public abstract class UtilMixin {
   @WrapOperation(
      method = {"lambda$makeIoExecutor$0"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/lang/Thread;setDaemon(Z)V"
      )}
   )
   private static void setDaemon(Thread instance, boolean daemon, Operation<Void> original) {
      original.call(new Object[]{instance, daemon});
      instance.setPriority(Config.get().ioThreadPriority);
   }
}
