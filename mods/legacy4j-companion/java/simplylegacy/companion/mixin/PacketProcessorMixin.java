package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.network.PacketListener;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import simplylegacy.companion.Players;

@Mixin(targets = "net.minecraft.network.PacketProcessor$ListenerAndPacket")
public class PacketProcessorMixin {
   @Shadow
   @Final
   private PacketListener listener;

   @WrapMethod(method = "handle")
   private void rememberPlayer(Operation<Void> original) {
      if (this.listener instanceof ServerGamePacketListenerImpl game) {
         Players.runAs(game.player, original::call);
      } else {
         original.call();
      }
   }
}
