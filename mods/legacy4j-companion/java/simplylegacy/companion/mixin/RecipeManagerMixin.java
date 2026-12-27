package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.stream.Stream;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import simplylegacy.companion.Players;

/** String from cobwebs and enchanted golden apples can only be crafted by players with Legacy4J. */
@Mixin(RecipeManager.class)
public class RecipeManagerMixin {
   @ModifyExpressionValue(
      method = "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/crafting/RecipeMap;getRecipesFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/stream/Stream;"
      )
   )
   private Stream<RecipeHolder<?>> hideLegacyRecipes(Stream<RecipeHolder<?>> recipes) {
      return recipes.filter(RecipeManagerMixin::companion$isAvailable);
   }

   @ModifyVariable(
      method = "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/crafting/RecipeHolder;)Ljava/util/Optional;",
      at = @At("HEAD"), argsOnly = true
   )
   private RecipeHolder<?> hideLastLegacyRecipe(RecipeHolder<?> last) {
      return last != null && companion$isAvailable(last) ? last : null;
   }

   @Unique
   private static boolean companion$isAvailable(RecipeHolder<?> recipe) {
      return !recipe.id().identifier().getNamespace().equals("legacy") || Players.isLegacyAction();
   }
}
