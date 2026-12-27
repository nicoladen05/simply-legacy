package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import simplylegacy.companion.Sounds;

@Mixin(PlayerList.class)
public class PlayerListMixin {
   @WrapWithCondition(
      method = "broadcast",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;send(Lnet/minecraft/network/protocol/Packet;)V")
   )
   private boolean canHear(ServerGamePacketListenerImpl connection, Packet<?> packet) {
      return Sounds.canHear(connection.player);
   }
}
