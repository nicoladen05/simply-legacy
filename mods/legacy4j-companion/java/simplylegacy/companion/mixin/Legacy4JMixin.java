package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import wily.legacy.Legacy4J;

@Mixin(value = Legacy4J.class, remap = false)
public class Legacy4JMixin {
   /** Cakes that stack and grass blocks that go into composters. */
   @WrapWithCondition(
      method = "init",
      at = @At(
         value = "INVOKE",
         target = "Lwily/factoryapi/FactoryEvent;setItemComponent(Lnet/minecraft/world/item/Item;Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)V"
      )
   )
   private static boolean keepVanillaItems(Item item, DataComponentType<?> type, Object value) {
      return false;
   }
}
