package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import simplylegacy.companion.Players;
import wily.legacy.block.LegacyBlockBehaviors;

@Mixin(value = LegacyBlockBehaviors.class, remap = false)
public abstract class LegacyBlockBehaviorsMixin {
   @Shadow
   public static CauldronInteraction getInteraction(CauldronInteraction.Dispatcher dispatcher, Item item) {
      throw new AssertionError();
   }

   @Shadow
   public static CauldronInteraction getInteraction(CauldronInteraction.Dispatcher dispatcher, TagKey<Item> tag) {
      throw new AssertionError();
   }

   @ModifyVariable(
      method = "putInteraction(Lnet/minecraft/core/cauldron/CauldronInteraction$Dispatcher;Lnet/minecraft/world/item/Item;Lnet/minecraft/core/cauldron/CauldronInteraction;)V",
      at = @At("HEAD"), argsOnly = true
   )
   private static CauldronInteraction keepVanilla(
      CauldronInteraction legacy, @Local(argsOnly = true) CauldronInteraction.Dispatcher dispatcher, @Local(argsOnly = true) Item item
   ) {
      return companion$choose(getInteraction(dispatcher, item), legacy);
   }

   @ModifyVariable(
      method = "putInteraction(Lnet/minecraft/core/cauldron/CauldronInteraction$Dispatcher;Lnet/minecraft/tags/TagKey;Lnet/minecraft/core/cauldron/CauldronInteraction;)V",
      at = @At("HEAD"), argsOnly = true
   )
   private static CauldronInteraction keepVanilla(
      CauldronInteraction legacy, @Local(argsOnly = true) CauldronInteraction.Dispatcher dispatcher, @Local(argsOnly = true) TagKey<Item> tag
   ) {
      return companion$choose(getInteraction(dispatcher, tag), legacy);
   }

   @Unique
   private static CauldronInteraction companion$choose(CauldronInteraction vanilla, CauldronInteraction legacy) {
      return (state, level, pos, player, hand, stack) -> (Players.hasLegacy(player) ? legacy : vanilla).interact(state, level, pos, player, hand, stack);
   }

   @WrapWithCondition(
      method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/DispenserBlock;registerProjectileBehavior(Lnet/minecraft/world/level/ItemLike;)V")
   )
   private static boolean keepVanillaTridents(ItemLike item) {
      return false;
   }

   @WrapWithCondition(
      method = "setup",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/DispenserBlock;registerBehavior(Lnet/minecraft/world/level/ItemLike;Lnet/minecraft/core/dispenser/DispenseItemBehavior;)V"
      )
   )
   private static boolean keepVanillaSpawnEggs(ItemLike item, DispenseItemBehavior behavior) {
      return false;
   }
}
