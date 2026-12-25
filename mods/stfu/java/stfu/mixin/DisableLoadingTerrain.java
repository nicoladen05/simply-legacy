package stfu.mixin;

import java.util.Objects;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.ServerReconfigScreen;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import stfu.Main;
import stfu.config.Config;

@Mixin({Gui.class})
public abstract class DisableLoadingTerrain {
   @ModifyVariable(
      method = {"setScreen"},
      at = @At("HEAD"),
      ordinal = 0,
      argsOnly = true
   )
   public Screen setScreen(Screen screen) {
      if (!Config.get().disableLoadingTerrain) {
         return screen;
      } else if (screen instanceof ServerReconfigScreen) {
         final Connection connection = Main.client.getConnection().getConnection();
         return new Screen(Component.empty()) {
            {
               Objects.requireNonNull(DisableLoadingTerrain.this);
            }

            public void tick() {
               if (connection.isConnected()) {
                  connection.tick();
               } else {
                  connection.handleDisconnection();
               }
            }
         };
      } else {
         return screen;
      }
   }
}
