package claritymod.creepereater.client.mixin;

import claritymod.creepereater.compat.ModLoaderCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.WorldTypeEntry;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"net.minecraft.client.gui.screens.worldselection.CreateWorldScreen$WorldTab"}
)
public abstract class CreateWorldScreenWorldTabMixin {
   @Inject(
      method = {"lambda$new$0(Lnet/minecraft/client/gui/screens/worldselection/CreateWorldScreen;Lnet/minecraft/client/gui/components/CycleButton;Lnet/minecraft/client/gui/screens/worldselection/WorldCreationUiState$WorldTypeEntry;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void claritymod$confirmWorldTypeChange(
      CreateWorldScreen outerScreen, CycleButton<WorldTypeEntry> typeButton, WorldTypeEntry newWorldType, CallbackInfo callback
   ) {
      if (ModLoaderCompat.isModLoaded("betterend") || ModLoaderCompat.isModLoaded("betternether")) {
         Minecraft minecraft = Minecraft.getInstance();
         minecraft.gui.setScreen(
            new ConfirmScreen(
               confirmed -> {
                  if (confirmed) {
                     outerScreen.getUiState().setWorldType(newWorldType);
                  }

                  minecraft.gui.setScreen(outerScreen);
                  typeButton.setValue(outerScreen.getUiState().getWorldType());
               },
               Component.translatableWithFallback("claritymod.betterx.confirm.title", "Changing World Type May Break World Generation!"),
               Component.translatableWithFallback(
                  "claritymod.betterx.confirm.message",
                  "BetterEnd or BetterNether is installed. Changing the world type can permanently damage world generation. Are you sure you want to continue?"
               ),
               Component.translatableWithFallback("claritymod.betterx.confirm.accept", "Change World Type"),
               Component.translatableWithFallback("claritymod.betterx.confirm.cancel", "Cancel")
            )
         );
         callback.cancel();
      }
   }
}
