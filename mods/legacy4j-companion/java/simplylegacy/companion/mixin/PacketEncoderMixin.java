package simplylegacy.companion.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.PacketEncoder;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import simplylegacy.companion.Players;
import simplylegacy.companion.VanillaContent;

@Mixin(PacketEncoder.class)
public class PacketEncoderMixin {
   @WrapMethod(method = "encode(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;Lio/netty/buffer/ByteBuf;)V")
   private void writeVanillaContent(ChannelHandlerContext context, Packet<?> packet, ByteBuf output, Operation<Void> original) {
      if (!Players.needsVanillaContent(context.channel())) {
         original.call(context, packet, output);
         return;
      }
      boolean previous = VanillaContent.begin(true);
      try {
         original.call(context, VanillaContent.withoutModdedStats(packet), output);
      } finally {
         VanillaContent.end(previous);
      }
   }
}
