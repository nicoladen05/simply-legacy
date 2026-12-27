package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import simplylegacy.companion.Players;
import simplylegacy.companion.VanillaPackets;

@Mixin(ServerCommonPacketListenerImpl.class)
public class ServerCommonPacketListenerMixin {
   @Shadow
   @Final
   protected Connection connection;

   @WrapMethod(method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;)V")
   private void leaveOutModded(Packet<?> packet, ChannelFutureListener listener, Operation<Void> original) {
      Packet<?> sent = Players.needsVanillaContent(this.connection.channel) ? VanillaPackets.filter(packet) : packet;
      if (sent != null) {
         original.call(sent, listener);
      }
   }
}
