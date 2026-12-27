package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import simplylegacy.companion.SharedRules;
import wily.factoryapi.base.config.FactoryConfig;

@Mixin(value = FactoryConfig.class, remap = false)
public interface FactoryConfigMixin {
   @ModifyReturnValue(method = "hasCommonConfigEnabled(Lwily/factoryapi/base/config/FactoryConfig;Z)Z", at = @At("RETURN"))
   private static boolean dependOnPlayer(boolean enabled, FactoryConfig<Boolean> option, boolean defaultValue) {
      return SharedRules.isEnabled(option, enabled);
   }
}
