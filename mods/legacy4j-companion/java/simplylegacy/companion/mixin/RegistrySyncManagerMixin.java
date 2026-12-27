package simplylegacy.companion.mixin;

import net.fabricmc.fabric.impl.registry.sync.RegistrySyncManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fabric would turn away everyone without the modded content. The companion decides this itself a bit later. */
@Mixin(value = RegistrySyncManager.class, remap = false)
public class RegistrySyncManagerMixin {
   @Inject(method = "configureClient", at = @At("HEAD"), cancellable = true)
   private static void decideLater(ServerConfigurationPacketListenerImpl handler, MinecraftServer server, CallbackInfo info) {
      info.cancel();
   }
}
